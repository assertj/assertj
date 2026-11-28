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
package org.assertj.tests.core.api.booleanarray;

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainExactlyInAnyOrder.shouldContainExactlyInAnyOrder;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.BooleanArrays.arrayOf;
import static org.assertj.tests.core.testkit.BooleanArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.junit.jupiter.api.Test;

class BooleanArrayAssert_containsExactlyInAnyOrder_Test {

  private static final boolean[] ACTUAL = { true, false };

  @Test
  void should_pass_if_actual_contains_given_values_exactly_in_any_order() {
    assertThat(ACTUAL).containsExactlyInAnyOrder(true, false);
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(emptyArray()).containsExactlyInAnyOrder(emptyArray());
  }

  @Test
  void should_pass_if_actual_contains_given_values_exactly_but_in_different_order() {
    assertThat(ACTUAL).containsExactlyInAnyOrder(false, true);
  }

  @Test
  void should_pass_if_actual_contains_given_values_exactly_in_any_order_with_duplicates() {
    assertThat(arrayOf(true, false, false)).containsExactlyInAnyOrder(false, false, true);
  }

  @Test
  void should_fail_if_arrays_have_different_sizes() {
    // GIVEN
    boolean[] expected = { true, false, false };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ACTUAL, expected, List.of(false), emptyList(),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_expected_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_expected_is_null() {
    // GIVEN
    boolean[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    boolean[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactlyInAnyOrder(true));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_exactly() {
    // GIVEN
    boolean[] expected = { true, true };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ACTUAL, expected, List.of(true), List.of(false),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_actual_contains_all_given_values_but_size_differ() {
    // GIVEN
    boolean[] expected = { true };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ACTUAL, expected, emptyList(), List.of(false),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_actual_contains_duplicates_and_expected_does_not() {
    // GIVEN
    boolean[] actual = arrayOf(true, false, true);
    boolean[] expected = { true, false };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, emptyList(), List.of(true),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_expected_contains_duplicates_and_actual_does_not() {
    // GIVEN
    boolean[] expected = { true, false, true };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyInAnyOrder(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(ACTUAL, expected, List.of(true), emptyList(),
                                                                   StandardComparisonStrategy.instance()).create());
  }

}
