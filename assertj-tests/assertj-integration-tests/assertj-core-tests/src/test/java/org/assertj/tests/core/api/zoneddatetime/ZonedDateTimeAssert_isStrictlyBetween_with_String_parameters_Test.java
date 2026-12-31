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

import static java.util.Comparator.reverseOrder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeBetween.shouldBeBetween;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.ZonedDateTime;
import java.time.chrono.ChronoZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

class ZonedDateTimeAssert_isStrictlyBetween_with_String_parameters_Test {

  private static final ZonedDateTime BEFORE_START = ZonedDateTime.parse("2000-01-01T00:00Z");
  private static final ZonedDateTime START = ZonedDateTime.parse("2000-01-02T00:00Z");
  private static final ZonedDateTime MIDDLE = ZonedDateTime.parse("2000-01-03T00:00Z");
  private static final ZonedDateTime END = ZonedDateTime.parse("2000-01-04T00:00Z");
  private static final ZonedDateTime AFTER_END = ZonedDateTime.parse("2000-01-05T00:00Z");
  private static final ComparatorBasedComparisonStrategy DEFAULT_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ChronoZonedDateTime.timeLineOrder(),
                                                                                                                             "ChronoZonedDateTime.timeLineOrder()");
  private static final Comparator<ZonedDateTime> REVERSE_ORDER = reverseOrder();
  private static final ComparatorBasedComparisonStrategy REVERSE_ORDER_STRATEGY = new ComparatorBasedComparisonStrategy(REVERSE_ORDER);

  @Test
  void should_pass_if_actual_is_between_start_and_end() {
    assertThat(MIDDLE).isStrictlyBetween(START.toString(), END.toString());
  }

  @Test
  void should_pass_if_actual_is_between_start_and_end_according_to_custom_comparison_strategy() {
    assertThat(MIDDLE).usingComparator(REVERSE_ORDER).isStrictlyBetween(END.toString(), START.toString());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    ZonedDateTime actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isStrictlyBetween(START.toString(), END.toString()));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_before_start() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(BEFORE_START).isStrictlyBetween(START.toString(), END.toString()));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(BEFORE_START, START, END, false, false,
                                                    DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_after_end() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(AFTER_END).isStrictlyBetween(START.toString(), END.toString()));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(AFTER_END, START, END, false, false, DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_start() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(START).isStrictlyBetween(START.toString(), END.toString()));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(START, START, END, false, false, DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_end() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(END).isStrictlyBetween(START.toString(), END.toString()));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(END, START, END, false, false, DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_not_between_start_and_end_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(BEFORE_START).usingComparator(REVERSE_ORDER)
                                                                            .isStrictlyBetween(END.toString(), START.toString()));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(BEFORE_START, END, START, false, false, REVERSE_ORDER_STRATEGY).create());
  }

  @Test
  void should_throw_a_DateTimeParseException_if_start_String_parameter_cannot_be_converted() {
    // WHEN
    Throwable thrown = catchThrowable(() -> assertThat(MIDDLE).isStrictlyBetween("abc", END.toString()));
    // THEN
    then(thrown).isInstanceOf(DateTimeParseException.class);
  }

  @Test
  void should_throw_a_DateTimeParseException_if_end_String_parameter_cannot_be_converted() {
    // WHEN
    Throwable thrown = catchThrowable(() -> assertThat(MIDDLE).isStrictlyBetween(START.toString(), "abc"));
    // THEN
    then(thrown).isInstanceOf(DateTimeParseException.class);
  }

}
