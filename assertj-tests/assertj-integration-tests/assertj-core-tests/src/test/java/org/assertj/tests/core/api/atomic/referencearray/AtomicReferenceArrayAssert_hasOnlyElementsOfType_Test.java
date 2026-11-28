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
import static org.assertj.core.error.ShouldHaveOnlyElementsOfType.shouldHaveOnlyElementsOfType;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.AtomicReferenceArray;

import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_hasOnlyElementsOfType_Test {

  private static final Object[] ELEMENTS = arrayOf(6, 7.0, 8L);
  private static final AtomicReferenceArray<Object> ACTUAL = new AtomicReferenceArray<>(ELEMENTS);

  @Test
  void should_pass_if_actual_has_only_elements_of_the_expected_type() {
    assertThat(ACTUAL).hasOnlyElementsOfType(Number.class)
                      .hasOnlyElementsOfType(Object.class);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasOnlyElementsOfType(Number.class));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_has_an_element_of_another_type() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasOnlyElementsOfType(Long.class));
    // THEN
    then(assertionError).hasMessage(shouldHaveOnlyElementsOfType(ELEMENTS, Long.class, Integer.class).create());
  }

  @Test
  void should_fail_if_actual_has_a_null_element() {
    // GIVEN
    Object[] elements = arrayOf(6, null);
    AtomicReferenceArray<Object> actual = new AtomicReferenceArray<>(elements);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasOnlyElementsOfType(Integer.class));
    // THEN
    then(assertionError).hasMessage(shouldHaveOnlyElementsOfType(elements, Integer.class, null).create());
  }

}
