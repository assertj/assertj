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

class AtomicLongArrayAssert_hasArray_Test {

  private static final long[] ACTUAL_VALUES = { 1L, 2L, 3L };
  private static final AtomicLongArray ACTUAL = new AtomicLongArray(ACTUAL_VALUES);
  private static final AbsValueComparator<Long> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_has_given_array() {
    assertThat(ACTUAL).hasArray(arrayOf(1L, 2L, 3L));
  }

  @Test
  void should_pass_if_actual_and_given_array_are_empty() {
    assertThat(new AtomicLongArray(emptyArray())).hasArray(emptyArray());
  }

  @Test
  void should_fail_if_actual_has_given_values_but_in_different_order() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasArray(arrayOf(1L, 3L, 2L)));
    // THEN
    then(assertionError).hasMessage(elementsDifferAtIndex(2L, 3L, 1, StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_actual_does_not_have_given_array() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasArray(arrayOf(1L, 2L)));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL_VALUES, List.of(1L, 2L), emptyList(), List.of(3L),
                                                         StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_given_array_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasArray(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL_VALUES).create());
  }

  @Test
  void should_throw_error_if_given_array_is_null() {
    // GIVEN
    long[] expected = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).hasArray(expected));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicLongArray actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasArray(arrayOf(1L)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_honor_the_given_element_comparator() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).hasArray(arrayOf(-1L, 2L, 3L));
  }

  @Test
  void should_fail_if_actual_does_not_have_given_array_according_to_given_element_comparator() {
    // GIVEN
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .hasArray(arrayOf(-1L, 2L, 4L)));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL_VALUES, List.of(-1L, 2L, 4L), List.of(4L),
                                                         List.of(3L), comparisonStrategy).create());
  }

}
