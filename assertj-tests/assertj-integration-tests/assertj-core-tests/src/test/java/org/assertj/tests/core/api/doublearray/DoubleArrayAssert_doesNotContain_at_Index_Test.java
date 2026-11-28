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
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.withPrecision;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.Index.atIndex;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.error.ShouldNotContainAtIndex.shouldNotContainAtIndex;
import static org.assertj.tests.core.testkit.DoubleArrays.arrayOf;
import static org.assertj.tests.core.testkit.DoubleArrays.emptyArray;
import static org.assertj.tests.core.testkit.TestData.someIndex;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class DoubleArrayAssert_doesNotContain_at_Index_Test {

  private static final double[] ACTUAL = { 6.0, 8.0, 10.0 };
  private static final AbsValueComparator<Double> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    double[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotContain(8.0, someIndex()));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_pass_if_actual_does_not_contain_value_at_Index() {
    assertThat(ACTUAL).doesNotContain(6.0, atIndex(1));
  }

  @Test
  void should_pass_if_actual_is_empty() {
    assertThat(emptyArray()).doesNotContain(8.0, someIndex());
  }

  @Test
  void should_throw_error_if_Index_is_null() {
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).doesNotContain(8.0, null));
    // THEN
    then(exception).hasMessage("Index should not be null");
  }

  @Test
  void should_pass_if_Index_is_out_of_bounds() {
    assertThat(ACTUAL).doesNotContain(8.0, atIndex(6));
  }

  @Test
  void should_fail_if_actual_contains_value_at_index() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).doesNotContain(6.0, atIndex(0)));
    // THEN
    then(assertionError).hasMessage(shouldNotContainAtIndex(ACTUAL, 6.0, atIndex(0)).create());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    double[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .doesNotContain(-8.0, someIndex()));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_pass_if_actual_does_not_contain_value_at_Index_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).doesNotContain(6.0, atIndex(1));
  }

  @Test
  void should_pass_if_actual_is_empty_whatever_custom_comparison_strategy_is() {
    assertThat(emptyArray()).usingElementComparator(ABS_VALUE_COMPARATOR).doesNotContain(-8.0, someIndex());
  }

  @Test
  void should_throw_error_if_Index_is_null_whatever_custom_comparison_strategy_is() {
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .doesNotContain(-8.0, null));
    // THEN
    then(exception).hasMessage("Index should not be null");
  }

  @Test
  void should_pass_if_Index_is_out_of_bounds_whatever_custom_comparison_strategy_is() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).doesNotContain(-8.0, atIndex(6));
  }

  @Test
  void should_fail_if_actual_contains_value_at_index_according_to_custom_comparison_strategy() {
    // GIVEN
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .doesNotContain(-6.0, atIndex(0)));
    // THEN
    then(assertionError).hasMessage(shouldNotContainAtIndex(ACTUAL, -6.0, atIndex(0), comparisonStrategy).create());
  }

  @Test
  void should_pass_with_precision_specified_as_last_argument() {
    // GIVEN
    double[] actual = arrayOf(1.0, 2.0);
    // WHEN/THEN
    then(actual).doesNotContain(1.01, atIndex(0), withPrecision(0.0001));
  }

  @Test
  void should_pass_with_precision_specified_in_comparator() {
    // GIVEN
    double[] actual = arrayOf(1.0, 2.0);
    // WHEN/THEN
    then(actual).usingComparatorWithPrecision(0.1)
                .doesNotContain(2.2, atIndex(1));
  }

}
