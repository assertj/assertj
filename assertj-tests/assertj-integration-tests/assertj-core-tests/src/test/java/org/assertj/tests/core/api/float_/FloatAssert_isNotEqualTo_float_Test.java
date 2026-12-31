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
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/// @author Sára Juhošová
class FloatAssert_isNotEqualTo_float_Test {

  private static final AbsValueComparator<Float> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @ParameterizedTest
  @CsvSource({
      "8.0f, 6.0f",
      "1.0f, -1.0f",
      "0.0f, -0.0f",
      "-0.0f, 0.0f",
      "NaN, 1.0f",
      "Infinity, -Infinity"
  })
  void should_pass_using_Float_equals(Float actual, Float other) {
    assertThat(actual).isNotEqualTo(other);
  }

  @Test
  void should_pass_if_actual_is_null() {
    // GIVEN
    Float actual = null;
    // WHEN/THEN
    then(actual).isNotEqualTo(Float.valueOf(8f));
  }

  @Test
  void should_pass_if_floats_are_not_equal_according_to_custom_comparison_strategy() {
    assertThat(8f).usingComparator(ABS_VALUE_COMPARATOR).isNotEqualTo(Float.valueOf(-6f));
  }

  @ParameterizedTest
  @CsvSource({
      "6.0f, 6.0f",
      "-0.0f, -0.0f",
      "NaN, NaN",
      "Infinity, Infinity"
  })
  void should_fail_if_floats_are_equal(Float actual, Float other) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other).create());
  }

  @Test
  void should_fail_if_floats_are_equal_according_to_custom_comparison_strategy() {
    // GIVEN
    Float other = -6f;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6f).usingComparator(ABS_VALUE_COMPARATOR).isNotEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(6f, other, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
