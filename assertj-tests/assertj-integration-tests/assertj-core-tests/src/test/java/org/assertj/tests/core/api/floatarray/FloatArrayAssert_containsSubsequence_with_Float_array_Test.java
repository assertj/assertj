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
import static org.assertj.core.error.ShouldContainSubsequence.shouldContainSubsequence;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.testkit.FloatArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.junit.jupiter.api.Test;

/// @author Omar Morales Ortega
class FloatArrayAssert_containsSubsequence_with_Float_array_Test {

  @Test
  void should_fail_if_values_is_null() {
    // GIVEN
    Float[] subsequence = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(arrayOf(1.0f, 2.0f)).containsSubsequence(subsequence));
    // THEN
    then(exception).hasMessage(shouldNotBeNull("subsequence").create());
  }

  @Test
  void should_pass_if_actual_contains_subsequence() {
    assertThat(arrayOf(1.0f, 2.0f, 3.0f)).containsSubsequence(new Float[] { 1.0f, 3.0f });
  }

  @Test
  void should_fail_if_actual_does_not_contain_subsequence() {
    // GIVEN
    float[] actual = arrayOf(1.0f, 2.0f, 3.0f);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsSubsequence(new Float[] { 3.0f, 1.0f }));
    // THEN
    then(assertionError).hasMessage(shouldContainSubsequence(actual, arrayOf(3.0f, 1.0f), 1,
                                                             StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_pass_if_values_are_in_range_of_precision() {
    // GIVEN
    Float[] values = { 0.9f, 3.1f };
    // WHEN/THEN
    then(arrayOf(1.0f, 2.0f, 3.0f)).containsSubsequence(values, withPrecision(0.2f));
  }

}
