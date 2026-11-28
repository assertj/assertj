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
package org.assertj.tests.core.api.doublearray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.withPrecision;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainOnly.shouldContainOnly;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.Lists.newArrayList;
import static org.assertj.tests.core.testkit.DoubleArrays.arrayOf;
import static org.assertj.tests.core.testkit.DoubleArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class DoubleArrayAssert_containsOnly_Test {

  private static final double[] ACTUAL = { 6.0, 8.0, 10.0 };
  private static final AbsValueComparator<Double> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_contains_given_values_only() {
    assertThat(ACTUAL).containsOnly(6.0, 8.0, 10.0);
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_in_different_order() {
    assertThat(ACTUAL).containsOnly(10.0, 8.0, 6.0);
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_more_than_once() {
    // GIVEN
    double[] actual = arrayOf(6.0, 8.0, 10.0, 8.0, 8.0, 8.0);
    // WHEN/THEN
    then(actual).containsOnly(6.0, 8.0, 10.0);
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_even_if_duplicated() {
    assertThat(ACTUAL).containsOnly(6.0, 8.0, 10.0, 6.0, 8.0, 10.0);
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(emptyArray()).containsOnly(emptyArray());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsOnly(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null() {
    // GIVEN
    double[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsOnly(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    double[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnly(8.0));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_only() {
    // GIVEN
    double[] expected = { 6.0, 8.0, 20.0 };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsOnly(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainOnly(ACTUAL, expected, newArrayList(20.0), newArrayList(10.0)).create());
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).containsOnly(6.0, -8.0, 10.0);
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_in_different_order_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).containsOnly(10.0, -8.0, 6.0);
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_more_than_once_according_to_custom_comparison_strategy() {
    // GIVEN
    double[] actual = arrayOf(6.0, -8.0, 10.0, -8.0, -8.0, -8.0);
    // WHEN/THEN
    then(actual).usingElementComparator(ABS_VALUE_COMPARATOR).containsOnly(6.0, -8.0, 10.0);
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_even_if_duplicated_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).containsOnly(6.0, -8.0, 10.0, 6.0, -8.0, 10.0);
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsOnly(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    double[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsOnly(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    double[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsOnly(-8.0));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_only_according_to_custom_comparison_strategy() {
    // GIVEN
    double[] expected = { 6.0, -8.0, 20.0 };
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsOnly(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainOnly(ACTUAL, expected, newArrayList(20.0), newArrayList(10.0),
                                                      comparisonStrategy).create());
  }

  @Test
  void should_pass_with_precision_specified_as_last_argument() {
    // GIVEN
    double[] actual = arrayOf(1.0, 2.0);
    // WHEN/THEN
    then(actual).containsOnly(arrayOf(1.01, 2.0), withPrecision(0.1));
  }

  @Test
  void should_pass_with_precision_specified_in_comparator() {
    // GIVEN
    double[] actual = arrayOf(1.0, 2.0);
    // WHEN/THEN
    then(actual).usingComparatorWithPrecision(0.1)
                .containsOnly(1.01, 2.0);
  }

  @Test
  void should_pass_when_multiple_expected_values_are_the_same_according_to_the_given_precision() {
    // GIVEN
    double[] actual = arrayOf(-1.71, -1.51, -1.51);
    // WHEN/THEN
    then(actual).containsOnly(arrayOf(-1.7, -1.6), within(0.1));
  }

  @Test
  void should_pass_even_if_multiple_expected_values_are_the_same_according_to_the_given_precision() {
    // GIVEN
    double[] actual = arrayOf(-1.71, -1.51);
    // WHEN/THEN
    then(actual).containsOnly(arrayOf(-1.7, -1.6), within(0.1));
  }

  @Test
  void should_pass_when_multiple_expected_values_are_the_same() {
    // GIVEN
    double[] actual = arrayOf(-1.71, -1.71);
    // WHEN/THEN
    then(actual).containsOnly(arrayOf(-1.71, -1.71))
                .containsOnly(arrayOf(-1.71));
  }

}
