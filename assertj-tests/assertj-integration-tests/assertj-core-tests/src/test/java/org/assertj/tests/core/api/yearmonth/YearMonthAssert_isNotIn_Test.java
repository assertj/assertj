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
package org.assertj.tests.core.api.yearmonth;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeIn.shouldNotBeIn;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.YearMonth;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

/**
 * Only test String based assertion (tests with {@link YearMonth} are already defined in assertj-core)
 */
class YearMonthAssert_isNotIn_Test extends YearMonthAssertBaseTest {

  @Test
  void should_pass_if_actual_is_not_in_dates_as_string_array_parameter() {
    assertThat(REFERENCE).isNotIn(AFTER.toString(), BEFORE.toString());
  }

  @Test
  void should_fail_if_actual_is_in_dates_as_string_array_parameter() {
    // WHEN
    var error = expectAssertionError(() -> assertThat(REFERENCE).isNotIn(REFERENCE.toString(), AFTER.toString()));
    // THEN
    then(error).hasMessage(shouldNotBeIn(REFERENCE, asList(REFERENCE, AFTER)).create());
  }

  @Test
  void should_fail_if_dates_as_string_array_parameter_is_null() {
    // GIVEN
    String[] otherYearMonthsAsString = null;
    // WHEN
    ThrowingCallable code = () -> assertThat(YearMonth.now()).isNotIn(otherYearMonthsAsString);
    // THEN
    assertThatIllegalArgumentException().isThrownBy(code)
                                        .withMessage("The given YearMonth array should not be null");
  }

  @Test
  void should_fail_if_dates_as_string_array_parameter_is_empty() {
    // GIVEN
    String[] otherYearMonthsAsString = new String[0];
    // WHEN
    ThrowingCallable code = () -> assertThat(YearMonth.now()).isNotIn(otherYearMonthsAsString);
    // THEN
    assertThatIllegalArgumentException().isThrownBy(code)
                                        .withMessage("The given YearMonth array should not be empty");
  }

}
