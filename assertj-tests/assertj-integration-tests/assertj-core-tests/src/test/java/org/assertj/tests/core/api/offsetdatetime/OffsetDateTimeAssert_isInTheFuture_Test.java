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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeInTheFuture.shouldBeInTheFuture;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class OffsetDateTimeAssert_isInTheFuture_Test {

  private static final OffsetDateTime REFERENCE = OffsetDateTime.now(ZoneOffset.UTC);
  private static final OffsetDateTime BEFORE = REFERENCE.minusHours(1);
  private static final OffsetDateTime AFTER = REFERENCE.plusHours(1);
  private static final OffsetDateTime REFERENCE_WITH_DIFFERENT_OFFSET = REFERENCE.withOffsetSameInstant(ZoneOffset.ofHours(3));
  private static final OffsetDateTime BEFORE_WITH_DIFFERENT_OFFSET = REFERENCE_WITH_DIFFERENT_OFFSET.minusHours(1);
  private static final OffsetDateTime AFTER_WITH_DIFFERENT_OFFSET = REFERENCE_WITH_DIFFERENT_OFFSET.plusHours(1);

  @Test
  void should_pass_if_actual_is_in_the_future() {
    assertThat(AFTER).isInTheFuture();
  }

  @Test
  void should_pass_if_actual__with_different_offset_is_in_the_future() {
    assertThat(AFTER_WITH_DIFFERENT_OFFSET).isInTheFuture();
  }

  @Test
  void should_fail_if_actual_is_now() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).isInTheFuture());
    // THEN
    then(assertionError).hasMessage(shouldBeInTheFuture(REFERENCE).create());
  }

  @Test
  void should_fail_if_actual_with_different_offset_is_now() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE_WITH_DIFFERENT_OFFSET).isInTheFuture());
    // THEN
    then(assertionError).hasMessage(shouldBeInTheFuture(REFERENCE_WITH_DIFFERENT_OFFSET).create());
  }

  @Test
  void should_fail_if_actual_is_in_the_past() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(BEFORE).isInTheFuture());
    // THEN
    then(assertionError).hasMessage(shouldBeInTheFuture(BEFORE).create());
  }

  @Test
  void should_fail_if_actual_with_different_offset_is_in_the_past() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(BEFORE_WITH_DIFFERENT_OFFSET).isInTheFuture());
    // THEN
    then(assertionError).hasMessage(shouldBeInTheFuture(BEFORE_WITH_DIFFERENT_OFFSET).create());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    OffsetDateTime actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isInTheFuture());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }
}
