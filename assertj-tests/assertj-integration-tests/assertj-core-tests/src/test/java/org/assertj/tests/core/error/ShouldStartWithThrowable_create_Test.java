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
import static org.assertj.core.error.ShouldStartWith.shouldStartWith;
import static org.assertj.core.presentation.StandardRepresentation.STANDARD_REPRESENTATION;
import static org.assertj.core.util.Throwables.getStackTrace;

import org.assertj.core.description.TextDescription;
import org.junit.jupiter.api.Test;

///
/// @author Usman Shaikh
class ShouldStartWithThrowable_create_Test {

  @Test
  void should_create_error_message_with_throwable_message_not_starting_with_expected() {
    // GIVEN
    Throwable actual = new Throwable("Throwable message");
    // WHEN
    String message = shouldStartWith(actual, "expected start").create(new TextDescription("Test"), STANDARD_REPRESENTATION);
    // THEN
    then(message).isEqualTo(format("[Test] %n" +
                                   "Expecting throwable message:%n" +
                                   "  %s%n" +
                                   "to start with:%n" +
                                   "  %s%n" +
                                   "Throwable that failed the check:%n%n%s",
                                   STANDARD_REPRESENTATION.toStringOf(actual.getMessage()),
                                   STANDARD_REPRESENTATION.toStringOf("expected start"), getStackTrace(actual)));
  }

  @Test
  void should_create_error_message_with_escaping_percent() {
    // GIVEN
    Throwable actual = new Throwable("Boom 50% %s %d");
    // WHEN
    String message = shouldStartWith(actual, "expected start 50%").create(new TextDescription("Test"), STANDARD_REPRESENTATION);
    // THEN
    then(message).isEqualTo(format("[Test] %n" +
                                   "Expecting throwable message:%n" +
                                   "  %s%n" +
                                   "to start with:%n" +
                                   "  %s%n" +
                                   "Throwable that failed the check:%n%n%s",
                                   STANDARD_REPRESENTATION.toStringOf(actual.getMessage()),
                                   STANDARD_REPRESENTATION.toStringOf("expected start 50%"), getStackTrace(actual)));
  }
}
