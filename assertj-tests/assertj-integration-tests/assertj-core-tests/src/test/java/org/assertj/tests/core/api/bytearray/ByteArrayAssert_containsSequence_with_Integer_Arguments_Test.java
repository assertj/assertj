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
package org.assertj.tests.core.api.bytearray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainSequence.shouldContainSequence;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.ByteArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.assertj.tests.core.testkit.ByteArrays;
import org.assertj.tests.core.testkit.IntArrays;
import org.junit.jupiter.api.Test;

class ByteArrayAssert_containsSequence_with_Integer_Arguments_Test {

  private static final byte[] ACTUAL = arrayOf(6, 8, 10, 12);
  private static final AbsValueComparator<Byte> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void invoke_api_like_user() {
    assertThat(new byte[] { 1, 2, 3, 4 }).containsSequence(2, 3);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    byte[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsSequence(8));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_throw_error_if_sequence_is_null() {
    // GIVEN
    int[] sequence = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsSequence(sequence));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(ByteArrays.emptyArray()).containsSequence(IntArrays.emptyArray());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsSequence(IntArrays.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_fail_if_sequence_is_bigger_than_actual() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsSequence(6, 8, 10, 12, 20, 22));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(ACTUAL, arrayOf(6, 8, 10, 12, 20, 22)).create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_whole_sequence() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsSequence(6, 20));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(ACTUAL, arrayOf(6, 20)).create());
  }

  @Test
  void should_fail_if_actual_contains_first_elements_of_sequence() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsSequence(6, 20, 22));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(ACTUAL, arrayOf(6, 20, 22)).create());
  }

  @Test
  void should_pass_if_actual_contains_sequence() {
    assertThat(ACTUAL).containsSequence(6, 8);
  }

  @Test
  void should_pass_if_actual_and_sequence_are_equal() {
    assertThat(ACTUAL).containsSequence(6, 8, 10, 12);
  }

  // ------------------------------------------------------------------------------------------------------------------
  // tests using a custom comparison strategy
  // ------------------------------------------------------------------------------------------------------------------

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    byte[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsSequence(-8));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_throw_error_if_sequence_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    int[] sequence = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsSequence(sequence));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsSequence(IntArrays.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_fail_if_sequence_is_bigger_than_actual_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsSequence(6, -8, 10, 12, 20, 22));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(ACTUAL, arrayOf(6, -8, 10, 12, 20, 22),
                                                          ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_whole_sequence_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsSequence(6, 20));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(ACTUAL, arrayOf(6, 20), ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_contains_first_elements_of_sequence_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsSequence(6, 20, 22));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(ACTUAL, arrayOf(6, 20, 22), ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_pass_if_actual_contains_sequence_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).containsSequence(6, -8);
  }

  @Test
  void should_pass_if_actual_and_sequence_are_equal_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).containsSequence(6, -8, 10, 12);
  }

}
