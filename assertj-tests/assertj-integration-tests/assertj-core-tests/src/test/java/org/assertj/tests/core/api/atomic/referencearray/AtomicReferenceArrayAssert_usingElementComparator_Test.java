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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContain.shouldContain;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicReferenceArray;

import org.assertj.core.api.comparisonstrategy.AtomicReferenceArrayElementComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_usingElementComparator_Test {

  private static final Object[] ELEMENTS = arrayOf("Luke", "Yoda", "Leia");
  private static final AtomicReferenceArray<Object> ACTUAL = new AtomicReferenceArray<>(ELEMENTS);
  private static final Comparator<Object> CASE_INSENSITIVE_COMPARATOR = comparing(Object::toString,
                                                                                  CaseInsensitiveStringComparator.INSTANCE);

  @Test
  void should_use_given_comparator_to_compare_elements() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                      .contains("LUKE")
                      .containsExactly("luke", "YODA", "leia")
                      .doesNotContain("Han");
  }

  @Test
  void should_fail_if_actual_does_not_contain_value_according_to_given_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .contains("Han"));
    // THEN
    then(assertionError).hasMessage(shouldContain(ELEMENTS, arrayOf("Han"), newLinkedHashSet("Han"),
                                                  new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR)).create());
  }

  @Test
  void should_use_given_comparator_to_compare_actual_elements_with_expected_array_elements() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                      .isEqualTo(arrayOf("LUKE", "yoda", "LEIA"));
  }

  @Test
  void should_fail_if_actual_elements_are_not_equal_to_expected_array_elements_according_to_given_comparator() {
    // GIVEN
    Object[] expected = arrayOf("LUKE", "yoda", "Han");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), ACTUAL, expected,
                                                         new AtomicReferenceArrayElementComparisonStrategy<>(CASE_INSENSITIVE_COMPARATOR)));
  }

}
