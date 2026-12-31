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
package org.assertj.tests.core.api.zoneddatetime;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.util.Comparator.comparing;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeAfter.shouldBeAfter;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.ZonedDateTime;
import java.time.chrono.ChronoZonedDateTime;
import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

class ZonedDateTimeAssert_usingComparator_Test {

  private static final ZonedDateTime REFERENCE = ZonedDateTime.parse("2000-01-02T00:00Z");
  private static final ZonedDateTime AFTER = ZonedDateTime.parse("2000-01-03T00:00Z");
  private static final ComparatorBasedComparisonStrategy DEFAULT_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(ChronoZonedDateTime.timeLineOrder(),
                                                                                                                             "ChronoZonedDateTime.timeLineOrder()");
  private static final Comparator<ZonedDateTime> BY_DAY = comparing(dateTime -> dateTime.truncatedTo(DAYS));
  private static final String BY_DAY_DESCRIPTION = "day comparator";
  private static final ComparatorBasedComparisonStrategy BY_DAY_STRATEGY = new ComparatorBasedComparisonStrategy(BY_DAY,
                                                                                                                 BY_DAY_DESCRIPTION);

  @Test
  void should_use_given_comparator_for_equality_assertions() {
    assertThat(REFERENCE).usingComparator(BY_DAY).isEqualTo(REFERENCE.plusHours(1));
  }

  @Test
  void should_use_given_comparator_for_comparison_assertions() {
    // GIVEN
    ZonedDateTime actual = REFERENCE.plusHours(1);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(BY_DAY, BY_DAY_DESCRIPTION)
                                                                      .isAfter(REFERENCE));
    // THEN
    then(assertionError).hasMessage(shouldBeAfter(actual, REFERENCE, BY_DAY_STRATEGY).create());
  }

}
