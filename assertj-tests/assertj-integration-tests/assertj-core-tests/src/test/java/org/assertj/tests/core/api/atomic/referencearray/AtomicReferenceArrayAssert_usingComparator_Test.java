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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicReferenceArray;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_usingComparator_Test {

  private static final Comparator<AtomicReferenceArray<Object>> NEVER_EQUAL = (array1, array2) -> 1;
  private static final AtomicReferenceArray<Object> ACTUAL = new AtomicReferenceArray<>(arrayOf("Luke", "Yoda"));

  @Test
  void should_use_given_comparator_to_compare_actual() {
    assertThat(ACTUAL).usingComparator(alwaysEqual())
                      .isEqualTo(new AtomicReferenceArray<>(arrayOf("Han")));
  }

  @Test
  void should_fail_if_actual_is_not_equal_to_expected_according_to_given_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingComparator(NEVER_EQUAL)
                                                                      .isEqualTo(ACTUAL));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), ACTUAL, ACTUAL,
                                                         new ComparatorBasedComparisonStrategy(NEVER_EQUAL)));
  }

  @Test
  void should_not_change_element_comparison() {
    assertThat(ACTUAL).usingComparator(alwaysEqual())
                      .contains("Luke")
                      .doesNotContain("Han");
  }

}
