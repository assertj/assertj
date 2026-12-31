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
package org.assertj.tests.core.api.comparable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.Name;
import org.assertj.tests.core.testkit.Person;
import org.assertj.tests.core.testkit.PersonCaseInsensitiveNameComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Michal Kordas
class AbstractComparableAssert_isNotEqualByComparingTo_Test {

  private static final PersonCaseInsensitiveNameComparator CASE_INSENSITIVE_COMPARATOR = new PersonCaseInsensitiveNameComparator();

  @Test
  void should_pass_if_objects_are_not_equal_by_comparison() {
    assertThat(new Person("Han")).isNotEqualByComparingTo(new Person("Yoda"));
  }

  @Test
  void should_pass_if_objects_are_not_equal_by_comparison_whatever_custom_comparison_strategy_is() {
    assertThat(new Person("YODA")).usingComparator(CASE_INSENSITIVE_COMPARATOR).isNotEqualByComparingTo(new Person("Yoda"));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Person actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualByComparingTo(new Person("Yoda")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Person actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .isNotEqualByComparingTo(new Person("Yoda")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_objects_are_equal_by_comparison() {
    // GIVEN
    Person actual = new Person("Yoda");
    Person other = new Person("Yoda");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualByComparingTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other).create());
  }

  @Test
  void should_fail_if_objects_are_equal_by_comparison_but_not_by_equals() {
    // GIVEN
    Name actual = new Name("Yoda");
    Name other = new Name("YODA");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualByComparingTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other).create());
  }

  @Test
  void should_fail_if_objects_are_equal_by_comparison_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Person actual = new Person("Yoda");
    Person other = new Person("Yoda");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .isNotEqualByComparingTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other).create());
  }

}
