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
package org.assertj.tests.core.api.atomic.integer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

class AtomicIntegerAssert_hasValueGreaterThan_Test {

  @Test
  void should_pass_if_actual_value_is_greater_than_other() {
    assertThat(new AtomicInteger(8)).hasValueGreaterThan(6);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicInteger actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasValueGreaterThan(6));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_value_is_equal_to_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new AtomicInteger(6)).hasValueGreaterThan(6));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(6, 6).create());
  }

  @Test
  void should_fail_if_actual_value_is_less_than_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new AtomicInteger(6)).hasValueGreaterThan(8));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(6, 8).create());
  }

}
