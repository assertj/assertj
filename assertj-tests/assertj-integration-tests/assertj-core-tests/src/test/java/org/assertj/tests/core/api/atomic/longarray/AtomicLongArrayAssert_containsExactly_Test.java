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
package org.assertj.tests.core.api.atomic.longarray;

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainExactly.elementsDifferAtIndex;
import static org.assertj.core.error.ShouldContainExactly.shouldContainExactly;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.LongArrays.arrayOf;
import static org.assertj.tests.core.testkit.LongArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;
import java.util.concurrent.atomic.AtomicLongArray;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class AtomicLongArrayAssert_containsExactly_Test {

  private static final long[] ACTUAL_VALUES = { 6L, 8L, 10L };
  private static final AtomicLongArray ACTUAL = new AtomicLongArray(ACTUAL_VALUES);
  private static final AbsValueComparator<Long> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_actual_contains_given_values_exactly() {
    assertThat(ACTUAL).containsExactly(6L, 8L, 10L);
  }

  @Test
  void should_pass_if_actual_contains_given_values_exactly_with_duplicates() {
    assertThat(new AtomicLongArray(arrayOf(6L, 8L, 8L))).containsExactly(6L, 8L, 8L);
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(new AtomicLongArray(emptyArray())).containsExactly(emptyArray());
  }

  @Test
  void should_fail_if_actual_contains_given_values_exactly_but_in_different_order() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(6L, 10L, 8L));
    // THEN
    then(assertionError).hasMessage(elementsDifferAtIndex(8L, 10L, 1, StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_arrays_have_different_sizes() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(6L, 8L));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL_VALUES, List.of(6L, 8L), emptyList(), List.of(10L),
                                                         StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_exactly() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(6L, 8L, 20L));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL_VALUES, List.of(6L, 8L, 20L), List.of(20L),
                                                         List.of(10L), StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL_VALUES).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null() {
    // GIVEN
    long[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsExactly(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicLongArray actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactly(8L));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_pass_if_actual_contains_given_values_exactly_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).containsExactly(-6L, 8L, -10L);
  }

  @Test
  void should_fail_if_actual_contains_given_values_exactly_but_in_different_order_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactly(-6L, 10L, 8L));
    // THEN
    then(assertionError).hasMessage(elementsDifferAtIndex(8L, 10L, 1, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_exactly_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactly(6L, -8L, 20L));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL_VALUES, List.of(6L, -8L, 20L), List.of(20L),
                                                         List.of(10L), ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
