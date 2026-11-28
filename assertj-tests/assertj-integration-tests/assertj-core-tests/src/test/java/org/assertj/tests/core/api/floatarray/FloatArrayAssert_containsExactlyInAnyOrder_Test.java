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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainExactlyInAnyOrder.shouldContainExactlyInAnyOrder;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.FloatArrays.arrayOf;
import static org.assertj.tests.core.testkit.FloatArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.List;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class FloatArrayAssert_containsExactlyInAnyOrder_Test {

  private static final float[] ACTUAL = { 6.0f, 8.0f, 10.0f };
  private static final Comparator<Float> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_actual_contains_given_values_exactly_in_any_order() {
    assertThat(ACTUAL).containsExactlyInAnyOrder(6f, 8f, 10f);
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(emptyArray()).containsExactlyInAnyOrder(emptyArray());
  }

  @Test
  void should_pass_if_actual_contains_given_values_exactly_but_in_different_order() {
    assertThat(ACTUAL).containsExactlyInAnyOrder(6f, 10f, 8f);
  }

  @Test
  void should_pass_if_actual_contains_given_values_exactly_in_any_order_with_duplicates() {
    assertThat(arrayOf(1.0f, 2.0f, 2.0f)).containsExactlyInAnyOrder(2.0f, 2.0f, 1.0f);
  }

  @Test
  void should_fail_if_arrays_have_different_sizes() {
    // GIVEN
    float[] expected = { 6f, 8f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ACTUAL, expected, emptyList(), List.of(10f),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_expected_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_expected_is_null() {
    // GIVEN
    float[] expected = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(expected));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    float[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactlyInAnyOrder(8f));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_exactly() {
    // GIVEN
    float[] expected = { 6f, 8f, 20f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ACTUAL, expected, List.of(20f), List.of(10f),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_actual_contains_all_given_values_but_size_differ() {
    // GIVEN
    float[] expected = { 6f, 8f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ACTUAL, expected, emptyList(), List.of(10f),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_actual_contains_duplicates_and_expected_does_not() {
    // GIVEN
    float[] actual = { 1f, 2f, 3f };
    float[] expected = { 1f, 2f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, emptyList(), List.of(3f),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_expected_contains_duplicates_and_actual_does_not() {
    // GIVEN
    float[] actual = { 1f, 2f };
    float[] expected = { 1f, 2f, 3f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, List.of(3f), emptyList(),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  // ------------------------------------------------------------------------------------------------------------------
  // tests using a custom comparison strategy
  // ------------------------------------------------------------------------------------------------------------------

  @Test
  void should_pass_if_actual_contains_given_values_exactly_in_any_order_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                      .containsExactlyInAnyOrder(6f, -8f, 10f);
  }

  @Test
  void should_pass_if_actual_contains_given_values_exactly_in_different_order_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                      .containsExactlyInAnyOrder(-6f, 10f, 8f);
  }

  @Test
  void should_fail_if_expected_is_empty_and_actual_is_not_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactlyInAnyOrder(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_expected_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    float[] expected = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactlyInAnyOrder(expected));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    float[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactlyInAnyOrder(-8f));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_exactly_according_to_custom_comparison_strategy() {
    // GIVEN
    float[] expected = { 6f, -8f, 20f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ACTUAL, expected, List.of(20f), List.of(10f),
                                                                   ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_contains_all_given_values_but_size_differ_according_to_custom_comparison_strategy() {
    // GIVEN
    float[] expected = { 6f, 8f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ACTUAL, expected, emptyList(), List.of(10f),
                                                                   ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_contains_duplicates_and_expected_does_not_according_to_custom_comparison_strategy() {
    // GIVEN
    float[] actual = { 1f, 2f, 3f };
    float[] expected = { 1f, 2f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, emptyList(), List.of(3f),
                                                                   ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_expected_contains_duplicates_and_actual_does_not_according_to_custom_comparison_strategy() {
    // GIVEN
    float[] actual = { 1f, 2f };
    float[] expected = { 1f, 2f, 3f };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, List.of(3f), emptyList(),
                                                                   ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
