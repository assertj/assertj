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

import static java.util.stream.Collectors.toCollection;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.TreeSet;

/// Utility methods related to [Set]s.
///
/// @author Alex Ruiz
public final class Sets {

  /// Creates a _mutable_ [LinkedHashSet] containing the given elements.
  ///
  /// @param <T> the generic type of the `HashSet` to create.
  /// @param elements the elements to store in the `HashSet`.
  /// @return the created `HashSet`, or `null` if the given array of elements is `null`.
  @SafeVarargs
  public static <T> Set<T> set(T... elements) {
    return newLinkedHashSet(elements);
  }

  /// Creates a _mutable_ `HashSet`.
  ///
  /// @param <T> the generic type of the `HashSet` to create.
  /// @return the created `HashSet`.
  public static <T> HashSet<T> newHashSet() {
    return new HashSet<>();
  }

  /// Creates a _mutable_ `HashSet` containing the given elements.
  ///
  /// @param <T> the generic type of the `HashSet` to create.
  /// @param elements the elements to store in the `HashSet`.
  /// @return the created `HashSet`, or `null` if the given array of elements is `null`.
  public static <T> HashSet<T> newHashSet(Iterable<? extends T> elements) {
    if (elements == null) {
      return null;
    }
    return Streams.stream(elements).collect(toCollection(HashSet::new));
  }

  /**
   * Creates a <em>mutable</em> {@code LinkedHashSet} containing the given elements.
   *
   * @param <T> the generic type of the {@code LinkedHashSet} to create.
   * @param elements the elements to store in the {@code LinkedHashSet}.
   * @return the created {@code LinkedHashSet}, or {@code null} if the given array of elements is {@code null}.
   */
  public static <T> LinkedHashSet<T> newLinkedHashSet(Iterable<? extends T> elements) {
    if (elements == null) {
      return null;
    }
    return Streams.stream(elements).collect(toCollection(LinkedHashSet::new));
  }

  /**
   * Creates a <em>mutable</em> {@code LinkedHashSet}.
   *
   * @param <T> the generic type of the {@code LinkedHashSet} to create.
   * @return the created {@code LinkedHashSet}.
   */
  public static <T> LinkedHashSet<T> newLinkedHashSet() {
    return new LinkedHashSet<>();
  }

  /// Creates a _mutable_ [LinkedHashSet] containing the given elements.
  ///
  /// @param <T> the generic type of the `LinkedHashSet` to create.
  /// @param elements the elements to store in the `LinkedHashSet`.
  /// @return the created `LinkedHashSet`, or `null` if the given array of elements is `null`.
  @SafeVarargs
  public static <T> LinkedHashSet<T> newLinkedHashSet(T... elements) {
    if (elements == null) {
      return null;
    }
    LinkedHashSet<T> set = newLinkedHashSet();
    java.util.Collections.addAll(set, elements);
    return set;
  }

  /// Creates a _mutable_ [TreeSet].
  ///
  /// @param <T> the generic type of the [TreeSet] to create.
  /// @return the created [TreeSet].
  public static <T> TreeSet<T> newTreeSet() {
    return new TreeSet<>();
  }

  /// Creates a _mutable_ [TreeSet] containing the given elements.
  ///
  /// @param <T> the generic type of the [TreeSet] to create.
  /// @param elements the elements to store in the [TreeSet].
  /// @return the created [TreeSet], or `null` if the given array of elements is `null`.
  @SafeVarargs
  public static <T> TreeSet<T> newTreeSet(T... elements) {
    if (elements == null) {
      return null;
    }
    TreeSet<T> set = newTreeSet();
    java.util.Collections.addAll(set, elements);
    return set;
  }

  /**
   * Creates a <em>mutable</em> {@code HashSet} containing the reference elements not in the toRemove set.
   *
   * @param <T> the generic type of the {@code HashSet} to create.
   * @param reference the reference elements
   * @param toRemove the elements to remove from the reference sets
   * @return the created {@code HashSet} containing the reference elements not in the toRemove set.
   */
  public static <T> Set<T> removeAll(Set<T> reference, Set<T> toRemove) {
    Set<T> result = newLinkedHashSet(reference);
    result.removeAll(toRemove);
    return result;
  }

  private Sets() {}
}
