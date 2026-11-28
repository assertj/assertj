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

import static java.util.Collections.emptyMap;
import static java.util.Collections.emptySet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.MapEntry.entry;
import static org.assertj.core.error.ShouldBeEmpty.shouldBeEmpty;
import static org.assertj.core.error.ShouldContainEntries.shouldContainEntries;
import static org.assertj.core.internal.ErrorMessages.entriesToLookForIsNull;
import static org.assertj.core.internal.ErrorMessages.entryToLookForIsNull;
import static org.assertj.core.presentation.StandardRepresentation.STANDARD_REPRESENTATION;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Sets.set;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Map;
import java.util.Map.Entry;

import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Nicolas François
class MapAssert_contains_Test {

  private static final Map<String, String> ACTUAL = mapOf(entry("name", "Yoda"), entry("color", "green"));

  @Test
  void should_pass_if_actual_contains_given_entries() {
    assertThat(ACTUAL).contains(entry("name", "Yoda"));
  }

  @Test
  void should_pass_if_actual_contains_given_entries_in_different_order() {
    assertThat(ACTUAL).contains(entry("color", "green"), entry("name", "Yoda"));
  }

  @Test
  void should_pass_if_actual_contains_all_given_entries() {
    assertThat(ACTUAL).contains(entry("name", "Yoda"), entry("color", "green"));
  }

  @Test
  void should_pass_if_actual_and_given_entries_are_empty() {
    assertThat(emptyMap()).contains();
  }

  @Test
  void should_honor_custom_value_equals_when_comparing_entry_values() {
    // GIVEN
    var map = Map.of("key", "VALUE");
    // WHEN/THEN
    then(map).usingEqualsForValues(String::equalsIgnoreCase)
             .contains(entry("key", "value"));
  }

  @Test
  void should_fail_if_array_of_entries_to_look_for_is_empty_and_the_map_under_test_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).contains());
    // THEN
    then(assertionError).hasMessage(shouldBeEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_array_of_entries_to_look_for_is_null() {
    // GIVEN
    Entry<String, String>[] entries = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).contains(entries));
    // THEN
    then(npe).hasMessage(entriesToLookForIsNull());
  }

  @Test
  void should_throw_error_if_entry_is_null() {
    // GIVEN
    Entry<String, String> nullEntry = null;
    Entry<String, String>[] entries = array(nullEntry);
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).contains(entries));
    // THEN
    then(npe).hasMessage(entryToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).contains(entry("name", "Yoda")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_empty_and_expected_entries_is_not() {
    // GIVEN
    Map<String, String> actual = emptyMap();
    Entry<String, String>[] expected = array(entry("a", "1"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).contains(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainEntries(actual, expected, emptySet(), set(entry("a", "1")),
                                                         STANDARD_REPRESENTATION).create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_entries() {
    // GIVEN
    Entry<String, String>[] expected = array(entry("name", "Yoda"), entry("job", "Jedi"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).contains(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainEntries(ACTUAL, expected, emptySet(), set(entry("job", "Jedi")),
                                                         STANDARD_REPRESENTATION).create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_entries_because_values_differ_for_the_same_key() {
    // GIVEN
    Entry<String, String>[] expected = array(entry("name", "Yoda"), entry("color", "red"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).contains(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainEntries(ACTUAL, expected, set(entry("color", "red")), emptySet(),
                                                         STANDARD_REPRESENTATION).create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_entries_because_of_some_missing_keys_and_some_values_difference() {
    // GIVEN
    Entry<String, String>[] expected = array(entry("name", "Yoda"), entry("color", "red"), entry("job", "Jedi"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).contains(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainEntries(ACTUAL, expected, set(entry("color", "red")),
                                                         set(entry("job", "Jedi")), STANDARD_REPRESENTATION).create());
  }

}
