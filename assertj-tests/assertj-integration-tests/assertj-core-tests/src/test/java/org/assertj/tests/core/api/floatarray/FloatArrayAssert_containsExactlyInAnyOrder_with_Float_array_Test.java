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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContainExactlyInAnyOrder.shouldContainExactlyInAnyOrder;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.testkit.FloatArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.junit.jupiter.api.Test;

/// @author Omar Morales Ortega
class FloatArrayAssert_containsExactlyInAnyOrder_with_Float_array_Test {

  @Test
  void should_fail_if_values_is_null() {
    // GIVEN
    Float[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(arrayOf(1.0f, 2.0f)).containsExactlyInAnyOrder(values));
    // THEN
    then(exception).hasMessage(shouldNotBeNull("values").create());
  }

  @Test
  void should_pass_if_actual_contains_given_values_exactly_in_any_order() {
    assertThat(arrayOf(1.0f, 2.0f)).containsExactlyInAnyOrder(new Float[] { 2.0f, 1.0f });
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_exactly() {
    // GIVEN
    float[] actual = arrayOf(1.0f, 2.0f);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactlyInAnyOrder(new Float[] { 1.0f, 3.0f }));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, arrayOf(1.0f, 3.0f), List.of(3.0f), List.of(2.0f),
                                                                   StandardComparisonStrategy.instance()).create());
  }

}
