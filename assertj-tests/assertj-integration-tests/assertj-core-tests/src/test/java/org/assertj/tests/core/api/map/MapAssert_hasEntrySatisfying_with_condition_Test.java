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
import static org.assertj.core.error.ShouldContainEntry.shouldContainEntry;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.HashMap;
import java.util.Map;

import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class MapAssert_hasEntrySatisfying_with_condition_Test {

  private static final Map<String, String> ACTUAL = mapOf(entry("name", "Yoda"), entry("color", "green"));

  private static final Condition<Map.Entry<String, String>> GREEN_COLOR_CONDITION = colorCondition("green");
  private static final Condition<Map.Entry<String, String>> BLACK_COLOR_CONDITION = colorCondition("black");

  @Test
  void should_fail_if_entry_condition_is_null() {
    // GIVEN
    Condition<Map.Entry<String, String>> entryCondition = null;
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(ACTUAL).hasEntrySatisfying(entryCondition));
    // THEN
    then(exception).hasMessage("The condition to evaluate should not be null");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasEntrySatisfying(GREEN_COLOR_CONDITION));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_any_entry_matching_the_given_condition() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasEntrySatisfying(BLACK_COLOR_CONDITION));
    // THEN
    then(assertionError).hasMessage(shouldContainEntry(ACTUAL, BLACK_COLOR_CONDITION).create());
  }

  @Test
  void should_pass_if_actual_contains_an_entry_matching_the_given_condition() {
    assertThat(ACTUAL).hasEntrySatisfying(GREEN_COLOR_CONDITION);
  }

  @Test
  void should_pass_when_used_like_a_user_would() {
    // GIVEN
    Map<String, Object> map = new HashMap<>();
    map.put("joe", "cool");
    Condition<? super Map.Entry<String, Object>> condition = new Condition<Map.Entry<String, Object>>(entry -> !entry.getKey()
                                                                                                                     .isEmpty()
                                                                                                               && entry.getValue() != null,
                                                                                                      "non empty key and non null value");
    // WHEN/THEN
    then(map).hasEntrySatisfying(condition);
  }

  private static Condition<Map.Entry<String, String>> colorCondition(String color) {
    return new Condition<>(entry -> entry.getKey().equals("color") && entry.getValue().equals(color), "%s color condition",
                           color);
  }

}
