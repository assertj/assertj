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
class OptionalAssert_isPresent_Test {

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Optional<String> actual = null;
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).isPresent());
    // THEN
    then(error).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_when_expecting_absent_optional_to_be_present() {
    // GIVEN
    final Optional<Object> actual = Optional.absent();
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).isPresent());
    // THEN
    then(error).hasMessage("Expecting Optional to contain a non-null instance but contained nothing (absent Optional)");
  }

  @Test
  void should_pass_when_optional_is_present() {
    // GIVEN
    final Optional<Object> testedOptional = Optional.of(new Object());
    // WHEN/THEN
    assertThat(testedOptional).isPresent();
  }

}
