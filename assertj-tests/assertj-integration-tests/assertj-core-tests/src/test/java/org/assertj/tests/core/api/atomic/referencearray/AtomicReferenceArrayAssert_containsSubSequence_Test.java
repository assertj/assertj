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
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContainSubsequence.actualDoesNotHaveEnoughElementsToContainSubsequence;
import static org.assertj.core.error.ShouldContainSubsequence.shouldContainSubsequence;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.testkit.ObjectArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicReferenceArray;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_containsSubSequence_Test {

  private static final Object[] ELEMENTS = arrayOf("Luke", "Yoda", "Leia");
  private static final AtomicReferenceArray<Object> ACTUAL = new AtomicReferenceArray<>(ELEMENTS);
  private static final Comparator<Object> CASE_INSENSITIVE_COMPARATOR = comparing(Object::toString,
                                                                                  CaseInsensitiveStringComparator.INSTANCE);

  @Test
  void should_pass_if_actual_contains_given_subsequence() {
    assertThat(ACTUAL).containsSubsequence("Luke", "Leia");
  }

  @Test
  void should_pass_if_actual_and_subsequence_are_equal() {
    assertThat(ACTUAL).containsSubsequence("Luke", "Yoda", "Leia");
  }

  @Test
  void should_pass_if_actual_and_subsequence_are_empty() {
    assertThat(new AtomicReferenceArray<>(emptyArray())).containsSubsequence(emptyArray());
  }

  @Test
  void should_fail_if_subsequence_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsSubsequence(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ELEMENTS).create());
  }

  @Test
  void should_throw_error_if_subsequence_is_null() {
    // GIVEN
    Object[] subsequence = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsSubsequence(subsequence));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsSubsequence("Luke"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_subsequence_is_bigger_than_actual() {
    // GIVEN
    Object[] subsequence = arrayOf("Luke", "Yoda", "Leia", "Han");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsSubsequence(subsequence));
    // THEN
    then(assertionError).hasMessage(actualDoesNotHaveEnoughElementsToContainSubsequence(ELEMENTS, subsequence).create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_whole_subsequence() {
    // GIVEN
    Object[] subsequence = arrayOf("Yoda", "Luke");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsSubsequence(subsequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSubsequence(ELEMENTS, subsequence, 1,
                                                             StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_pass_if_actual_contains_given_subsequence_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                      .containsSubsequence("LUKE", "leia");
  }

  @Test
  void should_fail_if_actual_does_not_contain_whole_subsequence_according_to_custom_comparison_strategy() {
    // GIVEN
    Object[] subsequence = arrayOf("YODA", "luke");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .containsSubsequence(subsequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSubsequence(ELEMENTS, subsequence, 1,
                                                             new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR)).create());
  }

}
