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

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveExactlyTypes.elementsTypesDifferAtIndex;
import static org.assertj.core.error.ShouldHaveExactlyTypes.shouldHaveTypes;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;
import java.util.concurrent.atomic.AtomicReferenceArray;

import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_hasExactlyElementsOfTypes_Test {

  private static final Object[] ELEMENTS = arrayOf(6, "Luke", 8L);
  private static final AtomicReferenceArray<Object> ACTUAL = new AtomicReferenceArray<>(ELEMENTS);

  @Test
  void should_pass_if_actual_has_exactly_elements_of_the_expected_types_in_order() {
    assertThat(ACTUAL).hasExactlyElementsOfTypes(Integer.class, String.class, Long.class);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasExactlyElementsOfTypes(String.class));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_elements_types_are_not_exactly_the_expected_ones() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasExactlyElementsOfTypes(Integer.class, String.class,
                                                                                                 Double.class));
    // THEN
    then(assertionError).hasMessage(shouldHaveTypes(ELEMENTS, List.<Class<?>> of(Integer.class, String.class, Double.class),
                                                    List.<Class<?>> of(Double.class), List.<Class<?>> of(Long.class)).create());
  }

  @Test
  void should_fail_if_actual_has_more_elements_than_expected_types() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasExactlyElementsOfTypes(Integer.class, String.class));
    // THEN
    then(assertionError).hasMessage(shouldHaveTypes(ELEMENTS, List.<Class<?>> of(Integer.class, String.class), emptyList(),
                                                    List.<Class<?>> of(Long.class)).create());
  }

  @Test
  void should_fail_if_actual_elements_types_are_not_in_the_expected_order() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasExactlyElementsOfTypes(String.class, Integer.class,
                                                                                                 Long.class));
    // THEN
    then(assertionError).hasMessage(elementsTypesDifferAtIndex(6, String.class, 0).create());
  }

}
