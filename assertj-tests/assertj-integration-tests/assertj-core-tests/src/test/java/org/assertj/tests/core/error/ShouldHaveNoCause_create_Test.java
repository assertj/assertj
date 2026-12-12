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
package org.assertj.tests.core.error;

import static java.lang.String.format;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveNoCause.shouldHaveNoCause;
import static org.assertj.core.presentation.StandardRepresentation.STANDARD_REPRESENTATION;
import static org.assertj.core.util.Throwables.getStackTrace;

import org.junit.jupiter.api.Test;

class ShouldHaveNoCause_create_Test {

  @Test
  void should_create_error_message_with_cause_and_actual_stack_trace() {
    // GIVEN
    Throwable cause = new IllegalStateException("boom");
    Throwable actual = new RuntimeException(cause);
    // WHEN
    String message = shouldHaveNoCause(actual).create();
    // THEN
    then(message).isEqualTo(format("%nExpecting exception without cause, but cause was:%n" +
                                   "  %s%n" +
                                   "Throwable that failed the check:%n" +
                                   "%n%s",
                                   STANDARD_REPRESENTATION.toStringOf(cause),
                                   getStackTrace(actual)));
  }

  @Test
  void should_escape_percent_in_actual_stack_trace() {
    // GIVEN
    Throwable cause = new IllegalStateException("oops...% %s %n");
    Throwable actual = new RuntimeException(cause);
    // WHEN
    String message = shouldHaveNoCause(actual).create();
    // THEN
    then(message).isEqualTo(format("%nExpecting exception without cause, but cause was:%n" +
                                   "  %s%n" +
                                   "Throwable that failed the check:%n" +
                                   "%n%s",
                                   STANDARD_REPRESENTATION.toStringOf(cause),
                                   getStackTrace(actual)));
  }
}
