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
import static org.assertj.core.error.ShouldHaveScale.shouldHaveScale;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;
import java.util.Comparator;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class BigDecimalAssert_hasScaleOf_Test {

  private static final BigDecimal ONE_WITH_3_DECIMALS = new BigDecimal("1.000");
  // only applicable to BigDecimal values, it must not be used to compare scales
  private static final Comparator<BigDecimal> BIG_DECIMAL_ABS_COMPARATOR = Comparator.comparing(BigDecimal::abs);

  @Test
  void should_pass_if_actual_has_the_expected_scale() {
    assertThat(ONE_WITH_3_DECIMALS).hasScaleOf(3);
  }

  @Test
  void should_pass_if_actual_has_the_expected_scale_after_rescaling() {
    assertThat(ONE.setScale(4)).hasScaleOf(4);
  }

  @Test
  void should_pass_if_actual_has_a_negative_scale() {
    assertThat(new BigDecimal("1E+3")).hasScaleOf(-3);
  }

  @Test
  void should_pass_if_actual_has_the_expected_scale_whatever_custom_comparison_strategy_is() {
    assertThat(ONE_WITH_3_DECIMALS).usingComparator(new AbsValueComparator<>()).hasScaleOf(3);
  }

  @Test
  void should_pass_if_actual_has_the_expected_scale_with_a_big_decimal_only_comparator() {
    assertThat(ONE_WITH_3_DECIMALS).usingComparator(BIG_DECIMAL_ABS_COMPARATOR).hasScaleOf(3);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasScaleOf(0));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(BIG_DECIMAL_ABS_COMPARATOR)
                                                                      .hasScaleOf(0));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_scales_are_not_equal() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).hasScaleOf(3));
    // THEN
    then(assertionError).hasMessage(shouldHaveScale(ONE, 3).create());
  }

  @Test
  void should_fail_if_scales_are_not_equal_even_if_values_are_equal_by_comparison() {
    // GIVEN
    BigDecimal actual = new BigDecimal("1.00");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasScaleOf(3));
    // THEN
    then(assertionError).hasMessage(shouldHaveScale(actual, 3).create());
  }

  @Test
  void should_fail_if_scales_are_not_equal_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(new AbsValueComparator<>()).hasScaleOf(3));
    // THEN
    then(assertionError).hasMessage(shouldHaveScale(ONE, 3).create());
  }

  @Test
  void should_fail_if_scales_are_not_equal_with_a_big_decimal_only_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(BIG_DECIMAL_ABS_COMPARATOR).hasScaleOf(3));
    // THEN
    then(assertionError).hasMessage(shouldHaveScale(ONE, 3).create());
  }

  @Test
  void should_fail_if_scales_are_not_equal_with_a_comparator_considering_all_values_equal() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(alwaysEqual()).hasScaleOf(3));
    // THEN
    then(assertionError).hasMessage(shouldHaveScale(ONE, 3).create());
  }

}
