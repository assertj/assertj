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
package org.assertj.tests.core.api.map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.entry;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveSameSizeAs.shouldHaveSameSizeAs;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Map;

import org.junit.jupiter.api.Test;

/// @author Adam Ruka
class MapAssert_hasSameSizeAs_with_Map_Test {

  private static final Map<String, String> ACTUAL = mapOf(entry("name", "Yoda"), entry("job", "Yedi Master"));

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasSameSizeAs(mapOf(entry("name", "Solo"))));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_other_is_null() {
    // GIVEN
    Map<?, ?> other = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).hasSameSizeAs(other));
    // THEN
    then(exception).hasMessage("The Map to compare actual size with should not be null");
  }

  @Test
  void should_fail_if_size_of_actual_is_not_equal_to_size_of_other() {
    // GIVEN
    Map<String, String> other = mapOf(entry("name", "Solo"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasSameSizeAs(other));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameSizeAs(ACTUAL, other, ACTUAL.size(), other.size()).create());
  }

  @Test
  void should_pass_if_size_of_actual_is_equal_to_expected_size() {
    assertThat(ACTUAL).hasSameSizeAs(mapOf(entry("name", "Solo"), entry("job", "Smuggler")));
  }

}
