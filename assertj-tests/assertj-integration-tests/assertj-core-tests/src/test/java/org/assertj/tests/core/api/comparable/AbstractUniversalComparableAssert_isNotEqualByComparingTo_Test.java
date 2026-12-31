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

import static java.lang.String.CASE_INSENSITIVE_ORDER;
import static java.util.Comparator.comparing;
import static org.assertj.core.api.Assertions.assertThatComparable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;
import java.util.Comparator;

import org.junit.jupiter.api.Test;

class AbstractUniversalComparableAssert_isNotEqualByComparingTo_Test {

  private static final Comparator<Comparable<String>> CASE_INSENSITIVE_COMPARATOR = comparing(Object::toString,
                                                                                              CASE_INSENSITIVE_ORDER);

  @Test
  void should_pass_if_objects_are_not_equal_by_comparison() {
    assertThatComparable("Han").isNotEqualByComparingTo("Yoda");
  }

  @Test
  void should_pass_if_objects_are_not_equal_by_comparison_whatever_custom_comparison_strategy_is() {
    assertThatComparable("YODA").usingComparator(CASE_INSENSITIVE_COMPARATOR).isNotEqualByComparingTo("Yoda");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Comparable<String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).isNotEqualByComparingTo("Yoda"));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_objects_are_equal_by_comparison() {
    // GIVEN
    Comparable<String> actual = "Yoda";
    String other = "Yoda";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).isNotEqualByComparingTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other).create());
  }

  @Test
  void should_fail_if_objects_are_equal_by_comparison_but_not_by_equals() {
    // GIVEN
    Comparable<BigDecimal> actual = new BigDecimal("10.0");
    BigDecimal other = new BigDecimal("10.000");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).isNotEqualByComparingTo(other));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(actual, other).create());
  }

}
