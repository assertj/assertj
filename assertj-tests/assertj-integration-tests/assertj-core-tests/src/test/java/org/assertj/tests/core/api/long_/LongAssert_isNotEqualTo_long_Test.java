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
package org.assertj.tests.core.api.long_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class LongAssert_isNotEqualTo_long_Test {

  private static final AbsValueComparator<Long> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_longs_are_not_equal() {
    assertThat(8L).isNotEqualTo(6L);
  }

  @Test
  void should_pass_if_longs_are_not_equal_according_to_custom_comparison_strategy() {
    assertThat(8L).usingComparator(ABS_VALUE_COMPARATOR).isNotEqualTo(6L);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Long actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualTo(8L));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_longs_are_equal() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6L).isNotEqualTo(6L));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(6L, 6L).create());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Long actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isNotEqualTo(8L));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_longs_are_equal_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-6L).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isNotEqualTo(6L));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(-6L, 6L, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
