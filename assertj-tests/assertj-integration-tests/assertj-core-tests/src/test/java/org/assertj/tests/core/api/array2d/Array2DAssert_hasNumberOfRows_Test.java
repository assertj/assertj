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

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveDimensions.shouldHaveFirstDimension;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.api.array2d.Array2DType.everyTypeWithRowSizes;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

/// Tests [org.assertj.core.api.Array2DAssert#hasNumberOfRows(int)] for every two-dimensional array type.
///
/// @author Maciej Wajcht
/// @author Sekar Mylsamy
class Array2DAssert_hasNumberOfRows_Test {

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_has_given_number_of_rows(Array2DType type) {
    type.assertThat(type.withRowSizes(3, 1)).hasNumberOfRows(2);
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_is_null(Array2DType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasNumberOfRows(2));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_number_of_rows_of_actual_is_not_equal_to_expected(Array2DType type) {
    // GIVEN
    Object actual = type.withRowSizes(3, 1);
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasNumberOfRows(3));
    // THEN
    then(assertionError).hasMessage(shouldHaveFirstDimension(actual, 2, 3).create());
  }

  @ParameterizedTest
  @MethodSource("arrays_with_three_rows")
  void should_pass_if_number_of_rows_of_jagged_actual_is_equal_to_expected(Array2DType type, Object actual) {
    type.assertThat(actual).hasNumberOfRows(3);
  }

  @ParameterizedTest
  @MethodSource("arrays_with_three_rows")
  void should_fail_if_number_of_rows_of_jagged_actual_is_not_equal_to_expected(Array2DType type, Object actual) {
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasNumberOfRows(2));
    // THEN
    then(assertionError).hasMessage(shouldHaveFirstDimension(actual, 3, 2).create());
  }

  static Stream<Arguments> arrays_with_three_rows() {
    return everyTypeWithRowSizes(new int[] { 3, 3, 3 }, new int[] { 1, 1, 2 }, new int[] { 2, 1, 3 });
  }

}
