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

import static java.time.Clock.systemUTC;
import static java.time.LocalDateTime.now;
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

import java.time.LocalDateTime;
import java.time.Month;
import java.time.chrono.ChronoLocalDateTime;
import java.util.Arrays;

import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.data.TemporalOffset;
import org.assertj.core.data.TemporalUnitOffset;
import org.assertj.core.error.AssertionErrorCreator;

/// Assertions for [LocalDateTime] type from new Date & Time API introduced in Java 8.
///
/// @author Paweł Stawicki
/// @author Joel Costigliola
/// @author Marcin Zajączkowski
/// @author Nikolaos Georgiou
/// @param <SELF> the "self" type of this assertion class.
public abstract class AbstractLocalDateTimeAssert<SELF extends AbstractLocalDateTimeAssert<SELF>> extends
    AbstractTemporalAssert<SELF, LocalDateTime> {

  private static final ComparisonStrategy DEFAULT_COMPARISON_STRATEGY = timeLineComparisonStrategy(ChronoLocalDateTime.timeLineOrder(),
                                                                                                   "ChronoLocalDateTime.timeLineOrder()");

  /// Creates a new [org.assertj.core.api.AbstractLocalDateTimeAssert].
  ///
  /// @param selfType the "self type"
  /// @param actual the actual value to verify
  protected AbstractLocalDateTimeAssert(LocalDateTime actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the actual `LocalDateTime` is **strictly** before the given one according to the
  /// [ChronoLocalDateTime#timeLineOrder()] comparator which is consistent with
  /// [LocalDateTime#isBefore(ChronoLocalDateTime)].
  ///
  /// [ChronoLocalDateTime#timeLineOrder()] compares `LocalDateTime` in time-line order **ignoring the chronology**,
  /// this is equivalent to comparing the epoch-day and nano-of-day.
  ///
  /// This behaviour can be overridden by [AbstractLocalDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("2000-01-01T23:59:59")).isBefore(parse("2000-01-02T00:00:00"));
  /// ```
  ///
  /// @param other the given [LocalDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws IllegalArgumentException if other `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not strictly before the given one.
  public SELF isBefore(LocalDateTime other) {
    assertLocalDateTimeParameterIsNotNull(other);
    return executeAssertion(() -> assertIsBefore(info, comparisonStrategy, actual, other));
  }

  /// Same assertion as [#isBefore(LocalDateTime)] but the [LocalDateTime] is built from given String, which must follow
  /// [ISO LocalDateTime
  /// format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE_TIME)
  /// to allow calling [LocalDateTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid writing the code to perform the conversion
  /// assertThat(parse("2000-01-01T23:59:59")).isBefore("2000-01-02T00:00:00");
  /// ```
  ///
  /// @param localDateTimeAsString String representing a [LocalDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDateTime].
  /// @throws AssertionError if the actual `LocalDateTime` is not strictly before the [LocalDateTime] built
  ///           from given String.
  public SELF isBefore(String localDateTimeAsString) {
    assertLocalDateTimeAsStringParameterIsNotNull(localDateTimeAsString);
    return isBefore(parse(localDateTimeAsString));
  }

  /// Verifies that the actual `LocalDateTime` is before or equals to the given one according to the
  /// [ChronoLocalDateTime#timeLineOrder()] comparator which is consistent with
  /// [LocalDateTime#isBefore(ChronoLocalDateTime)].
  ///
  /// [ChronoLocalDateTime#timeLineOrder()] compares `LocalDateTime` in time-line order **ignoring the chronology**,
  /// this is equivalent to comparing the epoch-day and nano-of-day.
  ///
  /// This behaviour can be overridden by [AbstractLocalDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("2000-01-01T23:59:59")).isBeforeOrEqualTo(parse("2000-01-01T23:59:59"))
  ///                                         .isBeforeOrEqualTo(parse("2000-01-02T00:00:00"));
  /// ```
  ///
  /// @param other the given [LocalDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws IllegalArgumentException if other `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not before or equals to the given one.
  public SELF isBeforeOrEqualTo(LocalDateTime other) {
    assertLocalDateTimeParameterIsNotNull(other);
    return executeAssertion(() -> assertIsBeforeOrEqualTo(info, comparisonStrategy, actual, other));
  }

  /// Same assertion as [#isBeforeOrEqualTo(LocalDateTime)] but the [LocalDateTime] is built from given String, which
  /// must follow
  /// [ISO LocalDateTime
  /// format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE_TIME)
  /// to allow calling [LocalDateTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid conversion
  /// assertThat(parse("2000-01-01T23:59:59")).isBeforeOrEqualTo("2000-01-01T23:59:59")
  ///                                         .isBeforeOrEqualTo("2000-01-02T00:00:00");
  /// ```
  ///
  /// @param localDateTimeAsString String representing a [LocalDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDateTime].
  /// @throws AssertionError if the actual `LocalDateTime` is not before or equals to the [LocalDateTime]
  ///           built from given String.
  public SELF isBeforeOrEqualTo(String localDateTimeAsString) {
    assertLocalDateTimeAsStringParameterIsNotNull(localDateTimeAsString);
    return isBeforeOrEqualTo(parse(localDateTimeAsString));
  }

  /// Verifies that the actual `LocalDateTime` is after or equals to the given one according to the
  /// [ChronoLocalDateTime#timeLineOrder()] comparator which is consistent with
  /// [LocalDateTime#isAfter(ChronoLocalDateTime)].
  ///
  /// [ChronoLocalDateTime#timeLineOrder()] compares `LocalDateTime` in time-line order **ignoring the chronology**,
  /// this is equivalent to comparing the epoch-day and nano-of-day.
  ///
  /// This behaviour can be overridden by [AbstractLocalDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("2000-01-01T00:00:00")).isAfterOrEqualTo(parse("2000-01-01T00:00:00"))
  ///                                         .isAfterOrEqualTo(parse("1999-12-31T23:59:59"));
  /// ```
  ///
  /// @param other the given [LocalDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws IllegalArgumentException if other `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not after or equals to the given one.
  public SELF isAfterOrEqualTo(LocalDateTime other) {
    assertLocalDateTimeParameterIsNotNull(other);
    return executeAssertion(() -> assertIsAfterOrEqualTo(info, comparisonStrategy, actual, other));
  }

  /// Same assertion as [#isAfterOrEqualTo(LocalDateTime)] but the [LocalDateTime] is built from given String, which
  /// must follow
  /// [ISO LocalDateTime
  /// format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE_TIME)
  /// to allow calling [LocalDateTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid conversion
  /// assertThat(parse("2000-01-01T00:00:00")).isAfterOrEqualTo("2000-01-01T00:00:00")
  ///                                         .isAfterOrEqualTo("1999-12-31T23:59:59");
  /// ```
  ///
  /// @param localDateTimeAsString String representing a [LocalDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDateTime].
  /// @throws AssertionError if the actual `LocalDateTime` is not after or equals to the [LocalDateTime]
  ///           built from given String.
  public SELF isAfterOrEqualTo(String localDateTimeAsString) {
    assertLocalDateTimeAsStringParameterIsNotNull(localDateTimeAsString);
    return isAfterOrEqualTo(parse(localDateTimeAsString));
  }

  /// Verifies that the actual `LocalDateTime` is **strictly** after the given one according to the
  /// [ChronoLocalDateTime#timeLineOrder()] comparator which is consistent with
  /// [LocalDateTime#isAfter(ChronoLocalDateTime)].
  ///
  /// [ChronoLocalDateTime#timeLineOrder()] compares `LocalDateTime` in time-line order **ignoring the chronology**,
  /// this is equivalent to comparing the epoch-day and nano-of-day.
  ///
  /// This behaviour can be overridden by [AbstractLocalDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("2000-01-01T00:00:00")).isAfter(parse("1999-12-31T23:59:59"));
  /// ```
  ///
  /// @param other the given [LocalDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws IllegalArgumentException if other `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not strictly after the given one.
  public SELF isAfter(LocalDateTime other) {
    assertLocalDateTimeParameterIsNotNull(other);
    return executeAssertion(() -> assertIsAfter(info, comparisonStrategy, actual, other));
  }

  /// Same assertion as [#isAfter(LocalDateTime)] but the [LocalDateTime] is built from given a String that must follow
  /// [ISO LocalDateTime
  /// format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE_TIME)
  /// to allow calling [LocalDateTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid conversion
  /// assertThat(parse("2000-01-01T00:00:00")).isAfter("1999-12-31T23:59:59");
  /// ```
  ///
  /// @param localDateTimeAsString String representing a [LocalDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDateTime].
  /// @throws AssertionError if the actual `LocalDateTime` is not strictly after the [LocalDateTime] built
  ///           from given String.
  public SELF isAfter(String localDateTimeAsString) {
    assertLocalDateTimeAsStringParameterIsNotNull(localDateTimeAsString);
    return isAfter(parse(localDateTimeAsString));
  }

  /// Verifies that the actual `LocalDateTime` is equal to the given one according to the
  /// [ChronoLocalDateTime#timeLineOrder()] comparator which is consistent with
  /// [LocalDateTime#isEqual(ChronoLocalDateTime)].
  ///
  /// [ChronoLocalDateTime#timeLineOrder()] compares `LocalDateTime` in time-line order **ignoring the chronology**,
  /// this is equivalent to comparing the epoch-day and nano-of-day.
  ///
  /// This behaviour can be overridden by [AbstractLocalDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("2000-01-01T00:00:00")).isEqualTo(parse("2000-01-01T00:00:00"));
  /// ```
  ///
  /// @param other the given [LocalDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` differs from the given `LocalDateTime`
  ///           according to the comparator in use.
  @Override
  public SELF isEqualTo(Object other) {
    return super.isEqualTo(other);
  }

  /// Same assertion as [#isEqualTo(Object)] (where Object is expected to be [LocalDateTime]) but here you pass
  /// [LocalDateTime] String representation that must follow
  /// [ISO LocalDateTime
  /// format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE_TIME)
  /// to allow calling [LocalDateTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid writing the code to perform the conversion
  /// assertThat(parse("2000-01-01T00:00:00")).isEqualTo("2000-01-01T00:00:00");
  /// ```
  ///
  /// @param dateTimeAsString String representing a [LocalDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDateTime].
  /// @throws AssertionError if the actual `LocalDateTime` is not equal to the [LocalDateTime] built from
  ///           given String.
  public SELF isEqualTo(String dateTimeAsString) {
    assertLocalDateTimeAsStringParameterIsNotNull(dateTimeAsString);
    return isEqualTo(parse(dateTimeAsString));
  }

  /// Verifies that the actual `LocalDateTime` is not equal to the given one according to the
  /// [ChronoLocalDateTime#timeLineOrder()] comparator which is consistent with
  /// [LocalDateTime#isEqual(ChronoLocalDateTime)].
  ///
  /// [ChronoLocalDateTime#timeLineOrder()] compares `LocalDateTime` in time-line order **ignoring the chronology**,
  /// this is equivalent to comparing the epoch-day and nano-of-day.
  ///
  /// This behaviour can be overridden by [AbstractLocalDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("2000-01-01T00:00:00")).isEqualTo(parse("2000-01-01T00:00:00"));
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` equals to the given `LocalDateTime`
  ///           according to the comparator in use.
  @Override
  public SELF isNotEqualTo(Object other) {
    return super.isNotEqualTo(other);
  }

  /// Same assertion as [#isNotEqualTo(Object)] (where Object is expected to be [LocalDateTime]) but here you pass
  /// [LocalDateTime] String representation that must follow
  /// [ISO LocalDateTime
  /// format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE_TIME)
  /// to allow calling [LocalDateTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid writing the code to perform the conversion
  /// assertThat(parse("2000-01-01T00:00:00")).isNotEqualTo("2000-01-15T00:00:00");
  /// ```
  ///
  /// @param dateTimeAsString String representing a [LocalDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDateTime].
  /// @throws AssertionError if the actual `LocalDateTime` is equal to the [LocalDateTime] built from given
  ///           String.
  public SELF isNotEqualTo(String dateTimeAsString) {
    assertLocalDateTimeAsStringParameterIsNotNull(dateTimeAsString);
    return isNotEqualTo(parse(dateTimeAsString));
  }

  /// Same assertion as [#isIn(Object...)] (where Objects are expected to be [LocalDateTime]) but here you pass
  /// [LocalDateTime] String representations that must follow
  /// [ISO LocalDateTime
  /// format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE_TIME)
  /// to allow calling [LocalDateTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String based representation of LocalDateTime
  /// assertThat(parse("2000-01-01T00:00:00")).isIn("1999-12-31T00:00:00", "2000-01-01T00:00:00");
  /// ```
  ///
  /// @param dateTimesAsString String array representing [LocalDateTime]s.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDateTime].
  /// @throws AssertionError if the actual `LocalDateTime` is not in the [LocalDateTime]s built from given
  ///           Strings.
  public SELF isIn(String... dateTimesAsString) {
    checkIsNotNullAndNotEmpty(dateTimesAsString);
    return isIn(convertToLocalDateTimeArray(dateTimesAsString));
  }

  /// Same assertion as [#isNotIn(Object...)] (where Objects are expected to be [LocalDateTime]) but here you pass
  /// [LocalDateTime] String representations that must follow
  /// [ISO LocalDateTime
  /// format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE_TIME)
  /// to allow calling [LocalDateTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String based representation of LocalDateTime
  /// assertThat(parse("2000-01-01T00:00:00")).isNotIn("1999-12-31T00:00:00", "2000-01-02T00:00:00");
  /// ```
  ///
  /// @param dateTimesAsString Array of String representing a [LocalDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalDateTime].
  /// @throws AssertionError if the actual `LocalDateTime` is in the [LocalDateTime]s built from given
  ///           Strings.
  public SELF isNotIn(String... dateTimesAsString) {
    checkIsNotNullAndNotEmpty(dateTimesAsString);
    return isNotIn(convertToLocalDateTimeArray(dateTimesAsString));
  }

  /// Verifies that the actual [LocalDateTime] is close to the current date and time on the UTC timezone, according to
  /// the given [TemporalUnitOffset]. You can build the offset parameter using
  /// [Assertions#within(long, java.time.temporal.TemporalUnit)] or
  /// [Assertions#byLessThan(long, java.time.temporal.TemporalUnit)].
  ///
  /// If the difference is equal to the offset, the assertion succeeds.
  ///
  /// Example:
  /// ```java
  /// LocalDateTime actual = LocalDateTime.now(Clock.systemUTC());
  ///
  /// // assertion will pass as if executed less than one second after actual was built
  /// assertThat(actual).isCloseToUtcNow(within(1, ChronoUnit.SECONDS));
  ///
  /// // assertion will fail
  /// assertThat(actual.plusSeconds(2)).isCloseToUtcNow(within(1, ChronoUnit.SECONDS));
  /// ```
  ///
  /// @param offset The offset used for comparison
  /// @return this assertion object
  /// @throws NullPointerException if `offset` parameter is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not close to the current time by less than the given
  ///           offset.
  public SELF isCloseToUtcNow(TemporalUnitOffset offset) {
    return isCloseTo(now(systemUTC()), offset);
  }

  @Override
  ComparisonStrategy defaultComparisonStrategy() {
    return DEFAULT_COMPARISON_STRATEGY;
  }

  private static Object[] convertToLocalDateTimeArray(String... dateTimesAsString) {
    return Arrays.stream(dateTimesAsString)
                 .map(LocalDateTime::parse)
                 .toArray();
  }

  private void checkIsNotNullAndNotEmpty(Object[] values) {
    checkArgument(values != null, "The given LocalDateTime array should not be null");
    checkArgument(values.length > 0, "The given LocalDateTime array should not be empty");
  }

  /// Check that the [LocalDateTime] string representation to compare actual [LocalDateTime] to is not null,
  /// otherwise throws a [IllegalArgumentException] with an explicit message
  ///
  /// @param localDateTimeAsString String representing the [LocalDateTime] to compare actual with
  /// @throws IllegalArgumentException with an explicit message if the given [String] is null
  private static void assertLocalDateTimeAsStringParameterIsNotNull(String localDateTimeAsString) {
    checkArgument(localDateTimeAsString != null,
                  "The String representing the LocalDateTime to compare actual with should not be null");
  }

  /// Check that the [LocalDateTime] to compare actual [LocalDateTime] to is not null, in that case throws a
  /// [IllegalArgumentException] with an explicit message
  ///
  /// @param other the [LocalDateTime] to check
  /// @throws IllegalArgumentException with an explicit message if the given [LocalDateTime] is null
  private static void assertLocalDateTimeParameterIsNotNull(LocalDateTime other) {
    checkArgument(other != null, "The LocalDateTime to compare actual with should not be null");
  }

  /// Verifies that the actual `LocalDateTime` is strictly in the past.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(LocalDateTime.now().minusMinutes(1)).isInThePast();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not in the past.
  /// @since 3.25.0
  public SELF isInThePast() {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (!actual.isBefore(LocalDateTime.now()))
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeInThePast(actual));
    });
  }

  /// Verifies that the actual `LocalDateTime` is strictly in the future.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(LocalDateTime.now().plusMinutes(1)).isInTheFuture();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not in the future.
  /// @since 3.25.0
  public SELF isInTheFuture() {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (!actual.isAfter(LocalDateTime.now()))
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeInTheFuture(actual));
    });
  }

  /// Verifies that the actual [LocalDateTime] is in the \[start, end] period (start and end included) according to the
  /// [ChronoLocalDateTime#timeLineOrder()] comparator.
  ///
  /// [ChronoLocalDateTime#timeLineOrder()] compares `LocalDateTime` in time-line order **ignoring the chronology**,
  /// this is equivalent to comparing the epoch-day and nano-of-day.
  ///
  /// This behaviour can be overridden by [AbstractLocalDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example:
  /// ```java
  /// LocalDateTime localDateTime = LocalDateTime.now();
  ///
  /// // assertions succeed:
  /// assertThat(localDateTime).isBetween(localDateTime.minusSeconds(1), localDateTime.plusSeconds(1))
  ///                          .isBetween(localDateTime, localDateTime.plusSeconds(1))
  ///                          .isBetween(localDateTime.minusSeconds(1), localDateTime)
  ///                          .isBetween(localDateTime, localDateTime);
  ///
  /// // assertions fail:
  /// assertThat(localDateTime).isBetween(localDateTime.minusSeconds(10), localDateTime.minusSeconds(1));
  /// assertThat(localDateTime).isBetween(localDateTime.plusSeconds(1), localDateTime.plusSeconds(10));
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
  public SELF isBetween(LocalDateTime startInclusive, LocalDateTime endInclusive) {
    return executeAssertion(() -> assertIsBetween(info, comparisonStrategy, actual, startInclusive, endInclusive));
  }

  /// Same assertion as [#isBetween(LocalDateTime, LocalDateTime)] but here you pass [LocalDateTime] String
  /// representations which must follow
  /// [ISO LocalDateTime
  /// format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE_TIME)
  /// to allow calling [LocalDateTime#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// LocalDateTime firstOfJanuary2000 = LocalDateTime.parse("2000-01-01T00:00:00");
  ///
  /// // assertions succeed:
  /// assertThat(firstOfJanuary2000).isBetween("1999-12-31T23:59:59", "2000-01-01T00:00:01")
  ///                               .isBetween("2000-01-01T00:00:00", "2000-01-01T00:00:01")
  ///                               .isBetween("1999-12-31T23:59:59", "2000-01-01T00:00:00")
  ///                               .isBetween("2000-01-01T00:00:00", "2000-01-01T00:00:00");
  ///
  /// // assertion fails:
  /// assertThat(firstOfJanuary2000).isBetween("1999-01-01T00:00:01", "1999-12-31T23:59:59");
  /// ```
  ///
  /// @param startInclusive the start value (inclusive), expected not to be null.
  /// @param endInclusive the end value (inclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given String can't be converted to a
  ///           [LocalDateTime].
  /// @throws AssertionError if the actual value is not in \[start, end] period.
  /// @since 3.7.1
  public SELF isBetween(String startInclusive, String endInclusive) {
    return isBetween(parse(startInclusive), parse(endInclusive));
  }

  /// Verifies that the actual [LocalDateTime] is in the `]start, end[` period (start and end excluded) according to the
  /// [ChronoLocalDateTime#timeLineOrder()] comparator.
  ///
  /// [ChronoLocalDateTime#timeLineOrder()] compares `LocalDateTime` in time-line order **ignoring the chronology**,
  /// this is equivalent to comparing the epoch-day and nano-of-day.
  ///
  /// This behaviour can be overridden by [AbstractLocalDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example:
  /// ```java
  /// LocalDateTime localDateTime = LocalDateTime.now();
  ///
  /// // assertion succeeds:
  /// assertThat(localDateTime).isStrictlyBetween(localDateTime.minusSeconds(1), localDateTime.plusSeconds(1));
  ///
  /// // assertions fail:
  /// assertThat(localDateTime).isStrictlyBetween(localDateTime.minusSeconds(10), localDateTime.minusSeconds(1));
  /// assertThat(localDateTime).isStrictlyBetween(localDateTime.plusSeconds(1), localDateTime.plusSeconds(10));
  /// assertThat(localDateTime).isStrictlyBetween(localDateTime, localDateTime.plusSeconds(1));
  /// assertThat(localDateTime).isStrictlyBetween(localDateTime.minusSeconds(1), localDateTime);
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
  public SELF isStrictlyBetween(LocalDateTime startExclusive, LocalDateTime endExclusive) {
    return executeAssertion(() -> assertIsStrictlyBetween(info, comparisonStrategy, actual, startExclusive, endExclusive));
  }

  /// Same assertion as [#isStrictlyBetween(LocalDateTime, LocalDateTime)] but here you pass [LocalDateTime] String
  /// representations which must follow
  /// [ISO LocalDateTime
  /// format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_DATE_TIME)
  /// to allow calling [LocalDateTime#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// LocalDateTime firstOfJanuary2000 = LocalDateTime.parse("2000-01-01T00:00:00");
  ///
  /// // assertion succeeds:
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("1999-12-31T23:59:59", "2000-01-01T00:00:01");
  ///
  /// // assertions fail:
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("1999-01-01T00:00:01", "1999-12-31T23:59:59");
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("2000-01-01T00:00:00", "2000-01-01T00:00:01");
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("1999-12-31T23:59:59", "2000-01-01T00:00:00");
  /// ```
  ///
  /// @param startExclusive the start value (exclusive), expected not to be null.
  /// @param endExclusive the end value (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given String can't be converted to a
  ///           [LocalDateTime].
  /// @throws AssertionError if the actual value is not in `]start, end[` period.
  /// @since 3.7.1
  public SELF isStrictlyBetween(String startExclusive, String endExclusive) {
    return isStrictlyBetween(parse(startExclusive), parse(endExclusive));
  }

  /// Verifies that actual `LocalDateTime` is in the given year.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalDateTime.of(2002, 1, 1, 0, 0, 0)).hasYear(2002);
  ///
  /// // Assertion fails:
  /// assertThat(LocalDate.of(2002, 1, 1, 0, 0, 0)).hasYear(2001);
  /// ```
  ///
  /// @param year the given year.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not in the given year.
  /// @since 3.23.0
  public SELF hasYear(int year) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (actual.getYear() != year) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldHaveDateField(actual, "year", year));
      }
    });
  }

  /// Verifies that actual [LocalDateTime] is in the given [Month].
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalDateTime.of(2022, Month.APRIL, 16, 20, 18, 59)).hasMonth(Month.APRIL);
  ///
  /// // Assertion fails:
  /// assertThat(LocalDateTime.of(2022, Month.APRIL, 16, 20, 18, 59)).hasMonth(Month.MAY);
  /// ```
  ///
  /// @param month the given [Month].
  /// @return this assertion object.
  /// @throws IllegalArgumentException if the given Month is null.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not in the given `Month`.
  /// @since 3.23.0
  public SELF hasMonth(Month month) {
    checkArgument(month != null, "The given Month should not be null");
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (!actual.getMonth().equals(month)) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldHaveMonth(actual, month));
      }
    });
  }

  /// Verifies that actual [LocalDateTime] has same month value.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalDateTime.of(2000, 12, 31, 23, 59, 59)).hasMonthValue(12);
  ///
  /// // Assertion fails:
  /// assertThat(LocalDateTime.of(2000, 12, 31, 23, 59, 59)).hasMonthValue(3);
  /// ```
  ///
  /// @param monthVal the given month value between 1 and 12 inclusive.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not equal with month field.
  /// @since 3.23.0
  public SELF hasMonthValue(int monthVal) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (actual.getMonthValue() != monthVal) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldHaveDateField(actual, "month", monthVal));
      }
    });
  }

  /// Verifies that actual `LocalDateTime` is in the given day of month.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalDateTime.of(2002, 1, 1, 0, 0, 0)).hasDayOfMonth(1);
  ///
  /// // Assertion fails:
  /// assertThat(LocalDate.of(2002, 1, 1, 0, 0, 0)).hasDayOfMonth(2);
  /// ```
  ///
  /// @param dayOfMonth the given numeric day.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not in the given day of month.
  /// @since 3.23.0
  public SELF hasDayOfMonth(int dayOfMonth) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (actual.getDayOfMonth() != dayOfMonth) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldHaveDateField(actual, "day of month", dayOfMonth));
      }
    });
  }

  /// Verifies that actual `LocalDateTime` is in the given hour.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalDateTime.of(2021, 12, 31, 23, 59, 59)).hasHour(23);
  ///
  /// // Assertion fails:
  /// assertThat(LocalDateTime.of(2021, 12, 31, 23, 59, 59)).hasHour(22);
  /// ```
  ///
  /// @param hour the given hour.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not in the given hour.
  /// @since 3.23.0
  public SELF hasHour(int hour) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (actual.getHour() != hour) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldHaveDateField(actual, "hour", hour));
      }
    });
  }

  /// Verifies that actual `LocalDateTime` is in the given minute.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalDateTime.of(2021, 12, 31, 23, 59, 00)).hasMinute(59);
  ///
  /// // Assertion fails:
  /// assertThat(LocalDateTime.of(2021, 12, 31, 23, 59, 00)).hasMinute(58);
  /// ```
  ///
  /// @param minute the given minute.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not in the given minute.
  /// @since 3.23.0
  public SELF hasMinute(int minute) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (actual.getMinute() != minute) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldHaveDateField(actual, "minute", minute));
      }
    });
  }

  /// Verifies that actual `LocalDateTime` is in the given second.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalDateTime.of(2021, 12, 31, 23, 59, 00)).hasSecond(00);
  ///
  /// // Assertion fails:
  /// assertThat(LocalDateTime.of(2021, 12, 31, 23, 59, 00)).hasSecond(17);
  /// ```
  ///
  /// @param second the given second.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not in the given second.
  /// @since 3.23.0
  public SELF hasSecond(int second) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (actual.getSecond() != second) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldHaveDateField(actual, "second", second));
      }
    });
  }

  /// Verifies that actual `LocalDateTime` is in the given nanosecond.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalDateTime.of(2021, 12, 31, 23, 59, 15)).hasNano(15);
  ///
  /// // Assertion fails:
  /// assertThat(LocalDateTime.of(2021, 12, 31, 23, 59, 00)).hasNano(15);
  /// ```
  ///
  /// @param nano the given second.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not in the given nanosecond.
  /// @since 3.23.0
  public SELF hasNano(int nano) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (actual.getNano() != nano) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldHaveDateField(actual, "nanosecond", nano));
      }
    });
  }

  /// Verifies that the actual [LocalDateTime] is close to the other according to the given [TemporalOffset].
  ///
  /// You can build the offset parameter using [Assertions#within(long, java.time.temporal.TemporalUnit)] or
  /// [Assertions#byLessThan(long, java.time.temporal.TemporalUnit)].
  ///
  /// Example:
  /// ```java
  /// LocalDateTime localDateTime = LocalDateTime.now();
  ///
  /// // assertion succeeds:
  /// assertThat(localDateTime).isCloseTo(localDateTime.plusHours(1), within(32, ChronoUnit.MINUTES));
  ///
  /// // assertion fails:
  /// assertThat(localDateTime).isCloseTo(localDateTime.plusHours(1), within(10, ChronoUnit.SECONDS));
  /// ```
  ///
  /// @param other the localDateTime to compare actual to
  /// @param offset the offset used for comparison
  /// @return this assertion object
  /// @throws NullPointerException if `LocalDateTime` or `TemporalOffset` parameter is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is `null`.
  /// @throws AssertionError if the actual `LocalDateTime` is not close to the given one for a provided offset.
  @Override
  public SELF isCloseTo(LocalDateTime other, TemporalOffset<? super LocalDateTime> offset) {
    return super.isCloseTo(other, offset);
  }

  /// {@inheritDoc}
  @Override
  protected LocalDateTime parse(String localDateTimeAsString) {
    return LocalDateTime.parse(localDateTimeAsString);
  }

}
