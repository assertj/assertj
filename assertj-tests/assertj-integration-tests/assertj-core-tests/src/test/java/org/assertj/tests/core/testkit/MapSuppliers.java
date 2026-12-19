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
package org.assertj.tests.core.testkit;

import static java.lang.String.CASE_INSENSITIVE_ORDER;
import static java.util.Comparator.naturalOrder;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;

import org.apache.commons.collections4.map.CaseInsensitiveMap;
import org.apache.commons.lang3.ArrayUtils;
import org.hibernate.collection.internal.StandardMapSemantics;
import org.hibernate.collection.internal.StandardSortedMapSemantics;
import org.hibernate.collection.spi.CollectionSemantics;
import org.hibernate.collection.spi.PersistentMap;
import org.hibernate.collection.spi.PersistentSortedMap;
import org.hibernate.persister.collection.CollectionPersister;
import org.springframework.util.LinkedCaseInsensitiveMap;

/// Suppliers of [Map] implementations with specific behaviors, used to verify that map assertions work with them.
public final class MapSuppliers {

  private static final Supplier<Map<String, String>> CASE_INSENSITIVE_TREE_MAP = () -> new TreeMap<>(CASE_INSENSITIVE_ORDER);

  /// Case-insensitive map implementations.
  ///
  /// [CaseInsensitiveMap] is not included due to slightly different behavior.
  @SuppressWarnings("unchecked")
  public static final Supplier<Map<String, String>>[] CASE_INSENSITIVE_MAPS = new Supplier[] {
      LinkedCaseInsensitiveMap::new,
      CASE_INSENSITIVE_TREE_MAP
  };

  /// Modifiable map implementations, including the case-insensitive ones.
  @SuppressWarnings("unchecked")
  public static final Supplier<Map<String, String>>[] MODIFIABLE_MAPS = ArrayUtils.addAll(CASE_INSENSITIVE_MAPS,
                                                                                          CaseInsensitiveMap::new,
                                                                                          HashMap::new,
                                                                                          IdentityHashMap::new,
                                                                                          LinkedHashMap::new,
                                                                                          MapSuppliers::persistentMap,
                                                                                          MapSuppliers::persistentSortedMap);

  private MapSuppliers() {}

  private static <K, V> PersistentMap<K, V> persistentMap() {
    return initialize(new PersistentMap<>(), StandardMapSemantics.INSTANCE);
  }

  private static <K, V> PersistentSortedMap<K, V> persistentSortedMap() {
    return initialize(new PersistentSortedMap<>(), StandardSortedMapSemantics.INSTANCE);
  }

  /// Initializes the given Hibernate map as an empty collection, without a Hibernate session.
  ///
  /// Hibernate maps are included because they cannot be cloned by map assertions: cloning calls their public no-argument
  /// constructor, which creates an uninitialized map that throws a `LazyInitializationException` when entries are added.
  /// Assertions must then fall back to copying the entries, see <https://github.com/assertj/assertj/issues/2448>.
  ///
  /// The map must be an instance of the Hibernate class itself and not of a subclass: a subclass initialized by its own
  /// constructor could be cloned successfully, and the fallback would no longer be tested.
  private static <T extends PersistentMap<?, ?>> T initialize(T persistentMap, CollectionSemantics<?, ?> collectionSemantics) {
    persistentMap.initializeEmptyCollection(collectionPersister(collectionSemantics));
    return persistentMap;
  }

  /// Creates the minimal [CollectionPersister] required by [PersistentMap#initializeEmptyCollection(CollectionPersister)].
  ///
  /// A real persister requires a session factory and a mapped entity, but initializing an empty map only needs:
  /// - the collection semantics, which create the underlying map
  /// - the sorting comparator, only requested for sorted maps
  ///
  /// A proxy avoids implementing the many other methods of the interface. They are unsupported, so that a Hibernate upgrade
  /// requiring any of them fails with the name of the missing method.
  private static CollectionPersister collectionPersister(CollectionSemantics<?, ?> collectionSemantics) {
    return (CollectionPersister) Proxy.newProxyInstance(CollectionPersister.class.getClassLoader(),
                                                        new Class<?>[] { CollectionPersister.class },
                                                        (proxy, method, args) -> switch (method.getName()) {
                                                        case "getCollectionSemantics" -> collectionSemantics;
                                                        case "getSortingComparator" -> naturalOrder();
                                                        default -> throw new UnsupportedOperationException(method.toString());
                                                        });
  }

}
