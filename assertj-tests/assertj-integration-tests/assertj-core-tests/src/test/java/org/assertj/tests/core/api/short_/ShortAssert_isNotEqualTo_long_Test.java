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
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ShortAssert_isNotEqualTo_long_Test {

  @ParameterizedTest
  @ValueSource(longs = { -1, 1, 2 })
  void should_pass_if_values_are_different_within_short_range(long other) {
    // GIVEN
    short actual = 0;
    // WHEN/THEN
    assertThat(actual).isNotEqualTo(other);
  }

  @ParameterizedTest
  @ValueSource(longs = { -32769, 32768, 65536, Long.MIN_VALUE, Long.MAX_VALUE })
  void should_pass_if_other_is_out_of_short_range(long other) {
    // GIVEN
    short actual = (short) other;
    // WHEN/THEN
    assertThat(actual).isNotEqualTo(other);
  }

  @ParameterizedTest
  @ValueSource(longs = { Short.MIN_VALUE, -1, 0, 1, Short.MAX_VALUE })
  void should_fail_if_values_are_equal_within_short_range(long other) {
    // GIVEN
    short actual = (short) other;
    // WHEN
    AssertionError assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, (short) other).create());
  }

  @Test
  void should_fail_if_int_value_is_equal() {
    // GIVEN
    short actual = 0;
    // WHEN
    AssertionError assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualTo(0));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, (short) 0).create());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Short actual = null;
    // WHEN
    AssertionError assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualTo(0L));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

}
