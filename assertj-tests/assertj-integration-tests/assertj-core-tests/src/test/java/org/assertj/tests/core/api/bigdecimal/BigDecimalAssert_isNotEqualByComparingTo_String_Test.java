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
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Guillaume Husta
class BigDecimalAssert_isNotEqualByComparingTo_String_Test {

  private static final AbsValueComparator<BigDecimal> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_is_not_equal_to_other_string_value() {
    assertThat(new BigDecimal("8.0")).isNotEqualByComparingTo("7.99");
  }

  @Test
  void should_pass_if_actual_is_only_equal_to_other_string_value_according_to_custom_comparison_strategy() {
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isNotEqualByComparingTo("-1");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualByComparingTo("1"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_string_value_by_comparison() {
    // GIVEN
    BigDecimal actual = new BigDecimal("8.0");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualByComparingTo("8.00"));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, new BigDecimal("8.00")).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_string_value_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(TEN).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isNotEqualByComparingTo("10.0"));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(TEN, new BigDecimal("10.0")).create());
  }

}
