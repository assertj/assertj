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
package org.assertj.tests.core.api.objectarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeAnArray.shouldBeAnArray;
import static org.assertj.core.error.ShouldHaveSameSizeAs.shouldHaveSameSizeAs;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author Nicolas François
/// @author Joel Costigliola
class ObjectArrayAssert_hasSameSizeAs_with_Array_Test {

  private static final String[] ACTUAL = { "Luke", "Yoda", "Leia" };

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasSameSizeAs(new String[] { "Leia", "Luke" }));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_other_is_null() {
    // GIVEN
    String[] other = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasSameSizeAs(other));
    // THEN
    then(assertionError).hasMessage(shouldBeAnArray(other).create());
  }

  @Test
  void should_fail_if_actual_size_is_not_equal_to_other_size() {
    // GIVEN
    String[] other = { "Solo", "Leia" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasSameSizeAs(other));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameSizeAs(ACTUAL, other, ACTUAL.length, other.length).create());
  }

  @Test
  void should_pass_if_actual_has_same_size_as_other() {
    assertThat(new String[] { "Solo", "Leia" }).hasSameSizeAs(new String[] { "Solo", "Leia" });
  }

}
