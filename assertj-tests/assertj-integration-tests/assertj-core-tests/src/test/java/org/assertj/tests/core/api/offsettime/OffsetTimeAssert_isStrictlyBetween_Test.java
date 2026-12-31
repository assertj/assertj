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
package org.assertj.tests.core.api.offsettime;

import static java.util.Comparator.reverseOrder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeBetween.shouldBeBetween;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.OffsetTime;
import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

class OffsetTimeAssert_isStrictlyBetween_Test {

  private static final OffsetTime BEFORE_START = OffsetTime.parse("11:00+01:00");
  private static final OffsetTime START = OffsetTime.parse("12:00+01:00");
  private static final OffsetTime MIDDLE = OffsetTime.parse("13:00+01:00");
  private static final OffsetTime END = OffsetTime.parse("14:00+01:00");
  private static final OffsetTime AFTER_END = OffsetTime.parse("15:00+01:00");
  private static final Comparator<OffsetTime> REVERSE_ORDER = reverseOrder();
  private static final ComparatorBasedComparisonStrategy REVERSE_ORDER_STRATEGY = new ComparatorBasedComparisonStrategy(REVERSE_ORDER);

  @Test
  void should_pass_if_actual_is_between_start_and_end() {
    assertThat(MIDDLE).isStrictlyBetween(START, END);
  }

  @Test
  void should_pass_if_actual_is_between_start_and_end_according_to_custom_comparison_strategy() {
    assertThat(MIDDLE).usingComparator(REVERSE_ORDER).isStrictlyBetween(END, START);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    OffsetTime actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isStrictlyBetween(START, END));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_start_is_null() {
    // GIVEN
    OffsetTime start = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(MIDDLE).isStrictlyBetween(start, END));
    // THEN
    then(exception).hasMessage("The start range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_end_is_null() {
    // GIVEN
    OffsetTime end = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(MIDDLE).isStrictlyBetween(START, end));
    // THEN
    then(exception).hasMessage("The end range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_actual_is_before_start() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(BEFORE_START).isStrictlyBetween(START, END));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(BEFORE_START, START, END, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_after_end() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(AFTER_END).isStrictlyBetween(START, END));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(AFTER_END, START, END, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_start() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(START).isStrictlyBetween(START, END));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(START, START, END, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_end() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(END).isStrictlyBetween(START, END));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(END, START, END, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_not_between_start_and_end_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(BEFORE_START).usingComparator(REVERSE_ORDER)
                                                                            .isStrictlyBetween(END, START));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(BEFORE_START, END, START, false, false, REVERSE_ORDER_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_the_same_instant_as_start_in_another_offset() {
    // GIVEN
    OffsetTime actual = OffsetTime.parse("13:00+02:00");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isStrictlyBetween(START, END));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, START, END, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_the_same_instant_as_end_in_another_offset() {
    // GIVEN
    OffsetTime actual = OffsetTime.parse("13:00Z");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isStrictlyBetween(START, END));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, START, END, false, false).create());
  }

  @Test
  void should_fail_if_start_and_end_are_the_same_instant_in_different_offsets() {
    // GIVEN
    OffsetTime end = OffsetTime.parse("13:00+02:00");
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(MIDDLE).isStrictlyBetween(START, end));
    // THEN
    then(exception).hasMessage("The end value <%s> must not be less than or equal to the start value <%s>!", end, START);
  }

}
