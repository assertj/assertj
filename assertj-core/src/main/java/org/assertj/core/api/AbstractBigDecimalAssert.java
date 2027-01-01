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

import static org.assertj.core.error.ShouldHaveScale.shouldHaveScale;
import static org.assertj.core.internal.ComparableAssertions.assertIsBetween;
import static org.assertj.core.internal.ComparableAssertions.assertIsStrictlyBetween;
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

import java.math.BigDecimal;
import java.util.Comparator;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.data.Offset;
import org.assertj.core.data.Percentage;
import org.assertj.core.internal.NumberType;

/// Base class for all implementations of assertions for [BigDecimal]s.
///
/// @author Drummond Dawson
/// @author David DIDIER
/// @author Ted M. Young
/// @author Yvonne Wang
/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Mikhail Mazursky
/// @author chanwon lee
/// @param <SELF> the "self" type of this assertion class. Please read
///          "[Emulating 'self types' using Java Generics to simplify fluent API implementation](https://bit.ly/1IZIRcY)" for
///          more details.
public abstract class AbstractBigDecimalAssert<SELF extends AbstractBigDecimalAssert<SELF>> extends
    AbstractComparableAssert<SELF, BigDecimal> implements NumberAssert<SELF, BigDecimal> {

  /// Creates a new [BigDecimal] assertion.
  ///
  /// @param actual the actual value to verify
  /// @param selfType the type of the concrete assertion
  protected AbstractBigDecimalAssert(BigDecimal actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// {@inheritDoc}
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(BigDecimal.ZERO).isZero();
  ///
  /// // assertion will fail
  /// assertThat(new BigDecimal("8.00")).isZero();
  /// ```
  /// 
  @Override
  public SELF isZero() {
    return executeAssertion(() -> assertIsZero(info, NumberType.BIG_DECIMAL, actual));
  }

  /// {@inheritDoc}
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new BigDecimal("8.00")).isNotZero();
  ///
  /// // assertion will fail
  /// assertThat(BigDecimal.ZERO).isNotZero();
  /// ```
  /// 
  @Override
  public SELF isNotZero() {
    return executeAssertion(() -> assertIsNotZero(info, NumberType.BIG_DECIMAL, actual));
  }

  /// {@inheritDoc}
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(BigDecimal.ONE).isOne();
  ///
  /// // assertion will fail
  /// assertThat(new BigDecimal("8.00")).isOne();
  /// ```
  /// 
  @Override
  public SELF isOne() {
    return executeAssertion(() -> assertIsOne(info, NumberType.BIG_DECIMAL, actual));
  }

  /// {@inheritDoc}
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new BigDecimal("8.0")).isPositive();
  ///
  /// // assertion will fail
  /// assertThat(new BigDecimal("-8.0")).isPositive();
  /// ```
  /// 
  @Override
  public SELF isPositive() {
    return executeAssertion(() -> assertIsPositive(info, comparisonStrategy, NumberType.BIG_DECIMAL, actual));
  }

  /// {@inheritDoc}
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new BigDecimal("-8.0")).isNegative();
  ///
  /// // assertion will fail
  /// assertThat(new BigDecimal("8.0")).isNegative();
  /// ```
  /// 
  @Override
  public SELF isNegative() {
    return executeAssertion(() -> assertIsNegative(info, comparisonStrategy, NumberType.BIG_DECIMAL, actual));
  }

  /// {@inheritDoc}
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new BigDecimal("-8.0")).isNotPositive();
  ///
  /// // assertion will fail
  /// assertThat(new BigDecimal("8.0")).isNotPositive();
  /// ```
  /// 
  @Override
  public SELF isNotPositive() {
    return executeAssertion(() -> assertIsNotPositive(info, comparisonStrategy, NumberType.BIG_DECIMAL, actual));
  }

  /// {@inheritDoc}
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new BigDecimal("8.0")).isNotNegative();
  ///
  /// // assertion will fail
  /// assertThat(new BigDecimal("-8.0")).isNotNegative();
  /// ```
  /// 
  @Override
  public SELF isNotNegative() {
    return executeAssertion(() -> assertIsNotNegative(info, comparisonStrategy, NumberType.BIG_DECIMAL, actual));
  }

  /// Verifies that the actual value is in \[start, end] range (start and end included).
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new BigDecimal("8.0")).isBetween(new BigDecimal("7.0"), new BigDecimal("9.0"));
  /// assertThat(new BigDecimal("8.00")).isBetween(new BigDecimal("7.0"), new BigDecimal("9.0"));
  /// assertThat(new BigDecimal("8.0")).isBetween(new BigDecimal("8.0"), new BigDecimal("9.0"));
  /// assertThat(new BigDecimal("8.0")).isBetween(new BigDecimal("7.0"), new BigDecimal("8.0"));
  /// // comparison is performed without scale consideration:
  /// assertThat(new BigDecimal("8.0")).isBetween(new BigDecimal("8.0"), new BigDecimal("8.00"));
  ///
  /// // assertion will fail
  /// assertThat(new BigDecimal("8.0")).isBetween(new BigDecimal("6.0"), new BigDecimal("7.0"));
  /// ```
  ///
  /// Note that comparison of [BigDecimal] is done by value without scale consideration, i.e 2.0 and 2.00 are
  /// considered equal in value unlike [BigDecimal#equals(Object)].
  @Override
  public SELF isBetween(BigDecimal start, BigDecimal end) {
    return executeAssertion(() -> assertIsBetween(info, comparisonStrategy, actual, start, end));
  }

  /// Verifies that the actual value is in `]start, end[` range (start excluded, end excluded).
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new BigDecimal("8.0")).isStrictlyBetween(new BigDecimal("7.0"), new BigDecimal("9.0"));
  ///
  /// // assertions will fail
  /// assertThat(new BigDecimal("8.0")).isStrictlyBetween(new BigDecimal("8.0"), new BigDecimal("9.0"));
  /// assertThat(new BigDecimal("8.0")).isStrictlyBetween(new BigDecimal("7.0"), new BigDecimal("8.0"));
  /// ```
  /// 
  @Override
  public SELF isStrictlyBetween(BigDecimal start, BigDecimal end) {
    return executeAssertion(() -> assertIsStrictlyBetween(info, comparisonStrategy, actual, start, end));
  }

  /// Same as [isEqualTo(BigDecimal)][AbstractAssert#isEqualTo(Object)] but takes care of converting given String to
  /// [BigDecimal] for you.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new BigDecimal("8.0")).isEqualTo("8.0");
  ///
  /// // assertion will fail because 8.00 is not equals to 8.0
  /// assertThat(new BigDecimal("8.00")).isEqualTo("8.0");
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @return `this` assertion object.
  public SELF isEqualTo(String expected) {
    return isEqualTo(new BigDecimal(expected));
  }

  /// Same as [isNotEqualTo(BigDecimal)][AbstractAssert#isNotEqualTo(Object)] but takes care of converting given String
  /// to
  /// [BigDecimal] for you.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new BigDecimal("8.0")).isNotEqualTo("2.0");
  ///
  /// // assertion will fail
  /// assertThat(new BigDecimal("8.0")).isNotEqualTo("8.0");
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @return `this` assertion object.
  /// @since 4.0.0
  public SELF isNotEqualTo(String expected) {
    return isNotEqualTo(new BigDecimal(expected));
  }

  /// Same as [isEqualByComparingTo(BigDecimal)][AbstractComparableAssert#isEqualByComparingTo(Comparable)] but
  /// takes care of converting given String to [BigDecimal].
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new BigDecimal("8.0")).isEqualByComparingTo("8.0");
  /// // assertion will pass because 8.0 is equals to 8.00 using BigDecimal#compareTo(BigDecimal)
  /// assertThat(new BigDecimal("8.0")).isEqualByComparingTo("8.00");
  ///
  /// // assertion will fail
  /// assertThat(new BigDecimal("8.0")).isEqualByComparingTo("2.0");
  /// ```
  ///
  /// @param expected the expected [BigDecimal] passed as a String
  /// @return `this` assertion object.
  public SELF isEqualByComparingTo(String expected) {
    return isEqualByComparingTo(new BigDecimal(expected));
  }

  /// Same as [isNotEqualByComparingTo(BigDecimal)][AbstractComparableAssert#isNotEqualByComparingTo(Comparable)] but
  /// takes care of converting given String to [BigDecimal].
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new BigDecimal("8.0")).isNotEqualByComparingTo("7.99");
  ///
  /// // assertion will fail
  /// assertThat(new BigDecimal("8.0")).isNotEqualByComparingTo("8.00");
  /// ```
  ///
  /// @param notExpected the [BigDecimal] value passed as a String not to expect.
  /// @return `this` assertion object.
  public SELF isNotEqualByComparingTo(String notExpected) {
    return isNotEqualByComparingTo(new BigDecimal(notExpected));
  }

  /// Verifies the BigDecimal under test has the given scale.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new BigDecimal("8.00")).hasScaleOf(2);
  /// assertThat(new BigDecimal("8.00").setScale(4)).hasScaleOf(4);
  ///
  /// // assertion will fail
  /// assertThat(new BigDecimal("8.00")).hasScaleOf(3);
  /// assertThat(new BigDecimal("8.00").setScale(4)).hasScaleOf(2);
  /// ```
  ///
  /// @param expectedScale the expected scale value.
  /// @return `this` assertion object.
  public SELF hasScaleOf(int expectedScale) {
    return executeAssertion(() -> {
      isNotNull();
      if (actual.scale() != expectedScale) throwAssertionError(shouldHaveScale(actual, expectedScale));
    });
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super BigDecimal> customComparator) {
    return usingComparator(customComparator, null);
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super BigDecimal> customComparator, String customComparatorDescription) {
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    return super.usingDefaultComparator();
  }

  /// Verifies that the actual number is close to the given one within the given offset value.
  ///
  /// When _abs(actual - expected) == offset value_, the assertion:
  ///
  /// - **succeeds** when using [Assertions#within(BigDecimal)] or [Offset#offset(Number)]
  /// - **fails** when using [Assertions#byLessThan(BigDecimal)] or [Offset#strictOffset(Number)]
  ///
  /// **Breaking change** since 2.9.0/3.9.0: using [Assertions#byLessThan(BigDecimal)] implies a **strict** comparison,
  /// use [Assertions#within(BigDecimal)] to get the old behavior.
  ///
  /// Examples:
  /// ```java
  /// BigDecimal eightDotOne = new BigDecimal("8.1");
  /// final BigDecimal eight = new BigDecimal("8.0");
  ///
  /// // assertions succeed
  /// assertThat(eightDotOne).isCloseTo(eight, within(new BigDecimal("0.2")));
  /// assertThat(eightDotOne).isCloseTo(eight, byLessThan(new BigDecimal("0.2"))); // strict
  ///
  /// // assertions succeed when the difference == offset value ...
  /// assertThat(eightDotOne).isCloseTo(eight, within(new BigDecimal("0.1")));
  /// // ... except when using byLessThan which implies a strict comparison
  /// assertThat(eightDotOne).isCloseTo(eight, byLessThan(new BigDecimal("0.1"))); // strict => fail
  ///
  /// // this assertion also fails
  /// assertThat(eightDotOne).isCloseTo(eight, within(new BigDecimal("0.001")));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param offset the given positive offset.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is not close to the given one.
  @Override
  public SELF isCloseTo(final BigDecimal expected, final Offset<BigDecimal> offset) {
    return executeAssertion(() -> assertIsCloseTo(info, NumberType.BIG_DECIMAL, actual, expected, offset));
  }

  /// Verifies that the actual number is not close to the given one by less than the given offset.
  ///
  /// When _abs(actual - expected) == offset value_, the assertion:
  ///
  /// - **succeeds** when using [Assertions#byLessThan(BigDecimal)] or [Offset#strictOffset(Number)]
  /// - **fails** when using [Assertions#within(BigDecimal)] or [Offset#offset(Number)]
  ///
  /// **Breaking change** since 2.9.0/3.9.0: using [Assertions#byLessThan(BigDecimal)] implies a **strict** comparison,
  /// use [Assertions#within(BigDecimal)] to get the old behavior.
  ///
  /// Example:
  /// ```java
  /// BigDecimal eightDotOne = new BigDecimal("8.1");
  /// final BigDecimal eight = new BigDecimal("8.0");
  ///
  /// // assertions succeed
  /// assertThat(eightDotOne).isNotCloseTo(eight, byLessThan(new BigDecimal("0.01")));
  /// assertThat(eightDotOne).isNotCloseTo(eight, within(new BigDecimal("0.01")));
  /// // diff == offset but isNotCloseTo succeeds as we use byLessThan
  /// assertThat(eightDotOne).isNotCloseTo(eight, byLessThan(new BigDecimal("0.1")));
  ///
  /// // assertions fail
  /// assertThat(eightDotOne).isNotCloseTo(eight, within(new BigDecimal("0.1")));
  /// assertThat(eightDotOne).isNotCloseTo(eight, within(new BigDecimal("0.2")));
  /// assertThat(eightDotOne).isNotCloseTo(eight, byLessThan(new BigDecimal("0.2")));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param offset the given positive offset.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is close to the given one.
  /// @see Assertions#byLessThan(BigDecimal)
  /// @since 2.6.0 / 3.6.0
  @Override
  public SELF isNotCloseTo(final BigDecimal expected, final Offset<BigDecimal> offset) {
    return executeAssertion(() -> assertIsNotCloseTo(info, NumberType.BIG_DECIMAL, actual, expected, offset));
  }

  /// Verifies that the actual number is close to the given one within the given percentage.
  /// If difference is equal to the percentage value, assertion is considered valid.
  ///
  /// Example with BigDecimal:
  /// ```java
  /// // assertions will pass:
  /// assertThat(BigDecimal.valueOf(11.0)).isCloseTo(BigDecimal.TEN, withinPercentage(BigDecimal.valueOf(20d)));
  ///
  /// // if difference is exactly equals to the computed offset (1.0), it's ok
  /// assertThat(BigDecimal.valueOf(11.0)).isCloseTo(BigDecimal.TEN, withinPercentage(BigDecimal.valueOf(10d)));
  ///
  /// // assertion will fail
  /// assertThat(BigDecimal.valueOf(11.0)).isCloseTo(BigDecimal.TEN, withinPercentage(BigDecimal.valueOf(5d)));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param percentage the given positive percentage.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is not close to the given one.
  @Override
  public SELF isCloseTo(BigDecimal expected, Percentage percentage) {
    return executeAssertion(() -> assertIsCloseToPercentage(info, NumberType.BIG_DECIMAL, actual, expected,
                                                            percentage));
  }

  /// Verifies that the actual number is not close to the given one by the given percentage.
  /// If difference is equal to the percentage value, the assertion fails.
  ///
  /// Example with BigDecimal:
  /// ```java
  /// BigDecimal eleven = BigDecimal.valueOf(11.0);
  ///
  /// // assertion will pass:
  /// assertThat(eleven).isNotCloseTo(BigDecimal.TEN, withinPercentage(new BigDecimal("5")));
  ///
  /// // assertion will fail as the difference is exactly equals to the computed offset (1.0)
  /// assertThat(eleven).isNotCloseTo(BigDecimal.TEN, withinPercentage(new BigDecimal("10")));
  ///
  /// // assertion will fail
  /// assertThat(eleven).isNotCloseTo(BigDecimal.TEN, withinPercentage(new BigDecimal("20")));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param percentage the given positive percentage.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is close to the given one.
  @Override
  public SELF isNotCloseTo(BigDecimal expected, Percentage percentage) {
    return executeAssertion(() -> assertIsNotCloseToPercentage(info, NumberType.BIG_DECIMAL, actual, expected,
                                                               percentage));
  }

  /// Verifies that the actual value is less than or equal to the given one.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(BigDecimal.ONE).isLessThanOrEqualTo(BigDecimal.TEN);
  /// assertThat(BigDecimal.ONE).isLessThanOrEqualTo(BigDecimal.ONE);
  /// // comparison is performed without scale consideration:
  /// assertThat(BigDecimal.ONE).isLessThanOrEqualTo(new BigDecimal("1.00"));
  ///
  /// // assertions will fail
  /// assertThat(BigDecimal.ONE).isLessThanOrEqualTo(BigDecimal.ZERO);
  /// ```
  ///
  /// Note that comparison of [BigDecimal] is done by value without scale consideration, i.e 2.0 and 2.00 are
  /// considered equal in value unlike [BigDecimal#equals(Object)].
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is greater than the given one.
  @Override
  public SELF isLessThanOrEqualTo(BigDecimal other) {
    return super.isLessThanOrEqualTo(other);
  }

  /// Verifies that the actual value is greater than or equal to the given one.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(BigDecimal.ONE).isGreaterThanOrEqualTo(BigDecimal.ZERO);
  /// assertThat(BigDecimal.ONE).isGreaterThanOrEqualTo(BigDecimal.ONE);
  /// // comparison is performed without scale consideration:
  /// assertThat(BigDecimal.ONE).isGreaterThanOrEqualTo(new BigDecimal("1.00"));
  ///
  /// // assertions will fail
  /// assertThat(BigDecimal.ZERO).isGreaterThanOrEqualTo(BigDecimal.ONE);
  /// ```
  ///
  /// Note that comparison of [BigDecimal] is done by value without scale consideration, i.e 2.0 and 2.00 are
  /// considered equal in value unlike [BigDecimal#equals(Object)].
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is less than the given one.
  @Override
  public SELF isGreaterThanOrEqualTo(BigDecimal other) {
    return super.isGreaterThanOrEqualTo(other);
  }

  /// Returns an `Assert` object that allows performing assertions on the scale of the [BigDecimal] under test.
  ///
  /// Once this method is called, the object under test is no longer the [BigDecimal] but its scale.
  /// To perform further assertions on the [BigDecimal], call [AbstractBigDecimalScaleAssert#returnToBigDecimal()].
  ///
  /// Example:
  /// ```java
  /// BigDecimal bgDecimal = new BigDecimal("9.3231");
  ///
  /// // assertions succeed
  /// assertThat(bgDecimal).scale().isGreaterThan(1)
  ///                      .isLessThan(5)
  ///                      .returnToBigDecimal().isPositive();
  /// assertThat(bgDecimal.setScale(5)).scale().isLessThan(6);
  ///
  /// // assertions fails
  /// assertThat(bgDecimal).scale().isBetween(5, 8);
  /// assertThat(bgDecimal.setScale(5)).scale().isLessThan(5);
  /// ```
  ///
  /// @return AbstractBigDecimalScaleAssert built with the `BigDecimal`'s scale.
  /// @throws NullPointerException if the given `BigDecimal` is `null`.
  @SuppressWarnings({ "rawtypes", "unchecked" })
  public AbstractBigDecimalScaleAssert<SELF> scale() {
    return executeAssertionNavigation(() -> {
      isNotNull();
      return new BigDecimalScaleAssert(myself).withAssertionState(myself);
    }, BigDecimalScaleAssert::nullBigDecimalScaleAssert);
  }
}
