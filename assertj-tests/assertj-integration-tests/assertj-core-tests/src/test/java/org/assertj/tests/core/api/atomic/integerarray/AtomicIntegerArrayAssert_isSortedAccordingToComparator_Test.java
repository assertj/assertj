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
import static org.assertj.core.error.ShouldBeSorted.shouldBeSortedAccordingToGivenComparator;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.testkit.IntArrays.arrayOf;
import static org.assertj.tests.core.testkit.IntArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicIntegerArray;

import org.junit.jupiter.api.Test;

class AtomicIntegerArrayAssert_isSortedAccordingToComparator_Test {

  private static final Comparator<Integer> DESCENDING_ORDER_COMPARATOR = Comparator.reverseOrder();

  @Test
  void should_pass_if_actual_is_sorted_according_to_given_comparator() {
    assertThat(new AtomicIntegerArray(arrayOf(4, 3, 2, 2, 1))).isSortedAccordingTo(DESCENDING_ORDER_COMPARATOR);
  }

  @Test
  void should_pass_if_actual_is_sorted_according_to_always_equal_comparator() {
    assertThat(new AtomicIntegerArray(arrayOf(3, 1, 2))).isSortedAccordingTo(alwaysEqual());
  }

  @Test
  void should_pass_if_actual_is_empty_whatever_given_comparator_is() {
    assertThat(new AtomicIntegerArray(emptyArray())).isSortedAccordingTo(DESCENDING_ORDER_COMPARATOR);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicIntegerArray actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSortedAccordingTo(DESCENDING_ORDER_COMPARATOR));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_throw_error_if_comparator_is_null() {
    // GIVEN
    Comparator<Integer> comparator = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(new AtomicIntegerArray(emptyArray())).isSortedAccordingTo(comparator));
    // THEN
    then(exception).hasMessage("The given comparator should not be null");
  }

  @Test
  void should_fail_if_actual_is_not_sorted_according_to_given_comparator() {
    // GIVEN
    int[] actualValues = arrayOf(3, 2, 1, 9);
    var actual = new AtomicIntegerArray(actualValues);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSortedAccordingTo(DESCENDING_ORDER_COMPARATOR));
    // THEN
    then(assertionError).hasMessage(shouldBeSortedAccordingToGivenComparator(2, actualValues,
                                                                             DESCENDING_ORDER_COMPARATOR).create());
  }

}
