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
package org.assertj.tests.core.api.abstract_;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.ClasspathResources.resourceFile;
import static org.assertj.tests.core.testkit.TolkienCharacter.Race.DRAGON;
import static org.assertj.tests.core.testkit.TolkienCharacter.Race.DWARF;
import static org.assertj.tests.core.testkit.TolkienCharacter.Race.ELF;
import static org.assertj.tests.core.testkit.TolkienCharacter.Race.HOBBIT;
import static org.assertj.tests.core.testkit.TolkienCharacter.Race.MAN;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.assertj.core.api.ThrowingConsumer;
import org.assertj.tests.core.testkit.TolkienCharacter;
import org.junit.jupiter.api.Test;

class AbstractAssert_satisfiesAnyOf_Test {

  private final TolkienCharacter frodo = TolkienCharacter.of("Frodo", 33, HOBBIT);
  private final TolkienCharacter legolas = TolkienCharacter.of("Legolas", 1000, ELF);
  private final TolkienCharacter smaug = TolkienCharacter.of("Smaug", 171, DRAGON);
  private final Consumer<TolkienCharacter> isHobbit = tolkienCharacter -> assertThat(tolkienCharacter.getRace()).isEqualTo(HOBBIT);
  private final Consumer<TolkienCharacter> isElf = tolkienCharacter -> assertThat(tolkienCharacter.getRace()).isEqualTo(ELF);
  private final Consumer<TolkienCharacter> isDwarf = tolkienCharacter -> assertThat(tolkienCharacter.getRace()).isEqualTo(DWARF);
  private final Consumer<TolkienCharacter> isDragon = tolkienCharacter -> assertThat(tolkienCharacter.getRace()).isEqualTo(DRAGON);

  @Test
  void should_report_the_errors_of_all_the_failed_assertions_groups() {
    // GIVEN
    Consumer<Object> isNull = value -> assertThat(value).isNull();
    Consumer<Object> isString = value -> assertThat(value).isInstanceOf(String.class);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((Object) 6L).as("description").satisfiesAnyOf(isNull, isString));
    // THEN
    then(assertionError).hasMessageContainingAll("[description]", "null", "to be an instance of");
  }

  @Test
  void should_pass_when_one_of_the_given_assertions_group_is_met() {
    assertThat(frodo).satisfiesAnyOf(isHobbit, isElf);
    assertThat(legolas).satisfiesAnyOf(isHobbit, isElf, isDwarf)
                       .satisfiesAnyOf(isHobbit, isElf);
    assertThat(smaug).satisfiesAnyOf(isHobbit, isElf, isDwarf, isDragon)
                     .satisfiesAnyOf(isHobbit, isDwarf, isDragon);
  }

  @Test
  void should_pass_when_all_of_the_given_assertions_groups_are_met() {
    // GIVEN
    Consumer<TolkienCharacter> namesStartsWithF = tolkienCharacter -> assertThat(tolkienCharacter.getName()).startsWith("F");
    // THEN
    then(frodo).satisfiesAnyOf(isHobbit, namesStartsWithF, isHobbit);
  }

  @Test
  void should_pass_when_all_of_the_given_supertype_consumers_assertions_are_met() {
    // GIVEN
    Consumer<Object> notNullObject = object -> assertThat(object).isNotNull();
    Consumer<Object> isString = object -> assertThat(object).isInstanceOf(String.class);
    // WHEN/THEN
    then(frodo).satisfiesAnyOf(notNullObject, isString);
  }

  @Test
  void should_pass_with_mix_of_consumer_and_throwing_consumer() throws IOException {
    // GIVEN
    ThrowingConsumer<Reader> hasNotReachedEOF = reader -> assertThat(reader.read()).isPositive();
    Consumer<Object> notNullObject = object -> assertThat(object).isNotNull();
    // THEN
    then(new FileReader(resourceFile("ascii.txt"))).satisfiesAnyOf(hasNotReachedEOF, notNullObject);
  }

  @Test
  void should_fail_if_all_of_the_given_assertions_groups_fail() {
    // GIVEN
    TolkienCharacter boromir = TolkienCharacter.of("Boromir", 45, MAN);
    // WHEN/THEN
    expectAssertionError(() -> assertThat(boromir).as("description").satisfiesAnyOf(isHobbit, isElf));
  }

  @Test
  void should_throw_an_IllegalArgumentException_if_one_of_the_given_assertions_group_is_null() {
    assertThatIllegalArgumentException().isThrownBy(() -> assertThat(frodo).satisfiesAnyOf(isHobbit, null))
                                        .withMessage("No assertions group should be null");
  }

  @Test
  void should_honor_description() {
    // GIVEN
    Consumer<String> isEmpty = string -> assertThat(string).isEmpty();
    Consumer<String> endsWithZ = string -> assertThat(string).endsWith("Z");
    ThrowingCallable failingAssertionCode = () -> assertThat("abc").as("String checks").satisfiesAnyOf(isEmpty, endsWithZ);
    // WHEN
    var assertionError = expectAssertionError(failingAssertionCode);
    // THEN
    then(assertionError).hasMessageContaining("String checks");
  }

  @Test
  void should_not_honor_overriding_error_message() {
    // GIVEN
    Consumer<String> isEmpty = string -> assertThat(string).overridingErrorMessage("fail empty").isEmpty();
    Consumer<String> endsWithZ = string -> assertThat(string).endsWith("Z");
    ThrowingCallable failingAssertionCode = () -> assertThat("abc").satisfiesAnyOf(isEmpty, endsWithZ);
    // THEN
    var assertionError = expectAssertionError(failingAssertionCode);
    // THEN
    assertThat(assertionError).hasMessageContaining("fail empty");
  }

  @Test
  void should_run_consumers_only_once() {
    // GIVEN
    AbstractAssert<?, ?> assertion = assertThat("actualValue");
    AtomicInteger invocationCount = new AtomicInteger();
    Consumer<Object> failingConsumer = s -> {
      invocationCount.incrementAndGet();
      assertThat(s).isEqualTo("anotherValue");
    };
    // WHEN
    expectAssertionError(() -> assertion.satisfiesAnyOf(failingConsumer));
    // THEN
    then(invocationCount).hasValue(1);
  }
}
