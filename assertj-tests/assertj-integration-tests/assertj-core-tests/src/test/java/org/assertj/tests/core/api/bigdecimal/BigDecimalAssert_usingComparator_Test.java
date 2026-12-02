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
package org.assertj.tests.core.api.bigdecimal;

import static java.math.BigDecimal.ONE;
import static java.math.BigDecimal.TEN;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.core.error.ShouldBeLess.shouldBeLess;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Mikhail Mazursky
class BigDecimalAssert_usingComparator_Test {

  private static final AbsValueComparator<BigDecimal> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_use_given_comparator_for_object_equality_assertions() {
    assertThat(TEN).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo(new BigDecimal("-10.00"));
  }

  @Test
  void should_use_given_comparator_for_string_equality_assertions() {
    assertThat(TEN).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo("-10.00");
  }

  @Test
  void should_use_given_comparator_for_number_assertions() {
    assertThat(TEN.negate()).usingComparator(ABS_VALUE_COMPARATOR)
                            .isPositive()
                            .isBetween(ONE, TEN);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR).isPositive());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_use_given_comparator_for_comparison_assertions() {
    // GIVEN
    BigDecimal actual = TEN.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isGreaterThan(TEN));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(actual, TEN, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_use_given_comparator_in_failing_number_assertions() {
    // GIVEN
    BigDecimal actual = ONE.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeLess(actual, ZERO, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_use_given_comparator_description_in_error_message() {
    // GIVEN
    BigDecimal actual = TEN.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR,
                                                                                       "absolute value comparator")
                                                                      .isNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeLess(actual, ZERO,
                                                 new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR,
                                                                                       "absolute value comparator")).create());
  }

}
