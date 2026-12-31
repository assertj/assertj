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
import static org.assertj.core.error.ShouldBeAnArray.shouldBeAnArray;
import static org.assertj.core.error.ShouldHaveSameSizeAs.shouldHaveSameSizeAs;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/// Tests [org.assertj.core.api.EnumerableAssert#hasSameSizeAs(Object)] for every one-dimensional array type.
///
/// @author Nicolas François
/// @author Joel Costigliola
class ArrayAssert_hasSameSizeAs_with_Array_Test {

  @ParameterizedTest
  @EnumSource
  void should_pass_if_size_of_actual_is_equal_to_size_of_other_object_array(ArrayType type) {
    type.assertThat(type.withSize(3)).hasSameSizeAs(new String[] { "Solo", "Leia", "Luke" });
  }

  @ParameterizedTest
  @EnumSource
  void should_pass_if_size_of_actual_is_equal_to_size_of_other_primitive_array(ArrayType type) {
    type.assertThat(type.withSize(3)).hasSameSizeAs(new int[] { 1, 2, 3 });
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_actual_is_null(ArrayType type) {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasSameSizeAs(new String[] { "Solo", "Leia" }));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_other_is_null(ArrayType type) {
    // GIVEN
    Object actual = type.withSize(3);
    String[] other = null;
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasSameSizeAs(other));
    // THEN
    then(assertionError).hasMessage(shouldBeAnArray(other).create());
  }

  @ParameterizedTest
  @EnumSource
  void should_fail_if_size_of_actual_is_not_equal_to_size_of_other(ArrayType type) {
    // GIVEN
    Object actual = type.withSize(3);
    String[] other = { "Solo", "Leia" };
    // WHEN
    var assertionError = expectAssertionError(() -> type.assertThat(actual).hasSameSizeAs(other));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameSizeAs(actual, other, 3, 2).create());
  }

}
