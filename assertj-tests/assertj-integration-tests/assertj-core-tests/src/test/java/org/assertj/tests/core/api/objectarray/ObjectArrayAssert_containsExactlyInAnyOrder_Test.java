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

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainExactlyInAnyOrder.shouldContainExactlyInAnyOrder;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Lists.list;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

/// @author Lovro Pandzic
class ObjectArrayAssert_containsExactlyInAnyOrder_Test {

  private static final String[] ACTUAL = { "Luke", "Yoda", "Leia" };
  private static final Comparator<String> CASE_INSENSITIVE_COMPARATOR = CaseInsensitiveStringComparator.INSTANCE;
  private static final ComparatorBasedComparisonStrategy CASE_INSENSITIVE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR);

  @Test
  void should_pass_if_actual_contains_exactly_in_any_order_given_values() {
    assertThat(ACTUAL).containsExactlyInAnyOrder("Leia", "Yoda", "Luke");
  }

  @Test
  void should_pass_if_actual_contains_given_values_exactly_in_any_order_with_null_elements() {
    assertThat(new String[] { "Luke", "Yoda", "Leia", null }).containsExactlyInAnyOrder("Leia", null, "Yoda", "Luke");
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(new String[0]).containsExactlyInAnyOrder();
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder());
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_fail_if_arrays_have_different_sizes() {
    // GIVEN
    String[] expected = { "Luke", "Yoda" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ACTUAL, expected, emptyList(), list("Leia"),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null() {
    // GIVEN
    String[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactlyInAnyOrder("Yoda"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_exactly_in_any_order() {
    // GIVEN
    String[] expected = { "Luke", "Yoda", "Han" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ACTUAL, expected, list("Han"), list("Leia"),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_actual_contains_duplicates_and_expected_does_not() {
    // GIVEN
    String[] actual = { "Luke", "Leia", "Luke" };
    String[] expected = { "Luke", "Leia" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, emptyList(), list("Luke"),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_expected_contains_duplicates_and_actual_does_not() {
    // GIVEN
    String[] actual = { "Luke", "Leia" };
    String[] expected = { "Luke", "Leia", "Luke" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, list("Luke"), emptyList(),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  // ------------------------------------------------------------------------------------------------------------------
  // tests using a custom comparison strategy
  // ------------------------------------------------------------------------------------------------------------------

  @Test
  void should_pass_if_actual_contains_given_values_exactly_in_any_order_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                      .containsExactlyInAnyOrder("LUKE", "YODA", "Leia");
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_exactly_in_any_order_according_to_custom_comparison_strategy() {
    // GIVEN
    String[] expected = { "Luke", "Yoda", "Han" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ACTUAL, expected, list("Han"), list("Leia"),
                                                                   CASE_INSENSITIVE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_contains_duplicates_and_expected_does_not_according_to_custom_comparison_strategy() {
    // GIVEN
    String[] actual = { "Luke", "Leia", "Luke" };
    String[] expected = { "Luke", "Leia" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, emptyList(), list("Luke"),
                                                                   CASE_INSENSITIVE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_expected_contains_duplicates_and_actual_does_not_according_to_custom_comparison_strategy() {
    // GIVEN
    String[] actual = { "Luke", "Leia" };
    String[] expected = { "Luke", "Leia", "Luke" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, list("Luke"), emptyList(),
                                                                   CASE_INSENSITIVE_COMPARISON_STRATEGY).create());
  }

}
