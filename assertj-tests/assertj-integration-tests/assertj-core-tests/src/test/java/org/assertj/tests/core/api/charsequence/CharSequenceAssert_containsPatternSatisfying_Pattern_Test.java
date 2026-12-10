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
import static org.assertj.core.api.InstanceOfAssertFactories.THROWABLE;
import static org.assertj.core.error.ShouldContainCharSequence.shouldContain;
import static org.assertj.core.error.ShouldContainPattern.shouldContainPattern;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import org.assertj.core.api.CharSequenceAssert;
import org.assertj.core.api.SoftAssertions;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.junit.jupiter.api.Test;

/**
 * Tests for <code>{@link CharSequenceAssert#containsPatternSatisfying(Pattern, Consumer)}</code>.
 */
class CharSequenceAssert_containsPatternSatisfying_Pattern_Test {
  @Test
  void should_pass_if_string_contains_given_pattern_and_first_match_satisfies_assertion() {
    // GIVEN
    Pattern pattern = Pattern.compile(".o(.o)");
    // WHEN/THEN
    then("Frodo").containsPatternSatisfying(pattern, matcher -> assertThat(matcher.group(1)).isEqualTo("do"));
  }

  @Test
  void should_fail_if_string_does_not_contain_given_pattern() {
    // GIVEN
    Pattern pattern = Pattern.compile("(o.a)");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat("Frodo").containsPatternSatisfying(pattern,
                                                                                                  matcher -> assertThat(true).isTrue()));
    // THEN
    then(assertionError).hasMessage(shouldContainPattern("Frodo", pattern.toString()).create());
  }

  @Test
  void should_pass_if_string_contains_given_pattern_but_match_does_not_satisfy_assertion() {
    // GIVEN
    Pattern pattern = Pattern.compile(".(a.)");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat("bar").containsPatternSatisfying(pattern,
                                                                                                matcher -> assertThat(matcher.group(1)).contains("z")));
    // THEN
    then(assertionError).hasMessage(shouldContain("ar", "z", StandardComparisonStrategy.instance()).create());
  }

  @Test
  public void should_work_with_soft_assertions() {
    // GIVEN
    SoftAssertions softly = new SoftAssertions();
    Pattern pattern = Pattern.compile(".(a.)");
    // WHEN
    softly.assertThat("bar").containsPatternSatisfying(pattern, matcher -> assertThat(matcher.group(1)).contains("z"));
    // THEN
    List<AssertionError> errors = softly.assertionErrorsCollected();
    then(errors).singleElement(THROWABLE).hasMessage(shouldContain("ar", "z", StandardComparisonStrategy.instance()).create());
  }
}
