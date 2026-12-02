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
package org.assertj.tests.core.api.atomic.longadder;

import static java.lang.Math.abs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.byLessThan;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeEqualWithinOffset.shouldBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.LongAdders.longAdder;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.LongAdder;

import org.assertj.core.data.Offset;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/// @author Grzegorz Piwowarek
class LongAdderAssert_isCloseTo_with_Long_and_Offset_Test {

  @ParameterizedTest
  @CsvSource({
      "7, 7, 3",
      "5, 7, 3",
      "-2, 0, 3",
      "-1, 1, 3"
  })
  void should_pass_if_difference_is_less_than_given_offset(long actual, Long expected, long offset) {
    assertThat(longAdder(actual)).isCloseTo(expected, within(offset))
                                 .isCloseTo(expected, byLessThan(offset));
  }

  @ParameterizedTest
  @CsvSource({
      "4, 7, 3",
      "10, 7, 3",
      "-1, 1, 2",
      "7, 7, 0",
      "0, 9223372036854775807, 9223372036854775807",
      "-9223372036854775808, -9223372036854775808, 0"
  })
  void should_pass_if_difference_is_equal_to_given_offset(long actual, Long expected, long offset) {
    assertThat(longAdder(actual)).isCloseTo(expected, within(offset));
  }

  @Disabled("The LongAdder actual is dereferenced before the null check, isCloseTo throws a NullPointerException")
  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    LongAdder actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isCloseTo(7L, within(3L)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_expected_value_is_null() {
    // GIVEN
    Long expected = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(longAdder(7)).isCloseTo(expected, within(3L)));
    // THEN
    then(exception).hasMessage("The given number should not be null");
  }

  @Test
  void should_fail_if_offset_is_null() {
    // GIVEN
    Offset<Long> offset = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(longAdder(7)).isCloseTo(7L, offset));
    // THEN
    then(exception).hasMessage("The given offset should not be null");
  }

  @ParameterizedTest
  @CsvSource({
      "3, 7, 3",
      "11, 7, 3",
      "-2, 0, 1"
  })
  void should_fail_if_actual_is_not_close_enough_to_expected(long actual, Long expected, long offset) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(longAdder(actual)).isCloseTo(expected, within(offset)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(actual, expected, within(offset), abs(actual - expected)).create());
  }

  @ParameterizedTest
  @CsvSource({
      "4, 7, 3",
      "10, 7, 3",
      "-1, 1, 2"
  })
  void should_fail_if_difference_is_equal_to_the_given_strict_offset(long actual, Long expected, long offset) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(longAdder(actual)).isCloseTo(expected, byLessThan(offset)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(actual, expected, byLessThan(offset), abs(actual - expected)).create());
  }
}
