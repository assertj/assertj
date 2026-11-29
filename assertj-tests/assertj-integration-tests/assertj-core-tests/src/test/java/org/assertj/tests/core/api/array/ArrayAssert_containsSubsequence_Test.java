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
import static org.assertj.core.error.ShouldContainSubsequence.actualDoesNotHaveEnoughElementsToContainSubsequence;
import static org.assertj.core.error.ShouldContainSubsequence.shouldContainSubsequence;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

/// Tests the `containsSubsequence(values)` assertion of every one-dimensional array type, e.g.
/// [org.assertj.core.api.AbstractIntArrayAssert#containsSubsequence(int...)].
///
/// The element ids are chosen so that the cases stay meaningful for [ArrayType#BOOLEAN], whose elements are `false` for id
/// `0` and `true` otherwise.
///
/// The custom comparison strategy cases only run for the types having an element comparator, i.e. not [ArrayType#BOOLEAN] as
/// boolean arrays don't support element comparators.
///
/// @author Marcin Mikosik
/// @author Natália Struharová
/// @author Filip Hrisfaov
class ArrayAssert_containsSubsequence_Test {

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_and_subsequence_are_empty(ArrayType type) {
    type.containsSubsequence(type.assertThat(type.emptyArray()), type.emptyArray());
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_subsequence_without_gaps(ArrayType type) {
    type.containsSubsequence(type.assertThat(type.array(0, 1, 2, 3)), type.array(0, 1));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_subsequence_with_gaps(ArrayType type) {
    type.containsSubsequence(type.assertThat(type.array(0, 1, 2, 3)), type.array(0, 2, 3));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_and_subsequence_are_equal(ArrayType type) {
    type.containsSubsequence(type.assertThat(type.array(0, 1, 2, 3)), type.array(0, 1, 2, 3));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_full_subsequence_even_if_partial_subsequence_is_found_before(ArrayType type) {
    // GIVEN
    // actual starts with { 1, 2 }, a partial subsequence of { 1, 2, 3 }
    Object actual = type.array(1, 2, 0, 1, 2, 3);
    // WHEN/THEN
    type.containsSubsequence(type.assertThat(actual), type.array(1, 2, 3));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_contains_subsequence_according_to_custom_comparison_strategy(ArrayType type) {
    type.containsSubsequence(type.assertThatUsingElementComparator(type.array(0, 1, 2, 3)), type.equivalentArray(0, 2, 3));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_and_subsequence_are_equal_according_to_custom_comparison_strategy(ArrayType type) {
    type.containsSubsequence(type.assertThatUsingElementComparator(type.array(0, 1, 2, 3)),
                             type.equivalentArray(0, 1, 2, 3));
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_is_null(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSubsequence(type.assertThat(actual), type.array(1)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @ParameterizedTest
  @EnumSource
  void should_throw_error_if_subsequence_is_null(ArrayType type) {
    // GIVEN
    Object actual = type.array(0, 1, 2, 3);
    // WHEN
    var exception = catchNullPointerException(() -> type.containsSubsequence(type.assertThat(actual), null));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_subsequence_is_empty_and_actual_is_not(ArrayType type) {
    // GIVEN
    Object actual = type.array(0, 1, 2, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSubsequence(type.assertThat(actual), type.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(actual).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_subsequence_is_bigger_than_actual(ArrayType type) {
    // GIVEN
    Object actual = type.array(0, 1, 2, 3);
    Object subsequence = type.array(0, 1, 2, 3, 4);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSubsequence(type.assertThat(actual), subsequence));
    // THEN
    then(assertionError).hasMessage(actualDoesNotHaveEnoughElementsToContainSubsequence(actual, subsequence).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_does_not_contain_whole_subsequence(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3, 4);
    Object subsequence = type.array(1, 0);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSubsequence(type.assertThat(actual), subsequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSubsequence(actual, subsequence, 1,
                                                             StandardComparisonStrategy.instance()).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_contains_subsequence_values_in_different_order(ArrayType type) {
    // GIVEN
    Object actual = type.array(0, 1, 2, 3);
    Object subsequence = type.array(2, 0);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSubsequence(type.assertThat(actual), subsequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSubsequence(actual, subsequence, 1,
                                                             StandardComparisonStrategy.instance()).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_contains_first_elements_of_subsequence_but_not_whole_subsequence(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3, 4);
    Object subsequence = type.array(2, 3, 0);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSubsequence(type.assertThat(actual), subsequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSubsequence(actual, subsequence, 2,
                                                             StandardComparisonStrategy.instance()).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_does_not_have_enough_elements_left_to_contain_subsequence_elements_still_to_be_matched(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3, 4, 5);
    Object subsequence = type.array(1, 4, 0);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSubsequence(type.assertThat(actual), subsequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSubsequence(actual, subsequence, 2,
                                                             StandardComparisonStrategy.instance()).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSubsequence(type.assertThatUsingElementComparator(actual),
                                                                             type.equivalentArray(1)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_throw_error_if_subsequence_is_null_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = type.array(0, 1, 2, 3);
    // WHEN
    var exception = catchNullPointerException(() -> type.containsSubsequence(type.assertThatUsingElementComparator(actual),
                                                                             null));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_subsequence_is_empty_and_actual_is_not_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = type.array(0, 1, 2, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSubsequence(type.assertThatUsingElementComparator(actual),
                                                                             type.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(actual).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_subsequence_is_bigger_than_actual_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(0, 1, 2, 3);
    Object subsequence = type.equivalentArray(0, 1, 2, 3, 4);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSubsequence(type.assertThatUsingElementComparator(actual),
                                                                             subsequence));
    // THEN
    then(assertionError).hasMessage(actualDoesNotHaveEnoughElementsToContainSubsequence(actual, subsequence).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_does_not_contain_whole_subsequence_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3, 4);
    Object subsequence = type.equivalentArray(1, 0);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSubsequence(type.assertThatUsingElementComparator(actual),
                                                                             subsequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSubsequence(actual, subsequence, 1, comparisonStrategy).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_does_not_contain_any_subsequence_elements_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3, 4);
    Object subsequence = type.equivalentArray(0, 5);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSubsequence(type.assertThatUsingElementComparator(actual),
                                                                             subsequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSubsequence(actual, subsequence, 0, comparisonStrategy).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_contains_first_elements_of_subsequence_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3, 4);
    Object subsequence = type.equivalentArray(2, 3, 0);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSubsequence(type.assertThatUsingElementComparator(actual),
                                                                             subsequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSubsequence(actual, subsequence, 2, comparisonStrategy).create());
  }

}
