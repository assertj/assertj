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
package org.assertj.tests.core.api.atomic.integerarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainsOnlyOnce.shouldContainsOnlyOnce;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.IntArrays.arrayOf;
import static org.assertj.tests.core.testkit.IntArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.AtomicIntegerArray;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class AtomicIntegerArrayAssert_containsOnlyOnce_Test {

  private static final int[] ACTUAL_VALUES = { 6, 8, 10 };
  private static final AtomicIntegerArray ACTUAL = new AtomicIntegerArray(ACTUAL_VALUES);
  private static final AbsValueComparator<Integer> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_contains_given_values_only_once() {
    assertThat(ACTUAL).containsOnlyOnce(6, 8);
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_once_even_if_duplicated() {
    assertThat(ACTUAL).containsOnlyOnce(6, 8, 6, 8);
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(new AtomicIntegerArray(emptyArray())).containsOnlyOnce(emptyArray());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsOnlyOnce(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL_VALUES).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null() {
    // GIVEN
    int[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsOnlyOnce(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicIntegerArray actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnlyOnce(8));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_contains_given_values_more_than_once() {
    // GIVEN
    int[] actualValues = arrayOf(6, -8, 10, -6, -8, 10, -8, 6);
    var actual = new AtomicIntegerArray(actualValues);
    int[] expected = { 6, -8, 20 };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnlyOnce(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(actualValues, expected, newLinkedHashSet(20),
                                                           newLinkedHashSet(6, -8),
                                                           StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values() {
    // GIVEN
    int[] expected = { 6, 8, 20 };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsOnlyOnce(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(ACTUAL_VALUES, expected, newLinkedHashSet(20),
                                                           newLinkedHashSet(), StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_once_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).containsOnlyOnce(-6, 8, -10);
  }

  @Test
  void should_fail_if_actual_contains_given_values_more_than_once_according_to_custom_comparison_strategy() {
    // GIVEN
    int[] actualValues = arrayOf(6, -8, 10, -6, -8, 10, -8);
    var actual = new AtomicIntegerArray(actualValues);
    int[] expected = { 6, -8, 20 };
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsOnlyOnce(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(actualValues, expected, newLinkedHashSet(20),
                                                           newLinkedHashSet(6, -8), comparisonStrategy).create());
  }

}
