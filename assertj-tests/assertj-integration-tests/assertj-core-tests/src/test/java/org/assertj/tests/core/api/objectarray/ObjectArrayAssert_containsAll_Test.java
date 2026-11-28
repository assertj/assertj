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
import static org.assertj.core.error.ShouldContain.shouldContain;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.internal.ErrorMessages.iterableToLookForIsNull;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class ObjectArrayAssert_containsAll_Test {

  private static final String[] ACTUAL = { "Luke", "Yoda", "Leia" };
  private static final CaseInsensitiveStringComparator CASE_INSENSITIVE_COMPARATOR = CaseInsensitiveStringComparator.INSTANCE;

  @Test
  void should_pass_if_actual_contains_all_iterable_values() {
    assertThat(ACTUAL).containsAll(list("Luke", "Yoda", "Leia"))
                      .containsAll(list("Luke", "Yoda"))
                      // order is not important
                      .containsAll(list("Yoda", "Luke"));
  }

  @Test
  void should_pass_if_actual_contains_all_iterable_values_more_than_once() {
    assertThat(new String[] { "Luke", "Yoda", "Leia", "Luke", "Luke" }).containsAll(list("Luke"));
  }

  @Test
  void should_pass_if_iterable_is_empty() {
    assertThat(ACTUAL).containsAll(list());
  }

  @Test
  void should_throw_error_if_iterable_to_look_for_is_null() {
    // GIVEN
    List<String> values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsAll(values));
    // THEN
    then(exception).hasMessage(iterableToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsAll(list("Yoda")));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_all_iterable_values() {
    // GIVEN
    List<String> expected = list("Han", "Luke");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsAll(expected));
    // THEN
    then(assertionError).hasMessage(shouldContain(ACTUAL, expected.toArray(), newLinkedHashSet("Han"),
                                                  StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_pass_if_actual_contains_all_iterable_values_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR).containsAll(list("LUKE"));
  }

  @Test
  void should_pass_if_actual_contains_all_iterable_values_in_different_order_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR).containsAll(list("LEIa", "YodA"));
  }

  @Test
  void should_pass_if_actual_contains_all_all_iterable_values_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR).containsAll(list("LukE", "YodA", "LeiA"));
  }

  @Test
  void should_pass_if_actual_contains_all_iterable_values_more_than_once_according_to_custom_comparison_strategy() {
    // GIVEN
    String[] actual = { "Luke", "Yoda", "Leia", "Luke", "Luke" };
    // WHEN/THEN
    then(actual).usingElementComparator(CASE_INSENSITIVE_COMPARATOR).containsAll(list("LUKE"));
  }

  @Test
  void should_pass_if_actual_contains_all_iterable_values_even_if_duplicated_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR).containsAll(list("LUKE", "LUKE"));
  }

  @Test
  void should_pass_if_iterable_to_look_for_is_empty_whatever_custom_comparison_strategy_is() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR).containsAll(list());
  }

  @Test
  void should_throw_error_if_iterable_to_look_for_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    List<String> values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .containsAll(values));
    // THEN
    then(exception).hasMessage(iterableToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_values_according_to_custom_comparison_strategy() {
    // GIVEN
    List<String> expected = list("Han", "LUKE");
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .containsAll(expected));
    // THEN
    then(assertionError).hasMessage(shouldContain(ACTUAL, expected.toArray(), newLinkedHashSet("Han"),
                                                  comparisonStrategy).create());
  }

}
