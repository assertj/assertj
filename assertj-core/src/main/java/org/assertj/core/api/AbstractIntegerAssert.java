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

import java.util.Comparator;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.data.Offset;
import org.assertj.core.data.Percentage;
import org.assertj.core.internal.ComparatorBasedComparisonStrategy;
import org.assertj.core.internal.Integers;
import org.assertj.core.util.VisibleForTesting;

/// Base class for all implementations of assertions for [Integer]s.
///
/// @author Drummond Dawson
/// @author Yvonne Wang
/// @author David DIDIER
/// @author Ansgar Konermann
/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Mikhail Mazursky
/// @author Nicolas François
/// @author Cal027
/// @param <SELF> the "self" type of this assertion class. Please read
///          "[Emulating 'self types' using Java Generics to simplify fluent API implementation](http://bit.ly/1IZIRcY)" for
///          more details.
public abstract class AbstractIntegerAssert<SELF extends AbstractIntegerAssert<SELF>> extends
    AbstractComparableAssert<SELF, Integer> implements NumberAssert<SELF, Integer> {

  @VisibleForTesting
  Integers integers = Integers.instance();

  protected AbstractIntegerAssert(Integer actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the actual value is equal to the given one.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass:
  /// assertThat(1).isEqualTo(1);
  /// assertThat(-1).isEqualTo(-1);
  ///
  /// // assertions will fail:
  /// assertThat(1).isEqualTo(2);
  /// assertThat(1).isEqualTo(-1);
  /// ```
  ///
  /// @param expected the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not equal to the given one.
  public SELF isEqualTo(int expected) {
    integers.assertEqual(info, actual, expected);
    return myself;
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
    if (canBeCastToInt(expected)) {
      integers.assertEqual(info, actual, (int) expected);
    } else {
      integers.assertEqual(info, actual, expected);
    }
    return myself;
  }

  private static boolean canBeCastToInt(long expected) {
    return expected <= Integer.MAX_VALUE && expected >= Integer.MIN_VALUE;
  }

  /// Verifies that the actual value is not equal to the given one.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass:
  /// assertThat(1).isNotEqualTo(2);
  /// assertThat(1).isNotEqualTo(-1);
  ///
  /// // assertion will fail:
  /// assertThat(1).isNotEqualTo(1);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to the given one.
  public SELF isNotEqualTo(int other) {
    integers.assertNotEqual(info, actual, other);
    return myself;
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
    if (canBeCastToInt(other)) {
      integers.assertNotEqual(info, actual, (int) other);
    } else {
      integers.assertNotEqual(info, actual, other);
    }
    return myself;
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

  /// {@inheritDoc}
  @Override
  public SELF isZero() {
    integers.assertIsZero(info, actual);
    return myself;
  }

  /// {@inheritDoc}
  @Override
  public SELF isNotZero() {
    integers.assertIsNotZero(info, actual);
    return myself;
  }

  /// {@inheritDoc}
  @Override
  public SELF isOne() {
    integers.assertIsOne(info, actual);
    return myself;
  }

  /// {@inheritDoc}
  @Override
  public SELF isPositive() {
    integers.assertIsPositive(info, actual);
    return myself;
  }

  /// {@inheritDoc}
  @Override
  public SELF isNegative() {
    integers.assertIsNegative(info, actual);
    return myself;
  }

  /// {@inheritDoc}
  @Override
  public SELF isNotNegative() {
    integers.assertIsNotNegative(info, actual);
    return myself;
  }

  /// {@inheritDoc}
  @Override
  public SELF isNotPositive() {
    integers.assertIsNotPositive(info, actual);
    return myself;
  }

  /// Verifies that the actual value is even.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(12).isEven();
  /// assertThat(-46).isEven();
  ///
  /// // assertions will fail
  /// assertThat(3).isEven();
  /// assertThat(15).isEven();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not even.
  /// @since 3.17.0
  public SELF isEven() {
    integers.assertIsEven(info, actual);
    return myself;
  }

  /// Verifies that the actual value is odd.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(3).isOdd();
  /// assertThat(-17).isOdd();
  ///
  /// // assertions will fail
  /// assertThat(2).isOdd();
  /// assertThat(-24).isOdd();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not odd.
  /// @since 3.17.0
  public SELF isOdd() {
    integers.assertIsOdd(info, actual);
    return myself;
  }

  /// Verifies that the actual value is less than the given one.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass:
  /// assertThat(1).isLessThan(2);
  /// assertThat(-2).isLessThan(-1);
  ///
  /// // assertions will fail:
  /// assertThat(1).isLessThan(0);
  /// assertThat(1).isLessThan(1);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to or greater than the given one.
  public SELF isLessThan(int other) {
    integers.assertLessThan(info, actual, other);
    return myself;
  }

  /// Verifies that the actual value is less than or equal to the given one.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass:
  /// assertThat(1).isLessThanOrEqualTo(2);
  /// assertThat(-1).isLessThanOrEqualTo(-2);
  /// assertThat(1).isLessThanOrEqualTo(1);
  ///
  /// // assertions will fail:
  /// assertThat(1).isLessThanOrEqualTo(2);
  /// assertThat(-1).isLessThanOrEqualTo(-2);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is greater than the given one.
  public SELF isLessThanOrEqualTo(int other) {
    integers.assertLessThanOrEqualTo(info, actual, other);
    return myself;
  }

  /// Verifies that the actual value is greater than the given one.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass:
  /// assertThat(1).isGreaterThan(0);
  /// assertThat(-1).isGreaterThan(-2);
  ///
  /// // assertions will fail:
  /// assertThat(1).isGreaterThan(2);
  /// assertThat(1).isGreaterThan(1);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to or less than the given one.
  public SELF isGreaterThan(int other) {
    integers.assertGreaterThan(info, actual, other);
    return myself;
  }

  /// Verifies that the actual value is greater than or equal to the given one.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass:
  /// assertThat(2).isGreaterThanOrEqualTo(1);
  /// assertThat(1).isGreaterThanOrEqualTo(1);
  ///
  /// // assertions will fail:
  /// assertThat(1).isGreaterThanOrEqualTo(2);
  /// assertThat(-1).isGreaterThanOrEqualTo(1);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is less than the given one.
  public SELF isGreaterThanOrEqualTo(int other) {
    integers.assertGreaterThanOrEqualTo(info, actual, other);
    return myself;
  }

  /// Verifies that the actual value is in \[start, end] range (start included, end included).
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(1).isBetween(-1, 2);
  /// assertThat(1).isBetween(1, 2);
  /// assertThat(1).isBetween(0, 1);
  ///
  /// // assertion will fail
  /// assertThat(1).isBetween(2, 3);
  /// ```
  /// 
  @Override
  public SELF isBetween(Integer start, Integer end) {
    integers.assertIsBetween(info, actual, start, end);
    return myself;
  }

  /// Verifies that the actual value is in `]start, end[` range (start excluded, end excluded).
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(1).isStrictlyBetween(-1, 2);
  ///
  /// // assertions will fail
  /// assertThat(1).isStrictlyBetween(1, 2);
  /// assertThat(1).isStrictlyBetween(0, 1);
  /// assertThat(1).isStrictlyBetween(2, 3);
  /// ```
  /// 
  @Override
  public SELF isStrictlyBetween(Integer start, Integer end) {
    integers.assertIsStrictlyBetween(info, actual, start, end);
    return myself;
  }

  /// Verifies that the actual number is close to the given one within the given offset value.
  ///
  /// When _abs(actual - expected) == offset value_, the assertion:
  ///
  /// - **succeeds** when using [Assertions#within(Integer)]
  /// - **fails** when using [Assertions#byLessThan(Integer)] or [Offset#strictOffset(Number)]
  ///
  /// **Breaking change** since 2.9.0/3.9.0: using [Assertions#byLessThan(Integer)] implies a **strict** comparison,
  /// use [Assertions#within(Integer)] to get the old behavior.
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass:
  /// assertThat(5).isCloseTo(7, within(3));
  /// assertThat(5).isCloseTo(7, byLessThan(3));
  ///
  /// // if difference is exactly equals to the offset, it's ok ...
  /// assertThat(5).isCloseTo(7, within(2));
  /// // ... but not with byLessThan which implies a strict comparison
  /// assertThat(5).isCloseTo(7, byLessThan(2)); // FAIL
  ///
  /// // assertions will fail
  /// assertThat(5).isCloseTo(7, within(1));
  /// assertThat(5).isCloseTo(7, byLessThan(1));
  /// assertThat(5).isCloseTo(7, byLessThan(2));
  /// ```
  ///
  /// @param expected the given int to compare the actual value to.
  /// @param offset the given positive offset.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws AssertionError if the actual value is not close enough to the given one.
  public SELF isCloseTo(int expected, Offset<Integer> offset) {
    integers.assertIsCloseTo(info, actual, expected, offset);
    return myself;
  }

  /// Verifies that the actual number is not close to the given one by less than the given offset.
  ///
  /// When _abs(actual - expected) == offset value_, the assertion:
  ///
  /// - **succeeds** when using [Assertions#byLessThan(Integer)] or [Offset#strictOffset(Number)]
  /// - **fails** when using [Assertions#within(Integer)]
  ///
  /// **Breaking change** since 2.9.0/3.9.0: using [Assertions#byLessThan(Integer)] implies a **strict** comparison,
  /// use [Assertions#within(Integer)] to get the old behavior.
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass:
  /// assertThat(5).isNotCloseTo(7, byLessThan(1));
  /// assertThat(5).isNotCloseTo(7, within(1));
  /// // diff == offset but isNotCloseTo succeeds as we use byLessThan
  /// assertThat(5).isNotCloseTo(7, byLessThan(2));
  ///
  /// // assertions will fail
  /// assertThat(5).isNotCloseTo(7, within(2));
  /// assertThat(5).isNotCloseTo(7, byLessThan(3));
  /// ```
  ///
  /// @param expected the given int to compare the actual value to.
  /// @param offset the given positive offset.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws AssertionError if the actual value is close to the given one.
  /// @see Assertions#byLessThan(Integer)
  /// @since 2.6.0 / 3.6.0
  public SELF isNotCloseTo(int expected, Offset<Integer> offset) {
    integers.assertIsNotCloseTo(info, actual, expected, offset);
    return myself;
  }

  /// Verifies that the actual number is close to the given one within the given offset value.
  ///
  /// When _abs(actual - expected) == offset value_, the assertion:
  ///
  /// - **succeeds** when using [Assertions#within(Integer)]
  /// - **fails** when using [Assertions#byLessThan(Integer)] or [Offset#strictOffset(Number)]
  ///
  /// **Breaking change** since 2.9.0/3.9.0: using [Assertions#byLessThan(Integer)] implies a **strict** comparison,
  /// use [Assertions#within(Integer)] to get the old behavior.
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed:
  /// assertThat(5).isCloseTo(7, within(3));
  /// assertThat(5).isCloseTo(7, byLessThan(3));
  ///
  /// // if difference is exactly equals to the offset, it's ok ...
  /// assertThat(5).isCloseTo(7, within(2));
  /// // ... but not with byLessThan which implies a strict comparison
  /// assertThat(5).isCloseTo(7, byLessThan(2)); // FAIL
  ///
  /// // assertions fail
  /// assertThat(5).isCloseTo(7, within(1));
  /// assertThat(5).isCloseTo(7, byLessThan(1));
  /// assertThat(5).isCloseTo(7, byLessThan(2));
  /// ```
  ///
  /// @param expected the given int to compare the actual value to.
  /// @param offset the given positive offset.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws AssertionError if the actual value is not close enough to the given one.
  @Override
  public SELF isCloseTo(Integer expected, Offset<Integer> offset) {
    integers.assertIsCloseTo(info, actual, expected, offset);
    return myself;
  }

  /// Verifies that the actual number is not close to the given one by less than the given offset.
  ///
  /// When _abs(actual - expected) == offset value_, the assertion:
  ///
  /// - **succeeds** when using [Assertions#byLessThan(Integer)] or [Offset#strictOffset(Number)]
  /// - **fails** when using [Assertions#within(Integer)]
  ///
  /// **Breaking change** since 2.9.0/3.9.0: using [Assertions#byLessThan(Integer)] implies a **strict** comparison,
  /// use [Assertions#within(Integer)] to get the old behavior.
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass:
  /// assertThat(5).isNotCloseTo(7, byLessThan(1));
  /// assertThat(5).isNotCloseTo(7, within(1));
  /// // diff == offset but isNotCloseTo succeeds as we use byLessThan
  /// assertThat(5).isNotCloseTo(7, byLessThan(2));
  ///
  /// // assertions will fail
  /// assertThat(5).isNotCloseTo(7, within(2));
  /// assertThat(5).isNotCloseTo(7, byLessThan(3));
  /// ```
  ///
  /// @param expected the given int to compare the actual value to.
  /// @param offset the given positive offset.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws AssertionError if the actual value is close to the given one.
  /// @see Assertions#byLessThan(Integer)
  /// @since 2.6.0 / 3.6.0
  @Override
  public SELF isNotCloseTo(Integer expected, Offset<Integer> offset) {
    integers.assertIsNotCloseTo(info, actual, expected, offset);
    return myself;
  }

  /// Verifies that the actual number is close to the given one within the given percentage.
  /// If difference is equal to the percentage value, assertion is considered valid.
  ///
  /// Example with integer:
  /// ```java
  /// // assertions will pass:
  /// assertThat(11).isCloseTo(Integer.valueOf(10), withinPercentage(20));
  ///
  /// // if difference is exactly equals to the computed offset (1), it's ok
  /// assertThat(11).isCloseTo(Integer.valueOf(10), withinPercentage(10));
  ///
  /// // assertion will fail
  /// assertThat(11).isCloseTo(Integer.valueOf(10), withinPercentage(5));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param percentage the given positive percentage.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is not equal to the given one.
  @Override
  public SELF isCloseTo(Integer expected, Percentage percentage) {
    integers.assertIsCloseToPercentage(info, actual, expected, percentage);
    return myself;
  }

  /// Verifies that the actual number is not close to the given one by the given percentage.
  /// If difference is equal to the percentage value, the assertion fails.
  ///
  /// Example with integer:
  /// ```java
  /// // assertion will pass:
  /// assertThat(11).isNotCloseTo(Integer.valueOf(10), withinPercentage(5));
  ///
  /// // assertions will fail
  /// assertThat(11).isNotCloseTo(Integer.valueOf(10), withinPercentage(10));
  /// assertThat(11).isNotCloseTo(Integer.valueOf(10), withinPercentage(20));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param percentage the given positive percentage.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is close to the given one.
  /// @since 2.6.0 / 3.6.0
  @Override
  public SELF isNotCloseTo(Integer expected, Percentage percentage) {
    integers.assertIsNotCloseToPercentage(info, actual, expected, percentage);
    return myself;
  }

  /// Verifies that the actual number is close to the given one within the given percentage.
  /// If difference is equal to the percentage value, assertion is considered valid.
  ///
  /// Example with integer:
  /// ```java
  /// // assertions will pass:
  /// assertThat(11).isCloseTo(10, withinPercentage(20));
  ///
  /// // if difference is exactly equals to the computed offset (1), it's ok
  /// assertThat(11).isCloseTo(10, withinPercentage(10));
  ///
  /// // assertion will fail
  /// assertThat(11).isCloseTo(10, withinPercentage(5));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param percentage the given positive percentage.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is not close enough to the given one.
  public SELF isCloseTo(int expected, Percentage percentage) {
    integers.assertIsCloseToPercentage(info, actual, expected, percentage);
    return myself;
  }

  /// Verifies that the actual number is not close to the given one by the given percentage.
  /// If difference is equal to the percentage value, the assertion fails.
  ///
  /// Example with integer:
  /// ```java
  /// // assertion will pass:
  /// assertThat(11).isNotCloseTo(10, withinPercentage(5));
  ///
  /// // assertions will fail
  /// assertThat(11).isNotCloseTo(10, withinPercentage(10));
  /// assertThat(11).isNotCloseTo(10, withinPercentage(20));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param percentage the given positive percentage.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given [Percentage] is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is close to the given one.
  /// @since 2.6.0 / 3.6.0
  public SELF isNotCloseTo(int expected, Percentage percentage) {
    integers.assertIsNotCloseToPercentage(info, actual, expected, percentage);
    return myself;
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super Integer> customComparator) {
    return usingComparator(customComparator, null);
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super Integer> customComparator, String customComparatorDescription) {
    integers = new Integers(new ComparatorBasedComparisonStrategy(customComparator, customComparatorDescription));
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    integers = Integers.instance();
    return super.usingDefaultComparator();
  }
}
