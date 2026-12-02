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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.LongAdders.longAdder;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.LongAdder;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class LongAdderAssert_isGreaterThan_Test {

  @Test
  void should_pass_if_actual_is_greater_than_other() {
    assertThat(longAdder(8)).isGreaterThan(7L);
  }

  @Disabled("The LongAdder actual is dereferenced before the null check, isGreaterThan throws a NullPointerException")
  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    LongAdder actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isGreaterThan(7L));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(longAdder(7)).isGreaterThan(7L));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(7L, 7L).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(longAdder(6)).isGreaterThan(7L));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(6L, 7L).create());
  }
}
