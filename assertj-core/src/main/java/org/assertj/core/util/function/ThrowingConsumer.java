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
package org.assertj.core.util.function;

import java.util.function.Consumer;

/// A [Consumer] that allows invocation of code that throws any [Throwable].
///
/// @param <T> the type of the input to the operation
/// @since 3.28.0
@FunctionalInterface
public interface ThrowingConsumer<T> extends Consumer<T> {

  /// Performs this operation on the given argument, possibly throwing any [Throwable].
  ///
  /// @param input the input argument
  /// @throws Throwable on error
  void acceptWithThrowable(T input) throws Throwable;

  /// Default [Consumer#accept(Object)] that rethrows [RuntimeException] and [Error] as they are and wraps any other
  /// [Throwable] in a [RuntimeException].
  ///
  /// @see Consumer#accept(Object)
  @Override
  default void accept(T input) {
    try {
      acceptWithThrowable(input);
    } catch (RuntimeException | Error e) {
      throw e;
    } catch (Throwable e) {
      throw new RuntimeException(e);
    }
  }

  /// Lambda friendly convenience method that can be used to create a [ThrowingConsumer] where the [#accept(Object)]
  /// method wraps any checked [Throwable] thrown by the supplied lambda expression or method reference.
  ///
  /// This method can be especially useful when working with method references. It allows you to easily convert a
  /// method that declares a checked exception, including [Throwable], into an instance compatible with a regular [Consumer].
  ///
  /// For example:
  ///
  /// ```java
  /// List<Path> paths = List.of(Paths.get("file.txt"));
  /// assertThat(paths).allSatisfy(ThrowingConsumer.of(Files::delete));
  /// ```
  ///
  /// @param <T> the type of the input to the operation
  /// @param consumer the source consumer
  /// @return a new [ThrowingConsumer] instance
  static <T> ThrowingConsumer<T> of(ThrowingConsumer<T> consumer) {
    return consumer;
  }

}
