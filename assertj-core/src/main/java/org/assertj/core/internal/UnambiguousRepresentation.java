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
package org.assertj.core.internal;

import java.util.Objects;

import org.assertj.core.presentation.Representation;

/// Utility class around [Representation] to provide the [toStringOf][Representation#toStringOf(Object)]
/// representations of `actual` and `expected` when they are different, and their
/// [unambiguousToStringOf][Representation#unambiguousToStringOf(Object)] representations if not.
public class UnambiguousRepresentation {

  private final String actual;

  private final String expected;

  public UnambiguousRepresentation(Representation representation, Object actual, Object expected) {
    String actualRepresentation = representation.toStringOf(actual);
    String expectedRepresentation = representation.toStringOf(expected);

    boolean sameRepresentation = Objects.equals(actualRepresentation, expectedRepresentation);
    this.actual = sameRepresentation
        ? representation.unambiguousToStringOf(actual)
        : actualRepresentation;
    this.expected = sameRepresentation
        ? representation.unambiguousToStringOf(expected)
        : expectedRepresentation;
  }

  /// Provide a representation of `actual` guaranteed to be different
  /// from [#getExpected()].
  ///
  /// @return a suitable representation of the `actual` object given at
  ///         construction time.
  public String getActual() {
    return actual;
  }

  /// Provide a representation of `expected` guaranteed to be different
  /// from [#getActual()].
  ///
  /// @return a suitable representation of the `expected` object given at
  ///         construction time.
  public String getExpected() {
    return expected;
  }

}
