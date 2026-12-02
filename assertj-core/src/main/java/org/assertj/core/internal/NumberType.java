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

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.BinaryOperator;
import java.util.function.Predicate;

/// Supplies the type-specific operations that number assertions need: zero, one, the absolute difference between two
/// values, ordering, equality and, for whole numbers, parity.
///
/// There is one constant per supported number type.
///
/// @param <N> the number type
public final class NumberType<N extends Number & Comparable<N>> {

  /// [Byte] operations.
  public static final NumberType<Byte> BYTE = new NumberType<>((byte) 0, (byte) 1,
                                                               (actual, other) -> (byte) abs(actual - other),
                                                               (value, other) -> value > other,
                                                               Objects::equals,
                                                               number -> (number & 1) == 0);

  /// [Short] operations.
  public static final NumberType<Short> SHORT = new NumberType<>((short) 0, (short) 1,
                                                                 (actual, other) -> (short) abs(other - actual),
                                                                 (value, other) -> value > other,
                                                                 Objects::equals,
                                                                 number -> (number & 1) == 0);

  /// [Integer] operations.
  public static final NumberType<Integer> INTEGER = new NumberType<>(0, 1,
                                                                     (actual, other) -> abs(actual - other),
                                                                     (value, other) -> value > other,
                                                                     Objects::equals,
                                                                     number -> (number & 1) == 0);

  /// [Long] operations.
  public static final NumberType<Long> LONG = new NumberType<>(0L, 1L,
                                                               (actual, other) -> abs(actual - other),
                                                               (value, other) -> value > other,
                                                               Objects::equals,
                                                               number -> (number & 1L) == 0L);

  /// [BigInteger] operations.
  public static final NumberType<BigInteger> BIG_INTEGER = new NumberType<>(BigInteger.ZERO, BigInteger.ONE,
                                                                            (actual, other) -> actual.subtract(other).abs(),
                                                                            (value, other) -> value.compareTo(other) > 0,
                                                                            Objects::equals,
                                                                            null);

  /// [BigDecimal] operations.
  ///
  /// Equality is based on [BigDecimal#compareTo(BigDecimal)], so `1.0` equals `1.00`.
  public static final NumberType<BigDecimal> BIG_DECIMAL = new NumberType<>(BigDecimal.ZERO, BigDecimal.ONE,
                                                                            (actual, other) -> actual.subtract(other).abs(),
                                                                            (value, other) -> value.compareTo(other) > 0,
                                                                            NumberType::areEqualByComparison,
                                                                            null);

  /// [Float] operations.
  public static final NumberType<Float> FLOAT = new NumberType<>(0.0f, 1.0f,
                                                                 NumberType::absDiff,
                                                                 (value, other) -> value.compareTo(other) > 0,
                                                                 Objects::equals,
                                                                 null, Float.NaN);

  /// [Double] operations.
  public static final NumberType<Double> DOUBLE = new NumberType<>(0.0d, 1.0d,
                                                                   NumberType::absDiff,
                                                                   (value, other) -> value.compareTo(other) > 0,
                                                                   Objects::equals,
                                                                   null, Double.NaN);

  private final N zero;
  private final N one;
  private final BinaryOperator<N> absDiff;
  private final BiPredicate<N, N> isGreaterThan;
  private final BiPredicate<N, N> areEqual;
  private final Predicate<N> isEven;
  private final N nan;

  private NumberType(N zero, N one, BinaryOperator<N> absDiff, BiPredicate<N, N> isGreaterThan,
                     BiPredicate<N, N> areEqual, Predicate<N> isEven) {
    this(zero, one, absDiff, isGreaterThan, areEqual, isEven, null);
  }

  private NumberType(N zero, N one, BinaryOperator<N> absDiff, BiPredicate<N, N> isGreaterThan,
                     BiPredicate<N, N> areEqual, Predicate<N> isEven, N nan) {
    this.zero = zero;
    this.one = one;
    this.absDiff = absDiff;
    this.isGreaterThan = isGreaterThan;
    this.areEqual = areEqual;
    this.isEven = isEven;
    this.nan = nan;
  }

  /// Returns zero in this number type.
  ///
  /// @return zero
  public N zero() {
    return zero;
  }

  /// Returns the not-a-number value of this number type.
  ///
  /// @return the not-a-number value, `null` if this number type has none
  public N nan() {
    return nan;
  }

  /// Returns one in this number type.
  ///
  /// @return one
  public N one() {
    return one;
  }

  /// Returns the absolute difference between two values.
  ///
  /// @param actual the first value
  /// @param other the second value
  /// @return the absolute difference
  public N absDiff(N actual, N other) {
    return absDiff.apply(actual, other);
  }

  /// Checks whether the first value is greater than the second.
  ///
  /// @param value the first value
  /// @param other the second value
  /// @return whether the first value is greater
  public boolean isGreaterThan(N value, N other) {
    return isGreaterThan.test(value, other);
  }

  /// Checks whether two values are equal.
  ///
  /// @param value the first value
  /// @param other the second value
  /// @return whether the values are equal
  public boolean areEqual(N value, N other) {
    return areEqual.test(value, other);
  }

  /// Checks whether the given number is even.
  ///
  /// @param number the number to check
  /// @return whether the number is even
  /// @throws UnsupportedOperationException if this is not a whole number type with parity support
  public boolean isEven(N number) {
    if (isEven == null) throw new UnsupportedOperationException("parity is not supported for " + zero.getClass().getName());
    return isEven.test(number);
  }

  /// Returns whether the given value is `NaN` or infinite.
  ///
  /// @param value the value to check
  /// @return whether the value is `NaN` or infinite
  static boolean isNanOrInfinite(Number value) {
    double doubleValue = value.doubleValue();
    return Double.isNaN(doubleValue) || Double.isInfinite(doubleValue);
  }

  /// Returns the absolute difference between two numbers, computed with [BigDecimal] to avoid floating point errors.
  ///
  /// @param number1 the first number
  /// @param number2 the second number
  /// @return the absolute difference
  static BigDecimal absBigDecimalDiff(Number number1, Number number2) {
    BigDecimal number1AsBigDecimal = new BigDecimal(String.valueOf(number1));
    BigDecimal number2AsBigDecimal = new BigDecimal(String.valueOf(number2));
    return number1AsBigDecimal.subtract(number2AsBigDecimal).abs();
  }

  private static Float absDiff(Float actual, Float other) {
    return isNanOrInfinite(actual) || isNanOrInfinite(other)
        ? abs(actual - other)
        : abs(absBigDecimalDiff(actual, other).floatValue());
  }

  private static Double absDiff(Double actual, Double other) {
    return isNanOrInfinite(actual) || isNanOrInfinite(other)
        ? abs(actual - other)
        : abs(absBigDecimalDiff(actual, other).doubleValue());
  }

  private static boolean areEqualByComparison(BigDecimal value, BigDecimal other) {
    if (value == null) return other == null;
    if (other == null) return false;
    return value.compareTo(other) == 0;
  }

}
