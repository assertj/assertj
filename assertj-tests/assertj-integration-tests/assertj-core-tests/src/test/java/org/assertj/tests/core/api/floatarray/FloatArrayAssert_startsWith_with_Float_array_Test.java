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
package org.assertj.tests.core.api.floatarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.withPrecision;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.error.ShouldStartWith.shouldStartWith;
import static org.assertj.tests.core.testkit.FloatArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author Omar Morales Ortega
class FloatArrayAssert_startsWith_with_Float_array_Test {

  private static final float[] ACTUAL = arrayOf(1.0f, 2.0f, 3.0f);

  @Test
  void should_fail_if_values_is_null() {
    // GIVEN
    Float[] sequence = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).startsWith(sequence));
    // THEN
    then(npe).hasMessage(shouldNotBeNull("sequence").create());
  }

  @Test
  void should_pass_if_actual_starts_with_sequence() {
    assertThat(ACTUAL).startsWith(new Float[] { 1.0f, 2.0f });
  }

  @Test
  void should_fail_if_actual_does_not_start_with_sequence() {
    // GIVEN
    Float[] sequence = { 2.0f, 3.0f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).startsWith(sequence));
    // THEN
    then(assertionError).hasMessage(shouldStartWith(ACTUAL, arrayOf(2.0f, 3.0f)).create());
  }

  @Test
  void should_pass_if_values_are_in_range_of_precision() {
    // GIVEN
    Float[] values = { 1.009f, 1.999f };
    // WHEN/THEN
    then(ACTUAL).startsWith(values, withPrecision(0.02f));
  }

}
