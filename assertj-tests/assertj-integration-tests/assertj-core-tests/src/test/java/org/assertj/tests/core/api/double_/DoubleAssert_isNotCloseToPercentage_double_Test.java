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
package org.assertj.tests.core.api.double_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.Percentage.withPercentage;
import static org.assertj.core.error.ShouldNotBeEqualWithinPercentage.shouldNotBeEqualWithinPercentage;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.data.Percentage;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/// @author Chris Arnott
class DoubleAssert_isNotCloseToPercentage_double_Test {

  private static final Double ZERO = 0.0;
  private static final Double ONE = 1.0;
  private static final Double TEN = 10.0;
  private static final Double ONE_HUNDRED = 100.0;
  private static final Double TWO_MIN_VALUE = 2 * Double.MIN_VALUE;
  private static final Double MAX_VALUE = Double.MAX_VALUE;
  private static final Double NaN = Double.NaN;
  private static final Double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;
  private static final Double NEGATIVE_INFINITY = Double.NEGATIVE_INFINITY;

  @ParameterizedTest
  @CsvSource({
      "1, 2, 1",
      "1, 11, 90",
      "-1, -2, 1",
      "-1, -11, 90",
      "0, -1, 99"
  })
  void should_pass_if_difference_is_greater_than_given_percentage(Double actual, Double other, Double percentage) {
    assertThat(actual).isNotCloseTo(other, withPercentage(percentage));
  }

  @Disabled("the acceptable difference, 49% of 2 * Double.MIN_VALUE, is rounded up to Double.MIN_VALUE, so the assertion fails although the difference is 50%")
  @Test
  void should_pass_if_difference_is_greater_than_given_percentage_of_the_smallest_doubles() {
    assertThat(Double.MIN_VALUE).isNotCloseTo(TWO_MIN_VALUE, withPercentage(49));
  }

  @Test
  void should_pass_if_difference_is_greater_than_given_percentage_whatever_custom_comparison_strategy_is() {
    assertThat(-1.0).usingComparator(new AbsValueComparator<>()).isNotCloseTo(ONE, withPercentage(1));
  }

  @Test
  void should_pass_if_actual_is_NaN_and_expected_is_not() {
    assertThat(NaN).isNotCloseTo(ONE, withPercentage(ONE));
  }

  @Test
  void should_pass_if_expected_is_NaN_and_actual_is_not() {
    assertThat(ONE).isNotCloseTo(NaN, withPercentage(ONE));
  }

  @Test
  void should_pass_if_actual_is_POSITIVE_INFINITY_and_expected_is_not() {
    assertThat(POSITIVE_INFINITY).isNotCloseTo(ONE, withPercentage(ONE));
  }

  @Test
  void should_pass_if_expected_is_POSITIVE_INFINITY_and_actual_is_not() {
    assertThat(ONE).isNotCloseTo(POSITIVE_INFINITY, withPercentage(ONE));
  }

  @Test
  void should_pass_if_actual_is_POSITIVE_INFINITY_and_expected_is_NEGATIVE_INFINITY() {
    assertThat(POSITIVE_INFINITY).isNotCloseTo(NEGATIVE_INFINITY, withPercentage(ONE));
  }

  @Test
  void should_pass_if_actual_is_NEGATIVE_INFINITY_and_expected_is_not() {
    assertThat(NEGATIVE_INFINITY).isNotCloseTo(ONE, withPercentage(ONE));
  }

  @Test
  void should_pass_if_actual_is_NEGATIVE_INFINITY_and_expected_is_POSITIVE_INFINITY() {
    assertThat(NEGATIVE_INFINITY).isNotCloseTo(POSITIVE_INFINITY, withPercentage(ONE));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Double actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(ONE, withPercentage(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_expected_value_is_null() {
    // GIVEN
    Double other = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isNotCloseTo(other, withPercentage(ONE)));
    // THEN
    then(exception).hasMessage("The given number should not be null");
  }

  @Test
  void should_fail_if_percentage_is_null() {
    // GIVEN
    Percentage percentage = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isNotCloseTo(ZERO, percentage));
    // THEN
    then(exception).hasMessage("The given percentage should not be null");
  }

  @Test
  void should_fail_if_percentage_is_negative() {
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(ONE).isNotCloseTo(ZERO, withPercentage(-1.0)));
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
  void should_fail_if_difference_is_equal_to_given_percentage(Double actual, Double other, Double percentage) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(other, withPercentage(percentage)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqualWithinPercentage(actual, other, withPercentage(percentage),
                                                                     Math.abs(actual - other)).create());
  }

  @Test
  void should_fail_if_actual_is_too_close_to_expected_value() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isNotCloseTo(TEN, withPercentage(ONE_HUNDRED)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqualWithinPercentage(ONE, TEN, withPercentage(100), TEN - ONE).create());
  }

  @Test
  void should_fail_if_actual_and_expected_are_the_largest_double() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(Double.MAX_VALUE).isNotCloseTo(MAX_VALUE, withPercentage(0)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqualWithinPercentage(Double.MAX_VALUE, MAX_VALUE, withPercentage(0),
                                                                     ZERO).create());
  }

  @Test
  void should_fail_if_actual_and_expected_are_NaN() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NaN).isNotCloseTo(NaN, withPercentage(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqualWithinPercentage(NaN, NaN, withPercentage(ONE), NaN).create());
  }

  @Test
  void should_fail_if_actual_and_expected_are_POSITIVE_INFINITY() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(POSITIVE_INFINITY).isNotCloseTo(POSITIVE_INFINITY,
                                                                                               withPercentage(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqualWithinPercentage(POSITIVE_INFINITY, POSITIVE_INFINITY, withPercentage(ONE),
                                                                     NaN).create());
  }

  @Test
  void should_fail_if_actual_and_expected_are_NEGATIVE_INFINITY() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NEGATIVE_INFINITY).isNotCloseTo(NEGATIVE_INFINITY,
                                                                                               withPercentage(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqualWithinPercentage(NEGATIVE_INFINITY, NEGATIVE_INFINITY, withPercentage(ONE),
                                                                     NaN).create());
  }

  @Test
  void should_fail_if_difference_is_equal_to_given_percentage_and_overflows_the_double_range() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-Double.MAX_VALUE).isNotCloseTo(MAX_VALUE,
                                                                                               withPercentage(200)));
    // THEN
    then(assertionError).hasMessageStartingWith("%nExpecting actual:%n  -1.7976931348623157E308%nnot to be close to:%n  1.7976931348623157E308%n".formatted());
  }

}
