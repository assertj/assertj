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
import static org.assertj.core.api.Assertions.withPrecision;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.FloatArrays.arrayOf;

import org.junit.jupiter.api.Test;

/// Tests the precision variants of the [org.assertj.core.api.AbstractFloatArrayAssert] `containsSubsequence` assertions,
/// the common cases being covered by `ArrayAssert_containsSubsequence_Test`.
///
/// @author Marcin Mikosik
class FloatArrayAssert_containsSubsequence_Test {

  @Test
  void should_pass_with_precision_specified_as_last_argument_using_float() {
    assertThat(arrayOf(1.0f, 2.0f, 3.0f)).containsSubsequence(arrayOf(0.91f, 3.09f), withPrecision(0.1f));
  }

  @Test
  void should_pass_with_precision_specified_as_last_argument_using_Float() {
    // GIVEN
    float[] actual = arrayOf(1.0f, 2.0f, 3.0f);
    Float[] expected = { 0.91f, 3.09f };
    // WHEN/THEN
    then(actual).containsSubsequence(expected, withPrecision(0.1f));
  }

  @Test
  void should_pass_with_precision_specified_in_comparator() {
    assertThat(arrayOf(1.0f, 2.0f, 3.0f)).usingComparatorWithPrecision(0.1f)
                                         .containsSubsequence(0.91f, 3.09f);
  }

}
