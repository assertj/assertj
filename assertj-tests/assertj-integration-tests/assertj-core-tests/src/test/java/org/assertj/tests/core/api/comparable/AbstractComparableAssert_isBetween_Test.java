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
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeBetween.shouldBeBetween;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.Name;
import org.assertj.tests.core.testkit.Person;
import org.assertj.tests.core.testkit.PersonCaseInsensitiveNameComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class AbstractComparableAssert_isBetween_Test {

  private static final PersonCaseInsensitiveNameComparator CASE_INSENSITIVE_COMPARATOR = new PersonCaseInsensitiveNameComparator();
  private static final ComparatorBasedComparisonStrategy CASE_INSENSITIVE_STRATEGY = new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR);

  @Test
  void should_pass_if_actual_is_between_start_and_end() {
    assertThat(new Person("Luke")).isBetween(new Person("Han"), new Person("Yoda"));
  }

  @Test
  void should_pass_if_actual_is_equal_to_start() {
    assertThat(new Person("Han")).isBetween(new Person("Han"), new Person("Yoda"));
  }

  @Test
  void should_pass_if_actual_is_equal_to_end() {
    assertThat(new Person("Yoda")).isBetween(new Person("Han"), new Person("Yoda"));
  }

  @Test
  void should_pass_if_start_is_equal_to_end() {
    assertThat(new Person("Luke")).isBetween(new Person("Luke"), new Person("Luke"));
  }

  @Test
  void should_pass_if_actual_start_and_end_are_equal_by_comparison_but_not_by_equals() {
    // GIVEN
    Name actual = new Name("luke");
    Name start = new Name("Luke");
    Name end = new Name("LUKE");
    // WHEN/THEN
    then(actual).isBetween(start, end);
  }

  @Test
  void should_pass_if_actual_is_between_start_and_end_according_to_custom_comparison_strategy() {
    assertThat(new Person("luke")).usingComparator(CASE_INSENSITIVE_COMPARATOR).isBetween(new Person("Han"), new Person("Yoda"));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Person actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isBetween(new Person("Han"), new Person("Yoda")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Person actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .isBetween(new Person("Han"), new Person("Yoda")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_start_is_null() {
    // GIVEN
    Person start = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(new Person("Luke")).isBetween(start, new Person("Yoda")));
    // THEN
    then(exception).hasMessage("The start range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_end_is_null() {
    // GIVEN
    Person end = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(new Person("Luke")).isBetween(new Person("Han"), end));
    // THEN
    then(exception).hasMessage("The end range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_actual_is_less_than_start() {
    // GIVEN
    Person actual = new Person("Han");
    Person start = new Person("Luke");
    Person end = new Person("Yoda");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, true, true).create());
  }

  @Test
  void should_fail_if_actual_is_greater_than_end() {
    // GIVEN
    Person actual = new Person("Yoda");
    Person start = new Person("Han");
    Person end = new Person("Luke");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, true, true).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_start_according_to_custom_comparison_strategy() {
    // GIVEN
    Person actual = new Person("han");
    Person start = new Person("Luke");
    Person end = new Person("Yoda");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .isBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, true, true, CASE_INSENSITIVE_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_greater_than_end_according_to_custom_comparison_strategy() {
    // GIVEN
    Person actual = new Person("yoda");
    Person start = new Person("Han");
    Person end = new Person("Luke");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .isBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, true, true, CASE_INSENSITIVE_STRATEGY).create());
  }

  @Test
  void should_fail_if_end_is_less_than_start() {
    // GIVEN
    Person start = new Person("Yoda");
    Person end = new Person("Han");
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(new Person("Luke")).isBetween(start, end));
    // THEN
    then(exception).hasMessage("The end value <Person[name='Han']> must not be less than the start value <Person[name='Yoda']>!");
  }

  @Test
  void should_fail_if_end_is_less_than_start_according_to_custom_comparison_strategy() {
    // GIVEN
    Person start = new Person("Yoda");
    Person end = new Person("luke");
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(new Person("Luke")).usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                                      .isBetween(start, end));
    // THEN
    then(exception).hasMessage("The end value <Person[name='luke']> must not be less than the start value <Person[name='Yoda']> (using PersonCaseInsensitiveNameComparator)!");
  }

}
