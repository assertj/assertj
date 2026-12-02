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
import static org.assertj.core.error.ShouldBeLessOrEqual.shouldBeLessOrEqual;
import static org.assertj.core.presentation.HexadecimalRepresentation.HEXA_REPRESENTATION;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Nicolas François
class ByteAssert_isNotPositive_Test {

  private static final AbsValueComparator<Byte> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_actual_is_not_positive() {
    assertThat((byte) -6).isNotPositive();
  }

  @Test
  void should_pass_if_actual_is_zero() {
    assertThat((byte) 0).isNotPositive();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Byte actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotPositive());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_positive() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 6).isNotPositive());
    // THEN
    then(assertionError).hasMessage(shouldBeLessOrEqual((byte) 6, (byte) 0).create());
  }

  @Test
  void should_fail_if_actual_is_positive_in_hex_representation() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 0x06).inHexadecimal().isNotPositive());
    // THEN
    then(assertionError).hasMessage(shouldBeLessOrEqual((byte) 0x06, (byte) 0x00).create(emptyDescription(),
                                                                                         HEXA_REPRESENTATION));
  }

  @Test
  void should_fail_if_actual_negative_is_positive_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) -1).usingComparator(ABS_VALUE_COMPARATOR)
                                                                         .isNotPositive());
    // THEN
    then(assertionError).hasMessage(shouldBeLessOrEqual((byte) -1, (byte) 0, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_negative_is_positive_according_to_custom_comparison_strategy_in_hex_representation() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 0xFF).usingComparator(ABS_VALUE_COMPARATOR)
                                                                           .inHexadecimal()
                                                                           .isNotPositive());
    // THEN
    then(assertionError).hasMessage(shouldBeLessOrEqual((byte) 0xFF, (byte) 0x00,
                                                        ABS_VALUE_COMPARISON_STRATEGY).create(emptyDescription(),
                                                                                              HEXA_REPRESENTATION));
  }

  @Test
  void should_fail_if_actual_is_positive_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 1).usingComparator(ABS_VALUE_COMPARATOR)
                                                                        .isNotPositive());
    // THEN
    then(assertionError).hasMessage(shouldBeLessOrEqual((byte) 1, (byte) 0, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_positive_according_to_custom_comparison_strategy_in_hex_representation() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 0x01).usingComparator(ABS_VALUE_COMPARATOR)
                                                                           .inHexadecimal()
                                                                           .isNotPositive());
    // THEN
    then(assertionError).hasMessage(shouldBeLessOrEqual((byte) 0x01, (byte) 0x00,
                                                        ABS_VALUE_COMPARISON_STRATEGY).create(emptyDescription(),
                                                                                              HEXA_REPRESENTATION));
  }

}
