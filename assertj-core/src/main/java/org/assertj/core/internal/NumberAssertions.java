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
import static org.assertj.core.error.ShouldBeFinite.shouldBeFinite;
import static org.assertj.core.error.ShouldBeInfinite.shouldBeInfinite;
import static org.assertj.core.error.ShouldNotBeEqualWithinOffset.shouldNotBeEqual;
import static org.assertj.core.error.ShouldNotBeEqualWithinPercentage.shouldNotBeEqualWithinPercentage;
import static org.assertj.core.error.ShouldNotBeFinite.shouldNotBeFinite;
import static org.assertj.core.error.ShouldNotBeInfinite.shouldNotBeInfinite;
import static org.assertj.core.internal.CommonValidations.checkNumberIsNotNull;
import static org.assertj.core.internal.CommonValidations.checkOffsetIsNotNull;
import static org.assertj.core.internal.CommonValidations.checkPercentageIsNotNull;
import static org.assertj.core.internal.ComparableAssertions.assertNotNull;

import java.math.BigDecimal;
import java.math.BigInteger;

import org.assertj.core.api.AssertionInfo;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.data.Offset;
import org.assertj.core.data.Percentage;
import org.assertj.core.error.AssertionErrorCreator;

/// Reusable assertions for numbers.
///
/// The methods are static and stateless. Type-specific operations (zero, one, absolute difference, ordering,
/// equality, NaN) come from the given [NumberType]. Only the assertions comparing values according to the
/// assertion's comparison strategy take a [ComparisonStrategy]; zero, one, NaN and closeness checks always use the
/// number type's own arithmetic.
///
/// @author Drummond Dawson
/// @author Joel Costigliola
/// @author Nicolas François
public final class NumberAssertions {

  private static final AssertionErrorCreator ASSERTION_ERROR_CREATOR = AssertionErrorCreator.instance();

  private NumberAssertions() {}

  /// Asserts that the actual value is equal to zero.
  ///
  /// It does not rely on the custom comparison strategy (if one is set).
  ///
  /// @param <N> the number type
  /// @param info contains information about the assertion.
  /// @param numberType the number type operations.
  /// @param actual the actual value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not equal to zero.
  public static <N extends Number & Comparable<N>> void assertIsZero(AssertionInfo info, NumberType<N> numberType,
                                                                     N actual) {
    ComparableAssertions.assertEqualByComparison(info, actual, numberType.zero());
  }

  /// Asserts that the actual value is not equal to zero.
  ///
  /// It does not rely on the custom comparison strategy (if one is set).
  ///
  /// @param <N> the number type
  /// @param info contains information about the assertion.
  /// @param numberType the number type operations.
  /// @param actual the actual value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to zero.
  public static <N extends Number & Comparable<N>> void assertIsNotZero(AssertionInfo info, NumberType<N> numberType,
                                                                        N actual) {
    ComparableAssertions.assertNotEqualByComparison(info, actual, numberType.zero());
  }

  /// Asserts that the actual value is equal to one.
  ///
  /// It does not rely on the custom comparison strategy (if one is set).
  ///
  /// @param <N> the number type
  /// @param info contains information about the assertion.
  /// @param numberType the number type operations.
  /// @param actual the actual value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not equal to one.
  public static <N extends Number & Comparable<N>> void assertIsOne(AssertionInfo info, NumberType<N> numberType,
                                                                    N actual) {
    ComparableAssertions.assertEqualByComparison(info, actual, numberType.one());
  }

  /// Asserts that the actual value is negative according to the given comparison strategy.
  ///
  /// @param <N> the number type
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare actual with zero.
  /// @param numberType the number type operations.
  /// @param actual the actual value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not negative: it is either equal to or greater than zero.
  public static <N extends Number & Comparable<N>> void assertIsNegative(AssertionInfo info,
                                                                         ComparisonStrategy comparisonStrategy,
                                                                         NumberType<N> numberType, N actual) {
    ComparableAssertions.assertLessThan(info, comparisonStrategy, actual, numberType.zero());
  }

  /// Asserts that the actual value is positive according to the given comparison strategy.
  ///
  /// @param <N> the number type
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare actual with zero.
  /// @param numberType the number type operations.
  /// @param actual the actual value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not positive: it is either equal to or less than zero.
  public static <N extends Number & Comparable<N>> void assertIsPositive(AssertionInfo info,
                                                                         ComparisonStrategy comparisonStrategy,
                                                                         NumberType<N> numberType, N actual) {
    ComparableAssertions.assertGreaterThan(info, comparisonStrategy, actual, numberType.zero());
  }

  /// Asserts that the actual value is not negative according to the given comparison strategy.
  ///
  /// @param <N> the number type
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare actual with zero.
  /// @param numberType the number type operations.
  /// @param actual the actual value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is negative.
  public static <N extends Number & Comparable<N>> void assertIsNotNegative(AssertionInfo info,
                                                                            ComparisonStrategy comparisonStrategy,
                                                                            NumberType<N> numberType, N actual) {
    ComparableAssertions.assertGreaterThanOrEqualTo(info, comparisonStrategy, actual, numberType.zero());
  }

  /// Asserts that the actual value is not positive according to the given comparison strategy.
  ///
  /// @param <N> the number type
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare actual with zero.
  /// @param numberType the number type operations.
  /// @param actual the actual value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is positive.
  public static <N extends Number & Comparable<N>> void assertIsNotPositive(AssertionInfo info,
                                                                            ComparisonStrategy comparisonStrategy,
                                                                            NumberType<N> numberType, N actual) {
    ComparableAssertions.assertLessThanOrEqualTo(info, comparisonStrategy, actual, numberType.zero());
  }

  /// Asserts that the actual value is in [start, end] range (start included, end included) according to the given
  /// comparison strategy.
  ///
  /// @param <N> the number type
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare the values.
  /// @param actual the actual value.
  /// @param start the range start value.
  /// @param end the range end value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start or end value is `null`.
  /// @throws AssertionError if the actual value is not in [start, end] range.
  public static <N extends Number & Comparable<N>> void assertIsBetween(AssertionInfo info,
                                                                        ComparisonStrategy comparisonStrategy,
                                                                        N actual, N start, N end) {
    ComparableAssertions.assertIsBetween(info, comparisonStrategy, actual, start, end, true, true);
  }

  /// Asserts that the actual value is in ]start, end[ range (start excluded, end excluded) according to the given
  /// comparison strategy.
  ///
  /// @param <N> the number type
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare the values.
  /// @param actual the actual value.
  /// @param start the range start value (exclusive).
  /// @param end the range end value (exclusive).
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start or end value is `null`.
  /// @throws AssertionError if the actual value is not in ]start, end[ range.
  public static <N extends Number & Comparable<N>> void assertIsStrictlyBetween(AssertionInfo info,
                                                                                ComparisonStrategy comparisonStrategy,
                                                                                N actual, N start, N end) {
    ComparableAssertions.assertIsBetween(info, comparisonStrategy, actual, start, end, false, false);
  }

  /// Asserts that the actual value is close to the expected one by less than the given offset.
  ///
  /// It does not rely on the custom comparison strategy (if one is set) because using an offset is already a specific
  /// comparison strategy.
  ///
  /// @param <N> the number type
  /// @param info contains information about the assertion.
  /// @param numberType the number type operations.
  /// @param actual the actual value.
  /// @param expected the value to compare actual to.
  /// @param offset the given positive offset.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if the expected value or the offset is `null`.
  /// @throws AssertionError if the actual value is not close enough to the expected one.
  public static <N extends Number & Comparable<N>> void assertIsCloseTo(AssertionInfo info, NumberType<N> numberType,
                                                                        N actual, N expected, Offset<N> offset) {
    assertNotNull(info, actual);
    checkOffsetIsNotNull(offset);
    checkNumberIsNotNull(expected);

    if (numberType.areEqual(actual, expected)) return; // handles correctly NaN comparison
    N diff = numberType.absDiff(actual, expected);
    if (!offset.strict && numberType.isGreaterThan(diff, offset.value)
        || offset.strict && isGreaterThanOrEqualTo(numberType, diff, offset.value))
      throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldBeEqual(actual, expected, offset, diff));
  }

  /// Asserts that the actual value is not close to the expected one by less than the given offset.
  ///
  /// @param <N> the number type
  /// @param info contains information about the assertion.
  /// @param numberType the number type operations.
  /// @param actual the actual value.
  /// @param expected the value to compare actual to.
  /// @param offset the given positive offset.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if the expected value or the offset is `null`.
  /// @throws AssertionError if the actual value is close to the expected one.
  public static <N extends Number & Comparable<N>> void assertIsNotCloseTo(AssertionInfo info, NumberType<N> numberType,
                                                                           N actual, N expected, Offset<N> offset) {
    assertNotNull(info, actual);
    checkOffsetIsNotNull(offset);
    checkNumberIsNotNull(expected);

    N diff = numberType.absDiff(actual, expected);
    // equal values are always too close, as for assertIsCloseTo (this matters for NaN and infinities whose diff is NaN)
    if (!numberType.areEqual(actual, expected)) {
      if (offset.strict && isGreaterThanOrEqualTo(numberType, diff, offset.value)) return;
      if (!offset.strict && numberType.isGreaterThan(diff, offset.value)) return;
    }
    throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldNotBeEqual(actual, expected, offset, diff));
  }

  /// Asserts that the actual value is close to the other one by less than the given percentage of the other value.
  ///
  /// @param <N> the number type
  /// @param info contains information about the assertion.
  /// @param numberType the number type operations.
  /// @param actual the actual value.
  /// @param other the expected value.
  /// @param percentage the given positive percentage.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if the other value or the percentage is `null`.
  /// @throws AssertionError if the actual value is not close enough to the other one.
  public static <N extends Number & Comparable<N>> void assertIsCloseToPercentage(AssertionInfo info,
                                                                                  NumberType<N> numberType, N actual,
                                                                                  N other, Percentage percentage) {
    assertNotNull(info, actual);
    checkPercentageIsNotNull(percentage);
    checkNumberIsNotNull(other);

    if (numberType.areEqual(actual, other)) return;
    if (isNanOrInfinite(actual) || isNanOrInfinite(other)) {
      double acceptableDiff = abs(percentage.value * other.doubleValue() / 100d);
      double actualDiff = numberType.absDiff(actual, other).doubleValue();
      if (actualDiff <= acceptableDiff && !Double.isNaN(actualDiff) && !Double.isInfinite(actualDiff)) return;
    } else if (exactAbsDiff(actual, other).compareTo(exactAcceptableDiff(other, percentage)) <= 0) {
      return;
    }
    throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldBeEqualWithinPercentage(actual, other, percentage,
                                                                                     numberType.absDiff(actual, other)));
  }

  /// Asserts that the actual value is not close to the other one by less than the given percentage of the other value.
  ///
  /// @param <N> the number type
  /// @param info contains information about the assertion.
  /// @param numberType the number type operations.
  /// @param actual the actual value.
  /// @param other the expected value.
  /// @param percentage the given positive percentage.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if the other value or the percentage is `null`.
  /// @throws AssertionError if the actual value is close to the other one.
  public static <N extends Number & Comparable<N>> void assertIsNotCloseToPercentage(AssertionInfo info,
                                                                                     NumberType<N> numberType, N actual,
                                                                                     N other, Percentage percentage) {
    assertNotNull(info, actual);
    checkPercentageIsNotNull(percentage);
    checkNumberIsNotNull(other);

    if (!numberType.areEqual(actual, other)) {
      if (isNanOrInfinite(actual) || isNanOrInfinite(other)) {
        double diff = abs(percentage.value * other.doubleValue() / 100d);
        if (Double.isInfinite(diff) || !(numberType.absDiff(actual, other).doubleValue() <= diff)) return;
      } else if (exactAbsDiff(actual, other).compareTo(exactAcceptableDiff(other, percentage)) > 0) {
        return;
      }
    }
    throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldNotBeEqualWithinPercentage(actual, other, percentage,
                                                                                        numberType.absDiff(actual,
                                                                                                           other)));
  }

  /// Asserts that the actual value is equal to `NaN`.
  ///
  /// It does not rely on the custom comparison strategy (if one is set).
  ///
  /// @param <N> the number type, `Float` or `Double`
  /// @param info contains information about the assertion.
  /// @param numberType the number type operations, it must have a [NaN][NumberType#nan()] value.
  /// @param actual the actual value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not equal to `NaN`.
  public static <N extends Number & Comparable<N>> void assertIsNaN(AssertionInfo info, NumberType<N> numberType,
                                                                    N actual) {
    ComparableAssertions.assertEqualByComparison(info, actual, numberType.nan());
  }

  /// Asserts that the actual value is not equal to `NaN`.
  ///
  /// It does not rely on the custom comparison strategy (if one is set).
  ///
  /// @param <N> the number type, `Float` or `Double`
  /// @param info contains information about the assertion.
  /// @param numberType the number type operations, it must have a [NaN][NumberType#nan()] value.
  /// @param actual the actual value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to `NaN`.
  public static <N extends Number & Comparable<N>> void assertIsNotNaN(AssertionInfo info, NumberType<N> numberType,
                                                                       N actual) {
    ComparableAssertions.assertNotEqualByComparison(info, actual, numberType.nan());
  }

  /// Asserts that the actual value is finite.
  ///
  /// @param info contains information about the assertion.
  /// @param actual the actual `Float` or `Double` value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not finite.
  public static void assertIsFinite(AssertionInfo info, Number actual) {
    assertNotNull(info, actual);
    if (Double.isFinite(actual.doubleValue())) return;
    throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldBeFinite(actual));
  }

  /// Asserts that the actual value is not finite.
  ///
  /// @param info contains information about the assertion.
  /// @param actual the actual `Float` or `Double` value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is finite.
  public static void assertIsNotFinite(AssertionInfo info, Number actual) {
    assertNotNull(info, actual);
    if (!Double.isFinite(actual.doubleValue())) return;
    throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldNotBeFinite(actual));
  }

  /// Asserts that the actual value is infinite.
  ///
  /// @param info contains information about the assertion.
  /// @param actual the actual `Float` or `Double` value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not infinite.
  public static void assertIsInfinite(AssertionInfo info, Number actual) {
    assertNotNull(info, actual);
    if (Double.isInfinite(actual.doubleValue())) return;
    throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldBeInfinite(actual));
  }

  /// Asserts that the actual value is not infinite.
  ///
  /// @param info contains information about the assertion.
  /// @param actual the actual `Float` or `Double` value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is infinite.
  public static void assertIsNotInfinite(AssertionInfo info, Number actual) {
    assertNotNull(info, actual);
    if (!Double.isInfinite(actual.doubleValue())) return;
    throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldNotBeInfinite(actual));
  }

  private static <N extends Number & Comparable<N>> boolean isGreaterThanOrEqualTo(NumberType<N> numberType, N value,
                                                                                   N other) {
    return numberType.areEqual(value, other) || numberType.isGreaterThan(value, other);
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

}
