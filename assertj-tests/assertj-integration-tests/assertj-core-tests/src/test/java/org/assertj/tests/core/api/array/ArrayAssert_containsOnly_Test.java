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
import static org.assertj.core.error.ShouldContainOnly.shouldContainOnly;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.Lists.newArrayList;
import static org.assertj.tests.core.api.array.ArrayType.concat;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

/// Tests the `containsOnly(values)` assertion of every one-dimensional array type, e.g.
/// [org.assertj.core.api.AbstractIntArrayAssert#containsOnly(int...)].
///
/// The custom comparison strategy cases only run for the types having an element comparator, i.e. not [ArrayType#BOOLEAN] as
/// boolean arrays don't support element comparators.
///
/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Mikhail Mazursky
class ArrayAssert_containsOnly_Test {

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_given_values_only(ArrayType type) {
    type.containsOnly(type.assertThat(type.array(0, 1, 2)), type.array(0, 1, 2));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_given_values_only_in_different_order(ArrayType type) {
    type.containsOnly(type.assertThat(type.array(0, 1, 2)), type.array(2, 1, 0));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_given_values_only_more_than_once(ArrayType type) {
    type.containsOnly(type.assertThat(type.array(0, 1, 2, 1, 1, 1)), type.array(0, 1, 2));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_given_values_only_even_if_duplicated(ArrayType type) {
    type.containsOnly(type.assertThat(type.array(0, 1, 2)), type.array(0, 1, 2, 0, 1, 2));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_when_multiple_expected_values_are_the_same(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 1);
    // WHEN/THEN
    type.containsOnly(type.assertThat(actual), type.array(1, 1));
    type.containsOnly(type.assertThat(actual), type.array(1));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_and_given_values_are_empty(ArrayType type) {
    type.containsOnly(type.assertThat(type.emptyArray()), type.emptyArray());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_contains_given_values_only_according_to_custom_comparison_strategy(ArrayType type) {
    type.containsOnly(type.assertThatUsingElementComparator(type.array(1, 2, 3)), type.equivalentArray(1, 2, 3));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_contains_given_values_only_in_different_order_according_to_custom_comparison_strategy(ArrayType type) {
    type.containsOnly(type.assertThatUsingElementComparator(type.array(1, 2, 3)), type.equivalentArray(3, 2, 1));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_contains_given_values_only_more_than_once_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = concat(type.array(1, 2, 3), type.equivalentArray(2, 2, 2));
    // WHEN/THEN
    type.containsOnly(type.assertThatUsingElementComparator(actual), type.equivalentArray(1, 2, 3));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_contains_given_values_only_even_if_duplicated_according_to_custom_comparison_strategy(ArrayType type) {
    type.containsOnly(type.assertThatUsingElementComparator(type.array(1, 2, 3)),
                      concat(type.array(1, 2, 3), type.equivalentArray(1, 2, 3)));
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsOnly(type.assertThat(actual), type.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(actual).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_throw_error_if_array_of_values_to_look_for_is_null(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    // WHEN
    var exception = catchNullPointerException(() -> type.containsOnly(type.assertThat(actual), null));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_is_null(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsOnly(type.assertThat(actual), type.array(1)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  // a boolean array can't both miss a given value and contain an unexpected one if they have a common value
  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithMoreThanTwoValues")
  void should_fail_if_actual_does_not_contain_given_values_only(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    Object values = type.array(1, 2, 0);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsOnly(type.assertThat(actual), values));
    // THEN
    then(assertionError).hasMessage(shouldContainOnly(actual, values, newArrayList(type.element(0)),
                                                      newArrayList(type.element(3))).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_and_given_values_have_no_common_values(ArrayType type) {
    // GIVEN
    Object actual = type.array(1);
    Object values = type.array(0);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsOnly(type.assertThat(actual), values));
    // THEN
    then(assertionError).hasMessage(shouldContainOnly(actual, values, newArrayList(type.element(0)),
                                                      newArrayList(type.element(1))).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsOnly(type.assertThatUsingElementComparator(actual),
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
    var exception = catchNullPointerException(() -> type.containsOnly(type.assertThatUsingElementComparator(actual), null));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsOnly(type.assertThatUsingElementComparator(actual),
                                                                      type.equivalentArray(1)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_does_not_contain_given_values_only_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    Object values = type.equivalentArray(1, 2, 4);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsOnly(type.assertThatUsingElementComparator(actual), values));
    // THEN
    then(assertionError).hasMessage(shouldContainOnly(actual, values, newArrayList(type.equivalent(4)),
                                                      newArrayList(type.element(3)), comparisonStrategy).create());
  }

}
