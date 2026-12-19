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
package org.assertj.tests.core.api.abstract_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.function.Supplier;

import org.assertj.core.api.AbstractAssert;
import org.junit.jupiter.api.Test;

/**
 * Tests for <code>{@link org.assertj.core.api.AbstractAssert#withFailMessage(String, Object...)}</code>.
 *
 * @author Alexander Bischof
 */
class AbstractAssert_withFailMessage_Test {

  @Test
  void should_fail_with_given_formatted_message() {
    // GIVEN
    AbstractAssert<?, ?> underTest = assertThat("test").withFailMessage("message with %s", "argument");
    // WHEN
    var assertionError = expectAssertionError(underTest::isNull);
    // THEN
    then(assertionError).hasMessage("message with argument");
  }

  @Test
  void should_fail_with_message_from_given_supplier() {
    // GIVEN
    Supplier<String> supplier = () -> "message from supplier";
    AbstractAssert<?, ?> underTest = assertThat("test").withFailMessage(supplier);
    // WHEN
    var assertionError = expectAssertionError(underTest::isNull);
    // THEN
    then(assertionError).hasMessage("message from supplier");
  }
}
