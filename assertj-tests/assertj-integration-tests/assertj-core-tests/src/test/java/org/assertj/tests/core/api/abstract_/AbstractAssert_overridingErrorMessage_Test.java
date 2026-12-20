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
package org.assertj.tests.core.api.abstract_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;
import java.util.function.Supplier;

import org.assertj.core.api.AbstractAssert;
import org.assertj.tests.core.testkit.ConcreteAssert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for <code>{@link AbstractAssert#overridingErrorMessage(String, Object...)}</code>.
 * Tests for <code>{@link AbstractAssert#overridingErrorMessage(Supplier)}</code>.
 *
 * @author Joel Costigliola
 */
class AbstractAssert_overridingErrorMessage_Test {

  private ConcreteAssert assertions;

  @BeforeEach
  void setUp() {
    assertions = new ConcreteAssert(6L);
  }

  @Test
  void should_return_this() {
    then(assertions.overridingErrorMessage("")).isSameAs(assertions);
  }

  @Test
  void should_pass_with_error_message_overridden() {
    assertions.overridingErrorMessage("new error message").isEqualTo(6L);
  }

  @Test
  void should_fail_with_overridden_error_message() {
    // WHEN
    var error = expectAssertionError(() -> assertions.overridingErrorMessage("new error message")
                                                     .isEqualTo(8L));
    // THEN
    then(error).hasMessage("new error message");
  }

  @Test
  void should_fail_with_overridden_error_message_not_interpreted_with_string_format_feature_as_no_args_are_given() {
    // WHEN
    var error = expectAssertionError(() -> assertions.overridingErrorMessage("new error message with special character like (%)")
                                                     .isEqualTo(8L));
    // THEN
    then(error).hasMessage("new error message with special character like (%%)".formatted());
  }

  @Test
  void should_fail_with_overridden_error_message_interpreted_with_string_format_feature() {
    // GIVEN
    long expected = 8L;
    // WHEN
    var error = expectAssertionError(() -> assertions.overridingErrorMessage("new error message, expected value was : '%s'",
                                                                             expected)
                                                     .isEqualTo(expected));
    // THEN
    then(error).hasMessage("new error message, expected value was : '8'");
  }

  @Test
  void should_fail_with_description_and_overridden_error_message_using_string_format_feature() {
    // GIVEN
    long expected = 8L;
    // WHEN
    var error = expectAssertionError(() -> assertions.as("test")
                                                     .overridingErrorMessage("new error message, expected value was : '%s'",
                                                                             expected)
                                                     .isEqualTo(expected));
    // THEN
    then(error).hasMessage("[test] new error message, expected value was : '8'");
  }

  @Test
  void should_fail_with_overridden_error_message_interpreted_using_supplier() {
    // GIVEN
    long expected = 8L;
    // WHEN
    var error = expectAssertionError(() -> assertions.overridingErrorMessage(() -> "new error message, expected value was : '%s'".formatted(expected))
                                                     .isEqualTo(expected));
    // THEN
    then(error).hasMessage("new error message, expected value was : '8'");
  }

  @Test
  void should_fail_with_description_and_overridden_error_message_using_supplier() {
    // GIVEN
    long expected = 8L;
    // WHEN
    var error = expectAssertionError(() -> assertions.as("test")
                                                     .overridingErrorMessage(() -> "new error message, expected value was : '%s'".formatted(expected))
                                                     .isEqualTo(expected));
    // THEN
    then(error).hasMessage("[test] new error message, expected value was : '8'");
  }

  @Test
  void should_not_interpret_format_specifiers_in_args() {
    // WHEN
    var error = expectAssertionError(() -> assertions.overridingErrorMessage("got %s", "50%name 10%s").isEqualTo(8L));
    // THEN
    then(error).hasMessage("got 50%name 10%s");
  }

  @Test
  void should_interpret_new_line_specifier_in_supplied_message() {
    // WHEN
    var error = expectAssertionError(() -> assertions.overridingErrorMessage(() -> "100%:%nerror").isEqualTo(8L));
    // THEN
    then(error).hasMessage("100%:" + System.lineSeparator() + "error");
  }

  @Test
  void should_not_interpret_format_specifiers_in_args_after_navigation() {
    // WHEN
    var error = expectAssertionError(() -> assertThat(List.of("a")).overridingErrorMessage("got %s", "50%name")
                                                                   .first()
                                                                   .isEqualTo("b"));
    // THEN
    then(error).hasMessage("[List check first element] got 50%name");
  }

}
