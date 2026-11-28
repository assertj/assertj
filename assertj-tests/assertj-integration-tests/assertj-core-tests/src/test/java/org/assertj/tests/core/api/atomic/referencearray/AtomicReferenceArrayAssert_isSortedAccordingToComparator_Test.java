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
import static org.assertj.core.error.ShouldBeSorted.shouldBeSortedAccordingToGivenComparator;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.testkit.ObjectArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicReferenceArray;

import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_isSortedAccordingToComparator_Test {

  private static final Comparator<Object> DESCENDING_LENGTH_COMPARATOR = comparing(value -> -value.toString().length());

  @Test
  void should_pass_if_actual_is_sorted_according_to_given_comparator() {
    assertThat(new AtomicReferenceArray<>(arrayOf("Obiwan", "Luke", "Yoda",
                                                  "Han"))).isSortedAccordingTo(DESCENDING_LENGTH_COMPARATOR);
  }

  @Test
  void should_pass_if_actual_is_sorted_according_to_always_equal_comparator() {
    assertThat(new AtomicReferenceArray<>(arrayOf("Luke", "Han", "Obiwan"))).isSortedAccordingTo(alwaysEqual());
  }

  @Test
  void should_pass_if_actual_is_empty_whatever_given_comparator_is() {
    assertThat(new AtomicReferenceArray<>(emptyArray())).isSortedAccordingTo(DESCENDING_LENGTH_COMPARATOR);
  }

  @Test
  void should_pass_if_actual_contains_only_one_element() {
    assertThat(new AtomicReferenceArray<>(arrayOf("Luke"))).isSortedAccordingTo(DESCENDING_LENGTH_COMPARATOR);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSortedAccordingTo(DESCENDING_LENGTH_COMPARATOR));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_throw_error_if_comparator_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = new AtomicReferenceArray<>(arrayOf("Luke"));
    Comparator<Object> comparator = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(actual).isSortedAccordingTo(comparator));
    // THEN
    then(exception).hasMessage("The given comparator should not be null");
  }

  @Test
  void should_fail_if_actual_is_not_sorted_according_to_given_comparator() {
    // GIVEN
    Object[] elements = arrayOf("Obiwan", "Han", "Luke");
    AtomicReferenceArray<Object> actual = new AtomicReferenceArray<>(elements);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSortedAccordingTo(DESCENDING_LENGTH_COMPARATOR));
    // THEN
    then(assertionError).hasMessage(shouldBeSortedAccordingToGivenComparator(1, elements,
                                                                             DESCENDING_LENGTH_COMPARATOR).create());
  }

}
