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
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.MapEntry.entry;
import static org.assertj.core.error.ShouldNotContain.shouldNotContain;
import static org.assertj.core.internal.ErrorMessages.entriesToLookForIsEmpty;
import static org.assertj.core.internal.ErrorMessages.entriesToLookForIsNull;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Map;

import org.assertj.core.data.MapEntry;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Nicolas François
class MapAssert_doesNotContain_Test {

  private static final Map<String, String> ACTUAL = mapOf(entry("name", "Yoda"), entry("color", "green"));

  @Test
  void should_pass_if_actual_does_not_contain_given_entries() {
    assertThat(ACTUAL).doesNotContain(entry("job", "Jedi"), entry("name", "Luke"));
  }

  @Test
  void should_honor_custom_value_equals_when_comparing_entry_values() {
    // GIVEN
    var map = Map.of("key", "value");
    // WHEN/THEN
    then(map).usingEqualsForValues(String::equalsIgnoreCase)
             .doesNotContain(entry("otherKey", "value"), entry("key", "otherValue"));
  }

  @Test
  void should_fail_according_to_custom_value_equals() {
    // GIVEN
    var map = Map.of("key", "value");
    MapEntry<String, String>[] entries = array(entry("key", "Value"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(map).usingEqualsForValues(String::equalsIgnoreCase)
                                                                   .doesNotContain(entries));
    // THEN
    then(assertionError).hasMessage(shouldNotContain(map, entries, newLinkedHashSet(entry("key", "Value"))).create());
  }

  @Test
  void should_throw_error_if_array_of_entries_to_look_for_is_empty() {
    // WHEN
    var iae = catchIllegalArgumentException(() -> assertThat(ACTUAL).doesNotContain());
    // THEN
    then(iae).hasMessage(entriesToLookForIsEmpty());
  }

  @Test
  void should_throw_error_if_array_of_entries_to_look_for_is_null() {
    // GIVEN
    MapEntry<String, String>[] entries = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).doesNotContain(entries));
    // THEN
    then(npe).hasMessage(entriesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotContain(entry("job", "Jedi")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_contains_given_entries() {
    // GIVEN
    MapEntry<String, String>[] expected = array(entry("name", "Yoda"), entry("job", "Jedi"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).doesNotContain(expected));
    // THEN
    then(assertionError).hasMessage(shouldNotContain(ACTUAL, expected, newLinkedHashSet(entry("name", "Yoda"))).create());
  }

}
