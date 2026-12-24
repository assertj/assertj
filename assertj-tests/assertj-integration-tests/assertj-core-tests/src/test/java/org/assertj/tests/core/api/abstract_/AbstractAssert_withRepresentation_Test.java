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
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.ErrorMessagesForTest.shouldBeEqualMessage;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.presentation.StandardRepresentation;
import org.junit.jupiter.api.Test;

class AbstractAssert_withRepresentation_Test {

  @Test
  void should_throw_error_if_description_is_null() {
    assertThatNullPointerException().isThrownBy(() -> assertThat(new Example()).withRepresentation(null))
                                    .withMessage("The representation to use should not be null.");
  }

  @Test
  void should_be_able_to_use_a_custom_representation_for_error_messages() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(new Example()).withRepresentation(new CustomRepresentation())
                                                                             .isNull());
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("Example", "null"));
  }

  @Test
  void should_be_able_to_override_an_existing_representation() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat("foo").withRepresentation(new CustomRepresentation())
                                                                     .startsWith("bar"));
    // THEN
    then(assertionError).hasMessageContaining("$foo$").hasMessageContaining("$bar$");
  }

  private class Example {
  }

  private class CustomRepresentation extends StandardRepresentation {
    @Override
    public String toStringOf(Object o) {
      if (o instanceof Example) return "Example";
      return super.toStringOf(o);
    }

    @Override
    protected String toStringOf(String s) {
      return "$" + s + "$";
    }
  }
}
