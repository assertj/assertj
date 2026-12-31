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
package org.assertj.tests.core.util.introspection;

import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.introspection.ClassUtils.getDeclaredFieldsIncludingInherited;

import java.io.Serial;
import java.lang.reflect.Field;
import java.util.Set;

import org.junit.jupiter.api.Test;

class ClassUtils_getDeclaredFieldsIncludingInherited_Test {

  @Test
  void should_return_declared_fields_then_inherited_fields() {
    // WHEN
    Set<Field> fields = getDeclaredFieldsIncludingInherited(Child.class);
    // THEN
    then(fields).extracting(Field::getName)
                .containsExactly("childField", "transientChildField", "parentField");
  }

  @Test
  void should_ignore_static_fields() {
    // WHEN
    Set<Field> fields = getDeclaredFieldsIncludingInherited(Parent.class);
    // THEN
    then(fields).extracting(Field::getName)
                .containsExactly("parentField");
  }

  @Test
  void should_ignore_synthetic_fields() {
    // WHEN
    Set<Field> fields = getDeclaredFieldsIncludingInherited(Inner.class);
    // THEN
    then(fields).extracting(Field::getName)
                .containsExactly("innerField");
  }

  @Test
  void should_not_return_fields_inherited_from_java_lang_types() {
    // WHEN
    Set<Field> fields = getDeclaredFieldsIncludingInherited(CustomException.class);
    // THEN
    then(fields).extracting(Field::getName)
                .containsExactly("code");
  }

  @Test
  void should_return_no_fields_for_a_class_without_fields() {
    // WHEN
    Set<Field> fields = getDeclaredFieldsIncludingInherited(NoFields.class);
    // THEN
    then(fields).isEmpty();
  }

  @Test
  void should_fail_if_class_is_null() {
    // WHEN
    var exception = catchNullPointerException(() -> getDeclaredFieldsIncludingInherited(null));
    // THEN
    then(exception).hasMessage("expecting Class parameter not to be null");
  }

  static class Parent {
    static String staticField;
    String parentField;
  }

  static class Child extends Parent {
    String childField;
    transient String transientChildField;
  }

  static class NoFields {
  }

  static class CustomException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;
    int code;
  }

  // non-static inner class: has a synthetic field referencing the enclosing instance
  class Inner {
    String innerField;
  }

}
