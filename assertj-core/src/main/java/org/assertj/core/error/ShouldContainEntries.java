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
package org.assertj.core.error;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.data.MapEntry.entry;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.assertj.core.data.MapEntry;
import org.assertj.core.presentation.Representation;

/** Creates errors for maps missing expected entries. */
public class ShouldContainEntries extends BasicErrorMessageFactory {

  /**
   * Creates an error describing missing keys and wrong values.
   *
   * @param <K> the key type
   * @param <V> the value type
   * @param actual the actual map
   * @param expectedEntries the expected entries
   * @param entriesWithWrongValue entries with incorrect values
   * @param entriesWithKeyNotFound entries whose keys are missing
   * @param representation the value representation
   * @return the error message factory
   */
  public static <K, V> ErrorMessageFactory shouldContainEntries(Map<? extends K, ? extends V> actual,
                                                                Entry<? extends K, ? extends V>[] expectedEntries,
                                                                Set<Entry<? extends K, ? extends V>> entriesWithWrongValue,
                                                                Set<Entry<? extends K, ? extends V>> entriesWithKeyNotFound,
                                                                Representation representation) {
    if (entriesWithWrongValue.isEmpty())
      return new ShouldContainEntries(actual, expectedEntries, getKeys(entriesWithKeyNotFound));
    if (entriesWithKeyNotFound.isEmpty())
      return new ShouldContainEntries(actual, expectedEntries,
                                      buildValueDifferences(actual, entriesWithWrongValue, representation));
    // mix of missing keys and keys with different values
    return new ShouldContainEntries(actual, expectedEntries, getKeys(entriesWithKeyNotFound),
                                    buildValueDifferences(actual, entriesWithWrongValue, representation));
  }

  private static <K, V> CharSequence buildValueDifferences(Map<? extends K, ? extends V> actual,
                                                           Set<Entry<? extends K, ? extends V>> entriesWithWrongValues,
                                                           Representation representation) {
    return unquotedString(entriesWithWrongValues.stream()
                                                .map(entryWithWrongValue -> valueDifference(actual, entryWithWrongValue,
                                                                                            representation))
                                                .toList()
                                                .toString());
  }

  private static <K, V> List<K> getKeys(Set<Entry<? extends K, ? extends V>> entries) {
    return entries.stream()
                  .map(Entry::getKey)
                  .collect(toList());
  }

  private static <K, V> String valueDifference(Map<? extends K, ? extends V> actual,
                                               Entry<? extends K, ? extends V> entryWithWrongValue,
                                               Representation representation) {
    K key = entryWithWrongValue.getKey();
    MapEntry<K, ? extends V> actualEntry = entry(key, actual.get(key));
    V expectedValue = entryWithWrongValue.getValue();
    return "%s (expected: %s)".formatted(representation.toStringOf(actualEntry), representation.toStringOf(expectedValue));
  }

  private <K, V> ShouldContainEntries(Map<? extends K, ? extends V> actual,
                                      Entry<? extends K, ? extends V>[] expectedEntries,
                                      Iterable<? extends K> keysNotFound) {
    super("%nExpecting map:%n" +
          "  %s%n" +
          "to contain entries:%n" +
          "  %s%n" +
          "but could not find the following map keys:%n" +
          "  %s",
          actual, expectedEntries, keysNotFound);
  }

  private <K, V> ShouldContainEntries(Map<? extends K, ? extends V> actual,
                                      Entry<? extends K, ? extends V>[] expectedEntries,
                                      CharSequence valueDifferences) {
    super("%nExpecting map:%n" +
          "  %s%n" +
          "to contain entries:%n" +
          "  %s%n" +
          "but the following map entries had different values:%n" +
          "  %s",
          actual, expectedEntries, valueDifferences);
  }

  private <K, V> ShouldContainEntries(Map<? extends K, ? extends V> actual,
                                      Entry<? extends K, ? extends V>[] expectedEntries,
                                      Iterable<? extends K> keysNotFound,
                                      CharSequence valueDifferences) {
    super("%nExpecting map:%n" +
          "  %s%n" +
          "to contain entries:%n" +
          "  %s%n" +
          "but could not find the following map keys:%n" +
          "  %s%n" +
          "and the following map entries had different values:%n" +
          "  %s",
          actual, expectedEntries, keysNotFound, valueDifferences);
  }

}
