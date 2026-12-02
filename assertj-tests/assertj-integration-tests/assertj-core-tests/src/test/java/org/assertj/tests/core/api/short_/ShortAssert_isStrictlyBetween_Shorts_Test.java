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
package org.assertj.tests.core.api.short_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeBetween.shouldBeBetween;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author William Delanoue
class ShortAssert_isStrictlyBetween_Shorts_Test {

  private static final Short ZERO = (short) 0;
  private static final Short ONE = (short) 1;
  private static final Short TWO = (short) 2;
  private static final Short TEN = (short) 10;

  @Test
  void should_pass_if_actual_is_in_range() {
    assertThat(ONE).isStrictlyBetween(ZERO, TEN);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Short actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isStrictlyBetween(ZERO, ONE));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_start_is_null() {
    // GIVEN
    Short start = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isStrictlyBetween(start, ONE));
    // THEN
    then(exception).hasMessage("The start range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_end_is_null() {
    // GIVEN
    Short end = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ONE).isStrictlyBetween(ZERO, end));
    // THEN
    then(exception).hasMessage("The end range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_actual_is_equal_to_range_start() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isStrictlyBetween(ONE, TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, ONE, TEN, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_range_end() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isStrictlyBetween(ZERO, ONE));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, ZERO, ONE, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_not_in_range_start() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isStrictlyBetween(TWO, TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(ONE, TWO, TEN, false, false).create());
  }

  @Test
  void should_fail_if_range_end_is_equal_to_range_start() {
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(ONE).isStrictlyBetween(ZERO, ZERO));
    // THEN
    then(exception).hasMessage("The end value <0> must not be less than or equal to the start value <0>!");
  }

}
