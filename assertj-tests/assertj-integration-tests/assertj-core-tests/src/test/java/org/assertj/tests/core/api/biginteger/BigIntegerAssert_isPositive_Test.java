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
package org.assertj.tests.core.api.biginteger;

import static java.math.BigInteger.ONE;
import static java.math.BigInteger.ZERO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigInteger;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class BigIntegerAssert_isPositive_Test {

  private static final AbsValueComparator<BigInteger> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_actual_is_positive() {
    assertThat(ONE).isPositive();
  }

  @Test
  void should_pass_if_actual_is_positive_according_to_custom_comparison_strategy() {
    assertThat(ONE.negate()).usingComparator(ABS_VALUE_COMPARATOR).isPositive();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigInteger actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isPositive());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_zero() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ZERO).isPositive());
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(ZERO, ZERO).create());
  }

  @Test
  void should_fail_if_actual_is_negative() {
    // GIVEN
    BigInteger actual = new BigInteger("-6");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isPositive());
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(actual, ZERO).create());
  }

  @Test
  void should_fail_if_actual_is_not_positive_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ZERO).usingComparator(ABS_VALUE_COMPARATOR).isPositive());
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(ZERO, ZERO, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
