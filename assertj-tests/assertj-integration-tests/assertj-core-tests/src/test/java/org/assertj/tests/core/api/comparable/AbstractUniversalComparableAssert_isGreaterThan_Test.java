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

import static java.lang.String.CASE_INSENSITIVE_ORDER;
import static java.util.Comparator.comparing;
import static org.assertj.core.api.Assertions.assertThatComparable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

class AbstractUniversalComparableAssert_isGreaterThan_Test {

  private static final Comparator<Comparable<String>> CASE_INSENSITIVE_COMPARATOR = comparing(Object::toString,
                                                                                              CASE_INSENSITIVE_ORDER);
  private static final String CASE_INSENSITIVE_DESCRIPTION = "case insensitive comparator";
  private static final ComparatorBasedComparisonStrategy CASE_INSENSITIVE_STRATEGY = new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR,
                                                                                                                           CASE_INSENSITIVE_DESCRIPTION);

  @Test
  void should_pass_if_actual_is_greater_than_other() {
    assertThatComparable("Luke").isGreaterThan("Han");
  }

  @Test
  void should_pass_if_actual_is_greater_than_other_according_to_custom_comparison_strategy() {
    assertThatComparable("Luke").usingComparator(CASE_INSENSITIVE_COMPARATOR, CASE_INSENSITIVE_DESCRIPTION).isGreaterThan("han");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Comparable<String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).isGreaterThan("Yoda"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Comparable<String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR,
                                                                                                 CASE_INSENSITIVE_DESCRIPTION)
                                                                                .isGreaterThan("Yoda"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other() {
    // GIVEN
    Comparable<String> actual = "Yoda";
    String other = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).isGreaterThan(other));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(actual, other).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_other() {
    // GIVEN
    Comparable<String> actual = "Han";
    String other = "Luke";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).isGreaterThan(other));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(actual, other).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_according_to_custom_comparison_strategy() {
    // GIVEN
    Comparable<String> actual = "Luke";
    String other = "luke";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR,
                                                                                                 CASE_INSENSITIVE_DESCRIPTION)
                                                                                .isGreaterThan(other));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(actual, other, CASE_INSENSITIVE_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_other_according_to_custom_comparison_strategy() {
    // GIVEN
    Comparable<String> actual = "luke";
    String other = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR,
                                                                                                 CASE_INSENSITIVE_DESCRIPTION)
                                                                                .isGreaterThan(other));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(actual, other, CASE_INSENSITIVE_STRATEGY).create());
  }

}
