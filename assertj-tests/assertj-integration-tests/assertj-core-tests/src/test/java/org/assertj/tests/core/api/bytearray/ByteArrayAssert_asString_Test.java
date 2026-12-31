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

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assumptions.assumeThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.ErrorMessagesForTest.shouldBeEqualMessage;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssumptionNotMetException;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

class ByteArrayAssert_asString_Test {

  @Test
  void should_convert_bytes_array_to_a_proper_string_with_default_encoding() {
    // GIVEN
    String foo = "foo";
    // WHEN/THEN
    then(foo.getBytes()).asString()
                        .isEqualTo(foo);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    byte[] bytes = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(bytes).asString());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_match() {
    // GIVEN
    String foo = "foo";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(foo.getBytes()).asString().isEqualTo("bar"));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("\"foo\"", "\"bar\""))
                        .isExactlyInstanceOf(AssertionFailedError.class);
  }

  @Test
  void should_pass_with_soft_assertions() {
    // GIVEN
    SoftAssertions softly = new SoftAssertions();
    String foo = "foo";
    // WHEN/THEN
    softly.assertThat(foo.getBytes()).asString().isEqualTo(foo);
    softly.assertAll();
  }

  @Test
  void should_fail_with_soft_assertions_capturing_all_errors() {
    // GIVEN
    SoftAssertions softly = new SoftAssertions();
    String foo = "foo";
    // WHEN
    softly.assertThat(foo.getBytes())
          .asString()
          .isEqualTo("bar")
          .isBlank();
    var assertionError = expectAssertionError(softly::assertAll);
    // THEN
    then(assertionError).hasMessageContainingAll("2 assertion errors",
                                                 "-- error 1 --",
                                                 shouldBeEqualMessage("\"foo\"", "\"bar\""),
                                                 "-- error 2 --",
                                                 format("Expecting blank but was:%n" +
                                                        "  \"foo\""));
  }

  @Test
  void should_ignore_test_when_assumption_for_internally_created_hex_string_assertion_fails() {
    // GIVEN
    String foo = "foo";
    // WHEN/THEN
    expectAssumptionNotMetException(() -> assumeThat(foo.getBytes()).asString().isEqualTo("bar"));
  }

  @Test
  void should_run_test_when_assumption_for_internally_created_string_passes() {
    // GIVEN
    String foo = "foo";
    // WHEN/THEN
    assertThatCode(() -> assumeThat(foo.getBytes()).asString().startsWith("fo")).doesNotThrowAnyException();
  }

}
