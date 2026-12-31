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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.AlwaysDifferentComparator.alwaysDifferent;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/// @author Alex Ruiz
/// @author Joel Costigliola
class DoubleAssert_isNotEqualTo_primitive_double_Test {

  private static final AbsValueComparator<Double> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @ParameterizedTest
  @CsvSource({
      "8.0, 6.0",
      "1.0, -1.0",
      "NaN, NaN",
      "NaN, 1.0",
      "Infinity, -Infinity"
  })
  void should_pass_using_primitive_comparison(double actual, double other) {
    assertThat(actual).isNotEqualTo(other);
  }

  @Test
  void should_pass_if_doubles_are_not_equal_according_to_custom_comparison_strategy() {
    assertThat(8.0).usingComparator(ABS_VALUE_COMPARATOR).isNotEqualTo(-6.0);
  }

  @Test
  void should_honor_user_specified_comparator() {
    assertThat(1.0).usingComparator(alwaysDifferent()).isNotEqualTo(1.0);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Double actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualTo(8.0));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Double actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isNotEqualTo(8.0));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @CsvSource({
      "6.0, 6.0",
      "0.0, -0.0",
      "-0.0, 0.0",
      "Infinity, Infinity"
  })
  void should_fail_if_doubles_are_equal(double actual, double other) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other).create());
  }

  @Test
  void should_fail_if_doubles_are_equal_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6.0).usingComparator(ABS_VALUE_COMPARATOR).isNotEqualTo(-6.0));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(6.0, -6.0, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
