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
import static org.assertj.core.error.ShouldBeLess.shouldBeLess;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import java.util.Comparator;

import org.junit.jupiter.api.Test;

class AbstractUniversalComparableAssert_usingDefaultComparator_Test {

  private static final Comparator<Comparable<String>> CASE_INSENSITIVE_COMPARATOR = comparing(Object::toString,
                                                                                              CASE_INSENSITIVE_ORDER);

  @Test
  void should_revert_to_default_comparator_for_comparison_assertions() {
    assertThatComparable("Luke").usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                .usingDefaultComparator()
                                .isLessThan("han");
  }

  @Test
  void should_revert_to_default_comparator_for_equality_assertions() {
    // GIVEN
    Comparable<String> actual = "Yoda";
    String other = "YODA";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                                .usingDefaultComparator()
                                                                                .isEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), actual, other));
  }

  @Test
  void should_fail_with_default_comparison_after_reverting_to_default_comparator() {
    // GIVEN
    Comparable<String> actual = "han";
    String other = "Luke";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                                .usingDefaultComparator()
                                                                                .isLessThan(other));
    // THEN
    then(assertionError).hasMessage(shouldBeLess(actual, other).create());
  }

}
