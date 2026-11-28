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
package org.assertj.tests.core.api.atomic.longarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveSameSizeAs.shouldHaveSameSizeAs;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;
import java.util.concurrent.atomic.AtomicLongArray;

import org.junit.jupiter.api.Test;

class AtomicLongArrayAssert_hasSameSizeAs_with_Iterable_Test {

  private static final long[] ACTUAL_VALUES = { 6L, 8L };
  private static final AtomicLongArray ACTUAL = new AtomicLongArray(ACTUAL_VALUES);

  @Test
  void should_pass_if_size_of_actual_is_equal_to_expected_size() {
    assertThat(ACTUAL).hasSameSizeAs(List.of("Yoda", "Luke"));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicLongArray actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasSameSizeAs(List.of("Yoda", "Luke")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_throw_error_if_other_is_null() {
    // GIVEN
    List<String> other = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).hasSameSizeAs(other));
    // THEN
    then(exception).hasMessage("The Iterable to compare actual size with should not be null");
  }

  @Test
  void should_fail_if_size_of_actual_is_not_equal_to_expected_size() {
    // GIVEN
    List<String> other = List.of("Solo", "Leia", "Luke");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasSameSizeAs(other));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameSizeAs(ACTUAL_VALUES, other, ACTUAL_VALUES.length, other.size()).create());
  }

}
