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
import static org.assertj.core.error.ShouldHaveNoSuppressedExceptions.shouldHaveNoSuppressedExceptions;
import static org.assertj.core.presentation.StandardRepresentation.STANDARD_REPRESENTATION;
import static org.assertj.core.util.Throwables.getStackTrace;

import org.junit.jupiter.api.Test;

class ShouldHaveNoSuppressedExceptions_create_Test {

  @Test
  void should_fail_if_throwable_has_suppressed_exceptions() {
    // GIVEN
    Throwable actual = new Throwable();
    actual.addSuppressed(new IllegalArgumentException("Suppressed Message"));
    // WHEN
    String message = shouldHaveNoSuppressedExceptions(actual).create();
    // THEN
    then(message).isEqualTo(format("%nExpecting actual throwable not to have any suppressed exceptions but had:%n" +
                                   "  %s%n%n" +
                                   "Throwable that failed the check:%n%s",
                                   STANDARD_REPRESENTATION.toStringOf(actual.getSuppressed()),
                                   getStackTrace(actual)));
  }

  @Test
  void should_create_error_message_escaping_percent() {
    // GIVEN
    Throwable actual = new Throwable("boom 50%");
    actual.addSuppressed(new IllegalArgumentException("invalid arg %3A"));
    // WHEN
    String message = shouldHaveNoSuppressedExceptions(actual).create();
    // THEN
    then(message).isEqualTo(format("%nExpecting actual throwable not to have any suppressed exceptions but had:%n" +
                                   "  %s%n%n" +
                                   "Throwable that failed the check:%n%s",
                                   STANDARD_REPRESENTATION.toStringOf(actual.getSuppressed()),
                                   getStackTrace(actual)));
  }
}
