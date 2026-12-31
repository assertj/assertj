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
import static java.lang.Math.absExact;
import static java.lang.Math.subtractExact;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

/// Supplies the type-specific operations that number assertions need: zero, one, the absolute difference between two
/// values, equality and, for whole numbers, parity.
///
/// There is one constant per supported number type.
///
/// @param <N> the number type
public final class NumberType<N extends Number & Comparable<N>> {

  /// [Byte] operations.
  public static final NumberType<Byte> BYTE = new NumberType<>((byte) 0, (byte) 1,
                                                               NumberType::absDiff,
                                                               Objects::equals,
                                                               number -> (number & 1) == 0);

  /// [Short] operations.
  public static final NumberType<Short> SHORT = new NumberType<>((short) 0, (short) 1,
                                                                 NumberType::absDiff,
                                                                 Objects::equals,
                                                                 number -> (number & 1) == 0);

  /// [Integer] operations.
  public static final NumberType<Integer> INTEGER = new NumberType<>(0, 1,
                                                                     NumberType::absDiff,
                                                                     Objects::equals,
                                                                     number -> (number & 1) == 0);

  /// [Long] operations.
  public static final NumberType<Long> LONG = new NumberType<>(0L, 1L,
                                                               NumberType::absDiff,
                                                               Objects::equals,
                                                               number -> (number & 1L) == 0L);

  /// [BigInteger] operations.
  public static final NumberType<BigInteger> BIG_INTEGER = new NumberType<>(BigInteger.ZERO, BigInteger.ONE,
                                                                            (actual, other) -> actual.subtract(other).abs(),
                                                                            Objects::equals,
                                                                            null);

  /// [BigDecimal] operations.
  ///
  /// Equality is based on [BigDecimal#compareTo(BigDecimal)], so `1.0` equals `1.00`.
  public static final NumberType<BigDecimal> BIG_DECIMAL = new NumberType<>(BigDecimal.ZERO, BigDecimal.ONE,
                                                                            (actual, other) -> actual.subtract(other).abs(),
                                                                            NumberType::areEqualByComparison,
                                                                            null);

  /// [Float] operations.
  public static final NumberType<Float> FLOAT = new NumberType<>(0.0f, 1.0f,
                                                                 NumberType::absDiff,
                                                                 Objects::equals,
                                                                 null, Float.NaN);

  /// [Double] operations.
  public static final NumberType<Double> DOUBLE = new NumberType<>(0.0d, 1.0d,
                                                                   NumberType::absDiff,
                                                                   Objects::equals,
                                                                   null, Double.NaN);

  private final N zero;
  private final N one;
  private final BiFunction<N, N, Number> absDiff;
  private final BiPredicate<N, N> areEqual;
  private final Predicate<N> isEven;
  private final N nan;

  private NumberType(N zero, N one, BiFunction<N, N, Number> absDiff, BiPredicate<N, N> areEqual,
                     Predicate<N> isEven) {
    this(zero, one, absDiff, areEqual, isEven, null);
  }

  private NumberType(N zero, N one, BiFunction<N, N, Number> absDiff, BiPredicate<N, N> areEqual,
                     Predicate<N> isEven, N nan) {
    this.zero = zero;
    this.one = one;
    this.absDiff = absDiff;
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
  /// The difference of two whole numbers can be too large for their type (e.g. `Integer.MAX_VALUE - Integer.MIN_VALUE`):
  /// it is then returned in a wider type ([Integer] for [Byte] and [Short], [Long] for [Integer] and [BigInteger] for
  /// [Long]) instead of overflowing.
  ///
  /// @param actual the first value
  /// @param other the second value
  /// @return the absolute difference, in this number type if it fits, in a wider type otherwise
  public Number absDiff(N actual, N other) {
    return absDiff.apply(actual, other);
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

  /// Returns whether the given number is a [Float] or a [Double].
  ///
  /// @param number the number to check
  /// @return whether the number is a floating point number
  private static boolean isFloatingPoint(Number number) {
    return number instanceof Float || number instanceof Double;
  }

  /// Returns whether the given number is a `NaN` or infinite [Float] or [Double].
  ///
  /// @param number the number to check
  /// @return whether the number is a `NaN` or infinite floating point number
  static boolean isNanOrInfinite(Number number) {
    return isFloatingPoint(number) && !Double.isFinite(number.doubleValue());
  }

  /// Converts the given number to a [BigDecimal] without losing precision.
  ///
  /// [Float] and [Double] values are converted from their decimal representation (`0.1` is `0.1`, not its binary
  /// approximation), except subnormal values which are converted from their exact binary value.
  ///
  /// @param number the number to convert, not `NaN` nor infinite
  /// @return the number as a `BigDecimal`
  static BigDecimal toBigDecimal(Number number) {
    if (number instanceof BigDecimal bigDecimal) return bigDecimal;
    if (number instanceof BigInteger bigInteger) return new BigDecimal(bigInteger);
    if (isFloatingPoint(number)) {
      // the shortest decimal representation of a subnormal value keeps very few significant digits (Double.MIN_VALUE
      // is 4.9E-324 and 2 * Double.MIN_VALUE is 9.9E-324), so use its exact binary value instead
      return isSubnormal(number) ? new BigDecimal(number.doubleValue()) : new BigDecimal(number.toString());
    }
    return BigDecimal.valueOf(number.longValue());
  }

  private static boolean isSubnormal(Number number) {
    double absValue = Math.abs(number.doubleValue());
    double minNormal = number instanceof Float ? Float.MIN_NORMAL : Double.MIN_NORMAL;
    return absValue != 0 && absValue < minNormal;
  }

  // whole number differences are computed in a wider type to avoid overflow and only narrowed back when they fit

  private static Number absDiff(Byte actual, Byte other) {
    int diff = abs(actual - other);
    if (diff <= Byte.MAX_VALUE) return (byte) diff;
    return diff;
  }

  private static Number absDiff(Short actual, Short other) {
    int diff = abs(actual - other);
    if (diff <= Short.MAX_VALUE) return (short) diff;
    return diff;
  }

  private static Number absDiff(Integer actual, Integer other) {
    long diff = abs((long) actual - other);
    if (diff <= Integer.MAX_VALUE) return (int) diff;
    return diff;
  }

  private static Number absDiff(Long actual, Long other) {
    try {
      return absExact(subtractExact(actual, other));
    } catch (ArithmeticException overflow) {
      return BigInteger.valueOf(actual).subtract(BigInteger.valueOf(other)).abs();
    }
  }

  private static Float absDiff(Float actual, Float other) {
    return isNanOrInfinite(actual) || isNanOrInfinite(other)
        ? abs(actual - other)
        : toBigDecimal(actual).subtract(toBigDecimal(other)).abs().floatValue();
  }

  private static Double absDiff(Double actual, Double other) {
    return isNanOrInfinite(actual) || isNanOrInfinite(other)
        ? abs(actual - other)
        : toBigDecimal(actual).subtract(toBigDecimal(other)).abs().doubleValue();
  }

  private static boolean areEqualByComparison(BigDecimal value, BigDecimal other) {
    if (value == null) return other == null;
    if (other == null) return false;
    return value.compareTo(other) == 0;
  }

}
