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
import static org.assertj.core.error.ShouldBeEqualIgnoringNanos.shouldBeEqualIgnoringNanos;
import static org.assertj.core.error.ShouldBeEqualIgnoringSeconds.shouldBeEqualIgnoringSeconds;
import static org.assertj.core.error.ShouldBeEqualIgnoringTimezone.shouldBeEqualIgnoringTimezone;
import static org.assertj.core.error.ShouldHaveSameHourAs.shouldHaveSameHourAs;
import static org.assertj.core.util.Preconditions.checkArgument;

import java.time.OffsetTime;

import org.assertj.core.data.TemporalOffset;
import org.assertj.core.internal.Failures;
import org.assertj.core.internal.Objects;

/// Assertions for [java.time.OffsetTime] type from new Date & Time API introduced in Java 8.
///
/// @author Alexander Bischof
public abstract class AbstractOffsetTimeAssert<SELF extends AbstractOffsetTimeAssert<SELF>>
    extends AbstractTemporalAssert<SELF, OffsetTime> {

  public static final String NULL_OFFSET_TIME_PARAMETER_MESSAGE = "The OffsetTime to compare actual with should not be null";

  /// Creates a new [org.assertj.core.api.AbstractOffsetTimeAssert].
  ///
  /// @param selfType the "self type"
  /// @param actual the actual value to verify
  protected AbstractOffsetTimeAssert(OffsetTime actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the actual `OffsetTime` is **strictly** before the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("12:00:00Z")).isBefore(parse("13:00:00Z"));
  /// ```
  ///
  /// @param other the given [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetTime` is `null`.
  /// @throws AssertionError if the actual `OffsetTime` is not strictly before the given one.
  public SELF isBefore(OffsetTime other) {
    Objects.instance().assertNotNull(info, actual);
    assertOffsetTimeParameterIsNotNull(other);
    if (!actual.isBefore(other)) {
      throw Failures.instance().failure(info, shouldBeBefore(actual, other));
    }
    return myself;
  }

  /// Same assertion as [#isBefore(java.time.OffsetTime)] but the [java.time.OffsetTime] is built from given String,
  /// which must follow
  /// [ISO OffsetTime format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_TIME)
  /// to allow calling [java.time.OffsetTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected OffsetTime as String (AssertJ taking care of the conversion)
  /// assertThat(parse("12:59Z")).isBefore("13:00Z");
  /// ```
  ///
  /// @param offsetTimeAsString String representing a [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [java.time.OffsetTime].
  /// @throws AssertionError if the actual `OffsetTime` is not strictly before the [java.time.OffsetTime]
  ///           built
  ///           from given String.
  public SELF isBefore(String offsetTimeAsString) {
    assertOffsetTimeAsStringParameterIsNotNull(offsetTimeAsString);
    return isBefore(parse(offsetTimeAsString));
  }

  /// Verifies that the actual `OffsetTime` is before or equals to the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("12:00:00Z")).isBeforeOrEqualTo(parse("12:00:00Z"))
  ///                               .isBeforeOrEqualTo(parse("12:00:01Z"));
  /// ```
  ///
  /// @param other the given [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetTime` is `null`.
  /// @throws AssertionError if the actual `OffsetTime` is not before or equals to the given one.
  public SELF isBeforeOrEqualTo(OffsetTime other) {
    Objects.instance().assertNotNull(info, actual);
    assertOffsetTimeParameterIsNotNull(other);
    if (actual.isAfter(other)) {
      throw Failures.instance().failure(info, shouldBeBeforeOrEqualTo(actual, other));
    }
    return myself;
  }

  /// Same assertion as [#isBeforeOrEqualTo(java.time.OffsetTime)] but the [java.time.OffsetTime] is built from given
  /// String, which must follow
  /// [ISO OffsetTime format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_TIME)
  /// to allow calling [java.time.OffsetTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected OffsetTime as String (AssertJ taking care of the conversion)
  /// assertThat(parse("12:00:00Z")).isBeforeOrEqualTo("12:00:00Z")
  ///                               .isBeforeOrEqualTo("13:00:00Z");
  /// ```
  ///
  /// @param offsetTimeAsString String representing a [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [java.time.OffsetTime].
  /// @throws AssertionError if the actual `OffsetTime` is not before or equals to the [java.time.OffsetTime]
  ///           built from given String.
  public SELF isBeforeOrEqualTo(String offsetTimeAsString) {
    assertOffsetTimeAsStringParameterIsNotNull(offsetTimeAsString);
    return isBeforeOrEqualTo(parse(offsetTimeAsString));
  }

  /// Verifies that the actual `OffsetTime` is after or equals to the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("13:00:00Z")).isAfterOrEqualTo(parse("13:00:00Z"))
  ///                               .isAfterOrEqualTo(parse("12:00:00Z"));
  /// ```
  ///
  /// @param other the given [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetTime` is `null`.
  /// @throws AssertionError if the actual `OffsetTime` is not after or equals to the given one.
  public SELF isAfterOrEqualTo(OffsetTime other) {
    Objects.instance().assertNotNull(info, actual);
    assertOffsetTimeParameterIsNotNull(other);
    if (actual.isBefore(other)) {
      throw Failures.instance().failure(info, shouldBeAfterOrEqualTo(actual, other));
    }
    return myself;
  }

  /// Same assertion as [#isAfterOrEqualTo(java.time.OffsetTime)] but the [java.time.OffsetTime] is built from given
  /// String, which must follow
  /// [ISO OffsetTime format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_TIME)
  /// to allow calling [java.time.OffsetTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected OffsetTime as String (AssertJ taking care of the conversion)
  /// assertThat(parse("13:00:00Z")).isAfterOrEqualTo("13:00:00Z")
  ///                               .isAfterOrEqualTo("12:00:00Z");
  /// ```
  ///
  /// @param offsetTimeAsString String representing a [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [java.time.OffsetTime].
  /// @throws AssertionError if the actual `OffsetTime` is not after or equals to the [java.time.OffsetTime]
  ///           built from
  ///           given String.
  public SELF isAfterOrEqualTo(String offsetTimeAsString) {
    assertOffsetTimeAsStringParameterIsNotNull(offsetTimeAsString);
    return isAfterOrEqualTo(parse(offsetTimeAsString));
  }

  /// Verifies that the actual `OffsetTime` is **strictly** after the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("13:00:00Z")).isAfter(parse("12:00:00Z"));
  /// ```
  ///
  /// @param other the given [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetTime` is `null`.
  /// @throws AssertionError if the actual `OffsetTime` is not strictly after the given one.
  public SELF isAfter(OffsetTime other) {
    Objects.instance().assertNotNull(info, actual);
    assertOffsetTimeParameterIsNotNull(other);
    if (!actual.isAfter(other)) {
      throw Failures.instance().failure(info, shouldBeAfter(actual, other));
    }
    return myself;
  }

  /// Same assertion as [#isAfter(java.time.OffsetTime)] but the [java.time.OffsetTime] is built from given a String
  /// that must follow
  /// [ISO OffsetTime format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_TIME)
  /// to allow calling [java.time.OffsetTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected OffsetTime as String (AssertJ taking care of the conversion)
  /// assertThat(parse("13:00:00Z")).isAfter("12:00:00Z");
  /// ```
  ///
  /// @param offsetTimeAsString String representing a [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [java.time.OffsetTime].
  /// @throws AssertionError if the actual `OffsetTime` is not strictly after the [java.time.OffsetTime]
  ///           built from given String.
  public SELF isAfter(String offsetTimeAsString) {
    assertOffsetTimeAsStringParameterIsNotNull(offsetTimeAsString);
    return isAfter(parse(offsetTimeAsString));
  }

  /// Same assertion as [#isEqualTo(Object)] (where Object is expected to be [java.time.OffsetTime]) but here you pass
  /// [java.time.OffsetTime] String representation that must follow
  /// [ISO OffsetTime format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_TIME)
  /// to allow calling [java.time.OffsetTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected OffsetTime as String (AssertJ taking care of the conversion)
  /// assertThat(parse("13:00:00Z")).isEqualTo("13:00:00Z");
  /// ```
  ///
  /// @param offsetTimeAsString String representing a [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [java.time.OffsetTime].
  /// @throws AssertionError if the actual `OffsetTime` is not equal to the [java.time.OffsetTime] built from
  ///           given String.
  public SELF isEqualTo(String offsetTimeAsString) {
    assertOffsetTimeAsStringParameterIsNotNull(offsetTimeAsString);
    return isEqualTo(parse(offsetTimeAsString));
  }

  /// Same assertion as [#isNotEqualTo(Object)] (where Object is expected to be [java.time.OffsetTime]) but here you
  /// pass [java.time.OffsetTime] String representation that must follow
  /// [ISO OffsetTime format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_TIME)
  /// to allow calling [java.time.OffsetTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected OffsetTime as String (AssertJ taking care of the conversion)
  /// assertThat(parse("13:00:00Z")).isNotEqualTo("12:00:00Z");
  /// ```
  ///
  /// @param offsetTimeAsString String representing a [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [java.time.OffsetTime].
  /// @throws AssertionError if the actual `OffsetTime` is equal to the [java.time.OffsetTime] built from
  ///           given String.
  public SELF isNotEqualTo(String offsetTimeAsString) {
    assertOffsetTimeAsStringParameterIsNotNull(offsetTimeAsString);
    return isNotEqualTo(parse(offsetTimeAsString));
  }

  /// Same assertion as [#isIn(Object...)] (where Objects are expected to be [java.time.OffsetTime]) but here you pass
  /// [java.time.OffsetTime] String representations that must follow
  /// [ISO OffsetTime format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_TIME)
  /// to allow calling [java.time.OffsetTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected OffsetTimes as String (AssertJ taking care of the conversion)
  /// assertThat(parse("13:00:00Z")).isIn("12:00:00Z", "13:00:00Z");
  /// ```
  ///
  /// @param offsetTimesAsString String array representing [java.time.OffsetTime]s.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [java.time.OffsetTime].
  /// @throws AssertionError if the actual `OffsetTime` is not in the [java.time.OffsetTime]s built from
  ///           given Strings.
  public SELF isIn(String... offsetTimesAsString) {
    checkIsNotNullAndNotEmpty(offsetTimesAsString);
    return isIn(convertToOffsetTimeArray(offsetTimesAsString));
  }

  /// Same assertion as [#isNotIn(Object...)] (where Objects are expected to be [java.time.OffsetTime]) but here you
  /// pass [java.time.OffsetTime] String representations that must follow
  /// [ISO OffsetTime format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_TIME)
  /// to allow calling [java.time.OffsetTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected OffsetTimes as String (AssertJ taking care of the conversion)
  /// assertThat(parse("13:00:00Z")).isNotIn("12:00:00Z", "14:00:00Z");
  /// ```
  ///
  /// @param offsetTimesAsString Array of String representing a [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [java.time.OffsetTime].
  /// @throws AssertionError if the actual `OffsetTime` is in the [java.time.OffsetTime]s built from given
  ///           Strings.
  public SELF isNotIn(String... offsetTimesAsString) {
    checkIsNotNullAndNotEmpty(offsetTimesAsString);
    return isNotIn(convertToOffsetTimeArray(offsetTimesAsString));
  }

  private static Object[] convertToOffsetTimeArray(String... offsetTimesAsString) {
    OffsetTime[] dates = new OffsetTime[offsetTimesAsString.length];
    for (int i = 0; i < offsetTimesAsString.length; i++) {
      dates[i] = OffsetTime.parse(offsetTimesAsString[i]);
    }
    return dates;
  }

  private void checkIsNotNullAndNotEmpty(Object[] values) {
    checkArgument(values != null, "The given OffsetTime array should not be null");
    checkArgument(values.length > 0, "The given OffsetTime array should not be empty");
  }

  /// Check that the [java.time.OffsetTime] string representation to compare actual [java.time.OffsetTime] to
  /// is not null,
  /// otherwise throws a [IllegalArgumentException] with an explicit message
  ///
  /// @param OffsetTimeAsString String representing the [java.time.OffsetTime] to compare actual with
  /// @throws IllegalArgumentException with an explicit message if the given [String] is null
  private static void assertOffsetTimeAsStringParameterIsNotNull(String OffsetTimeAsString) {
    checkArgument(OffsetTimeAsString != null,
                  "The String representing the OffsetTime to compare actual with should not be null");
  }

  /// Check that the [java.time.OffsetTime] to compare actual [java.time.OffsetTime] to is not null, in that
  /// case throws a [IllegalArgumentException] with an explicit message
  ///
  /// @param other the [java.time.OffsetTime] to check
  /// @throws IllegalArgumentException with an explicit message if the given [java.time.OffsetTime] is null
  private static void assertOffsetTimeParameterIsNotNull(OffsetTime other) {
    checkArgument(other != null, "The OffsetTime to compare actual with should not be null");
  }

  /// Verifies that actual and given `OffsetTime` have same hour, minute and second fields (nanosecond fields are
  /// ignored in comparison).
  ///
  /// Assertion can fail with OffsetTimes in same chronological nanosecond time window, e.g :
  ///
  /// 23:00:**01.000000000**+01:00 and 23:00:**00.999999999**+01:00.
  ///
  /// Assertion fails as second fields differ even if time difference is only 1ns.
  ///
  /// Code example :
  /// ```java
  /// // successful assertions
  /// OffsetTime OffsetTime1 = OffsetTime.of(12, 0, 1, 0, ZoneOffset.UTC);
  /// OffsetTime OffsetTime2 = OffsetTime.of(12, 0, 1, 456, ZoneOffset.UTC);
  /// assertThat(OffsetTime1).isEqualToIgnoringNanos(OffsetTime2);
  ///
  /// // failing assertions (even if time difference is only 1ns)
  /// OffsetTime OffsetTimeA = OffsetTime.of(12, 0, 1, 0, ZoneOffset.UTC);
  /// OffsetTime OffsetTimeB = OffsetTime.of(12, 0, 0, 999999999, ZoneOffset.UTC);
  /// assertThat(OffsetTimeA).isEqualToIgnoringNanos(OffsetTimeB);
  /// ```
  ///
  /// @param other the given [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetTime` is `null`.
  /// @throws AssertionError if the actual `OffsetTime` is not equal with nanoseconds ignored.
  /// @deprecated Use [#isCloseTo(OffsetTime, TemporalOffset)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringNanos(OffsetTime other) {
    Objects.instance().assertNotNull(info, actual);
    assertOffsetTimeParameterIsNotNull(other);
    if (!areEqualIgnoringNanos(actual, other)) {
      throw Failures.instance().failure(info, shouldBeEqualIgnoringNanos(actual, other));
    }
    return myself;
  }

  /// Verifies that actual and given [java.time.OffsetTime] have same hour and minute fields (second and nanosecond
  /// fields are
  /// ignored in comparison).
  ///
  /// Assertion can fail with OffsetTimes in same chronological second time window, e.g :
  ///
  /// 23:**01:00**.000+01:00 and 23:**00:59**.000+01:00.
  ///
  /// Assertion fails as minute fields differ even if time difference is only 1s.
  ///
  /// Code example :
  /// ```java
  /// // successful assertions
  /// OffsetTime OffsetTime1 = OffsetTime.of(23, 50, 0, 0, ZoneOffset.UTC);
  /// OffsetTime OffsetTime2 = OffsetTime.of(23, 50, 10, 456, ZoneOffset.UTC);
  /// assertThat(OffsetTime1).isEqualToIgnoringSeconds(OffsetTime2);
  ///
  /// // failing assertions (even if time difference is only 1ms)
  /// OffsetTime OffsetTimeA = OffsetTime.of(23, 50, 00, 000, ZoneOffset.UTC);
  /// OffsetTime OffsetTimeB = OffsetTime.of(23, 49, 59, 999, ZoneOffset.UTC);
  /// assertThat(OffsetTimeA).isEqualToIgnoringSeconds(OffsetTimeB);
  /// ```
  ///
  /// @param other the given [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetTime` is `null`.
  /// @throws AssertionError if the actual `OffsetTime` is not equal with second and nanosecond fields ignored.
  /// @deprecated Use [#isCloseTo(OffsetTime, TemporalOffset)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringSeconds(OffsetTime other) {
    Objects.instance().assertNotNull(info, actual);
    assertOffsetTimeParameterIsNotNull(other);
    if (!areEqualIgnoringSeconds(actual, other)) {
      throw Failures.instance().failure(info, shouldBeEqualIgnoringSeconds(actual, other));
    }
    return myself;
  }

  /// Verifies that actual and given [java.time.OffsetTime] have same hour, minute, second and nanosecond fields).
  ///
  /// Code examples :
  /// ```java
  /// // successful assertions
  /// OffsetTime offsetTime = OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC);
  /// OffsetTime offsetTime2 = OffsetTime.of(12, 0, 0, 0, ZoneOffset.MAX);
  /// assertThat(offsetTime).isEqualToIgnoringTimezone(offsetTime2);
  ///
  /// // failing assertions (even if time difference is only 1ms)
  /// OffsetTime offsetTime = OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC);
  /// OffsetTime offsetTime2 = OffsetTime.of(12, 1, 0, 0, ZoneOffset.UTC);
  /// assertThat(offsetTime).isEqualToIgnoringTimezone(offsetTime2);
  /// ```
  ///
  /// @param other the given [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetTime` is `null`.
  /// @throws AssertionError if the actual `OffsetTime` is not equal with timezone ignored.
  public SELF isEqualToIgnoringTimezone(OffsetTime other) {
    Objects.instance().assertNotNull(info, actual);
    assertOffsetTimeParameterIsNotNull(other);
    if (!areEqualIgnoringTimezone(actual, other)) {
      throw Failures.instance().failure(info, shouldBeEqualIgnoringTimezone(actual, other));
    }
    return myself;
  }

  /// Verifies that actual and given `OffsetTime` have same hour fields (minute, second and nanosecond fields are
  /// ignored in comparison).
  ///
  /// Assertion can fail with OffsetTimes in same chronological second time window, e.g :
  ///
  /// **01:00**:00.000+01:00 and **00:59:59**.000+01:00.
  ///
  /// Time difference is only 1s but hour fields differ.
  ///
  /// Code example :
  /// ```java
  /// // successful assertions
  /// OffsetTime OffsetTime1 = OffsetTime.of(23, 50, 0, 0, ZoneOffset.UTC);
  /// OffsetTime OffsetTime2 = OffsetTime.of(23, 00, 2, 7, ZoneOffset.UTC);
  /// assertThat(OffsetTime1).hasSameHourAs(OffsetTime2);
  ///
  /// // failing assertions (even if time difference is only 1ms)
  /// OffsetTime OffsetTimeA = OffsetTime.of(01, 00, 00, 000, ZoneOffset.UTC);
  /// OffsetTime OffsetTimeB = OffsetTime.of(00, 59, 59, 999, ZoneOffset.UTC);
  /// assertThat(OffsetTimeA).hasSameHourAs(OffsetTimeB);
  /// ```
  ///
  /// @param other the given [java.time.OffsetTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws IllegalArgumentException if other `OffsetTime` is `null`.
  /// @throws AssertionError if the actual `OffsetTime` is not equal ignoring minute, second and nanosecond
  ///           fields.
  public SELF hasSameHourAs(OffsetTime other) {
    Objects.instance().assertNotNull(info, actual);
    assertOffsetTimeParameterIsNotNull(other);
    if (!haveSameHourField(actual, other)) {
      throw Failures.instance().failure(info, shouldHaveSameHourAs(actual, other));
    }
    return myself;
  }

  /// Verifies that the actual [OffsetTime] is in the \[start, end] period (start and end included).
  ///
  /// Example:
  /// ```java
  /// OffsetTime offsetTime = OffsetTime.now();
  ///
  /// // assertions succeed:
  /// assertThat(offsetTime).isBetween(offsetTime.minusSeconds(1), offsetTime.plusSeconds(1))
  ///                       .isBetween(offsetTime, offsetTime.plusSeconds(1))
  ///                       .isBetween(offsetTime.minusSeconds(1), offsetTime)
  ///                       .isBetween(offsetTime, offsetTime);
  ///
  /// // assertions fail:
  /// assertThat(offsetTime).isBetween(offsetTime.minusSeconds(10), offsetTime.minusSeconds(1));
  /// assertThat(offsetTime).isBetween(offsetTime.plusSeconds(1), offsetTime.plusSeconds(10));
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
  public SELF isBetween(OffsetTime startInclusive, OffsetTime endInclusive) {
    comparables.assertIsBetween(info, actual, startInclusive, endInclusive, true, true);
    return myself;
  }

  /// Same assertion as [#isBetween(OffsetTime, OffsetTime)] but here you pass [OffsetTime] String representations which
  /// must follow
  /// [ISO OffsetTime format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_TIME)
  /// to allow calling [OffsetTime#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// OffsetTime oneAm = OffsetTime.parse("01:00:00+02:00");
  ///
  /// // assertions succeed:
  /// assertThat(oneAm).isBetween("00:59:59+02:00", "01:00:01+02:00")
  ///                  .isBetween("01:00:00+02:00", "01:00:01+02:00")
  ///                  .isBetween("00:59:59+02:00", "01:00:00+02:00")
  ///                  .isBetween("01:00:00+02:00", "01:00:00+02:00")
  ///
  /// // assertion fails:
  /// assertThat(oneAm).isBetween("01:00:01+02:00", "02:00:01+02:00");
  /// ```
  ///
  /// @param startInclusive the start value (inclusive), expected not to be null.
  /// @param endInclusive the end value (inclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given String can't be converted to a [OffsetTime].
  /// @throws AssertionError if the actual value is not in \[start, end] period.
  /// @since 3.7.1
  public SELF isBetween(String startInclusive, String endInclusive) {
    return isBetween(parse(startInclusive), parse(endInclusive));
  }

  /// Verifies that the actual [OffsetTime] is in the `]start, end[` period (start and end excluded).
  ///
  /// Example:
  /// ```java
  /// OffsetTime offsetTime = OffsetTime.now();
  ///
  /// // assertion succeeds:
  /// assertThat(offsetTime).isStrictlyBetween(offsetTime.minusSeconds(1), offsetTime.plusSeconds(1));
  ///
  /// // assertions fail:
  /// assertThat(offsetTime).isStrictlyBetween(offsetTime.minusSeconds(10), offsetTime.minusSeconds(1));
  /// assertThat(offsetTime).isStrictlyBetween(offsetTime.plusSeconds(1), offsetTime.plusSeconds(10));
  /// assertThat(offsetTime).isStrictlyBetween(offsetTime, offsetTime.plusSeconds(1));
  /// assertThat(offsetTime).isStrictlyBetween(offsetTime.minusSeconds(1), offsetTime);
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
  public SELF isStrictlyBetween(OffsetTime startExclusive, OffsetTime endExclusive) {
    comparables.assertIsBetween(info, actual, startExclusive, endExclusive, false, false);
    return myself;
  }

  /// Same assertion as [#isStrictlyBetween(OffsetTime, OffsetTime)] but here you pass [OffsetTime] String
  /// representations which must follow
  /// [ISO OffsetTime format](http://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_OFFSET_TIME)
  /// to allow calling [OffsetTime#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// OffsetTime oneAm = OffsetTime.parse("01:00:00+02:00");
  ///
  /// // assertion succeeds:
  /// assertThat(oneAm).isStrictlyBetween("00:59:59+02:00", "01:00:01+02:00");
  ///
  /// // assertions fail:
  /// assertThat(oneAm).isStrictlyBetween("02:00:00+02:00", "03:00:00+02:00");
  /// assertThat(oneAm).isStrictlyBetween("00:59:59+02:00", "01:00:00+02:00");
  /// assertThat(oneAm).isStrictlyBetween("01:00:00+02:00", "01:00:01+02:00");
  /// ```
  ///
  /// @param startExclusive the start value (exclusive), expected not to be null.
  /// @param endExclusive the end value (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given String can't be converted to a [OffsetTime].
  /// @throws AssertionError if the actual value is not in `]start, end[` period.
  /// @since 3.7.1
  public SELF isStrictlyBetween(String startExclusive, String endExclusive) {
    return isStrictlyBetween(parse(startExclusive), parse(endExclusive));
  }

  /// Verifies that the actual [OffsetTime] is close to the other according to the given [TemporalOffset].
  ///
  /// You can build the offset parameter using [Assertions#within(long, java.time.temporal.TemporalUnit)] or
  /// [Assertions#byLessThan(long, java.time.temporal.TemporalUnit)].
  ///
  /// Example:
  /// ```java
  /// OffsetTime oneAm = OffsetTime.parse("01:00:00+02:00");
  ///
  /// // assertion succeeds:
  /// assertThat(oneAm).isCloseTo(oneAm.plusHours(1), within(30, ChronoUnit.MINUTES));
  ///
  /// // assertion fails:
  /// assertThat(oneAm).isCloseTo(_07_42, within(10, ChronoUnit.SECONDS));
  /// ```
  ///
  /// @param other the offsetTime to compare actual to
  /// @param offset the offset used for comparison
  /// @return this assertion object
  /// @throws NullPointerException if `OffsetTime` or `TemporalOffset` parameter is `null`.
  /// @throws AssertionError if the actual `OffsetTime` is `null`.
  /// @throws AssertionError if the actual `OffsetTime` is not close to the given one within the provided offset.
  @Override
  public SELF isCloseTo(OffsetTime other, TemporalOffset<? super OffsetTime> offset) {
    // overridden for javadoc
    return super.isCloseTo(other, offset);
  }

  /// {@inheritDoc}
  @Override
  protected OffsetTime parse(String offsetTimeAsString) {
    return OffsetTime.parse(offsetTimeAsString);
  }

  /// Returns true if both OffsetTime are in the same hour, minute and second, false
  /// otherwise.
  ///
  /// @param actual the actual OffsetTime. expected not be null
  /// @param other the other OffsetTime. expected not be null
  /// @return true if both OffsetTime are in the same year, month and day of month, hour, minute and second, false
  ///         otherwise.
  private static boolean areEqualIgnoringNanos(OffsetTime actual, OffsetTime other) {
    return areEqualIgnoringSeconds(actual, other) && haveSameSecond(actual, other);
  }

  /// Returns true if both OffsetTime are in the same hour and minute, false otherwise.
  ///
  /// @param actual the actual OffsetTime. expected not be null
  /// @param other the other OffsetTime. expected not be null
  /// @return true if both OffsetTime are in the same hour and minute, false otherwise.
  private static boolean areEqualIgnoringSeconds(OffsetTime actual, OffsetTime other) {
    return haveSameHourField(actual, other) && haveSameMinute(actual, other);
  }

  /// Returns true if both OffsetTime are in the same hour, minute, second and nanosecond false otherwise.
  ///
  /// @param actual the actual OffsetTime. expected not be null
  /// @param other the other OffsetTime. expected not be null
  /// @return true if both OffsetTime are in the same hour, minute, second and nanosecond false otherwise.
  private static boolean areEqualIgnoringTimezone(OffsetTime actual, OffsetTime other) {
    return areEqualIgnoringNanos(actual, other) && haveSameNano(actual, other);
  }

  private static boolean haveSameNano(OffsetTime actual, OffsetTime other) {
    return actual.getNano() == other.getNano();
  }

  private static boolean haveSameSecond(OffsetTime actual, OffsetTime other) {
    return actual.getSecond() == other.getSecond();
  }

  private static boolean haveSameMinute(OffsetTime actual, OffsetTime other) {
    return actual.getMinute() == other.getMinute();
  }

  private static boolean haveSameHourField(OffsetTime actual, OffsetTime other) {
    return actual.getHour() == other.getHour();
  }

}
