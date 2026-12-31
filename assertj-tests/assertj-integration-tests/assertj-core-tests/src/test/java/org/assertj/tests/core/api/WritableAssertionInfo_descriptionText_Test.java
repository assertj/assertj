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
package org.assertj.tests.core.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;

import org.assertj.core.api.WritableAssertionInfo;
import org.assertj.tests.core.testkit.TestDescription;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for <code>{@link WritableAssertionInfo#descriptionText()}</code>.
 * 
 * @author Yvonne Wang
 */
class WritableAssertionInfo_descriptionText_Test {

  private WritableAssertionInfo info;

  @BeforeEach
  void setUp() {
    info = new WritableAssertionInfo();
  }

  @Test
  void should_return_empty_if_no_description_was_set() {
    assertThat(info.descriptionText()).isEmpty();
  }

  @Test
  void should_return_text_of_description() {
    // GIVEN
    info.description(new TestDescription("Yoda"));
    // WHEN
    String descriptionText = info.descriptionText();
    // THEN
    then(descriptionText).isEqualTo("Yoda");
  }
}
