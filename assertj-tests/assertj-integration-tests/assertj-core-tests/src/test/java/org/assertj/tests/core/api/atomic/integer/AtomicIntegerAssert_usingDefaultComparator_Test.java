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
package org.assertj.tests.core.api.atomic.integer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicInteger;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class AtomicIntegerAssert_usingDefaultComparator_Test {

  private static final AbsValueComparator<AtomicInteger> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final Comparator<AtomicInteger> BY_VALUE = Comparator.comparingInt(AtomicInteger::get);

  @Test
  void should_revert_to_default_comparator_for_value_comparison_assertions() {
    assertThat(new AtomicInteger(8)).usingComparator(BY_VALUE)
                                    .usingDefaultComparator()
                                    .hasValueGreaterThan(6)
                                    .hasValue(8);
  }

  @Test
  void should_fail_with_default_comparison_after_reverting_to_default_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new AtomicInteger(-8)).usingComparator(ABS_VALUE_COMPARATOR)
                                                                                     .usingDefaultComparator()
                                                                                     .hasValueGreaterThan(6));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-8, 6).create());
  }

}
