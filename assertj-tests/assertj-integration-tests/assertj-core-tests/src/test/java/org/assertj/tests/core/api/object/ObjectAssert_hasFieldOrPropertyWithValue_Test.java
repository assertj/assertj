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
import static org.assertj.core.error.ShouldHavePropertyOrFieldWithValue.shouldHavePropertyOrFieldWithValue;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.tests.core.testkit.Jedi;
import org.junit.jupiter.api.Test;

/// @author Libor Ondrusek
class ObjectAssert_hasFieldOrPropertyWithValue_Test {

  @Test
  void should_pass_if_actual_has_expected_field_and_value() {
    assertThat(new Data()).hasFieldOrPropertyWithValue("field1", "foo");
  }

  @Test
  void should_pass_if_actual_has_expected_property_and_value_not_backed_by_field() {
    assertThat(new Data()).hasFieldOrPropertyWithValue("field3", "bar");
  }

  @Test
  void should_pass_if_field_or_property_and_expected_value_are_null() {
    // GIVEN
    Jedi jedi = new Jedi(null, "Blue");
    // WHEN/THEN
    then(jedi).hasFieldOrPropertyWithValue("name", null);
  }

  @Test
  void should_pass_if_actual_has_expected_list_field_and_value_with_index() {
    // GIVEN
    Data data = new Data();
    // WHEN/THEN
    then(data).hasFieldOrPropertyWithValue("listField", List.of("bar", "baz"))
              .hasFieldOrPropertyWithValue("listField[0]", "bar")
              .hasFieldOrPropertyWithValue("listField[1]", "baz");
  }

  @Test
  void should_pass_if_actual_has_expected_nested_list_field_and_value_with_index() {
    // GIVEN
    Wrapper wrapper = new Wrapper(new Data());
    // WHEN/THEN
    then(wrapper).hasFieldOrPropertyWithValue("value.listField", List.of("bar", "baz"))
                 .hasFieldOrPropertyWithValue("value.listField[0]", "bar")
                 .hasFieldOrPropertyWithValue("value.listField[1]", "baz");
    then(new CompanyWithList()).hasFieldOrPropertyWithValue("addresses[1].street", "butcher street");
  }

  @Test
  void should_pass_if_actual_has_expected_array_field_and_value_with_index() {
    // GIVEN
    Data data = new Data();
    // WHEN/THEN
    then(data).hasFieldOrPropertyWithValue("arrayField", new String[] { "bar", "baz" })
              .hasFieldOrPropertyWithValue("arrayField[0]", "bar")
              .hasFieldOrPropertyWithValue("arrayField[1]", "baz");
    then(new CompanyWithArray()).hasFieldOrPropertyWithValue("addresses[1].street", "butcher street");
  }

  @Test
  void should_pass_if_actual_has_expected_nested_array_field_and_value_with_index() {
    // GIVEN
    Wrapper wrapper = new Wrapper(new Data());
    // WHEN/THEN
    then(wrapper).hasFieldOrPropertyWithValue("value.arrayField", new String[] { "bar", "baz" })
                 .hasFieldOrPropertyWithValue("value.arrayField[0]", "bar")
                 .hasFieldOrPropertyWithValue("value.arrayField[1]", "baz");
  }

  @Test
  void should_pass_if_field_exists_even_if_its_getter_throws_an_exception() {
    assertThat(new Data()).hasFieldOrPropertyWithValue("fieldWithGetterThrowing", "dummy");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Data actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasFieldOrPropertyWithValue("field1", 123));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_field_or_property_exists_but_does_not_have_expected_value() {
    // GIVEN
    Data actual = new Data();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasFieldOrPropertyWithValue("field1", "baz"));
    // THEN
    then(assertionError).hasMessage(shouldHavePropertyOrFieldWithValue(actual, "field1", "baz", "foo").create());
  }

  @Test
  void should_fail_if_field_or_property_does_not_exist() {
    // GIVEN
    Data actual = new Data();
    String name = "unknown_field";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasFieldOrPropertyWithValue(name, "foo"));
    // THEN
    then(assertionError).hasMessage(shouldHavePropertyOrField(actual, name).create());
  }

  @Test
  void should_fail_if_field_exists_but_is_static() {
    // GIVEN
    Data actual = new Data();
    String name = "staticField";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasFieldOrPropertyWithValue(name, "foo"));
    // THEN
    then(assertionError).hasMessage(shouldHavePropertyOrField(actual, name).create());
  }

  @Test
  void should_throw_error_if_given_field_or_property_name_is_null() {
    // GIVEN
    String name = null;
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(new Data()).hasFieldOrPropertyWithValue(name, 12));
    // THEN
    then(exception).hasMessage("The name of the property/field to read should not be null");
  }

  @Test
  void should_rethrow_getter_exception_if_field_is_missing() {
    // WHEN
    var exception = catchRuntimeException(() -> assertThat(new Data()).hasFieldOrPropertyWithValue("unknownFieldWithGetterThrowing",
                                                                                                   "foo"));
    // THEN
    then(exception).hasMessage("some dummy exception");
  }

  @SuppressWarnings("unused")
  private static class Data {

    private final Object field1 = "foo";
    private Object field2;
    private final List<String> listField = List.of("bar", "baz");
    private final String[] arrayField = { "bar", "baz" };
    private final Object fieldWithGetterThrowing = "dummy";
    private static Object staticField;

    @Override
    public String toString() {
      return "data";
    }

    public Object getField3() {
      return "bar";
    }

    public Object getUnknownFieldWithGetterThrowing() {
      throw new RuntimeException("some dummy exception");
    }

    public Object getFieldWithGetterThrowing() {
      throw new RuntimeException("some dummy exception");
    }

  }

  record Wrapper(Object value) {
  }

  static class CompanyWithArray {
    @SuppressWarnings("unused")
    Address[] addresses = { new Address("baker street"), new Address("butcher street") };
  }

  static class CompanyWithList {
    @SuppressWarnings("unused")
    List<Address> addresses = List.of(new Address("baker street"), new Address("butcher street"));
  }

  record Address(String street) {
  }

}
