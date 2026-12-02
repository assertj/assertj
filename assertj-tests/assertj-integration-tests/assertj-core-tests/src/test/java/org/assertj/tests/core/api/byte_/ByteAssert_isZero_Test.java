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
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.ErrorMessagesForTest.shouldBeEqualMessage;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class ByteAssert_isZero_Test {

  private static final AbsValueComparator<Byte> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_is_zero() {
    assertThat((byte) 0x00).isZero();
  }

  @Test
  void should_pass_if_actual_is_zero_whatever_custom_comparison_strategy_is() {
    assertThat((byte) 0).usingComparator(ABS_VALUE_COMPARATOR).isZero();
  }

  @Test
  void should_pass_if_actual_is_zero_whatever_custom_comparison_strategy_is_in_hex_representation() {
    assertThat((byte) 0x00).usingComparator(ABS_VALUE_COMPARATOR).inHexadecimal().isZero();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Byte actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isZero());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_not_zero() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 2).isZero());
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("2", "0"));
  }

  @Test
  void should_fail_if_actual_is_not_zero_in_hex_representation() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 0x02).inHexadecimal().isZero());
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("0x02", "0x00"));
  }

  @Test
  void should_fail_if_actual_is_not_zero_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 1).usingComparator(ABS_VALUE_COMPARATOR).isZero());
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("1", "0"));
  }

  @Test
  void should_fail_if_actual_is_not_zero_whatever_custom_comparison_strategy_is_in_hex_representation() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 0x01).usingComparator(ABS_VALUE_COMPARATOR)
                                                                           .inHexadecimal()
                                                                           .isZero());
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("0x01", "0x00"));
  }

}
