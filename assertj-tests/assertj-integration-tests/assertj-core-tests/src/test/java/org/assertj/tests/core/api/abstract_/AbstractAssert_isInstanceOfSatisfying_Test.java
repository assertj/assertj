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

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeInstance.shouldBeInstance;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.function.Consumer;

import org.assertj.tests.core.testkit.Jedi;
import org.assertj.tests.core.testkit.Person;
import org.junit.jupiter.api.Test;

class AbstractAssert_isInstanceOfSatisfying_Test {

  private static final Jedi YODA = new Jedi("Yoda", "Green");

  private static final Consumer<Jedi> JEDI_REQUIREMENTS = jedi -> {
    assertThat(jedi.lightSaberColor).as("check light saber").isEqualTo("Green");
    assertThat(jedi.getName()).as("check name").doesNotContain("Dark");
  };

  @Test
  void should_satisfy_single_requirement() {
    assertThat(YODA).isInstanceOfSatisfying(Jedi.class, jedi -> assertThat(jedi.lightSaberColor).isEqualTo("Green"));
  }

  @Test
  void should_satisfy_multiple_requirements() {
    assertThat(YODA).isInstanceOfSatisfying(Jedi.class, JEDI_REQUIREMENTS);
    assertThat(new Jedi("Luke Skywalker", "Green")).isInstanceOfSatisfying(Jedi.class, JEDI_REQUIREMENTS);
  }

  @Test
  void should_fail_according_to_requirements() {
    // GIVEN
    Jedi vader = new Jedi("Vader", "Red");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(vader).isInstanceOfSatisfying(Jedi.class, JEDI_REQUIREMENTS));
    // THEN
    then(assertionError).hasMessage(format("[check light saber] %n" +
                                           "expected: \"Green\"%n" +
                                           " but was: \"Red\""));
  }

  @Test
  void should_fail_if_actual_is_not_instance_of_type() {
    // GIVEN
    Person actual = new Person("Yoda");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isInstanceOfSatisfying(Jedi.class, JEDI_REQUIREMENTS));
    // THEN
    then(assertionError).hasMessage(shouldBeInstance(actual, Jedi.class).create());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Jedi actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isInstanceOfSatisfying(Jedi.class, JEDI_REQUIREMENTS));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_throw_error_if_consumer_is_null() {
    // GIVEN
    Consumer<Jedi> requirements = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(YODA).isInstanceOfSatisfying(Jedi.class, requirements));
    // THEN
    then(npe).hasMessage("The Consumer<T> expressing the assertions requirements must not be null");
  }

  @Test
  void should_throw_error_if_type_is_null() {
    // GIVEN
    Class<Jedi> type = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(YODA).isInstanceOfSatisfying(type, JEDI_REQUIREMENTS));
    // THEN
    then(npe).hasMessage("The given type should not be null");
  }

}
