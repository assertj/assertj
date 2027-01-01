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
import static org.assertj.core.internal.ComparableAssertions.assertIsAfter;
import static org.assertj.core.internal.ComparableAssertions.assertIsAfterOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertIsBefore;
import static org.assertj.core.internal.ComparableAssertions.assertIsBeforeOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertIsBetween;
import static org.assertj.core.internal.ComparableAssertions.assertIsStrictlyBetween;
import static org.assertj.core.util.Preconditions.checkArgument;

import java.time.Instant;
import java.util.Arrays;

import org.assertj.core.error.AssertionErrorCreator;

/// Assertions for [Instant] type from new Date & Time API introduced in Java 8.
///
/// @param <SELF> the "self" type of this assertion class.
/// @since 3.7.0
public class AbstractInstantAssert<SELF extends AbstractInstantAssert<SELF>>
    extends AbstractTemporalAssert<SELF, Instant> {

  /// Creates a new [org.assertj.core.api.AbstractInstantAssert].
  ///
  /// @param selfType the "self type"
  /// @param actual the actual value to verify
  protected AbstractInstantAssert(Instant actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the actual `Instant` is **strictly** before the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("2007-12-03T10:15:30.00Z")).isBefore(parse("2007-12-03T10:15:31.00Z"));
  /// ```
  ///
  /// @param other the given [Instant].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Instant` is `null`.
  /// @throws IllegalArgumentException if other `Instant` is `null`.
  /// @throws AssertionError if the actual `Instant` is not strictly before the given one.
  /// @since 3.7.0
  public SELF isBefore(Instant other) {
    return executeAssertion(() -> {
      isNotNull();
      assertInstantParameterIsNotNull(other);
      if (hasCustomComparator()) {
        assertIsBefore(info, comparisonStrategy, actual, other);
        return;
      }
      if (!actual.isBefore(other)) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeBefore(actual, other));
      }
    });
  }

  /// Same assertion as [#isBefore(Instant)] but the [Instant] is built from given String, which must follow
  /// [ISO Instant format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_INSTANT)
  /// to allow calling [Instant#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid writing the code to perform the conversion
  /// assertThat(parse("2007-12-03T10:15:30.00Z").isBefore("2007-12-03T10:15:31.00Z");
  /// ```
  ///
  /// @param instantAsString String representing a [Instant].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Instant` is `null`.
  /// @throws IllegalArgumentException if given String is null.
  /// @throws java.time.format.DateTimeParseException if given String can't be converted to a [Instant].
  /// @throws AssertionError if the actual `Instant` is not strictly before the [Instant] built
  ///           from given String.
  /// @since 3.7.0
  public SELF isBefore(String instantAsString) {
    assertInstantAsStringParameterIsNotNull(instantAsString);
    return isBefore(parse(instantAsString));
  }

  /// Verifies that the actual `Instant` is before or equals to the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("2007-12-03T10:15:30.00Z")).isBeforeOrEqualTo(parse("2007-12-03T10:15:30.00Z"))
  ///                                             .isBeforeOrEqualTo(parse("2007-12-03T10:15:31.00Z"));
  /// ```
  ///
  /// @param other the given [Instant].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Instant` is `null`.
  /// @throws IllegalArgumentException if other `Instant` is `null`.
  /// @throws AssertionError if the actual `Instant` is not before or equals to the given one.
  /// @since 3.7.0
  public SELF isBeforeOrEqualTo(Instant other) {
    return executeAssertion(() -> {
      isNotNull();
      assertInstantParameterIsNotNull(other);
      if (hasCustomComparator()) {
        assertIsBeforeOrEqualTo(info, comparisonStrategy, actual, other);
        return;
      }
      if (actual.isAfter(other)) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeBeforeOrEqualTo(actual, other));
      }
    });
  }

  /// Same assertion as [#isBeforeOrEqualTo(Instant)] but the [Instant] is built from given String, which must follow
  /// [ISO Instant format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_INSTANT)
  /// to allow calling [Instant#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid conversion
  /// assertThat(parse("2007-12-03T10:15:30.00Z")).isBeforeOrEqualTo("2007-12-03T10:15:30.00Z")
  ///                                             .isBeforeOrEqualTo("2007-12-03T10:15:31.00Z");
  /// ```
  ///
  /// @param instantAsString String representing a [Instant].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Instant` is `null`.
  /// @throws IllegalArgumentException if given String is null.
  /// @throws java.time.format.DateTimeParseException if given String can't be converted to a [Instant].
  /// @throws AssertionError if the actual `Instant` is not before or equals to the [Instant] built from
  ///           given String.
  /// @since 3.7.0
  public SELF isBeforeOrEqualTo(String instantAsString) {
    assertInstantAsStringParameterIsNotNull(instantAsString);
    return isBeforeOrEqualTo(parse(instantAsString));
  }

  /// Verifies that the actual `Instant` is after or equals to the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("2007-12-03T10:15:30.00Z")).isAfterOrEqualTo(parse("2007-12-03T10:15:30.00Z"))
  ///                                             .isAfterOrEqualTo(parse("2007-12-03T10:15:27.00Z"));
  /// ```
  ///
  /// @param other the given [Instant].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Instant` is `null`.
  /// @throws IllegalArgumentException if other `Instant` is `null`.
  /// @throws AssertionError if the actual `Instant` is not after or equals to the given one.
  /// @since 3.7.0
  public SELF isAfterOrEqualTo(Instant other) {
    return executeAssertion(() -> {
      isNotNull();
      assertInstantParameterIsNotNull(other);
      if (hasCustomComparator()) {
        assertIsAfterOrEqualTo(info, comparisonStrategy, actual, other);
        return;
      }
      if (actual.isBefore(other)) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeAfterOrEqualTo(actual, other));
      }
    });
  }

  /// Same assertion as [#isAfterOrEqualTo(Instant)] but the [Instant] is built from given String, which must follow
  /// [ISO Instant format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_INSTANT)
  /// to allow calling [Instant#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid conversion
  /// assertThat(parse("2007-12-03T10:15:30.00Z")).isAfterOrEqualTo("2007-12-03T10:15:30.00Z")
  ///                                             .isAfterOrEqualTo("2007-12-03T10:15:27.00Z");
  /// ```
  ///
  /// @param instantAsString String representing a [Instant].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Instant` is `null`.
  /// @throws IllegalArgumentException if given String is null.
  /// @throws java.time.format.DateTimeParseException if given String can't be converted to a [Instant].
  /// @throws AssertionError if the actual `Instant` is not after or equals to the [Instant] built from
  ///           given String.
  /// @since 3.7.0
  public SELF isAfterOrEqualTo(String instantAsString) {
    assertInstantAsStringParameterIsNotNull(instantAsString);
    return isAfterOrEqualTo(parse(instantAsString));
  }

  /// Verifies that the actual `Instant` is **strictly** after the given one.
  ///
  /// Example :
  /// ```java
  /// assertThat(parse("2007-12-03T10:15:30.00Z").isAfter(parse("2007-12-03T10:15:27.00Z"));
  /// ```
  ///
  /// @param other the given [Instant].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Instant` is `null`.
  /// @throws IllegalArgumentException if other `Instant` is `null`.
  /// @throws AssertionError if the actual `Instant` is not strictly after the given one.
  /// @since 3.7.0
  public SELF isAfter(Instant other) {
    return executeAssertion(() -> {
      isNotNull();
      assertInstantParameterIsNotNull(other);
      if (hasCustomComparator()) {
        assertIsAfter(info, comparisonStrategy, actual, other);
        return;
      }
      if (!actual.isAfter(other)) {
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeAfter(actual, other));
      }
    });
  }

  /// Same assertion as [#isAfter(Instant)] but the [Instant] is built from given a String that must follow
  /// [ISO Instant format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_INSTANT)
  /// to allow calling [Instant#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String in comparison to avoid conversion
  /// assertThat(parse("2007-12-03T10:15:30.00Z")).isAfter("2007-12-03T10:15:27.00Z");
  /// ```
  ///
  /// @param instantAsString String representing a [Instant].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Instant` is `null`.
  /// @throws IllegalArgumentException if given String is null.
  /// @throws java.time.format.DateTimeParseException if given String can't be converted to a [Instant].
  /// @throws AssertionError if the actual `Instant` is not strictly after the [Instant] built
  ///           from given String.
  /// @since 3.7.0
  public SELF isAfter(String instantAsString) {
    assertInstantAsStringParameterIsNotNull(instantAsString);
    return isAfter(parse(instantAsString));
  }

  /// Same assertion as [#isEqualTo(Object)] (where Object is expected to be [Instant]) but here you pass [Instant]
  /// String representation that must follow
  /// [ISO Instant format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_INSTANT)
  /// to allow calling [Instant#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use directly String in comparison to avoid writing the code to perform the conversion
  /// assertThat(parse("2007-12-03T10:15:30.00Z")).isEqualTo("2007-12-03T10:15:30.00Z");
  /// ```
  ///
  /// @param instantAsString String representing a [Instant].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Instant` is `null`.
  /// @throws IllegalArgumentException if given String is null.
  /// @throws java.time.format.DateTimeParseException if given String can't be converted to a [Instant].
  /// @throws AssertionError if the actual `Instant` is not equal to the [Instant] built from
  ///           given String.
  /// @since 3.7.0
  public SELF isEqualTo(String instantAsString) {
    assertInstantAsStringParameterIsNotNull(instantAsString);
    return isEqualTo(parse(instantAsString));
  }

  /// Same assertion as [#isNotEqualTo(Object)] (where Object is expected to be [Instant]) but here you pass [Instant]
  /// String representation that must follow
  /// [ISO Instant format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_INSTANT)
  /// to allow calling [Instant#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use directly String in comparison to avoid writing the code to perform the conversion
  /// assertThat(parse("2007-12-03T10:15:30.00Z")).isNotEqualTo("2007-12-03T10:15:00.00Z");
  /// ```
  ///
  /// @param instantAsString String representing a [Instant].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Instant` is `null`.
  /// @throws IllegalArgumentException if given String is null.
  /// @throws java.time.format.DateTimeParseException if given String can't be converted to a [Instant].
  /// @throws AssertionError if the actual `Instant` is equal to the [Instant] built from given
  ///           String.
  /// @since 3.7.0
  public SELF isNotEqualTo(String instantAsString) {
    assertInstantAsStringParameterIsNotNull(instantAsString);
    return isNotEqualTo(parse(instantAsString));
  }

  /// Same assertion as [#isIn(Object...)] (where Objects are expected to be [Instant]) but here you pass [Instant]
  /// String representations that must follow
  /// [ISO Instant format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_INSTANT)
  /// to allow calling [Instant#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String based representation of Instant
  /// assertThat(parse("2007-12-03T10:15:30.00Z")).isIn("2007-12-03T10:15:30.00Z", "2007-12-03T10:15:35.00Z");
  /// ```
  ///
  /// @param instantsAsString String array representing [Instant]s.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Instant` is `null`.
  /// @throws IllegalArgumentException if given Strings are null or empty.
  /// @throws java.time.format.DateTimeParseException if one of the given String can't be converted to a [Instant].
  /// @throws AssertionError if the actual `Instant` is not in the [Instant]s built from given
  ///           Strings.
  /// @since 3.7.0
  public SELF isIn(String... instantsAsString) {
    checkIsNotNullAndNotEmpty(instantsAsString);
    return isIn(convertToInstantArray(instantsAsString));
  }

  /// Same assertion as [#isNotIn(Object...)] (where Objects are expected to be [Instant]) but here you pass [Instant]
  /// String representations that must follow
  /// [ISO Instant format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_INSTANT)
  /// to allow calling [Instant#parse(CharSequence)] method.
  ///
  /// Example :
  /// ```java
  /// // use String based representation of Instant
  /// assertThat(parse("2007-12-03T10:15:30.00Z")).isNotIn("2007-12-03T10:15:35.00Z", "2007-12-03T10:15:25.00Z");
  /// ```
  ///
  /// @param instantsAsString Array of String representing a [Instant].
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Instant` is `null`.
  /// @throws IllegalArgumentException if given Strings are null or empty.
  /// @throws java.time.format.DateTimeParseException if one of the given String can't be converted to a [Instant].
  /// @throws AssertionError if the actual `Instant` is in the [Instant]s built from given
  ///           Strings.
  /// @since 3.7.0
  public SELF isNotIn(String... instantsAsString) {
    checkIsNotNullAndNotEmpty(instantsAsString);
    return isNotIn(convertToInstantArray(instantsAsString));
  }

  /// Verifies that the actual `Instant` is strictly in the past.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(Instant.now().minusSeconds(60)).isInThePast();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Instant` is `null`.
  /// @throws AssertionError if the actual `Instant` is not in the past.
  /// @since 3.25.0
  public SELF isInThePast() {
    return executeAssertion(() -> {
      isNotNull();
      if (!actual.isBefore(Instant.now()))
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeInThePast(actual));
    });
  }

  /// Verifies that the actual `Instant` is strictly in the future.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(Instant.now().plusSeconds(60)).isInTheFuture();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Instant` is `null`.
  /// @throws AssertionError if the actual `Instant` is not in the future.
  /// @since 3.25.0
  public SELF isInTheFuture() {
    return executeAssertion(() -> {
      isNotNull();
      if (!actual.isAfter(Instant.now()))
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeInTheFuture(actual));
    });
  }

  /// Verifies that the actual [Instant] is in the \[start, end] period (start and end included).
  ///
  /// Example:
  /// ```java
  /// Instant instant = Instant.now();
  ///
  /// // assertions succeed:
  /// assertThat(instant).isBetween(instant.minusSeconds(1), instant.plusSeconds(1))
  ///                    .isBetween(instant, instant.plusSeconds(1))
  ///                    .isBetween(instant.minusSeconds(1), instant)
  ///                    .isBetween(instant, instant);
  ///
  /// // assertions fail:
  /// assertThat(instant).isBetween(instant.minusSeconds(10), instant.minusSeconds(1));
  /// assertThat(instant).isBetween(instant.plusSeconds(1), instant.plusSeconds(10));
  /// ```
  ///
  /// @param startInclusive the start value (inclusive), expected not to be null.
  /// @param endInclusive the end value (inclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws AssertionError if the actual value is not in \[start, end] range.
  /// @since 3.7.1
  public SELF isBetween(Instant startInclusive, Instant endInclusive) {
    return executeAssertion(() -> assertIsBetween(info, comparisonStrategy, actual, startInclusive, endInclusive));
  }

  /// Same assertion as [#isBetween(Instant, Instant)] but here you pass [Instant] String representations that must
  /// follow
  /// [ISO Instant format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_INSTANT)
  /// to allow calling [Instant#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// Instant firstOfJanuary2000 = Instant.parse("2000-01-01T00:00:00.00Z");
  ///
  /// // assertions succeed:
  /// assertThat(firstOfJanuary2000).isBetween("1999-01-01T00:00:00.00Z", "2001-01-01T00:00:00.00Z")
  ///                               .isBetween("2000-01-01T00:00:00.00Z", "2001-01-01T00:00:00.00Z")
  ///                               .isBetween("1999-01-01T00:00:00.00Z", "2000-01-01T00:00:00.00Z")
  ///                               .isBetween("2000-01-01T00:00:00.00Z", "2000-01-01T00:00:00.00Z");
  ///
  /// // assertion fails:
  /// assertThat(firstOfJanuary2000).isBetween("1999-01-01T00:00:00.00Z", "1999-12-31T23:59:59.59Z");
  /// ```
  ///
  /// @param startInclusive the start value (inclusive), expected not to be null.
  /// @param endInclusive the end value (inclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given String can't be converted to a [Instant].
  /// @throws AssertionError if the actual value is not in \[start, end] range.
  /// @since 3.7.1
  public SELF isBetween(String startInclusive, String endInclusive) {
    return isBetween(parse(startInclusive), parse(endInclusive));
  }

  /// Verifies that the actual [Instant] is in the `]start, end[` period (start and end excluded).
  ///
  /// Example:
  /// ```java
  /// Instant instant = Instant.now();
  ///
  /// // assertion succeeds:
  /// assertThat(instant).isStrictlyBetween(instant.minusSeconds(1), instant.plusSeconds(1));
  ///
  /// // assertions fail:
  /// assertThat(instant).isStrictlyBetween(instant.minusSeconds(10), instant.minusSeconds(1));
  /// assertThat(instant).isStrictlyBetween(instant.plusSeconds(1), instant.plusSeconds(10));
  /// assertThat(instant).isStrictlyBetween(instant, instant.plusSeconds(1));
  /// assertThat(instant).isStrictlyBetween(instant.minusSeconds(1), instant);
  /// ```
  ///
  /// @param startExclusive the start value (exclusive), expected not to be null.
  /// @param endExclusive the end value (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws AssertionError if the actual value is not in `]start, end[` range.
  /// @since 3.7.1
  public SELF isStrictlyBetween(Instant startExclusive, Instant endExclusive) {
    return executeAssertion(() -> assertIsStrictlyBetween(info, comparisonStrategy, actual, startExclusive, endExclusive));
  }

  /// Same assertion as [#isStrictlyBetween(Instant, Instant)] but here you pass [Instant] String representations that
  /// must follow
  /// [ISO Instant format](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html#ISO_INSTANT)
  /// to allow calling [Instant#parse(CharSequence)] method.
  ///
  /// Example:
  /// ```java
  /// Instant firstOfJanuary2000 = Instant.parse("2000-01-01T00:00:00.00Z");
  ///
  /// // assertion succeeds:
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("1999-01-01T00:00:00.00Z", "2001-01-01T00:00:00.00Z");
  ///
  /// // assertions fail:
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("1999-01-01T00:00:00.00Z", "1999-12-31T23:59:59.59Z");
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("2000-01-01T00:00:00.00Z", "2001-01-01T00:00:00.00Z");
  /// assertThat(firstOfJanuary2000).isStrictlyBetween("1999-01-01T00:00:00.00Z", "2000-01-01T00:00:00.00Z");
  /// ```
  ///
  /// @param startExclusive the start value (exclusive), expected not to be null.
  /// @param endExclusive the end value (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws java.time.format.DateTimeParseException if any of the given String can't be converted to a [Instant].
  /// @throws AssertionError if the actual value is not in `]start, end[` range.
  /// @since 3.7.1
  public SELF isStrictlyBetween(String startExclusive, String endExclusive) {
    return isStrictlyBetween(parse(startExclusive), parse(endExclusive));
  }

  @Override
  protected Instant parse(String instantAsString) {
    return Instant.parse(instantAsString);
  }

  private static Object[] convertToInstantArray(String[] instantsAsString) {
    return Arrays.stream(instantsAsString).map(Instant::parse).toArray();
  }

  private void checkIsNotNullAndNotEmpty(Object[] values) {
    checkArgument(values != null, "The given Instant array should not be null");
    checkArgument(values.length > 0, "The given Instant array should not be empty");
  }

  /// Check that the [Instant] string representation to compare actual [Instant] to is not null,
  /// otherwise throws a [IllegalArgumentException] with an explicit message
  ///
  /// @param instantAsString String representing the [Instant] to compare actual with
  /// @throws IllegalArgumentException with an explicit message if the given [String] is null
  private static void assertInstantAsStringParameterIsNotNull(String instantAsString) {
    checkArgument(instantAsString != null,
                  "The String representing the Instant to compare actual with should not be null");
  }

  private static void assertInstantParameterIsNotNull(Instant instant) {
    checkArgument(instant != null, "The Instant to compare actual with should not be null");
  }
}
