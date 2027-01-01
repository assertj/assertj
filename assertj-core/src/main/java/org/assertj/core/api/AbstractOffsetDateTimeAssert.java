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
import static java.time.OffsetDateTime.now;
import static org.assertj.core.error.ShouldBeAtSameInstant.shouldBeAtSameInstant;
import static org.assertj.core.error.ShouldBeEqualIgnoringHours.shouldBeEqualIgnoringHours;
import static org.assertj.core.error.ShouldBeEqualIgnoringMinutes.shouldBeEqualIgnoringMinutes;
import static org.assertj.core.error.ShouldBeEqualIgnoringNanos.shouldBeEqualIgnoringNanos;
import static org.assertj.core.error.ShouldBeEqualIgnoringSeconds.shouldBeEqualIgnoringSeconds;
import static org.assertj.core.error.ShouldBeEqualIgnoringTimezone.shouldBeEqualIgnoringTimezone;
import static org.assertj.core.error.ShouldBeInTheFuture.shouldBeInTheFuture;
import static org.assertj.core.error.ShouldBeInThePast.shouldBeInThePast;
import static org.assertj.core.util.Preconditions.checkArgument;

import java.time.OffsetDateTime;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.data.TemporalOffset;
import org.assertj.core.data.TemporalUnitOffset;
import org.assertj.core.internal.Comparables;
import org.assertj.core.internal.ComparatorBasedComparisonStrategy;
import org.assertj.core.internal.Failures;
import org.assertj.core.internal.Objects;
import org.assertj.core.internal.OffsetDateTimeByInstantComparator;

/// Assertions for [java.time.OffsetDateTime] type from new Date & Time API introduced in Java 8.
///
/// @author Paweł Stawicki
/// @author Joel Costigliola
/// @author Marcin Zajączkowski
/// @author Nikolaos Georgiou
/// @param <SELF> the "self" type of this assertion class.
public abstract class AbstractOffsetDateTimeAssert<SELF extends AbstractOffsetDateTimeAssert<SELF>> extends
    AbstractTemporalAssert<SELF, OffsetDateTime> {

  public static final String NULL_OFFSET_DATE_TIME_PARAMETER_MESSAGE = "The OffsetDateTime to compare actual with should not be null";

  /// Creates a new [org.assertj.core.api.AbstractOffsetDateTimeAssert].
  ///
  /// @param selfType the "self type"
  /// @param actual the actual value to verify
  protected AbstractOffsetDateTimeAssert(OffsetDateTime actual, Class<?> selfType) {
    super(actual, selfType);
    comparables = buildDefaultComparables();
  }

  /// Verifies that the actual `OffsetDateTime` is **strictly** before the given one according to the comparator in use.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// // assertion succeeds
  /// assertThat(parse("2000-01-01T01:00:00Z")).isBefore(parse("2020-01-01T01:00:00Z"));
  ///
  /// // assertions fail
  /// assertThat(parse("2000-01-01T01:00:00Z")).isBefore(parse("1999-01-01T01:00:00Z"));
  /// assertThat(parse("2000-01-01T01:00:00Z")).isBefore(parse("2000-01-01T01:00:00Z"));
  /// // fails because both OffsetDateTime refer to the same instant (on different offsets)
  /// assertThat(parse("2000-01-01T01:00:00Z")).isBefore(parse("2000-01-01T00:00:00-01:00"));
  ///
  /// // succeeds because both OffsetDateTime refer to the same instant and OffsetDateTime natural comparator is used.
  /// assertThat(parse("2000-01-02T00:00:00Z")).usingComparator(OffsetDateTime::compareTo)
  ///                                          .isBefore(parse("2000-01-02T01:00:00+01:00"));
  /// ```
  ///
  /// @param other the given [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetDateTime` is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is not strictly before the given one according to
  ///           the comparator in use.
  public SELF isBefore(OffsetDateTime other) {
    assertOffsetDateTimeParameterIsNotNull(other);
    comparables.assertIsBefore(info, actual, other);
    return myself;
  }

  /// Same assertion as [#isBefore(java.time.OffsetDateTime)] but the [java.time.OffsetDateTime] is built from given
  /// String, which must follow
  /// [ISO OffsetDateTime
  /// format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_DATE_TIME)
  /// to allow calling [java.time.OffsetDateTime#parse(CharSequence)] method.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// // assertion succeeds
  /// assertThat(parse("2000-01-01T01:00:00Z")).isBefore("2020-01-01T01:00:00Z");
  ///
  /// // assertions fail
  /// assertThat(parse("2000-01-01T01:00:00Z")).isBefore("1999-01-01T01:00:00Z");
  /// assertThat(parse("2000-01-01T01:00:00Z")).isBefore("2000-01-01T01:00:00Z");
  /// // fails because both OffsetDateTime refer to the same instant (on different offsets)
  /// assertThat(parse("2000-01-01T01:00:00Z")).isBefore("2000-01-01T00:00:00-01:00");
  ///
  /// // succeeds because both OffsetDateTime refer to the same instant and OffsetDateTime natural comparator is used.
  /// assertThat(parse("2000-01-02T00:00:00Z")).usingComparator(OffsetDateTime::compareTo)
  ///                                          .isBefore("2000-01-02T01:00:00+01:00");
  /// ```
  ///
  /// @param offsetDateTimeAsString String representing a [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a
  ///           [java.time.OffsetDateTime].
  /// @throws AssertionError if the actual `OffsetDateTime` is not strictly before the
  ///           [java.time.OffsetDateTime] built
  ///           from given String.
  public SELF isBefore(String offsetDateTimeAsString) {
    assertOffsetDateTimeAsStringParameterIsNotNull(offsetDateTimeAsString);
    return isBefore(parse(offsetDateTimeAsString));
  }

  /// Verifies that the actual `OffsetDateTime` is before or equals to the given one according to the comparator in use.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// // assertions succeed
  /// assertThat(parse("2000-01-01T01:00:00Z")).isBeforeOrEqualTo(parse("2020-01-01T01:00:00Z"))
  ///                                          .isBeforeOrEqualTo(parse("2000-01-01T01:00:00Z"))
  ///                                          // same instant (on different offsets)
  ///                                          .isBeforeOrEqualTo(parse("2000-01-01T00:00:00-01:00"));
  ///
  /// // assertions fail
  /// assertThat(parse("2000-01-01T01:00:00Z")).isBeforeOrEqualTo(parse("1999-01-01T01:00:00Z"));
  /// // even though the same instant, fails because of OffsetDateTime natural comparator is used and OffsetDateTime are on
  /// // different offsets
  /// assertThat(parse("2000-01-01T01:00:00Z")).usingComparator(OffsetDateTime::compareTo)
  ///                                          .isBeforeOrEqualTo(parse("2000-01-01T00:00:00-01:00"));
  /// ```
  ///
  /// @param other the given [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetDateTime` is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is not before or equals to the given one according to
  ///           the comparator in use.
  public SELF isBeforeOrEqualTo(OffsetDateTime other) {
    assertOffsetDateTimeParameterIsNotNull(other);
    comparables.assertIsBeforeOrEqualTo(info, actual, other);
    return myself;
  }

  /// Same assertion as [#isBeforeOrEqualTo(java.time.OffsetDateTime)] but the [java.time.OffsetDateTime] is built from
  /// given String, which must follow
  /// [ISO OffsetDateTime
  /// format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_DATE_TIME)
  /// to allow calling [java.time.OffsetDateTime#parse(CharSequence)] method.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// // assertions succeed
  /// assertThat(parse("2000-01-01T01:00:00Z")).isBeforeOrEqualTo("2020-01-01T01:00:00Z")
  ///                                          .isBeforeOrEqualTo("2000-01-01T01:00:00Z")
  ///                                          // same instant (on different offsets)
  ///                                          .isBeforeOrEqualTo("2000-01-01T00:00:00-01:00");
  ///
  /// // assertions fail
  /// assertThat(parse("2000-01-01T01:00:00Z")).isBeforeOrEqualTo("1999-01-01T01:00:00Z");
  /// // even though the same instant, fails because of OffsetDateTime natural comparator is used and OffsetDateTime are on
  /// // different offsets
  /// assertThat(parse("2000-01-01T01:00:00Z")).usingComparator(OffsetDateTime::compareTo)
  ///                                          .isBeforeOrEqualTo("2000-01-01T00:00:00-01:00");
  /// ```
  ///
  /// @param offsetDateTimeAsString String representing a [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a
  ///           [java.time.OffsetDateTime].
  /// @throws AssertionError if the actual `OffsetDateTime` is not before or equals to the
  ///           [java.time.OffsetDateTime] built from given String.
  public SELF isBeforeOrEqualTo(String offsetDateTimeAsString) {
    assertOffsetDateTimeAsStringParameterIsNotNull(offsetDateTimeAsString);
    return isBeforeOrEqualTo(parse(offsetDateTimeAsString));
  }

  /// Verifies that the actual `OffsetDateTime` is after or equals to the given one according to the comparator in use.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// // assertions succeed
  /// assertThat(parse("2000-01-01T00:00:00Z")).isAfterOrEqualTo(parse("2000-01-01T00:00:00Z"))
  ///                                          .isAfterOrEqualTo(parse("1999-12-31T23:59:59Z"))
  ///                                          // same instant in different offset
  ///                                          .isAfterOrEqualTo(parse("2000-01-01T00:00:00-01:00"));
  ///
  /// // assertions fail
  /// assertThat(parse("2000-01-01T00:00:00Z")).isAfterOrEqualTo(parse("2001-01-01T00:00:00Z"));
  /// // fails even though they refer to the same instant due to OffsetDateTime natural comparator
  /// assertThat(parse("2000-01-01T00:00:00Z")).usingComparator(OffsetDateTime::compareTo)
  ///                                          .isAfterOrEqualTo(parse("2000-01-01T01:00:00+01:00"));
  /// ```
  ///
  /// @param other the given [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetDateTime` is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is not after or equals to the given one according to
  ///           the comparator in use.
  public SELF isAfterOrEqualTo(OffsetDateTime other) {
    assertOffsetDateTimeParameterIsNotNull(other);
    comparables.assertIsAfterOrEqualTo(info, actual, other);
    return myself;
  }

  /// Same assertion as [#isAfterOrEqualTo(java.time.OffsetDateTime)] but the [java.time.OffsetDateTime] is built from
  /// given String, which must follow
  /// [ISO OffsetDateTime
  /// format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_DATE_TIME)
  /// to allow calling [java.time.OffsetDateTime#parse(CharSequence)] method.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// // assertions succeed
  /// assertThat(parse("2000-01-01T00:00:00Z")).isAfterOrEqualTo("2000-01-01T00:00:00Z")
  ///                                          .isAfterOrEqualTo("1999-12-31T23:59:59Z")
  ///                                          // same instant in different offset
  ///                                          .isAfterOrEqualTo("2000-01-01T00:00:00-01:00");
  ///
  /// // assertions fail
  /// assertThat(parse("2000-01-01T00:00:00Z")).isAfterOrEqualTo("2001-01-01T00:00:00Z");
  /// // fails even though they refer to the same instant due to OffsetDateTime natural comparator
  /// assertThat(parse("2000-01-01T00:00:00Z")).usingComparator(OffsetDateTime::compareTo)
  ///                                          .isAfterOrEqualTo("2000-01-01T01:00:00+01:00");
  /// ```
  ///
  /// @param offsetDateTimeAsString String representing a [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a
  ///           [java.time.OffsetDateTime].
  /// @throws AssertionError if the actual `OffsetDateTime` is not after or equals to the
  ///           [java.time.OffsetDateTime] built from given String.
  public SELF isAfterOrEqualTo(String offsetDateTimeAsString) {
    assertOffsetDateTimeAsStringParameterIsNotNull(offsetDateTimeAsString);
    return isAfterOrEqualTo(parse(offsetDateTimeAsString));
  }

  /// Verifies that the actual `OffsetDateTime` is **strictly** after the given one according to the comparator in use.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// // assertions succeed:
  /// assertThat(parse("2000-01-01T00:00:00Z")).isAfter(parse("1999-12-31T23:59:59Z"));
  ///
  /// // assertions fail
  /// assertThat(parse("2000-01-01T01:00:00Z")).isAfter(parse("2001-01-01T01:00:00Z"));
  /// assertThat(parse("2000-01-01T01:00:00Z")).isAfter(parse("2000-01-01T01:00:00Z"));
  /// // fails because both OffsetDateTime refer to the same instant (on different offsets)
  /// assertThat(parse("2000-01-01T01:00:00Z")).isAfter(parse("2000-01-01T00:00:00-01:00"));
  ///
  /// // even though they refer to the same instant assertion succeeds because of different offset
  /// assertThat(parse("2000-01-01T01:00:00Z")).usingComparator(OffsetDateTime::compareTo)
  ///                                          .isAfter(parse("2000-01-01T00:00:00-01:00"));
  /// ```
  ///
  /// @param other the given [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetDateTime` is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is not strictly after the given one according to
  ///           the comparator in use.
  public SELF isAfter(OffsetDateTime other) {
    assertOffsetDateTimeParameterIsNotNull(other);
    comparables.assertIsAfter(info, actual, other);
    return myself;
  }

  /// Same assertion as [#isAfter(java.time.OffsetDateTime)] but the [java.time.OffsetDateTime] is built from given a
  /// String that must follow
  /// [ISO OffsetDateTime
  /// format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_DATE_TIME)
  /// to allow calling [java.time.OffsetDateTime#parse(CharSequence)] method.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// // assertion succeeds
  /// assertThat(parse("2000-01-01T01:00:00Z")).isAfter("1999-01-01T00:00:00Z");
  ///
  /// // assertions fail
  /// assertThat(parse("2000-01-01T01:00:00Z")).isAfter("2001-01-01T01:00:00Z");
  /// assertThat(parse("2000-01-01T01:00:00Z")).isAfter("2000-01-01T01:00:00Z");
  /// // fails because both OffsetDateTime refer to the same instant (on different offsets)
  /// assertThat(parse("2000-01-01T01:00:00Z")).isAfter("2000-01-01T00:00:00-01:00");
  ///
  /// // even though they refer to the same instant assertion succeeds because of different offset
  /// assertThat(parse("2000-01-01T01:00:00Z")).usingComparator(OffsetDateTime::compareTo)
  ///                                          .isAfter("2000-01-01T00:00:00-01:00");
  /// ```
  ///
  /// @param offsetDateTimeAsString String representing a [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a
  ///           [java.time.OffsetDateTime].
  /// @throws AssertionError if the actual `OffsetDateTime` is not strictly after the
  ///           [java.time.OffsetDateTime] built from given String.
  public SELF isAfter(String offsetDateTimeAsString) {
    assertOffsetDateTimeAsStringParameterIsNotNull(offsetDateTimeAsString);
    return isAfter(parse(offsetDateTimeAsString));
  }

  /// Verifies that the actual `OffsetDateTime` is equal to the given one according to the comparator in use.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// OffsetDateTime firstOfJanuary2000InUTC = OffsetDateTime.parse("2000-01-01T00:00:00Z");
  ///
  /// // both assertions succeed, the second one because the comparison based on the instant they are referring to
  /// // 2000-01-01T01:00:00+01:00 = 2000-01-01T00:00:00 in UTC
  /// assertThat(firstOfJanuary2000InUTC).isEqualTo(parse("2000-01-01T00:00:00Z"))
  ///                                    .isEqualTo(parse("2000-01-01T01:00:00+01:00"));
  ///
  /// // assertions fail
  /// assertThat(firstOfJanuary2000InUTC).isEqualTo(parse("1999-01-01T01:00:00Z"));
  /// // fails as the comparator compares the offsets
  /// assertThat(firstOfJanuary2000InUTC).usingComparator(OffsetDateTime::compareTo)
  ///                                    .isEqualTo(parse("2000-01-01T01:00:00+01:00"));
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is not equal to the given one according to
  ///           the comparator in use.
  @Override
  public SELF isEqualTo(Object other) {
    if (actual == null || other == null) {
      super.isEqualTo(other);
    } else {
      comparables.assertEqual(info, actual, other);
    }
    return myself;
  }

  /// Verifies that the actual [OffsetDateTime] is close to the current date and time on the UTC timezone, according to
  /// the given [TemporalUnitOffset]. You can build the offset parameter using
  /// [Assertions#within(long, java.time.temporal.TemporalUnit)] or
  /// [Assertions#byLessThan(long, java.time.temporal.TemporalUnit)].
  ///
  /// If the difference is equal to the offset, the assertion succeeds.
  ///
  /// Example:
  /// ```java
  /// OffsetDateTime actual = OffsetDateTime.now(Clock.systemUTC());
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
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is not close to the current time by less than the given
  ///           offset.
  public SELF isCloseToUtcNow(TemporalUnitOffset offset) {
    return isCloseTo(now(systemUTC()), offset);
  }

  /// Verifies that the actual [OffsetDateTime] is close to the other according to the given [TemporalOffset].
  ///
  /// You can build the offset parameter using [Assertions#within(long, java.time.temporal.TemporalUnit)] or
  /// [Assertions#byLessThan(long, java.time.temporal.TemporalUnit)].
  ///
  /// Example:
  /// ```java
  /// OffsetDateTime offsetDateTime = OffsetDateTime.parse("2000-01-01T00:00:00Z");
  ///
  /// // assertions succeeds:
  /// assertThat(offsetDateTime).isCloseTo(offsetDateTime.plusHours(1), within(90, ChronoUnit.MINUTES));
  ///
  /// // assertions fails:
  /// assertThat(offsetDateTime).isCloseTo(offsetDateTime.plusHours(1), within(30, ChronoUnit.MINUTES));
  /// ```
  ///
  /// @param other the OffsetDateTime to compare actual to
  /// @param offset the offset used for comparison
  /// @return this assertion object
  /// @throws NullPointerException if `OffsetDateTime` or `TemporalOffset` parameter is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is not close to the given one for a provided offset.
  @Override
  public SELF isCloseTo(OffsetDateTime other, TemporalOffset<? super OffsetDateTime> offset) {
    // overridden for javadoc
    return super.isCloseTo(other, offset);
  }

  /// Same assertion as [#isEqualTo(Object)] (where Object is expected to be [java.time.OffsetDateTime]) but here you
  /// pass [java.time.OffsetDateTime] String representation that must follow
  /// [ISO OffsetDateTime
  /// format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_DATE_TIME)
  /// to allow calling [java.time.OffsetDateTime#parse(CharSequence)] method.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// OffsetDateTime firstOfJanuary2000InUTC = OffsetDateTime.parse("2000-01-01T00:00:00Z");
  ///
  /// // both assertions succeed, the second one because the comparison based on the instant they are referring to
  /// // 2000-01-01T01:00:00+01:00 = 2000-01-01T00:00:00 in UTC
  /// assertThat(firstOfJanuary2000InUTC).isEqualTo("2000-01-01T00:00:00Z")
  ///                                    .isEqualTo("2000-01-01T01:00:00+01:00");
  ///
  /// // assertions fail
  /// assertThat(firstOfJanuary2000InUTC).isEqualTo("1999-01-01T01:00:00Z");
  /// // fails as the comparator compares the offsets
  /// assertThat(firstOfJanuary2000InUTC).usingComparator(OffsetDateTime::compareTo)
  ///                                    .isEqualTo("2000-01-01T01:00:00+01:00");
  /// ```
  ///
  /// @param dateTimeAsString String representing a [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a
  ///           [java.time.OffsetDateTime].
  /// @throws AssertionError if the actual `OffsetDateTime` is not equal to the [java.time.OffsetDateTime]
  ///           built from given String.
  public SELF isEqualTo(String dateTimeAsString) {
    assertOffsetDateTimeAsStringParameterIsNotNull(dateTimeAsString);
    return isEqualTo(parse(dateTimeAsString));
  }

  /// Verifies that the actual `OffsetDateTime` is not equal to the given value according to the comparator in use.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// // assertions succeed
  /// assertThat(parse("2000-01-01T00:00:00Z")).isNotEqualTo(parse("2020-01-01T00:00:00Z"));
  /// // even though they refer to the same instant, succeeds as the OffsetDateTime comparator checks the offsets
  /// assertThat(parse("2000-01-01T00:00:00Z")).usingComparator(OffsetDateTime::compareTo)
  ///                                          .isNotEqualTo(parse("2000-01-01T02:00:00+02:00"));
  ///
  /// // assertions fail
  /// assertThat(parse("2000-01-01T00:00:00Z")).isNotEqualTo(parse("2000-01-01T00:00:00Z"));
  /// // fails because the default comparator only checks the instant and they refer to the same
  /// assertThat(parse("2000-01-01T00:00:00Z")).isNotEqualTo(parse("2000-01-01T02:00:00+02:00"));
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is equal to the given one according to
  ///           the comparator in use.
  @Override
  public SELF isNotEqualTo(Object other) {
    if (actual == null || other == null) {
      super.isNotEqualTo(other);
    } else {
      comparables.assertNotEqual(info, actual, other);
    }
    return myself;
  }

  /// Same assertion as [#isNotEqualTo(Object)] (where Object is expected to be [java.time.OffsetDateTime]) but here you
  /// pass [java.time.OffsetDateTime] String representation that must follow
  /// [ISO OffsetDateTime
  /// format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_DATE_TIME)
  /// to allow calling [java.time.OffsetDateTime#parse(CharSequence)] method.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example :
  /// ```java
  /// // assertions succeed
  /// assertThat(parse("2000-01-01T00:00:00Z")).isNotEqualTo("2020-01-01T00:00:00Z");
  /// // even though they refer to the same instant, succeeds as the OffsetDateTime comparator checks the offsets
  /// assertThat(parse("2000-01-01T00:00:00Z")).usingComparator(OffsetDateTime::compareTo)
  ///                                          .isNotEqualTo("2000-01-01T02:00:00+02:00");
  ///
  /// // assertions fail
  /// assertThat(parse("2000-01-01T00:00:00Z")).isNotEqualTo("2000-01-01T00:00:00Z");
  /// // fails because the default comparator only checks the instant and they refer to the same
  /// assertThat(parse("2000-01-01T00:00:00Z")).isNotEqualTo("2000-01-01T02:00:00+02:00");
  /// ```
  ///
  /// @param dateTimeAsString String representing a [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a
  ///           [java.time.OffsetDateTime].
  /// @throws AssertionError if the actual `OffsetDateTime` is equal to the [java.time.OffsetDateTime] built
  ///           from given String.
  public SELF isNotEqualTo(String dateTimeAsString) {
    assertOffsetDateTimeAsStringParameterIsNotNull(dateTimeAsString);
    return isNotEqualTo(parse(dateTimeAsString));
  }

  /// Same assertion as [#isIn(Object...)] (where Objects are expected to be [java.time.OffsetDateTime]) but here you
  /// pass [java.time.OffsetDateTime] String representations that must follow
  /// [ISO OffsetDateTime
  /// format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_DATE_TIME)
  /// to allow calling [java.time.OffsetDateTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String based representation of OffsetDateTime
  /// assertThat(parse("2000-01-01T00:00:00Z")).isIn("1999-12-31T00:00:00Z",
  ///                                                "2000-01-01T00:00:00Z");
  /// ```
  ///
  /// @param dateTimesAsString String array representing [java.time.OffsetDateTime]s.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a
  ///           [java.time.OffsetDateTime].
  /// @throws AssertionError if the actual `OffsetDateTime` is not in the [java.time.OffsetDateTime]s built
  ///           from given Strings.
  public SELF isIn(String... dateTimesAsString) {
    checkIsNotNullAndNotEmpty(dateTimesAsString);
    return isIn(convertToOffsetDateTimeArray(dateTimesAsString));
  }

  /// Same assertion as [#isNotIn(Object...)] (where Objects are expected to be [java.time.OffsetDateTime]) but here you
  /// pass [java.time.OffsetDateTime] String representations that must follow
  /// [ISO OffsetDateTime
  /// format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_DATE_TIME)
  /// to allow calling [java.time.OffsetDateTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String based representation of OffsetDateTime
  /// assertThat(parse("2000-01-01T00:00:00Z")).isNotIn("1999-12-31T00:00:00Z",
  ///                                                   "2000-01-02T00:00:00Z");
  /// ```
  ///
  /// @param dateTimesAsString Array of String representing a [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a
  ///           [java.time.OffsetDateTime].
  /// @throws AssertionError if the actual `OffsetDateTime` is in the [java.time.OffsetDateTime]s built from
  ///           given Strings.
  public SELF isNotIn(String... dateTimesAsString) {
    checkIsNotNullAndNotEmpty(dateTimesAsString);
    return isNotIn(convertToOffsetDateTimeArray(dateTimesAsString));
  }

  /// Verifies that actual and given `OffsetDateTime` have same year, month, day, hour, minute and second fields,
  /// (nanosecond fields are ignored in comparison).
  ///
  /// Assertion can fail with OffsetDateTimes in same chronological nanosecond time window, e.g :
  ///
  /// 2000-01-01T00:00:**01.000000000**+01:00 and 2000-01-01T00:00:**00.999999999**+01:00.
  ///
  /// Assertion fails as second fields differ even if time difference is only 1ns.
  ///
  /// Code example :
  /// ```java
  /// // successful assertions
  /// OffsetDateTime OffsetDateTime1 = OffsetDateTime.of(2000, 1, 1, 0, 0, 1, 0, ZoneOffset.UTC);
  /// OffsetDateTime OffsetDateTime2 = OffsetDateTime.of(2000, 1, 1, 0, 0, 1, 456, ZoneOffset.UTC);
  /// assertThat(OffsetDateTime1).isEqualToIgnoringNanos(OffsetDateTime2);
  /// ```
  ///
  /// ```java
  /// // failing assertions (even if time difference is only 1ns)
  /// OffsetDateTime OffsetDateTimeA = OffsetDateTime.of(2000, 1, 1, 0, 0, 1, 0, ZoneOffset.UTC);
  /// OffsetDateTime OffsetDateTimeB = OffsetDateTime.of(2000, 1, 1, 0, 0, 0, 999999999, ZoneOffset.UTC);
  /// assertThat(OffsetDateTimeA).isEqualToIgnoringNanos(OffsetDateTimeB);
  /// ```
  ///
  /// @param other the given [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetDateTime` is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is are not equal with nanoseconds ignored.
  /// @deprecated Use [#isCloseTo(OffsetDateTime, TemporalOffset)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringNanos(OffsetDateTime other) {
    Objects.instance().assertNotNull(info, actual);
    assertOffsetDateTimeParameterIsNotNull(other);
    if (!areEqualIgnoringNanos(actual, other)) {
      throw Failures.instance().failure(info, shouldBeEqualIgnoringNanos(actual, other));
    }
    return myself;
  }

  /// Verifies that actual and given `OffsetDateTime` have same year, month, day, hour, minute, second and
  /// nanosecond fields (timezone fields are ignored in comparison).
  ///
  /// Code example :
  /// ```java
  /// // successful assertions
  /// OffsetDateTime OffsetDateTime1 = OffsetDateTime.of(2000, 1, 1, 0, 0, 1, 0, ZoneOffset.UTC);
  /// OffsetDateTime OffsetDateTime2 = OffsetDateTime.of(2000, 1, 1, 0, 0, 1, 0, ZoneOffset.MAX);
  /// assertThat(OffsetDateTime1).isEqualToIgnoringTimezone(OffsetDateTime2);
  ///
  /// // failing assertions
  /// OffsetDateTime OffsetDateTimeA = OffsetDateTime.of(2000, 1, 1, 0, 0, 1, 0, ZoneOffset.UTC);
  /// OffsetDateTime OffsetDateTimeB = OffsetDateTime.of(2000, 1, 1, 0, 0, 0, 999999999, ZoneOffset.UTC);
  /// assertThat(OffsetDateTimeA).isEqualToIgnoringTimezone(OffsetDateTimeB);
  /// ```
  ///
  /// @param other the given [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetDateTime` is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is are not equal with timezone ignored.
  public SELF isEqualToIgnoringTimezone(OffsetDateTime other) {
    Objects.instance().assertNotNull(info, actual);
    assertOffsetDateTimeParameterIsNotNull(other);
    if (!areEqualIgnoringTimezone(actual, other)) {
      throw Failures.instance().failure(info, shouldBeEqualIgnoringTimezone(actual, other));
    }
    return myself;
  }

  /// Verifies that actual and given [java.time.OffsetDateTime] have same year, month, day, hour and minute fields
  /// (second and
  /// nanosecond fields are ignored in comparison).
  ///
  /// Assertion can fail with OffsetDateTimes in same chronological second time window, e.g :
  ///
  /// 2000-01-01T00:**01:00**.000+01:00 and 2000-01-01T00:**00:59**.000+01:00.
  ///
  /// Assertion fails as minute fields differ even if time difference is only 1s.
  ///
  /// Code example :
  /// ```java
  /// // successful assertions
  /// OffsetDateTime OffsetDateTime1 = OffsetDateTime.of(2000, 1, 1, 23, 50, 0, 0, ZoneOffset.UTC);
  /// OffsetDateTime OffsetDateTime2 = OffsetDateTime.of(2000, 1, 1, 23, 50, 10, 456, ZoneOffset.UTC);
  /// assertThat(OffsetDateTime1).isEqualToIgnoringSeconds(OffsetDateTime2);
  ///
  /// // failing assertions (even if time difference is only 1ms)
  /// OffsetDateTime OffsetDateTimeA = OffsetDateTime.of(2000, 1, 1, 23, 50, 00, 000, ZoneOffset.UTC);
  /// OffsetDateTime OffsetDateTimeB = OffsetDateTime.of(2000, 1, 1, 23, 49, 59, 999, ZoneOffset.UTC);
  /// assertThat(OffsetDateTimeA).isEqualToIgnoringSeconds(OffsetDateTimeB);
  /// ```
  ///
  /// @param other the given [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetDateTime` is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is are not equal with second and nanosecond fields ignored.
  /// @deprecated Use [#isCloseTo(OffsetDateTime, TemporalOffset)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringSeconds(OffsetDateTime other) {
    Objects.instance().assertNotNull(info, actual);
    assertOffsetDateTimeParameterIsNotNull(other);
    if (!areEqualIgnoringSeconds(actual, other)) {
      throw Failures.instance().failure(info, shouldBeEqualIgnoringSeconds(actual, other));
    }
    return myself;
  }

  /// Verifies that actual and given `OffsetDateTime` have same year, month, day and hour fields (minute, second
  /// and
  /// nanosecond fields are ignored in comparison).
  ///
  /// Assertion can fail with OffsetDateTimes in same chronological second time window, e.g :
  ///
  /// 2000-01-01T**01:00**:00.000+01:00 and 2000-01-01T**00:59:59**.000+01:00.
  ///
  /// Time difference is only 1s but hour fields differ.
  ///
  /// Code example :
  /// ```java
  /// // successful assertions
  /// OffsetDateTime offsetDateTime1 = OffsetDateTime.of(2000, 1, 1, 23, 50, 0, 0, ZoneOffset.UTC);
  /// OffsetDateTime offsetDateTime2 = OffsetDateTime.of(2000, 1, 1, 23, 00, 2, 7, ZoneOffset.UTC);
  /// assertThat(offsetDateTime1).isEqualToIgnoringMinutes(offsetDateTime2);
  ///
  /// // failing assertions (even if time difference is only 1ms)
  /// OffsetDateTime OffsetDateTimeA = OffsetDateTime.of(2000, 1, 1, 01, 00, 00, 000, ZoneOffset.UTC);
  /// OffsetDateTime OffsetDateTimeB = OffsetDateTime.of(2000, 1, 1, 00, 59, 59, 999, ZoneOffset.UTC);
  /// assertThat(OffsetDateTimeA).isEqualToIgnoringMinutes(OffsetDateTimeB);
  /// ```
  ///
  /// @param other the given [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetDateTime` is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is are not equal ignoring minute, second and nanosecond
  ///           fields.
  /// @deprecated Use [#isCloseTo(OffsetDateTime, TemporalOffset)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringMinutes(OffsetDateTime other) {
    Objects.instance().assertNotNull(info, actual);
    assertOffsetDateTimeParameterIsNotNull(other);
    if (!areEqualIgnoringMinutes(actual, other)) {
      throw Failures.instance().failure(info, shouldBeEqualIgnoringMinutes(actual, other));
    }
    return myself;
  }

  /// Verifies that actual and given `OffsetDateTime` have same year, month and day fields (hour, minute, second
  /// and nanosecond fields are ignored in comparison).
  ///
  /// Assertion can fail with OffsetDateTimes in same chronological minute time window, e.g :
  ///
  /// 2000-01-**01T23:59**:00.000+01:00 and 2000-01-02T**00:00**:00.000+01:00.
  ///
  /// Time difference is only 1min but day fields differ.
  ///
  /// Code example :
  /// ```java
  /// // successful assertions
  /// OffsetDateTime OffsetDateTime1 = OffsetDateTime.of(2000, 1, 1, 23, 59, 59, 999, ZoneOffset.UTC);
  /// OffsetDateTime OffsetDateTime2 = OffsetDateTime.of(2000, 1, 1, 00, 00, 00, 000, ZoneOffset.UTC);
  /// assertThat(OffsetDateTime1).isEqualToIgnoringHours(OffsetDateTime2);
  ///
  /// // failing assertions (even if time difference is only 1ms)
  /// OffsetDateTime OffsetDateTimeA = OffsetDateTime.of(2000, 1, 2, 00, 00, 00, 000, ZoneOffset.UTC);
  /// OffsetDateTime OffsetDateTimeB = OffsetDateTime.of(2000, 1, 1, 23, 59, 59, 999, ZoneOffset.UTC);
  /// assertThat(OffsetDateTimeA).isEqualToIgnoringHours(OffsetDateTimeB);
  /// ```
  ///
  /// @param other the given [java.time.OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetDateTime` is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is are not equal with hour, minute, second and nanosecond
  ///           ignored.
  /// @deprecated Use [#isCloseTo(OffsetDateTime, TemporalOffset)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringHours(OffsetDateTime other) {
    Objects.instance().assertNotNull(info, actual);
    assertOffsetDateTimeParameterIsNotNull(other);
    if (!haveSameYearMonthAndDayOfMonth(actual, other)) {
      throw Failures.instance().failure(info, shouldBeEqualIgnoringHours(actual, other));
    }
    return myself;
  }

  /// Verifies that the actual `OffsetDateTime` is strictly in the past.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(OffsetDateTime.now().minusMinutes(1)).isInThePast();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is not in the past.
  /// @since 3.25.0
  public SELF isInThePast() {
    Objects.instance().assertNotNull(info, actual);
    if (!actual.isBefore(OffsetDateTime.now(actual.getOffset())))
      throw Failures.instance().failure(info, shouldBeInThePast(actual));
    return myself;
  }

  /// Verifies that the actual `OffsetDateTime` is strictly in the future.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(OffsetDateTime.now().plusMinutes(1)).isInTheFuture();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is not in the future.
  /// @since 3.25.0
  public SELF isInTheFuture() {
    Objects.instance().assertNotNull(info, actual);
    if (!actual.isAfter(OffsetDateTime.now(actual.getOffset())))
      throw Failures.instance().failure(info, shouldBeInTheFuture(actual));
    return myself;
  }

  /// Verifies that the actual [OffsetDateTime] is in the \[start, end] period (start and end included) according to
  /// the comparator in use.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example:
  /// ```java
  /// OffsetDateTime offsetDateTime = OffsetDateTime.now();
  ///
  /// // assertions succeed:
  /// assertThat(offsetDateTime).isBetween(offsetDateTime.minusSeconds(1), offsetDateTime.plusSeconds(1))
  ///                           .isBetween(offsetDateTime, offsetDateTime.plusSeconds(1))
  ///                           .isBetween(offsetDateTime.minusSeconds(1), offsetDateTime)
  ///                           .isBetween(offsetDateTime, offsetDateTime);
  /// // succeeds with default comparator which compares the point in time
  /// assertThat(parse("2010-01-01T00:00:00Z")).isBetween(parse("2010-01-01T01:00:00+01:00"),
  ///                                                     parse("2010-01-01T01:00:00+01:00"));
  ///
  /// // assertions fail:
  /// assertThat(offsetDateTime).isBetween(offsetDateTime.minusSeconds(10), offsetDateTime.minusSeconds(1));
  /// assertThat(offsetDateTime).isBetween(offsetDateTime.plusSeconds(1), offsetDateTime.plusSeconds(10));
  ///
  /// // succeeds with default comparator
  /// assertThat(parse("2010-01-01T00:00:00Z")).isBetween(parse("2010-01-01T01:00:00+01:00"),
  ///                                                     parse("2010-01-01T01:00:00+01:00"));
  /// // fails with a comparator which checks the offset, too
  /// assertThat(parse("2010-01-01T00:00:00Z")).usingComparator(OffsetDateTime::compareTo)
  ///                                          .isBetween(parse("2010-01-01T01:00:00+01:00"),
  ///                                                     parse("2010-01-01T01:00:00+01:00"));
  /// ```
  ///
  /// @param startInclusive the start value (inclusive), expected not to be null.
  /// @param endInclusive the end value (inclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws AssertionError if the actual value is not in \[start, end] period according to the comparator in use.
  /// @since 3.7.1
  public SELF isBetween(OffsetDateTime startInclusive, OffsetDateTime endInclusive) {
    comparables.assertIsBetween(info, actual, startInclusive, endInclusive, true, true);
    return myself;
  }

  /// Same assertion as [#isBetween(OffsetDateTime, OffsetDateTime)] but here you pass [OffsetDateTime] String
  /// representations which must follow
  /// [ISO OffsetDateTime
  /// format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_DATE_TIME)
  /// to allow calling [OffsetDateTime#parse(CharSequence)] method.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example:
  /// ```java
  /// OffsetDateTime firstOfJanuary2000 = OffsetDateTime.parse("2000-01-01T00:00:00Z");
  ///
  /// // assertions succeed:
  /// assertThat(firstOfJanuary2000).isBetween("1999-12-31T23:59:59Z", "2000-01-01T00:00:01Z")
  ///                               .isBetween("2000-01-01T00:00:00Z", "2000-01-01T00:00:01Z")
  ///                               .isBetween("1999-12-31T23:59:59Z", "2000-01-01T00:00:00Z")
  ///                               .isBetween("2000-01-01T00:00:00Z", "2000-01-01T00:00:00Z")
  ///                               // same instant as firstOfJanuary2000 but on a different offset
  ///                               .isBetween("2000-01-01T01:00:00+01:00", "2000-01-01T01:00:00+01:00");
  ///
  /// // assertion fails:
  /// assertThat(firstOfJanuary2000).isBetween("1999-01-01T00:00:01Z", "1999-12-31T23:59:59Z");
  /// ```
  ///
  /// @param startInclusive the start value (inclusive), expected not to be null.
  /// @param endInclusive the end value (inclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given String can't be converted to a
  ///           [OffsetDateTime].
  /// @throws AssertionError if the actual value is not in \[start, end] period.
  /// @since 3.7.1
  public SELF isBetween(String startInclusive, String endInclusive) {
    return isBetween(parse(startInclusive), parse(endInclusive));
  }

  /// Verifies that the actual [OffsetDateTime] is in the `]start, end[` period (start and end excluded) according to
  /// the comparator in use.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example:
  /// ```java
  /// OffsetDateTime offsetDateTime = OffsetDateTime.now();
  ///
  /// // assertions succeed:
  /// assertThat(offsetDateTime).isStrictlyBetween(offsetDateTime.minusSeconds(1), offsetDateTime.plusSeconds(1));
  /// // succeeds with a different comparator even though the end value refers to the same instant as the actual
  /// assertThat(parse("2010-01-01T12:00:00Z")).usingComparator(OffsetDateTime::compareTo)
  ///                                          .isStrictlyBetween(parse("2010-01-01T12:59:59+01:00"),
  ///                                                             parse("2010-01-01T13:00:00+01:00"));
  ///
  /// // assertions fail:
  /// assertThat(offsetDateTime).isStrictlyBetween(offsetDateTime.minusSeconds(10), offsetDateTime.minusSeconds(1));
  /// assertThat(offsetDateTime).isStrictlyBetween(offsetDateTime.plusSeconds(1), offsetDateTime.plusSeconds(10));
  /// assertThat(offsetDateTime).isStrictlyBetween(offsetDateTime, offsetDateTime.plusSeconds(1));
  /// assertThat(offsetDateTime).isStrictlyBetween(offsetDateTime.minusSeconds(1), offsetDateTime);
  ///
  /// // fails with default comparator since the end value refers to the same instant as the actual
  /// assertThat(parse("2010-01-01T12:00:00Z")).isStrictlyBetween(parse("2010-01-01T12:59:59+01:00"),
  ///                                                             parse("2010-01-01T13:00:00+01:00"));
  /// ```
  ///
  /// @param startExclusive the start value (exclusive), expected not to be null.
  /// @param endExclusive the end value (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws AssertionError if the actual value is not in `]start, end[` period according to the comparator in use.
  /// @since 3.7.1
  public SELF isStrictlyBetween(OffsetDateTime startExclusive, OffsetDateTime endExclusive) {
    comparables.assertIsBetween(info, actual, startExclusive, endExclusive, false, false);
    return myself;
  }

  /// Same assertion as [#isStrictlyBetween(OffsetDateTime, OffsetDateTime)] but here you pass [OffsetDateTime] String
  /// representations which must follow
  /// [ISO OffsetDateTime
  /// format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_DATE_TIME)
  /// to allow calling [OffsetDateTime#parse(CharSequence)] method.
  ///
  /// **Breaking change** since 3.15.0 The default comparator uses [OffsetDateTime#timeLineOrder()]
  /// which only compares the underlying instant and ignores different timezones / offsets / chronologies.
  /// This behaviour can be overridden by [AbstractOffsetDateTimeAssert#usingComparator(java.util.Comparator)].
  ///
  /// Example:
  /// ```java
  /// OffsetDateTime firstOfJanuary2000 = OffsetDateTime.parse("2000-01-01T00:00:00Z");
  ///
  /// // assertion succeeds:
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("1999-12-31T23:59:59Z", "2000-01-01T00:00:01Z")
  ///                               // succeeds with a different comparator even though the end value refers to the same instant as
  ///                               // the actual
  ///                               .usingComparator(OffsetDateTime::compareTo)
  ///                               .isStrictlyBetween("1999-12-31T23:59:59Z", "2000-01-01T01:00:00+01:00");
  ///
  /// // assertions fail:
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("1999-01-01T00:00:01Z", "1999-12-31T23:59:59Z");
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("2000-01-01T00:00:00Z", "2000-01-01T00:00:01Z");
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("1999-12-31T23:59:59Z", "2000-01-01T00:00:00Z");
  /// // fails with default comparator since the end value refers to the same instant as the actual
  /// assertThat(parse("2010-01-01T12:00:00Z")).isStrictlyBetween("2010-01-01T12:59:59+01:00", "2010-01-01T13:00:00+01:00");
  /// ```
  ///
  /// @param startExclusive the start value (exclusive), expected not to be null.
  /// @param endExclusive the end value (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given String can't be converted to a
  ///           [OffsetDateTime].
  /// @throws AssertionError if the actual value is not in `]start, end[` period.
  /// @since 3.7.1
  public SELF isStrictlyBetween(String startExclusive, String endExclusive) {
    return isStrictlyBetween(parse(startExclusive), parse(endExclusive));
  }

  /// {@inheritDoc}
  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    SELF self = super.usingDefaultComparator();
    self.comparables = buildDefaultComparables();
    return self;
  }

  private Comparables buildDefaultComparables() {
    OffsetDateTimeByInstantComparator defaultComparator = OffsetDateTimeByInstantComparator.getInstance();
    return new Comparables(new ComparatorBasedComparisonStrategy(defaultComparator, defaultComparator.description()));
  }

  /// Verifies that actual and given `OffsetDateTime` are at the same [java.time.Instant].
  ///
  /// Example:
  /// ```java
  /// OffsetDateTime offsetDateTime1 = OffsetDateTime.of(2000, 12, 12, 3, 0, 0, 0, ZoneOffset.ofHours(3));
  /// OffsetDateTime offsetDateTime2 = OffsetDateTime.of(2000, 12, 12, 0, 0, 0, 0, ZoneOffset.ofHours(0));
  /// // assertion succeeds
  /// assertThat(offsetDateTime1).isAtSameInstantAs(offsetDateTime2);
  ///
  /// offsetDateTime2 = OffsetDateTime.of(2000, 12, 12, 2, 0, 0, 0, ZoneOffset.ofHours(0));
  /// // assertion fails
  /// assertThat(offsetDateTime1).isAtSameInstantAs(offsetDateTime2);
  /// ```
  ///
  /// @param other the given [OffsetDateTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetDateTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetDateTime` is `null`.
  /// @throws AssertionError if the actual `OffsetDateTime` is not at the same `Instant` as the other.
  public SELF isAtSameInstantAs(OffsetDateTime other) {
    Objects.instance().assertNotNull(info, actual);
    assertOffsetDateTimeParameterIsNotNull(other);
    if (!actual.toInstant().equals(other.toInstant()))
      throw Failures.instance().failure(info, shouldBeAtSameInstant(actual, other));
    return myself;
  }

  /// {@inheritDoc}
  @Override
  protected OffsetDateTime parse(String offsetDateTimeAsString) {
    return OffsetDateTime.parse(offsetDateTimeAsString);
  }

  /// Returns true if both OffsetDateTime are in the same year, month and day of month, hour, minute and second, false
  /// otherwise.
  ///
  /// @param actual the actual OffsetDateTime. expected not be null
  /// @param other the other OffsetDateTime. expected not be null
  /// @return true if both OffsetDateTime are in the same year, month and day of month, hour, minute and second, false
  ///         otherwise.
  private static boolean areEqualIgnoringNanos(OffsetDateTime actual, OffsetDateTime other) {
    return areEqualIgnoringSeconds(actual, other) && actual.getSecond() == other.getSecond();
  }

  /// Returns true if both OffsetDateTime are in the same year, month, day of month, hour and minute, false otherwise.
  ///
  /// @param actual the actual OffsetDateTime. expected not be null
  /// @param other the other OffsetDateTime. expected not be null
  /// @return true if both OffsetDateTime are in the same year, month, day of month, hour and minute, false otherwise.
  private static boolean areEqualIgnoringSeconds(OffsetDateTime actual, OffsetDateTime other) {
    return areEqualIgnoringMinutes(actual, other) && actual.getMinute() == other.getMinute();
  }

  /// Returns true if both OffsetDateTime are in the same year, month, day of month and hour, false otherwise.
  ///
  /// @param actual the actual OffsetDateTime. expected not be null
  /// @param other the other OffsetDateTime. expected not be null
  /// @return true if both OffsetDateTime are in the same year, month, day of month and hour, false otherwise.
  private static boolean areEqualIgnoringMinutes(OffsetDateTime actual, OffsetDateTime other) {
    return haveSameYearMonthAndDayOfMonth(actual, other) && actual.getHour() == other.getHour();
  }

  /// Returns true if both OffsetDateTime are in the same year, month and day of month, false otherwise.
  ///
  /// @param actual the actual OffsetDateTime. expected not be null
  /// @param other the other OffsetDateTime. expected not be null
  /// @return true if both OffsetDateTime are in the same year, month and day of month, false otherwise
  private static boolean haveSameYearMonthAndDayOfMonth(OffsetDateTime actual, OffsetDateTime other) {
    return haveSameYearAndMonth(actual, other) && actual.getDayOfMonth() == other.getDayOfMonth();
  }

  /// Returns true if both OffsetDateTime are in the same year and month, false otherwise.
  ///
  /// @param actual the actual OffsetDateTime. expected not be null
  /// @param other the other OffsetDateTime. expected not be null
  /// @return true if both OffsetDateTime are in the same year and month, false otherwise
  private static boolean haveSameYearAndMonth(OffsetDateTime actual, OffsetDateTime other) {
    return haveSameYear(actual, other) && actual.getMonth() == other.getMonth();
  }

  /// Returns true if both OffsetDateTime are in the same year, false otherwise.
  ///
  /// @param actual the actual OffsetDateTime. expected not be null
  /// @param other the other OffsetDateTime. expected not be null
  /// @return true if both OffsetDateTime are in the same year, false otherwise
  private static boolean haveSameYear(OffsetDateTime actual, OffsetDateTime other) {
    return actual.getYear() == other.getYear();
  }

  /// Returns true if both OffsetDateTime are in the same hour, minute, second and nanosecond false otherwise.
  ///
  /// @param actual the actual OffsetDateTime. expected not be null
  /// @param other the other OffsetDateTime. expected not be null
  /// @return true if both OffsetDateTime are in the same hour, minute, second and nanosecond false otherwise.
  private static boolean areEqualIgnoringTimezone(OffsetDateTime actual, OffsetDateTime other) {
    return areEqualIgnoringNanos(actual, other) && haveSameNano(actual, other);
  }

  /// Returns true if both OffsetDateTime are in the same nanosecond, false otherwise.
  ///
  /// @param actual the actual OffsetDateTime. expected not be null
  /// @param other the other OffsetDateTime. expected not be null
  /// @return true if both OffsetDateTime are in the same year, false otherwise
  private static boolean haveSameNano(OffsetDateTime actual, OffsetDateTime other) {
    return actual.getNano() == other.getNano();
  }

  private static Object[] convertToOffsetDateTimeArray(String... dateTimesAsString) {
    OffsetDateTime[] dates = new OffsetDateTime[dateTimesAsString.length];
    for (int i = 0; i < dateTimesAsString.length; i++) {
      dates[i] = OffsetDateTime.parse(dateTimesAsString[i]);
    }
    return dates;
  }

  private void checkIsNotNullAndNotEmpty(Object[] values) {
    checkArgument(values != null, "The given OffsetDateTime array should not be null");
    checkArgument(values.length > 0, "The given OffsetDateTime array should not be empty");
  }

  /// Check that the [java.time.OffsetDateTime] string representation to compare actual
  /// [java.time.OffsetDateTime] to is not null,
  /// otherwise throws a [IllegalArgumentException] with an explicit message
  ///
  /// @param offsetDateTimeAsString String representing the [java.time.OffsetDateTime] to compare actual with
  /// @throws IllegalArgumentException with an explicit message if the given [String] is null
  private static void assertOffsetDateTimeAsStringParameterIsNotNull(String offsetDateTimeAsString) {
    checkArgument(offsetDateTimeAsString != null,
                  "The String representing the OffsetDateTime to compare actual with should not be null");
  }

  /// Check that the [java.time.OffsetDateTime] to compare actual [java.time.OffsetDateTime] to is not null,
  /// in that case throws a [IllegalArgumentException] with an explicit message
  ///
  /// @param other the [java.time.OffsetDateTime] to check
  /// @throws IllegalArgumentException with an explicit message if the given [java.time.OffsetDateTime] is null
  private static void assertOffsetDateTimeParameterIsNotNull(OffsetDateTime other) {
    checkArgument(other != null, "The OffsetDateTime to compare actual with should not be null");
  }

}
