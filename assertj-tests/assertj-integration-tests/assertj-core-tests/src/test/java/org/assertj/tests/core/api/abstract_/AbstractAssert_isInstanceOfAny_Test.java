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
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeInstanceOfAny.shouldBeInstanceOfAny;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.io.File;

import org.assertj.tests.core.testkit.Person;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Mikhail Mazursky
/// @author Nicolas François
/// @author Joel Costigliola
class AbstractAssert_isInstanceOfAny_Test {

  private static final Person ACTUAL = new Person("Yoda");

  @Test
  void should_pass_if_actual_is_instance_of_any_type() {
    assertThat(ACTUAL).isInstanceOfAny(String.class, Person.class);
  }

  @Test
  void should_throw_error_if_array_of_types_is_null() {
    // GIVEN
    Class<?>[] types = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).isInstanceOfAny(types));
    // THEN
    then(npe).hasMessage("The given array of types should not be null");
  }

  @Test
  void should_throw_error_if_array_of_types_is_empty() {
    // GIVEN
    Class<?>[] types = {};
    // WHEN
    var iae = catchIllegalArgumentException(() -> assertThat(ACTUAL).isInstanceOfAny(types));
    // THEN
    then(iae).hasMessage("The given array of types should not be empty");
  }

  @Test
  void should_throw_error_if_array_of_types_has_null_elements() {
    // GIVEN
    Class<?>[] types = { null, String.class };
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).isInstanceOfAny(types));
    // THEN
    then(npe).hasMessage("The given array of types:<[null, java.lang.String]> should not have null elements");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isInstanceOfAny(Object.class));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_not_instance_of_any_type() {
    // GIVEN
    Class<?>[] types = { String.class, File.class };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).isInstanceOfAny(types));
    // THEN
    then(assertionError).hasMessage(shouldBeInstanceOfAny(ACTUAL, types).create());
  }

}
