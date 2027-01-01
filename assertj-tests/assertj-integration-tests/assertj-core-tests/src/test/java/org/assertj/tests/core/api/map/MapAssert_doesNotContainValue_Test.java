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

import static java.util.Collections.emptyMap;
import static java.util.Collections.singletonMap;
import static java.util.Collections.unmodifiableMap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.MapEntry.entry;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.error.ShouldNotContainValue.shouldNotContainValue;
import static org.assertj.tests.core.testkit.MapSuppliers.MODIFIABLE_MAPS;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.Map;
import java.util.stream.Stream;

import org.apache.commons.collections4.map.SingletonMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.common.collect.ImmutableMap;

/// @author Nicolas François
/// @author Joel Costigliola
class MapAssert_doesNotContainValue_Test {

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotContainValue("Yoda"));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_pass_with_custom_value_equals_if_no_value_matches() {
    // GIVEN
    var map = Map.of("key", "value");
    // WHEN/THEN
    then(map).usingEqualsForValues(String::equalsIgnoreCase)
             .doesNotContainValue("otherValue");
  }

  @Test
  void should_fail_with_custom_value_equals_if_a_value_matches() {
    // GIVEN
    var map = Map.of("key", "value");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(map).usingEqualsForValues(String::equalsIgnoreCase)
                                                                   .doesNotContainValue("Value"));
    // THEN
    then(assertionError).hasMessage(shouldNotContainValue(map, "Value").create());
  }

  @Test
  void should_fail_if_an_array_value_has_the_same_content() {
    // GIVEN
    Map<String, byte[]> actual = singletonMap("key", new byte[] { 1, 2 });
    byte[] value = { 1, 2 };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotContainValue(value));
    // THEN
    then(assertionError).hasMessage(shouldNotContainValue(actual, value).create());
  }

  @Test
  void should_pass_if_array_values_have_different_content() {
    // GIVEN
    Map<String, byte[]> actual = singletonMap("key", new byte[] { 1, 2 });
    // WHEN/THEN
    then(actual).doesNotContainValue(new byte[] { 1, 3 });
  }

  @ParameterizedTest
  @MethodSource({
      "unmodifiableMapsSuccessfulTestCases",
      "modifiableMapsSuccessfulTestCases",
  })
  void should_pass(Map<String, String> actual, String expected) {
    assertThat(actual).as(actual.getClass().getName()).doesNotContainValue(expected);
  }

  private static Stream<Arguments> unmodifiableMapsSuccessfulTestCases() {
    return Stream.of(arguments(emptyMap(), "Yoda"),
                     arguments(singletonMap("name", "Yoda"), "green"),
                     arguments(new SingletonMap<>("name", "Yoda"), "green"),
                     arguments(unmodifiableMap(mapOf(entry("name", "Yoda"), entry("job", "Jedi"))), "green"),
                     arguments(ImmutableMap.of("name", "Yoda", "job", "Jedi"), "green"),
                     arguments(Map.of("name", "Yoda", "job", "Jedi"), "green"),
                     // implementation not permitting null values
                     arguments(Map.of("name", "Yoda"), null));
  }

  private static Stream<Arguments> modifiableMapsSuccessfulTestCases() {
    return Stream.of(MODIFIABLE_MAPS)
                 .flatMap(supplier -> Stream.of(arguments(mapOf(supplier, entry("name", "Yoda")),
                                                          "green"),
                                                arguments(mapOf(supplier, entry("name", "Yoda"), entry("job", "Jedi")),
                                                          "green")));
  }

  @ParameterizedTest
  @MethodSource({
      "unmodifiableMapsFailureTestCases",
      "modifiableMapsFailureTestCases",
  })
  void should_fail(Map<String, String> actual, String expected) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotContainValue(expected));
    // THEN
    then(assertionError).as(actual.getClass().getName())
                        .hasMessage(shouldNotContainValue(actual, expected).create());
  }

  private static Stream<Arguments> unmodifiableMapsFailureTestCases() {
    return Stream.of(arguments(singletonMap("name", "Yoda"), "Yoda"),
                     arguments(new SingletonMap<>("name", "Yoda"), "Yoda"),
                     arguments(unmodifiableMap(mapOf(entry("name", "Yoda"), entry("job", "Jedi"))), "Yoda"),
                     arguments(ImmutableMap.of("name", "Yoda", "job", "Jedi"), "Yoda"),
                     arguments(Map.of("name", "Yoda", "job", "Jedi"), "Yoda"));
  }

  private static Stream<Arguments> modifiableMapsFailureTestCases() {
    return Stream.of(MODIFIABLE_MAPS)
                 .flatMap(supplier -> Stream.of(arguments(mapOf(supplier, entry("name", "Yoda"), entry("job", "Jedi")), "Yoda"),
                                                arguments(mapOf(supplier, entry("name", "Yoda"), entry("job", "Jedi")), "Jedi")));
  }

}
