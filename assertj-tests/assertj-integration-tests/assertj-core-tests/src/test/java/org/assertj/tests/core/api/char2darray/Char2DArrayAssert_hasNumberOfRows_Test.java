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
package org.assertj.tests.core.api.char2darray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveDimensions.shouldHaveFirstDimension;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/// @author Sekar Mylsamy
class Char2DArrayAssert_hasNumberOfRows_Test {

  @Test
  void should_pass_if_actual_has_given_number_of_rows() {
    assertThat(new char[][] { { 'b', 'c', 'd' }, { 'e' } }).hasNumberOfRows(2);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    char[][] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasNumberOfRows(2));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_number_of_rows_of_actual_is_not_equal_to_expected() {
    // GIVEN
    char[][] actual = { { 'b', 'c', 'd' }, { 'e' } };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasNumberOfRows(3));
    // THEN
    then(assertionError).hasMessage(shouldHaveFirstDimension(actual, 2, 3).create());
  }

  @ParameterizedTest
  @MethodSource("arrays_with_three_rows")
  void should_pass_if_number_of_rows_of_jagged_actual_is_equal_to_expected(char[][] actual) {
    assertThat(actual).hasNumberOfRows(3);
  }

  @ParameterizedTest
  @MethodSource("arrays_with_three_rows")
  void should_fail_if_number_of_rows_of_jagged_actual_is_not_equal_to_expected(char[][] actual) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasNumberOfRows(2));
    // THEN
    then(assertionError).hasMessage(shouldHaveFirstDimension(actual, 3, 2).create());
  }

  static Stream<char[][]> arrays_with_three_rows() {
    return Stream.of(new char[][] { { 'a', 'b', 'c' }, { 'd', 'e', 'f' }, { 'g', 'h', 'i' } },
                     new char[][] { { 'a' }, { 'b' }, { 'c', 'd' } },
                     new char[][] { { 'a', 'b' }, { 'c' }, { 'd', 'e', 'f' } });
  }
}
