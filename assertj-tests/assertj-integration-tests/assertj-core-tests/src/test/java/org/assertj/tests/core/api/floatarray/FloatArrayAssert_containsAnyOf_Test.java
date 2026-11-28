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
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainAnyOf.shouldContainAnyOf;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.tests.core.testkit.FloatArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class FloatArrayAssert_containsAnyOf_Test {

  private static final float[] ACTUAL = { 6.0f, 8.0f, 10.0f };
  private static final AbsValueComparator<Float> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_contains_one_of_the_given_values() {
    assertThat(ACTUAL).containsAnyOf(1.0f, 2.0f, 8.0f);
  }

  @Test
  void should_pass_if_actual_contains_all_given_values() {
    assertThat(ACTUAL).containsAnyOf(10.0f, 6.0f, 8.0f);
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(emptyArray()).containsAnyOf(emptyArray());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsAnyOf(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null() {
    // GIVEN
    float[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsAnyOf(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    float[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsAnyOf(1.0f, 2.0f));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_any_of_the_given_values() {
    // GIVEN
    float[] values = { 1.0f, 2.0f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsAnyOf(values));
    // THEN
    then(assertionError).hasMessage(shouldContainAnyOf(ACTUAL, values, StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_pass_if_actual_contains_one_of_the_given_values_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).containsAnyOf(1.0f, -8.0f);
  }

  @Test
  void should_fail_if_actual_does_not_contain_any_of_the_given_values_according_to_custom_comparison_strategy() {
    // GIVEN
    float[] values = { -1.0f, -2.0f };
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsAnyOf(values));
    // THEN
    then(assertionError).hasMessage(shouldContainAnyOf(ACTUAL, values, comparisonStrategy).create());
  }

}
