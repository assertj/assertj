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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.Person;
import org.assertj.tests.core.testkit.PersonCaseInsensitiveNameComparator;
import org.junit.jupiter.api.Test;

/// @author Filip Hrisafov
class AbstractComparableAssert_usingComparator_Test {

  private static final PersonCaseInsensitiveNameComparator CASE_INSENSITIVE_COMPARATOR = new PersonCaseInsensitiveNameComparator();

  @Test
  void should_use_given_comparator_for_equality_assertions() {
    assertThat(new Person("Yoda")).usingComparator(CASE_INSENSITIVE_COMPARATOR).isEqualTo(new Person("YODA"));
  }

  @Test
  void should_use_given_comparator_for_comparison_assertions() {
    // GIVEN
    Person actual = new Person("han");
    Person other = new Person("Luke");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .isGreaterThan(other));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(actual, other,
                                                    new ComparatorBasedComparisonStrategy(CASE_INSENSITIVE_COMPARATOR)).create());
  }

  @Test
  void should_use_given_comparator_description_in_error_messages() {
    // GIVEN
    Person actual = new Person("han");
    Person other = new Person("Luke");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR,
                                                                                       "case insensitive comparator")
                                                                      .isGreaterThan(other));
    // THEN
    then(assertionError).hasMessageEndingWith("when comparing values using 'case insensitive comparator'");
  }

}
