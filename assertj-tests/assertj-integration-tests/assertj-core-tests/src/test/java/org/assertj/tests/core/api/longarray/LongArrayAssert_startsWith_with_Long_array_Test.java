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
package org.assertj.tests.core.api.longarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.error.ShouldStartWith.shouldStartWith;
import static org.assertj.tests.core.testkit.LongArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author Stefano Cordio
class LongArrayAssert_startsWith_with_Long_array_Test {

  private static final long[] ACTUAL = arrayOf(1L, 2L, 3L);

  @Test
  void should_fail_if_sequence_is_null() {
    // GIVEN
    Long[] sequence = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).startsWith(sequence));
    // THEN
    then(npe).hasMessage(shouldNotBeNull("sequence").create());
  }

  @Test
  void should_pass_if_actual_starts_with_sequence() {
    assertThat(ACTUAL).startsWith(new Long[] { 1L, 2L });
  }

  @Test
  void should_fail_if_actual_does_not_start_with_sequence() {
    // GIVEN
    Long[] sequence = { 2L, 3L };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).startsWith(sequence));
    // THEN
    then(assertionError).hasMessage(shouldStartWith(ACTUAL, arrayOf(2L, 3L)).create());
  }

}
