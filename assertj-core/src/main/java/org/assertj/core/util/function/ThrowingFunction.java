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

import java.util.function.Function;

/// A [Function] that allows invocation of code that throws any [Throwable].
///
/// @param <T> the type of the input to the function
/// @param <R> the type of the result of the function
/// @since 3.28.0
@FunctionalInterface
public interface ThrowingFunction<T, R> extends Function<T, R> {

  /// Applies this function to the given argument, possibly throwing any [Throwable].
  ///
  /// @param input the function argument
  /// @return the function result
  /// @throws Throwable on error
  R applyWithThrowable(T input) throws Throwable;

  /// Default [Function#apply(Object)] that rethrows [RuntimeException] and [Error] as they are and wraps any other
  /// [Throwable] in a [RuntimeException].
  ///
  /// @see Function#apply(Object)
  @Override
  default R apply(T input) {
    try {
      return applyWithThrowable(input);
    } catch (RuntimeException | Error e) {
      throw e;
    } catch (Throwable e) {
      throw new RuntimeException(e);
    }
  }

  /// Lambda friendly convenience method that can be used to create a [ThrowingFunction] where the [#apply(Object)]
  /// method wraps any checked [Throwable] thrown by the supplied lambda expression or method reference.
  ///
  /// This method can be especially useful when working with method references. It allows you to easily convert
  /// a method that declares a checked exception, including [Throwable], into an instance compatible with a regular [Function].
  ///
  /// For example:
  ///
  /// ```java
  /// List<Path> paths = List.of(Paths.get("file.txt"));
  /// assertThat(paths).extracting(ThrowingFunction.of(Files::size));
  /// ```
  ///
  /// @param <T> the type of the input to the function
  /// @param <R> the type of the result of the function
  /// @param function the source function
  /// @return a new [ThrowingFunction] instance
  static <T, R> ThrowingFunction<T, R> of(ThrowingFunction<T, R> function) {
    return function;
  }

}
