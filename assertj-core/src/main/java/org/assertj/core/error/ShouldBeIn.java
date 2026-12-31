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

import java.util.Collection;

import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;

/**
 * Creates an error message indicating that an assertion that verifies that a value is in a group of values (e.g. an array or
 * collection) failed.
 *
 * @author Yvonne Wang
 * @author Joel Costigliola
 */
public class ShouldBeIn extends BasicErrorMessageFactory {

  /**
   * Creates a new <code>{@link ShouldBeIn}</code>.
   * @param actual the actual value in the failed assertion.
   * @param values the group of values where {@code actual} is expected to be in.
   * @param comparisonStrategy the {@link ComparisonStrategy} used to evaluate assertion.
   * @return the created {@code ErrorMessageFactory}.
   */
  public static ErrorMessageFactory shouldBeIn(Object actual, Object values, ComparisonStrategy comparisonStrategy) {
    return new ShouldBeIn(actual, values, comparisonStrategy);
  }

  /**
   * Creates a new <code>{@link ShouldBeIn}</code>.
   * @param actual the actual value in the failed assertion.
   * @param values the group of values where {@code actual} is expected to be in.
   * @return the created {@code ErrorMessageFactory}.
   */
  public static ErrorMessageFactory shouldBeIn(Object actual, Object values) {
    return new ShouldBeIn(actual, values, StandardComparisonStrategy.instance());
  }

  /// Creates a new [ShouldBeIn] for the case where the comparator in use can't compare actual with some of the given
  /// values because of their types, values of different types being considered not equal.
  ///
  /// @param actual the actual value in the failed assertion, not `null`.
  /// @param values the group of values where actual is expected to be in.
  /// @param comparisonStrategy the comparison strategy whose comparator can't compare actual with some of the values.
  /// @param uncomparableTypes the types of the values the comparator can't compare actual with, not empty.
  /// @return the created `ErrorMessageFactory`.
  public static ErrorMessageFactory shouldBeIn(Object actual, Object values, ComparisonStrategy comparisonStrategy,
                                               Collection<Class<?>> uncomparableTypes) {
    return new ShouldBeIn(actual, values, comparisonStrategy, uncomparableTypes);
  }

  private ShouldBeIn(Object actual, Object values, ComparisonStrategy comparisonStrategy) {
    super("%nExpecting actual:%n  %s%nto be in:%n  %s%n%s", actual, values, comparisonStrategy);
  }

  private ShouldBeIn(Object actual, Object values, ComparisonStrategy comparisonStrategy,
                     Collection<Class<?>> uncomparableTypes) {
    super("%nExpecting actual:%n  %s%nto be in:%n  %s%n%s which can't compare %s with %s, values of different types are not equal",
          actual, values, comparisonStrategy, actual.getClass(),
          uncomparableTypes.size() == 1 ? uncomparableTypes.iterator().next() : uncomparableTypes);
  }

}
