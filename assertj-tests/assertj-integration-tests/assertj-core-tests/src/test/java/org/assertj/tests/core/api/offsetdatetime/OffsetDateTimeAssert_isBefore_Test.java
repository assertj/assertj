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
package org.assertj.tests.core.api.offsetdatetime;

import static java.util.Comparator.reverseOrder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeBefore.shouldBeBefore;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

/// @author Paweł Stawicki
/// @author Joel Costigliola
/// @author Marcin Zajączkowski
class OffsetDateTimeAssert_isBefore_Test {

  private static final OffsetDateTime BEFORE = OffsetDateTime.parse("2000-01-01T00:00Z");
  private static final OffsetDateTime REFERENCE = OffsetDateTime.parse("2000-01-02T00:00Z");
  private static final OffsetDateTime AFTER = OffsetDateTime.parse("2000-01-03T00:00Z");
  private static final ComparatorBasedComparisonStrategy DEFAULT_COMPARISON_STRATEGY = new ComparatorBasedComparisonStrategy(OffsetDateTime.timeLineOrder(),
                                                                                                                             "OffsetDateTime.timeLineOrder()");
  private static final Comparator<OffsetDateTime> REVERSE_ORDER = reverseOrder();
  private static final ComparatorBasedComparisonStrategy REVERSE_ORDER_STRATEGY = new ComparatorBasedComparisonStrategy(REVERSE_ORDER);

  @Test
  void should_pass_if_actual_is_before_other() {
    assertThat(BEFORE).isBefore(REFERENCE);
  }

  @Test
  void should_pass_if_actual_is_before_other_as_string() {
    assertThat(BEFORE).isBefore(REFERENCE.toString());
  }

  @Test
  void should_pass_if_actual_is_before_other_in_another_offset() {
    // GIVEN
    OffsetDateTime actual = BEFORE.withOffsetSameInstant(ZoneOffset.ofHours(3));
    // WHEN/THEN
    then(actual).isBefore(REFERENCE);
  }

  @Test
  void should_pass_if_actual_is_before_other_according_to_custom_comparison_strategy() {
    assertThat(AFTER).usingComparator(REVERSE_ORDER).isBefore(REFERENCE);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    OffsetDateTime actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isBefore(REFERENCE));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_after_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(AFTER).isBefore(REFERENCE));
    // THEN
    then(assertionError).hasMessage(shouldBeBefore(AFTER, REFERENCE, DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_after_other_as_string() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(AFTER).isBefore(REFERENCE.toString()));
    // THEN
    then(assertionError).hasMessage(shouldBeBefore(AFTER, REFERENCE, DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).isBefore(REFERENCE));
    // THEN
    then(assertionError).hasMessage(shouldBeBefore(REFERENCE, REFERENCE, DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_as_string() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).isBefore(REFERENCE.toString()));
    // THEN
    then(assertionError).hasMessage(shouldBeBefore(REFERENCE, REFERENCE, DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_after_other_in_another_offset() {
    // GIVEN
    OffsetDateTime actual = AFTER.withOffsetSameInstant(ZoneOffset.ofHours(3));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isBefore(REFERENCE));
    // THEN
    then(assertionError).hasMessage(shouldBeBefore(actual, REFERENCE, DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_at_the_same_instant_as_other_in_another_offset() {
    // GIVEN
    OffsetDateTime actual = REFERENCE.withOffsetSameInstant(ZoneOffset.ofHours(3));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isBefore(REFERENCE));
    // THEN
    then(assertionError).hasMessage(shouldBeBefore(actual, REFERENCE, DEFAULT_COMPARISON_STRATEGY).create());
  }

  @Test
  void should_fail_if_actual_is_after_other_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(BEFORE).usingComparator(REVERSE_ORDER).isBefore(REFERENCE));
    // THEN
    then(assertionError).hasMessage(shouldBeBefore(BEFORE, REFERENCE, REVERSE_ORDER_STRATEGY).create());
  }

  @Test
  void should_fail_if_offsetDateTime_parameter_is_null() {
    // GIVEN
    OffsetDateTime other = null;
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(REFERENCE).isBefore(other));
    // THEN
    then(exception).hasMessage("The OffsetDateTime to compare actual with should not be null");
  }

  @Test
  void should_fail_if_offsetDateTime_as_string_parameter_is_null() {
    // GIVEN
    String other = null;
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(REFERENCE).isBefore(other));
    // THEN
    then(exception).hasMessage("The String representing the OffsetDateTime to compare actual with should not be null");
  }

  @Test
  void should_throw_a_DateTimeParseException_if_string_parameter_cannot_be_parsed() {
    // WHEN
    Throwable thrown = catchThrowable(() -> assertThat(REFERENCE).isBefore("not an OffsetDateTime"));
    // THEN
    then(thrown).isInstanceOf(DateTimeParseException.class);
  }

}
