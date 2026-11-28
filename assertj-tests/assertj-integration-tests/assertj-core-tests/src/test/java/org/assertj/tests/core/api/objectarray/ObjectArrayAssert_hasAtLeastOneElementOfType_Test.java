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
import static org.assertj.core.error.ShouldHaveAtLeastOneElementOfType.shouldHaveAtLeastOneElementOfType;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

class ObjectArrayAssert_hasAtLeastOneElementOfType_Test {

  private static final Object[] ACTUAL = { 6, "Hello" };

  @Test
  void should_pass_if_actual_has_one_element_of_the_expected_type() {
    assertThat(ACTUAL).hasAtLeastOneElementOfType(Integer.class)
                      .hasAtLeastOneElementOfType(String.class)
                      .hasAtLeastOneElementOfType(Object.class);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Object[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasAtLeastOneElementOfType(Integer.class));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_throw_exception_if_expected_type_is_null() {
    // GIVEN
    Class<?> type = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).hasAtLeastOneElementOfType(type));
    // THEN
    then(exception).isNotNull();
  }

  @Test
  void should_fail_if_no_elements_in_actual_belongs_to_the_expected_type() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasAtLeastOneElementOfType(Float.class));
    // THEN
    then(assertionError).hasMessage(shouldHaveAtLeastOneElementOfType(ACTUAL, Float.class).create());
  }

}
