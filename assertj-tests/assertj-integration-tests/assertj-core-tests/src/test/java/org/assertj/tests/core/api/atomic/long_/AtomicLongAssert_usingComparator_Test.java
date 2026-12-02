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
package org.assertj.tests.core.api.atomic.long_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicLong;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class AtomicLongAssert_usingComparator_Test {

  private static final AbsValueComparator<AtomicLong> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final Comparator<AtomicLong> BY_VALUE = Comparator.comparingLong(AtomicLong::get);

  @Test
  void should_use_given_comparator_for_object_equality_assertions() {
    assertThat(new AtomicLong(8L)).usingComparator(BY_VALUE).isEqualTo(new AtomicLong(8L));
  }

  // AbsValueComparator only relies on Number, so it also works on the long values compared by the hasValueXxx assertions
  @Test
  void should_use_given_number_comparator_for_value_comparison_assertions() {
    assertThat(new AtomicLong(-8L)).usingComparator(ABS_VALUE_COMPARATOR).hasValueGreaterThan(6L);
  }

  @Test
  void should_use_given_number_comparator_description_in_error_message() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new AtomicLong(-6L)).usingComparator(ABS_VALUE_COMPARATOR,
                                                                                                    "absolute value comparator")
                                                                                   .hasValueGreaterThan(6L));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-6L, 6L, new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR,
                                                                                                   "absolute value comparator")).create());
  }

  @Disabled("The AtomicLong comparator is applied to the Long value, hasValueGreaterThan throws a ClassCastException")
  @Test
  void should_use_given_atomic_long_comparator_for_value_comparison_assertions() {
    assertThat(new AtomicLong(8L)).usingComparator(BY_VALUE).hasValueGreaterThan(6L);
  }

  @Disabled("The AtomicLong comparator is applied to the Long value, hasValue throws a ClassCastException")
  @Test
  void should_use_given_atomic_long_comparator_for_value_equality_assertions() {
    assertThat(new AtomicLong(8L)).usingComparator(BY_VALUE).hasValue(8L);
  }

}
