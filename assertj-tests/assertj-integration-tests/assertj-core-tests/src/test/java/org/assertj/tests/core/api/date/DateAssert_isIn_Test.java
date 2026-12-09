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
package org.assertj.tests.core.api.date;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeIn.shouldBeIn;
import static org.assertj.tests.core.testkit.Dates.parseDate;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Date;

import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class DateAssert_isIn_Test {

  private final Date actual = parseDate("2011-01-01");

  @Test
  void should_pass_if_actual_is_in_given_dates() {
    assertThat(actual).isIn(actual, parseDate("2011-01-02"));
  }

  @Test
  void should_fail_if_actual_is_not_in_given_dates() {
    // GIVEN
    Date[] dates = { parseDate("2011-01-02"), parseDate("2011-01-03") };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isIn((Object[]) dates));
    // THEN
    then(assertionError).hasMessage(shouldBeIn(actual, asList(dates)).create());
  }

  @Test
  void should_pass_if_actual_is_in_given_instants() {
    assertThat(actual).isIn(actual.toInstant(), parseDate("2011-01-02").toInstant());
  }

  @Test
  void should_pass_if_actual_is_in_given_dates_as_string_with_default_format() {
    assertThat(actual).isIn("2011-01-01", "2011-01-02");
  }

  @Test
  void should_fail_if_actual_is_not_in_given_dates_as_string_with_default_format() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isIn("2011-01-03", "2011-01-02"));
    // THEN
    then(assertionError).hasMessage(shouldBeIn(actual, asList(parseDate("2011-01-03"), parseDate("2011-01-02"))).create());
  }

  @Test
  void should_pass_if_actual_is_in_given_dates_as_string_with_custom_format() {
    assertThat(actual).withDateFormat("dd/MM/yyyy").isIn("01/01/2011");
  }

  @Test
  void should_fail_if_given_date_as_string_does_not_follow_expected_format() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isIn("01/01/2011"));
    // THEN
    then(assertionError).hasMessageStartingWith("Failed to parse 01/01/2011 with any of these date formats");
  }

}
