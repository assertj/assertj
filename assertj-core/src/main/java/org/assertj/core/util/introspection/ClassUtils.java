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
package org.assertj.core.util.introspection;

import static org.assertj.core.util.Lists.list;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;

public class ClassUtils {

  /// Lists primitive wrapper [Class]es.
  private static final List<Class<?>> PRIMITIVE_WRAPPER_TYPES = list(Boolean.class, Byte.class, Character.class, Short.class,
                                                                     Integer.class, Long.class, Double.class, Float.class,
                                                                     Void.class);
  private static final List<Class<?>> OPTIONAL_TYPES = list(Optional.class, OptionalLong.class, OptionalDouble.class,
                                                            OptionalInt.class);

  /// Gets a `List` of superclasses for the given class.
  ///
  /// @param cls the class to look up, may be `null`
  /// @return the `List` of superclasses in order going up from this one
  ///         `null` if null input
  public static List<Class<?>> getAllSuperclasses(final Class<?> cls) {
    if (cls == null) {
      return null;
    }
    final List<Class<?>> classes = new ArrayList<>();
    Class<?> superclass = cls.getSuperclass();
    while (superclass != null) {
      classes.add(superclass);
      superclass = superclass.getSuperclass();
    }
    return classes;
  }

  /// Gets a `List` of all interfaces implemented by the given class and its superclasses.
  ///
  /// The order is determined by looking through each interface in turn as declared in the source file and following its
  /// hierarchy up. Then each superclass is considered in the same way. Later duplicates are ignored, so the order is
  /// maintained.
  ///
  /// @param cls the class to look up, may be `null`
  /// @return the `List` of interfaces in order, `null` if null input
  public static List<Class<?>> getAllInterfaces(Class<?> cls) {
    if (cls == null) return null;

    LinkedHashSet<Class<?>> interfacesFound = new LinkedHashSet<>();
    getAllInterfaces(cls, interfacesFound);

    return new ArrayList<>(interfacesFound);
  }

  /// Get the interfaces for the specified class.
  ///
  /// @param cls the class to look up, may be `null`
  /// @param interfacesFound the `Set` of interfaces for the class
  static void getAllInterfaces(Class<?> cls, HashSet<Class<?>> interfacesFound) {
    while (cls != null) {
      Class<?>[] interfaces = cls.getInterfaces();

      for (Class<?> i : interfaces) {
        if (interfacesFound.add(i)) {
          getAllInterfaces(i, interfacesFound);
        }
      }

      cls = cls.getSuperclass();
    }
  }

  /// Returns whether the given `type` is a primitive or primitive wrapper ([Boolean], [Byte],
  /// [Character], [Short], [Integer], [Long], [Double], [Float], [Void]).
  ///
  /// Returns false if passed null since the method can't evaluate the class.
  ///
  /// Inspired from apache commons-lang ClassUtils
  ///
  /// @param type The class to query or null.
  /// @return true if the given `type` is a primitive or primitive wrapper ([Boolean], [Byte],
  ///         [Character], [Short], [Integer], [Long], [Double], [Float], [Void]).
  /// @since 3.24.0
  public static boolean isPrimitiveOrWrapper(final Class<?> type) {
    if (type == null) {
      return false;
    }
    return type.isPrimitive() || PRIMITIVE_WRAPPER_TYPES.contains(type);
  }

  /// Returns whether the given `type` is a primitive or primitive wrapper ([Optional], [OptionalInt],
  /// [OptionalLong], [OptionalDouble]).
  ///
  /// Returns false if passed null since the method can't evaluate the class.
  ///
  /// @param type The class to query or null.
  /// @return true if the given `type` is a primitive or primitive wrapper ([Optional], [OptionalInt],
  ///         [OptionalLong], [OptionalDouble]).
  /// @since 3.24.0
  public static boolean isOptionalOrPrimitiveOptional(final Class<?> type) {
    if (type == null) {
      return false;
    }
    return OPTIONAL_TYPES.contains(type);
  }

  /// Returns whether the given `type` belongs to the java.lang package itself or one of its subpackage.
  ///
  /// @param type The class to check or null.
  /// @return true the given `type` belongs to the java.lang package itself or one of its subpackage, false otherwise.
  /// @since 3.25.0
  public static boolean isInJavaLangPackage(final Class<?> type) {
    return type != null && type.getName().startsWith("java.lang");
  }
}
