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
package org.assertj.tests.core.api.atomic.referencearray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotHaveAnyElementsOfTypes.shouldNotHaveAnyElementsOfTypes;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReferenceArray;

import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_doesNotHaveAnyElementsOfTypes_Test {

  private static final Object[] ELEMENTS = arrayOf(6, "Luke", 8L);
  private static final AtomicReferenceArray<Object> ACTUAL = new AtomicReferenceArray<>(ELEMENTS);

  @Test
  void should_pass_if_actual_does_not_have_any_elements_of_the_unexpected_types() {
    assertThat(ACTUAL).doesNotHaveAnyElementsOfTypes(Double.class, Float.class);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotHaveAnyElementsOfTypes(String.class));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_has_elements_of_the_unexpected_types() {
    // GIVEN
    Class<?>[] unexpectedTypes = array(Number.class, Double.class, String.class);
    Map<Class<?>, List<Object>> nonMatchingElementsByType = new LinkedHashMap<>();
    nonMatchingElementsByType.put(Number.class, List.of(6, 8L));
    nonMatchingElementsByType.put(String.class, List.of("Luke"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).doesNotHaveAnyElementsOfTypes(unexpectedTypes));
    // THEN
    then(assertionError).hasMessage(shouldNotHaveAnyElementsOfTypes(ELEMENTS, unexpectedTypes,
                                                                    nonMatchingElementsByType).create());
  }

}
