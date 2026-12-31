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
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.Map;
import java.util.Map.Entry;

import org.junit.jupiter.api.Test;

class MapAssert_containsExactly_with_Java_Util_MapEntry_Test {

  private static final Map<String, String> ACTUAL = mapOf(entry("key1", "value1"), entry("key2", "value2"));

  @Test
  void should_pass_if_actual_contains_given_entries_in_order() {
    assertThat(ACTUAL).containsExactly(javaMapEntry("key1", "value1"), javaMapEntry("key2", "value2"));
  }

  @Test
  void should_honor_custom_value_equals_when_comparing_entry_values() {
    then(ACTUAL).usingEqualsForValues(String::equalsIgnoreCase)
                .containsExactly(javaMapEntry("key1", "VALUE1"), javaMapEntry("key2", "VALUE2"));
  }

  @Test
  void should_fail_if_actual_contains_given_entries_in_disorder() {
    // GIVEN
    Entry<String, String> expectedFirstEntry = javaMapEntry("key2", "value2");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(expectedFirstEntry,
                                                                                       javaMapEntry("key1", "value1")));
    // THEN
    then(assertionError).hasMessage(elementsDifferAtIndex(entry("key1", "value1"), expectedFirstEntry, 0).create());
  }

  private static <K, V> Entry<K, V> javaMapEntry(K key, V value) {
    return new SimpleImmutableEntry<>(key, value);
  }

}
