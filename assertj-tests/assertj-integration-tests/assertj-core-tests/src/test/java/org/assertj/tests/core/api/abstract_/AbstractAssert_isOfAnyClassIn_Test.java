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
import static org.assertj.core.error.ShouldBeOfClassIn.shouldBeOfClassIn;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.io.File;
import java.util.Comparator;

import org.assertj.tests.core.testkit.Jedi;
import org.assertj.tests.core.testkit.Person;
import org.junit.jupiter.api.Test;

/// @author Nicolas François
/// @author Joel Costigliola
class AbstractAssert_isOfAnyClassIn_Test {

  private static final Person ACTUAL = new Person("Yoda");

  @Test
  void should_pass_if_actual_is_of_class_in_types() {
    assertThat(ACTUAL).isOfAnyClassIn(File.class, Person.class, String.class);
  }

  @Test
  void should_pass_if_actual_is_of_class_in_types_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Comparator<Person> byName = Comparator.comparing(Person::getName);
    // WHEN/THEN
    then(ACTUAL).usingComparator(byName).isOfAnyClassIn(File.class, Person.class);
  }

  @Test
  void should_throw_error_if_types_is_null() {
    // GIVEN
    Class<?>[] types = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).isOfAnyClassIn(types));
    // THEN
    then(npe).hasMessage("The given types should not be null");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isOfAnyClassIn(File.class, Person.class));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_not_of_class_in_types() {
    // GIVEN
    Class<?>[] types = { File.class, String.class };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).isOfAnyClassIn(types));
    // THEN
    then(assertionError).hasMessage(shouldBeOfClassIn(ACTUAL, types).create());
  }

  @Test
  void should_fail_if_actual_class_is_only_a_subclass_of_one_of_the_types() {
    // GIVEN
    Jedi actual = new Jedi("Yoda", "green");
    Class<?>[] types = { Person.class };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isOfAnyClassIn(types));
    // THEN
    then(assertionError).hasMessage(shouldBeOfClassIn(actual, types).create());
  }

  @Test
  void should_fail_if_types_is_empty() {
    // GIVEN
    Class<?>[] types = {};
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).isOfAnyClassIn(types));
    // THEN
    then(assertionError).hasMessage(shouldBeOfClassIn(ACTUAL, types).create());
  }

  @Test
  void should_fail_if_actual_is_not_of_class_in_types_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Comparator<Object> alwaysEqual = (o1, o2) -> 0;
    Class<?>[] types = { File.class, String.class };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((Object) ACTUAL).usingComparator(alwaysEqual)
                                                                               .isOfAnyClassIn(types));
    // THEN
    then(assertionError).hasMessage(shouldBeOfClassIn(ACTUAL, types).create());
  }

}
