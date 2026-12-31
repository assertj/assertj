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
package org.assertj.tests.core.api.atomic.long_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeLess.shouldBeLess;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;

class AtomicLongAssert_hasValueLessThan_Test {

  @Test
  void should_pass_if_actual_value_is_less_than_other() {
    assertThat(new AtomicLong(6L)).hasValueLessThan(8L);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicLong actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasValueLessThan(8L));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_value_is_equal_to_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new AtomicLong(6L)).hasValueLessThan(6L));
    // THEN
    then(assertionError).hasMessage(shouldBeLess(6L, 6L).create());
  }

  @Test
  void should_fail_if_actual_value_is_greater_than_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new AtomicLong(8L)).hasValueLessThan(6L));
    // THEN
    then(assertionError).hasMessage(shouldBeLess(8L, 6L).create());
  }

}
