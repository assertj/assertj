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
package org.assertj.tests.core.api.integer_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeLess.shouldBeLess;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
class IntegerAssert_isLessThan_int_Test {

  private static final AbsValueComparator<Integer> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_actual_is_less_than_other() {
    assertThat(6).isLessThan(8);
  }

  @Test
  void should_pass_if_actual_is_less_than_other_according_to_custom_comparison_strategy() {
    assertThat(6).usingComparator(ABS_VALUE_COMPARATOR).isLessThan(-8);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Integer actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isLessThan(8));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6).isLessThan(6));
    // THEN
    then(assertionError).hasMessage(shouldBeLess(6, 6).create());
  }

  @Test
  void should_fail_if_actual_is_greater_than_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(8).isLessThan(6));
    // THEN
    then(assertionError).hasMessage(shouldBeLess(8, 6).create());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Integer actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isLessThan(8));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(6).usingComparator(ABS_VALUE_COMPARATOR)
                                                                 .isLessThan(-6));
    // THEN
    then(assertionError).hasMessage(shouldBeLess(6, -6, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_greater_than_other_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-8).usingComparator(ABS_VALUE_COMPARATOR)
                                                                  .isLessThan(6));
    // THEN
    then(assertionError).hasMessage(shouldBeLess(-8, 6, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
