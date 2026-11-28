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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.BigDecimalComparator.BIG_DECIMAL_COMPARATOR;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.ALWAYS_EQUALS_STRING;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class ObjectArrayAssert_usingComparatorForType_Test {

  @Test
  void should_use_given_comparator_to_compare_elements_of_given_type() {
    // GIVEN
    Object[] actual = array("some", "other");
    // WHEN/THEN
    then(actual).usingComparatorForType(ALWAYS_EQUALS_STRING, String.class)
                .contains("any")
                .containsExactly("any", "thing");
  }

  @Test
  void should_be_able_to_use_a_comparator_for_specified_types() {
    // GIVEN
    Object[] actual = { "some", "other", new BigDecimal(42) };
    // WHEN/THEN
    then(actual).usingComparatorForType(ALWAYS_EQUALS_STRING, String.class)
                .usingComparatorForType(BIG_DECIMAL_COMPARATOR, BigDecimal.class)
                .contains("other", "any", new BigDecimal("42.0"))
                .containsOnly("other", "any", new BigDecimal("42.00"))
                .containsExactly("other", "any", new BigDecimal("42.000"));
  }

  @Test
  void should_fail_if_element_of_other_type_is_not_found() {
    // GIVEN
    Object[] actual = { "some", 42 };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparatorForType(ALWAYS_EQUALS_STRING, String.class)
                                                                      .contains("any", 43));
    // THEN
    then(assertionError).hasMessageContainingAll("but could not find the following", "[43]");
  }

}
