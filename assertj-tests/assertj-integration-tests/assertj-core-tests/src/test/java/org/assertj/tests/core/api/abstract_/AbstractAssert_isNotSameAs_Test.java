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
import static org.assertj.core.error.ShouldNotBeSame.shouldNotBeSame;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.ArrayList;
import java.util.List;

import org.assertj.tests.core.testkit.Person;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Yvonne Wang
/// @author Mikhail Mazursky
/// @author Joel Costigliola
class AbstractAssert_isNotSameAs_Test {

  @Test
  void should_pass_if_actual_and_other_are_not_the_same_instance() {
    assertThat("Yoda").isNotSameAs("Luke");
  }

  @Test
  void should_pass_if_actual_and_other_are_equal_but_not_the_same_instance() {
    assertThat(new Person("Yoda")).isNotSameAs(new Person("Yoda"));
  }

  @Test
  void should_pass_if_actual_is_null_and_other_is_not() {
    // GIVEN
    Object actual = null;
    // WHEN/THEN
    assertThat(actual).isNotSameAs("Yoda");
  }

  @Test
  void should_be_loosely_typed1() {
    // GIVEN
    List<String> other = new ArrayList<>();
    List<? extends String> actual = new ArrayList<>();
    // WHEN/THEN
    assertThat(actual).isNotSameAs(other);
  }

  @Test
  void should_be_loosely_typed2() {
    // GIVEN
    List<? extends String> other = new ArrayList<>();
    List<? extends String> actual = new ArrayList<>();
    // WHEN/THEN
    assertThat(actual).isNotSameAs(other);
  }

  @Test
  void should_fail_if_actual_and_other_are_the_same_instance() {
    // GIVEN
    Person actual = new Person("Yoda");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotSameAs(actual));
    // THEN
    then(assertionError).hasMessage(shouldNotBeSame(actual).create());
  }

  @Test
  void should_fail_if_actual_and_other_are_null() {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotSameAs(null));
    // THEN
    then(assertionError).hasMessage(shouldNotBeSame(actual).create());
  }

}
