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

import static org.assertj.core.error.ShouldBeAfter.shouldBeAfter;
import static org.assertj.core.error.ShouldBeAfterOrEqualTo.shouldBeAfterOrEqualTo;
import static org.assertj.core.error.ShouldBeBefore.shouldBeBefore;
import static org.assertj.core.error.ShouldBeBeforeOrEqualTo.shouldBeBeforeOrEqualTo;
import static org.assertj.core.error.ShouldBeCurrentYearMonth.shouldBeCurrentYearMonth;
import static org.assertj.core.error.ShouldBeInTheFuture.shouldBeInTheFuture;
import static org.assertj.core.error.ShouldBeInThePast.shouldBeInThePast;
import static org.assertj.core.error.ShouldHaveDateField.shouldHaveDateField;
import static org.assertj.core.error.ShouldHaveDateField.shouldHaveMonth;
import static org.assertj.core.internal.CommonValidations.assertNotNull;
import static org.assertj.core.internal.ComparableAssertions.assertIsAfter;
import static org.assertj.core.internal.ComparableAssertions.assertIsAfterOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertIsBefore;
import static org.assertj.core.internal.ComparableAssertions.assertIsBeforeOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertIsBetween;
import static org.assertj.core.internal.ComparableAssertions.assertIsStrictlyBetween;
import static org.assertj.core.util.Preconditions.checkArgument;

import java.time.Month;
import java.time.YearMonth;
import java.util.Arrays;

/**
 * Base class for all implementations of assertions for {@link YearMonth} type
 * from new Date &amp; Time API introduced in Java 8.
 *
 * @param <SELF> the "self" type of this assertion class.
 * @since 3.26.0
 */
@SuppressWarnings("GrazieInspection")
public abstract class AbstractYearMonthAssert<SELF extends AbstractYearMonthAssert<SELF>>
    extends AbstractTemporalAssert<SELF, YearMonth> {

  /// Creates a new [AbstractYearMonthAssert].
  ///
  /// @param selfType the "self-type".
  /// @param actual the actual value to verify.
  protected AbstractYearMonthAssert(YearMonth actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the actual `YearMonth` is strictly before the given one.
  ///
  /// Example:
  /// ```java
  /// assertThat(YearMonth.of(2000, 1)).isBefore(YearMonth.of(2000, 2));
  /// ```
  ///
  /// @param other the other `YearMonth` to compare to, not null.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws IllegalArgumentException if other `YearMonth` is `null`.
  /// @throws AssertionError if the actual `YearMonth` is not strictly before the given one.
  public SELF isBefore(YearMonth other) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      assertYearMonthParameterIsNotNull(other);
      if (hasCustomComparator()) {
        assertIsBefore(info, comparisonStrategy, actual, other);
        return;
      }
      if (!actual.isBefore(other)) throwAssertionError(shouldBeBefore(actual, other));
    });
  }

  /// Verifies that the actual `YearMonth` is strictly before the given one.
  ///
  /// Same assertion as [#isBefore(YearMonth)] but the `YearMonth` is built from the given string,
  /// which must follow the [java.time.format.DateTimeFormatter] pattern `uuuu-MM`
  /// to allow calling [YearMonth#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// // use string representation of YearMonth
  /// assertThat(YearMonth.of(2000, 1)).isBefore("2000-02");
  /// ```
  ///
  /// @param otherYearMonthAsString string representation of the other `YearMonth` to compare to, not null.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws IllegalArgumentException if the given string is `null`.
  /// @throws java.time.format.DateTimeParseException if the given string cannot be parsed to a `YearMonth`.
  /// @throws AssertionError if the actual `YearMonth` is not strictly before the `YearMonth` built
  ///           from given string.
  public SELF isBefore(String otherYearMonthAsString) {
    assertYearMonthAsStringParameterIsNotNull(otherYearMonthAsString);
    return isBefore(parse(otherYearMonthAsString));
  }

  /// Verifies that the actual `YearMonth` is before or equal to the given one.
  ///
  /// Example:
  /// ```java
  /// assertThat(YearMonth.of(2000, 1)).isBeforeOrEqualTo(YearMonth.of(2000, 1))
  ///                                  .isBeforeOrEqualTo(YearMonth.of(2000, 2));
  /// ```
  ///
  /// @param other the other `YearMonth` to compare to, not null.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws IllegalArgumentException if other `YearMonth` is `null`.
  /// @throws AssertionError if the actual `YearMonth` is not before or equal to the given one.
  public SELF isBeforeOrEqualTo(YearMonth other) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      assertYearMonthParameterIsNotNull(other);
      if (hasCustomComparator()) {
        assertIsBeforeOrEqualTo(info, comparisonStrategy, actual, other);
        return;
      }
      if (actual.isAfter(other)) {
        throwAssertionError(shouldBeBeforeOrEqualTo(actual, other));
      }
    });
  }

  /// Verifies that the actual `YearMonth` is before or equal to the given one.
  ///
  /// Same assertion as [#isBeforeOrEqualTo(YearMonth)] but the `YearMonth` is built from given
  /// string, which must follow the [java.time.format.DateTimeFormatter] pattern `uuuu-MM`
  /// to allow calling [YearMonth#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// // use string representation of YearMonth
  /// assertThat(YearMonth.of(2000, 1)).isBeforeOrEqualTo("2000-01")
  ///                                  .isBeforeOrEqualTo("2000-02");
  /// ```
  ///
  /// @param otherYearMonthAsString string representation of the other `YearMonth` to compare to, not null.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws IllegalArgumentException if the given string is `null`.
  /// @throws java.time.format.DateTimeParseException if the given string cannot be parsed to a `YearMonth`.
  /// @throws AssertionError if the actual `YearMonth` is not before or equal to the `YearMonth` built from
  ///           given string.
  public SELF isBeforeOrEqualTo(String otherYearMonthAsString) {
    assertYearMonthAsStringParameterIsNotNull(otherYearMonthAsString);
    return isBeforeOrEqualTo(parse(otherYearMonthAsString));
  }

  /// Verifies that the actual `YearMonth` is after or equal to the given one.
  ///
  /// Example:
  /// ```java
  /// assertThat(YearMonth.of(2000, 1)).isAfterOrEqualTo(YearMonth.of(2000, 1))
  ///                                  .isAfterOrEqualTo(parse("1999-12"));
  /// ```
  ///
  /// @param other the other `YearMonth` to compare to, not null.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws IllegalArgumentException if other `YearMonth` is `null`.
  /// @throws AssertionError if the actual `YearMonth` is not after or equal to the given one.
  public SELF isAfterOrEqualTo(YearMonth other) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      assertYearMonthParameterIsNotNull(other);
      if (hasCustomComparator()) {
        assertIsAfterOrEqualTo(info, comparisonStrategy, actual, other);
        return;
      }
      if (actual.isBefore(other)) throwAssertionError(shouldBeAfterOrEqualTo(actual, other));
    });
  }

  /// Verifies that the actual `YearMonth` is after or equal to the given one.
  ///
  /// Same assertion as [#isAfterOrEqualTo(YearMonth)] but the `YearMonth` is built from given
  /// string, which must follow the [java.time.format.DateTimeFormatter] pattern `uuuu-MM`
  /// to allow calling [YearMonth#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// // use string representation of YearMonth
  /// assertThat(YearMonth.of(2000, 1)).isAfterOrEqualTo("2000-01")
  ///                                  .isAfterOrEqualTo("1999-12");
  /// ```
  ///
  /// @param otherYearMonthAsString string representation of the other `YearMonth` to compare to, not null.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws IllegalArgumentException if the given string is `null`.
  /// @throws java.time.format.DateTimeParseException if the given string cannot be parsed to a `YearMonth`.
  /// @throws AssertionError if the actual `YearMonth` is not after or equal to the `YearMonth` built from
  ///           given string.
  public SELF isAfterOrEqualTo(String otherYearMonthAsString) {
    assertYearMonthAsStringParameterIsNotNull(otherYearMonthAsString);
    return isAfterOrEqualTo(parse(otherYearMonthAsString));
  }

  /// Verifies that the actual `YearMonth` is strictly after the given one.
  ///
  /// Example:
  /// ```java
  /// assertThat(YearMonth.of(2000, 1)).isAfter(parse("1999-12"));
  /// ```
  ///
  /// @param other the other `YearMonth` to compare to, not null.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws IllegalArgumentException if other `YearMonth` is `null`.
  /// @throws AssertionError if the actual `YearMonth` is not strictly after the given one.
  public SELF isAfter(YearMonth other) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      assertYearMonthParameterIsNotNull(other);
      if (hasCustomComparator()) {
        assertIsAfter(info, comparisonStrategy, actual, other);
        return;
      }
      if (!actual.isAfter(other)) throwAssertionError(shouldBeAfter(actual, other));
    });
  }

  /// Verifies that the actual `YearMonth` is strictly after the given one.
  ///
  /// Same assertion as [#isAfter(YearMonth)] but the `YearMonth` is built from given
  /// string, which must follow the [java.time.format.DateTimeFormatter] pattern `uuuu-MM`
  /// to allow calling [YearMonth#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// // use string representation of YearMonth
  /// assertThat(YearMonth.of(2000, 1)).isAfter("1999-12");
  /// ```
  ///
  /// @param otherYearMonthAsString string representation of the other `YearMonth` to compare to, not null.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws IllegalArgumentException if the given string is `null`.
  /// @throws java.time.format.DateTimeParseException if the given string cannot be parsed to a `YearMonth`.
  /// @throws AssertionError if the actual `YearMonth` is not strictly after the `YearMonth` built
  ///           from given string.
  public SELF isAfter(String otherYearMonthAsString) {
    assertYearMonthAsStringParameterIsNotNull(otherYearMonthAsString);
    return isAfter(parse(otherYearMonthAsString));
  }

  /// Verifies that the actual `YearMonth` is equal to the given one.
  ///
  /// Same assertion as [#isEqualTo(Object)] but the `YearMonth` is built from given
  /// string, which must follow the [java.time.format.DateTimeFormatter] pattern `uuuu-MM`
  /// to allow calling [YearMonth#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// // use string representation of YearMonth
  /// assertThat(YearMonth.of(2000, 1)).isEqualTo("2000-01");
  /// ```
  ///
  /// @param otherYearMonthAsString string representation of the other `YearMonth` to compare to, not null.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws IllegalArgumentException if the given string is `null`.
  /// @throws java.time.format.DateTimeParseException if the given string cannot be parsed to a `YearMonth`.
  /// @throws AssertionError if the actual `YearMonth` is not equal to the `YearMonth` built from
  ///           given string.
  public SELF isEqualTo(String otherYearMonthAsString) {
    assertYearMonthAsStringParameterIsNotNull(otherYearMonthAsString);
    return isEqualTo(parse(otherYearMonthAsString));
  }

  /// Verifies that the actual `YearMonth` is not equal to the given one.
  ///
  /// Same assertion as [#isNotEqualTo(Object)] but the `YearMonth` is built from given
  /// string, which must follow the [java.time.format.DateTimeFormatter] pattern `uuuu-MM`
  /// to allow calling [YearMonth#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// // use string representation of YearMonth
  /// assertThat(YearMonth.of(2000, 1)).isNotEqualTo("2000-02");
  /// ```
  ///
  /// @param otherYearMonthAsString string representation of the other `YearMonth` to compare to, not null.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws IllegalArgumentException if the given string is `null`.
  /// @throws java.time.format.DateTimeParseException if the given string cannot be parsed to a `YearMonth`.
  /// @throws AssertionError if the actual `YearMonth` is equal to the `YearMonth` built from given string.
  public SELF isNotEqualTo(String otherYearMonthAsString) {
    assertYearMonthAsStringParameterIsNotNull(otherYearMonthAsString);
    return isNotEqualTo(parse(otherYearMonthAsString));
  }

  /// Verifies that the actual `YearMonth` is present in the given array of values.
  ///
  /// Same assertion as [#isIn(Object...)] but the `YearMonth`s are built from given
  /// strings, which must follow the [java.time.format.DateTimeFormatter] pattern `uuuu-MM`
  /// to allow calling [YearMonth#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// // use string representation of YearMonth
  /// assertThat(YearMonth.of(2000, 1)).isIn("1999-12", "2000-01");
  /// ```
  ///
  /// @param otherYearMonthsAsString string array representing `YearMonth`s.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws IllegalArgumentException if any of the given strings is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given strings cannot be parsed to a `YearMonth`.
  /// @throws AssertionError if the actual `YearMonth` is not in the `YearMonth`s built from given strings.
  public SELF isIn(String... otherYearMonthsAsString) {
    checkIsNotNullAndNotEmpty(otherYearMonthsAsString);
    return isIn(convertToYearMonthArray(otherYearMonthsAsString));
  }

  /// Verifies that the actual `YearMonth` is not present in the given array of values.
  ///
  /// Same assertion as [#isNotIn(Object...)] but the `YearMonth`s are built from given
  /// strings, which must follow the [java.time.format.DateTimeFormatter] pattern `uuuu-MM`
  /// to allow calling [YearMonth#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// // use string representation of YearMonth
  /// assertThat(YearMonth.of(2000, 1)).isNotIn("1999-12", "2000-02");
  /// ```
  ///
  /// @param otherYearMonthsAsString Array of string representing a `YearMonth`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws IllegalArgumentException if any of the given strings is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given strings cannot be parsed to a `YearMonth`.
  /// @throws AssertionError if the actual `YearMonth` is in the `YearMonth`s built from given strings.
  public SELF isNotIn(String... otherYearMonthsAsString) {
    checkIsNotNullAndNotEmpty(otherYearMonthsAsString);
    return isNotIn(convertToYearMonthArray(otherYearMonthsAsString));
  }

  /// Verifies that the actual `YearMonth` is strictly in the past.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(YearMonth.now().minusMonths(1)).isInThePast();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws AssertionError if the actual `YearMonth` is not in the past.
  public SELF isInThePast() {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (!actual.isBefore(YearMonth.now())) throwAssertionError(shouldBeInThePast(actual));
    });
  }

  /// Verifies that the actual `YearMonth` is the current `YearMonth`.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(YearMonth.now()).isCurrentYearMonth();
  ///
  /// // assertion fails:
  /// assertThat(theFellowshipOfTheRing.getReleaseDate()).isCurrentYearMonth();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws AssertionError if the actual `YearMonth` is not the current `YearMonth`.
  public SELF isCurrentYearMonth() {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (!actual.equals(YearMonth.now())) throwAssertionError(shouldBeCurrentYearMonth(actual));
    });
  }

  /// Verifies that the actual `YearMonth` is strictly in the future.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(YearMonth.now().plusMonths(1)).isInTheFuture();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws AssertionError if the actual `YearMonth` is not in the future.
  public SELF isInTheFuture() {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (!actual.isAfter(YearMonth.now())) throwAssertionError(shouldBeInTheFuture(actual));
    });
  }

  /// Verifies that the actual `YearMonth` is in the \[start, end] period (start and end included).
  ///
  /// Example:
  /// ```java
  /// YearMonth yearMonth = YearMonth.now();
  ///
  /// // assertions succeed:
  /// assertThat(yearMonth).isBetween(yearMonth.minusMonths(1), yearMonth.plusMonths(1))
  ///                      .isBetween(yearMonth, yearMonth.plusMonths(1))
  ///                      .isBetween(yearMonth.minusMonths(1), yearMonth)
  ///                      .isBetween(yearMonth, yearMonth);
  ///
  /// // assertions fail:
  /// assertThat(yearMonth).isBetween(yearMonth.minusMonths(10), yearMonth.minusMonths(1));
  /// assertThat(yearMonth).isBetween(yearMonth.plusMonths(1), yearMonth.plusMonths(10));
  /// ```
  ///
  /// @param startInclusive the start value (inclusive), not null.
  /// @param endInclusive the end value (inclusive), not null.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws AssertionError if the actual value is not in \[start, end] period.
  public SELF isBetween(YearMonth startInclusive, YearMonth endInclusive) {
    return executeAssertion(() -> assertIsBetween(info, comparisonStrategy, actual, startInclusive, endInclusive));
  }

  /// Verifies that the actual `YearMonth` is in the \[start, end] period (start and end included).
  ///
  /// Same assertion as [#isBetween(YearMonth, YearMonth)] but the `YearMonth`s are built from given
  /// strings, which must follow the [java.time.format.DateTimeFormatter] pattern `uuuu-MM`
  /// to allow calling [YearMonth#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// YearMonth january2000 = YearMonth.parse("2000-01");
  ///
  /// // assertions succeed:
  /// assertThat(january2000).isBetween("1999-01", "2001-01")
  ///                        .isBetween("2000-01", "2001-01")
  ///                        .isBetween("1999-01", "2000-01")
  ///                        .isBetween("2000-01", "2000-01");
  ///
  /// // assertion fails:
  /// assertThat(january2000).isBetween("1999-01", "1999-12");
  /// ```
  ///
  /// @param startInclusive the start value (inclusive), not null.
  /// @param endInclusive the end value (inclusive), not null.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given string can't be converted to a `YearMonth`.
  /// @throws AssertionError if the actual value is not in \[start, end] period.
  public SELF isBetween(String startInclusive, String endInclusive) {
    return isBetween(parse(startInclusive), parse(endInclusive));
  }

  /// Verifies that the actual `YearMonth` is in the `]start, end[` period (start and end excluded).
  ///
  /// Example:
  /// ```java
  /// YearMonth yearMonth = YearMonth.now();
  ///
  /// // assertion succeeds:
  /// assertThat(yearMonth).isStrictlyBetween(yearMonth.minusMonths(1), yearMonth.plusMonths(1));
  ///
  /// // assertions fail:
  /// assertThat(yearMonth).isStrictlyBetween(yearMonth.minusMonths(10), yearMonth.minusMonths(1));
  /// assertThat(yearMonth).isStrictlyBetween(yearMonth.plusMonths(1), yearMonth.plusMonths(10));
  /// assertThat(yearMonth).isStrictlyBetween(yearMonth, yearMonth.plusMonths(1));
  /// assertThat(yearMonth).isStrictlyBetween(yearMonth.minusMonths(1), yearMonth);
  /// ```
  ///
  /// @param startExclusive the start value (exclusive), not null.
  /// @param endExclusive the end value (exclusive), not null.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws AssertionError if the actual value is not in `]start, end[` period.
  public SELF isStrictlyBetween(YearMonth startExclusive, YearMonth endExclusive) {
    return executeAssertion(() -> assertIsStrictlyBetween(info, comparisonStrategy, actual, startExclusive, endExclusive));
  }

  /// Verifies that the actual `YearMonth` is in the `]start, end[` period (start and end excluded).
  ///
  /// Same assertion as [#isStrictlyBetween(YearMonth, YearMonth)] but the `YearMonth`s are built from given
  /// strings, which must follow the [java.time.format.DateTimeFormatter] pattern `uuuu-MM`
  /// to allow calling [YearMonth#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// YearMonth january2000 = YearMonth.parse("2000-01");
  ///
  /// // assertion succeeds:
  /// assertThat(january2000).isStrictlyBetween("1999-01", "2001-01");
  ///
  /// // assertions fail:
  /// assertThat(january2000).isStrictlyBetween("1999-01", "1999-12");
  /// assertThat(january2000).isStrictlyBetween("2000-01", "2001-01");
  /// assertThat(january2000).isStrictlyBetween("1999-01", "2000-01");
  /// ```
  ///
  /// @param startExclusive the start value (exclusive), not null.
  /// @param endExclusive the end value (exclusive), not null.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given string can't be converted to a `YearMonth`.
  /// @throws AssertionError if the actual value is not in `]start, end[` period.
  public SELF isStrictlyBetween(String startExclusive, String endExclusive) {
    return isStrictlyBetween(parse(startExclusive), parse(endExclusive));
  }

  /// Verifies that the actual `YearMonth` is in the given year.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(YearMonth.of(2000, 12)).hasYear(2000);
  ///
  /// // assertion fails:
  /// assertThat(YearMonth.of(2000, 12)).hasYear(2001);
  /// ```
  ///
  /// @param year the given year.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws AssertionError if the actual `YearMonth` is not in the given year.
  public SELF hasYear(int year) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (actual.getYear() != year) throwAssertionError(shouldHaveDateField(actual, "year", year));
    });
  }

  /// Verifies that the actual `YearMonth` is in the given month.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(YearMonth.of(2000, 12)).hasMonth(Month.DECEMBER);
  ///
  /// // assertion fails:
  /// assertThat(YearMonth.of(2000, 12)).hasMonth(Month.JANUARY);
  /// ```
  ///
  /// @param month the given [Month].
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws AssertionError if the actual `YearMonth` is not in the given month.
  public SELF hasMonth(Month month) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (!actual.getMonth().equals(month)) throwAssertionError(shouldHaveMonth(actual, month));
    });
  }

  /// Verifies that the actual `YearMonth` is in the given month.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(YearMonth.of(2000, 12)).hasMonthValue(12);
  ///
  /// // assertion fails:
  /// assertThat(YearMonth.of(2000, 12)).hasMonthValue(11);
  /// ```
  ///
  /// @param month the given month's value between 1 and 12 inclusive.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `YearMonth` is `null`.
  /// @throws AssertionError if the actual `YearMonth` is not in the given month.
  public SELF hasMonthValue(int month) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (actual.getMonthValue() != month) throwAssertionError(shouldHaveDateField(actual, "month", month));
    });
  }

  /// Obtains an instance of [YearMonth] from a text string such as 2007-12.
  ///
  /// @see YearMonth#parse(CharSequence)
  @Override
  protected YearMonth parse(String yearMonthAsString) {
    return YearMonth.parse(yearMonthAsString);
  }

  /// Check that the `YearMonth` to compare actual `YearMonth` to is not null, in that case throws a
  /// [IllegalArgumentException] with an explicit message.
  ///
  /// @param other the `YearMonth` to check.
  /// @throws IllegalArgumentException with an explicit message if the given `YearMonth` is null.
  private static void assertYearMonthParameterIsNotNull(YearMonth other) {
    checkArgument(other != null, "The YearMonth to compare actual with should not be null");
  }

  /// Check that the `YearMonth` string representation to compare actual `YearMonth` to is not null,
  /// otherwise throws a [IllegalArgumentException] with an explicit message.
  ///
  /// @param otherYearMonthAsString string representing the `YearMonth` to compare actual with.
  /// @throws IllegalArgumentException with an explicit message if the given `String` is null.
  private static void assertYearMonthAsStringParameterIsNotNull(String otherYearMonthAsString) {
    checkArgument(otherYearMonthAsString != null,
                  "The String representing the YearMonth to compare actual with should not be null");
  }

  private static void checkIsNotNullAndNotEmpty(Object[] values) {
    checkArgument(values != null, "The given YearMonth array should not be null");
    checkArgument(values.length > 0, "The given YearMonth array should not be empty");
  }

  private static Object[] convertToYearMonthArray(String... yearMonthsAsString) {
    return Arrays.stream(yearMonthsAsString).map(YearMonth::parse).toArray();
  }

}
