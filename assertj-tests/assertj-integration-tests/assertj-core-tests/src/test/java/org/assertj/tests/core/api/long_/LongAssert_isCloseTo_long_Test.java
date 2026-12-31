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
package org.assertj.tests.core.api.long_;

import static java.lang.Math.abs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.byLessThan;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeEqualWithinOffset.shouldBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigInteger;

import org.assertj.core.data.Offset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LongAssert_isCloseTo_long_Test {

  private static final Long ZERO = 0L;
  private static final Long ONE = 1L;

  @ParameterizedTest
  @CsvSource({
      "1, 1, 1",
      "1, 2, 10",
      "-2, 0, 3",
      "-1, 1, 3",
      "0, 2, 5"
  })
  void should_pass_if_difference_is_less_than_given_offset(Long actual, Long expected, Long offset) {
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
      "1, 3, 2",
      "3, 1, 2",
      "-2, 0, 2",
      "0, 2, 2",
      "0, 9223372036854775807, 9223372036854775807",
      "9223372036854775807, 9223372036854775807, 0",
      "-9223372036854775808, -9223372036854775808, 0"
  })
  void should_pass_if_difference_is_equal_to_given_offset(Long actual, Long expected, Long offset) {
    assertThat(actual).isCloseTo(expected, within(offset));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Long actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(ONE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_expected_value_is_null() {
    // GIVEN
    Long expected = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isCloseTo(expected, within(ONE)));
    // THEN
    then(exception).hasMessage("The given number should not be null");
  }

  @Test
  void should_fail_if_offset_is_null() {
    // GIVEN
    Offset<Long> offset = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isCloseTo(ZERO, offset));
    // THEN
    then(exception).hasMessage("The given offset should not be null");
  }

  @ParameterizedTest
  @CsvSource({
      "1, 3, 1",
      "3, 1, 1",
      "-2, 0, 1",
      "-1, 1, 1",
      "0, 2, 1"
  })
  void should_fail_if_actual_is_not_close_enough_to_expected(Long actual, Long expected, Long offset) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(expected, within(offset)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(actual, expected, within(offset), abs(actual - expected)).create());
  }

  @ParameterizedTest
  @CsvSource({
      "1, 2, 1",
      "3, 2, 1",
      "-2, -1, 1",
      "-1, 1, 2",
      "0, 2, 2"
  })
  void should_fail_if_difference_is_equal_to_the_given_strict_offset(Long actual, Long expected, Long offset) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(expected, byLessThan(offset)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(actual, expected, byLessThan(offset),
                                                  abs(actual - expected)).create());
  }

  @Test
  void should_fail_if_difference_overflows_long() {
    // GIVEN
    Long actual = Long.MAX_VALUE;
    Long expected = Long.MIN_VALUE;
    Long offset = 1L;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(expected, within(offset)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(actual, expected, within(offset),
                                                  new BigInteger("18446744073709551615")).create());
  }

}
