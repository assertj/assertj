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
import static org.assertj.core.error.ShouldContainAnyOf.shouldContainAnyOf;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

/// Tests the `containsAnyOf(values)` assertion of every one-dimensional array type, e.g.
/// [org.assertj.core.api.AbstractIntArrayAssert#containsAnyOf(int...)].
///
/// The custom comparison strategy cases only run for the types having an element comparator, i.e. not [ArrayType#BOOLEAN] as
/// boolean arrays don't support element comparators.
class ArrayAssert_containsAnyOf_Test {

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_one_of_the_given_values(ArrayType type) {
    type.containsAnyOf(type.assertThat(type.array(1, 2, 3)), type.array(0, 2, 0));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_all_given_values(ArrayType type) {
    type.containsAnyOf(type.assertThat(type.array(1, 2, 3)), type.array(3, 1, 2));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_and_given_values_are_empty(ArrayType type) {
    type.containsAnyOf(type.assertThat(type.emptyArray()), type.emptyArray());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_contains_one_of_the_given_values_according_to_custom_comparison_strategy(ArrayType type) {
    type.containsAnyOf(type.assertThatUsingElementComparator(type.array(1, 2, 3)), type.equivalentArray(4, 2));
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsAnyOf(type.assertThat(actual), type.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(actual).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_throw_error_if_array_of_values_to_look_for_is_null(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    // WHEN
    var exception = catchNullPointerException(() -> type.containsAnyOf(type.assertThat(actual), null));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_is_null(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsAnyOf(type.assertThat(actual), type.array(1, 2)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  // a boolean array not containing any of two distinct values is necessarily empty
  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithMoreThanTwoValues")
  void should_fail_if_actual_does_not_contain_any_of_the_given_values(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    Object values = type.array(0, 4);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsAnyOf(type.assertThat(actual), values));
    // THEN
    then(assertionError).hasMessage(shouldContainAnyOf(actual, values, StandardComparisonStrategy.instance()).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_does_not_contain_the_given_value(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    Object values = type.array(0, 0);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsAnyOf(type.assertThat(actual), values));
    // THEN
    then(assertionError).hasMessage(shouldContainAnyOf(actual, values, StandardComparisonStrategy.instance()).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_does_not_contain_any_of_the_given_values_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    Object values = type.equivalentArray(4, 5);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsAnyOf(type.assertThatUsingElementComparator(actual),
                                                                       values));
    // THEN
    then(assertionError).hasMessage(shouldContainAnyOf(actual, values, comparisonStrategy).create());
  }

}
