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
import static org.assertj.tests.core.testkit.TestData.someDescription;

import org.assertj.core.api.AbstractAssert;
import org.assertj.core.description.Description;
import org.assertj.tests.core.testkit.ConcreteAssert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for <code>{@link AbstractAssert#describedAs(Description)}</code>
 * 
 * @author Alex Ruiz
 */
class AbstractAssert_describedAs_with_description_Test {

  private ConcreteAssert assertions;
  private Description description;

  @BeforeEach
  void setUp() {
    assertions = new ConcreteAssert(6L);
    description = someDescription();
  }

  @Test
  void should_set_description() {
    assertions.describedAs(description);
    assertThat(assertions.descriptionText()).isEqualTo(description.value());
  }

  @Test
  void should_return_this() {
    assertThat(assertions.describedAs(description)).isSameAs(assertions);
  }

  @Test
  void should_set_empty_description_if_description_is_null() {
    Description description = null;
    assertions.describedAs(description);
    assertThat(assertions.descriptionText()).isEmpty();
  }

}
