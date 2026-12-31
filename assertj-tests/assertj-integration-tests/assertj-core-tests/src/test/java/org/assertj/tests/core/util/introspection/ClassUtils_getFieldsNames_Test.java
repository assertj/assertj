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
import static org.assertj.core.util.introspection.ClassUtils.getFieldsNames;

import java.util.Set;

import org.junit.jupiter.api.Test;

class ClassUtils_getFieldsNames_Test {

  @Test
  void should_return_names_of_declared_and_inherited_fields() {
    // WHEN
    Set<String> fieldsNames = getFieldsNames(Child.class);
    // THEN
    then(fieldsNames).containsExactlyInAnyOrder("childField", "transientChildField", "parentField");
  }

  @Test
  void should_return_no_names_for_a_class_without_fields() {
    // WHEN
    Set<String> fieldsNames = getFieldsNames(NoFields.class);
    // THEN
    then(fieldsNames).isEmpty();
  }

  @Test
  void should_fail_if_class_is_null() {
    // WHEN
    var exception = catchNullPointerException(() -> getFieldsNames(null));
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

}
