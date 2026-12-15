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
package org.assertj.core.api.iterable;

import java.util.function.Function;

/// Function converting an element to another element. Used in
/// [org.assertj.core.api.ListAssert#extracting(ThrowingExtractor)],
/// [org.assertj.core.api.ObjectArrayAssert#extracting(ThrowingExtractor)] and
/// [org.assertj.core.api.AtomicReferenceArrayAssert#extracting(ThrowingExtractor)].
///
/// An existing extractor can be adapted with `ThrowingFunction.of(extractor::extractThrows)`.
///
/// @param <F> type of element from which the conversion happens
/// @param <T> target element type
/// @param <EXCEPTION> type of exception which might be thrown during conversion
/// @deprecated Use [org.assertj.core.util.function.ThrowingFunction] instead.
@Deprecated
@FunctionalInterface
public interface ThrowingExtractor<F, T, EXCEPTION extends Exception> extends Function<F, T> {

  @Override
  default T apply(final F input) {
    try {
      return extractThrows(input);
    } catch (final RuntimeException e) {
      throw e;
    } catch (final Exception e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Extracts a value and may throw an exception.
   *
   * @param input the source value
   * @return the extracted value
   * @throws EXCEPTION if extraction fails
   */
  T extractThrows(F input) throws EXCEPTION;
}
