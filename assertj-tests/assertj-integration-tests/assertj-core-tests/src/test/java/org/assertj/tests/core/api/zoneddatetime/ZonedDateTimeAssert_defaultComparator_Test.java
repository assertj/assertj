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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.chrono.ChronoZonedDateTime;
import java.time.chrono.JapaneseChronology;
import java.time.chrono.JapaneseDate;

import org.junit.jupiter.api.Test;

class ZonedDateTimeAssert_defaultComparator_Test {

  private static final ZonedDateTime REFERENCE = ZonedDateTime.parse("2000-01-02T00:00Z");
  private static final ZonedDateTime AFTER = ZonedDateTime.parse("2000-01-03T00:00Z");

  @Test
  void should_compare_values_in_different_chronologies_on_their_time_line_by_default() {
    // GIVEN
    ChronoZonedDateTime<JapaneseDate> other = JapaneseChronology.INSTANCE.zonedDateTime(REFERENCE);
    // WHEN/THEN
    then(REFERENCE).isEqualTo(other);
  }

  @Test
  void should_compare_values_in_different_time_zones_on_their_time_line_by_default() {
    // GIVEN
    ZonedDateTime actual = REFERENCE.withZoneSameInstant(ZoneId.of("Asia/Tokyo"));
    // WHEN/THEN
    then(actual).isEqualTo(REFERENCE)
                .isBeforeOrEqualTo(REFERENCE)
                .isAfterOrEqualTo(REFERENCE);
  }

  @Test
  void should_mention_default_comparator_in_error_messages() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(AFTER).isBefore(REFERENCE));
    // THEN
    then(assertionError).hasMessageEndingWith("when comparing values using 'ChronoZonedDateTime.timeLineOrder()'");
  }

}
