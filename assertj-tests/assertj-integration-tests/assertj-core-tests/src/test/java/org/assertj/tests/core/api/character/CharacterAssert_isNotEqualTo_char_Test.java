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
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveCharacterComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class CharacterAssert_isNotEqualTo_char_Test {

  private static final ComparatorBasedComparisonStrategy CASE_INSENSITIVE_STRATEGY = new ComparatorBasedComparisonStrategy(CaseInsensitiveCharacterComparator.INSTANCE);

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Character actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualTo('a'));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Character actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CaseInsensitiveCharacterComparator.INSTANCE)
                                                                      .isNotEqualTo('a'));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_pass_if_characters_are_not_equal() {
    assertThat('a').isNotEqualTo('b');
  }

  @Test
  void should_fail_if_characters_are_equal() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat('b').isNotEqualTo('b'));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual('b', 'b').create());
  }

  @Test
  void should_pass_if_characters_are_not_equal_according_to_custom_comparison_strategy() {
    assertThat('a').usingComparator(CaseInsensitiveCharacterComparator.INSTANCE).isNotEqualTo('b');
  }

  @Test
  void should_fail_if_characters_are_equal_according_to_custom_comparison_strategy() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat('b').usingComparator(CaseInsensitiveCharacterComparator.INSTANCE)
                                                                   .isNotEqualTo('B'));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual('b', 'B', CASE_INSENSITIVE_STRATEGY).create());
  }

}
