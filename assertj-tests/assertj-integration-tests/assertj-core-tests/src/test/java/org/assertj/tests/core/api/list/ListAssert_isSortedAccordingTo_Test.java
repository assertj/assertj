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
package org.assertj.tests.core.api.list;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeSorted.shouldBeSortedAccordingToGivenComparator;
import static org.assertj.core.error.ShouldBeSorted.shouldHaveComparableElementsAccordingToGivenComparator;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.List;

import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class ListAssert_isSortedAccordingTo_Test {

  private static final Comparator<Object> DESCENDING_STRING_ORDER = (o1, o2) -> -((String) o1).compareTo((String) o2);
  private static final Comparator<Object> TO_STRING_ORDER = Comparator.comparing(Object::toString);

  @Test
  void should_pass_if_actual_is_sorted_according_to_given_comparator() {
    assertThat(List.of("Yoda", "Vador", "Luke", "Leia", "Leia")).isSortedAccordingTo(DESCENDING_STRING_ORDER);
  }

  @Test
  void should_pass_if_actual_is_sorted_according_to_given_comparator_whatever_custom_comparison_strategy_is() {
    assertThat(List.of("Yoda", "Vador", "Luke", "Leia", "Leia")).usingElementComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                .isSortedAccordingTo(DESCENDING_STRING_ORDER);
  }

  @Test
  void should_pass_if_actual_is_empty_whatever_given_comparator_is() {
    assertThat(List.of()).isSortedAccordingTo(DESCENDING_STRING_ORDER)
                         .isSortedAccordingTo(TO_STRING_ORDER);
  }

  @Test
  void should_pass_if_actual_contains_only_one_comparable_element() {
    assertThat(List.of("Obiwan")).isSortedAccordingTo(TO_STRING_ORDER);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    List<String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSortedAccordingTo(TO_STRING_ORDER));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_throw_error_if_comparator_is_null() {
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(List.of()).isSortedAccordingTo(null));
    // THEN
    then(exception).hasMessage("The given comparator should not be null");
  }

  @Test
  void should_fail_if_actual_is_not_sorted_according_to_given_comparator() {
    // GIVEN
    List<String> actual = List.of("Yoda", "Vador", "Leia", "Leia", "Luke");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSortedAccordingTo(DESCENDING_STRING_ORDER));
    // THEN
    then(assertionError).hasMessage(shouldBeSortedAccordingToGivenComparator(3, actual, DESCENDING_STRING_ORDER).create());
  }

  @Test
  void should_fail_if_actual_has_some_not_mutually_comparable_elements_according_to_given_comparator() {
    // GIVEN
    List<Object> actual = List.of("bar", 5, "foo");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSortedAccordingTo(DESCENDING_STRING_ORDER));
    // THEN
    then(assertionError).hasMessage(shouldHaveComparableElementsAccordingToGivenComparator(actual,
                                                                                           DESCENDING_STRING_ORDER).create());
  }

  @Test
  void should_fail_if_actual_has_one_element_only_not_comparable_according_to_given_comparator() {
    // GIVEN
    List<Object> actual = List.of(new Object());
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSortedAccordingTo(DESCENDING_STRING_ORDER));
    // THEN
    then(assertionError).hasMessage(shouldHaveComparableElementsAccordingToGivenComparator(actual,
                                                                                           DESCENDING_STRING_ORDER).create());
  }

}
