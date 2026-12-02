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
package org.assertj.tests.core.api.float_;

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
class FloatAssert_usingComparator_Test {

  private static final AbsValueComparator<Float> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_use_given_comparator_for_object_equality_assertions() {
    assertThat(8f).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo(Float.valueOf(-8f));
  }

  @Test
  void should_use_given_comparator_for_float_equality_assertions() {
    assertThat(8f).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo(-8f).isNotEqualTo(6f);
  }

  @Test
  void should_use_given_comparator_for_number_assertions() {
    assertThat(-10f).usingComparator(ABS_VALUE_COMPARATOR)
                    .isPositive()
                    .isBetween(1f, 10f)
                    .isGreaterThanOrEqualTo(10f)
                    .isLessThanOrEqualTo(-10f);
  }

  @Test
  void should_use_float_comparator_with_precision() {
    // GIVEN
    Comparator<Float> comparator = ComparatorFactory.INSTANCE.floatComparatorWithPrecision(0.1f);
    // WHEN/THEN
    then(1.0f).usingComparator(comparator)
              .isEqualTo(1.1f)
              .isEqualTo(Float.valueOf(0.9f))
              .isLessThanOrEqualTo(0.9f)
              .isGreaterThanOrEqualTo(1.1f)
              .isNotEqualTo(1.2f);
  }

  @Test
  void should_compare_NaN_and_infinities_like_Float_compare_with_float_comparator_with_precision() {
    // GIVEN
    Comparator<Float> comparator = ComparatorFactory.INSTANCE.floatComparatorWithPrecision(Float.MAX_VALUE);
    // WHEN/THEN
    then(Float.NaN).usingComparator(comparator)
                   .isEqualTo(Float.NaN)
                   .isGreaterThan(Float.POSITIVE_INFINITY);
    then(Float.POSITIVE_INFINITY).usingComparator(comparator)
                                 .isGreaterThan(Float.MAX_VALUE)
                                 .isNotEqualTo(Float.NEGATIVE_INFINITY);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Float actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR).isPositive());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_use_given_comparator_for_comparison_assertions() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-6f).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isGreaterThan(6f));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-6f, 6f, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_use_given_comparator_in_failing_number_assertions() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-1f).usingComparator(ABS_VALUE_COMPARATOR).isNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeLess(-1f, 0f, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_use_given_comparator_description_in_error_message() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-6f).usingComparator(ABS_VALUE_COMPARATOR,
                                                                                    "absolute value comparator")
                                                                   .isGreaterThan(6f));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-6f, 6f,
                                                    new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR,
                                                                                          "absolute value comparator")).create());
  }

  @Test
  void should_fail_if_float_comparator_precision_is_NaN() {
    // GIVEN
    Comparator<Float> comparator = ComparatorFactory.INSTANCE.floatComparatorWithPrecision(Float.NaN);
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(1f).usingComparator(comparator).isEqualTo(1f));
    // THEN
    then(exception).hasMessage("Precision should not be Nan or Infinity!");
  }

}
