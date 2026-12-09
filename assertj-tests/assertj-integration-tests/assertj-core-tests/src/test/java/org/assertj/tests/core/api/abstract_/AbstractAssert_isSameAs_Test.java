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
import static org.assertj.core.error.ShouldBeSame.shouldBeSame;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.ArrayList;
import java.util.List;

import org.assertj.tests.core.testkit.Person;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Mikhail Mazursky
/// @author Joel Costigliola
class AbstractAssert_isSameAs_Test {

  @Test
  void should_pass_if_actual_and_expected_are_the_same_instance() {
    // GIVEN
    Person actual = new Person("Yoda");
    // WHEN/THEN
    assertThat(actual).isSameAs(actual);
  }

  @Test
  void should_pass_if_actual_and_expected_are_null() {
    // GIVEN
    Object actual = null;
    // WHEN/THEN
    assertThat(actual).isSameAs(null);
  }

  @Test
  void should_be_loosely_typed1() {
    // GIVEN
    List<String> expected = new ArrayList<>();
    List<? extends String> actual = expected;
    // WHEN/THEN
    assertThat(actual).isSameAs(expected);
  }

  @Test
  void should_be_loosely_typed2() {
    // GIVEN
    List<? extends String> expected = new ArrayList<>();
    List<? extends String> actual = expected;
    // WHEN/THEN
    assertThat(actual).isSameAs(expected);
  }

  @Test
  void should_fail_if_actual_and_expected_are_equal_but_not_the_same_instance() {
    // GIVEN
    Person actual = new Person("Yoda");
    Person expected = new Person("Yoda");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSameAs(expected));
    // THEN
    then(assertionError).hasMessage(shouldBeSame(actual, expected).create());
  }

  @Test
  void should_fail_if_actual_is_null_and_expected_is_not() {
    // GIVEN
    Object actual = null;
    Person expected = new Person("Yoda");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSameAs(expected));
    // THEN
    then(assertionError).hasMessage(shouldBeSame(actual, expected).create());
  }

}
