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
import static org.assertj.core.error.ShouldBeEqualWithinPercentage.shouldBeEqualWithinPercentage;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.data.Percentage;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoubleAssert_isCloseToPercentage_double_Test {

  private static final Double ZERO = 0.0;
  private static final Double ONE = 1.0;
  private static final Double TEN = 10.0;
  private static final Double TWO_MIN_VALUE = 2 * Double.MIN_VALUE;
  private static final Double MAX_VALUE = Double.MAX_VALUE;
  private static final Double NaN = Double.NaN;
  private static final Double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;
  private static final Double NEGATIVE_INFINITY = Double.NEGATIVE_INFINITY;

  @ParameterizedTest
  @CsvSource({
      "1, 1, 1",
      "1, 2, 100",
      "-1, -1, 1",
      "-1, -2, 100",
      "-1, 1, 200"
  })
  void should_pass_if_difference_is_less_than_given_percentage(Double actual, Double other, Double percentage) {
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
      "0.0, -0.0, 0"
  })
  void should_pass_if_difference_is_equal_to_given_percentage(Double actual, Double other, Double percentage) {
    assertThat(actual).isCloseTo(other, withPercentage(percentage));
  }

  @Test
  void should_pass_if_difference_is_equal_to_given_percentage_of_the_smallest_doubles() {
    assertThat(Double.MIN_VALUE).isCloseTo(TWO_MIN_VALUE, withPercentage(50));
  }

  @Test
  void should_pass_if_actual_and_expected_are_the_largest_double() {
    assertThat(Double.MAX_VALUE).isCloseTo(MAX_VALUE, withPercentage(0));
  }

  @Test
  void should_pass_if_difference_is_less_than_given_percentage_whatever_custom_comparison_strategy_is() {
    assertThat(-1.0).usingComparator(new AbsValueComparator<>()).isCloseTo(ONE, withPercentage(200));
  }

  @Test
  void should_pass_if_actual_and_expected_are_NaN() {
    assertThat(NaN).isCloseTo(NaN, withPercentage(ONE));
  }

  @Test
  void should_pass_if_actual_and_expected_are_POSITIVE_INFINITY() {
    assertThat(POSITIVE_INFINITY).isCloseTo(POSITIVE_INFINITY, withPercentage(ONE));
  }

  @Test
  void should_pass_if_actual_and_expected_are_NEGATIVE_INFINITY() {
    assertThat(NEGATIVE_INFINITY).isCloseTo(NEGATIVE_INFINITY, withPercentage(ONE));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Double actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(ONE, withPercentage(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_expected_value_is_null() {
    // GIVEN
    Double other = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isCloseTo(other, withPercentage(ONE)));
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
    var exception = catchIllegalArgumentException(() -> assertThat(ONE).isCloseTo(ZERO, withPercentage(-1.0)));
    // THEN
    then(exception).hasMessage("The percentage value <-1.0> should be greater than or equal to zero");
  }

  @Test
  void should_fail_if_actual_is_not_close_enough_to_expected_value() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isCloseTo(TEN, withPercentage(TEN)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualWithinPercentage(ONE, TEN, withPercentage(10), TEN - ONE).create());
  }

  @Disabled("the acceptable difference, 49% of 2 * Double.MIN_VALUE, is rounded up to Double.MIN_VALUE, so the assertion passes although the difference is 50%")
  @Test
  void should_fail_if_difference_is_greater_than_given_percentage_of_the_smallest_doubles() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(Double.MIN_VALUE).isCloseTo(TWO_MIN_VALUE,
                                                                                           withPercentage(49)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualWithinPercentage(Double.MIN_VALUE, TWO_MIN_VALUE, withPercentage(49),
                                                                  Double.MIN_VALUE).create());
  }

  @Test
  void should_fail_if_actual_is_NaN_and_expected_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NaN).isCloseTo(ONE, withPercentage(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualWithinPercentage(NaN, ONE, withPercentage(ONE), NaN).create());
  }

  @Test
  void should_fail_if_expected_is_NaN_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isCloseTo(NaN, withPercentage(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualWithinPercentage(ONE, NaN, withPercentage(ONE), NaN).create());
  }

  @Test
  void should_fail_if_actual_is_POSITIVE_INFINITY_and_expected_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(POSITIVE_INFINITY).isCloseTo(ONE, withPercentage(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualWithinPercentage(POSITIVE_INFINITY, ONE, withPercentage(ONE),
                                                                  POSITIVE_INFINITY).create());
  }

  @Test
  void should_fail_if_expected_is_POSITIVE_INFINITY_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isCloseTo(POSITIVE_INFINITY, withPercentage(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualWithinPercentage(ONE, POSITIVE_INFINITY, withPercentage(ONE),
                                                                  POSITIVE_INFINITY).create());
  }

  @Test
  void should_fail_if_actual_is_NEGATIVE_INFINITY_and_expected_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NEGATIVE_INFINITY).isCloseTo(ONE, withPercentage(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualWithinPercentage(NEGATIVE_INFINITY, ONE, withPercentage(ONE),
                                                                  POSITIVE_INFINITY).create());
  }

  @Test
  void should_fail_if_actual_is_POSITIVE_INFINITY_and_expected_is_NEGATIVE_INFINITY() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(POSITIVE_INFINITY).isCloseTo(NEGATIVE_INFINITY,
                                                                                            withPercentage(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualWithinPercentage(POSITIVE_INFINITY, NEGATIVE_INFINITY, withPercentage(ONE),
                                                                  POSITIVE_INFINITY).create());
  }

  @Test
  void should_fail_if_actual_is_NEGATIVE_INFINITY_and_expected_is_POSITIVE_INFINITY() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NEGATIVE_INFINITY).isCloseTo(POSITIVE_INFINITY,
                                                                                            withPercentage(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualWithinPercentage(NEGATIVE_INFINITY, POSITIVE_INFINITY, withPercentage(ONE),
                                                                  POSITIVE_INFINITY).create());
  }

  @Test
  void should_pass_if_difference_is_equal_to_given_percentage_and_overflows_the_double_range() {
    assertThat(-Double.MAX_VALUE).isCloseTo(MAX_VALUE, withPercentage(200));
  }

}
