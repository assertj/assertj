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
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

class AbstractUniversalComparableAssert_usingComparator_Test {

  private static final Comparator<Comparable<String>> CASE_INSENSITIVE_COMPARATOR = comparing(Object::toString,
                                                                                              CASE_INSENSITIVE_ORDER);

  @Test
  void should_use_given_comparator_for_equality_assertions() {
    assertThatComparable("Yoda").usingComparator(CASE_INSENSITIVE_COMPARATOR).isEqualTo("YODA");
  }

  @Test
  void should_use_given_comparator_for_comparison_assertions() {
    // GIVEN
    Comparable<String> actual = "han";
    String other = "Luke";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR,
                                                                                                 "case insensitive comparator")
                                                                                .isGreaterThan(other));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(actual, other,
                                                    new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR,
                                                                                          "case insensitive comparator")).create());
  }

}
