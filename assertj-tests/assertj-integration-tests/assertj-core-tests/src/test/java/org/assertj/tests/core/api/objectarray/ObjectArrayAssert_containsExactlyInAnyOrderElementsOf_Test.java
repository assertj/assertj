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
import static org.assertj.core.error.ShouldContainExactlyInAnyOrder.shouldContainExactlyInAnyOrder;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Lists.list;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

/// @author Filip Hrisafov
class ObjectArrayAssert_containsExactlyInAnyOrderElementsOf_Test {

  private static final String[] ACTUAL = { "Luke", "Yoda", "Leia" };

  @Test
  void should_pass_if_actual_contains_exactly_in_any_order_given_values() {
    assertThat(ACTUAL).containsExactlyInAnyOrderElementsOf(List.of("Leia", "Yoda", "Luke"));
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(new String[0]).containsExactlyInAnyOrderElementsOf(List.of());
  }

  @Test
  void should_throw_error_if_iterable_of_values_to_look_for_is_null() {
    // GIVEN
    List<String> values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsExactlyInAnyOrderElementsOf(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactlyInAnyOrderElementsOf(List.of("Yoda")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_exactly_in_any_order() {
    // GIVEN
    List<String> expected = List.of("Luke", "Yoda", "Han");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrderElementsOf(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ACTUAL, expected.toArray(), list("Han"), list("Leia"),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_actual_contains_duplicates_and_expected_does_not() {
    // GIVEN
    String[] actual = { "Luke", "Leia", "Luke" };
    List<String> expected = List.of("Luke", "Leia");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactlyInAnyOrderElementsOf(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected.toArray(), emptyList(), list("Luke"),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_pass_if_actual_contains_given_values_exactly_in_any_order_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CaseInsensitiveStringComparator.INSTANCE)
                      .containsExactlyInAnyOrderElementsOf(List.of("LEIA", "yoda", "Luke"));
  }

}
