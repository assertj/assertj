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
import static org.assertj.core.error.ShouldBeSubsetOf.shouldBeSubsetOf;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.util.Lists.list;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

class ObjectArrayAssert_isSubsetOf_with_Array_Test {

  private static final CaseInsensitiveStringComparator CASE_INSENSITIVE_COMPARATOR = CaseInsensitiveStringComparator.INSTANCE;

  @Test
  void invoke_api_like_user() {
    assertThat(new String[] { "Luke", "Yoda" }).isSubsetOf("Yoda", "Luke", "Chewbacca");
  }

  @Test
  void should_pass_if_actual_has_the_same_elements_as_values() {
    assertThat(new String[] { "Yoda", "Luke" }).isSubsetOf("Luke", "Yoda");
  }

  @Test
  void should_pass_if_actual_is_empty() {
    assertThat(new String[0]).isSubsetOf("Luke", "Yoda");
  }

  @Test
  void should_pass_if_actual_and_values_are_both_empty() {
    assertThat(new String[0]).isSubsetOf(new String[0]);
  }

  @Test
  void should_pass_if_both_actual_and_values_have_duplicates_but_all_elements_are_in_values() {
    // GIVEN
    String[] actual = { "Yoda", "Yoda", "Yoda", "C-3PO", "Obi-Wan" };
    // WHEN/THEN
    then(actual).isSubsetOf("Yoda", "Yoda", "C-3PO", "C-3PO", "Obi-Wan");
  }

  @Test
  void should_throw_error_if_values_is_null() {
    // GIVEN
    String[] actual = { "Yoda", "Luke" };
    String[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(actual).isSubsetOf(values));
    // THEN
    then(exception).isNotNull();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSubsetOf("Yoda"));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_actual_is_not_subset_of_values() {
    // GIVEN
    String[] actual = { "Yoda" };
    String[] values = { "C-3PO", "Leila" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSubsetOf(values));
    // THEN
    then(assertionError).hasMessage(shouldBeSubsetOf(actual, list(values), list("Yoda")).create());
  }

  @Test
  void should_pass_if_actual_is_subset_of_values_according_to_custom_comparison_strategy() {
    assertThat(new String[] { "Yoda", "Luke" }).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                               .isSubsetOf("yoda", "lUKE", "C-3PO");
  }

  @Test
  void should_fail_if_actual_is_not_subset_of_values_according_to_custom_comparison_strategy() {
    // GIVEN
    String[] actual = { "Yoda", "Luke" };
    String[] values = { "yoda", "C-3PO" };
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .isSubsetOf(values));
    // THEN
    then(assertionError).hasMessage(shouldBeSubsetOf(actual, list(values), list("Luke"), comparisonStrategy).create());
  }

}
