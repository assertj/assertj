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
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.guava.api.Assertions.assertThat;
import static org.assertj.tests.guava.testkit.AssertionErrors.expectAssertionError;

import org.junit.jupiter.api.Test;

import com.google.common.base.Optional;

/**
 * @author Kornel
 * @author Joel Costigliola
 */
class OptionalAssert_isAbsent_Test {

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Optional<String> actual = null;
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).isAbsent());
    // THEN
    then(error).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_when_expected_present_optional_is_absent() {
    // GIVEN
    final Optional<String> actual = Optional.of("X");
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).isAbsent());
    // THEN
    then(error).hasMessage("Expecting Optional to contain nothing (absent Optional) but contained \"X\"");
  }

  @Test
  void should_pass_when_optional_is_absent() {
    // GIVEN
    final Optional<String> testedOptional = Optional.absent();
    // WHEN/THEN
    assertThat(testedOptional).isAbsent();
  }

}
