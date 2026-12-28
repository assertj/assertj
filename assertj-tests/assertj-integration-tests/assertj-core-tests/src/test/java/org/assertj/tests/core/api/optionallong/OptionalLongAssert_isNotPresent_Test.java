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
package org.assertj.tests.core.api.optionallong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.OptionalShouldBeEmpty.shouldBeEmpty;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.OptionalLong;

import org.junit.jupiter.api.Test;

class OptionalLongAssert_isNotPresent_Test {

  @Test
  void should_pass_if_OptionalLong_is_empty() {
    assertThat(OptionalLong.empty()).isNotPresent();
  }

  @Test
  void should_fail_when_OptionalLong_is_null() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((OptionalLong) null).isNotPresent());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_OptionalLong_is_present() {
    // GIVEN
    OptionalLong actual = OptionalLong.of(10L);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotPresent());
    // THEN
    then(assertionError).hasMessage(shouldBeEmpty(actual).create());
  }
}
