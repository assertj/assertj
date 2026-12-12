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
package org.assertj.core.internal;

import static java.lang.reflect.Array.getLength;
import static java.util.Collections.unmodifiableList;
import static java.util.Objects.requireNonNull;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ConditionAndGroupGenericParameterTypeShouldBeTheSame.shouldBeSameGenericBetweenIterableAndCondition;
import static org.assertj.core.error.ElementsShouldBe.elementsShouldBe;
import static org.assertj.core.error.ElementsShouldBeAtLeast.elementsShouldBeAtLeast;
import static org.assertj.core.error.ElementsShouldBeAtMost.elementsShouldBeAtMost;
import static org.assertj.core.error.ElementsShouldBeExactly.elementsShouldBeExactly;
import static org.assertj.core.error.ElementsShouldHave.elementsShouldHave;
import static org.assertj.core.error.ElementsShouldHaveAtLeast.elementsShouldHaveAtLeast;
import static org.assertj.core.error.ElementsShouldHaveAtMost.elementsShouldHaveAtMost;
import static org.assertj.core.error.ElementsShouldHaveExactly.elementsShouldHaveExactly;
import static org.assertj.core.error.ElementsShouldNotBe.elementsShouldNotBe;
import static org.assertj.core.error.ElementsShouldNotHave.elementsShouldNotHave;
import static org.assertj.core.error.ShouldBeAnArray.shouldBeAnArray;
import static org.assertj.core.error.ShouldBeEmpty.shouldBeEmpty;
import static org.assertj.core.error.ShouldBeNullOrEmpty.shouldBeNullOrEmpty;
import static org.assertj.core.error.ShouldBeSorted.shouldBeSorted;
import static org.assertj.core.error.ShouldBeSorted.shouldBeSortedAccordingToGivenComparator;
import static org.assertj.core.error.ShouldBeSorted.shouldHaveComparableElementsAccordingToGivenComparator;
import static org.assertj.core.error.ShouldBeSorted.shouldHaveMutuallyComparableElements;
import static org.assertj.core.error.ShouldBeSubsetOf.shouldBeSubsetOf;
import static org.assertj.core.error.ShouldContain.shouldContain;
import static org.assertj.core.error.ShouldContainAnyOf.shouldContainAnyOf;
import static org.assertj.core.error.ShouldContainAtIndex.shouldContainAtIndex;
import static org.assertj.core.error.ShouldContainExactly.elementsDifferAtIndex;
import static org.assertj.core.error.ShouldContainExactly.shouldContainExactly;
import static org.assertj.core.error.ShouldContainExactlyInAnyOrder.shouldContainExactlyInAnyOrder;
import static org.assertj.core.error.ShouldContainNull.shouldContainNull;
import static org.assertj.core.error.ShouldContainOnly.shouldContainOnly;
import static org.assertj.core.error.ShouldContainOnlyNulls.shouldContainOnlyNulls;
import static org.assertj.core.error.ShouldContainSequence.shouldContainSequence;
import static org.assertj.core.error.ShouldContainSubsequence.actualDoesNotHaveEnoughElementsToContainSubsequence;
import static org.assertj.core.error.ShouldContainSubsequence.shouldContainSubsequence;
import static org.assertj.core.error.ShouldContainsOnlyOnce.shouldContainsOnlyOnce;
import static org.assertj.core.error.ShouldEndWith.shouldEndWith;
import static org.assertj.core.error.ShouldHaveAtLeastOneElementOfType.shouldHaveAtLeastOneElementOfType;
import static org.assertj.core.error.ShouldHaveExactlyTypes.elementsTypesDifferAtIndex;
import static org.assertj.core.error.ShouldHaveExactlyTypes.shouldHaveTypes;
import static org.assertj.core.error.ShouldHaveOnlyElementsOfType.shouldHaveOnlyElementsOfType;
import static org.assertj.core.error.ShouldNotBeEmpty.shouldNotBeEmpty;
import static org.assertj.core.error.ShouldNotContain.shouldNotContain;
import static org.assertj.core.error.ShouldNotContainAtIndex.shouldNotContainAtIndex;
import static org.assertj.core.error.ShouldNotContainNull.shouldNotContainNull;
import static org.assertj.core.error.ShouldNotContainSequence.shouldNotContainSequence;
import static org.assertj.core.error.ShouldNotContainSubsequence.shouldNotContainSubsequence;
import static org.assertj.core.error.ShouldNotHaveAnyElementsOfTypes.shouldNotHaveAnyElementsOfTypes;
import static org.assertj.core.error.ShouldNotHaveDuplicates.shouldNotHaveDuplicates;
import static org.assertj.core.error.ShouldOnlyHaveElementsOfTypes.shouldOnlyHaveElementsOfTypes;
import static org.assertj.core.error.ShouldStartWith.shouldStartWith;
import static org.assertj.core.internal.CommonValidations.arrayOfValuesToLookForIsEmpty;
import static org.assertj.core.internal.CommonValidations.arrayOfValuesToLookForIsNull;
import static org.assertj.core.internal.CommonValidations.assertNotNull;
import static org.assertj.core.internal.CommonValidations.checkConditionIsNotNull;
import static org.assertj.core.internal.CommonValidations.checkIndexValueIsValid;
import static org.assertj.core.internal.CommonValidations.checkIterableIsNotNull;
import static org.assertj.core.internal.CommonValidations.checkSizeBetween;
import static org.assertj.core.internal.CommonValidations.checkSizeGreaterThan;
import static org.assertj.core.internal.CommonValidations.checkSizeGreaterThanOrEqualTo;
import static org.assertj.core.internal.CommonValidations.checkSizeLessThan;
import static org.assertj.core.internal.CommonValidations.checkSizeLessThanOrEqualTo;
import static org.assertj.core.internal.CommonValidations.checkSizes;
import static org.assertj.core.internal.CommonValidations.hasSameSizeAsCheck;
import static org.assertj.core.internal.CommonValidations.iterableToLookForIsNull;
import static org.assertj.core.util.ArrayWrapperList.wrap;
import static org.assertj.core.util.Arrays.isArray;
import static org.assertj.core.util.Arrays.isArrayEmpty;
import static org.assertj.core.util.Arrays.prepend;
import static org.assertj.core.util.Arrays.sizeOf;
import static org.assertj.core.util.IterableUtil.isNullOrEmpty;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Lists.newArrayList;
import static org.assertj.core.util.Preconditions.checkArgument;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.assertj.core.api.AssertionInfo;
import org.assertj.core.api.Condition;
import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.core.data.Index;
import org.assertj.core.error.AssertionErrorCreator;
import org.assertj.core.util.ArrayWrapperList;

/// Stateless assertions for object and primitive arrays, shared by the array asserts.
///
/// Assertions comparing array elements take the [ComparisonStrategy] to use.
/// It trades off performance for DRY.
///
/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Nicolas François
/// @author Florent Biville
public final class ArrayElementsAssertions {

  private ArrayElementsAssertions() {}

  /**
   * Verifies that the given value is an array.
   *
   * @param info assertion information
   * @param array the value to verify
   */
  public static void assertIsArray(AssertionInfo info, Object array) {
    if (!isArray(array)) throw AssertionErrorCreator.instance().assertionError(info, shouldBeAnArray(array));
  }

  public static void assertNullOrEmpty(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object array) {
    if (array != null && !isArrayEmpty(array)) throw assertionErrorCreator.assertionError(info, shouldBeNullOrEmpty(array));
  }

  public static void assertEmpty(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object array) {
    assertNotNull(info, array);
    if (!isArrayEmpty(array)) throw assertionErrorCreator.assertionError(info, shouldBeEmpty(array));
  }

  public static void assertHasSize(AssertionInfo info, Object array, int expectedSize) {
    assertNotNull(info, array);
    int sizeOfActual = sizeOf(array);
    checkSizes(array, sizeOfActual, expectedSize, info);
  }

  public static void assertHasSizeGreaterThan(AssertionInfo info, Object array, int boundary) {
    assertNotNull(info, array);
    int sizeOfActual = sizeOf(array);
    checkSizeGreaterThan(array, boundary, sizeOfActual, info);
  }

  public static void assertHasSizeGreaterThanOrEqualTo(AssertionInfo info, Object array, int boundary) {
    assertNotNull(info, array);
    int sizeOfActual = sizeOf(array);
    checkSizeGreaterThanOrEqualTo(array, boundary, sizeOfActual, info);
  }

  public static void assertHasSizeLessThan(AssertionInfo info, Object array, int boundary) {
    assertNotNull(info, array);
    int sizeOfActual = sizeOf(array);
    checkSizeLessThan(array, boundary, sizeOfActual, info);
  }

  public static void assertHasSizeLessThanOrEqualTo(AssertionInfo info, Object array, int expectedSize) {
    assertNotNull(info, array);
    int sizeOfActual = sizeOf(array);
    checkSizeLessThanOrEqualTo(array, expectedSize, sizeOfActual, info);
  }

  public static void assertHasSizeBetween(AssertionInfo info, Object array, int lowerBoundary, int higherBoundary) {
    assertNotNull(info, array);
    int sizeOfActual = sizeOf(array);
    checkSizeBetween(array, lowerBoundary, higherBoundary, sizeOfActual, info);
  }

  public static void assertHasSameSizeAs(AssertionInfo info, Object array, Iterable<?> other) {
    assertNotNull(info, array);
    hasSameSizeAsCheck(info, array, other, sizeOf(array));
  }

  /**
   * Verifies that two arrays have the same size.
   *
   * @param info assertion information
   * @param array the actual array
   * @param other the array to compare with
   */
  public static void assertHasSameSizeAs(AssertionInfo info, Object array, Object other) {
    assertNotNull(info, array);
    assertIsArray(info, array);
    assertIsArray(info, other);
    hasSameSizeAsCheck(info, array, other, sizeOf(array));
  }

  /**
   * Verifies that the actual array contains the given values.
   *
   * @param info assertion information
   * @param assertionErrorCreator assertionError handler
   * @param comparisonStrategy the strategy used to compare the array elements
   * @param actual the actual array
   * @param values the expected values
   */
  public static void assertContains(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                    ComparisonStrategy comparisonStrategy, Object actual, Object values) {
    if (commonChecks(info, assertionErrorCreator, actual, values)) return;
    Set<Object> notFound = new LinkedHashSet<>();
    int valueCount = sizeOf(values);
    for (int i = 0; i < valueCount; i++) {
      Object value = Array.get(values, i);
      if (!arrayContains(comparisonStrategy, actual, value)) notFound.add(value);
    }
    if (!notFound.isEmpty())
      throw assertionErrorCreator.assertionError(info, shouldContain(actual, values, notFound, comparisonStrategy));
  }

  public static void assertContainsAll(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                       ComparisonStrategy comparisonStrategy, Object array,
                                       Iterable<?> iterable) {
    if (iterable == null) throw iterableToLookForIsNull();
    assertNotNull(info, array);
    Object[] values = newArrayList(iterable).toArray();
    Set<Object> notFound = new LinkedHashSet<>();
    for (Object value : values) {
      if (!arrayContains(comparisonStrategy, array, value)) notFound.add(value);
    }
    if (!notFound.isEmpty())
      throw assertionErrorCreator.assertionError(info, shouldContain(array, values, notFound, comparisonStrategy));
  }

  public static void assertContains(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                    ComparisonStrategy comparisonStrategy, Object array, Object value,
                                    Index index) {
    assertNotNull(info, array);
    assertNotEmpty(info, assertionErrorCreator, array);
    checkIndexValueIsValid(index, sizeOf(array) - 1);
    Object actualElement = Array.get(array, index.value);
    if (!areEqual(comparisonStrategy, actualElement, value))
      throw assertionErrorCreator.assertionError(info, shouldContainAtIndex(array, value, index, Array.get(array, index.value),
                                                                            comparisonStrategy));
  }

  public static void assertNotEmpty(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object array) {
    assertNotNull(info, array);
    if (isArrayEmpty(array)) throw assertionErrorCreator.assertionError(info, shouldNotBeEmpty());
  }

  public static void assertDoesNotContain(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                          ComparisonStrategy comparisonStrategy, Object array, Object value,
                                          Index index) {
    assertNotNull(info, array);
    checkIndexValueIsValid(index, Integer.MAX_VALUE);
    if (index.value >= sizeOf(array)) return;
    if (areEqual(comparisonStrategy, Array.get(array, index.value), value))
      throw assertionErrorCreator.assertionError(info, shouldNotContainAtIndex(array, value, index, comparisonStrategy));
  }

  public static void assertContainsOnly(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                        ComparisonStrategy comparisonStrategy, Object actual, Object values) {
    if (commonChecks(info, assertionErrorCreator, actual, values)) return;
    List<Object> notExpected = asList(actual);
    List<Object> notFound = asList(values);

    for (Object value : asList(values)) {
      if (iterableContains(comparisonStrategy, notExpected, value)) {
        iterableRemoves(comparisonStrategy, notExpected, value);
        iterableRemoves(comparisonStrategy, notFound, value);
      }
    }

    if (!notExpected.isEmpty() || !notFound.isEmpty()) {
      throw assertionErrorCreator.assertionError(info, shouldContainOnly(actual, values,
                                                                         notFound, notExpected,
                                                                         comparisonStrategy));
    }
  }

  public static void assertContainsOnlyNulls(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object[] actual) {
    assertNotNull(info, actual);
    // empty => no null elements => assertionError
    if (actual.length == 0) throw assertionErrorCreator.assertionError(info, shouldContainOnlyNulls(actual));
    // look for any non null elements
    List<Object> nonNullElements = new ArrayList<>();
    for (Object element : actual) {
      if (element != null) nonNullElements.add(element);
    }
    if (!nonNullElements.isEmpty())
      throw assertionErrorCreator.assertionError(info, shouldContainOnlyNulls(actual, nonNullElements));
  }

  public static void assertContainsExactly(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                           ComparisonStrategy comparisonStrategy, Object actual,
                                           Object values) {
    if (commonChecks(info, assertionErrorCreator, actual, values)) return;
    assertIsArray(info, actual);
    assertIsArray(info, values);

    // fast path: O(n) when passing, the diff below is quadratic
    if (haveSameElementsInSameOrder(comparisonStrategy, actual, values)) return;

    List<Object> actualAsList = asList(actual);
    IterableDiff<?> diff = IterableDiff.diff(actualAsList, asList(values), comparisonStrategy);
    if (!diff.differencesFound()) {
      // actual and values have the same elements but are they in the same order ?
      int arrayLength = sizeOf(actual);
      for (int i = 0; i < arrayLength; i++) {
        Object actualElement = Array.get(actual, i);
        Object expectedElement = Array.get(values, i);
        if (!areEqual(comparisonStrategy, actualElement, expectedElement))
          throw assertionErrorCreator.assertionError(info,
                                                     elementsDifferAtIndex(actualElement, expectedElement, i,
                                                                           comparisonStrategy),
                                                     asList(actual), asList(values));
      }
      return;
    }
    throw assertionErrorCreator.assertionError(info,
                                               shouldContainExactly(actual, asList(values), diff.missing, diff.unexpected,
                                                                    comparisonStrategy),
                                               asList(actual), asList(values));
  }

  private static boolean haveSameElementsInSameOrder(ComparisonStrategy comparisonStrategy, Object actual, Object values) {
    int length = sizeOf(actual);
    if (length != sizeOf(values)) return false;
    for (int i = 0; i < length; i++) {
      if (!areEqual(comparisonStrategy, Array.get(actual, i), Array.get(values, i))) return false;
    }
    return true;
  }

  public static void assertContainsExactlyInAnyOrder(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                     ComparisonStrategy comparisonStrategy, Object actual,
                                                     Object values) {
    if (commonChecks(info, assertionErrorCreator, actual, values)) return;
    List<Object> notExpected = asList(actual);
    List<Object> notFound = asList(values);

    for (Object value : asList(values)) {
      if (iterableContains(comparisonStrategy, notExpected, value)) {
        iterablesRemoveFirst(comparisonStrategy, notExpected, value);
        iterablesRemoveFirst(comparisonStrategy, notFound, value);
      }
    }

    if (notExpected.isEmpty() && notFound.isEmpty()) return;

    throw assertionErrorCreator.assertionError(info, shouldContainExactlyInAnyOrder(actual, values, notFound, notExpected,
                                                                                    comparisonStrategy));
  }

  public static void assertContainsOnlyOnce(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                            ComparisonStrategy comparisonStrategy, Object actual,
                                            Object values) {
    if (commonChecks(info, assertionErrorCreator, actual, values))
      return;
    Iterable<?> actualDuplicates = comparisonStrategy.duplicatesFrom(asList(actual));
    Set<Object> notFound = new LinkedHashSet<>();
    Set<Object> notOnlyOnce = new LinkedHashSet<>();
    for (Object expectedElement : asList(values)) {
      if (!arrayContains(comparisonStrategy, actual, expectedElement)) {
        notFound.add(expectedElement);
      } else if (iterableContains(comparisonStrategy, actualDuplicates, expectedElement)) {
        notOnlyOnce.add(expectedElement);
      }
    }
    if (!notFound.isEmpty() || !notOnlyOnce.isEmpty())
      throw assertionErrorCreator.assertionError(info, shouldContainsOnlyOnce(actual, values, notFound, notOnlyOnce,
                                                                              comparisonStrategy));
    // assertion succeeded
  }

  private static boolean iterableContains(ComparisonStrategy comparisonStrategy, Iterable<?> actual, Object value) {
    return comparisonStrategy.iterableContains(actual, value);
  }

  private static void iterablesRemoveFirst(ComparisonStrategy comparisonStrategy, Collection<?> actual, Object value) {
    comparisonStrategy.iterablesRemoveFirst(actual, value);
  }

  private static void iterableRemoves(ComparisonStrategy comparisonStrategy, Collection<?> actual, Object value) {
    comparisonStrategy.iterableRemoves(actual, value);
  }

  public static void assertContainsSequence(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                            ComparisonStrategy comparisonStrategy, Object actual,
                                            Object sequence) {
    if (commonChecks(info, assertionErrorCreator, actual, sequence)) return;
    // look for given sequence, stop check when there are not enough elements remaining in actual to contain sequence
    int lastIndexWhereSequenceCanBeFound = sizeOf(actual) - sizeOf(sequence);
    for (int actualIndex = 0; actualIndex <= lastIndexWhereSequenceCanBeFound; actualIndex++) {
      if (containsSequenceAtGivenIndex(comparisonStrategy, actualIndex, actual, sequence)) return;
    }
    throw assertionErrorCreator.assertionError(info, shouldContainSequence(actual, sequence, comparisonStrategy));
  }

  public static void assertDoesNotContainSequence(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                  ComparisonStrategy comparisonStrategy, Object actual,
                                                  Object sequence) {
    if (commonChecks(info, assertionErrorCreator, actual, sequence)) return;

    // look for given sequence, stop check when there are not enough elements remaining in actual to contain sequence
    int lastIndexWhereSequenceCanBeFound = sizeOf(actual) - sizeOf(sequence);
    for (int actualIndex = 0; actualIndex <= lastIndexWhereSequenceCanBeFound; actualIndex++) {
      if (containsSequenceAtGivenIndex(comparisonStrategy, actualIndex, actual, sequence)) {
        throw assertionErrorCreator.assertionError(info,
                                                   shouldNotContainSequence(actual, sequence, actualIndex, comparisonStrategy));
      }
    }
  }

  /**
   * Return true if actualArray contains exactly the given sequence at given starting index, false otherwise.
   *
   * @param comparisonStrategy the strategy used to compare the array elements
   * @param actualStartIndex the index to start looking for sequence in actualArray
   * @param actualArray the actual array to search sequence in
   * @param sequence the sequence to look for
   * @return true if actualArray contains exactly the given sequence at given starting index, false otherwise.
   */
  private static boolean containsSequenceAtGivenIndex(ComparisonStrategy comparisonStrategy, int actualStartIndex,
                                                      Object actualArray, Object sequence) {
    int sequenceSize = sizeOf(sequence);
    for (int i = 0; i < sequenceSize; i++) {
      if (areEqual(comparisonStrategy, Array.get(sequence, i), Array.get(actualArray, i + actualStartIndex))) continue;
      return false;
    }
    return true;
  }

  public static void assertContainsSubsequence(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                               ComparisonStrategy comparisonStrategy, Object actual,
                                               Object subsequence) {
    if (commonChecks(info, assertionErrorCreator, actual, subsequence)) return;

    int sizeOfActual = sizeOf(actual);
    int sizeOfSubsequence = sizeOf(subsequence);
    if (sizeOfActual < sizeOfSubsequence) {
      throw assertionErrorCreator.assertionError(info,
                                                 actualDoesNotHaveEnoughElementsToContainSubsequence(actual, subsequence));
    }
    int actualIndex = 0;
    int subsequenceIndex = 0;
    while (actualIndex < sizeOfActual && subsequenceIndex < sizeOfSubsequence) {
      if (areEqual(comparisonStrategy, Array.get(actual, actualIndex), Array.get(subsequence, subsequenceIndex))) {
        subsequenceIndex++;
      }
      actualIndex++;
    }
    if (subsequenceIndex < sizeOfSubsequence) { // only subsequenceIndex subsequence elements were found
      throw assertionErrorCreator.assertionError(info, shouldContainSubsequence(actual, subsequence, subsequenceIndex,
                                                                                comparisonStrategy));
    }
  }

  public static void assertHasOnlyElementsOfTypes(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object actual,
                                                  Class<?>[] expectedTypes) {
    checkIsNotNull(expectedTypes);
    assertNotNull(info, actual);

    List<Object> nonMatchingElements = newArrayList();
    for (Object value : asList(actual)) {
      boolean matching = false;
      for (Class<?> expectedType : expectedTypes) {
        if (expectedType.isInstance(value)) matching = true;
      }
      if (!matching) nonMatchingElements.add(value);
    }

    if (!nonMatchingElements.isEmpty()) {
      throw assertionErrorCreator.assertionError(info,
                                                 shouldOnlyHaveElementsOfTypes(actual, expectedTypes, nonMatchingElements));
    }
  }

  public static void assertDoesNotContainSubsequence(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                     ComparisonStrategy comparisonStrategy, Object actual,
                                                     Object subsequence) {
    if (commonChecks(info, assertionErrorCreator, actual, subsequence)) return;

    int sizeOfActual = sizeOf(actual);
    int sizeOfSubsequence = sizeOf(subsequence);
    // look for given subsequence, stop check when there is not enough elements remaining in actual to contain
    // subsequence
    int lastIndexWhereEndOfSubsequenceCanBeFound = sizeOfActual - sizeOfSubsequence;

    int actualIndex = 0;
    int subsequenceIndex = 0;
    int subsequenceStartIndex = 0;

    while (actualIndex <= lastIndexWhereEndOfSubsequenceCanBeFound && subsequenceIndex < sizeOfSubsequence) {
      if (areEqual(comparisonStrategy, Array.get(actual, actualIndex), Array.get(subsequence, subsequenceIndex))) {
        if (subsequenceIndex == 0) {
          subsequenceStartIndex = actualIndex;
        }
        subsequenceIndex++;
        lastIndexWhereEndOfSubsequenceCanBeFound++;
      }
      actualIndex++;

      if (subsequenceIndex == sizeOfSubsequence) {
        throw assertionErrorCreator.assertionError(info, shouldNotContainSubsequence(actual, subsequence, comparisonStrategy,
                                                                                     subsequenceStartIndex));
      }
    }
  }

  private static boolean areEqual(ComparisonStrategy comparisonStrategy, Object actual, Object other) {
    return comparisonStrategy.areEqual(actual, other);
  }

  public static void assertDoesNotContain(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                          ComparisonStrategy comparisonStrategy, Object array, Object values) {
    checkIsNotNullAndNotEmpty(values);
    assertNotNull(info, array);
    Set<Object> found = new LinkedHashSet<>();
    int valuesSize = sizeOf(values);
    for (int i = 0; i < valuesSize; i++) {
      Object value = Array.get(values, i);
      if (arrayContains(comparisonStrategy, array, value)) found.add(value);
    }
    if (!found.isEmpty())
      throw assertionErrorCreator.assertionError(info, shouldNotContain(array, values, found, comparisonStrategy));
  }

  private static boolean arrayContains(ComparisonStrategy comparisonStrategy, Object array, Object value) {
    return comparisonStrategy.arrayContains(array, value);
  }

  public static void assertDoesNotHaveDuplicates(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                 ComparisonStrategy comparisonStrategy, Object array) {
    assertNotNull(info, array);
    ArrayWrapperList wrapped = wrap(array);
    Iterable<?> duplicates = comparisonStrategy.duplicatesFrom(wrapped);
    if (!isNullOrEmpty(duplicates))
      throw assertionErrorCreator.assertionError(info, shouldNotHaveDuplicates(array, duplicates, comparisonStrategy));
  }

  public static void assertStartsWith(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                      ComparisonStrategy comparisonStrategy, Object actual, Object sequence) {
    if (commonChecks(info, assertionErrorCreator, actual, sequence))
      return;
    int sequenceSize = sizeOf(sequence);
    int arraySize = sizeOf(actual);
    if (arraySize < sequenceSize)
      throw arrayDoesNotStartWithSequence(info, assertionErrorCreator, comparisonStrategy, actual, sequence);
    for (int i = 0; i < sequenceSize; i++) {
      if (!areEqual(comparisonStrategy, Array.get(sequence, i), Array.get(actual, i)))
        throw arrayDoesNotStartWithSequence(info, assertionErrorCreator, comparisonStrategy, actual, sequence);
    }
  }

  private static boolean commonChecks(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object actual,
                                      Object sequence) {
    checkNulls(info, actual, sequence);
    // if both actual and values are empty arrays, then assertion passes.
    if (isArrayEmpty(actual) && isArrayEmpty(sequence)) return true;
    failIfEmptySinceActualIsNotEmpty(info, assertionErrorCreator, actual, sequence);
    return false;

  }

  private static void checkNulls(AssertionInfo info, Object actual, Object sequence) {
    checkIsNotNull(sequence);
    assertNotNull(info, actual);
  }

  private static AssertionError arrayDoesNotStartWithSequence(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                              ComparisonStrategy comparisonStrategy,
                                                              Object array,
                                                              Object sequence) {
    return assertionErrorCreator.assertionError(info, shouldStartWith(array, sequence, comparisonStrategy));
  }

  public static void assertEndsWith(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                    ComparisonStrategy comparisonStrategy, Object actual, Object first,
                                    Object[] rest) {
    Object[] sequence = prepend(first, rest);
    assertEndsWith(info, assertionErrorCreator, comparisonStrategy, actual, sequence);
  }

  public static void assertEndsWith(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                    ComparisonStrategy comparisonStrategy, Object actual, Object sequence) {
    checkNulls(info, actual, sequence);
    int sequenceSize = sizeOf(sequence);
    int arraySize = sizeOf(actual);
    if (arraySize < sequenceSize)
      throw arrayDoesNotEndWithSequence(info, assertionErrorCreator, comparisonStrategy, actual, sequence);
    for (int i = 0; i < sequenceSize; i++) {
      int sequenceIndex = sequenceSize - (i + 1);
      int arrayIndex = arraySize - (i + 1);
      if (!areEqual(comparisonStrategy, Array.get(sequence, sequenceIndex), Array.get(actual, arrayIndex)))
        throw arrayDoesNotEndWithSequence(info, assertionErrorCreator, comparisonStrategy, actual, sequence);
    }
  }

  /**
   * Verifies that the actual array is a subset of the given values.
   *
   * @param info assertion information
   * @param assertionErrorCreator assertionError handler
   * @param comparisonStrategy the strategy used to compare the array elements
   * @param actual the actual array
   * @param values the values that may be present
   */
  public static void assertIsSubsetOf(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                      ComparisonStrategy comparisonStrategy, Object actual,
                                      Iterable<?> values) {
    assertNotNull(info, actual);
    checkIterableIsNotNull(values);
    List<Object> extra = newArrayList();
    int sizeOfActual = sizeOf(actual);
    for (int i = 0; i < sizeOfActual; i++) {
      Object actualElement = Array.get(actual, i);
      if (!iterableContains(comparisonStrategy, values, actualElement)) {
        extra.add(actualElement);
      }
    }
    if (!extra.isEmpty()) {
      throw assertionErrorCreator.assertionError(info, shouldBeSubsetOf(actual, values, extra, comparisonStrategy));
    }
  }

  public static void assertContainsNull(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                        ComparisonStrategy comparisonStrategy, Object array) {
    assertNotNull(info, array);
    if (!arrayContains(comparisonStrategy, array, null))
      throw assertionErrorCreator.assertionError(info, shouldContainNull(array));
  }

  public static void assertDoesNotContainNull(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                              ComparisonStrategy comparisonStrategy, Object array) {
    assertNotNull(info, array);
    if (arrayContains(comparisonStrategy, array, null))
      throw assertionErrorCreator.assertionError(info, shouldNotContainNull(array));
  }

  /**
   * Verifies that all array elements satisfy the given condition.
   *
   * @param <E> the element type
   * @param info assertion information
   * @param assertionErrorCreator assertionError handler
   * @param array the actual array
   * @param condition the condition to satisfy
   */
  public static <E> void assertAre(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object array,
                                   Condition<E> condition) {
    List<E> notMatchingCondition = getElementsNotMatchingCondition(info, assertionErrorCreator, array, condition);
    if (!notMatchingCondition.isEmpty())
      throw assertionErrorCreator.assertionError(info, elementsShouldBe(array, notMatchingCondition, condition));
  }

  /**
   * Verifies that no array element satisfies the given condition.
   *
   * @param <E> the element type
   * @param info assertion information
   * @param assertionErrorCreator assertionError handler
   * @param array the actual array
   * @param condition the condition not to satisfy
   */
  public static <E> void assertAreNot(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object array,
                                      Condition<E> condition) {
    List<E> matchingElements = getElementsMatchingCondition(info, assertionErrorCreator, array, condition);
    if (!matchingElements.isEmpty())
      throw assertionErrorCreator.assertionError(info, elementsShouldNotBe(array, matchingElements, condition));
  }

  /**
   * Verifies that all array elements have the given condition.
   *
   * @param <E> the element type
   * @param info assertion information
   * @param assertionErrorCreator assertionError handler
   * @param array the actual array
   * @param condition the condition to have
   */
  public static <E> void assertHave(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object array,
                                    Condition<E> condition) {
    List<E> notMatchingCondition = getElementsNotMatchingCondition(info, assertionErrorCreator, array, condition);
    if (!notMatchingCondition.isEmpty())
      throw assertionErrorCreator.assertionError(info, elementsShouldHave(array, notMatchingCondition, condition));
  }

  /**
   * Verifies that no array element has the given condition.
   *
   * @param <E> the element type
   * @param info assertion information
   * @param assertionErrorCreator assertionError handler
   * @param array the actual array
   * @param condition the condition not to have
   */
  public static <E> void assertHaveNot(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object array,
                                       Condition<E> condition) {
    List<E> matchingElements = getElementsMatchingCondition(info, assertionErrorCreator, array, condition);
    if (!matchingElements.isEmpty())
      throw assertionErrorCreator.assertionError(info, elementsShouldNotHave(array, matchingElements, condition));
  }

  /**
   * Verifies that at least the given number of elements satisfy the condition.
   *
   * @param <E> the element type
   * @param info assertion information
   * @param assertionErrorCreator assertionError handler
   * @param array the actual array
   * @param times the minimum number of matches
   * @param condition the condition to satisfy
   */
  public static <E> void assertAreAtLeast(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object array,
                                          int times, Condition<E> condition) {
    List<E> matchingElements = getElementsMatchingCondition(info, assertionErrorCreator, array, condition);
    if (matchingElements.size() < times)
      throw assertionErrorCreator.assertionError(info, elementsShouldBeAtLeast(array, times, condition));
  }

  /**
   * Verifies that at most the given number of elements satisfy the condition.
   *
   * @param <E> the element type
   * @param info assertion information
   * @param assertionErrorCreator assertionError handler
   * @param array the actual array
   * @param times the maximum number of matches
   * @param condition the condition to satisfy
   */
  public static <E> void assertAreAtMost(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object array,
                                         int times, Condition<E> condition) {
    List<E> matchingElements = getElementsMatchingCondition(info, assertionErrorCreator, array, condition);
    if (matchingElements.size() > times)
      throw assertionErrorCreator.assertionError(info, elementsShouldBeAtMost(array, times, condition));
  }

  /**
   * Verifies that exactly the given number of elements satisfy the condition.
   *
   * @param <E> the element type
   * @param info assertion information
   * @param assertionErrorCreator assertionError handler
   * @param array the actual array
   * @param times the expected number of matches
   * @param condition the condition to satisfy
   */
  public static <E> void assertAreExactly(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object array,
                                          int times, Condition<E> condition) {
    List<E> matchingElements = getElementsMatchingCondition(info, assertionErrorCreator, array, condition);
    if (matchingElements.size() != times)
      throw assertionErrorCreator.assertionError(info, elementsShouldBeExactly(array, times, condition));
  }

  /**
   * Verifies that at least the given number of elements have the condition.
   *
   * @param <E> the element type
   * @param info assertion information
   * @param assertionErrorCreator assertionError handler
   * @param array the actual array
   * @param times the minimum number of matches
   * @param condition the condition to have
   */
  public static <E> void assertHaveAtLeast(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object array,
                                           int times, Condition<E> condition) {
    List<E> matchingElements = getElementsMatchingCondition(info, assertionErrorCreator, array, condition);
    if (matchingElements.size() < times)
      throw assertionErrorCreator.assertionError(info, elementsShouldHaveAtLeast(array, times, condition));

  }

  /**
   * Verifies that at most the given number of elements have the condition.
   *
   * @param <E> the element type
   * @param info assertion information
   * @param assertionErrorCreator assertionError handler
   * @param array the actual array
   * @param times the maximum number of matches
   * @param condition the condition to have
   */
  public static <E> void assertHaveAtMost(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object array,
                                          int times, Condition<E> condition) {
    List<E> matchingElements = getElementsMatchingCondition(info, assertionErrorCreator, array, condition);
    if (matchingElements.size() > times)
      throw assertionErrorCreator.assertionError(info, elementsShouldHaveAtMost(array, times, condition));

  }

  /**
   * Verifies that exactly the given number of elements have the condition.
   *
   * @param <E> the element type
   * @param info assertion information
   * @param assertionErrorCreator assertionError handler
   * @param array the actual array
   * @param times the expected number of matches
   * @param condition the condition to have
   */
  public static <E> void assertHaveExactly(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object array,
                                           int times, Condition<E> condition) {
    List<E> matchingElements = getElementsMatchingCondition(info, assertionErrorCreator, array, condition);
    if (matchingElements.size() != times)
      throw assertionErrorCreator.assertionError(info, elementsShouldHaveExactly(array, times, condition));
  }

  /**
   * Verifies that the actual array contains at least one of the given values.
   *
   * @param info assertion information
   * @param assertionErrorCreator assertionError handler
   * @param comparisonStrategy the strategy used to compare the array elements
   * @param actual the actual array
   * @param values the values of which at least one is expected
   */
  public static void assertContainsAnyOf(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                         ComparisonStrategy comparisonStrategy, Object actual, Object values) {
    if (commonChecks(info, assertionErrorCreator, actual, values)) return;
    assertIsArray(info, actual);
    assertIsArray(info, values);

    List<Object> valuesToSearchFor = asList(values);
    for (Object element : asList(actual)) {
      if (iterableContains(comparisonStrategy, valuesToSearchFor, element)) return;
    }
    throw assertionErrorCreator.assertionError(info, shouldContainAnyOf(actual, values, comparisonStrategy));

  }

  private static <E> List<E> getElementsMatchingCondition(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                          Object array,
                                                          Condition<E> condition) {
    return filterElements(info, assertionErrorCreator, array, condition, false);
  }

  private static <E> List<E> getElementsNotMatchingCondition(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                             Object array, Condition<E> condition) {
    return filterElements(info, assertionErrorCreator, array, condition, true);
  }

  @SuppressWarnings("unchecked")
  private static <E> List<E> filterElements(AssertionInfo info, AssertionErrorCreator assertionErrorCreator, Object array,
                                            Condition<E> condition, boolean negateCondition) throws AssertionError {
    assertNotNull(info, array);
    checkConditionIsNotNull(condition);
    try {
      List<E> filteredElements = new LinkedList<>();
      int arraySize = sizeOf(array);
      for (int i = 0; i < arraySize; i++) {
        E element = (E) Array.get(array, i);
        if (negateCondition != condition.matches(element)) filteredElements.add(element);
      }
      return filteredElements;
    } catch (ClassCastException e) {
      throw assertionErrorCreator.assertionError(info, shouldBeSameGenericBetweenIterableAndCondition(array, condition));
    }
  }

  public static void assertIsSorted(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                    ComparisonStrategy comparisonStrategy, Object array) {
    assertNotNull(info, array);
    if (comparisonStrategy instanceof ComparatorBasedComparisonStrategy strategy) {
      // instead of comparing array elements with their natural comparator, use the one set by client.
      Comparator<?> comparator = strategy.getComparator();
      assertIsSortedAccordingToComparator(info, assertionErrorCreator, array, comparator);
      return;
    }
    // empty arrays are considered sorted even if component type is not sortable.
    if (sizeOf(array) == 0) return;
    assertThatArrayComponentTypeIsSortable(info, assertionErrorCreator, array);
    try {
      // sorted assertion is only relevant if array elements are Comparable
      // => we should be able to build a Comparable array
      Comparable<Object>[] comparableArray = arrayOfComparableItems(array);
      // array with 0 or 1 element are considered sorted.
      if (comparableArray.length <= 1) return;
      for (int i = 0; i < comparableArray.length - 1; i++) {
        // array is sorted in ascending order iif element i is less or equal than element i+1
        if (comparableArray[i].compareTo(comparableArray[i + 1]) > 0)
          throw assertionErrorCreator.assertionError(info, shouldBeSorted(i, array));
      }
    } catch (ClassCastException e) {
      // elements are either not Comparable or not mutually Comparable (e.g. array with String and Integer)
      throw assertionErrorCreator.assertionError(info, shouldHaveMutuallyComparableElements(array));
    }
  }

  // is static to avoid "generify" Arrays
  public static <T> void assertIsSortedAccordingToComparator(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                             Object array,
                                                             Comparator<T> comparator) {
    assertNotNull(info, array);
    requireNonNull(comparator, "The given comparator should not be null");
    try {
      List<T> arrayAsList = asList(array);
      // empty arrays are considered sorted even if comparator can't be applied to <T>.
      if (arrayAsList.isEmpty()) return;
      if (arrayAsList.size() == 1) {
        // call compare to see if unique element is compatible with comparator.
        comparator.compare(arrayAsList.get(0), arrayAsList.get(0));
        return;
      }
      for (int i = 0; i < arrayAsList.size() - 1; i++) {
        // array is sorted in comparator defined order iif element i is less or equal than element i+1
        if (comparator.compare(arrayAsList.get(i), arrayAsList.get(i + 1)) > 0)
          throw assertionErrorCreator.assertionError(info, shouldBeSortedAccordingToGivenComparator(i, array, comparator));
      }
    } catch (ClassCastException e) {
      throw assertionErrorCreator.assertionError(info,
                                                 shouldHaveComparableElementsAccordingToGivenComparator(array, comparator));
    }
  }

  @SuppressWarnings("unchecked")
  private static <T> List<T> asList(Object array) {
    if (array == null) return null;
    checkArgument(isArray(array), "The object should be an array");
    int length = getLength(array);
    List<T> list = new ArrayList<>(length);
    for (int i = 0; i < length; i++) {
      list.add((T) Array.get(array, i));
    }
    return list;
  }

  @SuppressWarnings("unchecked")
  private static Comparable<Object>[] arrayOfComparableItems(Object array) {
    ArrayWrapperList arrayWrapperList = wrap(array);
    Comparable<Object>[] arrayOfComparableItems = new Comparable[arrayWrapperList.size()];
    for (int i = 0; i < arrayWrapperList.size(); i++) {
      arrayOfComparableItems[i] = (Comparable<Object>) arrayWrapperList.get(i);
    }
    return arrayOfComparableItems;
  }

  private static void assertThatArrayComponentTypeIsSortable(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                             Object array) {
    ArrayWrapperList arrayAsList = wrap(array);
    Class<?> arrayComponentType = arrayAsList.getComponentType();
    if (arrayComponentType.isPrimitive()) return;
    if (!Comparable.class.isAssignableFrom(arrayComponentType))
      throw assertionErrorCreator.assertionError(info, shouldHaveMutuallyComparableElements(array));
  }

  private static void checkIsNotNullAndNotEmpty(Object values) {
    checkIsNotNull(values);
    if (isArrayEmpty(values)) throw arrayOfValuesToLookForIsEmpty();
  }

  private static void checkIsNotNull(Object values) {
    if (values == null) throw arrayOfValuesToLookForIsNull();
  }

  private static AssertionError arrayDoesNotEndWithSequence(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                            ComparisonStrategy comparisonStrategy,
                                                            Object array,
                                                            Object sequence) {
    return assertionErrorCreator.assertionError(info, shouldEndWith(array, sequence, comparisonStrategy));
  }

  private static void failIfEmptySinceActualIsNotEmpty(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                       Object actual,
                                                       Object values) {
    if (isArrayEmpty(values)) throw assertionErrorCreator.assertionError(info, actualIsNotEmpty(actual));
  }

  public static <T> void assertDoesNotContainAnyElementsOf(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                           ComparisonStrategy comparisonStrategy,
                                                           Object[] actual, Iterable<? extends T> iterable) {
    CommonValidations.checkIsNotNullAndNotEmpty(iterable);
    List<T> values = newArrayList(iterable);
    assertDoesNotContain(info, assertionErrorCreator, comparisonStrategy, actual, values.toArray());
  }

  public static void assertHasAtLeastOneElementOfType(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                      Object[] actual, Class<?> type) {
    assertNotNull(info, actual);
    for (Object element : actual) {
      if (type.isInstance(element)) return;
    }
    throw assertionErrorCreator.assertionError(info, shouldHaveAtLeastOneElementOfType(actual, type));
  }

  public static void assertHasOnlyElementsOfType(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                 Object[] actual, Class<?> type) {
    assertNotNull(info, actual);
    for (Object element : actual) {
      if (!type.isInstance(element)) {
        throw assertionErrorCreator.assertionError(info, shouldHaveOnlyElementsOfType(actual, type,
                                                                                      element == null ? null
                                                                                          : element.getClass()));
      }
    }
  }

  public static void assertHasExactlyElementsOfTypes(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                     Object[] actual, Class<?>... expectedTypes) {
    assertNotNull(info, actual);
    List<Class<?>> actualTypeList = Stream.of(actual).map(Object::getClass).collect(toList());
    IterableDiff<Class<?>> typesDiff = IterableDiff.diff(actualTypeList, list(expectedTypes));
    if (typesDiff.differencesFound()) {
      throw assertionErrorCreator.assertionError(info, shouldHaveTypes(actual, list(expectedTypes), typesDiff.missing,
                                                                       typesDiff.unexpected));
    }
    // actual elements have the expected types but are they in the correct order?
    for (int i = 0; i < actual.length; i++) {
      if (!java.util.Objects.equals(actual[i].getClass(), expectedTypes[i])) {
        throw assertionErrorCreator.assertionError(info, elementsTypesDifferAtIndex(actual[i], expectedTypes[i], i));
      }
    }
  }

  public static void assertDoesNotHaveAnyElementsOfTypes(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                         Object[] actual, Class<?>... unexpectedTypes) {
    assertNotNull(info, actual);
    Map<Class<?>, List<Object>> nonMatchingElementsByType = new LinkedHashMap<>();
    for (Object element : actual) {
      for (Class<?> type : unexpectedTypes) {
        if (type.isInstance(element)) nonMatchingElementsByType.computeIfAbsent(type, key -> new ArrayList<>()).add(element);
      }
    }
    if (!nonMatchingElementsByType.isEmpty()) {
      throw assertionErrorCreator.assertionError(info, shouldNotHaveAnyElementsOfTypes(actual, unexpectedTypes,
                                                                                       nonMatchingElementsByType));
    }
  }

  /// Immutable difference between two iterables, computed with a [ComparisonStrategy].
  ///
  /// @param <T> the type of element to compare.
  private static final class IterableDiff<T> {

    private final ComparisonStrategy comparisonStrategy;

    List<T> unexpected;
    List<T> missing;

    private IterableDiff(Iterable<T> actual, Iterable<T> expected, ComparisonStrategy comparisonStrategy) {
      this.comparisonStrategy = comparisonStrategy;
      // return the elements in actual that are not in expected: actual - expected
      this.unexpected = unexpectedActualElements(actual, expected);
      // return the elements in expected that are not in actual: expected - actual
      this.missing = missingActualElements(actual, expected);
    }

    static <T> IterableDiff<T> diff(Iterable<T> actual, Iterable<T> expected, ComparisonStrategy comparisonStrategy) {
      return new IterableDiff<>(actual, expected, comparisonStrategy);
    }

    static <T> IterableDiff<T> diff(Iterable<T> actual, Iterable<T> expected) {
      return diff(actual, expected, StandardComparisonStrategy.instance());
    }

    boolean differencesFound() {
      return !unexpected.isEmpty() || !missing.isEmpty();
    }

    /// Returns the list of elements in the first iterable that are not in the second, i.e. first - second
    ///
    /// @param actual the list we want to subtract from
    /// @param expected the list to subtract
    /// @return the list of elements in the first iterable that are not in the second, i.e. first - second
    private List<T> unexpectedActualElements(Iterable<T> actual, Iterable<T> expected) {
      List<T> missingInFirst = new ArrayList<>();
      // use a copy to deal correctly with potential duplicates
      List<T> copyOfExpected = newArrayList(expected);
      for (T elementInActual : actual) {
        if (isActualElementInExpected(elementInActual, copyOfExpected)) {
          // remove the element otherwise a duplicate would be found in the case if there is one in actual
          iterablesRemoveFirst(copyOfExpected, elementInActual);
        } else {
          missingInFirst.add(elementInActual);
        }
      }
      return unmodifiableList(missingInFirst);
    }

    private boolean isActualElementInExpected(T elementInActual, List<T> copyOfExpected) {
      // the order of comparisonStrategy.areEqual is important if element comparison is not symmetrical, we must compare actual to
      // expected but not expected to actual, for ex recursive comparison where:
      // - actual element is PersonDto, expected a list of Person
      // - Person has more fields than PersonDto => comparing PersonDto to Person is ok as it looks at PersonDto fields only,
      // --- the opposite always fails as the reference fields are Person fields and PersonDto does not have all of them.
      return copyOfExpected.stream().anyMatch(expectedElement -> comparisonStrategy.areEqual(elementInActual, expectedElement));
    }

    private List<T> missingActualElements(Iterable<T> actual, Iterable<T> expected) {
      List<T> missingInExpected = new ArrayList<>();
      // use a copy to deal correctly with potential duplicates
      List<T> copyOfActual = newArrayList(actual);
      for (T expectedElement : expected) {
        if (iterableContains(copyOfActual, expectedElement)) {
          // remove the element otherwise a duplicate would be found in the case if there is one in actual
          iterablesRemoveFirst(copyOfActual, expectedElement);
        } else {
          missingInExpected.add(expectedElement);
        }
      }
      return unmodifiableList(missingInExpected);
    }

    private boolean iterableContains(Iterable<?> actual, T expectedElement) {
      return comparisonStrategy.iterableContains(actual, expectedElement);
    }

    private void iterablesRemoveFirst(Iterable<?> actual, T value) {
      comparisonStrategy.iterablesRemoveFirst(actual, value);
    }
  }

}
