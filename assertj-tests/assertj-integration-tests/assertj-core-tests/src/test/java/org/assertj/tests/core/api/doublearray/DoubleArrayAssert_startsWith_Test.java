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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldStartWith.shouldStartWith;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.DoubleArrays.arrayOf;
import static org.assertj.tests.core.testkit.DoubleArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class DoubleArrayAssert_startsWith_Test {

  private static final double[] ACTUAL = arrayOf(6d, 8d, 10d, 12d);
  private static final AbsValueComparator<Double> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_throw_error_if_sequence_is_null() {
    // GIVEN
    double[] sequence = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).startsWith(sequence));
    // THEN
    then(npe).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(emptyArray()).startsWith(emptyArray());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).startsWith(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    double[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).startsWith(8d));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_sequence_is_bigger_than_actual() {
    // GIVEN
    double[] sequence = { 6d, 8d, 10d, 12d, 20d, 22d };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).startsWith(sequence));
    // THEN
    then(assertionError).hasMessage(shouldStartWith(ACTUAL, sequence).create());
  }

  @Test
  void should_fail_if_actual_does_not_start_with_sequence() {
    // GIVEN
    double[] sequence = { 8d, 10d };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).startsWith(sequence));
    // THEN
    then(assertionError).hasMessage(shouldStartWith(ACTUAL, sequence).create());
  }

  @Test
  void should_fail_if_actual_starts_with_first_elements_of_sequence_only() {
    // GIVEN
    double[] sequence = { 6d, 20d };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).startsWith(sequence));
    // THEN
    then(assertionError).hasMessage(shouldStartWith(ACTUAL, sequence).create());
  }

  @Test
  void should_pass_if_actual_starts_with_sequence() {
    assertThat(ACTUAL).startsWith(6d, 8d, 10d);
  }

  @Test
  void should_pass_if_actual_and_sequence_are_equal() {
    assertThat(ACTUAL).startsWith(6d, 8d, 10d, 12d);
  }

  @Test
  void should_throw_error_if_sequence_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    double[] sequence = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                .startsWith(sequence));
    // THEN
    then(npe).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .startsWith(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    double[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .startsWith(-8d));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_sequence_is_bigger_than_actual_according_to_custom_comparison_strategy() {
    // GIVEN
    double[] sequence = { 6d, -8d, 10d, 12d, 20d, 22d };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .startsWith(sequence));
    // THEN
    then(assertionError).hasMessage(shouldStartWith(ACTUAL, sequence, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_does_not_start_with_sequence_according_to_custom_comparison_strategy() {
    // GIVEN
    double[] sequence = { -8d, 10d };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .startsWith(sequence));
    // THEN
    then(assertionError).hasMessage(shouldStartWith(ACTUAL, sequence, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_starts_with_first_elements_of_sequence_only_according_to_custom_comparison_strategy() {
    // GIVEN
    double[] sequence = { 6d, 20d };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .startsWith(sequence));
    // THEN
    then(assertionError).hasMessage(shouldStartWith(ACTUAL, sequence, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_pass_if_actual_starts_with_sequence_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).startsWith(6d, -8d, 10d);
  }

  @Test
  void should_pass_if_actual_and_sequence_are_equal_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).startsWith(6d, -8d, 10d, 12d);
  }

  @Test
  void should_pass_with_precision_specified_as_last_argument() {
    // GIVEN
    double[] actual = arrayOf(1.0, 2.0, 3.0);
    // WHEN/THEN
    then(actual).startsWith(arrayOf(1.01, 2.0), withPrecision(0.1));
  }

  @Test
  void should_pass_with_precision_specified_in_comparator() {
    // GIVEN
    double[] actual = arrayOf(1.0, 2.0, 3.0);
    // WHEN/THEN
    then(actual).usingComparatorWithPrecision(0.1)
                .startsWith(1.01, 2.0);
  }

}
