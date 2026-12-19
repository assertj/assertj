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
package org.assertj.tests.core.matcher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.ErrorMessagesForTest.shouldBeEqualMessage;

import org.assertj.core.error.AssertionErrorCreator;
import org.assertj.core.matcher.AssertionMatcher;
import org.hamcrest.Description;
import org.hamcrest.StringDescription;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AssertionMatcher_matches_Test {
  private static final Integer ZERO = 0;
  private static final Integer ONE = 1;

  private final AssertionMatcher<Integer> isZeroMatcher = new AssertionMatcher<>() {
    @Override
    public void assertion(Integer actual) throws AssertionError {
      assertThat(actual).isZero();
    }
  };

  /**
   * Stacktrace filtering must be disabled in order to check frames in
   * {@link this#matcher_should_fill_description_when_assertion_fails()}.
   */
  @BeforeEach
  public void setUp() {
    AssertionErrorCreator.instance().setRemoveAssertJRelatedElementsFromStackTrace(false);
  }

  @Test
  void matcher_should_pass_when_assertion_passes() {
    assertThat(isZeroMatcher.matches(ZERO)).isTrue();
  }

  @Test
  void matcher_should_not_fill_description_when_assertion_passes() {
    // GIVEN
    Description description = new StringDescription();
    assertThat(isZeroMatcher.matches(ZERO)).isTrue();
    // WHEN
    isZeroMatcher.describeTo(description);
    // THEN
    then(description).hasToString("");
  }

  @Test
  void matcher_should_fail_when_assertion_fails() {
    assertThat(isZeroMatcher.matches(ONE)).isFalse();
  }

  /**
   * {@link AssertionErrorCreator#removeAssertJRelatedElementsFromStackTrace} must be set to true
   * in order for this test to pass. It is in {@link this#setUp()}.
   */
  @Test
  void matcher_should_fill_description_when_assertion_fails() {
    // GIVEN
    Description description = new StringDescription();
    assertThat(isZeroMatcher.matches(ONE)).isFalse();
    // WHEN
    isZeroMatcher.describeTo(description);
    // THEN
    String messageDescription = "AssertionError with message: " + shouldBeEqualMessage("1", "0")
                                + "%n%nStacktrace was: ".formatted();
    then(description.toString()).startsWith(messageDescription);
    String stackTrace = description.toString().substring(messageDescription.length());
    then(stackTrace).contains("%nexpected: 0%n but was: 1".formatted(),
                              "org.assertj.tests.core.matcher.AssertionMatcher_matches_Test$1.assertion(AssertionMatcher_matches_Test.java:",
                              "org.assertj.core.matcher.AssertionMatcher.matches(AssertionMatcher.java:",
                              "org.assertj.tests.core.matcher.AssertionMatcher_matches_Test.matcher_should_fill_description_when_assertion_fails(AssertionMatcher_matches_Test.java:");
  }

}
