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
package org.assertj.tests.core.condition;

import static java.lang.String.format;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Set;
import java.util.function.Predicate;

import org.assertj.core.api.Condition;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConditionBuiltWithPredicateTest implements WithAssertions {

  private final Set<String> jedis = newLinkedHashSet("Luke", "Yoda", "Obiwan");
  private Condition<String> jedi;
  private Condition<String> jediPower;
  private static final String JEDI = "jedi";

  @BeforeEach
  public void setup() {
    Predicate<String> jediPredicate = s -> jedis.contains(s);
    jedi = new Condition<>(jediPredicate, "a %s", JEDI);
    jediPower = new Condition<>(jediPredicate, "%s power", JEDI);
  }

  @Test
  void is_condition_should_be_met() {
    assertThat("Luke").is(jedi);
  }

  @Test
  void has_condition_should_be_met() {
    assertThat("Luke").has(jediPower);
  }

  @Test
  void satisfies_condition_should_be_met() {
    assertThat("Luke").satisfies(jedi);
  }

  @Test
  void isNot_condition_should_be_met() {
    assertThat("Vader").isNot(jedi).doesNotHave(jediPower);
  }

  @Test
  void doesNotHave_condition_should_be_met() {
    assertThat("Vader").doesNotHave(jediPower);
  }

  @Test
  void should_fail_if_condition_is_not_met() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat("Vader").is(jedi));
    // THEN
    then(assertionError).hasMessage(format("%n" +
                                           "Expecting actual:%n" +
                                           "  \"Vader\"%n" +
                                           "to be a jedi"));
  }
}
