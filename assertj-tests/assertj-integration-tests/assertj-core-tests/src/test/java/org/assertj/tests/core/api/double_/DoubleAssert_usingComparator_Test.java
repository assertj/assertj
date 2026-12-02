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
package org.assertj.tests.core.api.double_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.core.error.ShouldBeLess.shouldBeLess;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;

import org.assertj.core.api.ComparatorFactory;
import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class DoubleAssert_usingComparator_Test {

  private static final AbsValueComparator<Double> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_use_given_comparator_for_object_equality_assertions() {
    assertThat(8.0).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo(Double.valueOf(-8.0));
  }

  @Test
  void should_use_given_comparator_for_double_equality_assertions() {
    assertThat(8.0).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo(-8.0).isNotEqualTo(6.0);
  }

  @Test
  void should_use_given_comparator_for_number_assertions() {
    assertThat(-10.0).usingComparator(ABS_VALUE_COMPARATOR)
                     .isPositive()
                     .isBetween(1.0, 10.0)
                     .isGreaterThanOrEqualTo(10.0)
                     .isLessThanOrEqualTo(-10.0);
  }

  @Test
  void should_use_double_comparator_with_precision() {
    // GIVEN
    Comparator<Double> comparator = ComparatorFactory.INSTANCE.doubleComparatorWithPrecision(0.1);
    // WHEN/THEN
    then(1.0).usingComparator(comparator)
             .isEqualTo(1.1)
             .isEqualTo(Double.valueOf(0.9))
             .isLessThanOrEqualTo(0.9)
             .isGreaterThanOrEqualTo(1.1)
             .isNotEqualTo(1.2);
  }

  @Test
  void should_compare_NaN_and_infinities_like_Double_compare_with_double_comparator_with_precision() {
    // GIVEN
    Comparator<Double> comparator = ComparatorFactory.INSTANCE.doubleComparatorWithPrecision(Double.MAX_VALUE);
    // WHEN/THEN
    then(Double.NaN).usingComparator(comparator)
                    .isEqualTo(Double.NaN)
                    .isGreaterThan(Double.POSITIVE_INFINITY);
    then(Double.POSITIVE_INFINITY).usingComparator(comparator)
                                  .isGreaterThan(Double.MAX_VALUE)
                                  .isNotEqualTo(Double.NEGATIVE_INFINITY);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Double actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR).isPositive());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_use_given_comparator_for_comparison_assertions() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-6.0).usingComparator(ABS_VALUE_COMPARATOR)
                                                                    .isGreaterThan(6.0));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-6.0, 6.0, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_use_given_comparator_in_failing_number_assertions() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-1.0).usingComparator(ABS_VALUE_COMPARATOR).isNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeLess(-1.0, 0.0, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_use_given_comparator_description_in_error_message() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-6.0).usingComparator(ABS_VALUE_COMPARATOR,
                                                                                     "absolute value comparator")
                                                                    .isGreaterThan(6.0));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-6.0, 6.0,
                                                    new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR,
                                                                                          "absolute value comparator")).create());
  }

  @Test
  void should_fail_if_double_comparator_precision_is_NaN() {
    // GIVEN
    Comparator<Double> comparator = ComparatorFactory.INSTANCE.doubleComparatorWithPrecision(Double.NaN);
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(1.0).usingComparator(comparator).isEqualTo(1.0));
    // THEN
    then(exception).hasMessage("Precision should not be Nan or Infinity!");
  }

}
