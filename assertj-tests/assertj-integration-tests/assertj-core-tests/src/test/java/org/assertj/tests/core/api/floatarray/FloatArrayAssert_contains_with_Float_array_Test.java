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
import static org.assertj.core.error.ShouldContain.shouldContain;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.FloatArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author Omar Morales Ortega
class FloatArrayAssert_contains_with_Float_array_Test {

  private static final float[] ACTUAL = { 6.0f, 8.0f, 10.0f };

  @Test
  void should_pass_if_actual_contains_given_values() {
    assertThat(ACTUAL).contains(new Float[] { 10.0f, 6.0f });
  }

  @Test
  void should_fail_if_values_is_null() {
    // GIVEN
    Float[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).contains(values));
    // THEN
    then(exception).hasMessage(shouldNotBeNull("values").create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values() {
    // GIVEN
    Float[] values = { 6.0f, 20.0f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).contains(values));
    // THEN
    then(assertionError).hasMessage(shouldContain(ACTUAL, arrayOf(6.0f, 20.0f), newLinkedHashSet(20.0f)).create());
  }

  @Test
  void should_pass_if_values_are_in_range_of_precision() {
    // GIVEN
    Float[] values = { 2.0f, 3.0f, 0.9f };
    // WHEN/THEN
    then(arrayOf(1.0f, 2.0f, 3.0f)).contains(values, withPrecision(0.2f));
  }

}
