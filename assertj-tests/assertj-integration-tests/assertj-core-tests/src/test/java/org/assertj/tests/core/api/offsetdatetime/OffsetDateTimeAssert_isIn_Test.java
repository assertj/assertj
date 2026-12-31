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
package org.assertj.tests.core.api.offsetdatetime;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeIn.shouldBeIn;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.List;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Marcin Zajączkowski
class OffsetDateTimeAssert_isIn_Test {

  private static final OffsetDateTime REFERENCE = OffsetDateTime.parse("2000-12-14T00:00Z");
  private static final OffsetDateTime REFERENCE_WITH_DIFFERENT_OFFSET = OffsetDateTime.parse("2000-12-14T03:00+03:00");
  private static final OffsetDateTime AFTER = OffsetDateTime.parse("2000-12-14T00:00:00.000000001Z");
  private static final ComparatorBasedComparisonStrategy DEFAULT_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(OffsetDateTime.timeLineOrder(),
                                                                                                                             "OffsetDateTime.timeLineOrder()");

  @Test
  void should_pass_if_actual_is_in_given_offsetDateTimes() {
    assertThat(REFERENCE).isIn(AFTER, REFERENCE);
  }

  @Test
  void should_pass_if_actual_is_at_the_same_instant_as_one_of_given_offsetDateTimes_in_another_offset() {
    assertThat(REFERENCE_WITH_DIFFERENT_OFFSET).isIn(AFTER, REFERENCE);
  }

  @Test
  void should_pass_if_actual_is_in_offsetDateTimes_as_string_array_parameter() {
    assertThat(REFERENCE).isIn(REFERENCE.toString(), AFTER.toString());
  }

  @Test
  void should_pass_if_actual_is_at_the_same_instant_as_one_of_offsetDateTimes_as_string_in_another_offset() {
    assertThat(REFERENCE_WITH_DIFFERENT_OFFSET).isIn(AFTER.toString(), REFERENCE.toString());
  }

  @Test
  void should_fail_if_actual_is_not_in_offsetDateTimes_as_string_array_parameter() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(AFTER).isIn(REFERENCE.toString(),
                                                                           REFERENCE_WITH_DIFFERENT_OFFSET.toString()));
    // THEN
    then(assertionError).hasMessage(shouldBeIn(AFTER, asList(REFERENCE, REFERENCE_WITH_DIFFERENT_OFFSET),
                                               DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_pass_if_actual_is_null_and_given_values_contain_null() {
    // GIVEN
    OffsetDateTime actual = null;
    // WHEN/THEN
    then(actual).isIn(REFERENCE, null);
  }

  @Test
  void should_pass_if_given_values_contain_null() {
    assertThat(REFERENCE).isIn(null, REFERENCE);
  }

  @Test
  void should_fail_if_given_values_are_of_another_type() {
    // GIVEN
    ZonedDateTime sameInstant = REFERENCE.toZonedDateTime();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).isIn(sameInstant));
    // THEN
    then(assertionError).hasMessage(shouldBeIn(REFERENCE, asList(sameInstant), DEFAULT_COMPARISON_STRATEGY,
                                               List.of(ZonedDateTime.class)).create());
  }

  @Test
  void should_throw_error_if_offsetDateTimes_as_string_array_parameter_is_null() {
    // GIVEN
    String[] offsetDateTimesAsString = null;
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(REFERENCE).isIn(offsetDateTimesAsString));
    // THEN
    then(exception).hasMessage("The given OffsetDateTime array should not be null");
  }

  @Test
  void should_throw_error_if_offsetDateTimes_as_string_array_parameter_is_empty() {
    // GIVEN
    String[] offsetDateTimesAsString = new String[0];
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(REFERENCE).isIn(offsetDateTimesAsString));
    // THEN
    then(exception).hasMessage("The given OffsetDateTime array should not be empty");
  }

}
