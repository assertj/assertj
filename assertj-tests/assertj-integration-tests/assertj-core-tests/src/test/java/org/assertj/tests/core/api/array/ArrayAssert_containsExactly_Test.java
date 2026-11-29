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
import static org.assertj.core.error.ShouldContainExactly.elementsDifferAtIndex;
import static org.assertj.core.error.ShouldContainExactly.shouldContainExactly;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.Arrays.asList;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.api.array.ArrayType.BYTE;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/// Tests the `containsExactly(values)` assertion of every one-dimensional array type, e.g.
/// [org.assertj.core.api.AbstractIntArrayAssert#containsExactly(int...)].
///
/// [ArrayType#BYTE] is excluded as [org.assertj.core.api.AbstractByteArrayAssert#containsExactly(byte...)] compares the arrays
/// directly (ignoring any element comparator), its cases being covered by `ByteArrayAssert_containsExactly_Test`.
///
/// The custom comparison strategy cases only run for the types having an element comparator, i.e. not [ArrayType#BOOLEAN] as
/// boolean arrays don't support element comparators.
///
/// @author Jean-Christophe Gay
/// @author Nicolas François
class ArrayAssert_containsExactly_Test {

  @ParameterizedTest
  @MethodSource("types_except_byte")
  void should_pass_if_actual_contains_given_values_exactly(ArrayType type) {
    type.containsExactly(type.assertThat(type.array(2, 0, 1)), type.array(2, 0, 1));
  }

  @ParameterizedTest
  @MethodSource("types_except_byte")
  void should_pass_if_actual_contains_given_values_exactly_with_duplicate_elements(ArrayType type) {
    type.containsExactly(type.assertThat(type.array(2, 0, 0)), type.array(2, 0, 0));
  }

  @ParameterizedTest
  @MethodSource("types_except_byte")
  void should_pass_if_actual_and_given_values_are_empty(ArrayType type) {
    type.containsExactly(type.assertThat(type.emptyArray()), type.emptyArray());
  }

  @ParameterizedTest
  @MethodSource("types_with_element_comparator_except_byte")
  void should_pass_if_actual_contains_given_values_exactly_according_to_custom_comparison_strategy(ArrayType type) {
    type.containsExactly(type.assertThatUsingElementComparator(type.array(1, 2, 3)), type.equivalentArray(1, 2, 3));
  }

  @ParameterizedTest
  @MethodSource("types_except_byte")
  void should_fail_if_actual_contains_given_values_exactly_but_in_different_order(ArrayType type) {
    // GIVEN
    Object actual = type.array(2, 0, 1);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactly(type.assertThat(actual), type.array(2, 1, 0)));
    // THEN
    then(assertionError).hasMessage(elementsDifferAtIndex(type.element(0), type.element(1), 1).create());
  }

  @ParameterizedTest
  @MethodSource("types_except_byte")
  void should_fail_if_arrays_have_different_sizes(ArrayType type) {
    // GIVEN
    Object actual = type.array(2, 0, 1);
    Object values = type.array(2, 0);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactly(type.assertThat(actual), values));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(actual, asList(values), emptyList(),
                                                         List.of(type.element(1))).create());
  }

  @ParameterizedTest
  @MethodSource("types_except_byte")
  void should_fail_if_arrays_have_different_sizes_for_large_arrays(ArrayType type) {
    // GIVEN
    Object actual = type.array(IntStream.range(0, 2000).toArray());
    Object values = type.array(IntStream.rangeClosed(0, 2000).toArray());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactly(type.assertThat(actual), values));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(actual, asList(values), List.of(type.element(2000)),
                                                         emptyList()).create());
  }

  @ParameterizedTest
  @MethodSource("types_except_byte")
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not(ArrayType type) {
    // GIVEN
    Object actual = type.array(2, 0, 1);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactly(type.assertThat(actual), type.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(actual).create());
  }

  @ParameterizedTest
  @MethodSource("types_except_byte")
  void should_throw_error_if_array_of_values_to_look_for_is_null(ArrayType type) {
    // GIVEN
    Object actual = type.array(2, 0, 1);
    // WHEN
    var exception = catchNullPointerException(() -> type.containsExactly(type.assertThat(actual), null));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @ParameterizedTest
  @MethodSource("types_except_byte")
  void should_fail_if_actual_is_null(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactly(type.assertThat(actual), type.array(1)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @MethodSource("types_except_byte")
  void should_fail_if_actual_does_not_contain_given_values_exactly(ArrayType type) {
    // GIVEN
    Object actual = type.array(2, 0, 1);
    Object values = type.array(2, 1, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactly(type.assertThat(actual), values));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(actual, asList(values), List.of(type.element(3)),
                                                         List.of(type.element(0))).create());
  }

  @ParameterizedTest
  @MethodSource("types_except_byte")
  void should_fail_if_actual_contains_all_given_values_but_size_differ(ArrayType type) {
    // GIVEN
    Object actual = type.array(2, 0, 1);
    Object values = type.array(2, 0, 1, 1);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactly(type.assertThat(actual), values));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(actual, asList(values), List.of(type.element(1)),
                                                         emptyList()).create());
  }

  @ParameterizedTest
  @MethodSource("types_with_element_comparator_except_byte")
  void should_fail_if_actual_contains_given_values_exactly_but_in_different_order_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactly(type.assertThatUsingElementComparator(actual),
                                                                         type.equivalentArray(1, 3, 2)));
    // THEN
    then(assertionError).hasMessage(elementsDifferAtIndex(type.element(2), type.equivalent(3), 1,
                                                          comparisonStrategy).create());
  }

  @ParameterizedTest
  @MethodSource("types_with_element_comparator_except_byte")
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactly(type.assertThatUsingElementComparator(actual),
                                                                         type.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(actual).create());
  }

  @ParameterizedTest
  @MethodSource("types_with_element_comparator_except_byte")
  void should_throw_error_if_array_of_values_to_look_for_is_null_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    // WHEN
    var exception = catchNullPointerException(() -> type.containsExactly(type.assertThatUsingElementComparator(actual),
                                                                         null));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @ParameterizedTest
  @MethodSource("types_with_element_comparator_except_byte")
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactly(type.assertThatUsingElementComparator(actual),
                                                                         type.equivalentArray(1)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @MethodSource("types_with_element_comparator_except_byte")
  void should_fail_if_actual_does_not_contain_given_values_exactly_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    Object values = type.equivalentArray(1, 2, 4);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactly(type.assertThatUsingElementComparator(actual),
                                                                         values));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(actual, asList(values), List.of(type.equivalent(4)),
                                                         List.of(type.element(3)), comparisonStrategy).create());
  }

  @ParameterizedTest
  @MethodSource("types_with_element_comparator_except_byte")
  void should_fail_if_actual_contains_all_given_values_but_size_differ_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    Object values = type.equivalentArray(1, 2, 3, 3);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.containsExactly(type.assertThatUsingElementComparator(actual),
                                                                         values));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(actual, asList(values), List.of(type.equivalent(3)), emptyList(),
                                                         comparisonStrategy).create());
  }

  static Stream<ArrayType> types_except_byte() {
    return Stream.of(ArrayType.values()).filter(type -> type != BYTE);
  }

  static Stream<ArrayType> types_with_element_comparator_except_byte() {
    return ArrayType.typesWithElementComparator().filter(type -> type != BYTE);
  }

}
