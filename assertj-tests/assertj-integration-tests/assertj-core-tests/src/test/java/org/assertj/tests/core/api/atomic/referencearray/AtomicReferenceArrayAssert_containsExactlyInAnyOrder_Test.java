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
package org.assertj.tests.core.api.atomic.referencearray;

import static java.util.Collections.emptyList;
import static java.util.Comparator.comparing;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainExactlyInAnyOrder.shouldContainExactlyInAnyOrder;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.testkit.ObjectArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReferenceArray;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_containsExactlyInAnyOrder_Test {

  private static final Object[] ELEMENTS = arrayOf("Luke", "Yoda", "Leia");
  private static final AtomicReferenceArray<Object> ACTUAL = new AtomicReferenceArray<>(ELEMENTS);
  private static final Comparator<Object> CASE_INSENSITIVE_COMPARATOR = comparing(Object::toString,
                                                                                  CaseInsensitiveStringComparator.INSTANCE);

  @Test
  void should_pass_if_actual_contains_exactly_given_values_in_any_order() {
    assertThat(ACTUAL).containsExactlyInAnyOrder("Leia", "Luke", "Yoda");
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(new AtomicReferenceArray<>(emptyArray())).containsExactlyInAnyOrder(emptyArray());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ELEMENTS).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null() {
    // GIVEN
    Object[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactlyInAnyOrder("Luke"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_exactly_given_values_in_any_order() {
    // GIVEN
    Object[] values = arrayOf("Leia", "Luke", "Han");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(values));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ELEMENTS, values, List.of("Han"), List.of("Yoda"),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_given_values_contain_more_duplicates_than_actual() {
    // GIVEN
    Object[] values = arrayOf("Leia", "Luke", "Yoda", "Luke");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(values));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ELEMENTS, values, List.of("Luke"), emptyList(),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_pass_if_actual_contains_exactly_given_values_in_any_order_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                      .containsExactlyInAnyOrder("LEIA", "luke", "Yoda");
  }

  @Test
  void should_fail_if_actual_does_not_contain_exactly_given_values_in_any_order_according_to_custom_comparison_strategy() {
    // GIVEN
    Object[] values = arrayOf("LEIA", "luke", "Han");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .containsExactlyInAnyOrder(values));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ELEMENTS, values, List.of("Han"), List.of("Yoda"),
                                                                   new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR)).create());
  }

}
