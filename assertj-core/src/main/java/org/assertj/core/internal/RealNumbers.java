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

import static org.assertj.core.error.ShouldBeFinite.shouldBeFinite;
import static org.assertj.core.error.ShouldBeInfinite.shouldBeInfinite;
import static org.assertj.core.error.ShouldNotBeFinite.shouldNotBeFinite;
import static org.assertj.core.error.ShouldNotBeInfinite.shouldNotBeInfinite;
import static org.assertj.core.internal.ComparableAssertions.assertNotNull;

import java.math.BigDecimal;

import org.assertj.core.api.AssertionInfo;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;

/**
 * Base class of reusable assertions for real numbers (float and double).
 *
 * @param <NUMBER> the number type
 * @author Joel Costigliola
 */
public class RealNumbers<NUMBER extends Number & Comparable<NUMBER>> extends Numbers<NUMBER> {

  private final NUMBER nan;

  /// Creates real number assertions for the given number type using the standard comparison strategy.
  ///
  /// @param numberType the number type
  /// @param nan the not-a-number value of the number type
  public RealNumbers(NumberType<NUMBER> numberType, NUMBER nan) {
    super(numberType);
    this.nan = nan;
  }

  /// Creates real number assertions for the given number type using the given comparison strategy.
  ///
  /// @param numberType the number type
  /// @param nan the not-a-number value of the number type
  /// @param comparisonStrategy the comparison strategy
  public RealNumbers(NumberType<NUMBER> numberType, NUMBER nan, ComparisonStrategy comparisonStrategy) {
    super(numberType, comparisonStrategy);
    this.nan = nan;
  }

  /**
   * Verifies that the actual value is equal to {@code NaN}.<br>
   * It does not rely on the custom comparisonStrategy (if one is set).
   *
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @throws AssertionError if the actual value is not equal to {@code NaN}.
   */
  public void assertIsNaN(AssertionInfo info, NUMBER actual) {
    ComparableAssertions.assertEqualByComparison(info, actual, NaN());
  }

  /**
   * Returns the absolute decimal difference between two numbers.
   *
   * @param number1 the first number
   * @param number2 the second number
   * @return the absolute difference
   */
  protected BigDecimal absBigDecimalDiff(NUMBER number1, NUMBER number2) {
    return NumberType.absBigDecimalDiff(number1, number2);
  }

  /**
   * Returns the not-a-number value.
   *
   * @return the not-a-number value
   */
  protected NUMBER NaN() {
    return nan;
  }

  /**
   * Verifies that the actual value is not equal to {@code NaN}.
   * @param info contains information about the assertion.
   * @param actual the actual value.
   * @throws AssertionError if the actual value is equal to {@code NaN}.
   */
  public void assertIsNotNaN(AssertionInfo info, NUMBER actual) {
    ComparableAssertions.assertNotEqualByComparison(info, actual, NaN());
  }

  /**
   * Verifies that the number is finite.
   *
   * @param info assertion information
   * @param actual the actual number
   */
  public void assertIsFinite(AssertionInfo info, NUMBER actual) {
    assertNotNull(info, actual);
    if (isFinite(actual)) return;
    throw assertionErrorCreator.assertionError(info, shouldBeFinite(actual));
  }

  /**
   * Checks whether the value is finite.
   *
   * @param value the value to check
   * @return whether the value is finite
   */
  protected boolean isFinite(NUMBER value) {
    return Double.isFinite(value.doubleValue());
  }

  /**
   * Verifies that the number is not finite.
   *
   * @param info assertion information
   * @param actual the actual number
   */
  public void assertIsNotFinite(AssertionInfo info, NUMBER actual) {
    assertNotNull(info, actual);
    if (isNotFinite(actual)) return;
    throw assertionErrorCreator.assertionError(info, shouldNotBeFinite(actual));
  }

  /**
   * Checks whether the value is not finite.
   *
   * @param value the value to check
   * @return whether the value is not finite
   */
  protected boolean isNotFinite(NUMBER value) {
    return !isFinite(value);
  }

  /**
   * Verifies that the number is infinite.
   *
   * @param info assertion information
   * @param actual the actual number
   */
  public void assertIsInfinite(AssertionInfo info, NUMBER actual) {
    assertNotNull(info, actual);
    if (isInfinite(actual)) return;
    throw assertionErrorCreator.assertionError(info, shouldBeInfinite(actual));
  }

  /**
   * Checks whether the value is infinite.
   *
   * @param value the value to check
   * @return whether the value is infinite
   */
  protected boolean isInfinite(NUMBER value) {
    return Double.isInfinite(value.doubleValue());
  }

  /**
   * Verifies that the number is not infinite.
   *
   * @param info assertion information
   * @param actual the actual number
   */
  public void assertIsNotInfinite(AssertionInfo info, NUMBER actual) {
    assertNotNull(info, actual);
    if (isNotInfinite(actual)) return;
    throw assertionErrorCreator.assertionError(info, shouldNotBeInfinite(actual));
  }

  /**
   * Returns true is if the given value is Nan or Infinite, false otherwise.
   * 
   * @param value the value to check
   * @return true is if the given value is Nan or Infinite, false otherwise.
   */
  public boolean isNanOrInfinite(NUMBER value) {
    return NumberType.isNanOrInfinite(value);
  }

  /**
   * Checks whether the value is not a number.
   *
   * @param value the value to check
   * @return whether the value is not a number
   */
  protected boolean isNaN(NUMBER value) {
    return Double.isNaN(value.doubleValue());
  }

  /**
   * Checks whether the value is not infinite.
   *
   * @param value the value to check
   * @return whether the value is not infinite
   */
  protected boolean isNotInfinite(NUMBER value) {
    return !isInfinite(value);
  }
}
