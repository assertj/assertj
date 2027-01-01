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
 * Base class for all implementations of assertions for {@link Short}s.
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
 * @author Mikhail Mazursky
 * @author Nicolas François
 * @author Cal027
 */
public abstract class AbstractShortAssert<SELF extends AbstractShortAssert<SELF>> extends AbstractComparableAssert<SELF, Short>
    implements NumberAssert<SELF, Short> {

  /**
   * Creates a new {@link Short} assertion.
   *
   * @param actual the actual value to verify
   * @param selfType the type of the concrete assertion
   */
  protected AbstractShortAssert(Short actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /**
   * Verifies that the actual value is equal to the given one.
   * <p>
   * Example:
   * <pre><code class='java'> // assertion will pass:
   * assertThat(Short.valueOf(&quot;1&quot;)).isEqualTo((short) 1);
   *
   * // assertion will fail:
   * assertThat(Short.valueOf(&quot;-1&quot;)).isEqualTo((short) 1);</code></pre>
   *
   * @param expected the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is not equal to the given one.
   */
  public SELF isEqualTo(short expected) {
    return executeAssertion(() -> assertEqual(info, comparisonStrategy, actual, expected));
  }

  /// Verifies that the actual value is equal to the given long.
  /// If the long value is not in the `short` range, the assertion simply fails.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass:
  /// assertThat((short) 1).isEqualTo(1);
  /// assertThat((short) 1).isEqualTo(1L);
  ///
  /// // assertions will fail:
  /// assertThat((short) 1).isEqualTo(2);
  /// // 65536 is out of the short range, even though casting it to short gives 0
  /// assertThat((short) 0).isEqualTo(65536);
  /// ```
  ///
  /// @param expected the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not equal to the given one.
  /// @since 3.28.0
  public SELF isEqualTo(long expected) {
    return executeAssertion(() -> {
      if (canBeCastToShort(expected)) {
        assertEqual(info, comparisonStrategy, actual, (short) expected);
      } else {
        assertEqual(info, comparisonStrategy, actual, expected);
      }
    });
  }

  private static boolean canBeCastToShort(long value) {
    return value >= Short.MIN_VALUE && value <= Short.MAX_VALUE;
  }

  /**
   * Verifies that the actual value is not equal to the given one.
   * <p>
   * Example:
   * <pre><code class='java'> // assertion will pass:
   * assertThat(Short.valueOf((&quot;-1&quot;)).isNotEqualTo((short) 1);
   *
   * // assertion will fail:
   * assertThat(Short.valueOf(&quot;1&quot;)).isNotEqualTo((short) 1);</code></pre>
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is equal to the given one.
   */
  public SELF isNotEqualTo(short other) {
    return executeAssertion(() -> assertNotEqual(info, comparisonStrategy, actual, other));
  }

  /// Verifies that the actual value is not equal to the given long.
  /// If the long value is not in the `short` range, the assertion passes for any non-null actual value.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass:
  /// assertThat((short) 1).isNotEqualTo(2);
  /// // 65536 is out of the short range, even though casting it to short gives 0
  /// assertThat((short) 0).isNotEqualTo(65536);
  ///
  /// // assertions will fail:
  /// assertThat((short) 1).isNotEqualTo(1);
  /// assertThat((short) 1).isNotEqualTo(1L);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to the given one.
  /// @since 3.28.0
  public SELF isNotEqualTo(long other) {
    return executeAssertion(() -> {
      if (canBeCastToShort(other)) {
        assertNotEqual(info, comparisonStrategy, actual, (short) other);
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
  /// assertThat((short) 128).isSameAs((short) 128);
  ///
  /// // passes: compares the values
  /// assertThat((short) 128).isEqualTo((short) 128);
  /// ```
  ///
  /// @param expected the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual and given values do not refer to the same instance.
  /// @deprecated use [#isEqualTo(short)] to compare values.
  ///             If you really need to compare [Short] references, use [Assertions#assertThatObject(Object)].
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
  /// assertThat((short) 128).isNotSameAs((short) 128);
  ///
  /// // fails as expected: compares the values
  /// assertThat((short) 128).isNotEqualTo((short) 128);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual and given values refer to the same instance.
  /// @deprecated use [#isNotEqualTo(short)] to compare values.
  ///             If you really need to compare [Short] references, use [Assertions#assertThatObject(Object)].
  @Override
  @Deprecated
  public SELF isNotSameAs(Object other) {
    return super.isNotSameAs(other);
  }

  /** {@inheritDoc} */
  @Override
  public SELF isZero() {
    return executeAssertion(() -> assertIsZero(info, NumberType.SHORT, actual));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isNotZero() {
    return executeAssertion(() -> assertIsNotZero(info, NumberType.SHORT, actual));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isOne() {
    return executeAssertion(() -> assertIsOne(info, NumberType.SHORT, actual));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isPositive() {
    return executeAssertion(() -> assertIsPositive(info, comparisonStrategy, NumberType.SHORT, actual));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isNegative() {
    return executeAssertion(() -> assertIsNegative(info, comparisonStrategy, NumberType.SHORT, actual));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isNotNegative() {
    return executeAssertion(() -> assertIsNotNegative(info, comparisonStrategy, NumberType.SHORT, actual));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isNotPositive() {
    return executeAssertion(() -> assertIsNotPositive(info, comparisonStrategy, NumberType.SHORT, actual));
  }

  /**
   * Verifies that the actual value is even.
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass
   * assertThat((short) 12).isEven();
   * assertThat((short) -46).isEven();
   *
   * // assertions will fail
   * assertThat((short) 3).isEven();
   * assertThat((short) 15).isEven();</code></pre>
   *
   * @return this assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is not positive.
   * @since 3.17.0
   */
  public SELF isEven() {
    return executeAssertion(() -> {
      isNotNull();
      if (!NumberType.SHORT.isEven(actual)) throwAssertionError(shouldBeEven(actual));
    });
  }

  /**
   * Verifies that the actual value is odd.
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass
   * assertThat((short) 3).isOdd();
   * assertThat((short) -17).isOdd();
   *
   * // assertions will fail
   * assertThat((short) 2).isOdd();
   * assertThat((short) -24).isOdd();</code></pre>
   *
   * @return this assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is not positive.
   * @since 3.17.0
   */
  public SELF isOdd() {
    return executeAssertion(() -> {
      isNotNull();
      if (NumberType.SHORT.isEven(actual)) throwAssertionError(shouldBeOdd(actual));
    });
  }

  /**
   * Verifies that the actual value is less than the given one.
   * <p>
   * Example:
   * <pre><code class='java'> // assertion will pass:
   * assertThat(Short.valueOf(&quot;1&quot;)).isLessThan((short) 2);
   *
   * // assertion will fail:
   * assertThat(Short.valueOf(&quot;1&quot;)).isLessThan((short) 0);
   * assertThat(Short.valueOf(&quot;1&quot;)).isLessThan((short) 1);</code></pre>
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is equal to or greater than the given one.
   */
  public SELF isLessThan(short other) {
    return executeAssertion(() -> assertLessThan(info, comparisonStrategy, actual, other));
  }

  /**
   * Verifies that the actual value is less than or equal to the given one.
   * <p>
   * Example:
   * <pre><code class='java'> // assertion will pass:
   * assertThat(Short.valueOf(&quot;1&quot;)).isLessThanOrEqualTo((short) 1);
   *
   * // assertion will fail:
   * assertThat(Short.valueOf(&quot;1&quot;)).isLessThanOrEqualTo((short) 0);</code></pre>
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is greater than the given one.
   */
  public SELF isLessThanOrEqualTo(short other) {
    return executeAssertion(() -> assertLessThanOrEqualTo(info, comparisonStrategy, actual, other));
  }

  /**
   * Verifies that the actual value is greater than the given one.
   * <p>
   * Example:
   * <pre><code class='java'> // assertion will pass:
   * assertThat(Short.valueOf(&quot;1&quot;)).isGreaterThan((short) 0);
   *
   * // assertions will fail:
   * assertThat(Short.valueOf(&quot;0&quot;)).isGreaterThan((short) 1);
   * assertThat(Short.valueOf(&quot;0&quot;)).isGreaterThan((short) 0);</code></pre>
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is equal to or less than the given one.
   */
  public SELF isGreaterThan(short other) {
    return executeAssertion(() -> assertGreaterThan(info, comparisonStrategy, actual, other));
  }

  /**
   * Verifies that the actual value is greater than or equal to the given one.
   * <p>
   * Example:
   * <pre><code class='java'> // assertion will pass:
   * assertThat(Short.valueOf(&quot;1&quot;)).isGreaterThanOrEqualTo((short) 1);
   *
   * // assertion will fail:
   * assertThat(Short.valueOf(&quot;0&quot;)).isGreaterThanOrEqualTo((short) 1);</code></pre>
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is less than the given one.
   */
  public SELF isGreaterThanOrEqualTo(short other) {
    return executeAssertion(() -> assertGreaterThanOrEqualTo(info, comparisonStrategy, actual, other));
  }

  /**
   * Verifies that the actual value is in [start, end] range (start included, end included).
   *
   * <p>
   * Example:
   * <pre><code class='java'> // assertions will pass
   * assertThat((short) 1).isBetween((short) -1, (short) 2);
   * assertThat((short) 1).isBetween((short) 1, (short) 2);
   * assertThat((short) 1).isBetween((short) 0, (short) 1);
   *
   * // assertion will fail
   * assertThat((short) 1).isBetween((short) 2, (short) 3);</code></pre>
   */
  @Override
  public SELF isBetween(Short start, Short end) {
    return executeAssertion(() -> assertIsBetween(info, comparisonStrategy, actual, start, end));
  }

  /**
   * Verifies that the actual value is in ]start, end[ range (start excluded, end excluded).
   *
   * <p>
   * Example:
   * <pre><code class='java'> // assertion will pass
   * assertThat((short) 1).isStrictlyBetween((short) -1, (short) 2);
   *
   * // assertions will fail
   * assertThat((short) 1).isStrictlyBetween((short) 1, (short) 2);
   * assertThat((short) 1).isStrictlyBetween((short) 0, (short) 1);
   * assertThat((short) 1).isStrictlyBetween((short) 2, (short) 3);</code></pre>
   */
  @Override
  public SELF isStrictlyBetween(Short start, Short end) {
    return executeAssertion(() -> assertIsStrictlyBetween(info, comparisonStrategy, actual, start, end));
  }

  /**
   * Verifies that the actual number is close to the given one within the given offset value.
   * <p>
   * When <i>abs(actual - expected) == offset value</i>, the assertion:
   * <ul>
   * <li><b>succeeds</b> when using {@link Assertions#within(Short)}</li>
   * <li><b>fails</b> when using {@link Assertions#byLessThan(Short)} or {@link Offset#strictOffset(Number)}</li>
   * </ul>
   * <p>
   * <b>Breaking change</b> since 2.9.0/3.9.0: using {@link Assertions#byLessThan(Short)} implies a <b>strict</b> comparison,
   * use {@link Assertions#within(Short)} to get the old behavior.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass:
   * assertThat((short) 5).isCloseTo((short) 7, within((short) 3));
   * assertThat((short) 5).isCloseTo((short) 7, byLessThan((short) 3));
   *
   * // if difference is exactly equals to the offset, it's ok ...
   * assertThat((short) 5).isCloseTo((short) 7, within((short) 2));
   * // ... but not with byLessThan which implies a strict comparison
   * assertThat((short) 5).isCloseTo((short) 7, byLessThan((short) 2)); // FAIL
   *
   * // assertions will fail
   * assertThat((short) 5).isCloseTo((short) 7, within((short) 1));
   * assertThat((short) 5).isCloseTo((short) 7, byLessThan((short) 1));
   * assertThat((short) 5).isCloseTo((short) 7, byLessThan((short) 2));</code></pre>
   *
   * @param expected the given int to compare the actual value to.
   * @param offset the given positive offset.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws AssertionError if the actual value is not close enough to the given one.
   */
  public SELF isCloseTo(short expected, Offset<Short> offset) {
    return executeAssertion(() -> assertIsCloseTo(info, NumberType.SHORT, actual, expected, offset));
  }

  /**
   * Verifies that the actual number is not close to the given one by less than the given offset.<br>
   * <p>
   * When <i>abs(actual - expected) == offset value</i>, the assertion:
   * <ul>
   * <li><b>succeeds</b> when using {@link Assertions#byLessThan(Short)} or {@link Offset#strictOffset(Number)}</li>
   * <li><b>fails</b> when using {@link Assertions#within(Short)}</li>
   * </ul>
   * <p>
   * <b>Breaking change</b> since 2.9.0/3.9.0: using {@link Assertions#byLessThan(Short)} implies a <b>strict</b> comparison,
   * use {@link Assertions#within(Short)} to get the old behavior.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass:
   * assertThat((short) 5).isNotCloseTo((short) 7, byLessThan((short) 1));
   * assertThat((short) 5).isNotCloseTo((short) 7, within((short) 1));
   * // diff == offset but isNotCloseTo succeeds as we use byLessThan
   * assertThat((short) 5).isNotCloseTo((short) 7, byLessThan((short) 2));
   *
   * // assertions will fail
   * assertThat((short) 5).isNotCloseTo((short) 7, within((short) 2));
   * assertThat((short) 5).isNotCloseTo((short) 7, byLessThan((short) 3));</code></pre>
   *
   * @param expected the given int to compare the actual value to.
   * @param offset the given positive offset.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws AssertionError if the actual value is close to the given one.
   * @see Assertions#byLessThan(Short)
   * @since 2.6.0 / 3.6.0
   */
  public SELF isNotCloseTo(short expected, Offset<Short> offset) {
    return executeAssertion(() -> assertIsNotCloseTo(info, NumberType.SHORT, actual, expected, offset));
  }

  /**
   * Verifies that the actual number is close to the given one within the given offset value.
   * <p>
   * When <i>abs(actual - expected) == offset value</i>, the assertion:
   * <ul>
   * <li><b>succeeds</b> when using {@link Assertions#within(Short)}</li>
   * <li><b>fails</b> when using {@link Assertions#byLessThan(Short)} or {@link Offset#strictOffset(Number)}</li>
   * </ul>
   * <p>
   * <b>Breaking change</b> since 2.9.0/3.9.0: using {@link Assertions#byLessThan(Short)} implies a <b>strict</b> comparison,
   * use {@link Assertions#within(Short)} to get the old behavior.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass:
   * assertThat((short) 5).isCloseTo((short) 7, within((short) 3));
   * assertThat((short) 5).isCloseTo((short) 7, byLessThan((short) 3));
   *
   * // if difference is exactly equals to the offset, it's ok ...
   * assertThat((short) 5).isCloseTo((short) 7, within((short) 2));
   * // ... but not with byLessThan which implies a strict comparison
   * assertThat((short) 5).isCloseTo((short) 7, byLessThan((short) 2)); // FAIL
   *
   * // assertions will fail
   * assertThat((short) 5).isCloseTo((short) 7, within((short) 1));
   * assertThat((short) 5).isCloseTo((short) 7, byLessThan((short) 1));
   * assertThat((short) 5).isCloseTo((short) 7, byLessThan((short) 2));</code></pre>
   *
   * @param expected the given int to compare the actual value to.
   * @param offset the given positive offset.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws AssertionError if the actual value is not close enough to the given one.
   */
  @Override
  public SELF isCloseTo(Short expected, Offset<Short> offset) {
    return executeAssertion(() -> assertIsCloseTo(info, NumberType.SHORT, actual, expected, offset));
  }

  /**
   * Verifies that the actual number is not close to the given one by less than the given offset.<br>
   * <p>
   * When <i>abs(actual - expected) == offset value</i>, the assertion:
   * <ul>
   * <li><b>succeeds</b> when using {@link Assertions#byLessThan(Short)} or {@link Offset#strictOffset(Number)}</li>
   * <li><b>fails</b> when using {@link Assertions#within(Short)}</li>
   * </ul>
   * <p>
   * <b>Breaking change</b> since 2.9.0/3.9.0: using {@link Assertions#byLessThan(Short)} implies a <b>strict</b> comparison,
   * use {@link Assertions#within(Short)} to get the old behavior.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass:
   * assertThat((short) 5).isNotCloseTo((short) 7, byLessThan((short) 1));
   * assertThat((short) 5).isNotCloseTo((short) 7, within((short) 1));
   * // diff == offset but isNotCloseTo succeeds as we use byLessThan
   * assertThat((short) 5).isNotCloseTo((short) 7, byLessThan((short) 2));
   *
   * // assertions will fail
   * assertThat((short) 5).isNotCloseTo((short) 7, within((short) 2));
   * assertThat((short) 5).isNotCloseTo((short) 7, byLessThan((short) 3));</code></pre>
   *
   * @param expected the given int to compare the actual value to.
   * @param offset the given positive offset.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws AssertionError if the actual value is close to the given one.
   * @see Assertions#byLessThan(Short)
   * @since 2.6.0 / 3.6.0
   */
  @Override
  public SELF isNotCloseTo(Short expected, Offset<Short> offset) {
    return executeAssertion(() -> assertIsNotCloseTo(info, NumberType.SHORT, actual, expected, offset));
  }

  /**
   * Verifies that the actual number is close to the given one within the given percentage.<br>
   * If difference is equal to the percentage value, assertion is considered valid.
   * <p>
   * Example with short:
   * <pre><code class='java'> // assertions will pass:
   * assertThat((short) 11).isCloseTo(Short.valueOf(10), withinPercentage((short) 20));
   *
   * // if difference is exactly equals to the computed offset (1), it's ok
   * assertThat((short) 11).isCloseTo(Short.valueOf(10), withinPercentage((short) 10));
   *
   * // assertion will fail
   * assertThat((short) 11).isCloseTo(Short.valueOf(10), withinPercentage((short) 5));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param percentage the given positive percentage.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is not close to the given one.
   */
  @Override
  public SELF isCloseTo(Short expected, Percentage percentage) {
    return executeAssertion(() -> assertIsCloseToPercentage(info, NumberType.SHORT, actual, expected,
                                                            percentage));
  }

  /**
   * Verifies that the actual number is not close to the given one within the given percentage.<br>
   * If difference is equal to the percentage value, the assertion fails.
   * <p>
   * Example with short:
   * <pre><code class='java'> // assertion will pass:
   * assertThat((short) 11).isNotCloseTo(Short.valueOf(10), withinPercentage((short) 5));
   *
   * // assertions will fail
   * assertThat((short) 11).isNotCloseTo(Short.valueOf(10), withinPercentage((short) 10));
   * assertThat((short) 11).isNotCloseTo(Short.valueOf(10), withinPercentage((short) 20));</code></pre>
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
  public SELF isNotCloseTo(Short expected, Percentage percentage) {
    return executeAssertion(() -> assertIsNotCloseToPercentage(info, NumberType.SHORT, actual, expected,
                                                               percentage));
  }

  /**
   * Verifies that the actual number is close to the given one within the given percentage.<br>
   * If difference is equal to the percentage value, assertion is considered valid.
   * <p>
   * Example with short:
   * <pre><code class='java'> // assertions will pass:
   * assertThat((short) 11).isCloseTo((short) 10, withinPercentage((short) 20));
   *
   * // if difference is exactly equals to the computed offset (1), it's ok
   * assertThat((short) 11).isCloseTo((short) 10, withinPercentage((short) 10));
   *
   * // assertion will fail
   * assertThat((short) 11).isCloseTo((short) 10, withinPercentage((short) 5));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param percentage the given positive percentage.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is not close to the given one.
   */
  public SELF isCloseTo(short expected, Percentage percentage) {
    return executeAssertion(() -> assertIsCloseToPercentage(info, NumberType.SHORT, actual, expected,
                                                            percentage));
  }

  /**
   * Verifies that the actual number is not close to the given one within the given percentage.<br>
   * If difference is equal to the percentage value, the assertion fails.
   * <p>
   * Example with short:
   * <pre><code class='java'> // assertion will pass:
   * assertThat((short) 11).isNotCloseTo((short) 10, withinPercentage((short) 5));
   *
   * // assertions will fail
   * assertThat((short) 11).isNotCloseTo((short) 10, withinPercentage((short) 10));
   * assertThat((short) 11).isNotCloseTo((short) 10, withinPercentage((short) 20));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param percentage the given positive percentage.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is close to the given one.
   * @since 2.6.0 / 3.6.0
   */
  public SELF isNotCloseTo(short expected, Percentage percentage) {
    return executeAssertion(() -> assertIsNotCloseToPercentage(info, NumberType.SHORT, actual, expected,
                                                               percentage));
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super Short> customComparator) {
    return usingComparator(customComparator, null);
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super Short> customComparator, String customComparatorDescription) {
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    return super.usingDefaultComparator();
  }
}
