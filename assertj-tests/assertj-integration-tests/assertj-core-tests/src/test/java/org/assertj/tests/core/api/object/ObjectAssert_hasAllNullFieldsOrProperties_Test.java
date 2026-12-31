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

import static java.util.Collections.emptyList;
import static java.util.List.of;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveAllNullFields.shouldHaveAllNullFields;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.Jedi;
import org.junit.jupiter.api.Test;

/// @author Vladimir Chernikov
class ObjectAssert_hasAllNullFieldsOrProperties_Test {

  @Test
  void should_pass_if_all_fields_or_properties_are_null() {
    // GIVEN
    Jedi jedi = new Jedi(null, null);
    // WHEN/THEN
    then(jedi).hasAllNullFieldsOrProperties();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Jedi jedi = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(jedi).hasAllNullFieldsOrProperties());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_one_of_the_field_or_property_is_not_null() {
    // GIVEN
    Jedi jedi = new Jedi("Kenobi", null);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(jedi).hasAllNullFieldsOrProperties());
    // THEN
    then(assertionError).hasMessage(shouldHaveAllNullFields(jedi, of("name"), emptyList()).create());
  }

  @Test
  void should_fail_if_both_public_field_and_property_are_set() {
    // GIVEN
    Jedi jedi = new Jedi("Kenobi", "blue");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(jedi).hasAllNullFieldsOrProperties());
    // THEN
    then(assertionError).hasMessage(shouldHaveAllNullFields(jedi, of("lightSaberColor", "name"), emptyList()).create());
  }

  @Test
  void should_fail_if_private_field_is_not_null() {
    // GIVEN
    Jedi jedi = new Jedi(null, null).setStrangeNotReadablePrivateField("value");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(jedi).hasAllNullFieldsOrProperties());
    // THEN
    then(assertionError).hasMessage(shouldHaveAllNullFields(jedi, of("strangeNotReadablePrivateField"), emptyList()).create());
  }

}
