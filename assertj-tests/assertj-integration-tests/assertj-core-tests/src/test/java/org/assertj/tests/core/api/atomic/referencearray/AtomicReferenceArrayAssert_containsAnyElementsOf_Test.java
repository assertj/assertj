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
import static org.assertj.core.error.ShouldContainAnyOf.shouldContainAnyOf;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Lists.list;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReferenceArray;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_containsAnyElementsOf_Test {

  private static final Object[] ELEMENTS = arrayOf("Luke", "Yoda", "Leia");
  private static final AtomicReferenceArray<Object> ACTUAL = new AtomicReferenceArray<>(ELEMENTS);
  private static final Comparator<Object> CASE_INSENSITIVE_COMPARATOR = comparing(Object::toString,
                                                                                  CaseInsensitiveStringComparator.INSTANCE);

  @Test
  void should_pass_if_actual_contains_one_of_the_given_iterable_elements() {
    assertThat(ACTUAL).containsAnyElementsOf(List.of("Han", "Yoda"));
  }

  @Test
  void should_allow_assertion_on_atomic_reference_array() {
    // GIVEN
    AtomicReferenceArray<Object> objectArray = new AtomicReferenceArray<>(arrayOf("foo", "bar"));
    AtomicReferenceArray<String> stringArray = new AtomicReferenceArray<>(array("foo", "bar"));
    // WHEN/THEN
    then(objectArray).containsAnyElementsOf(list("foo", "baz"));
    then(stringArray).containsAnyElementsOf(list("foo", "baz"));
  }

  @Test
  void should_throw_error_if_given_iterable_is_null() {
    // GIVEN
    List<Object> values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsAnyElementsOf(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsAnyElementsOf(List.of("Luke")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_any_of_the_given_iterable_elements() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsAnyElementsOf(List.of("Han", "Obiwan")));
    // THEN
    then(assertionError).hasMessage(shouldContainAnyOf(ELEMENTS, arrayOf("Han", "Obiwan"),
                                                       StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_pass_if_actual_contains_one_of_the_given_iterable_elements_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                      .containsAnyElementsOf(List.of("Han", "YODA"));
  }

  @Test
  void should_fail_if_actual_does_not_contain_any_of_the_given_iterable_elements_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .containsAnyElementsOf(List.of("HAN", "obiwan")));
    // THEN
    then(assertionError).hasMessage(shouldContainAnyOf(ELEMENTS, arrayOf("HAN", "obiwan"),
                                                       new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR)).create());
  }

}
