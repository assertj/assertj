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

import static org.assertj.core.error.ShouldBeEven.shouldBeEven;
import static org.assertj.core.error.ShouldBeOdd.shouldBeOdd;
import static org.assertj.core.internal.ComparableAssertions.assertEqual;
import static org.assertj.core.internal.ComparableAssertions.assertGreaterThan;
import static org.assertj.core.internal.ComparableAssertions.assertGreaterThanOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertIsBetween;
import static org.assertj.core.internal.ComparableAssertions.assertIsStrictlyBetween;
import static org.assertj.core.internal.ComparableAssertions.assertLessThan;
import static org.assertj.core.internal.ComparableAssertions.assertLessThanOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertNotEqual;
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

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.data.Offset;
import org.assertj.core.data.Percentage;
import org.assertj.core.internal.NumberType;

/**
 * Base class for all implementations of assertions for {@link Integer}s.
 *
 * @param <SELF> the "self" type of this assertion class. Please read &quot;<a href="https://bit.ly/1IZIRcY"
 *          target="_blank">Emulating 'self types' using Java Generics to simplify fluent API implementation</a>&quot;
 *          for more details.
 *
 * @author Drummond Dawson
 * @author Yvonne Wang
 * @author David DIDIER
 * @author Ansgar Konermann
 * @author Alex Ruiz
 * @author Joel Costigliola
 * @author Mikhail Mazursky
 * @author Nicolas François
 * @author Cal027
 */
public abstract class AbstractIntegerAssert<SELF extends AbstractIntegerAssert<SELF>> extends
    AbstractComparableAssert<SELF, Integer> implements NumberAssert<SELF, Integer> {

  /**
   * Creates a new {@link Integer} assertion.
   *
   * @param actual the actual value to verify
   * @param selfType the type of the concrete assertion
   */
  protected AbstractIntegerAssert(Integer actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /**
   * Verifies that the actual value is equal to the given one.
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(1).isEqualTo(1);
   * assertThat(-1).isEqualTo(-1);
   *
   * // assertions will fail:
   * assertThat(1).isEqualTo(2);
   * assertThat(1).isEqualTo(-1);</code></pre>
   *
   * @param expected the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is not equal to the given one.
   */
  public SELF isEqualTo(int expected) {
    return executeAssertion(() -> assertEqual(info, comparisonStrategy, actual, expected));
  }

  /// Verifies that the actual value is equal to the given long.
  /// If the long value is not in the `int` range, the assertion simply fails.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass:
  /// assertThat(1).isEqualTo(1L);
  /// assertThat(-1).isEqualTo(-1L);
  ///
  /// // assertions will fail:
  /// assertThat(1).isEqualTo(2L);
  /// assertThat(1).isEqualTo(-1L);
  /// // 4294967296L is out of the int range, even though casting it to int gives 0
  /// assertThat(0).isEqualTo(4294967296L);
  /// ```
  ///
  /// @param expected the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not equal to the given one.
  /// @since 3.10.0
  public SELF isEqualTo(long expected) {
    return executeAssertion(() -> {
      if (canBeCastToInt(expected)) {
        assertEqual(info, comparisonStrategy, actual, (int) expected);
      } else {
        assertEqual(info, comparisonStrategy, actual, expected);
      }
    });
  }

  private static boolean canBeCastToInt(long expected) {
    return expected <= Integer.MAX_VALUE && expected >= Integer.MIN_VALUE;
  }

  /**
   * Verifies that the actual value is not equal to the given one.
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(1).isNotEqualTo(2);
   * assertThat(1).isNotEqualTo(-1);
   *
   * // assertion will fail:
   * assertThat(1).isNotEqualTo(1);</code></pre>
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is equal to the given one.
   */
  public SELF isNotEqualTo(int other) {
    return executeAssertion(() -> assertNotEqual(info, comparisonStrategy, actual, other));
  }

  /// Verifies that the actual value is not equal to the given long.
  /// If the long value is not in the `int` range, the assertion passes for any non-null actual value.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass:
  /// assertThat(1).isNotEqualTo(2L);
  /// // 4294967296L is out of the int range, even though casting it to int gives 0
  /// assertThat(0).isNotEqualTo(4294967296L);
  ///
  /// // assertion will fail:
  /// assertThat(1).isNotEqualTo(1L);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to the given one.
  /// @since 3.28.0
  public SELF isNotEqualTo(long other) {
    return executeAssertion(() -> {
      if (canBeCastToInt(other)) {
        assertNotEqual(info, comparisonStrategy, actual, (int) other);
      } else {
        assertNotEqual(info, comparisonStrategy, actual, other);
      }
    });
  }

  /// Verifies that the actual value is the same instance as the given one, comparing **references** and not values.
  ///
  /// Primitive values are boxed before being compared.
  /// Boxing the same value twice is only guaranteed to give the same instance for values between -128 and 127,
  /// so the result depends on the value under test.
  ///
  /// Example:
  /// ```java
  /// // fails: same value but different references
  /// assertThat(128).isSameAs(128);
  ///
  /// // passes: compares the values
  /// assertThat(128).isEqualTo(128);
  /// ```
  ///
  /// @param expected the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual and given values do not refer to the same instance.
  /// @deprecated use [#isEqualTo(int)] to compare values.
  ///             If you really need to compare [Integer] references, use [Assertions#assertThatObject(Object)].
  @Override
  @Deprecated
  public SELF isSameAs(Object expected) {
    return super.isSameAs(expected);
  }

  /// Verifies that the actual value is not the same instance as the given one, comparing **references** and not values.
  ///
  /// Primitive values are boxed before being compared.
  /// Boxing the same value twice is only guaranteed to give the same instance for values between -128 and 127,
  /// so the result depends on the value under test.
  ///
  /// Example:
  /// ```java
  /// // passes although the values are equal: different references
  /// assertThat(128).isNotSameAs(128);
  ///
  /// // fails as expected: compares the values
  /// assertThat(128).isNotEqualTo(128);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual and given values refer to the same instance.
  /// @deprecated use [#isNotEqualTo(int)] to compare values.
  ///             If you really need to compare [Integer] references, use [Assertions#assertThatObject(Object)].
  @Override
  @Deprecated
  public SELF isNotSameAs(Object other) {
    return super.isNotSameAs(other);
  }

  /** {@inheritDoc} */
  @Override
  public SELF isZero() {
    return executeAssertion(() -> assertIsZero(info, NumberType.INTEGER, actual));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isNotZero() {
    return executeAssertion(() -> assertIsNotZero(info, NumberType.INTEGER, actual));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isOne() {
    return executeAssertion(() -> assertIsOne(info, NumberType.INTEGER, actual));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isPositive() {
    return executeAssertion(() -> assertIsPositive(info, comparisonStrategy, NumberType.INTEGER, actual));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isNegative() {
    return executeAssertion(() -> assertIsNegative(info, comparisonStrategy, NumberType.INTEGER, actual));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isNotNegative() {
    return executeAssertion(() -> assertIsNotNegative(info, comparisonStrategy, NumberType.INTEGER, actual));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isNotPositive() {
    return executeAssertion(() -> assertIsNotPositive(info, comparisonStrategy, NumberType.INTEGER, actual));
  }

  /**
   * Verifies that the actual value is even.
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass
   * assertThat(12).isEven();
   * assertThat(-46).isEven();
   *
   * // assertions will fail
   * assertThat(3).isEven();
   * assertThat(15).isEven();</code></pre>
   *
   * @return this assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is not even.
   * @since 3.17.0
   */
  public SELF isEven() {
    return executeAssertion(() -> {
      isNotNull();
      if (!NumberType.INTEGER.isEven(actual)) throwAssertionError(shouldBeEven(actual));
    });
  }

  /**
   * Verifies that the actual value is odd.
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass
   * assertThat(3).isOdd();
   * assertThat(-17).isOdd();
   *
   * // assertions will fail
   * assertThat(2).isOdd();
   * assertThat(-24).isOdd();</code></pre>
   *
   * @return this assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is not odd.
   * @since 3.17.0
   */
  public SELF isOdd() {
    return executeAssertion(() -> {
      isNotNull();
      if (NumberType.INTEGER.isEven(actual)) throwAssertionError(shouldBeOdd(actual));
    });
  }

  /**
   * Verifies that the actual value is less than the given one.
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(1).isLessThan(2);
   * assertThat(-2).isLessThan(-1);
   *
   * // assertions will fail:
   * assertThat(1).isLessThan(0);
   * assertThat(1).isLessThan(1);</code></pre>
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is equal to or greater than the given one.
   */
  public SELF isLessThan(int other) {
    return executeAssertion(() -> assertLessThan(info, comparisonStrategy, actual, other));
  }

  /**
   * Verifies that the actual value is less than or equal to the given one.
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(1).isLessThanOrEqualTo(2);
   * assertThat(-1).isLessThanOrEqualTo(-2);
   * assertThat(1).isLessThanOrEqualTo(1);
   *
   * // assertions will fail:
   * assertThat(1).isLessThanOrEqualTo(2);
   * assertThat(-1).isLessThanOrEqualTo(-2);</code></pre>
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is greater than the given one.
   */
  public SELF isLessThanOrEqualTo(int other) {
    return executeAssertion(() -> assertLessThanOrEqualTo(info, comparisonStrategy, actual, other));
  }

  /**
   * Verifies that the actual value is greater than the given one.
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(1).isGreaterThan(0);
   * assertThat(-1).isGreaterThan(-2);
   *
   * // assertions will fail:
   * assertThat(1).isGreaterThan(2);
   * assertThat(1).isGreaterThan(1);</code></pre>
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is equal to or less than the given one.
   */
  public SELF isGreaterThan(int other) {
    return executeAssertion(() -> assertGreaterThan(info, comparisonStrategy, actual, other));
  }

  /**
   * Verifies that the actual value is greater than or equal to the given one.
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(2).isGreaterThanOrEqualTo(1);
   * assertThat(1).isGreaterThanOrEqualTo(1);
   *
   * // assertions will fail:
   * assertThat(1).isGreaterThanOrEqualTo(2);
   * assertThat(-1).isGreaterThanOrEqualTo(1);</code></pre>
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is less than the given one.
   */
  public SELF isGreaterThanOrEqualTo(int other) {
    return executeAssertion(() -> assertGreaterThanOrEqualTo(info, comparisonStrategy, actual, other));
  }

  /**
   * Verifies that the actual value is in [start, end] range (start included, end included).
   *
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass
   * assertThat(1).isBetween(-1, 2);
   * assertThat(1).isBetween(1, 2);
   * assertThat(1).isBetween(0, 1);
   *
   * // assertion will fail
   * assertThat(1).isBetween(2, 3);</code></pre>
   */
  @Override
  public SELF isBetween(Integer start, Integer end) {
    return executeAssertion(() -> assertIsBetween(info, comparisonStrategy, actual, start, end));
  }

  /**
   * Verifies that the actual value is in ]start, end[ range (start excluded, end excluded).
   *
   * <p>
   * Example:
   * <pre><code class='java'> // assertion will pass
   * assertThat(1).isStrictlyBetween(-1, 2);
   *
   * // assertions will fail
   * assertThat(1).isStrictlyBetween(1, 2);
   * assertThat(1).isStrictlyBetween(0, 1);
   * assertThat(1).isStrictlyBetween(2, 3);</code></pre>
   */
  @Override
  public SELF isStrictlyBetween(Integer start, Integer end) {
    return executeAssertion(() -> assertIsStrictlyBetween(info, comparisonStrategy, actual, start, end));
  }

  /**
   * Verifies that the actual number is close to the given one within the given offset value.
   * <p>
   * When <i>abs(actual - expected) == offset value</i>, the assertion:
   * <ul>
   * <li><b>succeeds</b> when using {@link Assertions#within(Integer)}</li>
   * <li><b>fails</b> when using {@link Assertions#byLessThan(Integer)} or {@link Offset#strictOffset(Number)}</li>
   * </ul>
   * <p>
   * <b>Breaking change</b> since 2.9.0/3.9.0: using {@link Assertions#byLessThan(Integer)} implies a <b>strict</b> comparison,
   * use {@link Assertions#within(Integer)} to get the old behavior.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(5).isCloseTo(7, within(3));
   * assertThat(5).isCloseTo(7, byLessThan(3));
   *
   * // if difference is exactly equals to the offset, it's ok ...
   * assertThat(5).isCloseTo(7, within(2));
   * // ... but not with byLessThan which implies a strict comparison
   * assertThat(5).isCloseTo(7, byLessThan(2)); // FAIL
   *
   * // assertions will fail
   * assertThat(5).isCloseTo(7, within(1));
   * assertThat(5).isCloseTo(7, byLessThan(1));
   * assertThat(5).isCloseTo(7, byLessThan(2));</code></pre>
   *
   * @param expected the given int to compare the actual value to.
   * @param offset the given positive offset.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws AssertionError if the actual value is not close enough to the given one.
   */
  public SELF isCloseTo(int expected, Offset<Integer> offset) {
    return executeAssertion(() -> assertIsCloseTo(info, NumberType.INTEGER, actual, expected, offset));
  }

  /**
   * Verifies that the actual number is not close to the given one by less than the given offset.<br>
   * <p>
   * When <i>abs(actual - expected) == offset value</i>, the assertion:
   * <ul>
   * <li><b>succeeds</b> when using {@link Assertions#byLessThan(Integer)} or {@link Offset#strictOffset(Number)}</li>
   * <li><b>fails</b> when using {@link Assertions#within(Integer)}</li>
   * </ul>
   * <p>
   * <b>Breaking change</b> since 2.9.0/3.9.0: using {@link Assertions#byLessThan(Integer)} implies a <b>strict</b> comparison,
   * use {@link Assertions#within(Integer)} to get the old behavior.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(5).isNotCloseTo(7, byLessThan(1));
   * assertThat(5).isNotCloseTo(7, within(1));
   * // diff == offset but isNotCloseTo succeeds as we use byLessThan
   * assertThat(5).isNotCloseTo(7, byLessThan(2));
   *
   * // assertions will fail
   * assertThat(5).isNotCloseTo(7, within(2));
   * assertThat(5).isNotCloseTo(7, byLessThan(3));</code></pre>
   *
   * @param expected the given int to compare the actual value to.
   * @param offset the given positive offset.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws AssertionError if the actual value is close to the given one.
   * @see Assertions#byLessThan(Integer)
   * @since 2.6.0 / 3.6.0
   */
  public SELF isNotCloseTo(int expected, Offset<Integer> offset) {
    return executeAssertion(() -> assertIsNotCloseTo(info, NumberType.INTEGER, actual, expected, offset));
  }

  /**
   * Verifies that the actual number is close to the given one within the given offset value.
   * <p>
   * When <i>abs(actual - expected) == offset value</i>, the assertion:
   * <ul>
   * <li><b>succeeds</b> when using {@link Assertions#within(Integer)}</li>
   * <li><b>fails</b> when using {@link Assertions#byLessThan(Integer)} or {@link Offset#strictOffset(Number)}</li>
   * </ul>
   * <p>
   * <b>Breaking change</b> since 2.9.0/3.9.0: using {@link Assertions#byLessThan(Integer)} implies a <b>strict</b> comparison,
   * use {@link Assertions#within(Integer)} to get the old behavior.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions succeed:
   * assertThat(5).isCloseTo(7, within(3));
   * assertThat(5).isCloseTo(7, byLessThan(3));
   *
   * // if difference is exactly equals to the offset, it's ok ...
   * assertThat(5).isCloseTo(7, within(2));
   * // ... but not with byLessThan which implies a strict comparison
   * assertThat(5).isCloseTo(7, byLessThan(2)); // FAIL
   *
   * // assertions fail
   * assertThat(5).isCloseTo(7, within(1));
   * assertThat(5).isCloseTo(7, byLessThan(1));
   * assertThat(5).isCloseTo(7, byLessThan(2));</code></pre>
   *
   * @param expected the given int to compare the actual value to.
   * @param offset the given positive offset.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws AssertionError if the actual value is not close enough to the given one.
   */
  @Override
  public SELF isCloseTo(Integer expected, Offset<Integer> offset) {
    return executeAssertion(() -> assertIsCloseTo(info, NumberType.INTEGER, actual, expected, offset));
  }

  /**
   * Verifies that the actual number is not close to the given one by less than the given offset.<br>
   * <p>
   * When <i>abs(actual - expected) == offset value</i>, the assertion:
   * <ul>
   * <li><b>succeeds</b> when using {@link Assertions#byLessThan(Integer)} or {@link Offset#strictOffset(Number)}</li>
   * <li><b>fails</b> when using {@link Assertions#within(Integer)}</li>
   * </ul>
   * <p>
   * <b>Breaking change</b> since 2.9.0/3.9.0: using {@link Assertions#byLessThan(Integer)} implies a <b>strict</b> comparison,
   * use {@link Assertions#within(Integer)} to get the old behavior.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(5).isNotCloseTo(7, byLessThan(1));
   * assertThat(5).isNotCloseTo(7, within(1));
   * // diff == offset but isNotCloseTo succeeds as we use byLessThan
   * assertThat(5).isNotCloseTo(7, byLessThan(2));
   *
   * // assertions will fail
   * assertThat(5).isNotCloseTo(7, within(2));
   * assertThat(5).isNotCloseTo(7, byLessThan(3));</code></pre>
   *
   * @param expected the given int to compare the actual value to.
   * @param offset the given positive offset.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws AssertionError if the actual value is close to the given one.
   * @see Assertions#byLessThan(Integer)
   * @since 2.6.0 / 3.6.0
   */
  @Override
  public SELF isNotCloseTo(Integer expected, Offset<Integer> offset) {
    return executeAssertion(() -> assertIsNotCloseTo(info, NumberType.INTEGER, actual, expected, offset));
  }

  /**
   * Verifies that the actual number is close to the given one within the given percentage.<br>
   * If difference is equal to the percentage value, assertion is considered valid.
   * <p>
   * Example with integer:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(11).isCloseTo(Integer.valueOf(10), withinPercentage(20));
   *
   * // if difference is exactly equals to the computed offset (1), it's ok
   * assertThat(11).isCloseTo(Integer.valueOf(10), withinPercentage(10));
   *
   * // assertion will fail
   * assertThat(11).isCloseTo(Integer.valueOf(10), withinPercentage(5));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param percentage the given positive percentage.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is not equal to the given one.
   */
  @Override
  public SELF isCloseTo(Integer expected, Percentage percentage) {
    return executeAssertion(() -> assertIsCloseToPercentage(info, NumberType.INTEGER, actual, expected,
                                                            percentage));
  }

  /**
   * Verifies that the actual number is not close to the given one by the given percentage.<br>
   * If difference is equal to the percentage value, the assertion fails.
   * <p>
   * Example with integer:
   * <pre><code class='java'> // assertion will pass:
   * assertThat(11).isNotCloseTo(Integer.valueOf(10), withinPercentage(5));
   *
   * // assertions will fail
   * assertThat(11).isNotCloseTo(Integer.valueOf(10), withinPercentage(10));
   * assertThat(11).isNotCloseTo(Integer.valueOf(10), withinPercentage(20));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param percentage the given positive percentage.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is close to the given one.
   * @since 2.6.0 / 3.6.0
   */
  @Override
  public SELF isNotCloseTo(Integer expected, Percentage percentage) {
    return executeAssertion(() -> assertIsNotCloseToPercentage(info, NumberType.INTEGER, actual, expected,
                                                               percentage));
  }

  /**
   * Verifies that the actual number is close to the given one within the given percentage.<br>
   * If difference is equal to the percentage value, assertion is considered valid.
   * <p>
   * Example with integer:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(11).isCloseTo(10, withinPercentage(20));
   *
   * // if difference is exactly equals to the computed offset (1), it's ok
   * assertThat(11).isCloseTo(10, withinPercentage(10));
   *
   * // assertion will fail
   * assertThat(11).isCloseTo(10, withinPercentage(5));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param percentage the given positive percentage.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is not close enough to the given one.
   */
  public SELF isCloseTo(int expected, Percentage percentage) {
    return executeAssertion(() -> assertIsCloseToPercentage(info, NumberType.INTEGER, actual, expected,
                                                            percentage));
  }

  /**
   * Verifies that the actual number is not close to the given one by the given percentage.<br>
   * If difference is equal to the percentage value, the assertion fails.
   * <p>
   * Example with integer:
   * <pre><code class='java'> // assertion will pass:
   * assertThat(11).isNotCloseTo(10, withinPercentage(5));
   *
   * // assertions will fail
   * assertThat(11).isNotCloseTo(10, withinPercentage(10));
   * assertThat(11).isNotCloseTo(10, withinPercentage(20));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param percentage the given positive percentage.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given {@link Percentage} is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is close to the given one.
   * @since 2.6.0 / 3.6.0
   */
  public SELF isNotCloseTo(int expected, Percentage percentage) {
    return executeAssertion(() -> assertIsNotCloseToPercentage(info, NumberType.INTEGER, actual, expected,
                                                               percentage));
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super Integer> customComparator) {
    return usingComparator(customComparator, null);
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super Integer> customComparator, String customComparatorDescription) {
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    return super.usingDefaultComparator();
  }
}
