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

import static java.lang.Double.NEGATIVE_INFINITY;
import static java.lang.Double.NaN;
import static java.lang.Double.POSITIVE_INFINITY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/// @author Yvonne Wang
/// @author Joel Costigliola
class DoubleAssert_isNaN_Test {

  private static final AbsValueComparator<Double> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_is_NaN() {
    assertThat(NaN).isNaN();
  }

  @Test
  void should_pass_if_boxed_actual_is_NaN() {
    assertThat(Double.valueOf(NaN)).isNaN();
  }

  @Test
  void should_pass_if_actual_is_NaN_whatever_custom_comparison_strategy_is() {
    assertThat(NaN).usingComparator(ABS_VALUE_COMPARATOR).isNaN();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Double actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNaN());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @ValueSource(doubles = { 6.0, 0.0, -0.0, POSITIVE_INFINITY, NEGATIVE_INFINITY, Double.MAX_VALUE, Double.MIN_VALUE })
  void should_fail_if_actual_is_not_NaN(double actual) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNaN());
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), actual, NaN));
  }

  @Test
  void should_fail_if_actual_is_not_NaN_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6.0).usingComparator(ABS_VALUE_COMPARATOR).isNaN());
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), 6.0, NaN));
  }

}
