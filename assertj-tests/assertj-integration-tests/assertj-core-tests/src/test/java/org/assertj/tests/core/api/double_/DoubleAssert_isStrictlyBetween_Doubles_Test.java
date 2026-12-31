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
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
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
class DoubleAssert_isStrictlyBetween_Doubles_Test {

  private static final Double ZERO = 0.0;
  private static final Double ONE = 1.0;
  private static final Double TWO = 2.0;
  private static final Double TEN = 10.0;
  private static final AbsValueComparator<Double> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_is_in_range() {
    assertThat(ONE).isStrictlyBetween(ZERO, TEN);
  }

  @ParameterizedTest
  @CsvSource({
      "1.7976931348623157E308, 0.0, Infinity",
      "-1.7976931348623157E308, -Infinity, 0.0",
      "4.9E-324, 0.0, 1.0E-323",
      "-0.0, -4.9E-324, 0.0"
  })
  void should_pass_if_actual_is_in_range_at_double_limits(Double actual, Double start, Double end) {
    assertThat(actual).isStrictlyBetween(start, end);
  }

  @Test
  void should_pass_if_actual_is_in_range_according_to_custom_comparison_strategy() {
    assertThat(-5.0).usingComparator(ABS_VALUE_COMPARATOR).isStrictlyBetween(ONE, TEN);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Double actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isStrictlyBetween(ZERO, ONE));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_start_is_null() {
    // GIVEN
    Double start = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isStrictlyBetween(start, ONE));
    // THEN
    then(exception).hasMessage("The start range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_end_is_null() {
    // GIVEN
    Double end = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isStrictlyBetween(ZERO, end));
    // THEN
    then(exception).hasMessage("The end range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_end_is_equal_to_start() {
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(ONE).isStrictlyBetween(ZERO, ZERO));
    // THEN
    then(exception).hasMessage("The end value <0.0> must not be less than or equal to the start value <0.0>!");
  }

  @Test
  void should_fail_if_actual_is_equal_to_range_start() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isStrictlyBetween(ONE, TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, ONE, TEN, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_range_end() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isStrictlyBetween(ZERO, ONE));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, ZERO, ONE, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_not_in_range_start() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isStrictlyBetween(TWO, TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, TWO, TEN, false, false).create());
  }

  @ParameterizedTest
  @CsvSource({
      "Infinity, 0.0, Infinity",
      "-0.0, -0.0, 0.0",
      "0.0, -0.0, 0.0",
      "NaN, -Infinity, Infinity"
  })
  void should_fail_if_actual_is_not_in_range_at_double_limits(Double actual, Double start, Double end) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isStrictlyBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_range_start_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-1.0).usingComparator(ABS_VALUE_COMPARATOR)
                                                                    .isStrictlyBetween(ONE, TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(-1.0, ONE, TEN, false, false,
                                                    new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR)).create());
  }

}
