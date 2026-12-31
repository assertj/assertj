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
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveSameHashCode.shouldHaveSameHashCode;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.stream.Stream;

import org.assertj.tests.core.testkit.Jedi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/// @author Thomas Traude
/// @author Rudolf Klassen
/// @author Matthias Balke
class AbstractAssert_hasSameHashCodeAs_Test {

  // Jedi hashCode is computed with the Jedi's name only
  private static final Jedi GREEN_YODA = new Jedi("Yoda", "green");

  @ParameterizedTest
  @MethodSource
  void should_pass_if_actual_has_the_same_hash_code_as_other(Object actual, Object other) {
    assertThat(actual).hasSameHashCodeAs(other);
  }

  static Stream<Arguments> should_pass_if_actual_has_the_same_hash_code_as_other() {
    Jedi redYoda = new Jedi("Yoda", "red");
    return Stream.of(Arguments.of(GREEN_YODA, redYoda),
                     Arguments.of(redYoda, GREEN_YODA),
                     Arguments.of(GREEN_YODA, new Jedi("Yoda", "green")),
                     Arguments.of(GREEN_YODA, GREEN_YODA));
  }

  @Test
  void should_throw_error_if_other_is_null() {
    // GIVEN
    Object other = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(GREEN_YODA).hasSameHashCodeAs(other));
    // THEN
    then(npe).hasMessage("The object used to compare actual's hash code with should not be null");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasSameHashCodeAs(GREEN_YODA));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_have_the_same_hash_code_as_other() {
    // GIVEN
    Jedi luke = new Jedi("Luke", "green");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(GREEN_YODA).hasSameHashCodeAs(luke));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameHashCode(GREEN_YODA, luke).create());
  }

}
