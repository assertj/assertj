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
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContain.shouldContain;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Mikhail Mazursky
class ObjectArrayAssert_contains_Test {

  private static final String[] ACTUAL = { "Luke", "Yoda", "Leia" };
  private static final CaseInsensitiveStringComparator CASE_INSENSITIVE_COMPARATOR = CaseInsensitiveStringComparator.INSTANCE;

  @Test
  void should_pass_if_actual_contains_given_values() {
    assertThat(ACTUAL).contains("Luke");
  }

  @Test
  void should_pass_if_actual_contains_given_values_in_different_order() {
    assertThat(ACTUAL).contains("Leia", "Yoda");
  }

  @Test
  void should_pass_if_actual_contains_all_given_values() {
    assertThat(ACTUAL).contains("Luke", "Yoda", "Leia");
  }

  @Test
  void should_pass_if_actual_contains_given_values_more_than_once() {
    assertThat(new String[] { "Luke", "Yoda", "Leia", "Luke", "Luke" }).contains("Luke");
  }

  @Test
  void should_pass_if_actual_contains_given_values_even_if_duplicated() {
    assertThat(ACTUAL).contains("Luke", "Luke");
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(new String[0]).contains(new String[0]);
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    // GIVEN
    String[] values = {};
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).contains(values));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null() {
    // GIVEN
    String[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).contains(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).contains("Yoda"));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_values() {
    // GIVEN
    String[] expected = { "Luke", "Yoda", "Han" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).contains(expected));
    // THEN
    then(assertionError).hasMessage(shouldContain(ACTUAL, expected, newLinkedHashSet("Han"),
                                                  StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_pass_if_actual_contains_given_values_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR).contains("LUKE", "yoda");
  }

  @Test
  void should_pass_if_actual_contains_given_values_even_if_duplicated_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR).contains("LUKE", "luke", "Leia");
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    String[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .contains(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_values_according_to_custom_comparison_strategy() {
    // GIVEN
    String[] expected = { "LUKE", "Yoda", "Han" };
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .contains(expected));
    // THEN
    then(assertionError).hasMessage(shouldContain(ACTUAL, expected, newLinkedHashSet("Han"), comparisonStrategy).create());
  }

}
