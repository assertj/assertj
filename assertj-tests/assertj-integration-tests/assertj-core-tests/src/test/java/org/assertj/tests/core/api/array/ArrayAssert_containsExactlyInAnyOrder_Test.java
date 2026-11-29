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
package org.assertj.tests.core.api.array;

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainExactlyInAnyOrder.shouldContainExactlyInAnyOrder;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

/// Tests the `containsExactlyInAnyOrder(values)` assertion of every one-dimensional array type, e.g.
/// [org.assertj.core.api.AbstractIntArrayAssert#containsExactlyInAnyOrder(int...)].
///
/// The custom comparison strategy cases only run for the types having an element comparator, i.e. not [ArrayType#BOOLEAN] as
/// boolean arrays don't support element comparators.
///
/// @author Lovro Pandzic
class ArrayAssert_containsExactlyInAnyOrder_Test {

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_given_values_exactly_in_any_order(ArrayType type) {
    type.containsExactlyInAnyOrder(type.assertThat(type.array(2, 0, 1)), type.array(2, 0, 1));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_and_given_values_are_empty(ArrayType type) {
    type.containsExactlyInAnyOrder(type.assertThat(type.emptyArray()), type.emptyArray());
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_given_values_exactly_but_in_different_order(ArrayType type) {
    type.containsExactlyInAnyOrder(type.assertThat(type.array(2, 0, 1)), type.array(1, 2, 0));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_given_values_exactly_in_any_order_with_duplicates(ArrayType type) {
    type.containsExactlyInAnyOrder(type.assertThat(type.array(0, 1, 1, 2)), type.array(0, 1, 1, 2));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_with_duplicates_contains_given_values_exactly_in_different_order(ArrayType type) {
    type.containsExactlyInAnyOrder(type.assertThat(type.array(0, 1, 1)), type.array(1, 1, 0));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_contains_given_values_exactly_in_any_order_according_to_custom_comparison_strategy(ArrayType type) {
    type.containsExactlyInAnyOrder(type.assertThatUsingElementComparator(type.array(1, 2, 3)),
                                   type.equivalentArray(1, 2, 3));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_contains_given_values_exactly_in_different_order_according_to_custom_comparison_strategy(ArrayType type) {
    type.containsExactlyInAnyOrder(type.assertThatUsingElementComparator(type.array(1, 2, 3)),
                                   type.equivalentArray(3, 1, 2));
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_arrays_have_different_sizes(ArrayType type) {
    // GIVEN
    Object actual = type.array(2, 0, 1);
    Object expected = type.array(2, 0);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactlyInAnyOrder(type.assertThat(actual), expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, emptyList(), List.of(type.element(1)),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_expected_is_empty_and_actual_is_not(ArrayType type) {
    // GIVEN
    Object actual = type.array(2, 0, 1);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactlyInAnyOrder(type.assertThat(actual), type.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(actual).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_throw_error_if_expected_is_null(ArrayType type) {
    // GIVEN
    Object actual = type.array(2, 0, 1);
    // WHEN
    var exception = catchNullPointerException(() -> type.containsExactlyInAnyOrder(type.assertThat(actual), null));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_is_null(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactlyInAnyOrder(type.assertThat(actual), type.array(1)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_does_not_contain_given_values_exactly(ArrayType type) {
    // GIVEN
    Object actual = type.array(2, 0, 1);
    Object expected = type.array(2, 1, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactlyInAnyOrder(type.assertThat(actual), expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, List.of(type.element(3)),
                                                                   List.of(type.element(0)),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_contains_all_given_values_but_size_differ(ArrayType type) {
    // GIVEN
    Object actual = type.array(2, 0, 1);
    Object expected = type.array(2, 0, 1, 1);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactlyInAnyOrder(type.assertThat(actual), expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, List.of(type.element(1)), emptyList(),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_contains_duplicates_and_expected_does_not(ArrayType type) {
    // GIVEN
    Object actual = type.array(0, 1, 1);
    Object expected = type.array(0, 1);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactlyInAnyOrder(type.assertThat(actual), expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, emptyList(), List.of(type.element(1)),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_expected_contains_duplicates_and_actual_does_not(ArrayType type) {
    // GIVEN
    Object actual = type.array(0, 1);
    Object expected = type.array(0, 1, 1);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactlyInAnyOrder(type.assertThat(actual), expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, List.of(type.element(1)), emptyList(),
                                                                   StandardComparisonStrategy.instance()).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_expected_is_empty_and_actual_is_not_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactlyInAnyOrder(type.assertThatUsingElementComparator(actual),
                                                                                   type.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(actual).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_throw_error_if_expected_is_null_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    // WHEN
    var exception = catchNullPointerException(() -> type.containsExactlyInAnyOrder(type.assertThatUsingElementComparator(actual),
                                                                                   null));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactlyInAnyOrder(type.assertThatUsingElementComparator(actual),
                                                                                   type.equivalentArray(1)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_does_not_contain_given_values_exactly_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    Object expected = type.equivalentArray(1, 2, 4);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactlyInAnyOrder(type.assertThatUsingElementComparator(actual),
                                                                                   expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, List.of(type.equivalent(4)),
                                                                   List.of(type.element(3)), comparisonStrategy).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_contains_all_given_values_but_size_differ_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    Object expected = type.equivalentArray(1, 2);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactlyInAnyOrder(type.assertThatUsingElementComparator(actual),
                                                                                   expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, emptyList(), List.of(type.element(3)),
                                                                   comparisonStrategy).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_contains_duplicates_and_expected_does_not_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 2);
    Object expected = type.equivalentArray(1, 2);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactlyInAnyOrder(type.assertThatUsingElementComparator(actual),
                                                                                   expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, emptyList(), List.of(type.element(2)),
                                                                   comparisonStrategy).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_expected_contains_duplicates_and_actual_does_not_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2);
    Object expected = type.equivalentArray(1, 2, 2);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactlyInAnyOrder(type.assertThatUsingElementComparator(actual),
                                                                                   expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactlyInAnyOrder(actual, expected, List.of(type.equivalent(2)),
                                                                   emptyList(), comparisonStrategy).create());
  }

}
