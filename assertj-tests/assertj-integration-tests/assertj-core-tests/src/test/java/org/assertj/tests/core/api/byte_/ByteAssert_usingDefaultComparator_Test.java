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
package org.assertj.tests.core.api.byte_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class ByteAssert_usingDefaultComparator_Test {

  private static final AbsValueComparator<Byte> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_revert_to_default_comparator_for_comparison_assertions() {
    assertThat((byte) 6).usingComparator(ABS_VALUE_COMPARATOR)
                        .usingDefaultComparator()
                        .isGreaterThan((byte) -6);
  }

  @Test
  void should_revert_to_default_comparator_for_object_equality_assertions() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 8).usingComparator(ABS_VALUE_COMPARATOR)
                                                                        .usingDefaultComparator()
                                                                        .isEqualTo(Byte.valueOf((byte) -8)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), (byte) 8, (byte) -8));
  }

  @Test
  void should_revert_to_default_comparator_for_byte_equality_assertions() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) 8).usingComparator(ABS_VALUE_COMPARATOR)
                                                                        .usingDefaultComparator()
                                                                        .isEqualTo((byte) -8));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), (byte) 8, (byte) -8));
  }

  @Test
  void should_fail_with_default_comparison_after_reverting_to_default_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((byte) -8).usingComparator(ABS_VALUE_COMPARATOR)
                                                                         .usingDefaultComparator()
                                                                         .isGreaterThan((byte) 6));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater((byte) -8, (byte) 6).create());
  }

}
