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
package org.assertj.tests.core.api.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeLowerCase.shouldBeLowerCase;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.tests.core.testkit.CaseInsensitiveCharacterComparator;
import org.junit.jupiter.api.Test;

/// @author Yvonne Wang
/// @author Joel Costigliola
class CharacterAssert_isLowerCase_Test {

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Character actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isLowerCase());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Character actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CaseInsensitiveCharacterComparator.INSTANCE)
                                                                      .isLowerCase());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_pass_if_actual_is_lowercase() {
    assertThat('a').isLowerCase();
  }

  @Test
  void should_fail_if_actual_is_not_lowercase() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat('A').isLowerCase());
    // THEN
    then(assertionError).hasMessage(shouldBeLowerCase('A').create());
  }

  @Test
  void should_pass_if_actual_is_lowercase_whatever_custom_comparison_strategy_is() {
    assertThat('a').usingComparator(CaseInsensitiveCharacterComparator.INSTANCE).isLowerCase();
  }

  @Test
  void should_fail_if_actual_is_not_lowercase_whatever_custom_comparison_strategy_is() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat('A').usingComparator(CaseInsensitiveCharacterComparator.INSTANCE)
                                                                   .isLowerCase());
    // THEN
    then(assertionError).hasMessage(shouldBeLowerCase('A').create());
  }

}
