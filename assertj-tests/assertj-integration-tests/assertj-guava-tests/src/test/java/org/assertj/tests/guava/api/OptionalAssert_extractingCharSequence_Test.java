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
package org.assertj.tests.guava.api;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeInstance.shouldBeInstance;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.guava.api.Assertions.assertThat;
import static org.assertj.tests.guava.testkit.AssertionErrors.expectAssertionError;

import org.junit.jupiter.api.Test;

import com.google.common.base.Optional;

class OptionalAssert_extractingCharSequence_Test {

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Optional<String> actual = null;
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).extractingCharSequence());
    // THEN
    then(error).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_when_optional_contains_nothing() {
    // GIVEN
    final Optional<String> actual = Optional.absent();
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).extractingCharSequence());
    // THEN
    then(error).hasMessage("Expecting Optional to contain a non-null instance but contained nothing (absent Optional)");
  }

  @Test
  void should_pass_when_actual_contains_a_value() {
    // GIVEN
    final Optional<String> actual = Optional.of("Test");
    // WHEN/THEN
    assertThat(actual).extractingCharSequence().isEqualTo("Test");
  }

  @Test
  void should_not_pass_when_actual_contains_other_than_charSequence() {
    // GIVEN
    final Optional<? extends Number> actual = Optional.of(12L);
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).extractingCharSequence());
    // THEN
    then(error).hasMessage(shouldBeInstance(12L, CharSequence.class).create());
  }

}
