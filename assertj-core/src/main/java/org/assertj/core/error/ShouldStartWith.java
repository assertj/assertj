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

///
/// Creates an error message indicating that an assertion verifying that a group of elements or a throwable message
/// starts with a given value or sequence of values failed.
///
/// A group of elements can be a collection, an array or a [String].
///
/// @author Alex Ruiz
/// @author Joel Costigliola
///
public class ShouldStartWith extends BasicErrorMessageFactory {

  /**
   * Creates a new <code>{@link ShouldStartWith}</code>.
   * @param actual the actual value in the failed assertion.
   * @param expected the value or sequence of values that {@code actual} is expected to start with.
   * @param comparisonStrategy the {@link ComparisonStrategy} used to evaluate assertion.
   * @return the created {@code ErrorMessageFactory}.
   */
  public static ErrorMessageFactory shouldStartWith(Object actual, Object expected, ComparisonStrategy comparisonStrategy) {
    return new ShouldStartWith("%nExpecting actual:%n  %s%nto start with:%n  %s%n%s", actual, expected, comparisonStrategy);
  }

  /**
   * Creates a new <code>{@link ShouldStartWith}</code>.
   * @param actual the actual value in the failed assertion.
   * @param expected the value or sequence of values that {@code actual} is expected to start with.
   * @return the created {@code ErrorMessageFactory}.
   */
  public static ErrorMessageFactory shouldStartWith(Object actual, Object expected) {
    return new ShouldStartWith("%nExpecting actual:%n  %s%nto start with:%n  %s%n%s", actual, expected,
                               StandardComparisonStrategy.instance());
  }

  /// Creates an error for a throwable message not starting with the expected text.
  ///
  /// @param actual the actual throwable
  /// @param sequence the expected text
  /// @return the error message factory
  public static ErrorMessageFactory shouldStartWith(Throwable actual, CharSequence sequence) {
    String format = "%n" +
                    "Expecting throwable message:%n" +
                    "  %s%n" +
                    "to start with:%n" +
                    "  %s%n" +
                    "Throwable that failed the check:%n" +
                    "%n%s";

    return new ShouldStartWith(format, actual, sequence);
  }

  private ShouldStartWith(String format, Object actual, Object expected, ComparisonStrategy comparisonStrategy) {
    super(format, IndentWrapper.of(actual), IndentWrapper.of(expected), comparisonStrategy);
  }

  private ShouldStartWith(String format, Throwable actual, CharSequence sequence) {
    super(format, IndentWrapper.of(actual.getMessage()), IndentWrapper.of(sequence), stackTraceOf(actual));
  }

}
