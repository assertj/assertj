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
package org.assertj.tests.core.error;

import static java.lang.System.lineSeparator;
import static org.assertj.core.api.Assertions.allOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.AssertionErrorMessagesAggregator.aggregateErrorMessages;
import static org.assertj.core.error.ShouldContain.directoryShouldContain;
import static org.assertj.core.error.ShouldHaveDigest.shouldHaveDigest;
import static org.assertj.core.error.ShouldHaveMethods.shouldHaveMethods;
import static org.assertj.core.error.ShouldHaveMethods.shouldNotHaveMethods;
import static org.assertj.core.error.ShouldHaveSameDimensionsAs.shouldHaveSameDimensionsAs;
import static org.assertj.core.error.ShouldHaveSameSizeAs.shouldHaveSameSizeAs;
import static org.assertj.core.error.ShouldNotContain.directoryShouldNotContain;
import static org.assertj.core.error.future.ShouldBeCompletedWithin.shouldBeCompletedWithin;
import static org.assertj.core.util.Lists.list;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.junit.jupiter.api.Named.named;

import java.io.File;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import org.assertj.core.api.Condition;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.assertj.core.error.DigestDiff;
import org.assertj.core.error.ErrorMessageFactory;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ErrorMessageFactory_format_specifiers_in_data_Test {

  // %n and %s are valid specifiers, %q is not
  private static final String DATA = "50%name 10%s 5%q";

  record Person(String name) {
  }

  @ParameterizedTest
  @MethodSource
  void should_keep_format_specifiers_of_data_in_assertion_error(ThrowingCallable failingAssertion) {
    // WHEN
    var assertionError = expectAssertionError(failingAssertion);
    // THEN
    then(assertionError.getMessage()).contains(DATA).doesNotContain("%%");
  }

  static Stream<Named<ThrowingCallable>> should_keep_format_specifiers_of_data_in_assertion_error() {
    var exception = new Exception(DATA, new Exception("cause"));
    return Stream.of(named("recursive comparison configuration",
                           () -> assertThat(new Person("a")).usingRecursiveComparison()
                                                            .ignoringFieldsMatchingRegexes(DATA)
                                                            .isEqualTo(new Person("b"))),
                     named("recursive comparison difference",
                           () -> assertThat(new Person(DATA)).usingRecursiveComparison().isEqualTo(new Person("b"))),
                     named("recursive assertion configuration",
                           () -> assertThat(new Person("a")).usingRecursiveAssertion()
                                                            .ignoringFieldsMatchingRegexes(DATA)
                                                            .allFieldsSatisfy(o -> false)),
                     named("repeated subsequence", () -> assertThat(DATA).containsSubsequence(DATA, DATA)),
                     named("map entries", () -> assertThat(Map.of("k", DATA)).contains(Map.entry("k", "v"))),
                     named("all satisfy", () -> assertThat(list(DATA)).allSatisfy(s -> assertThat(s).isEmpty())),
                     named("zip satisfy",
                           () -> assertThat(list(DATA)).zipSatisfy(list("a"), (a, b) -> assertThat(a).isEqualTo(b))),
                     named("throwable message", () -> assertThat(exception).hasMessage("a")),
                     named("throwable message containing", () -> assertThat(exception).hasMessageContaining("a message")),
                     named("throwable message not containing", () -> assertThat(exception).hasMessageNotContaining("50")),
                     named("throwable cause", () -> assertThat(exception).hasCauseInstanceOf(Error.class)),
                     named("throwable cause reference",
                           () -> assertThat(new Exception(new Exception(DATA))).cause().isSameAs(exception)));
  }

  @ParameterizedTest
  @MethodSource
  void should_keep_format_specifiers_of_data_in_message(ErrorMessageFactory errorMessageFactory) {
    // WHEN
    String message = errorMessageFactory.create();
    // THEN
    then(message).contains(DATA).doesNotContain("%%");
  }

  static Stream<Named<ErrorMessageFactory>> should_keep_format_specifiers_of_data_in_message() {
    var directory = new File("dir");
    List<File> files = list(new File("a"));
    var methods = new TreeSet<>(list("method"));
    return Stream.of(named("directory should contain", directoryShouldContain(directory, files, DATA)),
                     named("directory should not contain", directoryShouldNotContain(directory, files, DATA)),
                     named("digest algorithm",
                           shouldHaveDigest(directory, new DigestDiff("a", "b", messageDigest(DATA)))),
                     named("same actual size", shouldHaveSameSizeAs("a", "b", DATA, 1)),
                     named("same expected size", shouldHaveSameSizeAs("a", "b", 1, DATA)),
                     named("same actual dimension", shouldHaveSameDimensionsAs("a", "b", DATA, 1)),
                     named("same expected dimension", shouldHaveSameDimensionsAs("a", "b", 1, DATA)),
                     named("missing methods modifier",
                           shouldHaveMethods(String.class, true, methods, DATA, methods, Map.of())),
                     named("non matching methods modifier",
                           shouldHaveMethods(String.class, true, methods, DATA, Map.of("method", "private"))),
                     named("unexpected methods modifier", shouldNotHaveMethods(String.class, DATA, true, methods)),
                     named("future completed within",
                           shouldBeCompletedWithin(new CompletableFuture<>(), Duration.ofMillis(1), new Exception(DATA))));
  }

  @Test
  void should_keep_format_specifiers_of_joined_condition_descriptions() {
    // GIVEN
    // no %n as it is interpreted in descriptions
    var condition = new Condition<String>(s -> false, "10%s 5%q");
    // WHEN
    var isError = expectAssertionError(() -> assertThat("a").is(allOf(condition, condition)));
    var hasError = expectAssertionError(() -> assertThat("a").has(allOf(condition, condition)));
    // THEN
    then(isError).hasMessageContaining("10%s 5%q");
    then(hasError).hasMessageContaining("10%s 5%q");
  }

  @Test
  void should_keep_format_specifiers_of_comparator_description() {
    // GIVEN
    var comparator = new Comparator<String>() {
      @Override
      public int compare(String s1, String s2) {
        return s1.compareTo(s2);
      }

      @Override
      public String toString() {
        return DATA;
      }
    };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(list("a")).usingElementComparator(comparator)
                                                                         .containsSubsequence("b"));
    // THEN
    then(assertionError).hasMessageContaining("when comparing elements using " + DATA);
  }

  private static MessageDigest messageDigest(String algorithm) {
    return new MessageDigest(algorithm) {
      @Override
      protected void engineUpdate(byte input) {}

      @Override
      protected void engineUpdate(byte[] input, int offset, int length) {}

      @Override
      protected byte[] engineDigest() {
        return new byte[0];
      }

      @Override
      protected void engineReset() {}
    };
  }

  @Test
  void should_keep_format_specifiers_in_aggregated_error_messages() {
    // WHEN
    String message = aggregateErrorMessages(list(DATA));
    // THEN
    then(message).isEqualTo(lineSeparator() + "The following assertion failed:" + lineSeparator()
                            + "1) " + DATA + lineSeparator());
  }

}
