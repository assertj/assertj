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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/// @author Alex Ruiz
/// @author Joel Costigliola
class FloatAssert_isEqualTo_primitive_float_Test {

  private static final AbsValueComparator<Float> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @ParameterizedTest
  @CsvSource({
      "1.0f, 1.0f",
      "0.0f, 0.0f",
      "0.0f, -0.0f",
      "-0.0f, 0.0f",
      "Infinity, Infinity",
      "-Infinity, -Infinity"
  })
  void should_pass_using_primitive_comparison(float actual, float expected) {
    assertThat(actual).isEqualTo(expected);
  }

  @Test
  void should_pass_if_boxed_actual_is_equal_to_expected() {
    assertThat(Float.valueOf(8f)).isEqualTo(8f);
  }

  @Test
  void should_pass_if_floats_are_equal_according_to_custom_comparison_strategy() {
    assertThat(-8f).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo(8f);
  }

  @Test
  void should_honor_user_specified_comparator() {
    assertThat(-1.0f).usingComparator(alwaysEqual()).isEqualTo(1.0f);
  }

  @Disabled("a null actual fails with a NullPointerException instead of an 'actual is null' AssertionError")
  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Float actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEqualTo(8f));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Float actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo(8f));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @CsvSource({
      "6.0f, 7.0f",
      "NaN, 1.0f",
      "1.0f, NaN",
      "Infinity, -Infinity",
      "3.4028235E38, Infinity"
  })
  void should_fail_if_floats_are_not_equal(float actual, float expected) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEqualTo(expected));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), actual, expected));
  }

  @Test
  void should_fail_with_clear_error_message_when_both_floats_are_NaN() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(Float.NaN).isEqualTo(Float.NaN));
    // THEN
    then(assertionError).hasMessage("Actual and expected values were compared with == because expected was a primitive float, the assertion failed as both were Float.NaN and Float.NaN != Float.NaN (as per Float#equals javadoc)");
  }

  @Test
  void should_fail_if_floats_are_not_equal_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6f).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo(-8f));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), 6f, -8f, ABS_VALUE_COMPARISON_STRATEGY));
  }

}
