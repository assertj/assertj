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
package org.assertj.tests.core.api.short_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class ShortAssert_isEqualTo_short_Test {

  private static final AbsValueComparator<Short> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_shorts_are_equal() {
    assertThat((short) 8).isEqualTo((short) 8);
  }

  @Test
  void should_pass_if_shorts_are_equal_according_to_custom_comparison_strategy() {
    assertThat((short) 8).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo((short) -8);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Short actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEqualTo((short) 8));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_shorts_are_not_equal() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((short) 6).isEqualTo((short) 8));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), (short) 6, (short) 8));
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Short actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .isEqualTo((short) 8));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_shorts_are_not_equal_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((short) 6).usingComparator(ABS_VALUE_COMPARATOR)
                                                                         .isEqualTo((short) 8));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), (short) 6, (short) 8, ABS_VALUE_COMPARISON_STRATEGY));
  }

}
