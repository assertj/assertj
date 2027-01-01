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
import java.util.concurrent.atomic.AtomicInteger;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.data.Offset;
import org.assertj.core.data.Percentage;
import org.assertj.core.internal.Comparables;
import org.assertj.core.internal.ComparatorBasedComparisonStrategy;
import org.assertj.core.internal.Integers;
import org.assertj.core.util.VisibleForTesting;

public class AtomicIntegerAssert extends AbstractAssert<AtomicIntegerAssert, AtomicInteger> {

  @VisibleForTesting
  Comparables comparables = new Comparables();

  @VisibleForTesting
  Integers integers = Integers.instance();

  public AtomicIntegerAssert(AtomicInteger actual) {
    super(actual, AtomicIntegerAssert.class);
  }

  /// Verifies that the actual atomic has a value in \[start, end] range (start included, end included).
  ///
  /// Example:
  /// ```java
  /// AtomicInteger actual = new AtomicInteger(5);
  ///
  /// // assertions succeed
  /// assertThat(actual).hasValueBetween(4, 6)
  ///                   .hasValueBetween(4, 5)
  ///                   .hasValueBetween(5, 6);
  ///
  /// // assertions fail
  /// assertThat(actual).hasValueBetween(6, 8)
  ///                   .hasValueBetween(0, 4);
  /// ```
  ///
  /// @param startInclusive the start value (inclusive).
  /// @param endInclusive the end value (inclusive).
  /// @return this assertion object.
  /// @throws AssertionError if the actual atomic is `null`.
  /// @throws AssertionError if the actual atomic value is not in \[start, end] range.
  /// @since 2.7.0 / 3.7.0
  public AtomicIntegerAssert hasValueBetween(int startInclusive, int endInclusive) {
    isNotNull();
    integers.assertIsBetween(info, actual.get(), startInclusive, endInclusive);
    return myself;
  }

  /// Verifies that the actual atomic has a value strictly less than the given one.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass:
  /// assertThat(new AtomicInteger(1)).hasValueLessThan(2);
  /// assertThat(new AtomicInteger(-2)).hasValueLessThan(-1);
  ///
  /// // assertions will fail:
  /// assertThat(new AtomicInteger(1)).hasValueLessThan(0);
  /// assertThat(new AtomicInteger(1)).hasValueLessThan(1);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual atomic is `null`.
  /// @throws AssertionError if the actual value is equal to or greater than the given one.
  /// @since 2.7.0 / 3.7.0
  public AtomicIntegerAssert hasValueLessThan(int other) {
    isNotNull();
    integers.assertLessThan(info, actual.get(), other);
    return myself;
  }

  /// Verifies that the actual atomic has a value strictly less than the given one.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass:
  /// assertThat(new AtomicInteger(1)).hasValueLessThanOrEqualTo(1)
  ///                                 .hasValueLessThanOrEqualTo(2);
  /// assertThat(new AtomicInteger(-2)).hasValueLessThanOrEqualTo(-1);
  ///
  /// // assertion will fail:
  /// assertThat(new AtomicInteger(1)).hasValueLessThanOrEqualTo(0);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual atomic is `null`.
  /// @throws AssertionError if the actual atomic value is greater than the given one.
  /// @since 2.7.0 / 3.7.0
  public AtomicIntegerAssert hasValueLessThanOrEqualTo(int other) {
    isNotNull();
    integers.assertLessThanOrEqualTo(info, actual.get(), other);
    return myself;
  }

  /// Verifies that the actual atomic has a value strictly greater than the given one.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass:
  /// assertThat(new AtomicInteger(1)).hasValueGreaterThan(0);
  /// assertThat(new AtomicInteger(-1)).hasValueGreaterThan(-2);
  ///
  /// // assertions will fail:
  /// assertThat(new AtomicInteger(1)).hasValueGreaterThan(2)
  ///                                 .hasValueGreaterThan(1);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if the actual atomic value is equal to or less than the given one.
  /// @since 2.7.0 / 3.7.0
  public AtomicIntegerAssert hasValueGreaterThan(int other) {
    isNotNull();
    integers.assertGreaterThan(info, actual.get(), other);
    return myself;
  }

  /// Verifies that the actual atomic has a value strictly greater than the given one.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass:
  /// assertThat(new AtomicInteger(1)).hasValueGreaterThanOrEqualTo(0);
  /// assertThat(new AtomicInteger(1)).hasValueGreaterThanOrEqualTo(1);
  /// assertThat(new AtomicInteger(-1)).hasValueGreaterThanOrEqualTo(-2);
  ///
  /// // assertion will fail:
  /// assertThat(new AtomicInteger(1)).hasValueGreaterThanOrEqualTo(2);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual atomic is `null`.
  /// @throws AssertionError if the actual atomic value is less than the given one.
  /// @since 2.7.0 / 3.7.0
  public AtomicIntegerAssert hasValueGreaterThanOrEqualTo(int other) {
    isNotNull();
    integers.assertGreaterThanOrEqualTo(info, actual.get(), other);
    return myself;
  }

  /// Verifies that the actual atomic has a positive value.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new AtomicInteger(42)).hasPositiveValue();
  ///
  /// // assertions will fail
  /// assertThat(new AtomicInteger(0)).hasPositiveValue();
  /// assertThat(new AtomicInteger(-1)).hasPositiveValue();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual atomic is `null`.
  /// @throws AssertionError if the actual atomic value is not positive.
  /// @since 2.7.0 / 3.7.0
  public AtomicIntegerAssert hasPositiveValue() {
    isNotNull();
    integers.assertIsPositive(info, actual.get());
    return myself;
  }

  /// Verifies that the actual atomic has a non positive value (negative or equal zero).
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new AtomicInteger(-42)).hasNonPositiveValue();
  /// assertThat(new AtomicInteger(0)).hasNonPositiveValue();
  ///
  /// // assertion will fail
  /// assertThat(new AtomicInteger(42)).hasNonPositiveValue();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual atomic is `null`.
  /// @throws AssertionError if the actual atomic value is not non positive.
  /// @since 2.7.0 / 3.7.0
  public AtomicIntegerAssert hasNonPositiveValue() {
    isNotNull();
    integers.assertIsNotPositive(info, actual.get());
    return myself;
  }

  /// Verifies that the actual atomic has a negative value.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new AtomicInteger(-42)).hasNegativeValue();
  ///
  /// // assertions will fail
  /// assertThat(new AtomicInteger(0)).hasNegativeValue();
  /// assertThat(new AtomicInteger(42)).hasNegativeValue();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual atomic is `null`.
  /// @throws AssertionError if the actual atomic value is not negative.
  /// @since 2.7.0 / 3.7.0
  public AtomicIntegerAssert hasNegativeValue() {
    isNotNull();
    integers.assertIsNegative(info, actual.get());
    return myself;
  }

  /// Verifies that the actual atomic has a non negative value (positive or equal zero).
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new AtomicInteger(42)).hasNonNegativeValue();
  /// assertThat(new AtomicInteger(0)).hasNonNegativeValue();
  ///
  /// // assertion will fail
  /// assertThat(new AtomicInteger(-42)).hasNonNegativeValue();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual atomic is `null`.
  /// @throws AssertionError if the actual atomic value is not non negative.
  /// @since 2.7.0 / 3.7.0
  public AtomicIntegerAssert hasNonNegativeValue() {
    isNotNull();
    integers.assertIsNotNegative(info, actual.get());
    return myself;
  }

  /// Verifies that the actual atomic has a value close to the given one within the given percentage.
  /// If difference is equal to the percentage value, assertion is considered valid.
  ///
  /// Example with integer:
  /// ```java
  /// // assertions will pass:
  /// assertThat(new AtomicInteger(11)).hasValueCloseTo(10, withinPercentage(20));
  ///
  /// // if difference is exactly equals to the computed offset (1), it's ok
  /// assertThat(new AtomicInteger(11)).hasValueCloseTo(10, withinPercentage(10));
  ///
  /// // assertion will fail
  /// assertThat(new AtomicInteger(11)).hasValueCloseTo(10, withinPercentage(5));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param percentage the given positive percentage.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given [Percentage] is `null`.
  /// @throws AssertionError if the actual atomic value is not close enough to the given one.
  /// @since 2.7.0 / 3.7.0
  public AtomicIntegerAssert hasValueCloseTo(int expected, Percentage percentage) {
    isNotNull();
    integers.assertIsCloseToPercentage(info, actual.get(), expected, percentage);
    return myself;
  }

  /// Verifies that the actual atomic has a value close to the given one within the given offset.
  ///
  /// When _abs(actual - expected) == offset value_, the assertion:
  ///
  /// - **succeeds** when using [Assertions#within(Integer)] or [Offset#offset(Number)]
  /// - **fails** when using [Assertions#byLessThan(Integer)] or [Offset#strictOffset(Number)]
  ///
  /// **Breaking change** since 2.9.0/3.9.0: using [Assertions#byLessThan(Integer)] implies a **strict** comparison,
  /// use [Assertions#within(Integer)] to get the old behavior.
  ///
  /// Example with Integer:
  /// ```java
  /// // assertions will pass:
  /// assertThat(new AtomicInteger(5)).hasValueCloseTo(7, within(3))
  ///                                 .hasValueCloseTo(7, byLessThan(3));
  ///
  /// // if the difference is exactly equals to the offset, it's ok ...
  /// assertThat(new AtomicInteger(5)).hasValueCloseTo(7, within(2));
  /// // ... but not with byLessThan which implies a strict comparison
  /// assertThat(new AtomicInteger(5)).hasValueCloseTo(7, byLessThan(2)); // FAIL
  ///
  /// // assertion will fail
  /// assertThat(new AtomicInteger(5)).hasValueCloseTo(7, within(1));
  /// assertThat(new AtomicInteger(5)).hasValueCloseTo(7, byLessThan(1));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param offset the given allowed [Offset].
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given [Offset] is `null`.
  /// @throws AssertionError if the actual atomic value is not close enough to the given one.
  /// @since 2.7.0 / 3.7.0
  public AtomicIntegerAssert hasValueCloseTo(int expected, Offset<Integer> offset) {
    isNotNull();
    integers.assertIsCloseTo(info, actual.get(), expected, offset);
    return myself;
  }

  /// Verifies that the actual atomic has the given value.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new AtomicInteger(42)).hasValue(42);
  ///
  /// // assertion will fail
  /// assertThat(new AtomicInteger(42)).hasValue(0);
  /// ```
  ///
  /// @param expectedValue the expected value.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual atomic is `null`.
  /// @throws AssertionError if the actual atomic does not have the given value.
  /// @since 2.7.0 / 3.7.0
  public AtomicIntegerAssert hasValue(int expectedValue) {
    isNotNull();
    int actualValue = actual.get();
    if (!objects.getComparisonStrategy().areEqual(actualValue, expectedValue)) {
      throwAssertionError(shouldHaveValue(actual, expectedValue));
    }
    return myself;
  }

  /// Verifies that the actual atomic does not have the given value.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new AtomicInteger(42)).doesNotHaveValue(0);
  ///
  /// // assertion will fail
  /// assertThat(new AtomicInteger(42)).doesNotHaveValue(42);
  /// ```
  ///
  /// @param expectedValue the value not expected .
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual atomic is `null`.
  /// @throws AssertionError if the actual atomic has the given value.
  /// @since 2.7.0 / 3.7.0
  public AtomicIntegerAssert doesNotHaveValue(int expectedValue) {
    isNotNull();
    int actualValue = actual.get();
    if (objects.getComparisonStrategy().areEqual(actualValue, expectedValue)) {
      throwAssertionError(shouldNotContainValue(actual, expectedValue));
    }
    return myself;
  }

  @Override
  @CheckReturnValue
  public AtomicIntegerAssert usingComparator(Comparator<? super AtomicInteger> customComparator) {
    return usingComparator(customComparator, null);
  }

  @Override
  @CheckReturnValue
  public AtomicIntegerAssert usingComparator(Comparator<? super AtomicInteger> customComparator,
                                             String customComparatorDescription) {
    integers = new Integers(new ComparatorBasedComparisonStrategy(customComparator, customComparatorDescription));
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public AtomicIntegerAssert usingDefaultComparator() {
    integers = Integers.instance();
    return super.usingDefaultComparator();
  }

}
