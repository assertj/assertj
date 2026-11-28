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

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.withPrecision;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainExactly.elementsDifferAtIndex;
import static org.assertj.core.error.ShouldContainExactly.shouldContainExactly;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.FloatArrays.arrayOf;
import static org.assertj.tests.core.testkit.FloatArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.List;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class FloatArrayAssert_containsExactly_Test {

  private static final float[] ACTUAL = { 6.0f, 8.0f, 10.0f };
  private static final Comparator<Float> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_actual_contains_given_values_exactly() {
    assertThat(ACTUAL).containsExactly(6f, 8f, 10f);
  }

  @Test
  void should_pass_if_actual_contains_given_values_exactly_with_duplicates() {
    assertThat(arrayOf(6f, 8f, 8f)).containsExactly(6f, 8f, 8f);
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(emptyArray()).containsExactly(emptyArray());
  }

  @Test
  void should_fail_if_actual_contains_given_values_exactly_but_in_different_order() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(6f, 10f, 8f));
    // THEN
    then(assertionError).hasMessage(elementsDifferAtIndex(8f, 10f, 1).create());
  }

  @Test
  void should_fail_if_arrays_have_different_sizes() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(6f, 8f));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL, List.of(6f, 8f), emptyList(), List.of(10f)).create());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null() {
    // GIVEN
    float[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsExactly(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    float[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactly(8f));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_exactly() {
    // GIVEN
    float[] expected = { 6f, 8f, 20f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL, List.of(6f, 8f, 20f), List.of(20f), List.of(10f)).create());
  }

  @Test
  void should_fail_if_actual_contains_all_given_values_but_size_differ() {
    // GIVEN
    float[] expected = { 6f, 8f, 10f, 10f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL, List.of(6f, 8f, 10f, 10f), List.of(10f),
                                                         emptyList()).create());
  }

  @Test
  void should_pass_with_precision_specified_as_last_argument() {
    assertThat(arrayOf(1.0f, 2.0f)).containsExactly(arrayOf(1.01f, 2.0f), withPrecision(0.1f));
  }

  @Test
  void should_pass_when_multiple_expected_values_are_the_same_according_to_the_given_precision() {
    assertThat(arrayOf(-1.71f, -1.51f, -1.51f)).containsExactly(arrayOf(-1.7f, -1.6f, -1.4101f), within(0.1f));
  }

  @Test
  void should_pass_with_precision_specified_in_comparator() {
    assertThat(arrayOf(1.0f, 2.0f)).usingComparatorWithPrecision(0.1f)
                                   .containsExactly(1.01f, 2.0f);
  }

  // ------------------------------------------------------------------------------------------------------------------
  // tests using a custom comparison strategy
  // ------------------------------------------------------------------------------------------------------------------

  @Test
  void should_pass_if_actual_contains_given_values_exactly_according_to_custom_comparison_strategy() {
    assertThat(arrayOf(6, -8, 8)).usingElementComparator(ABS_VALUE_COMPARATOR)
                                 .containsExactly(6f, -8f, 8f);
  }

  @Test
  void should_fail_if_actual_contains_given_values_exactly_but_in_different_order_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactly(-6f, 10f, 8f));
    // THEN
    then(assertionError).hasMessage(elementsDifferAtIndex(8f, 10f, 1, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactly(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    float[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactly(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    float[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactly(-8f));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_exactly_according_to_custom_comparison_strategy() {
    // GIVEN
    float[] expected = { 6f, -8f, 20f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactly(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL, List.of(6f, -8f, 20f), List.of(20f), List.of(10f),
                                                         ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_contains_all_given_values_but_size_differ_according_to_custom_comparison_strategy() {
    // GIVEN
    float[] expected = { 6f, 8f, 10f, 10f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactly(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL, List.of(6f, 8f, 10f, 10f), List.of(10f), emptyList(),
                                                         ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
