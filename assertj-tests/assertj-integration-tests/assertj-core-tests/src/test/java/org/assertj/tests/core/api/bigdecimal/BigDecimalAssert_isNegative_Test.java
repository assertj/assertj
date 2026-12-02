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
import static org.assertj.core.error.ShouldBeLess.shouldBeLess;
import static org.assertj.core.util.BigDecimalComparator.BIG_DECIMAL_COMPARATOR;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Yvonne Wang
/// @author Joel Costigliola
class BigDecimalAssert_isNegative_Test {

  private static final AbsValueComparator<BigDecimal> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_actual_is_negative() {
    assertThat(new BigDecimal("-1.0")).isNegative();
  }

  @Test
  void should_pass_if_actual_is_negative_below_the_double_range() {
    assertThat(new BigDecimal("-1e-400")).isNegative();
  }

  @Test
  void should_pass_if_actual_is_negative_according_to_big_decimal_comparator() {
    assertThat(new BigDecimal("-1.0")).usingComparator(BIG_DECIMAL_COMPARATOR).isNegative();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNegative());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_not_negative() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeLess(ONE, ZERO).create());
  }

  @Test
  void should_fail_if_actual_is_zero() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ZERO).isNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeLess(ZERO, ZERO).create());
  }

  @Test
  void should_fail_if_actual_is_zero_with_a_negative_sign_and_a_scale() {
    // GIVEN
    BigDecimal actual = new BigDecimal("-0.00");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeLess(actual, ZERO).create());
  }

  @Test
  void should_fail_if_actual_is_zero_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ZERO).usingComparator(ABS_VALUE_COMPARATOR).isNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeLess(ZERO, ZERO, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_not_negative_according_to_custom_comparison_strategy() {
    // GIVEN
    BigDecimal actual = ONE.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR).isNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeLess(actual, ZERO, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
