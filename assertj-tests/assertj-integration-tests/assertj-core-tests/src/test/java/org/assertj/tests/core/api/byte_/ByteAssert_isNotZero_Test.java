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
import static org.assertj.core.description.EmptyTextDescription.emptyDescription;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.presentation.HexadecimalRepresentation.HEXA_REPRESENTATION;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class ByteAssert_isNotZero_Test {

  private static final AbsValueComparator<Byte> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_is_not_zero() {
    assertThat((byte) 2).isNotZero();
  }

  @Test
  void should_pass_if_actual_is_not_zero_whatever_custom_comparison_strategy_is() {
    assertThat((byte) 1).usingComparator(ABS_VALUE_COMPARATOR).isNotZero();
  }

  @Test
  void should_pass_if_actual_is_not_zero_whatever_custom_comparison_strategy_is_in_hex_representation() {
    assertThat((byte) 0x01).usingComparator(ABS_VALUE_COMPARATOR).inHexadecimal().isNotZero();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Byte actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotZero());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_zero() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 0).isNotZero());
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual((byte) 0, (byte) 0).create());
  }

  @Test
  void should_fail_if_actual_is_zero_in_hex_representation() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 0x00).inHexadecimal().isNotZero());
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual((byte) 0x00, (byte) 0x00).create(emptyDescription(),
                                                                                      HEXA_REPRESENTATION));
  }

  @Test
  void should_fail_if_actual_is_zero_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 0).usingComparator(ABS_VALUE_COMPARATOR).isNotZero());
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual((byte) 0, (byte) 0).create());
  }

  @Test
  void should_fail_if_actual_is_zero_whatever_custom_comparison_strategy_is_in_hex_representation() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 0x00).usingComparator(ABS_VALUE_COMPARATOR)
                                                                           .inHexadecimal()
                                                                           .isNotZero());
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual((byte) 0x00, (byte) 0x00).create(emptyDescription(),
                                                                                      HEXA_REPRESENTATION));
  }

}
