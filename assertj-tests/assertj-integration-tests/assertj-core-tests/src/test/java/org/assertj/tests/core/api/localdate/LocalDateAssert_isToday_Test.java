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
package org.assertj.tests.core.api.localdate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeToday.shouldBeToday;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("LocalDateAssert isToday")
class LocalDateAssert_isToday_Test extends LocalDateAssertBaseTest {

  @Test
  void should_pass_if_actual_is_today() {
    assertThat(REFERENCE).isToday();
  }

  @Test
  void should_fail_if_actual_is_before_today() {
    // WHEN
    var error = expectAssertionError(() -> assertThat(BEFORE).isToday());
    // THEN
    then(error).hasMessage(shouldBeToday(BEFORE).create());
  }

  @Test
  void should_fail_if_actual_is_after_today() {
    // WHEN
    var error = expectAssertionError(() -> assertThat(AFTER).isToday());
    // THEN
    then(error).hasMessage(shouldBeToday(AFTER).create());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    LocalDate actual = null;
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).isToday());
    // THEN
    then(error).hasMessage(actualIsNull());
  }

}
