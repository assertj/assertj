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
package org.assertj.tests.core.api.booleanarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveSizeLessThan.shouldHaveSizeLessThan;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.BooleanArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.junit.jupiter.api.Test;

class BooleanArrayAssert_hasSizeLessThan_Test {

  private static final boolean[] ACTUAL = arrayOf(true, false);

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    boolean[] actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasSizeLessThan(6));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_size_of_actual_is_not_less_than_boundary() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasSizeLessThan(1));
    // THEN
    then(assertionError).hasMessage(shouldHaveSizeLessThan(ACTUAL, ACTUAL.length, 1).create());
  }

  @Test
  void should_pass_if_size_of_actual_is_less_than_boundary() {
    assertThat(ACTUAL).hasSizeLessThan(4);
  }

}
