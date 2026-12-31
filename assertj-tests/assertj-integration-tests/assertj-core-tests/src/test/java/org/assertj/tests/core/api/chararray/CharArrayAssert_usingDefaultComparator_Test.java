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
package org.assertj.tests.core.api.chararray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.testkit.CharArrays.arrayOf;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Mikhail Mazursky
class CharArrayAssert_usingDefaultComparator_Test {

  @Test
  void should_use_default_comparison_to_compare_actual_after_reverting_to_default_comparator() {
    assertThat(arrayOf('a', 'b')).usingComparator(alwaysEqual())
                                 .usingDefaultComparator()
                                 .isEqualTo(arrayOf('a', 'b'));
  }

  @Test
  void should_fail_if_actual_is_not_equal_to_expected_after_reverting_to_default_comparator() {
    // GIVEN
    char[] actual = arrayOf('a', 'b');
    char[] expected = arrayOf('c');
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(alwaysEqual())
                                                                      .usingDefaultComparator()
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), actual, expected));
  }

}
