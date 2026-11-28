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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.MapEntry.entry;
import static org.assertj.core.error.ShouldBeEmpty.shouldBeEmpty;
import static org.assertj.core.error.ShouldContainAnyOf.shouldContainAnyOf;
import static org.assertj.core.internal.ErrorMessages.entriesToLookForIsNull;
import static org.assertj.core.internal.ErrorMessages.entryToLookForIsNull;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.HashMap;
import java.util.Map;

import org.assertj.core.data.MapEntry;
import org.junit.jupiter.api.Test;

class MapAssert_containsAnyOf_Test {

  private static final Map<String, String> ACTUAL = mapOf(entry("name", "Yoda"), entry("color", "green"));

  @Test
  void should_pass_if_actual_contains_one_of_the_given_entries_but_not_the_others() {
    assertThat(ACTUAL).containsAnyOf(entry("name", "Yoda"), entry("name", "Vador"));
  }

  @Test
  void should_pass_if_actual_contains_one_of_the_given_entries() {
    assertThat(ACTUAL).containsAnyOf(entry("name", "Yoda"));
  }

  @Test
  void should_pass_if_actual_contains_all_given_entries() {
    assertThat(ACTUAL).containsAnyOf(entry("name", "Yoda"), entry("color", "green"));
  }

  @Test
  void should_pass_if_actual_and_given_entries_are_empty() {
    assertThat(new HashMap<String, String>()).containsAnyOf();
  }

  @Test
  void should_honor_custom_value_equals_when_comparing_entry_values() {
    // GIVEN
    var map = Map.of("key1", "value1", "key2", "value2");
    // WHEN/THEN
    then(map).usingEqualsForValues(String::equalsIgnoreCase)
             .containsAnyOf(entry("key2", "VALUE2"));
  }

  @Test
  void should_fail_if_array_of_entries_to_look_for_is_empty_and_the_map_under_test_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsAnyOf());
    // THEN
    then(assertionError).hasMessage(shouldBeEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_array_of_entries_to_look_for_is_null() {
    // GIVEN
    MapEntry<String, String>[] entries = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).containsAnyOf(entries));
    // THEN
    then(npe).hasMessage(entriesToLookForIsNull());
  }

  @Test
  void should_throw_error_if_entry_is_null() {
    // GIVEN
    MapEntry<String, String> nullEntry = null;
    MapEntry<String, String>[] entries = array(nullEntry);
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).containsAnyOf(entries));
    // THEN
    then(npe).hasMessage(entryToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsAnyOf(entry("name", "Yoda")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_any_of_the_given_entries() {
    // GIVEN
    MapEntry<String, String>[] expected = array(entry("name", "Vador"), entry("job", "Jedi"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsAnyOf(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainAnyOf(ACTUAL, expected).create());
  }

}
