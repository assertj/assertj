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
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import java.util.concurrent.atomic.AtomicReferenceArray;

import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_usingDefaultComparator_Test {

  private static final AtomicReferenceArray<Object> ACTUAL = new AtomicReferenceArray<>(arrayOf("Luke", "Yoda"));

  @Test
  void should_use_default_comparison_to_compare_actual_after_reverting_to_default_comparator() {
    assertThat(ACTUAL).usingComparator(alwaysEqual())
                      .usingDefaultComparator()
                      .isEqualTo(ACTUAL);
  }

  @Test
  void should_fail_if_actual_is_not_equal_to_expected_after_reverting_to_default_comparator() {
    // GIVEN
    AtomicReferenceArray<Object> expected = new AtomicReferenceArray<>(arrayOf("Han"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).usingComparator(alwaysEqual())
                                                                      .usingDefaultComparator()
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), ACTUAL, expected));
  }

}
