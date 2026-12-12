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
package org.assertj.core.api.function;

import static java.util.Objects.requireNonNull;

import java.util.function.Function;

/// A [Function] that can throw a checked exception.
///
/// [#apply(Object)] wraps checked exceptions in a [RuntimeException], while runtime exceptions and errors
/// are propagated unchanged.
///
/// ```java
/// List<Path> paths = List.of(Paths.get("report.txt"));
/// assertThat(paths).extracting(ThrowingFunction.of(Files::size));
/// ```
///
/// @param <T> the input type
/// @param <R> the result type
/// @since 3.28.0
@FunctionalInterface
public interface ThrowingFunction<T, R> extends Function<T, R> {

  /// Applies this function to the given argument, possibly throwing a checked exception.
  ///
  /// @param input the function argument
  /// @return the function result
  /// @throws Exception on error
  R applyWithException(T input) throws Exception;

  /// Default [Function#apply(Object)] that wraps any thrown checked exceptions in a [RuntimeException].
  ///
  /// @see Function#apply(Object)
  @Override
  default R apply(T input) {
    try {
      return applyWithException(input);
    } catch (RuntimeException e) {
      throw e;
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  /// Provides a convenient way to use a lambda expression or method reference that throws a checked exception
  /// where a [Function] is expected.
  ///
  /// The returned function's default [#apply(Object)] implementation wraps checked exceptions in a [RuntimeException].
  /// For example:
  ///
  /// ```java
  /// List<Path> paths = List.of(Paths.get("report.txt"));
  /// assertThat(paths).extracting(ThrowingFunction.of(Files::size));
  /// ```
  ///
  /// @param <T> the input type
  /// @param <R> the result type
  /// @param function the source function, must not be null
  /// @return the given throwing function
  /// @throws NullPointerException if the function is null
  static <T, R> ThrowingFunction<T, R> of(ThrowingFunction<T, R> function) {
    return requireNonNull(function, "The function must not be null");
  }

}
