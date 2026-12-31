/*
 * Copyright 2012-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.assertj.core.api.recursive.comparison;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.stream.IntStream;

/// Matches actual and expected elements one to one, whatever their order.
///
/// Taking the first match of each element is not enough when elements match several others. For example, we compare only `String`
/// values with `class Box { Object content; }` and:
/// - actual : `Box(1)`, `Box("x")`
/// - expected: `Box("x")`, `Box(2)`
///
/// The type of the actual value tells if a difference is ignored, so `Box(1)` matches both expected boxes, while the actual
/// `Box("x")` only matches the expected `Box("x")`. If `Box(1)` takes the expected `Box("x")`, the actual `Box("x")` is left
/// without match although all the elements can be matched.
///
/// This class revises the previous matches in that case:
/// 1. `Box(1)` takes the expected `Box("x")`
/// 2. the actual `Box("x")` has only one candidate, taken by `Box(1)`
/// 3. `Box(1)` has another candidate, `Box(2)`: it takes it and gives `Box("x")` up
///
/// If `Box(1)` had no available candidate, we would try to move the elements having taken its candidates and so on. An element is
/// left without match only if this fails, the result thus does not depend on the order of the elements.
///
/// Elements that don't need a match simply give their candidate up. For example, when comparing only `Person` with actual `joe`
/// and expected `joeDto`, `joe`: if the actual `joe` first takes `joeDto`, the expected `joe` can replace `joeDto`.
///
/// See [maximum bipartite matching](https://en.wikipedia.org/wiki/Matching_(graph_theory)#In_unweighted_bipartite_graphs).
class ElementsMatcher {

  private static final int NONE = -1;

  private final Side actual;
  private final Side expected;
  private final BiPredicate<Object, Object> elementsMatch;
  // comparing elements is expensive, remember the results: evaluated tells whether a pair of elements was compared
  private final BitSet[] evaluated;
  private final BitSet[] matching;

  ElementsMatcher(List<?> actual, List<?> expected, BiPredicate<Object, Object> elementsMatch) {
    this.actual = new Side(actual);
    this.expected = new Side(expected);
    this.elementsMatch = elementsMatch;
    this.evaluated = bitSets(actual.size());
    this.matching = bitSets(actual.size());
  }

  /// Finds a match for all the given actual and expected elements, if possible.
  ///
  /// The other elements are only used as potential matches, they can end up without one.
  ///
  /// @param actualToMatch the indexes of the actual elements needing a match
  /// @param expectedToMatch the indexes of the expected elements needing a match
  void match(BitSet actualToMatch, BitSet expectedToMatch) {
    actualToMatch.stream().forEach(index -> findMatch(actual, index, expected, actualToMatch));
    expectedToMatch.stream().forEach(index -> findMatch(expected, index, actual, expectedToMatch));
  }

  /// Returns the given actual elements left without match.
  List<Object> unmatchedActual(BitSet actualToMatch) {
    return actual.unmatched(actualToMatch);
  }

  /// Returns the given expected elements left without match.
  List<Object> unmatchedExpected(BitSet expectedToMatch) {
    return expected.unmatched(expectedToMatch);
  }

  // Finds a match for the element at the given index of side. If all its candidates are already taken, look for another match
  // for the elements having taken them, and so on. An element that does not need a match simply gives its candidate up.
  private void findMatch(Side side, int index, Side otherSide, BitSet toMatch) {
    if (side.matches[index] != NONE) return;
    // for each candidate, the element of side it was reached from
    int[] reachedFrom = new int[otherSide.size()];
    Arrays.fill(reachedFrom, NONE);
    Deque<Integer> elementsToMatch = new ArrayDeque<>();
    elementsToMatch.add(index);
    while (!elementsToMatch.isEmpty()) {
      int element = elementsToMatch.remove();
      // Comparing elements is expensive, so start with the available candidates as finding one ends the search. Among these,
      // the ones with the same hash code are the most likely to match.
      int candidate = findAvailableCandidate(side, element, otherSide, toMatch, true);
      if (candidate == NONE) candidate = findAvailableCandidate(side, element, otherSide, toMatch, false);
      if (candidate != NONE) {
        reachedFrom[candidate] = element;
        int currentMatch = otherSide.matches[candidate];
        if (currentMatch != NONE) side.matches[currentMatch] = NONE;
        updateMatches(side, index, otherSide, candidate, reachedFrom);
        return;
      }
      // all the candidates are taken, look for another match for the elements having taken them
      for (int takenCandidate = 0; takenCandidate < otherSide.size(); takenCandidate++) {
        if (isAvailable(takenCandidate, otherSide, toMatch) || reachedFrom[takenCandidate] != NONE) continue;
        if (!areMatching(side, element, takenCandidate)) continue;
        reachedFrom[takenCandidate] = element;
        elementsToMatch.add(otherSide.matches[takenCandidate]);
      }
    }
  }

  private int findAvailableCandidate(Side side, int element, Side otherSide, BitSet toMatch,
                                     boolean sameHashCode) {
    for (int candidate = 0; candidate < otherSide.size(); candidate++) {
      if ((side.hashCodes[element] == otherSide.hashCodes[candidate]) == sameHashCode
          && isAvailable(candidate, otherSide, toMatch)
          && areMatching(side, element, candidate))
        return candidate;
    }
    return NONE;
  }

  // a candidate is available if it is not taken or if it is by an element that does not need a match
  private static boolean isAvailable(int candidate, Side otherSide, BitSet toMatch) {
    int currentMatch = otherSide.matches[candidate];
    return currentMatch == NONE || !toMatch.get(currentMatch);
  }

  // goes back from the last candidate to the initial element, each element on the way gives its match to the previous one
  private static void updateMatches(Side side, int index, Side otherSide, int lastCandidate, int[] reachedFrom) {
    int candidate = lastCandidate;
    while (true) {
      int element = reachedFrom[candidate];
      int previousCandidate = side.matches[element];
      side.matches[element] = candidate;
      otherSide.matches[candidate] = element;
      if (element == index) return;
      candidate = previousCandidate;
    }
  }

  private boolean areMatching(Side side, int element, int candidate) {
    int actualIndex = side == actual ? element : candidate;
    int expectedIndex = side == actual ? candidate : element;
    if (!evaluated[actualIndex].get(expectedIndex)) {
      evaluated[actualIndex].set(expectedIndex);
      matching[actualIndex].set(expectedIndex, elementsMatch.test(actual.elements.get(actualIndex),
                                                                  expected.elements.get(expectedIndex)));
    }
    return matching[actualIndex].get(expectedIndex);
  }

  private static BitSet[] bitSets(int size) {
    return IntStream.range(0, size).mapToObj(i -> new BitSet()).toArray(BitSet[]::new);
  }

  private static class Side {
    private final List<?> elements;
    private final int[] hashCodes;
    // index of the element matched on the other side, or NONE
    private final int[] matches;

    private Side(List<?> elements) {
      this.elements = elements;
      this.hashCodes = elements.stream().mapToInt(Objects::hashCode).toArray();
      this.matches = new int[elements.size()];
      Arrays.fill(matches, NONE);
    }

    private int size() {
      return elements.size();
    }

    private List<Object> unmatched(BitSet toMatch) {
      return toMatch.stream()
                    .filter(index -> matches[index] == NONE)
                    .<Object> mapToObj(elements::get)
                    .toList();
    }
  }
}
