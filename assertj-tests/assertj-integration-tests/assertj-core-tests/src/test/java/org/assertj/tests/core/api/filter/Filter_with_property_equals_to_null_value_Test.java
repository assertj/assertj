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
package org.assertj.tests.core.api.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.filter.Filters.filter;

import org.assertj.tests.core.testkit.Player;
import org.assertj.tests.core.testkit.WithPlayerData;
import org.junit.jupiter.api.Test;

class Filter_with_property_equals_to_null_value_Test extends WithPlayerData {

  @Test
  void should_filter_iterable_elements_with_property_in_given_values() {
    jordan.setTeam(null);
    kobe.setTeam(null);
    Iterable<Player> filteredPlayers = filter(players).with("team").equalsTo(null).get();
    assertThat(filteredPlayers).containsOnly(jordan, kobe);
    // players is not modified
    assertThat(players).hasSize(4);
  }

}
