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
package org.assertj.tests.core.api.atomic.reference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveValue.shouldHaveValue;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

class AtomicReferenceAssert_hasValue_Test {

  @Test
  void should_pass_when_actual_has_the_expected_value() {
    String initialValue = "foo";
    AtomicReference<String> actual = new AtomicReference<>(initialValue);
    assertThat(actual).hasValue(initialValue);
  }

  @Test
  void should_fail_when_actual_does_not_have_the_expected_value() {
    // GIVEN
    AtomicReference<String> actual = new AtomicReference<>("foo");
    String expectedValue = "bar";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasValue(expectedValue));
    // THEN
    then(assertionError).hasMessage(shouldHaveValue(actual, expectedValue).create());
  }

  @Test
  void should_fail_when_actual_is_null() {
    // GIVEN
    AtomicReference<String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasValue("foo"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

}
