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

import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveSizeBetween.shouldHaveSizeBetween;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/// Tests [org.assertj.core.api.EnumerableAssert#hasSizeBetween(int, int)] for every one-dimensional array type.
class ArrayAssert_hasSizeBetween_Test {

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_is_null(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasSizeBetween(0, 6));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @EnumSource
  void should_throw_illegal_argument_exception_if_lower_boundary_is_greater_than_higher_boundary(ArrayType type) {
    // GIVEN
    Object actual = type.withSize(3);
    // WHEN
    var exception = catchIllegalArgumentException(() -> type.assertThat(actual).hasSizeBetween(4, 2));
    // THEN
    then(exception).hasMessage("The higher boundary <2> must be greater than the lower boundary <4>.");
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_size_of_actual_is_less_than_lower_boundary(ArrayType type) {
    // GIVEN
    Object actual = type.withSize(3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasSizeBetween(4, 6));
    // THEN
    then(assertionError).hasMessage(shouldHaveSizeBetween(actual, 3, 4, 6).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_size_of_actual_is_greater_than_higher_boundary(ArrayType type) {
    // GIVEN
    Object actual = type.withSize(3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasSizeBetween(0, 2));
    // THEN
    then(assertionError).hasMessage(shouldHaveSizeBetween(actual, 3, 0, 2).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_size_of_actual_is_between_boundaries(ArrayType type) {
    type.assertThat(type.withSize(3)).hasSizeBetween(1, 6);
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_size_of_actual_is_equal_to_both_boundaries(ArrayType type) {
    type.assertThat(type.withSize(3)).hasSizeBetween(3, 3);
  }

}
