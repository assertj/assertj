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
import static org.assertj.core.presentation.StandardRepresentation.STANDARD_REPRESENTATION;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Map;

import org.assertj.tests.core.testkit.Player;
import org.assertj.tests.core.testkit.WithPlayerData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MapAssert_allSatisfy_Test extends WithPlayerData {

  private Map<String, Player> greatPlayers;

  @BeforeEach
  void setUp() {
    greatPlayers = mapOf(entry("Bulls", jordan), entry("Spurs", duncan), entry("Lakers", magic));
  }

  @Test
  void should_pass_if_all_entries_satisfy_the_given_requirements() {
    assertThat(greatPlayers).allSatisfy((team, player) -> {
      assertThat(team).isIn("Lakers", "Bulls", "Spurs");
      assertThat(player.getPointsPerGame()).isGreaterThan(18);
    });
  }

  @Test
  void should_pass_if_actual_map_is_empty() {
    // GIVEN
    Map<String, Player> actual = Map.of();
    // WHEN/THEN
    then(actual).allSatisfy(($1, $2) -> assertThat(true).isFalse());
  }

  @Test
  void should_fail_if_one_entry_does_not_satisfy_the_given_requirements() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(greatPlayers).allSatisfy((team, player) -> {
      assertThat(team).isIn("Lakers", "Bulls", "Spurs");
      assertThat(player.getPointsPerGame()).as("%s %s ppg", player.getName().first, player.getName().getLast())
                                           .isLessThan(30);
    }));
    // THEN
    // can't build the exact error message due to internal stack traces
    then(assertionError).hasMessageStartingWith(expectedErrorMessageStart())
                        .hasMessageContaining("error: java.lang.AssertionError: [Michael Jordan ppg]")
                        .hasMessageNotContainingAny("[Tim Duncan ppg]", "[Magic Johnson ppg]");
  }

  @Test
  void should_report_all_the_entries_not_satisfying_the_given_requirements() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(greatPlayers).allSatisfy((team, player) -> {
      assertThat(team).isIn("Lakers", "Bulls", "Spurs");
      assertThat(player.getPointsPerGame()).as("%s %s ppg", player.getName().first, player.getName().getLast())
                                           .isGreaterThanOrEqualTo(30);
    }));
    // THEN
    // can't build the exact error message due to internal stack traces
    then(assertionError).hasMessageStartingWith(expectedErrorMessageStart())
                        .hasMessageContaining("error: java.lang.AssertionError: [Tim Duncan ppg]")
                        .hasMessageContaining("error: java.lang.AssertionError: [Magic Johnson ppg]")
                        .hasMessageNotContainingAny("[Michael Jordan ppg]");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    Map<String, Player> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).allSatisfy((team, player) -> {}));
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_given_requirements_are_null() {
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(greatPlayers).allSatisfy(null));
    // THEN
    then(exception).hasMessage("The BiConsumer<K, V> expressing the assertions requirements must not be null");
  }

  private String expectedErrorMessageStart() {
    return ("%n" +
            "Expecting all elements of:%n" +
            "  %s%n" +
            "to satisfy given requirements, but these elements did not:%n%n").formatted(STANDARD_REPRESENTATION.toStringOf(greatPlayers));
  }

}
