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
import static org.assertj.core.error.ShouldBeLessOrEqual.shouldBeLessOrEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.Name;
import org.assertj.tests.core.testkit.Person;
import org.assertj.tests.core.testkit.PersonCaseInsensitiveNameComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class AbstractComparableAssert_isLessThanOrEqualTo_Test {

  private static final PersonCaseInsensitiveNameComparator CASE_INSENSITIVE_COMPARATOR = new PersonCaseInsensitiveNameComparator();
  private static final ComparatorBasedComparisonStrategy CASE_INSENSITIVE_STRATEGY = new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR);

  @Test
  void should_pass_if_actual_is_less_than_other() {
    assertThat(new Person("Han")).isLessThanOrEqualTo(new Person("Luke"));
  }

  @Test
  void should_pass_if_actual_is_equal_to_other() {
    assertThat(new Person("Luke")).isLessThanOrEqualTo(new Person("Luke"));
  }

  @Test
  void should_pass_if_actual_is_less_than_other_according_to_custom_comparison_strategy() {
    assertThat(new Person("han")).usingComparator(CASE_INSENSITIVE_COMPARATOR).isLessThanOrEqualTo(new Person("Luke"));
  }

  @Test
  void should_pass_if_actual_is_equal_to_other_according_to_custom_comparison_strategy() {
    assertThat(new Person("luke")).usingComparator(CASE_INSENSITIVE_COMPARATOR).isLessThanOrEqualTo(new Person("Luke"));
  }

  @Test
  void should_pass_if_actual_is_equal_to_other_by_comparison_but_not_by_equals() {
    // GIVEN
    Name actual = new Name("Luke");
    Name other = new Name("LUKE");
    // WHEN/THEN
    then(actual).isNotEqualTo(other)
                .isLessThanOrEqualTo(other);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Person actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isLessThanOrEqualTo(new Person("Yoda")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Person actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .isLessThanOrEqualTo(new Person("Yoda")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_greater_than_other() {
    // GIVEN
    Person actual = new Person("Luke");
    Person other = new Person("Han");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isLessThanOrEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldBeLessOrEqual(actual, other).create());
  }

  @Test
  void should_fail_if_actual_is_greater_than_other_according_to_custom_comparison_strategy() {
    // GIVEN
    Person actual = new Person("Yoda");
    Person other = new Person("luke");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .isLessThanOrEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldBeLessOrEqual(actual, other, CASE_INSENSITIVE_STRATEGY).create());
  }

}
