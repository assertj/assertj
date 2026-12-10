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
package org.assertj.tests.core.api.charsequence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotEndWithWhitespaces.shouldNotEndWithWhitespaces;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.api.charsequence.CharSequenceAssert_doesNotStartWithWhitespaces_Test.WHITESPACES;
import static org.assertj.tests.core.api.charsequence.CharSequenceAssert_doesNotStartWithWhitespaces_Test.unescapeUnicode;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * @author Lim Wonjae
 */
class CharSequenceAssert_doesNotEndWithWhitespaces_Test {

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    String actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotEndWithWhitespaces());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @ParameterizedTest
  @MethodSource
  protected void should_pass_if_actual_does_not_end_with_whitespaces(String actual) {
    assertThat(actual).doesNotEndWithWhitespaces();
  }

  static Stream<String> should_pass_if_actual_does_not_end_with_whitespaces() {
    return Stream.concat(Stream.of("<abc>", "  ?", "\t\t\"", ""),
                         Stream.of(WHITESPACES).map(whitespace -> unescapeUnicode(whitespace + "abc")));
  }

  @ParameterizedTest
  @MethodSource
  protected void should_fail_if_actual_ends_with_whitespaces(String actual) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotEndWithWhitespaces());
    // THEN
    then(assertionError).hasMessage(shouldNotEndWithWhitespaces(actual).create());
  }

  static Stream<String> should_fail_if_actual_ends_with_whitespaces() {
    return Stream.of(WHITESPACES).map(whitespace -> unescapeUnicode("abc" + whitespace));
  }

}
