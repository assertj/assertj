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
package org.assertj.tests.core.api.zoneddatetime;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.util.Comparator.comparing;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.InstanceOfAssertFactories.ZONED_DATE_TIME;
import static org.assertj.core.error.ShouldBeEqualToValueOfAnotherType.shouldBeEqualToValueOfAnotherType;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.chrono.ChronoZonedDateTime;
import java.time.chrono.JapaneseChronology;
import java.time.chrono.JapaneseDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.Temporal;
import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Marcin Zajączkowski
class ZonedDateTimeAssert_isEqualTo_Test {

  private static final ZonedDateTime REFERENCE = ZonedDateTime.parse("2000-01-02T00:00Z");
  private static final ZonedDateTime AFTER = ZonedDateTime.parse("2000-01-03T00:00Z");
  private static final ComparatorBasedComparisonStrategy DEFAULT_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ChronoZonedDateTime.timeLineOrder(),
                                                                                                                             "ChronoZonedDateTime.timeLineOrder()");
  private static final Comparator<ZonedDateTime> BY_DAY = comparing(dateTime -> dateTime.truncatedTo(DAYS));
  private static final String BY_DAY_DESCRIPTION = "day comparator";
  private static final ComparatorBasedComparisonStrategy BY_DAY_STRATEGY = new ComparatorBasedComparisonStrategy(BY_DAY,
                                                                                                                 BY_DAY_DESCRIPTION);

  @Test
  void should_pass_if_actual_is_equal_to_other() {
    assertThat(REFERENCE).isEqualTo(ZonedDateTime.parse(REFERENCE.toString()));
  }

  @Test
  void should_pass_if_actual_is_equal_to_other_as_string() {
    assertThat(REFERENCE).isEqualTo(REFERENCE.toString());
  }

  @Test
  void should_pass_if_both_are_null() {
    // GIVEN
    ZonedDateTime actual = null;
    ZonedDateTime other = null;
    // WHEN/THEN
    then(actual).isEqualTo(other);
  }

  @Test
  void should_pass_if_actual_is_the_same_point_in_time_as_other_in_another_chronology() {
    // GIVEN
    ChronoZonedDateTime<JapaneseDate> other = JapaneseChronology.INSTANCE.zonedDateTime(REFERENCE);
    // WHEN/THEN
    // isEqualTo is consistent with isEqual ...
    then(REFERENCE.isEqual(other)).isTrue();
    then(REFERENCE).isEqualTo(other);
    // ... but not with equals
    then(REFERENCE.equals(other)).isFalse();
  }

  @Test
  void should_pass_if_other_in_another_chronology_is_passed_as_an_Object() {
    // GIVEN
    Object other = JapaneseChronology.INSTANCE.zonedDateTime(REFERENCE);
    // WHEN/THEN
    then(REFERENCE).isEqualTo(other);
  }

  @Test
  void should_pass_if_other_in_another_chronology_is_equal_according_to_custom_comparator_comparing_any_chronology() {
    // GIVEN
    Object other = JapaneseChronology.INSTANCE.zonedDateTime(REFERENCE);
    // WHEN/THEN
    then(REFERENCE).usingComparator(ChronoZonedDateTime.timeLineOrder()).isEqualTo(other);
  }

  @Test
  void should_pass_if_actual_is_at_the_same_instant_as_other_in_another_time_zone() {
    // GIVEN
    ZonedDateTime actual = REFERENCE.withZoneSameInstant(ZoneId.of("Asia/Tokyo"));
    // WHEN/THEN
    then(actual).isEqualTo(REFERENCE);
  }

  @Test
  void should_pass_if_actual_is_at_the_same_instant_as_other_in_another_time_zone_passed_as_a_Temporal() {
    // GIVEN
    ZonedDateTime actual = REFERENCE.withZoneSameInstant(ZoneId.of("Asia/Tokyo"));
    Temporal other = REFERENCE;
    // WHEN/THEN
    then(actual).isEqualTo(other);
  }

  @Test
  void should_pass_if_actual_is_equal_to_other_according_to_custom_comparison_strategy() {
    assertThat(REFERENCE).usingComparator(BY_DAY).isEqualTo(REFERENCE.plusHours(1));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    ZonedDateTime actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEqualTo(REFERENCE));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), actual, REFERENCE));
  }

  @Test
  void should_fail_if_actual_is_not_equal_to_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(AFTER).isEqualTo(REFERENCE));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), AFTER, REFERENCE, DEFAULT_COMPARISON_STRATEGY));
  }

  @Test
  void should_fail_if_actual_is_not_equal_to_other_as_string() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(AFTER).isEqualTo(REFERENCE.toString()));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), AFTER, REFERENCE, DEFAULT_COMPARISON_STRATEGY));
  }

  @Test
  void should_fail_if_actual_is_not_equal_to_other_in_another_time_zone() {
    // GIVEN
    ZonedDateTime actual = AFTER.withZoneSameInstant(ZoneId.of("Asia/Tokyo"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEqualTo(REFERENCE));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), actual, REFERENCE, DEFAULT_COMPARISON_STRATEGY));
  }

  @Test
  void should_fail_if_actual_is_not_equal_to_other_according_to_custom_comparison_strategy() {
    // GIVEN
    ZonedDateTime other = REFERENCE.plusDays(1);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).usingComparator(BY_DAY, BY_DAY_DESCRIPTION)
                                                                         .isEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), REFERENCE, other, BY_DAY_STRATEGY));
  }

  @Test
  void should_fail_if_other_is_not_a_ZonedDateTime() {
    // GIVEN
    Object other = new Object();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).isEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualToValueOfAnotherType(REFERENCE, other, DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_other_in_another_chronology_cannot_be_compared_by_custom_comparator() {
    // GIVEN
    Object other = JapaneseChronology.INSTANCE.zonedDateTime(REFERENCE);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).usingComparator(BY_DAY, BY_DAY_DESCRIPTION)
                                                                         .isEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualToValueOfAnotherType(REFERENCE, other, BY_DAY_STRATEGY).create());
  }

  @Test
  void should_fail_if_zonedDateTime_as_string_parameter_is_null() {
    // GIVEN
    String other = null;
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(REFERENCE).isEqualTo(other));
    // THEN
    then(exception).hasMessage("The String representing the ZonedDateTime to compare actual with should not be null");
  }

  @Test
  void should_throw_a_DateTimeParseException_if_string_parameter_cannot_be_parsed() {
    // WHEN
    Throwable thrown = catchThrowable(() -> assertThat(REFERENCE).isEqualTo("not a ZonedDateTime"));
    // THEN
    then(thrown).isInstanceOf(DateTimeParseException.class);
  }

  @Test
  void should_pass_if_actual_reached_from_another_assertion_is_at_the_same_instant_as_other_in_another_time_zone() {
    // GIVEN
    Object actual = REFERENCE.withZoneSameInstant(ZoneId.of("Europe/Paris"));
    // WHEN/THEN
    then(actual).asInstanceOf(ZONED_DATE_TIME).isEqualTo(REFERENCE);
  }

}
