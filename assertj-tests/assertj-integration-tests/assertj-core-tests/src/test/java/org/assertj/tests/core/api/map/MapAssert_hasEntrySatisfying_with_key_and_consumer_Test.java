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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.MapEntry.entry;
import static org.assertj.core.error.ShouldContainKeys.shouldContainKeys;
import static org.assertj.core.error.ShouldContainPattern.shouldContainPattern;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/// @author Valeriy Vyrva
class MapAssert_hasEntrySatisfying_with_key_and_consumer_Test {

  private static final Pattern IS_DIGITS = Pattern.compile("^\\d+$");

  private static final Map<String, String> ACTUAL = mapOf(entry("name", "Yoda"), entry("color", "green"), entry(null, null));

  @Test
  void should_pass_if_actual_contains_null_key_with_value_matching_requirements() {
    // GIVEN
    String key = null;
    // WHEN/THEN
    then(ACTUAL).hasEntrySatisfying(key, s -> assertThat(s).isNull());
  }

  @Test
  void should_pass_if_actual_contains_key_with_value_matching_requirements() {
    assertThat(ACTUAL).hasEntrySatisfying("name", s -> assertThat(s).startsWith("Yo"));
  }

  @Test
  void should_pass_when_used_like_a_user_would() {
    // GIVEN
    Map<String, String> map = Map.of("key1", "value1", "key2", "value2");
    // WHEN/THEN
    then(map).hasEntrySatisfying("key1", v -> assertThat(v).startsWith("val"));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasEntrySatisfying("name",
                                                                                          o -> assertThat(o).isNotNull()));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_contain_key() {
    // GIVEN
    String key = "id";
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasEntrySatisfying(key,
                                                                                          s -> assertThat(s).containsPattern(IS_DIGITS)));
    // THEN
    then(assertionError).hasMessage(shouldContainKeys(ACTUAL, Set.of(key)).create());
  }

  @Test
  void should_fail_if_actual_contains_key_with_value_not_matching_requirements() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasEntrySatisfying("name",
                                                                                          s -> assertThat(s).containsPattern(IS_DIGITS)));
    // THEN
    then(assertionError).hasMessage(shouldContainPattern("Yoda", IS_DIGITS.pattern()).create());
  }

  @Test
  void should_fail_if_actual_contains_null_key_with_value_not_matching_requirements() {
    // GIVEN
    String key = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).hasEntrySatisfying(key, s -> assertThat(s).isNotNull()));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

}
