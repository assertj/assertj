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

import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainsOnlyOnce.shouldContainsOnlyOnce;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.api.array.ArrayType.concat;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

/// Tests the `containsOnlyOnce(values)` assertion of every one-dimensional array type, e.g.
/// [org.assertj.core.api.AbstractIntArrayAssert#containsOnlyOnce(int...)].
///
/// The custom comparison strategy cases only run for the types having an element comparator, i.e. not [ArrayType#BOOLEAN] as
/// boolean arrays don't support element comparators.
///
/// The cases expecting the assertion to pass use the elements of ids `0` and `1`, the only two distinct elements of a boolean
/// array.
///
/// @author William Delanoue
/// @author Alex Ruiz
class ArrayAssert_containsOnlyOnce_Test {

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_given_values_only_once(ArrayType type) {
    type.containsOnlyOnce(type.assertThat(type.array(0, 1)), type.array(0, 1));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_given_values_only_once_in_different_order(ArrayType type) {
    type.containsOnlyOnce(type.assertThat(type.array(0, 1)), type.array(1, 0));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_given_values_only_once_even_if_duplicated(ArrayType type) {
    type.containsOnlyOnce(type.assertThat(type.array(0, 1)), type.array(0, 1, 0, 1));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_some_of_its_values_only_once(ArrayType type) {
    type.containsOnlyOnce(type.assertThat(type.array(0, 1, 1)), type.array(0));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_and_given_values_are_empty(ArrayType type) {
    type.containsOnlyOnce(type.assertThat(type.emptyArray()), type.emptyArray());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_contains_given_values_only_once_according_to_custom_comparison_strategy(ArrayType type) {
    type.containsOnlyOnce(type.assertThatUsingElementComparator(type.array(1, 2, 3)), type.equivalentArray(1, 2, 3));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_contains_given_values_only_once_in_different_order_according_to_custom_comparison_strategy(ArrayType type) {
    type.containsOnlyOnce(type.assertThatUsingElementComparator(type.array(1, 2, 3)), type.equivalentArray(3, 2, 1));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_contains_given_values_only_once_even_if_duplicated_according_to_custom_comparison_strategy(ArrayType type) {
    type.containsOnlyOnce(type.assertThatUsingElementComparator(type.array(1, 2, 3)),
                          concat(type.array(1, 2, 3), type.equivalentArray(1, 2, 3)));
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_contains_given_values_more_than_once(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3, 1, 2, 3, 2);
    Object values = type.array(1, 2, 0);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsOnlyOnce(type.assertThat(actual), values));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(actual, values, newLinkedHashSet(type.element(0)),
                                                           newLinkedHashSet(type.element(1), type.element(2))).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsOnlyOnce(type.assertThat(actual), type.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(actual).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_throw_error_if_array_of_values_to_look_for_is_null(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    // WHEN
    var exception = catchNullPointerException(() -> type.containsOnlyOnce(type.assertThat(actual), null));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_is_null(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsOnlyOnce(type.assertThat(actual), type.array(1)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_does_not_contain_given_values(ArrayType type) {
    // GIVEN
    Object actual = type.array(1);
    Object values = type.array(1, 0);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsOnlyOnce(type.assertThat(actual), values));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(actual, values, newLinkedHashSet(type.element(0)),
                                                           newLinkedHashSet()).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_contains_given_values_more_than_once_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = concat(type.array(1, 2, 3), type.equivalentArray(1, 2));
    Object values = type.array(1, 2, 4);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsOnlyOnce(type.assertThatUsingElementComparator(actual),
                                                                          values));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(actual, values, newLinkedHashSet(type.element(4)),
                                                           newLinkedHashSet(type.element(1), type.element(2)),
                                                           comparisonStrategy).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsOnlyOnce(type.assertThatUsingElementComparator(actual),
                                                                          type.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(actual).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_throw_error_if_array_of_values_to_look_for_is_null_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    // WHEN
    var exception = catchNullPointerException(() -> type.containsOnlyOnce(type.assertThatUsingElementComparator(actual),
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
    var assertionError = expectAssertionError(() -> type.containsOnlyOnce(type.assertThatUsingElementComparator(actual),
                                                                          type.equivalentArray(1)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_does_not_contain_given_values_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    Object values = type.equivalentArray(1, 2, 4);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsOnlyOnce(type.assertThatUsingElementComparator(actual),
                                                                          values));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(actual, values, newLinkedHashSet(type.equivalent(4)),
                                                           newLinkedHashSet(), comparisonStrategy).create());
  }

}
