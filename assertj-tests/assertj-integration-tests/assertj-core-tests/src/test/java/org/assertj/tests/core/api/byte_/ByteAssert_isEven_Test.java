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
package org.assertj.tests.core.api.byte_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeEven.shouldBeEven;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/// @author Cal027
class ByteAssert_isEven_Test {

  private static final AbsValueComparator<Byte> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @ParameterizedTest
  @ValueSource(bytes = { 0, 2, -2, 0x04, -0x04 })
  void should_pass_if_actual_is_even(byte actual) {
    assertThat(actual).isEven();
  }

  @ParameterizedTest
  @ValueSource(bytes = { 0, 2, -2, 0x04, -0x04 })
  void should_pass_if_actual_is_even_whatever_custom_comparison_strategy_is(byte actual) {
    assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR).isEven();
  }

  @ParameterizedTest
  @ValueSource(bytes = { 1, 3, -1, 0x05, -0x05 })
  void should_fail_if_actual_is_not_even(byte actual) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEven());
    // THEN
    then(assertionError).hasMessage(shouldBeEven(actual).create());
  }

  @ParameterizedTest
  @ValueSource(bytes = { 1, 3, -1, 0x05, -0x05 })
  void should_fail_if_actual_is_not_even_whatever_custom_comparison_strategy_is(byte actual) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR).isEven());
    // THEN
    then(assertionError).hasMessage(shouldBeEven(actual).create());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Byte actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEven());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

}
