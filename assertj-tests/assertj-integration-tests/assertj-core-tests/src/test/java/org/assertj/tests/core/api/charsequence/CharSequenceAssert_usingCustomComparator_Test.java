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
package org.assertj.tests.core.api.charsequence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveCharSequenceComparator;
import org.junit.jupiter.api.Test;

class CharSequenceAssert_usingCustomComparator_Test {

  private static final CharSequence YODA = "Yoda";

  @Test
  void should_use_given_comparator_for_equality_assertions() {
    assertThat(YODA).usingComparator(CaseInsensitiveCharSequenceComparator.INSTANCE).isEqualTo("YODA");
  }

  @Test
  void should_fail_according_to_given_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(YODA).usingComparator(CaseInsensitiveCharSequenceComparator.INSTANCE)
                                                                    .isNotEqualTo("YODA"));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(YODA, "YODA",
                                                     new ComparatorBasedComparisonStrategy(CaseInsensitiveCharSequenceComparator.INSTANCE)).create());
  }

}
