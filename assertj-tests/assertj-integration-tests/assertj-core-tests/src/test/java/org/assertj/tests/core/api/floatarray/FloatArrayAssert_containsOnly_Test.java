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

import static org.assertj.core.api.Assertions.withPrecision;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.FloatArrays.arrayOf;

import org.junit.jupiter.api.Test;

/// Tests the precision variants of the [org.assertj.core.api.AbstractFloatArrayAssert] `containsOnly` assertions, the common
/// cases being covered by `ArrayAssert_containsOnly_Test`.
///
/// @author Alex Ruiz
/// @author Joel Costigliola
class FloatArrayAssert_containsOnly_Test {

  @Test
  void should_pass_with_precision_specified_as_last_argument() {
    // GIVEN
    float[] actual = arrayOf(1.0f, 2.0f, 3.0f);
    // WHEN/THEN
    then(actual).containsOnly(arrayOf(0.91f, 2.0f, 3.09f), withPrecision(0.1f));
  }

  @Test
  void should_pass_with_precision_specified_in_comparator() {
    // GIVEN
    float[] actual = arrayOf(1.0f, 2.0f, 3.0f);
    // WHEN/THEN
    then(actual).usingComparatorWithPrecision(0.1f)
                .containsOnly(0.91f, 2.0f, 3.09f);
  }

  @Test
  void should_pass_when_multiple_expected_values_are_the_same_according_to_the_given_precision() {
    // GIVEN
    float[] actual = arrayOf(-1.71f, -1.51f, -1.51f);
    // WHEN/THEN
    then(actual).containsOnly(arrayOf(-1.7f, -1.6f), within(0.1f));
  }

  @Test
  void should_pass_even_if_multiple_expected_values_are_the_same_according_to_the_given_precision() {
    // GIVEN
    float[] actual = arrayOf(-1.71f, -1.51f);
    // WHEN/THEN
    then(actual).containsOnly(arrayOf(-1.7f, -1.6f), within(0.1f));
  }

}
