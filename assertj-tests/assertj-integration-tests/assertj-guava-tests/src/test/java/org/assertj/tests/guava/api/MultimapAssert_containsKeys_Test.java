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
package org.assertj.tests.guava.api;

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.guava.api.Assertions.assertThat;
import static org.assertj.tests.guava.testkit.AssertionErrors.expectAssertionError;

import org.junit.jupiter.api.Test;

class MultimapAssert_containsKeys_Test extends MultimapAssertBaseTest {

  @Test
  void should_pass_if_actual_contains_given_keys() {
    assertThat(actual).containsKeys("Lakers", "Bulls");
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    actual = null;
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).containsKeys("Nets", "Bulls", "Knicks"));
    // THEN
    then(error).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_keys_to_look_for_are_null() {
    // GIVEN
    String[] keys = null;
    // WHEN
    Throwable throwable = catchThrowable(() -> assertThat(actual).containsKeys(keys));
    // THEN
    then(throwable).isInstanceOf(IllegalArgumentException.class)
                   .hasMessage("The keys to look for should not be null");
  }

  @Test
  void should_fail_if_keys_to_look_for_are_empty() {
    // WHEN
    Throwable throwable = catchThrowable(() -> assertThat(actual).containsKeys());
    // THEN
    then(throwable).isInstanceOf(IllegalArgumentException.class)
                   .hasMessage("The keys to look for should not be empty");
  }

  @Test
  void should_fail_if_actual_does_not_contain_all_given_keys() {
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).containsKeys("Nets", "Bulls", "Knicks"));
    // THEN
    then(error).hasMessage(format("%nExpecting:%n"
                                  + "  {Lakers=[Kobe Bryant, Magic Johnson, Kareem Abdul Jabbar], Bulls=[Michael Jordan, Scottie Pippen, Derrick Rose], Spurs=[Tony Parker, Tim Duncan, Manu Ginobili]}%n"
                                  + "to contain keys:%n"
                                  + "  [\"Nets\", \"Bulls\", \"Knicks\"]%n"
                                  + "but could not find:%n"
                                  + "  [\"Nets\", \"Knicks\"]"));
  }

  @Test
  void should_fail_if_actual_does_not_contain_the_given_key() {
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).containsKeys("Nets"));
    // THEN
    then(error).hasMessage(format("%nExpecting:%n"
                                  + "  {Lakers=[Kobe Bryant, Magic Johnson, Kareem Abdul Jabbar], Bulls=[Michael Jordan, Scottie Pippen, Derrick Rose], Spurs=[Tony Parker, Tim Duncan, Manu Ginobili]}%n"
                                  + "to contain key:%n"
                                  + "  \"Nets\""));
  }

}
