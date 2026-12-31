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
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.AlwaysDifferentComparator.alwaysDifferent;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import org.assertj.tests.core.testkit.Name;
import org.assertj.tests.core.testkit.Person;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Michal Kordas
class AbstractComparableAssert_isEqualByComparingTo_Test {

  @Test
  void should_pass_if_objects_are_equal_by_comparison() {
    assertThat(new Person("Yoda")).isEqualByComparingTo(new Person("Yoda"));
  }

  @Test
  void should_pass_if_objects_are_equal_by_comparison_but_not_by_equals() {
    // GIVEN
    Name actual = new Name("Yoda");
    Name other = new Name("YODA");
    // WHEN/THEN
    then(actual).isNotEqualTo(other)
                .isEqualByComparingTo(other);
  }

  @Test
  void should_pass_if_objects_are_equal_by_comparison_whatever_custom_comparison_strategy_is() {
    assertThat(new Name("Yoda")).usingComparator(alwaysDifferent()).isEqualByComparingTo(new Name("YODA"));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Person actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEqualByComparingTo(new Person("Yoda")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Person actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(alwaysEqual())
                                                                      .isEqualByComparingTo(new Person("Yoda")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_objects_are_not_equal_by_comparison() {
    // GIVEN
    Person actual = new Person("Luke");
    Person other = new Person("Yoda");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEqualByComparingTo(other));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), actual, other));
  }

  @Test
  void should_fail_if_objects_are_not_equal_by_comparison_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Person actual = new Person("Luke");
    Person other = new Person("Yoda");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(alwaysEqual())
                                                                      .isEqualByComparingTo(other));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), actual, other));
  }

}
