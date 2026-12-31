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
package org.assertj.tests.core.api.localdatetime;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.util.Comparator.comparing;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeIn.shouldBeIn;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.LocalDateTime;
import java.time.chrono.ChronoLocalDateTime;
import java.time.chrono.JapaneseChronology;
import java.time.chrono.JapaneseDate;
import java.util.Comparator;
import java.util.List;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Marcin Zajączkowski
class LocalDateTimeAssert_isIn_Test {

  private static final LocalDateTime REFERENCE = LocalDateTime.parse("2000-01-02T00:00");
  private static final LocalDateTime BEFORE = LocalDateTime.parse("2000-01-01T23:00");
  private static final LocalDateTime AFTER = LocalDateTime.parse("2000-01-02T01:00");
  private static final ChronoLocalDateTime<JapaneseDate> JAPANESE_REFERENCE = JapaneseChronology.INSTANCE.localDateTime(REFERENCE);
  private static final ComparatorBasedComparisonStrategy DEFAULT_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ChronoLocalDateTime.timeLineOrder(),
                                                                                                                             "ChronoLocalDateTime.timeLineOrder()");
  private static final Comparator<LocalDateTime> BY_DAY = comparing(dateTime -> dateTime.truncatedTo(DAYS));
  private static final String BY_DAY_DESCRIPTION = "day comparator";
  private static final ComparatorBasedComparisonStrategy BY_DAY_STRATEGY = new ComparatorBasedComparisonStrategy(BY_DAY,
                                                                                                                 BY_DAY_DESCRIPTION);

  @Test
  void should_pass_if_actual_is_in_dateTimes_as_string_array_parameter() {
    assertThat(REFERENCE).isIn(REFERENCE.toString(), AFTER.toString());
  }

  @Test
  void should_fail_if_actual_is_not_in_dateTimes_as_string_array_parameter() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).isIn(BEFORE.toString(), AFTER.toString()));
    // THEN
    then(assertionError).hasMessage(shouldBeIn(REFERENCE, List.of(BEFORE, AFTER), DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_pass_if_actual_is_the_same_point_in_time_as_one_of_given_values_in_another_chronology() {
    assertThat(REFERENCE).isIn(AFTER, JAPANESE_REFERENCE);
  }

  @Test
  void should_pass_if_one_of_given_values_in_another_chronology_is_equal_according_to_custom_comparator_comparing_any_chronology() {
    assertThat(REFERENCE).usingComparator(ChronoLocalDateTime.timeLineOrder()).isIn(JAPANESE_REFERENCE);
  }

  @Test
  void should_fail_if_given_values_in_another_chronology_cannot_be_compared_by_custom_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).usingComparator(BY_DAY, BY_DAY_DESCRIPTION)
                                                                         .isIn(JAPANESE_REFERENCE));
    // THEN
    then(assertionError).hasMessage(shouldBeIn(REFERENCE, List.of(JAPANESE_REFERENCE), BY_DAY_STRATEGY,
                                               List.of(JAPANESE_REFERENCE.getClass())).create());
  }

  @Test
  void should_throw_error_if_dateTimes_as_string_array_parameter_is_null() {
    // GIVEN
    String[] dateTimesAsString = null;
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(REFERENCE).isIn(dateTimesAsString));
    // THEN
    then(exception).hasMessage("The given LocalDateTime array should not be null");
  }

  @Test
  void should_throw_error_if_dateTimes_as_string_array_parameter_is_empty() {
    // GIVEN
    String[] dateTimesAsString = new String[0];
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(REFERENCE).isIn(dateTimesAsString));
    // THEN
    then(exception).hasMessage("The given LocalDateTime array should not be empty");
  }

}
