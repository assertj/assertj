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
import static org.assertj.core.error.ShouldContainSequence.shouldContainSequence;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

/// Tests the `containsSequence(values)` assertion of every one-dimensional array type, e.g.
/// [org.assertj.core.api.AbstractIntArrayAssert#containsSequence(int...)].
///
/// The element ids are chosen so that the cases stay meaningful for [ArrayType#BOOLEAN], whose elements are `false` for id
/// `0` and `true` otherwise.
///
/// The custom comparison strategy cases only run for the types having an element comparator, i.e. not [ArrayType#BOOLEAN] as
/// boolean arrays don't support element comparators.
///
/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Mikhail Mazursky
class ArrayAssert_containsSequence_Test {

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_and_given_values_are_empty(ArrayType type) {
    type.containsSequence(type.assertThat(type.emptyArray()), type.emptyArray());
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_sequence(ArrayType type) {
    type.containsSequence(type.assertThat(type.array(1, 2, 0, 3)), type.array(2, 0));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_and_sequence_are_equal(ArrayType type) {
    type.containsSequence(type.assertThat(type.array(1, 2, 0, 3)), type.array(1, 2, 0, 3));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_contains_full_sequence_even_if_partial_sequence_is_found_before(ArrayType type) {
    // GIVEN
    // actual starts with { 1, 2 }, a partial sequence of { 1, 2, 3 }
    Object actual = type.array(1, 2, 0, 1, 2, 3);
    // WHEN/THEN
    type.containsSequence(type.assertThat(actual), type.array(1, 2, 3));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_contains_sequence_according_to_custom_comparison_strategy(ArrayType type) {
    type.containsSequence(type.assertThatUsingElementComparator(type.array(1, 2, 0, 3)), type.equivalentArray(2, 0));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_and_sequence_are_equal_according_to_custom_comparison_strategy(ArrayType type) {
    type.containsSequence(type.assertThatUsingElementComparator(type.array(1, 2, 0, 3)), type.equivalentArray(1, 2, 0, 3));
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_is_null(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSequence(type.assertThat(actual), type.array(1)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @ParameterizedTest
  @EnumSource
  void should_throw_error_if_sequence_is_null(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 0, 3);
    // WHEN
    var exception = catchNullPointerException(() -> type.containsSequence(type.assertThat(actual), null));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 0, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSequence(type.assertThat(actual), type.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(actual).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_sequence_is_bigger_than_actual(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 0, 3);
    Object sequence = type.array(1, 2, 0, 3, 4, 5);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSequence(type.assertThat(actual), sequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(actual, sequence).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_does_not_contain_whole_sequence(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3, 4);
    Object sequence = type.array(1, 0);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSequence(type.assertThat(actual), sequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(actual, sequence).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_contains_first_elements_of_sequence(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3, 4);
    Object sequence = type.array(2, 3, 0);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSequence(type.assertThat(actual), sequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(actual, sequence).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSequence(type.assertThatUsingElementComparator(actual),
                                                                          type.equivalentArray(1)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_throw_error_if_sequence_is_null_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 0, 3);
    // WHEN
    var exception = catchNullPointerException(() -> type.containsSequence(type.assertThatUsingElementComparator(actual),
                                                                          null));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 0, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSequence(type.assertThatUsingElementComparator(actual),
                                                                          type.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(actual).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_sequence_is_bigger_than_actual_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 0, 3);
    Object sequence = type.equivalentArray(1, 2, 0, 3, 4, 5);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSequence(type.assertThatUsingElementComparator(actual),
                                                                          sequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(actual, sequence, comparisonStrategy).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_does_not_contain_whole_sequence_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3, 4);
    Object sequence = type.equivalentArray(1, 0);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSequence(type.assertThatUsingElementComparator(actual),
                                                                          sequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(actual, sequence, comparisonStrategy).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_contains_first_elements_of_sequence_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3, 4);
    Object sequence = type.equivalentArray(2, 3, 0);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsSequence(type.assertThatUsingElementComparator(actual),
                                                                          sequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(actual, sequence, comparisonStrategy).create());
  }

}
