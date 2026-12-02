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
import static org.assertj.core.error.ShouldBeLess.shouldBeLess;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/// @author Alex Ruiz
/// @author Joel Costigliola
class DoubleAssert_isNegative_Test {

  private static final AbsValueComparator<Double> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @ParameterizedTest
  @ValueSource(doubles = { -6.0, -Double.MIN_VALUE, -Double.MAX_VALUE, Double.NEGATIVE_INFINITY })
  void should_pass_if_actual_is_negative(double actual) {
    assertThat(actual).isNegative();
  }

  @Test
  void should_pass_if_boxed_actual_is_negative_zero() {
    assertThat(Double.valueOf(-0.0)).isNegative();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Double actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNegative());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @ValueSource(doubles = { 6.0, 0.0, Double.MIN_VALUE, Double.POSITIVE_INFINITY, Double.NaN })
  void should_fail_if_actual_is_not_negative(double actual) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeLess(actual, 0.0).create());
  }

  @Disabled("primitive -0.0 is zero for isZero/isNotZero (-0.0 == 0.0) but isNegative passes as it compares with Double.compareTo")
  @Test
  void should_fail_if_primitive_actual_is_negative_zero() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-0.0).isNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeLess(-0.0, 0.0).create());
  }

  @Test
  void should_fail_if_actual_is_positive_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6.0).usingComparator(ABS_VALUE_COMPARATOR).isNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeLess(6.0, 0.0, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_negative_but_not_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-1.0).usingComparator(ABS_VALUE_COMPARATOR).isNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeLess(-1.0, 0.0, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
