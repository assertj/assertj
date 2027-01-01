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

import static java.util.Arrays.asList;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.filter.Filters.filter;
import static org.assertj.core.extractor.Extractors.byName;
import static org.assertj.core.extractor.Extractors.extractedDescriptionOf;
import static org.assertj.core.extractor.Extractors.extractedDescriptionOfMethod;
import static org.assertj.core.extractor.Extractors.resultOf;
import static org.assertj.core.internal.CommonValidations.checkSequenceIsNotNull;
import static org.assertj.core.internal.CommonValidations.checkSubsequenceIsNotNull;
import static org.assertj.core.internal.IterableElementsAssertions.assertAllMatch;
import static org.assertj.core.internal.IterableElementsAssertions.assertAllSatisfy;
import static org.assertj.core.internal.IterableElementsAssertions.assertAnyMatch;
import static org.assertj.core.internal.IterableElementsAssertions.assertAnySatisfy;
import static org.assertj.core.internal.IterableElementsAssertions.assertNoneMatch;
import static org.assertj.core.internal.IterableElementsAssertions.assertNoneSatisfy;
import static org.assertj.core.internal.TypeComparators.defaultTypeComparators;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.Arrays.isArray;
import static org.assertj.core.util.IterableUtil.toArray;
import static org.assertj.core.util.Lists.newArrayList;
import static org.assertj.core.util.Preconditions.checkArgument;
import static org.assertj.core.util.Preconditions.checkNotNull;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.comparisonstrategy.AtomicReferenceArrayElementComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.core.api.filter.FilterOperator;
import org.assertj.core.api.filter.Filters;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.assertj.core.data.Index;
import org.assertj.core.description.Description;
import org.assertj.core.error.AssertionErrorCreator;
import org.assertj.core.groups.FieldsOrPropertiesExtractor;
import org.assertj.core.groups.Tuple;
import org.assertj.core.internal.ArrayElementsAssertions;
import org.assertj.core.internal.CommonValidations;
import org.assertj.core.internal.ConfigurableRecursiveFieldByFieldComparator;
import org.assertj.core.internal.ExtendedByTypesComparator;
import org.assertj.core.internal.IterableElementsAssertions;
import org.assertj.core.internal.TypeComparators;
import org.assertj.core.presentation.PredicateDescription;

// suppression of deprecation works in Eclipse to hide warning for the deprecated classes in the imports
// Deprecation is raised by JDK-17. IntelliJ thinks this is redundant when it is not.
/// Assertions for [AtomicReferenceArray] values.
///
/// @param <T> the array element type
@SuppressWarnings({ "deprecation", "RedundantSuppression" })
public class AtomicReferenceArrayAssert<T>
    extends AbstractAssertWithComparator<AtomicReferenceArrayAssert<T>, AtomicReferenceArray<T>>
    implements IndexedObjectEnumerableAssert<AtomicReferenceArrayAssert<T>, T>,
    ArraySortedAssert<AtomicReferenceArrayAssert<T>, T> {

  private final T[] array;
  private final AssertionErrorCreator assertionErrorCreator = AssertionErrorCreator.instance();
  private ComparisonStrategy elementComparisonStrategy = StandardComparisonStrategy.instance();

  private TypeComparators comparatorsByType;
  private TypeComparators comparatorsForElementPropertyOrFieldTypes;

  /// Creates a new atomic reference array assertion.
  ///
  /// @param actual the actual atomic reference array
  public AtomicReferenceArrayAssert(AtomicReferenceArray<T> actual) {
    super(actual, AtomicReferenceArrayAssert.class);
    array = array(actual);
  }

  @Override
  @CheckReturnValue
  public AtomicReferenceArrayAssert<T> as(Description description) {
    return super.as(description);
  }

  @Override
  @CheckReturnValue
  public AtomicReferenceArrayAssert<T> as(String description, Object... args) {
    return super.as(description, args);
  }

  /// Verifies that the AtomicReferenceArray is `null` or empty.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new AtomicReferenceArray<>(new String[0])).isNullOrEmpty();
  /// AtomicReferenceArray array = null;
  /// assertThat(array).isNullOrEmpty();
  ///
  /// // assertion will fail
  /// assertThat(new AtomicReferenceArray<>(new String[] { "a", "b", "c" })).isNullOrEmpty();
  /// ```
  ///
  /// @throws AssertionError if the AtomicReferenceArray is not `null` or not empty.
  /// @since 2.7.0 / 3.7.0
  @Override
  public void isNullOrEmpty() {
    executeAssertion(() -> {
      if (actual == null) return;
      isEmpty();
    });
  }

  /// Verifies that the AtomicReferenceArray is empty.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new AtomicReferenceArray<>(new String[0])).isEmpty();
  ///
  /// // assertion will fail
  /// assertThat(new AtomicReferenceArray<>(new String[] { "a", "b", "c" })).isEmpty();
  /// ```
  ///
  /// @throws AssertionError if the AtomicReferenceArray is not empty.
  /// @since 2.7.0 / 3.7.0
  @Override
  public void isEmpty() {
    executeAssertion(() -> ArrayElementsAssertions.assertEmpty(info, assertionErrorCreator, array));
  }

  /// Verifies that the AtomicReferenceArray is not empty.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new AtomicReferenceArray<>(new String[] { "a", "b", "c" })).isNotEmpty();
  ///
  /// // assertion will fail
  /// assertThat(new AtomicReferenceArray<>(new String[0])).isNotEmpty();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the AtomicReferenceArray is empty.
  /// @since 2.7.0 / 3.7.0
  @Override
  public AtomicReferenceArrayAssert<T> isNotEmpty() {
    return executeAssertion(() -> ArrayElementsAssertions.assertNotEmpty(info, assertionErrorCreator, array));
  }

  /// Verifies that the AtomicReferenceArray has the given array.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<String> atomicArray = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  ///
  /// // assertion will pass
  /// assertThat(atomicArray).hasArray(new String[] { "a", "b", "c" });
  ///
  /// // assertion will fail
  /// assertThat(atomicArray).hasArray(new String[] { "a", "b", "c", "d" });
  /// ```
  ///
  /// @param expected the array expected to be in the actual AtomicReferenceArray.
  /// @return `this` assertion object.
  /// @throws AssertionError if the AtomicReferenceArray does not have the given array.
  /// @since 2.7.0 / 3.7.0
  public AtomicReferenceArrayAssert<T> hasArray(T[] expected) {
    return containsExactly(expected);
  }

  /// Verifies that the number of values in the AtomicReferenceArray is equal to the given one.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<String> atomicArray = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  ///
  /// assertThat(atomicArray).hasSize(3);
  ///
  /// // assertion will fail
  /// assertThat(atomicArray).hasSize(1);
  /// ```
  ///
  /// @param expected the expected number of values in the actual AtomicReferenceArray.
  /// @return `this` assertion object.
  /// @throws AssertionError if the number of values of the AtomicReferenceArray is not equal to the given one.
  /// @since 2.7.0 / 3.7.0
  @Override
  public AtomicReferenceArrayAssert<T> hasSize(int expected) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHasSize(info, array, expected));
  }

  /// Verifies that the number of values in the actual array is greater than the given boundary.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray atomicReferenceArray = new AtomicReferenceArray(new String[] { "a", "b", "c" });
  ///
  /// // assertion will pass
  /// assertThat(atomicReferenceArray).hasSizeGreaterThan(1);
  ///
  /// // assertion will fail
  /// assertThat(atomicReferenceArray).hasSizeGreaterThan(3);
  /// ```
  ///
  /// @param boundary the given value to compare the actual size to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the number of values of the actual array is not greater than the boundary.
  /// @since 3.12.0
  @Override
  public AtomicReferenceArrayAssert<T> hasSizeGreaterThan(int boundary) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHasSizeGreaterThan(info, array, boundary));
  }

  /// Verifies that the number of values in the actual array is greater than or equal to the given boundary.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray atomicReferenceArray = new AtomicReferenceArray(new String[] { "a", "b", "c" });
  ///
  /// // assertion will pass
  /// assertThat(atomicReferenceArray).hasSizeGreaterThanOrEqualTo(3);
  ///
  /// // assertion will fail
  /// assertThat(atomicReferenceArray).hasSizeGreaterThanOrEqualTo(5);
  /// ```
  ///
  /// @param boundary the given value to compare the actual size to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the number of values of the actual array is not greater than or equal to the boundary.
  /// @since 3.12.0
  @Override
  public AtomicReferenceArrayAssert<T> hasSizeGreaterThanOrEqualTo(int boundary) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHasSizeGreaterThanOrEqualTo(info, array, boundary));
  }

  /// Verifies that the number of values in the actual array is less than the given boundary.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray atomicReferenceArray = new AtomicReferenceArray(new String[] { "a", "b", "c" });
  ///
  /// // assertion will pass
  /// assertThat(atomicReferenceArray).hasSizeLessThan(4);
  ///
  /// // assertion will fail
  /// assertThat(atomicReferenceArray).hasSizeLessThan(2);
  /// ```
  ///
  /// @param boundary the given value to compare the actual size to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the number of values of the actual array is not less than the boundary.
  /// @since 3.12.0
  @Override
  public AtomicReferenceArrayAssert<T> hasSizeLessThan(int boundary) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHasSizeLessThan(info, array, boundary));
  }

  /// Verifies that the number of values in the actual array is less than or equal to the given boundary.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray atomicReferenceArray = new AtomicReferenceArray(new String[] { "a", "b", "c" });
  ///
  /// // assertion will pass
  /// assertThat(atomicReferenceArray).hasSizeLessThanOrEqualTo(3);
  ///
  /// // assertion will fail
  /// assertThat(atomicReferenceArray).hasSizeLessThanOrEqualTo(2);
  /// ```
  ///
  /// @param boundary the given value to compare the actual size to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the number of values of the actual array is not less than or equal to the boundary.
  /// @since 3.12.0
  @Override
  public AtomicReferenceArrayAssert<T> hasSizeLessThanOrEqualTo(int boundary) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHasSizeLessThanOrEqualTo(info, array, boundary));
  }

  /// Verifies that the number of values in the actual array is between the given boundaries (inclusive).
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray atomicReferenceArray = new AtomicReferenceArray(new String[] { "a", "b", "c" });
  ///
  /// // assertion will pass
  /// assertThat(atomicReferenceArray).hasSizeBetween(3, 4);
  ///
  /// // assertion will fail
  /// assertThat(atomicReferenceArray).hasSizeBetween(4, 6);
  /// ```
  ///
  /// @param lowerBoundary the lower boundary compared to which actual size should be greater than or equal to.
  /// @param higherBoundary the higher boundary compared to which actual size should be less than or equal to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the number of values of the actual array is not between the boundaries.
  /// @since 3.12.0
  @Override
  public AtomicReferenceArrayAssert<T> hasSizeBetween(int lowerBoundary, int higherBoundary) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHasSizeBetween(info, array, lowerBoundary, higherBoundary));
  }

  /// Verifies that the actual AtomicReferenceArray has the same size as the given array.
  ///
  /// Parameter is declared as Object to accept both `Object[]` and primitive arrays (e.g. `int[]`).
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  /// int[] fourFiveSix = { 4, 5, 6 };
  /// int[] sevenEight = { 7, 8 };
  ///
  /// // assertion will pass
  /// assertThat(abc).hasSameSizeAs(fourFiveSix);
  ///
  /// // assertion will fail
  /// assertThat(abc).hasSameSizeAs(sevenEight);
  /// ```
  ///
  /// @param other the array to compare size with actual AtomicReferenceArray.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the array parameter is `null` or is not a true array.
  /// @throws AssertionError if actual AtomicReferenceArray and given array don't have the same size.
  /// @since 2.7.0 / 3.7.0
  @Override
  public AtomicReferenceArrayAssert<T> hasSameSizeAs(Object other) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHasSameSizeAs(info, array, other));
  }

  /// Verifies that the actual AtomicReferenceArray has the same size as the given [Iterable].
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  /// Iterable<Ring> elvesRings = List.of(vilya, nenya, narya);
  ///
  /// // assertion will pass
  /// assertThat(abc).hasSameSizeAs(elvesRings);
  ///
  /// // assertion will fail
  /// assertThat(abc).hasSameSizeAs(Arrays.asList("a", "b"));
  /// ```
  ///
  /// @param other the `Iterable` to compare size with actual AtomicReferenceArray.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the other `Iterable` is `null`.
  /// @throws AssertionError if actual AtomicReferenceArray and given `Iterable` don't have the same size.
  /// @since 2.7.0 / 3.7.0
  @Override
  public AtomicReferenceArrayAssert<T> hasSameSizeAs(Iterable<?> other) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHasSameSizeAs(info, array, other));
  }

  /// Verifies that the actual AtomicReferenceArray contains the given values, in any order.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  ///
  /// // assertions will pass
  /// assertThat(abc).contains("b", "a")
  ///                .contains("b", "a", "b");
  ///
  /// // assertions will fail
  /// assertThat(abc).contains("d");
  /// assertThat(abc).contains("c", "d");
  /// ```
  ///
  /// @param values the given values.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not contain the given values.
  /// @since 2.7.0 / 3.7.0
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> contains(T... values) {
    return executeAssertion(() -> assertContains(values));
  }

  /// Verifies that the actual array contains the given values.
  ///
  /// @param values the expected values
  protected void assertContains(T[] values) {
    ArrayElementsAssertions.assertContains(info, assertionErrorCreator, elementComparisonStrategy, array, values);
  }

  /// Verifies that the actual AtomicReferenceArray contains only the given values and nothing else, **in any order**
  /// and ignoring duplicates (i.e. once a value is found, its duplicates are also considered found).
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  ///
  /// // assertions will pass
  /// assertThat(abc).containsOnly("c", "b", "a")
  ///                .containsOnly("a", "a", "b", "c", "c");
  ///
  /// // assertion will fail because "c" is missing from the given values
  /// assertThat(abc).containsOnly("a", "b");
  /// // assertion will fail because abc does not contain "d"
  /// assertThat(abc).containsOnly("a", "b", "c", "d");
  /// ```
  ///
  /// @param values the given values.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not contain the given values, i.e. the actual
  ///           AtomicReferenceArray contains some or none of the given values, or the actual AtomicReferenceArray contains more
  ///           values than the given ones.
  /// @since 2.7.0 / 3.7.0
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> containsOnly(T... values) {
    return executeAssertion(() -> assertContainsOnly(values));
  }

  /// Verifies that the actual array contains only the given values.
  ///
  /// @param values the expected values
  protected void assertContainsOnly(T[] values) {
    ArrayElementsAssertions.assertContainsOnly(info, assertionErrorCreator, elementComparisonStrategy, array, values);
  }

  /// Verifies that the actual AtomicReferenceArray contains only null elements and nothing else.
  ///
  /// Example :
  /// ```java
  /// // assertion will pass
  /// AtomicReferenceArray<String> items = new AtomicReferenceArray<>(new String[] { null, null, null });
  /// assertThat(items).containsOnlyNulls();
  ///
  /// // assertion will fail because items2 contains not null element
  /// AtomicReferenceArray<String> items2 = new AtomicReferenceArray<>(new String[] { null, null, "notNull" });
  /// assertThat(items2).containsOnlyNulls();
  ///
  /// // assertion will fail since an empty array does not contain any elements and therefore no null ones.
  /// AtomicReferenceArray<String> empty = new AtomicReferenceArray<>(new String[0]);
  /// assertThat(empty).containsOnlyNulls();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray is empty or contains non-null elements.
  /// @since 2.9.0 / 3.9.0
  @Override
  public AtomicReferenceArrayAssert<T> containsOnlyNulls() {
    return executeAssertion(() -> ArrayElementsAssertions.assertContainsOnlyNulls(info, assertionErrorCreator, array));
  }

  /// Verifies that actual contains all elements of the given `Iterable` and nothing else, **in any order**.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertions will pass:
  /// assertThat(elvesRings).hasSameElementsAs(newArrayList(nenya, narya, vilya))
  ///                       .hasSameElementsAs(newArrayList(nenya, narya, vilya, nenya));
  ///
  /// // assertions will fail:
  /// assertThat(elvesRings).hasSameElementsAs(newArrayList(nenya, narya));
  /// assertThat(elvesRings).hasSameElementsAs(newArrayList(nenya, narya, vilya, oneRing));
  /// ```
  ///
  /// @param iterable the `Iterable` whose elements we expect to be present
  /// @return this assertion object
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`
  /// @throws NullPointerException if the given `Iterable` is `null`
  /// @throws AssertionError if the actual `Iterable` does not have the same elements, in any order, as the given
  ///           `Iterable`
  /// @since 2.7.0 / 3.7.0
  @Override
  public AtomicReferenceArrayAssert<T> hasSameElementsAs(Iterable<? extends T> iterable) {
    return containsOnly(toArray(iterable));
  }

  /// Verifies that the actual AtomicReferenceArray contains the given values only once.
  ///
  /// Examples :
  /// ```java
  /// // array is a factory method to create arrays.
  /// AtomicReferenceArray<String> got = new AtomicReferenceArray<>(new String[]{"winter", "is", "coming"});
  ///
  /// // assertions will pass
  /// assertThat(got).containsOnlyOnce("winter")
  ///                .containsOnlyOnce("coming", "winter");
  ///
  /// // assertions will fail
  /// AtomicReferenceArray<String> stark= new AtomicReferenceArray<>(new String[]{"Arya", "Stark", "daughter", "of", "Ned", "Stark")});
  /// assertThat(got).containsOnlyOnce("Lannister");
  /// assertThat(stark).containsOnlyOnce("Stark");
  /// ```
  ///
  /// @param values the given values.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not contain the given values, i.e. the actual
  ///           AtomicReferenceArray contains some or none of the given values, or the actual AtomicReferenceArray contains more
  ///           than once these values.
  /// @since 2.7.0 / 3.7.0
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> containsOnlyOnce(T... values) {
    return executeAssertion(() -> assertContainsOnlyOnce(values));
  }

  /// Verifies that the actual array contains each given value only once.
  ///
  /// @param values the values expected once
  protected void assertContainsOnlyOnce(T[] values) {
    ArrayElementsAssertions.assertContainsOnlyOnce(info, assertionErrorCreator, elementComparisonStrategy, array, values);
  }

  /// {@inheritDoc}
  @Override
  public AtomicReferenceArrayAssert<T> containsOnlyOnceElementsOf(Iterable<? extends T> iterable) {
    return containsOnlyOnce(toArray(iterable));
  }

  /// Verifies that the actual AtomicReferenceArray contains only the given values and nothing else, **in order**.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertion will pass
  /// assertThat(elvesRings).containsExactly(vilya, nenya, narya);
  ///
  /// // assertion will fail as actual and expected order differ
  /// assertThat(elvesRings).containsExactly(nenya, vilya, narya);
  /// ```
  ///
  /// @param values the given values.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not contain the given values with same order, i.e.
  ///           the actual AtomicReferenceArray contains some or none of the given values, or the actual AtomicReferenceArray
  ///           contains more values than the given ones or values are the same but the order is not.
  /// @since 2.7.0 / 3.7.0
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> containsExactly(T... values) {
    return executeAssertion(() -> assertContainsExactly(values));
  }

  /// Verifies that the actual array contains exactly the given values in order.
  ///
  /// @param values the expected values
  protected void assertContainsExactly(T[] values) {
    ArrayElementsAssertions.assertContainsExactly(info, assertionErrorCreator, elementComparisonStrategy, array, values);
  }

  /// Verifies that the actual AtomicReferenceArray contains exactly the given values and nothing else, **in any
  /// order**.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertion will pass
  /// assertThat(elvesRings).containsExactlyInAnyOrder(vilya, vilya, nenya, narya);
  ///
  /// // assertion will fail as vilya is contained twice in elvesRings.
  /// assertThat(elvesRings).containsExactlyInAnyOrder(nenya, vilya, narya);
  /// ```
  ///
  /// @param values the given values.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not contain the given values, i.e. it
  ///           contains some or none of the given values, or more values than the given ones.
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> containsExactlyInAnyOrder(T... values) {
    return executeAssertion(() -> assertContainsExactlyInAnyOrder(values));
  }

  /// Verifies that the actual array contains exactly the given values in any order.
  ///
  /// @param values the expected values
  protected void assertContainsExactlyInAnyOrder(T[] values) {
    ArrayElementsAssertions.assertContainsExactlyInAnyOrder(info, assertionErrorCreator, elementComparisonStrategy, array,
                                                            values);
  }

  /// Verifies that the actual AtomicReferenceArray contains exactly the given values and nothing else, **in any
  /// order**.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray(new Ring[] { vilya, nenya, narya, vilya });
  /// AtomicReferenceArray<Ring> elvesRingsSomeMissing = new AtomicReferenceArray(new Ring[] { vilya, nenya, narya });
  /// AtomicReferenceArray<Ring> elvesRingsDifferentOrder = new AtomicReferenceArray(new Ring[] { nenya, narya, vilya, vilya });
  ///
  /// // assertion will pass
  /// assertThat(elvesRings).containsExactlyInAnyOrder(elvesRingsDifferentOrder);
  ///
  /// // assertion will fail as vilya is contained twice in elvesRings.
  /// assertThat(elvesRings).containsExactlyInAnyOrder(elvesRingsSomeMissing);
  /// ```
  ///
  /// @param values the given values.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group does not contain the given values, i.e. the actual group
  ///           contains some or none of the given values, or the actual group contains more values than the given ones.
  /// @since 2.9.0 / 3.9.0
  @Override
  public AtomicReferenceArrayAssert<T> containsExactlyInAnyOrderElementsOf(Iterable<? extends T> values) {
    return containsExactlyInAnyOrder(toArray(values));
  }

  /// Same as [#containsExactly(Object...)] but handles the [Iterable] to array conversion : verifies that
  /// actual contains all elements of the given `Iterable` and nothing else **in the same order**.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertion will pass
  /// assertThat(elvesRings).containsExactlyElementsOf(newLinkedList(vilya, nenya, narya));
  ///
  /// // assertion will fail as actual and expected order differ
  /// assertThat(elvesRings).containsExactlyElementsOf(newLinkedList(nenya, vilya, narya));
  /// ```
  ///
  /// @param iterable the given `Iterable` we will get elements from.
  @Override
  public AtomicReferenceArrayAssert<T> containsExactlyElementsOf(Iterable<? extends T> iterable) {
    return containsExactly(toArray(iterable));
  }

  /// Verifies that the actual AtomicReferenceArray contains the given sequence in the correct order and **without extra
  /// values between the sequence values**.
  ///
  /// Use [#containsSubsequence(Object...)] to allow values between the expected sequence values.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertion will pass
  /// assertThat(elvesRings).containsSequence(vilya, nenya)
  ///                       .containsSequence(nenya, narya);
  ///
  /// // assertions will fail, the elements order is correct but there is a value between them (nenya)
  /// assertThat(elvesRings).containsSequence(vilya, narya);
  /// assertThat(elvesRings).containsSequence(nenya, vilya);
  /// ```
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not contain the given sequence.
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> containsSequence(T... sequence) {
    return executeAssertion(() -> assertContainsSequence(sequence));
  }

  /// Verifies that the actual array contains the given sequence.
  ///
  /// @param sequence the expected sequence
  protected void assertContainsSequence(T[] sequence) {
    ArrayElementsAssertions.assertContainsSequence(info, assertionErrorCreator, elementComparisonStrategy, array, sequence);
  }

  /// Verifies that the actual AtomicReferenceArray contains the given sequence in the correct order and **without extra
  /// values between the sequence values**.
  ///
  /// Use [#containsSubsequence(Object...)] to allow values between the expected sequence values.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertion will pass
  /// assertThat(elvesRings).containsSequence(newArrayList(vilya, nenya))
  ///                       .containsSequence(newArrayList(nenya, narya));
  ///
  /// // assertions will fail, the elements order is correct but there is a value between them (nenya)
  /// assertThat(elvesRings).containsSequence(newArrayList(vilya, narya));
  /// assertThat(elvesRings).containsSequence(newArrayList(nenya, vilya));
  /// ```
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not contain the given sequence.
  @Override
  public AtomicReferenceArrayAssert<T> containsSequence(Iterable<? extends T> sequence) {
    checkSequenceIsNotNull(sequence);
    return containsSequence(toArray(sequence));
  }

  /// Verifies that the actual AtomicReferenceArray contains the given sequence in the given order and **without extra
  /// values between the sequence values**.
  ///
  /// Use [#doesNotContainSubsequence(Object...)] to also ensure the sequence does not exist with values between the
  /// expected sequence values.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertion will pass, the elements order is correct but there is a value between them (nenya)
  /// assertThat(elvesRings).containsSequence(vilya, narya);
  /// assertThat(elvesRings).containsSequence(nenya, vilya);
  ///
  /// // assertions will fail
  /// assertThat(elvesRings).containsSequence(vilya, nenya);
  /// assertThat(elvesRings).containsSequence(nenya, narya);
  /// ```
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not contain the given sequence.
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> doesNotContainSequence(T... sequence) {
    return executeAssertion(() -> assertDoesNotContainSequence(sequence));
  }

  /// Verifies that the actual array does not contain the given sequence.
  ///
  /// @param sequence the sequence expected to be absent
  protected void assertDoesNotContainSequence(T[] sequence) {
    ArrayElementsAssertions.assertDoesNotContainSequence(info, assertionErrorCreator, elementComparisonStrategy, array, sequence);
  }

  /// Verifies that the actual AtomicReferenceArray contains the given sequence in the given order and **without extra
  /// values between the sequence values**.
  ///
  /// Use [#doesNotContainSubsequence(Iterable)] to also ensure the sequence does not exist with values between the
  /// expected sequence values.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertion will pass, the elements order is correct but there is a value between them (nenya)
  /// assertThat(elvesRings).containsSequence(newArrayList(vilya, narya));
  /// assertThat(elvesRings).containsSequence(newArrayList(nenya, vilya));
  ///
  /// // assertions will fail
  /// assertThat(elvesRings).containsSequence(newArrayList(vilya, nenya));
  /// assertThat(elvesRings).containsSequence(newArrayList(nenya, narya));
  /// ```
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not contain the given sequence.
  @Override
  public AtomicReferenceArrayAssert<T> doesNotContainSequence(Iterable<? extends T> sequence) {
    checkSequenceIsNotNull(sequence);
    return doesNotContainSequence(toArray(sequence));
  }

  /// Verifies that the actual AtomicReferenceArray contains the given subsequence in the correct order (possibly with
  /// other values between them).
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertions will pass
  /// assertThat(elvesRings).containsSubsequence(vilya, nenya)
  ///                       .containsSubsequence(vilya, narya);
  ///
  /// // assertion will fail
  /// assertThat(elvesRings).containsSubsequence(nenya, vilya);
  /// ```
  ///
  /// @param subsequence the subsequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not contain the given subsequence.
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> containsSubsequence(T... subsequence) {
    return executeAssertion(() -> assertContainsSubsequence(subsequence));
  }

  /// Verifies that the actual array contains the given subsequence.
  ///
  /// @param subsequence the expected subsequence
  protected void assertContainsSubsequence(T[] subsequence) {
    ArrayElementsAssertions.assertContainsSubsequence(info, assertionErrorCreator, elementComparisonStrategy, array, subsequence);
  }

  /// Verifies that the actual AtomicReferenceArray contains the given subsequence in the correct order (possibly with
  /// other values between them).
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertions will pass
  /// assertThat(elvesRings).containsSubsequence(newArrayList(vilya, nenya))
  ///                       .containsSubsequence(newArrayList(vilya, narya));
  ///
  /// // assertion will fail
  /// assertThat(elvesRings).containsSubsequence(newArrayList(nenya, vilya));
  /// ```
  ///
  /// @param subsequence the subsequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not contain the given subsequence.
  @Override
  public AtomicReferenceArrayAssert<T> containsSubsequence(Iterable<? extends T> subsequence) {
    checkSubsequenceIsNotNull(subsequence);
    return containsSubsequence(toArray(subsequence));
  }

  /// Verifies that the actual AtomicReferenceArray does not contain the given subsequence in the correct order
  /// (possibly with other values between them).
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertions will pass
  /// assertThat(elvesRings).doesNotContainSubsequence(nenya, vilya);
  ///
  /// // assertion will fail
  /// assertThat(elvesRings).doesNotContainSubsequence(vilya, nenya);
  /// assertThat(elvesRings).doesNotContainSubsequence(vilya, narya);
  /// ```
  ///
  /// @param subsequence the subsequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray contains the given subsequence.
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> doesNotContainSubsequence(T... subsequence) {
    return executeAssertion(() -> assertDoesNotContainSubsequence(subsequence));
  }

  /// Verifies that the actual array does not contain the given subsequence.
  ///
  /// @param subsequence the subsequence expected to be absent
  protected void assertDoesNotContainSubsequence(T[] subsequence) {
    ArrayElementsAssertions.assertDoesNotContainSubsequence(info, assertionErrorCreator, elementComparisonStrategy, array,
                                                            subsequence);
  }

  /// Verifies that the actual AtomicReferenceArray does not contain the given subsequence in the correct order
  /// (possibly with other values between them).
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertions will pass
  /// assertThat(elvesRings).doesNotContainSubsequence(newArrayList(nenya, vilya));
  ///
  /// // assertion will fail
  /// assertThat(elvesRings).doesNotContainSubsequence(newArrayList(vilya, nenya));
  /// assertThat(elvesRings).doesNotContainSubsequence(newArrayList(vilya, narya));
  /// ```
  ///
  /// @param subsequence the subsequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray contains the given subsequence.
  @Override
  public AtomicReferenceArrayAssert<T> doesNotContainSubsequence(Iterable<? extends T> subsequence) {
    checkSubsequenceIsNotNull(subsequence);
    return doesNotContainSubsequence(toArray(subsequence));
  }

  /// Verifies that the actual AtomicReferenceArray contains the given object at the given index.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertions will pass
  /// assertThat(elvesRings).contains(vilya, atIndex(0))
  ///                       .contains(nenya, atIndex(1))
  ///                       .contains(narya, atIndex(2));
  ///
  /// // assertions will fail
  /// assertThat(elvesRings).contains(vilya, atIndex(1));
  /// assertThat(elvesRings).contains(nenya, atIndex(2));
  /// assertThat(elvesRings).contains(narya, atIndex(0));
  /// ```
  ///
  /// @param value the object to look for.
  /// @param index the index where the object should be stored in the actual AtomicReferenceArray.
  /// @return this assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null` or empty.
  /// @throws NullPointerException if the given `Index` is `null`.
  /// @throws IndexOutOfBoundsException if the value of the given `Index` is equal to or greater than the size of the
  ///           actual AtomicReferenceArray.
  /// @throws AssertionError if the actual AtomicReferenceArray does not contain the given object at the given index.
  @Override
  public AtomicReferenceArrayAssert<T> contains(T value, Index index) {
    return executeAssertion(() -> ArrayElementsAssertions.assertContains(info, assertionErrorCreator, elementComparisonStrategy,
                                                                         array, value, index));
  }

  /// Verifies that all elements of the actual group are instances of given classes or interfaces.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<Object> elvesRings = new AtomicReferenceArray<>(new Object[] { "", new StringBuilder() });
  ///
  /// // assertions will pass
  /// assertThat(objects).hasOnlyElementsOfTypes(CharSequence.class);
  /// assertThat(objects).hasOnlyElementsOfTypes(String.class, StringBuilder.class);
  ///
  /// // assertions will fail
  /// assertThat(objects).hasOnlyElementsOfTypes(Number.class);
  /// assertThat(objects).hasOnlyElementsOfTypes(String.class, Number.class);
  /// assertThat(objects).hasOnlyElementsOfTypes(String.class);
  /// ```
  ///
  /// @param types the expected classes and interfaces
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if not all elements of the actual group are instances of one of the given types
  /// @since 2.7.0 / 3.7.0
  @Override
  public AtomicReferenceArrayAssert<T> hasOnlyElementsOfTypes(Class<?>... types) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHasOnlyElementsOfTypes(info, assertionErrorCreator, array,
                                                                                       types));
  }

  /// Verifies that the actual elements are of the given types in the given order, there should be as many expected
  /// types as there are actual elements.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Object> objects = new AtomicReferenceArray<>(new Object[] { 1, "a", 1.00 });
  ///
  /// // assertion succeeds
  /// assertThat(objects).hasExactlyElementsOfTypes(Integer.class, String.class, String.class, Double.class);
  ///
  /// // assertions fail
  /// // missing second String type
  /// assertThat(objects).hasExactlyElementsOfTypes(Integer.class, String.class, Double.class);
  /// // no Float type in actual
  /// assertThat(objects).hasExactlyElementsOfTypes(Float.class, String.class, String.class, Double.class);
  /// // correct types but wrong order
  /// assertThat(objects).hasExactlyElementsOfTypes(String.class, Integer.class, String.class, Double.class);
  /// // actual has more elements than the specified expected types
  /// assertThat(objects).hasExactlyElementsOfTypes(String.class);
  /// ```
  ///
  /// @param expectedTypes the expected types
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given type array is `null`.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if the actual elements types don't exactly match the given ones (in the given order).
  /// @since 3.20.0
  @Override
  public AtomicReferenceArrayAssert<T> hasExactlyElementsOfTypes(Class<?>... expectedTypes) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHasExactlyElementsOfTypes(info, assertionErrorCreator, array,
                                                                                          expectedTypes));
  }

  /// Verifies that the actual AtomicReferenceArray does not contain the given object at the given index.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertions will pass
  /// assertThat(elvesRings).doesNotContain(vilya, atIndex(1))
  ///                       .doesNotContain(nenya, atIndex(2))
  ///                       .doesNotContain(narya, atIndex(0));
  ///
  /// // assertions will fail
  /// assertThat(elvesRings).doesNotContain(vilya, atIndex(0));
  /// assertThat(elvesRings).doesNotContain(nenya, atIndex(1));
  /// assertThat(elvesRings).doesNotContain(narya, atIndex(2));
  /// ```
  ///
  /// @param value the object to look for.
  /// @param index the index where the object should not be stored in the actual AtomicReferenceArray.
  /// @return this assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws NullPointerException if the given `Index` is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray contains the given object at the given index.
  @Override
  public AtomicReferenceArrayAssert<T> doesNotContain(T value, Index index) {
    return executeAssertion(() -> ArrayElementsAssertions.assertDoesNotContain(info, assertionErrorCreator,
                                                                               elementComparisonStrategy, array, value, index));
  }

  /// Verifies that the actual AtomicReferenceArray does not contain the given values.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  ///
  /// // assertion will pass
  /// assertThat(abc).doesNotContain("d", "e");
  ///
  /// // assertions will fail
  /// assertThat(abc).doesNotContain("a");
  /// assertThat(abc).doesNotContain("a", "b", "c");
  /// assertThat(abc).doesNotContain("a", "x");
  /// ```
  ///
  /// @param values the given values.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray contains any of the given values.
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> doesNotContain(T... values) {
    return executeAssertion(() -> assertDoesNotContain(values));
  }

  /// Verifies that the actual array does not contain the given values.
  ///
  /// @param values the values expected to be absent
  protected void assertDoesNotContain(T[] values) {
    ArrayElementsAssertions.assertDoesNotContain(info, assertionErrorCreator, elementComparisonStrategy, array, values);
  }

  /// Verifies that the actual AtomicReferenceArray does not contain any elements of the given [Iterable] (i.e. none).
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  ///
  /// // assertion will pass
  /// assertThat(actual).doesNotContainAnyElementsOf(newArrayList("d", "e"));
  ///
  /// // assertions will fail
  /// assertThat(actual).doesNotContainAnyElementsOf(newArrayList("a", "b"));
  /// assertThat(actual).doesNotContainAnyElementsOf(newArrayList("d", "e", "a"));
  /// ```
  ///
  /// @param iterable the [Iterable] whose elements must not be in the actual AtomicReferenceArray.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty iterable.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray contains some elements of the given [Iterable].
  @Override
  public AtomicReferenceArrayAssert<T> doesNotContainAnyElementsOf(Iterable<? extends T> iterable) {
    return executeAssertion(() -> ArrayElementsAssertions.assertDoesNotContainAnyElementsOf(info, assertionErrorCreator,
                                                                                            elementComparisonStrategy, array,
                                                                                            iterable));
  }

  /// Verifies that the actual AtomicReferenceArray does not contain duplicates.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  /// AtomicReferenceArray<String> aaa = new AtomicReferenceArray<>(new String[] { "a", "a", "a" });
  ///
  /// // assertion will pass
  /// assertThat(abc).doesNotHaveDuplicates();
  ///
  /// // assertion will fail
  /// assertThat(aaa).doesNotHaveDuplicates();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray contains duplicates.
  @Override
  public AtomicReferenceArrayAssert<T> doesNotHaveDuplicates() {
    return executeAssertion(() -> ArrayElementsAssertions.assertDoesNotHaveDuplicates(info, assertionErrorCreator,
                                                                                      elementComparisonStrategy, array));
  }

  /// Verifies that the actual AtomicReferenceArray starts with the given sequence of objects, without any other objects
  /// between them. Similar to [#containsSequence(Object...)], but it also verifies that the first element in the
  /// sequence is also the first element of the actual AtomicReferenceArray.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  ///
  /// // assertion will pass
  /// assertThat(abc).startsWith("a", "b");
  ///
  /// // assertion will fail
  /// assertThat(abc).startsWith("c");
  /// ```
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not start with the given sequence of objects.
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> startsWith(T... sequence) {
    return executeAssertion(() -> assertStartsWith(sequence));
  }

  /// Verifies that the actual array starts with the given sequence.
  ///
  /// @param sequence the expected starting sequence
  protected void assertStartsWith(T[] sequence) {
    ArrayElementsAssertions.assertStartsWith(info, assertionErrorCreator, elementComparisonStrategy, array, sequence);
  }

  /// Verifies that the actual AtomicReferenceArray ends with the given sequence of objects, without any other objects
  /// between them. Similar to [#containsSequence(Object...)], but it also verifies that the last element in the
  /// sequence is also last element of the actual AtomicReferenceArray.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  ///
  /// // assertion will pass
  /// assertThat(abc).endsWith("b", "c");
  ///
  /// // assertion will fail
  /// assertThat(abc).endsWith("a");
  /// ```
  ///
  /// @param first the first element of the end sequence of objects to look for.
  /// @param sequence the rest of the end sequence of objects to look for.
  /// @return this assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not end with the given sequence of objects.
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> endsWith(T first, T... sequence) {
    return executeAssertion(() -> assertEndsWith(first, sequence));
  }

  /// Verifies that the actual array ends with the given elements.
  ///
  /// @param first the first expected ending element
  /// @param sequence the remaining expected ending elements
  protected void assertEndsWith(T first, T[] sequence) {
    ArrayElementsAssertions.assertEndsWith(info, assertionErrorCreator, elementComparisonStrategy, array, first, sequence);
  }

  /// Verifies that the actual AtomicReferenceArray ends with the given sequence of objects, without any other objects
  /// between them. Similar to [#containsSequence(Object...)], but it also verifies that the last element in the
  /// sequence is also last element of the actual AtomicReferenceArray.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  ///
  /// // assertions will pass
  /// assertThat(abc).endsWith(new String[0])
  ///                .endsWith(new String[] { "b", "c" });
  ///
  /// // assertion will fail
  /// assertThat(abc).endsWith(new String[] { "a" });
  /// ```
  ///
  /// @param sequence the (possibly empty) sequence of objects to look for.
  /// @return this assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not end with the given sequence of objects.
  @Override
  public AtomicReferenceArrayAssert<T> endsWith(T[] sequence) {
    return executeAssertion(() -> ArrayElementsAssertions.assertEndsWith(info, assertionErrorCreator, elementComparisonStrategy,
                                                                         array, sequence));
  }

  /// Verifies that all elements of actual are present in the given `Iterable`.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  /// List<Ring> ringsOfPower = List.of(oneRing, vilya, nenya, narya, dwarfRing, manRing);
  ///
  /// // assertion will pass:
  /// assertThat(elvesRings).isSubsetOf(ringsOfPower);
  ///
  /// // assertion will fail:
  /// assertThat(elvesRings).isSubsetOf(newArrayList(nenya, narya));
  /// ```
  ///
  /// @param values the `Iterable` that should contain all actual elements.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Iterable` is `null`.
  /// @throws NullPointerException if the given `Iterable` is `null`.
  /// @throws AssertionError if the actual `Iterable` is not subset of set `Iterable`.
  @Override
  public AtomicReferenceArrayAssert<T> isSubsetOf(Iterable<? extends T> values) {
    return executeAssertion(() -> assertIsSubsetOf(values));
  }

  /// Verifies that all elements of actual are present in the given values.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Ring> elvesRings = new AtomicReferenceArray<>(new Ring[] { vilya, nenya, narya });
  ///
  /// // assertions will pass:
  /// assertThat(elvesRings).isSubsetOf(vilya, nenya, narya)
  ///                       .isSubsetOf(vilya, nenya, narya, dwarfRing);
  ///
  /// // assertions will fail:
  /// assertThat(elvesRings).isSubsetOf(vilya, nenya);
  /// assertThat(elvesRings).isSubsetOf(vilya, nenya, dwarfRing);
  /// ```
  ///
  /// @param values the values that should be used for checking the elements of actual.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Iterable` is `null`.
  /// @throws AssertionError if the actual `Iterable` is not subset of the given values.
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> isSubsetOf(T... values) {
    return isSubsetOf(asList(values));
  }

  /// Verifies that the actual array is a subset of the given values.
  ///
  /// @param values the values that may be present
  protected void assertIsSubsetOf(Iterable<?> values) {
    ArrayElementsAssertions.assertIsSubsetOf(info, assertionErrorCreator, elementComparisonStrategy, array, values);
  }

  /// Verifies that the actual AtomicReferenceArray contains at least a null element.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  /// AtomicReferenceArray<String> abNull = new AtomicReferenceArray<>(new String[] { "a", "b", null });
  ///
  /// // assertion will pass
  /// assertThat(abNull).containsNull();
  ///
  /// // assertion will fail
  /// assertThat(abc).containsNull();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not contain a null element.
  @Override
  public AtomicReferenceArrayAssert<T> containsNull() {
    return executeAssertion(() -> ArrayElementsAssertions.assertContainsNull(info, assertionErrorCreator,
                                                                             elementComparisonStrategy, array));
  }

  /// Verifies that the actual AtomicReferenceArray does not contain null elements.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  /// AtomicReferenceArray<String> abNull = new AtomicReferenceArray<>(new String[] { "a", "b", null });
  ///
  /// // assertion will pass
  /// assertThat(abc).doesNotContainNull();
  ///
  /// // assertion will fail
  /// assertThat(abNull).doesNotContainNull();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray contains a null element.
  @Override
  public AtomicReferenceArrayAssert<T> doesNotContainNull() {
    return executeAssertion(() -> ArrayElementsAssertions.assertDoesNotContainNull(info, assertionErrorCreator,
                                                                                   elementComparisonStrategy, array));
  }

  /// Verifies that each element value satisfies the given condition
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  /// AtomicReferenceArray<String> abcc = new AtomicReferenceArray<>(new String[] { "a", "b", "cc" });
  ///
  /// Condition<String> singleCharacterString = new Condition<>(s -> s.length() == 1, "single character String");
  ///
  /// // assertion will pass
  /// assertThat(abc).are(singleCharacterString);
  ///
  /// // assertion will fail
  /// assertThat(abcc).are(singleCharacterString);
  /// ```
  ///
  /// @param condition the given condition.
  /// @return `this` object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if one or more elements don't satisfy the given condition.
  @Override
  public AtomicReferenceArrayAssert<T> are(Condition<? super T> condition) {
    return executeAssertion(() -> ArrayElementsAssertions.assertAre(info, assertionErrorCreator, array, condition));
  }

  /// Verifies that each element value does not satisfy the given condition
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[]{"a", "b", "c"});
  /// AtomicReferenceArray<String> abcc = new AtomicReferenceArray<>(new String[]{"a", "b", "cc"});
  ///
  /// Condition<String> moreThanOneCharacter =
  ///     = new Condition<>(s -> s.length() > 1, "more than one character");
  ///
  /// // assertion will pass
  /// assertThat(abc).areNot(moreThanOneCharacter);
  ///
  /// // assertion will fail
  /// assertThat(abcc).areNot(moreThanOneCharacter);
  /// ```
  ///
  /// @param condition the given condition.
  /// @return `this` object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if one or more elements satisfy the given condition.
  @Override
  public AtomicReferenceArrayAssert<T> areNot(Condition<? super T> condition) {
    return executeAssertion(() -> ArrayElementsAssertions.assertAreNot(info, assertionErrorCreator, array, condition));
  }

  /// Verifies that all elements satisfy the given condition.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[]{"a", "b", "c"});
  /// AtomicReferenceArray<String> abcc = new AtomicReferenceArray<>(new String[]{"a", "b", "cc"});
  ///
  /// Condition<String> onlyOneCharacter =
  ///     = new Condition<>(s -> s.length() == 1, "only one character");
  ///
  /// // assertion will pass
  /// assertThat(abc).have(onlyOneCharacter);
  ///
  /// // assertion will fail
  /// assertThat(abcc).have(onlyOneCharacter);
  /// ```
  ///
  /// @param condition the given condition.
  /// @return `this` object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if one or more elements do not satisfy the given condition.
  @Override
  public AtomicReferenceArrayAssert<T> have(Condition<? super T> condition) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHave(info, assertionErrorCreator, array, condition));
  }

  /// Verifies that all elements don't satisfy the given condition.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[]{"a", "b", "c"});
  /// AtomicReferenceArray<String> abcc = new AtomicReferenceArray<>(new String[]{"a", "b", "cc"});
  ///
  /// Condition<String> moreThanOneCharacter =
  ///     = new Condition<>(s -> s.length() > 1, "more than one character");
  ///
  /// // assertion will pass
  /// assertThat(abc).doNotHave(moreThanOneCharacter);
  ///
  /// // assertion will fail
  /// assertThat(abcc).doNotHave(moreThanOneCharacter);
  /// ```
  ///
  /// @param condition the given condition.
  /// @return `this` object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if one or more elements satisfy the given condition.
  @Override
  public AtomicReferenceArrayAssert<T> doNotHave(Condition<? super T> condition) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHaveNot(info, assertionErrorCreator, array, condition));
  }

  /// Verifies that there are **at least** _n_ elements in the actual AtomicReferenceArray satisfying the given
  /// condition.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<Integer> oneTwoThree = new AtomicReferenceArray<>(new Integer[] { 1, 2, 3 });
  ///
  /// Condition<Integer> oddNumber = new Condition<>(value % 2 == 1, "odd number");
  ///
  /// // assertion will pass
  /// oneTwoThree.areAtLeast(2, oddNumber);
  ///
  /// // assertion will fail
  /// oneTwoThree.areAtLeast(3, oddNumber);
  /// ```
  ///
  /// @param times the minimum number of times the condition should be verified.
  /// @param condition the given condition.
  /// @return `this` object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if an element can not be cast to T.
  /// @throws AssertionError if the number of elements satisfying the given condition is < n.
  @Override
  public AtomicReferenceArrayAssert<T> areAtLeast(int times, Condition<? super T> condition) {
    return executeAssertion(() -> ArrayElementsAssertions.assertAreAtLeast(info, assertionErrorCreator, array, times, condition));
  }

  /// Verifies that there is **at least _one_** element in the actual AtomicReferenceArray satisfying the given
  /// condition.
  ///
  /// This method is an alias for `areAtLeast(1, condition)`.
  ///
  /// Example:
  /// ```java
  /// // jedi is a Condition<String>
  /// AtomicReferenceArray<String> rebels = new AtomicReferenceArray<>(new String[] { "Luke", "Solo", "Leia" });
  ///
  /// assertThat(rebels).areAtLeastOne(jedi);
  /// ```
  ///
  /// @see #haveAtLeast(int, Condition)
  @Override
  public AtomicReferenceArrayAssert<T> areAtLeastOne(Condition<? super T> condition) {
    areAtLeast(1, condition);
    return myself;
  }

  /// Verifies that there are **at most** _n_ elements in the actual AtomicReferenceArray satisfying the given
  /// condition.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<Integer> oneTwoThree = new AtomicReferenceArray<>(new Integer[] { 1, 2, 3 });
  ///
  /// Condition<Integer> oddNumber = new Condition<>(value % 2 == 1, "odd number");
  ///
  /// // assertions will pass
  /// oneTwoThree.areAtMost(2, oddNumber);
  /// oneTwoThree.areAtMost(3, oddNumber);
  ///
  /// // assertion will fail
  /// oneTwoThree.areAtMost(1, oddNumber);
  /// ```
  ///
  /// @param times the number of times the condition should be at most verified.
  /// @param condition the given condition.
  /// @return `this` object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if the number of elements satisfying the given condition is > n.
  @Override
  public AtomicReferenceArrayAssert<T> areAtMost(int times, Condition<? super T> condition) {
    return executeAssertion(() -> ArrayElementsAssertions.assertAreAtMost(info, assertionErrorCreator, array, times, condition));
  }

  /// Verifies that there are **exactly** _n_ elements in the actual AtomicReferenceArray satisfying the given
  /// condition.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<Integer> oneTwoThree = new AtomicReferenceArray<>(new Integer[] { 1, 2, 3 });
  ///
  /// Condition<Integer> oddNumber = new Condition<>(value % 2 == 1, "odd number");
  ///
  /// // assertion will pass
  /// oneTwoThree.areExactly(2, oddNumber);
  ///
  /// // assertions will fail
  /// oneTwoThree.areExactly(1, oddNumber);
  /// oneTwoThree.areExactly(3, oddNumber);
  /// ```
  ///
  /// @param times the exact number of times the condition should be verified.
  /// @param condition the given condition.
  /// @return `this` object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if the number of elements satisfying the given condition is ≠ n.
  @Override
  public AtomicReferenceArrayAssert<T> areExactly(int times, Condition<? super T> condition) {
    return executeAssertion(() -> ArrayElementsAssertions.assertAreExactly(info, assertionErrorCreator, array, times, condition));
  }

  /// Verifies that there is **at least _one_** element in the actual AtomicReferenceArray satisfying the given
  /// condition.
  ///
  /// This method is an alias for `haveAtLeast(1, condition)`.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<BasketBallPlayer> bullsPlayers = new AtomicReferenceArray<>(new BasketBallPlayer[] { butler, rose });
  ///
  /// // potentialMvp is a Condition<BasketBallPlayer>
  /// assertThat(bullsPlayers).haveAtLeastOne(potentialMvp);
  /// ```
  ///
  /// @see #haveAtLeast(int, Condition)
  @Override
  public AtomicReferenceArrayAssert<T> haveAtLeastOne(Condition<? super T> condition) {
    return haveAtLeast(1, condition);
  }

  /// Verifies that there are **at least _n_** elements in the actual AtomicReferenceArray satisfying the given
  /// condition.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<Integer> oneTwoThree = new AtomicReferenceArray<>(new Integer[] { 1, 2, 3 });
  ///
  /// Condition<Integer> oddNumber = new Condition<>(value % 2 == 1, "odd number");
  ///
  /// // assertion will pass
  /// oneTwoThree.haveAtLeast(2, oddNumber);
  ///
  /// // assertion will fail
  /// oneTwoThree.haveAtLeast(3, oddNumber);
  /// ```
  ///
  /// This method is an alias for [#areAtLeast(int, Condition)].
  @Override
  public AtomicReferenceArrayAssert<T> haveAtLeast(int times, Condition<? super T> condition) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHaveAtLeast(info, assertionErrorCreator, array, times,
                                                                            condition));
  }

  /// Verifies that there are **at most** _n_ elements in the actual AtomicReferenceArray satisfying the given
  /// condition.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<Integer> oneTwoThree = new AtomicReferenceArray<>(new Integer[] { 1, 2, 3 });
  ///
  /// Condition<Integer> oddNumber = new Condition<>(value % 2 == 1, "odd number");
  ///
  /// // assertions will pass
  /// oneTwoThree.haveAtMost(2, oddNumber);
  /// oneTwoThree.haveAtMost(3, oddNumber);
  ///
  /// // assertion will fail
  /// oneTwoThree.haveAtMost(1, oddNumber);
  /// ```
  ///
  /// This method is an alias [#areAtMost(int, Condition)].
  @Override
  public AtomicReferenceArrayAssert<T> haveAtMost(int times, Condition<? super T> condition) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHaveAtMost(info, assertionErrorCreator, array, times, condition));
  }

  /// Verifies that there are **exactly** _n_ elements in the actual AtomicReferenceArray satisfying the given
  /// condition.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<Integer> oneTwoThree = new AtomicReferenceArray<>(new Integer[] { 1, 2, 3 });
  ///
  /// Condition<Integer> oddNumber = new Condition<>(value % 2 == 1, "odd number");
  ///
  /// // assertion will pass
  /// oneTwoThree.haveExactly(2, oddNumber);
  ///
  /// // assertions will fail
  /// oneTwoThree.haveExactly(1, oddNumber);
  /// oneTwoThree.haveExactly(3, oddNumber);
  /// ```
  ///
  /// This method is an alias [#areExactly(int, Condition)].
  @Override
  public AtomicReferenceArrayAssert<T> haveExactly(int times, Condition<? super T> condition) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHaveExactly(info, assertionErrorCreator, array, times,
                                                                            condition));
  }

  /// Verifies that at least one element in the actual AtomicReferenceArray has the specified type (matching
  /// includes subclasses of the given type).
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Number> numbers = new AtomicReferenceArray<>(new Number[] { 2, 6L, 8.0 });
  ///
  /// // successful assertion:
  /// assertThat(numbers).hasAtLeastOneElementOfType(Long.class);
  ///
  /// // assertion failure:
  /// assertThat(numbers).hasAtLeastOneElementOfType(Float.class);
  /// ```
  ///
  /// @param expectedType the expected type.
  /// @return this assertion object.
  /// @throws NullPointerException if the given type is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not have any elements of the given type.
  @Override
  public AtomicReferenceArrayAssert<T> hasAtLeastOneElementOfType(Class<?> expectedType) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHasAtLeastOneElementOfType(info, assertionErrorCreator, array,
                                                                                           expectedType));
  }

  /// Verifies that all the elements in the actual AtomicReferenceArray belong to the specified type (matching includes
  /// subclasses of the given type).
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Number> numbers = new AtomicReferenceArray<>(new Number[] { 2, 6, 8 });
  ///
  /// // successful assertion:
  /// assertThat(numbers).hasOnlyElementsOfType(Integer.class);
  ///
  /// // assertion failure:
  /// assertThat(numbers).hasOnlyElementsOfType(Long.class);
  /// ```
  ///
  /// @param expectedType the expected type.
  /// @return this assertion object.
  /// @throws NullPointerException if the given type is `null`.
  /// @throws AssertionError if one element is not of the expected type.
  @Override
  public AtomicReferenceArrayAssert<T> hasOnlyElementsOfType(Class<?> expectedType) {
    return executeAssertion(() -> ArrayElementsAssertions.assertHasOnlyElementsOfType(info, assertionErrorCreator, array,
                                                                                      expectedType));
  }

  /// Verifies that all the elements in the actual AtomicReferenceArray do not belong to the specified types (including
  /// subclasses).
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Number> numbers = new AtomicReferenceArray<>(new Number[] { 2, 6, 8.0 });
  ///
  /// // successful assertion:
  /// assertThat(numbers).doesNotHaveAnyElementsOfTypes(Long.class, Float.class);
  ///
  /// // assertion failure:
  /// assertThat(numbers).doesNotHaveAnyElementsOfTypes(Long.class, Integer.class);
  /// ```
  ///
  /// @param unexpectedTypes the not expected types.
  /// @return this assertion object.
  /// @throws NullPointerException if the given types is `null`.
  /// @throws AssertionError if one element's type matches the given types.
  /// @since 2.9.0 / 3.9.0
  @Override
  public AtomicReferenceArrayAssert<T> doesNotHaveAnyElementsOfTypes(Class<?>... unexpectedTypes) {
    return executeAssertion(() -> ArrayElementsAssertions.assertDoesNotHaveAnyElementsOfTypes(info, assertionErrorCreator, array,
                                                                                              unexpectedTypes));
  }

  /// {@inheritDoc}
  @Override
  public AtomicReferenceArrayAssert<T> isSorted() {
    return executeAssertion(() -> ArrayElementsAssertions.assertIsSorted(info, assertionErrorCreator, elementComparisonStrategy,
                                                                         array));
  }

  /// {@inheritDoc}
  @Override
  public AtomicReferenceArrayAssert<T> isSortedAccordingTo(Comparator<? super T> comparator) {
    return executeAssertion(() -> ArrayElementsAssertions.assertIsSortedAccordingToComparator(info, assertionErrorCreator, array,
                                                                                              comparator));
  }

  /// Verifies that the actual AtomicReferenceArray contains all the elements of given `Iterable`, in any order.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  ///
  /// // assertion will pass
  /// assertThat(abc).containsAll(Arrays.asList("b", "c"));
  ///
  /// // assertions will fail
  /// assertThat(abc).containsAll(Arrays.asList("d"));
  /// assertThat(abc).containsAll(Arrays.asList("a", "b", "c", "d"));
  /// ```
  ///
  /// @param iterable the given `Iterable` we will get elements from.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray is `null`.
  /// @throws AssertionError if the actual AtomicReferenceArray does not contain all the elements of given `Iterable`.
  @Override
  public AtomicReferenceArrayAssert<T> containsAll(Iterable<? extends T> iterable) {
    return executeAssertion(() -> ArrayElementsAssertions.assertContainsAll(info, assertionErrorCreator,
                                                                            elementComparisonStrategy, array, iterable));
  }

  /// Use given custom comparator instead of relying on actual element type `equals` method to compare
  /// AtomicReferenceArray elements for incoming assertion checks.
  ///
  /// Custom comparator is bound to assertion instance, meaning that if a new assertion is created, it will use default
  /// comparison strategy.
  ///
  /// Examples :
  /// ```java
  /// // compares invoices by payee
  /// assertThat(invoiceArray).usingComparator(invoicePayeeComparator).isEqualTo(expectedInvoiceArray).
  ///
  /// // compares invoices by date, doesNotHaveDuplicates and contains both use the given invoice date comparator
  /// assertThat(invoiceArray).usingComparator(invoiceDateComparator).doesNotHaveDuplicates().contains(may2010Invoice)
  ///
  /// // as assertThat(invoiceArray) creates a new assertion, it falls back to standard comparison strategy
  /// // based on Invoice's equal method to compare invoiceArray elements to lowestInvoice.
  /// assertThat(invoiceArray).contains(lowestInvoice).
  ///
  /// // standard comparison : the fellowshipOfTheRing includes Gandalf but not Sauron (believe me) ...
  /// assertThat(fellowshipOfTheRing).contains(gandalf)
  ///                                .doesNotContain(sauron);
  ///
  /// // ... but if we compare only races, Sauron is in fellowshipOfTheRing because he's a Maia like Gandalf.
  /// assertThat(fellowshipOfTheRing).usingElementComparator(raceComparator)
  ///                                .contains(sauron);
  /// ```
  ///
  /// @param elementComparator the comparator to use for incoming assertion checks.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given comparator is `null`.
  @Override
  @CheckReturnValue
  public AtomicReferenceArrayAssert<T> usingElementComparator(Comparator<? super T> elementComparator) {
    this.elementComparisonStrategy = new ComparatorBasedComparisonStrategy(elementComparator);
    comparisonStrategy = new AtomicReferenceArrayElementComparisonStrategy<>(elementComparator);
    return myself;
  }

  /// {@inheritDoc}
  @Override
  @CheckReturnValue
  public AtomicReferenceArrayAssert<T> usingDefaultElementComparator() {
    this.elementComparisonStrategy = StandardComparisonStrategy.instance();
    return myself;
  }

  /// Allows to set a specific comparator for the given type of elements or their fields.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<Object> array = new AtomicReferenceArray<>(new Object[] { "some", new BigDecimal("4.2") });
  ///
  /// // assertion will pass
  /// assertThat(array).usingComparatorForType(BIG_DECIMAL_COMPARATOR, BigDecimal.class)
  ///                  .contains(new BigDecimal("4.20"));
  /// ```
  ///
  /// @param <C> the type to compare.
  /// @param comparator the [java.util.Comparator] to use
  /// @param type the [java.lang.Class] of the type of the element or element fields the comparator should be used for
  /// @return `this` assertions object
  /// @since 2.9.0 / 3.9.0
  @CheckReturnValue
  public <C> AtomicReferenceArrayAssert<T> usingComparatorForType(Comparator<C> comparator, Class<C> type) {
    if (!(elementComparisonStrategy instanceof ComparatorBasedComparisonStrategy)) {
      usingElementComparator(new ExtendedByTypesComparator(getComparatorsByType()));
    }

    getComparatorsForElementPropertyOrFieldTypes().registerComparator(type, comparator);
    getComparatorsByType().registerComparator(type, comparator);

    return myself;
  }

  /// Enable using a recursive field by field comparison strategy similar to [#usingRecursiveComparison()] but contrary
  /// to the latter **you can chain any iterable assertions after this method** (this is why this method exists).
  ///
  /// This method uses the default [RecursiveComparisonConfiguration], if you need to customize it use
  /// [#usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration)] instead.
  ///
  /// There are differences between this approach and [#usingRecursiveComparison()][#usingRecursiveComparison()]:
  ///
  /// - contrary to [RecursiveComparisonAssert], you can chain any iterable assertions after this method.
  /// - **no** comparators registered with [#usingComparatorForType(Comparator, Class)] will be used, you need to
  ///   register them in the configuration object.
  /// - the assertion errors won't be as detailed as [RecursiveComparisonAssert#isEqualTo(Object)] which shows the field
  ///   differences.
  ///
  /// This last point makes sense, take the [#contains(Object...)] assertion, it would not be relevant to report the
  /// differences of all the iterable's elements differing from the values to look for.
  ///
  /// Example:
  /// ```java
  /// public record Person(String name, boolean hasPhd) {
  /// }
  ///
  /// Person drSheldon = new Person("Sheldon Cooper", true);
  /// Person drLeonard = new Person("Leonard Hofstadter", true);
  /// Person drRaj = new Person("Raj Koothrappali", true);
  ///
  /// Person sheldon = new Person("Sheldon Cooper", true);
  /// Person leonard = new Person("Leonard Hofstadter", true);
  /// Person raj = new Person("Raj Koothrappali", true);
  /// Person howard = new Person("Howard Wolowitz", true);
  ///
  /// AtomicReferenceArray<Object> doctors = new AtomicReferenceArray<>(array(drSheldon, drLeonard, drRaj));
  /// AtomicReferenceArray<Person> people = new AtomicReferenceArray<>(array(sheldon, leonard, raj));
  ///
  /// // assertion succeeds as both lists contains equivalent items in order.
  /// assertThat(doctors).usingRecursiveFieldByFieldElementComparator()
  ///                    .containsExactlyElementsOf(List.of(sheldon, leonard, raj));
  ///
  /// // assertion fails because drLeonard and misspelledLeonard names are different.
  /// Person misspelledLeonard = new Person("Leonard Ofstater", true);
  /// assertThat(doctors).usingRecursiveFieldByFieldElementComparator()
  ///                    .contains(misspelledLeonard);
  ///
  /// // assertion fails because howard is missing and leonard is not expected.
  /// people = new AtomicReferenceArray<>(array(howard, sheldon, raj));
  /// assertThat(doctors).usingRecursiveFieldByFieldElementComparator()
  ///                    .containsExactlyInAnyOrderElementsOf(List.of(howard, sheldon, raj));
  /// ```
  ///
  /// Another point worth mentioning: **elements order does matter if the expected iterable is ordered**, for example
  /// comparing a `Set<Person>` to a `List<Person>` fails as `List` is ordered and `Set` is not.
  /// The ordering can be ignored by calling
  /// [ignoringCollectionOrder][RecursiveComparisonAssert#ignoringCollectionOrder] allowing ordered/unordered iterable
  /// comparison, note that [ignoringCollectionOrder][RecursiveComparisonAssert#ignoringCollectionOrder] is applied
  /// recursively on any nested iterable fields, if this behavior is too generic, use the more fine-grained
  /// [ignoringCollectionOrderInFields][RecursiveComparisonAssert#ignoringCollectionOrderInFields(String...)] or
  /// [ignoringCollectionOrderInFieldsMatchingRegexes][RecursiveComparisonAssert#ignoringCollectionOrderInFieldsMatchingRegexes(String...)].
  ///
  /// @return `this` assertion object.
  /// @see RecursiveComparisonConfiguration
  /// @see #usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration)
  /// @since 2.7.0 / 3.7.0 - breaking change in 3.20.0
  @CheckReturnValue
  public AtomicReferenceArrayAssert<T> usingRecursiveFieldByFieldElementComparator() {
    return usingRecursiveFieldByFieldElementComparator(new RecursiveComparisonConfiguration(info.representation()));
  }

  /// Enable using a recursive field by field comparison strategy similar to [#usingRecursiveComparison()] but contrary to the
  /// latter **you can chain any iterable assertions after this method** (this is why this method exists).
  ///
  /// The given [RecursiveComparisonConfiguration] is used to tweak the comparison behavior, for example by [ignoring collection
  /// order][RecursiveComparisonConfiguration#ignoreCollectionOrder(boolean)].
  ///
  /// RecursiveComparisonConfiguration exposes a [builder][RecursiveComparisonConfiguration.Builder] to ease setting the comparison
  /// behaviour,
  /// call [RecursiveComparisonConfiguration.builder()][RecursiveComparisonConfiguration#builder()] to start building your
  /// configuration.
  ///
  /// There are differences between this approach and [#usingRecursiveComparison()]:
  ///
  /// - contrary to [RecursiveComparisonAssert], you can chain any iterable assertions after this method.
  /// - **no** comparators registered with [AbstractIterableAssert#usingComparatorForType(Comparator, Class)] will be used, you
  ///   need to register them in the configuration object.
  /// - the assertion errors won't be as detailed as [RecursiveComparisonAssert#isEqualTo(Object)] which shows the field
  ///   differences.
  ///
  /// This last point makes sense, take the [#contains(Object...)] assertion, it would not be relevant to report the differences of
  /// all the iterable's elements differing from the values to look for.
  ///
  /// Example:
  ///
  /// ```java
  /// public record Person(String name, boolean hasPhd) {
  /// }
  ///
  /// Person drSheldon = new Person("Sheldon Cooper", true);
  /// Person drLeonard = new Person("Leonard Hofstadter", true);
  /// Person drRaj = new Person("Raj Koothrappali", true);
  ///
  /// Person sheldon = new Person("Sheldon Cooper", false);
  /// Person leonard = new Person("Leonard Hofstadter", false);
  /// Person raj = new Person("Raj Koothrappali", false);
  /// Person howard = new Person("Howard Wolowitz", false);
  ///
  /// AtomicReferenceArray<Object> doctors = new AtomicReferenceArray<>(array(drSheldon, drLeonard, drRaj));
  /// AtomicReferenceArray<Person> people = new AtomicReferenceArray<>(array(sheldon, leonard, raj));
  ///
  /// RecursiveComparisonConfiguration configuration = RecursiveComparisonConfiguration.builder()
  ///                                                                                  .withIgnoredFields("hasPhd")
  ///                                                                                  .build();
  ///
  /// // assertion succeeds: as both lists contains equivalent items in order since we ignored the hasPhd field
  /// assertThat(doctors).usingRecursiveFieldByFieldElementComparator(configuration)
  ///                    .containsExactlyElementsOf(List.of(sheldon, leonard, raj));
  ///
  /// // assertion fails because leonard names are different.
  /// Person misspelledLeonard = new Person("Leonard Ofstater", true);
  /// assertThat(doctors).usingRecursiveFieldByFieldElementComparator(configuration)
  ///                    .contains(leonard);
  ///
  /// // assertion fails because howard is missing and leonard is not expected.
  /// people = new AtomicReferenceArray<>(array(howard, sheldon, raj));
  /// assertThat(doctors).usingRecursiveFieldByFieldElementComparator(configuration)
  ///                    .containsExactlyInAnyOrderElementsOf(List.of(howard, sheldon, raj));
  /// ```
  /// See [RecursiveComparisonAssert#isEqualTo(Object)] for recursive comparison details.
  ///
  /// A point worth mentioning: **elements order does matter if the expected iterable is ordered**, for example comparing a
  /// `Set<Person>` to a `List<Person>` fails as `List` is ordered and `Set` is not. The ordering can be ignored by calling
  /// [ignoringCollectionOrder][RecursiveComparisonAssert#ignoringCollectionOrder] allowing ordered/unordered iterable comparison,
  /// note that [ignoringCollectionOrder][RecursiveComparisonAssert#ignoringCollectionOrder] is applied recursively on any nested
  /// iterable fields, if this behavior is too generic,
  /// use the more fine-grained
  /// [ignoringCollectionOrderInFields][RecursiveComparisonAssert#ignoringCollectionOrderInFields(String...)] or
  /// [ignoringCollectionOrderInFieldsMatchingRegexes][RecursiveComparisonAssert#ignoringCollectionOrderInFieldsMatchingRegexes(String...)].
  ///
  /// @param configuration the recursive comparison configuration.
  ///
  /// @return `this` assertion object.
  /// @see RecursiveComparisonConfiguration
  /// @since 3.20.0
  public AtomicReferenceArrayAssert<T> usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration configuration) {
    return usingElementComparator(new ConfigurableRecursiveFieldByFieldComparator(configuration));
  }

  /// The assertions chained after this method will use a recursive field by field comparison on the given fields (including
  /// inherited fields) instead of relying on the element `equals` method.
  /// This is handy when the element `equals` method is not overridden or implemented as you expect.
  ///
  /// Nested fields are supported and are expressed like: `name.first`
  ///
  /// The comparison is **recursive**: elements are compared field by field, if a field type has fields they are also compared
  /// field by field (and so on).
  ///
  /// Example:
  ///
  /// ```java
  /// Player derrickRose = new Player(new Name("Derrick", "Rose"), "Chicago Bulls");
  /// derrickRose.nickname = new Name("Crazy", "Dunks");
  ///
  /// Player jalenRose = new Player(new Name("Jalen", "Rose"), "Chicago Bulls");
  /// jalenRose.nickname = new Name("Crazy", "Defense");
  ///
  /// // assertion succeeds as all compared fields match
  /// assertThat(atomicArray(derrickRose)).usingRecursiveFieldByFieldElementComparatorOnFields("name.last", "team",
  ///                                                                                          "nickname.first")
  ///                                     .contains(jalenRose);
  ///
  /// // assertion fails, name.first values differ
  /// assertThat(atomicArray(derrickRose)).usingRecursiveFieldByFieldElementComparatorOnFields("name")
  ///                                     .contains(jalenRose);
  /// ```
  /// This method is actually a shortcut of
  /// [#usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration)] with a configuration
  /// comparing only the given fields, the previous example can be written as:
  ///
  /// ```java
  /// RecursiveComparisonConfiguration configuration = RecursiveComparisonConfiguration.builder()
  ///                                                                                  .withComparedFields("name.last", "team",
  ///                                                                                                      "nickname.first")
  ///                                                                                  .build();
  ///
  /// assertThat(atomicArray(derrickRose)).usingRecursiveFieldByFieldElementComparator(configuration)
  ///                                     .contains(jalenRose);
  /// ```
  /// See [RecursiveComparisonAssert#isEqualTo(Object)] for recursive comparison details.
  ///
  /// @param fields the field names to include in the elements comparison.
  /// @return `this` assertion object.
  /// @see #usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration)
  /// @since 3.20.0
  @CheckReturnValue
  public AtomicReferenceArrayAssert<T> usingRecursiveFieldByFieldElementComparatorOnFields(String... fields) {
    RecursiveComparisonConfiguration recursiveComparisonConfiguration = RecursiveComparisonConfiguration.builder()
                                                                                                        .withComparedFields(fields)
                                                                                                        .build();
    return usingRecursiveFieldByFieldElementComparator(recursiveComparisonConfiguration);
  }

  /// The assertions chained after this method will use a recursive field by field comparison on all fields (including inherited
  /// fields) **except** the given ones instead of relying on the element `equals` method.
  /// This is handy when the element `equals` method is not overridden or implemented as you expect.
  ///
  /// Nested fields are supported and are expressed like: `name.first`
  ///
  /// The comparison is **recursive**: elements are compared field by field, if a field type has fields they are also compared
  /// field by field (and so on).
  ///
  /// Example:
  ///
  /// ```java
  /// Player derrickRose = new Player(new Name("Derrick", "Rose"), "Chicago Bulls");
  /// derrickRose.nickname = new Name("Crazy", "Dunks");
  ///
  /// Player jalenRose = new Player(new Name("Jalen", "Rose"), "Chicago Bulls");
  /// jalenRose.nickname = new Name("Crazy", "Defense");
  ///
  /// // assertion succeeds
  /// assertThat(atomicArray(derrickRose)).usingRecursiveFieldByFieldElementComparatorIgnoringFields("name.first", "nickname.last")
  ///                                     .contains(jalenRose);
  ///
  /// // assertion fails, names are ignored but nicknames are not and nickname.last values differ
  /// assertThat(atomicArray(derrickRose)).usingRecursiveFieldByFieldElementComparatorIgnoringFields("name")
  ///                                     .contains(jalenRose);
  /// ```
  /// This method is actually a shortcut of
  /// [#usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration)] with a configuration ignoring
  /// the given fields, the previous example can be written as:
  ///
  /// ```java
  /// RecursiveComparisonConfiguration configuration = RecursiveComparisonConfiguration.builder()
  ///                                                                                  .withIgnoredFields("name.first",
  ///                                                                                                     "nickname.last")
  ///                                                                                  .build();
  ///
  /// assertThat(atomicArray(derrickRose)).usingRecursiveFieldByFieldElementComparator(configuration)
  ///                                     .contains(jalenRose);
  /// ```
  /// See [RecursiveComparisonAssert#isEqualTo(Object)] for recursive comparison details.
  ///
  /// @param fields the field names to exclude in the elements comparison.
  /// @return `this` assertion object.
  /// @see #usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration)
  /// @since 3.20.0
  @CheckReturnValue
  public AtomicReferenceArrayAssert<T> usingRecursiveFieldByFieldElementComparatorIgnoringFields(String... fields) {
    RecursiveComparisonConfiguration recursiveComparisonConfiguration = RecursiveComparisonConfiguration.builder()
                                                                                                        .withIgnoredFields(fields)
                                                                                                        .build();
    return usingRecursiveFieldByFieldElementComparator(recursiveComparisonConfiguration);
  }

  /// Extract the values of given field or property from the array's elements under test into a new array, this new
  /// array becoming the array under test.
  ///
  /// It allows you to test a field/property of the array's elements instead of testing the elements themselves, which
  /// can be much less work !
  ///
  /// Let's take an example to make things clearer :
  /// ```java
  /// // Build a array of TolkienCharacter, a TolkienCharacter has a name (String) and a Race (a class)
  /// // they can be public field or properties, both works when extracting their values.
  /// AtomicReferenceArray<TolkienCharacter> fellowshipOfTheRing = new AtomicReferenceArray<>(new TolkienCharacter[]{
  ///   new TolkienCharacter("Frodo", 33, HOBBIT),
  ///   new TolkienCharacter("Sam", 38, HOBBIT),
  ///   new TolkienCharacter("Gandalf", 2020, MAIA),
  ///   new TolkienCharacter("Legolas", 1000, ELF),
  ///   new TolkienCharacter("Pippin", 28, HOBBIT),
  ///   new TolkienCharacter("Gimli", 139, DWARF),
  ///   new TolkienCharacter("Aragorn", 87, MAN,
  ///   new TolkienCharacter("Boromir", 37, MAN)
  /// };
  ///
  /// // let's verify the names of TolkienCharacter in fellowshipOfTheRing :
  ///
  /// assertThat(fellowshipOfTheRing).extracting("name")
  ///           .contains("Boromir", "Gandalf", "Frodo")
  ///           .doesNotContain("Sauron", "Elrond");
  ///
  /// // you can also extract nested field/property like the name of Race :
  ///
  /// assertThat(fellowshipOfTheRing).extracting("race.name")
  ///                                .contains("Hobbit", "Elf")
  ///                                .doesNotContain("Orc");
  /// ```
  ///
  /// A property with the given name is looked for first, if it does not exist then a field with the given name
  /// is looked for.
  ///
  /// Note that the order of extracted field/property values is consistent with the array order.
  ///
  /// @param fieldOrProperty the field/property to extract from the array under test
  /// @return a new assertion object whose object under test is the array of extracted field/property values.
  /// @throws org.assertj.core.util.introspection.IntrospectionError if no field or property exists with the given name
  /// @since 2.7.0 / 3.7.0
  @CheckReturnValue
  public ObjectArrayAssert<Object> extracting(String fieldOrProperty) {
    Object[] values = FieldsOrPropertiesExtractor.extract(array, byName(fieldOrProperty));
    String extractedDescription = extractedDescriptionOf(fieldOrProperty);
    Description description = info.descriptionOrDefault(extractedDescription);
    return new ObjectArrayAssert<>(values).withAssertionState(myself).as(description);
  }

  /// Extract the values of given field or property from the array's elements under test into a new array, this new
  /// array becoming the array under test with type.
  ///
  /// It allows you to test a field/property of the array's elements instead of testing the elements themselves, which
  /// can be much less work !
  ///
  /// Let's take an example to make things clearer :
  /// ```java
  /// // Build an array of TolkienCharacter, a TolkienCharacter has a name (String) and a Race (a class)
  /// // they can be public field or properties, both works when extracting their values.
  /// AtomicReferenceArray<TolkienCharacter> fellowshipOfTheRing = new AtomicReferenceArray<>(new TolkienCharacter[]{
  ///   new TolkienCharacter("Frodo", 33, HOBBIT),
  ///   new TolkienCharacter("Sam", 38, HOBBIT),
  ///   new TolkienCharacter("Gandalf", 2020, MAIA),
  ///   new TolkienCharacter("Legolas", 1000, ELF),
  ///   new TolkienCharacter("Pippin", 28, HOBBIT),
  ///   new TolkienCharacter("Gimli", 139, DWARF),
  ///   new TolkienCharacter("Aragorn", 87, MAN,
  ///   new TolkienCharacter("Boromir", 37, MAN)
  /// };
  ///
  /// // let's verify the names of TolkienCharacter in fellowshipOfTheRing :
  ///
  /// assertThat(fellowshipOfTheRing).extracting("name", String.class)
  ///           .contains("Boromir", "Gandalf", "Frodo")
  ///           .doesNotContain("Sauron", "Elrond");
  ///
  /// // you can also extract nested field/property like the name of Race :
  ///
  /// assertThat(fellowshipOfTheRing).extracting("race.name", String.class)
  ///                                .contains("Hobbit", "Elf")
  ///                                .doesNotContain("Orc");
  /// ```
  ///
  /// A property with the given name is looked for first, if it does not exist then a field with the given name
  /// is looked for.
  ///
  /// Note that the order of extracted field/property values is consistent with the order of the array under test.
  ///
  /// @param <P> the extracted type
  /// @param fieldOrProperty the field/property to extract from the array under test
  /// @param extractingType type to return
  /// @return a new assertion object whose object under test is the array of extracted field/property values.
  /// @throws org.assertj.core.util.introspection.IntrospectionError if no field or property exists with the given name
  /// @since 2.7.0 / 3.7.0
  @CheckReturnValue
  public <P> ObjectArrayAssert<P> extracting(String fieldOrProperty, Class<P> extractingType) {
    @SuppressWarnings("unchecked")
    P[] values = (P[]) FieldsOrPropertiesExtractor.extract(array, byName(fieldOrProperty));
    String extractedDescription = extractedDescriptionOf(fieldOrProperty);
    Description description = info.descriptionOrDefault(extractedDescription);
    return new ObjectArrayAssert<>(values).withAssertionState(myself).as(description);
  }

  /// Extract the values of given fields/properties from the array's elements under test into a new array composed of
  /// Tuple (a simple data structure), this new array becoming the array under test.
  ///
  /// It allows you to test fields/properties of the array's elements instead of testing the elements themselves, it
  /// can be sometimes much less work !
  ///
  /// The Tuple data corresponds to the extracted values of the given fields/properties, for instance if you ask to
  /// extract "id", "name" and "email" then each Tuple data will be composed of id, name and email extracted from the
  /// element of the initial array (the Tuple's data order is the same as the given fields/properties order).
  ///
  /// Let's take an example to make things clearer :
  /// ```java
  /// // Build an array of TolkienCharacter, a TolkienCharacter has a name (String) and a Race (a class)
  /// // they can be public field or properties, both works when extracting their values.
  /// AtomicReferenceArray<TolkienCharacter> fellowshipOfTheRing = new AtomicReferenceArray<>(new TolkienCharacter[]{
  ///   new TolkienCharacter("Frodo", 33, HOBBIT),
  ///   new TolkienCharacter("Sam", 38, HOBBIT),
  ///   new TolkienCharacter("Gandalf", 2020, MAIA),
  ///   new TolkienCharacter("Legolas", 1000, ELF),
  ///   new TolkienCharacter("Pippin", 28, HOBBIT),
  ///   new TolkienCharacter("Gimli", 139, DWARF),
  ///   new TolkienCharacter("Aragorn", 87, MAN,
  ///   new TolkienCharacter("Boromir", 37, MAN)
  /// };
  ///
  /// // let's verify 'name' and 'age' of some TolkienCharacter in fellowshipOfTheRing :
  ///
  /// assertThat(fellowshipOfTheRing).extracting("name", "age")
  ///                                .contains(tuple("Boromir", 37),
  ///                                          tuple("Sam", 38),
  ///                                          tuple("Legolas", 1000));
  ///
  ///
  /// // extract 'name', 'age' and Race name values.
  ///
  /// assertThat(fellowshipOfTheRing).extracting("name", "age", "race.name")
  ///                                .contains(tuple("Boromir", 37, "Man"),
  ///                                          tuple("Sam", 38, "Hobbit"),
  ///                                          tuple("Legolas", 1000, "Elf"));
  /// ```
  ///
  /// A property with the given name is looked for first, if it does not exist a field with the given name is looked
  /// for.
  ///
  /// Note that the order of extracted property/field values is consistent with the iteration order of the array under
  /// test.
  ///
  /// @param propertiesOrFields the properties/fields to extract from the initial array under test
  /// @return a new assertion object whose object under test is the list of Tuple with extracted properties/fields
  ///         values as data.
  /// @throws org.assertj.core.util.introspection.IntrospectionError if one of the given name does not match a field or
  ///           property in one of the initial Iterable's element.
  @CheckReturnValue
  public ObjectArrayAssert<Tuple> extracting(String... propertiesOrFields) {
    Object[] values = FieldsOrPropertiesExtractor.extract(array, byName(propertiesOrFields));
    Tuple[] result = Arrays.copyOf(values, values.length, Tuple[].class);
    String extractedDescription = extractedDescriptionOf(propertiesOrFields);
    Description description = info.descriptionOrDefault(extractedDescription);
    return new ObjectArrayAssert<>(result).withAssertionState(myself).as(description);
  }

  /// Extract the values from the array's elements by applying an extracting function on them. The returned
  /// array becomes a new object under test.
  ///
  /// It allows to test values from the elements in safer way than by using [#extracting(String)], as it
  /// doesn't utilize introspection.
  ///
  /// Let's take a look an example:
  /// ```java
  /// // Build a list of TolkienCharacter, a TolkienCharacter has a name, and age and a Race (a specific class)
  /// // they can be public field or properties, both can be extracted.
  /// AtomicReferenceArray<TolkienCharacter> fellowshipOfTheRing = new AtomicReferenceArray<>(new TolkienCharacter[]{
  ///   new TolkienCharacter("Frodo", 33, HOBBIT),
  ///   new TolkienCharacter("Sam", 38, HOBBIT),
  ///   new TolkienCharacter("Gandalf", 2020, MAIA),
  ///   new TolkienCharacter("Legolas", 1000, ELF),
  ///   new TolkienCharacter("Pippin", 28, HOBBIT),
  ///   new TolkienCharacter("Gimli", 139, DWARF),
  ///   new TolkienCharacter("Aragorn", 87, MAN,
  ///   new TolkienCharacter("Boromir", 37, MAN)
  /// };
  ///
  ///
  /// // this extracts the race
  /// Function<TolkienCharacter, Race> race = new Function<TolkienCharacter, Race>() {
  ///    @Override
  ///    public Race extract(TolkienCharacter input) {
  ///        return input.getRace();
  ///    }
  /// }
  ///
  /// // fellowship has hobbits, right, my presioussss?
  /// assertThat(fellowshipOfTheRing).extracting(race).contains(HOBBIT);
  /// ```
  ///
  /// Note that the order of extracted property/field values is consistent with the iteration order of the Iterable under
  /// test, for example if it's a [java.util.HashSet], you won't be able to make any assumptions on the extracted values
  /// order.
  ///
  /// **Extractors returning a wildcard-parameterized type**
  ///
  /// Extractors returning a type with wildcards, such as `Class<?>`, are subject to the same limitation described in
  /// [AbstractIterableAssert#extracting(Function)], which can be worked around by specifying `U` explicitly, e.g.
  /// `.<Class<?>> extracting(Object::getClass)`.
  ///
  /// This overload is planned for removal in AssertJ 4.0, but is not deprecated in 3.x because the compiler's
  /// overload resolution favors this one over [#extracting(Function)] for lambdas and method references, even when
  /// they do not throw checked exceptions.
  ///
  /// @param <U> the extracted values type
  /// @param extractor the object transforming input object to desired one
  /// @return a new assertion object whose object under test is the list of values extracted
  /// @since 2.7.0 / 3.7.0
  @CheckReturnValue
  public <U> ObjectArrayAssert<U> extracting(Function<? super T, U> extractor) {
    U[] extracted = FieldsOrPropertiesExtractor.extract(array, extractor);
    return new ObjectArrayAssert<>(extracted).withAssertionState(myself);
  }

  /// Extract the Iterable values from the array's elements by applying an Iterable extracting function on them
  /// and concatenating the result lists into an array which becomes the new object under test.
  ///
  /// It allows testing the results of extracting values that are represented by Iterables.
  ///
  /// For example:
  /// ```java
  /// CartoonCharacter bart = new CartoonCharacter("Bart Simpson");
  /// CartoonCharacter lisa = new CartoonCharacter("Lisa Simpson");
  /// CartoonCharacter maggie = new CartoonCharacter("Maggie Simpson");
  /// CartoonCharacter homer = new CartoonCharacter("Homer Simpson");
  /// homer.addChildren(bart, lisa, maggie);
  ///
  /// CartoonCharacter pebbles = new CartoonCharacter("Pebbles Flintstone");
  /// CartoonCharacter fred = new CartoonCharacter("Fred Flintstone");
  /// fred.getChildren().add(pebbles);
  ///
  /// Function<CartoonCharacter, List<CartoonCharacter>> childrenOf = CartoonCharacter::getChildren;
  ///
  /// AtomicReferenceArray<CartoonCharacter> parents = new AtomicReferenceArray<>(new CartoonCharacter[] { homer, fred });
  /// // check children
  /// assertThat(parents).flatExtracting(childrenOf)
  ///                    .containsOnly(bart, lisa, maggie, pebbles);
  /// ```
  ///
  /// The order of extracted values is consisted with both the order of the collection itself, and the extracted
  /// collections.
  ///
  /// @param <U> the type of elements to extract.
  /// @param <C> the type of collection to flat/extract.
  /// @param extractor the object transforming input object to an Iterable of desired ones
  /// @return a new assertion object whose object under test is the list of values extracted
  /// @since 2.7.0 / 3.7.0
  @CheckReturnValue
  public <U, C extends Collection<U>> ObjectArrayAssert<U> flatExtracting(Function<? super T, C> extractor) {
    return doFlatExtracting(extractor);
  }

  private <U, C extends Collection<U>> ObjectArrayAssert<U> doFlatExtracting(Function<? super T, C> extractor) {
    List<U> result = FieldsOrPropertiesExtractor.extract(Arrays.asList(array), extractor).stream()
                                                .flatMap(Collection::stream).collect(toList());
    return new ObjectArrayAssert<>(toArray(result));
  }

  /// Extract from array's elements the Iterable/Array values corresponding to the given property/field name and
  /// concatenate them into a single array becoming the new object under test.
  ///
  /// It allows testing the elements of extracting values that are represented by iterables or arrays.
  ///
  /// For example:
  /// ```java
  /// CartoonCharacter bart = new CartoonCharacter("Bart Simpson");
  /// CartoonCharacter lisa = new CartoonCharacter("Lisa Simpson");
  /// CartoonCharacter maggie = new CartoonCharacter("Maggie Simpson");
  /// CartoonCharacter homer = new CartoonCharacter("Homer Simpson");
  /// homer.addChildren(bart, lisa, maggie);
  ///
  /// CartoonCharacter pebbles = new CartoonCharacter("Pebbles Flintstone");
  /// CartoonCharacter fred = new CartoonCharacter("Fred Flintstone");
  /// fred.getChildren().add(pebbles);
  ///
  /// AtomicReferenceArray<CartoonCharacter> parents = new AtomicReferenceArray<>(new CartoonCharacter[] { homer, fred });
  /// // check children
  /// assertThat(parents).flatExtracting("children")
  ///                    .containsOnly(bart, lisa, maggie, pebbles);
  /// ```
  ///
  /// The order of extracted values is consisted with both the order of the collection itself, and the extracted
  /// collections.
  ///
  /// @param propertyName the object transforming input object to an Iterable of desired ones
  /// @return a new assertion object whose object under test is the list of values extracted
  /// @throws IllegalArgumentException if one of the extracted property value was not an array or an iterable.
  /// @since 2.7.0 / 3.7.0
  @CheckReturnValue
  public ObjectArrayAssert<Object> flatExtracting(String propertyName) {
    List<Object> extractedValues = newArrayList();
    List<?> extractedGroups = FieldsOrPropertiesExtractor.extract(Arrays.asList(array), byName(propertyName));
    for (Object group : extractedGroups) {
      // expecting AtomicReferenceArray to be an iterable or an array
      if (isArray(group)) {
        int size = Array.getLength(group);
        for (int i = 0; i < size; i++) {
          extractedValues.add(Array.get(group, i));
        }
      } else if (group instanceof Iterable<?> iterable) {
        for (Object value : iterable) {
          extractedValues.add(value);
        }
      } else {
        CommonValidations.wrongElementTypeForFlatExtracting(group);
      }
    }
    return new ObjectArrayAssert<>(extractedValues.toArray()).withAssertionState(myself);
  }

  /// Extract the result of given method invocation from the array's elements under test into a new array, this new
  /// array becoming the array under test.
  ///
  /// It allows you to test a method results of the array's elements instead of testing the elements themselves, which
  /// can be much less work!
  ///
  /// It is especially useful for classes that does not conform to the Java Bean's getter specification (i.e. public
  /// String toString() or public String status() instead of public String getStatus()).
  ///
  /// Let's take an example to make things clearer :
  /// ```java
  /// // Build a array of WesterosHouse, a WesterosHouse has a method: public String sayTheWords()
  /// AtomicReferenceArray<WesterosHouse> greatHousesOfWesteros = new AtomicReferenceArray<>(new WesterosHouse[] {
  ///     new WesterosHouse("Stark", "Winter is Coming"),
  ///     new WesterosHouse("Lannister", "Hear Me Roar!"),
  ///     new WesterosHouse("Greyjoy", "We Do Not Sow"),
  ///     new WesterosHouse("Baratheon", "Our is the Fury"),
  ///     new WesterosHouse("Martell", "Unbowed, Unbent, Unbroken"),
  ///     new WesterosHouse("Tyrell", "Growing Strong") });
  ///
  /// // let's verify the words of the great houses of Westeros:
  /// assertThat(greatHousesOfWesteros).extractingResultOf("sayTheWords")
  ///                                  .contains("Winter is Coming", "We Do Not Sow", "Hear Me Roar")
  ///                                  .doesNotContain("Lannisters always pay their debts");
  /// ```
  ///
  /// Following requirements have to be met to extract method results:
  ///
  /// - method has to be public,
  /// - method cannot accept any arguments,
  /// - method cannot return void.
  ///
  /// Note that the order of extracted values is consistent with the order of the array under test.
  ///
  /// @param method the name of the method which result is to be extracted from the array under test
  /// @return a new assertion object whose object under test is the array of extracted values.
  /// @throws IllegalArgumentException if no method exists with the given name, or method is not public, or method does
  ///           return void, or method accepts arguments.
  /// @since 2.7.0 / 3.7.0
  @CheckReturnValue
  public ObjectArrayAssert<Object> extractingResultOf(String method) {
    Object[] values = FieldsOrPropertiesExtractor.extract(array, resultOf(method));
    String extractedDescription = extractedDescriptionOfMethod(method);
    Description description = info.descriptionOrDefault(extractedDescription);
    return new ObjectArrayAssert<>(values).withAssertionState(myself).as(description);
  }

  /// Extract the result of given method invocation from the array's elements under test into a new array, this new
  /// array becoming the array under test.
  ///
  /// It allows you to test a method results of the array's elements instead of testing the elements themselves, which
  /// can be much less work!
  ///
  /// It is especially useful for classes that do not conform to the Java Bean's getter specification (i.e. public
  /// String toString() or public String status() instead of public String getStatus()).
  ///
  /// Let's take an example to make things clearer :
  /// ```java
  /// // Build a array of WesterosHouse, a WesterosHouse has a method: public String sayTheWords()
  /// AtomicReferenceArray<WesterosHouse> greatHousesOfWesteros = new AtomicReferenceArray<>(new WesterosHouse[] {
  ///     new WesterosHouse("Stark", "Winter is Coming"),
  ///     new WesterosHouse("Lannister", "Hear Me Roar!"),
  ///     new WesterosHouse("Greyjoy", "We Do Not Sow"),
  ///     new WesterosHouse("Baratheon", "Our is the Fury"),
  ///     new WesterosHouse("Martell", "Unbowed, Unbent, Unbroken"),
  ///     new WesterosHouse("Tyrell", "Growing Strong") });
  ///
  /// // let's verify the words of the great houses of Westeros:
  /// assertThat(greatHousesOfWesteros).extractingResultOf("sayTheWords", String.class)
  ///                                  .contains("Winter is Coming", "We Do Not Sow", "Hear Me Roar")
  ///                                  .doesNotContain("Lannisters always pay their debts");
  /// ```
  ///
  /// Following requirements have to be met to extract method results:
  ///
  /// - method has to be public,
  /// - method can not accept any arguments,
  /// - method can not return void.
  ///
  /// Note that the order of extracted values is consistent with the order of the array under test.
  ///
  /// @param <P> the extracted type
  /// @param method the name of the method which result is to be extracted from the array under test
  /// @param extractingType type to return
  /// @return a new assertion object whose object under test is the array of extracted values.
  /// @throws IllegalArgumentException if no method exists with the given name, or method is not public, or method does
  ///           return void, or method accepts arguments.
  /// @since 2.7.0 / 3.7.0
  @CheckReturnValue
  public <P> ObjectArrayAssert<P> extractingResultOf(String method, Class<P> extractingType) {
    @SuppressWarnings("unchecked")
    P[] values = (P[]) FieldsOrPropertiesExtractor.extract(array, resultOf(method));
    String extractedDescription = extractedDescriptionOfMethod(method);
    Description description = info.descriptionOrDefault(extractedDescription);
    return new ObjectArrayAssert<>(values).withAssertionState(myself).as(description);
  }

  /// Enable hexadecimal object representation of Iterable elements instead of standard java representation in error
  /// messages.
  ///
  /// It can be useful to better understand what the error was with a more meaningful error message.
  ///
  /// Example
  /// ```java
  /// AtomicReferenceArray<Byte> bytes = new AtomicReferenceArray<>(new Byte[] { 0x10, 0x20 });
  /// assertThat(bytes).inHexadecimal().contains(new Byte[] { 0x30 });
  /// ```
  ///
  /// With standard error message:
  /// ```java
  /// Expecting:
  ///  <[16, 32]>
  /// to contain:
  ///  <[48]>
  /// but could not find:
  ///  <[48]>
  /// ```
  ///
  /// With Hexadecimal error message:
  /// ```java
  /// Expecting:
  ///  <[0x10, 0x20]>
  /// to contain:
  ///  <[0x30]>
  /// but could not find:
  ///  <[0x30]>
  /// ```
  ///
  /// @return `this` assertion object.
  /// @since 2.7.0 / 3.7.0
  @Override
  @CheckReturnValue
  public AtomicReferenceArrayAssert<T> inHexadecimal() {
    return super.inHexadecimal();
  }

  @Override
  @CheckReturnValue
  public AtomicReferenceArrayAssert<T> inBinary() {
    return super.inBinary();
  }

  /// Filter the array under test keeping only elements having a property or field equal to `expectedValue`, the
  /// property/field is specified by `propertyOrFieldName` parameter.
  ///
  /// The filter first tries to get the value from a property (named `propertyOrFieldName`), if no such property exists
  /// it tries to read the value from a field. Reading private fields is supported by default, this can be globally
  /// disabled by calling
  /// [Assertions.setAllowExtractingPrivateFields(false)][Assertions#setAllowExtractingPrivateFields(boolean)].
  ///
  /// If the field is an array or a list, you can access a specific elements using brackets notation,
  /// ex: `friends[1]` to get the second element of the friends array/list field.
  ///
  /// When reading **nested** property/field, if an intermediate value is null the whole nested property/field is
  /// considered to be null, thus reading "address.street.name" value will return null if "street" value is null.
  ///
  /// As an example, let's check all employees 800 years old (yes, special employees):
  /// ```java
  /// Employee yoda = new Employee(1L, new Name("Yoda"), 800);
  /// Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
  /// Employee luke = new Employee(3L, new Name("Luke", "Skywalker"), 26);
  /// Employee noname = new Employee(4L, null, 50);
  ///
  /// AtomicReferenceArray<Employee> employees = new AtomicReferenceArray<>(new Employee[] { yoda, luke, obiwan, noname });
  ///
  /// assertThat(employees).filteredOn("age", 800)
  ///                      .containsOnly(yoda, obiwan);
  /// ```
  ///
  /// Nested properties/fields are supported:
  /// ```java
  /// // Name is bean class with 'first' and 'last' String properties
  ///
  /// // name is null for noname => it does not match the filter on "name.first"
  /// assertThat(employees).filteredOn("name.first", "Luke")
  ///                      .containsOnly(luke);
  ///
  /// assertThat(employees).filteredOn("name.last", "Vader")
  ///                      .isEmpty();
  /// ```
  ///
  /// If you want to filter on null value, use [#filteredOnNull(String)] as Java will resolve the call to
  /// [#filteredOn(String, FilterOperator)] instead of this method.
  ///
  /// An [org.assertj.core.util.introspection.IntrospectionError] is thrown if the given propertyOrFieldName can't be
  /// found in one of the array elements.
  ///
  /// You can chain filters:
  /// ```java
  /// // fellowshipOfTheRing is an array of TolkienCharacter having race and name fields
  /// // 'not' filter is statically imported from Assertions.not
  ///
  /// assertThat(fellowshipOfTheRing).filteredOn("race.name", "Man")
  ///                                .filteredOn("name", not("Boromir"))
  ///                                .containsOnly(aragorn);
  /// ```
  /// If you need more complex filter, use [#filteredOn(Condition)] and provide a [Condition] to specify the
  /// filter to apply.
  ///
  /// @param propertyOrFieldName the name of the property or field to read
  /// @param expectedValue the value to compare element's property or field with
  /// @return a new assertion object with the filtered array under test
  /// @throws IllegalArgumentException if the given propertyOrFieldName is `null` or empty.
  /// @throws org.assertj.core.util.introspection.IntrospectionError if the given propertyOrFieldName can't be found in
  ///           one of the array elements.
  /// @since 2.7.0 / 3.7.0
  @CheckReturnValue
  public AtomicReferenceArrayAssert<T> filteredOn(String propertyOrFieldName, Object expectedValue) {
    return internalFilteredOn(propertyOrFieldName, expectedValue);
  }

  /// Filter the array under test keeping only elements whose property or field specified by `propertyOrFieldName`
  /// is null.
  ///
  /// exists it tries to read the value from a field. Reading private fields is supported by default, this can be
  /// globally disabled by calling
  /// [Assertions.setAllowExtractingPrivateFields(false)][Assertions#setAllowExtractingPrivateFields(boolean)].
  ///
  /// If the field is an array or a list, you can access a specific elements using brackets notation,
  /// ex: `friends[1]` to get the second element of the friends array/list field.
  ///
  /// When reading **nested** property/field, if an intermediate value is null the whole nested property/field is
  /// considered to be null, thus reading "address.street.name" value will return null if "street" value is null.
  ///
  /// As an example, let's check all employees 800 years old (yes, special employees):
  /// ```java
  /// Employee yoda = new Employee(1L, new Name("Yoda"), 800);
  /// Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
  /// Employee luke = new Employee(3L, new Name("Luke", "Skywalker"), 26);
  /// Employee noname = new Employee(4L, null, 50);
  ///
  /// AtomicReferenceArray<Employee> employees = new AtomicReferenceArray<>(new Employee[] { yoda, luke, obiwan, noname });
  ///
  /// assertThat(employees).filteredOnNull("name")
  ///                      .containsOnly(noname);
  /// ```
  ///
  /// Nested properties/fields are supported:
  /// ```java
  /// // Name is bean class with 'first' and 'last' String properties
  ///
  /// assertThat(employees).filteredOnNull("name.last")
  ///                      .containsOnly(yoda, obiwan, noname);
  /// ```
  ///
  /// An [org.assertj.core.util.introspection.IntrospectionError] is thrown if the given propertyOrFieldName can't be
  /// found in one of the array elements.
  ///
  /// If you need more complex filter, use [#filteredOn(Condition)] and provide a [Condition] to specify the
  /// filter to apply.
  ///
  /// @param propertyOrFieldName the name of the property or field to read
  /// @return a new assertion object with the filtered array under test
  /// @throws org.assertj.core.util.introspection.IntrospectionError if the given propertyOrFieldName can't be found in
  ///           one of the array elements.
  /// @since 2.7.0 / 3.7.0
  @CheckReturnValue
  public AtomicReferenceArrayAssert<T> filteredOnNull(String propertyOrFieldName) {
    // call internalFilteredOn to avoid double proxying in soft assertions
    return internalFilteredOn(propertyOrFieldName, null);
  }

  /// Filter the array under test keeping only elements having a property or field matching the filter expressed with
  /// the [FilterOperator], the property/field is specified by `propertyOrFieldName` parameter.
  ///
  /// The existing filters are :
  ///
  /// - [not(Object)][Assertions#not(Object)]
  /// - [in(Object...)][Assertions#in(Object...)]
  /// - [notIn(Object...)][Assertions#notIn(Object...)]
  ///
  /// Whatever filter is applied, it first tries to get the value from a property (named `propertyOrFieldName`), if no
  /// such property exists it tries to read the value from a field. Reading private fields is supported by default, this
  /// can be globally disabled by calling
  /// [Assertions.setAllowExtractingPrivateFields(false)][Assertions#setAllowExtractingPrivateFields(boolean)].
  ///
  /// If the field is an array or a list, you can access a specific elements using brackets notation,
  /// ex: `friends[1]` to get the second element of the friends array/list field.
  ///
  /// When reading **nested** property/field, if an intermediate value is null the whole nested property/field is
  /// considered to be null, thus reading "address.street.name" value will return null if "street" value is null.
  ///
  /// As an example, let's check stuff on some special employees :
  /// ```java
  /// Employee yoda = new Employee(1L, new Name("Yoda"), 800);
  /// Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
  /// Employee luke = new Employee(3L, new Name("Luke", "Skywalker"), 26);
  ///
  /// AtomicReferenceArray<Employee> employees = new AtomicReferenceArray<>(new Employee[] { yoda, luke, obiwan, noname });
  ///
  /// // 'not' filter is statically imported from Assertions.not
  /// assertThat(employees).filteredOn("age", not(800))
  ///                      .containsOnly(luke);
  ///
  /// // 'in' filter is statically imported from Assertions.in
  /// // Name is bean class with 'first' and 'last' String properties
  /// assertThat(employees).filteredOn("name.first", in("Yoda", "Luke"))
  ///                      .containsOnly(yoda, luke);
  ///
  /// // 'notIn' filter is statically imported from Assertions.notIn
  /// assertThat(employees).filteredOn("name.first", notIn("Yoda", "Luke"))
  ///                      .containsOnly(obiwan);
  /// ```
  ///
  /// An [org.assertj.core.util.introspection.IntrospectionError] is thrown if the given propertyOrFieldName can't be
  /// found in one of the array elements.
  ///
  /// Note that combining filter operators is not supported, thus the following code is not correct:
  /// ```java
  /// // Combining filter operators like not(in(800)) is NOT supported
  /// // -> throws UnsupportedOperationException
  /// assertThat(employees).filteredOn("age", not(in(800)))
  ///                      .contains(luke);
  /// ```
  ///
  /// You can chain filters:
  /// ```java
  /// // fellowshipOfTheRing is an array of TolkienCharacter having race and name fields
  /// // 'not' filter is statically imported from Assertions.not
  ///
  /// assertThat(fellowshipOfTheRing).filteredOn("race.name", "Man")
  ///                                .filteredOn("name", not("Boromir"))
  ///                                .containsOnly(aragorn);
  /// ```
  ///
  /// If you need more complex filter, use [#filteredOn(Condition)] or [#filteredOn(Predicate)] and
  /// provide a [Condition] or [Predicate] to specify the filter to apply.
  ///
  /// @param propertyOrFieldName the name of the property or field to read
  /// @param filterOperator the filter operator to apply
  /// @return a new assertion object with the filtered array under test
  /// @throws IllegalArgumentException if the given propertyOrFieldName is `null` or empty.
  /// @since 2.7.0 / 3.7.0
  @CheckReturnValue
  public AtomicReferenceArrayAssert<T> filteredOn(String propertyOrFieldName, FilterOperator<?> filterOperator) {
    checkNotNull(filterOperator);
    Filters<? extends T> filter = filter(array).with(propertyOrFieldName);
    filterOperator.applyOn(filter);
    AtomicReferenceArrayAssert<T> result = new AtomicReferenceArrayAssert<>(new AtomicReferenceArray<>(toArray(filter.get())));
    result.withAssertionState(this);
    return result;
  }

  /// Filter the array under test keeping only elements matching the given [Condition].
  ///
  /// Let's check old employees whose age > 100:
  /// ```java
  /// Employee yoda = new Employee(1L, new Name("Yoda"), 800);
  /// Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
  /// Employee luke = new Employee(3L, new Name("Luke", "Skywalker"), 26);
  /// Employee noname = new Employee(4L, null, 50);
  ///
  /// AtomicReferenceArray<Employee> employees = new AtomicReferenceArray<>(new Employee[] { yoda, luke, obiwan, noname });
  ///
  /// // old employee condition, "old employees" describes the condition in error message
  /// Condition<Employee> oldEmployees = new Condition<>(employee -> employee.getAge() > 100, "old employees");
  ///
  /// assertThat(employees).filteredOn(oldEmployees)
  ///                      .containsOnly(yoda, obiwan);
  /// ```
  ///
  /// You can combine [Condition] with condition operator like [Not][org.assertj.core.condition.Not]:
  /// ```java
  /// // 'not' filter is statically imported from Assertions.not
  /// assertThat(employees).filteredOn(not(oldEmployees))
  ///                      .contains(luke, noname);
  /// ```
  ///
  /// @param condition the filter condition / predicate
  /// @return a new assertion object with the filtered array under test
  /// @throws IllegalArgumentException if the given condition is `null`.
  /// @since 2.7.0 / 3.7.0
  @CheckReturnValue
  public AtomicReferenceArrayAssert<T> filteredOn(Condition<? super T> condition) {
    Iterable<? extends T> filteredIterable = filter(array).being(condition).get();
    AtomicReferenceArrayAssert<T> result = new AtomicReferenceArrayAssert<>(new AtomicReferenceArray<>(toArray(filteredIterable)));
    result.withAssertionState(this);
    return result;
  }

  /// Filter the array under test into a list composed of the elements matching the given [Predicate],
  /// allowing to perform assertions on the filtered list.
  ///
  /// Example : check old employees whose age > 100:
  ///
  /// ```java
  /// Employee yoda = new Employee(1L, new Name("Yoda"), 800);
  /// Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
  /// Employee luke = new Employee(3L, new Name("Luke", "Skywalker"), 26);
  ///
  /// AtomicReferenceArray<Employee> employees = new AtomicReferenceArray<>(new Employee[] { yoda, luke, obiwan, noname });
  ///
  /// assertThat(employees).filteredOn(employee -> employee.getAge() > 100)
  ///                      .containsOnly(yoda, obiwan);
  /// ```
  ///
  /// @param predicate the filter predicate
  /// @return a new assertion object with the filtered array under test
  /// @throws IllegalArgumentException if the given predicate is `null`.
  /// @since 3.16.0
  public AtomicReferenceArrayAssert<T> filteredOn(Predicate<? super T> predicate) {
    return internalFilteredOn(predicate);
  }

  /// Filter the array under test into a list composed of the elements for which the result of the `function` is equal
  /// to `expectedValue`.
  ///
  /// It allows to filter elements in more safe way than by using [#filteredOn(String, Object)] as it doesn't utilize
  /// introspection.
  ///
  /// As an example, let's check all employees 800 years old (yes, special employees):
  /// ```java
  /// Employee yoda = new Employee(1L, new Name("Yoda"), 800);
  /// Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
  /// Employee luke = new Employee(3L, new Name("Luke", "Skywalker"), 26);
  /// Employee noname = new Employee(4L, null, 50);
  ///
  /// AtomicReferenceArray<Employee> employees = new AtomicReferenceArray<>(new Employee[] { yoda, luke, obiwan, noname });
  ///
  /// assertThat(employees).filteredOn(Employee::getAge, 800)
  ///                      .containsOnly(yoda, obiwan);
  ///
  /// assertThat(employees).filteredOn(e -> e.getName(), null)
  ///                      .containsOnly(noname);
  /// ```
  ///
  /// If you need more complex filter, use [#filteredOn(Predicate)] or [#filteredOn(Condition)].
  ///
  /// @param <U> result type of the filter function
  /// @param function the filter function
  /// @param expectedValue the expected value of the filter function
  /// @return a new assertion object with the filtered array under test
  /// @throws IllegalArgumentException if the given function is `null`.
  /// @since 3.17.0
  @CheckReturnValue
  public <U> AtomicReferenceArrayAssert<T> filteredOn(Function<? super T, U> function, U expectedValue) {
    checkArgument(function != null, "The filter function should not be null");
    // call internalFilteredOn to avoid double proxying in soft assertions
    return internalFilteredOn(element -> java.util.Objects.equals(function.apply(element), expectedValue));
  }

  /// Verifies that all elements match the given [Predicate].
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  /// AtomicReferenceArray<String> abcc = new AtomicReferenceArray<>(new String[] { "a", "b", "cc" });
  ///
  /// // assertion will pass
  /// assertThat(abc).allMatch(s -> s.length() == 1);
  ///
  /// // assertion will fail
  /// assertThat(abcc).allMatch(s -> s.length() == 1);
  /// ```
  ///
  /// This assertion fails if given an empty array as the predicate would never be evaluated, this is to avoid
  /// confusing behavior as in the example below:
  /// ```java
  /// AtomicReferenceArray<String> emptyArray  = new AtomicReferenceArray<>(new String[0]);
  /// // assertion fails, it would be confusing if it succeeded as it actually does not perform any check.
  /// assertThat(emptyArray).allMatch(s -> s.contains(“error”))
  ///                       .allMatch(s -> s.doesNotContain(“error”));
  /// ```
  ///
  /// Note that you can achieve the same result with [are(Condition)][#are(Condition)] or
  /// [have(Condition)][#have(Condition)].
  ///
  /// @param predicate the given [Predicate].
  /// @return `this` object.
  /// @throws NullPointerException if the given predicate is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if one or more elements don't satisfy the given predicate.
  /// @since 3.7.0
  @Override
  public AtomicReferenceArrayAssert<T> allMatch(Predicate<? super T> predicate) {
    return executeAssertion(() -> assertAllMatch(info, newArrayList(array), predicate,
                                                 PredicateDescription.GIVEN));
  }

  /// Verifies that all the elements of actual's array match the given [Predicate]. The predicate description is used
  /// to get an informative error message.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  /// AtomicReferenceArray<String> abcc = new AtomicReferenceArray<>(new String[] { "a", "b", "cc" });
  ///
  /// // assertion will pass
  /// assertThat(abc).allMatch(s -> s.length() == 1, "length of 1");
  ///
  /// // assertion will fail
  /// assertThat(abcc).allMatch(s -> s.length() == 1, "length of 1");
  /// ```
  ///
  /// The message of the failed assertion would be:
  /// ```java
  /// Expecting all elements of:
  ///  <["a", "b", "cc"]>
  ///  to match 'length of 1' predicate but this element did not:
  ///  <"cc">
  /// ```
  ///
  /// This assertion fails if given an empty array as the predicate would never be evaluated, this is to avoid
  /// confusing behavior as in the example below:
  /// ```java
  /// AtomicReferenceArray<String> emptyArray  = new AtomicReferenceArray<>(new String[0]);
  /// // assertion fails, it would be confusing if it succeeded as it actually does not perform any check.
  /// assertThat(emptyArray).allMatch(s -> s.contains(“error”), "has error")
  ///                       .allMatch(s -> s.doesNotContain(“error”), "has no error");
  /// ```
  ///
  /// @param predicate the given [Predicate].
  /// @param predicateDescription a description of the [Predicate] used in the error message
  /// @return `this` object.
  /// @throws NullPointerException if the given predicate is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if one or more elements don't satisfy the given predicate.
  /// @since 3.7.0
  @Override
  public AtomicReferenceArrayAssert<T> allMatch(Predicate<? super T> predicate, String predicateDescription) {
    return executeAssertion(() -> assertAllMatch(info, newArrayList(array), predicate,
                                                 new PredicateDescription(predicateDescription)));
  }

  /// Verifies that all the elements satisfy given requirements expressed as a [Consumer].
  ///
  /// This is useful to perform a group of assertions on elements.
  ///
  /// Grouping assertions example:
  /// ```java
  /// // myIcelanderFriends is an AtomicReferenceArray<Person>
  /// assertThat(myIcelanderFriends).allSatisfy(person -> {
  ///   assertThat(person.getCountry()).isEqualTo("Iceland");
  ///   assertThat(person.getPhoneCountryCode()).isEqualTo("+354");
  /// });
  /// ```
  ///
  /// This assertion fails if given an empty array as the requirements would never be evaluated, this is to avoid
  /// confusing behavior as in the example below:
  /// ```java
  /// AtomicReferenceArray<String> emptyArray  = new AtomicReferenceArray<>(new String[0]);
  /// // assertion fails, it would be confusing if it succeeded as it actually does not perform any check.
  /// assertThat(emptyArray).allSatisfy(s -> assertThat(s).contains(“error”).doesNotContain(“error”));
  /// ```
  ///
  /// @param requirements the given [Consumer].
  /// @return `this` object.
  /// @throws NullPointerException if the given [Consumer] is `null`.
  /// @throws AssertionError if one or more elements don't satisfy given requirements.
  /// @since 3.7.0
  @Override
  public AtomicReferenceArrayAssert<T> allSatisfy(Consumer<? super T> requirements) {
    return internalAllSatisfy(requirements);
  }

  /// Verifies that all the elements satisfy the given requirements expressed as a [ThrowingConsumer].
  ///
  /// This is useful to perform a group of assertions on elements.
  ///
  /// This is the same assertion as [#allSatisfy(Consumer)] but the given consumer can throw checked exceptions.
  /// More precisely, [RuntimeException] and [AssertionError] are rethrown as they are and [Throwable] wrapped in a
  /// [RuntimeException].
  ///
  /// Example:
  /// ```java
  /// // read() throws IOException
  /// // note that the code would not compile if isNotEmpty, startsWithA or startsWithZ were declared as a Consumer<Reader>
  /// ThrowingConsumer<Reader> isNotEmpty = reader -> assertThat(reader.read()).isEqualTo(-1);
  /// ThrowingConsumer<Reader> startsWithA = reader -> assertThat(reader.read()).isEqualTo('A');
  ///
  /// // ABC.txt contains: ABC
  /// // XYZ.txt contains: XYZ
  /// AtomicReferenceArray<FileReader> fileReaders = new AtomicReferenceArray<>(new FileReader[] { new FileReader("ABC.txt"),
  ///     new FileReader("XYZ.txt") });
  ///
  /// // assertion succeeds as none of the files are empty
  /// assertThat(fileReaders).allSatisfy(isNotEmpty);
  ///
  /// // assertion fails as XYZ.txt does not start with 'A':
  /// assertThat(fileReaders).allSatisfy(startsWithA);
  /// ```
  ///
  /// This assertion fails if given an empty array as the requirements would never be evaluated, this is to avoid
  /// confusing behavior as in the example below:
  /// ```java
  /// AtomicReferenceArray<String> emptyArray  = new AtomicReferenceArray<>(new String[0]);
  /// // assertion fails, it would be confusing if it succeeded as it actually does not perform any check.
  /// assertThat(emptyArray).allSatisfy(s -> assertThat(s).contains(“error”).doesNotContain(“error”));
  /// ```
  ///
  /// @param requirements the given [ThrowingConsumer].
  /// @return `this` object.
  /// @throws NullPointerException if given [ThrowingConsumer] is null
  /// @throws RuntimeException rethrown as is by the given [ThrowingConsumer] or wrapping any [Throwable].
  /// @throws AssertionError if one or more elements don't satisfy the given requirements.
  /// @since 3.21.0
  @Override
  public AtomicReferenceArrayAssert<T> allSatisfy(ThrowingConsumer<? super T> requirements) {
    return internalAllSatisfy(requirements);
  }

  private AtomicReferenceArrayAssert<T> internalAllSatisfy(Consumer<? super T> requirements) {
    return executeAssertion(() -> assertAllSatisfy(info, newArrayList(array), requirements));
  }

  /// Verifies whether any elements match the provided [Predicate].
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  /// AtomicReferenceArray<String> abcc = new AtomicReferenceArray<>(new String[] { "a", "b", "cc" });
  ///
  /// // assertion will pass
  /// assertThat(abc).anyMatch(s -> s.length() == 2);
  ///
  /// // assertion will fail
  /// assertThat(abcc).anyMatch(s -> s.length() > 2);
  /// ```
  ///
  /// Note that you can achieve the same result with [areAtLeastOne(Condition)][#areAtLeastOne(Condition)]
  /// or [haveAtLeastOne(Condition)][#haveAtLeastOne(Condition)].
  ///
  /// @param predicate the given [Predicate].
  /// @return `this` object.
  /// @throws NullPointerException if the given predicate is `null`.
  /// @throws AssertionError if no elements satisfy the given predicate.
  /// @since 3.9.0
  @Override
  public AtomicReferenceArrayAssert<T> anyMatch(Predicate<? super T> predicate) {
    return executeAssertion(() -> assertAnyMatch(info, newArrayList(array), predicate,
                                                 PredicateDescription.GIVEN));
  }

  /// Verifies whether any elements match the provided [Predicate]. The predicate description is used
  /// to get an informative error message.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abcc = new AtomicReferenceArray<>(new String[]{"a", "b", "cc"});
  ///
  /// // assertion will pass
  /// assertThat(abcc).anyMatch(s -> s.length() == 2, "length of 2");
  ///
  /// // assertion will fail
  /// assertThat(abcc).anyMatch(s -> s.length() > 2, "length greater than 2);
  /// ```
  ///
  /// The message of the failed assertion would be:
  /// ```java
  /// Expecting any elements of:
  ///  <["a", "b", "cc"]>
  ///  to match 'length greater than 2' predicate but none did.
  /// ```
  ///
  /// @param predicate the given [Predicate].
  /// @param predicateDescription a description of the [Predicate] used in the error message
  /// @return `this` object.
  /// @throws NullPointerException if the given predicate is `null`.
  /// @throws AssertionError if no elements satisfy the given predicate.
  /// @since 3.27.0
  @Override
  public AtomicReferenceArrayAssert<T> anyMatch(Predicate<? super T> predicate, String predicateDescription) {
    return executeAssertion(() -> assertAnyMatch(info, newArrayList(array), predicate,
                                                 new PredicateDescription(predicateDescription)));
  }

  /// Verifies that at least one element satisfies the given requirements expressed as a [Consumer].
  ///
  /// This is useful to check that a group of assertions is verified by (at least) one element.
  ///
  /// If the [AtomicReferenceArray] to assert is empty, the assertion will fail.
  ///
  /// Grouping assertions example:
  /// ```java
  /// // myIcelanderFriends is an AtomicReferenceArray<Person>
  /// assertThat(myIcelanderFriends).anySatisfy(person -> {
  ///   assertThat(person.getCountry()).isEqualTo("Iceland");
  ///   assertThat(person.getPhoneCountryCode()).isEqualTo("+354");
  ///   assertThat(person.getSurname()).endsWith("son");
  /// });
  ///
  /// // assertion fails for empty group, whatever the requirements are.
  /// assertThat(emptyArray).anySatisfy($ -> {
  ///   assertThat(true).isTrue();
  /// });
  /// ```
  ///
  /// @param requirements the given [Consumer].
  /// @return `this` object.
  /// @throws NullPointerException if the given [Consumer] is `null`.
  /// @throws AssertionError if all elements don't satisfy given requirements.
  /// @since 3.7.0
  @Override
  public AtomicReferenceArrayAssert<T> anySatisfy(Consumer<? super T> requirements) {
    return internalAnySatisfy(requirements);
  }

  /// Verifies that at least one element satisfies the given requirements expressed as a [ThrowingConsumer].
  ///
  /// This is useful to check that a group of assertions is verified by (at least) one element.
  ///
  /// This is the same assertion as [#anySatisfy(Consumer)] but the given consumer can throw checked exceptions.
  /// More precisely, [RuntimeException] and [AssertionError] are rethrown as they are and [Throwable] wrapped in a
  /// [RuntimeException].
  ///
  /// Example:
  /// ```java
  /// // read() throws IOException
  /// // note that the code would not compile if startsWithA, startsWithY or startsWithZ were declared as a Consumer<Reader>
  /// ThrowingConsumer<Reader> startsWithA = reader -> assertThat(reader.read()).isEqualTo('A');
  /// ThrowingConsumer<Reader> startsWithZ = reader -> assertThat(reader.read()).isEqualTo('Z');
  ///
  /// // ABC.txt contains: ABC
  /// // XYZ.txt contains: XYZ
  /// AtomicReferenceArray<FileReader> fileReaders = new AtomicReferenceArray<>(new FileReader[] { new FileReader("ABC.txt"),
  ///     new FileReader("XYZ.txt") });
  ///
  /// // assertion succeeds as ABC.txt starts with 'A'
  /// assertThat(fileReaders).anySatisfy(startsWithA);
  ///
  /// // assertion fails none of the files starts with 'Z':
  /// assertThat(fileReaders).anySatisfy(startsWithZ);
  /// ```
  ///
  /// If the actual iterable is empty, this assertion succeeds as there is nothing to check.
  ///
  /// @param requirements the given [ThrowingConsumer].
  /// @return `this` object.
  /// @throws NullPointerException if given [ThrowingConsumer] is null
  /// @throws RuntimeException rethrown as is by the given [ThrowingConsumer] or wrapping any [Throwable].
  /// @throws AssertionError no elements satisfy the given requirements.
  /// @since 3.21.0
  @Override
  public AtomicReferenceArrayAssert<T> anySatisfy(ThrowingConsumer<? super T> requirements) {
    return internalAnySatisfy(requirements);
  }

  private AtomicReferenceArrayAssert<T> internalAnySatisfy(Consumer<? super T> requirements) {
    return executeAssertion(() -> assertAnySatisfy(info, newArrayList(array), requirements));
  }

  /// {@inheritDoc}
  @Override
  public AtomicReferenceArrayAssert<T> noneSatisfy(Consumer<? super T> restrictions) {
    return internalNoneSatisfy(restrictions);
  }

  /// Verifies that no elements satisfy the given restrictions expressed as a [Consumer].
  ///
  /// This is useful to check that a group of assertions is verified by (at least) one element.
  ///
  /// This is the same assertion as [#anySatisfy(Consumer)] but the given consumer can throw checked exceptions.
  /// More precisely, [RuntimeException] and [AssertionError] are rethrown as they are and [Throwable] wrapped in a
  /// [RuntimeException].
  ///
  /// Example:
  /// ```java
  /// // read() throws IOException
  /// // note that the code would not compile if startsWithA, startsWithY or startsWithZ were declared as a Consumer<Reader>
  /// ThrowingConsumer<Reader> startsWithA = reader -> assertThat(reader.read()).isEqualTo('A');
  /// ThrowingConsumer<Reader> startsWithZ = reader -> assertThat(reader.read()).isEqualTo('Z');
  ///
  /// // ABC.txt contains: ABC
  /// // XYZ.txt contains: XYZ
  /// AtomicReferenceArray<FileReader> fileReaders = new AtomicReferenceArray<>(new FileReader[] { new FileReader("ABC.txt"),
  ///     new FileReader("XYZ.txt") });
  ///
  /// // assertion succeeds as none of the file starts 'Z'
  /// assertThat(fileReaders).noneSatisfy(startsWithZ);
  ///
  /// // assertion fails as ABC.txt starts with 'A':
  /// assertThat(fileReaders).noneSatisfy(startsWithA);
  /// ```
  ///
  /// Note that this assertion succeeds if the group (collection, array, ...) is empty whatever the restrictions are.
  ///
  /// @param restrictions the given [ThrowingConsumer].
  /// @return `this` object.
  /// @throws NullPointerException if given [ThrowingConsumer] is null
  /// @throws RuntimeException rethrown as is by the given [ThrowingConsumer] or wrapping any [Throwable].
  /// @throws AssertionError if one or more elements satisfy the given requirements.
  /// @since 3.21.0
  @Override
  public AtomicReferenceArrayAssert<T> noneSatisfy(ThrowingConsumer<? super T> restrictions) {
    return internalNoneSatisfy(restrictions);
  }

  private AtomicReferenceArrayAssert<T> internalNoneSatisfy(Consumer<? super T> restrictions) {
    return executeAssertion(() -> assertNoneSatisfy(info, newArrayList(array), restrictions));
  }

  /// Verifies that each element satisfies the requirements corresponding to its index, so the first element must
  /// satisfy the first requirements, the second element the second requirements etc...
  ///
  /// Each requirement is expressed as a [Consumer], there must be as many requirements as there are iterable elements.
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<TolkienCharacter> characters = new AtomicReferenceArray<>(new TolkienCharacter[] { frodo, aragorn,
  ///     legolas });
  ///
  /// // assertions succeed
  /// assertThat(characters).satisfiesExactly(character -> assertThat(character.getRace()).isEqualTo("Hobbit"),
  ///                                         character -> assertThat(character.isMortal()).isTrue(),
  ///                                         character -> assertThat(character.getName()).isEqualTo("Legolas"));
  ///
  /// // you can specify more that one assertion per requirements
  /// assertThat(characters).satisfiesExactly(character -> {
  ///   assertThat(character.getRace()).isEqualTo("Hobbit");
  ///   assertThat(character.getName()).isEqualTo("Frodo");
  /// },
  ///                                         character -> {
  ///                                           assertThat(character.isMortal()).isTrue();
  ///                                           assertThat(character.getName()).isEqualTo("Aragorn");
  ///                                         },
  ///                                         character -> {
  ///                                           assertThat(character.getRace()).isEqualTo("Elf");
  ///                                           assertThat(character.getName()).isEqualTo("Legolas");
  ///                                         });
  ///
  /// // assertion fails as aragorn does not meet the second requirements
  /// assertThat(characters).satisfiesExactly(character -> assertThat(character.getRace()).isEqualTo("Hobbit"),
  ///                                         character -> assertThat(character.isMortal()).isFalse(),
  ///                                         character -> assertThat(character.getName()).isEqualTo("Legolas"));
  /// ```
  ///
  /// @param requirements the requirements to meet.
  /// @return `this` to chain assertions.
  /// @throws NullPointerException if given requirements are null.
  /// @throws AssertionError if any element does not satisfy the requirements at the same index
  /// @throws AssertionError if there are not as many requirements as there are iterable elements.
  /// @since 3.19.0
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> satisfiesExactly(Consumer<? super T>... requirements) {
    return executeAssertion(() -> assertSatisfiesExactly(requirements));
  }

  /// Verifies that each element satisfies the requirements corresponding to its index, so the first element must
  /// satisfy the first requirements, the second element the second requirements etc...
  ///
  /// Each requirement is expressed as a [ThrowingConsumer], there must be as many requirements as there are iterable
  /// elements.
  ///
  /// This is the same assertion as [#satisfiesExactly(Consumer...)] but the given consumers can throw checked
  /// exceptions.
  /// More precisely, [RuntimeException] and [AssertionError] are rethrown as they are and [Throwable] wrapped in a
  /// [RuntimeException].
  ///
  /// Example:
  /// ```java
  /// AtomicReferenceArray<TolkienCharacter> characters = new AtomicReferenceArray<>(new TolkienCharacter[] { frodo, aragorn,
  ///     legolas });
  ///
  /// // the code would compile even if TolkienCharacter.getRace(), isMortal() or getName() threw a checked exception
  ///
  /// // assertions succeed
  /// assertThat(characters).satisfiesExactly(character -> assertThat(character.getRace()).isEqualTo("Hobbit"),
  ///                                         character -> assertThat(character.isMortal()).isTrue(),
  ///                                         character -> assertThat(character.getName()).isEqualTo("Legolas"));
  ///
  /// // you can specify more that one assertion per requirements
  /// assertThat(characters).satisfiesExactly(character -> {
  ///   assertThat(character.getRace()).isEqualTo("Hobbit");
  ///   assertThat(character.getName()).isEqualTo("Frodo");
  /// },
  ///                                         character -> {
  ///                                           assertThat(character.isMortal()).isTrue();
  ///                                           assertThat(character.getName()).isEqualTo("Aragorn");
  ///                                         },
  ///                                         character -> {
  ///                                           assertThat(character.getRace()).isEqualTo("Elf");
  ///                                           assertThat(character.getName()).isEqualTo("Legolas");
  ///                                         });
  ///
  /// // assertion fails as aragorn does not meet the second requirements
  /// assertThat(characters).satisfiesExactly(character -> assertThat(character.getRace()).isEqualTo("Hobbit"),
  ///                                         character -> assertThat(character.isMortal()).isFalse(),
  ///                                         character -> assertThat(character.getName()).isEqualTo("Legolas"));
  /// ```
  ///
  /// @param requirements the requirements to meet.
  /// @return `this` to chain assertions.
  /// @throws NullPointerException if given requirements are null.
  /// @throws RuntimeException rethrown as is by the given [ThrowingConsumer] or wrapping any [Throwable].
  /// @throws AssertionError if any element does not satisfy the requirements at the same index
  /// @throws AssertionError if there are not as many requirements as there are iterable elements.
  /// @since 3.21.0
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> satisfiesExactly(ThrowingConsumer<? super T>... requirements) {
    return satisfiesExactly((Consumer<? super T>[]) requirements);
  }

  /// Verifies that elements satisfy the given requirements in order.
  ///
  /// @param requirements the requirements to satisfy
  protected void assertSatisfiesExactly(Consumer<? super T>[] requirements) {
    IterableElementsAssertions.assertSatisfiesExactly(info, newArrayList(array), requirements);
  }

  /// Verifies that at least one combination of iterable elements exists that satisfies the consumers in order (there
  /// must be as many consumers as iterable elements and once a consumer is matched it cannot be reused to match other
  /// elements).
  ///
  /// This is a variation of [#satisfiesExactly(Consumer...)] where order does not matter.
  ///
  /// Examples:
  /// ```java
  /// AtomicReferenceArray<String> starWarsCharacterNames = new AtomicReferenceArray<>(new String[] { "Luke", "Leia", "Yoda" });
  ///
  /// // these assertions succeed:
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Y"), // matches "Yoda"
  ///                                                               name -> assertThat(name).contains("L"), // matches "Luke" and
  ///                                                                                                       // "Leia"
  ///                                                               name -> {
  ///                                                                 assertThat(name).hasSize(4);
  ///                                                                 assertThat(name).doesNotContain("a"); // matches "Luke" but
  ///                                                                                                       // not "Leia"
  ///                                                               })
  ///                                   .satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Yo"),
  ///                                                               name -> assertThat(name).contains("Lu"),
  ///                                                               name -> assertThat(name).contains("Le"))
  ///                                   .satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Le"),
  ///                                                               name -> assertThat(name).contains("Yo"),
  ///                                                               name -> assertThat(name).contains("Lu"));
  ///
  /// // this assertion fails as 3 consumer/requirements are expected
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Y"),
  ///                                                               name -> assertThat(name).contains("L"));
  ///
  /// // this assertion fails as no element contains "Han" (first consumer/requirements can't be met)
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Han"),
  ///                                                               name -> assertThat(name).contains("L"),
  ///                                                               name -> assertThat(name).contains("Y"));
  ///
  /// // this assertion fails as "Yoda" element can't satisfy any consumers/requirements (even though all consumers/requirements
  /// // are met)
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("L"),
  ///                                                               name -> assertThat(name).contains("L"),
  ///                                                               name -> assertThat(name).contains("L"));
  ///
  /// // this assertion fails as no combination of elements can satisfy the consumers in order
  /// // the problem is if the last consumer is matched by Leia then no other consumer can match Luke (and vice versa)
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Y"),
  ///                                                               name -> assertThat(name).contains("o"),
  ///                                                               name -> assertThat(name).contains("L"));
  /// ```
  ///
  /// @param requirements the consumers that are expected to be satisfied by the elements of the given `Iterable`.
  /// @return this assertion object.
  /// @throws NullPointerException if the given consumers array or any consumer is `null`.
  /// @throws AssertionError if there is no permutation of elements that satisfies the individual consumers in order
  /// @throws AssertionError if there are not as many requirements as there are iterable elements.
  /// @since 3.19.0
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> satisfiesExactlyInAnyOrder(Consumer<? super T>... requirements) {
    return executeAssertion(() -> assertSatisfiesExactlyInAnyOrder(requirements));
  }

  /// Verifies that at least one combination of iterable elements exists that satisfies the [ThrowingConsumer]s in order
  /// (there must be as many consumers as iterable elements and once a consumer is matched it cannot be reused to match
  /// other elements).
  ///
  /// This is a variation of [#satisfiesExactly(ThrowingConsumer...)] where order does not matter.
  ///
  /// Examples:
  /// ```java
  /// AtomicReferenceArray<String> starWarsCharacterNames = new AtomicReferenceArray<>(new String[] { "Luke", "Leia", "Yoda" });
  ///
  /// // these assertions succeed:
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Y"), // matches "Yoda"
  ///                                                               name -> assertThat(name).contains("L"), // matches "Luke" and
  ///                                                                                                       // "Leia"
  ///                                                               name -> {
  ///                                                                 assertThat(name).hasSize(4);
  ///                                                                 assertThat(name).doesNotContain("a"); // matches "Luke" but
  ///                                                                                                       // not "Leia"
  ///                                                               })
  ///                                   .satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Yo"),
  ///                                                               name -> assertThat(name).contains("Lu"),
  ///                                                               name -> assertThat(name).contains("Le"))
  ///                                   .satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Le"),
  ///                                                               name -> assertThat(name).contains("Yo"),
  ///                                                               name -> assertThat(name).contains("Lu"));
  ///
  /// // this assertion fails as 3 consumers/requirements are expected
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Y"),
  ///                                                               name -> assertThat(name).contains("L"));
  ///
  /// // this assertion fails as no element contains "Han" (first consumer/requirements can't be met)
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Han"),
  ///                                                               name -> assertThat(name).contains("L"),
  ///                                                               name -> assertThat(name).contains("Y"));
  ///
  /// // this assertion fails as "Yoda" element can't satisfy any consumers/requirements (even though all consumers/requirements
  /// // are met)
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("L"),
  ///                                                               name -> assertThat(name).contains("L"),
  ///                                                               name -> assertThat(name).contains("L"));
  ///
  /// // this assertion fails as no combination of elements can satisfy the consumers in order
  /// // the problem is if the last consumer is matched by Leia then no other consumer can match Luke (and vice versa)
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Y"),
  ///                                                               name -> assertThat(name).contains("o"),
  ///                                                               name -> assertThat(name).contains("L"));
  /// ```
  ///
  /// @param requirements the consumers that are expected to be satisfied by the elements of the given `Iterable`.
  /// @return this assertion object.
  /// @throws NullPointerException if the given consumers array or any consumer is `null`.
  /// @throws RuntimeException rethrown as is by the given [ThrowingConsumer] or wrapping any [Throwable].
  /// @throws AssertionError if there is no permutation of elements that satisfies the individual consumers in order
  /// @throws AssertionError if there are not as many requirements as there are iterable elements.
  /// @since 3.21.0
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> satisfiesExactlyInAnyOrder(ThrowingConsumer<? super T>... requirements) {
    return satisfiesExactlyInAnyOrder((Consumer<? super T>[]) requirements);
  }

  /// Verifies that elements satisfy the given requirements in any order.
  ///
  /// @param requirements the requirements to satisfy
  protected void assertSatisfiesExactlyInAnyOrder(Consumer<? super T>[] requirements) {
    IterableElementsAssertions.assertSatisfiesExactlyInAnyOrder(info, newArrayList(array), requirements);
  }

  /// Verifies that there is exactly one element in the [AtomicReferenceArray] under test that satisfies the [Consumer].
  ///
  /// Examples:
  /// ```java
  /// AtomicReferenceArray<String> starWarsCharacterNames = new AtomicReferenceArray<>(new String[] { "Luke", "Leia", "Yoda" });
  ///
  /// // these assertions succeed:
  /// assertThat(starWarsCharacterNames).satisfiesOnlyOnce(name -> assertThat(name).contains("Y")) // matches only "Yoda"
  ///                                   .satisfiesOnlyOnce(name -> assertThat(name).contains("Lu")) // matches only "Luke"
  ///                                   .satisfiesOnlyOnce(name -> assertThat(name).contains("Le")); // matches only "Leia"
  ///
  /// // this assertion fails because the requirements are satisfied two times
  /// assertThat(starWarsCharacterNames).satisfiesOnlyOnce(name -> assertThat(name).contains("a")); // matches "Leia" and "Yoda"
  ///
  /// // this assertion fails because no element contains "Han"
  /// assertThat(starWarsCharacterNames).satisfiesOnlyOnce(name -> assertThat(name).contains("Han"));
  /// ```
  ///
  /// @param requirements the [Consumer] that is expected to be satisfied only once by the elements of the given
  ///          `Iterable`.
  /// @return this assertion object.
  /// @throws NullPointerException if the given requirements are `null`.
  /// @throws AssertionError if the requirements are not satisfied only once
  /// @since 3.24.0
  @Override
  public AtomicReferenceArrayAssert<T> satisfiesOnlyOnce(Consumer<? super T> requirements) {
    return executeAssertion(() -> assertSatisfiesOnlyOnce(requirements));
  }

  /// Verifies that there is exactly one element in the [AtomicReferenceArray] under test that satisfies the
  /// [ThrowingConsumer].
  ///
  /// Examples:
  /// ```java
  /// AtomicReferenceArray<String> starWarsCharacterNames = new AtomicReferenceArray<>(new String[] { "Luke", "Leia", "Yoda" });
  ///
  /// // these assertions succeed:
  /// assertThat(starWarsCharacterNames).satisfiesOnlyOnce(name -> assertThat(name).contains("Y")) // matches only "Yoda"
  ///                                   .satisfiesOnlyOnce(name -> assertThat(name).contains("Lu")) // matches only "Luke"
  ///                                   .satisfiesOnlyOnce(name -> assertThat(name).contains("Le")); // matches only "Leia"
  ///
  /// // this assertion fails because the requirements are satisfied two times
  /// assertThat(starWarsCharacterNames).satisfiesOnlyOnce(name -> assertThat(name).contains("a")); // matches "Leia" and "Yoda"
  ///
  /// // this assertion fails because no element contains "Han"
  /// assertThat(starWarsCharacterNames).satisfiesOnlyOnce(name -> assertThat(name).contains("Han"));
  /// ```
  ///
  /// @param requirements the [ThrowingConsumer] that is expected to be satisfied only once by the elements of the given
  ///          `Iterable`.
  /// @return this assertion object.
  /// @throws NullPointerException if the given requirements are `null`.
  /// @throws RuntimeException rethrown as is by the given [ThrowingConsumer] or wrapping any [Throwable].
  /// @throws AssertionError if the requirements are not satisfied only once
  /// @since 3.24.0
  @Override
  public AtomicReferenceArrayAssert<T> satisfiesOnlyOnce(ThrowingConsumer<? super T> requirements) {
    return satisfiesOnlyOnce((Consumer<? super T>) requirements);
  }

  /// Verifies that exactly one element satisfies the given requirement.
  ///
  /// @param requirements the requirement to satisfy once
  protected void assertSatisfiesOnlyOnce(Consumer<? super T> requirements) {
    IterableElementsAssertions.assertSatisfiesOnlyOnce(info, newArrayList(array), requirements);
  }

  /// Verifies that the actual AtomicReferenceArray contains at least one of the given values.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  ///
  /// // assertions will pass
  /// assertThat(abc).containsAnyOf("b")
  ///                .containsAnyOf("b", "c")
  ///                .containsAnyOf("a", "b", "c")
  ///                .containsAnyOf("a", "b", "c", "d")
  ///                .containsAnyOf("e", "f", "g", "b");
  ///
  /// // assertions will fail
  /// assertThat(abc).containsAnyOf("d");
  /// assertThat(abc).containsAnyOf("d", "e", "f", "g");
  /// ```
  ///
  /// @param values the values whose at least one which is expected to be in the `AtomicReferenceArray` under test.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the array of values is `null`.
  /// @throws IllegalArgumentException if the array of values is empty and the `AtomicReferenceArray` under test is not
  ///           empty.
  /// @throws AssertionError if the `AtomicReferenceArray` under test is `null`.
  /// @throws AssertionError if the `AtomicReferenceArray` under test does not contain any of the given `values`.
  /// @since 2.9.0 / 3.9.0
  @Override
  @SafeVarargs
  public final AtomicReferenceArrayAssert<T> containsAnyOf(T... values) {
    return executeAssertion(() -> assertContainsAnyOf(values));
  }

  /// Verifies that the actual array contains at least one of the given values.
  ///
  /// @param values the values of which at least one is expected
  protected void assertContainsAnyOf(T[] values) {
    ArrayElementsAssertions.assertContainsAnyOf(info, assertionErrorCreator, elementComparisonStrategy, array, values);
  }

  /// Verifies that the actual AtomicReferenceArray contains at least one of the given [Iterable] elements.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abc = new AtomicReferenceArray<>(new String[] { "a", "b", "c" });
  ///
  /// // assertions will pass
  /// assertThat(abc).containsAnyElementsOf(Arrays.asList("b"))
  ///                .containsAnyElementsOf(Arrays.asList("b", "c"))
  ///                .containsAnyElementsOf(Arrays.asList("a", "b", "c"))
  ///                .containsAnyElementsOf(Arrays.asList("a", "b", "c", "d"))
  ///                .containsAnyElementsOf(Arrays.asList("e", "f", "g", "b"));
  ///
  /// // assertions will fail
  /// assertThat(abc).containsAnyElementsOf(Arrays.asList("d"));
  /// assertThat(abc).containsAnyElementsOf(Arrays.asList("d", "e", "f", "g"));
  /// ```
  ///
  /// @param iterable the iterable whose at least one element is expected to be in the `AtomicReferenceArray` under
  ///          test.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the iterable of expected values is `null`.
  /// @throws IllegalArgumentException if the iterable of expected values is empty and the `AtomicReferenceArray` under
  ///           test is not empty.
  /// @throws AssertionError if the `AtomicReferenceArray` under test is `null`.
  /// @throws AssertionError if the `AtomicReferenceArray` under test does not contain any of elements from the given
  ///           `Iterable`.
  /// @since 2.9.0 / 3.9.0
  @Override
  public AtomicReferenceArrayAssert<T> containsAnyElementsOf(Iterable<? extends T> iterable) {
    return containsAnyOf(toArray(iterable));
  }

  /// Verifies that no elements match the given [Predicate].
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abcc = new AtomicReferenceArray<>(new String[] { "a", "b", "cc" });
  ///
  /// // assertion will pass
  /// assertThat(abcc).noneMatch(s -> s.isEmpty());
  ///
  /// // assertion will fail
  /// assertThat(abcc).noneMatch(s -> s.length() == 2);
  /// ```
  ///
  /// Note that you can achieve the same result with [areNot(Condition)][#areNot(Condition)]
  /// or [doNotHave(Condition)][#doNotHave(Condition)].
  ///
  /// @param predicate the given [Predicate].
  /// @return `this` object.
  /// @throws NullPointerException if the given predicate is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if any element satisfy the given predicate.
  /// @since 3.9.0
  @Override
  public AtomicReferenceArrayAssert<T> noneMatch(Predicate<? super T> predicate) {
    return executeAssertion(() -> assertNoneMatch(info, newArrayList(array), predicate,
                                                  PredicateDescription.GIVEN));
  }

  /// Verifies that no elements match the given [Predicate]. The predicate description is used
  /// to get an informative error message.
  ///
  /// Example :
  /// ```java
  /// AtomicReferenceArray<String> abcc = new AtomicReferenceArray<>(new String[] { "a", "b", "cc" });
  ///
  /// // assertion will pass
  /// assertThat(abcc).noneMatch(s -> s.isEmpty(), "is empty");
  ///
  /// // assertion will fail
  /// assertThat(abcc).noneMatch(s -> s.length() == 2, "length of 2");
  /// ```
  ///
  /// The message of the failed assertion would be:
  /// ```java
  /// Expecting no elements of:
  ///  <["a", "b", "cc"]>
  ///  to match 'length of 2' predicate but this element did:
  ///  <"cc">
  /// ```
  ///
  /// @param predicate the given [Predicate].
  /// @param predicateDescription a description of the [Predicate] used in the error message
  /// @return `this` object.
  /// @throws NullPointerException if the given predicate is `null`.
  /// @throws AssertionError if any elements satisfy the given predicate.
  /// @since 3.27.0
  @Override
  public AtomicReferenceArrayAssert<T> noneMatch(Predicate<? super T> predicate, String predicateDescription) {
    return executeAssertion(() -> assertNoneMatch(info, newArrayList(array), predicate,
                                                  new PredicateDescription(predicateDescription)));
  }

  // lazy init TypeComparators
  /// Returns the comparators registered by element type.
  ///
  /// @return the registered comparators
  protected TypeComparators getComparatorsByType() {
    if (comparatorsByType == null) comparatorsByType = defaultTypeComparators();
    return comparatorsByType;
  }

  // lazy init TypeComparators
  /// Returns the comparators registered by element property or field type.
  ///
  /// @return the registered comparators
  protected TypeComparators getComparatorsForElementPropertyOrFieldTypes() {
    if (comparatorsForElementPropertyOrFieldTypes == null)
      comparatorsForElementPropertyOrFieldTypes = defaultTypeComparators();
    return comparatorsForElementPropertyOrFieldTypes;
  }

  private AtomicReferenceArrayAssert<T> internalFilteredOn(String propertyOrFieldName, Object expectedValue) {
    Iterable<? extends T> filteredIterable = filter(array).with(propertyOrFieldName, expectedValue).get();
    AtomicReferenceArrayAssert<T> result = new AtomicReferenceArrayAssert<>(new AtomicReferenceArray<>(toArray(filteredIterable)));
    result.withAssertionState(this);
    return result;
  }

  private AtomicReferenceArrayAssert<T> internalFilteredOn(Predicate<? super T> predicate) {
    checkArgument(predicate != null, "The filter predicate should not be null");
    List<T> filteredList = stream(array).filter(predicate).collect(toList());
    AtomicReferenceArrayAssert<T> result = new AtomicReferenceArrayAssert<>(new AtomicReferenceArray<>(toArray(filteredList)));
    result.withAssertionState(this);
    return result;
  }

}
