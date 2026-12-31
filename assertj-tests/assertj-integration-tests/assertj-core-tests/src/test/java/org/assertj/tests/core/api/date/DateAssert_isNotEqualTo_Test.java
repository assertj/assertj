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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.tests.core.testkit.Dates.parseDate;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Date;

import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class DateAssert_isNotEqualTo_Test {

  private final Date actual = parseDate("2011-01-01");

  @Test
  void should_pass_if_actual_is_not_equal_to_given_date() {
    assertThat(actual).isNotEqualTo(parseDate("2011-01-02"));
  }

  @Test
  void should_fail_if_actual_is_equal_to_given_date() {
    // GIVEN
    Date other = parseDate("2011-01-01");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other).create());
  }

  @Test
  void should_pass_if_actual_is_not_equal_to_given_instant() {
    assertThat(actual).isNotEqualTo(parseDate("2011-01-02").toInstant());
  }

  @Test
  void should_fail_if_actual_is_equal_to_given_instant() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualTo(actual.toInstant()));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, actual).create());
  }

  @Test
  void should_pass_if_actual_is_not_equal_to_given_date_as_string_with_default_format() {
    assertThat(actual).isNotEqualTo("2011-01-02");
  }

  @Test
  void should_fail_if_actual_is_equal_to_given_date_as_string_with_default_format() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualTo("2011-01-01"));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, actual).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_given_date_as_string_with_custom_format() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).withDateFormat("dd/MM/yyyy").isNotEqualTo("01/01/2011"));
    // THEN
    then(assertionError).hasMessageContaining("not to be equal to");
  }

  @Test
  void should_fail_if_given_date_as_string_does_not_follow_expected_format() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualTo("01/01/2011"));
    // THEN
    then(assertionError).hasMessageStartingWith("Failed to parse 01/01/2011 with any of these date formats");
  }

}
