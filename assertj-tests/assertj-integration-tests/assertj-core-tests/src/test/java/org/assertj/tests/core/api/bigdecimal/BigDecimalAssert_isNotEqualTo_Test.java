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
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.util.BigDecimalComparator.BIG_DECIMAL_COMPARATOR;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class BigDecimalAssert_isNotEqualTo_Test {

  private static final BigDecimal ONE_WITH_3_DECIMALS = new BigDecimal("1.000");
  private static final AbsValueComparator<BigDecimal> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);
  private static final ComparatorBasedComparisonStrategy BIG_DECIMAL_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(BIG_DECIMAL_COMPARATOR);

  @Test
  void should_pass_if_big_decimals_are_not_equal() {
    assertThat(ONE).isNotEqualTo(TEN);
  }

  @Test
  void should_pass_if_big_decimals_are_only_equal_by_comparison() {
    assertThat(ONE).isNotEqualTo(ONE_WITH_3_DECIMALS);
  }

  @Test
  void should_pass_if_big_decimals_are_not_equal_according_to_big_decimal_comparator() {
    assertThat(TEN).usingComparator(BIG_DECIMAL_COMPARATOR).isNotEqualTo(ONE);
  }

  @Test
  void should_pass_if_big_decimals_are_not_equal_according_to_custom_comparison_strategy() {
    assertThat(TEN).usingComparator(ABS_VALUE_COMPARATOR).isNotEqualTo(ONE);
  }

  @Test
  void should_pass_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN/THEN
    then(actual).isNotEqualTo(ONE);
  }

  @Test
  void should_pass_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN/THEN
    then(actual).usingComparator(BIG_DECIMAL_COMPARATOR).isNotEqualTo(ONE);
  }

  @Test
  void should_fail_if_big_decimals_are_equal() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isNotEqualTo(ONE));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, ONE).create());
  }

  @Test
  void should_fail_if_big_decimals_are_equal_by_comparison_according_to_big_decimal_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE_WITH_3_DECIMALS).usingComparator(BIG_DECIMAL_COMPARATOR)
                                                                                   .isNotEqualTo(ONE));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE_WITH_3_DECIMALS, ONE, BIG_DECIMAL_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_big_decimals_are_equal_according_to_custom_comparison_strategy() {
    // GIVEN
    BigDecimal other = ONE.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isNotEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, other, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
