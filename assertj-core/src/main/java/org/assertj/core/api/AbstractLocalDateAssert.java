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
import static org.assertj.core.error.ShouldBeInTheFuture.shouldBeInTheFuture;
import static org.assertj.core.error.ShouldBeInThePast.shouldBeInThePast;
import static org.assertj.core.error.ShouldBeToday.shouldBeToday;
import static org.assertj.core.error.ShouldHaveDateField.shouldHaveDateField;
import static org.assertj.core.error.ShouldHaveDateField.shouldHaveMonth;
import static org.assertj.core.util.Preconditions.checkArgument;

import java.time.LocalDate;
import java.time.Month;
import java.util.Arrays;

import org.assertj.core.internal.Failures;
import org.assertj.core.internal.Objects;

/// Assertions for [LocalDate] type from new Date & Time API introduced in Java 8.
///
/// @param <SELF> the "self" type of this assertion class.
public abstract class AbstractLocalDateAssert<SELF extends AbstractLocalDateAssert<SELF>>
    extends AbstractTemporalAssert<SELF, LocalDate> {

  public static final String NULL_LOCAL_DATE_TIME_PARAMETER_MESSAGE = "The LocalDate to compare actual with should not be null";

  /// Creates a new [org.assertj.core.api.AbstractLocalDateAssert].
  ///
  /// @param selfType the "self type"
  /// @param actual the actual value to verify
  protected AbstractLocalDateAssert(LocalDate actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the actual `LocalDate` is **strictly** before the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("2000-01-01")).isBefore(parse("2000-01-02"));
  /// ```
  ///
  /// @param other the given [LocalDate].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws IllegalArgumentException if other `LocalDate` is `null`.
  /// @throws AssertionError if the actual `LocalDate` is not strictly before the given one.
  public SELF isBefore(LocalDate other) {
    Objects.instance().assertNotNull(info, actual);
    assertLocalDateParameterIsNotNull(other);
    if (!actual.isBefore(other)) throw Failures.instance().failure(info, shouldBeBefore(actual, other));
    return myself;
  }

  /// Same assertion as [#isBefore(LocalDate)] but the [LocalDate] is built from given String, which must follow
  /// [ISO LocalDate format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE)
  /// to allow calling [LocalDate#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid writing the code to perform the conversion
  /// assertThat(parse("2000-01-01")).isBefore("2000-01-02");
  /// ```
  ///
  /// @param localDateAsString String representing a [LocalDate].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDate].
  /// @throws AssertionError if the actual `LocalDate` is not strictly before the [LocalDate] built
  ///           from given String.
  public SELF isBefore(String localDateAsString) {
    assertLocalDateAsStringParameterIsNotNull(localDateAsString);
    return isBefore(parse(localDateAsString));
  }

  /// Verifies that the actual `LocalDate` is before or equals to the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("2000-01-01")).isBeforeOrEqualTo(parse("2000-01-01"))
  ///                                .isBeforeOrEqualTo(parse("2000-01-02"));
  /// ```
  ///
  /// @param other the given [LocalDate].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws IllegalArgumentException if other `LocalDate` is `null`.
  /// @throws AssertionError if the actual `LocalDate` is not before or equals to the given one.
  public SELF isBeforeOrEqualTo(LocalDate other) {
    Objects.instance().assertNotNull(info, actual);
    assertLocalDateParameterIsNotNull(other);
    if (actual.isAfter(other)) {
      throw Failures.instance().failure(info, shouldBeBeforeOrEqualTo(actual, other));
    }
    return myself;
  }

  /// Same assertion as [#isBeforeOrEqualTo(LocalDate)] but the [LocalDate] is built from given String, which must
  /// follow
  /// [ISO LocalDate format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE)
  /// to allow calling [LocalDate#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid conversion
  /// assertThat(parse("2000-01-01")).isBeforeOrEqualTo("2000-01-01")
  ///                                .isBeforeOrEqualTo("2000-01-02");
  /// ```
  ///
  /// @param localDateAsString String representing a [LocalDate].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDate].
  /// @throws AssertionError if the actual `LocalDate` is not before or equals to the [LocalDate] built from
  ///           given String.
  public SELF isBeforeOrEqualTo(String localDateAsString) {
    assertLocalDateAsStringParameterIsNotNull(localDateAsString);
    return isBeforeOrEqualTo(parse(localDateAsString));
  }

  /// Verifies that the actual `LocalDate` is after or equals to the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("2000-01-01")).isAfterOrEqualTo(parse("2000-01-01"))
  ///                                .isAfterOrEqualTo(parse("1999-12-31"));
  /// ```
  ///
  /// @param other the given [LocalDate].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws IllegalArgumentException if other `LocalDate` is `null`.
  /// @throws AssertionError if the actual `LocalDate` is not after or equals to the given one.
  public SELF isAfterOrEqualTo(LocalDate other) {
    Objects.instance().assertNotNull(info, actual);
    assertLocalDateParameterIsNotNull(other);
    if (actual.isBefore(other)) {
      throw Failures.instance().failure(info, shouldBeAfterOrEqualTo(actual, other));
    }
    return myself;
  }

  /// Same assertion as [#isAfterOrEqualTo(LocalDate)] but the [LocalDate] is built from given String, which must follow
  /// [ISO LocalDate format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE)
  /// to allow calling [LocalDate#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid conversion
  /// assertThat(parse("2000-01-01")).isAfterOrEqualTo("2000-01-01")
  ///                                .isAfterOrEqualTo("1999-12-31");
  /// ```
  ///
  /// @param localDateAsString String representing a [LocalDate].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDate].
  /// @throws AssertionError if the actual `LocalDate` is not after or equals to the [LocalDate] built from
  ///           given String.
  public SELF isAfterOrEqualTo(String localDateAsString) {
    assertLocalDateAsStringParameterIsNotNull(localDateAsString);
    return isAfterOrEqualTo(parse(localDateAsString));
  }

  /// Verifies that the actual `LocalDate` is **strictly** after the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("2000-01-01")).isAfter(parse("1999-12-31"));
  /// ```
  ///
  /// @param other the given [LocalDate].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws IllegalArgumentException if other `LocalDate` is `null`.
  /// @throws AssertionError if the actual `LocalDate` is not strictly after the given one.
  public SELF isAfter(LocalDate other) {
    Objects.instance().assertNotNull(info, actual);
    assertLocalDateParameterIsNotNull(other);
    if (!actual.isAfter(other)) {
      throw Failures.instance().failure(info, shouldBeAfter(actual, other));
    }
    return myself;
  }

  /// Same assertion as [#isAfter(LocalDate)] but the [LocalDate] is built from given a String that must follow
  /// [ISO LocalDate format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE)
  /// to allow calling [LocalDate#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid conversion
  /// assertThat(parse("2000-01-01")).isAfter("1999-12-31");
  /// ```
  ///
  /// @param localDateAsString String representing a [LocalDate].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDate].
  /// @throws AssertionError if the actual `LocalDate` is not strictly after the [LocalDate] built
  ///           from given String.
  public SELF isAfter(String localDateAsString) {
    assertLocalDateAsStringParameterIsNotNull(localDateAsString);
    return isAfter(parse(localDateAsString));
  }

  /// Same assertion as [#isEqualTo(Object)] (where Object is expected to be [LocalDate]) but here you pass [LocalDate]
  /// String representation that must follow
  /// [ISO LocalDate format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE)
  /// to allow calling [LocalDate#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid writing the code to perform the conversion
  /// assertThat(parse("2000-01-01")).isEqualTo("2000-01-01");
  /// ```
  ///
  /// @param localDateAsString String representing a [LocalDate].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDate].
  /// @throws AssertionError if the actual `LocalDate` is not equal to the [LocalDate] built from
  ///           given String.
  public SELF isEqualTo(String localDateAsString) {
    assertLocalDateAsStringParameterIsNotNull(localDateAsString);
    return isEqualTo(parse(localDateAsString));
  }

  /// Same assertion as [#isNotEqualTo(Object)] (where Object is expected to be [LocalDate]) but here you pass
  /// [LocalDate] String representation that must follow
  /// [ISO LocalDate format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE)
  /// to allow calling [LocalDate#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid writing the code to perform the conversion
  /// assertThat(parse("2000-01-01")).isNotEqualTo("2000-01-15");
  /// ```
  ///
  /// @param localDateAsString String representing a [LocalDate].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDate].
  /// @throws AssertionError if the actual `LocalDate` is equal to the [LocalDate] built from given
  ///           String.
  public SELF isNotEqualTo(String localDateAsString) {
    assertLocalDateAsStringParameterIsNotNull(localDateAsString);
    return isNotEqualTo(parse(localDateAsString));
  }

  /// Same assertion as [#isIn(Object...)] (where Objects are expected to be [LocalDate]) but here you pass [LocalDate]
  /// String representations that must follow
  /// [ISO LocalDate format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE)
  /// to allow calling [LocalDate#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String based representation of LocalDate
  /// assertThat(parse("2000-01-01")).isIn("1999-12-31", "2000-01-01");
  /// ```
  ///
  /// @param localDatesAsString String array representing [LocalDate]s.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDate].
  /// @throws AssertionError if the actual `LocalDate` is not in the [LocalDate]s built from given
  ///           Strings.
  public SELF isIn(String... localDatesAsString) {
    checkIsNotNullAndNotEmpty(localDatesAsString);
    return isIn(convertToLocalDateArray(localDatesAsString));
  }

  /// Same assertion as [#isNotIn(Object...)] (where Objects are expected to be [LocalDate]) but here you pass
  /// [LocalDate] String representations that must follow
  /// [ISO LocalDate format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE)
  /// to allow calling [LocalDate#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String based representation of LocalDate
  /// assertThat(parse("2000-01-01")).isNotIn("1999-12-31", "2000-01-02");
  /// ```
  ///
  /// @param localDatesAsString Array of String representing a [LocalDate].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDate].
  /// @throws AssertionError if the actual `LocalDate` is in the [LocalDate]s built from given
  ///           Strings.
  public SELF isNotIn(String... localDatesAsString) {
    checkIsNotNullAndNotEmpty(localDatesAsString);
    return isNotIn(convertToLocalDateArray(localDatesAsString));
  }

  /// Verifies that the actual `LocalDate` is strictly in the past.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(LocalDate.now().minusDays(1)).isInThePast();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws AssertionError if the actual `LocalDate` is not in the past.
  /// @since 3.25.0
  public SELF isInThePast() {
    Objects.instance().assertNotNull(info, actual);
    if (!actual.isBefore(LocalDate.now())) throw Failures.instance().failure(info, shouldBeInThePast(actual));
    return myself;
  }

  /// Verifies that the actual `LocalDate` is today, that is matching current year, month and day.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(LocalDate.now()).isToday();
  ///
  /// // assertion will fail
  /// assertThat(theFellowshipOfTheRing.getReleaseDate()).isToday();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws AssertionError if the actual `LocalDate` is not today.
  public SELF isToday() {
    Objects.instance().assertNotNull(info, actual);
    if (!actual.isEqual(LocalDate.now())) throw Failures.instance().failure(info, shouldBeToday(actual));
    return myself;
  }

  /// Verifies that the actual `LocalDate` is strictly in the future.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(LocalDate.now().plusDays(1)).isInTheFuture();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws AssertionError if the actual `LocalDate` is not in the future.
  /// @since 3.25.0
  public SELF isInTheFuture() {
    Objects.instance().assertNotNull(info, actual);
    if (!actual.isAfter(LocalDate.now())) throw Failures.instance().failure(info, shouldBeInTheFuture(actual));
    return myself;
  }

  /// Verifies that the actual [LocalDate] is in the \[start, end] period (start and end included).
  ///
  /// Example:
  /// ```java
  /// LocalDate localDate = LocalDate.now();
  ///
  /// // assertions succeed:
  /// assertThat(localDate).isBetween(localDate.minusDays(1), localDate.plusDays(1))
  ///                      .isBetween(localDate, localDate.plusDays(1))
  ///                      .isBetween(localDate.minusDays(1), localDate)
  ///                      .isBetween(localDate, localDate);
  ///
  /// // assertions fail:
  /// assertThat(localDate).isBetween(localDate.minusDays(10), localDate.minusDays(1));
  /// assertThat(localDate).isBetween(localDate.plusDays(1), localDate.plusDays(10));
  /// ```
  ///
  /// @param startInclusive the start value (inclusive), expected not to be null.
  /// @param endInclusive the end value (inclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws AssertionError if the actual value is not in \[start, end] period.
  /// @since 3.7.1
  public SELF isBetween(LocalDate startInclusive, LocalDate endInclusive) {
    comparables.assertIsBetween(info, actual, startInclusive, endInclusive, true, true);
    return myself;
  }

  /// Same assertion as [#isBetween(LocalDate, LocalDate)] but here you pass [LocalDate] String representations which
  /// must follow
  /// [ISO LocalDate format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE)
  /// to allow calling [LocalDate#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// LocalDate firstOfJanuary2000 = LocalDate.parse("2000-01-01");
  ///
  /// // assertions succeed:
  /// assertThat(firstOfJanuary2000).isBetween("1999-01-01", "2001-01-01")
  ///                               .isBetween("2000-01-01", "2001-01-01")
  ///                               .isBetween("1999-01-01", "2000-01-01")
  ///                               .isBetween("2000-01-01", "2000-01-01");
  ///
  /// // assertion fails:
  /// assertThat(firstOfJanuary2000).isBetween("1999-01-01", "1999-12-31");
  /// ```
  ///
  /// @param startInclusive the start value (inclusive), expected not to be null.
  /// @param endInclusive the end value (inclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given String can't be converted to a [LocalDate].
  /// @throws AssertionError if the actual value is not in \[start, end] period.
  /// @since 3.7.1
  public SELF isBetween(String startInclusive, String endInclusive) {
    return isBetween(parse(startInclusive), parse(endInclusive));
  }

  /// Verifies that the actual [LocalDate] is in the `]start, end[` period (start and end excluded).
  ///
  /// Example:
  /// ```java
  /// LocalDate localDate = LocalDate.now();
  ///
  /// // assertion succeeds:
  /// assertThat(localDate).isStrictlyBetween(localDate.minusDays(1), localDate.plusDays(1));
  ///
  /// // assertions fail:
  /// assertThat(localDate).isStrictlyBetween(localDate.minusDays(10), localDate.minusDays(1));
  /// assertThat(localDate).isStrictlyBetween(localDate.plusDays(1), localDate.plusDays(10));
  /// assertThat(localDate).isStrictlyBetween(localDate, localDate.plusDays(1));
  /// assertThat(localDate).isStrictlyBetween(localDate.minusDays(1), localDate);
  /// ```
  ///
  /// @param startExclusive the start value (exclusive), expected not to be null.
  /// @param endExclusive the end value (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws AssertionError if the actual value is not in `]start, end[` period.
  /// @since 3.7.1
  public SELF isStrictlyBetween(LocalDate startExclusive, LocalDate endExclusive) {
    comparables.assertIsBetween(info, actual, startExclusive, endExclusive, false, false);
    return myself;
  }

  /// Same assertion as [#isStrictlyBetween(LocalDate, LocalDate)] but here you pass [LocalDate] String representations
  /// which must follow
  /// [ISO LocalDate format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE)
  /// to allow calling [LocalDate#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// LocalDate firstOfJanuary2000 = LocalDate.parse("2000-01-01");
  ///
  /// // assertion succeeds:
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("1999-01-01", "2001-01-01");
  ///
  /// // assertions fail:
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("1999-01-01", "1999-12-31");
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("2000-01-01", "2001-01-01");
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("1999-01-01", "2000-01-01");
  /// ```
  ///
  /// @param startExclusive the start value (exclusive), expected not to be null.
  /// @param endExclusive the end value (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given String can't be converted to a [LocalDate].
  /// @throws AssertionError if the actual value is not in `]start, end[` period.
  /// @since 3.7.1
  public SELF isStrictlyBetween(String startExclusive, String endExclusive) {
    return isStrictlyBetween(parse(startExclusive), parse(endExclusive));
  }

  /// Verifies that actual `LocalDate` is in the given year.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalDate.of(2000, 12, 31)).hasYear(2000);
  ///
  /// // Assertion fails:
  /// assertThat(LocalDate.of(2000, 12, 31)).hasYear(2001);
  /// ```
  ///
  /// @param year the given year.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws AssertionError if the actual `LocalDate` is not in the given year.
  /// @since 3.23.0
  public SELF hasYear(int year) {
    Objects.instance().assertNotNull(info, actual);
    if (actual.getYear() != year) {
      throw Failures.instance().failure(info, shouldHaveDateField(actual, "year", year));
    }
    return myself;
  }

  /// Verifies that actual `LocalDate` is in the given month.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalDate.of(2000, 12, 31)).hasMonth(Month.DECEMBER);
  ///
  /// // Assertion fails:
  /// assertThat(LocalDate.of(2000, 12, 31)).hasMonth(Month.JANUARY);
  /// ```
  ///
  /// @param month the given [Month].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws AssertionError if the actual `LocalDate` is not in the given month.
  /// @since 3.23.0
  public SELF hasMonth(Month month) {
    Objects.instance().assertNotNull(info, actual);
    if (!actual.getMonth().equals(month)) {
      throw Failures.instance().failure(info, shouldHaveMonth(actual, month));
    }
    return myself;
  }

  /// Verifies that actual `LocalDate` is in the given month.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalDate.of(2000, 12, 31)).hasMonthValue(12);
  ///
  /// // Assertion fails:
  /// assertThat(LocalDate.of(2000, 12, 31)).hasMonthValue(11);
  /// ```
  ///
  /// @param month the given month's value between 1 and 12 inclusive.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws AssertionError if the actual `LocalDate` is not in the given month.
  /// @since 3.23.0
  public SELF hasMonthValue(int month) {
    Objects.instance().assertNotNull(info, actual);
    if (actual.getMonthValue() != month) {
      throw Failures.instance().failure(info, shouldHaveDateField(actual, "month", month));
    }
    return myself;
  }

  /// Verifies that actual `LocalDate` is on the given day.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalDate.of(2000, 12, 31)).hasDayOfMonth(31);
  ///
  /// // Assertion fails:
  /// assertThat(LocalDate.of(2000, 12, 31)).hasDayOfMonth(1);
  /// ```
  ///
  /// @param day the given numeric day.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDate` is `null`.
  /// @throws AssertionError if the actual `LocalDate` is not on the given day.
  /// @since 3.23.0
  public SELF hasDayOfMonth(int day) {
    Objects.instance().assertNotNull(info, actual);
    if (actual.getDayOfMonth() != day) {
      throw Failures.instance().failure(info, shouldHaveDateField(actual, "day", day));
    }
    return myself;
  }

  /// {@inheritDoc}
  @Override
  protected LocalDate parse(String localDateAsString) {
    return LocalDate.parse(localDateAsString);
  }

  private static Object[] convertToLocalDateArray(String... localDatesAsString) {
    return Arrays.stream(localDatesAsString).map(LocalDate::parse).toArray();
  }

  private void checkIsNotNullAndNotEmpty(Object[] values) {
    checkArgument(values != null, "The given LocalDate array should not be null");
    checkArgument(values.length > 0, "The given LocalDate array should not be empty");
  }

  /// Check that the [LocalDate] string representation to compare actual [LocalDate] to is not null,
  /// otherwise throws a [IllegalArgumentException] with an explicit message
  ///
  /// @param localDateAsString String representing the [LocalDate] to compare actual with
  /// @throws IllegalArgumentException with an explicit message if the given [String] is null
  private static void assertLocalDateAsStringParameterIsNotNull(String localDateAsString) {
    checkArgument(localDateAsString != null,
                  "The String representing the LocalDate to compare actual with should not be null");
  }

  /// Check that the [LocalDate] to compare actual [LocalDate] to is not null, in that case throws a
  /// [IllegalArgumentException] with an explicit message
  ///
  /// @param other the [LocalDate] to check
  /// @throws IllegalArgumentException with an explicit message if the given [LocalDate] is null
  private static void assertLocalDateParameterIsNotNull(LocalDate other) {
    checkArgument(other != null, NULL_LOCAL_DATE_TIME_PARAMETER_MESSAGE);
  }

}
