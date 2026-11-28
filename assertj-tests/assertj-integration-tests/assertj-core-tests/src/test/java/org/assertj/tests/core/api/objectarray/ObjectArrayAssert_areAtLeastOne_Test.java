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
import static org.assertj.core.error.ElementsShouldBeAtLeast.elementsShouldBeAtLeast;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.Condition;
import org.assertj.tests.core.testkit.JediCondition;
import org.junit.jupiter.api.Test;

class ObjectArrayAssert_areAtLeastOne_Test {

  private static final Condition<String> JEDI = new JediCondition();

  @Test
  void should_pass_if_one_element_satisfies_condition() {
    assertThat(new String[] { "Yoda", "Solo", "Leia" }).areAtLeastOne(JEDI);
  }

  @Test
  void should_pass_if_all_elements_satisfy_condition() {
    assertThat(new String[] { "Yoda", "Luke", "Obiwan" }).areAtLeastOne(JEDI);
  }

  @Test
  void should_fail_if_no_element_satisfies_condition() {
    // GIVEN
    String[] actual = { "Solo", "Leia" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).areAtLeastOne(JEDI));
    // THEN
    then(assertionError).hasMessage(elementsShouldBeAtLeast(actual, 1, JEDI).create());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).areAtLeastOne(JEDI));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_throw_error_if_condition_is_null() {
    // GIVEN
    String[] actual = { "Yoda", "Luke" };
    Condition<String> condition = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(actual).areAtLeastOne(condition));
    // THEN
    then(exception).hasMessage("The condition to evaluate should not be null");
  }

}
