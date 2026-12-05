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
package org.assertj.tests.core.api.float_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class FloatAssert_isNotZero_Test {

  private static final AbsValueComparator<Float> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_primitive_actual_is_not_zero() {
    assertThat(2.0f).isNotZero();
  }

  @Test
  void should_pass_if_primitive_actual_is_NaN() {
    assertThat(Float.NaN).isNotZero();
  }

  @Test
  void should_pass_if_boxed_actual_is_not_zero() {
    assertThat(Float.valueOf(2.0f)).isNotZero();
  }

  @Test
  void should_pass_if_actual_is_not_zero_whatever_custom_comparison_strategy_is() {
    assertThat(Float.valueOf(2.0f)).usingComparator(ABS_VALUE_COMPARATOR).isNotZero();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Float actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotZero());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_primitive_actual_is_zero() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(0.0f).isNotZero());
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(0.0f, 0.0f).create());
  }

  @Test
  void should_fail_if_primitive_actual_is_negative_zero() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-0.0f).isNotZero());
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(-0.0f, 0.0f).create());
  }

  @Test
  void should_fail_if_boxed_actual_is_negative_zero() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(Float.valueOf(-0.0f)).isNotZero());
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(-0.0f, 0.0f).create());
  }

  @Test
  void should_fail_if_boxed_actual_is_zero() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(Float.valueOf(0.0f)).isNotZero());
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(0.0f, 0.0f).create());
  }

  @Test
  void should_fail_if_actual_is_zero_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(Float.valueOf(0.0f)).usingComparator(ABS_VALUE_COMPARATOR)
                                                                                   .isNotZero());
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(0.0f, 0.0f).create());
  }

}
