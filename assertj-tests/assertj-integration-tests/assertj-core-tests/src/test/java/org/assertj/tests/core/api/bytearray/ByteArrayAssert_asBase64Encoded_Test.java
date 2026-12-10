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
package org.assertj.tests.core.api.bytearray;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.AbstractStringAssert;
import org.assertj.core.api.ByteArrayAssert;
import org.assertj.tests.core.testkit.NavigationMethodWithComparatorBaseTest;
import org.junit.jupiter.api.Test;

/// @author Stefano Cordio
class ByteArrayAssert_asBase64Encoded_Test implements NavigationMethodWithComparatorBaseTest<ByteArrayAssert> {

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    byte[] bytes = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(bytes).asBase64Encoded());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_produce_valid_base64() {
    // GIVEN
    byte[] bytes = "AssertJ ?".getBytes(UTF_8);
    // WHEN/THEN
    then(bytes).asBase64Encoded()
               .isEqualTo("QXNzZXJ0SiA/");
  }

  @Test
  void should_return_string_assertion() {
    // GIVEN
    byte[] bytes = "AssertJ".getBytes(UTF_8);
    // WHEN
    AbstractAssert<?, ?> result = assertThat(bytes).asBase64Encoded();
    // THEN
    then(result).isInstanceOf(AbstractStringAssert.class);
  }

  @Override
  public ByteArrayAssert getAssertion() {
    return new ByteArrayAssert("AssertJ".getBytes(UTF_8));
  }

  @Override
  public AbstractAssert<?, ?> invoke_navigation_method(ByteArrayAssert assertion) {
    return assertion.asBase64Encoded();
  }

}
