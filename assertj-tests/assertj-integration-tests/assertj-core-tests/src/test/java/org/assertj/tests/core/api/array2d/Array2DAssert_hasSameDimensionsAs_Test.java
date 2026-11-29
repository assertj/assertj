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
package org.assertj.tests.core.api.array2d;

import static java.lang.reflect.Array.getLength;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeAnArray.shouldBeAnArray;
import static org.assertj.core.error.ShouldHaveSameDimensionsAs.shouldHaveSameDimensionsAs;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.api.array2d.Array2DType.everyTypeWithRowSizes;
import static org.assertj.tests.core.api.array2d.Array2DType.row;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

/// Tests [org.assertj.core.api.Array2DAssert#hasSameDimensionsAs(Object)] for every two-dimensional array type.
///
/// @author Maciej Wajcht
class Array2DAssert_hasSameDimensionsAs_Test {

  @ParameterizedTest
  @MethodSource
  void should_pass_if_actual_has_same_dimensions_as_other_array_of_any_type(Array2DType type, Array2DType otherType) {
    type.assertThat(type.withRowSizes(3, 3)).hasSameDimensionsAs(otherType.withRowSizes(3, 3));
  }

  static Stream<Arguments> should_pass_if_actual_has_same_dimensions_as_other_array_of_any_type() {
    return Stream.of(Array2DType.values())
                 .flatMap(type -> Stream.of(Array2DType.values()).map(otherType -> arguments(type, otherType)));
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_is_null(Array2DType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasSameDimensionsAs(type.withRowSizes(3, 3)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_other_is_not_an_array(Array2DType type) {
    // GIVEN
    String other = "not an array";
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(type.withRowSizes(3, 3)).hasSameDimensionsAs(other));
    // THEN
    then(assertionError).hasMessage(shouldBeAnArray(other).create());
  }

  @ParameterizedTest
  @MethodSource
  void should_fail_if_first_dimension_size_is_different(Array2DType type, Object other) {
    // GIVEN
    Object actual = type.withRowSizes(3, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasSameDimensionsAs(other));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameDimensionsAs(actual, other, 2, getLength(other)).create());
  }

  static Stream<Arguments> should_fail_if_first_dimension_size_is_different() {
    return everyTypeWithRowSizes(new int[] { 3 }, new int[] { 3, 3, 3 }, new int[] { 3, 3, 3, 3 });
  }

  @ParameterizedTest
  @MethodSource
  void should_fail_if_any_row_size_is_different(Array2DType type, Object other, int rowIndex) {
    // GIVEN
    Object actual = type.withRowSizes(3, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasSameDimensionsAs(other));
    // THEN
    Object actualRow = row(actual, rowIndex);
    Object otherRow = row(other, rowIndex);
    then(assertionError).hasMessage(shouldHaveSameDimensionsAs(rowIndex, getLength(actualRow), getLength(otherRow), actualRow,
                                                               otherRow, actual, other).create());
  }

  static Stream<Arguments> should_fail_if_any_row_size_is_different() {
    return Stream.of(Array2DType.values())
                 .flatMap(type -> Stream.of(arguments(type, type.withRowSizes(1, 3), 0),
                                            arguments(type, type.withRowSizes(2, 3), 0),
                                            arguments(type, type.withRowSizes(3, 2), 1),
                                            arguments(type, type.withRowSizes(3, 4), 1),
                                            arguments(type, type.withRowSizes(4, 4), 0)));
  }

}
