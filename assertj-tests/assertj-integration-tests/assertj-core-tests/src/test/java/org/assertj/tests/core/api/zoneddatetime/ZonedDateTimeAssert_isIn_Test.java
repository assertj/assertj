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

import static java.util.Comparator.comparing;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeIn.shouldBeIn;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.chrono.ChronoZonedDateTime;
import java.time.chrono.JapaneseChronology;
import java.time.chrono.JapaneseDate;
import java.util.Comparator;
import java.util.List;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Marcin Zajączkowski
class ZonedDateTimeAssert_isIn_Test {

  private static final ZonedDateTime UTC_DATE_TIME = ZonedDateTime.parse("2013-06-10T00:00Z");
  private static final ZonedDateTime BERLIN_DATE_TIME_AT_SAME_INSTANT = ZonedDateTime.parse("2013-06-10T02:00+02:00[Europe/Berlin]");
  private static final ZonedDateTime BERLIN_DATE_TIME_AT_SAME_LOCAL_TIME = ZonedDateTime.parse("2013-06-10T00:00+02:00[Europe/Berlin]");
  private static final ZonedDateTime AFTER = ZonedDateTime.parse("2013-06-11T00:00Z");
  private static final Comparator<ZonedDateTime> BY_LOCAL_DATE_TIME = comparing(ZonedDateTime::toLocalDateTime);
  private static final String BY_LOCAL_DATE_TIME_DESCRIPTION = "local date time comparator";
  private static final ChronoZonedDateTime<JapaneseDate> JAPANESE_DATE_TIME_AT_SAME_INSTANT = JapaneseChronology.INSTANCE.zonedDateTime(UTC_DATE_TIME);
  private static final ComparatorBasedComparisonStrategy BY_LOCAL_DATE_TIME_STRATEGY = new ComparatorBasedComparisonStrategy(BY_LOCAL_DATE_TIME,
                                                                                                                             BY_LOCAL_DATE_TIME_DESCRIPTION);
  private static final ComparatorBasedComparisonStrategy DEFAULT_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ChronoZonedDateTime.timeLineOrder(),
                                                                                                                             "ChronoZonedDateTime.timeLineOrder()");

  @Test
  void should_pass_if_actual_is_at_the_same_instant_as_one_of_given_dateTimes_in_another_zone() {
    assertThat(UTC_DATE_TIME).isIn(BERLIN_DATE_TIME_AT_SAME_INSTANT, AFTER);
  }

  @Test
  void should_fail_if_actual_is_at_the_same_local_time_but_not_the_same_instant_as_given_dateTimes() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(UTC_DATE_TIME).isIn(BERLIN_DATE_TIME_AT_SAME_LOCAL_TIME, AFTER));
    // THEN
    then(assertionError).hasMessage(shouldBeIn(UTC_DATE_TIME, List.of(BERLIN_DATE_TIME_AT_SAME_LOCAL_TIME, AFTER),
                                               DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_compare_given_dateTimes_in_their_own_zone_with_custom_comparator_like_isEqualTo() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(UTC_DATE_TIME).usingComparator(BY_LOCAL_DATE_TIME,
                                                                                              BY_LOCAL_DATE_TIME_DESCRIPTION)
                                                                             .isIn(BERLIN_DATE_TIME_AT_SAME_INSTANT));
    // THEN
    then(assertionError).hasMessageContainingAll("to be in", BY_LOCAL_DATE_TIME_DESCRIPTION);
  }

  @Test
  void should_pass_with_custom_comparator_if_actual_has_the_same_local_time_as_one_of_given_dateTimes() {
    assertThat(UTC_DATE_TIME).usingComparator(BY_LOCAL_DATE_TIME).isIn(BERLIN_DATE_TIME_AT_SAME_LOCAL_TIME);
  }

  @Test
  void should_fail_if_given_values_are_of_another_type() {
    // GIVEN
    LocalDate localDate = UTC_DATE_TIME.toLocalDate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(UTC_DATE_TIME).isIn(localDate));
    // THEN
    then(assertionError).hasMessage(shouldBeIn(UTC_DATE_TIME, List.of(localDate), DEFAULT_COMPARISON_STRATEGY,
                                               List.of(LocalDate.class)).create());
  }

  @Test
  void should_pass_if_actual_is_the_same_point_in_time_as_one_of_given_values_in_another_chronology() {
    assertThat(UTC_DATE_TIME).isIn(AFTER, JAPANESE_DATE_TIME_AT_SAME_INSTANT);
  }

  @Test
  void should_pass_if_one_of_given_values_in_another_chronology_is_equal_according_to_custom_comparator_comparing_any_chronology() {
    assertThat(UTC_DATE_TIME).usingComparator(ChronoZonedDateTime.timeLineOrder()).isIn(JAPANESE_DATE_TIME_AT_SAME_INSTANT);
  }

  @Test
  void should_fail_if_given_values_in_another_chronology_cannot_be_compared_by_custom_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(UTC_DATE_TIME).usingComparator(BY_LOCAL_DATE_TIME,
                                                                                              BY_LOCAL_DATE_TIME_DESCRIPTION)
                                                                             .isIn(JAPANESE_DATE_TIME_AT_SAME_INSTANT));
    // THEN
    then(assertionError).hasMessage(shouldBeIn(UTC_DATE_TIME, List.of(JAPANESE_DATE_TIME_AT_SAME_INSTANT),
                                               BY_LOCAL_DATE_TIME_STRATEGY,
                                               List.of(JAPANESE_DATE_TIME_AT_SAME_INSTANT.getClass())).create());
  }

}
