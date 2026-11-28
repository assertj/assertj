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

import static java.util.Collections.emptySet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.MapEntry.entry;
import static org.assertj.core.error.ShouldContainEntries.shouldContainEntries;
import static org.assertj.core.presentation.StandardRepresentation.STANDARD_REPRESENTATION;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Sets.set;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

/// @author William Delanoue
class MapAssert_containsEntry_Test {

  private static final Map<String, String> ACTUAL = mapOf(entry("name", "Yoda"), entry("color", "green"));

  @Test
  void should_pass_if_actual_contains_given_entry() {
    assertThat(ACTUAL).containsEntry("name", "Yoda");
  }

  @Test
  void should_honor_custom_value_equals_when_comparing_entry_values() {
    // GIVEN
    var map = Map.of("key", new AtomicInteger(1));
    // WHEN/THEN
    then(map).usingEqualsForValues((v1, v2) -> v1.get() == v2.get())
             .containsEntry("key", new AtomicInteger(1));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsEntry("name", "Yoda"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_entry_key() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsEntry("job", "Jedi"));
    // THEN
    then(assertionError).hasMessage(shouldContainEntries(ACTUAL, array(entry("job", "Jedi")), emptySet(),
                                                         set(entry("job", "Jedi")), STANDARD_REPRESENTATION).create());
  }

  @Test
  void should_fail_if_actual_contains_entry_key_with_different_value() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsEntry("color", "red"));
    // THEN
    then(assertionError).hasMessage(shouldContainEntries(ACTUAL, array(entry("color", "red")), set(entry("color", "red")),
                                                         emptySet(), STANDARD_REPRESENTATION).create());
  }

}
