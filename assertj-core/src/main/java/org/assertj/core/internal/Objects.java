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

import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.core.error.AssertionErrorCreator;

/**
 * Reusable assertions for {@code Object}s.
 *
 * @author Yvonne Wang
 * @author Alex Ruiz
 * @author Nicolas François
 * @author Mikhail Mazursky
 */
public class Objects {

  private static final Objects INSTANCE = new Objects();

  private final ComparisonStrategy comparisonStrategy;
  // TODO reduce the visibility of the fields annotated with @VisibleForTesting
  AssertionErrorCreator assertionErrorCreator = AssertionErrorCreator.instance();

  /**
   * Returns the shared object assertions instance.
   *
   * @return the shared instance
   */
  public static Objects instance() {
    return INSTANCE;
  }

  // TODO reduce the visibility of the fields annotated with @VisibleForTesting
  Objects() {
    this(StandardComparisonStrategy.instance());
  }

  /**
   * Creates object assertions using the given comparison strategy.
   *
   * @param comparisonStrategy the comparison strategy
   */
  public Objects(ComparisonStrategy comparisonStrategy) {
    this.comparisonStrategy = comparisonStrategy;
  }

  // TODO reduce the visibility of the fields annotated with @VisibleForTesting
  /**
   * Returns the comparator used by the comparison strategy.
   *
   * @return the configured comparator
   */
  public Comparator<?> getComparator() {
    return comparisonStrategy instanceof ComparatorBasedComparisonStrategy strategy ? strategy.getComparator() : null;
  }

  /**
   * Returns the comparison strategy.
   *
   * @return the comparison strategy
   */
  public ComparisonStrategy getComparisonStrategy() {
    return comparisonStrategy;
  }

  /**
   * Returns the assertion assertionError provider.
   *
   * @return the assertionError provider
   */
  public AssertionErrorCreator getAssertionErrorCreator() {
    return assertionErrorCreator;
  }

}
