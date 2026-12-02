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
package org.assertj.tests.core.api.localdatetime;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.util.Comparator.comparing;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import java.time.LocalDateTime;
import java.time.chrono.ChronoLocalDateTime;
import java.time.chrono.JapaneseChronology;
import java.time.chrono.JapaneseDate;
import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

class LocalDateTimeAssert_usingDefaultComparator_Test {

  private static final LocalDateTime REFERENCE = LocalDateTime.parse("2000-01-02T00:00");
  private static final LocalDateTime AFTER = LocalDateTime.parse("2000-01-03T00:00");
  private static final ComparatorBasedComparisonStrategy DEFAULT_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ChronoLocalDateTime.timeLineOrder(),
                                                                                                                             "ChronoLocalDateTime.timeLineOrder()");
  private static final Comparator<LocalDateTime> BY_DAY = comparing(dateTime -> dateTime.truncatedTo(DAYS));
  private static final String BY_DAY_DESCRIPTION = "day comparator";
  private static final ComparatorBasedComparisonStrategy BY_DAY_STRATEGY = new ComparatorBasedComparisonStrategy(BY_DAY,
                                                                                                                 BY_DAY_DESCRIPTION);

  @Test
  void should_revert_to_default_comparator_for_comparison_assertions() {
    assertThat(REFERENCE.plusHours(1)).usingComparator(BY_DAY).usingDefaultComparator().isAfter(REFERENCE);
  }

  @Test
  void should_revert_to_default_comparator_comparing_values_in_different_chronologies() {
    // GIVEN
    ChronoLocalDateTime<JapaneseDate> other = JapaneseChronology.INSTANCE.localDateTime(REFERENCE);
    // WHEN/THEN
    then(REFERENCE).usingComparator(LocalDateTime::compareTo)
                   .usingDefaultComparator()
                   .isEqualTo(other);
  }

  @Test
  void should_revert_to_default_comparator_for_equality_assertions() {
    // GIVEN
    LocalDateTime other = REFERENCE.plusHours(1);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).usingComparator(BY_DAY)
                                                                         .usingDefaultComparator()
                                                                         .isEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), REFERENCE, other, DEFAULT_COMPARISON_STRATEGY));
  }

}
