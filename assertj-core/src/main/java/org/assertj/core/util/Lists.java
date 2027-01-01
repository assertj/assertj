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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/// Utility methods related to [List]s.
///
/// @author Yvonne Wang
/// @author Alex Ruiz
/// @author Joel Costigliola
public final class Lists {

  @SafeVarargs
  public static <T> List<T> list(T... elements) {
    return newArrayList(elements);
  }

  /// Creates a _mutable_ [ArrayList] containing the given elements.
  ///
  /// @param <T> the generic type of the `ArrayList` to create.
  /// @param elements the elements to store in the `ArrayList`.
  /// @return the created `ArrayList`, of `null` if the given array of elements is `null`.
  @SafeVarargs
  public static <T> ArrayList<T> newArrayList(T... elements) {
    if (elements == null) {
      return null;
    }
    ArrayList<T> list = newArrayList();
    Collections.addAll(list, elements);
    return list;
  }

  /// Creates a _mutable_ [ArrayList] containing the given elements.
  ///
  /// @param <T> the generic type of the `ArrayList` to create.
  /// @param elements the elements to store in the `ArrayList`.
  /// @return the created `ArrayList`, or `null` if the given `Iterable` is `null`.
  public static <T> ArrayList<T> newArrayList(Iterable<? extends T> elements) {
    if (elements == null) {
      return null;
    }
    return Streams.stream(elements).collect(toCollection(ArrayList::new));
  }

  /// Creates a _mutable_ [ArrayList] containing the given elements.
  ///
  /// @param <T> the generic type of the `ArrayList` to create.
  /// @param elements the elements to store in the `ArrayList`.
  /// @return the created `ArrayList`, or `null` if the given `Iterator` is `null`.
  public static <T> ArrayList<T> newArrayList(Iterator<? extends T> elements) {
    if (elements == null) {
      return null;
    }
    return Streams.stream(elements).collect(toCollection(ArrayList::new));
  }

  /// Creates a _mutable_ [ArrayList].
  ///
  /// @param <T> the generic type of the `ArrayList` to create.
  /// @return the created `ArrayList`, of `null` if the given array of elements is `null`.
  public static <T> ArrayList<T> newArrayList() {
    return new ArrayList<>();
  }

  /// @param <T> the generic type of the `List`.
  /// @return an empty, _immutable_ `List`.
  /// @deprecated use [Collections#emptyList()] instead.
  @Deprecated
  public static <T> List<T> emptyList() {
    return Collections.emptyList();
  }

  private Lists() {}
}
