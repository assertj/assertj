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
package org.assertj.tests.core.api.bytearray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.testkit.ByteArrays.arrayOf;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import org.junit.jupiter.api.Test;

/// @author Lucero Garcia
class ByteArrayAssert_containsExactly_with_Byte_array_Test {

  private static final byte[] ACTUAL = arrayOf(1, 2);

  @Test
  void should_pass_if_actual_contains_given_values_exactly() {
    assertThat(ACTUAL).containsExactly(new Byte[] { 1, 2 });
  }

  @Test
  void should_fail_if_values_is_null() {
    // GIVEN
    Byte[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsExactly(values));
    // THEN
    then(exception).hasMessage(shouldNotBeNull("values").create());
  }

  @Test
  void should_fail_if_actual_contains_given_values_exactly_but_in_different_order() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsExactly(new Byte[] { 2, 1 }));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), ACTUAL, arrayOf(2, 1)));
  }

}
