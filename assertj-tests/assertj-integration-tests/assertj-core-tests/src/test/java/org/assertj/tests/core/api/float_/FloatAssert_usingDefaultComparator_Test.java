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
package org.assertj.tests.core.api.float_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.core.error.ShouldBeGreaterOrEqual.shouldBeGreaterOrEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import org.assertj.tests.core.testkit.AbsValueComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class FloatAssert_usingDefaultComparator_Test {

  private static final AbsValueComparator<Float> ABS_VALUE_COMPARATOR = new AbsValueComparator<>();

  @Test
  void should_revert_to_default_comparator_for_comparison_assertions() {
    assertThat(6f).usingComparator(ABS_VALUE_COMPARATOR)
                  .usingDefaultComparator()
                  .isGreaterThan(-6f);
  }

  @Test
  void should_revert_to_default_comparator_for_number_assertions() {
    assertThat(-1f).usingComparator(ABS_VALUE_COMPARATOR)
                   .usingDefaultComparator()
                   .isNegative()
                   .isStrictlyBetween(-10f, 0f);
  }

  @Test
  void should_revert_to_primitive_comparison_for_float_equality_assertions() {
    assertThat(0.0f).usingComparator(alwaysEqual())
                    .usingDefaultComparator()
                    .isEqualTo(-0.0f)
                    .isNotEqualTo(1.0f);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Float actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(ABS_VALUE_COMPARATOR)
                                                                      .usingDefaultComparator()
                                                                      .isNegative());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_revert_to_default_comparator_for_object_equality_assertions() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(8f).usingComparator(ABS_VALUE_COMPARATOR)
                                                                  .usingDefaultComparator()
                                                                  .isEqualTo(Float.valueOf(-8f)));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), 8f, -8f));
  }

  @Test
  void should_revert_to_default_comparator_for_float_equality_assertions() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(8f).usingComparator(ABS_VALUE_COMPARATOR)
                                                                  .usingDefaultComparator()
                                                                  .isEqualTo(-8f));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), 8f, -8f));
  }

  @Test
  void should_fail_with_default_comparison_after_reverting_to_default_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-8f).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .usingDefaultComparator()
                                                                   .isGreaterThan(6f));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater(-8f, 6f).create());
  }

  @Test
  void should_fail_number_assertions_with_default_comparison_after_reverting_to_default_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(-1f).usingComparator(ABS_VALUE_COMPARATOR)
                                                                   .usingDefaultComparator()
                                                                   .isNotNegative());
    // THEN
    then(assertionError).hasMessage(shouldBeGreaterOrEqual(-1f, 0f).create());
  }

}
