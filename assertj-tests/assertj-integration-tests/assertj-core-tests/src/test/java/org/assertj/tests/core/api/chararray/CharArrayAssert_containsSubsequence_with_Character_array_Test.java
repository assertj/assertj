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
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContainSubsequence.shouldContainSubsequence;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.testkit.CharArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.junit.jupiter.api.Test;

/// @author Lucero Garcia
class CharArrayAssert_containsSubsequence_with_Character_array_Test {

  @Test
  void should_fail_if_values_is_null() {
    // GIVEN
    Character[] subsequence = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(arrayOf('a', 'b')).containsSubsequence(subsequence));
    // THEN
    then(exception).hasMessage(shouldNotBeNull("subsequence").create());
  }

  @Test
  void should_pass_if_actual_contains_subsequence() {
    assertThat(arrayOf('a', 'b', 'c')).containsSubsequence(new Character[] { 'a', 'c' });
  }

  @Test
  void should_fail_if_actual_does_not_contain_subsequence() {
    // GIVEN
    char[] actual = arrayOf('a', 'b', 'c');
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsSubsequence(new Character[] { 'c', 'a' }));
    // THEN
    then(assertionError).hasMessage(shouldContainSubsequence(actual, arrayOf('c', 'a'), 1,
                                                             StandardComparisonStrategy.instance()).create());
  }

}
