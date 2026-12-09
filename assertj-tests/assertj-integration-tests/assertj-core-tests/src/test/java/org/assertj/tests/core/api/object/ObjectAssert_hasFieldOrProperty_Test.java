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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchRuntimeException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHavePropertyOrField.shouldHavePropertyOrField;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author Libor Ondrusek
class ObjectAssert_hasFieldOrProperty_Test {

  @Test
  void should_pass_if_actual_has_expected_field() {
    assertThat(new Data()).hasFieldOrProperty("field1");
  }

  @Test
  void should_pass_if_actual_has_expected_property_not_backed_by_field() {
    assertThat(new Data()).hasFieldOrProperty("field3");
  }

  @Test
  void should_pass_if_field_exists_even_if_its_getter_throws_an_exception() {
    assertThat(new Data()).hasFieldOrProperty("fieldWithGetterThrowing");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Data actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasFieldOrProperty("field1"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_field_or_property_does_not_exist() {
    // GIVEN
    Data actual = new Data();
    String name = "unknown_field";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasFieldOrProperty(name));
    // THEN
    then(assertionError).hasMessage(shouldHavePropertyOrField(actual, name).create());
  }

  @Test
  void should_fail_if_field_exists_but_is_static() {
    // GIVEN
    Data actual = new Data();
    String name = "staticField";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasFieldOrProperty(name));
    // THEN
    then(assertionError).hasMessage(shouldHavePropertyOrField(actual, name).create());
  }

  @Test
  void should_throw_error_if_given_field_or_property_name_is_null() {
    // GIVEN
    String name = null;
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(new Data()).hasFieldOrProperty(name));
    // THEN
    then(exception).hasMessage("The name of the property/field to read should not be null");
  }

  @Test
  void should_rethrow_getter_exception_if_field_is_missing() {
    // WHEN
    var exception = catchRuntimeException(() -> assertThat(new Data()).hasFieldOrProperty("unknownFieldWithGetterThrowing"));
    // THEN
    then(exception).hasMessage("some dummy exception");
  }

  @SuppressWarnings("unused")
  private static class Data {

    private Object field1;
    private Object field2;
    private Object fieldWithGetterThrowing;
    private static Object staticField;

    @Override
    public String toString() {
      return "data";
    }

    public Object getField3() {
      return null;
    }

    public Object getUnknownFieldWithGetterThrowing() {
      throw new RuntimeException("some dummy exception");
    }

    public Object getFieldWithGetterThrowing() {
      throw new RuntimeException("some dummy exception");
    }

  }

}
