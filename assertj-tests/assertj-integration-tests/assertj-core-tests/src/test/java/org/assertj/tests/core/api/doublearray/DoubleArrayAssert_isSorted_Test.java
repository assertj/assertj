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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeSorted.shouldBeSorted;
import static org.assertj.core.error.ShouldBeSorted.shouldBeSortedAccordingToGivenComparator;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.DoubleArrays.arrayOf;
import static org.assertj.tests.core.testkit.DoubleArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class DoubleArrayAssert_isSorted_Test {

  private static final AbsValueComparator<Double> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_is_sorted_in_ascending_order() {
    assertThat(arrayOf(1.0, 2.0, 3.0, 4.0, 4.0)).isSorted();
  }

  @Test
  void should_pass_if_actual_is_empty() {
    assertThat(emptyArray()).isSorted();
  }

  @Test
  void should_pass_if_actual_contains_only_one_element() {
    assertThat(arrayOf(1.0)).isSorted();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    double[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSorted());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_not_sorted_in_ascending_order() {
    // GIVEN
    double[] actual = arrayOf(1.0, 3.0, 2.0);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSorted());
    // THEN
    then(assertionError).hasMessage(shouldBeSorted(1, actual).create());
  }

  @Test
  void should_pass_if_actual_is_sorted_in_ascending_order_according_to_custom_comparison_strategy() {
    assertThat(arrayOf(1.0, -2.0, 3.0, -4.0, 4.0)).usingElementComparator(ABS_VALUE_COMPARATOR).isSorted();
  }

  @Test
  void should_pass_if_actual_is_empty_whatever_custom_comparison_strategy_is() {
    assertThat(emptyArray()).usingElementComparator(ABS_VALUE_COMPARATOR).isSorted();
  }

  @Test
  void should_pass_if_actual_contains_only_one_element_according_to_custom_comparison_strategy() {
    assertThat(arrayOf(1.0)).usingElementComparator(ABS_VALUE_COMPARATOR).isSorted();
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    double[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .isSorted());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_not_sorted_in_ascending_order_according_to_custom_comparison_strategy() {
    // GIVEN
    double[] actual = arrayOf(1.0, 3.0, 2.0);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .isSorted());
    // THEN
    then(assertionError).hasMessage(shouldBeSortedAccordingToGivenComparator(1, actual, ABS_VALUE_COMPARATOR).create());
  }

}
