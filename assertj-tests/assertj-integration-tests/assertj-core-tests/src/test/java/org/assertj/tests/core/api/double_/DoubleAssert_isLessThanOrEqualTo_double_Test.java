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
import static org.assertj.core.error.ShouldBeLessOrEqual.shouldBeLessOrEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoubleAssert_isLessThanOrEqualTo_double_Test {

  private static final AbsValueComparator<Double> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @ParameterizedTest(name = "verify {0} <= {1} assertion succeeds")
  @CsvSource({
      "6.0, 11.0",
      "6.0, 6.0",
      "-0.0, 0.0",
      "1.7976931348623157E308, Infinity",
      "NaN, NaN"
  })
  void should_pass_using_Double_compareTo(Double actual, Double other) {
    assertThat(actual).isLessThanOrEqualTo(other);
  }

  @Test
  void should_pass_when_comparing_primitive_negative_zero_to_positive_zero() {
    // GIVEN
    double actual = -0.0;
    Double other = 0.0;
    // WHEN/THEN
    then(actual).isLessThanOrEqualTo(other);
  }

  @Test
  void should_pass_if_actual_is_less_than_or_equal_to_other_according_to_custom_comparison_strategy() {
    assertThat(6.0).usingComparator(ABS_VALUE_COMPARATOR).isLessThanOrEqualTo(Double.valueOf(-8.0));
    assertThat(6.0).usingComparator(ABS_VALUE_COMPARATOR).isLessThanOrEqualTo(Double.valueOf(-6.0));
  }

  @Test
  void should_honor_user_specified_comparator() {
    assertThat(-1.0).usingComparator(alwaysEqual()).isLessThanOrEqualTo(Double.valueOf(-2.0));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Double actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isLessThanOrEqualTo(Double.valueOf(8.0)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @CsvSource({
      "8.0, 6.0",
      "0.0, -0.0",
      "Infinity, 1.7976931348623157E308",
      "NaN, Infinity"
  })
  void should_fail_if_actual_is_greater_than_other(Double actual, Double other) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isLessThanOrEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldBeLessOrEqual(actual, other).create());
  }

  @Test
  void should_fail_if_actual_is_greater_than_other_according_to_custom_comparison_strategy() {
    // GIVEN
    Double other = 6.0;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-8.0).usingComparator(ABS_VALUE_COMPARATOR)
                                                                    .isLessThanOrEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldBeLessOrEqual(-8.0, other, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
