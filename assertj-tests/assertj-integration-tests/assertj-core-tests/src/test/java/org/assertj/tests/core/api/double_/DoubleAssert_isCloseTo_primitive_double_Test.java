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
import static org.assertj.core.error.ShouldBeEqualWithinOffset.shouldBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.data.Offset;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoubleAssert_isCloseTo_primitive_double_Test {

  private static final double ZERO = 0.0;
  private static final double ONE = 1.0;
  private static final double TWO = 2.0;
  private static final double EIGHT = 8.0;
  private static final double TEN = 10.0;
  private static final double MIN_VALUE = Double.MIN_VALUE;
  private static final double MAX_VALUE = Double.MAX_VALUE;
  private static final double MINUS_MIN_VALUE = -Double.MIN_VALUE;
  private static final double MINUS_MAX_VALUE = -Double.MAX_VALUE;
  private static final double NaN = Double.NaN;
  private static final double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;
  private static final double NEGATIVE_INFINITY = Double.NEGATIVE_INFINITY;
  private static final AbsValueComparator<Double> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @ParameterizedTest
  @CsvSource({
      "1.0, 1.0, 0.0",
      "1.0, 2.0, 1.0",
      "1.0, 0.0, 1.0",
      "1.0, 1.0, 10",
      "0.375, 0.125, 0.25",
      "1.0, 1.1, 0.1",
      "0.0, -0.0, 0.0",
      "NaN, NaN, 1.0"
  })
  void should_pass_if_difference_is_less_than_or_equal_to_given_offset(double actual, double expected, double offset) {
    assertThat(actual).isCloseTo(expected, within(offset));
    assertThat(expected).isCloseTo(actual, within(offset));
  }

  @ParameterizedTest
  @CsvSource({
      "1.0, 2.0, 10",
      "0.375, 0.125, 0.2500001",
      "1.1, 1.0, 0.1000001",
      "NaN, NaN, 1.0"
  })
  void should_pass_if_difference_is_less_than_given_strict_offset(double actual, double expected, double offset) {
    assertThat(actual).isCloseTo(expected, byLessThan(offset));
  }

  @Test
  void should_pass_if_actual_and_expected_are_POSITIVE_INFINITY() {
    assertThat(POSITIVE_INFINITY).isCloseTo(POSITIVE_INFINITY, within(ONE));
    assertThat(POSITIVE_INFINITY).isCloseTo(POSITIVE_INFINITY, byLessThan(ONE));
  }

  @Test
  void should_pass_if_actual_and_expected_are_NEGATIVE_INFINITY() {
    assertThat(NEGATIVE_INFINITY).isCloseTo(NEGATIVE_INFINITY, within(ONE));
    assertThat(NEGATIVE_INFINITY).isCloseTo(NEGATIVE_INFINITY, byLessThan(ONE));
  }

  @Test
  void should_pass_if_difference_is_equal_to_the_smallest_double_offset() {
    assertThat(MIN_VALUE).isCloseTo(ZERO, within(MIN_VALUE));
  }

  @Test
  void should_pass_if_difference_overflows_the_double_range_and_offset_is_infinite() {
    assertThat(Double.MAX_VALUE).isCloseTo(MINUS_MAX_VALUE, within(Double.POSITIVE_INFINITY));
  }

  @Test
  void should_pass_if_difference_is_less_than_given_offset_whatever_custom_comparison_strategy_is() {
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isCloseTo(ONE, within(ONE));
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isCloseTo(TWO, within(TEN));
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isCloseTo(TWO, byLessThan(TEN));
  }

  @Test
  void should_pass_if_difference_is_equal_to_given_offset_whatever_custom_comparison_strategy_is() {
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isCloseTo(ONE, within(ZERO));
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isCloseTo(ZERO, within(ONE));
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isCloseTo(TWO, within(ONE));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Double actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(ONE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_offset_is_null() {
    // GIVEN
    Offset<Double> offset = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isCloseTo(ZERO, offset));
    // THEN
    then(exception).hasMessage("The given offset should not be null");
  }

  @Test
  void should_fail_if_offset_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Offset<Double> offset = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(8.0).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isCloseTo(EIGHT, offset));
    // THEN
    then(exception).hasMessage("The given offset should not be null");
  }

  @ParameterizedTest
  @CsvSource({
      "1.0, 1.1, 0.1, 0.1",
      "1.0, 2.0, 1.0, 1.0",
      "0.375, 0.125, 0.25, 0.25"
  })
  void should_fail_if_difference_is_greater_than_or_equal_to_given_strict_offset(double actual, double expected, double offset,
                                                                                 Double difference) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(expected, byLessThan(offset)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(actual, expected, byLessThan(offset), difference).create());
  }

  @ParameterizedTest
  @CsvSource({
      "1.1, 1.0, 0.0999999, 0.1",
      "0.125, 0.375, 0.2499999, 0.25"
  })
  void should_fail_if_difference_is_greater_than_given_offset(double actual, double expected, double offset, Double difference) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(expected, within(offset)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(actual, expected, within(offset), difference).create());
  }

  @Test
  void should_fail_if_actual_is_not_close_enough_to_expected_value() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isCloseTo(TEN, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(ONE, TEN, within(ONE), TEN - ONE).create());
  }

  @Test
  void should_fail_if_actual_is_not_close_enough_to_expected_value_with_a_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isCloseTo(TEN, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(ONE, TEN, byLessThan(ONE), TEN - ONE).create());
  }

  @Test
  void should_fail_if_difference_is_equal_to_the_given_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(TWO).isCloseTo(ONE, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(TWO, ONE, byLessThan(ONE), TWO - ONE).create());
  }

  @Test
  void should_fail_if_difference_is_equal_to_the_smallest_double_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(Double.MIN_VALUE).isCloseTo(ZERO, byLessThan(Double.MIN_VALUE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(Double.MIN_VALUE, ZERO, byLessThan(Double.MIN_VALUE),
                                                  Double.MIN_VALUE).create());
  }

  @Test
  void should_fail_if_difference_is_greater_than_the_smallest_double_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(Double.MIN_VALUE).isCloseTo(MINUS_MIN_VALUE,
                                                                                           within(Double.MIN_VALUE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(Double.MIN_VALUE, -Double.MIN_VALUE, within(Double.MIN_VALUE),
                                                  2 * Double.MIN_VALUE).create());
  }

  @Test
  void should_fail_if_difference_overflows_the_double_range() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(Double.MAX_VALUE).isCloseTo(MINUS_MAX_VALUE,
                                                                                           within(Double.MAX_VALUE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(Double.MAX_VALUE, -Double.MAX_VALUE, within(Double.MAX_VALUE),
                                                  Double.POSITIVE_INFINITY).create());
  }

  @Test
  void should_fail_if_actual_is_NaN_and_expected_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NaN).isCloseTo(ONE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(NaN, ONE, within(ONE), NaN).create());
  }

  @Test
  void should_fail_if_actual_is_POSITIVE_INFINITY_and_expected_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(POSITIVE_INFINITY).isCloseTo(ONE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(POSITIVE_INFINITY, ONE, within(ONE), POSITIVE_INFINITY).create());
  }

  @Test
  void should_fail_if_actual_is_NEGATIVE_INFINITY_and_expected_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NEGATIVE_INFINITY).isCloseTo(ONE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(NEGATIVE_INFINITY, ONE, within(ONE), POSITIVE_INFINITY).create());
  }

  @Test
  void should_fail_if_actual_is_POSITIVE_INFINITY_and_expected_is_NEGATIVE_INFINITY() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(POSITIVE_INFINITY).isCloseTo(NEGATIVE_INFINITY, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(POSITIVE_INFINITY, NEGATIVE_INFINITY, within(ONE),
                                                  POSITIVE_INFINITY).create());
  }

  @Test
  void should_fail_if_actual_is_NEGATIVE_INFINITY_and_expected_is_POSITIVE_INFINITY() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NEGATIVE_INFINITY).isCloseTo(POSITIVE_INFINITY, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(NEGATIVE_INFINITY, POSITIVE_INFINITY, within(ONE),
                                                  POSITIVE_INFINITY).create());
  }

  @Test
  void should_fail_if_actual_is_not_close_enough_to_expected_value_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6.0).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isCloseTo(EIGHT, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(6.0, 8.0, within(ONE), TWO).create());
  }

  @Test
  void should_fail_if_actual_is_not_strictly_close_enough_to_expected_value_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6.0).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isCloseTo(EIGHT, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(6.0, 8.0, byLessThan(ONE), TWO).create());
  }

  // the exact difference 0.99999999999999999 rounds to 1.0 as a double
  @Test
  void should_pass_if_exact_difference_is_less_than_given_strict_offset_even_if_it_rounds_to_it() {
    assertThat(1.0).isCloseTo(1.0E-17, byLessThan(1.0));
  }

  // the exact difference 12345.67890111111021098765434 rounds down to 12345.67890111111 as a double
  @Test
  void should_fail_if_exact_difference_is_greater_than_given_offset_even_if_it_rounds_to_it() {
    // GIVEN
    double actual = 12345.678901234567;
    double expected = 1.2345678901234566E-7;
    Offset<Double> offset = within(12345.67890111111);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(expected, offset));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(actual, expected, offset, 12345.67890111111).create());
  }

}
