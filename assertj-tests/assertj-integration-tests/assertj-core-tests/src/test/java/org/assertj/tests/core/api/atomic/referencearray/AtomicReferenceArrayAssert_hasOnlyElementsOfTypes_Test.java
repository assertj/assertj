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
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldOnlyHaveElementsOfTypes.shouldOnlyHaveElementsOfTypes;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Lists.newArrayList;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.AtomicReferenceArray;

import org.junit.jupiter.api.Test;

/// @author Martin Winandy
class AtomicReferenceArrayAssert_hasOnlyElementsOfTypes_Test {

  private static final Object[] ELEMENTS = arrayOf(6, "Luke", 8L);
  private static final AtomicReferenceArray<Object> ACTUAL = new AtomicReferenceArray<>(ELEMENTS);

  @Test
  void should_pass_if_actual_has_only_elements_of_the_expected_types() {
    assertThat(ACTUAL).hasOnlyElementsOfTypes(Number.class, String.class)
                      .hasOnlyElementsOfTypes(Integer.class, Long.class, CharSequence.class)
                      .hasOnlyElementsOfTypes(Object.class);
  }

  @Test
  void should_throw_error_if_expected_types_are_null() {
    // GIVEN
    Class<?>[] types = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).hasOnlyElementsOfTypes(types));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasOnlyElementsOfTypes(String.class));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_has_elements_not_matching_any_of_the_expected_types() {
    // GIVEN
    Class<?>[] types = array(Integer.class, Long.class);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasOnlyElementsOfTypes(types));
    // THEN
    then(assertionError).hasMessage(shouldOnlyHaveElementsOfTypes(ELEMENTS, types, newArrayList("Luke")).create());
  }

}
