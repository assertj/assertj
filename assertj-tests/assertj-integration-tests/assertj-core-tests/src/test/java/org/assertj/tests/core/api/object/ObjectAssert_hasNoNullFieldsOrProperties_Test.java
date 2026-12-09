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
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.Jedi;
import org.assertj.tests.core.testkit.Person;
import org.junit.jupiter.api.Test;

/// @author Johannes Brodwall
/// @author Vladimir Chernikov
class ObjectAssert_hasNoNullFieldsOrProperties_Test {

  @Test
  void should_pass_if_all_fields_or_properties_are_set() {
    // GIVEN
    Jedi jedi = new Jedi("Yoda", "Green").setStrangeNotReadablePrivateField("set");
    // WHEN/THEN
    then(jedi).hasNoNullFieldsOrProperties();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Jedi jedi = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(jedi).hasNoNullFieldsOrProperties());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_a_private_field_is_null() {
    // GIVEN
    Jedi jedi = new Jedi("Yoda", "Blue");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(jedi).hasNoNullFieldsOrProperties());
    // THEN
    then(assertionError).hasMessage(format("%n"
                                           + "Expecting%n"
                                           + "  Yoda the Jedi%n"
                                           + "not to have any null property or field, but \"strangeNotReadablePrivateField\" was null.%n"
                                           + "Check was performed on all fields/properties."));
  }

  @Test
  void should_fail_if_all_fields_or_properties_are_not_set() {
    // GIVEN
    Jedi jedi = new Jedi(null, null);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(jedi).hasNoNullFieldsOrProperties());
    // THEN
    then(assertionError).hasMessage(format("%n"
                                           + "Expecting%n"
                                           + "  null the Jedi%n"
                                           + "to have a property or a field named [\"lightSaberColor\", \"strangeNotReadablePrivateField\", \"name\"].%n"
                                           + "Check was performed on all fields/properties."));
  }

  @Test
  void should_fail_if_a_property_is_null() {
    // GIVEN
    Person nobody = new Person(null);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(nobody).hasNoNullFieldsOrProperties());
    // THEN
    then(assertionError).hasMessage(format("%n"
                                           + "Expecting%n"
                                           + "  Person[name='null']%n"
                                           + "not to have any null property or field, but \"name\" was null.%n"
                                           + "Check was performed on all fields/properties."));
  }

}
