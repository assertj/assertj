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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeSorted.shouldBeSortedAccordingToGivenComparator;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.testkit.DoubleArrays.arrayOf;
import static org.assertj.tests.core.testkit.DoubleArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;

import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class DoubleArrayAssert_isSortedAccordingToComparator_Test {

  private static final Comparator<Double> DOUBLE_DESCENDING_ORDER_COMPARATOR = (double1, double2) -> -double1.compareTo(double2);
  private static final Comparator<Double> DOUBLE_SQUARE_COMPARATOR = Comparator.comparing(aDouble -> aDouble * aDouble);

  @Test
  void should_pass_if_actual_is_sorted_according_to_given_comparator() {
    assertThat(arrayOf(4.0, 3.0, 2.0, 2.0, 1.0)).isSortedAccordingTo(DOUBLE_DESCENDING_ORDER_COMPARATOR);
  }

  @Test
  void should_pass_if_actual_is_sorted_according_to_always_equal_comparator() {
    assertThat(arrayOf(3.0, 1.0, 2.0)).isSortedAccordingTo(alwaysEqual());
  }

  @Test
  void should_pass_if_actual_is_empty_whatever_given_comparator_is() {
    assertThat(emptyArray()).isSortedAccordingTo(DOUBLE_DESCENDING_ORDER_COMPARATOR)
                            .isSortedAccordingTo(DOUBLE_SQUARE_COMPARATOR);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    double[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSortedAccordingTo(DOUBLE_DESCENDING_ORDER_COMPARATOR));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_comparator_is_null() {
    // GIVEN
    Comparator<Double> comparator = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(emptyArray()).isSortedAccordingTo(comparator));
    // THEN
    then(npe).isNotNull();
  }

  @Test
  void should_fail_if_actual_is_not_sorted_according_to_given_comparator() {
    // GIVEN
    double[] actual = arrayOf(3.0, 2.0, 1.0, 9.0);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSortedAccordingTo(DOUBLE_DESCENDING_ORDER_COMPARATOR));
    // THEN
    then(assertionError).hasMessage(shouldBeSortedAccordingToGivenComparator(2, actual,
                                                                             DOUBLE_DESCENDING_ORDER_COMPARATOR).create());
  }

}
