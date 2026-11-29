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
import static org.assertj.core.error.ShouldHaveSizeGreaterThan.shouldHaveSizeGreaterThan;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/// Tests [org.assertj.core.api.EnumerableAssert#hasSizeGreaterThan(int)] for every one-dimensional array type.
class ArrayAssert_hasSizeGreaterThan_Test {

  @ParameterizedTest
  @EnumSource
  void should_pass_if_size_of_actual_is_greater_than_boundary(ArrayType type) {
    type.assertThat(type.withSize(3)).hasSizeGreaterThan(2);
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_is_null(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasSizeGreaterThan(1));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_size_of_actual_is_equal_to_boundary(ArrayType type) {
    // GIVEN
    Object actual = type.withSize(3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasSizeGreaterThan(3));
    // THEN
    then(assertionError).hasMessage(shouldHaveSizeGreaterThan(actual, 3, 3).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_size_of_actual_is_less_than_boundary(ArrayType type) {
    // GIVEN
    Object actual = type.withSize(3);
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasSizeGreaterThan(6));
    // THEN
    then(assertionError).hasMessage(shouldHaveSizeGreaterThan(actual, 3, 6).create());
  }

}
