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
import static org.assertj.core.error.ShouldContainsOnlyOnce.shouldContainsOnlyOnce;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

/// @author CAL027
class ObjectArrayAssert_containsOnlyOnceElementsOf_Test {

  private static final String[] ACTUAL = { "Luke", "Yoda", "Leia" };
  private static final CaseInsensitiveStringComparator CASE_INSENSITIVE_COMPARATOR = CaseInsensitiveStringComparator.INSTANCE;

  @Test
  void should_pass_if_actual_contains_given_iterable_elements_only_once() {
    assertThat(ACTUAL).containsOnlyOnceElementsOf(list("Luke", "Yoda"));
  }

  @Test
  void should_pass_if_actual_contains_given_iterable_elements_only_once_even_if_duplicated() {
    assertThat(ACTUAL).containsOnlyOnceElementsOf(list("Leia", "Yoda", "Luke", "Yoda"));
  }

  @Test
  void should_pass_if_actual_and_given_iterable_are_empty() {
    assertThat(new String[0]).containsOnlyOnceElementsOf(list());
  }

  @Test
  void should_fail_if_given_iterable_is_empty_and_actual_is_not() {
    // GIVEN
    List<String> values = list();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsOnlyOnceElementsOf(values));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_given_iterable_is_null() {
    // GIVEN
    List<String> values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsOnlyOnceElementsOf(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnlyOnceElementsOf(list("Yoda")));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_actual_contains_given_iterable_elements_more_than_once_or_not_at_all() {
    // GIVEN
    String[] actual = { "Luke", "Yoda", "Han", "Luke" };
    List<String> expected = list("Luke", "Yoda", "Leia");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnlyOnceElementsOf(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(actual, expected.toArray(), newLinkedHashSet("Leia"),
                                                           newLinkedHashSet("Luke")).create());
  }

  @Test
  void should_pass_if_actual_contains_given_iterable_elements_only_once_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR).containsOnlyOnceElementsOf(list("LUKE", "yoda"));
  }

  @Test
  void should_fail_if_actual_contains_given_iterable_elements_more_than_once_according_to_custom_comparison_strategy() {
    // GIVEN
    String[] actual = { "Luke", "yODA", "luke" };
    List<String> expected = list("LUKE", "Yoda");
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .containsOnlyOnceElementsOf(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(actual, expected.toArray(), newLinkedHashSet(),
                                                           newLinkedHashSet("LUKE"), comparisonStrategy).create());
  }

}
