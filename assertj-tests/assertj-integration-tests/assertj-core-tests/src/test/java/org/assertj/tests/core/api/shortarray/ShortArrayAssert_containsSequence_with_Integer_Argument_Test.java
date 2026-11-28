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
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContainSequence.shouldContainSequence;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.tests.core.testkit.ShortArrays.arrayOf;
import static org.assertj.tests.core.testkit.ShortArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author Dan Avila
class ShortArrayAssert_containsSequence_with_Integer_Argument_Test {

  @Test
  void should_pass_if_actual_contains_sequence() {
    assertThat(arrayOf(1, 2, 3)).containsSequence(1, 2);
  }

  @Test
  void should_throw_error_if_sequence_is_null() {
    // GIVEN
    int[] sequence = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(emptyArray()).containsSequence(sequence));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_sequence() {
    // GIVEN
    short[] actual = arrayOf(1, 2, 3);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsSequence(1, 3));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(actual, arrayOf(1, 3)).create());
  }

}
