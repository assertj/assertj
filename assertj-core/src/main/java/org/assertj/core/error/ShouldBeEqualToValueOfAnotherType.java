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

/// Creates an error message indicating that an assertion verifying that two values are equal failed because the
/// comparator in use can't compare values of their types, values of different types being considered not equal.
public class ShouldBeEqualToValueOfAnotherType extends BasicErrorMessageFactory {

  /// Creates a new [ShouldBeEqualToValueOfAnotherType].
  ///
  /// @param actual the actual value in the failed assertion, not `null`.
  /// @param expected the expected value in the failed assertion, not `null`.
  /// @param comparisonStrategy the comparison strategy whose comparator can't compare actual with expected.
  /// @return the created `ErrorMessageFactory`.
  public static ErrorMessageFactory shouldBeEqualToValueOfAnotherType(Object actual, Object expected,
                                                                      ComparisonStrategy comparisonStrategy) {
    return new ShouldBeEqualToValueOfAnotherType(actual, expected, comparisonStrategy);
  }

  private ShouldBeEqualToValueOfAnotherType(Object actual, Object expected, ComparisonStrategy comparisonStrategy) {
    super("%nexpected: %s%n but was: %s%n%s which can't compare %s with %s, values of different types are not equal",
          expected, actual, comparisonStrategy, actual.getClass(), expected.getClass());
  }

}
