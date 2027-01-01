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
package org.assertj.core.api;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.function.Function;

/// A factory that creates an [Assert] instance for a given value of type [T].
///
/// The [#createAssert(Object)] factory method typically wraps a call to
/// [Assertions#assertThat].
///
/// More advanced use cases can be achieved via [#createAssert(ValueProvider)],
/// where the provision of the value is externalized and the factory can require
/// explicit type compatibility for the value to be provided.
///
/// @param <T> the type of the given value.
/// @param <ASSERT> the type of the resulting `Assert`.
/// @see InstanceOfAssertFactory
/// @since 2.5.0 / 3.5.0
@FunctionalInterface
public interface AssertFactory<T, ASSERT extends Assert<?, ?>> {

  /// Creates the custom [Assert] instance for the given value.
  ///
  /// Typically, this will just invoke `assertThat(actual)`.
  ///
  /// @param actual the input value for the `Assert` instance
  /// @return the custom `Assert` instance for the given value
  ASSERT createAssert(T actual);

  /// Creates the custom [Assert] instance for the value provided by the
  /// given [ValueProvider].
  ///
  /// The given `ValueProvider` can execute type-aware logic before
  /// providing the required value, like type validation or value conversion.
  ///
  /// The default implementation always requests a value compatible with [Object].
  ///
  /// Overriding implementations might provide a more specific [Type]
  /// instance to express the desired type of the value returned by the provider.
  /// When doing so, the factory is required to be consistent with the type parameter [T].
  ///
  /// @param valueProvider the value provider for the `Assert` instance
  /// @return the custom `Assert` instance for the provided value
  /// @since 3.26.0
  default ASSERT createAssert(ValueProvider<? extends T> valueProvider) {
    T actual = valueProvider.apply(Object.class);
    return createAssert(actual);
  }

  /// A provider that provides a value compatible with a given [Type].
  ///
  /// @param <T> the type of provided value.
  /// @since 3.26.0
  @FunctionalInterface
  interface ValueProvider<T> extends Function<Type, T> {

    /// Provides a value compatible with the given `type`.
    ///
    /// The compatibility definition depends on the actual `type` instance:
    ///
    /// - If `type` is a [Class], the provided value must be an instance of it.
    /// - If `type` is a [ParameterizedType], the provided value must be
    ///   an instance of its [raw type][ParameterizedType#getRawType()].
    ///
    /// All other [Type] subtypes are unsupported.
    ///
    /// @param type the given type, either a [Class] or a [ParameterizedType] instance
    /// @return the provided value
    T provide(Type type);

    /// Provides a value compatible with the given `type`.
    ///
    /// @param type the given type
    /// @return the provided value
    /// @throws IllegalArgumentException if `type` is neither a [Class]
    ///           nor a [ParameterizedType] instance
    default T apply(Type type) {
      if (!(type instanceof Class || type instanceof ParameterizedType)) {
        throw new IllegalArgumentException("Unsupported type: " + type.getClass());
      }
      return provide(type);
    }

  }

}
