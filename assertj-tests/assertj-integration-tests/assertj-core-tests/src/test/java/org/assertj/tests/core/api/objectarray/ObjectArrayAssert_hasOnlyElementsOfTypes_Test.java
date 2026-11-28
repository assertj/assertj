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
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.error.ShouldOnlyHaveElementsOfTypes.shouldOnlyHaveElementsOfTypes;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.Lists.list;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author Martin Winandy
class ObjectArrayAssert_hasOnlyElementsOfTypes_Test {

  private static final Object[] ACTUAL = { 6, 7.0, 8L };

  @Test
  void should_pass_if_actual_has_only_elements_of_the_expected_types() {
    assertThat(ACTUAL).hasOnlyElementsOfTypes(Number.class)
                      .hasOnlyElementsOfTypes(Number.class, Long.class, Integer.class);
  }

  @Test
  void should_pass_if_actual_has_only_elements_of_the_expected_types_even_if_some_types_dont_match_any_elements() {
    assertThat(ACTUAL).hasOnlyElementsOfTypes(Number.class, Long.class, Integer.class, String.class);
  }

  @Test
  void should_pass_if_actual_and_given_types_are_empty() {
    // GIVEN
    Object[] actual = {};
    Class<?>[] types = {};
    // WHEN/THEN
    then(actual).hasOnlyElementsOfTypes(types);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Object[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasOnlyElementsOfTypes(String.class));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_throw_error_if_expected_types_is_null() {
    // GIVEN
    Class<?>[] types = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).hasOnlyElementsOfTypes(types));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_expected_types_are_empty_but_actual_is_not() {
    // GIVEN
    Class<?>[] types = {};
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasOnlyElementsOfTypes(types));
    // THEN
    then(assertionError).hasMessage(shouldOnlyHaveElementsOfTypes(ACTUAL, types, list(ACTUAL)).create());
  }

  @Test
  void should_fail_if_one_element_in_actual_does_not_belong_to_the_expected_types() {
    // GIVEN
    Class<?>[] types = { Long.class, String.class };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasOnlyElementsOfTypes(types));
    // THEN
    then(assertionError).hasMessage(shouldOnlyHaveElementsOfTypes(ACTUAL, types, list(6, 7.0)).create());
  }

  @Test
  void should_throw_assertion_error_and_not_null_pointer_exception_on_null_elements() {
    // GIVEN
    Object[] actual = { null, "notNull" };
    Class<?>[] types = { Long.class };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasOnlyElementsOfTypes(types));
    // THEN
    then(assertionError).hasMessage(shouldOnlyHaveElementsOfTypes(actual, types, list(null, "notNull")).create());
  }

}
