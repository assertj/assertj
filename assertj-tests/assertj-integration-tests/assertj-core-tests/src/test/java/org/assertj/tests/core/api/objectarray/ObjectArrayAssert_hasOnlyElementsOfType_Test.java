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
package org.assertj.tests.core.api.objectarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveOnlyElementsOfType.shouldHaveOnlyElementsOfType;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

class ObjectArrayAssert_hasOnlyElementsOfType_Test {

  private static final Object[] ARRAY_OF_NUMBERS = { 6, 7.0, 8L };

  @Test
  void should_pass_if_actual_has_only_elements_of_the_expected_type() {
    assertThat(ARRAY_OF_NUMBERS).hasOnlyElementsOfType(Number.class);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Object[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasOnlyElementsOfType(String.class));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_throw_exception_if_expected_type_is_null() {
    // GIVEN
    Class<?> type = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ARRAY_OF_NUMBERS).hasOnlyElementsOfType(type));
    // THEN
    then(exception).isNotNull();
  }

  @Test
  void should_fail_if_one_element_in_actual_does_not_belong_to_the_expected_type() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ARRAY_OF_NUMBERS).hasOnlyElementsOfType(Long.class));
    // THEN
    then(assertionError).hasMessage(shouldHaveOnlyElementsOfType(ARRAY_OF_NUMBERS, Long.class, Integer.class).create());
  }

  @Test
  void should_throw_assertion_error_and_not_null_pointer_exception_on_null_elements() {
    // GIVEN
    Object[] actual = { null, "notNull" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasOnlyElementsOfType(String.class));
    // THEN
    then(assertionError).hasMessage(shouldHaveOnlyElementsOfType(actual, String.class, null).create());
  }

}
