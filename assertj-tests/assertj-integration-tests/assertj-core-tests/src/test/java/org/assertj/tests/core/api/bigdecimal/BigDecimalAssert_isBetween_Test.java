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
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeBetween.shouldBeBetween;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

/// @author William Delanoue
class BigDecimalAssert_isBetween_Test {

  private static final BigDecimal ONE_WITH_2_DECIMALS = new BigDecimal("1.00");

  @Test
  void should_pass_if_actual_is_in_range() {
    assertThat(ONE).isBetween(ZERO, TEN);
  }

  @Test
  void should_pass_if_actual_is_equal_to_range_start() {
    assertThat(ONE).isBetween(ONE, TEN);
  }

  @Test
  void should_pass_if_actual_is_equal_to_range_start_by_comparison() {
    assertThat(ONE).isBetween(ONE_WITH_2_DECIMALS, TEN);
  }

  @Test
  void should_pass_if_actual_is_equal_to_range_end() {
    assertThat(ONE).isBetween(ZERO, ONE);
  }

  @Test
  void should_pass_if_actual_is_equal_to_range_end_by_comparison() {
    assertThat(ONE).isBetween(ZERO, ONE_WITH_2_DECIMALS);
  }

  @Test
  void should_pass_if_actual_is_in_a_range_narrower_than_the_double_precision() {
    assertThat(new BigDecimal("1.00000000000000000002")).isBetween(new BigDecimal("1.00000000000000000001"),
                                                                   new BigDecimal("1.00000000000000000003"));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isBetween(ZERO, ONE));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_start_is_null() {
    // GIVEN
    BigDecimal start = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isBetween(start, ONE));
    // THEN
    then(exception).hasMessage("The start range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_end_is_null() {
    // GIVEN
    BigDecimal end = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isBetween(ZERO, end));
    // THEN
    then(exception).hasMessage("The end range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_actual_is_not_in_range_start() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isBetween(TWO, TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, TWO, TEN, true, true).create());
  }

  @Test
  void should_fail_if_actual_is_not_in_range_end() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isBetween(ZERO, ZERO));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, ZERO, ZERO, true, true).create());
  }

  @Test
  void should_fail_if_actual_is_not_in_a_range_narrower_than_the_double_precision() {
    // GIVEN
    BigDecimal actual = new BigDecimal("1.00000000000000000004");
    BigDecimal start = new BigDecimal("1.00000000000000000001");
    BigDecimal end = new BigDecimal("1.00000000000000000003");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, true, true).create());
  }

}
