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
package org.assertj.tests.core.api.atomic.long_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicLong;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

class AtomicLongAssert_usingDefaultComparator_Test {

  private static final AbsValueComparator<AtomicLong> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();
  private static final Comparator<AtomicLong> BY_VALUE = Comparator.comparingLong(AtomicLong::get);

  @Test
  void should_revert_to_default_comparator_for_value_comparison_assertions() {
    assertThat(new AtomicLong(8L)).usingComparator(BY_VALUE)
                                  .usingDefaultComparator()
                                  .hasValueGreaterThan(6L)
                                  .hasValue(8L);
  }

  @Test
  void should_fail_with_default_comparison_after_reverting_to_default_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new AtomicLong(-8L)).usingComparator(ABS_VALUE_COMPARATOR)
                                                                                   .usingDefaultComparator()
                                                                                   .hasValueGreaterThan(6L));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-8L, 6L).create());
  }

}
