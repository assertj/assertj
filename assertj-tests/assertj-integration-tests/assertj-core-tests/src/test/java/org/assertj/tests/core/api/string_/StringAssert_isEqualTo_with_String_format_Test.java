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
package org.assertj.tests.core.api.string_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.ErrorMessagesForTest.shouldBeEqualMessage;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.IllegalFormatException;

import org.junit.jupiter.api.Test;

class StringAssert_isEqualTo_with_String_format_Test {

  @Test
  void should_pass_if_actual_is_equal_to_formatted_template() {
    assertThat("R2D2").isEqualTo("%s%d%s%d", 'R', 2, 'D', 2);
  }

  @Test
  void should_fail_if_actual_is_not_equal_to_formatted_template() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat("C3PO").isEqualTo("%s%d%s%d", 'R', 2, 'D', 2));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("\"C3PO\"", "\"R2D2\""));
  }

  @Test
  void should_not_interpret_string_with_String_format_semantics_when_given_a_single_string() {
    // GIVEN
    String actual = "12.3 %";
    // WHEN/THEN
    then(actual).isEqualTo("12.3 %");
  }

  @Test
  void should_throw_IllegalFormatException_when_given_an_invalid_format() {
    // GIVEN
    String template = "%s %s";
    // WHEN
    Throwable exception = catchThrowable(() -> assertThat("foo").isEqualTo(template, 1));
    // THEN
    then(exception).isInstanceOf(IllegalFormatException.class);
  }

  @Test
  void should_throw_NullPointerException_when_given_a_null_template() {
    // GIVEN
    String template = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat("foo").isEqualTo(template, 1));
    // THEN
    then(npe).hasMessage("The expectedStringTemplate must not be null");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEqualTo("%s", "abc"));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("null", "\"abc\""));
  }

}
