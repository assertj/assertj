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
package org.assertj.tests.core.api.shortarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContainsOnlyOnce.shouldContainsOnlyOnce;
import static org.assertj.core.internal.ErrorMessages.valuesToLookForIsNull;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.ShortArrays.arrayOf;
import static org.assertj.tests.core.testkit.ShortArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author Dan Avila
class ShortArrayAssert_containsOnlyOnce_with_Integer_Argument_Test {

  private static final short[] ACTUAL = { 6, 8, 10 };

  @Test
  void should_pass_if_actual_contains_given_values_only_once() {
    assertThat(ACTUAL).containsOnlyOnce(10, 6);
  }

  @Test
  void should_throw_error_if_array_of_values_to_look_for_is_null() {
    // GIVEN
    int[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(emptyArray()).containsOnlyOnce(values));
    // THEN
    then(exception).hasMessage(valuesToLookForIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_only_once() {
    // GIVEN
    short[] actual = arrayOf(6, 8, 8);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnlyOnce(8, 20));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(actual, arrayOf(8, 20), newLinkedHashSet((short) 20),
                                                           newLinkedHashSet((short) 8)).create());
  }

}
