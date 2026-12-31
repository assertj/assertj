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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.MapEntry.entry;
import static org.assertj.core.error.ShouldContainExactly.elementsDifferAtIndex;
import static org.assertj.core.error.ShouldContainExactly.shouldContainExactly;
import static org.assertj.core.error.ShouldHaveSameSizeAs.shouldHaveSameSizeAs;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Sets.set;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Map;

import org.junit.jupiter.api.Test;

/// @author Filip Hrisafov
class MapAssert_containsExactlyEntriesOf_Test {

  private static final Map<String, String> ACTUAL = mapOf(entry("key1", "value1"), entry("key2", "value2"));

  @Test
  void should_pass_if_actual_contains_given_map_entries_in_order() {
    assertThat(ACTUAL).containsExactlyEntriesOf(mapOf(entry("key1", "value1"), entry("key2", "value2")));
  }

  @Test
  void should_honor_custom_value_equals_when_comparing_entry_values() {
    then(ACTUAL).usingEqualsForValues(String::equalsIgnoreCase)
                .containsExactlyEntriesOf(mapOf(entry("key1", "VALUE1"), entry("key2", "VALUE2")));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactlyEntriesOf(ACTUAL));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_contains_given_map_entries_in_disorder() {
    // GIVEN
    Map<String, String> expected = mapOf(entry("key2", "value2"), entry("key1", "value1"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyEntriesOf(expected));
    // THEN
    then(assertionError).hasMessage(elementsDifferAtIndex(entry("key1", "value1"), entry("key2", "value2"), 0).create());
  }

  @Test
  void should_fail_if_actual_and_given_map_have_different_size() {
    // GIVEN
    Map<String, String> expected = mapOf(entry("key1", "value1"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyEntriesOf(expected));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameSizeAs(ACTUAL, expected.entrySet().toArray(), ACTUAL.size(),
                                                         expected.size()).create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_map_entries() {
    // GIVEN
    Map<String, String> expected = mapOf(entry("key1", "value1"), entry("key3", "value3"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactlyEntriesOf(expected));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL, list(expected.entrySet().toArray()),
                                                         set(entry("key3", "value3")),
                                                         set(entry("key2", "value2"))).create());
  }

}
