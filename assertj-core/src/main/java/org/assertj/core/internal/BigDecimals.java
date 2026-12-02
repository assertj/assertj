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

import static org.assertj.core.error.ShouldHaveScale.shouldHaveScale;

import java.math.BigDecimal;

import org.assertj.core.api.AssertionInfo;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;

/**
 * Reusable assertions for <code>{@link BigDecimal}</code>s.
 *
 * @author Drummond Dawson
 * @author Yvonne Wang
 * @author Joel Costigliola
 */
public class BigDecimals extends Numbers<BigDecimal> {

  private static final BigDecimals INSTANCE = new BigDecimals();

  /**
   * Returns the singleton instance of this class based on {@link StandardComparisonStrategy}.
   * 
   * @return the singleton instance of this class based on {@link StandardComparisonStrategy}.
   */
  public static BigDecimals instance() {
    return INSTANCE;
  }

  // TODO reduce the visibility of the fields annotated with @VisibleForTesting
  BigDecimals() {
    super(NumberType.BIG_DECIMAL);
  }

  /**
   * Creates decimal assertions using the given comparison strategy.
   *
   * @param comparisonStrategy the comparison strategy to use
   */
  public BigDecimals(ComparisonStrategy comparisonStrategy) {
    super(NumberType.BIG_DECIMAL, comparisonStrategy);
  }

  /**
   * Verifies that the actual decimal has the expected scale.
   *
   * @param info assertion information
   * @param actual the actual decimal
   * @param expectedScale the expected scale
   */
  public void assertHasScale(AssertionInfo info, BigDecimal actual, int expectedScale) {
    assertNotNull(info, actual);
    if (areEqual(actual.scale(), expectedScale)) return;
    throw assertionErrorCreator.assertionError(info, shouldHaveScale(actual, expectedScale));
  }

}
