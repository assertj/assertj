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
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.HashMap;
import java.util.Map;

import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.AbstractObjectAssert;
import org.assertj.core.api.MapAssert;
import org.assertj.tests.core.testkit.NavigationMethodBaseTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MapAssert_extractingByKey_with_Key_Test implements NavigationMethodBaseTest<MapAssert<Object, Object>> {

  private static final Object NAME = "name";
  private Map<Object, Object> map;

  @BeforeEach
  void setup() {
    map = new HashMap<>();
    map.put(NAME, "kawhi");
    map.put("age", 25);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<Object, Object> map = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(map).extractingByKey(NAME));
    // THEN
    then(assertionError).hasMessageContainingAll("[extractingByKey: name]", actualIsNull());
  }

  @Test
  void should_allow_object_assertions_on_value_extracted_from_given_map_key() {
    // WHEN
    AbstractObjectAssert<?, Object> result = assertThat(map).extractingByKey(NAME);
    // THEN
    result.isEqualTo("kawhi");
  }

  @Test
  void should_fail_if_key_is_unknown() {
    // WHEN
    var error = expectAssertionError(() -> assertThat(map).extractingByKey("unknown"));
    // THEN
    then(error).hasMessageContainingAll("[extractingByKey: unknown]", "to contain key:", "unknown");
  }

  @Test
  void should_extract_null_object_from_known_key() {
    // GIVEN
    map.put(NAME, null);
    // WHEN/THEN
    then(map).extractingByKey(NAME).isNull();
  }

  @Test
  void should_use_key_name_as_description() {
    // WHEN
    var error = expectAssertionError(() -> assertThat(map).extractingByKey(NAME).isNull());
    // THEN
    then(error).hasMessageContaining("[extractingByKey: name]");
  }

  @Test
  void should_keep_existing_description_if_set_when_extracting_value_object() {
    // WHEN
    var error = expectAssertionError(() -> assertThat(map).as("check name").extractingByKey(NAME).isNull());
    // THEN
    then(error).hasMessageContaining("[check name]");
  }

  @Override
  public MapAssert<Object, Object> getAssertion() {
    return assertThat(map);
  }

  @Override
  public AbstractAssert<?, ?> invoke_navigation_method(MapAssert<Object, Object> assertion) {
    return assertion.extractingByKey(NAME);
  }

}
