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
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.util.BigDecimalComparator.BIG_DECIMAL_COMPARATOR;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

/// @author Yvonne Wang
/// @author Joel Costigliola
class BigDecimalAssert_isNotZero_Test {

  @Test
  void should_pass_if_actual_is_not_zero() {
    assertThat(ONE).isNotZero();
  }

  @Test
  void should_pass_if_actual_is_not_zero_below_the_double_range() {
    assertThat(new BigDecimal("1e-400")).isNotZero();
  }

  @Test
  void should_pass_if_actual_is_not_zero_whatever_custom_comparison_strategy_is() {
    assertThat(ONE).usingComparator(BIG_DECIMAL_COMPARATOR).isNotZero();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotZero());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_zero() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ZERO).isNotZero());
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ZERO, ZERO).create());
  }

  @Test
  void should_fail_if_actual_is_zero_with_a_scale() {
    // GIVEN
    BigDecimal actual = new BigDecimal("0.00");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotZero());
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, ZERO).create());
  }

  @Test
  void should_fail_if_actual_is_zero_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ZERO).usingComparator(BIG_DECIMAL_COMPARATOR).isNotZero());
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ZERO, ZERO).create());
  }

}
