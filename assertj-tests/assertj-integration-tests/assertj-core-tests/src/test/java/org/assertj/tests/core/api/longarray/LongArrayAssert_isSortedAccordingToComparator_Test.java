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
package org.assertj.tests.core.api.longarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeSorted.shouldBeSortedAccordingToGivenComparator;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.testkit.LongArrays.arrayOf;
import static org.assertj.tests.core.testkit.LongArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;

import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class LongArrayAssert_isSortedAccordingToComparator_Test {

  private static final Comparator<Long> LONG_DESCENDING_ORDER_COMPARATOR = (long1, long2) -> -long1.compareTo(long2);
  private static final Comparator<Long> LONG_SQUARE_COMPARATOR = Comparator.comparing(aLong -> aLong * aLong);

  @Test
  void should_pass_if_actual_is_sorted_according_to_given_comparator() {
    assertThat(arrayOf(4L, 3L, 2L, 2L, 1L)).isSortedAccordingTo(LONG_DESCENDING_ORDER_COMPARATOR);
  }

  @Test
  void should_pass_if_actual_is_sorted_according_to_always_equal_comparator() {
    assertThat(arrayOf(3L, 1L, 2L)).isSortedAccordingTo(alwaysEqual());
  }

  @Test
  void should_pass_if_actual_is_empty_whatever_given_comparator_is() {
    assertThat(emptyArray()).isSortedAccordingTo(LONG_DESCENDING_ORDER_COMPARATOR)
                            .isSortedAccordingTo(LONG_SQUARE_COMPARATOR);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    long[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSortedAccordingTo(LONG_DESCENDING_ORDER_COMPARATOR));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_comparator_is_null() {
    // GIVEN
    Comparator<Long> comparator = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(emptyArray()).isSortedAccordingTo(comparator));
    // THEN
    then(npe).isNotNull();
  }

  @Test
  void should_fail_if_actual_is_not_sorted_according_to_given_comparator() {
    // GIVEN
    long[] actual = arrayOf(3L, 2L, 1L, 9L);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSortedAccordingTo(LONG_DESCENDING_ORDER_COMPARATOR));
    // THEN
    then(assertionError).hasMessage(shouldBeSortedAccordingToGivenComparator(2, actual,
                                                                             LONG_DESCENDING_ORDER_COMPARATOR).create());
  }

}
