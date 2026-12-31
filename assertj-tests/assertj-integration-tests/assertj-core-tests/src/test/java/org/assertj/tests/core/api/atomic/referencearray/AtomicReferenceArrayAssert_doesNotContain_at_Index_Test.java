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
import static org.assertj.core.data.Index.atIndex;
import static org.assertj.core.error.ShouldNotContainAtIndex.shouldNotContainAtIndex;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.testkit.ObjectArrays.emptyArray;
import static org.assertj.tests.core.testkit.TestData.someIndex;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicReferenceArray;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_doesNotContain_at_Index_Test {

  private static final Object[] ELEMENTS = arrayOf("Luke", "Yoda", "Leia");
  private static final AtomicReferenceArray<Object> ACTUAL = new AtomicReferenceArray<>(ELEMENTS);
  private static final Comparator<Object> CASE_INSENSITIVE_COMPARATOR = comparing(Object::toString,
                                                                                  CaseInsensitiveStringComparator.INSTANCE);

  @Test
  void should_pass_if_actual_does_not_contain_value_at_index() {
    assertThat(ACTUAL).doesNotContain("Luke", atIndex(1));
  }

  @Test
  void should_pass_if_actual_is_empty() {
    assertThat(new AtomicReferenceArray<>(emptyArray())).doesNotContain("Luke", someIndex());
  }

  @Test
  void should_pass_if_index_is_out_of_bounds() {
    assertThat(ACTUAL).doesNotContain("Luke", atIndex(6));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotContain("Luke", someIndex()));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_throw_error_if_Index_is_null() {
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).doesNotContain("Luke", null));
    // THEN
    then(exception).hasMessage("Index should not be null");
  }

  @Test
  void should_fail_if_actual_contains_value_at_index() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).doesNotContain("Yoda", atIndex(1)));
    // THEN
    then(assertionError).hasMessage(shouldNotContainAtIndex(ELEMENTS, "Yoda", atIndex(1),
                                                            StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_pass_if_actual_does_not_contain_value_at_index_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                      .doesNotContain("LUKE", atIndex(1));
  }

  @Test
  void should_fail_if_actual_contains_value_at_index_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .doesNotContain("YODA", atIndex(1)));
    // THEN
    then(assertionError).hasMessage(shouldNotContainAtIndex(ELEMENTS, "YODA", atIndex(1),
                                                            new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR)).create());
  }

}
