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
package org.assertj.tests.core.api.booleanarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainOnly.shouldContainOnly;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Lists.newArrayList;
import static org.assertj.tests.core.testkit.BooleanArrays.arrayOf;
import static org.assertj.tests.core.testkit.BooleanArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class BooleanArrayAssert_containsOnly_Test {

  private static final boolean[] ACTUAL = { true, false };

  @Test
  void should_pass_if_actual_contains_given_values_only() {
    assertThat(ACTUAL).containsOnly(true, false);
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_in_different_order() {
    assertThat(ACTUAL).containsOnly(false, true);
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_more_than_once() {
    // GIVEN
    boolean[] actual = arrayOf(true, false, true, false);
    // WHEN/THEN
    then(actual).containsOnly(true, false);
  }

  @Test
  void should_pass_if_actual_contains_given_values_only_even_if_duplicated() {
    assertThat(ACTUAL).containsOnly(true, false, true, false);
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(emptyArray()).containsOnly(emptyArray());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsOnly(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null() {
    // GIVEN
    boolean[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsOnly(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    boolean[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnly(true));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_only() {
    // GIVEN
    boolean[] actual = arrayOf(true);
    boolean[] expected = { false };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnly(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainOnly(actual, expected, newArrayList(false), newArrayList(true)).create());
  }

}
