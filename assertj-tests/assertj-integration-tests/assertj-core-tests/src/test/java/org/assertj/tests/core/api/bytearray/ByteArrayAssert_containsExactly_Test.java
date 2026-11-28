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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.ByteArrays.arrayOf;
import static org.assertj.tests.core.testkit.ByteArrays.emptyArray;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Jean-Christophe Gay
class ByteArrayAssert_containsExactly_Test {

  @Test
  void invoke_api_like_user() {
    // GIVEN
    byte[] actual = new byte[] { 1, 2, 3 };
    // WHEN/THEN
    then(actual).containsExactly((byte) 1, (byte) 2, (byte) 3);
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(emptyArray()).containsExactly(emptyArray());
  }

  @Test
  void should_fail_if_actual_contains_given_values_exactly_but_in_different_order() {
    // GIVEN
    byte[] actual = arrayOf(6, 8, 10);
    byte[] expected = arrayOf(6, 10, 8);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactly(expected));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), actual, expected));
  }

  @Test
  void does_not_honor_the_given_element_comparator() {
    // GIVEN
    byte[] actual = new byte[] { 1, 2, 3 };
    byte[] expected = new byte[] { -1, 2, 3 };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(new AbsValueComparator<Byte>())
                                                                      .containsExactly(expected));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), actual, expected));
  }

}
