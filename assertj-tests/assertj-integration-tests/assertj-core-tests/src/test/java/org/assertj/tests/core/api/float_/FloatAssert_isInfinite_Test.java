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
import static org.assertj.core.error.ShouldBeInfinite.shouldBeInfinite;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/// @author Jin Kwon
class FloatAssert_isInfinite_Test {

  @ParameterizedTest
  @ValueSource(floats = {
      Float.POSITIVE_INFINITY,
      Float.NEGATIVE_INFINITY
  })
  void should_pass_if_actual_is_infinite(float actual) {
    assertThat(actual).isInfinite();
  }

  @Test
  void should_pass_if_actual_is_positive_infinity() {
    assertThat(Float.POSITIVE_INFINITY).isPositive().isInfinite();
  }

  @Test
  void should_pass_if_actual_is_negative_infinity() {
    assertThat(Float.NEGATIVE_INFINITY).isNegative().isInfinite();
  }

  @Test
  void should_pass_if_actual_is_infinite_whatever_custom_comparison_strategy_is() {
    assertThat(Float.NEGATIVE_INFINITY).usingComparator(new AbsValueComparator<>()).isInfinite();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Float actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isInfinite());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @ValueSource(floats = {
      Float.MAX_VALUE,
      -Float.MAX_VALUE,
      Float.MIN_NORMAL,
      Float.MIN_VALUE,
      Float.NaN,
      0.0f,
      -0.0f,
      1.0f,
      -1.0f,
  })
  void should_fail_if_actual_is_not_infinite(float actual) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isInfinite());
    // THEN
    then(assertionError).hasMessage(shouldBeInfinite(actual).create());
  }

}
