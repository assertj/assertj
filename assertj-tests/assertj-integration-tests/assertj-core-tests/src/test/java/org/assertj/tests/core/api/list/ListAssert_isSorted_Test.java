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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeSorted.shouldBeSorted;
import static org.assertj.core.error.ShouldBeSorted.shouldBeSortedAccordingToGivenComparator;
import static org.assertj.core.error.ShouldBeSorted.shouldHaveMutuallyComparableElements;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class ListAssert_isSorted_Test {

  @Test
  void should_pass_if_actual_is_sorted_in_ascending_order() {
    assertThat(List.of("Leia", "Luke", "Luke", "Vador", "Yoda")).isSorted();
  }

  @Test
  void should_pass_if_actual_is_sorted_in_ascending_order_according_to_custom_comparison_strategy() {
    assertThat(List.of("leia", "LUKE", "luke", "Vador", "Yoda")).usingElementComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                .isSorted();
  }

  @Test
  void should_pass_if_actual_is_empty() {
    assertThat(List.of()).isSorted();
  }

  @Test
  void should_pass_if_actual_contains_only_one_comparable_element() {
    assertThat(List.of("Obiwan")).isSorted();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    List<String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSorted());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_not_sorted_in_ascending_order() {
    // GIVEN
    List<String> actual = List.of("Luke", "Yoda", "Leia");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSorted());
    // THEN
    then(assertionError).hasMessage(shouldBeSorted(1, actual).create());
  }

  @Test
  void should_fail_if_actual_is_not_sorted_in_ascending_order_according_to_custom_comparison_strategy() {
    // GIVEN
    List<String> actual = List.of("Luke", "Yoda", "Leia");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                      .isSorted());
    // THEN
    then(assertionError).hasMessage(shouldBeSortedAccordingToGivenComparator(1, actual,
                                                                             CaseInsensitiveStringComparator.INSTANCE).create());
  }

  @Test
  void should_fail_if_actual_has_only_one_non_comparable_element() {
    // GIVEN
    List<Object> actual = List.of(new Object());
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSorted());
    // THEN
    then(assertionError).hasMessage(shouldHaveMutuallyComparableElements(actual).create());
  }

  @Test
  void should_fail_if_actual_has_some_non_comparable_elements() {
    // GIVEN
    List<Object> actual = List.of("bar", new Object(), "foo");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSorted());
    // THEN
    then(assertionError).hasMessage(shouldHaveMutuallyComparableElements(actual).create());
  }

  @Test
  void should_fail_if_actual_has_some_not_mutually_comparable_elements() {
    // GIVEN
    List<Object> actual = List.of("bar", 5, "foo");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSorted());
    // THEN
    then(assertionError).hasMessage(shouldHaveMutuallyComparableElements(actual).create());
  }

}
