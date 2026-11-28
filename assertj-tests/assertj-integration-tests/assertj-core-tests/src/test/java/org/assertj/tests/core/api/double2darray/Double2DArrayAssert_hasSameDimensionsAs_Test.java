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
package org.assertj.tests.core.api.double2darray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeAnArray.shouldBeAnArray;
import static org.assertj.core.error.ShouldHaveSameDimensionsAs.shouldHaveSameDimensionsAs;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author Maciej Wajcht
class Double2DArrayAssert_hasSameDimensionsAs_Test {

  private static final double[][] ACTUAL = { { 1.0, 2.0, 3.0 }, { 4.0, 5.0, 6.0 } };

  @Test
  void should_pass_if_actual_has_same_dimensions_as_other_int_array() {
    assertThat(ACTUAL).hasSameDimensionsAs(new double[][] { { 0.0, 0.0, 0.0 }, { 0.0, 0.0, 0.0 } });
  }

  @Test
  void should_pass_if_actual_has_same_dimensions_as_other_array_of_another_type() {
    assertThat(ACTUAL).hasSameDimensionsAs(new String[][] { { "a", "b", "c" }, { "d", "e", "f" } });
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    double[][] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasSameDimensionsAs(ACTUAL));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_other_is_not_an_array() {
    // GIVEN
    String other = "not an array";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasSameDimensionsAs(other));
    // THEN
    then(assertionError).hasMessage(shouldBeAnArray(other).create());
  }

  @Test
  void should_fail_if_first_dimension_size_is_different() {
    // GIVEN
    double[][] other = { { 1.0, 2.0, 3.0 }, { 4.0, 5.0, 6.0 }, { 7.0, 8.0, 9.0 } };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasSameDimensionsAs(other));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameDimensionsAs(ACTUAL, other, 2, 3).create());
  }

  @Test
  void should_fail_if_second_dimension_size_is_different() {
    // GIVEN
    double[][] other = { { 1.0, 2.0, 3.0 }, { 4.0, 5.0 } };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasSameDimensionsAs(other));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameDimensionsAs(1, 3, 2, ACTUAL[1], other[1], ACTUAL, other).create());
  }

}
