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
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeBetween.shouldBeBetween;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/// @author William Delanoue
class FloatAssert_isBetween_Floats_Test {

  private static final Float ZERO = 0f;
  private static final Float ONE = 1f;
  private static final Float TWO = 2f;
  private static final Float TEN = 10f;
  private static final AbsValueComparator<Float> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_is_in_range() {
    assertThat(ONE).isBetween(ZERO, TEN);
  }

  @Test
  void should_pass_if_actual_is_equal_to_range_start() {
    assertThat(ONE).isBetween(ONE, TEN);
  }

  @Test
  void should_pass_if_actual_is_equal_to_range_end() {
    assertThat(ONE).isBetween(ZERO, ONE);
  }

  @ParameterizedTest
  @CsvSource({
      "3.4028235E38, 0.0f, Infinity",
      "Infinity, 0.0f, Infinity",
      "-Infinity, -Infinity, 0.0f",
      "1.4E-45, 0.0f, 1.4E-45",
      "-0.0f, -0.0f, 0.0f"
  })
  void should_pass_if_actual_is_in_range_at_float_limits(Float actual, Float start, Float end) {
    assertThat(actual).isBetween(start, end);
  }

  @Test
  void should_pass_if_actual_is_in_range_according_to_custom_comparison_strategy() {
    assertThat(-5f).usingComparator(ABS_VALUE_COMPARATOR).isBetween(ONE, TEN);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Float actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isBetween(ZERO, ONE));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_start_is_null() {
    // GIVEN
    Float start = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isBetween(start, ONE));
    // THEN
    then(exception).hasMessage("The start range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_end_is_null() {
    // GIVEN
    Float end = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isBetween(ZERO, end));
    // THEN
    then(exception).hasMessage("The end range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_actual_is_not_in_range_start() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isBetween(TWO, TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, TWO, TEN, true, true).create());
  }

  @Test
  void should_fail_if_actual_is_not_in_range_end() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isBetween(ZERO, ZERO));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, ZERO, ZERO, true, true).create());
  }

  @ParameterizedTest
  @CsvSource({
      "-0.0f, 0.0f, 1.0f",
      "NaN, 0.0f, 1.0f",
      "NaN, -Infinity, Infinity",
      "Infinity, 0.0f, 3.4028235E38"
  })
  void should_fail_if_actual_is_not_in_range_at_float_limits(Float actual, Float start, Float end) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, true, true).create());
  }

  @Test
  void should_fail_if_actual_is_not_in_range_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-1f).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isBetween(TWO, TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(-1f, TWO, TEN, true, true,
                                                    new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR)).create());
  }

}
