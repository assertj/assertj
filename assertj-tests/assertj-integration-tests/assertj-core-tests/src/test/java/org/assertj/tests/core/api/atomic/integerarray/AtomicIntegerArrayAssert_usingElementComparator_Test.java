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
package org.assertj.tests.core.api.atomic.integerarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContain.shouldContain;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.testkit.IntArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Set;
import java.util.concurrent.atomic.AtomicIntegerArray;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class AtomicIntegerArrayAssert_usingElementComparator_Test {

  private static final AbsValueComparator<Integer> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_honor_the_given_element_comparator() {
    assertThat(new AtomicIntegerArray(arrayOf(1, 2, 3, 4))).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                           .containsExactly(-1, 2, 3, -4);
  }

  @Test
  void should_fail_if_actual_does_not_contain_value_according_to_given_comparator() {
    // GIVEN
    int[] actualValues = arrayOf(6, 8);
    var actual = new AtomicIntegerArray(actualValues);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .contains(-10));
    // THEN
    then(assertionError).hasMessage(shouldContain(actualValues, arrayOf(-10), Set.of(-10),
                                                  new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR)).create());
  }

  @Test
  void should_not_change_actual_comparison() {
    // GIVEN
    var actual = new AtomicIntegerArray(arrayOf(6, 8));
    var expected = new AtomicIntegerArray(arrayOf(10));
    // WHEN/THEN
    then(actual).usingComparator(alwaysEqual())
                .usingElementComparator(ABS_VALUE_COMPARATOR)
                .isEqualTo(expected);
  }

}
