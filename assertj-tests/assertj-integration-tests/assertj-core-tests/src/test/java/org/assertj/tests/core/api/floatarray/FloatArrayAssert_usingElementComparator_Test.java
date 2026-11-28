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
package org.assertj.tests.core.api.floatarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContain.shouldContain;
import static org.assertj.tests.core.testkit.FloatArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Set;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Mikhail Mazursky
class FloatArrayAssert_usingElementComparator_Test {

  private static final AbsValueComparator<Float> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_use_given_comparator_to_compare_elements() {
    assertThat(arrayOf(6.0f, 8.0f)).usingElementComparator(ABS_VALUE_COMPARATOR)
                                   .contains(-8.0f)
                                   .containsExactly(-6.0f, 8.0f);
  }

  @Test
  void should_fail_if_actual_does_not_contain_value_according_to_given_comparator() {
    // GIVEN
    float[] actual = arrayOf(6.0f, 8.0f);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .contains(-10.0f));
    // THEN
    then(assertionError).hasMessage(shouldContain(actual, arrayOf(-10.0f), Set.of(-10.0f),
                                                  new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR)).create());
  }

  @Test
  void should_not_change_actual_comparison() {
    // GIVEN
    float[] actual = arrayOf(6.0f, 8.0f);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(ABS_VALUE_COMPARATOR)
                                                                      .isEqualTo(arrayOf(-6.0f, -8.0f)));
    // THEN
    then(assertionError).hasMessageContaining("[-6.0f, -8.0f]");
  }

}
