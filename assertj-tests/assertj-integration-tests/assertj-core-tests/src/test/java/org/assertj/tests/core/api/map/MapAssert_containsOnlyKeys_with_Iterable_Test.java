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

import static java.util.Collections.emptyList;
import static java.util.Collections.emptyMap;
import static java.util.Collections.emptySet;
import static java.util.Collections.singletonMap;
import static java.util.Collections.unmodifiableMap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.MapEntry.entry;
import static org.assertj.core.error.ShouldContainOnlyKeys.shouldContainOnlyKeys;
import static org.assertj.core.internal.ErrorMessages.keysToLookForIsEmpty;
import static org.assertj.core.internal.ErrorMessages.keysToLookForIsNull;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Sets.set;
import static org.assertj.tests.core.testkit.MapSuppliers.CASE_INSENSITIVE_MAPS;
import static org.assertj.tests.core.testkit.MapSuppliers.MODIFIABLE_MAPS;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.apache.commons.collections4.map.CaseInsensitiveMap;
import org.apache.commons.collections4.map.SingletonMap;
import org.apache.commons.lang3.ArrayUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.common.collect.ImmutableMap;

class MapAssert_containsOnlyKeys_with_Iterable_Test {

  private static final Map<String, String> ACTUAL = mapOf(entry("name", "Yoda"), entry("color", "green"));

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, String> actual = null;
    List<String> keys = list("name");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnlyKeys(keys));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_given_keys_iterable_is_null() {
    // GIVEN
    Iterable<String> keys = null;
    // WHEN
    var thrown = catchNullPointerException(() -> assertThat(ACTUAL).containsOnlyKeys(keys));
    // THEN
    then(thrown).hasMessage(keysToLookForIsNull("keys iterable"));
  }

  @Test
  void should_fail_if_given_keys_iterable_is_empty() {
    // GIVEN
    List<String> keys = emptyList();
    // WHEN
    var thrown = catchIllegalArgumentException(() -> assertThat(ACTUAL).containsOnlyKeys(keys));
    // THEN
    then(thrown).hasMessage(keysToLookForIsEmpty("keys iterable"));
  }

  @Test
  void should_pass_with_iterable_of_subclass_of_key_type() {
    // GIVEN
    Map<Number, String> actual = mapOf(entry(1, "int"), entry(2, "int"));
    List<Integer> keys = list(1, 2); // not a List<Number>
    // WHEN/THEN
    then(actual).containsOnlyKeys(keys);
  }

  @Test
  void should_pass_treating_Path_as_a_single_key() {
    // GIVEN
    Path path = Path.of("dir", "file"); // iterating it would give "dir" and "file"
    Map<Path, String> actual = mapOf(entry(path, "content"));
    // WHEN/THEN
    then(actual).containsOnlyKeys(path);
  }

  @Test
  void should_fail_treating_Path_as_a_single_key() {
    // GIVEN
    Path path = Path.of("dir", "file");
    Path other = Path.of("other");
    Map<Path, String> actual = mapOf(entry(other, "content"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnlyKeys(path));
    // THEN
    then(assertionError).hasMessage(shouldContainOnlyKeys(actual, array(path), set(path), set(other)).create());
  }

  @ParameterizedTest
  @MethodSource({
      "unmodifiableMapsSuccessfulTestCases",
      "modifiableMapsSuccessfulTestCases",
      "caseInsensitiveMapsSuccessfulTestCases",
  })
  void should_pass(Map<String, String> actual, List<String> expected) {
    // GIVEN
    int initialSize = actual.size();
    // WHEN
    assertThat(actual).as(actual.getClass().getName()).containsOnlyKeys(expected);
    // THEN
    then(actual).hasSize(initialSize);
  }

  private static Stream<Arguments> unmodifiableMapsSuccessfulTestCases() {
    return Stream.of(arguments(emptyMap(), emptyList()),
                     arguments(singletonMap("name", "Yoda"), list("name")),
                     arguments(new SingletonMap<>("name", "Yoda"), list("name")),
                     arguments(unmodifiableMap(mapOf(entry("name", "Yoda"), entry("job", "Jedi"))), list("name", "job")),
                     arguments(unmodifiableMap(mapOf(entry("name", "Yoda"), entry("job", "Jedi"))), list("job", "name")),
                     arguments(ImmutableMap.of("name", "Yoda", "job", "Jedi"), list("name", "job")),
                     arguments(ImmutableMap.of("name", "Yoda", "job", "Jedi"), list("job", "name")),
                     arguments(Map.of("name", "Yoda", "job", "Jedi"), list("name", "job")),
                     arguments(Map.of("name", "Yoda", "job", "Jedi"), list("job", "name")));
  }

  private static Stream<Arguments> modifiableMapsSuccessfulTestCases() {
    return Stream.of(MODIFIABLE_MAPS)
                 .flatMap(supplier -> Stream.of(arguments(mapOf(supplier, entry("name", "Yoda"), entry("job", "Jedi")),
                                                          list("name", "job")),
                                                arguments(mapOf(supplier, entry("name", "Yoda"), entry("job", "Jedi")),
                                                          list("job", "name"))));
  }

  private static Stream<Arguments> caseInsensitiveMapsSuccessfulTestCases() {
    return Stream.of(ArrayUtils.add(CASE_INSENSITIVE_MAPS, CaseInsensitiveMap::new))
                 .flatMap(supplier -> Stream.of(arguments(mapOf(supplier, entry("NAME", "Yoda"), entry("Job", "Jedi")),
                                                          list("name", "job")),
                                                arguments(mapOf(supplier, entry("NAME", "Yoda"), entry("Job", "Jedi")),
                                                          list("Name", "Job"))));
  }

  @ParameterizedTest
  @MethodSource({
      "unmodifiableMapsFailureTestCases",
      "modifiableMapsFailureTestCases",
      "caseInsensitiveMapsFailureTestCases",
  })
  void should_fail(Map<String, String> actual, List<String> expected, Set<String> notFound, Set<String> notExpected) {
    // GIVEN
    int initialSize = actual.size();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnlyKeys(expected));
    // THEN
    then(assertionError).as(actual.getClass().getName())
                        .hasMessage(shouldContainOnlyKeys(actual, expected.toArray(), notFound, notExpected).create());
    then(actual).hasSize(initialSize);
  }

  private static Stream<Arguments> unmodifiableMapsFailureTestCases() {
    return Stream.of(arguments(emptyMap(),
                               list("name"),
                               set("name"),
                               emptySet()),
                     arguments(singletonMap("name", "Yoda"),
                               list("color"),
                               set("color"),
                               set("name")),
                     arguments(ImmutableMap.of("name", "Yoda", "job", "Jedi"),
                               list("name", "color"),
                               set("color"),
                               set("job")),
                     arguments(Map.of("name", "Yoda"),
                               list((String) null), // implementation not permitting null keys
                               set((String) null),
                               set("name")));
  }

  private static Stream<Arguments> modifiableMapsFailureTestCases() {
    return Stream.of(MODIFIABLE_MAPS)
                 .flatMap(supplier -> Stream.of(arguments(mapOf(supplier, entry("name", "Yoda")),
                                                          list("name", "color"),
                                                          set("color"),
                                                          emptySet()),
                                                arguments(mapOf(supplier, entry("name", "Yoda"), entry("job", "Jedi")),
                                                          list("name"),
                                                          emptySet(),
                                                          set("job"))));
  }

  private static Stream<Arguments> caseInsensitiveMapsFailureTestCases() {
    return Stream.of(CASE_INSENSITIVE_MAPS)
                 .flatMap(supplier -> Stream.of(arguments(mapOf(supplier, entry("NAME", "Yoda"), entry("Job", "Jedi")),
                                                          list("Name", "Color"),
                                                          set("Color"),
                                                          set("Job"))));
  }

}
