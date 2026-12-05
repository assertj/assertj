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
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.chrono.ChronoZonedDateTime;
import java.time.chrono.JapaneseChronology;
import java.time.chrono.JapaneseDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Marcin Zajączkowski
class ZonedDateTimeAssert_isNotEqualTo_Test {

  private static final ZonedDateTime REFERENCE = ZonedDateTime.parse("2000-01-02T00:00Z");
  private static final ZonedDateTime AFTER = ZonedDateTime.parse("2000-01-03T00:00Z");
  private static final ComparatorBasedComparisonStrategy DEFAULT_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ChronoZonedDateTime.timeLineOrder(),
                                                                                                                             "ChronoZonedDateTime.timeLineOrder()");
  private static final Comparator<ZonedDateTime> BY_DAY = comparing(dateTime -> dateTime.truncatedTo(DAYS));
  private static final String BY_DAY_DESCRIPTION = "day comparator";
  private static final ComparatorBasedComparisonStrategy BY_DAY_STRATEGY = new ComparatorBasedComparisonStrategy(BY_DAY,
                                                                                                                 BY_DAY_DESCRIPTION);

  @Test
  void should_pass_if_actual_is_not_equal_to_other() {
    assertThat(AFTER).isNotEqualTo(REFERENCE);
  }

  @Test
  void should_pass_if_actual_is_not_equal_to_other_as_string() {
    assertThat(AFTER).isNotEqualTo(REFERENCE.toString());
  }

  @Test
  void should_pass_if_actual_is_null() {
    // GIVEN
    ZonedDateTime actual = null;
    // WHEN/THEN
    then(actual).isNotEqualTo(REFERENCE);
  }

  @Test
  void should_pass_if_actual_is_not_equal_to_other_according_to_custom_comparison_strategy() {
    assertThat(REFERENCE).usingComparator(BY_DAY).isNotEqualTo(REFERENCE.plusDays(1));
  }

  @Test
  void should_pass_if_other_is_not_a_ZonedDateTime() {
    // GIVEN
    Object other = new Object();
    // WHEN/THEN
    then(REFERENCE).isNotEqualTo(other);
  }

  @Test
  void should_pass_if_other_in_another_chronology_cannot_be_compared_by_custom_comparator() {
    // GIVEN
    Object other = JapaneseChronology.INSTANCE.zonedDateTime(REFERENCE);
    // WHEN/THEN
    then(REFERENCE).usingComparator(BY_DAY).isNotEqualTo(other);
  }

  @Test
  void should_fail_if_other_in_another_chronology_is_equal_according_to_custom_comparator_comparing_any_chronology() {
    // GIVEN
    Object other = JapaneseChronology.INSTANCE.zonedDateTime(REFERENCE);
    Comparator<ChronoZonedDateTime<?>> timeLineOrder = ChronoZonedDateTime.timeLineOrder();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).usingComparator(timeLineOrder, "time-line order")
                                                                         .isNotEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(REFERENCE, other,
                                                     new ComparatorBasedComparisonStrategy(timeLineOrder,
                                                                                           "time-line order")).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other() {
    // GIVEN
    ZonedDateTime other = ZonedDateTime.parse(REFERENCE.toString());
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).isNotEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(REFERENCE, other, DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_as_string() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).isNotEqualTo(REFERENCE.toString()));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(REFERENCE, REFERENCE, DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_both_are_null() {
    // GIVEN
    ZonedDateTime actual = null;
    ZonedDateTime other = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other).create());
  }

  @Test
  void should_fail_if_actual_is_the_same_point_in_time_as_other_in_another_chronology() {
    // GIVEN
    ChronoZonedDateTime<JapaneseDate> other = JapaneseChronology.INSTANCE.zonedDateTime(REFERENCE);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).isNotEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(REFERENCE, other, DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_at_the_same_instant_as_other_in_another_time_zone() {
    // GIVEN
    ZonedDateTime other = REFERENCE.withZoneSameInstant(ZoneId.of("Asia/Tokyo"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).isNotEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(REFERENCE, other, DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_according_to_custom_comparison_strategy() {
    // GIVEN
    ZonedDateTime other = REFERENCE.plusHours(1);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).usingComparator(BY_DAY, BY_DAY_DESCRIPTION)
                                                                         .isNotEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(REFERENCE, other, BY_DAY_STRATEGY).create());
  }

  @Test
  void should_fail_if_zonedDateTime_as_string_parameter_is_null() {
    // GIVEN
    String other = null;
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(REFERENCE).isNotEqualTo(other));
    // THEN
    then(exception).hasMessage("The String representing the ZonedDateTime to compare actual with should not be null");
  }

  @Test
  void should_rethrow_a_ClassCastException_thrown_by_the_custom_comparator_for_a_ZonedDateTime() {
    // GIVEN
    Comparator<ZonedDateTime> buggyComparator = (dateTime1, dateTime2) -> {
      throw new ClassCastException("comparator bug");
    };
    // WHEN
    Throwable thrown = catchThrowable(() -> assertThat(REFERENCE).usingComparator(buggyComparator).isNotEqualTo(AFTER));
    // THEN
    then(thrown).isInstanceOf(ClassCastException.class)
                .hasMessage("comparator bug");
  }

  @Test
  void should_throw_a_DateTimeParseException_if_string_parameter_cannot_be_parsed() {
    // WHEN
    Throwable thrown = catchThrowable(() -> assertThat(REFERENCE).isNotEqualTo("not a ZonedDateTime"));
    // THEN
    then(thrown).isInstanceOf(DateTimeParseException.class);
  }

}
