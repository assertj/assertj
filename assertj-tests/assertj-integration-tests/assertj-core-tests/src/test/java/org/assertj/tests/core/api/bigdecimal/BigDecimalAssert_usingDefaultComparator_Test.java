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
import static org.assertj.core.error.ShouldBeGreaterOrEqual.shouldBeGreaterOrEqual;
import static org.assertj.core.util.BigDecimalComparator.BIG_DECIMAL_COMPARATOR;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import java.math.BigDecimal;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Mikhail Mazursky
class BigDecimalAssert_usingDefaultComparator_Test {

  private static final AbsValueComparator<BigDecimal> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_revert_to_default_comparator_for_comparison_assertions() {
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR)
                   .usingDefaultComparator()
                   .isGreaterThan(TEN.negate());
  }

  @Test
  void should_revert_to_default_comparator_for_number_assertions() {
    assertThat(ONE.negate()).usingComparator(ABS_VALUE_COMPARATOR)
                            .usingDefaultComparator()
                            .isNegative()
                            .isStrictlyBetween(TEN.negate(), ZERO);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigDecimal actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .usingDefaultComparator()
                                                                      .isNegative());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_revert_to_default_comparator_for_object_equality_assertions() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(TEN).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .usingDefaultComparator()
                                                                   .isEqualTo(TEN.negate()));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), TEN, TEN.negate()));
  }

  @Test
  void should_revert_to_equals_based_equality_for_object_equality_assertions() {
    // GIVEN
    BigDecimal other = new BigDecimal("10.00");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(TEN).usingComparator(BIG_DECIMAL_COMPARATOR)
                                                                   .usingDefaultComparator()
                                                                   .isEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), TEN, other));
  }

  @Test
  void should_revert_to_default_comparator_for_string_equality_assertions() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(TEN).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .usingDefaultComparator()
                                                                   .isEqualTo("-10"));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), TEN, TEN.negate()));
  }

  @Test
  void should_fail_with_default_comparison_after_reverting_to_default_comparator() {
    // GIVEN
    BigDecimal actual = TEN.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .usingDefaultComparator()
                                                                      .isGreaterThan(ONE));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(actual, ONE).create());
  }

  @Test
  void should_fail_number_assertions_with_default_comparison_after_reverting_to_default_comparator() {
    // GIVEN
    BigDecimal actual = ONE.negate();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .usingDefaultComparator()
                                                                      .isNotNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeGreaterOrEqual(actual, ZERO).create());
  }

}
