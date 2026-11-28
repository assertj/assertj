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
import static org.assertj.core.error.ShouldStartWith.shouldStartWith;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.tests.core.testkit.ShortArrays.arrayOf;
import static org.assertj.tests.core.testkit.ShortArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author Dan Avila
class ShortArrayAssert_startsWith_with_Integer_Argument_Test {

  private static final short[] ACTUAL = arrayOf(1, 2, 3);

  @Test
  void should_pass_if_actual_starts_with_sequence() {
    assertThat(ACTUAL).startsWith(1, 2);
  }

  @Test
  void should_throw_error_if_sequence_is_null() {
    // GIVEN
    int[] sequence = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(emptyArray()).startsWith(sequence));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_start_with_sequence() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).startsWith(2, 3));
    // THEN
    then(assertionError).hasMessage(shouldStartWith(ACTUAL, arrayOf(2, 3)).create());
  }

}
