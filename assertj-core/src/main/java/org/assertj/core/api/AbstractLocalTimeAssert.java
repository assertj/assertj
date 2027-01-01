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
import static org.assertj.core.error.ShouldHaveDateField.shouldHaveDateField;
import static org.assertj.core.error.ShouldHaveSameHourAs.shouldHaveSameHourAs;
import static org.assertj.core.internal.CommonValidations.assertNotNull;
import static org.assertj.core.internal.ComparableAssertions.assertIsAfter;
import static org.assertj.core.internal.ComparableAssertions.assertIsAfterOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertIsBefore;
import static org.assertj.core.internal.ComparableAssertions.assertIsBeforeOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertIsBetween;
import static org.assertj.core.internal.ComparableAssertions.assertIsStrictlyBetween;
import static org.assertj.core.util.Preconditions.checkArgument;

import java.time.LocalTime;
import java.util.Arrays;

import org.assertj.core.data.TemporalOffset;
import org.assertj.core.error.AssertionErrorCreator;

/// Assertions for [LocalTime] type from new Date & Time API introduced in Java 8.
///
/// @param <SELF> the "self" type of this assertion class.
public abstract class AbstractLocalTimeAssert<SELF extends AbstractLocalTimeAssert<SELF>>
    extends AbstractTemporalAssert<SELF, LocalTime> {

  /// Error message used when the time to compare is `null`.
  public static final String NULL_LOCAL_TIME_PARAMETER_MESSAGE = "The LocalTime to compare actual with should not be null";

  /// Creates a new [org.assertj.core.api.AbstractLocalTimeAssert].
  ///
  /// @param selfType the "self type"
  /// @param actual the actual value to verify
  protected AbstractLocalTimeAssert(LocalTime actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the actual `LocalTime` is **strictly** before the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("12:00:00")).isBefore(parse("13:00:00"));
  /// ```
  ///
  /// @param other the given [LocalTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws IllegalArgumentException if other `LocalTime` is `null`.
  /// @throws AssertionError if the actual `LocalTime` is not strictly before the given one.
  public SELF isBefore(LocalTime other) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      assertLocalTimeParameterIsNotNull(other);
      if (hasCustomComparator()) {
        assertIsBefore(info, comparisonStrategy, actual, other);
        return;
      }
      if (!actual.isBefore(other)) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeBefore(actual, other));
      }
    });
  }

  /// Same assertion as [#isBefore(LocalTime)] but the [LocalTime] is built from given String, which must follow
  /// [ISO LocalTime format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_TIME)
  /// to allow calling [LocalTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected LocalTime as String (AssertJ taking care of the conversion)
  /// assertThat(parse("12:59")).isBefore("13:00");
  /// ```
  ///
  /// @param localTimeAsString String representing a [LocalTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalTime].
  /// @throws AssertionError if the actual `LocalTime` is not strictly before the [LocalTime] built
  ///           from given String.
  public SELF isBefore(String localTimeAsString) {
    assertLocalTimeAsStringParameterIsNotNull(localTimeAsString);
    return isBefore(parse(localTimeAsString));
  }

  /// Verifies that the actual `LocalTime` is before or equals to the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("12:00:00")).isBeforeOrEqualTo(parse("12:00:00"))
  ///                              .isBeforeOrEqualTo(parse("12:00:01"));
  /// ```
  ///
  /// @param other the given [LocalTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws IllegalArgumentException if other `LocalTime` is `null`.
  /// @throws AssertionError if the actual `LocalTime` is not before or equals to the given one.
  public SELF isBeforeOrEqualTo(LocalTime other) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      assertLocalTimeParameterIsNotNull(other);
      if (hasCustomComparator()) {
        assertIsBeforeOrEqualTo(info, comparisonStrategy, actual, other);
        return;
      }
      if (actual.isAfter(other)) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeBeforeOrEqualTo(actual, other));
      }
    });
  }

  /// Same assertion as [#isBeforeOrEqualTo(LocalTime)] but the [LocalTime] is built from given String, which must
  /// follow
  /// [ISO LocalTime format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_TIME)
  /// to allow calling [LocalTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected LocalTime as String (AssertJ taking care of the conversion)
  /// assertThat(parse("12:00:00")).isBeforeOrEqualTo("12:00:00")
  ///                              .isBeforeOrEqualTo("13:00:00");
  /// ```
  ///
  /// @param localTimeAsString String representing a [LocalTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalTime].
  /// @throws AssertionError if the actual `LocalTime` is not before or equals to the [LocalTime] built from
  ///           given String.
  public SELF isBeforeOrEqualTo(String localTimeAsString) {
    assertLocalTimeAsStringParameterIsNotNull(localTimeAsString);
    return isBeforeOrEqualTo(parse(localTimeAsString));
  }

  /// Verifies that the actual `LocalTime` is after or equals to the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("13:00:00")).isAfterOrEqualTo(parse("13:00:00"))
  ///                              .isAfterOrEqualTo(parse("12:00:00"));
  /// ```
  ///
  /// @param other the given [LocalTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws IllegalArgumentException if other `LocalTime` is `null`.
  /// @throws AssertionError if the actual `LocalTime` is not after or equals to the given one.
  public SELF isAfterOrEqualTo(LocalTime other) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      assertLocalTimeParameterIsNotNull(other);
      if (hasCustomComparator()) {
        assertIsAfterOrEqualTo(info, comparisonStrategy, actual, other);
        return;
      }
      if (actual.isBefore(other)) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeAfterOrEqualTo(actual, other));
      }
    });
  }

  /// Same assertion as [#isAfterOrEqualTo(LocalTime)] but the [LocalTime] is built from given String, which must follow
  /// [ISO LocalTime format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_TIME)
  /// to allow calling [LocalTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected LocalTime as String (AssertJ taking care of the conversion)
  /// assertThat(parse("13:00:00")).isAfterOrEqualTo("13:00:00")
  ///                              .isAfterOrEqualTo("12:00:00");
  /// ```
  ///
  /// @param localTimeAsString String representing a [LocalTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalTime].
  /// @throws AssertionError if the actual `LocalTime` is not after or equals to the [LocalTime] built from
  ///           given String.
  public SELF isAfterOrEqualTo(String localTimeAsString) {
    assertLocalTimeAsStringParameterIsNotNull(localTimeAsString);
    return isAfterOrEqualTo(parse(localTimeAsString));
  }

  /// Verifies that the actual `LocalTime` is **strictly** after the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("13:00:00")).isAfter(parse("12:00:00"));
  /// ```
  ///
  /// @param other the given [LocalTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws IllegalArgumentException if other `LocalTime` is `null`.
  /// @throws AssertionError if the actual `LocalTime` is not strictly after the given one.
  public SELF isAfter(LocalTime other) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      assertLocalTimeParameterIsNotNull(other);
      if (hasCustomComparator()) {
        assertIsAfter(info, comparisonStrategy, actual, other);
        return;
      }
      if (!actual.isAfter(other)) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeAfter(actual, other));
      }
    });
  }

  /// Same assertion as [#isAfter(LocalTime)] but the [LocalTime] is built from given a String that must follow
  /// [ISO LocalTime format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_TIME)
  /// to allow calling [LocalTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected LocalTime as String (AssertJ taking care of the conversion)
  /// assertThat(parse("13:00:00")).isAfter("12:00:00");
  /// ```
  ///
  /// @param localTimeAsString String representing a [LocalTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalTime].
  /// @throws AssertionError if the actual `LocalTime` is not strictly after the [LocalTime] built
  ///           from given String.
  public SELF isAfter(String localTimeAsString) {
    assertLocalTimeAsStringParameterIsNotNull(localTimeAsString);
    return isAfter(parse(localTimeAsString));
  }

  /// Same assertion as [#isEqualTo(Object)] (where Object is expected to be [LocalTime]) but here you pass [LocalTime]
  /// String representation that must follow
  /// [ISO LocalTime format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_TIME)
  /// to allow calling [LocalTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected LocalTime as String (AssertJ taking care of the conversion)
  /// assertThat(parse("13:00:00")).isEqualTo("13:00:00");
  /// ```
  ///
  /// @param localTimeAsString String representing a [LocalTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalTime].
  /// @throws AssertionError if the actual `LocalTime` is not equal to the [LocalTime] built from
  ///           given String.
  public SELF isEqualTo(String localTimeAsString) {
    assertLocalTimeAsStringParameterIsNotNull(localTimeAsString);
    return isEqualTo(parse(localTimeAsString));
  }

  /// Same assertion as [#isNotEqualTo(Object)] (where Object is expected to be [LocalTime]) but here you pass
  /// [LocalTime] String representation that must follow
  /// [ISO LocalTime format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_TIME)
  /// to allow calling [LocalTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected LocalTime as String (AssertJ taking care of the conversion)
  /// assertThat(parse("13:00:00")).isNotEqualTo("12:00:00");
  /// ```
  ///
  /// @param localTimeAsString String representing a [LocalTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalTime].
  /// @throws AssertionError if the actual `LocalTime` is equal to the [LocalTime] built from given
  ///           String.
  public SELF isNotEqualTo(String localTimeAsString) {
    assertLocalTimeAsStringParameterIsNotNull(localTimeAsString);
    return isNotEqualTo(parse(localTimeAsString));
  }

  /// Same assertion as [#isIn(Object...)] (where Objects are expected to be [LocalTime]) but here you pass [LocalTime]
  /// String representations that must follow
  /// [ISO LocalTime format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_TIME)
  /// to allow calling [LocalTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected LocalTimes as String (AssertJ taking care of the conversion)
  /// assertThat(parse("13:00:00")).isIn("12:00:00", "13:00:00");
  /// ```
  ///
  /// @param localTimesAsString String array representing [LocalTime]s.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalTime].
  /// @throws AssertionError if the actual `LocalTime` is not in the [LocalTime]s built from given
  ///           Strings.
  public SELF isIn(String... localTimesAsString) {
    checkIsNotNullAndNotEmpty(localTimesAsString);
    return isIn(convertToLocalTimeArray(localTimesAsString));
  }

  /// Same assertion as [#isNotIn(Object...)] (where Objects are expected to be [LocalTime]) but here you pass
  /// [LocalTime] String representations that must follow
  /// [ISO LocalTime format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_TIME)
  /// to allow calling [LocalTime#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // you can express expected LocalTimes as String (AssertJ taking care of the conversion)
  /// assertThat(parse("13:00:00")).isNotIn("12:00:00", "14:00:00");
  /// ```
  ///
  /// @param localTimesAsString Array of String representing a [LocalTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws IllegalArgumentException if given String is null or can't be converted to a [LocalTime].
  /// @throws AssertionError if the actual `LocalTime` is in the [LocalTime]s built from given
  ///           Strings.
  public SELF isNotIn(String... localTimesAsString) {
    checkIsNotNullAndNotEmpty(localTimesAsString);
    return isNotIn(convertToLocalTimeArray(localTimesAsString));
  }

  private static Object[] convertToLocalTimeArray(String... localTimesAsString) {
    return Arrays.stream(localTimesAsString).map(LocalTime::parse).toArray();
  }

  private void checkIsNotNullAndNotEmpty(Object[] values) {
    checkArgument(values != null, "The given LocalTime array should not be null");
    checkArgument(values.length > 0, "The given LocalTime array should not be empty");
  }

  /// Check that the [LocalTime] string representation to compare actual [LocalTime] to is not null,
  /// otherwise throws a [IllegalArgumentException] with an explicit message
  ///
  /// @param localTimeAsString String representing the [LocalTime] to compare actual with
  /// @throws IllegalArgumentException with an explicit message if the given [String] is null
  private static void assertLocalTimeAsStringParameterIsNotNull(String localTimeAsString) {
    checkArgument(localTimeAsString != null,
                  "The String representing the LocalTime to compare actual with should not be null");
  }

  /// Check that the [LocalTime] to compare actual [LocalTime] to is not null, in that case throws a
  /// [IllegalArgumentException] with an explicit message
  ///
  /// @param other the [LocalTime] to check
  /// @throws IllegalArgumentException with an explicit message if the given [LocalTime] is null
  private static void assertLocalTimeParameterIsNotNull(LocalTime other) {
    checkArgument(other != null, "The LocalTime to compare actual with should not be null");
  }

  /// Verifies that actual and given `LocalTime` have same hour fields (minute, second and nanosecond fields are
  /// ignored in comparison).
  ///
  /// Assertion can fail with localTimes in same chronological second time window, e.g :
  ///
  /// **01:00**:00.000 and **00:59:59**.000.
  ///
  /// Time difference is only 1s but hour fields differ.
  ///
  /// Code example :
  /// ```java
  /// // successful assertions
  /// LocalTime localTime1 = LocalTime.of(23, 50, 0, 0);
  /// LocalTime localTime2 = LocalTime.of(23, 00, 2, 7);
  /// assertThat(localTime1).hasSameHourAs(localTime2);
  ///
  /// // failing assertions (even if time difference is only 1ms)
  /// LocalTime localTimeA = LocalTime.of(01, 00, 00, 000);
  /// LocalTime localTimeB = LocalTime.of(00, 59, 59, 999);
  /// assertThat(localTimeA).hasSameHourAs(localTimeB);
  /// ```
  ///
  /// @param other the given [LocalTime].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws IllegalArgumentException if other `LocalTime` is `null`.
  /// @throws AssertionError if the actual `LocalTime` is are not equal ignoring minute, second and nanosecond
  ///           fields.
  public SELF hasSameHourAs(LocalTime other) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      assertLocalTimeParameterIsNotNull(other);
      if (!haveSameHourField(actual, other)) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldHaveSameHourAs(actual, other));
      }
    });
  }

  /// Verifies that the actual [LocalTime] is in the \[start, end] period (start and end included).
  ///
  /// Example:
  /// ```java
  /// LocalTime localTime = LocalTime.now();
  ///
  /// // assertions succeed:
  /// assertThat(localTime).isBetween(localTime.minusSeconds(1), localTime.plusSeconds(1))
  ///                      .isBetween(localTime, localTime.plusSeconds(1))
  ///                      .isBetween(localTime.minusSeconds(1), localTime)
  ///                      .isBetween(localTime, localTime);
  ///
  /// // assertions fail:
  /// assertThat(localTime).isBetween(localTime.minusSeconds(10), localTime.minusSeconds(1));
  /// assertThat(localTime).isBetween(localTime.plusSeconds(1), localTime.plusSeconds(10));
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
  public SELF isBetween(LocalTime startInclusive, LocalTime endInclusive) {
    return executeAssertion(() -> assertIsBetween(info, comparisonStrategy, actual, startInclusive, endInclusive));
  }

  /// Same assertion as [#isBetween(LocalTime, LocalTime)] but here you pass [LocalTime] String representations which
  /// must follow
  /// [ISO LocalTime format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_TIME)
  /// to allow calling [LocalTime#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// LocalTime oneAm = LocalTime.parse("01:00:00");
  ///
  /// // assertions succeed:
  /// assertThat(oneAm).isBetween("00:59:59", "01:00:01")
  ///                  .isBetween("01:00:00", "01:00:01")
  ///                  .isBetween("00:59:59", "01:00:00")
  ///                  .isBetween("01:00:00", "01:00:00");
  ///
  /// // assertion fails:
  /// assertThat(oneAm).isBetween("00:59:00", "00:59:59");
  /// ```
  ///
  /// @param startInclusive the start value (inclusive), expected not to be null.
  /// @param endInclusive the end value (inclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given String can't be converted to a [LocalTime].
  /// @throws AssertionError if the actual value is not in \[start, end] period.
  /// @since 3.7.1
  public SELF isBetween(String startInclusive, String endInclusive) {
    return isBetween(parse(startInclusive), parse(endInclusive));
  }

  /// Verifies that the actual [LocalTime] is in the `]start, end[` period (start and end excluded).
  ///
  /// Example:
  /// ```java
  /// LocalTime localTime = LocalTime.now();
  ///
  /// // assertion succeeds:
  /// assertThat(localTime).isStrictlyBetween(localTime.minusSeconds(1), localTime.plusSeconds(1));
  ///
  /// // assertions fail:
  /// assertThat(localTime).isStrictlyBetween(localTime.minusSeconds(10), localTime.minusSeconds(1));
  /// assertThat(localTime).isStrictlyBetween(localTime.plusSeconds(1), localTime.plusSeconds(10));
  /// assertThat(localTime).isStrictlyBetween(localTime, localTime.plusSeconds(1));
  /// assertThat(localTime).isStrictlyBetween(localTime.minusSeconds(1), localTime);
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
  public SELF isStrictlyBetween(LocalTime startExclusive, LocalTime endExclusive) {
    return executeAssertion(() -> assertIsStrictlyBetween(info, comparisonStrategy, actual, startExclusive, endExclusive));
  }

  /// Same assertion as [#isStrictlyBetween(LocalTime, LocalTime)] but here you pass [LocalTime] String representations
  /// which must follow
  /// [ISO LocalTime format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_LOCAL_TIME)
  /// to allow calling [LocalTime#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// LocalTime oneAm = LocalTime.parse("01:00:00");
  ///
  /// // assertion succeeds:
  /// assertThat(oneAm).isStrictlyBetween("00:59:59", "01:00:01");
  ///
  /// // assertion fails:
  /// assertThat(oneAm).isStrictlyBetween("00:59:00", "00:59:59");
  /// assertThat(oneAm).isStrictlyBetween("01:00:00", "01:00:01");
  /// assertThat(oneAm).isStrictlyBetween("00:59:59", "01:00:00");
  /// ```
  ///
  /// @param startExclusive the start value (exclusive), expected not to be null.
  /// @param endExclusive the end value (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given String can't be converted to a [LocalTime].
  /// @throws AssertionError if the actual value is not in `]start, end[` period.
  /// @since 3.7.1
  public SELF isStrictlyBetween(String startExclusive, String endExclusive) {
    return isStrictlyBetween(parse(startExclusive), parse(endExclusive));
  }

  /// Verifies that actual `LocalTime` is in the given hour.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalTime.of(23, 59, 59)).hasHour(23);
  ///
  /// // Assertion fails:
  /// assertThat(LocalTime.of(23, 59, 59)).hasHour(22);
  /// ```
  ///
  /// @param hour the given hour.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws AssertionError if the actual `LocalTime` is not in the given hour.
  /// @since 3.23.0
  public SELF hasHour(int hour) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (actual.getHour() != hour) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldHaveDateField(actual, "hour", hour));
      }
    });
  }

  /// Verifies that actual `LocalTime` is in the given minute.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalTime.of(23, 59, 0)).hasMinute(59);
  ///
  /// // Assertion fails:
  /// assertThat(LocalTime.of(23, 59, 0)).hasMinute(58);
  /// ```
  ///
  /// @param minute the given minute.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws AssertionError if the actual `LocalTime` is not in the given minute.
  /// @since 3.23.0
  public SELF hasMinute(int minute) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (actual.getMinute() != minute) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldHaveDateField(actual, "minute", minute));
      }
    });
  }

  /// Verifies that actual `LocalTime` is in the given second.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalTime.of(23, 00, 59)).hasSecond(59);
  ///
  /// // Assertion fails:
  /// assertThat(LocalTime.of(23, 00, 59)).hasSecond(58);
  /// ```
  ///
  /// @param second the given second.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws AssertionError if the actual `LocalTime` is not in the given second.
  /// @since 3.23.0
  public SELF hasSecond(int second) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (actual.getSecond() != second) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldHaveDateField(actual, "second", second));
      }
    });
  }

  /// Verifies that actual `LocalTime` is in the given nano.
  ///
  /// Example:
  /// ```java
  /// // Assertion succeeds:
  /// assertThat(LocalTime.of(23, 59, 59, 59)).hasNano(59);
  ///
  /// // Assertion fails:
  /// assertThat(LocalTime.of(23, 59, 59, 59)).hasNano(58);
  /// ```
  ///
  /// @param nano the given nano.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `LocalTime` is `null`.
  /// @throws AssertionError if the actual `LocalTime` is not in the given second.
  /// @since 3.23.0
  public SELF hasNano(int nano) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (actual.getNano() != nano) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldHaveDateField(actual, "nano", nano));
      }
    });
  }

  @Override
  public SELF isCloseTo(LocalTime other, TemporalOffset<? super LocalTime> offset) {
    // overridden for javadoc link
    return super.isCloseTo(other, offset);
  }

  /// {@inheritDoc}
  @Override
  protected LocalTime parse(String localTimeAsString) {
    return LocalTime.parse(localTimeAsString);
  }

  private static boolean haveSameHourField(LocalTime actual, LocalTime other) {
    return actual.getHour() == other.getHour();
  }

}
