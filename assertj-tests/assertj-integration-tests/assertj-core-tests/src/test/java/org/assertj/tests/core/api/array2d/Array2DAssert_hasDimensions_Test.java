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
import static org.assertj.core.error.ShouldHaveDimensions.shouldHaveSize;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.api.array2d.Array2DType.row;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/// Tests [org.assertj.core.api.Array2DAssert#hasDimensions(int, int)] for every two-dimensional array type.
///
/// @author Maciej Wajcht
class Array2DAssert_hasDimensions_Test {

  @ParameterizedTest
  @EnumSource
  void should_pass_if_actual_has_given_dimensions(Array2DType type) {
    type.assertThat(type.withRowSizes(3, 3)).hasDimensions(2, 3);
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_is_null(Array2DType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasDimensions(2, 3));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_first_dimension_size_of_actual_is_not_equal_to_expected_size(Array2DType type) {
    // GIVEN
    Object actual = type.withRowSizes(3, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasDimensions(3, 3));
    // THEN
    then(assertionError).hasMessage(shouldHaveFirstDimension(actual, 2, 3).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_second_dimension_size_of_actual_is_not_equal_to_expected_size(Array2DType type) {
    // GIVEN
    Object actual = type.withRowSizes(3, 2);
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasDimensions(2, 3));
    // THEN
    then(assertionError).hasMessage(shouldHaveSize(row(actual, 1), 2, 3, 1).create());
  }

}
