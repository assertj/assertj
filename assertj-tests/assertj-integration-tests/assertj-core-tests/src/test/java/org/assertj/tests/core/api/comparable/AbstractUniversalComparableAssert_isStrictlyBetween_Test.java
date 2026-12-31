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
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeBetween.shouldBeBetween;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

class AbstractUniversalComparableAssert_isStrictlyBetween_Test {

  private static final Comparator<Comparable<String>> CASE_INSENSITIVE_COMPARATOR = comparing(Object::toString,
                                                                                              CASE_INSENSITIVE_ORDER);
  private static final String CASE_INSENSITIVE_DESCRIPTION = "case insensitive comparator";
  private static final ComparatorBasedComparisonStrategy CASE_INSENSITIVE_STRATEGY = new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR,
                                                                                                                           CASE_INSENSITIVE_DESCRIPTION);

  @Test
  void should_pass_if_actual_is_between_start_and_end() {
    assertThatComparable("Luke").isStrictlyBetween("Han", "Yoda");
  }

  @Test
  void should_pass_if_actual_is_between_start_and_end_according_to_custom_comparison_strategy() {
    assertThatComparable("luke").usingComparator(CASE_INSENSITIVE_COMPARATOR, CASE_INSENSITIVE_DESCRIPTION)
                                .isStrictlyBetween("Han", "Yoda");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Comparable<String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).isStrictlyBetween("Han", "Yoda"));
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
                                                                                .isStrictlyBetween("Han", "Yoda"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_start_is_null() {
    // GIVEN
    String start = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThatComparable("Luke").isStrictlyBetween(start, "Yoda"));
    // THEN
    then(exception).hasMessage("The start range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_end_is_null() {
    // GIVEN
    String end = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThatComparable("Luke").isStrictlyBetween("Han", end));
    // THEN
    then(exception).hasMessage("The end range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_actual_is_equal_to_start() {
    // GIVEN
    Comparable<String> actual = "Han";
    String start = "Han";
    String end = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).isStrictlyBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_end() {
    // GIVEN
    Comparable<String> actual = "Yoda";
    String start = "Han";
    String end = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).isStrictlyBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_start() {
    // GIVEN
    Comparable<String> actual = "Han";
    String start = "Luke";
    String end = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).isStrictlyBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_greater_than_end() {
    // GIVEN
    Comparable<String> actual = "Yoda";
    String start = "Han";
    String end = "Luke";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).isStrictlyBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_start_according_to_custom_comparison_strategy() {
    // GIVEN
    Comparable<String> actual = "han";
    String start = "Han";
    String end = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR,
                                                                                                 CASE_INSENSITIVE_DESCRIPTION)
                                                                                .isStrictlyBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, false, false, CASE_INSENSITIVE_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_start_according_to_custom_comparison_strategy() {
    // GIVEN
    Comparable<String> actual = "han";
    String start = "Luke";
    String end = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR,
                                                                                                 CASE_INSENSITIVE_DESCRIPTION)
                                                                                .isStrictlyBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, false, false, CASE_INSENSITIVE_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_greater_than_end_according_to_custom_comparison_strategy() {
    // GIVEN
    Comparable<String> actual = "yoda";
    String start = "Han";
    String end = "Luke";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR,
                                                                                                 CASE_INSENSITIVE_DESCRIPTION)
                                                                                .isStrictlyBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, false, false, CASE_INSENSITIVE_STRATEGY).create());
  }

  @Test
  void should_fail_if_end_is_less_than_start() {
    // GIVEN
    String start = "Yoda";
    String end = "Han";
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThatComparable("Luke").isStrictlyBetween(start, end));
    // THEN
    then(exception).hasMessage("The end value <Han> must not be less than or equal to the start value <Yoda>!");
  }

  @Test
  void should_fail_if_end_is_equal_to_start() {
    // GIVEN
    String start = "Luke";
    String end = "Luke";
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThatComparable("Luke").isStrictlyBetween(start, end));
    // THEN
    then(exception).hasMessage("The end value <Luke> must not be less than or equal to the start value <Luke>!");
  }

  @Test
  void should_fail_if_end_is_less_than_start_according_to_custom_comparison_strategy() {
    // GIVEN
    String start = "Yoda";
    String end = "luke";
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThatComparable("Luke").usingComparator(CASE_INSENSITIVE_COMPARATOR,
                                                                                                     CASE_INSENSITIVE_DESCRIPTION)
                                                                                    .isStrictlyBetween(start, end));
    // THEN
    then(exception).hasMessage("The end value <luke> must not be less than or equal to the start value <Yoda> (using 'case insensitive comparator')!");
  }

}
