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
package org.assertj.tests.core.api.biginteger;

import static java.math.BigInteger.ONE;
import static java.math.BigInteger.TEN;
import static java.math.BigInteger.ZERO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.byLessThan;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.Offset.offset;
import static org.assertj.core.error.ShouldBeEqualWithinOffset.shouldBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigInteger;

import org.assertj.core.data.Offset;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BigIntegerAssert_isCloseTo_Test {

  private static final AbsValueComparator<BigInteger> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @ParameterizedTest
  @CsvSource({
      "5, 6, 2",
      "1, 1, 1",
      "1, 2, 10",
      // beyond the long range
      "18446744073709551616, 18446744073709551617, 2"
  })
  void should_pass_if_difference_is_less_than_given_offset(BigInteger actual, BigInteger expected, BigInteger offset) {
    assertThat(actual).isCloseTo(expected, offset(offset));
    assertThat(actual).isCloseTo(expected, within(offset));
    assertThat(actual).isCloseTo(expected, byLessThan(offset));
  }

  @ParameterizedTest
  @CsvSource({
      "1, 1, 0",
      "1, 0, 1",
      "-1, 0, 1",
      "-1, -1, 0",
      "-1, 1, 2",
      "0, 1, 1",
      // the difference does not fit in a long
      "-9223372036854775808, 9223372036854775807, 18446744073709551615",
      "9223372036854775808, 0, 9223372036854775808"
  })
  void should_pass_if_difference_is_equal_to_given_offset(BigInteger actual, BigInteger expected, BigInteger offset) {
    assertThat(actual).isCloseTo(expected, within(offset));
  }

  @Test
  void should_pass_if_difference_is_less_than_given_offset_whatever_custom_comparison_strategy_is() {
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isCloseTo(ONE, within(ONE));
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isCloseTo(BigInteger.TWO, within(TEN));
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isCloseTo(BigInteger.TWO, byLessThan(TEN));
  }

  @Test
  void should_pass_if_difference_is_equal_to_given_offset_whatever_custom_comparison_strategy_is() {
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isCloseTo(ONE, within(ZERO));
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isCloseTo(ZERO, within(ONE));
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isCloseTo(BigInteger.TWO, within(ONE));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigInteger actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(ONE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    BigInteger actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isCloseTo(ONE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_expected_value_is_null() {
    // GIVEN
    BigInteger expected = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isCloseTo(expected, within(ONE)));
    // THEN
    then(exception).hasMessage("The given number should not be null");
  }

  @Test
  void should_fail_if_expected_value_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    BigInteger expected = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(BigInteger.TWO).usingComparator(ABS_VALUE_COMPARATOR)
                                                                              .isCloseTo(expected, offset(ONE)));
    // THEN
    then(exception).hasMessage("The given number should not be null");
  }

  @Test
  void should_fail_if_offset_is_null() {
    // GIVEN
    Offset<BigInteger> offset = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isCloseTo(ZERO, offset));
    // THEN
    then(exception).hasMessage("The given offset should not be null");
  }

  @Test
  void should_fail_if_offset_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Offset<BigInteger> offset = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isCloseTo(BigInteger.TWO, offset));
    // THEN
    then(exception).hasMessage("The given offset should not be null");
  }

  @ParameterizedTest
  @CsvSource({
      "1, 10, 1",
      // the difference does not fit in a long
      "0, 18446744073709551616, 18446744073709551615"
  })
  void should_fail_if_actual_is_not_close_enough_to_expected(BigInteger actual, BigInteger expected, BigInteger offset) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(expected, within(offset)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(actual, expected, within(offset),
                                                  actual.subtract(expected).abs()).create());
  }

  @Test
  void should_fail_if_actual_is_not_close_enough_to_expected_with_a_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isCloseTo(TEN, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(ONE, TEN, byLessThan(ONE), new BigInteger("9")).create());
  }

  @ParameterizedTest
  @CsvSource({
      "1, 0, 1",
      "-1, 0, 1",
      "0, -1, 1",
      "-1, 1, 2",
      "0, 1, 1",
      "2, 1, 1"
  })
  void should_fail_if_difference_is_equal_to_the_given_strict_offset(BigInteger actual, BigInteger expected,
                                                                     BigInteger offset) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(expected, byLessThan(offset)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(actual, expected, byLessThan(offset), offset).create());
  }

  @Test
  void should_fail_if_actual_is_not_close_enough_to_expected_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isCloseTo(TEN, offset(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(ONE, TEN, offset(ONE), new BigInteger("9")).create());
  }

  @Test
  void should_fail_if_actual_is_not_strictly_close_enough_to_expected_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isCloseTo(TEN, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(ONE, TEN, byLessThan(ONE), new BigInteger("9")).create());
  }

  @Test
  void should_fail_if_actual_is_only_equal_to_expected_according_to_custom_comparison_strategy() {
    // GIVEN
    BigInteger actual = ONE.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isCloseTo(ONE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(actual, ONE, within(ONE), BigInteger.TWO).create());
  }

}
