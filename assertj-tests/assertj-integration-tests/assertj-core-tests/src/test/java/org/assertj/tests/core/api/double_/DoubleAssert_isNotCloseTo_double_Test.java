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
import static org.assertj.core.api.Assertions.byLessThan;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeEqualWithinOffset.shouldNotBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.data.Offset;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/// @author Chris Arnott
class DoubleAssert_isNotCloseTo_double_Test {

  private static final Double ZERO = 0.0;
  private static final Double NEGATIVE_ZERO = -0.0;
  private static final Double ONE = 1.0;
  private static final Double TWO = 2.0;
  private static final Double THREE = 3.0;
  private static final Double TEN = 10.0;
  private static final Double MIN_VALUE = Double.MIN_VALUE;
  private static final Double MINUS_MIN_VALUE = -Double.MIN_VALUE;
  private static final Double MAX_VALUE = Double.MAX_VALUE;
  private static final Double MINUS_MAX_VALUE = -Double.MAX_VALUE;
  private static final Double NaN = Double.NaN;
  private static final Double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;
  private static final Double NEGATIVE_INFINITY = Double.NEGATIVE_INFINITY;
  private static final AbsValueComparator<Double> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @ParameterizedTest
  @CsvSource({
      "1.0, 3.0, 1.0",
      "1.0, 10.0, 2.0",
      "1.0, 1.1, 0.0999999999"
  })
  void should_pass_if_difference_is_more_than_given_offset(Double actual, Double expected, Double offset) {
    assertThat(actual).isNotCloseTo(expected, byLessThan(offset));
    assertThat(actual).isNotCloseTo(expected, within(offset));
    assertThat(expected).isNotCloseTo(actual, byLessThan(offset));
    assertThat(expected).isNotCloseTo(actual, within(offset));
  }

  @ParameterizedTest
  @CsvSource({
      "1.0, 2.0, 1.0",
      "1.0, 1.1, 0.1"
  })
  void should_pass_if_difference_is_equal_to_the_given_strict_offset(Double actual, Double expected, Double offset) {
    assertThat(actual).isNotCloseTo(expected, byLessThan(offset));
    assertThat(expected).isNotCloseTo(actual, byLessThan(offset));
  }

  @Test
  void should_pass_if_difference_is_more_than_given_offset_whatever_custom_comparison_strategy_is() {
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isNotCloseTo(THREE, within(ONE));
    assertThat(-1.0).usingComparator(ABS_VALUE_COMPARATOR).isNotCloseTo(ONE, within(ONE));
  }

  @Test
  void should_pass_if_difference_is_more_than_the_smallest_double_offset() {
    assertThat(MIN_VALUE).isNotCloseTo(MINUS_MIN_VALUE, within(MIN_VALUE));
  }

  @Test
  void should_pass_if_difference_is_equal_to_the_smallest_double_strict_offset() {
    assertThat(MIN_VALUE).isNotCloseTo(ZERO, byLessThan(MIN_VALUE));
  }

  @Test
  void should_pass_if_difference_overflows_the_double_range() {
    assertThat(MAX_VALUE).isNotCloseTo(MINUS_MAX_VALUE, within(MAX_VALUE));
  }

  @Test
  void should_pass_if_actual_is_NaN_and_expected_is_not() {
    assertThat(NaN).isNotCloseTo(ONE, byLessThan(ONE));
    assertThat(NaN).isNotCloseTo(ONE, within(ONE));
  }

  @Test
  void should_pass_if_actual_is_POSITIVE_INFINITY_and_expected_is_not() {
    assertThat(POSITIVE_INFINITY).isNotCloseTo(ONE, byLessThan(ONE));
    assertThat(POSITIVE_INFINITY).isNotCloseTo(ONE, within(ONE));
  }

  @Test
  void should_pass_if_actual_is_POSITIVE_INFINITY_and_expected_is_NEGATIVE_INFINITY() {
    assertThat(POSITIVE_INFINITY).isNotCloseTo(NEGATIVE_INFINITY, byLessThan(ONE));
    assertThat(POSITIVE_INFINITY).isNotCloseTo(NEGATIVE_INFINITY, within(ONE));
  }

  @Test
  void should_pass_if_actual_is_NEGATIVE_INFINITY_and_expected_is_not() {
    assertThat(NEGATIVE_INFINITY).isNotCloseTo(ONE, byLessThan(ONE));
    assertThat(NEGATIVE_INFINITY).isNotCloseTo(ONE, within(ONE));
  }

  @Test
  void should_pass_if_actual_is_NEGATIVE_INFINITY_and_expected_is_POSITIVE_INFINITY() {
    assertThat(NEGATIVE_INFINITY).isNotCloseTo(POSITIVE_INFINITY, byLessThan(ONE));
    assertThat(NEGATIVE_INFINITY).isNotCloseTo(POSITIVE_INFINITY, within(ONE));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Double actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(ONE, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_expected_value_is_null() {
    // GIVEN
    Double other = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isNotCloseTo(other, byLessThan(ONE)));
    // THEN
    then(exception).hasMessage("The given number should not be null");
  }

  @Test
  void should_fail_if_offset_is_null() {
    // GIVEN
    Offset<Double> offset = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isNotCloseTo(ZERO, offset));
    // THEN
    then(exception).hasMessage("The given offset should not be null");
  }

  @ParameterizedTest
  @CsvSource({
      "1.0, 1.0, 0.0, 0.0",
      "1.0, 0.0, 1.0, 1.0",
      "1.0, 2.0, 1.0, 1.0",
      "1.0, 1.1, 0.1, 0.1"
  })
  void should_fail_if_difference_is_equal_to_given_offset(Double actual, Double other, Double offset, Double difference) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(other, within(offset)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other, within(offset), difference).create());
  }

  @Test
  void should_fail_if_actual_is_too_close_to_expected_value() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isNotCloseTo(TWO, within(TEN)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, TWO, within(TEN), TWO - ONE).create());
  }

  @Test
  void should_fail_if_actual_is_too_close_to_expected_value_with_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isNotCloseTo(TWO, byLessThan(TEN)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, TWO, byLessThan(TEN), TWO - ONE).create());
  }

  @Test
  void should_fail_if_actual_is_too_close_to_expected_value_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isNotCloseTo(TWO, within(TEN)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, TWO, within(TEN), TWO - ONE).create());
  }

  @Test
  void should_fail_if_actual_is_zero_and_expected_is_negative_zero() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ZERO).isNotCloseTo(NEGATIVE_ZERO, within(ZERO)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ZERO, NEGATIVE_ZERO, within(ZERO), ZERO).create());
  }

  @Test
  void should_fail_if_difference_is_equal_to_the_smallest_double_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(MIN_VALUE).isNotCloseTo(ZERO, within(MIN_VALUE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(MIN_VALUE, ZERO, within(MIN_VALUE), MIN_VALUE).create());
  }

  @Test
  void should_fail_if_actual_and_expected_are_NaN() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NaN).isNotCloseTo(NaN, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(NaN, NaN, within(ONE), NaN).create());
  }

  @Test
  void should_fail_if_actual_and_expected_are_POSITIVE_INFINITY() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(POSITIVE_INFINITY).isNotCloseTo(POSITIVE_INFINITY,
                                                                                               within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(POSITIVE_INFINITY, POSITIVE_INFINITY, within(ONE), NaN).create());
  }

  @Test
  void should_fail_if_actual_and_expected_are_NEGATIVE_INFINITY() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NEGATIVE_INFINITY).isNotCloseTo(NEGATIVE_INFINITY,
                                                                                               within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(NEGATIVE_INFINITY, NEGATIVE_INFINITY, within(ONE), NaN).create());
  }

  @Test
  void should_fail_if_actual_and_expected_are_NaN_with_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NaN).isNotCloseTo(NaN, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(NaN, NaN, byLessThan(ONE), NaN).create());
  }

  @Test
  void should_fail_if_actual_and_expected_are_POSITIVE_INFINITY_with_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(POSITIVE_INFINITY).isNotCloseTo(POSITIVE_INFINITY,
                                                                                               byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(POSITIVE_INFINITY, POSITIVE_INFINITY, byLessThan(ONE), NaN).create());
  }

  @Test
  void should_fail_if_actual_and_expected_are_NEGATIVE_INFINITY_with_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NEGATIVE_INFINITY).isNotCloseTo(NEGATIVE_INFINITY,
                                                                                               byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(NEGATIVE_INFINITY, NEGATIVE_INFINITY, byLessThan(ONE), NaN).create());
  }

}
