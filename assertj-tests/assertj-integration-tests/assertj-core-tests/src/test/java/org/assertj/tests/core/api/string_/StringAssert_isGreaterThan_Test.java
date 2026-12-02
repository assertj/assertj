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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

class StringAssert_isGreaterThan_Test {

  private static final ComparatorBasedComparisonStrategy CASE_INSENSITIVE_STRATEGY = new ComparatorBasedComparisonStrategy(CaseInsensitiveStringComparator.INSTANCE);

  @Test
  void should_pass_if_actual_is_greater_than_other() {
    assertThat("Luke").isGreaterThan("Han");
  }

  @Test
  void should_pass_if_actual_is_greater_than_other_according_to_custom_comparison_strategy() {
    assertThat("Luke").usingComparator(CaseInsensitiveStringComparator.INSTANCE).isGreaterThan("han");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isGreaterThan("Yoda"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    String actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                      .isGreaterThan("Yoda"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other() {
    // GIVEN
    String actual = "Yoda";
    String other = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isGreaterThan(other));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(actual, other).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_other() {
    // GIVEN
    String actual = "Han";
    String other = "Luke";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isGreaterThan(other));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(actual, other).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_according_to_custom_comparison_strategy() {
    // GIVEN
    String actual = "Luke";
    String other = "luke";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                      .isGreaterThan(other));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(actual, other, CASE_INSENSITIVE_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_less_than_other_according_to_custom_comparison_strategy() {
    // GIVEN
    String actual = "luke";
    String other = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                      .isGreaterThan(other));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(actual, other, CASE_INSENSITIVE_STRATEGY).create());
  }

}
