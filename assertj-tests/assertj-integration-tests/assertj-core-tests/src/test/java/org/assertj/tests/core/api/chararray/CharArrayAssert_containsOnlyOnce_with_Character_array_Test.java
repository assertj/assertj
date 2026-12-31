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
package org.assertj.tests.core.api.chararray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContainsOnlyOnce.shouldContainsOnlyOnce;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.CharArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

/// @author Lucero Garcia
class CharArrayAssert_containsOnlyOnce_with_Character_array_Test {

  private static final char[] ACTUAL = { 'a', 'b', 'c' };

  @Test
  void should_pass_if_actual_contains_given_values_only_once() {
    assertThat(ACTUAL).containsOnlyOnce(new Character[] { 'a', 'b' });
  }

  @Test
  void should_fail_if_values_is_null() {
    // GIVEN
    Character[] values = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).containsOnlyOnce(values));
    // THEN
    then(exception).hasMessage(shouldNotBeNull("values").create());
  }

  @Test
  void should_fail_if_actual_does_not_contain_given_values_only_once() {
    // GIVEN
    char[] actual = arrayOf('a', 'b', 'b');
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnlyOnce(new Character[] { 'b', 'd' }));
    // THEN
    then(assertionError).hasMessage(shouldContainsOnlyOnce(actual, arrayOf('b', 'd'), newLinkedHashSet('d'),
                                                           newLinkedHashSet('b')).create());
  }

}
