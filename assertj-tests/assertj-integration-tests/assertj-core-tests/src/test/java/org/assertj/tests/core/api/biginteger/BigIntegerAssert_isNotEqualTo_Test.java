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
import static java.math.BigInteger.TEN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigInteger;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class BigIntegerAssert_isNotEqualTo_Test {

  private static final AbsValueComparator<BigInteger> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_big_integers_are_not_equal() {
    assertThat(ONE).isNotEqualTo(TEN);
  }

  @Test
  void should_pass_if_big_integers_are_not_equal_according_to_custom_comparison_strategy() {
    assertThat(TEN).usingComparator(ABS_VALUE_COMPARATOR).isNotEqualTo(ONE);
  }

  @Test
  void should_pass_if_actual_is_null() {
    // GIVEN
    BigInteger actual = null;
    // WHEN/THEN
    then(actual).isNotEqualTo(ONE);
  }

  @Test
  void should_fail_if_big_integers_are_equal() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isNotEqualTo(ONE));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, ONE).create());
  }

  @Test
  void should_fail_if_big_integers_are_equal_according_to_custom_comparison_strategy() {
    // GIVEN
    BigInteger other = ONE.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isNotEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(ONE, other, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
