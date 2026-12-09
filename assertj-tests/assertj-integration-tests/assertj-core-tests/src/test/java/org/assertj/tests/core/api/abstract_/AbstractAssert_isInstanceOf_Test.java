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
import static org.assertj.core.error.ShouldBeInstance.shouldBeInstance;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.Jedi;
import org.assertj.tests.core.testkit.Person;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Mikhail Mazursky
/// @author Nicolas François
/// @author Joel Costigliola
class AbstractAssert_isInstanceOf_Test {

  private static final Person ACTUAL = new Person("Yoda");

  @Test
  void should_pass_if_actual_is_instance_of_type() {
    assertThat(ACTUAL).isInstanceOf(Person.class);
  }

  @Test
  void should_pass_if_actual_is_instance_of_a_supertype() {
    assertThat(new Jedi("Yoda", "green")).isInstanceOf(Person.class);
  }

  @Test
  void should_throw_error_if_type_is_null() {
    // GIVEN
    Class<?> type = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).isInstanceOf(type));
    // THEN
    then(npe).hasMessage("The given type should not be null");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isInstanceOf(Object.class));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_not_instance_of_type() {
    // GIVEN
    Class<?> type = String.class;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).isInstanceOf(type));
    // THEN
    then(assertionError).hasMessage(shouldBeInstance(ACTUAL, type).create());
  }

}
