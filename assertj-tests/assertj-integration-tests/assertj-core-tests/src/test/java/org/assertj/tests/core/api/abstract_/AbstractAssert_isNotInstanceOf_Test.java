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
import static org.assertj.core.error.ShouldNotBeInstance.shouldNotBeInstance;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.Jedi;
import org.assertj.tests.core.testkit.Person;
import org.junit.jupiter.api.Test;

/// @author Nicolas François
/// @author Joel Costigliola
class AbstractAssert_isNotInstanceOf_Test {

  private static final Person ACTUAL = new Person("Yoda");

  @Test
  void should_pass_if_actual_is_not_instance_of_type() {
    assertThat(ACTUAL).isNotInstanceOf(String.class);
  }

  @Test
  void should_pass_if_actual_is_instance_of_a_subtype_of_type() {
    assertThat(ACTUAL).isNotInstanceOf(Jedi.class);
  }

  @Test
  void should_pass_if_actual_is_null() {
    // GIVEN
    Object actual = null;
    // WHEN/THEN
    then(actual).isNotInstanceOf(Object.class);
  }

  @Test
  void should_throw_error_if_type_is_null() {
    // GIVEN
    Class<?> type = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).isNotInstanceOf(type));
    // THEN
    then(npe).hasMessage("The given type should not be null");
  }

  @Test
  void should_throw_error_if_type_is_null_and_actual_is_null() {
    // GIVEN
    Object actual = null;
    Class<?> type = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(actual).isNotInstanceOf(type));
    // THEN
    then(npe).hasMessage("The given type should not be null");
  }

  @Test
  void should_fail_if_actual_is_instance_of_type() {
    // GIVEN
    Class<?> type = Person.class;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).isNotInstanceOf(type));
    // THEN
    then(assertionError).hasMessage(shouldNotBeInstance(ACTUAL, type).create());
  }

}
