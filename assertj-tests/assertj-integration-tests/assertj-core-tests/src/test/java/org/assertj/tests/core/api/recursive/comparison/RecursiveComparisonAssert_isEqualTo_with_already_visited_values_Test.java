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
package org.assertj.tests.core.api.recursive.comparison;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RecursiveComparisonAssert_isEqualTo_with_already_visited_values_Test {

  @Test
  void should_report_the_differences_of_an_already_visited_value_at_its_new_location() {
    // GIVEN
    Leaf actualLeaf = new Leaf("actual");
    Leaf expectedLeaf = new Leaf("expected");
    Pair actual = new Pair(new Branch(actualLeaf), new Branch(actualLeaf));
    Pair expected = new Pair(new Branch(expectedLeaf), new Branch(expectedLeaf));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessageContainingAll("found the following 2 differences",
                                                 "field/property 'second.leaf.value' differ",
                                                 "field/property 'first.leaf' differ",
                                                 "already visited node but now location is: <first.leaf>");
  }

  @Test
  void should_not_report_an_already_visited_value_without_differences() {
    // GIVEN
    Leaf actualLeaf = new Leaf("same");
    Leaf expectedLeaf = new Leaf("same");
    Pair actual = new Pair(new Branch(actualLeaf), new Branch(actualLeaf));
    Pair expected = new Pair(new Branch(expectedLeaf), new Branch(expectedLeaf));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .isEqualTo(expected);
  }

  @ParameterizedTest(name = "ignoring {0} should report {1}")
  @CsvSource({ "first.leaf.value, second.leaf.value", "second.leaf.value, first.leaf.value" })
  void should_not_reuse_the_comparison_of_a_value_visited_at_another_location_when_location_matters(String ignoredField,
                                                                                                    String differentField) {
    // GIVEN
    Leaf actualLeaf = new Leaf("actual");
    Leaf expectedLeaf = new Leaf("expected");
    Pair actual = new Pair(new Branch(actualLeaf), new Branch(actualLeaf));
    Pair expected = new Pair(new Branch(expectedLeaf), new Branch(expectedLeaf));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                      .ignoringFields(ignoredField)
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessageContainingAll("found the following difference:",
                                                 "field/property '%s' differ".formatted(differentField));
  }

  record Pair(Branch first, Branch second) {
  }

  record Branch(Leaf leaf) {
  }

  record Leaf(String value) {
  }

}
