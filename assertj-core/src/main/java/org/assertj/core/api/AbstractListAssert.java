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

import static java.util.Objects.requireNonNull;
import static org.assertj.core.error.ShouldBeAtIndex.shouldBeAtIndex;
import static org.assertj.core.error.ShouldBeSorted.shouldBeSorted;
import static org.assertj.core.error.ShouldBeSorted.shouldBeSortedAccordingToGivenComparator;
import static org.assertj.core.error.ShouldBeSorted.shouldHaveComparableElementsAccordingToGivenComparator;
import static org.assertj.core.error.ShouldBeSorted.shouldHaveMutuallyComparableElements;
import static org.assertj.core.error.ShouldContainAtIndex.shouldContainAtIndex;
import static org.assertj.core.error.ShouldHaveAtIndex.shouldHaveAtIndex;
import static org.assertj.core.error.ShouldNotBeEmpty.shouldNotBeEmpty;
import static org.assertj.core.error.ShouldNotContainAtIndex.shouldNotContainAtIndex;
import static org.assertj.core.internal.CommonValidations.checkConditionIsNotNull;
import static org.assertj.core.internal.CommonValidations.checkIndexValueIsValid;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.data.Index;
import org.assertj.core.description.Description;

/**
 * Base class for all implementations of assertions for {@link List}s.
 * @param <SELF> the "self" type of this assertion class. Please read &quot;<a href="https://bit.ly/1IZIRcY"
 *          target="_blank">Emulating 'self types' using Java Generics to simplify fluent API implementation</a>&quot;
 *          for more details.
 * @param <ACTUAL> the type of the "actual" value.
 * @param <ELEMENT> the type of elements of the "actual" value.
 * @param <ELEMENT_ASSERT> used for navigational assertions to return the right assert type.
 *
 * @author Yvonne Wang
 * @author Alex Ruiz
 * @author Joel Costigliola
 * @author Mikhail Mazursky
 * @author Jacek Jackowiak
 */
//@format:off
public abstract class AbstractListAssert<SELF extends AbstractListAssert<SELF, ACTUAL, ELEMENT, ELEMENT_ASSERT>,
                                         ACTUAL extends List<? extends ELEMENT>,
                                         ELEMENT,
                                         ELEMENT_ASSERT extends AbstractAssert<? extends ELEMENT_ASSERT, ELEMENT>>
       extends AbstractCollectionAssert<SELF, ACTUAL, ELEMENT, ELEMENT_ASSERT>
       implements IndexedObjectEnumerableAssert<SELF, ELEMENT> {
// @format:on

  /**
   * Creates a new list assertion.
   *
   * @param actual the actual list to verify
   * @param selfType the type of the concrete assertion
   */
  protected AbstractListAssert(ACTUAL actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /**
   * {@inheritDoc}
   *
   * @param <ASSERT> the type of the assertion to be created when a navigation method is invoked
   * @param assertFactory the factory responsible for creating an {@link ASSERT} instance from an {@link ELEMENT};
   *                      must not be {@code null}.
   * @return an {@link AbstractListAssert} whose element assertions are created using the given {@code assertFactory};
   *         the returned instance allows fluent type-specific assertions when navigating to a specific element.
   * @since 3.28.0
   */
  @Override
  public <ASSERT extends AbstractAssert<? extends ASSERT, ELEMENT>> AbstractListAssert<?, ACTUAL, ELEMENT, ASSERT> withElementAssert(AssertFactory<ELEMENT, ASSERT> assertFactory) {
    return new FactoryBasedAssert<>(actual, assertFactory).withAssertionState(myself);
  }

  /** {@inheritDoc} */
  @Override
  public SELF contains(ELEMENT value, Index index) {
    return executeAssertion(() -> {
      isNotNull();
      if (actual.isEmpty()) throwAssertionError(shouldNotBeEmpty());
      checkIndexValueIsValid(index, actual.size() - 1);
      ComparisonStrategy elementComparisonStrategy = getElementComparisonStrategy();
      Object actualElement = actual.get(index.value);
      if (!elementComparisonStrategy.areEqual(actualElement, value))
        throwAssertionError(shouldContainAtIndex(actual, value, index, actualElement, elementComparisonStrategy));
    });
  }

  /** {@inheritDoc} */
  @Override
  public SELF doesNotContain(ELEMENT value, Index index) {
    return executeAssertion(() -> {
      isNotNull();
      checkIndexValueIsValid(index, Integer.MAX_VALUE);
      if (index.value >= actual.size()) return;
      ComparisonStrategy elementComparisonStrategy = getElementComparisonStrategy();
      if (elementComparisonStrategy.areEqual(actual.get(index.value), value))
        throwAssertionError(shouldNotContainAtIndex(actual, value, index, elementComparisonStrategy));
    });
  }

  /**
   * Verifies that the actual object at the given index in the actual group satisfies the given condition.
   *
   * @param condition the given condition.
   * @param index the index where the object should be stored in the actual group.
   * @return this assertion object.
   * @throws AssertionError if the given {@code List} is {@code null} or empty.
   * @throws NullPointerException if the given {@code Index} is {@code null}.
   * @throws IndexOutOfBoundsException if the value of the given {@code Index} is equal to or greater than the size of
   *           the given {@code List}.
   * @throws NullPointerException if the given {@code Condition} is {@code null}.
   * @throws AssertionError if the value in the given {@code List} at the given index does not satisfy the given
   *           {@code Condition} .
   */
  public SELF has(Condition<? super ELEMENT> condition, Index index) {
    return executeAssertion(() -> {
      if (!conditionIsMetAtIndex(condition, index))
        throwAssertionError(shouldHaveAtIndex(actual, condition, index, actual.get(index.value)));
    });
  }

  /**
   * Verifies that the actual object at the given index in the actual group satisfies the given condition.
   *
   * @param condition the given condition.
   * @param index the index where the object should be stored in the actual group.
   * @return this assertion object.
   * @throws AssertionError if the given {@code List} is {@code null} or empty.
   * @throws NullPointerException if the given {@code Index} is {@code null}.
   * @throws IndexOutOfBoundsException if the value of the given {@code Index} is equal to or greater than the size of
   *           the given {@code List}.
   * @throws NullPointerException if the given {@code Condition} is {@code null}.
   * @throws AssertionError if the value in the given {@code List} at the given index does not satisfy the given
   *           {@code Condition} .
   */
  public SELF is(Condition<? super ELEMENT> condition, Index index) {
    return executeAssertion(() -> {
      if (!conditionIsMetAtIndex(condition, index))
        throwAssertionError(shouldBeAtIndex(actual, condition, index, actual.get(index.value)));
    });
  }

  /**
   * Verifies that the actual list is sorted in ascending order according to the natural ordering of its elements.
   * <p>
   * All list elements must implement the {@link Comparable} interface and must be mutually comparable (that is,
   * e1.compareTo(e2) must not throw a ClassCastException for any elements e1 and e2 in the list), examples :
   * <ul>
   * <li>a list composed of {"a1", "a2", "a3"} is ok because the element type (String) is Comparable</li>
   * <li>a list composed of Rectangle {r1, r2, r3} is <b>NOT ok</b> because Rectangle is not Comparable</li>
   * <li>a list composed of {True, "abc", False} is <b>NOT ok</b> because elements are not mutually comparable</li>
   * </ul>
   * Empty lists are considered sorted.<br> Unique element lists are considered sorted unless the element type is not Comparable.
   *
   * @return {@code this} assertion object.
   *
   * @throws AssertionError if the actual list is not sorted in ascending order according to the natural ordering of its
   *           elements.
   * @throws AssertionError if the actual list is <code>null</code>.
   * @throws AssertionError if the actual list element type does not implement {@link Comparable}.
   * @throws AssertionError if the actual list elements are not mutually {@link Comparable}.
   */
  public SELF isSorted() {
    return executeAssertion(() -> {
      isNotNull();
      if (getElementComparisonStrategy() instanceof ComparatorBasedComparisonStrategy strategy) {
        // instead of comparing elements with their natural comparator, use the one set by client.
        assertIsSortedAccordingTo(strategy.getComparator());
        return;
      }
      assertIsSortedAccordingToNaturalOrder();
    });
  }

  @SuppressWarnings("unchecked")
  private void assertIsSortedAccordingToNaturalOrder() {
    try {
      // sorted assertion is only relevant if elements are Comparable, we assume they are
      List<Comparable<Object>> comparableList = actual.stream().map(element -> (Comparable<Object>) element).toList();
      for (int i = 0; i < comparableList.size() - 1; i++) {
        // list is sorted in ascending order iif element i is less or equal than element i+1
        if (comparableList.get(i).compareTo(comparableList.get(i + 1)) > 0) throwAssertionError(shouldBeSorted(i, actual));
      }
    } catch (ClassCastException e) {
      // elements are either not Comparable or not mutually Comparable (e.g. List<Object> containing String and Integer)
      throwAssertionError(shouldHaveMutuallyComparableElements(actual));
    }
  }

  /**
   * Verifies that the actual list is sorted according to the given comparator.<br> Empty lists are considered sorted whatever
   * the comparator is.<br> One element lists are considered sorted if the element is compatible with comparator.
   *
   * @param comparator the {@link Comparator} used to compare list elements
   *
   * @return {@code this} assertion object.
   *
   * @throws AssertionError if the actual list is not sorted according to the given comparator.
   * @throws AssertionError if the actual list is <code>null</code>.
   * @throws NullPointerException if the given comparator is <code>null</code>.
   * @throws AssertionError if the actual list elements are not mutually comparable according to given Comparator.
   */
  public SELF isSortedAccordingTo(Comparator<? super ELEMENT> comparator) {
    return executeAssertion(() -> {
      isNotNull();
      assertIsSortedAccordingTo(comparator);
    });
  }

  @SuppressWarnings({ "rawtypes", "unchecked" })
  private void assertIsSortedAccordingTo(Comparator<?> comparator) {
    requireNonNull(comparator, "The given comparator should not be null");
    // Empty lists are considered sorted even if comparator can't be applied to their element type
    // We can't verify that point because of erasure type at runtime.
    if (actual.isEmpty()) return;
    Comparator rawComparator = comparator;
    try {
      // Compare a unique element with itself to verify that it is compatible with comparator (a ClassCastException is
      // thrown if not).
      if (actual.size() == 1) rawComparator.compare(actual.get(0), actual.get(0));
      for (int i = 0; i < actual.size() - 1; i++) {
        // list is sorted in comparator defined order if current element is less or equal than next element
        if (rawComparator.compare(actual.get(i), actual.get(i + 1)) > 0)
          throwAssertionError(shouldBeSortedAccordingToGivenComparator(i, actual, comparator));
      }
    } catch (ClassCastException e) {
      throwAssertionError(shouldHaveComparableElementsAccordingToGivenComparator(actual, comparator));
    }
  }

  /**
   * Verifies that the actual {@link List} contains a value at given {@code Index} that satisfies the given {@code requirements}.
   * <p>
   * Example:
   * <pre><code class='java'> List&lt;TolkienCharacter&gt; ringBearers = List.of(frodo, elrond, gandalf);
   *
   * // this assertion will pass
   * assertThat(ringBearers).satisfies(
   *     ringBearer -&gt; {
   *         assertThat(ringBearer.getAge()).isGreaterThan(200);
   *         assertThat(ringBearer.getRace()).isEqualTo(ELF);
   *     },
   *     atIndex(1));
   *
   * // this assertion will fail
   * assertThat(ringBearers).satisfies(
   *     ringBearer -&gt; {
   *         assertThat(ringBearer.getRace()).isEqualTo(ELF);
   *     },
   *     atIndex(0);</code></pre>
   *
   * @param requirements the given requirements for the element at {@code Index} to meet.
   * @param index the index where the object should be stored in the actual {@code List}.
   *
   * @return {@code this} assertion object.
   *
   * @throws AssertionError if the value at given {@code Index} does not satisfy the {@code requirements}.
   * @throws AssertionError if the actual list is {@code null}.
   * @throws NullPointerException if the given {@code requirements} are {@code null}.
   * @throws NullPointerException if the given {@code Index} is {@code null}.
   * @throws IndexOutOfBoundsException if the value of the given {@code Index} is equal to or greater than the size
   *            of the actual {@code List}.
   *
   * @since 3.10.0
   */
  public SELF satisfies(Consumer<? super ELEMENT> requirements, Index index) {
    return executeAssertion(() -> {
      isNotNull();
      requireNonNull(requirements, "The Consumer expressing the assertions requirements must not be null");
      checkIndexValueIsValid(index, actual.size() - 1);
      requirements.accept(actual.get(index.value));
    });
  }

  private boolean conditionIsMetAtIndex(Condition<? super ELEMENT> condition, Index index) {
    isNotNull();
    checkConditionIsNotNull(condition);
    if (actual.isEmpty()) throwAssertionError(shouldNotBeEmpty());
    checkIndexValueIsValid(index, actual.size() - 1);
    return condition.matches(actual.get(index.value));
  }

  //

  // override methods to avoid compilation error when chaining an AbstractAssert method with a AbstractListAssert one on
  // raw types :(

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
   * This class exists to maintain binary compatibility in version 3 and will be merged into {@link ListAssert}
   * in version 4.
   */
  // @format:off
  private static class FactoryBasedAssert<SELF extends FactoryBasedAssert<SELF, ACTUAL, ELEMENT, ELEMENT_ASSERT>,
                                          ACTUAL extends List<? extends ELEMENT>,
                                          ELEMENT,
                                          ELEMENT_ASSERT extends AbstractAssert<? extends ELEMENT_ASSERT, ELEMENT>>
    extends AbstractListAssert<SELF, ACTUAL, ELEMENT, ELEMENT_ASSERT> {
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
      return (SELF) new FactoryBasedAssert<>((List<? extends ELEMENT>) iterable, assertFactory);
    }

  }

}
