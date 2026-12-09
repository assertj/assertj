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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotHaveToString.shouldNotHaveToString;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.Person;
import org.junit.jupiter.api.Test;

class AbstractAssert_doesNotHaveToString_Test {

  private static final Person ACTUAL = new Person("Yoda");

  private static final Object NULL_TO_STRING = new Object() {
    @Override
    public String toString() {
      return null;
    }
  };

  @Test
  void should_pass_if_actual_toString_is_not_the_other_String() {
    assertThat(ACTUAL).doesNotHaveToString("Person[name='Luke']");
  }

  @Test
  void should_pass_if_other_String_is_null() {
    assertThat(ACTUAL).doesNotHaveToString(null);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotHaveToString("foo"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_toString_is_the_other_String() {
    // GIVEN
    String otherToString = "Person[name='Yoda']";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).doesNotHaveToString(otherToString));
    // THEN
    then(assertionError).hasMessage(shouldNotHaveToString(otherToString).create());
  }

  @Test
  void should_pass_if_actual_toString_is_null_and_other_String_is_not() {
    assertThat(NULL_TO_STRING).doesNotHaveToString("foo");
  }

  @Test
  void should_fail_if_actual_toString_is_null_and_other_String_is_null() {
    // GIVEN
    String otherToString = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(NULL_TO_STRING).doesNotHaveToString(otherToString));
    // THEN
    then(assertionError).hasMessage(shouldNotHaveToString(otherToString).create());
  }

}
