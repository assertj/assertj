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
package org.assertj.tests.core.api.integer_;

import static java.lang.Math.abs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.Percentage.withPercentage;
import static org.assertj.core.error.ShouldNotBeEqualWithinPercentage.shouldNotBeEqualWithinPercentage;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.data.Percentage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/// @author Sára Juhošová
class IntegerAssert_isNotCloseToPercentage_int_Test {

  @ParameterizedTest
  @CsvSource({
      "1, 2, 1",
      "1, 11, 90",
      "-1, -2, 1",
      "-1, -11, 90",
      "0, -1, 99"
  })
  void should_pass_if_difference_is_greater_than_given_percentage(int actual, int other, int percentage) {
    assertThat(actual).isNotCloseTo(other, withPercentage(percentage));
  }

  @Test
  void should_pass_if_difference_overflows_the_integer_range() {
    assertThat(Integer.MIN_VALUE).isNotCloseTo(Integer.MAX_VALUE, withPercentage(1));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Integer actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(1, withPercentage(1)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_percentage_is_null() {
    // GIVEN
    Percentage percentage = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(1).isNotCloseTo(0, percentage));
    // THEN
    then(exception).hasMessage("The given percentage should not be null");
  }

  @Test
  void should_fail_if_percentage_is_negative() {
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(1).isNotCloseTo(0, withPercentage(-1)));
    // THEN
    then(exception).hasMessage("The percentage value <-1.0> should be greater than or equal to zero");
  }

  @ParameterizedTest
  @CsvSource({
      "1, 1, 0",
      "2, 1, 100",
      "1, 2, 50",
      "-1, -1, 0",
      "-2, -1, 100",
      "-1, -2, 50"
  })
  void should_fail_if_difference_is_equal_to_given_percentage(int actual, int other, int percentage) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(other, withPercentage(percentage)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqualWithinPercentage(actual, other, withPercentage(percentage),
                                                                     abs(actual - other)).create());
  }

  @Test
  void should_fail_if_actual_is_too_close_to_expected_value() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(1).isNotCloseTo(10, withPercentage(100)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqualWithinPercentage(1, 10, withPercentage(100),
                                                                     9).create());
  }

}
