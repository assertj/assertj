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

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.ErrorMessagesForTest.shouldBeEqualMessage;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.time.OffsetDateTime;
import java.util.Comparator;

import org.assertj.tests.core.testkit.Person;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

/// @author Alex Ruiz
/// @author Joel Costigliola
class AbstractAssert_isNull_Test {

  @Test
  void should_pass_if_actual_is_null() {
    // GIVEN
    Object actual = null;
    // WHEN/THEN
    assertThat(actual).isNull();
  }

  @Test
  void should_fail_if_actual_is_not_null() {
    // GIVEN
    Person actual = new Person("Yoda");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNull());
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("Person[name='Yoda']", "null"))
                        .isInstanceOfSatisfying(AssertionFailedError.class, error -> {
                          then(error.getActual().getStringRepresentation()).isEqualTo("Person[name='Yoda']");
                          then(error.getExpected().getValue()).isNull();
                        });
  }

  @Test
  void should_fail_if_actual_is_not_null_whatever_custom_comparison_strategy_is() {
    // GIVEN
    Person actual = new Person("Yoda");
    Comparator<Person> alwaysEqual = new Comparator<>() {
      @Override
      public int compare(Person p1, Person p2) {
        return 0;
      }

      @Override
      public String toString() {
        return "AlwaysEqual";
      }
    };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(alwaysEqual).isNull());
    // THEN
    then(assertionError).hasMessage(format("%n" +
                                           "expected: null%n" +
                                           " but was: Person[name='Yoda']%n" +
                                           "when comparing values using AlwaysEqual"));
  }

  @Test
  void should_not_mention_the_default_comparator_of_the_actual_type() {
    // GIVEN
    OffsetDateTime actual = OffsetDateTime.parse("2000-01-01T00:00Z");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNull());
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("2000-01-01T00:00Z (java.time.OffsetDateTime)", "null"));
  }

}
