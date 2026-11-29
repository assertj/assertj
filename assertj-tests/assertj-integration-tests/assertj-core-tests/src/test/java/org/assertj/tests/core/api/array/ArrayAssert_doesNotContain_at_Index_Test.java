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
import static org.assertj.core.data.Index.atIndex;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.error.ShouldNotContainAtIndex.shouldNotContainAtIndex;
import static org.assertj.tests.core.testkit.TestData.someIndex;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

/// Tests the `doesNotContain(value, index)` assertion of every one-dimensional array type, e.g.
/// [org.assertj.core.api.AbstractIntArrayAssert#doesNotContain(int, org.assertj.core.data.Index)].
///
/// The custom comparison strategy cases only run for the types having an element comparator, i.e. not [ArrayType#BOOLEAN] as
/// boolean arrays don't support element comparators.
///
/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Mikhail Mazursky
class ArrayAssert_doesNotContain_at_Index_Test {

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_does_not_contain_value_at_Index(ArrayType type) {
    type.doesNotContainAtIndex(type.assertThat(type.array(1, 0, 2)), type.element(1), atIndex(1));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_is_empty(ArrayType type) {
    type.doesNotContainAtIndex(type.assertThat(type.emptyArray()), type.element(1), someIndex());
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_Index_is_out_of_bounds(ArrayType type) {
    type.doesNotContainAtIndex(type.assertThat(type.array(1, 0, 2)), type.element(1), atIndex(6));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_does_not_contain_value_at_Index_according_to_custom_comparison_strategy(ArrayType type) {
    type.doesNotContainAtIndex(type.assertThatUsingElementComparator(type.array(1, 2, 3)), type.equivalent(1), atIndex(1));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_is_empty_whatever_custom_comparison_strategy_is(ArrayType type) {
    type.doesNotContainAtIndex(type.assertThatUsingElementComparator(type.emptyArray()), type.equivalent(2), someIndex());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_Index_is_out_of_bounds_whatever_custom_comparison_strategy_is(ArrayType type) {
    type.doesNotContainAtIndex(type.assertThatUsingElementComparator(type.array(1, 2, 3)), type.equivalent(2), atIndex(6));
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_is_null(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.doesNotContainAtIndex(type.assertThat(actual), type.element(1),
                                                                               someIndex()));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @ParameterizedTest
  @EnumSource
  void should_throw_error_if_Index_is_null(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 0, 2);
    // WHEN
    var exception = catchNullPointerException(() -> type.doesNotContainAtIndex(type.assertThat(actual), type.element(1),
                                                                               null));
    // THEN
    then(exception).hasMessage("Index should not be null");
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_contains_value_at_index(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 0, 2);
    // WHEN
    var assertionError = expectAssertionError(() -> type.doesNotContainAtIndex(type.assertThat(actual), type.element(1),
                                                                               atIndex(0)));
    // THEN
    then(assertionError).hasMessage(shouldNotContainAtIndex(actual, type.element(1), atIndex(0)).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.doesNotContainAtIndex(type.assertThatUsingElementComparator(actual),
                                                                               type.equivalent(2), someIndex()));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_throw_error_if_Index_is_null_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    // WHEN
    var exception = catchNullPointerException(() -> type.doesNotContainAtIndex(type.assertThatUsingElementComparator(actual),
                                                                               type.equivalent(2), null));
    // THEN
    then(exception).hasMessage("Index should not be null");
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_contains_value_at_index_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 2, 3);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.doesNotContainAtIndex(type.assertThatUsingElementComparator(actual),
                                                                               type.equivalent(1), atIndex(0)));
    // THEN
    then(assertionError).hasMessage(shouldNotContainAtIndex(actual, type.equivalent(1), atIndex(0), comparisonStrategy).create());
  }

}
