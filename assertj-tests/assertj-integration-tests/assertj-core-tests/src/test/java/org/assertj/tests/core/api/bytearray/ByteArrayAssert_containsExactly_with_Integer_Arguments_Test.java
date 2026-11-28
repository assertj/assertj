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
package org.assertj.tests.core.api.bytearray;

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainExactly.elementsDifferAtIndex;
import static org.assertj.core.error.ShouldContainExactly.shouldContainExactly;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.Arrays.asList;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Lists.newArrayList;
import static org.assertj.tests.core.testkit.ByteArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.assertj.tests.core.testkit.ByteArrays;
import org.assertj.tests.core.testkit.IntArrays;
import org.junit.jupiter.api.Test;

class ByteArrayAssert_containsExactly_with_Integer_Arguments_Test {

  private static final byte[] ACTUAL = arrayOf(6, 8, 10);
  private static final AbsValueComparator<Byte> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void invoke_api_like_user() {
    assertThat(new byte[] { 1, 2, 3 }).containsExactly(1, 2, 3);
  }

  @Test
  void should_honor_the_given_element_comparator() {
    // GIVEN
    byte[] actual = new byte[] { 1, 2, 3, 4 };
    // WHEN/THEN
    then(actual).usingElementComparator(ABS_VALUE_COMPARATOR).containsExactly(-1, 2, 3, -4);
  }

  @Test
  void should_pass_if_actual_contains_given_values_exactly() {
    assertThat(ACTUAL).containsExactly(6, 8, 10);
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(ByteArrays.emptyArray()).containsExactly(IntArrays.emptyArray());
  }

  @Test
  void should_fail_if_actual_contains_given_values_exactly_but_in_different_order() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(6, 10, 8));
    // THEN
    then(assertionError).hasMessage(elementsDifferAtIndex((byte) 8, (byte) 10, 1).create());
  }

  @Test
  void should_fail_if_arrays_have_different_sizes() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(6, 8));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL, asList(arrayOf(6, 8)), emptyList(),
                                                         newArrayList((byte) 10)).create());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(IntArrays.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null() {
    // GIVEN
    int[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsExactly(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    byte[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactly(8));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_exactly() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(6, 8, 20));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL, asList(arrayOf(6, 8, 20)), newArrayList((byte) 20),
                                                         newArrayList((byte) 10)).create());
  }

  @Test
  void should_fail_if_actual_contains_all_given_values_but_size_differ() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(6, 8, 10, 10));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL, asList(arrayOf(6, 8, 10, 10)), newArrayList((byte) 10),
                                                         newArrayList()).create());
  }

  // ------------------------------------------------------------------------------------------------------------------
  // tests using a custom comparison strategy
  // ------------------------------------------------------------------------------------------------------------------

  @Test
  void should_pass_if_actual_contains_given_values_exactly_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).containsExactly(6, -8, 10);
  }

  @Test
  void should_fail_if_actual_contains_given_values_exactly_but_in_different_order_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactly(-6, 10, 8));
    // THEN
    then(assertionError).hasMessage(elementsDifferAtIndex((byte) 8, (byte) 10, 1, ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactly(IntArrays.emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    int[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactly(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    byte[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactly(-8));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_exactly_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactly(6, -8, 20));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL, asList(arrayOf(6, -8, 20)), newArrayList((byte) 20),
                                                         newArrayList((byte) 10), ABS_VALUE_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_contains_all_given_values_but_size_differ_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .containsExactly(6, 8, 10, 10));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(ACTUAL, asList(arrayOf(6, 8, 10, 10)), newArrayList((byte) 10),
                                                         newArrayList(), ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
