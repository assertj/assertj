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
package org.assertj.tests.core.api.zoneddatetime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeInTheFuture.shouldBeInTheFuture;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.junit.jupiter.api.Test;

class ZonedDateTimeAssert_isInTheFuture_Test {

  private static final ZonedDateTime NOW = ZonedDateTime.now();
  private static final ZonedDateTime YESTERDAY = NOW.minusDays(1);
  private static final ZonedDateTime TOMORROW = NOW.plusDays(1);
  private static final ZonedDateTime NOW_WITH_DIFFERENT_ZONE = NOW.withZoneSameInstant(ZoneId.of("Asia/Tokyo"));
  private static final ZonedDateTime YESTERDAY_WITH_DIFFERENT_ZONE = NOW_WITH_DIFFERENT_ZONE.minusDays(1);
  private static final ZonedDateTime TOMORROW_WITH_DIFFERENT_ZONE = NOW_WITH_DIFFERENT_ZONE.plusDays(1);

  @Test
  void should_pass_if_actual_is_in_the_future() {
    assertThat(TOMORROW).isInTheFuture();
  }

  @Test
  void should_pass_if_actual__with_different_zone_is_in_the_future() {
    assertThat(TOMORROW_WITH_DIFFERENT_ZONE).isInTheFuture();
  }

  @Test
  void should_fail_if_actual_is_now() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NOW).isInTheFuture());
    // THEN
    then(assertionError).hasMessage(shouldBeInTheFuture(NOW).create());
  }

  @Test
  void should_fail_if_actual_with_different_zone_is_now() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NOW_WITH_DIFFERENT_ZONE).isInTheFuture());
    // THEN
    then(assertionError).hasMessage(shouldBeInTheFuture(NOW_WITH_DIFFERENT_ZONE).create());
  }

  @Test
  void should_fail_if_actual_is_in_the_past() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(YESTERDAY).isInTheFuture());
    // THEN
    then(assertionError).hasMessage(shouldBeInTheFuture(YESTERDAY).create());
  }

  @Test
  void should_fail_if_actual_with_different_zone_is_in_the_past() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(YESTERDAY_WITH_DIFFERENT_ZONE).isInTheFuture());
    // THEN
    then(assertionError).hasMessage(shouldBeInTheFuture(YESTERDAY_WITH_DIFFERENT_ZONE).create());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    ZonedDateTime actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isInTheFuture());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }
}
