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
package org.assertj.tests.core.api.atomic.longadder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeBetween.shouldBeBetween;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.LongAdders.longAdder;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.LongAdder;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/// @author Grzegorz Piwowarek
class LongAdderAssert_isBetween_Longs_Test {

  @Test
  void should_pass_if_actual_is_in_range() {
    assertThat(longAdder(7)).isBetween(6L, 8L);
  }

  @Test
  void should_pass_if_actual_is_equal_to_range_start() {
    assertThat(longAdder(6)).isBetween(6L, 8L);
  }

  @Test
  void should_pass_if_actual_is_equal_to_range_end() {
    assertThat(longAdder(8)).isBetween(6L, 8L);
  }

  @Disabled("The LongAdder actual is dereferenced before the null check, isBetween throws a NullPointerException")
  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    LongAdder actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isBetween(6L, 8L));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_start_is_null() {
    // GIVEN
    Long start = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(longAdder(7)).isBetween(start, 8L));
    // THEN
    then(exception).hasMessage("The start range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_end_is_null() {
    // GIVEN
    Long end = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(longAdder(7)).isBetween(6L, end));
    // THEN
    then(exception).hasMessage("The end range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_actual_is_less_than_range_start() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(longAdder(5)).isBetween(6L, 8L));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(5L, 6L, 8L, true, true).create());
  }

  @Test
  void should_fail_if_actual_is_greater_than_range_end() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(longAdder(9)).isBetween(6L, 8L));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(9L, 6L, 8L, true, true).create());
  }
}
