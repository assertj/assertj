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

import static java.lang.Math.abs;
import static org.assertj.core.error.ShouldBeEqualWithinOffset.shouldBeEqual;
import static org.assertj.core.error.ShouldBeEqualWithinPercentage.shouldBeEqualWithinPercentage;
import static org.assertj.core.error.ShouldNotBeEqualWithinOffset.shouldNotBeEqual;
import static org.assertj.core.error.ShouldNotBeEqualWithinPercentage.shouldNotBeEqualWithinPercentage;
import static org.assertj.core.internal.CommonValidations.checkNumberIsNotNull;
import static org.assertj.core.internal.CommonValidations.checkOffsetIsNotNull;
import static org.assertj.core.internal.CommonValidations.checkPercentageIsNotNull;
import static org.assertj.core.internal.ComparableAssertions.assertNotNull;

import java.math.BigDecimal;
import java.math.BigInteger;

import org.assertj.core.api.AssertionInfo;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.core.data.Offset;
import org.assertj.core.data.Percentage;
import org.assertj.core.error.AssertionErrorCreator;

/**
 * Base class of reusable assertions for numbers.
 *
 * @param <NUMBER> the number type
 * @author Drummond Dawson
 * @author Joel Costigliola
 * @author Nicolas François
 */
public class Numbers<NUMBER extends Number & Comparable<NUMBER>> {

  private final NumberType<NUMBER> numberType;
  private final ComparisonStrategy comparisonStrategy;
  final AssertionErrorCreator assertionErrorCreator = AssertionErrorCreator.instance();

  /// Creates number assertions for the given number type using the standard comparison strategy.
  ///
  /// @param numberType the number type
  public Numbers(NumberType<NUMBER> numberType) {
    this(numberType, StandardComparisonStrategy.instance());
  }

  /// Creates number assertions for the given number type using the given comparison strategy.
  ///
  /// @param numberType the number type
  /// @param comparisonStrategy the comparison strategy
  public Numbers(NumberType<NUMBER> numberType, ComparisonStrategy comparisonStrategy) {
    this.numberType = numberType;
    this.comparisonStrategy = comparisonStrategy;
  }

  /// Returns the number type these assertions operate on.
  ///
  /// @return the number type
  public NumberType<NUMBER> numberType() {
    return numberType;
  }

  /**
   * Returns zero in the supported number type.
   *
   * @return zero
   */
  protected NUMBER zero() {
    return numberType.zero();
  }

  /**
   * Returns one in the supported number type.
   *
   * @return one
   */
  protected NUMBER one() {
    return numberType.one();
  }

  /**
   * Asserts that the actual value is equal to zero.<br>
   * It does not rely on the custom comparisonStrategy (if one is set).
   * 
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is not equal to zero.
   */
  public void assertIsZero(AssertionInfo info, NUMBER actual) {
    ComparableAssertions.assertEqualByComparison(info, actual, zero());
  }

  /**
   * Asserts that the actual value is not equal to zero.<br>
   * It does not rely on the custom comparisonStrategy (if one is set).
   * 
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is equal to zero.
   */
  public void assertIsNotZero(AssertionInfo info, NUMBER actual) {
    ComparableAssertions.assertNotEqualByComparison(info, actual, zero());
  }

  /**
   * Asserts that the actual value is equal to one.<br>
   * It does not rely on the custom comparisonStrategy (if one is set).
   *
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is not equal to one.
   */
  public void assertIsOne(AssertionInfo info, NUMBER actual) {
    ComparableAssertions.assertEqualByComparison(info, actual, one());
  }

  /**
   * Asserts that the actual value is negative.
   * 
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is not negative: it is either equal to or greater than zero.
   */
  public void assertIsNegative(AssertionInfo info, NUMBER actual) {
    ComparableAssertions.assertLessThan(info, comparisonStrategy, actual, zero());
  }

  /**
   * Asserts that the actual value is positive.
   * 
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is not positive: it is either equal to or less than zero.
   */
  public void assertIsPositive(AssertionInfo info, NUMBER actual) {
    ComparableAssertions.assertGreaterThan(info, comparisonStrategy, actual, zero());
  }

  /**
   * Asserts that the actual value is not negative.
   * 
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is negative.
   */
  public void assertIsNotNegative(AssertionInfo info, NUMBER actual) {
    ComparableAssertions.assertGreaterThanOrEqualTo(info, comparisonStrategy, actual, zero());
  }

  /**
   * Asserts that the actual value is not positive.
   * 
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is positive.
   */
  public void assertIsNotPositive(AssertionInfo info, NUMBER actual) {
    ComparableAssertions.assertLessThanOrEqualTo(info, comparisonStrategy, actual, zero());
  }

  /**
   * Asserts that the actual value is in [start, end] range (start included, end included).
   * 
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @param start range start value
   * @param end range end value
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is positive.
   * @throws NullPointerException if start value is {@code null}.
   * @throws NullPointerException if end value is {@code null}.
   * @throws AssertionError if the actual value is not in [start, end] range.
   */
  public void assertIsBetween(AssertionInfo info, NUMBER actual, NUMBER start, NUMBER end) {
    ComparableAssertions.assertIsBetween(info, comparisonStrategy, actual, start, end, true, true);
  }

  /**
   * Asserts that the actual value is in ]start, end[ range (start excluded, end excluded).
   * 
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @param start the start value (exclusive), expected not to be null.
   * @param end the end value (exclusive), expected not to be null.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws NullPointerException if start value is {@code null}.
   * @throws NullPointerException if end value is {@code null}.
   * @throws AssertionError if the actual value is not in ]start, end[ range.
   */
  public void assertIsStrictlyBetween(AssertionInfo info, NUMBER actual, NUMBER start, NUMBER end) {
    ComparableAssertions.assertIsBetween(info, comparisonStrategy, actual, start, end, false, false);
  }

  /**
   * Asserts that the actual value is close to the expected one by less than the given offset.
   * <p>
   * It does not rely on the custom comparisonStrategy (if one is set) because using an offset is already a specific
   * comparison strategy.
   *
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @param expected the value to compare actual too.
   * @param offset the given positive offset.
   */
  public void assertIsCloseTo(final AssertionInfo info, final NUMBER actual, final NUMBER expected,
                              final Offset<NUMBER> offset) {
    assertNotNull(info, actual);
    checkOffsetIsNotNull(offset);
    checkNumberIsNotNull(expected);

    if (areEqual(actual, expected)) return; // handles correctly NaN comparison
    if (!offset.strict && isGreaterThan(absDiff(actual, expected), offset.value))
      throw assertionErrorCreator.assertionError(info, shouldBeEqual(actual, expected, offset, absDiff(actual, expected)));
    if (offset.strict && isGreaterThanOrEqualTo(absDiff(actual, expected), offset.value))
      throw assertionErrorCreator.assertionError(info, shouldBeEqual(actual, expected, offset, absDiff(actual, expected)));
  }

  /**
   * Asserts that the actual value is not close to the expected one by less than the given offset.
   *
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @param expected the value to compare actual too.
   * @param offset the given positive offset.
   */
  public void assertIsNotCloseTo(final AssertionInfo info, final NUMBER actual, final NUMBER expected,
                                 final Offset<NUMBER> offset) {
    assertNotNull(info, actual);
    checkOffsetIsNotNull(offset);
    checkNumberIsNotNull(expected);

    NUMBER diff = absDiff(actual, expected);

    // equal values are always too close, as for assertIsCloseTo (this matters for NaN and infinities whose diff is NaN)
    if (!areEqual(actual, expected)) {
      if (offset.strict && isGreaterThanOrEqualTo(diff, offset.value)) return;
      if (!offset.strict && isGreaterThan(diff, offset.value)) return;
    }
    throw assertionErrorCreator.assertionError(info, shouldNotBeEqual(actual, expected, offset, diff));
  }

  /**
   * Asserts that the actual value is close to the an offset expressed as an percentage value.
   *
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @param other the expected value.
   * @param percentage the given positive percentage.
   */
  public void assertIsCloseToPercentage(final AssertionInfo info, final NUMBER actual, final NUMBER other,
                                        final Percentage percentage) {
    assertNotNull(info, actual);
    checkPercentageIsNotNull(percentage);
    checkNumberIsNotNull(other);

    if (areEqual(actual, other)) return;
    if (isNanOrInfinite(actual) || isNanOrInfinite(other)) {
      double acceptableDiff = abs(percentage.value * other.doubleValue() / 100d);
      double actualDiff = absDiff(actual, other).doubleValue();
      if (actualDiff <= acceptableDiff && !Double.isNaN(actualDiff) && !Double.isInfinite(actualDiff)) return;
    } else if (exactAbsDiff(actual, other).compareTo(exactAcceptableDiff(other, percentage)) <= 0) {
      return;
    }
    throw assertionErrorCreator.assertionError(info, shouldBeEqualWithinPercentage(actual, other, percentage,
                                                                                   absDiff(actual, other)));
  }

  /**
   * Asserts that the actual value is not close to the an offset expressed as an percentage value.
   *
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @param other the expected value.
   * @param percentage the given positive percentage.
   */
  public void assertIsNotCloseToPercentage(final AssertionInfo info, final NUMBER actual, final NUMBER other,
                                           final Percentage percentage) {
    assertNotNull(info, actual);
    checkPercentageIsNotNull(percentage);
    checkNumberIsNotNull(other);

    boolean areEqual = areEqual(actual, other);
    if (!areEqual) {
      if (isNanOrInfinite(actual) || isNanOrInfinite(other)) {
        double diff = abs(percentage.value * other.doubleValue() / 100d);
        if (Double.isInfinite(diff) || !(absDiff(actual, other).doubleValue() <= diff)) return;
      } else if (exactAbsDiff(actual, other).compareTo(exactAcceptableDiff(other, percentage)) > 0) {
        return;
      }
    }
    throw assertionErrorCreator.assertionError(info, shouldNotBeEqualWithinPercentage(actual, other, percentage,
                                                                                      absDiff(actual, other)));
  }

  private static boolean isFloatingPoint(Number number) {
    return number instanceof Float || number instanceof Double;
  }

  // percentage checks are computed exactly with BigDecimal (decimal representation for float and double, as absDiff
  // does) to avoid double rounding and overflow, except for NaN and infinities which BigDecimal can't represent
  private static boolean isNanOrInfinite(Number number) {
    return isFloatingPoint(number) && !Double.isFinite(number.doubleValue());
  }

  private static BigDecimal exactAbsDiff(Number actual, Number other) {
    return toBigDecimal(actual).subtract(toBigDecimal(other)).abs();
  }

  private static BigDecimal exactAcceptableDiff(Number other, Percentage percentage) {
    return BigDecimal.valueOf(percentage.value).multiply(toBigDecimal(other)).movePointLeft(2).abs();
  }

  private static boolean isSubnormal(Number number) {
    double absValue = Math.abs(number.doubleValue());
    double minNormal = number instanceof Float ? Float.MIN_NORMAL : Double.MIN_NORMAL;
    return absValue != 0 && absValue < minNormal;
  }

  private static BigDecimal toBigDecimal(Number number) {
    if (number instanceof BigDecimal bigDecimal) return bigDecimal;
    if (number instanceof BigInteger bigInteger) return new BigDecimal(bigInteger);
    if (isFloatingPoint(number)) {
      // the shortest decimal representation of a subnormal value keeps very few significant digits (Double.MIN_VALUE
      // is 4.9E-324 and 2 * Double.MIN_VALUE is 9.9E-324), so use its exact binary value instead
      return isSubnormal(number) ? new BigDecimal(number.doubleValue()) : new BigDecimal(number.toString());
    }
    return BigDecimal.valueOf(number.longValue());
  }

  /**
   * Returns the absolute difference between two values.
   *
   * @param actual the first value
   * @param other the second value
   * @return the absolute difference
   */
  protected NUMBER absDiff(final NUMBER actual, final NUMBER other) {
    return numberType.absDiff(actual, other);
  }

  /**
   * Checks whether the first value is greater than the second.
   *
   * @param value the first value
   * @param other the second value
   * @return whether the first value is greater
   */
  protected boolean isGreaterThan(final NUMBER value, final NUMBER other) {
    return numberType.isGreaterThan(value, other);
  }

  /**
   * Checks whether one number is greater than or equal to another.
   *
   * @param value the value to compare
   * @param other the comparison target
   * @return whether {@code value} is greater than or equal to {@code other}
   */
  protected boolean isGreaterThanOrEqualTo(final NUMBER value, final NUMBER other) {
    return areEqual(value, other) || isGreaterThan(value, other);
  }

  /**
   * Checks whether two values are equal.
   *
   * @param value the first value
   * @param other the second value
   * @return whether the values are equal
   */
  protected boolean areEqual(final NUMBER value, final NUMBER other) {
    return numberType.areEqual(value, other);
  }

}
