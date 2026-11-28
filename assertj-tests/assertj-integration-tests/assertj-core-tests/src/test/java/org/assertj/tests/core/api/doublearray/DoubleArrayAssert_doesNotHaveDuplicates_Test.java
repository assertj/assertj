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
package org.assertj.tests.core.api.doublearray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.withPrecision;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotHaveDuplicates.shouldNotHaveDuplicates;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.DoubleArrays.arrayOf;
import static org.assertj.tests.core.testkit.DoubleArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class DoubleArrayAssert_doesNotHaveDuplicates_Test {

  private static final double[] ACTUAL = arrayOf(6.0, 8.0, 10.0);
  private static final AbsValueComparator<Double> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_actual_does_not_have_duplicates() {
    assertThat(ACTUAL).doesNotHaveDuplicates();
  }

  @Test
  void should_pass_if_actual_is_empty() {
    assertThat(emptyArray()).doesNotHaveDuplicates();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    double[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotHaveDuplicates());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_contains_duplicates() {
    // GIVEN
    double[] actual = arrayOf(6d, 8d, 6d, 8d);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotHaveDuplicates());
    // THEN
    then(assertionError).hasMessage(shouldNotHaveDuplicates(actual, newLinkedHashSet(6d, 8d)).create());
  }

  @Test
  void should_pass_if_actual_does_not_have_duplicates_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).doesNotHaveDuplicates();
  }

  @Test
  void should_pass_if_actual_is_empty_whatever_custom_comparison_strategy_is() {
    assertThat(emptyArray()).usingElementComparator(ABS_VALUE_COMPARATOR).doesNotHaveDuplicates();
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    double[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .doesNotHaveDuplicates());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_contains_duplicates_according_to_custom_comparison_strategy() {
    // GIVEN
    double[] actual = arrayOf(6d, -8d, 6d, -8d);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .doesNotHaveDuplicates());
    // THEN
    then(assertionError).hasMessage(shouldNotHaveDuplicates(actual, newLinkedHashSet(6d, -8d),
                                                            ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_pass_with_precision_specified_as_last_argument() {
    // GIVEN
    double[] actual = arrayOf(1.0, 1.2);
    // WHEN/THEN
    then(actual).doesNotHaveDuplicates(withPrecision(0.1));
  }

  @Test
  void should_pass_with_precision_specified_in_comparator() {
    // GIVEN
    double[] actual = arrayOf(1.0, 1.05);
    // WHEN/THEN
    then(actual).usingComparatorWithPrecision(0.01)
                .doesNotHaveDuplicates();
  }

}
