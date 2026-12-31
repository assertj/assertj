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
package org.assertj.tests.core.api.object;

import static java.lang.String.format;
import static java.util.List.of;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveNoNullFields.shouldHaveNoNullFieldsExcept;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.Jedi;
import org.junit.jupiter.api.Test;

/// @author Natália Struharová
/// @author Johannes Brodwall
/// @author Vladimir Chernikov
class ObjectAssert_hasNoNullFieldsOrPropertiesExcept_Test {

  @Test
  void should_pass_if_actual_has_no_null_fields_except_given() {
    // GIVEN
    Data actual = new Data();
    // WHEN/THEN
    then(actual).hasNoNullFieldsOrPropertiesExcept("field2", "field3");
  }

  @Test
  void should_pass_if_all_fields_or_properties_but_the_ignored_ones_are_set() {
    // GIVEN
    Jedi jedi = new Jedi("Yoda", null);
    // WHEN/THEN
    then(jedi).hasNoNullFieldsOrPropertiesExcept("lightSaberColor", "strangeNotReadablePrivateField");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Data actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasNoNullFieldsOrPropertiesExcept("field1"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_some_fields_are_null() {
    // GIVEN
    Data actual = new Data();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasNoNullFieldsOrPropertiesExcept("field3"));
    // THEN
    then(assertionError).hasMessage(shouldHaveNoNullFieldsExcept(actual, of("field2"), of("field3")).create());
  }

  @Test
  void should_fail_if_a_public_field_is_null() {
    // GIVEN
    Jedi jedi = new Jedi("Yoda", null);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(jedi).hasNoNullFieldsOrPropertiesExcept("name",
                                                                                                       "strangeNotReadablePrivateField"));
    // THEN
    then(assertionError).hasMessage(format("%n"
                                           + "Expecting%n"
                                           + "  Yoda the Jedi%n"
                                           + "not to have any null property or field, but \"lightSaberColor\" was null.%n"
                                           + "Check was performed on all fields/properties except: [\"name\", \"strangeNotReadablePrivateField\"]"));
  }

  @Test
  void should_fail_if_an_ignored_field_does_not_exist() {
    // GIVEN
    Jedi jedi = new Jedi("Yoda", "Blue");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(jedi).hasNoNullFieldsOrPropertiesExcept("father"));
    // THEN
    then(assertionError).hasMessage(format("[ignored fields existence check] %n"
                                           + "Expecting%n"
                                           + "  org.assertj.tests.core.testkit.Jedi%n"
                                           + "to have the following declared fields:%n"
                                           + "  [\"father\"]%n"
                                           + "but it doesn't have:%n"
                                           + "  [\"father\"]"));
  }

  @Test
  void should_fail_if_an_ignored_field_does_not_exist_honoring_current_description() {
    // GIVEN
    Jedi jedi = new Jedi("Yoda", "Blue");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(jedi).as("my description")
                                                                    .hasNoNullFieldsOrPropertiesExcept("father"));
    // THEN
    then(assertionError).hasMessage(format("[my description - ignored fields existence check] %n"
                                           + "Expecting%n"
                                           + "  org.assertj.tests.core.testkit.Jedi%n"
                                           + "to have the following declared fields:%n"
                                           + "  [\"father\"]%n"
                                           + "but it doesn't have:%n"
                                           + "  [\"father\"]"));
  }

  @SuppressWarnings("unused")
  private static class Data {

    private Object field1 = "foo";
    private Object field2 = null;
    private Object field3 = null;
    private static Object staticField;

    @Override
    public String toString() {
      return "data";
    }

    public Object getField3() {
      return "bar";
    }

  }

}
