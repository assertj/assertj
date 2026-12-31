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
import static org.assertj.core.error.ShouldHaveSameClass.shouldHaveSameClass;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.Jedi;
import org.assertj.tests.core.testkit.Person;
import org.junit.jupiter.api.Test;

/// @author Nicolas François
/// @author Joel Costigliola
class AbstractAssert_hasSameClassAs_Test {

  private static final Person ACTUAL = new Person("Yoda");

  @Test
  void should_pass_if_actual_has_same_class_as_other() {
    assertThat(ACTUAL).hasSameClassAs(new Person("Luke"));
  }

  @Test
  void should_throw_error_if_other_is_null() {
    // GIVEN
    Object other = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).hasSameClassAs(other));
    // THEN
    then(npe).hasMessage("The given object should not be null");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasSameClassAs(new Person("Luke")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_have_same_class_as_other() {
    // GIVEN
    Object other = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasSameClassAs(other));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameClass(ACTUAL, other).create());
  }

  @Test
  void should_fail_if_other_is_a_subclass_of_actual_class() {
    // GIVEN
    Jedi other = new Jedi("Yoda", "green");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasSameClassAs(other));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameClass(ACTUAL, other).create());
  }

}
