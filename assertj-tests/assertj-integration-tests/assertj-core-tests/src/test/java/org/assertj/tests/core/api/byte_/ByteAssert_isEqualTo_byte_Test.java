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
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class ByteAssert_isEqualTo_byte_Test {

  private static final AbsValueComparator<Byte> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_bytes_are_equal() {
    assertThat((byte) 8).isEqualTo((byte) 8);
  }

  @Test
  void should_pass_if_bytes_are_equal_according_to_custom_comparison_strategy() {
    assertThat((byte) 8).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo((byte) -8);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Byte actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEqualTo((byte) 8));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_bytes_are_not_equal() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 6).isEqualTo((byte) 8));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), (byte) 6, (byte) 8));
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Byte actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isEqualTo((byte) 8));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_bytes_are_not_equal_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 6).usingComparator(ABS_VALUE_COMPARATOR)
                                                                        .isEqualTo((byte) 8));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), (byte) 6, (byte) 8, ABS_VALUE_COMPARISON_STRATEGY));
  }

}
