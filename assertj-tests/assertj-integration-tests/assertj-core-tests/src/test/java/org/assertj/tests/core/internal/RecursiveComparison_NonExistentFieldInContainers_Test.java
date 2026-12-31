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
package org.assertj.tests.core.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenIllegalArgumentException;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.junit.jupiter.api.Timeout.ThreadMode.SEPARATE_THREAD;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.io.InvalidClassException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.stream.Stream;

import org.assertj.tests.core.api.recursive.data.WithObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/// Tests for AssertJ issue #3354.
///
/// Verifies that comparing a non-existent field within a container (Iterable, Array, Optional, AtomicReference,
/// AtomicReferenceArray, Map, other atomic types) or a java type correctly throws an [IllegalArgumentException].
///
/// @author Dongmin Cha
@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
class RecursiveComparison_NonExistentFieldInContainers_Test {

  static class Player {
    String name;

    Player(String name) {
      this.name = name;
    }
  }

  static class TeamWithList {
    List<Player> players;

    TeamWithList(List<Player> players) {
      this.players = players;
    }
  }

  static class TeamWithSet {
    Set<Player> players;

    TeamWithSet(Set<Player> players) {
      this.players = players;
    }
  }

  static class TeamWithArray {
    Player[] players;

    TeamWithArray(Player[] players) {
      this.players = players;
    }
  }

  static class TeamWithOptionalPlayer {
    Optional<Player> player;

    TeamWithOptionalPlayer(Optional<Player> player) {
      this.player = player;
    }
  }

  static class TeamWithAtomicReferencePlayer {
    AtomicReference<Player> player;

    TeamWithAtomicReferencePlayer(AtomicReference<Player> player) {
      this.player = player;
    }
  }

  static class TeamWithAtomicReferenceArray {
    AtomicReferenceArray<Player> players;

    TeamWithAtomicReferenceArray(Player... players) {
      this.players = new AtomicReferenceArray<>(players);
    }
  }

  static class TeamWithMap {
    Map<?, ?> players;

    TeamWithMap(Map<?, ?> players) {
      this.players = players;
    }
  }

  static class Document {
    Path path;

    Document(Path path) {
      this.path = path;
    }
  }

  @Nested
  @DisplayName("for Iterable containers (List/Set)")
  class ForIterable {

    @Test
    void should_throw_exception_when_comparing_non_existent_field_in_list() {
      // GIVEN
      var actual = new TeamWithList(List.of(new Player("Son")));
      var expected = new TeamWithList(List.of(new Player("Maddison")));
      // WHEN & THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("players.salary")
                                                                        .isEqualTo(expected))
                                    .withMessageContaining("players.salary");
    }

    @Test
    void should_throw_exception_when_comparing_non_existent_field_in_set() {
      // GIVEN
      var actual = new TeamWithSet(Set.of(new Player("Son")));
      var expected = new TeamWithSet(Set.of(new Player("Maddison")));
      // WHEN & THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("players.salary")
                                                                        .isEqualTo(expected))
                                    .withMessageContaining("players.salary");
    }
  }

  @Nested
  @DisplayName("for Array containers")
  class ForArray {

    @Test
    void should_throw_exception_when_comparing_non_existent_field_in_array() {
      // GIVEN
      var actual = new TeamWithArray(new Player[] { new Player("Son") });
      var expected = new TeamWithArray(new Player[] { new Player("Maddison") });
      // WHEN & THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("players.salary")
                                                                        .isEqualTo(expected))
                                    .withMessageContaining("players.salary");
    }
  }

  @Nested
  @DisplayName("for Optional wrappers")
  class ForOptional {

    @Test
    void should_throw_exception_when_comparing_non_existent_field_in_optional() {
      // GIVEN
      var actual = new TeamWithOptionalPlayer(Optional.of(new Player("Son")));
      var expected = new TeamWithOptionalPlayer(Optional.of(new Player("Kane")));
      // WHEN & THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("player.value.salary")
                                                                        .isEqualTo(expected))
                                    .withMessageContaining("player.value.salary");
    }
  }

  @Nested
  @DisplayName("for AtomicReference wrappers")
  class ForAtomicReference {

    @Test
    void should_throw_exception_when_comparing_non_existent_field_in_atomic_reference() {
      // GIVEN
      var actual = new TeamWithAtomicReferencePlayer(new AtomicReference<>(new Player("Son")));
      var expected = new TeamWithAtomicReferencePlayer(new AtomicReference<>(new Player("Kane")));
      // WHEN & THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("player.value.salary")
                                                                        .isEqualTo(expected))
                                    .withMessageContaining("player.value.salary");
    }
  }

  @Nested
  @DisplayName("for AtomicReferenceArray containers")
  class ForAtomicReferenceArray {

    @ParameterizedTest
    @ValueSource(strings = { "players.name", "players.salary", "players.array.name", "players.array[00].name",
        "players.array[0].salary" })
    void should_throw_exception_when_comparing_non_existent_field_in_atomic_reference_array(String field) {
      // GIVEN
      var actual = new TeamWithAtomicReferenceArray(new Player("Son"));
      var expected = new TeamWithAtomicReferenceArray(new Player("Kane"));
      // WHEN/THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields(field)
                                                                        .isEqualTo(expected))
                                    .withMessageContaining(field);
    }

    @Test
    void should_only_compare_given_field_of_atomic_reference_array_element() {
      // GIVEN
      var actual = new TeamWithAtomicReferenceArray(new Player("Son"), new Player("Kane"));
      var expected = new TeamWithAtomicReferenceArray(new Player("Son"), new Player("Maddison"));
      // WHEN/THEN
      then(actual).usingRecursiveComparison()
                  .comparingOnlyFields("players.array[0].name")
                  .isEqualTo(expected);
    }

    @Test
    void should_fail_when_compared_field_of_atomic_reference_array_element_differs() {
      // GIVEN
      var actual = new TeamWithAtomicReferenceArray(new Player("Son"), new Player("Kane"));
      var expected = new TeamWithAtomicReferenceArray(new Player("Son"), new Player("Maddison"));
      // WHEN
      var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("players.array[1].name")
                                                                        .isEqualTo(expected));
      // THEN
      then(assertionError).hasMessageContaining("field/property 'players.array[1].name' differ");
    }
  }

  @Nested
  @DisplayName("for Path, an Iterable containing itself")
  class ForPath {

    @ParameterizedTest
    @ValueSource(strings = { "report.txt", "docs/report.txt", "/" })
    // a regression would loop forever, fail instead of hanging the build
    // a separate thread is needed as the loop does not react to the interruption used by the default thread mode
    @Timeout(value = 10, threadMode = SEPARATE_THREAD)
    void should_throw_exception_when_comparing_non_existent_field_in_path(String path) {
      // GIVEN
      var actual = new Document(Path.of(path));
      var expected = new Document(Path.of("other.txt"));
      // WHEN/THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("path.size")
                                                                        .isEqualTo(expected))
                                    .withMessageContaining("path.size");
    }
  }

  @Nested
  @DisplayName("for Map containers")
  class ForMap {

    @ParameterizedTest
    @ValueSource(strings = { "players.name", "players.striker.salary", "players.keeper", "players.keeper.name" })
    void should_throw_exception_when_comparing_non_existent_field_in_map(String field) {
      // GIVEN
      var actual = new TeamWithMap(Map.of("striker", new Player("Son")));
      var expected = new TeamWithMap(Map.of("striker", new Player("Kane")));
      // WHEN/THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields(field)
                                                                        .isEqualTo(expected))
                                    .withMessageContaining(field);
    }

    @Test
    void should_throw_exception_when_comparing_non_existent_field_in_sorted_map() {
      // GIVEN
      var actual = new TeamWithMap(new TreeMap<>(Map.of("striker", new Player("Son"))));
      var expected = new TeamWithMap(new TreeMap<>(Map.of("striker", new Player("Kane"))));
      // WHEN/THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("players.name")
                                                                        .isEqualTo(expected))
                                    .withMessageContaining("players.name");
    }

    @ParameterizedTest
    @MethodSource
    void should_compare_existing_field_of_map_value(Object key, String field) {
      // GIVEN
      var actual = new TeamWithMap(mapOf(key, new Player("Son")));
      var expected = new TeamWithMap(mapOf(key, new Player("Kane")));
      // WHEN
      var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields(field)
                                                                        .isEqualTo(expected));
      // THEN
      then(assertionError).hasMessageContaining("field/property 'players' differ");
    }

    private static Stream<Arguments> should_compare_existing_field_of_map_value() {
      return Stream.of(arguments("striker", "players.striker"),
                       arguments("striker", "players.striker.name"),
                       arguments(10, "players.10.name"),
                       arguments("john.doe", "players.john.doe.name"),
                       arguments("john.doe", "players.john"),
                       arguments(List.of("striker"), "players.name"),
                       arguments(null, "players.name"));
    }

    @Test
    void should_find_compared_field_when_several_keys_match_its_path() {
      // GIVEN
      var actual = new TeamWithMap(Map.of("john", new Player("Son"), "john.doe", new Player("Kane")));
      var expected = new TeamWithMap(Map.of("john", new Player("Maddison"), "john.doe", new Player("Kane")));
      // WHEN/THEN
      then(actual).usingRecursiveComparison()
                  .comparingOnlyFields("players.john.doe.name")
                  .isEqualTo(expected);
    }

    @Test
    void should_accept_any_field_when_map_is_empty() {
      // GIVEN
      var actual = new TeamWithMap(Map.of());
      var expected = new TeamWithMap(new HashMap<>());
      // WHEN/THEN
      then(actual).usingRecursiveComparison()
                  .comparingOnlyFields("players.striker.name")
                  .isEqualTo(expected);
    }

    @Test
    void should_accept_key_missing_from_the_map_of_the_first_element_only() {
      // GIVEN
      var actual = List.of(Map.of("striker", new Player("Son")), Map.of("keeper", new Player("Vicario")));
      var expected = List.of(Map.of("striker", new Player("Son")), Map.of("keeper", new Player("Vicario")));
      // WHEN/THEN
      then(actual).usingRecursiveComparison()
                  .comparingOnlyFields("keeper.name")
                  .isEqualTo(expected);
    }
  }

  @Nested
  @DisplayName("for atomic types holding primitives")
  class ForPrimitiveAtomics {

    @ParameterizedTest
    @MethodSource
    void should_throw_exception_when_comparing_non_existent_field_in_primitive_atomic(Object atomic, String field) {
      // GIVEN
      var actual = WithObject.of(atomic);
      // WHEN/THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields(field)
                                                                        .isEqualTo(WithObject.of(atomic)))
                                    .withMessageContaining(field);
    }

    private static Stream<Arguments> should_throw_exception_when_comparing_non_existent_field_in_primitive_atomic() {
      return Stream.of(arguments(new AtomicBoolean(true), "value.bogus"),
                       arguments(new AtomicInteger(1), "value.bogus"),
                       arguments(new AtomicInteger(1), "value.value.bogus"),
                       arguments(new AtomicLong(1), "value.bogus"),
                       arguments(new AtomicIntegerArray(new int[] { 1 }), "value.bogus"),
                       arguments(new AtomicIntegerArray(new int[] { 1 }), "value.array[0].bogus"),
                       arguments(new AtomicLongArray(new long[] { 1 }), "value.bogus"));
    }

    @ParameterizedTest
    @MethodSource
    void should_compare_value_of_primitive_atomic(Object actualAtomic, Object expectedAtomic, String field) {
      // GIVEN
      var actual = WithObject.of(actualAtomic);
      var expected = WithObject.of(expectedAtomic);
      // WHEN
      var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields(field)
                                                                        .isEqualTo(expected));
      // THEN
      then(assertionError).hasMessageContaining("field/property '%s' differ".formatted(field));
    }

    private static Stream<Arguments> should_compare_value_of_primitive_atomic() {
      return Stream.of(arguments(new AtomicBoolean(true), new AtomicBoolean(false), "value.value"),
                       arguments(new AtomicInteger(1), new AtomicInteger(2), "value.value"),
                       arguments(new AtomicLong(1), new AtomicLong(2), "value.value"),
                       arguments(new AtomicIntegerArray(new int[] { 1 }), new AtomicIntegerArray(new int[] { 2 }),
                                 "value.array[0]"),
                       arguments(new AtomicLongArray(new long[] { 1 }), new AtomicLongArray(new long[] { 2 }),
                                 "value.array[0]"));
    }
  }

  @Nested
  @DisplayName("for java types, compared as a whole")
  class ForJavaTypes {

    @ParameterizedTest
    @MethodSource
    void should_throw_exception_when_comparing_field_of_java_type(Object value, String field) {
      // GIVEN
      var actual = WithObject.of(value);
      // WHEN/THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields(field)
                                                                        .isEqualTo(WithObject.of(value)))
                                    .withMessageContaining(field);
    }

    private static Stream<Arguments> should_throw_exception_when_comparing_field_of_java_type() {
      return Stream.of(arguments(OptionalInt.of(1), "value.value"),
                       arguments(OptionalLong.of(1), "value.value"),
                       arguments(OptionalDouble.of(1), "value.value"),
                       arguments(LocalDate.of(2026, 1, 1), "value.year"),
                       arguments(new InvalidClassException("Player", "boom"), "value.classname"));
    }

    @Test
    void should_compare_java_type_as_a_whole() {
      // GIVEN
      var actual = WithObject.of(OptionalInt.of(1));
      var expected = WithObject.of(OptionalInt.of(2));
      // WHEN
      var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("value")
                                                                        .isEqualTo(expected));
      // THEN
      then(assertionError).hasMessageContaining("field/property 'value' differ");
    }
  }

  @ParameterizedTest
  @MethodSource
  void should_explain_how_to_select_what_a_type_holds(Object actual, String field, String expectedHint) {
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(actual).usingRecursiveComparison()
                                                                          .comparingOnlyFields(field)
                                                                          .isEqualTo(new Object()));
    // THEN
    then(exception).hasMessageStartingWith("The following fields don't exist: {")
                   .hasMessageEndingWith("}%n- %s".formatted(expectedHint));
  }

  private static Stream<Arguments> should_explain_how_to_select_what_a_type_holds() {
    var player = new Player("Son");
    return Stream.of(arguments(new TeamWithOptionalPlayer(Optional.of(player)), "player.name",
                               "<player> is a java.util.Optional, use <player.value> to select its value"),
                     arguments(WithObject.of(new AtomicInteger(1)), "value.bogus",
                               "<value> is a java.util.concurrent.atomic.AtomicInteger, use <value.value> to select its value"),
                     arguments(new TeamWithAtomicReferenceArray(player), "players.name",
                               "<players> is a java.util.concurrent.atomic.AtomicReferenceArray, use <players.array[0]> to select its first element"),
                     arguments(new TeamWithMap(Map.of("striker", player)), "players.name",
                               "<players> is a map without any key matching 'name', use <players.KEY> to select the value of a key"),
                     arguments(WithObject.of(OptionalInt.of(1)), "value.value",
                               "<value> is a java.util.OptionalInt which is compared as a whole, its fields can't be selected"),
                     arguments(new Document(Path.of("report.txt")), "path.size",
                               "<path> is a java.nio.file.Path which is compared as a whole, its fields can't be selected"),
                     arguments(Map.of("striker", player), "name",
                               "actual is a map without any key matching 'name', use <KEY> to select the value of a key"));
  }

  @Test
  void should_give_the_same_hint_only_once() {
    // GIVEN
    var actual = new TeamWithOptionalPlayer(Optional.of(new Player("Son")));
    // WHEN
    var exception = catchIllegalArgumentException(() -> assertThat(actual).usingRecursiveComparison()
                                                                          .comparingOnlyFields("player.name", "player.age",
                                                                                               "team")
                                                                          .isEqualTo(new Object()));
    // THEN
    then(exception).hasMessage("The following fields don't exist: {age in <player.age>}{name in <player.name>}{team}%n- <player> is a java.util.Optional, use <player.value> to select its value".formatted());
  }

  private static Map<Object, Player> mapOf(Object key, Player player) {
    // Map.of does not support null keys
    Map<Object, Player> map = new HashMap<>();
    map.put(key, player);
    return map;
  }
}
