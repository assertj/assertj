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
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.MapEntry.entry;
import static org.assertj.core.error.ElementsShouldSatisfy.elementsShouldSatisfyAny;
import static org.assertj.core.presentation.StandardRepresentation.STANDARD_REPRESENTATION;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;

import org.assertj.tests.core.testkit.Player;
import org.assertj.tests.core.testkit.WithPlayerData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MapAssert_anySatisfy_Test extends WithPlayerData {

  private static final Map<String, String> ACTUAL = mapOf(entry("name", "Yoda"), entry("color", "green"));

  private Map<String, Player> greatPlayers;

  @BeforeEach
  void setUp() {
    greatPlayers = mapOf(entry("Bulls", jordan), entry("Spurs", duncan), entry("Lakers", magic));
  }

  @Test
  void must_not_check_all_entries() {
    // GIVEN
    then(greatPlayers).hasSizeGreaterThan(2); // This test requires a map with size > 2
    var evaluatedEntries = new AtomicInteger();
    // first entry does not match -> assertion error, 2nd entry does match
    BiConsumer<String, Player> requirements = (team, player) -> {
      if (evaluatedEntries.incrementAndGet() == 1) throw new AssertionError("some error message");
    };
    // WHEN
    assertThat(greatPlayers).anySatisfy(requirements);
    // THEN
    // make sure that we only evaluated 2 out of 3 entries
    then(evaluatedEntries).hasValue(2);
  }

  @Test
  void should_pass_if_one_entry_satisfies_the_given_requirements() {
    assertThat(greatPlayers).anySatisfy((team, player) -> {
      assertThat(team).isEqualTo("Lakers");
      assertThat(player.getPointsPerGame()).isGreaterThan(18);
    });
  }

  @Test
  void should_fail_if_the_map_under_test_is_empty_whatever_the_assertions_requirements_are() {
    // GIVEN
    Map<String, String> actual = Map.of();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).anySatisfy(($1, $2) -> assertThat(true).isTrue()));
    // THEN
    then(assertionError).hasMessage(elementsShouldSatisfyAny(actual, emptyList(), someInfo()).create());
  }

  @Test
  void should_fail_if_no_entry_satisfies_the_given_requirements() {
    // GIVEN
    BiConsumer<String, String> requirements = ($1, $2) -> assertThat(true).isFalse();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(ACTUAL).anySatisfy(requirements));
    // THEN
    // can't build the exact error message due to internal stack traces
    then(assertionError).hasMessageStartingWith(("%n" +
                                                 "Expecting any element of:%n" +
                                                 "  %s%n" +
                                                 "to satisfy the given assertions requirements but none did:%n%n").formatted(STANDARD_REPRESENTATION.toStringOf(ACTUAL)));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, Player> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).anySatisfy((team, player) -> {}));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_given_requirements_are_null() {
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(greatPlayers).anySatisfy(null));
    // THEN
    then(exception).hasMessage("The BiConsumer<K, V> expressing the assertions requirements must not be null");
  }

}
