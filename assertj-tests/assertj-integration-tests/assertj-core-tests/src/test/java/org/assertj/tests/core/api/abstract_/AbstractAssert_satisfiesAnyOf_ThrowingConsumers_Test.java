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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenIllegalArgumentException;
import static org.assertj.tests.core.testkit.ClasspathResources.resourceFile;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.assertj.core.api.ThrowingConsumer;
import org.junit.jupiter.api.Test;

class AbstractAssert_satisfiesAnyOf_ThrowingConsumers_Test {

  @Test
  void should_report_the_errors_of_all_the_failed_assertions_groups() {
    // GIVEN
    ThrowingConsumer<Object> isNull = value -> assertThat(value).isNull();
    ThrowingConsumer<Object> isString = value -> assertThat(value).isInstanceOf(String.class);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat((Object) 6L).as("description").satisfiesAnyOf(isNull, isString));
    // THEN
    then(assertionError).hasMessageContainingAll("[description]", "null", "to be an instance of");
  }

  @Test
  void should_pass_when_one_of_the_given_assertions_group_is_met() throws IOException {
    // GIVEN
    ThrowingConsumer<FileReader> hasReachedEOF = reader -> assertThat(reader.read()).isEqualTo(-1);
    ThrowingConsumer<FileReader> startsWithZ = reader -> assertThat(reader.read()).isEqualTo('Z');
    // THEN
    then(new FileReader(resourceFile("empty.txt"))).satisfiesAnyOf(hasReachedEOF, startsWithZ);
  }

  @Test
  void should_pass_when_all_of_the_given_assertions_groups_are_met() throws IOException {
    // GIVEN
    ThrowingConsumer<FileReader> hasNotReachedEOF = reader -> assertThat(reader.read()).isPositive();
    ThrowingConsumer<FileReader> startsWitha = reader -> assertThat(reader.read()).isEqualTo('a');
    // THEN
    then(new FileReader(resourceFile("ascii.txt"))).satisfiesAnyOf(hasNotReachedEOF, startsWitha);
  }

  @Test
  void should_pass_when_all_of_the_given_supertype_consumers_assertions_are_met() throws IOException {
    // GIVEN
    ThrowingConsumer<Reader> hasNotReachedEOF = reader -> assertThat(reader.read()).isPositive();
    ThrowingConsumer<Object> notNullObject = object -> assertThat(object).isNotNull();
    // THEN
    then(new FileReader(resourceFile("ascii.txt"))).satisfiesAnyOf(hasNotReachedEOF, notNullObject);
  }

  @Test
  void should_fail_if_all_of_the_given_assertions_groups_fail() {
    // GIVEN
    ThrowingConsumer<FileReader> hasReachedEOF = reader -> assertThat(reader.read()).isEqualTo(-1);
    ThrowingConsumer<FileReader> startsWithZ = reader -> assertThat(reader.read()).isEqualTo('Z');
    // WHEN/THEN
    expectAssertionError(() -> assertThat(new FileReader(resourceFile("ascii.txt"))).satisfiesAnyOf(hasReachedEOF,
                                                                                                    startsWithZ));
  }

  @Test
  void should_throw_an_IllegalArgumentException_if_one_of_the_given_assertions_group_is_null() {
    // GIVEN
    ThrowingConsumer<FileReader> hasReachedEOF = reader -> assertThat(reader.read()).isEqualTo(-1);
    // WHEN/THEN
    thenIllegalArgumentException().isThrownBy(() -> assertThat(new FileReader(resourceFile("empty.txt"))).satisfiesAnyOf(hasReachedEOF,
                                                                                                                         null))
                                  .withMessage("No assertions group should be null");
  }

  @Test
  void should_honor_description() {
    // GIVEN
    ThrowingConsumer<String> isEmpty = string -> assertThat(string).isEmpty();
    ThrowingConsumer<String> endsWithZ = string -> assertThat(string).endsWith("Z");
    ThrowingCallable failingAssertionCode = () -> assertThat("abc").as("String checks").satisfiesAnyOf(isEmpty, endsWithZ);
    // THEN
    var assertionError = expectAssertionError(failingAssertionCode);
    // THEN
    then(assertionError).hasMessageContaining("String checks");
  }

  @Test
  void should_not_honor_overriding_error_message() {
    // GIVEN
    ThrowingConsumer<String> isEmpty = string -> assertThat(string).overridingErrorMessage("fail empty").isEmpty();
    ThrowingConsumer<String> endsWithZ = string -> assertThat(string).endsWith("Z");
    ThrowingCallable failingAssertionCode = () -> assertThat("abc").satisfiesAnyOf(isEmpty, endsWithZ);
    // WHEN
    var assertionError = expectAssertionError(failingAssertionCode);
    // THEN
    then(assertionError).hasMessageContaining("fail empty");
  }

}
