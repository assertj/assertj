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
import static org.assertj.core.error.ShouldEndWith.shouldEndWith;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.BooleanArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Florent Biville
class BooleanArrayAssert_endsWith_Test {

  private static final boolean[] ACTUAL = { true, false, false, true };

  @Test
  void should_throw_error_if_sequence_is_null() {
    // GIVEN
    boolean[] sequence = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).endsWith(sequence));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(emptyArray()).endsWith(emptyArray());
  }

  @Test
  void should_pass_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    assertThat(ACTUAL).endsWith(emptyArray());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    boolean[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).endsWith(true));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_sequence_is_bigger_than_actual() {
    // GIVEN
    boolean[] sequence = { true, false, false, true, true, false };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).endsWith(sequence));
    // THEN
    then(assertionError).hasMessage(shouldEndWith(ACTUAL, sequence).create());
  }

  @Test
  void should_fail_if_actual_does_not_end_with_sequence() {
    // GIVEN
    boolean[] sequence = { true, false };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).endsWith(sequence));
    // THEN
    then(assertionError).hasMessage(shouldEndWith(ACTUAL, sequence).create());
  }

  @Test
  void should_fail_if_actual_ends_with_first_elements_of_sequence_only() {
    // GIVEN
    boolean[] sequence = { false, false };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).endsWith(sequence));
    // THEN
    then(assertionError).hasMessage(shouldEndWith(ACTUAL, sequence).create());
  }

  @Test
  void should_pass_if_actual_ends_with_sequence() {
    assertThat(ACTUAL).endsWith(false, true);
  }

  @Test
  void should_pass_if_actual_and_sequence_are_equal() {
    assertThat(ACTUAL).endsWith(true, false, false, true);
  }

}
