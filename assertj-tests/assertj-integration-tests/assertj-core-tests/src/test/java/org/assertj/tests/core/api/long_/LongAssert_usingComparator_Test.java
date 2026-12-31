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
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class LongAssert_usingComparator_Test {

  private static final AbsValueComparator<Long> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_use_given_comparator_for_object_equality_assertions() {
    assertThat(8L).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo(Long.valueOf(-8L));
  }

  @Test
  void should_use_given_comparator_for_int_equality_assertions() {
    assertThat(8L).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo(-8L);
  }

  @Test
  void should_use_given_comparator_for_comparison_assertions() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-6L).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .isGreaterThan(6L));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-6L, 6L,
                                                    new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR)).create());
  }

  @Test
  void should_use_given_comparator_description_in_error_message() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-6L).usingComparator(ABS_VALUE_COMPARATOR,
                                                                                    "absolute value comparator")
                                                                   .isGreaterThan(6L));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-6L, 6L,
                                                    new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR,
                                                                                          "absolute value comparator")).create());
  }

}
