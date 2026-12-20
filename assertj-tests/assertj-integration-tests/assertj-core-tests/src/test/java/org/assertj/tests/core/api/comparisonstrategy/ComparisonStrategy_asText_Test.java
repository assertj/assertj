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
package org.assertj.tests.core.api.comparisonstrategy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.Lists.list;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.Comparator;
import java.util.HashSet;
import java.util.stream.Stream;

import org.assertj.core.api.comparisonstrategy.AtomicReferenceArrayElementComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.IterableElementComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ObjectArrayElementComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.core.presentation.Representation;
import org.assertj.core.presentation.StandardRepresentation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ComparisonStrategy_asText_Test {

  private static final Comparator<String> COMPARATOR = new Comparator<>() {
    @Override
    public int compare(String s1, String s2) {
      return s1.compareTo(s2);
    }

    @Override
    public String toString() {
      return "default description";
    }
  };

  private static final Representation REPRESENTATION = new StandardRepresentation() {
    @Override
    protected String toStringOf(Comparator<?> comparator) {
      return "custom description";
    }
  };

  @ParameterizedTest
  @MethodSource
  void should_describe_comparator_with_representation(ComparisonStrategy strategy, String defaultText, String customText) {
    then(strategy.asText()).isEqualTo(defaultText);
    then(strategy.asText(REPRESENTATION)).isEqualTo(customText);
  }

  static Stream<Arguments> should_describe_comparator_with_representation() {
    String elements = "when comparing elements using ";
    return Stream.of(arguments(StandardComparisonStrategy.instance(), "", ""),
                     arguments(new ComparatorBasedComparisonStrategy(COMPARATOR),
                               "when comparing values using default description",
                               "when comparing values using custom description"),
                     arguments(new IterableElementComparisonStrategy<>(COMPARATOR),
                               elements + "default description", elements + "custom description"),
                     arguments(new ObjectArrayElementComparisonStrategy<>(COMPARATOR),
                               elements + "default description", elements + "custom description"),
                     arguments(new AtomicReferenceArrayElementComparisonStrategy<>(COMPARATOR),
                               elements + "default description", elements + "custom description"));
  }

  @Test
  void should_honor_assertion_representation_in_error_message() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(list("a")).withRepresentation(REPRESENTATION)
                                                                         .usingElementComparator(COMPARATOR)
                                                                         .contains("b"));
    // THEN
    then(assertionError).hasMessageContaining("when comparing values using custom description");
  }

  @Test
  void should_honor_assertion_representation_in_contains_subsequence_error_message() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(list("a")).withRepresentation(REPRESENTATION)
                                                                         .usingElementComparator(COMPARATOR)
                                                                         .containsSubsequence("b"));
    // THEN
    then(assertionError).hasMessageEndingWith("when comparing values using custom description");
  }

  @Test
  void should_let_hash_set_strategy_describe_itself_in_contains_subsequence_error_message() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new HashSet<>(list("a"))).containsSubsequence("b"));
    // THEN
    then(assertionError).hasMessageContaining("(elements were checked as in HashSet")
                        .hasMessageNotContaining("when comparing");
  }

  @ParameterizedTest
  @MethodSource
  void should_honor_assertion_representation_in_equality_error_message(String actual) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).withRepresentation(REPRESENTATION)
                                                                      .usingComparator(COMPARATOR)
                                                                      .isEqualTo("b"));
    // THEN
    then(assertionError).hasMessageContaining("when comparing values using custom description");
  }

  static Stream<String> should_honor_assertion_representation_in_equality_error_message() {
    return Stream.of("single line", "multiple%nlines".formatted());
  }

}
