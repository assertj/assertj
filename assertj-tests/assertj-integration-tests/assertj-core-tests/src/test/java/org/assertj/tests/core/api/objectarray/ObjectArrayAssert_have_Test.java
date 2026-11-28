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
import static org.assertj.core.error.ElementsShouldHave.elementsShouldHave;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.util.Lists.list;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.Condition;
import org.assertj.tests.core.testkit.JediPowerCondition;
import org.junit.jupiter.api.Test;

/// @author Nicolas François
/// @author Mikhail Mazursky
/// @author Joel Costigliola
class ObjectArrayAssert_have_Test {

  private static final Condition<String> JEDI_POWER = new JediPowerCondition();

  @Test
  void should_pass_if_each_element_satisfies_condition() {
    assertThat(new String[] { "Yoda", "Luke" }).have(JEDI_POWER);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).have(JEDI_POWER));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_throw_error_if_condition_is_null() {
    // GIVEN
    String[] actual = { "Luke", "Yoda", "Leia" };
    Condition<String> condition = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(actual).have(condition));
    // THEN
    then(exception).hasMessage("The condition to evaluate should not be null");
  }

  @Test
  void should_fail_if_condition_is_not_met() {
    // GIVEN
    String[] actual = { "Yoda", "Luke", "Leia" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).have(JEDI_POWER));
    // THEN
    then(assertionError).hasMessage(elementsShouldHave(actual, list("Leia"), JEDI_POWER).create());
  }

}
