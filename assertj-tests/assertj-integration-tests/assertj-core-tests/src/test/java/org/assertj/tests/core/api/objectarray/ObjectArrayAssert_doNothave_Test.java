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
import static org.assertj.core.error.ElementsShouldNotHave.elementsShouldNotHave;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.util.Lists.list;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.Condition;
import org.assertj.tests.core.testkit.JediPowerCondition;
import org.junit.jupiter.api.Test;

/// @author Nicolas François
/// @author Mikhail Mazursky
/// @author Joel Costigliola
class ObjectArrayAssert_doNothave_Test {

  private static final Condition<String> JEDI_POWER = new JediPowerCondition();

  @Test
  void should_pass_if_no_element_satisfies_condition() {
    assertThat(new String[] { "Solo", "Leia" }).doNotHave(JEDI_POWER);
  }

  @Test
  void should_pass_if_no_element_satisfies_condition_with_other_values() {
    assertThat(new String[] { "Darth Vader", "Leia" }).doNotHave(JEDI_POWER);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doNotHave(JEDI_POWER));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_throw_error_if_condition_is_null() {
    // GIVEN
    String[] actual = { "Luke", "Yoda", "Leia" };
    Condition<String> condition = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(actual).doNotHave(condition));
    // THEN
    then(exception).hasMessage("The condition to evaluate should not be null");
  }

  @Test
  void should_fail_if_condition_is_met() {
    // GIVEN
    String[] actual = { "Solo", "Leia", "Yoda" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doNotHave(JEDI_POWER));
    // THEN
    then(assertionError).hasMessage(elementsShouldNotHave(actual, list("Yoda"), JEDI_POWER).create());
  }

  @Test
  void should_fail_if_condition_is_met_with_other_values() {
    // GIVEN
    String[] actual = { "Darth Vader", "Leia", "Yoda" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doNotHave(JEDI_POWER));
    // THEN
    then(assertionError).hasMessage(elementsShouldNotHave(actual, list("Yoda"), JEDI_POWER).create());
  }

}
