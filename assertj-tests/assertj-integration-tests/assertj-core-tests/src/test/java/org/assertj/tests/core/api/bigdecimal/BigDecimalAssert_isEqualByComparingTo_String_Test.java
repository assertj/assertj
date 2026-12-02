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
class BigDecimalAssert_isEqualByComparingTo_String_Test {

  private static final AbsValueComparator<BigDecimal> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_is_equal_to_expected_string_value() {
    assertThat(new BigDecimal("8.0")).isEqualByComparingTo("8.0");
  }

  @Test
  void should_pass_if_actual_is_equal_to_expected_string_value_with_a_different_scale() {
    assertThat(new BigDecimal("8.0")).isEqualByComparingTo("8.00");
  }

  @Test
  void should_pass_if_actual_is_equal_to_expected_string_value_whatever_custom_comparison_strategy_is() {
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isEqualByComparingTo("1.00");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEqualByComparingTo("1"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_not_equal_to_expected_string_value() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(TEN).isEqualByComparingTo("1"));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), TEN, ONE));
  }

  @Test
  void should_fail_if_actual_is_only_equal_to_expected_string_value_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isEqualByComparingTo("-1"));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), ONE, ONE.negate()));
  }

}
