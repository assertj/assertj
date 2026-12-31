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
package org.assertj.tests.core.api.integer_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeOdd.shouldBeOdd;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/// @author Cal027
class IntegerAssert_isOdd_Test {

  private static final AbsValueComparator<Integer> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @ParameterizedTest
  @ValueSource(ints = { 1, 3, -5, 7 })
  void should_pass_if_actual_is_odd(int actual) {
    assertThat(actual).isOdd();
  }

  @ParameterizedTest
  @ValueSource(ints = { 1, 3, -5, 7 })
  void should_pass_if_actual_is_odd_whatever_custom_comparison_strategy_is(int actual) {
    assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR).isOdd();
  }

  @ParameterizedTest
  @ValueSource(ints = { 0, 2, -4, 6 })
  void should_fail_if_actual_is_not_odd(int actual) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isOdd());
    // THEN
    then(assertionError).hasMessage(shouldBeOdd(actual).create());
  }

  @ParameterizedTest
  @ValueSource(ints = { 0, 2, -4, 6 })
  void should_fail_if_actual_is_not_odd_whatever_custom_comparison_strategy_is(int actual) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR).isOdd());
    // THEN
    then(assertionError).hasMessage(shouldBeOdd(actual).create());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Integer actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isOdd());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

}
