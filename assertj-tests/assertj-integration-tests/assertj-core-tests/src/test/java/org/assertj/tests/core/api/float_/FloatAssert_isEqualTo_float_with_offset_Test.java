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
import static org.assertj.core.api.Assertions.byLessThan;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeEqualWithinOffset.shouldBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.data.Offset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/// @author Alex Ruiz
class FloatAssert_isEqualTo_float_with_offset_Test {

  private static final Float ONE = 1f;
  private static final Float TWO = 2f;
  private static final Float EIGHT = 8f;
  private static final Float NaN = Float.NaN;
  private static final Float POSITIVE_INFINITY = Float.POSITIVE_INFINITY;

  @ParameterizedTest
  @CsvSource({
      "1.0f, 1.0f, 0.0f",
      "6.0f, 8.0f, 2.0f",
      "8.0f, 6.0f, 5.0f",
      "1.0f, 1.1, 0.1",
      "0.0f, -0.0f, 0.0f",
      "NaN, NaN, 1.0f",
      "Infinity, Infinity, 1.0f"
  })
  void should_pass_if_difference_is_less_than_or_equal_to_given_offset(Float actual, Float expected, Float offset) {
    assertThat(actual).isEqualTo(expected, within(offset));
  }

  @Test
  void should_pass_if_difference_is_less_than_given_strict_offset() {
    assertThat(6f).isEqualTo(EIGHT, byLessThan(5f));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Float actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEqualTo(EIGHT, within(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_offset_is_null() {
    // GIVEN
    Offset<Float> offset = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(6f).isEqualTo(EIGHT, offset));
    // THEN
    then(exception).hasMessage("The given offset should not be null");
  }

  @Test
  void should_fail_if_difference_is_greater_than_given_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6f).isEqualTo(EIGHT, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(6f, EIGHT, within(ONE), TWO).create());
  }

  @Test
  void should_fail_if_difference_is_equal_to_given_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6f).isEqualTo(EIGHT, byLessThan(TWO)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(6f, EIGHT, byLessThan(TWO), TWO).create());
  }

  @Test
  void should_fail_if_actual_is_NaN_and_expected_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NaN).isEqualTo(ONE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(NaN, ONE, within(ONE), NaN).create());
  }

  @Test
  void should_fail_if_actual_is_POSITIVE_INFINITY_and_expected_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(POSITIVE_INFINITY).isEqualTo(ONE, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqual(POSITIVE_INFINITY, ONE, within(ONE), POSITIVE_INFINITY).create());
  }

  @Test
  void should_fail_if_expected_value_is_null() {
    // GIVEN
    Float expected = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(6f).isEqualTo(expected, within(ONE)));
    // THEN
    then(exception).hasMessage("The given number should not be null");
  }

}
