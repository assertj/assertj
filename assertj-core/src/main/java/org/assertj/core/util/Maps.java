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
package org.assertj.core.util;

import static org.assertj.core.configuration.ConfigurationProvider.CONFIGURATION_PROVIDER;

import java.util.HashMap;
import java.util.Map;

import org.assertj.core.presentation.Representation;

/// Utility methods related to maps.
///
/// @author Yvonne Wang
/// @author Alex Ruiz
/// @author gabga
public class Maps {

  /// Returns the `String` [standard representation][org.assertj.core.presentation.StandardRepresentation] of
  /// the given map, or `null` if the given map is `null`.
  ///
  /// @param map the map to format.
  /// @return the `String` representation of the given map.
  /// @deprecated use [org.assertj.core.presentation.StandardRepresentation#toStringOf(Map)] instead.
  @Deprecated
  public static String format(Map<?, ?> map) {
    return CONFIGURATION_PROVIDER.representation().toStringOf(map);
  }

  /// Returns the `String` representation of the given map, or `null` if the given map is `null`.
  ///
  /// @param p the [Representation] to use.
  /// @param map the map to format.
  /// @return the `String` representation of the given map.
  /// @deprecated use [org.assertj.core.presentation.StandardRepresentation#toStringOf(Map)] instead.
  @Deprecated
  public static String format(Representation p, Map<?, ?> map) {
    return CONFIGURATION_PROVIDER.representation().toStringOf(map);
  }

  public static <K, V> Map<K, V> newHashMap(K key, V value) {
    Map<K, V> map = new HashMap<>();
    map.put(key, value);
    return map;
  }

  private Maps() {}
}
