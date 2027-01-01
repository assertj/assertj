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
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.MapEntry.entry;
import static org.assertj.core.error.ShouldContainValues.shouldContainValues;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.Sets.set;
import static org.assertj.tests.core.testkit.MapSuppliers.MODIFIABLE_MAPS;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.apache.commons.collections4.map.SingletonMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.common.collect.ImmutableMap;

/// @author Nicolas François
/// @author Joel Costigliola
/// @author Alexander Bischof
class MapAssert_containsValues_Test {

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsValues("Yoda"));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_fail_if_given_values_array_is_null() {
    // GIVEN
    Map<String, String> actual = mapOf(entry("name", "Yoda"), entry("color", "green"));
    String[] values = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(actual).containsValues(values));
    // THEN
    then(npe).hasMessage("The array of values to look for should not be null");
  }

  @Test
  void should_fail_if_given_values_array_is_empty() {
    // GIVEN
    Map<String, String> actual = mapOf(entry("name", "Yoda"), entry("color", "green"));
    String[] values = array();
    // WHEN
    var iae = catchIllegalArgumentException(() -> assertThat(actual).containsValues(values));
    // THEN
    then(iae).hasMessage("The array of values to look for should not be empty");
  }

  @Test
  void should_honor_custom_value_equals_when_comparing_entry_values() {
    // GIVEN
    var map = Map.of("key1", "value1", "key2", "value2");
    // WHEN/THEN
    then(map).usingEqualsForValues(String::equalsIgnoreCase)
             .containsValues("VALUE1")
             .containsValues("VALUE2", "VALUE1");
  }

  @Test
  void should_compare_array_values_by_content() {
    // GIVEN
    Map<String, String[]> actual = mapOf(entry("key1", array("Yoda")), entry("key2", array("Luke", "Leia")));
    String[][] expected = { { "Luke", "Leia" }, { "Yoda" } };
    // WHEN/THEN
    then(actual).containsValues(expected);
  }

  @ParameterizedTest
  @MethodSource({
      "unmodifiableMapsSuccessfulTestCases",
      "modifiableMapsSuccessfulTestCases",
  })
  void should_pass(Map<String, String> actual, String[] expected) {
    assertThat(actual).as(actual.getClass().getName()).containsValues(expected);
  }

  private static Stream<Arguments> unmodifiableMapsSuccessfulTestCases() {
    return Stream.of(arguments(emptyMap(), new String[0]),
                     arguments(singletonMap("name", "Yoda"), array("Yoda")),
                     arguments(new SingletonMap<>("name", "Yoda"), array("Yoda")),
                     arguments(unmodifiableMap(mapOf(entry("name", "Yoda"), entry("job", "Jedi"))), array("Yoda", "Jedi")),
                     arguments(unmodifiableMap(mapOf(entry("name", "Yoda"), entry("job", "Jedi"))), array("Jedi", "Yoda")),
                     arguments(ImmutableMap.of("name", "Yoda", "job", "Jedi"), array("Yoda", "Jedi")),
                     arguments(ImmutableMap.of("name", "Yoda", "job", "Jedi"), array("Jedi", "Yoda")),
                     arguments(Map.of("name", "Yoda", "job", "Jedi"), array("Yoda", "Jedi")),
                     arguments(Map.of("name", "Yoda", "job", "Jedi"), array("Jedi", "Yoda")));
  }

  private static Stream<Arguments> modifiableMapsSuccessfulTestCases() {
    return Stream.of(MODIFIABLE_MAPS)
                 .flatMap(supplier -> Stream.of(arguments(mapOf(supplier, entry("name", "Yoda"), entry("job", "Jedi")),
                                                          array("Yoda")),
                                                arguments(mapOf(supplier, entry("name", "Yoda"), entry("job", "Jedi")),
                                                          array("Yoda", "Jedi")),
                                                arguments(mapOf(supplier, entry("name", "Yoda"), entry("job", "Jedi")),
                                                          array("Jedi", "Yoda"))));
  }

  @ParameterizedTest
  @MethodSource({
      "unmodifiableMapsFailureTestCases",
      "modifiableMapsFailureTestCases",
  })
  void should_fail(Map<String, String> actual, String[] expected, Set<String> notFound) {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsValues(expected));
    // THEN
    then(assertionError).as(actual.getClass().getName())
                        .hasMessage(shouldContainValues(actual, notFound).create());
  }

  private static Stream<Arguments> unmodifiableMapsFailureTestCases() {
    return Stream.of(arguments(emptyMap(),
                               array("Yoda"),
                               set("Yoda")),
                     arguments(singletonMap("name", "Yoda"),
                               array("green"),
                               set("green")),
                     arguments(new SingletonMap<>("name", "Yoda"),
                               array("green"),
                               set("green")),
                     arguments(unmodifiableMap(mapOf(entry("name", "Yoda"), entry("job", "Jedi"))),
                               array("Yoda", "green"),
                               set("green")),
                     arguments(ImmutableMap.of("name", "Yoda", "job", "Jedi"),
                               array("Yoda", "green"),
                               set("green")),
                     arguments(Map.of("name", "Yoda", "job", "Jedi"),
                               array("Yoda", "green"),
                               set("green")),
                     arguments(Map.of("name", "Yoda"),
                               array((String) null), // implementation not permitting null values
                               set((String) null)));
  }

  private static Stream<Arguments> modifiableMapsFailureTestCases() {
    return Stream.of(MODIFIABLE_MAPS)
                 .flatMap(supplier -> Stream.of(arguments(mapOf(supplier, entry("name", "Yoda")),
                                                          array("Yoda", "green"),
                                                          set("green")),
                                                arguments(mapOf(supplier, entry("name", "Yoda"), entry("job", "Jedi")),
                                                          array("Yoda", "green"),
                                                          set("green"))));
  }

}
