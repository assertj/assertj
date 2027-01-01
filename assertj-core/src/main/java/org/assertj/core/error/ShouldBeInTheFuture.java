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

import java.time.temporal.Temporal;
import java.util.Date;

import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;

/// Creates an error message indicating that an assertion that verifies that a [Date] or a [Temporal] is in the future
/// failed.
///
/// @author Joel Costigliola
/// @author Stefan Bratanov
public class ShouldBeInTheFuture extends BasicErrorMessageFactory {

  /// Creates a new [ShouldBeInTheFuture].
  ///
  /// @param actual the actual value in the failed assertion.
  /// @param comparisonStrategy the [ComparisonStrategy] used to evaluate assertion.
  /// @return the created `ErrorMessageFactory`.
  public static ErrorMessageFactory shouldBeInTheFuture(Date actual, ComparisonStrategy comparisonStrategy) {
    return new ShouldBeInTheFuture(actual, comparisonStrategy);
  }

  /// Creates a new [ShouldBeInTheFuture].
  ///
  /// @param actual the actual value in the failed assertion.
  /// @return the created `ErrorMessageFactory`.
  public static ErrorMessageFactory shouldBeInTheFuture(Date actual) {
    return new ShouldBeInTheFuture(actual, StandardComparisonStrategy.instance());
  }

  /// Creates a new [ShouldBeInTheFuture].
  ///
  /// @param actual the actual value in the failed assertion.
  /// @return the created `ErrorMessageFactory`.
  public static ErrorMessageFactory shouldBeInTheFuture(Temporal actual) {
    return new ShouldBeInTheFuture(actual);
  }

  private ShouldBeInTheFuture(Date actual, ComparisonStrategy comparisonStrategy) {
    super("%nExpecting actual:%n  %s%nto be in the future %s but was not.", actual, comparisonStrategy);
  }

  private ShouldBeInTheFuture(Temporal actual) {
    super("%nExpecting actual:%n  %s%nto be in the future but was not.", actual);
  }
}
