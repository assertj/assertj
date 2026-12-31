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
import static java.math.BigDecimal.TWO;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.byLessThan;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.Offset.offset;
import static org.assertj.core.error.ShouldBeEqualWithinOffset.shouldBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.assertj.core.data.Offset;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/// @author Joel Costigliola
class BigDecimalAssert_isCloseTo_Test {

  private static final AbsValueComparator<BigDecimal> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final BigDecimal NINE = new BigDecimal("9");

  @ParameterizedTest
  @CsvSource({
      "1, 1, 1",
      "1, 2, 10",
      "5.0, 6.00, 2",
      // the difference is below the double precision
      "1.00000000000000000001, 1.00000000000000000002, 0.00000000000000000002"
  })
  void should_pass_if_difference_is_less_than_given_offset(BigDecimal actual, BigDecimal expected, BigDecimal offset) {
    assertThat(actual).isCloseTo(expected, offset(offset));
    assertThat(actual).isCloseTo(expected, within(offset));
    assertThat(actual).isCloseTo(expected, byLessThan(offset));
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
  void should_pass_if_difference_is_equal_to_given_offset(BigDecimal actual, BigDecimal expected, BigDecimal offset) {
    assertThat(actual).isCloseTo(expected, offset(offset));
  }

  @Test
  void should_pass_if_actual_is_equal_to_expected_by_comparison_with_a_zero_offset() {
    assertThat(new BigDecimal("1.0")).isCloseTo(new BigDecimal("1.00"), within(ZERO));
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
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(ONE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isCloseTo(ONE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_expected_value_is_null() {
    // GIVEN
    BigDecimal expected = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(new BigDecimal("6.0")).isCloseTo(expected, offset(ONE)));
    // THEN
    then(exception).hasMessage("The given number should not be null");
  }

  @Test
  void should_fail_if_expected_value_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    BigDecimal expected = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(TWO).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isCloseTo(expected, offset(ONE)));
    // THEN
    then(exception).hasMessage("The given number should not be null");
  }

  @Test
  void should_fail_if_offset_is_null() {
    // GIVEN
    Offset<BigDecimal> offset = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isCloseTo(ZERO, offset));
    // THEN
    then(exception).hasMessage("The given offset should not be null");
  }

  @Test
  void should_fail_if_offset_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Offset<BigDecimal> offset = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isCloseTo(TWO, offset));
    // THEN
    then(exception).hasMessage("The given offset should not be null");
  }

  @Test
  void should_fail_if_actual_is_not_close_enough_to_expected() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isCloseTo(TEN, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(ONE, TEN, within(ONE), NINE).create());
  }

  @Test
  void should_fail_if_actual_is_not_close_enough_to_expected_with_a_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isCloseTo(TEN, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(ONE, TEN, byLessThan(ONE), NINE).create());
  }

  @Test
  void should_fail_if_difference_is_equal_to_the_given_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(TWO).isCloseTo(ONE, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(TWO, ONE, byLessThan(ONE), ONE).create());
  }

  @Test
  void should_fail_if_difference_is_below_the_double_precision_but_greater_than_offset() {
    // GIVEN
    BigDecimal actual = new BigDecimal("1.00000000000000000001");
    BigDecimal expected = new BigDecimal("1.00000000000000000003");
    BigDecimal offset = new BigDecimal("0.00000000000000000001");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(expected, within(offset)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(actual, expected, within(offset),
                                                  new BigDecimal("0.00000000000000000002")).create());
  }

  @Test
  void should_fail_if_actual_is_not_close_enough_to_expected_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isCloseTo(TEN, offset(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(ONE, TEN, offset(ONE), NINE).create());
  }

  @Test
  void should_fail_if_actual_is_not_strictly_close_enough_to_expected_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isCloseTo(TEN, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(ONE, TEN, byLessThan(ONE), NINE).create());
  }

  @Test
  void should_fail_if_actual_is_only_equal_to_expected_according_to_custom_comparison_strategy() {
    // GIVEN
    BigDecimal actual = ONE.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isCloseTo(ONE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(actual, ONE, within(ONE), TWO).create());
  }

}
