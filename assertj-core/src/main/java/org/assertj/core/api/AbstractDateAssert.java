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

import static java.util.Objects.requireNonNull;
import static java.util.concurrent.TimeUnit.HOURS;
import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.MINUTES;
import static java.util.concurrent.TimeUnit.SECONDS;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.util.DateUtil.newIsoDateFormat;
import static org.assertj.core.util.DateUtil.newIsoDateTimeFormat;
import static org.assertj.core.util.DateUtil.newIsoDateTimeWithIsoTimeZoneFormat;
import static org.assertj.core.util.DateUtil.newIsoDateTimeWithMsAndIsoTimeZoneFormat;
import static org.assertj.core.util.DateUtil.newIsoDateTimeWithMsFormat;
import static org.assertj.core.util.DateUtil.newTimestampDateFormat;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Lists.newArrayList;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TimeZone;
import java.util.function.Function;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.configuration.Configuration;
import org.assertj.core.configuration.ConfigurationProvider;
import org.assertj.core.internal.ComparatorBasedComparisonStrategy;
import org.assertj.core.internal.Dates;
import org.assertj.core.util.VisibleForTesting;

/// Base class for all implementations of assertions for [Date]s.
///
/// Note that assertions with date parameter come with two flavors, one is obviously a [Date] and the other is a
/// [String] representing a Date.
/// For the latter, the default format follows ISO 8901: "yyyy-MM-dd", user can override it with a custom format by
/// calling [#withDateFormat(DateFormat)].
/// The user custom format will then be used for all next Date assertions (i.e not limited to the current assertion) in
/// the test suite.
/// To turn back to default format, simply call [#withDefaultDateFormatsOnly()].
///
/// @author Tomasz Nurkiewicz (thanks for giving assertions idea)
/// @author Joel Costigliola
/// @author Mikhail Mazursky
/// @author William Delanoue
/// @author Michal Kordas
/// @author Eddú Meléndez
/// @param <SELF> the "self" type of this assertion class. Please read
///          "[Emulating 'self types' using Java Generics to simplify fluent API implementation](http://bit.ly/1IZIRcY)" for
///          more details.
public abstract class AbstractDateAssert<SELF extends AbstractDateAssert<SELF>> extends AbstractAssert<SELF, Date> {

  private static final String DATE_FORMAT_PATTERN_SHOULD_NOT_BE_NULL = "Given date format pattern should not be null";
  private static final String DATE_FORMAT_SHOULD_NOT_BE_NULL = "Given date format should not be null";

  private static boolean lenientParsing = Configuration.LENIENT_DATE_PARSING;

  /// the default DateFormat used to parse any String date representation.
  private static final ThreadLocal<List<DateFormat>> DEFAULT_DATE_FORMATS = ThreadLocal.withInitial(() -> list(newIsoDateTimeWithMsAndIsoTimeZoneFormat(lenientParsing),
                                                                                                               newIsoDateTimeWithMsFormat(lenientParsing),
                                                                                                               newTimestampDateFormat(lenientParsing),
                                                                                                               newIsoDateTimeWithIsoTimeZoneFormat(lenientParsing),
                                                                                                               newIsoDateTimeFormat(lenientParsing),
                                                                                                               newIsoDateFormat(lenientParsing)));

  @VisibleForTesting
  static List<DateFormat> defaultDateFormats() {
    if (defaultDateFormatMustBeRecreated()) {
      DEFAULT_DATE_FORMATS.remove();
    }
    return DEFAULT_DATE_FORMATS.get();
  }

  private static boolean defaultDateFormatMustBeRecreated() {
    // check default timezone or lenient flag changes, only check one date format since all are configured the same way
    DateFormat dateFormat = DEFAULT_DATE_FORMATS.get().get(0);
    return !dateFormat.getTimeZone().getID().equals(TimeZone.getDefault().getID()) || dateFormat.isLenient() != lenientParsing;
  }

  /// Used in String based Date assertions - like [#isAfter(String)] - to convert input date represented as string
  /// to Date.
  /// It keeps the insertion order, so the first format added will be the first format used.
  @VisibleForTesting
  static ThreadLocal<LinkedHashSet<DateFormat>> userDateFormats = ThreadLocal.withInitial(LinkedHashSet::new);

  @VisibleForTesting
  Dates dates = Dates.instance();

  protected AbstractDateAssert(Date actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Same assertion as [isEqualTo(Date date)][AbstractAssert#isEqualTo(Object)] but given date is represented as
  /// a `String` either with one of the supported default date formats or a user custom date format set with method
  /// [#withDateFormat(DateFormat)].
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isEqualTo("2002-12-18");
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isEqualTo("2002-12-19");
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if actual and given Date represented as String are not equal.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  public SELF isEqualTo(String dateAsString) {
    return isEqualTo(parse(dateAsString));
  }

  /// Calls [isEqualTo(Date date)][AbstractAssert#isEqualTo(Object)] after converting the given `Instant` to a
  /// `Date`.
  ///
  /// Example:
  /// ```java
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isEqualTo(Instant.parse("2002-12-18T00:00:00.00Z"));
  /// ```
  ///
  /// @param instant the given `Instant` to compare to actual.
  /// @return this assertion object.
  /// @throws NullPointerException if given `Instant` is `null`.
  /// @throws AssertionError if actual `Date` and given [Instant] are not equal (after converting instant to a Date).
  public SELF isEqualTo(Instant instant) {
    return isEqualTo(dateFrom(instant));
  }

  /// Same assertion as [AbstractDateAssert#isEqualToIgnoringHours(Date)] but given Date is represented as String
  /// either with one of the default supported date formats or user custom date format (set with method
  /// [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format take precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // OK : all dates fields are the same up to minutes excluded
  /// assertThat("2003-04-26T13:01:35").isEqualToIgnoringHours("2003-04-26T14:02:35");
  ///
  /// // KO : fail as day fields differ
  /// assertThat("2003-04-26T14:01:35").isEqualToIgnoringHours("2003-04-27T13:02:35")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if actual and given Date represented as String are not equal ignoring hours, minutes,
  ///           seconds and milliseconds.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  /// @deprecated Use [#isCloseTo(Date, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringHours(String dateAsString) {
    return isEqualToIgnoringHours(parse(dateAsString));
  }

  /// Same assertion as [AbstractDateAssert#isEqualToIgnoringHours(Date)] but given Date is represented as
  /// an `java.time.Instant`.
  ///
  /// Example:
  /// ```java
  /// assertThat(new Date()).isEqualToIgnoringHours(Instant.now());
  /// ```
  ///
  /// @param instant the given `Instant`.
  /// @return this assertion object.
  /// @throws AssertionError if actual `Date` and given `Instant` are not equal ignoring hours, minutes, seconds and
  ///           milliseconds.
  /// @since 3.19.0
  /// @deprecated Use [#isCloseTo(Instant, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringHours(Instant instant) {
    return isEqualToIgnoringHours(dateFrom(instant));
  }

  /// Same assertion as [AbstractAssert#isEqualTo(Object)] but the comparison ignores hours, minutes, seconds and
  /// milliseconds.
  ///
  /// Example:
  /// ```java
  /// Date date1 = parseDatetime("2003-04-26T13:01:35");
  /// Date date2 = parseDatetime("2003-04-26T14:01:00");
  /// Date date3 = parseDatetime("2003-04-27T13:01:35");
  ///
  /// // OK : all dates fields are the same up to hours excluded
  /// assertThat(date1).isEqualToIgnoringHours(date2);
  ///
  /// // KO : fail as day fields differ
  /// assertThat(date1).isEqualToIgnoringHours(date3);
  /// ```
  ///
  /// @param date the given Date.
  /// @return this assertion object.
  /// @throws AssertionError if actual and given Date represented as String are not equal ignoring hours, minutes,
  ///           seconds and milliseconds.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  /// @deprecated Use [#isCloseTo(Date, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringHours(Date date) {
    dates.assertIsEqualWithPrecision(info, actual, date, HOURS);
    return myself;
  }

  /// Same assertion as [AbstractDateAssert#isEqualToIgnoringMinutes(Date)] but given Date is represented as
  /// String either with one of the default supported date format or user custom date format (set with method
  /// [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format take precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// withDateFormat("yyyy-MM-dd'T'HH:mm:ss");
  /// // OK : all dates fields are the same up to minutes excluded
  /// assertThat("2003-04-26T13:01:35").isEqualToIgnoringMinutes("2003-04-26T13:02:35");
  ///
  /// // KO : fail as hour fields differ
  /// assertThat("2003-04-26T14:01:35").isEqualToIgnoringMinutes("2003-04-26T13:02:35")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if actual and given Date represented as String are not equal ignoring minutes, seconds and
  ///           milliseconds.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  /// @deprecated Use [#isCloseTo(Date, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringMinutes(String dateAsString) {
    return isEqualToIgnoringMinutes(parse(dateAsString));
  }

  /// Same assertion as [AbstractDateAssert#isEqualToIgnoringMinutes(Date)] but given Date is represented as
  /// an `java.time.Instant`.
  ///
  /// Example:
  /// ```java
  /// assertThat(new Date()).isEqualToIgnoringMinutes(Instant.now());
  /// ```
  ///
  /// @param instant the given `Instant`.
  /// @return this assertion object.
  /// @throws AssertionError if actual `Date` and given `Instant` are not equal ignoring minutes, seconds and
  ///           milliseconds.
  /// @since 3.19.0
  /// @deprecated Use [#isCloseTo(Instant, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringMinutes(Instant instant) {
    return isEqualToIgnoringMinutes(dateFrom(instant));
  }

  /// Same assertion as [AbstractAssert#isEqualTo(Object)] but given Date should not take care of minutes,
  /// seconds and millisecond precision.
  ///
  /// Example:
  /// ```java
  /// Date date1 = parseDatetime("2003-04-26T13:01:35");
  /// Date date2 = parseDatetime("2003-04-26T13:02:00");
  /// Date date3 = parseDatetime("2003-04-26T14:02:00");
  ///
  /// // OK : all dates fields are the same up to minutes excluded
  /// assertThat(date1).isEqualToIgnoringMinutes(date2);
  ///
  /// // KO : fail as hour fields differ
  /// assertThat(date1).isEqualToIgnoringMinutes(date3);
  /// ```
  ///
  /// @param date the given Date.
  /// @return this assertion object.
  /// @throws AssertionError if actual and given Date represented as String are not equal ignoring minutes, seconds and
  ///           milliseconds.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  /// @deprecated Use [#isCloseTo(Date, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringMinutes(Date date) {
    dates.assertIsEqualWithPrecision(info, actual, date, MINUTES);
    return myself;
  }

  /// Same assertion as [AbstractDateAssert#isEqualToIgnoringSeconds(Date)] but given Date is represented as
  /// String
  /// either with one of the default supported date formats or user custom date format (set with method
  /// [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// Date date1 = parseDatetime("2003-04-26T13:01:35");
  ///
  /// // OK : all dates fields are the same up to seconds excluded
  /// assertThat(date1).isEqualToIgnoringSeconds("2003-04-26T13:01:57");
  ///
  /// // KO : fail as minute fields differ
  /// assertThat(date1).isEqualToIgnoringMinutes("2003-04-26T13:02:00")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if actual and given Date represented as String are not equal ignoring seconds and
  ///           milliseconds.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  /// @deprecated Use [#isCloseTo(Date, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringSeconds(String dateAsString) {
    return isEqualToIgnoringSeconds(parse(dateAsString));
  }

  /// Same assertion as [AbstractDateAssert#isEqualToIgnoringSeconds(Date)] but given Date is represented as
  /// an `java.time.Instant`.
  ///
  /// Example:
  /// ```java
  /// assertThat(new Date()).isEqualToIgnoringSeconds(Instant.now());
  /// ```
  ///
  /// @param instant the given `Instant`.
  /// @return this assertion object.
  /// @throws AssertionError if actual `Date` and given `Instant` are not equal ignoring seconds and milliseconds.
  /// @since 3.19.0
  /// @deprecated Use [#isCloseTo(Instant, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringSeconds(Instant instant) {
    return isEqualToIgnoringSeconds(dateFrom(instant));
  }

  /// Same assertion as [AbstractAssert#isEqualTo(Object)] but given Date should not take care of seconds and
  /// millisecond precision.
  ///
  /// Example:
  /// ```java
  /// Date date1 = parseDatetime("2003-04-26T13:01:35");
  /// Date date2 = parseDatetime("2003-04-26T13:01:36");
  ///
  /// // OK : all dates fields are the same up to seconds excluded
  /// assertThat(date1).isEqualToIgnoringSeconds(date2);
  ///
  /// // KO : fail as minute fields differ
  /// Date date3 = parseDatetime("2003-04-26T13:02:00");
  /// assertThat(date1).isEqualToIgnoringSeconds(date3);
  /// ```
  ///
  /// @param date the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if actual and given Date represented as String are not equal ignoring seconds and
  ///           milliseconds.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  /// @deprecated Use [#isCloseTo(Date, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringSeconds(Date date) {
    dates.assertIsEqualWithPrecision(info, actual, date, SECONDS);
    return myself;
  }

  /// Same assertion as [AbstractDateAssert#isEqualToIgnoringMillis(Date)] but given Date is represented as String
  /// either with one of the default supported date formats or user custom date format (set with method
  /// [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// Date date1 = parseDatetimeWithMs("2003-04-26T13:01:35.998");
  ///
  /// // OK : all dates fields are the same up to milliseconds excluded
  /// assertThat().isEqualToIgnoringMillis("2003-04-26T13:01:35.997");
  ///
  /// // KO : fail as seconds fields differ
  /// assertThat("2003-04-26T13:01:35.998").isEqualToIgnoringMinutes("2003-04-26T13:01:36.998")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if actual and given Date represented as String are not equal ignoring milliseconds.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  /// @deprecated Use [#isCloseTo(Date, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringMillis(String dateAsString) {
    return isEqualToIgnoringMillis(parse(dateAsString));
  }

  /// Same assertion as [AbstractDateAssert#isEqualToIgnoringMillis(Date)] but given Date is represented as
  /// an `java.time.Instant`.
  ///
  /// Example:
  /// ```java
  /// assertThat(new Date()).isEqualToIgnoringMillis(Instant.now());
  /// ```
  ///
  /// @param instant the given `Instant`.
  /// @return this assertion object.
  /// @throws AssertionError if actual `Date` and given `Instant` are not equal ignoring milliseconds.
  /// @since 3.19.0
  /// @deprecated Use [#isCloseTo(Instant, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringMillis(Instant instant) {
    return isEqualToIgnoringMillis(dateFrom(instant));
  }

  /// Same assertion as [AbstractAssert#isEqualTo(Object)] but given Date should not take care of milliseconds
  /// precision.
  ///
  /// Example:
  /// ```java
  /// Date date1 = parseDatetimeAndMs("2003-04-26T13:01:35.001");
  /// Date date2 = parseDatetimeAndMs("2003-04-26T13:01:35.002");
  /// Date date3 = parseDatetimeAndMs("2003-04-26T14:01:36.001");
  ///
  /// // OK : all dates fields are the same up to milliseconds excluded
  /// assertThat(date1).isEqualToIgnoringMillis(date2);
  ///
  /// // KO : fail as second fields differ
  /// assertThat(date1).isEqualToIgnoringMillis(date3);
  /// ```
  ///
  /// @param date the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if actual and given Date represented as String are not equal ignoring milliseconds.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  /// @deprecated Use [#isCloseTo(Date, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isEqualToIgnoringMillis(Date date) {
    dates.assertIsEqualWithPrecision(info, actual, date, MILLISECONDS);
    return myself;
  }

  /// Same assertion as [isNotEqualTo(Date date)][AbstractAssert#isNotEqualTo(Object)] but given date is
  /// represented as String either with one of the supported default date formats or a user custom date format (set with
  /// method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isNotEqualTo("2002-12-19");
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isNotEqualTo("2002-12-18")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if actual and given Date represented as String are equal.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  public SELF isNotEqualTo(String dateAsString) {
    return isNotEqualTo(parse(dateAsString));
  }

  /// Same assertion as [isNotEqualTo(Date date)][AbstractAssert#isNotEqualTo(Object)] but given date is
  /// represented as an `java.time.Instant`.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isNotEqualTo(Instant.now());
  /// ```
  ///
  /// @param instant the given `Instant`.
  /// @return this assertion object.
  /// @throws AssertionError if actual `Date` and given `Instant` are equal.
  /// @since 3.19.0
  public SELF isNotEqualTo(Instant instant) {
    return isNotEqualTo(dateFrom(instant));
  }

  /// Same assertion as [Assert#isIn(Object...)]but given dates are represented as String either with one of the
  /// supported default date formats or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isIn("2002-12-17", "2002-12-18", "2002-12-19");
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isIn("2002-12-17", "2002-12-19", "2002-12-20")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param datesAsString the given Dates represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if actual is not in given Dates represented as String.
  /// @throws AssertionError if one of the given date as String could not be converted to a Date.
  public SELF isIn(String... datesAsString) {
    Date[] dates = toDateArray(datesAsString, this::parse);
    return isIn((Object[]) dates);
  }

  /// Same assertion as [Assert#isIn(Object...)]but given dates are represented as an `java.time.Instant`.
  ///
  /// Example:
  /// ```java
  /// // assertion will fail
  /// // theTwoTowers release date : 2002-12-18
  /// Instant now = Instant.now()
  /// assertThat(theTwoTowers.getReleaseDate()).isIn(now, now.plusSeconds(5), now.minusSeconds(5));
  /// ```
  ///
  /// @param instants the given dates represented as `Instant`.
  /// @return this assertion object.
  /// @throws AssertionError if actual is not in given dates represented as `Instant`.
  public SELF isIn(Instant... instants) {
    Date[] dates = toDateArray(instants, Date::from);
    return isIn((Object[]) dates);
  }

  /// Same assertion as [Assert#isIn(Iterable)] but given dates are represented as String either with one of the
  /// supported defaults date format or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format take precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isInWithStringDateCollection(asList("2002-12-17", "2002-12-18", "2002-12-19"));
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isInWithStringDateCollection(asList("2002-12-17", "2002-12-19", "2002-12-20"))
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// Method signature could not be `isIn(Collection<String>)` because it would be same signature as
  /// `isIn(Collection<Date>)` since java collection type are erased at runtime.
  ///
  /// @param datesAsString the given Dates represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if actual is not in given Dates represented as String.
  /// @throws AssertionError if one of the given date as String could not be converted to a Date.
  public SELF isInWithStringDateCollection(Collection<String> datesAsString) {
    return isIn(datesAsString.stream().map(this::parse).collect(toList()));
  }

  /// Same assertion as [Assert#isNotIn(Object...)] but given dates are represented as String either with one of the
  /// supported defaults date format or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format take precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isNotIn("2002-12-17", "2002-12-19");
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isNotIn("2002-12-17", "2002-12-18")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param datesAsString the given Dates represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if actual is in given Dates represented as String.
  /// @throws AssertionError if one of the given date as String could not be converted to a Date.
  public SELF isNotIn(String... datesAsString) {
    Date[] dates = toDateArray(datesAsString, this::parse);
    return isNotIn((Object[]) dates);
  }

  /// Same assertion as [Assert#isNotIn(Object...)] but given dates are represented as `java.time.Instant`.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// Instant now = Instant.now()
  /// assertThat(theTwoTowers.getReleaseDate()).isIn(now, now.plusSeconds(5), now.minusSeconds(5));
  /// ```
  ///
  /// @param instants the given dates represented as `Instant`.
  /// @return this assertion object.
  /// @throws AssertionError if actual is not in given dates represented as `Instant`.
  /// @since 3.19.0
  public SELF isNotIn(Instant... instants) {
    Date[] dates = toDateArray(instants, Date::from);
    return isNotIn((Object[]) dates);
  }

  /// Same assertion as [Assert#isNotIn(Iterable)] but given date is represented as String either with one of the
  /// supported default date formats or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isNotInWithStringDateCollection(Arrays.asList("2002-12-17", "2002-12-19"));
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isNotInWithStringDateCollection(Arrays.asList("2002-12-17", "2002-12-18"))
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed. Method signature could not be `isNotIn(Collection<String>)` because it would be same signature as
  /// `isNotIn(Collection<Date>)` since java collection type are erased at runtime.
  ///
  /// @param datesAsString the given Dates represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if actual is in given Dates represented as String.
  /// @throws AssertionError if one of the given date as String could not be converted to a Date.
  public SELF isNotInWithStringDateCollection(Collection<String> datesAsString) {
    return isNotIn(datesAsString.stream().map(this::parse).collect(toList()));
  }

  /// Verifies that the actual `Date` is **strictly** before the given one.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isBefore(theReturnOfTheKing.getReleaseDate());
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isBefore(theFellowshipOfTheRing.getReleaseDate());
  /// ```
  ///
  /// @param other the given Date.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if other `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not strictly before the given one.
  public SELF isBefore(Date other) {
    dates.assertIsBefore(info, actual, other);
    return myself;
  }

  /// Verifies that the actual `Date` is **strictly** before the given [Instant].
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isBefore(Instant.parse("2002-12-19T00:00:00.00Z"));
  ///
  /// // assertions fail
  /// assertThat(theTwoTowers.getReleaseDate()).isBefore(Instant.parse("2002-12-17T00:00:00.00Z"));
  /// assertThat(theTwoTowers.getReleaseDate()).isBefore(Instant.parse("2002-12-18T00:00:00.00Z"));
  /// ```
  ///
  /// @param other the given `Instant`.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if other `Instant` is `null`.
  /// @throws AssertionError if the actual `Date` is not strictly before the given `Instant`.
  /// @since 3.19.0
  public SELF isBefore(Instant other) {
    dates.assertIsBefore(info, actual, dateFrom(other));
    return myself;
  }

  /// Same assertion as [#isBefore(Date)] but given date is represented as String either with one of the
  /// supported default date formats or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isBefore("2002-12-19");
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isBefore("2002-12-17");
  /// assertThat(theTwoTowers.getReleaseDate()).isBefore("2002-12-18")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if given date as String is `null`.
  /// @throws AssertionError if the actual `Date` is not strictly before the given Date represented as
  ///           String.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  public SELF isBefore(String dateAsString) {
    return isBefore(parse(dateAsString));
  }

  /// Verifies that the actual `Date` is before or equals to the given one.
  ///
  /// Example:
  /// ```java
  /// SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
  ///
  /// // assertions will pass
  /// assertThat(dateFormat.parse("1990-12-01")).isBeforeOrEqualsTo(dateFormat.parse("2000-12-01"));
  /// assertThat(dateFormat.parse("2000-12-01")).isBeforeOrEqualsTo(dateFormat.parse("2000-12-01"));
  ///
  /// // assertion will fail
  /// assertThat(dateFormat.parse("2000-12-01")).isBeforeOrEqualsTo(dateFormat.parse("1990-12-01"));
  /// ```
  ///
  /// @param other the given Date.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if other `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not before or equals to the given one.
  /// @deprecated prefer calling [#isBeforeOrEqualTo(Date)]
  @Deprecated
  public SELF isBeforeOrEqualsTo(Date other) {
    return isBeforeOrEqualTo(other);
  }

  /// Verifies that the actual `Date` is before or equal to the given one.
  ///
  /// Example:
  /// ```java
  /// SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
  ///
  /// // assertions will pass
  /// assertThat(dateFormat.parse("1990-12-01")).isBeforeOrEqualTo(dateFormat.parse("2000-12-01"));
  /// assertThat(dateFormat.parse("2000-12-01")).isBeforeOrEqualTo(dateFormat.parse("2000-12-01"));
  ///
  /// // assertion will fail
  /// assertThat(dateFormat.parse("2000-12-01")).isBeforeOrEqualTo(dateFormat.parse("1990-12-01"));
  /// ```
  ///
  /// @param other the given Date.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if other `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not before or equals to the given one.
  public SELF isBeforeOrEqualTo(Date other) {
    dates.assertIsBeforeOrEqualTo(info, actual, other);
    return myself;
  }

  /// Verifies that the actual `Date` is before or equal to the given [Instant].
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isBeforeOrEqualTo(Instant.parse("2002-12-19T00:00:00.00Z"));
  /// assertThat(theTwoTowers.getReleaseDate()).isBeforeOrEqualTo(Instant.parse("2002-12-18T00:00:00.00Z"));
  ///
  /// // assertion fails
  /// assertThat(theTwoTowers.getReleaseDate()).isBeforeOrEqualTo(Instant.parse("2002-12-17T00:00:00.00Z"));
  /// ```
  ///
  /// @param other the given `Instant`.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if other `Instant` is `null`.
  /// @throws AssertionError if the actual `Date` is not before or equal to the given `Instant`.
  /// @since 3.19.0
  public SELF isBeforeOrEqualTo(Instant other) {
    dates.assertIsBeforeOrEqualTo(info, actual, dateFrom(other));
    return myself;
  }

  /// Same assertion as [#isBeforeOrEqualsTo(Date)] but given date is represented as String either with one of the
  /// supported default date formats or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isBeforeOrEqualsTo("2002-12-19");
  /// assertThat(theTwoTowers.getReleaseDate()).isBeforeOrEqualsTo("2002-12-18");
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isBeforeOrEqualsTo("2002-12-17")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if given date as String is `null`.
  /// @throws AssertionError if the actual `Date` is not before or equals to the given Date represented as
  ///           String.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  /// @deprecated prefer calling [#isBeforeOrEqualTo(String)]
  @Deprecated
  public SELF isBeforeOrEqualsTo(String dateAsString) {
    return isBeforeOrEqualTo(dateAsString);
  }

  /// Same assertion as [#isBeforeOrEqualTo(Date)] but given date is represented as String either with one of the
  /// supported defaults date format or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format take precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isBeforeOrEqualTo("2002-12-19");
  /// assertThat(theTwoTowers.getReleaseDate()).isBeforeOrEqualTo("2002-12-18");
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isBeforeOrEqualTo("2002-12-17")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if given date as String is `null`.
  /// @throws AssertionError if the actual `Date` is not before or equals to the given Date represented as
  ///           String.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  public SELF isBeforeOrEqualTo(String dateAsString) {
    return isBeforeOrEqualTo(parse(dateAsString));
  }

  /// Verifies that the actual `Date` is **strictly** after the given one.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isAfter(theFellowshipOfTheRing.getReleaseDate());
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isAfter(theReturnOfTheKing.getReleaseDate());
  /// ```
  ///
  /// @param other the given Date.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if other `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not strictly after the given one.
  public SELF isAfter(Date other) {
    dates.assertIsAfter(info, actual, other);
    return myself;
  }

  /// Verifies that the actual `Date` is **strictly** after the given [Instant].
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isAfter(Instant.parse("2002-12-17T00:00:00.00Z"));
  ///
  /// // assertions fail
  /// assertThat(theTwoTowers.getReleaseDate()).isAfter(Instant.parse("2002-12-18T00:00:00.00Z"));
  /// assertThat(theTwoTowers.getReleaseDate()).isAfter(Instant.parse("2002-12-19T00:00:00.00Z"));
  /// ```
  ///
  /// @param other the given `Instant`.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if other `Instant` is `null`.
  /// @throws AssertionError if the actual `Date` is not strictly after the given `Instant`.
  /// @since 3.19.0
  public SELF isAfter(Instant other) {
    dates.assertIsAfter(info, actual, dateFrom(other));
    return myself;
  }

  /// Same assertion as [#isAfter(Date)] but given date is represented as String either with one of the
  /// supported default date formats or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isAfter("2002-12-17");
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isAfter("2002-12-18");
  /// assertThat(theTwoTowers.getReleaseDate()).isAfter("2002-12-19")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if given date as String is `null`.
  /// @throws AssertionError if the actual `Date` is not strictly after the given Date represented as
  ///           String.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  public SELF isAfter(String dateAsString) {
    return isAfter(parse(dateAsString));
  }

  /// Verifies that the actual `Date` is after or equals to the given one.
  ///
  /// Example:
  /// ```java
  /// SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
  ///
  /// // assertions will pass
  /// assertThat(dateFormat.parse("2000-12-01")).isAfterOrEqualsTo(dateFormat.parse("1990-12-01"));
  /// assertThat(dateFormat.parse("2000-12-01")).isAfterOrEqualsTo(dateFormat.parse("2000-12-01"));
  ///
  /// // assertion will fail
  /// assertThat(dateFormat.parse("1990-12-01")).isAfterOrEqualsTo(dateFormat.parse("2000-12-01"));
  /// ```
  ///
  /// @param other the given Date.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if other `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not after or equals to the given one.
  /// @deprecated prefer calling [#isAfterOrEqualTo(Date)]
  @Deprecated
  public SELF isAfterOrEqualsTo(Date other) {
    return isAfterOrEqualTo(other);
  }

  /// Verifies that the actual `Date` is after or equal to the given one.
  ///
  /// Example:
  /// ```java
  /// SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
  ///
  /// // assertions will pass
  /// assertThat(dateFormat.parse("2000-12-01")).isAfterOrEqualTo(dateFormat.parse("1990-12-01"));
  /// assertThat(dateFormat.parse("2000-12-01")).isAfterOrEqualTo(dateFormat.parse("2000-12-01"));
  ///
  /// // assertion will fail
  /// assertThat(dateFormat.parse("1990-12-01")).isAfterOrEqualTo(dateFormat.parse("2000-12-01"));
  /// ```
  ///
  /// @param other the given Date.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if other `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not after or equals to the given one.
  public SELF isAfterOrEqualTo(Date other) {
    dates.assertIsAfterOrEqualTo(info, actual, other);
    return myself;
  }

  /// Verifies that the actual `Date` is after or equal to the given [Instant].
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).assertIsAfterOrEqualTo(Instant.parse("2002-12-17T00:00:00.00Z"))
  ///                                          .assertIsAfterOrEqualTo(Instant.parse("2002-12-18T00:00:00.00Z"));
  /// // assertion fails
  /// assertThat(theTwoTowers.getReleaseDate()).assertIsAfterOrEqualTo(Instant.parse("2002-12-19T00:00:00.00Z"));
  /// ```
  ///
  /// @param other the given `Instant`.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if other `Instant` is `null`.
  /// @throws AssertionError if the actual `Date` is not after or equal to the given `Instant`.
  /// @since 3.19.0
  public SELF isAfterOrEqualTo(Instant other) {
    dates.assertIsAfterOrEqualTo(info, actual, dateFrom(other));
    return myself;
  }

  /// Same assertion as [#isAfterOrEqualsTo(Date)] but given date is represented as String either with one of the
  /// supported default date formats or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isAfterOrEqualsTo("2002-12-17");
  /// assertThat(theTwoTowers.getReleaseDate()).isAfterOrEqualsTo("2002-12-18");
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isAfterOrEqualsTo("2002-12-19")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if given date as String is `null`.
  /// @throws AssertionError if the actual `Date` is not after or equals to the given Date represented as
  ///           String.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  /// @deprecated prefer calling [#isAfterOrEqualTo(String)]
  @Deprecated
  public SELF isAfterOrEqualsTo(String dateAsString) {
    return isAfterOrEqualTo(dateAsString);
  }

  /// Same assertion as [#isAfterOrEqualTo(Date)] but given date is represented as String either with one of the
  /// supported defaults date format or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format take precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isAfterOrEqualTo("2002-12-17");
  /// assertThat(theTwoTowers.getReleaseDate()).isAfterOrEqualTo("2002-12-18");
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isAfterOrEqualTo("2002-12-19")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if given date as String is `null`.
  /// @throws AssertionError if the actual `Date` is not after or equals to the given Date represented as
  ///           String.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  public SELF isAfterOrEqualTo(String dateAsString) {
    return isAfterOrEqualTo(parse(dateAsString));
  }

  /// Verifies that the actual `Date` is in `[start, end[` period (start included, end excluded).
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isBetween(theFellowshipOfTheRing.getReleaseDate(),
  ///                                                     theReturnOfTheKing.getReleaseDate());
  ///
  /// // assertion will fail
  /// assertThat(theFellowshipOfTheRing.getReleaseDate()).isBetween(theTwoTowers.getReleaseDate(),
  ///                                                               theReturnOfTheKing.getReleaseDate());
  /// ```
  ///
  /// @param start the period start (inclusive), expected not to be null.
  /// @param end the period end (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if start `Date` is `null`.
  /// @throws NullPointerException if end `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not in `[start, end[` period.
  public SELF isBetween(Date start, Date end) {
    return isBetween(start, end, true, false);
  }

  /// Same assertion as [#isBetween(Date, Date)] but given date is represented as String either with one of the
  /// supported defaults date format or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format take precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isBetween("2002-12-17", "2002-12-19");
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isBetween("2002-12-15", "2002-12-17")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param start the period start (inclusive), expected not to be null.
  /// @param end the period end (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if start Date as String is `null`.
  /// @throws NullPointerException if end Date as String is `null`.
  /// @throws AssertionError if the actual `Date` is not in `[start, end[` period.
  /// @throws AssertionError if one of the given date as String could not be converted to a Date.
  public SELF isBetween(String start, String end) {
    return isBetween(parse(start), parse(end));
  }

  /// Same assertion as [#isBetween(Date, Date)] but given period is represented with [java.time.Instant].
  ///
  /// Example:
  /// ```java
  /// assertThat(new Date()).isBetween(Instant.now().minusSeconds(5), Instant.now().plusSeconds(5));
  /// ```
  ///
  /// @param start the period start (inclusive), expected not to be null.
  /// @param end the period end (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if start Instant as String is `null`.
  /// @throws NullPointerException if end Instant as String is `null`.
  /// @throws AssertionError if the actual `Date` is not in `[start, end[` period.
  /// @since 3.19.0
  public SELF isBetween(Instant start, Instant end) {
    return isBetween(dateFrom(start), dateFrom(end));
  }

  /// Verifies that the actual `Date` is in the given period defined by start and end dates.
  /// To include start
  /// in the period set inclusiveStart parameter to `true`.
  /// To include end in the period set inclusiveEnd
  /// parameter to `true`.
  ///
  /// Example:
  /// ```java
  /// SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
  /// // assertions will pass
  /// assertThat(format.parse("2000-01-01")).isBetween(format.parse("2000-01-01"), format.parse("2100-12-01"), true, true);
  /// assertThat(format.parse("2000-01-01")).isBetween(format.parse("1900-01-01"), format.parse("2000-01-01"), true, true);
  /// assertThat(format.parse("2000-01-01")).isBetween(format.parse("1900-01-01"), format.parse("2100-01-01"), false, false);
  ///
  /// // assertions will fail
  /// assertThat(format.parse("2000-01-01")).isBetween(format.parse("2000-01-01"), format.parse("2100-12-01"), false, true);
  /// assertThat(format.parse("2000-01-01")).isBetween(format.parse("1900-01-01"), format.parse("2000-01-01"), true, false);
  /// ```
  ///
  /// @param start the period start, expected not to be null.
  /// @param end the period end, expected not to be null.
  /// @param inclusiveStart whether to include start date in period.
  /// @param inclusiveEnd whether to include end date in period.
  /// @return this assertion object.
  /// @throws AssertionError if `actual` is `null`.
  /// @throws NullPointerException if start `Date` is `null`.
  /// @throws NullPointerException if end `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not in (start, end) period.
  public SELF isBetween(Date start, Date end, boolean inclusiveStart, boolean inclusiveEnd) {
    dates.assertIsBetween(info, actual, start, end, inclusiveStart, inclusiveEnd);
    return myself;
  }

  /// Same assertion as [#isBetween(Date, Date, boolean, boolean)] but given date is represented as String either
  /// with one of the supported default date formats or a user custom date format (set with method
  /// [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isBetween("2002-12-17", "2002-12-18", false, true);
  /// assertThat(theTwoTowers.getReleaseDate()).isBetween("2002-12-18", "2002-12-19", true, false);
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isBetween("2002-12-17", "2002-12-18", false, false)
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param start the period start, expected not to be null.
  /// @param end the period end, expected not to be null.
  /// @param inclusiveStart whether to include start date in period.
  /// @param inclusiveEnd whether to include end date in period.
  /// @return this assertion object.
  /// @throws AssertionError if `actual` is `null`.
  /// @throws NullPointerException if start Date as String is `null`.
  /// @throws NullPointerException if end Date as String is `null`.
  /// @throws AssertionError if the actual `Date` is not in (start, end) period.
  /// @throws AssertionError if one of the given date as String could not be converted to a Date.
  public SELF isBetween(String start, String end, boolean inclusiveStart, boolean inclusiveEnd) {
    dates.assertIsBetween(info, actual, parse(start), parse(end), inclusiveStart, inclusiveEnd);
    return myself;
  }

  /// Same assertion as [#isBetween(Date, Date, boolean, boolean)] but given period is represented with
  /// [java.time.Instant].
  ///
  /// Example:
  /// ```java
  /// assertThat(new Date()).isBetween(Instant.now().minusSeconds(5), Instant.now().plusSeconds(5), true, true);
  /// ```
  ///
  /// @param start the period start, expected not to be null.
  /// @param end the period end, expected not to be null.
  /// @param inclusiveStart whether to include start date in period.
  /// @param inclusiveEnd whether to include end date in period.
  /// @return this assertion object.
  /// @throws AssertionError if `actual` is `null`.
  /// @throws NullPointerException if start Date as Instant is `null`.
  /// @throws NullPointerException if end Date as Instant is `null`.
  /// @throws AssertionError if the actual `Date` is not in (start, end) period.
  /// @since 3.19.0
  public SELF isBetween(Instant start, Instant end, boolean inclusiveStart, boolean inclusiveEnd) {
    dates.assertIsBetween(info, actual, dateFrom(start), dateFrom(end), inclusiveStart, inclusiveEnd);
    return myself;
  }

  /// Verifies that the actual `Date` is not in the given period defined by start and end dates.
  /// To include start in the period set inclusiveStart parameter to `true`.
  /// To include end in the period set inclusiveEnd parameter to `true`.
  ///
  /// Example:
  /// ```java
  /// SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
  /// // assertions will pass
  /// assertThat(format.parse("2000-01-01")).isNotBetween(format.parse("2000-01-01"), format.parse("2100-12-01"), false, true);
  /// assertThat(format.parse("2000-01-01")).isNotBetween(format.parse("1900-01-01"), format.parse("2000-01-01"), true, false);
  ///
  /// // assertions will fail
  /// assertThat(format.parse("2000-01-01")).isNotBetween(format.parse("2000-01-01"), format.parse("2100-12-01"), true, true);
  /// assertThat(format.parse("2000-01-01")).isNotBetween(format.parse("1900-01-01"), format.parse("2000-01-01"), true, true);
  /// assertThat(format.parse("2000-01-01")).isNotBetween(format.parse("1900-01-01"), format.parse("2100-01-01"), false, false);
  /// ```
  ///
  /// @param start the period start (inclusive), expected not to be null.
  /// @param end the period end (exclusive), expected not to be null.
  /// @param inclusiveStart whether to include start date in period.
  /// @param inclusiveEnd whether to include end date in period.
  /// @return this assertion object.
  /// @throws AssertionError if `actual` is `null`.
  /// @throws NullPointerException if start `Date` is `null`.
  /// @throws NullPointerException if end `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not in (start, end) period.
  public SELF isNotBetween(Date start, Date end, boolean inclusiveStart, boolean inclusiveEnd) {
    dates.assertIsNotBetween(info, actual, start, end, inclusiveStart, inclusiveEnd);
    return myself;
  }

  /// Verifies that the actual `Date` is not in the given period defined by start and end dates.
  /// To include start in the period set inclusiveStart parameter to `true`.
  /// To include end in the period set inclusiveEnd parameter to `true`.
  ///
  /// Example:
  /// ```java
  /// SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
  /// // assertions will pass
  /// assertThat(format.parse("2000-01-01")).isNotBetween(format.parse("2000-01-01T00:00:00Z"),
  ///                                                     format.parse("2100-12-01T00:00:00Z"), false, true);
  /// assertThat(format.parse("2000-01-01")).isNotBetween(format.parse("1900-01-01T00:00:00Z"),
  ///                                                     format.parse("2000-01-01T00:00:00Z"), true, false);
  ///
  /// // assertions will fail
  /// assertThat(format.parse("2000-01-01")).isNotBetween(format.parse("2000-01-01T00:00:00Z"),
  ///                                                     format.parse("2100-12-01T00:00:00Z"), true, true);
  /// assertThat(format.parse("2000-01-01")).isNotBetween(format.parse("1900-01-01T00:00:00Z"),
  ///                                                     format.parse("2000-01-01T00:00:00Z"), true, true);
  /// assertThat(format.parse("2000-01-01")).isNotBetween(format.parse("1900-01-01T00:00:00Z"),
  ///                                                     format.parse("2100-01-01T00:00:00Z"), false, false);
  /// ```
  ///
  /// @param start the period start (inclusive), expected not to be null.
  /// @param end the period end (exclusive), expected not to be null.
  /// @param inclusiveStart whether to include start date in period.
  /// @param inclusiveEnd whether to include end date in period.
  /// @return this assertion object.
  /// @throws AssertionError if `actual` is `null`.
  /// @throws NullPointerException if start `Instant` is `null`.
  /// @throws NullPointerException if end `Instant` is `null`.
  /// @throws AssertionError if the actual `Date` is not in (start, end) period.
  /// @since 3.19.0
  public SELF isNotBetween(Instant start, Instant end, boolean inclusiveStart, boolean inclusiveEnd) {
    dates.assertIsNotBetween(info, actual, dateFrom(start), dateFrom(end), inclusiveStart, inclusiveEnd);
    return myself;
  }

  /// Same assertion as [#isNotBetween(Date, Date, boolean, boolean)] but given date is represented as String
  /// either with one of the supported default date formats or a user custom date format (set with method
  /// [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isNotBetween("2002-12-17", "2002-12-18", false, false);
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isNotBetween("2002-12-17", "2002-12-18", false, true);
  /// assertThat(theTwoTowers.getReleaseDate()).isNotBetween("2002-12-18", "2002-12-19", true, false)
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param start the period start (inclusive), expected not to be null.
  /// @param end the period end (exclusive), expected not to be null.
  /// @param inclusiveStart whether to include start date in period.
  /// @param inclusiveEnd whether to include end date in period.
  /// @return this assertion object.
  /// @throws AssertionError if `actual` is `null`.
  /// @throws NullPointerException if start Date as String is `null`.
  /// @throws NullPointerException if end Date as String is `null`.
  /// @throws AssertionError if the actual `Date` is not in (start, end) period.
  /// @throws AssertionError if one of the given date as String could not be converted to a Date.
  public SELF isNotBetween(String start, String end, boolean inclusiveStart, boolean inclusiveEnd) {
    return isNotBetween(parse(start), parse(end), inclusiveStart, inclusiveEnd);
  }

  /// Verifies that the actual `Date` is not in `[start, end[` period
  ///
  /// Example:
  /// ```java
  /// SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
  /// // assertions will pass
  /// assertThat(format.parse("1900-01-01")).isNotBetween(format.parse("2000-01-01"), format.parse("2100-12-01"));
  /// assertThat(format.parse("2200-01-01")).isNotBetween(format.parse("2000-01-01"), format.parse("2100-12-01"));
  /// assertThat(format.parse("2000-01-01")).isNotBetween(format.parse("1900-01-01"), format.parse("2000-01-01"));
  ///
  /// // assertions will fail
  /// assertThat(format.parse("2001-12-24")).isNotBetween(format.parse("2000-01-01"), format.parse("2100-01-01"));
  /// assertThat(format.parse("1900-01-01")).isNotBetween(format.parse("1900-01-01"), format.parse("2000-01-01"));
  /// ```
  ///
  /// @param start the period start (inclusive), expected not to be null.
  /// @param end the period end (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if start `Date` is `null`.
  /// @throws NullPointerException if end `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is in `[start, end[` period.
  public SELF isNotBetween(Date start, Date end) {
    return isNotBetween(start, end, true, false);
  }

  /// Verifies that the actual `Date` is not in `[start, end[` period
  ///
  /// Example:
  /// ```java
  /// SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
  /// // assertions will pass
  /// assertThat(format.parse("1900-01-01")).isNotBetween(Instant.parse("2000-01-01T00:00:00Z"),
  ///                                                     Instant.parse("2100-12-01T00:00:00Z"));
  /// assertThat(format.parse("2200-01-01")).isNotBetween(Instant.parse("2000-01-01T00:00:00Z"),
  ///                                                     Instant.parse("2100-12-01T00:00:00Z"));
  /// assertThat(format.parse("2000-01-01")).isNotBetween(Instant.parse("1900-01-01T00:00:00Z"),
  ///                                                     Instant.parse("2000-01-01T00:00:00Z"));
  ///
  /// // assertions will fail
  /// assertThat(format.parse("2001-12-24")).isNotBetween(Instant.parse("2000-01-01T00:00:00Z"),
  ///                                                     Instant.parse("2100-01-01T00:00:00Z"));
  /// assertThat(format.parse("1900-01-01")).isNotBetween(Instant.parse("1900-01-01T00:00:00Z"),
  ///                                                     Instant.parse("2000-01-01T00:00:00Z"));
  /// ```
  ///
  /// @param start the period start (inclusive), expected not to be null.
  /// @param end the period end (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if start `Instant` is `null`.
  /// @throws NullPointerException if end `Instant` is `null`.
  /// @throws AssertionError if the actual `Date` is in `[start, end[` period.
  /// @since 3.19.0
  public SELF isNotBetween(Instant start, Instant end) {
    return isNotBetween(dateFrom(start), dateFrom(end), true, false);
  }

  /// Same assertion as [#isNotBetween(Date, Date)] but given date is represented as String either with one of the
  /// supported default date formats or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(theFellowshipOfTheRing.getReleaseDate()).isNotBetween("2002-12-01", "2002-12-10");
  ///
  /// // assertion will fail
  /// assertThat(theFellowshipOfTheRing.getReleaseDate()).isNotBetween("2002-12-01", "2002-12-19")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param start the period start (inclusive), expected not to be null.
  /// @param end the period end (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if start Date as String is `null`.
  /// @throws NullPointerException if end Date as String is `null`.
  /// @throws AssertionError if the actual `Date` is in `[start, end[` period.
  /// @throws AssertionError if one of the given date as String could not be converted to a Date.
  public SELF isNotBetween(String start, String end) {
    return isNotBetween(parse(start), parse(end), true, false);
  }

  /// Verifies that the actual `Date` is strictly in the past.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(theTwoTowers.getReleaseDate()).isInThePast();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not in the past.
  public SELF isInThePast() {
    dates.assertIsInThePast(info, actual);
    return myself;
  }

  /// Verifies that the actual `Date` is today, that is matching current year, month and day (no check on hour,
  /// minute, second, milliseconds).
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new Date()).isToday();
  ///
  /// // assertion will fail
  /// assertThat(theFellowshipOfTheRing.getReleaseDate()).isToday();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not today.
  public SELF isToday() {
    dates.assertIsToday(info, actual);
    return myself;
  }

  /// Verifies that the actual `Date` is strictly in the future.
  ///
  /// Example:
  /// ```java
  /// Date now = new Date();
  /// // assertion succeeds:
  /// assertThat(new Date(now.getTime() + 1000)).isInTheFuture();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not in the future.
  public SELF isInTheFuture() {
    dates.assertIsInTheFuture(info, actual);
    return myself;
  }

  /// Verifies that the actual `Date` is **strictly** before the given year.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isBeforeYear(2004);
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isBeforeYear(2002);
  /// assertThat(theTwoTowers.getReleaseDate()).isBeforeYear(2000);
  /// ```
  ///
  /// @param year the year to compare actual year to
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` year is after or equals to the given year.
  public SELF isBeforeYear(int year) {
    dates.assertIsBeforeYear(info, actual, year);
    return myself;
  }

  /// Verifies that the actual `Date` is **strictly** after the given year.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).isAfterYear(2001);
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).isAfterYear(2002);
  /// assertThat(theTwoTowers.getReleaseDate()).isAfterYear(2004);
  /// ```
  ///
  /// @param year the year to compare actual year to
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` year is before or equals to the given year.
  public SELF isAfterYear(int year) {
    dates.assertIsAfterYear(info, actual, year);
    return myself;
  }

  /// Verifies that the actual `Date` year is equal to the given year.
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).hasYear(2002);
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).hasYear(2004);
  /// ```
  ///
  /// @param year the year to compare actual year to
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` year is not equal to the given year.
  public SELF hasYear(int year) {
    dates.assertHasYear(info, actual, year);
    return myself;
  }

  /// @param year the year to compare actual year to
  /// @return this assertion object.
  /// @deprecated use [#hasYear(int)] instead.
  @Deprecated
  public SELF isWithinYear(int year) {
    return hasYear(year);
  }

  /// Verifies that the actual `Date` month is equal to the given month, **month value starting at 1**
  /// (January=1, February=2, ...).
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).hasMonth(12);
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).hasMonth(10);
  /// ```
  ///
  /// @param month the month to compare actual month to, **month value starting at 1** (January=1, February=2, ...).
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` month is not equal to the given month.
  public SELF hasMonth(int month) {
    dates.assertHasMonth(info, actual, month);
    return myself;
  }

  /// @param month the month to compare actual month to, **month value starting at 1** (January=1, February=2, ...).
  /// @return this assertion object.
  /// @deprecated use [#hasMonth(int)] instead.
  @Deprecated
  public SELF isWithinMonth(int month) {
    return hasMonth(month);
  }

  /// Verifies that the actual `Date` day of month is equal to the given day of month.
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// // theTwoTowers release date : 2002-12-18
  /// assertThat(theTwoTowers.getReleaseDate()).hasDayOfMonth(18);
  ///
  /// // assertion will fail
  /// assertThat(theTwoTowers.getReleaseDate()).hasDayOfMonth(20);
  /// ```
  ///
  /// @param dayOfMonth the day of month to compare actual day of month to
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` month is not equal to the given day of month.
  public SELF hasDayOfMonth(int dayOfMonth) {
    dates.assertHasDayOfMonth(info, actual, dayOfMonth);
    return myself;
  }

  /// @param dayOfMonth the day of month to compare actual day of month to
  /// @return this assertion object.
  /// @deprecated use [#hasDayOfMonth(int)] instead.
  @Deprecated
  public SELF isWithinDayOfMonth(int dayOfMonth) {
    return hasDayOfMonth(dayOfMonth);
  }

  /// Verifies that the actual `Date` day of week is equal to the given day of week (see
  /// [java.util.Calendar#DAY_OF_WEEK] for valid values).
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new Date(parseDatetime("2003-04-26T13:20:35").getTime()).hasDayOfWeek(Calendar.SATURDAY);
  ///
  /// // assertion will fail
  /// assertThat(new Date(parseDatetime("2003-04-26T13:20:35").getTime()).hasDayOfWeek(Calendar.MONDAY);
  /// ```
  ///
  /// @param dayOfWeek the day of week to compare actual day of week to, see [java.util.Calendar#DAY_OF_WEEK] for valid
  ///          values
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` week is not equal to the given day of week.
  public SELF hasDayOfWeek(int dayOfWeek) {
    dates.assertHasDayOfWeek(info, actual, dayOfWeek);
    return myself;
  }

  /// @param dayOfWeek the day of week to compare actual day of week to, see [java.util.Calendar#DAY_OF_WEEK] for valid
  ///          values
  /// @return this assertion object.
  /// @deprecated use [#hasDayOfWeek(int)] instead.
  @Deprecated
  public SELF isWithinDayOfWeek(int dayOfWeek) {
    return hasDayOfWeek(dayOfWeek);
  }

  /// Verifies that the actual `Date` hour of day is equal to the given hour of day (24-hour clock).
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new Date(parseDatetime("2003-04-26T13:20:35").getTime()).hasHourOfDay(13);
  ///
  /// // assertion will fail
  /// assertThat(new Date(parseDatetime("2003-04-26T13:20:35").getTime()).hasHourOfDay(22);
  /// ```
  ///
  /// @param hourOfDay the hour of day to compare actual hour of day to (24-hour clock)
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` hour is not equal to the given hour.
  public SELF hasHourOfDay(int hourOfDay) {
    dates.assertHasHourOfDay(info, actual, hourOfDay);
    return myself;
  }

  /// @param hourOfDay the hour of day to compare actual hour of day to (24-hour clock)
  /// @return this assertion object.
  /// @deprecated use [#hasHourOfDay(int)] instead.
  @Deprecated
  public SELF isWithinHourOfDay(int hourOfDay) {
    return hasHourOfDay(hourOfDay);
  }

  /// Verifies that the actual `Date` minute is equal to the given minute.
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new Date(parseDatetime("2003-04-26T13:20:35").getTime()).hasMinute(20);
  ///
  /// // assertion will fail
  /// assertThat(new Date(parseDatetime("2003-04-26T13:20:35").getTime()).hasMinute(17);
  /// ```
  ///
  /// @param minute the minute to compare actual minute to
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` minute is not equal to the given minute.
  public SELF hasMinute(int minute) {
    dates.assertHasMinute(info, actual, minute);
    return myself;
  }

  /// @param minute the minute to compare actual minute to
  /// @return this assertion object.
  /// @deprecated use [#hasMinute(int)] instead.
  @Deprecated
  public SELF isWithinMinute(int minute) {
    return hasMinute(minute);
  }

  /// Verifies that the actual `Date` second is equal to the given second.
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new Date(parseDatetime("2003-04-26T13:20:35").getTime()).hasSecond(35);
  ///
  /// // assertion will fail
  /// assertThat(new Date(parseDatetime("2003-04-26T13:20:35").getTime()).hasSecond(11);
  /// ```
  ///
  /// @param second the second to compare actual second to
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` second is not equal to the given second.
  public SELF hasSecond(int second) {
    dates.assertHasSecond(info, actual, second);
    return myself;
  }

  /// @param second the second to compare actual second to
  /// @return this assertion object.
  /// @deprecated use [#hasSecond(int)] instead.
  @Deprecated
  public SELF isWithinSecond(int second) {
    return hasSecond(second);
  }

  /// Verifies that the actual `Date` millisecond is equal to the given millisecond.
  ///
  /// Examples:
  /// ```java
  /// // assertion will pass
  /// assertThat(parseDatetimeWithMs("2003-04-26T13:20:35.017")).hasMillisecond(17);
  ///
  /// // assertion will fail
  /// assertThat(parseDatetimeWithMs("2003-04-26T13:20:35.017")).hasMillisecond(25);
  /// ```
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// @param millisecond the millisecond to compare actual millisecond to
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` millisecond is not equal to the given millisecond.
  public SELF hasMillisecond(int millisecond) {
    dates.assertHasMillisecond(info, actual, millisecond);
    return myself;
  }

  /// @param millisecond the millisecond to compare actual millisecond to
  /// @return this assertion object.
  /// @deprecated use [#hasMillisecond(int)] instead.
  @Deprecated
  public SELF isWithinMillisecond(int millisecond) {
    return hasMillisecond(millisecond);
  }

  /// Verifies that actual and given `Date` are in the same year.
  ///
  /// Example:
  /// ```java
  /// Date date1 = parse("2003-04-26");
  /// Date date2 = parse("2003-05-27");
  ///
  /// assertThat(date1).isInSameYearAs(date2);
  /// ```
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// @param other the given `Date` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Date` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same year.
  public SELF isInSameYearAs(Date other) {
    dates.assertIsInSameYearAs(info, actual, other);
    return myself;
  }

  /// Verifies that actual `Date` and given `Instant` are in the same year.
  ///
  /// Example:
  /// ```java
  /// Date date = parse("2003-04-26");
  /// Instant instant = Instant.parse("2003-04-26T12:30:00Z");
  ///
  /// assertThat(date).isInSameYearAs(instant);
  /// ```
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// @param other the given `Instant` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Instant` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual `Date` and given `Instant` are not in the same year.
  /// @since 3.19.0
  public SELF isInSameYearAs(Instant other) {
    dates.assertIsInSameYearAs(info, actual, dateFrom(other));
    return myself;
  }

  /// Same assertion as [#isInSameYearAs(Date)] but given date is represented as String either with one of the
  /// supported defaults date format or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format take precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// Date date1 = parse("2003-04-26");
  /// assertThat(date1).isInSameYearAs("2003-05-27")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws NullPointerException if dateAsString parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given Date represented as String are not in the same year.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  public SELF isInSameYearAs(String dateAsString) {
    return isInSameYearAs(parse(dateAsString));
  }

  /// Verifies that actual and given `Date` have same month and year fields.
  ///
  /// Example:
  /// ```java
  /// Date date1 = parse("2003-04-26");
  /// Date date2 = parse("2003-04-27");
  ///
  /// assertThat(date1).isInSameMonthAs(date2);
  /// ```
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// @param other the given `Date` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Date` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same month and year.
  public SELF isInSameMonthAs(Date other) {
    dates.assertIsInSameMonthAs(info, actual, other);
    return myself;
  }

  /// Verifies that actual `Date` and given `Instant` have same month and year fields.
  ///
  /// Example:
  /// ```java
  /// Date date = parse("2003-04-26");
  /// Instant instant = Instant.parse("2003-04-27T12:30:00Z");
  ///
  /// assertThat(date).isInSameMonthAs(instant);
  /// ```
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// @param other the given `Instant` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Instant` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual `Date` and given `Instant` are not in the same month and year.
  /// @since 3.19.0
  public SELF isInSameMonthAs(Instant other) {
    dates.assertIsInSameMonthAs(info, actual, dateFrom(other));
    return myself;
  }

  /// Same assertion as [#isInSameMonthAs(Date)]but given date is represented as String either with one of the
  /// supported default date formats or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// Date date1 = parse("2003-04-26");
  /// assertThat(date1).isInSameMonthAs("2003-04-27")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws NullPointerException if dateAsString parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same month.
  public SELF isInSameMonthAs(String dateAsString) {
    return isInSameMonthAs(parse(dateAsString));
  }

  /// Verifies that actual and given `Date` have the same day of month, month and year fields values.
  ///
  /// Example:
  /// ```java
  /// Date date1 = parseDatetime("2003-04-26T23:17:00");
  /// Date date2 = parseDatetime("2003-04-26T12:30:00");
  ///
  /// assertThat(date1).isInSameDayAs(date2);
  /// ```
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// This assertion is logically equivalent to [#isEqualToIgnoringHours(Date)].
  ///
  /// @param other the given `Date` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Date` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same day, month and year.
  public SELF isInSameDayAs(Date other) {
    dates.assertIsInSameDayAs(info, actual, other);
    return myself;
  }

  /// Verifies that actual `Date` and given `Instant` have the same day of month, month and year fields values.
  ///
  /// Example:
  /// ```java
  /// Date date = parseDatetime("2003-04-26T23:17:00");
  /// Instant instant = Instant.parse("2003-04-26T12:30:00Z");
  ///
  /// assertThat(date).isInSameDayAs(instant);
  /// ```
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// This assertion is logically equivalent to [#isEqualToIgnoringHours(Instant)].
  ///
  /// @param other the given `Date` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Instant` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual `Date` and given `Instant` are not in the same day, month and year.
  /// @since 3.19.0
  public SELF isInSameDayAs(Instant other) {
    dates.assertIsInSameDayAs(info, actual, dateFrom(other));
    return myself;
  }

  /// Same assertion as [#isInSameDayAs(Date)] but given date is represented as String either with one of the
  /// supported default date formats or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// Date date1 = parseDatetime("2003-04-26T23:17:00");
  /// assertThat(date1).isInSameDayAs("2003-04-26")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// This assertion is logically equivalent to [#isEqualToIgnoringHours(String)].
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws NullPointerException if dateAsString parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same day of month.
  public SELF isInSameDayAs(String dateAsString) {
    return isInSameDayAs(parse(dateAsString));
  }

  /// Verifies that actual and given `Date` are chronologically in the same hour (i.e. their time difference < 1 hour).
  ///
  /// This assertion succeeds as time difference is exactly < 1h:
  /// ```java
  /// Date date1 = parseDatetime("2003-04-26T13:00:00");
  /// Date date2 = parseDatetime("2003-04-26T13:30:00");
  /// assertThat(date1).isInSameHourWindowAs(date2);
  /// ```
  ///
  /// Two dates can have different hour fields and yet be in the same chronological hour, example:
  /// ```java
  /// Date date1 = parseDatetime("2003-04-26T13:00:00");
  /// Date date2 = parseDatetime("2003-04-26T12:59:59");
  /// // succeeds as time difference == 1s
  /// assertThat(date1).isInSameHourWindowAs(date2);
  /// ```
  ///
  /// These assertions fail as time difference is equal to or greater than one hour:
  /// ```java
  /// Date date1 = parseDatetime("2003-04-26T13:00:00");
  /// Date date2 = parseDatetime("2003-04-26T14:00:01");
  /// Date date3 = parseDatetime("2003-04-26T14:00:00");
  /// assertThat(date1).isInSameHourWindowAs(date2);
  /// assertThat(date1).isInSameHourWindowAs(date3);
  /// ```
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// @param other the given `Date` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Date` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same hour.
  public SELF isInSameHourWindowAs(Date other) {
    dates.assertIsInSameHourWindowAs(info, actual, other);
    return myself;
  }

  /// Verifies that actual `Date` and given `Instant` are chronologically in the same hour (i.e. their time
  /// difference < 1 hour).
  ///
  /// This assertion succeeds as time difference is exactly = 1h:
  /// ```java
  /// Date date = parseDatetime("2003-04-26T13:00:00Z");
  /// Instant instant = Instant.parse("2003-04-26T14:00:00Z");
  /// assertThat(date).isInSameHourWindowAs(instant);
  /// ```
  ///
  /// Two date/instant can have different hour fields and yet be in the same chronological hour, example:
  /// ```java
  /// Date date = parseDatetime("2003-04-26T13:00:00Z");
  /// Instant instant = Instant.parse("2003-04-26T12:59:59Z");
  /// // succeeds as time difference == 1s
  /// assertThat(date).isInSameHourWindowAs(instant);
  /// ```
  ///
  /// These assertions fail as time difference is equal to or greater than one hour:
  /// ```java
  /// Date date = parseDatetime("2003-04-26T13:00:00Z");
  /// Instant instant = Instant.parse("2003-04-26T14:00:01Z");
  /// Instant instant2 = Instant.parse("2003-04-26T14:00:00Z");
  /// assertThat(date).isInSameHourWindowAs(instant);
  /// assertThat(date).isInSameHourWindowAs(instant2);
  /// ```
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// @param other the given `Instant` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Instant` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual `Date` and given `Instant` are not in the same hour.
  /// @since 3.19.0
  public SELF isInSameHourWindowAs(Instant other) {
    dates.assertIsInSameHourWindowAs(info, actual, dateFrom(other));
    return myself;
  }

  /// Same assertion as [#isInSameHourWindowAs(java.util.Date)] but given date is represented as String either
  /// with one of the supported default date formats or a user custom date format (set with method
  /// [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws NullPointerException if dateAsString parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same day of month.
  public SELF isInSameHourWindowAs(String dateAsString) {
    return isInSameHourWindowAs(parse(dateAsString));
  }

  /// Verifies that actual and given `Date` have same hour, day, month and year fields values.
  ///
  /// Example:
  /// ```java
  /// Date date1 = parseDatetime("2003-01-01T12:00:00");
  /// Date date2 = parseDatetime("2003-01-01T12:30:00");
  ///
  /// // succeeds
  /// assertThat(date1).isInSameHourAs(date2);
  /// ```
  ///
  /// **This assertion does not make a true chronological comparison** since two dates can have different hour fields
  /// and yet be in the same chronological hour, e.g:
  ///
  /// ```java
  /// // dates in the same hour time window but with different hour fields
  /// Date date1 = parseDatetime("2003-01-01T12:00:00");
  /// Date date2 = parseDatetime("2003-01-01T11:59:00");
  /// ```
  ///
  /// If you want to assert that two dates are chronologically in the same hour time window use
  /// [isInSameHourWindowAs][#isInSameHourWindowAs(java.util.Date)] assertion (note that if
  /// `isInSameHourAs` succeeds then `isInSameHourWindowAs` will succeed too).
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// This assertion is logically equivalent to [#isEqualToIgnoringMinutes(Date)].
  ///
  /// @param other the given `Date` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Date` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same hour, day, month and year.
  /// @deprecated Use [#isCloseTo(Date, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isInSameHourAs(Date other) {
    dates.assertIsInSameHourAs(info, actual, other);
    return myself;
  }

  /// Same assertion as [#isInSameHourAs(Date)] but given date is represented as String either with one of the
  /// supported default date formats or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// This assertion is logically equivalent to [#isEqualToIgnoringMinutes(String)].
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws NullPointerException if dateAsString parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same hour.
  /// @deprecated Use [#isCloseTo(Date, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isInSameHourAs(String dateAsString) {
    return isInSameHourAs(parse(dateAsString));
  }

  /// Verifies that actual and given `Date` are chronologically in the same minute (i.e. their time difference < 1
  /// minute).
  ///
  /// Example:
  /// ```java
  /// Date date1 = parseDatetime("2003-01-01T12:01:00");
  /// Date date2 = parseDatetime("2003-01-01T12:01:30");
  ///
  /// // succeeds because date time difference < 1 min
  /// assertThat(date1).isInSameMinuteWindowAs(date2);
  /// ```
  ///
  /// Two dates can have different minute fields and yet be in the same chronological minute, example:
  /// ```java
  /// Date date1 = parseDatetime("2003-01-01T12:01:00");
  /// Date date3 = parseDatetime("2003-01-01T12:00:59");
  ///
  /// // succeeds as time difference == 1s even though minute fields differ
  /// assertThat(date1).isInSameMinuteWindowAs(date3);
  /// ```
  ///
  /// This assertion fails as time difference is ≥ 1 min:
  /// ```java
  /// Date date1 = parseDatetime("2003-01-01T12:01:00");
  /// Date date2 = parseDatetime("2003-01-01T12:02:00");
  /// assertThat(date1).isInSameMinuteWindowAs(date2);
  /// ```
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// @param other the given `Date` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Date` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same minute.
  public SELF isInSameMinuteWindowAs(Date other) {
    dates.assertIsInSameMinuteWindowAs(info, actual, other);
    return myself;
  }

  /// Verifies that actual `Date` and given `Instant` are chronologically in the same minute (i.e. their time difference
  /// < 1 minute).
  ///
  /// Example:
  /// ```java
  /// Date date = parseDatetime("2003-01-01T12:01:00Z");
  /// Instant instant = Instant.parse("2003-01-01T12:01:30Z");
  ///
  /// // succeeds because date time difference < 1 min
  /// assertThat(date).isInSameMinuteWindowAs(instant);
  /// ```
  ///
  /// Two date/instant can have different minute fields and yet be in the same chronological minute, example:
  /// ```java
  /// Date date = parseDatetime("2003-01-01T12:01:00Z");
  /// Instant instant = Instant.parse("2003-01-01T12:00:59Z");
  ///
  /// // succeeds as time difference == 1s even though minute fields differ
  /// assertThat(date).isInSameMinuteWindowAs(instant);
  /// ```
  ///
  /// This assertion fails as time difference is ≥ 1 min:
  /// ```java
  /// Date date = parseDatetime("2003-01-01T12:01:00Z");
  /// Instant instant = Instant.parse("2003-01-01T12:02:00Z");
  /// assertThat(date).isInSameMinuteWindowAs(instant);
  /// ```
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// @param other the given `Instant` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Instant` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual `Date` and given `Instant` are not in the same minute.
  /// @since 3.19.0
  public SELF isInSameMinuteWindowAs(Instant other) {
    dates.assertIsInSameMinuteWindowAs(info, actual, dateFrom(other));
    return myself;
  }

  /// Same assertion as [#isInSameMinuteWindowAs(Date)] but given date is represented as String either with one of
  /// the supported default date formats or a user custom date format (set with method
  /// [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws NullPointerException if dateAsString parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same minute.
  public SELF isInSameMinuteWindowAs(String dateAsString) {
    return isInSameMinuteWindowAs(parse(dateAsString));
  }

  /// Verifies that actual and given `Date` have same minute, same hour, day, month and year fields values.
  ///
  /// Example:
  /// ```java
  /// Date date1 = parseDatetime("2003-01-01T12:01:00");
  /// Date date2 = parseDatetime("2003-01-01T12:01:30");
  ///
  /// // succeeds because the all the fields up to minutes are the same
  /// assertThat(date1).isInSameMinuteAs(date2);
  /// ```
  ///
  /// **It does not make a true chronological comparison** since two dates can have different minute fields and yet be
  /// in the same chronological minute, e.g:
  /// ```java
  /// // dates in the same minute time window but with different minute fields
  /// Date date1 = parseDatetime("2003-01-01T12:01:00");
  /// Date date3 = parseDatetime("2003-01-01T12:00:59");
  ///
  /// // fails because minutes fields differ even though time difference is only 1s !
  /// assertThat(date1).isInSameMinuteAs(date3); // ERROR
  /// ```
  ///
  /// If you want to assert that two dates are in the same minute time window use
  /// [isInSameMinuteWindowAs][#isInSameMinuteWindowAs(java.util.Date)] assertion (note that if
  /// `isInSameMinuteAs` succeeds then `isInSameMinuteWindowAs` will succeed too).
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// This assertion is logically equivalent to [#isEqualToIgnoringSeconds(Date)].
  ///
  /// @param other the given `Date` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Date` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same minute.
  /// @deprecated Use [#isCloseTo(Date, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isInSameMinuteAs(Date other) {
    dates.assertIsInSameMinuteAs(info, actual, other);
    return myself;
  }

  /// Same assertion as [#isInSameMinuteAs(Date)] but given date is represented as String either with one of the
  /// supported default date formats or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Default date formats (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// This assertion is logically equivalent to [#isEqualToIgnoringSeconds(String)].
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @return this assertion object.
  /// @throws NullPointerException if dateAsString parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same minute.
  /// @deprecated Use [#isCloseTo(Date, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isInSameMinuteAs(String dateAsString) {
    return isInSameMinuteAs(parse(dateAsString));
  }

  /// Verifies that actual and given `Date` are chronologically strictly in the same second (i.e. their time
  /// difference < 1 second).
  ///
  /// Example:
  /// ```java
  /// Date date1 = parseDatetimeWithMs("2003-04-26T13:01:02.123");
  /// Date date2 = parseDatetimeWithMs("2003-04-26T13:01:02.456");
  ///
  /// // succeeds as time difference is < 1s
  /// assertThat(date1).isInSameSecondWindowAs(date2);
  /// ```
  ///
  /// Two dates can have different second fields and yet be in the same chronological second, example:
  /// ```java
  /// Date date1 = parseDatetimeWithMs("2003-04-26T13:01:02.999");
  /// Date date2 = parseDatetimeWithMs("2003-04-26T13:01:03.000");
  ///
  /// // succeeds as time difference is 1ms < 1s
  /// assertThat(date1).isInSameSecondWindowAs(date2);
  /// ```
  ///
  /// Those assertions fail as time difference is greater or equal to one second:
  /// ```java
  /// Date date1 = parseDatetimeWithMs("2003-04-26T13:01:01.000");
  /// Date date2 = parseDatetimeWithMs("2003-04-26T13:01:02.000");
  ///
  /// // fails as time difference = 1s
  /// assertThat(date1).isInSameSecondWindowAs(date2);
  ///
  /// Date date3 = parseDatetimeWithMs("2003-04-26T13:01:02.001");
  /// // fails as time difference > 1s
  /// assertThat(date1).isInSameSecondWindowAs(date3);
  /// ```
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// @param other the given `Date` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Date` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same second.
  public SELF isInSameSecondWindowAs(Date other) {
    dates.assertIsInSameSecondWindowAs(info, actual, other);
    return myself;
  }

  /// Verifies that actual `Date` and given `Instant` are chronologically strictly in the same second (i.e. their time
  /// difference < 1 second).
  ///
  /// Example:
  /// ```java
  /// Date date = parseDatetimeWithMs("2003-04-26T13:01:02.123Z");
  /// Instant instant = Instant.parse("2003-04-26T13:01:02.456Z");
  ///
  /// // succeeds as time difference is < 1s
  /// assertThat(date).isInSameSecondWindowAs(instant);
  /// ```
  ///
  /// Two dates can have different second fields and yet be in the same chronological second, example:
  /// ```java
  /// Date date = parseDatetimeWithMs("2003-04-26T13:01:02.999Z");
  /// Instant instant = Instant.parse("2003-04-26T13:01:03.000Z");
  ///
  /// // succeeds as time difference is 1ms < 1s
  /// assertThat(date).isInSameSecondWindowAs(instant);
  /// ```
  ///
  /// Those assertions fail as time difference is greater or equal to one second:
  /// ```java
  /// Date date = parseDatetimeWithMs("2003-04-26T13:01:01.000Z");
  /// Instant instant = Instant.parse("2003-04-26T13:01:02.000Z");
  ///
  /// // fails as time difference = 1s
  /// assertThat(date).isInSameSecondWindowAs(instant);
  ///
  /// Instant instant2 = Instant.parse("2003-04-26T13:01:02.001Z");
  /// // fails as time difference > 1s
  /// assertThat(date).isInSameSecondWindowAs(instant2);
  /// ```
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// @param other the given `Instant` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Instant` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual `Date` and given `Instant` are not in the same second.
  /// @since 3.19.0
  public SELF isInSameSecondWindowAs(Instant other) {
    dates.assertIsInSameSecondWindowAs(info, actual, dateFrom(other));
    return myself;
  }

  /// Same assertion as [#isInSameSecondWindowAs(Date)] but given date is represented as String either with one of
  /// the supported default date formats or a user custom date format (set with method
  /// [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String.
  /// @return this assertion object.
  /// @throws NullPointerException if dateAsString parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same second.
  public SELF isInSameSecondWindowAs(String dateAsString) {
    return isInSameSecondWindowAs(parse(dateAsString));
  }

  /// Verifies that actual and given `Date` have same second, minute, hour, day, month and year fields values.
  ///
  /// ```java
  /// Date date1 = parseDatetimeWithMs("2003-01-01T12:00:01.000");
  /// Date date2 = parseDatetimeWithMs("2003-01-01T12:00:01.250");
  ///
  /// // succeeds because the all the time fields up to seconds are the same
  /// assertThat(date1).isInSameSecondAs(date2);
  /// ```
  ///
  /// **It does not make a true chronological comparison** since two dates can have different second fields and yet
  /// be
  /// in the same chronological second, e.g:
  /// ```java
  /// Date date1 = parseDatetimeWithMs("2003-01-01T12:00:01.000");
  /// Date date3 = parseDatetimeWithMs("2003-01-01T12:00:00.999");
  ///
  /// // fails because seconds fields differ even though time difference is only 1ms !
  /// assertThat(date1).isInSameSecondAs(date3); // ERROR
  /// ```
  ///
  /// If you want to assert that two dates are in the same second time window use
  /// [isInSameSecondWindowAs][#isInSameSecondWindowAs(java.util.Date)] assertion.
  ///
  /// If you want to compare second fields only (without minute, hour, day, month and year), you could write :
  /// `assertThat(myDate).hasSecond(secondOf(otherDate))`
  /// using [org.assertj.core.util.DateUtil#secondOf(Date)] to get the second of a given Date.
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// This assertion is logically equivalent to [#isEqualToIgnoringMillis(Date)].
  ///
  /// @param other the given `Date` to compare actual `Date` to.
  /// @return this assertion object.
  /// @throws NullPointerException if `Date` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if actual and given `Date` are not in the same second.
  /// @deprecated Use [#isCloseTo(Date, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isInSameSecondAs(Date other) {
    dates.assertIsInSameSecondAs(info, actual, other);
    return myself;
  }

  /// Same assertion as [#isInSameSecondAs(Date)] but given date is represented as String either with one of the
  /// supported defaults date format or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format take precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// This assertion is logically equivalent to [#isEqualToIgnoringMillis(String)].
  ///
  /// @param dateAsString the given Date represented as String.
  /// @return this assertion object.
  /// @deprecated Use [#isCloseTo(Date, long)] instead, although not exactly the same semantics,
  ///             this is the right way to compare with a given precision.
  @Deprecated
  public SELF isInSameSecondAs(String dateAsString) {
    return isInSameSecondAs(parse(dateAsString));
  }

  /// Verifies that the actual `Date` is close to the other date by less than delta (expressed in milliseconds),
  /// if
  /// difference is equal to delta it's ok.
  ///
  /// One can use handy [java.util.concurrent.TimeUnit] to convert a duration in milliseconds, for example you can
  /// express a delta of 5 seconds with `TimeUnit.SECONDS.toMillis(5)`.
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// Example:
  /// ```java
  /// Date date1 = new Date();
  /// Date date2 = new Date(date1.getTime() + 100);
  ///
  /// // assertion succeeds
  /// assertThat(date1).isCloseTo(date2, 101)
  ///                  .isCloseTo(date2, 100);
  ///
  /// // assertion fails
  /// assertThat(date1).isCloseTo(date2, 80);
  /// ```
  ///
  /// @param other the date to compare actual to
  /// @param deltaInMilliseconds the delta used for date comparison, expressed in milliseconds
  /// @return this assertion object.
  /// @throws NullPointerException if `Date` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not close to the given date by less than delta.
  public SELF isCloseTo(Date other, long deltaInMilliseconds) {
    dates.assertIsCloseTo(info, actual, other, deltaInMilliseconds);
    return myself;
  }

  /// Verifies that the actual `Date` is close to the given `Instant` by less than delta (expressed in milliseconds),
  /// if the difference is equal to delta the assertion succeeds.
  ///
  /// One can use handy [java.util.concurrent.TimeUnit] to convert a duration in milliseconds, for example you can
  /// express a delta of 5 seconds with `TimeUnit.SECONDS.toMillis(5)`.
  ///
  /// Note that using a [custom comparator][#usingComparator(Comparator)] has no effect on this assertion.
  ///
  /// Example:
  /// ```java
  /// Date date = new Date();
  ///
  /// // assertions succeed
  /// assertThat(date).isCloseTo(date.toInstant().plusMillis(80), 80)
  ///                 .isCloseTo(date.toInstant().plusMillis(80), 100);
  ///
  /// // assertions fails
  /// assertThat(date).isCloseTo(date.toInstant().minusMillis(101), 100);
  /// ```
  ///
  /// @param other the Instant to compare actual to
  /// @param deltaInMilliseconds the delta used for date comparison, expressed in milliseconds
  /// @return this assertion object.
  /// @throws NullPointerException if `Instant` parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not close to the given Instant by less than delta.
  /// @since 3.19.0
  public SELF isCloseTo(Instant other, long deltaInMilliseconds) {
    dates.assertIsCloseTo(info, actual, dateFrom(other), deltaInMilliseconds);
    return myself;
  }

  /// Same assertion as [#isCloseTo(Date, long)] but given date is represented as String either with one of the
  /// supported defaults date format or a user custom date format (set with method [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format take precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Default date formats (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given Date represented as String in default or custom date format.
  /// @param deltaInMilliseconds the delta used for date comparison, expressed in milliseconds
  /// @return this assertion object.
  /// @throws NullPointerException if dateAsString parameter is `null`.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` is not close to the given date by less than delta.
  public SELF isCloseTo(String dateAsString, long deltaInMilliseconds) {
    return isCloseTo(parse(dateAsString), deltaInMilliseconds);
  }

  /// Verifies that the actual `Date` has the same time as the given timestamp.
  ///
  /// Both time or timestamp express a number of milliseconds since January 1, 1970, 00:00:00 GMT.
  ///
  /// Example:
  /// ```java
  /// assertThat(new Date(42)).hasTime(42);
  /// ```
  ///
  /// @param timestamp the timestamp to compare actual time to.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` time is not equal to the given timestamp.
  /// @see Date#getTime()
  public SELF hasTime(long timestamp) {
    dates.assertHasTime(info, actual, timestamp);
    return myself;
  }

  /// Verifies that the actual `Date` has the same time as the given date, useful to compare [Date] and
  /// [java.sql.Timestamp].
  ///
  /// Example:
  /// ```java
  /// Date date = new Date();
  /// Timestamp timestamp = new Timestamp(date.getTime());
  ///
  /// // Fail as date is not an instance of Timestamp
  /// assertThat(date).isEqualTo(timestamp);
  ///
  /// // Succeed as we compare date and timestamp time.
  /// assertThat(date).hasSameTimeAs(timestamp);
  /// ```
  ///
  /// @param date the date to compare actual time to.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws AssertionError if the actual `Date` time is not equal to the given date time.
  /// @throws NullPointerException if `Date` parameter is `null`.
  /// @see Date#getTime()
  public SELF hasSameTimeAs(Date date) {
    dates.hasSameTimeAs(info, actual, date);
    return myself;
  }

  /// Verifies that the actual `Date` represents the same time as the given date in `String` format.
  ///
  /// It is the same assertion as [#hasSameTimeAs(Date)] but given date is represented as String either with one of
  /// the supported default date formats or a user custom date format (set with method
  /// [#withDateFormat(DateFormat)]).
  ///
  /// User custom date format take precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Example:
  /// ```java
  /// Date date = parseDatetime("2003-04-26T12:00:00");
  ///
  /// // assertion will pass
  /// assertThat(date).hasSameTimeAs("2003-04-26T12:00:00");
  ///
  /// // assertion will fail
  /// assertThat(date).hasSameTimeAs("2003-04-26T12:00:01");
  /// assertThat(date).hasSameTimeAs("2003-04-27T12:00:00")
  /// ```
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  ///
  /// @param dateAsString the given `Date` represented as `String` in default or custom date format.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Date` is `null`.
  /// @throws NullPointerException if given date as String is `null`.
  /// @throws AssertionError if the actual `Date` time is not equal to the time from date represented as
  ///           String.
  /// @throws AssertionError if the given date as String could not be converted to a Date.
  public SELF hasSameTimeAs(String dateAsString) {
    dates.hasSameTimeAs(info, actual, parse(dateAsString));
    return myself;
  }

  /// Instead of using default date formats for the date String based Date assertions like [#isEqualTo(String)],
  /// AssertJ is going to use any date formats registered with one of these methods :
  ///
  /// - [#withDateFormat(String)]
  /// - this method
  /// - [#registerCustomDateFormat(java.text.DateFormat)]
  /// - [#registerCustomDateFormat(String)]
  ///
  /// Beware that :
  ///
  /// - this will be the case for **all future Date assertions in the test suite**
  /// - once a custom date format is registered, the default date formats are not used anymore
  ///
  /// To revert to default format, call [#useDefaultDateFormatsOnly()] or [#withDefaultDateFormatsOnly()].
  ///
  /// @param userCustomDateFormat the new Date format used for String based Date assertions.
  /// @return this assertion object.
  @CheckReturnValue
  public SELF withDateFormat(DateFormat userCustomDateFormat) {
    registerCustomDateFormat(userCustomDateFormat);
    return myself;
  }

  /// Instead of using default date formats for the date String based Date assertions like [#isEqualTo(String)],
  /// AssertJ is going to use any date formats registered with one of these methods :
  ///
  /// - this method
  /// - [#withDateFormat(java.text.DateFormat)]
  /// - [#registerCustomDateFormat(java.text.DateFormat)]
  /// - [#registerCustomDateFormat(String)]
  ///
  /// Beware that :
  ///
  /// - this will be the case for **all future Date assertions in the test suite**
  /// - once a custom date format is registered, the default date formats are not used anymore
  ///
  /// To revert to default format, call [#useDefaultDateFormatsOnly()] or [#withDefaultDateFormatsOnly()].
  ///
  /// @param userCustomDateFormatPattern the new Date format string pattern used for String based Date assertions.
  /// @return this assertion object.
  @CheckReturnValue
  public SELF withDateFormat(String userCustomDateFormatPattern) {
    requireNonNull(userCustomDateFormatPattern, DATE_FORMAT_PATTERN_SHOULD_NOT_BE_NULL);
    return withDateFormat(new SimpleDateFormat(userCustomDateFormatPattern));
  }

  /// Instead of using default strict date/time parsing, it is possible to use lenient parsing mode for default date
  /// formats parser to interpret inputs that do not precisely match supported date formats (lenient parsing).
  ///
  /// With strict parsing, inputs must match exactly date/time formats.
  ///
  /// Example:
  /// ```java
  /// Date date = Dates.parse("2001-02-03");
  /// final Date dateTime = parseDatetime("2001-02-03T04:05:06");
  /// final Date dateTimeWithMs = parseDatetimeWithMs("2001-02-03T04:05:06.700");
  ///
  /// AbstractDateAssert.setLenientDateParsing(true);
  ///
  /// // assertions will pass
  /// assertThat(date).isEqualTo("2001-02-03");
  /// assertThat(date).isEqualTo("2001-02-02T24:00:00");
  /// assertThat(date).isEqualTo("2001-02-04T-24:00:00.000");
  /// assertThat(dateTime).isEqualTo("2001-02-03T04:05:05.1000");
  /// assertThat(dateTime).isEqualTo("2001-02-03T04:04:66");
  /// assertThat(dateTimeWithMs).isEqualTo("2001-02-03T04:05:07.-300");
  ///
  /// // assertions will fail
  /// assertThat(date).hasSameTimeAs("2001-02-04"); // different date
  /// assertThat(dateTime).hasSameTimeAs("2001-02-03 04:05:06"); // leniency does not help here
  /// ```
  ///
  /// To revert to default strict date parsing, call `setLenientDateParsing(false)`.
  ///
  /// @param lenientDateParsing whether lenient parsing mode should be enabled or not
  /// @deprecated won't support lenient date parsing in 4.x (it was not a good idea in the first place, who wants to
  ///             parse date like 2001-01-34 ?)
  @Deprecated
  public static void setLenientDateParsing(boolean lenientDateParsing) {
    lenientParsing = lenientDateParsing;
  }

  /// Add the given date format to the ones used to parse date String in String based Date assertions like
  /// [#isEqualTo(String)].
  ///
  /// User date formats are used before default ones in the order they have been registered (first registered, first
  /// used).
  ///
  /// AssertJ is gonna use any date formats registered with one of these methods :
  ///
  /// - [#withDateFormat(String)]
  /// - [#withDateFormat(java.text.DateFormat)]
  /// - this method
  /// - [#registerCustomDateFormat(String)]
  ///
  /// Beware that AssertJ will use the newly registered format for **all remaining Date assertions in the test suite**
  ///
  /// To revert to default formats only, call [#useDefaultDateFormatsOnly()] or
  /// [#withDefaultDateFormatsOnly()].
  ///
  /// Code examples:
  /// ```java
  /// Date date = ... // set to 2003 April the 26th
  /// assertThat(date).isEqualTo("2003-04-26");
  ///
  /// try {
  ///   // date with a custom format : failure since the default formats don't match.
  ///   assertThat(date).isEqualTo("2003/04/26");
  /// } catch (AssertionError e) {
  ///   assertThat(e).hasMessage("Failed to parse 2003/04/26 with any of these date formats: " +
  ///                            "[yyyy-MM-dd'T'HH:mm:ss.SSS, yyyy-MM-dd'T'HH:mm:ss, yyyy-MM-dd]");
  /// }
  ///
  /// // registering a custom date format to make the assertion pass
  /// registerCustomDateFormat(new SimpleDateFormat("yyyy/MM/dd")); // registerCustomDateFormat("yyyy/MM/dd") would work to.
  /// assertThat(date).isEqualTo("2003/04/26");
  ///
  /// // the default formats are still available and should work
  /// assertThat(date).isEqualTo("2003-04-26");
  /// ```
  ///
  /// @param userCustomDateFormat the new Date format used for String based Date assertions.
  public static void registerCustomDateFormat(DateFormat userCustomDateFormat) {
    ConfigurationProvider.loadRegisteredConfiguration();
    requireNonNull(userCustomDateFormat, DATE_FORMAT_SHOULD_NOT_BE_NULL);
    userDateFormats.get().add(userCustomDateFormat);
  }

  /// Add the given date format to the ones used to parse date String in String based Date assertions like
  /// [#isEqualTo(String)].
  ///
  /// User date formats are used before default ones in the order they have been registered (first registered, first
  /// used).
  ///
  /// AssertJ is gonna use any date formats registered with one of these methods :
  ///
  /// - [#withDateFormat(String)]
  /// - [#withDateFormat(java.text.DateFormat)]
  /// - [#registerCustomDateFormat(java.text.DateFormat)]
  /// - this method
  ///
  /// Beware that AssertJ will use the newly registered format for **all remaining Date assertions in the test suite**
  ///
  /// To revert to default formats only, call [#useDefaultDateFormatsOnly()] or
  /// [#withDefaultDateFormatsOnly()].
  ///
  /// Code examples:
  /// ```java
  /// Date date = ... // set to 2003 April the 26th
  /// assertThat(date).isEqualTo("2003-04-26");
  ///
  /// try {
  ///   // date with a custom format : failure since the default formats don't match.
  ///   assertThat(date).isEqualTo("2003/04/26");
  /// } catch (AssertionError e) {
  ///   assertThat(e).hasMessage("Failed to parse 2003/04/26 with any of these date formats: " +
  ///                            "[yyyy-MM-dd'T'HH:mm:ss.SSS, yyyy-MM-dd'T'HH:mm:ss, yyyy-MM-dd]");
  /// }
  ///
  /// // registering a custom date format to make the assertion pass
  /// registerCustomDateFormat("yyyy/MM/dd");
  /// assertThat(date).isEqualTo("2003/04/26");
  ///
  /// // the default formats are still available and should work
  /// assertThat(date).isEqualTo("2003-04-26");
  /// ```
  ///
  /// @param userCustomDateFormatPattern the new Date format pattern used for String based Date assertions.
  public static void registerCustomDateFormat(String userCustomDateFormatPattern) {
    requireNonNull(userCustomDateFormatPattern, DATE_FORMAT_PATTERN_SHOULD_NOT_BE_NULL);
    registerCustomDateFormat(new SimpleDateFormat(userCustomDateFormatPattern));
  }

  /// Remove all registered custom date formats => use only the defaults date formats to parse string as date.
  ///
  /// User custom date format take precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// If you are getting an `IllegalArgumentException` with _"Unknown pattern character 'X'"_ message (some Android
  /// versions don't support it), you can explicitly specify the date format to use so that the default ones are
  /// bypassed.
  public static void useDefaultDateFormatsOnly() {
    userDateFormats.get().clear();
  }

  /// Remove all registered custom date formats => use only the default date formats to parse string as date.
  ///
  /// User custom date format takes precedence over the default ones.
  ///
  /// Unless specified otherwise, beware that the default formats are expressed in the current local timezone.
  ///
  /// Defaults date format (expressed in the local time zone unless specified otherwise) are:
  ///
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSSX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss.SSS`
  /// - `yyyy-MM-dd HH:mm:ss.SSS`
  /// - `yyyy-MM-dd'T'HH:mm:ssX` (in ISO Time zone)
  /// - `yyyy-MM-dd'T'HH:mm:ss`
  /// - `yyyy-MM-dd`
  ///
  /// Example of valid string date representations:
  ///
  /// - `2003-04-26T03:01:02.758+00:00`
  /// - `2003-04-26T03:01:02.999`
  /// - `2003-04-26 03:01:02.999`
  /// - `2003-04-26T03:01:02+00:00`
  /// - `2003-04-26T13:01:02`
  /// - `2003-04-26`
  ///
  /// @return this assertion
  @CheckReturnValue
  public SELF withDefaultDateFormatsOnly() {
    useDefaultDateFormatsOnly();
    return myself;
  }

  /// Thread safe utility method to parse a Date with [#userDateFormats] first, then [#defaultDateFormats()].
  ///
  /// Returns `null` if dateAsString parameter is `null`.
  ///
  /// @param dateAsString the string to parse as a Date with [#userDateFormats]
  /// @return the corresponding Date, null if dateAsString parameter is null.
  /// @throws AssertionError if the string can't be parsed as a Date
  @VisibleForTesting
  Date parse(String dateAsString) {
    if (dateAsString == null) return null;
    // parse with date format specified by user if any, otherwise use default formats
    // no synchronization needed as userCustomDateFormat is thread local
    Date date = parseDateWith(dateAsString, userDateFormats.get());
    if (date != null) return date;
    // no matching user date format, let's try default format
    date = parseDateWithDefaultDateFormats(dateAsString);
    if (date != null) return date;
    // no matching date format, throw an error
    throw new AssertionError(String.format("Failed to parse %s with any of these date formats:%n   %s", dateAsString,
                                           info.representation().toStringOf(dateFormatsInOrderOfUsage())));
  }

  private Date parseDateWithDefaultDateFormats(final String dateAsString) {
    return parseDateWith(dateAsString, defaultDateFormats());
  }

  private List<DateFormat> dateFormatsInOrderOfUsage() {
    List<DateFormat> allDateFormatsInOrderOfUsage = newArrayList(userDateFormats.get());
    allDateFormatsInOrderOfUsage.addAll(defaultDateFormats());
    return allDateFormatsInOrderOfUsage;
  }

  private Date parseDateWith(final String dateAsString, final Collection<DateFormat> dateFormats) {
    for (DateFormat defaultDateFormat : dateFormats) {
      try {
        return defaultDateFormat.parse(dateAsString);
      } catch (@SuppressWarnings("unused") ParseException e) {
        // ignore and try next date format
      }
    }
    return null;
  }

  private static <T> Date[] toDateArray(T[] values, Function<T, Date> converter) {
    Date[] dates = new Date[values.length];
    for (int i = 0; i < values.length; i++) {
      dates[i] = converter.apply(values[i]);
    }
    return dates;
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super Date> customComparator) {
    return usingComparator(customComparator, null);
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super Date> customComparator, String customComparatorDescription) {
    this.dates = new Dates(new ComparatorBasedComparisonStrategy(customComparator, customComparatorDescription));
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    this.dates = Dates.instance();
    return super.usingDefaultComparator();
  }

  private Date dateFrom(Instant instant) {
    return actual instanceof Timestamp ? Timestamp.from(instant) : Date.from(instant);
  }

}
