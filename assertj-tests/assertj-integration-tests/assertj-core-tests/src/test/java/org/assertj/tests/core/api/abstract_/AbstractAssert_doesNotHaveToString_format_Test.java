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
package org.assertj.tests.core.api.abstract_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotHaveToString.shouldNotHaveToString;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.Person;
import org.junit.jupiter.api.Test;

/// @author Ashley Scopes
class AbstractAssert_doesNotHaveToString_format_Test {

  private static final Person ACTUAL = new Person("Yoda");

  @Test
  void should_pass_if_actual_toString_is_not_the_formatted_String() {
    assertThat(ACTUAL).doesNotHaveToString("Person[name='%s']", "Luke");
  }

  @Test
  void should_fail_if_actual_toString_is_the_formatted_String() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).doesNotHaveToString("Person[name='%s']", "Yoda"));
    // THEN
    then(assertionError).hasMessage(shouldNotHaveToString("Person[name='Yoda']").create());
  }

  @Test
  void should_throw_error_if_template_is_null() {
    // GIVEN
    String template = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(ACTUAL).doesNotHaveToString(template, "foo", "bar"));
    // THEN
    then(npe).hasMessage("The expectedStringTemplate must not be null");
  }

}
