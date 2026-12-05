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
import static java.util.Collections.unmodifiableList;
import static java.util.Objects.requireNonNull;
import static java.util.stream.Collectors.toCollection;
import static java.util.stream.Collectors.toList;
import static java.util.stream.StreamSupport.stream;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.IterableSizeAssert.nullIterableSizeAssert;
import static org.assertj.core.api.filter.Filters.filter;
import static org.assertj.core.description.Description.mostRelevantDescription;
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
import static org.assertj.core.error.ShouldBeEmpty.shouldBeEmpty;
import static org.assertj.core.error.ShouldBeNullOrEmpty.shouldBeNullOrEmpty;
import static org.assertj.core.error.ShouldBeSubsetOf.shouldBeSubsetOf;
import static org.assertj.core.error.ShouldContain.shouldContain;
import static org.assertj.core.error.ShouldContainAnyOf.shouldContainAnyOf;
import static org.assertj.core.error.ShouldContainExactly.shouldContainExactly;
import static org.assertj.core.error.ShouldContainExactly.shouldContainExactlyWithIndexes;
import static org.assertj.core.error.ShouldContainExactlyInAnyOrder.shouldContainExactlyInAnyOrder;
import static org.assertj.core.error.ShouldContainNull.shouldContainNull;
import static org.assertj.core.error.ShouldContainOnly.shouldContainOnly;
import static org.assertj.core.error.ShouldContainOnlyNulls.shouldContainOnlyNulls;
import static org.assertj.core.error.ShouldContainSequence.shouldContainSequence;
import static org.assertj.core.error.ShouldContainSubsequence.actualDoesNotHaveEnoughElementsToContainSubsequence;
import static org.assertj.core.error.ShouldContainSubsequence.shouldContainSubsequence;
import static org.assertj.core.error.ShouldContainsOnlyOnce.shouldContainsOnlyOnce;
import static org.assertj.core.error.ShouldEndWith.shouldEndWith;
import static org.assertj.core.error.ShouldNotBeEmpty.shouldNotBeEmpty;
import static org.assertj.core.error.ShouldNotContain.shouldNotContain;
import static org.assertj.core.error.ShouldNotContainNull.shouldNotContainNull;
import static org.assertj.core.error.ShouldNotContainSequence.shouldNotContainSequence;
import static org.assertj.core.error.ShouldNotContainSubsequence.shouldNotContainSubsequence;
import static org.assertj.core.error.ShouldNotHaveDuplicates.shouldNotHaveDuplicates;
import static org.assertj.core.error.ShouldStartWith.shouldStartWith;
import static org.assertj.core.extractor.Extractors.byName;
import static org.assertj.core.extractor.Extractors.descriptionOf;
import static org.assertj.core.extractor.Extractors.extractedDescriptionOf;
import static org.assertj.core.extractor.Extractors.extractedDescriptionOfMethod;
import static org.assertj.core.extractor.Extractors.resultOf;
import static org.assertj.core.internal.ArrayElementsAssertions.assertDoesNotHaveAnyElementsOfTypes;
import static org.assertj.core.internal.ArrayElementsAssertions.assertHasAtLeastOneElementOfType;
import static org.assertj.core.internal.ArrayElementsAssertions.assertHasExactlyElementsOfTypes;
import static org.assertj.core.internal.ArrayElementsAssertions.assertHasOnlyElementsOfType;
import static org.assertj.core.internal.ArrayElementsAssertions.assertHasOnlyElementsOfTypes;
import static org.assertj.core.internal.ArrayElementsAssertions.assertIsArray;
import static org.assertj.core.internal.CommonErrors.arrayOfValuesToLookForIsEmpty;
import static org.assertj.core.internal.CommonErrors.arrayOfValuesToLookForIsNull;
import static org.assertj.core.internal.CommonErrors.iterableOfValuesToLookForIsEmpty;
import static org.assertj.core.internal.CommonErrors.iterableOfValuesToLookForIsNull;
import static org.assertj.core.internal.CommonValidations.checkConditionIsNotNull;
import static org.assertj.core.internal.CommonValidations.checkIsNotNull;
import static org.assertj.core.internal.CommonValidations.checkIterableIsNotNull;
import static org.assertj.core.internal.CommonValidations.checkSequenceIsNotNull;
import static org.assertj.core.internal.CommonValidations.checkSizeBetween;
import static org.assertj.core.internal.CommonValidations.checkSizeGreaterThan;
import static org.assertj.core.internal.CommonValidations.checkSizeGreaterThanOrEqualTo;
import static org.assertj.core.internal.CommonValidations.checkSizeLessThan;
import static org.assertj.core.internal.CommonValidations.checkSizeLessThanOrEqualTo;
import static org.assertj.core.internal.CommonValidations.checkSizes;
import static org.assertj.core.internal.CommonValidations.checkSubsequenceIsNotNull;
import static org.assertj.core.internal.CommonValidations.failIfEmptySinceActualIsNotEmpty;
import static org.assertj.core.internal.CommonValidations.hasSameSizeAsCheck;
import static org.assertj.core.internal.ErrorMessages.emptySequence;
import static org.assertj.core.internal.ErrorMessages.emptySubsequence;
import static org.assertj.core.internal.ErrorMessages.nullSequence;
import static org.assertj.core.internal.ErrorMessages.nullSubsequence;
import static org.assertj.core.internal.IterableElementsAssertions.byPassingAssertions;
import static org.assertj.core.internal.TypeComparators.defaultTypeComparators;
import static org.assertj.core.util.Arrays.isArray;
import static org.assertj.core.util.Arrays.prepend;
import static org.assertj.core.util.IterableUtil.sizeOf;
import static org.assertj.core.util.IterableUtil.toArray;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Lists.newArrayList;
import static org.assertj.core.util.Preconditions.checkArgument;
import static org.assertj.core.util.Preconditions.checkNotNull;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

import org.assertj.core.annotation.Beta;
import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.IterableElementComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.core.api.filter.FilterOperator;
import org.assertj.core.api.filter.Filters;
import org.assertj.core.api.iterable.ThrowingExtractor;
import org.assertj.core.api.recursive.assertion.RecursiveAssertionConfiguration;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.assertj.core.condition.Not;
import org.assertj.core.configuration.Configuration;
import org.assertj.core.description.Description;
import org.assertj.core.error.AssertionErrorCreator;
import org.assertj.core.groups.FieldsOrPropertiesExtractor;
import org.assertj.core.groups.Tuple;
import org.assertj.core.internal.CommonErrors;
import org.assertj.core.internal.ConfigurableRecursiveFieldByFieldComparator;
import org.assertj.core.internal.ExtendedByTypesComparator;
import org.assertj.core.internal.IndexedDiff;
import org.assertj.core.internal.IterableElementsAssertions;
import org.assertj.core.internal.Objects;
import org.assertj.core.internal.TypeComparators;
import org.assertj.core.presentation.PredicateDescription;
import org.assertj.core.util.IterableUtil;
import org.assertj.core.util.Streams;
import org.assertj.core.util.Strings;
import org.assertj.core.util.introspection.IntrospectionError;

/**
 * Base class for implementations of <code>{@link ObjectEnumerableAssert}</code> whose actual value type is
 * <code>{@link Collection}</code>.
 *
 * @param <SELF>           the "self" type of this assertion class. Please read &quot;<a href="https://bit.ly/1IZIRcY"
 *                         target="_blank">Emulating 'self types' using Java Generics to simplify fluent API implementation</a>&quot;
 *                         for more details.
 * @param <ACTUAL>         the type of the "actual" value.
 * @param <ELEMENT>        the type of elements of the "actual" value.
 * @param <ELEMENT_ASSERT> used for navigational assertions to return the right assert type.
 * @author Yvonne Wang
 * @author Alex Ruiz
 * @author Mathieu Baechler
 * @author Joel Costigliola
 * @author Maciej Jaskowski
 * @author Nicolas François
 * @author Mikhail Mazursky
 * @author Mateusz Haligowski
 * @author Lovro Pandzic
 * @author Marko Bekhta
 */
//@format:off
// suppression of deprecation works in Eclipse to hide warning for the deprecated classes in the imports
public abstract class AbstractIterableAssert<SELF extends AbstractIterableAssert<SELF, ACTUAL, ELEMENT, ELEMENT_ASSERT>,
  ACTUAL extends Iterable<? extends ELEMENT>,
  ELEMENT,
  ELEMENT_ASSERT extends AbstractAssert<? extends ELEMENT_ASSERT, ELEMENT>>
  extends AbstractAssertWithComparator<SELF, ACTUAL>
  implements ObjectEnumerableAssert<SELF, ELEMENT> {
//@format:on

  private static final String ASSERT = "Assert";

  private TypeComparators comparatorsByType;
  private Map<String, Comparator<?>> comparatorsForElementPropertyOrFieldNames = new TreeMap<>();
  private TypeComparators comparatorsForElementPropertyOrFieldTypes;

  private ComparisonStrategy elementComparisonStrategy = StandardComparisonStrategy.instance();

  /**
   * Creates a new iterable assertion.
   *
   * @param actual   the actual iterable to verify
   * @param selfType the type of the concrete assertion
   */
  protected AbstractIterableAssert(ACTUAL actual, Class<?> selfType) {
    super(actual, selfType);

    if (actual instanceof SortedSet) {
      @SuppressWarnings("unchecked")
      SortedSet<ELEMENT> sortedSet = (SortedSet<ELEMENT>) actual;
      Comparator<? super ELEMENT> comparator = sortedSet.comparator();
      if (comparator != null) usingElementComparator(sortedSet.comparator());
    }
  }

  /**
   * Configures the {@link AssertFactory} used to create assertions whenever a navigation method is invoked.
   * <p>
   * For example, given an {@code Iterable<String>}, {@link Assertions#assertThat(String)} can be configured
   * as the {@code AssertFactory} to be used for navigation methods like
   * {@link #first()}, {@link #last()}, {@link #element(int)}, and {@link #singleElement()}:
   * <pre><code class="java">
   * Iterable&lt;String&gt; people = List.of("Luke", "Leia");
   *
   * assertThat(people).withElementAssert(Assertions::assertThat)
   *                   .first()
   *                   .startsWith("Lu");
   * </code></pre>
   * This is also helpful for custom assertions, where users of such assertions can already benefit from
   * type-specific assertions when invoking a navigation method, without additional effort. For example,
   * given a {@code Iterable<Person>} and a {@code PersonAssert} custom assertion, you can write:
   * <pre><code class="java">
   * Iterable&lt;Person&gt; people = getPeople();
   *
   * assertThat(people).withElementAssert(PersonAssert::new)
   *                   .first()
   *                   .hasName("Luke")
   *                   .hasLightSaber();
   * </code></pre>
   *
   * @param <ASSERT>      the type of the assertion to be created when a navigation method is invoked
   * @param assertFactory the factory responsible for creating an {@link ASSERT} instance from an {@link ELEMENT};
   *                      must not be {@code null}.
   * @return an {@link AbstractIterableAssert} whose element assertions are created using the given {@code assertFactory};
   * the returned instance allows fluent type-specific assertions when navigating to a specific element.
   * @since 3.28.0
   */
  public <ASSERT extends AbstractAssert<? extends ASSERT, ELEMENT>> AbstractIterableAssert<?, ACTUAL, ELEMENT, ASSERT> withElementAssert(AssertFactory<ELEMENT, ASSERT> assertFactory) {
    return new FactoryBasedAssert<>(actual, assertFactory);
  }

  @Override
  public void isNullOrEmpty() {
    executeAssertion(() -> assertNullOrEmpty());
  }

  @Override
  public void isEmpty() {
    executeAssertion(() -> {
      isNotNull();
      assertEmpty();
    });
  }

  private void assertEmpty() {
    if (!IterableUtil.isNullOrEmpty(actual)) throw assertionError(shouldBeEmpty(actual));
  }

  @Override
  public SELF isNotEmpty() {
    return executeAssertion(() -> {
      isNotNull();
      assertNotEmpty();
    });
  }

  private void assertNotEmpty() {
    if (IterableUtil.isNullOrEmpty(actual)) throw assertionError(shouldNotBeEmpty());
  }

  @Override
  public SELF hasSize(int expected) {
    return executeAssertion(() -> assertHasSize(expected));
  }

  /**
   * Verifies that the number of values in the actual iterable is greater than the given boundary.
   * <p>
   * Example:
   * <pre><code class='java'> // assertion will pass
   * assertThat(Arrays.asList(1, 2, 3)).hasSizeGreaterThan(2);
   *
   * // assertion will fail
   * assertThat(Arrays.asList(1, 2, 3)).hasSizeGreaterThan(3);</code></pre>
   *
   * @param boundary the given value to compare the actual size to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the number of values of the actual iterable is not greater than the boundary.
   * @since 3.12.0
   */
  @Override
  public SELF hasSizeGreaterThan(int boundary) {
    return executeAssertion(() -> assertHasSizeGreaterThan(boundary));
  }

  /**
   * Verifies that the number of values in the actual iterable is greater than or equal to the given boundary.
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass
   * assertThat(Arrays.asList(1, 2, 3)).hasSizeGreaterThanOrEqualTo(1)
   *                                   .hasSizeGreaterThanOrEqualTo(3);
   *
   * // assertion will fail
   * assertThat(Arrays.asList(1, 2, 3)).hasSizeGreaterThanOrEqualTo(4);</code></pre>
   *
   * @param boundary the given value to compare the actual size to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the number of values of the actual iterable is not greater than or equal to the boundary.
   * @since 3.12.0
   */
  @Override
  public SELF hasSizeGreaterThanOrEqualTo(int boundary) {
    return executeAssertion(() -> assertHasSizeGreaterThanOrEqualTo(boundary));
  }

  /**
   * Verifies that the number of values in the actual iterable is less than the given boundary.
   * <p>
   * Example:
   * <pre><code class='java'> // assertion will pass
   * assertThat(Arrays.asList(1, 2, 3)).hasSizeLessThan(4);
   *
   * // assertion will fail
   * assertThat(Arrays.asList(1, 2, 3)).hasSizeLessThan(3);</code></pre>
   *
   * @param boundary the given value to compare the actual size to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the number of values of the actual iterable is not less than the boundary.
   * @since 3.12.0
   */
  @Override
  public SELF hasSizeLessThan(int boundary) {
    return executeAssertion(() -> assertHasSizeLessThan(boundary));
  }

  /**
   * Verifies that the number of values in the actual iterable is less than or equal to the given boundary.
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass
   * assertThat(Arrays.asList(1, 2, 3)).hasSizeLessThanOrEqualTo(5)
   *                                   .hasSizeLessThanOrEqualTo(3);
   *
   * // assertion will fail
   * assertThat(Arrays.asList(1, 2, 3)).hasSizeLessThanOrEqualTo(2);</code></pre>
   *
   * @param boundary the given value to compare the actual size to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the number of values of the actual iterable is not less than or equal to the boundary.
   * @since 3.12.0
   */
  @Override
  public SELF hasSizeLessThanOrEqualTo(int boundary) {
    return executeAssertion(() -> assertHasSizeLessThanOrEqualTo(boundary));
  }

  /**
   * Verifies that the number of values in the actual iterable is between the given boundaries (inclusive).
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass
   * assertThat(Arrays.asList(1, 2, 3)).hasSizeBetween(2, 3)
   *                                   .hasSizeBetween(3, 4)
   *                                   .hasSizeBetween(3, 3);
   *
   * // assertion will fail
   * assertThat(Arrays.asList(1, 2, 3)).hasSizeBetween(4, 6);</code></pre>
   *
   * @param lowerBoundary  the lower boundary compared to which actual size should be greater than or equal to.
   * @param higherBoundary the higher boundary compared to which actual size should be less than or equal to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the number of values of the actual iterable is not between the boundaries.
   * @since 3.12.0
   */
  @Override
  public SELF hasSizeBetween(int lowerBoundary, int higherBoundary) {
    return executeAssertion(() -> assertHasSizeBetween(lowerBoundary, higherBoundary));
  }

  @Override
  public SELF hasSameSizeAs(Object other) {
    return executeAssertion(() -> assertHasSameSizeAs(other));
  }

  @Override
  public SELF hasSameSizeAs(Iterable<?> other) {
    return executeAssertion(() -> assertHasSameSizeAs(other));
  }

  @Override
  @SafeVarargs
  public final SELF contains(ELEMENT... values) {
    return executeAssertion(() -> assertContains(values));
  }

  /**
   * Verifies that the actual iterable contains the given values.
   *
   * @param values the values expected in the actual iterable
   */
  protected void assertContains(ELEMENT[] values) {
    assertIterableContains(values);
  }

  @Override
  @SafeVarargs
  public final SELF containsOnly(ELEMENT... values) {
    return executeAssertion(() -> assertContainsOnly(values));
  }

  /**
   * Verifies that the actual iterable contains only the given values.
   *
   * @param values the values expected in the actual iterable
   */
  protected void assertContainsOnly(ELEMENT[] values) {
    assertIterableContainsOnly(values);
  }

  @Override
  @SafeVarargs
  public final SELF containsOnlyOnce(ELEMENT... values) {
    return executeAssertion(() -> assertContainsOnlyOnce(values));
  }

  /**
   * Verifies that the actual iterable contains each given value only once.
   *
   * @param values the values expected once in the actual iterable
   */
  protected void assertContainsOnlyOnce(ELEMENT[] values) {
    assertIterableContainsOnlyOnce(values);
  }

  @Override
  public SELF containsOnlyNulls() {
    return executeAssertion(() -> assertContainsOnlyNulls());
  }

  @Override
  @SafeVarargs
  public final SELF containsExactly(ELEMENT... values) {
    return executeAssertion(() -> assertContainsExactly(values));
  }

  /**
   * Verifies that the actual iterable contains exactly the given values in order.
   *
   * @param values the values expected in the actual iterable
   */
  protected void assertContainsExactly(ELEMENT[] values) {
    assertIterableContainsExactly(values);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  @SafeVarargs
  public final SELF containsExactlyInAnyOrder(ELEMENT... values) {
    return executeAssertion(() -> assertContainsExactlyInAnyOrder(values));
  }

  /**
   * Verifies that the actual iterable contains exactly the given values in any order.
   *
   * @param values the values expected in the actual iterable
   */
  protected void assertContainsExactlyInAnyOrder(ELEMENT[] values) {
    assertIterableContainsExactlyInAnyOrder(values);
  }

  @Override
  public SELF containsExactlyInAnyOrderElementsOf(Iterable<? extends ELEMENT> values) {
    return containsExactlyInAnyOrder(toArray(values));
  }

  @Override
  public SELF isSubsetOf(Iterable<? extends ELEMENT> values) {
    return executeAssertion(() -> assertIsSubsetOf(values));
  }

  @Override
  @SafeVarargs
  public final SELF isSubsetOf(ELEMENT... values) {
    return isSubsetOf(asList(values));
  }

  /**
   * Verifies that the actual iterable is a subset of the given values.
   *
   * @param values the values that may be present
   */
  protected void assertIsSubsetOf(Iterable<? extends ELEMENT> values) {
    assertIsSubsetOf(values, elementComparisonStrategy);
  }

  @Override
  @SafeVarargs
  public final SELF containsSequence(ELEMENT... sequence) {
    return executeAssertion(() -> assertContainsSequence(sequence));
  }

  /**
   * Verifies that the actual iterable contains the given sequence.
   *
   * @param sequence the expected sequence
   */
  protected void assertContainsSequence(ELEMENT[] sequence) {
    assertIterableContainsSequence(sequence);
  }

  @Override
  public SELF containsSequence(Iterable<? extends ELEMENT> sequence) {
    return executeAssertion(() -> {
      checkSequenceIsNotNull(sequence);
      assertIterableContainsSequence(toArray(sequence));
    });
  }

  @Override
  @SafeVarargs
  public final SELF doesNotContainSequence(ELEMENT... sequence) {
    return executeAssertion(() -> assertDoesNotContainSequence(sequence));
  }

  /**
   * Verifies that the actual iterable does not contain the given sequence.
   *
   * @param sequence the sequence expected to be absent
   */
  protected void assertDoesNotContainSequence(ELEMENT[] sequence) {
    assertIterableDoesNotContainSequence(sequence);
  }

  @Override
  public SELF doesNotContainSequence(Iterable<? extends ELEMENT> sequence) {
    return executeAssertion(() -> {
      checkSequenceIsNotNull(sequence);
      assertDoesNotContainSequence(toArray(sequence));
    });
  }

  @Override
  @SafeVarargs
  public final SELF containsSubsequence(ELEMENT... subsequence) {
    return executeAssertion(() -> assertContainsSubsequence(subsequence));
  }

  /**
   * Verifies that the actual iterable contains the given subsequence.
   *
   * @param subsequence the expected subsequence
   */
  protected void assertContainsSubsequence(ELEMENT[] subsequence) {
    assertIterableContainsSubsequence(subsequence);
  }

  @Override
  public SELF containsSubsequence(Iterable<? extends ELEMENT> subsequence) {
    return executeAssertion(() -> {
      checkSubsequenceIsNotNull(subsequence);
      assertContainsSubsequence(toArray(subsequence));
    });
  }

  @Override
  @SafeVarargs
  public final SELF doesNotContainSubsequence(ELEMENT... subsequence) {
    return executeAssertion(() -> assertDoesNotContainSubsequence(subsequence));
  }

  /**
   * Verifies that the actual iterable does not contain the given subsequence.
   *
   * @param subsequence the subsequence expected to be absent
   */
  protected void assertDoesNotContainSubsequence(ELEMENT[] subsequence) {
    assertIterableDoesNotContainSubsequence(subsequence);
  }

  @Override
  public SELF doesNotContainSubsequence(Iterable<? extends ELEMENT> subsequence) {
    return executeAssertion(() -> {
      checkSubsequenceIsNotNull(subsequence);
      assertDoesNotContainSubsequence(toArray(subsequence));
    });
  }

  @Override
  @SafeVarargs
  public final SELF doesNotContain(ELEMENT... values) {
    return executeAssertion(() -> assertDoesNotContain(values));
  }

  /**
   * Verifies that the actual iterable does not contain the given values.
   *
   * @param values the values expected to be absent
   */
  protected void assertDoesNotContain(ELEMENT[] values) {
    assertIterableDoesNotContain(values);
  }

  @Override
  public SELF doesNotContainAnyElementsOf(Iterable<? extends ELEMENT> iterable) {
    return executeAssertion(() -> assertDoesNotContainAnyElementsOf(iterable));
  }

  @Override
  public SELF doesNotHaveDuplicates() {
    return executeAssertion(() -> assertDoesNotHaveDuplicates());
  }

  @Override
  @SafeVarargs
  public final SELF startsWith(ELEMENT... sequence) {
    return executeAssertion(() -> assertStartsWith(sequence));
  }

  /**
   * Verifies that the actual iterable starts with the given sequence.
   *
   * @param sequence the expected starting sequence
   */
  protected void assertStartsWith(ELEMENT[] sequence) {
    assertIterableStartsWith(sequence);
  }

  @Override
  @SafeVarargs
  public final SELF endsWith(ELEMENT first, ELEMENT... rest) {
    return executeAssertion(() -> assertEndsWith(first, rest));
  }

  /**
   * Verifies that the actual iterable ends with the given elements.
   *
   * @param first the first expected ending element
   * @param rest  the remaining expected ending elements
   */
  protected void assertEndsWith(ELEMENT first, ELEMENT[] rest) {
    assertIterableEndsWith(prepend(first, rest));
  }

  @Override
  public SELF endsWith(ELEMENT[] sequence) {
    return executeAssertion(() -> assertIterableEndsWith(sequence));
  }

  @Override
  public SELF containsNull() {
    return executeAssertion(() -> assertContainsNull());
  }

  @Override
  public SELF doesNotContainNull() {
    return executeAssertion(() -> assertDoesNotContainNull());
  }

  @Override
  public SELF are(Condition<? super ELEMENT> condition) {
    return executeAssertion(() -> assertAre(condition));
  }

  @Override
  public SELF areNot(Condition<? super ELEMENT> condition) {
    return executeAssertion(() -> assertAreNot(condition));
  }

  @Override
  public SELF have(Condition<? super ELEMENT> condition) {
    return executeAssertion(() -> assertHave(condition));
  }

  @Override
  public SELF doNotHave(Condition<? super ELEMENT> condition) {
    return executeAssertion(() -> assertDoNotHave(condition));
  }

  @Override
  public SELF areAtLeastOne(Condition<? super ELEMENT> condition) {
    areAtLeast(1, condition);
    return myself;
  }

  @Override
  public SELF areAtLeast(int times, Condition<? super ELEMENT> condition) {
    return executeAssertion(() -> assertAreAtLeast(times, condition));
  }

  @Override
  public SELF areAtMost(int times, Condition<? super ELEMENT> condition) {
    return executeAssertion(() -> assertAreAtMost(times, condition));
  }

  @Override
  public SELF areExactly(int times, Condition<? super ELEMENT> condition) {
    return executeAssertion(() -> assertAreExactly(times, condition));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF haveAtLeastOne(Condition<? super ELEMENT> condition) {
    return haveAtLeast(1, condition);
  }

  @Override
  public SELF haveAtLeast(int times, Condition<? super ELEMENT> condition) {
    return executeAssertion(() -> assertHaveAtLeast(times, condition));
  }

  @Override
  public SELF haveAtMost(int times, Condition<? super ELEMENT> condition) {
    return executeAssertion(() -> assertHaveAtMost(times, condition));
  }

  @Override
  public SELF haveExactly(int times, Condition<? super ELEMENT> condition) {
    return executeAssertion(() -> assertHaveExactly(times, condition));
  }

  /**
   * Verifies that at least one element in the actual {@code Iterable} has the specified type (matching includes
   * subclasses of the given type).
   * <p>
   * Example:
   * <pre><code class='java'> List&lt;Number&gt; numbers = new ArrayList&lt;Number&gt;();
   * numbers.add(1);
   * numbers.add(2L);
   *
   * // successful assertion:
   * assertThat(numbers).hasAtLeastOneElementOfType(Long.class);
   *
   * // assertion failure:
   * assertThat(numbers).hasAtLeastOneElementOfType(Float.class);</code></pre>
   *
   * @param expectedType the expected type.
   * @return this assertion object.
   * @throws NullPointerException if the given type is {@code null}.
   * @throws AssertionError       if the actual {@code Object} group does not have any elements of the given type.
   */
  @Override
  public SELF hasAtLeastOneElementOfType(Class<?> expectedType) {
    // reuse code from object arrays as the logic is the same
    // (ok since this assertion doesn't rely on a comparison strategy)
    return executeAssertion(() -> assertHasAtLeastOneElementOfType(info,
                                                                   AssertionErrorCreator.instance(),
                                                                   toArray(actual),
                                                                   expectedType));
  }

  /**
   * Verifies that all elements in the actual {@code Iterable} have the specified type (matching includes
   * subclasses of the given type).
   * <p>
   * Example:
   * <pre><code class='java'> List&lt;Number&gt; numbers = new ArrayList&lt;Number&gt;();
   * numbers.add(1);
   * numbers.add(2);
   * numbers.add(3);
   *
   * // successful assertions:
   * assertThat(numbers).hasOnlyElementsOfType(Number.class);
   * assertThat(numbers).hasOnlyElementsOfType(Integer.class);
   *
   * // assertion failure:
   * assertThat(numbers).hasOnlyElementsOfType(Long.class);</code></pre>
   *
   * @param expectedType the expected type.
   * @return this assertion object.
   * @throws NullPointerException if the given type is {@code null}.
   * @throws AssertionError       if one element is not of the expected type.
   */
  @Override
  public SELF hasOnlyElementsOfType(Class<?> expectedType) {
    // reuse code from object arrays as the logic is the same
    // (ok since this assertion doesn't rely on a comparison strategy)
    return executeAssertion(() -> assertHasOnlyElementsOfType(info,
                                                              AssertionErrorCreator.instance(),
                                                              toArray(actual), expectedType));
  }

  /**
   * Verifies that all elements in the actual {@code Iterable} do not have the specified types (including subclasses).
   * <p>
   * Example:
   * <pre><code class='java'> List&lt;Number&gt; numbers = new ArrayList&lt;&gt;();
   * numbers.add(1);
   * numbers.add(2);
   * numbers.add(3.0);
   *
   * // successful assertions:
   * assertThat(numbers).doesNotHaveAnyElementsOfTypes(Long.class, Float.class);
   *
   * // assertion failure:
   * assertThat(numbers).doesNotHaveAnyElementsOfTypes(Long.class, Integer.class);</code></pre>
   *
   * @param unexpectedTypes the not expected types.
   * @return this assertion object.
   * @throws NullPointerException if the given type is {@code null}.
   * @throws AssertionError       if one element's type matches the given types.
   * @since 2.9.0 / 3.9.0
   */
  @Override
  public SELF doesNotHaveAnyElementsOfTypes(Class<?>... unexpectedTypes) {
    return executeAssertion(() -> assertDoesNotHaveAnyElementsOfTypes(info,
                                                                      AssertionErrorCreator.instance(),
                                                                      toArray(actual),
                                                                      unexpectedTypes));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF hasOnlyElementsOfTypes(Class<?>... types) {
    return executeAssertion(() -> assertHasOnlyElementsOfTypes(info,
                                                               AssertionErrorCreator.instance(),
                                                               toArray(actual), types));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF hasExactlyElementsOfTypes(Class<?>... types) {
    return executeAssertion(() -> assertHasExactlyElementsOfTypes(info,
                                                                  AssertionErrorCreator.instance(),
                                                                  toArray(actual), types));
  }

  @Override
  public SELF containsAll(Iterable<? extends ELEMENT> iterable) {
    return executeAssertion(() -> assertContainsAll(iterable));
  }

  @Override
  @CheckReturnValue
  public SELF usingElementComparator(Comparator<? super ELEMENT> elementComparator) {
    useElementComparisonStrategy(new ComparatorBasedComparisonStrategy(elementComparator));
    // to have the same semantics on base assertions like isEqualTo, we need to use an iterable comparator comparing
    // elements with elementComparator parameter
    objects = new Objects(new IterableElementComparisonStrategy<>(elementComparator));
    return myself;
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultElementComparator() {
    this.elementComparisonStrategy = StandardComparisonStrategy.instance();
    return usingDefaultComparator();
  }

  /**
   * Verifies that the actual {@link Iterable} contains at least one of the given values.
   * <p>
   * Example:
   * <pre><code class='java'> Iterable&lt;String&gt; abc = Arrays.asList("a", "b", "c");
   *
   * // assertions will pass
   * assertThat(abc).containsAnyOf("b")
   *                .containsAnyOf("b", "c")
   *                .containsAnyOf("a", "b", "c")
   *                .containsAnyOf("a", "b", "c", "d")
   *                .containsAnyOf("e", "f", "g", "b");
   *
   * // assertions will fail
   * assertThat(abc).containsAnyOf("d");
   * assertThat(abc).containsAnyOf("d", "e", "f", "g");</code></pre>
   *
   * @param values the values whose at least one which is expected to be in the {@code Iterable} under test.
   * @return {@code this} assertion object.
   * @throws NullPointerException     if the array of values is {@code null}.
   * @throws IllegalArgumentException if the array of values is empty and the {@code Iterable} under test is not empty.
   * @throws AssertionError           if the {@code Iterable} under test is {@code null}.
   * @throws AssertionError           if the {@code Iterable} under test does not contain any of the given {@code values}.
   * @since 2.9.0 / 3.9.0
   */
  @Override
  @SafeVarargs
  public final SELF containsAnyOf(ELEMENT... values) {
    return executeAssertion(() -> assertContainsAnyOf(values));
  }

  /**
   * Verifies that the actual iterable contains at least one of the given values.
   *
   * @param values the values of which at least one is expected
   */
  protected void assertContainsAnyOf(ELEMENT[] values) {
    assertIterableContainsAnyOf(values);
  }

  /**
   * Verifies that the {@link Iterable} under test contains at least one of the given {@link Iterable} elements.
   * <p>
   * Example:
   * <pre><code class='java'> Iterable&lt;String&gt; abc = Arrays.asList("a", "b", "c");
   *
   * // assertions will pass
   * assertThat(abc).containsAnyElementsOf(Arrays.asList("b"))
   *                .containsAnyElementsOf(Arrays.asList("b", "c"))
   *                .containsAnyElementsOf(Arrays.asList("a", "b", "c"))
   *                .containsAnyElementsOf(Arrays.asList("a", "b", "c", "d"))
   *                .containsAnyElementsOf(Arrays.asList("e", "f", "g", "b"));
   *
   * // assertions will fail
   * assertThat(abc).containsAnyElementsOf(Arrays.asList("d"));
   * assertThat(abc).containsAnyElementsOf(Arrays.asList("d", "e", "f", "g"));</code></pre>
   *
   * @param iterable the iterable whose at least one element is expected to be in the {@code Iterable} under test.
   * @return {@code this} assertion object.
   * @throws NullPointerException     if the iterable of expected values is {@code null}.
   * @throws IllegalArgumentException if the iterable of expected values is empty and the {@code Iterable} under test is not empty.
   * @throws AssertionError           if the {@code Iterable} under test is {@code null}.
   * @throws AssertionError           if the {@code Iterable} under test does not contain any of elements from the given {@code Iterable}.
   * @since 2.9.0 / 3.9.0
   */
  @Override
  public SELF containsAnyElementsOf(Iterable<? extends ELEMENT> iterable) {
    return containsAnyOf(toArray(iterable));
  }

  /**
   * Extract the values of the given field or property from the Iterable's elements under test into a new Iterable, this new
   * Iterable becoming the Iterable under test.
   * <p>
   * It allows you to test a property/field of the Iterable's elements instead of testing the elements themselves, which
   * can be much less work!
   * <p>
   * Let's take a look at an example to make things clearer:
   * <pre><code class='java'> // build a list of TolkienCharacters: a TolkienCharacter has a name, and age and a Race (a specific class)
   * // they can be public field or properties, both can be extracted.
   * List&lt;TolkienCharacter&gt; fellowshipOfTheRing = new ArrayList&lt;TolkienCharacter&gt;();
   *
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Frodo&quot;, 33, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Sam&quot;, 38, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gandalf&quot;, 2020, MAIA));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Legolas&quot;, 1000, ELF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Pippin&quot;, 28, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gimli&quot;, 139, DWARF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Aragorn&quot;, 87, MAN);
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Boromir&quot;, 37, MAN));
   *
   * // let's verify the names of the TolkienCharacters in fellowshipOfTheRing:
   *
   * assertThat(fellowshipOfTheRing).extracting(&quot;name&quot;)
   *           .contains(&quot;Boromir&quot;, &quot;Gandalf&quot;, &quot;Frodo&quot;)
   *           .doesNotContain(&quot;Sauron&quot;, &quot;Elrond&quot;);
   *
   * // you can extract nested properties/fields like the name of the race:
   *
   * assertThat(fellowshipOfTheRing).extracting(&quot;race.name&quot;)
   *                                .contains(&quot;Hobbit&quot;, &quot;Elf&quot;)
   *                                .doesNotContain(&quot;Orc&quot;);</code></pre>
   * <p>
   * A property with the given name is searched for first. If it doesn't exist a field with the given name is looked
   * for. If the field does not exist an {@link IntrospectionError} is thrown. By default, private fields are read but,
   * you can change this with {@link Assertions#setAllowComparingPrivateFields(boolean)}. Trying to read a private field
   * when it's not allowed leads to an {@link IntrospectionError}.
   * <p>
   * Note that the order of extracted property/field values is consistent with the iteration order of the Iterable under
   * test, for example if it's a {@link HashSet}, you won't be able to make any assumptions on the extracted values
   * order.
   * <hr>
   * <p>
   * Extracting also support maps, that is, instead of extracting values from an Object, it extracts maps values
   * corresponding to the given keys.
   * <p>
   * Example:
   * <pre><code class='java'> Employee yoda = new Employee(1L, new Name("Yoda"), 800);
   * Employee luke = new Employee(2L, new Name("Luke"), 22);
   * Employee han = new Employee(3L, new Name("Han"), 31);
   *
   * // build two maps
   * Map&lt;String, Employee&gt; map1 = new HashMap&lt;&gt;();
   * map1.put("key1", yoda);
   * map1.put("key2", luke);
   *
   * Map&lt;String, Employee&gt; map2 = new HashMap&lt;&gt;();
   * map2.put("key1", yoda);
   * map2.put("key2", han);
   *
   * // instead of a list of objects, we have a list of maps
   * List&lt;Map&lt;String, Employee&gt;&gt; maps = asList(map1, map2);
   *
   * // extracting a property in that case = get values from maps using the property as a key
   * assertThat(maps).extracting("key2").containsExactly(luke, han);
   * assertThat(maps).extracting("key1").containsExactly(yoda, yoda);
   *
   * // type safe version
   * assertThat(maps).extracting(key2, Employee.class).containsExactly(luke, han);
   *
   * // it works with several keys, extracted values being wrapped in a Tuple
   * assertThat(maps).extracting("key1", "key2").containsExactly(tuple(yoda, luke), tuple(yoda, han));
   *
   * // unknown keys leads to null (map behavior)
   * assertThat(maps).extracting("bad key").containsExactly(null, null);</code></pre>
   *
   * @param propertyOrField the property/field to extract from the elements of the Iterable under test
   * @return a new assertion object whose object under test is the list of extracted property/field values.
   * @throws IntrospectionError if no field or property exists with the given name in one of the initial
   *                            Iterable's element.
   */
  @CheckReturnValue
  public AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> extracting(String propertyOrField) {
    return executeAssertionNavigation(() -> {
      String extractedDescription = extractedDescriptionOf(propertyOrField);
      isNotNull(extractedDescription);
      List<Object> values = FieldsOrPropertiesExtractor.extract(actual, byName(propertyOrField));
      String description = mostRelevantDescription(info.description(), extractedDescription);
      return newListAssertInstanceForMethodsChangingElementType(values).as(description);
    }, ListAssert::nullListAssert);
  }

  /**
   * Extract the result of given method invocation on the Iterable's elements under test into a new Iterable, this new
   * Iterable becoming the Iterable under test.
   * <p>
   * It allows you to test the method results of the Iterable's elements instead of testing the elements themselves. This
   * is especially useful for classes that do not conform to the Java Bean's getter specification (i.e. public String
   * toString() or public String status() instead of public String getStatus()).
   * <p>
   * Let's take a look at an example to make things clearer:
   * <pre><code class='java'> // Build an array of WesterosHouse, a WesterosHouse has a method: public String sayTheWords()
   *
   * List&lt;WesterosHouse&gt; greatHouses = new ArrayList&lt;WesterosHouse&gt;();
   * greatHouses.add(new WesterosHouse(&quot;Stark&quot;, &quot;Winter is Coming&quot;));
   * greatHouses.add(new WesterosHouse(&quot;Lannister&quot;, &quot;Hear Me Roar!&quot;));
   * greatHouses.add(new WesterosHouse(&quot;Greyjoy&quot;, &quot;We Do Not Sow&quot;));
   * greatHouses.add(new WesterosHouse(&quot;Baratheon&quot;, &quot;Our is the Fury&quot;));
   * greatHouses.add(new WesterosHouse(&quot;Martell&quot;, &quot;Unbowed, Unbent, Unbroken&quot;));
   * greatHouses.add(new WesterosHouse(&quot;Tyrell&quot;, &quot;Growing Strong&quot;));
   *
   * // let's verify the words of the great houses of Westeros:
   * assertThat(greatHouses).extractingResultOf(&quot;sayTheWords&quot;)
   *                        .contains(&quot;Winter is Coming&quot;, &quot;We Do Not Sow&quot;, &quot;Hear Me Roar&quot;)
   *                        .doesNotContain(&quot;Lannisters always pay their debts&quot;);</code></pre>
   * <p>
   * Following requirements have to be met to extract method results:
   * <ul>
   * <li>method has to be public,</li>
   * <li>method cannot accept any arguments,</li>
   * <li>method cannot return void.</li>
   * </ul>
   * <p>
   * Note that the order of extracted results is consistent with the iteration order of the Iterable under test, for
   * example if it's a {@link HashSet}, you won't be able to make any assumptions on the extracted results order.
   *
   * @param method the name of the method which result is to be extracted from the array under test
   * @return a new assertion object whose object under test is the Iterable of extracted values.
   * @throws IllegalArgumentException if no method exists with the given name, or method is not public, or method does
   *                                  return void, or method accepts arguments.
   */
  @CheckReturnValue
  public AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> extractingResultOf(String method) {
    return extractingResultOf(method, Object.class);
  }

  /**
   * Extract the result of given method invocation on the Iterable's elements under test into a new list of the given
   * class, this new List becoming the object under test.
   * <p>
   * It allows you to test the method results of the Iterable's elements instead of testing the elements themselves, it
   * is especially useful for classes that do not conform to the Java Bean's getter specification (i.e. public String
   * toString() or public String status() instead of public String getStatus()).
   * <p>
   * Let's take an example to make things clearer:
   * <pre><code class='java'> // Build an array of WesterosHouse, a WesterosHouse has a method: public String sayTheWords()
   * List&lt;WesterosHouse&gt; greatHouses = new ArrayList&lt;WesterosHouse&gt;();
   * greatHouses.add(new WesterosHouse(&quot;Stark&quot;, &quot;Winter is Coming&quot;));
   * greatHouses.add(new WesterosHouse(&quot;Lannister&quot;, &quot;Hear Me Roar!&quot;));
   * greatHouses.add(new WesterosHouse(&quot;Greyjoy&quot;, &quot;We Do Not Sow&quot;));
   * greatHouses.add(new WesterosHouse(&quot;Baratheon&quot;, &quot;Our is the Fury&quot;));
   * greatHouses.add(new WesterosHouse(&quot;Martell&quot;, &quot;Unbowed, Unbent, Unbroken&quot;));
   * greatHouses.add(new WesterosHouse(&quot;Tyrell&quot;, &quot;Growing Strong&quot;));
   *
   * // let's verify the words of the great houses of Westeros:
   * assertThat(greatHouses).extractingResultOf(&quot;sayTheWords&quot;, String.class)
   *                        .contains(&quot;Winter is Coming&quot;, &quot;We Do Not Sow&quot;, &quot;Hear Me Roar&quot;)
   *                        .doesNotContain(&quot;Lannisters always pay their debts&quot;);</code></pre>
   * <p>
   * Following requirements have to be met to extract method results:
   * <ul>
   * <li>method has to be public,</li>
   * <li>method cannot accept any arguments,</li>
   * <li>method cannot return void.</li>
   * </ul>
   * <p>
   * Note that the order of extracted property/field values is consistent with the iteration order of the Iterable under
   * test, for example if it's a {@link HashSet}, you won't be able to make any assumptions of the extracted values
   * order.
   *
   * @param <P>           the type of elements extracted.
   * @param method        the name of the method which result is to be extracted from the array under test
   * @param extractedType type of element of the extracted List
   * @return a new assertion object whose object under test is the Iterable of extracted values.
   * @throws IllegalArgumentException if no method exists with the given name, or method is not public, or method does
   *                                  return void or method accepts arguments.
   */
  @CheckReturnValue
  public <P> AbstractListAssert<?, List<? extends P>, P, ObjectAssert<P>> extractingResultOf(String method,
                                                                                             Class<P> extractedType) {
    return executeAssertionNavigation(() -> {
      String extractedDescription = extractedDescriptionOfMethod(method);
      isNotNull(extractedDescription);
      List<P> values = (List<P>) FieldsOrPropertiesExtractor.extract(actual, resultOf(method));
      String description = mostRelevantDescription(info.description(), extractedDescription);
      return newListAssertInstanceForMethodsChangingElementType(values).as(description);
    }, ListAssert::nullListAssert);
  }

  /**
   * Extract the values of given field or property from the Iterable's elements under test into a new Iterable, this new
   * Iterable becoming the Iterable under test.
   * <p>
   * It allows you to test a property/field of the Iterable's elements instead of testing the elements themselves,
   * which can be much less work!
   * <p>
   * Let's take an example to make things clearer:
   * <pre><code class='java'> // Build a list of TolkienCharacter, a TolkienCharacter has a name, and age and a Race (a specific class)
   * // they can be public field or properties, both can be extracted.
   * List&lt;TolkienCharacter&gt; fellowshipOfTheRing = new ArrayList&lt;TolkienCharacter&gt;();
   *
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Frodo&quot;, 33, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Sam&quot;, 38, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gandalf&quot;, 2020, MAIA));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Legolas&quot;, 1000, ELF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Pippin&quot;, 28, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gimli&quot;, 139, DWARF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Aragorn&quot;, 87, MAN);
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Boromir&quot;, 37, MAN));
   *
   * // let's verify the names of TolkienCharacter in fellowshipOfTheRing:
   * assertThat(fellowshipOfTheRing).extracting(&quot;name&quot;, String.class)
   *           .contains(&quot;Boromir&quot;, &quot;Gandalf&quot;, &quot;Frodo&quot;)
   *           .doesNotContain(&quot;Sauron&quot;, &quot;Elrond&quot;);
   *
   * // you can extract nested property/field like the name of Race:
   * assertThat(fellowshipOfTheRing).extracting(&quot;race.name&quot;, String.class)
   *                                .contains(&quot;Hobbit&quot;, &quot;Elf&quot;)
   *                                .doesNotContain(&quot;Orc&quot;);</code></pre>
   * <p>
   * A property with the given name is looked for first, if it doesn't exist then a field with the given name is looked
   * for, if the field does not exist an {@link IntrospectionError} is thrown, by default private fields are read but,
   * you can change this with {@link Assertions#setAllowComparingPrivateFields(boolean)}, trying to read a private field
   * when it's not allowed leads to an {@link IntrospectionError}.
   * <p>
   * Note that the order of extracted property/field values is consistent with the iteration order of the Iterable under
   * test, for example if it's a {@link HashSet}, you won't be able to make any assumptions on the extracted values
   * order.
   * <hr>
   * <p>
   * Extracting also support maps, that is, instead of extracting values from an Object, it extract maps values
   * corresponding to the given keys.
   * <p>
   * Example:
   * <pre><code class='java'> Employee yoda = new Employee(1L, new Name("Yoda"), 800);
   * Employee luke = new Employee(2L, new Name("Luke"), 22);
   * Employee han = new Employee(3L, new Name("Han"), 31);
   *
   * // build two maps
   * Map&lt;String, Employee&gt; map1 = new HashMap&lt;&gt;();
   * map1.put("key1", yoda);
   * map1.put("key2", luke);
   *
   * Map&lt;String, Employee&gt; map2 = new HashMap&lt;&gt;();
   * map2.put("key1", yoda);
   * map2.put("key2", han);
   *
   * // instead of a list of objects, we have a list of maps
   * List&lt;Map&lt;String, Employee&gt;&gt; maps = asList(map1, map2);
   *
   * // extracting a property in that case = get values from maps using property as a key
   * assertThat(maps).extracting(key2, Employee.class).containsExactly(luke, han);
   *
   * // non type safe version
   * assertThat(maps).extracting("key2").containsExactly(luke, han);
   * assertThat(maps).extracting("key1").containsExactly(yoda, yoda);
   *
   * // it works with several keys, extracted values being wrapped in a Tuple
   * assertThat(maps).extracting("key1", "key2").containsExactly(tuple(yoda, luke), tuple(yoda, han));
   *
   * // unknown keys leads to null (map behavior)
   * assertThat(maps).extracting("bad key").containsExactly(null, null);</code></pre>
   *
   * @param <P>             the type of elements extracted.
   * @param propertyOrField the property/field to extract from the Iterable under test
   * @param extractingType  type to return
   * @return a new assertion object whose object under test is the list of extracted property/field values.
   * @throws IntrospectionError if no field or property exists with the given name in one of the initial
   *                            Iterable's element.
   */
  @CheckReturnValue
  public <P> AbstractListAssert<?, List<? extends P>, P, ObjectAssert<P>> extracting(String propertyOrField,
                                                                                     Class<P> extractingType) {
    return executeAssertionNavigation(() -> {
      String extractedDescription = extractedDescriptionOf(propertyOrField);
      isNotNull(extractedDescription);
      List<P> values = (List<P>) FieldsOrPropertiesExtractor.extract(actual, byName(propertyOrField));
      String description = mostRelevantDescription(info.description(), extractedDescription);
      return newListAssertInstanceForMethodsChangingElementType(values).as(description);
    }, ListAssert::nullListAssert);
  }

  /**
   * Extract the values of the given fields/properties from the Iterable's elements under test into a new Iterable composed
   * of Tuples (a simple data structure), this new Iterable becoming the Iterable under test.
   * <p>
   * It allows you to test fields/properties of the Iterable's elements instead of testing the elements themselves,
   * which can be much less work!
   * <p>
   * The Tuple data corresponds to the extracted values of the given fields/properties, for instance if you ask to
   * extract "id", "name" and "email" then each Tuple data will be composed of id, name and email extracted from the
   * element of the initial Iterable (the Tuple's data order is the same as the given fields/properties order).
   * <p>
   * Let's take an example to make things clearer:
   * <pre><code class='java'> // Build a list of TolkienCharacter, a TolkienCharacter has a name, and age and a Race (a specific class)
   * // they can be public field or properties, both can be extracted.
   * List&lt;TolkienCharacter&gt; fellowshipOfTheRing = new ArrayList&lt;TolkienCharacter&gt;();
   *
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Frodo&quot;, 33, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Sam&quot;, 38, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gandalf&quot;, 2020, MAIA));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Legolas&quot;, 1000, ELF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Pippin&quot;, 28, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gimli&quot;, 139, DWARF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Aragorn&quot;, 87, MAN);
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Boromir&quot;, 37, MAN));
   *
   * // let's verify 'name' and 'age' of some TolkienCharacter in fellowshipOfTheRing:
   * assertThat(fellowshipOfTheRing).extracting(&quot;name&quot;, &quot;age&quot;)
   *                                .contains(tuple(&quot;Boromir&quot;, 37),
   *                                          tuple(&quot;Sam&quot;, 38),
   *                                          tuple(&quot;Legolas&quot;, 1000));
   *
   *
   * // extract 'name', 'age' and Race name values:
   * assertThat(fellowshipOfTheRing).extracting(&quot;name&quot;, &quot;age&quot;, &quot;race.name&quot;)
   *                                .contains(tuple(&quot;Boromir&quot;, 37, &quot;Man&quot;),
   *                                          tuple(&quot;Sam&quot;, 38, &quot;Hobbit&quot;),
   *                                          tuple(&quot;Legolas&quot;, 1000, &quot;Elf&quot;));</code></pre>
   * <p>
   * A property with the given name is looked for first, if it doesn't exist then a field with the given name is looked
   * for, if the field does not exist an {@link IntrospectionError} is thrown, by default private fields are read but,
   * you can change this with {@link Assertions#setAllowComparingPrivateFields(boolean)}, trying to read a private field
   * when it's not allowed leads to an {@link IntrospectionError}.
   * <p>
   * Note that the order of extracted property/field values is consistent with the iteration order of the Iterable under
   * test, for example if it's a {@link HashSet}, you won't be able to make any assumptions on the extracted values
   * order.
   * <hr>
   * <p>
   * Extracting also support maps, that is, instead of extracting values from an Object, it extract maps values
   * corresponding to the given keys.
   * <p>
   * Example:
   * <pre><code class='java'> Employee yoda = new Employee(1L, new Name("Yoda"), 800);
   * Employee luke = new Employee(2L, new Name("Luke"), 22);
   * Employee han = new Employee(3L, new Name("Han"), 31);
   *
   * // build two maps
   * Map&lt;String, Employee&gt; map1 = new HashMap&lt;&gt;();
   * map1.put("key1", yoda);
   * map1.put("key2", luke);
   *
   * Map&lt;String, Employee&gt; map2 = new HashMap&lt;&gt;();
   * map2.put("key1", yoda);
   * map2.put("key2", han);
   *
   * // instead of a list of objects, we have a list of maps
   * List&lt;Map&lt;String, Employee&gt;&gt; maps = asList(map1, map2);
   *
   * // extracting a property in that case = get values from maps using property as a key
   * assertThat(maps).extracting("key2").containsExactly(luke, han);
   * assertThat(maps).extracting("key1").containsExactly(yoda, yoda);
   *
   * // it works with several keys, extracted values being wrapped in a Tuple
   * assertThat(maps).extracting("key1", "key2").containsExactly(tuple(yoda, luke), tuple(yoda, han));
   *
   * // unknown keys leads to null (map behavior)
   * assertThat(maps).extracting("bad key").containsExactly(null, null);</code></pre>
   *
   * @param propertiesOrFields the properties/fields to extract from the elements of the Iterable under test
   * @return a new assertion object whose object under test is the list of Tuple with extracted properties/fields values
   * as data.
   * @throws IntrospectionError if one of the given name does not match a field or property in one of the initial
   *                            Iterable's element.
   */
  @CheckReturnValue
  public AbstractListAssert<?, List<? extends Tuple>, Tuple, ObjectAssert<Tuple>> extracting(String... propertiesOrFields) {
    return executeAssertionNavigation(() -> {
      String extractedDescription = extractedDescriptionOf(propertiesOrFields);
      isNotNull(extractedDescription);
      List<Tuple> values = FieldsOrPropertiesExtractor.extract(actual, byName(propertiesOrFields));
      String description = mostRelevantDescription(info.description(), extractedDescription);
      return newListAssertInstanceForMethodsChangingElementType(values).as(description);
    }, ListAssert::nullListAssert);
  }

  /**
   * Extract the values from Iterable's elements under test by applying an extracting function on them. The returned
   * iterable becomes the instance under test.
   * <p>
   * It allows to test values from the elements more safely than by using {@link #extracting(String)}, as it
   * doesn't utilize introspection.
   * <p>
   * Let's have a look at an example:
   * <pre><code class='java'> // Build a list of TolkienCharacter, a TolkienCharacter has a name, and age and a Race (a specific class)
   * // they can be public field or properties, both can be extracted.
   * List&lt;TolkienCharacter&gt; fellowshipOfTheRing = new ArrayList&lt;TolkienCharacter&gt;();
   *
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Frodo&quot;, 33, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Sam&quot;, 38, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gandalf&quot;, 2020, MAIA));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Legolas&quot;, 1000, ELF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Pippin&quot;, 28, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gimli&quot;, 139, DWARF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Aragorn&quot;, 87, MAN);
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Boromir&quot;, 37, MAN));
   *
   * // fellowship has hobbitses, right, my presioussss?
   * assertThat(fellowshipOfTheRing).extracting(TolkienCharacter::getRace).contains(HOBBIT);</code></pre>
   * <p>
   * Note that the order of extracted property/field values is consistent with the iteration order of the Iterable under
   * test, for example if it's a {@link HashSet}, you won't be able to make any assumptions on the extracted values order.
   *
   * @param <V>       the type of elements extracted.
   * @param extractor the object transforming input object to desired one
   * @return a new assertion object whose object under test is the list of values extracted
   */
  @CheckReturnValue
  public <V> AbstractListAssert<?, List<? extends V>, V, ObjectAssert<V>> extracting(Function<? super ELEMENT, V> extractor) {
    return internalMap(extractor, "extracting");
  }

  /**
   * Maps the Iterable's elements under test by applying a mapping function, the resulting list becomes the instance under test.
   * <p>
   * This allows to test values from the elements more safely than by using {@link #extracting(String)}.
   * <p>
   * Let's have a look at an example:
   * <pre><code class='java'> // Build a list of TolkienCharacter, a TolkienCharacter has a name, and age and a Race (a specific class)
   * List&lt;TolkienCharacter&gt; fellowshipOfTheRing = new ArrayList&lt;TolkienCharacter&gt;();
   *
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Frodo&quot;, 33, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Sam&quot;, 38, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gandalf&quot;, 2020, MAIA));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Legolas&quot;, 1000, ELF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Pippin&quot;, 28, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gimli&quot;, 139, DWARF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Aragorn&quot;, 87, MAN);
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Boromir&quot;, 37, MAN));
   *
   * // fellowship has hobbitses, right, my precioussss?
   * assertThat(fellowshipOfTheRing).map(TolkienCharacter::getRace)
   *                                .contains(HOBBIT);</code></pre>
   * <p>
   * Note that the order of mapped values is consistent with the order of the Iterable under test, for example if
   * it's a {@link HashSet}, you won't be able to make any assumptions on the extracted values order.
   *
   * @param <V>    the type of elements resulting of the map operation.
   * @param mapper the {@link Function} transforming input object to desired one
   * @return a new assertion object whose object under test is the list of values extracted
   * @since 3.19.0
   */
  public <V> AbstractListAssert<?, List<? extends V>, V, ObjectAssert<V>> map(Function<? super ELEMENT, V> mapper) {
    return internalMap(mapper, "map");
  }

  private <V> AbstractListAssert<?, List<? extends V>, V, ObjectAssert<V>> internalMap(Function<? super ELEMENT, V> mapper,
                                                                                       String methodName) {
    return executeAssertionNavigation(() -> {
      isNotNull(methodName);
      List<V> values = FieldsOrPropertiesExtractor.extract(actual, mapper);
      return newListAssertInstanceForMethodsChangingElementType(values);
    }, ListAssert::nullListAssert);
  }

  /**
   * Extract the values from Iterable's elements under test by applying an extracting function (which might throw an
   * exception) on them. The returned iterable becomes the instance under test.
   * <p>
   * Any checked exception raised in the extractor is rethrown wrapped in a {@link RuntimeException}.
   * <p>
   * It allows to test values from the elements more safely than by using {@link #extracting(String)}, as it
   * doesn't utilize introspection.
   * <p>
   * Let's have a look at an example:
   * <pre><code class='java'> // Build a list of TolkienCharacter, a TolkienCharacter has a name, and age and a Race (a specific class)
   * // they can be public field or properties, both can be extracted.
   * List&lt;TolkienCharacter&gt; fellowshipOfTheRing = new ArrayList&lt;TolkienCharacter&gt;();
   *
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Frodo&quot;, 33, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Sam&quot;, 38, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gandalf&quot;, 2020, MAIA));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Legolas&quot;, 1000, ELF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Pippin&quot;, 28, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gimli&quot;, 139, DWARF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Aragorn&quot;, 87, MAN);
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Boromir&quot;, 37, MAN));
   *
   * assertThat(fellowshipOfTheRing).extracting(input -&gt; {
   *   if (input.getAge() &lt; 20) {
   *     throw new Exception("age &lt; 20");
   *   }
   *   return input.getName();
   * }).contains("Frodo");</code></pre>
   * <p>
   * Note that the order of extracted property/field values is consistent with the iteration order of the Iterable under
   * test, for example if it's a {@link HashSet}, you won't be able to make any assumptions on the extracted values
   * order.
   *
   * @param <EXCEPTION> the exception type of {@link ThrowingExtractor}
   * @param <V>         the type of elements extracted.
   * @param extractor   the object transforming input object to desired one
   * @return a new assertion object whose object under test is the list of values extracted
   * @since 3.7.0
   */
  @CheckReturnValue
  public <V, EXCEPTION extends Exception> AbstractListAssert<?, List<? extends V>, V, ObjectAssert<V>> extracting(ThrowingExtractor<? super ELEMENT, V, EXCEPTION> extractor) {
    return internalMap(extractor, "extracting");
  }

  /**
   * Maps the Iterable's elements by applying the given mapping function (which might throw an exception), the returned list
   * becomes the instance under test.
   * <p>
   * Any checked exception raised in the function is rethrown wrapped in a {@link RuntimeException}.
   * <p>
   * This allows to test values from the elements more safely than by using {@link #extracting(String)}.
   * <p>
   * Let's have a look at an example:
   * <pre><code class='java'> // Build a list of TolkienCharacter, a TolkienCharacter has a name, and age and a Race (a specific class)
   * List&lt;TolkienCharacter&gt; fellowshipOfTheRing = new ArrayList&lt;TolkienCharacter&gt;();
   *
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Frodo&quot;, 33, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Sam&quot;, 38, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gandalf&quot;, 2020, MAIA));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Legolas&quot;, 1000, ELF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Pippin&quot;, 28, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gimli&quot;, 139, DWARF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Aragorn&quot;, 87, MAN);
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Boromir&quot;, 37, MAN));
   *
   * assertThat(fellowshipOfTheRing).map(input -&gt; {
   *   if (input.getAge() &lt; 20) {
   *     throw new Exception("age &lt; 20");
   *   }
   *   return input.getName();
   * }).contains("Frodo");</code></pre>
   * <p>
   * Note that the order of mapped values is consistent with the order of the Iterable under test, for example if it's a
   * {@link HashSet}, you won't be able to make any assumptions on the extracted values order.
   *
   * @param <EXCEPTION> the exception type of {@link ThrowingExtractor}
   * @param <V>         the type of elements extracted.
   * @param mapper      the function transforming input object to desired one
   * @return a new assertion object whose object under test is the list of values extracted
   * @since 3.19.0
   */
  @CheckReturnValue
  public <V, EXCEPTION extends Exception> AbstractListAssert<?, List<? extends V>, V, ObjectAssert<V>> map(ThrowingExtractor<? super ELEMENT, V, EXCEPTION> mapper) {
    return map((Function<? super ELEMENT, V>) mapper);
  }

  /*
   * Should be used after any methods changing the elements type like {@link #extracting(Function)} as it will propagate the
   * correct assertions state, that is everything but the element comparator (since the element type has changed).
   */
  private <V> AbstractListAssert<?, List<? extends V>, V, ObjectAssert<V>> newListAssertInstanceForMethodsChangingElementType(List<V> values) {
    if (actual instanceof SortedSet) {
      // Reset the natural element comparator set when building an iterable assert instance for a SortedSet as it is likely not
      // compatible with extracted values type, example with a SortedSet<Person> using a comparator on the Person's age, after
      // extracting names we get a List<String> which is mot suitable for the age comparator
      usingDefaultElementComparator();
    }
    return newListAssertInstance(values).withAssertionState(myself);
  }

  /**
   * Extracts Iterable elements values by applying a function and concatenates the result into a list that becomes the instance
   * under test.
   * <p>
   * Example:
   * <pre><code class='java'> CartoonCharacter bart = new CartoonCharacter("Bart Simpson");
   * CartoonCharacter lisa = new CartoonCharacter("Lisa Simpson");
   * CartoonCharacter maggie = new CartoonCharacter("Maggie Simpson");
   *
   * CartoonCharacter homer = new CartoonCharacter("Homer Simpson");
   * homer.getChildren().add(bart);
   * homer.getChildren().add(lisa);
   * homer.getChildren().add(maggie);
   *
   * CartoonCharacter pebbles = new CartoonCharacter("Pebbles Flintstone");
   * CartoonCharacter fred = new CartoonCharacter("Fred Flintstone");
   * fred.getChildren().add(pebbles);
   *
   * List&lt;CartoonCharacter&gt; parents = list(homer, fred);
   *
   * // check children property which is a List&lt;CartoonCharacter&gt;
   * assertThat(parents).flatExtracting(CartoonCharacter::getChildren)
   *                    .containsOnly(bart, lisa, maggie, pebbles);</code></pre>
   * <p>
   * The extracted values order is consistent with both the order of the iterable itself and the extracted collections.
   *
   * @param <V>       the type of extracted elements.
   * @param extractor the {@link Function} transforming input object to an {@code Iterable} of desired ones
   * @return a new assertion object whose object under test is the list of values extracted
   */
  @CheckReturnValue
  public <V> AbstractListAssert<?, List<? extends V>, V, ObjectAssert<V>> flatExtracting(Function<? super ELEMENT, ? extends Collection<V>> extractor) {
    return internalFlatMap(extractor, "flatExtracting");
  }

  /**
   * Maps the Iterable's elements under test by applying the given {@link Function} and flattens the resulting collections in a
   * list becoming the object under test.
   * <p>
   * Example:
   * <pre><code class='java'> CartoonCharacter bart = new CartoonCharacter("Bart Simpson");
   * CartoonCharacter lisa = new CartoonCharacter("Lisa Simpson");
   * CartoonCharacter maggie = new CartoonCharacter("Maggie Simpson");
   *
   * CartoonCharacter homer = new CartoonCharacter("Homer Simpson");
   * homer.getChildren().add(bart);
   * homer.getChildren().add(lisa);
   * homer.getChildren().add(maggie);
   *
   * CartoonCharacter pebbles = new CartoonCharacter("Pebbles Flintstone");
   * CartoonCharacter fred = new CartoonCharacter("Fred Flintstone");
   * fred.getChildren().add(pebbles);
   *
   * List&lt;CartoonCharacter&gt; parents = list(homer, fred);
   *
   * // check children property which is a List&lt;CartoonCharacter&gt;
   * assertThat(parents).flatMap(CartoonCharacter::getChildren)
   *                    .containsOnly(bart, lisa, maggie, pebbles);</code></pre>
   * <p>
   * The mapped values order is consistent with both the order of the iterable itself and the mapped collections.
   *
   * @param <V>    the type of mapped elements.
   * @param mapper the {@link Function} transforming input object to an {@code Iterable} of desired ones
   * @return a new assertion object whose object under test is the list of values extracted
   * @since 3.19.0
   */
  @CheckReturnValue
  public <V> AbstractListAssert<?, List<? extends V>, V, ObjectAssert<V>> flatMap(Function<? super ELEMENT, ? extends Collection<V>> mapper) {
    return internalFlatMap(mapper, "flatMap");
  }

  private <V> AbstractListAssert<?, List<? extends V>, V, ObjectAssert<V>> internalFlatMap(Function<? super ELEMENT, ? extends Collection<V>> mapper,
                                                                                           String methodName) {
    return executeAssertionNavigation(() -> {
      isNotNull(methodName);
      List<V> result = FieldsOrPropertiesExtractor.extract(actual, mapper).stream()
                                                  .flatMap(Collection::stream)
                                                  .collect(toList());
      return newListAssertInstanceForMethodsChangingElementType(result);
    }, ListAssert::nullListAssert);
  }

  /**
   * Extracts Iterable elements values by applying a function (which might throw a checked exception) on them and
   * concatenates/flattens the result into a single list that becomes the instance under test.
   * <p>
   * Example:
   * <pre><code class='java'> CartoonCharacter bart = new CartoonCharacter("Bart Simpson");
   * CartoonCharacter lisa = new CartoonCharacter("Lisa Simpson");
   * CartoonCharacter maggie = new CartoonCharacter("Maggie Simpson");
   *
   * CartoonCharacter homer = new CartoonCharacter("Homer Simpson");
   * homer.getChildren().add(bart);
   * homer.getChildren().add(lisa);
   * homer.getChildren().add(maggie);
   *
   * CartoonCharacter pebbles = new CartoonCharacter("Pebbles Flintstone");
   * CartoonCharacter fred = new CartoonCharacter("Fred Flintstone");
   * fred.getChildren().add(pebbles);
   *
   * List&lt;CartoonCharacter&gt; parents = list(homer, fred);
   *
   * // check children property where getChildren() can throw an Exception!
   * assertThat(parents).flatExtracting(CartoonCharacter::getChildren)
   *                    .containsOnly(bart, lisa, maggie, pebbles);</code></pre>
   * <p>
   * The extracted values order is consistent with both the order of the iterable itself and the extracted collections.
   *
   * @param <V>         the type of extracted values.
   * @param <EXCEPTION> the exception type of {@link ThrowingExtractor}
   * @param extractor   the object transforming input object to an {@code Iterable} of desired ones
   * @return a new assertion object whose object under test is the list of values extracted
   * @since 3.7.0
   */
  @CheckReturnValue
  public <V, EXCEPTION extends Exception> AbstractListAssert<?, List<? extends V>, V, ObjectAssert<V>> flatExtracting(ThrowingExtractor<? super ELEMENT, ? extends Collection<V>, EXCEPTION> extractor) {
    return internalFlatMap(extractor, "flatExtracting");
  }

  /**
   * Maps the Iterable's elements under test by applying a mapping function (which might throw a checked exception) and
   * concatenates/flattens the result into a single list that becomes the instance under test.
   * <p>
   * Example:
   * <pre><code class='java'> CartoonCharacter bart = new CartoonCharacter("Bart Simpson");
   * CartoonCharacter lisa = new CartoonCharacter("Lisa Simpson");
   * CartoonCharacter maggie = new CartoonCharacter("Maggie Simpson");
   *
   * CartoonCharacter homer = new CartoonCharacter("Homer Simpson");
   * homer.getChildren().add(bart);
   * homer.getChildren().add(lisa);
   * homer.getChildren().add(maggie);
   *
   * CartoonCharacter pebbles = new CartoonCharacter("Pebbles Flintstone");
   * CartoonCharacter fred = new CartoonCharacter("Fred Flintstone");
   * fred.getChildren().add(pebbles);
   *
   * List&lt;CartoonCharacter&gt; parents = list(homer, fred);
   *
   * // check children property where getChildren() can throw an Exception!
   * assertThat(parents).flatMap(CartoonCharacter::getChildren)
   *                    .containsOnly(bart, lisa, maggie, pebbles);</code></pre>
   * <p>
   * The mapped values order is consistent with both the order of the iterable itself and the mapped collections.
   *
   * @param <V>         the type of mapped values.
   * @param <EXCEPTION> the exception type of {@link ThrowingExtractor}
   * @param mapper      the object transforming input object to an {@code Iterable} of desired ones
   * @return a new assertion object whose object under test is the list of values extracted
   * @since 3.19.0
   */
  @CheckReturnValue
  public <V, EXCEPTION extends Exception> AbstractListAssert<?, List<? extends V>, V, ObjectAssert<V>> flatMap(ThrowingExtractor<? super ELEMENT, ? extends Collection<V>, EXCEPTION> mapper) {
    return flatMap((Function<? super ELEMENT, ? extends Collection<V>>) mapper);
  }

  /**
   * Extracts multiple values from each {@code Iterable}'s element according to the given {@code Function}s and
   * concatenates/flattens them in a list that becomes the instance under test.
   * <p>
   * If extracted values were not flattened, instead of a simple list like (given 2 extractors):
   * <pre>  element1.value1, element1.value2, element2.value1, element2.value2, ...  </pre>
   * we would get a list of list like:
   * <pre>  list(element1.value1, element1.value2), list(element2.value1, element2.value2), ...  </pre>
   * <p>
   * Example:
   * <pre><code class='java'> // fellowshipOfTheRing is a List&lt;TolkienCharacter&gt;
   *
   * // values are extracted in order and flattened: age1, name1, age2, name2, age3 ...
   * assertThat(fellowshipOfTheRing).flatExtracting(TolkienCharacter::getAge,
   *                                                TolkienCharacter::getName)
   *                                .contains(33 ,"Frodo",
   *                                          1000, "Legolas",
   *                                          87, "Aragorn");</code></pre>
   * <p>
   * The resulting extracted values list is ordered by {@code Iterable}'s element first and then extracted values,
   * this is why is in the example age values come before names.
   *
   * @param extractors all the extractors to apply on each actual {@code Iterable}'s elements
   * @return a new assertion object whose object under test is a flattened list of all extracted values.
   */
  @CheckReturnValue
  @SafeVarargs
  public final AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> flatExtracting(Function<? super ELEMENT, ?>... extractors) {
    return executeAssertionNavigation(() -> doFlatExtracting(extractors), ListAssert::nullListAssert);
  }

  /**
   * Maps multiple values from each {@code Iterable}'s element according to the given {@code Function}s
   * and concatenates/flattens them in a list that becomes the instance under test.
   * <p>
   * If mapped values were not flattened, instead of a simple list like (given 2 extractors):
   * <pre>  element1.value1, element1.value2, element2.value1, element2.value2, ...  </pre>
   * we would get a list of list like:
   * <pre>  list(element1.value1, element1.value2), list(element2.value1, element2.value2), ...  </pre>
   * <p>
   * Example:
   * <pre><code class='java'> // fellowshipOfTheRing is a List&lt;TolkienCharacter&gt;
   *
   * // values are extracted in order and flattened: age1, name1, age2, name2, age3 ...
   * assertThat(fellowshipOfTheRing).flatMap(TolkienCharacter::getAge,
   *                                         TolkienCharacter::getName)
   *                                .contains(33 ,"Frodo",
   *                                          1000, "Legolas",
   *                                          87, "Aragorn");</code></pre>
   * <p>
   * The resulting mapped values list is ordered by {@code Iterable}'s element first and then mapped values, this is why is
   * in the example age values come before names.
   *
   * @param mappers all the mappers to apply on each actual {@code Iterable}'s elements
   * @return a new assertion object whose object under test is a flattened list of all mapped values.
   * @since 3.19.0
   */
  @CheckReturnValue
  @SafeVarargs
  public final AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> flatMap(Function<? super ELEMENT, ?>... mappers) {
    return executeAssertionNavigation(() -> doFlatMap(mappers), ListAssert::nullListAssert);
  }

  /**
   * Applies the given extractors and flattens the extracted values.
   *
   * @param extractors the extractors to apply
   * @return assertions on the flattened values
   */
  protected AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> doFlatExtracting(Function<? super ELEMENT, ?>[] extractors) {
    return internalFlatMap(extractors, "flatExtracting");
  }

  /**
   * Applies the given extractors and flattens the extracted values.
   *
   * @param extractors the extractors to apply
   * @return assertions on the flattened values
   */
  protected AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> doFlatMap(Function<? super ELEMENT, ?>[] extractors) {
    return internalFlatMap(extractors, "flatMap");
  }

  private AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> internalFlatMap(Function<? super ELEMENT, ?>[] extractors,
                                                                                       String method) {
    isNotNull(method);
    Stream<? extends ELEMENT> actualStream = stream(actual.spliterator(), false);
    List<Object> result = actualStream.flatMap(element -> Stream.of(extractors).map(extractor -> extractor.apply(element)))
                                      .collect(toList());
    return newListAssertInstanceForMethodsChangingElementType(result);
  }

  /**
   * Extracts multiple values from each {@code Iterable}'s element according to the given {@link ThrowingExtractor}s
   * and concatenates/flattens them in a list that becomes the object under test.
   * <p>
   * If extracted values were not flattened, instead of a simple list like (given 2 extractors):
   * <pre>  element1.value1, element1.value2, element2.value1, element2.value2, ...  </pre>
   * we would get a list of list like:
   * <pre>  list(element1.value1, element1.value2), list(element2.value1, element2.value2), ...  </pre>
   * <p>
   * Example:
   * <pre><code class='java'> // fellowshipOfTheRing is a List&lt;TolkienCharacter&gt;
   *
   * // values are extracted in order and flattened: age1, name1, age2, name2, age3 ...
   * assertThat(fellowshipOfTheRing).flatExtracting(input -&gt; {
   *   if (input.getAge() &lt; 20) {
   *     throw new Exception("age &lt; 20");
   *   }
   *   return input.getName();
   * }, input2 -&gt; {
   *   if (input2.getAge() &lt; 20) {
   *     throw new Exception("age &lt; 20");
   *   }
   *   return input2.getAge();
   * }).contains(33 ,"Frodo",
   *     1000, "Legolas",
   *     87, "Aragorn");</code></pre>
   * <p>
   * The resulting extracted values list is ordered by {@code Iterable}'s element first and then extracted values,
   * this is why is in the example age values come before names.
   *
   * @param <EXCEPTION> the exception type of {@link ThrowingExtractor}
   * @param extractors  all the extractors to apply on each actual {@code Iterable}'s elements
   * @return a new assertion object whose object under test is a flattened list of all extracted values.
   * @since 3.7.0
   */
  @CheckReturnValue
  @SafeVarargs
  public final <EXCEPTION extends Exception> AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> flatExtracting(ThrowingExtractor<? super ELEMENT, ?, EXCEPTION>... extractors) {
    return executeAssertionNavigation(() -> doFlatExtracting(extractors), ListAssert::nullListAssert);
  }

  /**
   * Maps multiple values from each {@code Iterable}'s element according to the given {@link ThrowingExtractor}s and
   * concatenates/flattens them in a list that becomes the object under test.
   * <p>
   * If mapped values were not flattened, instead of a simple list like (given 2 mappers):
   * <pre>  element1.value1, element1.value2, element2.value1, element2.value2, ...  </pre>
   * we would get a list of list like:
   * <pre>  list(element1.value1, element1.value2), list(element2.value1, element2.value2), ...  </pre>
   * <p>
   * Example:
   * <pre><code class='java'> // fellowshipOfTheRing is a List&lt;TolkienCharacter&gt;
   *
   * // values are extracted in order and flattened: age1, name1, age2, name2, age3 ...
   * assertThat(fellowshipOfTheRing).flatMap(input -&gt; {
   *   if (input.getAge() &lt; 20) {
   *     throw new Exception("age &lt; 20");
   *   }
   *   return input.getName();
   * }, input2 -&gt; {
   *   if (input2.getAge() &lt; 20) {
   *     throw new Exception("age &lt; 20");
   *   }
   *   return input2.getAge();
   * }).contains(33 ,"Frodo",
   *     1000, "Legolas",
   *     87, "Aragorn");</code></pre>
   * <p>
   * The resulting mapped values list is ordered by {@code Iterable}'s element first and then mapped values, this is why is in
   * the example age values come before names.
   *
   * @param <EXCEPTION> the exception type of {@link ThrowingExtractor}
   * @param mappers     all the mappers to apply on each actual {@code Iterable}'s elements
   * @return a new assertion object whose object under test is a flattened list of all extracted values.
   * @since 3.19.0
   */
  @CheckReturnValue
  @SafeVarargs
  public final <EXCEPTION extends Exception> AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> flatMap(ThrowingExtractor<? super ELEMENT, ?, EXCEPTION>... mappers) {
    return flatMap((Function<? super ELEMENT, ?>[]) mappers);
  }

  /**
   * Extract Iterable's elements values corresponding to the given property/field name and concatenates them into a list becoming
   * the new instance under test.
   * <p>
   * This allows testing the elements extracted values that are iterables or arrays.
   * <p>
   * For example:
   * <pre><code class='java'> CartoonCharacter bart = new CartoonCharacter("Bart Simpson");
   * CartoonCharacter lisa = new CartoonCharacter("Lisa Simpson");
   * CartoonCharacter maggie = new CartoonCharacter("Maggie Simpson");
   * CartoonCharacter homer = new CartoonCharacter("Homer Simpson");
   * homer.getChildren().add(bart);
   * homer.getChildren().add(lisa);
   * homer.getChildren().add(maggie);
   *
   * CartoonCharacter pebbles = new CartoonCharacter("Pebbles Flintstone");
   * CartoonCharacter fred = new CartoonCharacter("Fred Flintstone");
   * fred.getChildren().add(pebbles);
   *
   * List&lt;CartoonCharacter&gt; parents = list(homer, fred);
   *
   * // check children which is a List&lt;CartoonCharacter&gt;
   * assertThat(parents).flatExtracting("children")
   *                    .containsOnly(bart, lisa, maggie, pebbles);</code></pre>
   * <p>
   * The order of extracted values is consisted with both the order of the iterable itself and the extracted collections.
   *
   * @param fieldOrPropertyName the object transforming input object to an Iterable of desired ones
   * @return a new assertion object whose object under test is the list of values extracted
   * @throws IllegalArgumentException if one of the extracted property value was not an array or an iterable.
   */
  @CheckReturnValue
  public AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> flatExtracting(String fieldOrPropertyName) {
    return executeAssertionNavigation(() -> {
      isNotNull("flatExtracting: " + fieldOrPropertyName);
      List<Object> extractedValues = newArrayList();
      List<?> extractedGroups = FieldsOrPropertiesExtractor.extract(actual, byName(fieldOrPropertyName));
      for (Object group : extractedGroups) {
        // expecting group to be an iterable or an array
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
          CommonErrors.wrongElementTypeForFlatExtracting(group);
        }
      }
      return newListAssertInstanceForMethodsChangingElementType(extractedValues);
    }, ListAssert::nullListAssert);
  }

  /**
   * Use the given {@link Function}s to extract the values from the {@link Iterable}'s elements into a new {@link Iterable}
   * composed of {@link Tuple}s (a simple data structure containing the extracted values), this new {@link Iterable} becoming the
   * object under test.
   * <p>
   * It allows you to test values from the {@link Iterable}'s elements instead of testing the elements themselves, which sometimes can be
   * much less work!
   * <p>
   * The {@link Tuple} data correspond to the extracted values from the Iterable's elements, for instance if you pass functions
   * extracting "id", "name" and "email" values then each Tuple data will be composed of an id, a name and an email
   * extracted from the element of the initial Iterable (the Tuple's data order is the same as the given functions order).
   * <p>
   * Let's take a look at an example to make things clearer:
   * <pre><code class='java'> // Build a list of TolkienCharacter, a TolkienCharacter has a name, and age and a Race (a specific class)
   * // they can be public field or properties, both can be extracted.
   * List&lt;TolkienCharacter&gt; fellowshipOfTheRing = new ArrayList&lt;TolkienCharacter&gt;();
   *
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Frodo&quot;, 33, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Sam&quot;, 38, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gandalf&quot;, 2020, MAIA));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Legolas&quot;, 1000, ELF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Pippin&quot;, 28, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gimli&quot;, 139, DWARF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Aragorn&quot;, 87, MAN);
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Boromir&quot;, 37, MAN));
   *
   * // let's verify 'name', 'age' and Race of some TolkienCharacter in fellowshipOfTheRing:
   * assertThat(fellowshipOfTheRing).extracting(TolkienCharacter::getName,
   *                                            character -&gt; character.getAge(),
   *                                            TolkienCharacter::getRace)
   *                                .containsOnly(tuple(&quot;Frodo&quot;, 33, HOBBIT),
   *                                              tuple(&quot;Sam&quot;, 38, HOBBIT),
   *                                              tuple(&quot;Gandalf&quot;, 2020, MAIA),
   *                                              tuple(&quot;Legolas&quot;, 1000, ELF),
   *                                              tuple(&quot;Pippin&quot;, 28, HOBBIT),
   *                                              tuple(&quot;Gimli&quot;, 139, DWARF),
   *                                              tuple(&quot;Aragorn&quot;, 87, MAN),
   *                                              tuple(&quot;Boromir&quot;, 37, MAN));</code></pre>
   * You can use lambda expression or a method reference to extract the expected values.
   * <p>
   * Use {@link Tuple#tuple(Object...)} to initialize the expected values.
   * <p>
   * Note that the order of the extracted tuples list is consistent with the iteration order of the Iterable under test,
   * for example if it's a {@link HashSet}, you won't be able to make any assumptions on the extracted tuples order.
   *
   * @param extractors the extractor functions to extract a value from an element of the Iterable under test.
   * @return a new assertion object whose object under test is the list of Tuples containing the extracted values.
   */
  @CheckReturnValue
  @SafeVarargs
  public final AbstractListAssert<?, List<? extends Tuple>, Tuple, ObjectAssert<Tuple>> extracting(Function<? super ELEMENT, ?>... extractors) {
    return executeAssertionNavigation(() -> doExtracting(extractors), ListAssert::nullListAssert);
  }

  /**
   * Use the given {@link Function}s to map the {@link Iterable}'s elements into a {@link List} of {@link Tuple}s
   * (a simple data structure containing the mapped values), this new list becoming the object under test.
   * <p>
   * This allows you to test values from the {@link Iterable}'s elements instead of testing the elements themselves, which
   * sometimes can be much less work!
   * <p>
   * The {@link Tuple} data correspond to the extracted values from the Iterable's elements, for instance if you pass functions
   * mapping "id", "name" and "email" values then each {@code Tuple} data will be composed of an id, a name and an email
   * mapped from the element of the initial Iterable (the Tuple's data order is the same as the given functions order).
   * <p>
   * Let's take a look at an example to make things clearer:
   * <pre><code class='java'> // Build a list of TolkienCharacter, a TolkienCharacter has a name, and age and a Race (a specific class)
   * // they can be public field or properties, both can be extracted.
   * List&lt;TolkienCharacter&gt; fellowshipOfTheRing = new ArrayList&lt;TolkienCharacter&gt;();
   *
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Frodo&quot;, 33, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Sam&quot;, 38, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gandalf&quot;, 2020, MAIA));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Legolas&quot;, 1000, ELF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Pippin&quot;, 28, HOBBIT));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Gimli&quot;, 139, DWARF));
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Aragorn&quot;, 87, MAN);
   * fellowshipOfTheRing.add(new TolkienCharacter(&quot;Boromir&quot;, 37, MAN));
   *
   * // let's verify 'name', 'age' and Race of some TolkienCharacter in fellowshipOfTheRing:
   * assertThat(fellowshipOfTheRing).map(TolkienCharacter::getName,
   *                                     character -&gt; character.getAge(),
   *                                     TolkienCharacter::getRace)
   *                                .containsOnly(tuple(&quot;Frodo&quot;, 33, HOBBIT),
   *                                              tuple(&quot;Sam&quot;, 38, HOBBIT),
   *                                              tuple(&quot;Gandalf&quot;, 2020, MAIA),
   *                                              tuple(&quot;Legolas&quot;, 1000, ELF),
   *                                              tuple(&quot;Pippin&quot;, 28, HOBBIT),
   *                                              tuple(&quot;Gimli&quot;, 139, DWARF),
   *                                              tuple(&quot;Aragorn&quot;, 87, MAN),
   *                                              tuple(&quot;Boromir&quot;, 37, MAN));</code></pre>
   * You can use lambda expression or a method reference to extract the expected values.
   * <p>
   * Use {@link Tuple#tuple(Object...)} to initialize the expected values.
   * <p>
   * Note that the order of the extracted tuples list is consistent with the iteration order of the Iterable under test,
   * for example if it's a {@link HashSet}, you won't be able to make any assumptions on the extracted tuples order.
   *
   * @param mappers the mapper functions to extract a value from an element of the Iterable under test.
   * @return a new assertion object whose object under test is the list of Tuples containing the extracted values.
   * @since 3.19.0
   */
  @CheckReturnValue
  @SafeVarargs
  public final AbstractListAssert<?, List<? extends Tuple>, Tuple, ObjectAssert<Tuple>> map(Function<? super ELEMENT, ?>... mappers) {
    return executeAssertionNavigation(() -> doMap(mappers), ListAssert::nullListAssert);
  }

  /**
   * Applies the given extractors to each element.
   *
   * @param extractors the extractors to apply
   * @return assertions on tuples of extracted values
   */
  protected AbstractListAssert<?, List<? extends Tuple>, Tuple, ObjectAssert<Tuple>> doMap(Function<? super ELEMENT, ?>[] extractors) {
    return internalMap(extractors, "map");
  }

  /**
   * Applies the given extractors to each element.
   *
   * @param extractors the extractors to apply
   * @return assertions on tuples of extracted values
   */
  protected AbstractListAssert<?, List<? extends Tuple>, Tuple, ObjectAssert<Tuple>> doExtracting(Function<? super ELEMENT, ?>[] extractors) {
    return internalMap(extractors, "extracting");
  }

  private AbstractListAssert<?, List<? extends Tuple>, Tuple, ObjectAssert<Tuple>> internalMap(Function<? super ELEMENT, ?>[] extractors,
                                                                                               String methodName) {
    isNotNull(methodName);
    // combine all extractors into one function
    Function<ELEMENT, Tuple> tupleExtractor = objectToExtractValueFrom -> new Tuple(Stream.of(extractors)
                                                                                          .map(extractor -> extractor.apply(objectToExtractValueFrom))
                                                                                          .toArray());
    List<Tuple> tuples = stream(actual.spliterator(), false).map(tupleExtractor).collect(toList());
    return newListAssertInstanceForMethodsChangingElementType(tuples);
  }

  /**
   * Extract the given property/field values from each {@code Iterable}'s element and
   * flatten the extracted values in a list that is used as the new object under test.
   * <p>
   * Given 2 properties, if the extracted values were not flattened, instead having a simple list like:
   * <pre>  element1.value1, element1.value2, element2.value1, element2.value2, ...  </pre>
   * ... we would get a list of list:
   * <pre>  list(element1.value1, element1.value2), list(element2.value1, element2.value2), ...  </pre>
   * <p>
   * Example:
   * <pre><code class='java'> // fellowshipOfTheRing is a List&lt;TolkienCharacter&gt;
   *
   * // values are extracted in order and flattened: age1, name1, age2, name2, age3 ...
   * assertThat(fellowshipOfTheRing).flatExtracting("age", "name")
   *                                .contains(33 ,"Frodo",
   *                                          1000, "Legolas",
   *                                          87, "Aragorn");</code></pre>
   *
   * @param fieldOrPropertyNames the field and/or property names to extract from each actual {@code Iterable}'s element
   * @return a new assertion object whose object under test is a flattened list of all extracted values.
   * @throws IllegalArgumentException if fieldOrPropertyNames vararg is null or empty
   * @since 2.5.0 / 3.5.0
   */
  @CheckReturnValue
  public AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> flatExtracting(String... fieldOrPropertyNames) {
    return executeAssertionNavigation(() -> {
      String flatExtractingDescription = "flatExtracting: " + descriptionOf(fieldOrPropertyNames);
      isNotNull(flatExtractingDescription);
      List<Object> extractedValues = FieldsOrPropertiesExtractor.extract(actual, byName(fieldOrPropertyNames)).stream()
                                                                .flatMap(tuple -> tuple.toList().stream())
                                                                .collect(toList());
      String description = mostRelevantDescription(info.description(), flatExtractingDescription);
      return newListAssertInstanceForMethodsChangingElementType(extractedValues).withAssertionState(myself).as(description);
    }, ListAssert::nullListAssert);
  }

  @Override
  public SELF containsExactlyElementsOf(Iterable<? extends ELEMENT> iterable) {
    return containsExactly(toArray(iterable));
  }

  @Override
  public SELF containsOnlyOnceElementsOf(Iterable<? extends ELEMENT> iterable) {
    return containsOnlyOnce(toArray(iterable));
  }

  @Override
  public SELF hasSameElementsAs(Iterable<? extends ELEMENT> iterable) {
    return containsOnly(toArray(iterable));
  }

  /**
   * Allows to set a specific comparator for the given type of elements or their fields.
   * <p>
   * Example:
   * <pre><code class='java'>
   *     // assertion will pass
   *     assertThat(asList("some", new BigDecimal("4.2")))
   *         .usingComparatorForType(BIG_DECIMAL_COMPARATOR, BigDecimal.class)
   *         .contains(new BigDecimal("4.20"));
   * </code></pre>
   *
   * @param <T>        the type of elements to compare.
   * @param comparator the {@link java.util.Comparator} to use
   * @param type       the {@link java.lang.Class} of the type of the element or element fields the comparator should be used for
   * @return {@code this} assertions object
   * @since 2.9.0 / 3.9.0
   */
  @CheckReturnValue
  public <T> SELF usingComparatorForType(Comparator<T> comparator, Class<T> type) {
    if (!(elementComparisonStrategy instanceof ComparatorBasedComparisonStrategy)) {
      usingElementComparator(new ExtendedByTypesComparator(getComparatorsByType()));
    }

    getComparatorsForElementPropertyOrFieldTypes().registerComparator(type, comparator);
    getComparatorsByType().registerComparator(type, comparator);

    return myself;
  }

  /**
   * Enable using a recursive field by field comparison strategy similar to {@link #usingRecursiveComparison()} but contrary to the latter <b>you can chain any iterable assertions after this method</b> (this is why this method exists).
   * <p>
   * This method uses the default {@link RecursiveComparisonConfiguration}, if you need to customize it use {@link #usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration)} instead.
   * <p>
   * There are differences between this approach and {@link #usingRecursiveComparison()}:
   * <ul>
   *   <li>contrary to {@link RecursiveComparisonAssert}, you can chain any iterable assertions after this method.</li>
   *   <li><b>no</b> comparators registered with {@link AbstractIterableAssert#usingComparatorForType(Comparator, Class)} will be used, you need to register them in the configuration object.</li>
   *   <li>the assertion errors won't be as detailed as {@link RecursiveComparisonAssert#isEqualTo(Object)} which shows the field differences.</li>
   * </ul>
   * <p>
   * This last point makes sense, take the {@link #contains(Object...)} assertion, it would not be relevant to report the differences of all the iterable's elements differing from the values to look for.
   * <p>
   * Example:
   * <pre><code class='java'> public record Person(String name, boolean hasPhd) {}
   *
   * Person drSheldon = new Person("Sheldon Cooper", true);
   * Person drLeonard = new Person("Leonard Hofstadter", true);
   * Person drRaj = new Person("Raj Koothrappali", true);
   *
   * Person sheldon = new Person("Sheldon Cooper", true);
   * Person leonard = new Person("Leonard Hofstadter", true);
   * Person raj = new Person("Raj Koothrappali", true);
   * Person howard = new Person("Howard Wolowitz", true);
   *
   * List&lt;Object&gt; doctors = list(drSheldon, drLeonard, drRaj);
   * List&lt;Person&gt; people = list(sheldon, leonard, raj);
   *
   * // assertion succeeds as both lists contains equivalent items in order.
   * assertThat(doctors).usingRecursiveFieldByFieldElementComparator()
   *                    .containsExactlyElementsOf(List.of(sheldon, leonard, raj));
   *
   * // assertion fails because drLeonard and misspelledLeonard names are different.
   * Person misspelledLeonard = new Person("Leonard Ofstater", true);
   * assertThat(doctors).usingRecursiveFieldByFieldElementComparator()
   *                    .contains(misspelledLeonard);
   *
   * // assertion fails because howard is missing and leonard is not expected.
   * people = list(howard, sheldon, raj);
   * assertThat(doctors).usingRecursiveFieldByFieldElementComparator()
   *                    .containsExactlyInAnyOrderElementsOf(List.of(howard, sheldon, raj));</code></pre>
   * <p>
   * Another point worth mentioning: <b>elements order does matter if the expected iterable is ordered</b>, for example comparing a {@code Set<Person>} to a {@code List<Person>} fails as {@code List} is ordered and {@code Set} is not.<br>
   * The ordering can be ignored by calling {@link RecursiveComparisonAssert#ignoringCollectionOrder ignoringCollectionOrder} allowing ordered/unordered iterable comparison, note that {@link RecursiveComparisonAssert#ignoringCollectionOrder ignoringCollectionOrder} is applied recursively on any nested iterable fields, if this behavior is too generic,
   * use the more fine-grained {@link RecursiveComparisonAssert#ignoringCollectionOrderInFields(String...) ignoringCollectionOrderInFields} or
   * {@link RecursiveComparisonAssert#ignoringCollectionOrderInFieldsMatchingRegexes(String...) ignoringCollectionOrderInFieldsMatchingRegexes}.
   *
   * @return {@code this} assertion object.
   * @see RecursiveComparisonConfiguration
   * @see #usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration)
   * @since 2.5.0 / 3.5.0 - breaking change in 3.20.0
   */
  @CheckReturnValue
  public SELF usingRecursiveFieldByFieldElementComparator() {
    return usingRecursiveFieldByFieldElementComparator(new RecursiveComparisonConfiguration(info.representation()));
  }

  /**
   * Enable using a recursive field by field comparison strategy similar to {@link #usingRecursiveComparison()} but contrary to the latter <b>you can chain any iterable assertions after this method</b> (this is why this method exists).
   * <p>
   * The given {@link RecursiveComparisonConfiguration} is used to tweak the comparison behavior, for example by {@link RecursiveComparisonConfiguration#ignoreCollectionOrder(boolean) ignoring collection order}.
   * <p>
   * RecursiveComparisonConfiguration exposes a {@link RecursiveComparisonConfiguration.Builder builder} to ease setting the comparison behaviour,
   * call {@link RecursiveComparisonConfiguration#builder() RecursiveComparisonConfiguration.builder()} to start building your configuration.
   * <p>
   * There are differences between this approach and {@link #usingRecursiveComparison()}:
   * <ul>
   *   <li>contrary to {@link RecursiveComparisonAssert}, you can chain any iterable assertions after this method.</li>
   *   <li><b>no</b> comparators registered with {@link AbstractIterableAssert#usingComparatorForType(Comparator, Class)} will be used, you need to register them in the configuration object.</li>
   *   <li>the assertion errors won't be as detailed as {@link RecursiveComparisonAssert#isEqualTo(Object)} which shows the field differences.</li>
   * </ul>
   * <p>
   * This last point makes sense, take the {@link #contains(Object...)} assertion, it would not be relevant to report the differences of all the iterable's elements differing from the values to look for.
   * <p>
   * Example:
   * <pre><code class='java'> public record Person(String name, boolean hasPhd) {}
   *
   * Person drSheldon = new Person("Sheldon Cooper", true);
   * Person drLeonard = new Person("Leonard Hofstadter", true);
   * Person drRaj = new Person("Raj Koothrappali", true);
   *
   * Person sheldon = new Person("Sheldon Cooper", false);
   * Person leonard = new Person("Leonard Hofstadter", false);
   * Person raj = new Person("Raj Koothrappali", false);
   * Person howard = new Person("Howard Wolowitz", false);
   *
   * List&lt;Object&gt; doctors = List.of(drSheldon, drLeonard, drRaj);
   * List&lt;Person&gt; people = List.of(sheldon, leonard, raj);
   *
   * RecursiveComparisonConfiguration configuration = RecursiveComparisonConfiguration.builder()
   *                                                                                  .withIgnoredFields("hasPhd")
   *                                                                                  .build();
   *
   * // assertion succeeds: as both lists contains equivalent items in order since we ignored the hasPhd field
   * assertThat(doctors).usingRecursiveFieldByFieldElementComparator(configuration)
   *                    .containsExactlyElementsOf(List.of(sheldon, leonard, raj));
   *
   * // assertion fails because leonard names are different.
   *  Person misspelledLeonard = new Person("Leonard Ofstater", true);
   * assertThat(doctors).usingRecursiveFieldByFieldElementComparator(configuration)
   *                    .contains(leonard);
   *
   * // assertion fails because howard is missing and leonard is not expected.
   * people = List.of(howard, sheldon, raj);
   * assertThat(doctors).usingRecursiveFieldByFieldElementComparator(configuration)
   *                    .containsExactlyInAnyOrderElementsOf(List.of(howard, sheldon, raj));</code></pre>
   * <p>
   * A detailed documentation for the recursive comparison is available here: <a href="https://assertj.github.io/doc/#assertj-core-recursive-comparison">https://assertj.github.io/doc/#assertj-core-recursive-comparison</a>.
   * <p>
   * A point worth mentioning: <b>elements order does matter if the expected iterable is ordered</b>, for example comparing a {@code Set<Person>} to a {@code List<Person>} fails as {@code List} is ordered and {@code Set} is not.<br>
   * The ordering can be ignored by calling {@link RecursiveComparisonAssert#ignoringCollectionOrder ignoringCollectionOrder} allowing ordered/unordered iterable comparison, note that {@link RecursiveComparisonAssert#ignoringCollectionOrder ignoringCollectionOrder} is applied recursively on any nested iterable fields, if this behavior is too generic,
   * use the more fine-grained {@link RecursiveComparisonAssert#ignoringCollectionOrderInFields(String...) ignoringCollectionOrderInFields} or
   * {@link RecursiveComparisonAssert#ignoringCollectionOrderInFieldsMatchingRegexes(String...) ignoringCollectionOrderInFieldsMatchingRegexes}.
   *
   * @param configuration the recursive comparison configuration.
   * @return {@code this} assertion object.
   * @see RecursiveComparisonConfiguration
   * @since 3.17.0
   */
  public SELF usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration configuration) {
    return usingElementComparator(new ConfigurableRecursiveFieldByFieldComparator(configuration));
  }

  /**
   * Enable using a recursive field by field comparison strategy when calling the chained {@link RecursiveComparisonAssert},
   * <p>
   * There are differences between this approach and {@link #usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration)}:
   * <ul>
   *   <li>you can only chain {@link RecursiveComparisonAssert} assertions (basically {@link RecursiveComparisonAssert#isEqualTo(Object) isEqualTo}) and (basically {@link RecursiveComparisonAssert#isNotEqualTo(Object) isNotEqualTo}), no iterable assertions.</li>
   *   <li>{@link RecursiveComparisonAssert#isEqualTo(Object) isEqualTo} assertion error will report all field differences (very detailed).</li>
   *   <li>no comparators registered with {@link AbstractIterableAssert#usingComparatorForType(Comparator, Class)} will be used, you need to register them in chained call like {@link RecursiveComparisonAssert#withComparatorForType(Comparator, Class)}.</li>
   * </ul>
   * <p>
   * If you need to chain iterable assertions using recursive comparisons call {@link #usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration)} instead.
   * <p>
   * Example:
   * <pre><code class='java'> public class Person {
   *   String name;
   *   boolean hasPhd;
   * }
   *
   * public class Doctor {
   *  String name;
   *  boolean hasPhd;
   * }
   *
   * Doctor drSheldon = new Doctor("Sheldon Cooper", true);
   * Doctor drLeonard = new Doctor("Leonard Hofstadter", true);
   * Doctor drRaj = new Doctor("Raj Koothrappali", true);
   *
   * Person sheldon = new Person("Sheldon Cooper", true);
   * Person leonard = new Person("Leonard Hofstadter", true);
   * Person raj = new Person("Raj Koothrappali", true);
   * Person howard = new Person("Howard Wolowitz", false);
   *
   * List&lt;Doctor&gt; doctors = Arrays.asList(drSheldon, drLeonard, drRaj);
   * List&lt;Person&gt; people = Arrays.asList(sheldon, leonard, raj);
   *
   * // assertion succeeds as both lists contains equivalent items in order.
   * assertThat(doctors).usingRecursiveComparison()
   *                    .isEqualTo(people);
   *
   * // assertion fails because leonard names are different.
   * leonard.setName("Leonard Ofstater");
   * assertThat(doctors).usingRecursiveComparison()
   *                    .isEqualTo(people);
   *
   * // assertion fails because howard is missing and leonard is not expected.
   * people = Arrays.asList(howard, sheldon, raj);
   * assertThat(doctors).usingRecursiveComparison()
   *                    .isEqualTo(people);</code></pre>
   * <p>
   * A detailed documentation for the recursive comparison is available here: <a href="https://assertj.github.io/doc/#assertj-core-recursive-comparison">https://assertj.github.io/doc/#assertj-core-recursive-comparison</a>.
   * <p>
   * The default recursive comparison behavior is {@link RecursiveComparisonConfiguration configured} as follows:
   * <ul>
   *   <li> different types of iterable can be compared by default, this allows to compare for example an {@code List<Person>} and a {@code LinkedHashSet<PersonDto>}.<br>
   *        This behavior can be turned off by calling {@link RecursiveComparisonAssert#withStrictTypeChecking() withStrictTypeChecking}.</li>
   *   <li>overridden equals methods are used in the comparison (unless stated otherwise - see <a href="https://assertj.github.io/doc/#assertj-core-recursive-comparison-ignoring-equals">https://assertj.github.io/doc/#assertj-core-recursive-comparison-ignoring-equals</a>)</li>
   *   <li>the following types are compared with these comparators:
   *     <ul>
   *       <li>{@code java.lang.Double}: {@code DoubleComparator} with precision of 1.0E-15</li>
   *       <li>{@code java.lang.Float}: {@code FloatComparator }with precision of 1.0E-6</li>
   *     </ul>
   *   </li>
   * </ul>
   * <p>
   * Another point worth mentioning: <b>elements order does matter if the expected iterable is ordered</b>, for example comparing a {@code Set<Person>} to a {@code List<Person>} fails as {@code List} is ordered and {@code Set} is not.<br>
   * The ordering can be ignored by calling {@link RecursiveComparisonAssert#ignoringCollectionOrder ignoringCollectionOrder} allowing ordered/unordered iterable comparison, note that {@link RecursiveComparisonAssert#ignoringCollectionOrder ignoringCollectionOrder} is applied recursively on any nested iterable fields, if this behavior is too generic,
   * use the more fine-grained {@link RecursiveComparisonAssert#ignoringCollectionOrderInFields(String...) ignoringCollectionOrderInFields} or
   * {@link RecursiveComparisonAssert#ignoringCollectionOrderInFieldsMatchingRegexes(String...) ignoringCollectionOrderInFieldsMatchingRegexes}.
   * <p>
   * At the moment, only `isEqualTo` can be chained after this method but there are plans to provide assertions.
   *
   * @return a new {@link RecursiveComparisonAssert} instance
   * @see RecursiveComparisonConfiguration RecursiveComparisonConfiguration
   * @since 3.15.0
   */
  @Beta
  @Override
  public RecursiveComparisonAssert<?> usingRecursiveComparison() {
    // overridden for javadoc and to make this method public
    return super.usingRecursiveComparison();
  }

  /**
   * Same as {@link #usingRecursiveComparison()} but allows to specify your own {@link RecursiveComparisonConfiguration}.
   * <p>
   * Another difference is that any comparators previously registered with {@link AbstractIterableAssert#usingComparatorForType(Comparator, Class)} will be used in the comparison.
   *
   * @param recursiveComparisonConfiguration the {@link RecursiveComparisonConfiguration} used in the chained {@link RecursiveComparisonAssert#isEqualTo(Object) isEqualTo} assertion.
   * @return a new {@link RecursiveComparisonAssert} instance built with the given {@link RecursiveComparisonConfiguration}.
   * @since 3.15.0
   */
  @Beta
  @Override
  public RecursiveComparisonAssert<?> usingRecursiveComparison(RecursiveComparisonConfiguration recursiveComparisonConfiguration) {
    return super.usingRecursiveComparison(recursiveComparisonConfiguration).withTypeComparators(comparatorsByType);
  }

  /**
   * <p>Asserts that the given predicate is met for all fields of the object under test <b>recursively</b> (but not the object itself).</p>
   *
   * <p>For example if the object under test is an instance of class A, A has a B field and B a C field then the assertion checks A's B field and B's C field and all C's fields.</p>
   *
   * <p>The recursive algorithm employs cycle detection, so object graphs with cyclic references can safely be asserted over without causing looping.</p>
   *
   * <p>This method enables recursive asserting using default configuration, which means all fields of all objects have the
   * {@link java.util.function.Predicate} applied to them (including primitive fields), no fields are excluded, but:
   * <ul>
   *   <li>The recursion does not enter into Java Class Library types (java.*, javax.*)</li>
   *   <li>The {@link java.util.function.Predicate} is applied to {@link Iterable} and array elements (but not the iterable/array itself)</li>
   *   <li>The {@link java.util.function.Predicate} is applied to {@link java.util.Map} values but not the map itself or its keys</li>
   *   <li>The {@link java.util.function.Predicate} is applied to {@link java.util.Optional} and primitive optional values</li>
   * </ul>
   * <p>You can change how the recursive assertion deals with arrays, iterables, maps and optionals, see:</p>
   * <ul>
   *   <li>{@link RecursiveAssertionAssert#withIterableAssertionPolicy(RecursiveAssertionConfiguration.IterableAssertionPolicy)} for iterables and arrays</li>
   *   <li>{@link RecursiveAssertionAssert#withMapAssertionPolicy(RecursiveAssertionConfiguration.MapAssertionPolicy)} for maps</li>
   *   <li>{@link RecursiveAssertionAssert#withOptionalAssertionPolicy(RecursiveAssertionConfiguration.OptionalAssertionPolicy)} for optionals</li>
   * </ul>
   *
   * <p>It is possible to assert several predicates over the object graph in a row.</p>
   *
   * <p>The classes used in recursive asserting are <em>not</em> thread safe. Care must be taken when running tests in parallel
   * not to run assertions over object graphs that are being shared between tests.</p>
   *
   * <p><strong>Example</strong></p>
   * <pre><code style='java'> class Author {
   *   String name;
   *   String email;
   *   List&lt;Book&gt; books = new ArrayList&lt;&gt;();
   *
   *   Author(String name, String email) {
   *     this.name = name;
   *     this.email = email;
   *   }
   * }
   *
   * class Book {
   *   String title;
   *   Author[] authors;
   *
   *   Book(String title, Author[] authors) {
   *     this.title = title;
   *     this.authors = authors;
   *   }
   * }
   *
   * Author pramodSadalage = new Author("Pramod Sadalage", "p.sadalage@recursive.test");
   * Author martinFowler = new Author("Martin Fowler", "m.fowler@recursive.test");
   * Author kentBeck = new Author("Kent Beck", "k.beck@recursive.test");
   *
   * Book noSqlDistilled = new Book("NoSql Distilled", new Author[] {pramodSadalage, martinFowler});
   * pramodSadalage.books.add(noSqlDistilled);
   * martinFowler.books.add(noSqlDistilled);
   *
   * Book refactoring = new Book("Refactoring", new Author[] {martinFowler, kentBeck});
   * martinFowler.books.add(refactoring);
   * kentBeck.books.add(refactoring);
   *
   * // assertion succeeds
   * List&lt;Author&gt; authors = Arrays.asList(pramodSadalage, kentBeck);
   * assertThat(authors).usingRecursiveAssertion()
   *                    .allFieldsSatisfy(field -> field != null); </code></pre>
   *
   * <p>In case one or more fields in the object graph fails the predicate test, the entire assertion will fail. Failing fields
   * will be listed in the failure report using a JSON path-ish notation.</p>
   *
   * @return A new instance of {@link RecursiveAssertionAssert} built with a default {@link RecursiveAssertionConfiguration}.
   */
  @Override
  public RecursiveAssertionAssert usingRecursiveAssertion() {
    return super.usingRecursiveAssertion();
  }

  /**
   * <p>The same as {@link #usingRecursiveAssertion()}, but this method allows the developer to pass in an explicit recursion
   * configuration. This configuration gives fine-grained control over what to include in the recursion, such as:</p>
   *
   * <ul>
   *   <li>Exclusion of fields that are null</li>
   *   <li>Exclusion of fields by path</li>
   *   <li>Exclusion of fields by type</li>
   *   <li>Exclusion of primitive fields</li>
   *   <li>Inclusion of Java Class Library types in the recursive execution</li>
   *   <li>Treatment of {@link Iterable} and array objects</li>
   *   <li>Treatment of {@link java.util.Map} objects</li>
   *   <li>Treatment of Optional and primitive Optional objects</li>
   * </ul>
   *
   * <p>Please refer to the documentation of {@link RecursiveAssertionConfiguration.Builder} for more details.</p>
   *
   * @param recursiveAssertionConfiguration The recursion configuration described above.
   * @return A new instance of {@link RecursiveAssertionAssert} built with a default {@link RecursiveAssertionConfiguration}.
   */
  @Override
  public RecursiveAssertionAssert usingRecursiveAssertion(RecursiveAssertionConfiguration recursiveAssertionConfiguration) {
    return super.usingRecursiveAssertion(recursiveAssertionConfiguration);
  }

  /**
   * The assertions chained after this method will use a recursive field by field comparison on the given fields (including
   * inherited fields) instead of relying on the element <code>equals</code> method.
   * This is handy when the element <code>equals</code> method is not overridden or implemented as you expect.
   * <p>
   * Nested fields are supported and are expressed like: {@code name.first}
   * <p>
   * The comparison is <b>recursive</b>: elements are compared field by field, if a field type has fields they are also compared
   * field by field (and so on).
   * <p>
   * Example:
   * <pre><code class='java'> Player derrickRose = new Player(new Name("Derrick", "Rose"), "Chicago Bulls");
   * derrickRose.nickname = new Name("Crazy", "Dunks");
   *
   * Player jalenRose = new Player(new Name("Jalen", "Rose"), "Chicago Bulls");
   * jalenRose.nickname = new Name("Crazy", "Defense");
   *
   * // assertion succeeds as all compared fields match
   * assertThat(list(derrickRose)).usingRecursiveFieldByFieldElementComparatorOnFields("name.last", "team", "nickname.first")
   *                              .contains(jalenRose);
   *
   * // assertion fails, name.first values differ
   * assertThat(list(derrickRose)).usingRecursiveFieldByFieldElementComparatorOnFields("name")
   *                              .contains(jalenRose);</code></pre>
   * <p>
   * This method is actually a shortcut of {@link #usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration)}
   * with a configuration comparing only the given fields, the previous example can be written as:
   * <pre><code class='java'> RecursiveComparisonConfiguration configuration = RecursiveComparisonConfiguration.builder()
   *                                                                                  .withComparedFields("name.last", "team", "nickname.first")
   *                                                                                  .build();
   *
   * assertThat(list(derrickRose)).usingRecursiveFieldByFieldElementComparator(configuration)
   *                              .contains(jalenRose);</code></pre>
   * The recursive comparison is documented here: <a href="https://assertj.github.io/doc/#assertj-core-recursive-comparison">https://assertj.github.io/doc/#assertj-core-recursive-comparison</a>
   *
   * @param fields the field names to exclude in the elements comparison.
   * @return {@code this} assertion object.
   * @see #usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration)
   * @see <a href="https://assertj.github.io/doc/#assertj-core-recursive-comparison">https://assertj.github.io/doc/#assertj-core-recursive-comparison</a>
   * @since 3.20.0
   */
  @CheckReturnValue
  public SELF usingRecursiveFieldByFieldElementComparatorOnFields(String... fields) {
    RecursiveComparisonConfiguration recursiveComparisonConfiguration = RecursiveComparisonConfiguration.builder()
                                                                                                        .withComparedFields(fields)
                                                                                                        .build();
    return usingRecursiveFieldByFieldElementComparator(recursiveComparisonConfiguration);
  }

  /**
   * Uses the given comparison strategy for iterable assertions.
   *
   * @param comparisonStrategy the comparison strategy to use
   * @return this assertion object
   */
  protected SELF usingComparisonStrategy(ComparisonStrategy comparisonStrategy) {
    useElementComparisonStrategy(comparisonStrategy);
    return myself;
  }

  /// Sets the comparison strategy used to compare the actual elements.
  ///
  /// @param comparisonStrategy the element comparison strategy
  private void useElementComparisonStrategy(ComparisonStrategy comparisonStrategy) {
    elementComparisonStrategy = comparisonStrategy;
  }

  /// Returns the comparison strategy used to compare the actual elements.
  ///
  /// @return the element comparison strategy
  ComparisonStrategy getElementComparisonStrategy() {
    return elementComparisonStrategy;
  }

  /**
   * The assertions chained after this method will use a recursive field by field comparison on all fields (including inherited
   * fields) <b>except</b> the given ones instead of relying on the element <code>equals</code> method.
   * This is handy when the element <code>equals</code> method is not overridden or implemented as you expect.
   * <p>
   * Nested fields are supported and are expressed like: {@code name.first}
   * <p>
   * The comparison is <b>recursive</b>: elements are compared field by field, if a field type has fields they are also compared
   * field by field (and so on).
   * <p>
   * Example:
   * <pre><code class='java'> Player derrickRose = new Player(new Name("Derrick", "Rose"), "Chicago Bulls");
   * derrickRose.nickname = new Name("Crazy", "Dunks");
   *
   * Player jalenRose = new Player(new Name("Jalen", "Rose"), "Chicago Bulls");
   * jalenRose.nickname = new Name("Crazy", "Defense");
   *
   * // assertion succeeds
   * assertThat(list(derrickRose)).usingRecursiveFieldByFieldElementComparatorIgnoringFields("name.first", "nickname.last")
   *                              .contains(jalenRose);
   *
   * // assertion fails, names are ignored but nicknames are not and nickname.last values differ
   * assertThat(list(derrickRose)).usingRecursiveFieldByFieldElementComparatorIgnoringFields("name")
   *                              .contains(jalenRose);</code></pre>
   * <p>
   * This method is actually a shortcut of {@link #usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration)}
   * with a configuration ignoring the given fields, the previous example can be written as:
   * <pre><code class='java'> RecursiveComparisonConfiguration configuration = RecursiveComparisonConfiguration.builder()
   *                                                                                  .withIgnoredFields("name.first", "nickname.last")
   *                                                                                  .build();
   *
   * assertThat(list(derrickRose)).usingRecursiveFieldByFieldElementComparator(configuration)
   *                              .contains(jalenRose);</code></pre>
   * The recursive comparison is documented here: <a href="https://assertj.github.io/doc/#assertj-core-recursive-comparison">https://assertj.github.io/doc/#assertj-core-recursive-comparison</a>
   *
   * @param fields the field names to exclude in the elements comparison.
   * @return {@code this} assertion object.
   * @see #usingRecursiveFieldByFieldElementComparator(RecursiveComparisonConfiguration)
   * @see <a href="https://assertj.github.io/doc/#assertj-core-recursive-comparison">https://assertj.github.io/doc/#assertj-core-recursive-comparison</a>
   * @since 3.20.0
   */
  @CheckReturnValue
  public SELF usingRecursiveFieldByFieldElementComparatorIgnoringFields(String... fields) {
    RecursiveComparisonConfiguration recursiveComparisonConfiguration = RecursiveComparisonConfiguration.builder()
                                                                                                        .withIgnoredFields(fields)
                                                                                                        .build();
    return usingRecursiveFieldByFieldElementComparator(recursiveComparisonConfiguration);
  }

  /**
   * In the recursive comparison, allows to ignore non-existent fields in the object under test when using
   * {@link #usingRecursiveFieldByFieldElementComparatorOnFields(String...)}.
   * <p>
   * This is useful when comparing collections of polymorphic objects where some fields might not exist in all subtypes.
   * <p>
   * Example:
   * <pre><code class='java'> class BaseClass {
   *   String common = "same";
   * }
   *
   * class SubType1 extends BaseClass {
   *   // No 'inSubType2' field
   *   String inSubType1 = "type1";
   * }
   *
   * class SubType2 extends SubType1 {
   *   String inSubType2 = "type2";
   * }
   *
   * List&lt;BaseClass&gt; list1 = List.of(new SubType1(), new SubType2());
   * List&lt;BaseClass&gt; list2 = List.of(new SubType1(), new SubType2());
   *
   * // Without ignoringNonExistentComparedFields(), this would fail with an IllegalArgumentException
   * // indicating that 'inSubType2' field doesn't exist in SubType1.
   * assertThat(list1).usingRecursiveFieldByFieldElementComparatorOnFields("common", "inSubType1", "inSubType2")
   *                  .ignoringNonExistentComparedFields()
   *                  .containsAll(list2); </code></pre>
   *
   * @return {@code this} assertion object.
   */
  @CheckReturnValue
  public SELF ignoringNonExistentComparedFields() {
    RecursiveComparisonConfiguration recursiveComparisonConfiguration = RecursiveComparisonConfiguration.builder()
                                                                                                        .withIgnoreNonExistentComparedFields(true)
                                                                                                        .build();
    return usingRecursiveFieldByFieldElementComparator(recursiveComparisonConfiguration);
  }

  /**
   * Enable hexadecimal representation of Iterable elements instead of standard representation in error messages.
   * <p>
   * It can be useful to better understand what the error was with a more meaningful error message.
   * <p>
   * Example
   * <pre><code class='java'> List&lt;Byte&gt; bytes = List.of((byte) 0x10, (byte) 0x20);</code></pre>
   * <p>
   * With standard error message:
   * <pre><code class='java'> assertThat(bytes).contains((byte) 0x30);
   *
   * Expecting:
   *  &lt;[16, 32]&gt;
   * to contain:
   *  &lt;[48]&gt;
   * but could not find:
   *  &lt;[48]&gt;</code></pre>
   * <p>
   * With Hexadecimal error message:
   * <pre><code class='java'> assertThat(bytes).inHexadecimal().contains((byte) 0x30);
   *
   * Expecting:
   *  &lt;[0x10, 0x20]&gt;
   * to contain:
   *  &lt;[0x30]&gt;
   * but could not find:
   *  &lt;[0x30]&gt;</code></pre>
   *
   * @return {@code this} assertion object.
   */
  @Override
  @CheckReturnValue
  public SELF inHexadecimal() {
    return super.inHexadecimal();
  }

  /**
   * Enable binary representation of Iterable elements instead of standard representation in error messages.
   * <p>
   * Example:
   * <pre><code class='java'> List&lt;Byte&gt; bytes = List.of((byte) 0x10, (byte) 0x20);</code></pre>
   * <p>
   * With standard error message:
   * <pre><code class='java'> assertThat(bytes).contains((byte) 0x30);
   *
   * Expecting:
   *  &lt;[16, 32]&gt;
   * to contain:
   *  &lt;[48]&gt;
   * but could not find:
   *  &lt;[48]&gt;</code></pre>
   * <p>
   * With binary error message:
   * <pre><code class='java'> assertThat(bytes).inBinary().contains((byte) 0x30);
   *
   * Expecting:
   *  &lt;[0b00010000, 0b00100000]&gt;
   * to contain:
   *  &lt;[0b00110000]&gt;
   * but could not find:
   *  &lt;[0b00110000]&gt;</code></pre>
   *
   * @return {@code this} assertion object.
   */
  @Override
  @CheckReturnValue
  public SELF inBinary() {
    return super.inBinary();
  }

  /**
   * Filters the iterable under test keeping only elements having a property or field equal to {@code expectedValue}, the
   * property/field is specified by {@code propertyOrFieldName} parameter.
   * <p>
   * The filter first tries to get the value from a property (named {@code propertyOrFieldName}), if no such property
   * exists it tries to read the value from a field. Reading private fields is supported by default, this can be
   * globally disabled by calling {@link Assertions#setAllowExtractingPrivateFields(boolean)
   * Assertions.setAllowExtractingPrivateFields(false)}.
   * <p>
   * If the field is an array or a list, you can access a specific elements using brackets notation,
   * ex: {@code friends[1]} to get the second element of the friends array/list field.
   * <p>
   * When reading <b>nested</b> property/field, if an intermediate value is null the whole nested property/field is
   * considered to be null, thus reading "address.street.name" value will return null if "street" value is null.
   * <p>
   * As an example, let's check all employees 800 years old (yes, special employees):
   * <pre><code class='java'> Employee yoda   = new Employee(1L, new Name("Yoda"), 800);
   * Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
   * Employee luke   = new Employee(3L, new Name("Luke", "Skywalker"), 26);
   * Employee noname = new Employee(4L, null, 50);
   *
   * List&lt;Employee&gt; employees = List.of(yoda, luke, obiwan, noname);
   *
   * assertThat(employees).filteredOn("age", 800)
   *                      .containsOnly(yoda, obiwan);</code></pre>
   * <p>
   * Nested properties/fields are supported:
   * <pre><code class='java'> // Name is bean class with 'first' and 'last' String properties
   *
   * // name is null for noname =&gt; it does not match the filter on "name.first"
   * assertThat(employees).filteredOn("name.first", "Luke")
   *                      .containsOnly(luke);
   *
   * assertThat(employees).filteredOn("name.last", "Vader")
   *                      .isEmpty();</code></pre>
   * <p>
   * If you want to filter on null value, use {@link #filteredOnNull(String)} as Java will resolve the call to
   * {@link #filteredOn(String, FilterOperator)} instead of this method.
   * <p>
   * An {@link IntrospectionError} is thrown if the given propertyOrFieldName can't be found in one of the iterable
   * elements.
   * <p>
   * You can chain filters:
   * <pre><code class='java'> // fellowshipOfTheRing is a list of TolkienCharacter having race and name fields
   * // 'not' filter is statically imported from Assertions.not
   *
   * assertThat(fellowshipOfTheRing).filteredOn("race.name", "Man")
   *                                .filteredOn("name", not("Boromir"))
   *                                .containsOnly(aragorn);</code></pre>
   * <p>
   * If you need more complex filter, use {@link #filteredOn(Predicate)} or {@link #filteredOn(Condition)}.
   *
   * @param propertyOrFieldName the name of the property or field to read
   * @param expectedValue       the value to compare element's property or field with
   * @return a new assertion object with the filtered iterable under test
   * @throws IllegalArgumentException if the given propertyOrFieldName is {@code null} or empty.
   * @throws IntrospectionError       if the given propertyOrFieldName can't be found in one of the iterable elements.
   */
  @CheckReturnValue
  public SELF filteredOn(String propertyOrFieldName, Object expectedValue) {
    Filters<? extends ELEMENT> filter = filter((Iterable<? extends ELEMENT>) actual);
    Iterable<? extends ELEMENT> filteredIterable = filter.with(propertyOrFieldName, expectedValue).get();
    return newAbstractIterableAssert(filteredIterable).withAssertionState(myself);
  }

  /**
   * Filters the iterable under test keeping only elements whose property or field specified by
   * {@code propertyOrFieldName} is null.
   * <p>
   * The filter first tries to get the value from a property (named {@code propertyOrFieldName}), if no such property
   * exists it tries to read the value from a field. Reading private fields is supported by default, this can be
   * globally disabled by calling {@link Assertions#setAllowExtractingPrivateFields(boolean)
   * Assertions.setAllowExtractingPrivateFields(false)}.
   * <p>
   * When reading <b>nested</b> property/field, if an intermediate value is null the whole nested property/field is
   * considered to be null, thus reading "address.street.name" value will return null if "street" value is null.
   * <p>
   * If the field is an array or a list, you can access a specific elements using brackets notation,
   * ex: {@code friends[1]} to get the second element of the friends array/list field.
   * <p>
   * As an example, let's check all employees 800 years old (yes, special employees):
   * <pre><code class='java'> Employee yoda   = new Employee(1L, new Name("Yoda"), 800);
   * Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
   * Employee luke   = new Employee(3L, new Name("Luke", "Skywalker"), 26);
   * Employee noname = new Employee(4L, null, 50);
   *
   * List&lt;Employee&gt; employees = List.of(yoda, luke, obiwan, noname);
   *
   * assertThat(employees).filteredOnNull("name")
   *                      .containsOnly(noname);</code></pre>
   * <p>
   * Nested properties/fields are supported:
   * <pre><code class='java'> // Name is bean class with 'first' and 'last' String properties
   *
   * assertThat(employees).filteredOnNull("name.last")
   *                      .containsOnly(yoda, obiwan, noname);</code></pre>
   * <p>
   * An {@link IntrospectionError} is thrown if the given propertyOrFieldName can't be found in one of the iterable
   * elements.
   * <p>
   * If you need more complex filter, use {@link #filteredOn(Predicate)} or {@link #filteredOn(Condition)}.
   *
   * @param propertyOrFieldName the name of the property or field to read
   * @return a new assertion object with the filtered iterable under test
   * @throws IntrospectionError if the given propertyOrFieldName can't be found in one of the iterable elements.
   */
  @CheckReturnValue
  public SELF filteredOnNull(String propertyOrFieldName) {
    return filteredOn(propertyOrFieldName, (Object) null);
  }

  /**
   * Filters the iterable under test keeping only elements having a property or field matching the filter expressed with
   * the {@link FilterOperator}, the property/field is specified by {@code propertyOrFieldName} parameter.
   * <p>
   * The existing filters are:
   * <ul>
   * <li> {@link Assertions#not(Object) not(Object)}</li>
   * <li> {@link Assertions#in(Object...) in(Object...)}</li>
   * <li> {@link Assertions#notIn(Object...) notIn(Object...)}</li>
   * </ul>
   * <p>
   * Whatever filter is applied, it first tries to get the value from a property (named {@code propertyOrFieldName}), if
   * no such property exists it tries to read the value from a field. Reading private fields is supported by default,
   * this can be globally disabled by calling {@link Assertions#setAllowExtractingPrivateFields(boolean)
   * Assertions.setAllowExtractingPrivateFields(false)}.
   * <p>
   * When reading <b>nested</b> property/field, if an intermediate value is null the whole nested property/field is
   * considered to be null, thus reading "address.street.name" value will return null if "street" value is null.
   * <p>
   * If the field is an array or a list, you can access a specific elements using brackets notation,
   * ex: {@code friends[1]} to get the second element of the friends array/list field.
   * <p>
   * As an example, let's check stuff on some special employees:
   * <pre><code class='java'> Employee yoda   = new Employee(1L, new Name("Yoda"), 800);
   * Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
   * Employee luke   = new Employee(3L, new Name("Luke", "Skywalker"), 26);
   *
   * List&lt;Employee&gt; employees = List.of(yoda, luke, obiwan, noname);
   *
   * // 'not' filter is statically imported from Assertions.not
   * assertThat(employees).filteredOn("age", not(800))
   *                      .containsOnly(luke);
   *
   * // 'in' filter is statically imported from Assertions.in
   * // Name is bean class with 'first' and 'last' String properties
   * assertThat(employees).filteredOn("name.first", in("Yoda", "Luke"))
   *                      .containsOnly(yoda, luke);
   *
   * // 'notIn' filter is statically imported from Assertions.notIn
   * assertThat(employees).filteredOn("name.first", notIn("Yoda", "Luke"))
   *                      .containsOnly(obiwan);</code></pre>
   * <p>
   * An {@link IntrospectionError} is thrown if the given propertyOrFieldName can't be found in one of the iterable
   * elements.
   * <p>
   * Note that combining filter operators is not supported, thus the following code is not correct:
   * <pre><code class='java'> // Combining filter operators like not(in(800)) is NOT supported
   * // -&gt; throws UnsupportedOperationException
   * assertThat(employees).filteredOn("age", not(in(800)))
   *                      .contains(luke);</code></pre>
   * <p>
   * You can chain filters:
   * <pre><code class='java'> // fellowshipOfTheRing is a list of TolkienCharacter having race and name fields
   * // 'not' filter is statically imported from Assertions.not
   *
   * assertThat(fellowshipOfTheRing).filteredOn("race.name", "Man")
   *                                .filteredOn("name", not("Boromir"))
   *                                .containsOnly(aragorn);</code></pre>
   * <p>
   * If you need more complex filter, use {@link #filteredOn(Predicate)} or {@link #filteredOn(Condition)}.
   *
   * @param propertyOrFieldName the name of the property or field to read
   * @param filterOperator      the filter operator to apply
   * @return a new assertion object with the filtered iterable under test
   * @throws IllegalArgumentException if the given propertyOrFieldName is {@code null} or empty.
   */
  @CheckReturnValue
  public SELF filteredOn(String propertyOrFieldName, FilterOperator<?> filterOperator) {
    checkNotNull(filterOperator);
    Filters<? extends ELEMENT> filter = filter((Iterable<? extends ELEMENT>) actual).with(propertyOrFieldName);
    filterOperator.applyOn(filter);
    return newAbstractIterableAssert(filter.get()).withAssertionState(myself);
  }

  /**
   * Filters the iterable under test keeping only elements matching the given {@link Condition}.
   * <p>
   * If you prefer {@link Predicate} over {@link Condition}, use {@link #filteredOn(Predicate)}.
   * <p>
   * Example: check old employees whose age &gt; 100:
   * <pre><code class='java'> Employee yoda   = new Employee(1L, new Name("Yoda"), 800);
   * Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
   * Employee luke   = new Employee(3L, new Name("Luke", "Skywalker"), 26);
   * Employee noname = new Employee(4L, null, 50);
   *
   * List&lt;Employee&gt; employees = List.of(yoda, luke, obiwan, noname);
   *
   * // old employee condition, "old employees" describes the condition in error message
   * // you just have to implement 'matches' method
   * Condition&lt;Employee&gt; oldEmployees = new Condition&lt;Employee&gt;("old employees") {
   *       {@literal @}Override
   *       public boolean matches(Employee employee) {
   *         return employee.getAge() &gt; 100;
   *       }
   *     };
   *   }
   * assertThat(employees).filteredOn(oldEmployees)
   *                      .containsOnly(yoda, obiwan);</code></pre>
   * <p>
   * You can combine {@link Condition} with condition operator like {@link Not}:
   * <pre><code class='java'> // 'not' filter is statically imported from Assertions.not
   * assertThat(employees).filteredOn(not(oldEmployees))
   *                      .contains(luke, noname);</code></pre>
   *
   * @param condition the filter condition / predicate
   * @return a new assertion object with the filtered iterable under test
   * @throws IllegalArgumentException if the given condition is {@code null}.
   */
  @CheckReturnValue
  public SELF filteredOn(Condition<? super ELEMENT> condition) {
    Filters<? extends ELEMENT> filter = filter((Iterable<? extends ELEMENT>) actual);
    Iterable<? extends ELEMENT> filteredIterable = filter.being(condition).get();
    return newAbstractIterableAssert(filteredIterable).withAssertionState(myself);
  }

  /**
   * Filters the iterable under test keeping only elements for which the result of the {@code function} is equal to {@code expectedValue}.
   * <p>
   * It allows to filter elements more safely than by using {@link #filteredOn(String, Object)} as it doesn't utilize introspection.
   * <p>
   * As an example, let's check all employees 800 years old (yes, special employees):
   * <pre><code class='java'> Employee yoda   = new Employee(1L, new Name("Yoda"), 800);
   * Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
   * Employee luke   = new Employee(3L, new Name("Luke", "Skywalker"), 26);
   * Employee noname = new Employee(4L, null, 50);
   *
   * List&lt;Employee&gt; employees = List.of(yoda, luke, obiwan, noname);
   *
   * assertThat(employees).filteredOn(Employee::getAge, 800)
   *                      .containsOnly(yoda, obiwan);
   *
   * assertThat(employees).filteredOn(e -&gt; e.getName(), null)
   *                      .containsOnly(noname);</code></pre>
   * <p>
   * If you need more complex filter, use {@link #filteredOn(Predicate)} or {@link #filteredOn(Condition)}.
   *
   * @param <T>           result type of the filter function
   * @param function      the filter function
   * @param expectedValue the expected value of the filter function
   * @return a new assertion object with the filtered iterable under test
   * @throws IllegalArgumentException if the given function is {@code null}.
   * @since 3.17.0
   */
  @CheckReturnValue
  public <T> SELF filteredOn(Function<? super ELEMENT, T> function, T expectedValue) {
    checkArgument(function != null, "The filter function should not be null");
    return filteredOn(element -> java.util.Objects.equals(function.apply(element), expectedValue));
  }

  /**
   * Filters the iterable under test keeping only elements matching the given assertions specified with a {@link Consumer}.
   * <p>
   * Example: check young hobbits whose age &lt; 34:
   *
   * <pre><code class='java'> TolkienCharacter pippin = new TolkienCharacter("Pippin", 28, HOBBIT);
   * TolkienCharacter frodo = new TolkienCharacter("Frodo", 33, HOBBIT);
   * TolkienCharacter merry = new TolkienCharacter("Merry", 36, HOBBIT);
   * TolkienCharacter sam = new TolkienCharacter("Sam", 38, HOBBIT);
   *
   * List&lt;TolkienCharacter&gt; hobbits = list(frodo, sam, merry, pippin);
   *
   * assertThat(hobbits).filteredOnAssertions(hobbit -&gt; assertThat(hobbit.age).isLessThan(34))
   *                    .containsOnly(frodo, pippin);</code></pre>
   *
   * @param elementAssertions containing AssertJ assertions to filter on
   * @return a new assertion object with the filtered iterable under test
   * @throws IllegalArgumentException if the given {@link Consumer} is {@code null}.
   * @since 3.11.0
   */
  public SELF filteredOnAssertions(Consumer<? super ELEMENT> elementAssertions) {
    checkArgument(elementAssertions != null, "The element assertions should not be null");
    List<? extends ELEMENT> filteredIterable = stream(actual.spliterator(), false).filter(byPassingAssertions(elementAssertions))
                                                                                  .toList();
    return newAbstractIterableAssert(filteredIterable).withAssertionState(myself);
  }

  /**
   * Filters the iterable under test keeping only elements matching the given assertions specified with a {@link ThrowingConsumer}.
   * <p>
   * This is the same assertion as {@link #filteredOnAssertions(Consumer)} but the given consumer can throw checked exceptions.<br>
   * More precisely, {@link RuntimeException} and {@link AssertionError} are rethrown as they are and {@link Throwable} wrapped in a {@link RuntimeException}.
   * <p>
   * Example: check young hobbits whose age &lt; 34:
   *
   * <pre><code class='java'> TolkienCharacter pippin = new TolkienCharacter("Pippin", 28, HOBBIT);
   * TolkienCharacter frodo = new TolkienCharacter("Frodo", 33, HOBBIT);
   * TolkienCharacter merry = new TolkienCharacter("Merry", 36, HOBBIT);
   * TolkienCharacter sam = new TolkienCharacter("Sam", 38, HOBBIT);
   *
   * List&lt;TolkienCharacter&gt; hobbits = list(frodo, sam, merry, pippin);
   *
   * // the code would compile even if getAge() threw a checked exception
   * assertThat(hobbits).filteredOnAssertions(hobbit -&gt; assertThat(hobbit.getAge()).isLessThan(34))
   *                    .containsOnly(frodo, pippin);</code></pre>
   *
   * @param elementAssertions containing AssertJ assertions to filter on
   * @return a new assertion object with the filtered iterable under test
   * @throws IllegalArgumentException if the given {@link ThrowingConsumer} is {@code null}.
   * @since 3.21.0
   */
  public SELF filteredOnAssertions(ThrowingConsumer<? super ELEMENT> elementAssertions) {
    return filteredOnAssertions((Consumer<? super ELEMENT>) elementAssertions);
  }

  // navigable assertions

  /**
   * Navigate and allow to perform assertions on the first element of the {@link Iterable} under test.
   * <p>
   * By default, available assertions after {@code first()} are {@code Object} assertions, it is possible though to
   * get more specific assertions with {@link #first(InstanceOfAssertFactory)}.
   * <p>
   * Example:
   * <pre><code class='java'> // default iterable assert =&gt; element assert is ObjectAssert
   * Iterable&lt;TolkienCharacter&gt; hobbits = List.of(frodo, sam, pippin);
   *
   * // assertion succeeds, only Object assertions are available after first()
   * assertThat(hobbits).first()
   *                    .isEqualTo(frodo);
   *
   * // assertion fails
   * assertThat(hobbits).first()
   *                    .isEqualTo(pippin);</code></pre>
   *
   * @return the assertion on the first element
   * @throws AssertionError if the actual {@link Iterable} is empty.
   * @see #first(InstanceOfAssertFactory)
   * @since 2.5.0 / 3.5.0
   */
  @CheckReturnValue
  public ELEMENT_ASSERT first() {
    return executeAssertionNavigation(this::internalFirst, () -> nullElementNavigationAssert("check first element"));
  }

  /**
   * Navigate and allow to perform assertions on the first element of the {@link Iterable} under test.
   * <p>
   * The {@code assertFactory} parameter allows to specify an {@link InstanceOfAssertFactory}, which is used to get the
   * assertions narrowed to the factory type.
   * <p>
   * Example: use of {@code String} assertions after {@code first(as(InstanceOfAssertFactories.STRING)}
   * <pre><code class='java'> Iterable&lt;String&gt; hobbits = List.of("Frodo", "Sam", "Pippin");
   *
   * // assertion succeeds
   * assertThat(hobbits).first(as(InstanceOfAssertFactories.STRING))
   *                    .startsWith("Fro")
   *                    .endsWith("do");
   * // assertion fails
   * assertThat(hobbits).first(as(InstanceOfAssertFactories.STRING))
   *                    .startsWith("Pip");
   * // assertion fails because of wrong factory type
   * assertThat(hobbits).first(as(InstanceOfAssertFactories.INTEGER))
   *                    .isZero();</code></pre>
   *
   * @param <ASSERT>      the type of the resulting {@code Assert}
   * @param assertFactory the factory which verifies the type and creates the new {@code Assert}
   * @return a new narrowed {@link Assert} instance for assertions chaining on the first element
   * @throws AssertionError       if the actual {@link Iterable} is empty.
   * @throws NullPointerException if the given factory is {@code null}
   * @since 3.14.0
   */
  @CheckReturnValue
  public <ASSERT extends AbstractAssert<?, ?>> ASSERT first(InstanceOfAssertFactory<?, ASSERT> assertFactory) {
    return executeAssertionNavigation(() -> internalFirst().asInstanceOf(assertFactory),
                                      () -> nullValueAssert(assertFactory));
  }

  private ELEMENT_ASSERT internalFirst() {
    isNotEmpty();
    return toAssert(actual.iterator().next(), navigationDescription("check first element"));
  }

  /**
   * Navigate and allow to perform assertions on the last element of the {@link Iterable} under test.
   * <p>
   * By default, available assertions after {@code last()} are {@code Object} assertions, it is possible though to
   * get more specific assertions with {@link #last(InstanceOfAssertFactory)}.
   * <p>
   * Example: default {@code Object} assertions
   * <pre><code class='java'> Iterable&lt;TolkienCharacter&gt; hobbits = List.of(frodo, sam, pippin);
   *
   * // assertion succeeds, only Object assertions are available after last()
   * assertThat(hobbits).last()
   *                    .isEqualTo(pippin);
   *
   * // assertion fails
   * assertThat(hobbits).last()
   *                    .isEqualTo(frodo);</code></pre>
   *
   * @return the assertion on the last element
   * @throws AssertionError if the actual {@link Iterable} is empty.
   * @see #last(InstanceOfAssertFactory)
   * @since 2.5.0 / 3.5.0
   */
  @CheckReturnValue
  public ELEMENT_ASSERT last() {
    return executeAssertionNavigation(this::internalLast, () -> nullElementNavigationAssert("check last element"));
  }

  /**
   * Navigate and allow to perform assertions on the last element of the {@link Iterable} under test.
   * <p>
   * The {@code assertFactory} parameter allows to specify an {@link InstanceOfAssertFactory}, which is used to get the
   * assertions narrowed to the factory type.
   * <p>
   * Example: use of {@code String} assertions after {@code last(as(InstanceOfAssertFactories.STRING)}
   * <pre><code class='java'> Iterable&lt;String&gt; hobbits = List.of("Frodo", "Sam", "Pippin");
   *
   * // assertion succeeds
   * assertThat(hobbits).last(as(InstanceOfAssertFactories.STRING))
   *                    .startsWith("Pip")
   *                    .endsWith("pin");
   * // assertion fails
   * assertThat(hobbits).last(as(InstanceOfAssertFactories.STRING))
   *                    .startsWith("Fro");
   * // assertion fails because of wrong factory type
   * assertThat(hobbits).last(as(InstanceOfAssertFactories.INTEGER))
   *                    .isZero();</code></pre>
   *
   * @param <ASSERT>      the type of the resulting {@code Assert}
   * @param assertFactory the factory which verifies the type and creates the new {@code Assert}
   * @return a new narrowed {@link Assert} instance for assertions chaining on the last element
   * @throws AssertionError       if the actual {@link Iterable} is empty.
   * @throws NullPointerException if the given factory is {@code null}
   * @since 3.14.0
   */
  @CheckReturnValue
  public <ASSERT extends AbstractAssert<?, ?>> ASSERT last(InstanceOfAssertFactory<?, ASSERT> assertFactory) {
    return executeAssertionNavigation(() -> internalLast().asInstanceOf(assertFactory),
                                      () -> nullValueAssert(assertFactory));
  }

  private ELEMENT_ASSERT internalLast() {
    isNotEmpty();
    return toAssert(lastElement(), navigationDescription("check last element"));
  }

  @SuppressWarnings("unchecked")
  private ELEMENT lastElement() {
    if (actual instanceof @SuppressWarnings("rawtypes") List list) {
      return (ELEMENT) list.get(list.size() - 1);
    }
    Iterator<? extends ELEMENT> actualIterator = actual.iterator();
    ELEMENT last = actualIterator.next();
    while (actualIterator.hasNext()) {
      last = actualIterator.next();
    }
    return last;
  }

  /**
   * Navigate and allow to perform assertions on the chosen element of the {@link Iterable} under test.
   * <p>
   * By default, available assertions after {@code element(index)} are {@code Object} assertions, it is possible though to
   * get more specific assertions with {@link #element(int, InstanceOfAssertFactory)}.
   * <p>
   * Example: default {@code Object} assertions
   * <pre><code class='java'> // default iterable assert =&gt; element assert is ObjectAssert
   * Iterable&lt;TolkienCharacter&gt; hobbits = List.of(frodo, sam, pippin);
   *
   * // assertion succeeds, only Object assertions are available after element(index)
   * assertThat(hobbits).element(1)
   *                    .isEqualTo(sam);
   *
   * // assertion fails
   * assertThat(hobbits).element(1)
   *                    .isEqualTo(pippin);</code></pre>
   *
   * @param index the element's index
   * @return the assertion on the given element
   * @throws AssertionError if the given index is out of bound.
   * @see #element(int, InstanceOfAssertFactory)
   * @since 2.5.0 / 3.5.0
   */
  @CheckReturnValue
  public ELEMENT_ASSERT element(int index) {
    return executeAssertionNavigation(() -> internalElement(index),
                                      () -> nullElementNavigationAssert("element at index " + index));
  }

  /**
   * Allow to perform assertions on the elements corresponding to the given indices
   * (the iterable {@link Iterable} under test is changed to an iterable with the selected elements).
   * <p>
   * Example:
   * <pre><code class='java'> Iterable&lt;TolkienCharacter&gt; hobbits = List.of(frodo, sam, pippin);
   *
   * // assertion succeeds
   * assertThat(hobbits).elements(1, 2)
   *                    .hasSize(2)
   *                    .containsExactly(sam, pippin);
   *
   * // assertion fails
   * assertThat(hobbits).element(1, 2)
   *                    .containsExactly(frodo, pippin);</code></pre>
   *
   * @param indices the elements indices
   * @return the assertion on the given elements
   * @throws IllegalArgumentException if indices array is null or empty
   * @throws AssertionError           if one of the given indices is out of bound or if the actual is empty
   * @since 3.20
   */
  @CheckReturnValue
  @SuppressWarnings("unchecked")
  public SELF elements(int... indices) {
    return executeAssertionNavigation(() -> {
      isNotEmpty();
      assertIndicesIsNotNull(indices);
      assertIndicesIsNotEmpty(indices);

      List<ELEMENT> indexedActual = newArrayList(actual);

      List<ELEMENT> filteredIterable = Arrays.stream(indices)
                                             .peek(index -> checkIndexValidity(index, indexedActual))
                                             .mapToObj(indexedActual::get)
                                             .collect(toList());
      return newAbstractIterableAssert(filteredIterable).withAssertionState(myself);
    }, () -> newAbstractIterableAssert(List.of()));
  }

  private static void assertIndicesIsNotNull(int[] indices) {
    if (indices == null) throw new IllegalArgumentException("indices must not be null");
  }

  private static void assertIndicesIsNotEmpty(int[] indices) {
    if (indices.length == 0) throw new IllegalArgumentException("indices must not be empty");
  }

  private void checkIndexValidity(int index, List<ELEMENT> indexedActual) {
    assertThat(indexedActual).describedAs("check actual size is enough to get element[" + index + "]")
                             .hasSizeGreaterThan(index);
  }

  /**
   * Navigate and allow to perform assertions on the chosen element of the {@link Iterable} under test.
   * <p>
   * The {@code assertFactory} parameter allows to specify an {@link InstanceOfAssertFactory}, which is used to get the
   * assertions narrowed to the factory type.
   * <p>
   * Example: use of {@code String} assertions after {@code element(index, as(InstanceOfAssertFactories.STRING)}
   * <pre><code class='java'> Iterable&lt;String&gt; hobbits = List.of("Frodo", "Sam", "Pippin");
   *
   * // assertion succeeds
   * assertThat(hobbits).element(1, as(InstanceOfAssertFactories.STRING))
   *                    .startsWith("Sa")
   *                    .endsWith("am");
   * // assertion fails
   * assertThat(hobbits).element(1, as(InstanceOfAssertFactories.STRING))
   *                    .startsWith("Fro");
   * // assertion fails because of wrong factory type
   * assertThat(hobbits).element(1, as(InstanceOfAssertFactories.INTEGER))
   *                    .isZero();</code></pre>
   *
   * @param <ASSERT>      the type of the resulting {@code Assert}
   * @param index         the element's index
   * @param assertFactory the factory which verifies the type and creates the new {@code Assert}
   * @return a new narrowed {@link Assert} instance for assertions chaining on the element at the given index
   * @throws AssertionError       if the given index is out of bound.
   * @throws NullPointerException if the given factory is {@code null}
   * @since 3.14.0
   */
  @CheckReturnValue
  public <ASSERT extends AbstractAssert<?, ?>> ASSERT element(int index, InstanceOfAssertFactory<?, ASSERT> assertFactory) {
    return executeAssertionNavigation(() -> internalElement(index).asInstanceOf(assertFactory),
                                      () -> nullValueAssert(assertFactory));
  }

  @SuppressWarnings("unchecked")
  private ELEMENT_ASSERT internalElement(int index) {
    isNotEmpty();
    assertThat(index).describedAs(navigationDescription("check index validity"))
                     .isBetween(0, IterableUtil.sizeOf(actual) - 1);
    ELEMENT elementAtIndex;
    if (actual instanceof @SuppressWarnings("rawtypes") List list) {
      elementAtIndex = (ELEMENT) list.get(index);
    } else {
      Iterator<? extends ELEMENT> actualIterator = actual.iterator();
      for (int i = 0; i < index; i++) {
        actualIterator.next();
      }
      elementAtIndex = actualIterator.next();
    }

    return toAssert(elementAtIndex, navigationDescription("element at index " + index));
  }

  /**
   * Verifies that the {@link Iterable} under test contains a single element and allows to perform assertions on that element.
   * <p>
   * This is a shorthand for <code>hasSize(1).first()</code>.
   * <p>
   * By default, available assertions after {@code singleElement()} are {@code Object} assertions, it is possible though to
   * get more specific assertions with {@link #singleElement(InstanceOfAssertFactory)}.
   * <p>
   * Example:
   * <pre><code class='java'> List&lt;String&gt; babySimpsons = list("Maggie");
   *
   * // assertion succeeds, only Object assertions are available after singleElement()
   * assertThat(babySimpsons).singleElement()
   *                         .isEqualTo("Maggie");
   *
   * // assertion fails
   * assertThat(babySimpsons).singleElement()
   *                         .isEqualTo("Homer");
   *
   * // assertion fails because list contains no elements
   * assertThat(emptyList()).singleElement();
   *
   *
   * // assertion fails because list contains more than one element
   * List&lt;String&gt; simpsons = list("Homer", "Marge", "Lisa", "Bart", "Maggie");
   * assertThat(simpsons).singleElement();</code></pre>
   *
   * @return the assertion on the first element
   * @throws AssertionError if the actual {@link Iterable} does not contain exactly one element.
   * @see #singleElement(InstanceOfAssertFactory)
   * @since 3.17.0
   */
  @CheckReturnValue
  public ELEMENT_ASSERT singleElement() {
    return executeAssertionNavigation(this::internalSingleElement,
                                      () -> nullElementNavigationAssert("check single element"));
  }

  /**
   * Verifies that the {@link Iterable} under test contains a single element and allows to perform assertions on that element,
   * the assertions are strongly typed according to the given {@link AssertFactory} parameter.
   * <p>
   * This is a shorthand for <code>hasSize(1).first(assertFactory)</code>.
   * <p>
   * Example: use of {@code String} assertions after {@code singleElement(as(STRING))}
   * <pre><code class='java'> import static org.assertj.core.api.InstanceOfAssertFactories.STRING;
   * import static org.assertj.core.api.InstanceOfAssertFactories.INTEGER;
   * import static org.assertj.core.api.Assertions.as; // syntactic sugar
   *
   * List&lt;String&gt; babySimpsons = list("Maggie");
   *
   * // assertion succeeds
   * assertThat(babySimpsons).singleElement(as(STRING))
   *                         .startsWith("Mag");
   *
   * // assertion fails
   * assertThat(babySimpsons).singleElement(as(STRING))
   *                         .startsWith("Lis");
   *
   * // assertion fails because of wrong factory type
   * assertThat(babySimpsons).singleElement(as(INTEGER))
   *                         .isZero();
   *
   * // assertion fails because list contains no elements
   * assertThat(emptyList()).singleElement(as(STRING));
   *
   * // assertion fails because list contains more than one element
   * List&lt;String&gt; simpsons = list("Homer", "Marge", "Lisa", "Bart", "Maggie");
   * assertThat(simpsons).singleElement(as(STRING));</code></pre>
   *
   * @param <ASSERT>      the type of the resulting {@code Assert}
   * @param assertFactory the factory which verifies the type and creates the new {@code Assert}
   * @return a new narrowed {@link Assert} instance for assertions chaining on the single element
   * @throws AssertionError       if the actual {@link Iterable} does not contain exactly one element.
   * @throws NullPointerException if the given factory is {@code null}.
   * @since 3.17.0
   */
  @CheckReturnValue
  public <ASSERT extends AbstractAssert<?, ?>> ASSERT singleElement(InstanceOfAssertFactory<?, ASSERT> assertFactory) {
    return executeAssertionNavigation(() -> internalSingleElement().asInstanceOf(assertFactory),
                                      () -> nullValueAssert(assertFactory));
  }

  private ELEMENT_ASSERT internalSingleElement() {
    assertHasSize(1);
    return toAssert(actual.iterator().next(), navigationDescription("check single element"));
  }

  private ELEMENT_ASSERT nullElementNavigationAssert(String description) {
    return toAssert(null, navigationDescription(description));
  }

  /**
   * This method is used in navigating assertions like {@link #first()}, {@link #last()} and {@link #element(int)} to build the
   * assertion for the given element navigated to.
   * <p>
   * Typical implementation is returning an {@link ObjectAssert} but it is possible to return a more specialized assertions
   * should you know what type of elements the iterables contain.
   *
   * @param value       the element value
   * @param description describes the element, ex: "check first element" for {@link #first()}, used in assertion description.
   * @return the assertion for the given element
   */
  @SuppressWarnings("unchecked")
  protected ELEMENT_ASSERT toAssert(ELEMENT value, String description) {
    return toAssert(value).withAssertionState(myself).as(description);
  }

  /**
   * Creates an assertion for the given element.
   *
   * @param value the element value
   * @return the element assertion
   */
  protected abstract ELEMENT_ASSERT toAssert(ELEMENT value);

  /**
   * Builds the description used for a navigation assertion.
   *
   * @param propertyName the navigated property name
   * @return the navigation description
   */
  protected String navigationDescription(String propertyName) {
    String text = descriptionText();
    if (Strings.isNullOrEmpty(text)) {
      text = removeAssert(this.getClass().getSimpleName());
    }
    return text + " " + propertyName;
  }

  private static String removeAssert(String text) {
    return text.endsWith(ASSERT) ? text.substring(0, text.length() - ASSERT.length()) : text;
  }

  /**
   * Filters the iterable under test keeping only elements matching the given {@link Predicate}.
   * <p>
   * Example: check old employees whose age &gt; 100:
   *
   * <pre><code class='java'> Employee yoda   = new Employee(1L, new Name("Yoda"), 800);
   * Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
   * Employee luke   = new Employee(3L, new Name("Luke", "Skywalker"), 26);
   *
   * List&lt;Employee&gt; employees = List.of(yoda, luke, obiwan);
   *
   * assertThat(employees).filteredOn(employee -&gt; employee.getAge() &gt; 100)
   *                      .containsOnly(yoda, obiwan);</code></pre>
   *
   * @param predicate the filter predicate
   * @return a new assertion object with the filtered iterable under test
   * @throws IllegalArgumentException if the given predicate is {@code null}.
   */
  public SELF filteredOn(Predicate<? super ELEMENT> predicate) {
    checkArgument(predicate != null, "The filter predicate should not be null");
    List<? extends ELEMENT> filteredIterable = stream(actual.spliterator(), false).filter(predicate).toList();
    return newAbstractIterableAssert(filteredIterable).withAssertionState(myself);
  }

  @Override
  public SELF allMatch(Predicate<? super ELEMENT> predicate) {
    return executeAssertion(() -> IterableElementsAssertions.assertAllMatch(info, actual, predicate, PredicateDescription.GIVEN));
  }

  @Override
  public SELF allMatch(Predicate<? super ELEMENT> predicate, String predicateDescription) {
    return executeAssertion(() -> IterableElementsAssertions.assertAllMatch(info, actual, predicate,
                                                                            new PredicateDescription(predicateDescription)));
  }

  @Override
  public SELF allSatisfy(Consumer<? super ELEMENT> requirements) {
    return executeAssertion(() -> IterableElementsAssertions.assertAllSatisfy(info, actual, requirements));
  }

  @Override
  public SELF allSatisfy(ThrowingConsumer<? super ELEMENT> requirements) {
    return allSatisfy((Consumer<? super ELEMENT>) requirements);
  }

  @Override
  public SELF anyMatch(Predicate<? super ELEMENT> predicate) {
    return executeAssertion(() -> IterableElementsAssertions.assertAnyMatch(info, actual, predicate, PredicateDescription.GIVEN));
  }

  @Override
  public SELF anyMatch(Predicate<? super ELEMENT> predicate, String predicateDescription) {
    return executeAssertion(() -> IterableElementsAssertions.assertAnyMatch(info, actual, predicate,
                                                                            new PredicateDescription(predicateDescription)));
  }

  /**
   * Verifies that the zipped pairs of actual and other elements, i.e: (actual 1st element, other 1st element), (actual 2nd element, other 2nd element), ...
   * all satisfy the given {@code zipRequirements}.
   * <p>
   * This assertion assumes that actual and other have the same size but, they can contain different type of elements
   * making it handy to compare objects converted to another type, for example Domain and View/DTO objects.
   * <p>
   * Example:
   * <pre><code class='java'> List&lt;Address&gt; addressModels = findGoodRestaurants();
   * List&lt;AddressView&gt; addressViews = convertToView(addressModels);
   *
   * // compare addressViews and addressModels respective paired elements.
   * assertThat(addressViews).zipSatisfy(addressModels, (AddressView view, Address model) -&gt; {
   *    assertThat(view.getZipcode() + ' ' + view.getCity()).isEqualTo(model.getCityLine());
   *    assertThat(view.getStreet()).isEqualTo(model.getStreet().toUpperCase());
   * });</code></pre>
   *
   * @param <OTHER_ELEMENT> the type of the other iterable elements.
   * @param other           the iterable to zip actual with.
   * @param zipRequirements the given requirements that each pair must satisfy.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given zipRequirements {@link BiConsumer} is {@code null}.
   * @throws NullPointerException if the other iterable to zip actual with is {@code null}.
   * @throws AssertionError       if the {@code Iterable} under test is {@code null}.
   * @throws AssertionError       if actual and other don't have the same size.
   * @throws AssertionError       if one or more pairs don't satisfy the given requirements.
   * @since 3.9.0
   */
  public <OTHER_ELEMENT> SELF zipSatisfy(Iterable<OTHER_ELEMENT> other,
                                         BiConsumer<? super ELEMENT, OTHER_ELEMENT> zipRequirements) {
    return executeAssertion(() -> IterableElementsAssertions.assertZipSatisfy(info, actual, other, zipRequirements));
  }

  @Override
  public SELF anySatisfy(Consumer<? super ELEMENT> requirements) {
    return executeAssertion(() -> IterableElementsAssertions.assertAnySatisfy(info, actual, requirements));
  }

  @Override
  public SELF anySatisfy(ThrowingConsumer<? super ELEMENT> requirements) {
    return anySatisfy((Consumer<? super ELEMENT>) requirements);
  }

  @Override
  public SELF noneSatisfy(Consumer<? super ELEMENT> restrictions) {
    return executeAssertion(() -> IterableElementsAssertions.assertNoneSatisfy(info, actual, restrictions));
  }

  @Override
  public SELF noneSatisfy(ThrowingConsumer<? super ELEMENT> restrictions) {
    return noneSatisfy((Consumer<? super ELEMENT>) restrictions);
  }

  @Override
  @SafeVarargs
  public final SELF satisfiesExactly(Consumer<? super ELEMENT>... requirements) {
    return executeAssertion(() -> assertSatisfiesExactly(requirements));
  }

  @Override
  @SafeVarargs
  public final SELF satisfiesExactly(ThrowingConsumer<? super ELEMENT>... requirements) {
    return executeAssertion(() -> assertSatisfiesExactly(requirements));
  }

  /**
   * Verifies that elements satisfy the given requirements in order.
   *
   * @param requirements the requirements to satisfy
   */
  protected void assertSatisfiesExactly(Consumer<? super ELEMENT>[] requirements) {
    IterableElementsAssertions.assertSatisfiesExactly(info, actual, requirements);
  }

  @Override
  @SafeVarargs
  public final SELF satisfiesExactlyInAnyOrder(Consumer<? super ELEMENT>... requirements) {
    return executeAssertion(() -> assertSatisfiesExactlyInAnyOrder(requirements));
  }

  @Override
  @SafeVarargs
  public final SELF satisfiesExactlyInAnyOrder(ThrowingConsumer<? super ELEMENT>... requirements) {
    return executeAssertion(() -> assertSatisfiesExactlyInAnyOrder(requirements));
  }

  /**
   * Verifies that elements satisfy the given requirements in any order.
   *
   * @param requirements the requirements to satisfy
   */
  protected void assertSatisfiesExactlyInAnyOrder(Consumer<? super ELEMENT>[] requirements) {
    IterableElementsAssertions.assertSatisfiesExactlyInAnyOrder(info, actual, requirements);
  }

  @Override
  public SELF satisfiesOnlyOnce(Consumer<? super ELEMENT> requirements) {
    return executeAssertion(() -> assertSatisfiesOnlyOnce(requirements));
  }

  @Override
  public SELF satisfiesOnlyOnce(ThrowingConsumer<? super ELEMENT> requirements) {
    return executeAssertion(() -> assertSatisfiesOnlyOnce(requirements));
  }

  /**
   * Verifies that exactly one element satisfies the given requirement.
   *
   * @param requirements the requirement to satisfy once
   */
  protected void assertSatisfiesOnlyOnce(Consumer<? super ELEMENT> requirements) {
    IterableElementsAssertions.assertSatisfiesOnlyOnce(info, actual, requirements);
  }

  // override methods to avoid compilation error when chaining an AbstractAssert method with a AbstractIterableAssert
  // one on raw types.

  @Override
  @CheckReturnValue
  public SELF as(String description, Object... args) {
    return super.as(description, args);
  }

  @Override
  @CheckReturnValue
  public SELF as(Description description) {
    return super.as(description);
  }

  @Override
  @CheckReturnValue
  public SELF describedAs(Description description) {
    return super.describedAs(description);
  }

  @Override
  @CheckReturnValue
  public SELF describedAs(String description, Object... args) {
    return super.describedAs(description, args);
  }

  @Override
  public SELF doesNotHave(Condition<? super ACTUAL> condition) {
    return super.doesNotHave(condition);
  }

  @Override
  public SELF doesNotHaveSameClassAs(Object other) {
    return super.doesNotHaveSameClassAs(other);
  }

  @Override
  public SELF has(Condition<? super ACTUAL> condition) {
    return super.has(condition);
  }

  @Override
  public SELF hasSameClassAs(Object other) {
    return super.hasSameClassAs(other);
  }

  @Override
  public SELF hasToString(String expectedToString) {
    return super.hasToString(expectedToString);
  }

  @Override
  public SELF is(Condition<? super ACTUAL> condition) {
    return super.is(condition);
  }

  @Override
  public SELF isEqualTo(Object expected) {
    return super.isEqualTo(expected);
  }

  @Override
  public SELF isExactlyInstanceOf(Class<?> type) {
    return super.isExactlyInstanceOf(type);
  }

  @Override
  public SELF isIn(Iterable<?> values) {
    return super.isIn(values);
  }

  @Override
  public SELF isIn(Object... values) {
    return super.isIn(values);
  }

  @Override
  public SELF isInstanceOf(Class<?> type) {
    return super.isInstanceOf(type);
  }

  @Override
  public SELF isInstanceOfAny(Class<?>... types) {
    return super.isInstanceOfAny(types);
  }

  @Override
  public SELF isNot(Condition<? super ACTUAL> condition) {
    return super.isNot(condition);
  }

  @Override
  public SELF isNotEqualTo(Object other) {
    return super.isNotEqualTo(other);
  }

  @Override
  public SELF isNotExactlyInstanceOf(Class<?> type) {
    return super.isNotExactlyInstanceOf(type);
  }

  @Override
  public SELF isNotIn(Iterable<?> values) {
    return super.isNotIn(values);
  }

  @Override
  public SELF isNotIn(Object... values) {
    return super.isNotIn(values);
  }

  @Override
  public SELF isNotInstanceOf(Class<?> type) {
    return super.isNotInstanceOf(type);
  }

  @Override
  public SELF isNotInstanceOfAny(Class<?>... types) {
    return super.isNotInstanceOfAny(types);
  }

  @Override
  public SELF isNotOfAnyClassIn(Class<?>... types) {
    return super.isNotOfAnyClassIn(types);
  }

  @Override
  public SELF isNotNull() {
    return super.isNotNull();
  }

  @Override
  public SELF isNotSameAs(Object other) {
    return super.isNotSameAs(other);
  }

  @Override
  public SELF isOfAnyClassIn(Class<?>... types) {
    return super.isOfAnyClassIn(types);
  }

  @Override
  public SELF isSameAs(Object expected) {
    return super.isSameAs(expected);
  }

  @Override
  public SELF noneMatch(Predicate<? super ELEMENT> predicate) {
    return executeAssertion(() -> IterableElementsAssertions.assertNoneMatch(info, actual, predicate,
                                                                             PredicateDescription.GIVEN));
  }

  @Override
  public SELF noneMatch(Predicate<? super ELEMENT> predicate, String predicateDescription) {
    return executeAssertion(() -> IterableElementsAssertions.assertNoneMatch(info, actual, predicate,
                                                                             new PredicateDescription(predicateDescription)));
  }

  @Override
  @CheckReturnValue
  public SELF overridingErrorMessage(String newErrorMessage, Object... args) {
    return super.overridingErrorMessage(newErrorMessage, args);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    return super.usingDefaultComparator();
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super ACTUAL> customComparator) {
    return usingComparator(customComparator, null);
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super ACTUAL> customComparator, String customComparatorDescription) {
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF withFailMessage(String newErrorMessage, Object... args) {
    return super.withFailMessage(newErrorMessage, args);
  }

  @Override
  @CheckReturnValue
  public SELF withThreadDumpOnError() {
    return super.withThreadDumpOnError();
  }

  /**
   * Returns an {@code Assert} object that allows performing assertions on the size of the {@link Iterable} under test.
   * <p>
   * Once this method is called, the object under test is no longer the {@link Iterable} but its size,
   * to perform assertions on the {@link Iterable}, call {@link AbstractIterableSizeAssert#returnToIterable()}.
   * <p>
   * Example:
   * <pre><code class='java'> Iterable&lt;Ring&gt; elvesRings = List.of(vilya, nenya, narya);
   *
   * // assertion will pass:
   * assertThat(elvesRings).size().isGreaterThan(1)
   *                              .isLessThanOrEqualTo(3)
   *                       .returnToIterable().contains(narya)
   *                                        .doesNotContain(oneRing);
   *
   * // assertion will fail:
   * assertThat(elvesRings).size().isGreaterThan(3);</code></pre>
   *
   * @return AbstractIterableSizeAssert built with the {@code Iterable}'s size.
   * @throws AssertionError if actual is {@code null}.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" }) // FIXME gh-4210
  @CheckReturnValue
  public AbstractIterableSizeAssert<SELF, ACTUAL, ELEMENT, ELEMENT_ASSERT> size() {
    return executeAssertionNavigation(() -> {
      isNotNull();
      IterableSizeAssert result = new IterableSizeAssert(this);
      result.withAssertionState(myself);
      return result;
    }, () -> nullIterableSizeAssert(this));
  }

  // lazy init TypeComparators

  /**
   * Returns the comparators registered by element type.
   *
   * @return the registered comparators
   */
  protected TypeComparators getComparatorsByType() {
    if (comparatorsByType == null) comparatorsByType = defaultTypeComparators();
    return comparatorsByType;
  }

  // lazy init TypeComparators

  /**
   * Returns the comparators registered by element property or field type.
   *
   * @return the registered comparators
   */
  protected TypeComparators getComparatorsForElementPropertyOrFieldTypes() {
    if (comparatorsForElementPropertyOrFieldTypes == null)
      comparatorsForElementPropertyOrFieldTypes = defaultTypeComparators();
    return comparatorsForElementPropertyOrFieldTypes;
  }

  /**
   * This method is needed to build a new concrete instance of AbstractIterableAssert after a filtering operation is executed.
   * <p>
   * If you create your own subclass of AbstractIterableAssert, simply returns an instance of it in this method.
   *
   * @param iterable the iterable used to build the concrete instance of AbstractIterableAssert
   * @return concrete instance of AbstractIterableAssert
   */
  protected abstract SELF newAbstractIterableAssert(Iterable<? extends ELEMENT> iterable);

  @SuppressWarnings({ "rawtypes" })
  @Override
  SELF withAssertionState(AbstractAssert assertInstance) {
    if (assertInstance instanceof AbstractIterableAssert iterableAssert) {
      return (SELF) super.withAssertionState(assertInstance).withElementComparisonStrategy(iterableAssert.elementComparisonStrategy)
                                                            .withTypeComparators(iterableAssert.comparatorsByType)
                                                            .withComparatorsForElementPropertyOrFieldNames(iterableAssert.comparatorsForElementPropertyOrFieldNames)
                                                            .withComparatorsForElementPropertyOrFieldTypes(iterableAssert.comparatorsForElementPropertyOrFieldTypes);
    }
    // we can go from ObjectArrayAssert -> IterableAssert when using extracting on an object array
    if (assertInstance instanceof AbstractObjectArrayAssert objectArrayAssert) {
      return (SELF) super.withAssertionState(assertInstance).withElementComparisonStrategy(objectArrayAssert.elementComparisonStrategy)
                                                            .withTypeComparators(objectArrayAssert.comparatorsByType)
                                                            .withComparatorsForElementPropertyOrFieldNames(objectArrayAssert.comparatorsForElementPropertyOrFieldNames)
                                                            .withComparatorsForElementPropertyOrFieldTypes(objectArrayAssert.comparatorsForElementPropertyOrFieldTypes);
    }
    return super.withAssertionState(assertInstance);
  }

  SELF withElementComparisonStrategy(ComparisonStrategy elementComparisonStrategy) {
    this.elementComparisonStrategy = elementComparisonStrategy;
    return myself;
  }

  SELF withTypeComparators(TypeComparators comparatorsByType) {
    this.comparatorsByType = comparatorsByType;
    return myself;
  }

  SELF withComparatorsForElementPropertyOrFieldNames(Map<String, Comparator<?>> comparatorsForElementPropertyOrFieldNames) {
    this.comparatorsForElementPropertyOrFieldNames = comparatorsForElementPropertyOrFieldNames;
    return myself;
  }

  SELF withComparatorsForElementPropertyOrFieldTypes(TypeComparators comparatorsForElementPropertyOrFieldTypes) {
    this.comparatorsForElementPropertyOrFieldTypes = comparatorsForElementPropertyOrFieldTypes;
    return myself;
  }

  // internal assertions

  private void assertNullOrEmpty() {
    if (!IterableUtil.isNullOrEmpty(actual)) throw assertionError(shouldBeNullOrEmpty(actual));
  }

  private void assertHasSize(int expectedSize) {
    isNotNull();
    checkSizes(actual, sizeOf(actual), expectedSize, info);
  }

  private void assertHasSizeGreaterThan(int boundary) {
    isNotNull();
    checkSizeGreaterThan(actual, boundary, sizeOf(actual), info);
  }

  private void assertHasSizeGreaterThanOrEqualTo(int boundary) {
    isNotNull();
    checkSizeGreaterThanOrEqualTo(actual, boundary, sizeOf(actual), info);
  }

  private void assertHasSizeLessThan(int boundary) {
    isNotNull();
    checkSizeLessThan(actual, boundary, sizeOf(actual), info);
  }

  private void assertHasSizeLessThanOrEqualTo(int boundary) {
    isNotNull();
    checkSizeLessThanOrEqualTo(actual, boundary, sizeOf(actual), info);
  }

  private void assertHasSizeBetween(int lowerBoundary, int higherBoundary) {
    isNotNull();
    checkSizeBetween(actual, lowerBoundary, higherBoundary, sizeOf(actual), info);
  }

  private void assertHasSameSizeAs(Object array) {
    isNotNull();
    assertIsArray(info, array);
    hasSameSizeAsCheck(info, actual, array, sizeOf(actual));
  }

  private void assertHasSameSizeAs(Iterable<?> other) {
    isNotNull();
    hasSameSizeAsCheck(info, actual, other, sizeOf(actual));
  }

  private void assertIterableContains(Object[] values) {
    final Collection<?> actualAsCollection = ensureActualCanBeReadMultipleTimes();
    if (commonCheckThatIterableAssertionSucceeds(actualAsCollection, values)) return;
    // check for elements in values that are missing in actual.
    assertIterableContainsGivenValues(actual.getClass(), actualAsCollection, values);
  }

  private Collection<?> ensureActualCanBeReadMultipleTimes() {
    return actual instanceof Collection<?> collection ? collection : newArrayList(actual);
  }

  private void assertIterableContainsGivenValues(@SuppressWarnings("rawtypes") Class<? extends Iterable> clazz,
                                                 Iterable<?> actualElements, Object[] values) {
    Set<Object> notFound = Arrays.stream(values)
                                 .filter(value -> !iterableContains(actualElements, value))
                                 .collect(toCollection(LinkedHashSet::new));
    if (notFound.isEmpty()) return;
    throw assertionError(shouldContain(clazz, actualElements, values, notFound, elementComparisonStrategy));
  }

  private Stream<? extends ELEMENT> streamOfActual() {
    Iterable<? extends ELEMENT> actualElements = actual;
    return Streams.stream(actualElements);
  }

  private boolean iterableContains(Iterable<?> iterable, Object value) {
    return elementComparisonStrategy.iterableContains(iterable, value);
  }

  private boolean areEqual(Object actualElement, Object other) {
    return elementComparisonStrategy.areEqual(actualElement, other);
  }

  private void assertIterableContainsOnly(Object[] expectedValues) {
    final Collection<?> actualAsCollection = ensureActualCanBeReadMultipleTimes();
    // don't use commonCheckThatIterableAssertionSucceeds to get a better error message when actual is not empty and
    // expectedValues is
    checkNotNullIterables(expectedValues);
    // if both actual and values are empty, then assertion passes.
    if (actualAsCollection.isEmpty() && expectedValues.length == 0) return;

    // after the for loop, unexpected = expectedValues - actual
    List<Object> unexpectedValues = newArrayList(actualAsCollection);
    // after the for loop, missing = actual - expectedValues
    List<Object> missingValues = newArrayList(expectedValues);
    for (Object expected : expectedValues) {
      if (iterableContains(actualAsCollection, expected)) {
        // since expected was found in actual:
        // -- it does not belong to the missing elements
        elementComparisonStrategy.iterableRemoves(missingValues, expected);
        // -- it does not belong to the unexpected elements
        elementComparisonStrategy.iterableRemoves(unexpectedValues, expected);
      }
    }

    if (!unexpectedValues.isEmpty() || !missingValues.isEmpty()) {
      throw assertionError(shouldContainOnly(actualAsCollection, expectedValues, missingValues, unexpectedValues,
                                             elementComparisonStrategy));
    }
  }

  private void assertIterableContainsOnlyOnce(Object[] values) {
    if (commonCheckThatIterableAssertionSucceeds(actual, values)) return;
    // check for elements in values that are missing in actual.
    Set<Object> notFound = new LinkedHashSet<>();
    Set<Object> notOnlyOnce = new LinkedHashSet<>();
    Iterable<?> actualDuplicates = elementComparisonStrategy.duplicatesFrom(actual);
    for (Object expectedOnlyOnce : values) {
      if (!iterableContains(actual, expectedOnlyOnce)) {
        notFound.add(expectedOnlyOnce);
      } else if (iterableContains(actualDuplicates, expectedOnlyOnce)) {
        notOnlyOnce.add(expectedOnlyOnce);
      }
    }
    if (!notFound.isEmpty() || !notOnlyOnce.isEmpty())
      throw assertionError(shouldContainsOnlyOnce(actual, values, notFound, notOnlyOnce, elementComparisonStrategy));
  }

  private void assertContainsOnlyNulls() {
    isNotNull();
    // empty => no null elements => assertionError
    if (sizeOf(actual) == 0) throw assertionError(shouldContainOnlyNulls(actual));
    // look for any non-null elements
    List<Object> nonNullElements = streamOfActual().filter(java.util.Objects::nonNull).collect(toList());
    if (!nonNullElements.isEmpty()) throw assertionError(shouldContainOnlyNulls(actual, nonNullElements));
  }

  private void assertIterableContainsSequence(Object[] sequence) {
    // perform the checks that would have been done in commonCheckThatIterableAssertionSucceeds but do them explicitly
    // without having to create a new iterator on actual - which would break if actual were only singly-traversable.
    checkNotNullIterables(sequence);
    // store the elements from actual that have been visited (because we don't know we can look ahead - the 'actual'
    // might be singly-traversable) in a fixed-length LIFO having what is in effect a sliding window.
    // So we store each element and slide for each new element until a match is found or until the 'actual' is
    // exhausted. Of course if 'actual' really is infinite then this could take a while :-D
    final Iterator<?> actualIterator = actual.iterator();
    if (!actualIterator.hasNext() && sequence.length == 0) return;
    failIfEmptySinceActualIsNotEmpty(info, assertionErrorCreator, actual, sequence);
    // we only store sequence.length entries from actual in the LIFO, no need for more.
    Lifo lifo = new Lifo(sequence.length);
    while (actualIterator.hasNext()) {
      lifo.add(actualIterator.next());
      if (lifo.matchesExactly(sequence)) return;
    }
    throw assertionError(shouldContainSequence(actual, sequence, elementComparisonStrategy));
  }

  private class Lifo {
    private final int maxSize;
    private final LinkedList<Object> stack;

    Lifo(int maxSize) {
      this.maxSize = maxSize;
      stack = new LinkedList<>();
    }

    void add(final Object element) {
      if (stack.size() == maxSize) stack.removeFirst();
      stack.addLast(element);
    }

    boolean matchesExactly(Object[] sequence) {
      if (stack.size() != sequence.length) return false;
      for (int i = 0; i < sequence.length; i++) {
        if (!areEqual(stack.get(i), sequence[i])) return false;
      }
      return true;
    }
  }

  private void assertIterableDoesNotContainSequence(Object[] sequence) {
    requireNonNull(sequence, nullSequence());
    if (sequence.length == 0) throw new IllegalArgumentException(emptySequence());
    isNotNull();
    // check for elements in values that are missing in actual.
    List<?> actualAsList = newArrayList(actual);
    for (int index = 0; index < actualAsList.size(); index++) {
      // look for given sequence in actual starting from current index (i)
      if (containsSequenceAtGivenIndex(actualAsList, sequence, index)) {
        throw assertionError(shouldNotContainSequence(actual, sequence, index, elementComparisonStrategy));
      }
    }
  }

  /// Returns true if `actualAsList` contains exactly the given sequence at the given starting index, false otherwise.
  ///
  /// @param actualAsList the list to look the sequence in
  /// @param sequence the sequence to look for
  /// @param startingIndex the index of the actual list at which we start looking for the sequence
  /// @return true if `actualAsList` contains exactly the given sequence at the given starting index, false otherwise
  private boolean containsSequenceAtGivenIndex(List<?> actualAsList, Object[] sequence, int startingIndex) {
    // check that, starting from given index, actualAsList has enough remaining elements to contain sequence
    if (actualAsList.size() - startingIndex < sequence.length) return false;
    for (int i = 0; i < sequence.length; i++) {
      if (!areEqual(actualAsList.get(startingIndex + i), sequence[i])) return false;
    }
    return true;
  }

  private void assertIterableContainsSubsequence(Object[] subsequence) {
    if (commonCheckThatIterableAssertionSucceeds(actual, subsequence)) return;
    if (sizeOf(actual) < subsequence.length) {
      throw assertionError(actualDoesNotHaveEnoughElementsToContainSubsequence(actual, subsequence));
    }

    Iterator<?> actualIterator = actual.iterator();
    int subsequenceIndex = 0;
    while (actualIterator.hasNext() && subsequenceIndex < subsequence.length) {
      Object actualNext = actualIterator.next();
      Object subsequenceNext = subsequence[subsequenceIndex];
      if (areEqual(actualNext, subsequenceNext)) subsequenceIndex++;
    }

    if (subsequenceIndex < subsequence.length)
      throw assertionError(shouldContainSubsequence(actual, subsequence, subsequenceIndex, elementComparisonStrategy));
  }

  private void assertIterableDoesNotContainSubsequence(Object[] subsequence) {
    requireNonNull(subsequence, nullSubsequence());
    if (subsequence.length == 0) throw new IllegalArgumentException(emptySubsequence());
    isNotNull();

    int subsequenceIndex = 0;
    int subsequenceStartIndex = 0;

    List<?> actualAsList = newArrayList(actual);
    for (int index = 0; index < actualAsList.size(); index++) {
      Object actualNext = actualAsList.get(index);
      Object subsequenceNext = subsequence[subsequenceIndex];
      if (areEqual(actualNext, subsequenceNext)) {
        if (subsequenceIndex == 0) subsequenceStartIndex = index;
        subsequenceIndex++;
      }
      if (subsequenceIndex == subsequence.length) {
        throw assertionError(shouldNotContainSubsequence(actual, subsequence, elementComparisonStrategy,
                                                         subsequenceStartIndex));
      }
    }
  }

  /// Verifies that the actual iterable is a subset of the given values, comparing elements with the given strategy.
  ///
  /// Both actual and the given iterable are treated as sets, therefore duplicates on either of them are ignored.
  ///
  /// @param values the values that should contain all actual elements
  /// @param comparisonStrategy the strategy used to compare elements
  void assertIsSubsetOf(Iterable<?> values, ComparisonStrategy comparisonStrategy) {
    isNotNull();
    checkIterableIsNotNull(values);
    List<Object> extra = streamOfActual()
                                         .filter(actualElement -> !comparisonStrategy.iterableContains(values, actualElement))
                                         .collect(toList());
    if (!extra.isEmpty()) throw assertionError(shouldBeSubsetOf(actual, values, extra, comparisonStrategy));
  }

  private void assertIterableDoesNotContain(Object[] values) {
    if (values == null) throw arrayOfValuesToLookForIsNull();
    if (values.length == 0) throw arrayOfValuesToLookForIsEmpty();
    isNotNull();
    Set<Object> found = new LinkedHashSet<>();
    for (Object o : values) {
      if (iterableContains(actual, o)) found.add(o);
    }
    if (!found.isEmpty()) throw assertionError(shouldNotContain(actual, values, found, elementComparisonStrategy));
  }

  private void assertDoesNotContainAnyElementsOf(Iterable<? extends ELEMENT> iterable) {
    if (iterable == null) throw iterableOfValuesToLookForIsNull();
    if (!iterable.iterator().hasNext()) throw iterableOfValuesToLookForIsEmpty();
    List<ELEMENT> values = newArrayList(iterable);
    assertIterableDoesNotContain(values.toArray());
  }

  private void assertDoesNotHaveDuplicates() {
    isNotNull();
    Iterable<?> duplicates = elementComparisonStrategy.duplicatesFrom(actual);
    if (!IterableUtil.isNullOrEmpty(duplicates))
      throw assertionError(shouldNotHaveDuplicates(actual, duplicates, elementComparisonStrategy));
  }

  private void assertIterableStartsWith(Object[] sequence) {
    if (commonCheckThatIterableAssertionSucceeds(actual, sequence)) return;
    int i = 0;
    for (Object actualCurrentElement : actual) {
      if (i >= sequence.length) break;
      if (areEqual(actualCurrentElement, sequence[i++])) continue;
      throw assertionError(shouldStartWith(actual, sequence, elementComparisonStrategy));
    }
    if (sequence.length > i) {
      // sequence has more elements than actual
      throw assertionError(shouldStartWith(actual, sequence, elementComparisonStrategy));
    }
  }

  private void assertIterableEndsWith(Object[] sequence) {
    checkNotNullIterables(sequence);

    int sizeOfActual = sizeOf(actual);
    if (sizeOfActual < sequence.length)
      throw assertionError(shouldEndWith(actual, sequence, elementComparisonStrategy));

    int start = sizeOfActual - sequence.length;
    int sequenceIndex = 0, indexOfActual = 0;
    for (Object actualElement : actual) {
      if (indexOfActual++ < start) continue;
      if (areEqual(actualElement, sequence[sequenceIndex++])) continue;
      throw assertionError(shouldEndWith(actual, sequence, elementComparisonStrategy));
    }
  }

  private boolean commonCheckThatIterableAssertionSucceeds(Iterable<?> actualElements, Object[] sequence) {
    checkNotNullIterables(sequence);
    // if both actual and values are empty, then assertion passes.
    if (!actualElements.iterator().hasNext() && sequence.length == 0) return true;
    failIfEmptySinceActualIsNotEmpty(info, assertionErrorCreator, actualElements, sequence);
    return false;
  }

  private void checkNotNullIterables(Object[] sequence) {
    checkIsNotNull(sequence);
    isNotNull();
  }

  private void assertContainsNull() {
    isNotNull();
    if (!iterableContains(actual, null)) throw assertionError(shouldContainNull(actual));
  }

  private void assertDoesNotContainNull() {
    isNotNull();
    if (iterableContains(actual, null)) throw assertionError(shouldNotContainNull(actual));
  }

  private void assertAre(Condition<? super ELEMENT> condition) {
    isNotNull();
    checkConditionIsNotNull(condition);
    try {
      List<? extends ELEMENT> notSatisfiesCondition = notSatisfyingCondition(condition);
      if (!notSatisfiesCondition.isEmpty())
        throw assertionError(elementsShouldBe(actual, notSatisfiesCondition, condition));
    } catch (ClassCastException e) {
      throw assertionError(shouldBeSameGenericBetweenIterableAndCondition(actual, condition));
    }
  }

  private void assertAreNot(Condition<? super ELEMENT> condition) {
    isNotNull();
    checkConditionIsNotNull(condition);
    try {
      List<? extends ELEMENT> satisfiesCondition = satisfyingCondition(condition);
      if (!satisfiesCondition.isEmpty())
        throw assertionError(elementsShouldNotBe(actual, satisfiesCondition, condition));
    } catch (ClassCastException e) {
      throw assertionError(shouldBeSameGenericBetweenIterableAndCondition(actual, condition));
    }
  }

  private void assertHave(Condition<? super ELEMENT> condition) {
    isNotNull();
    checkConditionIsNotNull(condition);
    try {
      List<? extends ELEMENT> notSatisfiesCondition = notSatisfyingCondition(condition);
      if (!notSatisfiesCondition.isEmpty())
        throw assertionError(elementsShouldHave(actual, notSatisfiesCondition, condition));
    } catch (ClassCastException e) {
      throw assertionError(shouldBeSameGenericBetweenIterableAndCondition(actual, condition));
    }
  }

  private void assertDoNotHave(Condition<? super ELEMENT> condition) {
    isNotNull();
    checkConditionIsNotNull(condition);
    try {
      List<? extends ELEMENT> satisfiesCondition = satisfyingCondition(condition);
      if (!satisfiesCondition.isEmpty())
        throw assertionError(elementsShouldNotHave(actual, satisfiesCondition, condition));
    } catch (ClassCastException e) {
      throw assertionError(shouldBeSameGenericBetweenIterableAndCondition(actual, condition));
    }
  }

  private void assertAreAtLeast(int times, Condition<? super ELEMENT> condition) {
    isNotNull();
    checkConditionIsNotNull(condition);
    try {
      if (satisfyingCondition(condition).size() < times)
        throw assertionError(elementsShouldBeAtLeast(actual, times, condition));
    } catch (ClassCastException e) {
      throw assertionError(shouldBeSameGenericBetweenIterableAndCondition(actual, condition));
    }
  }

  private void assertAreAtMost(int times, Condition<? super ELEMENT> condition) {
    isNotNull();
    checkConditionIsNotNull(condition);
    try {
      if (satisfyingCondition(condition).size() > times)
        throw assertionError(elementsShouldBeAtMost(actual, times, condition));
    } catch (ClassCastException e) {
      throw assertionError(shouldBeSameGenericBetweenIterableAndCondition(actual, condition));
    }
  }

  private void assertAreExactly(int times, Condition<? super ELEMENT> condition) {
    isNotNull();
    checkConditionIsNotNull(condition);
    try {
      if (satisfyingCondition(condition).size() != times)
        throw assertionError(elementsShouldBeExactly(actual, times, condition));
    } catch (ClassCastException e) {
      throw assertionError(shouldBeSameGenericBetweenIterableAndCondition(actual, condition));
    }
  }

  private void assertHaveAtLeast(int times, Condition<? super ELEMENT> condition) {
    isNotNull();
    checkConditionIsNotNull(condition);
    try {
      if (satisfyingCondition(condition).size() < times)
        throw assertionError(elementsShouldHaveAtLeast(actual, times, condition));
    } catch (ClassCastException e) {
      throw assertionError(shouldBeSameGenericBetweenIterableAndCondition(actual, condition));
    }
  }

  private void assertHaveAtMost(int times, Condition<? super ELEMENT> condition) {
    isNotNull();
    checkConditionIsNotNull(condition);
    try {
      if (satisfyingCondition(condition).size() > times)
        throw assertionError(elementsShouldHaveAtMost(actual, times, condition));
    } catch (ClassCastException e) {
      throw assertionError(shouldBeSameGenericBetweenIterableAndCondition(actual, condition));
    }
  }

  private void assertHaveExactly(int times, Condition<? super ELEMENT> condition) {
    isNotNull();
    checkConditionIsNotNull(condition);
    try {
      if (satisfyingCondition(condition).size() != times)
        throw assertionError(elementsShouldHaveExactly(actual, times, condition));
    } catch (ClassCastException e) {
      throw assertionError(shouldBeSameGenericBetweenIterableAndCondition(actual, condition));
    }
  }

  private List<? extends ELEMENT> notSatisfyingCondition(Condition<? super ELEMENT> condition) {
    return streamOfActual().filter(element -> !condition.matches(element)).collect(toList());
  }

  private List<? extends ELEMENT> satisfyingCondition(Condition<? super ELEMENT> condition) {
    return streamOfActual().filter(condition::matches).collect(toList());
  }

  private void assertContainsAll(Iterable<? extends ELEMENT> other) {
    final List<?> actualAsList = newArrayList(actual);
    checkIterableIsNotNull(other);
    isNotNull();
    Object[] values = newArrayList(other).toArray();
    assertIterableContainsGivenValues(actual.getClass(), actualAsList, values);
  }

  private void assertIterableContainsExactly(Object[] values) {
    checkIsNotNull(values);
    isNotNull();
    // use actualAsList instead of actual in case actual is a singly-passable iterable
    List<Object> actualAsList = newArrayList(actual);
    // fast path: O(n) when passing, the diff below is quadratic
    if (haveSameElementsInSameOrder(values, actualAsList)) return;
    assertEquivalency(values, actualAsList);
    assertElementOrder(values, actualAsList);
  }

  private boolean haveSameElementsInSameOrder(Object[] values, List<Object> actualAsList) {
    if (actualAsList.size() != values.length) return false;
    for (int i = 0; i < values.length; i++) {
      if (!areEqual(actualAsList.get(i), values[i])) return false;
    }
    return true;
  }

  private void assertEquivalency(Object[] values, List<Object> actualAsList) {
    List<Object> unexpected = unexpectedElements(actualAsList, values);
    List<Object> missing = missingElements(actualAsList, values);
    if (actualAsList.size() != values.length || !unexpected.isEmpty() || !missing.isEmpty()) {
      throw assertionError(shouldContainExactly(actual, list(values), missing, unexpected, elementComparisonStrategy),
                           actual, list(values));
    }
  }

  /// Returns the elements of `actualElements` that are not in `expected`, taking duplicates into account.
  ///
  /// @param actualElements the elements to subtract from
  /// @param expected the elements to subtract
  /// @return `actualElements - expected`
  private List<Object> unexpectedElements(List<Object> actualElements, Object[] expected) {
    List<Object> unexpected = new ArrayList<>();
    // use a copy to deal correctly with potential duplicates
    List<Object> copyOfExpected = newArrayList(expected);
    for (Object actualElement : actualElements) {
      // the order of areEqual arguments is important if the element comparison is not symmetrical, we must compare
      // actual elements to expected ones and not the other way around (ex: recursive comparison with a DTO as actual)
      if (copyOfExpected.stream().anyMatch(expectedElement -> areEqual(actualElement, expectedElement))) {
        // remove the element otherwise a duplicate would be found in the case if there is one in actual
        elementComparisonStrategy.iterablesRemoveFirst(copyOfExpected, actualElement);
      } else {
        unexpected.add(actualElement);
      }
    }
    return unmodifiableList(unexpected);
  }

  /// Returns the elements of `expected` that are not in `actualElements`, taking duplicates into account.
  ///
  /// @param actualElements the elements to subtract
  /// @param expected the elements to subtract from
  /// @return `expected - actualElements`
  private List<Object> missingElements(List<Object> actualElements, Object[] expected) {
    List<Object> missing = new ArrayList<>();
    // use a copy to deal correctly with potential duplicates
    List<Object> copyOfActual = newArrayList(actualElements);
    for (Object expectedElement : expected) {
      if (iterableContains(copyOfActual, expectedElement)) {
        // remove the element otherwise a duplicate would be found in the case if there is one in actual
        elementComparisonStrategy.iterablesRemoveFirst(copyOfActual, expectedElement);
      } else {
        missing.add(expectedElement);
      }
    }
    return unmodifiableList(missing);
  }

  private void assertElementOrder(Object[] values, List<Object> actualAsList) {
    List<IndexedDiff> indexDifferences = compareOrder(values, actualAsList);
    if (!indexDifferences.isEmpty()) {
      throw assertionError(shouldContainExactlyWithIndexes(actual, list(values), indexDifferences,
                                                           elementComparisonStrategy),
                           actual, list(values));
    }
  }

  private List<IndexedDiff> compareOrder(Object[] values, List<Object> actualAsList) {
    List<IndexedDiff> indexDifferences = new ArrayList<>(Configuration.MAX_INDICES_FOR_PRINTING);
    for (int i = 0; i < actualAsList.size(); i++) {
      if (!areEqual(actualAsList.get(i), values[i])) {
        indexDifferences.add(new IndexedDiff(actualAsList.get(i), values[i], i));
        if (indexDifferences.size() >= Configuration.MAX_INDICES_FOR_PRINTING) break;
      }
    }
    return indexDifferences;
  }

  private void assertIterableContainsAnyOf(Object[] values) {
    if (commonCheckThatIterableAssertionSucceeds(actual, values)) return;

    Iterable<Object> valuesToSearchFor = newArrayList(values);
    for (Object element : actual) {
      if (iterableContains(valuesToSearchFor, element)) return;
    }
    throw assertionError(shouldContainAnyOf(actual, values, elementComparisonStrategy));
  }

  private void assertIterableContainsExactlyInAnyOrder(Object[] values) {
    checkIsNotNull(values);
    isNotNull();
    List<Object> notExpected = newArrayList(actual);
    List<Object> notFound = newArrayList(values);

    for (Object value : values) {
      if (iterableContains(notExpected, value)) {
        elementComparisonStrategy.iterablesRemoveFirst(notExpected, value);
        elementComparisonStrategy.iterablesRemoveFirst(notFound, value);
      }
    }

    if (notExpected.isEmpty() && notFound.isEmpty()) return;

    throw assertionError(shouldContainExactlyInAnyOrder(actual, values, notFound, notExpected, elementComparisonStrategy));
  }

  /**
   * This class exists to maintain binary compatibility in version 3 and will be merged into {@link IterableAssert}
   * in version 4.
   */
  // @format:off
  private static class FactoryBasedAssert<SELF extends FactoryBasedAssert<SELF, ACTUAL, ELEMENT, ELEMENT_ASSERT>,
    ACTUAL extends Iterable<? extends ELEMENT>,
    ELEMENT,
    ELEMENT_ASSERT extends AbstractAssert<? extends ELEMENT_ASSERT, ELEMENT>>
    extends AbstractIterableAssert<SELF, ACTUAL, ELEMENT, ELEMENT_ASSERT> {
    // @format:on

    private final AssertFactory<ELEMENT, ELEMENT_ASSERT> assertFactory;

    private FactoryBasedAssert(ACTUAL actual, AssertFactory<ELEMENT, ELEMENT_ASSERT> assertFactory) {
      super(actual, FactoryBasedAssert.class);
      this.assertFactory = assertFactory;
    }

    @Override
    protected ELEMENT_ASSERT toAssert(ELEMENT value) {
      return assertFactory.createAssert(value);
    }

    @SuppressWarnings("unchecked")
    @Override
    protected SELF newAbstractIterableAssert(Iterable<? extends ELEMENT> iterable) {
      return (SELF) new FactoryBasedAssert<>(iterable, assertFactory);
    }

  }

}
