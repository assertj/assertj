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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotContain.shouldNotContain;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsEmpty;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.ByteArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.assertj.tests.core.testkit.ByteArrays;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class ByteArrayAssert_doesNotContain_Test {

  private static final byte[] ACTUAL = arrayOf(6, 8, 10);
  private static final AbsValueComparator<Byte> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final ComparatorBasedComparisonStrategy ABS_VALUE_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR);

  @Test
  void should_pass_if_actual_does_not_contain_given_values() {
    assertThat(ACTUAL).doesNotContain(arrayOf(12));
  }

  @Test
  void should_pass_if_actual_does_not_contain_given_values_even_if_duplicated() {
    assertThat(ACTUAL).doesNotContain(arrayOf(12, 12, 20));
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_empty() {
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(ACTUAL).doesNotContain(ByteArrays.emptyArray()));
    // THEN
    then(exception).hasMessage(valuesToLookForIsEmpty());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null() {
    // GIVEN
    byte[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).doesNotContain(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    byte[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotContain(arrayOf(8)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_contains_given_values() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).doesNotContain(arrayOf(6, 8, 20)));
    // THEN
    then(assertionError).hasMessage(shouldNotContain(ACTUAL, arrayOf(6, 8, 20), newLinkedHashSet((byte) 6, (byte) 8)).create());
  }

  @Test
  void should_pass_if_actual_does_not_contain_given_values_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).doesNotContain(arrayOf(12));
  }

  @Test
  void should_pass_if_actual_does_not_contain_given_values_even_if_duplicated_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR).doesNotContain(arrayOf(12, 12, 20));
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_empty_whatever_custom_comparison_strategy_is() {
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                          .doesNotContain(ByteArrays.emptyArray()));
    // THEN
    then(exception).hasMessage(valuesToLookForIsEmpty());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    byte[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .doesNotContain(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    byte[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .doesNotContain(arrayOf(-8)));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_contains_given_values_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .doesNotContain(arrayOf(6, -8, 20)));
    // THEN
    then(assertionError).hasMessage(shouldNotContain(ACTUAL, arrayOf(6, -8, 20), newLinkedHashSet((byte) 6, (byte) -8),
                                                     ABS_VALUE_COMPARISON_STRATEGY).create());
  }

}
