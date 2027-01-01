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

/// Creates an error message indicating that an assertion that verifies that a `CharSequence` contains a Sequence of
/// several `CharSequence`s in order failed.
///
/// @author Billy Yuan

public class ShouldContainSequenceOfCharSequence extends BasicErrorMessageFactory {
  private ShouldContainSequenceOfCharSequence(CharSequence actual, CharSequence[] sequence,
                                              ComparisonStrategy comparisonStrategy) {
    super("%nExpecting actual:%n  %s%nto contain sequence:%n  %s%n%s",
          IndentWrapper.of(actual), IndentWrapper.of(sequence), comparisonStrategy);
  }

  /// Create a new [ShouldContainSequenceOfCharSequence].
  ///
  /// @param actual the actual value in the failed assertion.
  /// @param sequence the sequence of values expected to be in `actual`.
  /// @return the created `ErrorMessageFactory`.
  public static ErrorMessageFactory shouldContainSequence(CharSequence actual, CharSequence[] sequence) {
    return new ShouldContainSequenceOfCharSequence(actual, sequence, StandardComparisonStrategy.instance());
  }

  /// Create a new [ShouldContainSequenceOfCharSequence].
  ///
  /// @param actual the actual value in the failed assertion.
  /// @param sequence the sequence of values expected to be in `actual`.
  /// @param comparisonStrategy the [ComparisonStrategy] used to evaluate assertion.
  /// @return the created `ErrorMessageFactory`.
  public static ErrorMessageFactory shouldContainSequence(CharSequence actual, CharSequence[] sequence,
                                                          ComparisonStrategy comparisonStrategy) {
    return new ShouldContainSequenceOfCharSequence(actual, sequence, comparisonStrategy);
  }
}
