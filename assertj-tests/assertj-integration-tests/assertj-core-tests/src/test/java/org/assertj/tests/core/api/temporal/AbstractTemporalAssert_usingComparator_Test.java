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
package org.assertj.tests.core.api.temporal;

import static java.util.Comparator.comparing;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeBetween.shouldBeBetween;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.LocalDate;
import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

class AbstractTemporalAssert_usingComparator_Test {

  private static final LocalDate START = LocalDate.parse("2000-01-01");
  private static final LocalDate MIDDLE = LocalDate.parse("2000-06-01");
  private static final LocalDate END = LocalDate.parse("2001-01-01");
  private static final Comparator<LocalDate> BY_YEAR = comparing(LocalDate::getYear);

  @Test
  void should_use_given_comparator_for_equality_assertions() {
    assertThat(START).usingComparator(BY_YEAR).isEqualTo(MIDDLE);
  }

  @Test
  void should_use_given_comparator_for_comparison_assertions() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(MIDDLE).usingComparator(BY_YEAR).isStrictlyBetween(START, END));
    // THEN
    then(assertionError).hasMessage(shouldBeBetween(MIDDLE, START, END, false, false,
                                                    new ComparatorBasedComparisonStrategy(BY_YEAR)).create());
  }

}
