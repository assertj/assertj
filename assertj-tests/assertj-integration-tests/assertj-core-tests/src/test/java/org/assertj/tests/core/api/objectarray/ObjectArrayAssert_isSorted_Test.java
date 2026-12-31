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
package org.assertj.tests.core.api.objectarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeSorted.shouldBeSorted;
import static org.assertj.core.error.ShouldBeSorted.shouldBeSortedAccordingToGivenComparator;
import static org.assertj.core.error.ShouldBeSorted.shouldHaveComparableElementsAccordingToGivenComparator;
import static org.assertj.core.error.ShouldBeSorted.shouldHaveMutuallyComparableElements;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;

import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Mikhail Mazursky
class ObjectArrayAssert_isSorted_Test {

  private static final String[] ACTUAL = { "Leia", "Luke", "Luke", "Vador", "Yoda" };
  private static final Comparator<String> CASE_INSENSITIVE_COMPARATOR = CaseInsensitiveStringComparator.INSTANCE;
  // same comparator seen as a Comparator<Object> to be usable with Object[] actual values
  @SuppressWarnings({ "unchecked", "rawtypes" })
  private static final Comparator<Object> CASE_INSENSITIVE_OBJECT_COMPARATOR = (Comparator) CaseInsensitiveStringComparator.INSTANCE;

  @Test
  void should_pass_if_actual_is_sorted_in_ascending_order() {
    assertThat(ACTUAL).isSorted();
  }

  @Test
  void should_pass_if_actual_is_empty_with_comparable_component_type() {
    assertThat(new String[0]).isSorted();
  }

  @Test
  void should_pass_if_actual_is_empty_with_non_comparable_component_type() {
    assertThat(new Object[0]).isSorted();
  }

  @Test
  void should_pass_if_actual_contains_only_one_comparable_element() {
    assertThat(new String[] { "Obiwan" }).isSorted();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSorted());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_not_sorted_in_ascending_order() {
    // GIVEN
    String[] actual = { "Luke", "Yoda", "Leia" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSorted());
    // THEN
    then(assertionError).hasMessage(shouldBeSorted(1, actual).create());
  }

  @Test
  void should_fail_if_actual_has_only_one_element_with_non_comparable_component_type() {
    // GIVEN
    Object[] actual = { new Object() };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSorted());
    // THEN
    then(assertionError).hasMessage(shouldHaveMutuallyComparableElements(actual).create());
  }

  @Test
  void should_fail_if_actual_has_some_elements_with_non_comparable_component_type() {
    // GIVEN
    Object[] actual = { "bar", new Object(), "foo" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSorted());
    // THEN
    then(assertionError).hasMessage(shouldHaveMutuallyComparableElements(actual).create());
  }

  @Test
  void should_fail_if_actual_has_some_not_mutually_comparable_elements() {
    // GIVEN
    Object[] actual = { "bar", 5, "foo" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSorted());
    // THEN
    then(assertionError).hasMessage(shouldHaveMutuallyComparableElements(actual).create());
  }

  // ------------------------------------------------------------------------------------------------------------------
  // tests using a custom comparison strategy
  // ------------------------------------------------------------------------------------------------------------------

  @Test
  void should_pass_if_actual_is_sorted_in_ascending_order_according_to_custom_comparison_strategy() {
    assertThat(new String[] { "leia", "Luke", "luke", "Vador", "Yoda" }).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                        .isSorted();
  }

  @Test
  void should_pass_if_actual_is_empty_with_comparable_component_type_according_to_custom_comparison_strategy() {
    assertThat(new String[0]).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                             .isSorted();
  }

  @Test
  void should_pass_if_actual_is_empty_whatever_custom_comparison_strategy() {
    assertThat(new Object[0]).usingElementComparator(CASE_INSENSITIVE_OBJECT_COMPARATOR)
                             .isSorted();
  }

  @Test
  void should_pass_if_actual_contains_only_one_comparable_element_according_to_custom_comparison_strategy() {
    assertThat(new String[] { "Obiwan" }).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                         .isSorted();
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .isSorted());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_not_sorted_in_ascending_order_according_to_custom_comparison_strategy() {
    // GIVEN
    String[] actual = { "LUKE", "Yoda", "Leia" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .isSorted());
    // THEN
    then(assertionError).hasMessage(shouldBeSortedAccordingToGivenComparator(1, actual, CASE_INSENSITIVE_COMPARATOR).create());
  }

  @Test
  void should_fail_if_actual_has_only_one_element_with_non_comparable_component_type_according_to_custom_comparison_strategy() {
    // GIVEN
    Object[] actual = { new Object() };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(CASE_INSENSITIVE_OBJECT_COMPARATOR)
                                                                      .isSorted());
    // THEN
    then(assertionError).hasMessage(shouldHaveComparableElementsAccordingToGivenComparator(actual,
                                                                                           CASE_INSENSITIVE_COMPARATOR).create());
  }

  @Test
  void should_fail_if_actual_has_some_elements_with_non_comparable_component_type_according_to_custom_comparison_strategy() {
    // GIVEN
    Object[] actual = { "bar", new Object(), "foo" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(CASE_INSENSITIVE_OBJECT_COMPARATOR)
                                                                      .isSorted());
    // THEN
    then(assertionError).hasMessage(shouldHaveComparableElementsAccordingToGivenComparator(actual,
                                                                                           CASE_INSENSITIVE_COMPARATOR).create());
  }

  @Test
  void should_fail_if_actual_has_some_not_mutually_comparable_elements_according_to_custom_comparison_strategy() {
    // GIVEN
    Object[] actual = { "bar", 5, "foo" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(CASE_INSENSITIVE_OBJECT_COMPARATOR)
                                                                      .isSorted());
    // THEN
    then(assertionError).hasMessage(shouldHaveComparableElementsAccordingToGivenComparator(actual,
                                                                                           CASE_INSENSITIVE_COMPARATOR).create());
  }

}
