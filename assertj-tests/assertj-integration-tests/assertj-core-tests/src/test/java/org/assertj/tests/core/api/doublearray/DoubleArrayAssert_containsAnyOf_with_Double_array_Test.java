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
package org.assertj.tests.core.api.doublearray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContainAnyOf.shouldContainAnyOf;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.testkit.DoubleArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.junit.jupiter.api.Test;

/// @author Omar Morales Ortega
class DoubleArrayAssert_containsAnyOf_with_Double_array_Test {

  private static final double[] ACTUAL = { 6.0, 8.0, 10.0 };

  @Test
  void should_pass_if_actual_contains_one_of_the_given_values() {
    assertThat(ACTUAL).containsAnyOf(new Double[] { 1.0, 8.0 });
  }

  @Test
  void should_fail_if_values_is_null() {
    // GIVEN
    Double[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsAnyOf(values));
    // THEN
    then(exception).hasMessage(shouldNotBeNull("values").create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_any_of_the_given_values() {
    // GIVEN
    Double[] values = { 1.0, 2.0 };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).containsAnyOf(values));
    // THEN
    then(assertionError).hasMessage(shouldContainAnyOf(ACTUAL, arrayOf(1.0, 2.0),
                                                       StandardComparisonStrategy.instance()).create());
  }

}
