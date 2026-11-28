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
import static org.assertj.core.error.ShouldBeSubsetOf.shouldBeSubsetOf;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Lists.newArrayList;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.testkit.ObjectArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReferenceArray;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_isSubsetOf_Test {

  private static final Object[] ELEMENTS = arrayOf("Luke", "Yoda", "Leia");
  private static final AtomicReferenceArray<Object> ACTUAL = new AtomicReferenceArray<>(ELEMENTS);
  private static final Comparator<Object> CASE_INSENSITIVE_COMPARATOR = comparing(Object::toString,
                                                                                  CaseInsensitiveStringComparator.INSTANCE);

  @Test
  void should_pass_if_actual_is_subset_of_given_values() {
    assertThat(ACTUAL).isSubsetOf(List.of("Han", "Leia", "Yoda", "Luke"));
  }

  @Test
  void should_pass_if_actual_has_the_same_elements_as_given_values() {
    assertThat(ACTUAL).isSubsetOf(List.of("Leia", "Yoda", "Luke"));
  }

  @Test
  void should_pass_if_actual_is_empty() {
    assertThat(new AtomicReferenceArray<>(emptyArray())).isSubsetOf(List.of("Luke"));
  }

  @Test
  void should_throw_error_if_given_values_are_null() {
    // GIVEN
    List<Object> values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).isSubsetOf(values));
    // THEN
    then(exception).hasMessage("The iterable to look for should not be null");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSubsetOf(List.of("Luke")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_not_subset_of_given_values() {
    // GIVEN
    List<Object> values = List.of("Luke", "Han");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).isSubsetOf(values));
    // THEN
    then(assertionError).hasMessage(shouldBeSubsetOf(ELEMENTS, values, newArrayList("Yoda", "Leia"),
                                                     StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_pass_if_actual_is_subset_of_given_values_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                      .isSubsetOf(List.of("LUKE", "yoda", "LEIA", "Han"));
  }

  @Test
  void should_fail_if_actual_is_not_subset_of_given_values_according_to_custom_comparison_strategy() {
    // GIVEN
    List<Object> values = List.of("LUKE", "Han");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .isSubsetOf(values));
    // THEN
    then(assertionError).hasMessage(shouldBeSubsetOf(ELEMENTS, values, newArrayList("Yoda", "Leia"),
                                                     new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR)).create());
  }

}
