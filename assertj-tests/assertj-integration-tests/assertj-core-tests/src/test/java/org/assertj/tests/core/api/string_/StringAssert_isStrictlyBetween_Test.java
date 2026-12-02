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
package org.assertj.tests.core.api.string_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeBetween.shouldBeBetween;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

class StringAssert_isStrictlyBetween_Test {

  private static final ComparatorBasedComparisonStrategy CASE_INSENSITIVE_STRATEGY = new ComparatorBasedComparisonStrategy(CaseInsensitiveStringComparator.INSTANCE);

  @Test
  void should_pass_if_actual_is_between_start_and_end() {
    assertThat("Luke").isStrictlyBetween("Han", "Yoda");
  }

  @Test
  void should_pass_if_actual_is_between_start_and_end_according_to_custom_comparison_strategy() {
    assertThat("luke").usingComparator(CaseInsensitiveStringComparator.INSTANCE).isStrictlyBetween("Han", "Yoda");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isStrictlyBetween("Han", "Yoda"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    String actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                      .isStrictlyBetween("Han", "Yoda"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_start_is_null() {
    // GIVEN
    String start = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat("Luke").isStrictlyBetween(start, "Yoda"));
    // THEN
    then(exception).hasMessage("The start range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_end_is_null() {
    // GIVEN
    String end = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat("Luke").isStrictlyBetween("Han", end));
    // THEN
    then(exception).hasMessage("The end range to compare actual with should not be null");
  }

  @Test
  void should_fail_if_actual_is_equal_to_start() {
    // GIVEN
    String actual = "Han";
    String start = "Han";
    String end = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isStrictlyBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_end() {
    // GIVEN
    String actual = "Yoda";
    String start = "Han";
    String end = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isStrictlyBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_start() {
    // GIVEN
    String actual = "Han";
    String start = "Luke";
    String end = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isStrictlyBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_greater_than_end() {
    // GIVEN
    String actual = "Yoda";
    String start = "Han";
    String end = "Luke";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isStrictlyBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, false, false).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_start_according_to_custom_comparison_strategy() {
    // GIVEN
    String actual = "han";
    String start = "Han";
    String end = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                      .isStrictlyBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, false, false, CASE_INSENSITIVE_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_start_according_to_custom_comparison_strategy() {
    // GIVEN
    String actual = "han";
    String start = "Luke";
    String end = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                      .isStrictlyBetween(start, end));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(actual, start, end, false, false, CASE_INSENSITIVE_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_greater_than_end_according_to_custom_comparison_strategy() {
    // GIVEN
    String actual = "yoda";
    String start = "Han";
    String end = "Luke";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CaseInsensitiveStringComparator.INSTANCE)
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
    var exception = catchIllegalArgumentException(() -> assertThat("Luke").isStrictlyBetween(start, end));
    // THEN
    then(exception).hasMessage("The end value <Han> must not be less than or equal to the start value <Yoda>!");
  }

  @Test
  void should_fail_if_end_is_equal_to_start() {
    // GIVEN
    String start = "Luke";
    String end = "Luke";
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat("Luke").isStrictlyBetween(start, end));
    // THEN
    then(exception).hasMessage("The end value <Luke> must not be less than or equal to the start value <Luke>!");
  }

  @Test
  void should_fail_if_end_is_less_than_start_according_to_custom_comparison_strategy() {
    // GIVEN
    String start = "Yoda";
    String end = "luke";
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat("Luke").usingComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                          .isStrictlyBetween(start, end));
    // THEN
    then(exception).hasMessage("The end value <luke> must not be less than or equal to the start value <Yoda> (using CaseInsensitiveStringComparator)!");
  }

}
