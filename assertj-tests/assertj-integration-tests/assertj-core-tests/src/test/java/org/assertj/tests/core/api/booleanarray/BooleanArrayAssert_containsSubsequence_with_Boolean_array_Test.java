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
package org.assertj.tests.core.api.booleanarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContainSubsequence.shouldContainSubsequence;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.testkit.BooleanArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.junit.jupiter.api.Test;

/// @author Stefano Cordio
class BooleanArrayAssert_containsSubsequence_with_Boolean_array_Test {

  private static final boolean[] ACTUAL = { true, false, false, true };

  @Test
  void should_fail_if_values_is_null() {
    // GIVEN
    Boolean[] subsequence = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsSubsequence(subsequence));
    // THEN
    then(exception).hasMessage(shouldNotBeNull("subsequence").create());
  }

  @Test
  void should_pass_if_actual_contains_subsequence() {
    assertThat(ACTUAL).containsSubsequence(new Boolean[] { true, true });
  }

  @Test
  void should_fail_if_actual_does_not_contain_subsequence() {
    // GIVEN
    boolean[] actual = arrayOf(false, false);
    Boolean[] subsequence = { true };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsSubsequence(subsequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSubsequence(actual, arrayOf(true), 0,
                                                             StandardComparisonStrategy.instance()).create());
  }

}
