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
package org.assertj.tests.core.api.iterable;

import static java.lang.String.CASE_INSENSITIVE_ORDER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveAllElementsEqual.shouldHaveAllElementsEqual;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.junit.jupiter.api.Test;

class IterableAssert_allElementsAreEqual_Test {

  @Test
  void should_pass_if_all_elements_are_equal() {
    assertThat(List.of("Yoda", "Yoda", "Yoda")).allElementsAreEqual();
  }

  @Test
  void should_pass_if_actual_has_only_one_element() {
    assertThat(List.of("Yoda")).allElementsAreEqual();
  }

  @Test
  void should_pass_if_actual_is_empty() {
    assertThat(List.of()).allElementsAreEqual();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    List<String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).allElementsAreEqual());
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_and_report_all_elements_that_are_not_equal_to_the_first() {
    // GIVEN
    List<String> actual = List.of("Yoda", "Yoda", "Luke", "Yoda", "Leia");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).allElementsAreEqual());
    // THEN
    then(assertionError).hasMessage(shouldHaveAllElementsEqual(actual, "Yoda", List.of("Luke", "Leia"),
                                                               StandardComparisonStrategy.instance()).create());
  }

  @Test
  void should_pass_if_all_elements_are_equal_according_to_custom_comparator() {
    assertThat(List.of("Yoda", "YODA", "yoda")).usingElementComparator(CASE_INSENSITIVE_ORDER)
                                               .allElementsAreEqual();
  }

  @Test
  void should_fail_if_elements_are_not_equal_according_to_custom_comparator() {
    // GIVEN
    List<String> actual = List.of("Yoda", "YODA", "Luke");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(CASE_INSENSITIVE_ORDER)
                                                                      .allElementsAreEqual());
    // THEN
    then(assertionError).hasMessage(shouldHaveAllElementsEqual(actual, "Yoda", List.of("Luke"),
                                                               new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_ORDER)).create());
  }

}
