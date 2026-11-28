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
package org.assertj.tests.core.api.objectarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContainSequence.shouldContainSequence;
import static org.assertj.core.internal.ErrorMessages.nullSequence;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

/// @author Chris Arnott
class ObjectArrayAssert_containsSequence_List_Test {

  private static final String[] ACTUAL = { "Yoda", "Luke", "Leia", "Obi-Wan" };

  @Test
  void should_throw_error_if_sequence_is_null() {
    // GIVEN
    List<String> sequence = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsSequence(sequence));
    // THEN
    then(exception).hasMessage(nullSequence());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsSequence(List.of("Yoda")));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_pass_if_actual_contains_sequence() {
    assertThat(ACTUAL).containsSequence(List.of("Luke", "Leia"));
  }

  @Test
  void should_pass_if_actual_and_given_values_are_empty() {
    assertThat(new String[0]).containsSequence(List.of());
  }

  @Test
  void should_fail_if_actual_does_not_contain_whole_sequence() {
    // GIVEN
    List<String> sequence = List.of("Luke", "Yoda");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsSequence(sequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(ACTUAL, sequence.toArray()).create());
  }

  @Test
  void should_pass_if_actual_contains_sequence_according_to_custom_comparison_strategy() {
    assertThat(ACTUAL).usingElementComparator(CaseInsensitiveStringComparator.INSTANCE)
                      .containsSequence(List.of("LUKE", "LeiA"));
  }

  @Test
  void should_fail_if_actual_does_not_contain_whole_sequence_according_to_custom_comparison_strategy() {
    // GIVEN
    List<String> sequence = List.of("LUKE", "YODA");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingElementComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                      .containsSequence(sequence));
    // THEN
    then(assertionError).hasMessage(shouldContainSequence(ACTUAL, sequence.toArray(),
                                                          new ComparatorBasedComparisonStrategy(CaseInsensitiveStringComparator.INSTANCE)).create());
  }

}
