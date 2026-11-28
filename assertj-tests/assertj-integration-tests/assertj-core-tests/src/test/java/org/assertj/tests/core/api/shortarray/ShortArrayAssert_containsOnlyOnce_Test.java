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
package org.assertj.tests.core.api.shortarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainsOnlyOnce.shouldContainsOnlyOnce;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.ShortArrays.arrayOf;
import static org.assertj.tests.core.testkit.ShortArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author William Delanoue
class ShortArrayAssert_containsOnlyOnce_Test {

  private static final short[] ACTUAL = { 6, 8, 10 };
  private static final Comparator<Short> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_actual_contains_given_values_only_once() {
    assertThat(ACTUAL).containsOnlyOnce((short) 6, (short) 8, (short) 10);
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_once_in_different_order() {
    assertThat(ACTUAL).containsOnlyOnce((short) 10, (short) 8, (short) 6);
  }

  @Test
  void should_fail_if_actual_contains_given_values_more_than_once() {
    // GIVEN
    short[] actual = arrayOf(6, -8, 10, -6, -8, 10, -8, 6);
    short[] expected = { 6, -8, 20 };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnlyOnce(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(actual, expected, newLinkedHashSet((short) 20),
                                                           newLinkedHashSet((short) 6, (short) -8)).create());
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_once_even_if_duplicated() {
    assertThat(ACTUAL).containsOnlyOnce((short) 6, (short) 8, (short) 10, (short) 6, (short) 8, (short) 10);
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(emptyArray()).containsOnlyOnce(emptyArray());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsOnlyOnce(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null() {
    // GIVEN
    short[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsOnlyOnce(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    short[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnlyOnce((short) 8));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_only_once() {
    // GIVEN
    short[] expected = { 6, 8, 20 };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsOnlyOnce(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(ACTUAL, expected, newLinkedHashSet((short) 20),
                                                           newLinkedHashSet()).create());
  }

  // ------------------------------------------------------------------------------------------------------------------
  // tests using a custom comparison strategy
  // ------------------------------------------------------------------------------------------------------------------

  @Test
  void should_pass_if_actual_contains_given_values_only_once_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                      .containsOnlyOnce((short) 6, (short) -8, (short) 10);
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_once_in_different_order_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                      .containsOnlyOnce((short) 10, (short) -8, (short) 6);
  }

  @Test
  void should_fail_if_actual_contains_given_values_more_than_once_according_to_custom_comparison_strategy() {
    // GIVEN
    short[] actual = arrayOf(6, -8, 10, -6, -8, 10, -8);
    short[] expected = { 6, -8, 20 };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsOnlyOnce(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(actual, expected, newLinkedHashSet((short) 20),
                                                           newLinkedHashSet((short) 6, (short) -8),
                                                           ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_once_even_if_duplicated_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                      .containsOnlyOnce((short) 6, (short) 8, (short) 10, (short) 6, (short) -8, (short) 10);
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsOnlyOnce(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    short[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsOnlyOnce(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    short[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsOnlyOnce((short) -8));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_only_once_according_to_custom_comparison_strategy() {
    // GIVEN
    short[] expected = { 6, -8, 20 };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsOnlyOnce(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(ACTUAL, expected, newLinkedHashSet((short) 20), newLinkedHashSet(),
                                                           ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
