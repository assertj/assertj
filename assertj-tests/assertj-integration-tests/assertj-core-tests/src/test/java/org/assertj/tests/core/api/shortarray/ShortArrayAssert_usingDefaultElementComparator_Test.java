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
package org.assertj.tests.core.api.shortarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContain.shouldContain;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.testkit.ShortArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Set;

import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Mikhail Mazursky
class ShortArrayAssert_usingDefaultElementComparator_Test {

  @Test
  void should_use_default_comparison_to_compare_elements_after_reverting_to_default_element_comparator() {
    assertThat(arrayOf(6, 8)).usingElementComparator(alwaysEqual())
                             .usingDefaultElementComparator()
                             .contains((short) 8)
                             .doesNotContain((short) 10);
  }

  @Test
  void should_fail_if_actual_does_not_contain_value_after_reverting_to_default_element_comparator() {
    // GIVEN
    short[] actual = arrayOf(6, 8);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(alwaysEqual())
                                                                      .usingDefaultElementComparator()
                                                                      .contains((short) 10));
    // THEN
    then(assertionError).hasMessage(shouldContain(actual, arrayOf(10), Set.of((short) 10)).create());
  }

}
