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

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotHaveDuplicates.shouldNotHaveDuplicates;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.api.array.ArrayType.concat;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

/// Tests the `doesNotHaveDuplicates()` assertion of every one-dimensional array type, e.g.
/// [org.assertj.core.api.AbstractIntArrayAssert#doesNotHaveDuplicates()].
///
/// The custom comparison strategy cases only run for the types having an element comparator, i.e. not [ArrayType#BOOLEAN] as
/// boolean arrays don't support element comparators.
///
/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Mikhail Mazursky
class ArrayAssert_doesNotHaveDuplicates_Test {

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_does_not_have_duplicates(ArrayType type) {
    type.doesNotHaveDuplicates(type.assertThat(type.array(0, 1)));
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_is_empty(ArrayType type) {
    type.doesNotHaveDuplicates(type.assertThat(type.emptyArray()));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_does_not_have_duplicates_according_to_custom_comparison_strategy(ArrayType type) {
    type.doesNotHaveDuplicates(type.assertThatUsingElementComparator(type.array(1, 2, 3)));
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_pass_if_actual_is_empty_whatever_custom_comparison_strategy_is(ArrayType type) {
    type.doesNotHaveDuplicates(type.assertThatUsingElementComparator(type.emptyArray()));
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_is_null(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.doesNotHaveDuplicates(type.assertThat(actual)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_contains_duplicates(ArrayType type) {
    // GIVEN
    Object actual = type.array(1, 0, 1, 0);
    // WHEN
    var assertionError = expectAssertionError(() -> type.doesNotHaveDuplicates(type.assertThat(actual)));
    // THEN
    then(assertionError).hasMessage(shouldNotHaveDuplicates(actual, newLinkedHashSet(type.element(1), type.element(0))).create());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.doesNotHaveDuplicates(type.assertThatUsingElementComparator(actual)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @MethodSource("org.assertj.tests.core.api.array.ArrayType#typesWithElementComparator")
  void should_fail_if_actual_contains_duplicates_according_to_custom_comparison_strategy(ArrayType type) {
    // GIVEN
    Object actual = concat(type.array(1), type.equivalentArray(2), type.array(1, 2));
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(type.elementComparator());
    // WHEN
    var assertionError = expectAssertionError(() -> type.doesNotHaveDuplicates(type.assertThatUsingElementComparator(actual)));
    // THEN
    then(assertionError).hasMessage(shouldNotHaveDuplicates(actual, newLinkedHashSet(type.element(1), type.element(2)),
                                                            comparisonStrategy).create());
  }

}
