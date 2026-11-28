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
import static org.assertj.core.error.ShouldContainOnly.shouldContainOnly;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.Lists.list;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

class ObjectArrayAssert_hasSameElementsAs_Test {

  private static final String[] ACTUAL = { "Luke", "Yoda", "Leia" };
  private static final CaseInsensitiveStringComparator CASE_INSENSITIVE_COMPARATOR = CaseInsensitiveStringComparator.INSTANCE;

  @Test
  void should_pass_if_actual_has_same_elements_as_given_iterable() {
    assertThat(new String[] { "Luke", null, "Yoda", null, "Leia" }).hasSameElementsAs(list("Luke", "Yoda", "Leia", null));
  }

  @Test
  void should_pass_if_actual_has_same_elements_as_given_iterable_in_different_order() {
    assertThat(ACTUAL).hasSameElementsAs(list("Leia", "Yoda", "Luke"));
  }

  @Test
  void should_pass_if_actual_has_same_elements_as_given_iterable_even_if_duplicated() {
    assertThat(new String[] { "Luke", "Yoda", "Leia", "Luke" }).hasSameElementsAs(list("Luke", "Luke", "Luke", "Yoda", "Leia"));
  }

  @Test
  void should_pass_if_actual_and_given_iterable_are_empty() {
    assertThat(new String[0]).hasSameElementsAs(list());
  }

  @Test
  void should_fail_if_given_iterable_is_empty_and_actual_is_not() {
    // GIVEN
    List<String> values = list();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasSameElementsAs(values));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_given_iterable_is_null() {
    // GIVEN
    List<String> values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).hasSameElementsAs(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasSameElementsAs(list("Yoda")));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_actual_does_not_have_same_elements_as_given_iterable() {
    // GIVEN
    List<String> expected = list("Luke", "Yoda", "Han");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasSameElementsAs(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainOnly(ACTUAL, expected.toArray(), list("Han"), list("Leia")).create());
  }

  @Test
  void should_pass_if_actual_has_same_elements_as_given_iterable_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR).hasSameElementsAs(list("LeiA", "YOda", "LUKE"));
  }

  @Test
  void should_fail_if_actual_does_not_have_same_elements_as_given_iterable_according_to_custom_comparison_strategy() {
    // GIVEN
    List<String> expected = list("LUKE", "YOda", "Han");
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .hasSameElementsAs(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainOnly(ACTUAL, expected.toArray(), list("Han"), list("Leia"),
                                                      comparisonStrategy).create());
  }

}
