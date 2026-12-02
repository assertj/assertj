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
import static org.assertj.core.error.ShouldNotBeEqualWithinOffset.shouldNotBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.data.Offset;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/// @author Sára Juhošová
class FloatAssert_isNotCloseTo_float_Test {

  private static final Float ZERO = 0f;
  private static final Float NEGATIVE_ZERO = -0.0f;
  private static final Float ONE = 1f;
  private static final Float TWO = 2f;
  private static final Float THREE = 3f;
  private static final Float TEN = 10f;
  private static final Float MIN_VALUE = Float.MIN_VALUE;
  private static final Float MINUS_MIN_VALUE = -Float.MIN_VALUE;
  private static final Float MAX_VALUE = Float.MAX_VALUE;
  private static final Float MINUS_MAX_VALUE = -Float.MAX_VALUE;
  private static final Float NaN = Float.NaN;
  private static final Float POSITIVE_INFINITY = Float.POSITIVE_INFINITY;
  private static final Float NEGATIVE_INFINITY = Float.NEGATIVE_INFINITY;
  private static final AbsValueComparator<Float> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_difference_is_more_than_given_offset() {
    assertThat(ONE).isNotCloseTo(THREE, byLessThan(ONE));
    assertThat(ONE).isNotCloseTo(THREE, within(ONE));
    assertThat(ONE).isNotCloseTo(TEN, byLessThan(TWO));
    assertThat(ONE).isNotCloseTo(TEN, within(TWO));
  }

  @Test
  void should_pass_if_difference_is_equal_to_the_given_strict_offset() {
    assertThat(ONE).isNotCloseTo(TWO, byLessThan(ONE));
    assertThat(TWO).isNotCloseTo(ONE, byLessThan(ONE));
  }

  @Test
  void should_pass_if_difference_is_more_than_given_offset_whatever_custom_comparison_strategy_is() {
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isNotCloseTo(THREE, within(ONE));
    assertThat(-1f).usingComparator(ABS_VALUE_COMPARATOR).isNotCloseTo(ONE, within(ONE));
  }

  @Test
  void should_pass_if_difference_is_more_than_the_smallest_float_offset() {
    assertThat(MIN_VALUE).isNotCloseTo(MINUS_MIN_VALUE, within(MIN_VALUE));
  }

  @Test
  void should_pass_if_difference_is_equal_to_the_smallest_float_strict_offset() {
    assertThat(MIN_VALUE).isNotCloseTo(ZERO, byLessThan(MIN_VALUE));
  }

  @Test
  void should_pass_if_difference_overflows_the_float_range() {
    assertThat(MAX_VALUE).isNotCloseTo(MINUS_MAX_VALUE, within(MAX_VALUE));
  }

  @Test
  void should_pass_if_actual_is_NaN_and_expected_is_not() {
    assertThat(NaN).isNotCloseTo(ONE, byLessThan(ONE));
    assertThat(NaN).isNotCloseTo(ONE, within(ONE));
  }

  @Test
  void should_pass_if_actual_is_POSITIVE_INFINITY_and_expected_is_not() {
    assertThat(POSITIVE_INFINITY).isNotCloseTo(ONE, byLessThan(ONE));
    assertThat(POSITIVE_INFINITY).isNotCloseTo(ONE, within(ONE));
  }

  @Test
  void should_pass_if_actual_is_POSITIVE_INFINITY_and_expected_is_NEGATIVE_INFINITY() {
    assertThat(POSITIVE_INFINITY).isNotCloseTo(NEGATIVE_INFINITY, byLessThan(ONE));
    assertThat(POSITIVE_INFINITY).isNotCloseTo(NEGATIVE_INFINITY, within(ONE));
  }

  @Test
  void should_pass_if_actual_is_NEGATIVE_INFINITY_and_expected_is_not() {
    assertThat(NEGATIVE_INFINITY).isNotCloseTo(ONE, byLessThan(ONE));
    assertThat(NEGATIVE_INFINITY).isNotCloseTo(ONE, within(ONE));
  }

  @Test
  void should_pass_if_actual_is_NEGATIVE_INFINITY_and_expected_is_POSITIVE_INFINITY() {
    assertThat(NEGATIVE_INFINITY).isNotCloseTo(POSITIVE_INFINITY, byLessThan(ONE));
    assertThat(NEGATIVE_INFINITY).isNotCloseTo(POSITIVE_INFINITY, within(ONE));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Float actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(ONE, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_expected_value_is_null() {
    // GIVEN
    Float other = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isNotCloseTo(other, byLessThan(ONE)));
    // THEN
    then(exception).hasMessage("The given number should not be null");
  }

  @Test
  void should_fail_if_offset_is_null() {
    // GIVEN
    Offset<Float> offset = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isNotCloseTo(ZERO, offset));
    // THEN
    then(exception).hasMessage("The given offset should not be null");
  }

  @ParameterizedTest
  @CsvSource({
      "1.0, 1.0, 0.0",
      "1.0, 0.0, 1.0",
      "1.0, 2.0, 1.0"
  })
  void should_fail_if_difference_is_equal_to_given_offset(Float actual, Float other, Float offset) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotCloseTo(other, within(offset)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other, within(offset), Math.abs(actual - other)).create());
  }

  @Test
  void should_fail_if_actual_is_too_close_to_expected_value() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isNotCloseTo(TWO, within(TEN)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, TWO, within(TEN), TWO - ONE).create());
  }

  @Test
  void should_fail_if_actual_is_too_close_to_expected_value_with_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isNotCloseTo(TWO, byLessThan(TEN)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, TWO, byLessThan(TEN), TWO - ONE).create());
  }

  @Test
  void should_fail_if_actual_is_too_close_to_expected_value_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isNotCloseTo(TWO, within(TEN)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, TWO, within(TEN), TWO - ONE).create());
  }

  @Test
  void should_fail_if_actual_is_zero_and_expected_is_negative_zero() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ZERO).isNotCloseTo(NEGATIVE_ZERO, within(ZERO)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ZERO, NEGATIVE_ZERO, within(ZERO), ZERO).create());
  }

  @Test
  void should_fail_if_difference_is_equal_to_the_smallest_float_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(MIN_VALUE).isNotCloseTo(ZERO, within(MIN_VALUE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(MIN_VALUE, ZERO, within(MIN_VALUE), MIN_VALUE).create());
  }

  @Test
  void should_fail_if_actual_and_expected_are_NaN() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NaN).isNotCloseTo(NaN, within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(NaN, NaN, within(ONE), NaN).create());
  }

  @Test
  void should_fail_if_actual_and_expected_are_POSITIVE_INFINITY() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(POSITIVE_INFINITY).isNotCloseTo(POSITIVE_INFINITY,
                                                                                               within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(POSITIVE_INFINITY, POSITIVE_INFINITY, within(ONE), NaN).create());
  }

  @Test
  void should_fail_if_actual_and_expected_are_NEGATIVE_INFINITY() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NEGATIVE_INFINITY).isNotCloseTo(NEGATIVE_INFINITY,
                                                                                               within(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(NEGATIVE_INFINITY, NEGATIVE_INFINITY, within(ONE), NaN).create());
  }

  @Disabled("isNotCloseTo passes for NaN and NaN with a strict offset while isCloseTo also passes for them")
  @Test
  void should_fail_if_actual_and_expected_are_NaN_with_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NaN).isNotCloseTo(NaN, byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(NaN, NaN, byLessThan(ONE), NaN).create());
  }

  @Disabled("isNotCloseTo passes for two POSITIVE_INFINITY with a strict offset while isCloseTo also passes for them")
  @Test
  void should_fail_if_actual_and_expected_are_POSITIVE_INFINITY_with_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(POSITIVE_INFINITY).isNotCloseTo(POSITIVE_INFINITY,
                                                                                               byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(POSITIVE_INFINITY, POSITIVE_INFINITY, byLessThan(ONE), NaN).create());
  }

  @Disabled("isNotCloseTo passes for two NEGATIVE_INFINITY with a strict offset while isCloseTo also passes for them")
  @Test
  void should_fail_if_actual_and_expected_are_NEGATIVE_INFINITY_with_strict_offset() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NEGATIVE_INFINITY).isNotCloseTo(NEGATIVE_INFINITY,
                                                                                               byLessThan(ONE)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(NEGATIVE_INFINITY, NEGATIVE_INFINITY, byLessThan(ONE), NaN).create());
  }

}
