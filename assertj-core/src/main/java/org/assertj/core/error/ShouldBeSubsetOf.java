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
package org.assertj.core.error;

import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;

/// Creates an error message indicating that an assertion that verifies that an `Iterable` is a subset of an other set
/// `Iterable` failed.
///
/// @author Maciej Jaskowski
public class ShouldBeSubsetOf extends BasicErrorMessageFactory {

  /// Creates a new [ShouldBeSubsetOf]
  ///
  /// @param actual the actual set
  /// @param values the expected superset
  /// @param unexpected the unexpected value
  /// @param comparisonStrategy the [ComparisonStrategy] used
  /// @return the created [ErrorMessageFactory]
  public static ErrorMessageFactory shouldBeSubsetOf(Object actual, Object values, Iterable<?> unexpected,
                                                     ComparisonStrategy comparisonStrategy) {
    return new ShouldBeSubsetOf(actual, values, unexpected, comparisonStrategy);
  }

  /// Creates a new [ShouldBeSubsetOf].
  ///
  /// @param actual the actual set
  /// @param values the expected superset
  /// @param unexpected the unexpected value
  /// @return the created `ErrorMessageFactory`.
  public static ErrorMessageFactory shouldBeSubsetOf(Object actual, Object values, Iterable<?> unexpected) {
    return new ShouldBeSubsetOf(actual, values, unexpected, StandardComparisonStrategy.instance());
  }

  private ShouldBeSubsetOf(Object actual, Object values, Iterable<?> unexpected, ComparisonStrategy comparisonStrategy) {
    super("%nExpecting %s:%n  %s%nto be subset of%n  %s%nbut found these extra elements:%n  %s", comparisonStrategy, actual,
          values, unexpected);
  }
}
