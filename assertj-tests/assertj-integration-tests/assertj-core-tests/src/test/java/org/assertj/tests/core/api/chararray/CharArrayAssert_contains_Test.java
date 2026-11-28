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
package org.assertj.tests.core.api.chararray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldContain.shouldContain;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.CharArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveCharacterComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class CharArrayAssert_contains_Test {

  private static final char[] ACTUAL = { 'a', 'b', 'c' };
  private static final Comparator<Character> CASE_INSENSITIVE_COMPARATOR = CaseInsensitiveCharacterComparator.INSTANCE;

  @Test
  void should_pass_if_actual_contains_given_values() {
    assertThat(ACTUAL).contains('a', 'b', 'c');
  }

  @Test
  void should_pass_if_actual_contains_given_values_in_different_order() {
    assertThat(ACTUAL).contains('c', 'a');
  }

  @Test
  void should_pass_if_actual_contains_given_values_even_if_duplicated() {
    assertThat(ACTUAL).contains('a', 'a', 'b');
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(emptyArray()).contains(emptyArray());
  }

  @Test
  void should_fail_if_array_of_values_to_look_for_is_empty_and_actual_is_not() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).contains(emptyArray()));
    // THEN
    then(assertionError).hasMessage(actualIsNotEmpty(ACTUAL).create());
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null() {
    // GIVEN
    char[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).contains(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    char[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).contains('a'));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values() {
    // GIVEN
    char[] expected = { 'a', 'b', 'd' };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).contains(expected));
    // THEN
    then(assertionError).hasMessage(shouldContain(ACTUAL, expected, newLinkedHashSet('d')).create());
  }

  @Test
  void should_pass_if_actual_contains_given_values_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR).contains('A', 'b', 'C');
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    char[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .contains('A'));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_according_to_custom_comparison_strategy() {
    // GIVEN
    char[] expected = { 'A', 'b', 'd' };
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .contains(expected));
    // THEN
    then(assertionError).hasMessage(shouldContain(ACTUAL, expected, newLinkedHashSet('d'), comparisonStrategy).create());
  }

}
