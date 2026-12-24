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
package org.assertj.tests.core.api.offsetdatetime;

import static java.time.OffsetDateTime.now;
import static org.assertj.core.api.AbstractOffsetDateTimeAssert.NULL_OFFSET_DATE_TIME_PARAMETER_MESSAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeAtSameInstant.shouldBeAtSameInstant;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;

class OffsetDateTimeAssert_isAtSameInstantAs_Test extends OffsetDateTimeAssertBaseTest {

  @Test
  void should_pass_if_at_the_same_instant() {
    assertThat(REFERENCE).isAtSameInstantAs(REFERENCE_WITH_DIFFERENT_OFFSET)
                         .isAtSameInstantAs(REFERENCE);
  }

  @Test
  void should_fail_if_at_a_different_instant() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(REFERENCE).isAtSameInstantAs(AFTER_WITH_DIFFERENT_OFFSET));
    // THEN
    then(assertionError).hasMessage(shouldBeAtSameInstant(REFERENCE, AFTER_WITH_DIFFERENT_OFFSET).create());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    OffsetDateTime actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isAtSameInstantAs(now()));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_given_OffsetDateTime_is_null() {
    assertThatIllegalArgumentException().isThrownBy(() -> assertThat(REFERENCE).isAtSameInstantAs(null))
                                        .withMessage(NULL_OFFSET_DATE_TIME_PARAMETER_MESSAGE);
  }
}
