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
import static org.assertj.core.util.BigDecimalComparator.BIG_DECIMAL_COMPARATOR;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.ErrorMessagesForTest.shouldBeEqualMessage;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Drummond Dawson
class BigDecimalAssert_isOne_Test {

  @Test
  void should_pass_if_actual_is_one() {
    assertThat(ONE).isOne();
  }

  @Test
  void should_pass_if_actual_is_one_with_a_scale() {
    assertThat(new BigDecimal("1.00")).isOne();
  }

  @Test
  void should_pass_if_actual_is_one_whatever_custom_comparison_strategy_is() {
    assertThat(ONE).usingComparator(BIG_DECIMAL_COMPARATOR).isOne();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isOne());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_not_one() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ZERO).isOne());
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("0", "1"));
  }

  @Test
  void should_fail_if_actual_is_not_one_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ZERO).usingComparator(BIG_DECIMAL_COMPARATOR).isOne());
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("0", "1"));
  }

  @Test
  void should_fail_if_actual_is_only_one_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE.negate()).usingComparator(new AbsValueComparator<>()).isOne());
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("-1", "1"));
  }

}
