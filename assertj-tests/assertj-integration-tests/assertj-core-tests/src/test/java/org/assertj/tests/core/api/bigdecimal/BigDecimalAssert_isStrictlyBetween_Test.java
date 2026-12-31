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
import static java.math.BigDecimal.TWO;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeBetween.shouldBeBetween;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

/// @author William Delanoue
class BigDecimalAssert_isStrictlyBetween_Test {

  private static final BigDecimal ONE_WITH_2_DECIMALS = new BigDecimal("1.00");

  @Test
  void should_pass_if_actual_is_in_range() {
    assertThat(ONE).isStrictlyBetween(ZERO, TEN);
  }

  @Test
  void should_pass_if_actual_is_in_a_range_narrower_than_the_double_precision() {
    assertThat(new BigDecimal("1.00000000000000000002")).isStrictlyBetween(new BigDecimal("1.00000000000000000001"),
                                                                           new BigDecimal("1.00000000000000000003"));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isStrictlyBetween(ZERO, ONE));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_start_is_null() {
    // GIVEN
    BigDecimal start = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isStrictlyBetween(start, ONE));
    // THEN
    then(exception).hasMessage("The start range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_end_is_null() {
    // GIVEN
    BigDecimal end = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isStrictlyBetween(ZERO, end));
    // THEN
    then(exception).hasMessage("The end range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_actual_is_equal_to_range_start() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isStrictlyBetween(ONE, TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, ONE, TEN, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_range_start_by_comparison() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isStrictlyBetween(ONE_WITH_2_DECIMALS, TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, ONE_WITH_2_DECIMALS, TEN, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_range_end() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isStrictlyBetween(ZERO, ONE));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, ZERO, ONE, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_range_end_by_comparison() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isStrictlyBetween(ZERO, ONE_WITH_2_DECIMALS));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, ZERO, ONE_WITH_2_DECIMALS, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_not_in_range_start() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isStrictlyBetween(TWO, TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, TWO, TEN, false, false).create());
  }

  @Test
  void should_fail_if_range_end_is_equal_to_range_start() {
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(ONE).isStrictlyBetween(ZERO, ZERO));
    // THEN
    then(exception).hasMessage("The end value <0> must not be less than or equal to the start value <0>!");
  }

  @Test
  void should_fail_if_range_end_is_equal_to_range_start_by_comparison() {
    // GIVEN
    BigDecimal end = new BigDecimal("0.00");
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(ONE).isStrictlyBetween(ZERO, end));
    // THEN
    then(exception).hasMessage("The end value <0.00> must not be less than or equal to the start value <0>!");
  }

}
