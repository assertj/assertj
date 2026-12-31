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
package org.assertj.tests.core.api.atomic.integer;

import static java.lang.Math.abs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.withinPercentage;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeEqualWithinPercentage.shouldBeEqualWithinPercentage;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.AtomicInteger;

import org.assertj.core.data.Percentage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AtomicIntegerAssert_hasValueCloseTo_withinPercentage_Test {

  @ParameterizedTest
  @CsvSource({
      "10, 10, 0",
      "11, 10, 20",
      "8, 10, 20",
      "12, 10, 20",
      "-11, -10, 20"
  })
  void should_pass_if_difference_is_less_than_or_equal_to_given_percentage(int actual, int expected, int percentage) {
    assertThat(new AtomicInteger(actual)).hasValueCloseTo(expected, withinPercentage(percentage));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicInteger actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasValueCloseTo(10, withinPercentage(20)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_percentage_is_null() {
    // GIVEN
    Percentage percentage = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(new AtomicInteger(10)).hasValueCloseTo(10, percentage));
    // THEN
    then(exception).hasMessage("The given percentage should not be null");
  }

  @Test
  void should_fail_if_percentage_is_negative() {
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(new AtomicInteger(10)).hasValueCloseTo(10,
                                                                                                          withinPercentage(-1)));
    // THEN
    then(exception).hasMessage("The percentage value <-1.0> should be greater than or equal to zero");
  }

  @ParameterizedTest
  @CsvSource({
      "13, 10, 20",
      "7, 10, 20",
      "1, 10, 10"
  })
  void should_fail_if_actual_value_is_not_close_enough_to_expected(int actual, int expected, int percentage) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new AtomicInteger(actual)).hasValueCloseTo(expected,
                                                                                                          withinPercentage(percentage)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualWithinPercentage(actual, expected, withinPercentage(percentage),
                                                                  abs(actual - expected)).create());
  }

}
