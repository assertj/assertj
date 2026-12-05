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
package org.assertj.tests.core.api.integer_;

import static java.lang.Math.abs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.byLessThan;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeEqualWithinOffset.shouldNotBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.data.Offset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/// @author Chris Arnott
class IntegerAssert_isNotCloseTo_integer_Test {

  private static final Integer ZERO = 0;
  private static final Integer ONE = 1;

  @ParameterizedTest
  @CsvSource({
      "1, 3, 1",
      "-1, -3, 1",
      "1, -2, 2",
      "-1, 2, 2"
  })
  void should_pass_if_difference_is_greater_than_offset(Integer actual, Integer other, Integer offset) {
    assertThat(actual).isNotCloseTo(other, byLessThan(offset));
    assertThat(actual).isNotCloseTo(other, within(offset));
  }

  @ParameterizedTest
  @CsvSource({
      "1, 0, 1",
      "1, 2, 1",
      "-1, 0, 1",
      "1, -1, 2",
      "-1, 1, 2"
  })
  void should_pass_if_difference_is_equal_to_strict_offset(Integer actual, Integer other, Integer offset) {
    assertThat(actual).isNotCloseTo(other, byLessThan(offset));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Integer actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(ONE, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_expected_value_is_null() {
    // GIVEN
    Integer other = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isNotCloseTo(other, byLessThan(ONE)));
    // THEN
    then(exception).hasMessage("The given number should not be null");
  }

  @Test
  void should_fail_if_offset_is_null() {
    // GIVEN
    Offset<Integer> offset = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isNotCloseTo(ZERO, offset));
    // THEN
    then(exception).hasMessage("The given offset should not be null");
  }

  @ParameterizedTest
  @CsvSource({
      "1, 2, 10",
      "1, 2, 2",
      "1, 0, 2",
      "0, 1, 2"
  })
  void should_fail_if_actual_is_too_close_to_the_other_value_with_strict_offset(Integer actual, Integer other, Integer offset) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(other, byLessThan(offset)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other, byLessThan(offset), abs(actual - other)).create());
  }

  @ParameterizedTest
  @CsvSource({
      "1, 1, 0",
      "1, 0, 1",
      "1, 2, 1"
  })
  void should_fail_if_difference_is_equal_to_given_offset(Integer actual, Integer other, Integer offset) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(other, within(offset)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other, within(offset), abs(actual - other)).create());
  }

  @Test
  void should_pass_if_difference_overflows_int() {
    assertThat(Integer.MAX_VALUE).isNotCloseTo(Integer.MIN_VALUE, within(1));
    assertThat(Integer.MAX_VALUE).isNotCloseTo(Integer.MIN_VALUE, byLessThan(1));
  }

}
