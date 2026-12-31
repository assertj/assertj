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
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class LongAssert_isGreaterThan_long_Test {

  private static final AbsValueComparator<Long> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_actual_is_greater_than_other() {
    assertThat(8L).isGreaterThan(6L);
  }

  @Test
  void should_pass_if_actual_is_greater_than_other_according_to_custom_comparison_strategy() {
    assertThat(-8L).usingComparator(ABS_VALUE_COMPARATOR).isGreaterThan(6L);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Long actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isGreaterThan(8L));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6L).isGreaterThan(6L));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(6L, 6L).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6L).isGreaterThan(8L));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(6L, 8L).create());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Long actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isGreaterThan(8L));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-6L).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isGreaterThan(6L));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-6L, 6L, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_other_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6L).usingComparator(ABS_VALUE_COMPARATOR)
                                                                  .isGreaterThan(-8L));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(6L, -8L, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
