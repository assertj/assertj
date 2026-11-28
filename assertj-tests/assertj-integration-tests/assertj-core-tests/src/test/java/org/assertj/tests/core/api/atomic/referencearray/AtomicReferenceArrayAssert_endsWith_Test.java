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
package org.assertj.tests.core.api.atomic.referencearray;

import static java.util.Comparator.comparing;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldEndWith.shouldEndWith;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicReferenceArray;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_endsWith_Test {

  private static final Object[] ELEMENTS = arrayOf("Luke", "Yoda", "Leia");
  private static final AtomicReferenceArray<Object> ACTUAL = new AtomicReferenceArray<>(ELEMENTS);
  private static final Comparator<Object> CASE_INSENSITIVE_COMPARATOR = comparing(Object::toString,
                                                                                  CaseInsensitiveStringComparator.INSTANCE);

  @Test
  void should_pass_if_actual_ends_with_given_sequence() {
    assertThat(ACTUAL).endsWith("Yoda", "Leia");
  }

  @Test
  void should_pass_if_actual_and_sequence_are_equal() {
    assertThat(ACTUAL).endsWith("Luke", "Yoda", "Leia");
  }

  @Test
  void should_pass_if_actual_ends_with_given_sequence_passed_as_array() {
    assertThat(ACTUAL).endsWith(arrayOf("Yoda", "Leia"));
  }

  @Test
  void should_throw_error_if_sequence_is_null() {
    // GIVEN
    Object[] sequence = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).endsWith(sequence));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).endsWith("Leia"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_end_with_sequence() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).endsWith("Luke", "Yoda"));
    // THEN
    then(assertionError).hasMessage(shouldEndWith(ELEMENTS, arrayOf("Luke", "Yoda"),
                                                  StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_fail_if_sequence_is_bigger_than_actual() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).endsWith("Han", "Luke", "Yoda", "Leia"));
    // THEN
    then(assertionError).hasMessage(shouldEndWith(ELEMENTS, arrayOf("Han", "Luke", "Yoda", "Leia"),
                                                  StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_pass_if_actual_ends_with_given_sequence_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                      .endsWith("YODA", "leia");
  }

  @Test
  void should_fail_if_actual_does_not_end_with_sequence_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .endsWith("LUKE", "yoda"));
    // THEN
    then(assertionError).hasMessage(shouldEndWith(ELEMENTS, arrayOf("LUKE", "yoda"),
                                                  new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR)).create());
  }

}
