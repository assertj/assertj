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
package org.assertj.tests.core.api.atomic.integer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.core.error.ShouldNotContainValue.shouldNotContainValue;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicInteger;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class AtomicIntegerAssert_usingComparator_Test {

  private static final AbsValueComparator<AtomicInteger> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final Comparator<AtomicInteger> BY_VALUE = Comparator.comparingInt(AtomicInteger::get);
  private static final Comparator<AtomicInteger> REVERSE_BY_VALUE = BY_VALUE.reversed();
  private static final Comparator<AtomicInteger> BY_ABS_VALUE = Comparator.comparingInt((AtomicInteger atomicInteger) -> Math.abs(atomicInteger.get()));

  @Test
  void should_use_given_comparator_for_object_equality_assertions() {
    assertThat(new AtomicInteger(8)).usingComparator(BY_VALUE).isEqualTo(new AtomicInteger(8));
  }

  @Test
  void should_use_given_number_comparator_for_value_comparison_assertions() {
    assertThat(new AtomicInteger(-8)).usingComparator(ABS_VALUE_COMPARATOR).hasValueGreaterThan(6);
  }

  @Test
  void should_use_given_number_comparator_description_in_error_message() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new AtomicInteger(-6)).usingComparator(ABS_VALUE_COMPARATOR,
                                                                                                      "absolute value comparator")
                                                                                     .hasValueGreaterThan(6));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-6, 6, new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR,
                                                                                                 "absolute value comparator")).create());
  }

  @Test
  void should_use_given_atomic_integer_comparator_for_value_comparison_assertions() {
    assertThat(new AtomicInteger(4)).usingComparator(REVERSE_BY_VALUE).hasValueGreaterThan(6);
  }

  @Test
  void should_fail_value_comparison_assertions_according_to_given_atomic_integer_comparator() {
    // GIVEN
    AtomicInteger actual = new AtomicInteger(8);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(REVERSE_BY_VALUE, "reverse order")
                                                                      .hasValueGreaterThan(2));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(8, 2, new ComparatorBasedComparisonStrategy(REVERSE_BY_VALUE,
                                                                                                "reverse order")).create());
  }

  @Test
  void should_use_given_comparator_representation_in_error_message_when_it_has_no_description() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new AtomicInteger(-6)).usingComparator(ABS_VALUE_COMPARATOR)
                                                                                     .hasValueGreaterThan(6));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-6, 6, new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR)).create());
  }

  @Test
  void should_use_given_atomic_integer_comparator_for_has_value() {
    assertThat(new AtomicInteger(-8)).usingComparator(BY_ABS_VALUE).hasValue(8);
  }

  @Test
  void should_use_given_atomic_integer_comparator_for_does_not_have_value() {
    // GIVEN
    AtomicInteger actual = new AtomicInteger(-8);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(BY_ABS_VALUE).doesNotHaveValue(8));
    // THEN
    then(assertionError).hasMessage(shouldNotContainValue(actual, 8).create());
  }

}
