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
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.util.BigDecimalComparator.BIG_DECIMAL_COMPARATOR;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class BigDecimalAssert_isNotEqualTo_String_Test {

  private static final AbsValueComparator<BigDecimal> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_is_not_equal_to_other_string_value() {
    assertThat(ONE).isNotEqualTo("10");
  }

  @Test
  void should_pass_if_actual_is_only_equal_to_other_string_value_by_comparison() {
    assertThat(new BigDecimal("8.0")).isNotEqualTo("8.00");
  }

  @Test
  void should_pass_if_actual_is_not_equal_to_other_string_value_according_to_custom_comparison_strategy() {
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isNotEqualTo("-10");
  }

  @Test
  void should_pass_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN/THEN
    then(actual).isNotEqualTo("1");
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_string_value() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isNotEqualTo("1"));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, ONE).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_string_value_by_comparison_according_to_big_decimal_comparator() {
    // GIVEN
    BigDecimal actual = new BigDecimal("8.0");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(BIG_DECIMAL_COMPARATOR)
                                                                      .isNotEqualTo("8.00"));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, new BigDecimal("8.00"),
                                                     new ComparatorBasedComparisonStrategy(BIG_DECIMAL_COMPARATOR)).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_string_value_according_to_custom_comparison_strategy() {
    // GIVEN
    BigDecimal other = ONE.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isNotEqualTo("-1"));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, other,
                                                     new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR)).create());
  }

}
