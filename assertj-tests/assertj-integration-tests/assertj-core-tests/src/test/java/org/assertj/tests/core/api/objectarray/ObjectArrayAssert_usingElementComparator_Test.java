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
package org.assertj.tests.core.api.objectarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContain.shouldContain;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Set;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Mikhail Mazursky
class ObjectArrayAssert_usingElementComparator_Test {

  private static final CaseInsensitiveStringComparator CASE_INSENSITIVE = CaseInsensitiveStringComparator.INSTANCE;

  @Test
  void should_use_given_comparator_to_compare_elements() {
    assertThat(array("Luke", "Yoda")).usingElementComparator(CASE_INSENSITIVE)
                                     .contains("LUKE")
                                     .containsExactly("luke", "YODA");
  }

  @Test
  void should_use_given_comparator_to_compare_actual_elements_in_isEqualTo() {
    assertThat(array("Luke", "Yoda")).usingElementComparator(CASE_INSENSITIVE)
                                     .isEqualTo(array("LUKE", "yoda"));
  }

  @Test
  void should_fail_if_actual_does_not_contain_value_according_to_given_comparator() {
    // GIVEN
    String[] actual = array("Luke", "Yoda");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(CASE_INSENSITIVE)
                                                                      .contains("Leia"));
    // THEN
    then(assertionError).hasMessage(shouldContain(actual, array("Leia"), Set.of("Leia"),
                                                  new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE)).create());
  }

}
