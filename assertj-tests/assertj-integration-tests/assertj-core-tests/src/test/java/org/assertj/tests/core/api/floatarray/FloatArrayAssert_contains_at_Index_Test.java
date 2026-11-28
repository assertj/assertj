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
package org.assertj.tests.core.api.floatarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.assertj.core.api.Assertions.withPrecision;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.Index.atIndex;
import static org.assertj.core.error.ShouldContainAtIndex.shouldContainAtIndex;
import static org.assertj.core.error.ShouldNotBeEmpty.shouldNotBeEmpty;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.testkit.FloatArrays.arrayOf;
import static org.assertj.tests.core.testkit.FloatArrays.emptyArray;
import static org.assertj.tests.core.testkit.TestData.someIndex;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class FloatArrayAssert_contains_at_Index_Test {

  private static final float[] ACTUAL = { 6.0f, 8.0f, 10.0f };
  private static final AbsValueComparator<Float> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    float[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).contains(8.0f, someIndex()));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_actual_is_empty() {
    // GIVEN
    float[] actual = emptyArray();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).contains(8.0f, someIndex()));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEmpty().create());
  }

  @Test
  void should_throw_error_if_Index_is_null() {
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).contains(8.0f, null));
    // THEN
    then(exception).hasMessage("Index should not be null");
  }

  @Test
  void should_throw_error_if_Index_is_out_of_bounds() {
    // WHEN
    var exception = catchThrowableOfType(IndexOutOfBoundsException.class,
                                         () -> assertThat(ACTUAL).contains(8.0f, atIndex(6)));
    // THEN
    then(exception).hasMessageContaining("Index should be between <0> and <2> (inclusive) but was:%n <6>".formatted());
  }

  @Test
  void should_fail_if_actual_does_not_contain_value_at_index() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).contains(6.0f, atIndex(1)));
    // THEN
    then(assertionError).hasMessage(shouldContainAtIndex(ACTUAL, 6.0f, atIndex(1), 8.0f).create());
  }

  @Test
  void should_pass_if_actual_contains_value_at_index() {
    assertThat(ACTUAL).contains(8.0f, atIndex(1));
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    float[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .contains(-8.0f, someIndex()));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_actual_is_empty_whatever_custom_comparison_strategy_is() {
    // GIVEN
    float[] actual = emptyArray();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .contains(-8.0f, someIndex()));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEmpty().create());
  }

  @Test
  void should_throw_error_if_Index_is_null_whatever_custom_comparison_strategy_is() {
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .contains(-8.0f, null));
    // THEN
    then(exception).hasMessage("Index should not be null");
  }

  @Test
  void should_throw_error_if_Index_is_out_of_bounds_whatever_custom_comparison_strategy_is() {
    // WHEN
    var exception = catchThrowableOfType(IndexOutOfBoundsException.class,
                                         () -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                 .contains(-8.0f, atIndex(6)));
    // THEN
    then(exception).hasMessageContaining("Index should be between <0> and <2> (inclusive) but was:%n <6>".formatted());
  }

  @Test
  void should_fail_if_actual_does_not_contain_value_at_index_according_to_custom_comparison_strategy() {
    // GIVEN
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .contains(6.0f, atIndex(1)));
    // THEN
    then(assertionError).hasMessage(shouldContainAtIndex(ACTUAL, 6.0f, atIndex(1), 8.0f, comparisonStrategy).create());
  }

  @Test
  void should_pass_if_actual_contains_value_at_index_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).contains(-8.0f, atIndex(1));
  }

  @Test
  void should_pass_with_precision_specified_as_last_argument() {
    // GIVEN
    float[] actual = arrayOf(1.0f, 2.0f);
    // WHEN/THEN
    then(actual).contains(1.0f, atIndex(0), withPrecision(0.1f));
  }

  @Test
  void should_pass_with_precision_specified_in_comparator() {
    // GIVEN
    float[] actual = arrayOf(1.0f, 2.0f);
    // WHEN/THEN
    then(actual).usingComparatorWithPrecision(0.1f)
                .contains(2.05f, atIndex(1));
  }

}
