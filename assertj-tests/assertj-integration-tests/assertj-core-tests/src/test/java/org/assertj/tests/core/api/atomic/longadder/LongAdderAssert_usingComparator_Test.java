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
package org.assertj.tests.core.api.atomic.longadder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.core.error.ShouldNotContainValue.shouldNotContainValue;
import static org.assertj.tests.core.testkit.LongAdders.longAdder;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.concurrent.atomic.LongAdder;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class LongAdderAssert_usingComparator_Test {

  private static final AbsValueComparator<LongAdder> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final Comparator<LongAdder> BY_SUM = Comparator.comparingLong(LongAdder::sum);
  private static final Comparator<LongAdder> REVERSE_BY_SUM = BY_SUM.reversed();
  private static final Comparator<LongAdder> BY_ABS_VALUE = Comparator.comparingLong((LongAdder longAdder) -> Math.abs(longAdder.sum()));

  @Test
  void should_use_given_comparator_for_object_equality_assertions() {
    assertThat(longAdder(8)).usingComparator(BY_SUM).isEqualTo(longAdder(8));
  }

  @Test
  void should_use_given_number_comparator_for_value_comparison_assertions() {
    assertThat(longAdder(-8)).usingComparator(ABS_VALUE_COMPARATOR).isGreaterThan(6L);
  }

  @Test
  void should_use_given_number_comparator_description_in_error_message() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(longAdder(-6)).usingComparator(ABS_VALUE_COMPARATOR,
                                                                                              "absolute value comparator")
                                                                             .isGreaterThan(6L));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-6L, 6L, new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR,
                                                                                                   "absolute value comparator")).create());
  }

  @Test
  void should_use_given_long_adder_comparator_for_value_comparison_assertions() {
    assertThat(longAdder(4)).usingComparator(REVERSE_BY_SUM).isGreaterThan(6L);
  }

  @Test
  void should_fail_value_comparison_assertions_according_to_given_long_adder_comparator() {
    // GIVEN
    LongAdder actual = longAdder(8);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(REVERSE_BY_SUM, "reverse order")
                                                                      .isGreaterThan(2L));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(8L, 2L, new ComparatorBasedComparisonStrategy(REVERSE_BY_SUM,
                                                                                                  "reverse order")).create());
  }

  @Test
  void should_use_given_comparator_representation_in_error_message_when_it_has_no_description() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(longAdder(-6)).usingComparator(ABS_VALUE_COMPARATOR)
                                                                             .isGreaterThan(6L));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-6L, 6L,
                                                    new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR)).create());
  }

  @Test
  void should_use_given_long_adder_comparator_for_has_value() {
    assertThat(longAdder(-8)).usingComparator(BY_ABS_VALUE).hasValue(8L);
  }

  @Test
  void should_use_given_long_adder_comparator_for_does_not_have_value() {
    // GIVEN
    LongAdder actual = longAdder(-8);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(BY_ABS_VALUE).doesNotHaveValue(8L));
    // THEN
    then(assertionError).hasMessage(shouldNotContainValue(actual, 8L).create());
  }

}
