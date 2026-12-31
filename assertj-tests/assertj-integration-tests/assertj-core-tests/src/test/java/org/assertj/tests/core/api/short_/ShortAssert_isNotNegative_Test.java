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
package org.assertj.tests.core.api.short_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreaterOrEqual.shouldBeGreaterOrEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Nicolas François
class ShortAssert_isNotNegative_Test {

  private static final AbsValueComparator<Short> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_is_not_negative() {
    assertThat((short) 6).isNotNegative();
  }

  @Test
  void should_pass_if_actual_is_zero() {
    assertThat((short) 0).isNotNegative();
  }

  @Test
  void should_pass_if_actual_negative_is_not_negative_according_to_custom_comparison_strategy() {
    assertThat((short) -1).usingComparator(ABS_VALUE_COMPARATOR).isNotNegative();
  }

  @Test
  void should_pass_if_actual_positive_is_not_negative_according_to_custom_comparison_strategy() {
    assertThat((short) 1).usingComparator(ABS_VALUE_COMPARATOR).isNotNegative();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Short actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotNegative());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_negative() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((short) -6).isNotNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeGreaterOrEqual((short) -6, (short) 0).create());
  }

}
