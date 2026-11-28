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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.error.ShouldNotHaveAnyElementsOfTypes.shouldNotHaveAnyElementsOfTypes;
import static org.assertj.core.util.Lists.list;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class ObjectArrayAssert_doesNotHaveAnyElementsOfTypes_Test {

  private static final Object[] ACTUAL = { 6, 7.0, 8L };

  @Test
  void should_pass_if_actual_does_not_have_any_elements_of_the_unexpected_types() {
    assertThat(ACTUAL).doesNotHaveAnyElementsOfTypes(Float.class, BigDecimal.class);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Object[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotHaveAnyElementsOfTypes(Integer.class));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_one_element_is_one_of_the_unexpected_types() {
    // GIVEN
    Map<Class<?>, List<Object>> nonMatchingElementsByType = new LinkedHashMap<>();
    nonMatchingElementsByType.put(Long.class, list(8L));
    Class<?>[] unexpectedTypes = { Long.class };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).doesNotHaveAnyElementsOfTypes(unexpectedTypes));
    // THEN
    then(assertionError).hasMessage(shouldNotHaveAnyElementsOfTypes(ACTUAL, unexpectedTypes,
                                                                    nonMatchingElementsByType).create());
  }

  @Test
  void should_fail_if_one_element_type_is_a_subclass_one_of_the_unexpected_types() {
    // GIVEN
    Map<Class<?>, List<Object>> nonMatchingElementsByType = new LinkedHashMap<>();
    nonMatchingElementsByType.put(Number.class, list(6, 7.0, 8L));
    Class<?>[] unexpectedTypes = { Number.class };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).doesNotHaveAnyElementsOfTypes(unexpectedTypes));
    // THEN
    then(assertionError).hasMessage(shouldNotHaveAnyElementsOfTypes(ACTUAL, unexpectedTypes,
                                                                    nonMatchingElementsByType).create());
  }

}
