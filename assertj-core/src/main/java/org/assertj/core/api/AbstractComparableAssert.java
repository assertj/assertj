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
package org.assertj.core.api;

import static org.assertj.core.internal.ComparableAssertions.assertEqualByComparison;
import static org.assertj.core.internal.ComparableAssertions.assertGreaterThan;
import static org.assertj.core.internal.ComparableAssertions.assertGreaterThanOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertIsBetween;
import static org.assertj.core.internal.ComparableAssertions.assertIsStrictlyBetween;
import static org.assertj.core.internal.ComparableAssertions.assertLessThan;
import static org.assertj.core.internal.ComparableAssertions.assertLessThanOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertNotEqualByComparison;

import java.util.Comparator;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;

/**
 * Base class for all implementations of <code>{@link ComparableAssert}</code>.
 *
 * @param <SELF> the "self" type of this assertion class. Please read &quot;<a href="https://bit.ly/1IZIRcY"
 *          target="_blank">Emulating
 *          'self types' using Java Generics to simplify fluent API implementation</a>&quot; for more details.
 * @param <ACTUAL> the type of the "actual" value.
 *
 * @author Alex Ruiz
 * @author Mikhail Mazursky
 */
public abstract class AbstractComparableAssert<SELF extends AbstractComparableAssert<SELF, ACTUAL>, ACTUAL extends Comparable<? super ACTUAL>>
    extends AbstractObjectAssert<SELF, ACTUAL> implements ComparableAssert<SELF, ACTUAL> {

  // TODO reduce the visibility of the fields annotated with @VisibleForTesting
  ComparisonStrategy comparisonStrategy = StandardComparisonStrategy.instance();

  /**
   * Creates a new comparable assertion.
   *
   * @param actual the actual value to verify
   * @param selfType the type of the concrete assertion
   */
  protected AbstractComparableAssert(ACTUAL actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /** {@inheritDoc} */
  @Override
  public SELF isEqualByComparingTo(ACTUAL other) {
    return executeAssertion(() -> assertEqualByComparison(info, actual, other));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isNotEqualByComparingTo(ACTUAL other) {
    return executeAssertion(() -> assertNotEqualByComparison(info, actual, other));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isLessThan(ACTUAL other) {
    return executeAssertion(() -> assertLessThan(info, comparisonStrategy, actual, other));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isLessThanOrEqualTo(ACTUAL other) {
    return executeAssertion(() -> assertLessThanOrEqualTo(info, comparisonStrategy, actual, other));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isGreaterThan(ACTUAL other) {
    return executeAssertion(() -> assertGreaterThan(info, comparisonStrategy, actual, other));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isGreaterThanOrEqualTo(ACTUAL other) {
    return executeAssertion(() -> assertGreaterThanOrEqualTo(info, comparisonStrategy, actual, other));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isBetween(ACTUAL startInclusive, ACTUAL endInclusive) {
    return executeAssertion(() -> assertIsBetween(info, comparisonStrategy, actual, startInclusive, endInclusive));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isStrictlyBetween(ACTUAL startExclusive, ACTUAL endExclusive) {
    return executeAssertion(() -> assertIsStrictlyBetween(info, comparisonStrategy, actual, startExclusive, endExclusive));
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super ACTUAL> customComparator) {
    return usingComparator(customComparator, null);
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super ACTUAL> customComparator, String customComparatorDescription) {
    this.comparisonStrategy = new ComparatorBasedComparisonStrategy(customComparator, customComparatorDescription);
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    this.comparisonStrategy = StandardComparisonStrategy.instance();
    return super.usingDefaultComparator();
  }

  @Override
  @CheckReturnValue
  public SELF inHexadecimal() {
    return super.inHexadecimal();
  }

  @Override
  @CheckReturnValue
  public SELF inBinary() {
    return super.inBinary();
  }
}
