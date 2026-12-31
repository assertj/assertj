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
package org.assertj.tests.core.api.bigdecimal;

import static java.math.BigDecimal.ONE;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeLessOrEqual.shouldBeLessOrEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Nicolas François
class BigDecimalAssert_isNotPositive_Test {

  private static final AbsValueComparator<BigDecimal> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_actual_is_not_positive() {
    assertThat(new BigDecimal("-6")).isNotPositive();
  }

  @Test
  void should_pass_if_actual_is_zero() {
    assertThat(ZERO).isNotPositive();
  }

  @Test
  void should_pass_if_actual_is_zero_with_a_scale() {
    assertThat(new BigDecimal("0.00")).isNotPositive();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotPositive());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_positive() {
    // GIVEN
    BigDecimal actual = new BigDecimal("6");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotPositive());
    // THEN
    then(assertionError).hasMessage(shouldBeLessOrEqual(actual, ZERO).create());
  }

  @Test
  void should_fail_if_actual_negative_is_positive_according_to_custom_comparison_strategy() {
    // GIVEN
    BigDecimal actual = ONE.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR).isNotPositive());
    // THEN
    then(assertionError).hasMessage(shouldBeLessOrEqual(actual, ZERO, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_positive_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isNotPositive());
    // THEN
    then(assertionError).hasMessage(shouldBeLessOrEqual(ONE, ZERO, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
