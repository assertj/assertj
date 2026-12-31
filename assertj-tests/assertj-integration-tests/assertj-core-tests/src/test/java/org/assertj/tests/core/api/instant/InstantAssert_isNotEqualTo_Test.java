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
package org.assertj.tests.core.api.instant;

import static java.util.Comparator.naturalOrder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.Instant;
import java.time.LocalDate;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

class InstantAssert_isNotEqualTo_Test extends InstantAssertBaseTest {

  @Test
  void should_pass_if_actual_is_not_equal_to_date_as_string_parameter() {
    assertThat(REFERENCE).isNotEqualTo(AFTER.toString());
  }

  @Test
  void should_fail_if_actual_is_equal_to_date_as_string_parameter() {
    // WHEN
    var error = expectAssertionError(() -> assertThat(REFERENCE).isNotEqualTo(REFERENCE.toString()));
    // THEN
    then(error).hasMessage(shouldNotBeEqual(REFERENCE, REFERENCE).create());
  }

  @Test
  void should_fail_if_date_as_string_parameter_is_null() {
    // GIVEN
    String otherInstantAsString = null;
    // WHEN
    ThrowingCallable code = () -> assertThat(Instant.now()).isNotEqualTo(otherInstantAsString);
    // THEN
    assertThatIllegalArgumentException().isThrownBy(code)
                                        .withMessage("The String representing the Instant to compare actual with should not be null");
  }

  @Test
  void should_pass_if_other_is_of_another_type_with_custom_comparator() {
    assertThat(REFERENCE).usingComparator(naturalOrder()).isNotEqualTo(LocalDate.EPOCH);
  }

}
