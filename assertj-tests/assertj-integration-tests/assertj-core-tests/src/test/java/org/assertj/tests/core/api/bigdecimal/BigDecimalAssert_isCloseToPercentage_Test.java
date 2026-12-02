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
package org.assertj.tests.core.api.bigdecimal;

import static java.math.BigDecimal.ONE;
import static java.math.BigDecimal.TEN;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.Percentage.withPercentage;
import static org.assertj.core.error.ShouldBeEqualWithinPercentage.shouldBeEqualWithinPercentage;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.assertj.core.data.Percentage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BigDecimalAssert_isCloseToPercentage_Test {

  @ParameterizedTest
  @CsvSource({
      "1, 1, 1",
      "1, 2, 100",
      "-1, -1, 1",
      "-1, -2, 100",
      "-1, 1, 200",
      "1.05, 1.0, 10"
  })
  void should_pass_if_difference_is_less_than_given_percentage(BigDecimal actual, BigDecimal other, int percentage) {
    assertThat(actual).isCloseTo(other, withPercentage(percentage));
  }

  @ParameterizedTest
  @CsvSource({
      "1, 1, 0",
      "2, 1, 100",
      "1, 2, 50",
      "-1, -1, 0",
      "-2, -1, 100",
      "-1, -2, 50",
      // equal by comparison
      "1.0, 1.00, 0"
  })
  void should_pass_if_difference_is_equal_to_given_percentage(BigDecimal actual, BigDecimal other, int percentage) {
    assertThat(actual).isCloseTo(other, withPercentage(percentage));
  }

  @Disabled("fails with an AssertionError reporting a NaN% difference: the percentage check converts the values to double, which overflows to Infinity")
  @Test
  void should_pass_if_difference_is_less_than_given_percentage_for_values_beyond_the_double_range() {
    // GIVEN
    BigDecimal actual = new BigDecimal("1e400");
    BigDecimal other = new BigDecimal("2e400");
    // WHEN/THEN
    then(actual).isCloseTo(other, withPercentage(100));
  }

  @Disabled("no AssertionError is thrown: the percentage check converts the values to double, which underflows to zero")
  @Test
  void should_fail_if_actual_is_not_close_enough_to_expected_value_below_the_double_range() {
    // GIVEN
    BigDecimal actual = new BigDecimal("1e-400");
    BigDecimal other = new BigDecimal("3e-400");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(other, withPercentage(10)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualWithinPercentage(actual, other, withPercentage(10),
                                                                  new BigDecimal("2e-400")).create());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(ONE, withPercentage(1)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_expected_value_is_null() {
    // GIVEN
    BigDecimal other = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isCloseTo(other, withPercentage(1)));
    // THEN
    then(exception).hasMessage("The given number should not be null");
  }

  @Test
  void should_fail_if_percentage_is_null() {
    // GIVEN
    Percentage percentage = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isCloseTo(ZERO, percentage));
    // THEN
    then(exception).hasMessage("The given percentage should not be null");
  }

  @Test
  void should_fail_if_percentage_is_negative() {
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(ONE).isCloseTo(ZERO, withPercentage(-1)));
    // THEN
    then(exception).hasMessage("The percentage value <-1.0> should be greater than or equal to zero");
  }

  @Test
  void should_fail_if_actual_is_not_close_enough_to_expected_value() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isCloseTo(TEN, withPercentage(10)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualWithinPercentage(ONE, TEN, withPercentage(10), TEN.subtract(ONE)).create());
  }

}
