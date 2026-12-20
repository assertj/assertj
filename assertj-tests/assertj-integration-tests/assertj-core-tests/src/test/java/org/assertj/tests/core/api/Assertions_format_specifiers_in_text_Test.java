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
package org.assertj.tests.core.api;

import static org.assertj.core.api.Assertions.allOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.HamcrestCondition.matching;
import static org.assertj.core.condition.MappedCondition.mappedCondition;
import static org.assertj.core.condition.VerboseCondition.verboseCondition;
import static org.assertj.core.util.Lists.list;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.jupiter.api.Named.named;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.stream.Stream;

import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.Condition;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/// Checks that text containing `%` is reported as is in assertion errors.
class Assertions_format_specifiers_in_text_Test {

  // %n and %s are valid specifiers, %q is not
  private static final String DATA = "50%name 10%s 5%q";
  private static final String PLAIN_MESSAGE = "100% sure";

  record Person(String name, List<String> aliases) {
  }

  private static final Person PERSON = new Person("a", list("b"));

  @ParameterizedTest
  @MethodSource
  void should_keep_text_as_is(ThrowingCallable failingAssertion) {
    // WHEN
    var assertionError = expectAssertionError(failingAssertion);
    // THEN
    then(assertionError).hasMessageContaining(DATA);
  }

  static Stream<Named<ThrowingCallable>> should_keep_text_as_is() {
    var condition = new Condition<String>(s -> false, "got %s", DATA);
    var array = new Person[] { PERSON };
    var atomicArray = new AtomicReferenceArray<>(array);
    return Stream.of(named("only elements of types", () -> assertThat(list((Object) DATA)).hasOnlyElementsOfTypes(Integer.class)),
                     named("iterable extracting",
                           () -> assertThat(list(PERSON)).as("got %s", DATA).extracting("name").contains("z")),
                     named("iterable extracting function",
                           () -> assertThat(list(PERSON)).as("got %s", DATA).extracting(Person::name).contains("z")),
                     named("iterable extracting tuples",
                           () -> assertThat(list(PERSON)).as("got %s", DATA).extracting("name", "aliases").isEmpty()),
                     named("iterable flat extracting",
                           () -> assertThat(list(PERSON)).as("got %s", DATA).flatExtracting("aliases").contains("z")),
                     named("iterable first", () -> assertThat(list("a")).as("got %s", DATA).first().isEqualTo("z")),
                     named("iterable last", () -> assertThat(list("a")).as("got %s", DATA).last().isEqualTo("z")),
                     named("iterable element", () -> assertThat(list("a")).as("got %s", DATA).element(0).isEqualTo("z")),
                     named("iterable invalid element index", () -> assertThat(list("a")).as("got %s", DATA).element(-1)),
                     named("iterable single element",
                           () -> assertThat(list("a")).as("got %s", DATA).singleElement().isEqualTo("z")),
                     named("array extracting", () -> assertThat(array).as("got %s", DATA).extracting("name").contains("z")),
                     named("array single element", () -> assertThat(array).as("got %s", DATA).singleElement().isNull()),
                     named("atomic array extracting",
                           () -> assertThat(atomicArray).as("got %s", DATA).extracting("name").contains("z")),
                     named("object extracting", () -> assertThat(PERSON).as("got %s", DATA).extracting("name").isEqualTo("z")),
                     named("object extracting several",
                           () -> assertThat(PERSON).as("got %s", DATA).extracting("name", "aliases").isEmpty()),
                     named("object ignored fields",
                           () -> assertThat(PERSON).as("got %s", DATA).hasNoNullFieldsOrPropertiesExcept("unknown").isNull()),
                     named("map extracting by key",
                           () -> assertThat(Map.of("k", "v")).as("got %s", DATA).extractingByKey("k").isEqualTo("z")),
                     named("map key", () -> assertThat(Map.of("k", "v")).extractingByKey(DATA).isEqualTo("z")),
                     named("map keys", () -> assertThat(Map.of("k", "v")).extractingByKeys(DATA, "k").contains("z")),
                     named("map flat extracting",
                           () -> assertThat(Map.of("k", list("v"))).as("got %s", DATA).flatExtracting("k").contains("z")),
                     named("joined condition", () -> assertThat("a").is(allOf(condition))),
                     named("verbose condition",
                           () -> assertThat("a").is(verboseCondition(s -> false, "description", s -> " got " + DATA))));
  }

  @Test
  void should_keep_mapped_value_as_is_in_mapped_condition() {
    // GIVEN
    var condition = mappedCondition((String s) -> s, new Condition<String>(s -> false, "nested"));
    // WHEN
    condition.matches(DATA);
    // THEN
    then(condition.toString()).contains("from: <String> " + DATA, "to:   <String> " + DATA);
  }

  @Test
  void should_keep_matcher_description_as_is_in_hamcrest_condition() {
    then(matching(containsString(DATA)).toString()).contains(DATA);
  }

  @Test
  void should_accept_percent_in_mapping_description_without_args() {
    // GIVEN
    var condition = mappedCondition((String s) -> s, new Condition<String>(s -> false, "nested"), PLAIN_MESSAGE);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat("a").is(condition));
    // THEN
    then(assertionError).hasMessageContaining(PLAIN_MESSAGE);
  }

  @ParameterizedTest
  @ValueSource(strings = { "100%", PLAIN_MESSAGE, "50%off" })
  void should_accept_percent_in_recursive_comparison_messages(String message) {
    // GIVEN
    var other = new Person("z", PERSON.aliases());
    // WHEN
    var fieldError = expectAssertionError(() -> assertThat(PERSON).usingRecursiveComparison()
                                                                  .withErrorMessageForFields(message, "name")
                                                                  .isEqualTo(other));
    var typeError = expectAssertionError(() -> assertThat(PERSON).usingRecursiveComparison()
                                                                 .withErrorMessageForType(message, String.class)
                                                                 .isEqualTo(other));
    // THEN
    then(fieldError).hasMessageContaining(message);
    then(typeError).hasMessageContaining(message);
  }

  @Test
  void should_still_support_template_in_recursive_comparison_messages() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(PERSON).usingRecursiveComparison()
                                                                      .withErrorMessageForFields("%s was %s not %s", "name")
                                                                      .isEqualTo(new Person("z", PERSON.aliases())));
    // THEN
    then(assertionError).hasMessageContaining("field/property 'name' was \"a\" not \"z\"");
  }

  @Test
  void should_accept_percent_in_custom_assertion_messages_without_args() {
    // GIVEN
    var customAssert = new CustomAssert("a");
    // WHEN
    var error = expectAssertionError(customAssert::fails);
    var actualExpectedError = expectAssertionError(customAssert::failsWithActualExpected);
    // THEN
    then(error).hasMessage(PLAIN_MESSAGE);
    then(actualExpectedError).hasMessage(PLAIN_MESSAGE);
  }

  private static class CustomAssert extends AbstractAssert<CustomAssert, String> {

    CustomAssert(String actual) {
      super(actual, CustomAssert.class);
    }

    void fails() {
      failWithMessage(PLAIN_MESSAGE);
    }

    void failsWithActualExpected() {
      failWithActualExpectedAndMessage("a", "b", PLAIN_MESSAGE);
    }
  }

  @Test
  void should_unescape_percent_in_mapping_description_without_args() {
    // GIVEN
    var condition = mappedCondition((String s) -> s, new Condition<String>(s -> false, "nested"), "100%%");
    // WHEN
    condition.matches("a");
    // THEN
    then(condition.toString()).contains("using: 100%").doesNotContain("%%");
  }

}
