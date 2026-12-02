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
import static org.assertj.core.error.ShouldBeGreaterOrEqual.shouldBeGreaterOrEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/// @author Alex Ruiz
/// @author Joel Costigliola
class FloatAssert_isGreaterThanOrEqualTo_primitive_float_Test {

  private static final AbsValueComparator<Float> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @ParameterizedTest(name = "verify {0} >= {1} assertion succeeds")
  @CsvSource({
      "8.0f, 6.0f",
      "6.0f, 6.0f",
      "1.0f, 1.0f",
      "0.0f, -0.0f",
      "-0.0f, 0.0f",
      "1.0f, 0.0f",
      "Infinity, 3.4028235E38",
      "-Infinity, -Infinity"
  })
  void should_pass_using_primitive_comparison(float actual, float other) {
    assertThat(actual).isGreaterThanOrEqualTo(other);
  }

  @Test
  void should_pass_if_actual_is_greater_than_other_according_to_custom_comparison_strategy() {
    assertThat(-8f).usingComparator(ABS_VALUE_COMPARATOR).isGreaterThanOrEqualTo(6f);
    assertThat(8f).usingComparator(ABS_VALUE_COMPARATOR).isGreaterThanOrEqualTo(6f);
  }

  @Test
  void should_pass_if_actual_is_equal_to_other_according_to_custom_comparison_strategy() {
    assertThat(-6f).usingComparator(ABS_VALUE_COMPARATOR).isGreaterThanOrEqualTo(6f);
    assertThat(6f).usingComparator(ABS_VALUE_COMPARATOR).isGreaterThanOrEqualTo(6f);
  }

  @Test
  void should_honor_user_specified_comparator() {
    assertThat(-1.0f).usingComparator(alwaysEqual()).isGreaterThanOrEqualTo(1.0f);
  }

  @Disabled("a null actual fails with a NullPointerException instead of an 'actual is null' AssertionError")
  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Float actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isGreaterThanOrEqualTo(8f));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Float actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isGreaterThanOrEqualTo(8f));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @CsvSource({
      "6.0f, 8.0f",
      "6.0f, 7.0f",
      "3.4028235E38, Infinity",
      "NaN, NaN",
      "NaN, 1.0f",
      "1.0f, NaN"
  })
  void should_fail_if_actual_is_less_than_other(float actual, float other) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isGreaterThanOrEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldBeGreaterOrEqual(actual, other).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_other_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6f).usingComparator(ABS_VALUE_COMPARATOR)
                                                                  .isGreaterThanOrEqualTo(-8f));
    // THEN
    then(assertionError).hasMessage(shouldBeGreaterOrEqual(6f, -8f, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
