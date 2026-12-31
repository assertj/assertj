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
import static org.assertj.core.internal.ComparableAssertions.assertEqualByComparison;
import static org.assertj.core.internal.ComparableAssertions.assertGreaterThan;
import static org.assertj.core.internal.ComparableAssertions.assertGreaterThanOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertIsBetween;
import static org.assertj.core.internal.ComparableAssertions.assertIsStrictlyBetween;
import static org.assertj.core.internal.ComparableAssertions.assertLessThan;
import static org.assertj.core.internal.ComparableAssertions.assertLessThanOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertNotEqualByComparison;
import static org.assertj.core.internal.NumberAssertions.assertIsCloseTo;
import static org.assertj.core.internal.NumberAssertions.assertIsCloseToPercentage;
import static org.assertj.core.internal.NumberAssertions.assertIsNegative;
import static org.assertj.core.internal.NumberAssertions.assertIsNotCloseTo;
import static org.assertj.core.internal.NumberAssertions.assertIsNotCloseToPercentage;
import static org.assertj.core.internal.NumberAssertions.assertIsNotNegative;
import static org.assertj.core.internal.NumberAssertions.assertIsNotPositive;
import static org.assertj.core.internal.NumberAssertions.assertIsNotZero;
import static org.assertj.core.internal.NumberAssertions.assertIsOne;
import static org.assertj.core.internal.NumberAssertions.assertIsPositive;
import static org.assertj.core.internal.NumberAssertions.assertIsZero;

import java.util.Comparator;
import java.util.concurrent.atomic.LongAdder;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.core.data.Offset;
import org.assertj.core.data.Percentage;
import org.assertj.core.internal.NumberType;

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
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    valueComparisonStrategy = StandardComparisonStrategy.instance();
    return super.usingDefaultComparator();
  }

  @Override
  public SELF isZero() {
    return executeAssertion(() -> assertIsZero(info, NumberType.LONG, actualValue()));
  }

  @Override
  public SELF isNotZero() {
    return executeAssertion(() -> assertIsNotZero(info, NumberType.LONG, actualValue()));
  }

  @Override
  public SELF isOne() {
    return executeAssertion(() -> assertIsOne(info, NumberType.LONG, actualValue()));
  }

  @Override
  public SELF isPositive() {
    return executeAssertion(() -> assertIsPositive(info, valueComparisonStrategy, NumberType.LONG,
                                                   actualValue()));
  }

  @Override
  public SELF isNegative() {
    return executeAssertion(() -> assertIsNegative(info, valueComparisonStrategy, NumberType.LONG,
                                                   actualValue()));
  }

  @Override
  public SELF isNotNegative() {
    return executeAssertion(() -> assertIsNotNegative(info, valueComparisonStrategy, NumberType.LONG,
                                                      actualValue()));
  }

  @Override
  public SELF isNotPositive() {
    return executeAssertion(() -> assertIsNotPositive(info, valueComparisonStrategy, NumberType.LONG,
                                                      actualValue()));
  }

  @Override
  public SELF isEqualByComparingTo(Long other) {
    return executeAssertion(() -> assertEqualByComparison(info, actualValue(), other));
  }

  @Override
  public SELF isNotEqualByComparingTo(Long other) {
    return executeAssertion(() -> assertNotEqualByComparison(info, actualValue(), other));
  }

  @Override
  public SELF isLessThan(Long other) {
    return executeAssertion(() -> assertLessThan(info, valueComparisonStrategy, actualValue(), other));
  }

  @Override
  public SELF isLessThanOrEqualTo(Long other) {
    return executeAssertion(() -> assertLessThanOrEqualTo(info, valueComparisonStrategy, actualValue(),
                                                          other));
  }

  @Override
  public SELF isGreaterThan(Long other) {
    return executeAssertion(() -> assertGreaterThan(info, valueComparisonStrategy, actualValue(), other));
  }

  @Override
  public SELF isGreaterThanOrEqualTo(Long other) {
    return executeAssertion(() -> assertGreaterThanOrEqualTo(info, valueComparisonStrategy, actualValue(),
                                                             other));
  }

  @Override
  public SELF isBetween(Long start, Long end) {
    return executeAssertion(() -> assertIsBetween(info, valueComparisonStrategy, actualValue(), start, end));
  }

  @Override
  public SELF isStrictlyBetween(Long start, Long end) {
    return executeAssertion(() -> assertIsStrictlyBetween(info, valueComparisonStrategy, actualValue(), start,
                                                          end));
  }

  @Override
  public SELF isCloseTo(Long expected, Offset<Long> offset) {
    return executeAssertion(() -> assertIsCloseTo(info, NumberType.LONG, actualValue(), expected, offset));
  }

  @Override
  public SELF isNotCloseTo(Long expected, Offset<Long> offset) {
    return executeAssertion(() -> assertIsNotCloseTo(info, NumberType.LONG, actualValue(), expected, offset));
  }

  @Override
  public SELF isCloseTo(Long expected, Percentage percentage) {
    return executeAssertion(() -> assertIsCloseToPercentage(info, NumberType.LONG, actualValue(), expected,
                                                            percentage));
  }

  @Override
  public SELF isNotCloseTo(Long expected, Percentage percentage) {
    return executeAssertion(() -> assertIsNotCloseToPercentage(info, NumberType.LONG, actualValue(), expected,
                                                               percentage));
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
