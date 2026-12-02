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
import static org.assertj.core.util.BigDecimalComparator.BIG_DECIMAL_COMPARATOR;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import java.math.BigDecimal;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class BigDecimalAssert_isEqualTo_Test {

  private static final BigDecimal ONE_WITH_3_DECIMALS = new BigDecimal("1.000");
  private static final AbsValueComparator<BigDecimal> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);
  private static final ComparatorBasedComparisonStrategy BIG_DECIMAL_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(BIG_DECIMAL_COMPARATOR);

  @Test
  void should_pass_if_big_decimals_are_equal() {
    assertThat(ONE).isEqualTo(ONE);
  }

  @Test
  void should_pass_if_big_decimals_have_the_same_value_and_scale() {
    assertThat(ONE_WITH_3_DECIMALS).isEqualTo(new BigDecimal("1.000"));
  }

  @Test
  void should_pass_if_big_decimals_are_equal_by_comparison_according_to_big_decimal_comparator() {
    assertThat(ONE_WITH_3_DECIMALS).usingComparator(BIG_DECIMAL_COMPARATOR).isEqualTo(ONE);
  }

  @Test
  void should_pass_if_big_decimals_are_equal_according_to_custom_comparison_strategy() {
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo(ONE.negate());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEqualTo(ONE));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), null, ONE));
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(BIG_DECIMAL_COMPARATOR).isEqualTo(ONE));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), null, ONE, BIG_DECIMAL_COMPARISON_STRATEGY));
  }

  @Test
  void should_fail_if_big_decimals_are_not_equal() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isEqualTo(TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), ONE, TEN));
  }

  @Test
  void should_fail_if_big_decimals_are_only_equal_by_comparison() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE_WITH_3_DECIMALS).isEqualTo(ONE));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), ONE_WITH_3_DECIMALS, ONE));
  }

  @Test
  void should_fail_if_big_decimals_are_not_equal_according_to_big_decimal_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(TEN).usingComparator(BIG_DECIMAL_COMPARATOR).isEqualTo(ONE));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), TEN, ONE, BIG_DECIMAL_COMPARISON_STRATEGY));
  }

  @Test
  void should_fail_if_big_decimals_are_not_equal_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(TEN).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo(ONE));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), TEN, ONE, ABS_VALUE_COMPARISON_STRATEGY));
  }

}
