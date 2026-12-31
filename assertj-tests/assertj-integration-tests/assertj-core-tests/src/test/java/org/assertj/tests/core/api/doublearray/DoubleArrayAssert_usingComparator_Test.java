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
package org.assertj.tests.core.api.doublearray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.testkit.DoubleArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;

import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Mikhail Mazursky
class DoubleArrayAssert_usingComparator_Test {

  private static final Comparator<double[]> NEVER_EQUAL = (array1, array2) -> 1;

  @Test
  void should_use_given_comparator_to_compare_actual() {
    assertThat(arrayOf(6.0, 8.0)).usingComparator(alwaysEqual())
                                 .isEqualTo(arrayOf(10.0));
  }

  @Test
  void should_fail_if_actual_is_not_equal_to_expected_according_to_given_comparator() {
    // GIVEN
    double[] actual = arrayOf(6.0, 8.0);
    double[] expected = arrayOf(6.0, 8.0);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(NEVER_EQUAL)
                                                                      .isEqualTo(expected));
    // THEN
    // arrays have the same content, the comparator made the assertion fail
    then(assertionError).hasMessageContaining("[6.0, 8.0]");
  }

  @Test
  void should_not_change_element_comparison() {
    assertThat(arrayOf(6.0, 8.0)).usingComparator(alwaysEqual())
                                 .contains(8.0)
                                 .doesNotContain(10.0);
  }

}
