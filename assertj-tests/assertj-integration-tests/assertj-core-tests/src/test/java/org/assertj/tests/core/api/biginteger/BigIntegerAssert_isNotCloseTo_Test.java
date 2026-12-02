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
import static org.assertj.core.error.ShouldNotBeEqualWithinOffset.shouldNotBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigInteger;

import org.assertj.core.data.Offset;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BigIntegerAssert_isNotCloseTo_Test {

  private static final AbsValueComparator<BigInteger> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final BigInteger FIVE = new BigInteger("5");

  @ParameterizedTest
  @CsvSource({
      "10, 1, 1",
      // the difference does not fit in a long
      "18446744073709551616, 0, 9223372036854775807"
  })
  void should_pass_if_difference_is_greater_than_offset(BigInteger actual, BigInteger other, BigInteger offset) {
    assertThat(actual).isNotCloseTo(other, within(offset));
    assertThat(actual).isNotCloseTo(other, offset(offset));
    assertThat(actual).isNotCloseTo(other, byLessThan(offset));
  }

  @ParameterizedTest
  @CsvSource({
      "1, 0, 1",
      "-1, 0, 1",
      "1, -1, 2",
      "-1, 1, 2"
  })
  void should_pass_if_difference_is_equal_to_strict_offset(BigInteger actual, BigInteger other, BigInteger offset) {
    assertThat(actual).isNotCloseTo(other, byLessThan(offset));
  }

  @Test
  void should_pass_if_difference_is_greater_than_offset_whatever_custom_comparison_strategy_is() {
    assertThat(TEN).usingComparator(ABS_VALUE_COMPARATOR).isNotCloseTo(ONE, byLessThan(ONE));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigInteger actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(ONE, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    BigInteger actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isNotCloseTo(ONE, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_expected_value_is_null() {
    // GIVEN
    BigInteger other = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isNotCloseTo(other, byLessThan(ONE)));
    // THEN
    then(exception).hasMessage("The given number should not be null");
  }

  @Test
  void should_fail_if_offset_is_null() {
    // GIVEN
    Offset<BigInteger> offset = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isNotCloseTo(ZERO, offset));
    // THEN
    then(exception).hasMessage("The given offset should not be null");
  }

  @Test
  void should_fail_if_difference_is_less_than_given_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isNotCloseTo(FIVE, within(TEN)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, FIVE, within(TEN), FIVE.subtract(ONE)).create());
  }

  @Test
  void should_fail_if_difference_is_less_than_given_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isNotCloseTo(FIVE, byLessThan(TEN)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, FIVE, byLessThan(TEN), FIVE.subtract(ONE)).create());
  }

  @ParameterizedTest
  @CsvSource({
      "1, 1, 0",
      "1, 0, 1",
      "-1, 0, 1",
      "-1, -1, 0",
      "-1, 1, 2",
      "0, 1, 1"
  })
  void should_fail_if_difference_is_equal_to_given_offset(BigInteger actual, BigInteger other, BigInteger offset) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(other, within(offset)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other, within(offset), actual.subtract(other).abs()).create());
  }

  @Test
  void should_fail_if_difference_is_less_than_given_offset_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isNotCloseTo(FIVE, within(TEN)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, FIVE, within(TEN), FIVE.subtract(ONE)).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(FIVE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                    .isNotCloseTo(FIVE, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(FIVE, FIVE, byLessThan(ONE), ZERO).create());
  }

}
