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
import static org.assertj.core.api.Assertions.byLessThan;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.Offset.offset;
import static org.assertj.core.error.ShouldNotBeEqualWithinOffset.shouldNotBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.assertj.core.data.Offset;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/// @author Chris Arnott
class BigDecimalAssert_isNotCloseTo_Test {

  private static final AbsValueComparator<BigDecimal> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final BigDecimal FIVE = new BigDecimal("5");
  private static final BigDecimal FIVE_DOT_ONE = new BigDecimal("5.1");

  @Test
  void should_pass_if_difference_is_greater_than_offset() {
    assertThat(TEN).isNotCloseTo(ONE, byLessThan(ONE));
    assertThat(TEN).isNotCloseTo(ONE, within(ONE));
    assertThat(TEN).isNotCloseTo(ONE, offset(ONE));
  }

  @Test
  void should_pass_if_difference_is_below_the_double_precision_but_greater_than_offset() {
    assertThat(new BigDecimal("1.00000000000000000001")).isNotCloseTo(new BigDecimal("1.00000000000000000003"),
                                                                      within(new BigDecimal("0.00000000000000000001")));
  }

  @ParameterizedTest
  @CsvSource({
      "1.0, 0.0, 1.0",
      "-1.0, 0.0, 1.0",
      "-1.0, 1.0, 2.0",
      "0.0, 0.000000000000000000000001, 0.000000000000000000000001"
  })
  void should_pass_if_difference_is_equal_to_strict_offset(BigDecimal actual, BigDecimal other, BigDecimal offset) {
    assertThat(actual).isNotCloseTo(other, byLessThan(offset));
  }

  @Test
  void should_pass_if_difference_is_greater_than_offset_whatever_custom_comparison_strategy_is() {
    assertThat(TEN).usingComparator(ABS_VALUE_COMPARATOR).isNotCloseTo(ONE, byLessThan(ONE));
  }

  @ParameterizedTest
  @CsvSource({
      "1.0, 0.0, 1.0",
      "-1.0, 0.0, 1.0",
      "-1.0, 1.0, 2.0",
      "0.0, 0.000000000000000000000001, 0.000000000000000000000001"
  })
  void should_pass_if_difference_is_equal_to_strict_offset_whatever_custom_comparison_strategy_is(BigDecimal actual,
                                                                                                  BigDecimal other,
                                                                                                  BigDecimal offset) {
    assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR).isNotCloseTo(other, byLessThan(offset));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(ONE, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isNotCloseTo(ONE, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_expected_value_is_null() {
    // GIVEN
    BigDecimal other = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isNotCloseTo(other, byLessThan(ONE)));
    // THEN
    then(exception).hasMessage("The given number should not be null");
  }

  @Test
  void should_fail_if_offset_is_null() {
    // GIVEN
    Offset<BigDecimal> offset = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isNotCloseTo(ZERO, offset));
    // THEN
    then(exception).hasMessage("The given offset should not be null");
  }

  @Test
  void should_fail_if_difference_is_less_than_given_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(FIVE_DOT_ONE).isNotCloseTo(FIVE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(FIVE_DOT_ONE, FIVE, within(ONE), FIVE_DOT_ONE.subtract(FIVE)).create());
  }

  @Test
  void should_fail_if_difference_is_less_than_given_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(FIVE_DOT_ONE).isNotCloseTo(FIVE, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(FIVE_DOT_ONE, FIVE, byLessThan(ONE),
                                                     FIVE_DOT_ONE.subtract(FIVE)).create());
  }

  @ParameterizedTest
  @CsvSource({
      "1.0, 1.0, 0.0",
      "1.0, 0.0, 1.0",
      "-1.0, 0.0, 1.0",
      "-1.0, -1.0, 0.0",
      "-1.0, 1.0, 2.0",
      "0.0, 0.000000000000000000000001, 0.000000000000000000000001",
      "-0.000000000000000000000001, -0.000000000000000000000001, 0.0"
  })
  void should_fail_if_difference_is_equal_to_given_offset(BigDecimal actual, BigDecimal other, BigDecimal offset) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(other, within(offset)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other, within(offset), actual.subtract(other).abs()).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_by_comparison_with_a_strict_offset() {
    // GIVEN
    BigDecimal actual = new BigDecimal("1.0");
    BigDecimal other = new BigDecimal("1.00");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(other, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other, byLessThan(ONE), actual.subtract(other).abs()).create());
  }

  @Test
  void should_fail_if_difference_is_less_than_given_offset_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(FIVE_DOT_ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                            .isNotCloseTo(FIVE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(FIVE_DOT_ONE, FIVE, within(ONE), FIVE_DOT_ONE.subtract(FIVE)).create());
  }

  @Test
  void should_fail_if_difference_is_less_than_given_strict_offset_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(FIVE_DOT_ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                            .isNotCloseTo(FIVE, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(FIVE_DOT_ONE, FIVE, byLessThan(ONE),
                                                     FIVE_DOT_ONE.subtract(FIVE)).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_by_comparison_whatever_custom_comparison_strategy_is() {
    // GIVEN
    BigDecimal fiveDotZero = new BigDecimal("5.0");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(fiveDotZero).usingComparator(ABS_VALUE_COMPARATOR)
                                                                           .isNotCloseTo(FIVE, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(fiveDotZero, FIVE, byLessThan(ONE), fiveDotZero.subtract(FIVE)).create());
  }

}
