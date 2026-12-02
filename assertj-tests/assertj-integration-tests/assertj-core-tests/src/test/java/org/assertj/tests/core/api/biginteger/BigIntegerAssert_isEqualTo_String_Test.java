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
package org.assertj.tests.core.api.biginteger;

import static java.math.BigInteger.ONE;
import static java.math.BigInteger.TEN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import java.math.BigInteger;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class BigIntegerAssert_isEqualTo_String_Test {

  private static final AbsValueComparator<BigInteger> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_pass_if_actual_is_equal_to_expected_string_value() {
    assertThat(ONE).isEqualTo("1");
  }

  @Test
  void should_pass_if_actual_is_equal_to_expected_string_value_beyond_the_long_range() {
    assertThat(new BigInteger("18446744073709551616")).isEqualTo("18446744073709551616");
  }

  @Test
  void should_pass_if_actual_is_equal_to_expected_string_value_according_to_custom_comparison_strategy() {
    assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo("-1");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    BigInteger actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isEqualTo("1"));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), null, ONE));
  }

  @Test
  void should_fail_if_actual_is_not_equal_to_expected_string_value() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).isEqualTo("10"));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), ONE, TEN));
  }

  @Test
  void should_fail_if_actual_is_not_equal_to_expected_string_value_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ONE).usingComparator(ABS_VALUE_COMPARATOR).isEqualTo("-10"));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), ONE, TEN.negate(),
                                                         new ComparatorBasedComparisonStrategy(ABS_VALUE_COMPARATOR)));
  }

}
