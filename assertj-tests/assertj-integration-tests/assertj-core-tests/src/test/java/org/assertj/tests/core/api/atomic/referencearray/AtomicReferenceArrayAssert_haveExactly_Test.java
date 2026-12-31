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
import static org.assertj.core.error.ElementsShouldHaveExactly.elementsShouldHaveExactly;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.AtomicReferenceArray;

import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_haveExactly_Test {

  private static final Condition<Object> NAME_STARTING_WITH_L = new Condition<>(value -> value.toString().startsWith("L"),
                                                                                "a name starting with L");

  @Test
  void should_pass_if_exactly_the_given_number_of_elements_satisfy_condition() {
    assertThat(new AtomicReferenceArray<>(arrayOf("Luke", "Yoda", "Leia"))).haveExactly(2, NAME_STARTING_WITH_L);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).haveExactly(2, NAME_STARTING_WITH_L));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_throw_error_if_condition_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = new AtomicReferenceArray<>(arrayOf("Luke", "Yoda", "Leia"));
    Condition<Object> condition = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(actual).haveExactly(2, condition));
    // THEN
    then(exception).hasMessage("The condition to evaluate should not be null");
  }

  @Test
  void should_fail_if_the_number_of_elements_satisfying_condition_differs() {
    // GIVEN
    Object[] elements = arrayOf("Luke", "Yoda", "Leia");
    AtomicReferenceArray<Object> actual = new AtomicReferenceArray<>(elements);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).haveExactly(1, NAME_STARTING_WITH_L));
    // THEN
    then(assertionError).hasMessage(elementsShouldHaveExactly(elements, 1, NAME_STARTING_WITH_L).create());
  }

}
