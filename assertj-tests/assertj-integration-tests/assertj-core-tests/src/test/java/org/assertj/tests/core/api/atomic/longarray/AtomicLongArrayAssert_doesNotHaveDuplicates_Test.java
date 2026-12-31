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
package org.assertj.tests.core.api.atomic.longarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotHaveDuplicates.shouldNotHaveDuplicates;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.LongArrays.arrayOf;
import static org.assertj.tests.core.testkit.LongArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.AtomicLongArray;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class AtomicLongArrayAssert_doesNotHaveDuplicates_Test {

  private static final AbsValueComparator<Long> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_does_not_have_duplicates() {
    assertThat(new AtomicLongArray(arrayOf(6L, 8L))).doesNotHaveDuplicates();
  }

  @Test
  void should_pass_if_actual_is_empty() {
    assertThat(new AtomicLongArray(emptyArray())).doesNotHaveDuplicates();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicLongArray actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotHaveDuplicates());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_contains_duplicates() {
    // GIVEN
    long[] actualValues = arrayOf(6L, 8L, 6L, 8L);
    var actual = new AtomicLongArray(actualValues);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotHaveDuplicates());
    // THEN
    then(assertionError).hasMessage(shouldNotHaveDuplicates(actualValues, newLinkedHashSet(6L, 8L),
                                                            StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_pass_if_actual_does_not_have_duplicates_according_to_custom_comparison_strategy() {
    assertThat(new AtomicLongArray(arrayOf(6L, -8L))).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                     .doesNotHaveDuplicates();
  }

  @Test
  void should_fail_if_actual_contains_duplicates_according_to_custom_comparison_strategy() {
    // GIVEN
    long[] actualValues = arrayOf(6L, -8L, -6L, 8L);
    var actual = new AtomicLongArray(actualValues);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .doesNotHaveDuplicates());
    // THEN
    then(assertionError).hasMessage(shouldNotHaveDuplicates(actualValues, newLinkedHashSet(-6L, 8L),
                                                            comparisonStrategy).create());
  }

}
