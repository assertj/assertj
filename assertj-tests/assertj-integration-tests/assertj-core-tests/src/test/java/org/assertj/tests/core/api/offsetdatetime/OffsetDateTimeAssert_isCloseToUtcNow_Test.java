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
package org.assertj.tests.core.api.offsetdatetime;

import static java.time.Clock.systemUTC;
import static java.time.OffsetDateTime.now;
import static java.time.temporal.ChronoUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;

/**
 * @author Nikolaos Georgiou
 */
class OffsetDateTimeAssert_isCloseToUtcNow_Test extends OffsetDateTimeAssertBaseTest {

  @Test
  void should_pass_when_executed_within_time_offset() {
    // GIVEN
    OffsetDateTime now = now(systemUTC());
    // THEN
    then(now).isCloseToUtcNow(within(1, SECONDS));
  }

  @Test
  void should_fail_when_executed_after_time_offset() {
    // GIVEN
    OffsetDateTime now = now(systemUTC()).minusSeconds(2);
    // THEN
    var error = expectAssertionError(() -> assertThat(now).isCloseToUtcNow(within(1, SECONDS)));
    // THEN
    then(error).hasMessageContaining("within 1 Seconds but difference was 2 Seconds");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    OffsetDateTime actual = null;
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).isCloseToUtcNow(within(1, SECONDS)));
    // THEN
    then(error).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_offset_parameter_is_null() {
    assertThatNullPointerException().isThrownBy(() -> assertThat(now()).isCloseToUtcNow(null))
                                    .withMessage("The offset should not be null");
  }
}
