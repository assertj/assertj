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
package org.assertj.tests.core.api.short2darray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.Index.atIndex;
import static org.assertj.core.error.ShouldContainAtIndex.shouldContainAtIndex;
import static org.assertj.core.error.ShouldNotBeEmpty.shouldNotBeEmpty;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author Maciej Wajcht
class Short2DArrayAssert_contains_at_Index_Test {

  private static final short[][] ACTUAL = { { 1, 2 }, { 3, 4 } };

  @Test
  void should_pass_if_actual_contains_value_at_index() {
    assertThat(ACTUAL).contains(new short[] { 3, 4 }, atIndex(1));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    short[][] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).contains(new short[] { 3, 4 }, atIndex(1)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_actual_is_empty() {
    // GIVEN
    short[][] actual = {};
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).contains(new short[] { 3, 4 }, atIndex(0)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEmpty().create());
  }

  @Test
  void should_throw_error_if_index_is_null() {
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).contains(new short[] { 3, 4 }, null));
    // THEN
    then(exception).hasMessage("Index should not be null");
  }

  @Test
  void should_throw_error_if_index_is_out_of_bounds() {
    // WHEN
    var exception = catchThrowableOfType(IndexOutOfBoundsException.class,
                                         () -> assertThat(ACTUAL).contains(new short[] { 3, 4 }, atIndex(6)));
    // THEN
    then(exception).hasMessageContaining("Index should be between <0> and <1> (inclusive) but was:%n <6>".formatted());
  }

  @Test
  void should_fail_if_actual_does_not_contain_value_at_index() {
    // GIVEN
    short[] value = { 5, 6 };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).contains(value, atIndex(1)));
    // THEN
    then(assertionError).hasMessage(shouldContainAtIndex(ACTUAL, value, atIndex(1), ACTUAL[1]).create());
  }

  @Test
  void should_pass_if_actual_contains_int_array_value_at_index() {
    assertThat(ACTUAL).contains(new int[] { 3, 4 }, atIndex(1));
  }

  @Test
  void should_fail_if_actual_does_not_contain_int_array_value_at_index() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).contains(new int[] { 5, 6 }, atIndex(1)));
    // THEN
    then(assertionError).hasMessage(shouldContainAtIndex(ACTUAL, new short[] { 5, 6 }, atIndex(1), ACTUAL[1]).create());
  }
}
