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
package org.assertj.tests.core.api.atomic.referencearray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContain.shouldContain;
import static org.assertj.core.internal.TypeComparators.defaultTypeComparators;
import static org.assertj.core.util.BigDecimalComparator.BIG_DECIMAL_COMPARATOR;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.ALWAYS_EQUALS_STRING;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicReferenceArray;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.internal.ExtendedByTypesComparator;
import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_usingComparatorForType_Test {

  private static final Object[] ELEMENTS = arrayOf("some", "other", new BigDecimal(42));
  private static final AtomicReferenceArray<Object> ACTUAL = new AtomicReferenceArray<>(ELEMENTS);

  @Test
  void should_be_able_to_use_a_comparator_for_specified_types() {
    assertThat(ACTUAL).usingComparatorForType(ALWAYS_EQUALS_STRING, String.class)
                      .usingComparatorForType(BIG_DECIMAL_COMPARATOR, BigDecimal.class)
                      .contains("other", "any", new BigDecimal("42.0"));
  }

  @Test
  void should_use_default_comparison_for_elements_of_types_without_registered_comparator() {
    // GIVEN
    var typeComparators = defaultTypeComparators();
    typeComparators.registerComparator(String.class, ALWAYS_EQUALS_STRING);
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(new ExtendedByTypesComparator(typeComparators));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingComparatorForType(ALWAYS_EQUALS_STRING, String.class)
                                                                      .contains("any", new BigDecimal("42.0")));
    // THEN
    then(assertionError).hasMessage(shouldContain(ELEMENTS, arrayOf("any", new BigDecimal("42.0")),
                                                  newLinkedHashSet(new BigDecimal("42.0")), comparisonStrategy).create());
  }

}
