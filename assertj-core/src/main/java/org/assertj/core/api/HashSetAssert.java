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
package org.assertj.core.api;

import static java.util.stream.Collectors.toCollection;
import static org.assertj.core.util.Streams.stream;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;

import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;

/// Assertion methods for [HashSet], honoring the hash code comparison.
///
/// The base goal is to follow [HashSet#contains(Object)] logic from Java -
/// as soon as `hashCode` of the element changes, [HashSet] doesn't recognize it anymore.
///
/// Methods checking all the elements (like [#areAtLeast(int, Condition)]) or methods requiring further
/// assertions on the elements anyway (like [#isSubsetOf(Iterable)]), behave as usual,
/// but e.g. [#contains(Object...)], [#doesNotContainSubsequence(Iterable)], etc.
/// honors the hash code comparison.
///
/// When more relaxed approach is needed, use [#skippingHashCodeComparison()] to start checking the actual
/// [java.util.Set] elements one by one, as for ordinary collections and iterables.
///
/// @author Mateusz Chrzonstowski
/// @param <ELEMENT> the type of elements stored in [HashSet].
public class HashSetAssert<ELEMENT>
    extends AbstractCollectionAssert<HashSetAssert<ELEMENT>, HashSet<? extends ELEMENT>, ELEMENT, ObjectAssert<ELEMENT>> {

  /// Creates a new hash set assertion.
  ///
  /// @param elements the actual elements to verify
  public HashSetAssert(HashSet<? extends ELEMENT> elements) {
    super(elements, HashSetAssert.class);
    usingComparisonStrategy(new InHashSetComparisonStrategy(actual));
  }

  /// Starts to check the actual [java.util.Set] elements one by one, skipping the hash code comparisons.
  /// Same as using [AbstractCollectionAssert].
  ///
  /// @return [AbstractCollectionAssert] which ignores hash code comparisons.
  public AbstractCollectionAssert<?, Collection<? extends ELEMENT>, ELEMENT, ObjectAssert<ELEMENT>> skippingHashCodeComparison() {
    CollectionAssert<ELEMENT> collectionAssert = new CollectionAssert<ELEMENT>(actual).withAssertionState(myself);
    // don't keep the hash set element comparison strategy as it is precisely what is skipped
    if (collectionAssert.getElementComparisonStrategy() instanceof InHashSetComparisonStrategy)
      collectionAssert.usingComparisonStrategy(StandardComparisonStrategy.instance());
    return collectionAssert;
  }

  @Override
  protected ObjectAssert<ELEMENT> toAssert(ELEMENT value) {
    return new ObjectAssert<>(value);
  }

  @Override
  protected HashSetAssert<ELEMENT> newAbstractIterableAssert(Iterable<? extends ELEMENT> iterable) {
    HashSet<ELEMENT> setPreservingTheOrder = stream(iterable).collect(toCollection(LinkedHashSet::new));
    return new HashSetAssert<>(setPreservingTheOrder);
  }

  @Override
  protected void assertIsSubsetOf(Iterable<? extends ELEMENT> values) {
    assertIsSubsetOf(values, StandardComparisonStrategy.instance());
  }

  private static class InHashSetComparisonStrategy extends StandardComparisonStrategy {
    private final HashSet<?> originalSet;

    InHashSetComparisonStrategy(HashSet<?> originalSet) {
      super();
      this.originalSet = originalSet;
    }

    @Override
    public boolean iterableContains(Iterable<?> iterable, Object value) {
      return originalSet.contains(value) && super.iterableContains(iterable, value);
    }

    @Override
    public boolean areEqual(Object actual, Object other) {
      return originalSet.contains(actual) && super.areEqual(actual, other);
    }

    @Override
    public String asText() {
      return "(elements were checked as in HashSet, as soon as their hashCode change, the HashSet won't find them anymore - use skippingHashCodeComparison to get a collection like comparison)";
    }

    @Override
    public String toString() {
      return asText();
    }
  }
}
