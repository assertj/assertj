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
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import org.assertj.tests.core.testkit.CaseInsensitiveCharacterComparator;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
class CharacterAssert_usingDefaultComparator_Test {

  @Test
  void should_revert_to_default_comparator_for_equality_assertions() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat('a').usingComparator(CaseInsensitiveCharacterComparator.INSTANCE)
                                                                   .usingDefaultComparator()
                                                                   .isEqualTo('A'));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), 'a', 'A'));
  }

  @Test
  void should_revert_to_default_comparator_for_comparison_assertions() {
    assertThat('b').usingComparator(CaseInsensitiveCharacterComparator.INSTANCE)
                   .usingDefaultComparator()
                   .isGreaterThan('B');
  }

  @Test
  void should_fail_with_default_comparison_after_reverting_to_default_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat('B').usingComparator(CaseInsensitiveCharacterComparator.INSTANCE)
                                                                   .usingDefaultComparator()
                                                                   .isGreaterThan('b'));
    // THEN
    then(assertionError).hasMessage(shouldBeGreater('B', 'b').create());
  }

}
