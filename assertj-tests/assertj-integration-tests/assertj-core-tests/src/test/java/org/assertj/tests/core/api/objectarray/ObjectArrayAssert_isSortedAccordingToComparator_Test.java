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
package org.assertj.tests.core.api.objectarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeSorted.shouldBeSortedAccordingToGivenComparator;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;

import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Mikhail Mazursky
class ObjectArrayAssert_isSortedAccordingToComparator_Test {

  private static final String[] ACTUAL = { "Yoda", "Vador", "Luke", "Luke", "Leia" };
  private static final Comparator<String> BY_DESCENDING_ORDER_COMPARATOR = (s1, s2) -> -s1.compareTo(s2);
  private static final Comparator<Object> TO_STRING_COMPARATOR = Comparator.comparing(Object::toString);

  @Test
  void should_pass_if_actual_is_sorted_according_to_given_comparator() {
    assertThat(ACTUAL).isSortedAccordingTo(BY_DESCENDING_ORDER_COMPARATOR);
  }

  @Test
  void should_pass_if_actual_is_sorted_according_to_always_equal_comparator() {
    assertThat(new String[] { "Luke", "Yoda", "Leia" }).isSortedAccordingTo(alwaysEqual());
  }

  @Test
  void should_pass_if_actual_is_empty_whatever_given_comparator_is() {
    assertThat(new String[0]).isSortedAccordingTo(BY_DESCENDING_ORDER_COMPARATOR)
                             .isSortedAccordingTo(TO_STRING_COMPARATOR);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSortedAccordingTo(TO_STRING_COMPARATOR));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_comparator_is_null() {
    // GIVEN
    Comparator<Object> comparator = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(new Object[0]).isSortedAccordingTo(comparator));
    // THEN
    then(npe).isNotNull();
  }

  @Test
  void should_fail_if_actual_is_not_sorted_according_to_given_comparator() {
    // GIVEN
    String[] actual = { "Yoda", "Vador", "Leia", "Leia", "Luke" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isSortedAccordingTo(BY_DESCENDING_ORDER_COMPARATOR));
    // THEN
    then(assertionError).hasMessage(shouldBeSortedAccordingToGivenComparator(3, actual,
                                                                             BY_DESCENDING_ORDER_COMPARATOR).create());
  }

}
