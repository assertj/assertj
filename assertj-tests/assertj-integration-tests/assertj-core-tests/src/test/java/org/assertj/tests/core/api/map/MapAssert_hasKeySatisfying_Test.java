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
package org.assertj.tests.core.api.map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.MapEntry.entry;
import static org.assertj.core.error.ShouldContainKey.shouldContainKey;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Map;

import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class MapAssert_hasKeySatisfying_Test {

  private static final Map<String, String> ACTUAL = mapOf(entry("name", "Yoda"), entry("color", "green"));

  private static final Condition<String> IS_COLOR = new Condition<>("color"::equals, "is color condition");
  private static final Condition<Object> IS_AGE = new Condition<>("age"::equals, "is age condition");

  @Test
  void should_fail_if_condition_is_null() {
    // GIVEN
    Condition<String> keyCondition = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).hasKeySatisfying(keyCondition));
    // THEN
    then(exception).hasMessage("The condition to evaluate should not be null");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasKeySatisfying(IS_COLOR));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_any_key_matching_the_given_condition() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasKeySatisfying(IS_AGE));
    // THEN
    then(assertionError).hasMessage(shouldContainKey(ACTUAL, IS_AGE).create());
  }

  @Test
  void should_pass_if_actual_contains_a_key_matching_the_given_condition() {
    assertThat(ACTUAL).hasKeySatisfying(IS_COLOR);
  }

}
