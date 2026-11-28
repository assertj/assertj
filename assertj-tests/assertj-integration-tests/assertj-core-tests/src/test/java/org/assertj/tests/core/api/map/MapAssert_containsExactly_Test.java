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
import static java.util.Collections.singletonMap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.MapEntry.entry;
import static org.assertj.core.error.ShouldBeEmpty.shouldBeEmpty;
import static org.assertj.core.error.ShouldContainExactly.elementsDifferAtIndex;
import static org.assertj.core.error.ShouldContainExactly.shouldContainExactly;
import static org.assertj.core.error.ShouldHaveSameSizeAs.shouldHaveSameSizeAs;
import static org.assertj.core.internal.ErrorMessages.entriesToLookForIsNull;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.Arrays.asList;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Sets.set;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;

import org.junit.jupiter.api.Test;

/// @author Jean-Christophe Gay
class MapAssert_containsExactly_Test {

  private static final Map<String, String> ACTUAL = mapOf(entry("name", "Yoda"), entry("color", "green"));

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactly(entry("name", "Yoda")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_given_entries_array_is_null() {
    // GIVEN
    Entry<String, String>[] entries = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).containsExactly(entries));
    // THEN
    then(npe).hasMessage(entriesToLookForIsNull());
  }

  @Test
  void should_fail_if_given_entries_array_is_empty() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly());
    // THEN
    then(assertionError).hasMessage(shouldBeEmpty(ACTUAL).create());
  }

  @Test
  void should_pass_if_actual_and_entries_are_empty() {
    assertThat(emptyMap()).containsExactly();
  }

  @Test
  void should_pass_if_actual_contains_given_entries_in_order() {
    assertThat(ACTUAL).containsExactly(entry("name", "Yoda"), entry("color", "green"));
  }

  @Test
  void should_honor_custom_value_equals_when_comparing_entry_values() {
    // GIVEN
    var map = mapOf(entry("key1", "value1"), entry("key2", "value2"));
    // WHEN/THEN
    then(map).usingEqualsForValues(String::equalsIgnoreCase)
             .containsExactly(entry("key1", "VALUE1"), entry("key2", "VALUE2"));
  }

  @Test
  void should_fail_if_actual_contains_given_entries_in_disorder() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(entry("color", "green"),
                                                                                       entry("name", "Yoda")));
    // THEN
    then(assertionError).hasMessage(elementsDifferAtIndex(entry("name", "Yoda"), entry("color", "green"), 0).create());
  }

  @Test
  void should_fail_if_actual_and_expected_entries_have_different_size() {
    // GIVEN
    Entry<String, String>[] expected = array(entry("name", "Yoda"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(expected));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameSizeAs(ACTUAL, expected, ACTUAL.size(), expected.length).create());
  }

  @Test
  void should_fail_if_actual_does_not_contains_every_expected_entries_and_contains_unexpected_one() {
    // GIVEN
    Entry<String, String>[] expected = array(entry("name", "Yoda"), entry("color", "green"));
    Map<String, String> actual = mapOf(entry("name", "Yoda"), entry("job", "Jedi"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactly(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(actual, list(expected),
                                                         set(entry("color", "green")),
                                                         set(entry("job", "Jedi"))).create());
  }

  @Test
  void should_fail_if_actual_contains_entry_key_with_different_value() {
    // GIVEN
    Entry<String, String>[] expected = array(entry("name", "Yoda"), entry("color", "yellow"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL, asList(expected),
                                                         set(entry("color", "yellow")),
                                                         set(entry("color", "green"))).create());
  }

  @Test
  void should_pass_with_singleton_map_having_array_value() {
    // GIVEN
    Map<String, String[]> actual = singletonMap("color", array("yellow"));
    Entry<String, String[]>[] expected = array(entry("color", array("yellow")));
    // WHEN/THEN
    then(actual).containsExactly(expected);
  }

  @Test
  void should_fail_with_singleton_map_having_array_value() {
    // GIVEN
    Map<String, String[]> actual = singletonMap("color", array("yellow"));
    Entry<String, String[]>[] expected = array(entry("color", array("green")));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactly(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(actual, asList(expected),
                                                         set(entry("color", array("green"))),
                                                         set(entry("color", array("yellow")))).create());
  }

  @Test
  void should_pass_with_Properties() {
    // GIVEN
    Properties actual = mapOf(Properties::new, entry("name", "Yoda"), entry("job", "Jedi"));
    Entry<Object, Object>[] expected = array(entry("name", "Yoda"), entry("job", "Jedi"));
    // WHEN/THEN
    then(actual).containsExactly(expected);
  }

  @Test
  void should_fail_with_Properties() {
    // GIVEN
    Properties actual = mapOf(Properties::new, entry("name", "Yoda"), entry("job", "Jedi"));
    Entry<Object, Object>[] expected = array(entry("name", "Yoda"), entry("color", "green"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactly(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(actual, asList(expected),
                                                         set(entry("color", "green")),
                                                         set(entry("job", "Jedi"))).create());
  }

}
