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
package org.assertj.tests.core.api.instant;

import static java.util.Comparator.reverseOrder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeAfter.shouldBeAfter;
import static org.assertj.core.error.ShouldBeAfterOrEqualTo.shouldBeAfterOrEqualTo;
import static org.assertj.core.error.ShouldBeBefore.shouldBeBefore;
import static org.assertj.core.error.ShouldBeBeforeOrEqualTo.shouldBeBeforeOrEqualTo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.Instant;
import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.junit.jupiter.api.Test;

class InstantAssert_usingComparator_Test {

  private static final Instant EARLIER = Instant.parse("2000-01-01T00:00:00Z");
  private static final Instant LATER = Instant.parse("2001-01-01T00:00:00Z");
  private static final Comparator<Instant> REVERSE_ORDER = reverseOrder();
  private static final ComparatorBasedComparisonStrategy REVERSE_ORDER_STRATEGY = new ComparatorBasedComparisonStrategy(REVERSE_ORDER,
                                                                                                                        "reverse order");

  @Test
  void should_use_given_comparator_for_isBefore() {
    assertThat(LATER).usingComparator(REVERSE_ORDER).isBefore(EARLIER);
  }

  @Test
  void should_use_given_comparator_for_isBeforeOrEqualTo() {
    assertThat(LATER).usingComparator(REVERSE_ORDER).isBeforeOrEqualTo(EARLIER);
  }

  @Test
  void should_use_given_comparator_for_isAfter() {
    assertThat(EARLIER).usingComparator(REVERSE_ORDER).isAfter(LATER);
  }

  @Test
  void should_use_given_comparator_for_isAfterOrEqualTo() {
    assertThat(EARLIER).usingComparator(REVERSE_ORDER).isAfterOrEqualTo(LATER);
  }

  @Test
  void should_revert_to_natural_order_after_usingDefaultComparator() {
    assertThat(EARLIER).usingComparator(REVERSE_ORDER).usingDefaultComparator().isBefore(LATER);
  }

  @Test
  void should_fail_isBefore_according_to_given_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(EARLIER).usingComparator(REVERSE_ORDER, "reverse order")
                                                                       .isBefore(LATER));
    // THEN
    then(assertionError).hasMessage(shouldBeBefore(EARLIER, LATER, REVERSE_ORDER_STRATEGY).create());
  }

  @Test
  void should_fail_isBeforeOrEqualTo_according_to_given_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(EARLIER).usingComparator(REVERSE_ORDER, "reverse order")
                                                                       .isBeforeOrEqualTo(LATER));
    // THEN
    then(assertionError).hasMessage(shouldBeBeforeOrEqualTo(EARLIER, LATER, REVERSE_ORDER_STRATEGY).create());
  }

  @Test
  void should_fail_isAfter_according_to_given_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(LATER).usingComparator(REVERSE_ORDER, "reverse order")
                                                                     .isAfter(EARLIER));
    // THEN
    then(assertionError).hasMessage(shouldBeAfter(LATER, EARLIER, REVERSE_ORDER_STRATEGY).create());
  }

  @Test
  void should_fail_isAfterOrEqualTo_according_to_given_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(LATER).usingComparator(REVERSE_ORDER, "reverse order")
                                                                     .isAfterOrEqualTo(EARLIER));
    // THEN
    then(assertionError).hasMessage(shouldBeAfterOrEqualTo(LATER, EARLIER, REVERSE_ORDER_STRATEGY).create());
  }

}
