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
package org.assertj.tests.core.api.iterable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveExactlyTypes.elementsTypesDifferAtIndex;
import static org.assertj.core.error.ShouldHaveExactlyTypes.shouldHaveTypes;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.junit.jupiter.api.Test;

class IterableAssert_hasExactlyElementsOfTypes_Test {

  private static final List<Object> ACTUAL = List.of(1, "a", 2.0);

  @Test
  void should_pass_if_actual_has_exactly_elements_of_the_expected_types_in_order() {
    assertThat(ACTUAL).hasExactlyElementsOfTypes(Integer.class, String.class, Double.class);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    List<Object> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasExactlyElementsOfTypes(Integer.class));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_elements_types_are_in_a_different_order() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasExactlyElementsOfTypes(String.class, Integer.class,
                                                                                                 Double.class));
    // THEN
    then(assertionError).hasMessage(elementsTypesDifferAtIndex(1, String.class, 0).create());
  }

  @Test
  void should_fail_if_actual_elements_types_differ_from_expected_types() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasExactlyElementsOfTypes(Integer.class, String.class,
                                                                                                 Long.class));
    // THEN
    then(assertionError).hasMessage(shouldHaveTypes(ACTUAL.toArray(), List.of(Integer.class, String.class, Long.class),
                                                    List.of(Long.class), List.of(Double.class)).create());
  }

}
