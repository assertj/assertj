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
import static java.math.BigDecimal.TEN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class BigDecimalAssert_isGreaterThan_Test {

  private static final AbsValueComparator<BigDecimal> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_actual_is_greater_than_other() {
    assertThat(TEN).isGreaterThan(ONE);
  }

  @Test
  void should_pass_if_actual_is_greater_than_other_according_to_custom_comparison_strategy() {
    assertThat(TEN.negate()).usingComparator(ABS_VALUE_COMPARATOR).isGreaterThan(ONE);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isGreaterThan(ONE));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(TEN).isGreaterThan(TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(TEN, TEN).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_by_comparison() {
    // GIVEN
    BigDecimal other = new BigDecimal("10.00");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(TEN).isGreaterThan(other));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(TEN, other).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isGreaterThan(TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(ONE, TEN).create());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isGreaterThan(ONE));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_according_to_custom_comparison_strategy() {
    // GIVEN
    BigDecimal actual = TEN.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isGreaterThan(TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(actual, TEN, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_other_according_to_custom_comparison_strategy() {
    // GIVEN
    BigDecimal other = TEN.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isGreaterThan(other));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(ONE, other, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
