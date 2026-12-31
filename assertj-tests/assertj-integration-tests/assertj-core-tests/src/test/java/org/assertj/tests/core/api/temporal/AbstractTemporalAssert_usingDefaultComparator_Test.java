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
package org.assertj.tests.core.api.temporal;

import static java.util.Comparator.comparing;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import java.time.LocalDate;
import java.util.Comparator;

import org.junit.jupiter.api.Test;

class AbstractTemporalAssert_usingDefaultComparator_Test {

  private static final LocalDate START = LocalDate.parse("2000-01-01");
  private static final LocalDate MIDDLE = LocalDate.parse("2000-06-01");
  private static final LocalDate END = LocalDate.parse("2001-01-01");
  private static final Comparator<LocalDate> BY_YEAR = comparing(LocalDate::getYear);

  @Test
  void should_revert_to_default_comparator_for_comparison_assertions() {
    assertThat(MIDDLE).usingComparator(BY_YEAR).usingDefaultComparator().isStrictlyBetween(START, END);
  }

  @Test
  void should_revert_to_default_comparator_for_equality_assertions() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(START).usingComparator(BY_YEAR)
                                                                     .usingDefaultComparator()
                                                                     .isEqualTo(MIDDLE));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), START, MIDDLE));
  }

}
