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
package org.assertj.tests.core.api.float_;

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

class FloatAssert_isCloseToPercentage_float_Test {

  private static final Float ZERO = 0f;
  private static final Float ONE = 1f;
  private static final Float TEN = 10f;
  private static final Float TWO_MIN_VALUE = 2 * Float.MIN_VALUE;
  private static final Float MAX_VALUE = Float.MAX_VALUE;
  private static final Float NaN = Float.NaN;
  private static final Float POSITIVE_INFINITY = Float.POSITIVE_INFINITY;
  private static final Float NEGATIVE_INFINITY = Float.NEGATIVE_INFINITY;

  @ParameterizedTest
  @CsvSource({
      "1, 1, 1",
      "1, 2, 100",
      "-1, -1, 1",
      "-1, -2, 100",
      "-1, 1, 200"
  })
  void should_pass_if_difference_is_less_than_given_percentage(Float actual, Float other, Float percentage) {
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
      "0.0f, -0.0f, 0"
  })
  void should_pass_if_difference_is_equal_to_given_percentage(Float actual, Float other, Float percentage) {
    assertThat(actual).isCloseTo(other, withPercentage(percentage));
  }

  @Test
  void should_pass_if_difference_is_equal_to_given_percentage_of_the_smallest_floats() {
    assertThat(Float.MIN_VALUE).isCloseTo(TWO_MIN_VALUE, withPercentage(50));
  }

  @Test
  void should_pass_if_actual_and_expected_are_the_largest_float() {
    assertThat(Float.MAX_VALUE).isCloseTo(MAX_VALUE, withPercentage(0));
  }

  @Test
  void should_pass_if_difference_is_less_than_given_percentage_whatever_custom_comparison_strategy_is() {
    assertThat(-1f).usingComparator(new AbsValueComparator<>()).isCloseTo(ONE, withPercentage(200));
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
    Float actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(ONE, withPercentage(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_expected_value_is_null() {
    // GIVEN
    Float other = null;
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
    var exception = catchIllegalArgumentException(() -> assertThat(ONE).isCloseTo(ZERO, withPercentage(-1.0f)));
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

  @Test
  void should_fail_if_difference_is_greater_than_given_percentage_of_the_smallest_floats() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(Float.MIN_VALUE).isCloseTo(TWO_MIN_VALUE,
                                                                                          withPercentage(49)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualWithinPercentage(Float.MIN_VALUE, TWO_MIN_VALUE, withPercentage(49),
                                                                  Float.MIN_VALUE).create());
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

  @Disabled("the difference between -Float.MAX_VALUE and Float.MAX_VALUE overflows to Infinity, so the assertion fails with 'difference was Infinity%' although the difference is exactly 200%")
  @Test
  void should_pass_if_difference_is_equal_to_given_percentage_and_overflows_the_float_range() {
    assertThat(-Float.MAX_VALUE).isCloseTo(MAX_VALUE, withPercentage(200));
  }

}
