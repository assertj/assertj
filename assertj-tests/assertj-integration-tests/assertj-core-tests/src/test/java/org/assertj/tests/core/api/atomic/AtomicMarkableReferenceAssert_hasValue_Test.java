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
package org.assertj.tests.core.api.atomic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeMarked.shouldBeMarked;
import static org.assertj.core.error.ShouldBeMarked.shouldNotBeMarked;
import static org.assertj.core.error.ShouldHaveReference.shouldHaveReference;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.AtomicMarkableReference;

import org.junit.jupiter.api.Test;

class AtomicMarkableReferenceAssert_hasValue_Test {

  private String expectedValue = "expectedValue";

  @Test
  void should_fail_when_AtomicMarkableReference_is_null() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((AtomicMarkableReference<String>) null).hasReference(expectedValue));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_expected_value_is_null_and_does_not_contain_expected_value() {
    // GIVEN
    AtomicMarkableReference<String> actual = new AtomicMarkableReference<>("actual", true);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasReference(null));
    // THEN
    then(assertionError).hasMessage(shouldHaveReference(actual, actual.getReference(),
                                                        null).create());
  }

  @Test
  void should_fail_if_atomicMarkableReference_does_not_contain_expected_value() {
    // GIVEN
    AtomicMarkableReference<String> actual = new AtomicMarkableReference<>("actual", true);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasReference(expectedValue));
    // THEN
    then(assertionError).hasMessage(shouldHaveReference(actual, actual.getReference(),
                                                        expectedValue).create());
  }

  @Test
  void should_pass_if_AtomicMarkableReference_contains_expected_value() {
    assertThat(new AtomicMarkableReference<>(expectedValue, true)).hasReference(expectedValue);
    assertThat(new AtomicMarkableReference<>(expectedValue, true)).hasReference(expectedValue);
  }

  @Test
  void should_pass_if_atomicMarkableReference_contains_expected_value_and_is_marked() {
    assertThat(new AtomicMarkableReference<>(expectedValue, true)).hasReference(expectedValue).isMarked();
  }

  @Test
  void should_pass_if_atomicMarkableReference_contains_expected_value_and_is_not_marked() {
    assertThat(new AtomicMarkableReference<>(expectedValue, false)).hasReference(expectedValue).isNotMarked();
  }

  @Test
  void should_fail_if_atomicMarkableReference_contains_expected_value_and_is_not_marked() {
    // GIVEN
    AtomicMarkableReference<String> actual = new AtomicMarkableReference<>(expectedValue, false);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasReference(expectedValue).isMarked());
    // THEN
    then(assertionError).hasMessage(shouldBeMarked(actual).create());
  }

  @Test
  void should_fail_if_atomicMarkableReference_contains_expected_value_and_is_marked() {
    // GIVEN
    AtomicMarkableReference<String> actual = new AtomicMarkableReference<>(expectedValue, true);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasReference(expectedValue).isNotMarked()
                                                                      .isMarked());
    // THEN
    then(assertionError).hasMessage(shouldNotBeMarked(actual).create());
  }
}
