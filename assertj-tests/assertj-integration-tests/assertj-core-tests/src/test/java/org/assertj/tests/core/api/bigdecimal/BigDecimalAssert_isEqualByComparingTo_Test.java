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
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import java.math.BigDecimal;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class BigDecimalAssert_isEqualByComparingTo_Test {

  private static final AbsValueComparator<BigDecimal> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_big_decimals_are_equal_by_comparison() {
    assertThat(new BigDecimal("5.0")).isEqualByComparingTo(new BigDecimal("5.00"));
  }

  @Test
  void should_pass_if_big_decimals_are_equal_by_comparison_whatever_custom_comparison_strategy_is() {
    assertThat(new BigDecimal("5.0")).usingComparator(ABS_VALUE_COMPARATOR).isEqualByComparingTo(new BigDecimal("5"));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEqualByComparingTo(ONE));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_big_decimals_are_not_equal_by_comparison() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(TEN).isEqualByComparingTo(ONE));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), TEN, ONE));
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isEqualByComparingTo(ONE));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_big_decimals_are_not_equal_by_comparison_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(TEN).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isEqualByComparingTo(ONE));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), TEN, ONE));
  }

  @Test
  void should_fail_if_big_decimals_are_only_equal_according_to_custom_comparison_strategy() {
    // GIVEN
    BigDecimal actual = ONE.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isEqualByComparingTo(ONE));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), actual, ONE));
  }

}
