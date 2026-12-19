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
package org.assertj.tests.core.api.atomic.integer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

class AtomicIntegerAssert_overridingErrorMessage_Test {

  @Test
  void should_honor_custom_error_message_set_with_withFailMessage() {
    // GIVEN
    String error = "ssss";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new AtomicInteger(0)).withFailMessage(error)
                                                                                    .hasValueLessThan(-1));
    // THEN
    then(assertionError).hasMessageContaining(error);
  }

  @Test
  void should_honor_custom_error_message_set_with_overridingErrorMessage() {
    // GIVEN
    String error = "ssss";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new AtomicInteger(0)).overridingErrorMessage(error)
                                                                                    .hasValueLessThan(-1));
    // THEN
    then(assertionError).hasMessageContaining(error);
  }

  @Test
  void should_honor_custom_error_message_set_with_withFailMessage_using_supplier() {
    // GIVEN
    String error = "ssss";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new AtomicInteger(0)).withFailMessage(() -> error)
                                                                                    .hasValueLessThan(-1));
    // THEN
    then(assertionError).hasMessageContaining(error);
  }

  @Test
  void should_honor_custom_error_message_set_with_overridingErrorMessage_using_supplier() {
    // GIVEN
    String error = "ssss";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new AtomicInteger(0)).overridingErrorMessage(() -> error)
                                                                                    .hasValueLessThan(-1));
    // THEN
    then(assertionError).hasMessageContaining(error);
  }

}
