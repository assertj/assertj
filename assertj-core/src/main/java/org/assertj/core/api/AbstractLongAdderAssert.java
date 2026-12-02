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

import static org.assertj.core.error.ShouldHaveValue.shouldHaveValue;
import static org.assertj.core.error.ShouldNotContainValue.shouldNotContainValue;

import java.util.Comparator;
import java.util.concurrent.atomic.LongAdder;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.core.data.Offset;
import org.assertj.core.data.Percentage;
import org.assertj.core.internal.ComparableAssertions;
import org.assertj.core.internal.NumberType;
import org.assertj.core.internal.Numbers;

/**
 * Base class for all implementations of assertions for {@link LongAdder}s.
 *
 * @param <SELF> the "self" type of this assertion class. Please read &quot;<a href="https://bit.ly/1IZIRcY"
 *               target="_blank">Emulating 'self types' using Java Generics to simplify fluent API implementation</a>&quot;
 *               for more details.
 *
 * @author Grzegorz Piwowarek
 * @since 3.16.0
 */
public class AbstractLongAdderAssert<SELF extends AbstractLongAdderAssert<SELF>>
    extends AbstractAssertWithComparator<SELF, LongAdder>
    implements NumberAssert<SELF, Long>, ComparableAssert<SELF, Long> {

  private ComparisonStrategy valueComparisonStrategy = StandardComparisonStrategy.instance();
  private Numbers<Long> numbers = new Numbers<>(NumberType.LONG);

  /**
   * Creates a new {@link LongAdder} assertion.
   *
   * @param longAdder the actual value to verify
   * @param selfType the type of the concrete assertion
   */
  protected AbstractLongAdderAssert(LongAdder longAdder, Class<?> selfType) {
    super(longAdder, selfType);
  }

  /**
   * Verifies that the actual sum has the given value.
   * <p>
   * Example:
   * <pre><code class='java'> // assertion will pass
   * LongAdder actual = new LongAdder();
   * actual.add(42);
   * assertThat(actual).hasValue(42);
   *
   * // assertion will fail
   * assertThat(actual).hasValue(0);</code></pre>
   *
   * @param expected the expected value.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual adder is {@code null}.
   */
  public SELF hasValue(long expected) {
    return executeAssertion(() -> {
      isNotNull();
      long actualValue = actual.sum();
      if (!valueComparisonStrategy.areEqual(actualValue, expected)) {
        throwAssertionError(shouldHaveValue(actual, expected));
      }
    });
  }

  /**
   * Verifies that the actual sum has not the given value.
   * <p>
   * Example:
   * <pre><code class='java'> // assertion will pass
   * LongAdder actual = new LongAdder();
   * actual.add(42);
   * assertThat(actual).doesNotHaveValue(0);
   *
   * // assertion will fail
   * assertThat(actual).doesNotHaveValue(42);</code></pre>
   *
   * @param unexpected the unexpected value.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual adder is {@code null}.
   * @throws AssertionError if the actual sum is not the given value.
   */
  public SELF doesNotHaveValue(long unexpected) {
    return executeAssertion(() -> {
      isNotNull();
      long actualValue = actual.sum();
      if (valueComparisonStrategy.areEqual(actualValue, unexpected)) {
        throwAssertionError(shouldNotContainValue(actual, unexpected));
      }
    });
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super LongAdder> customComparator) {
    return usingComparator(customComparator, null);
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super LongAdder> customComparator, String customComparatorDescription) {
    valueComparisonStrategy = new ComparatorBasedComparisonStrategy(new ValueHolderComparator<Long, LongAdder>(customComparator,
                                                                                                               AbstractLongAdderAssert::toLongAdder),
                                                                    customComparatorDescription);
    numbers = new Numbers<>(NumberType.LONG, valueComparisonStrategy);
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    valueComparisonStrategy = StandardComparisonStrategy.instance();
    numbers = new Numbers<>(NumberType.LONG);
    return super.usingDefaultComparator();
  }

  @Override
  public SELF isZero() {
    return executeAssertion(() -> numbers.assertIsZero(info, actualValue()));
  }

  @Override
  public SELF isNotZero() {
    return executeAssertion(() -> numbers.assertIsNotZero(info, actualValue()));
  }

  @Override
  public SELF isOne() {
    return executeAssertion(() -> numbers.assertIsOne(info, actualValue()));
  }

  @Override
  public SELF isPositive() {
    return executeAssertion(() -> numbers.assertIsPositive(info, actualValue()));
  }

  @Override
  public SELF isNegative() {
    return executeAssertion(() -> numbers.assertIsNegative(info, actualValue()));
  }

  @Override
  public SELF isNotNegative() {
    return executeAssertion(() -> numbers.assertIsNotNegative(info, actualValue()));
  }

  @Override
  public SELF isNotPositive() {
    return executeAssertion(() -> numbers.assertIsNotPositive(info, actualValue()));
  }

  @Override
  public SELF isEqualByComparingTo(Long other) {
    return executeAssertion(() -> ComparableAssertions.assertEqualByComparison(info, actualValue(), other));
  }

  @Override
  public SELF isNotEqualByComparingTo(Long other) {
    return executeAssertion(() -> ComparableAssertions.assertNotEqualByComparison(info, actualValue(), other));
  }

  @Override
  public SELF isLessThan(Long other) {
    return executeAssertion(() -> ComparableAssertions.assertLessThan(info, valueComparisonStrategy, actualValue(), other));
  }

  @Override
  public SELF isLessThanOrEqualTo(Long other) {
    return executeAssertion(() -> ComparableAssertions.assertLessThanOrEqualTo(info, valueComparisonStrategy, actualValue(),
                                                                               other));
  }

  @Override
  public SELF isGreaterThan(Long other) {
    return executeAssertion(() -> ComparableAssertions.assertGreaterThan(info, valueComparisonStrategy, actualValue(), other));
  }

  @Override
  public SELF isGreaterThanOrEqualTo(Long other) {
    return executeAssertion(() -> ComparableAssertions.assertGreaterThanOrEqualTo(info, valueComparisonStrategy, actualValue(),
                                                                                  other));
  }

  @Override
  public SELF isBetween(Long start, Long end) {
    return executeAssertion(() -> numbers.assertIsBetween(info, actualValue(), start, end));
  }

  @Override
  public SELF isStrictlyBetween(Long start, Long end) {
    return executeAssertion(() -> numbers.assertIsStrictlyBetween(info, actualValue(), start, end));
  }

  @Override
  public SELF isCloseTo(Long expected, Offset<Long> offset) {
    return executeAssertion(() -> numbers.assertIsCloseTo(info, actualValue(), expected, offset));
  }

  @Override
  public SELF isNotCloseTo(Long expected, Offset<Long> offset) {
    return executeAssertion(() -> numbers.assertIsNotCloseTo(info, actualValue(), expected, offset));
  }

  @Override
  public SELF isCloseTo(Long expected, Percentage percentage) {
    return executeAssertion(() -> numbers.assertIsCloseToPercentage(info, actualValue(), expected, percentage));
  }

  @Override
  public SELF isNotCloseTo(Long expected, Percentage percentage) {
    return executeAssertion(() -> numbers.assertIsNotCloseToPercentage(info, actualValue(), expected, percentage));
  }

  private long actualValue() {
    isNotNull();
    return actual.longValue();
  }

  private static LongAdder toLongAdder(Long value) {
    LongAdder longAdder = new LongAdder();
    longAdder.add(value);
    return longAdder;
  }
}
