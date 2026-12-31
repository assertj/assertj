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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.BDDAssertions;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("EntryPoint assertions setPrintAssertionsDescription method")
class EntryPointAssertions_setPrintAssertionsDescription_Test extends EntryPointAssertionsBaseTest {

  private final PrintStream originalSystemOut = System.out;
  private final ByteArrayOutputStream systemOutContent = new ByteArrayOutputStream();

  @BeforeEach
  void captureSystemOut() {
    System.setOut(new PrintStream(systemOutContent));
  }

  @AfterEach
  void restoreSystemOut() {
    System.setOut(originalSystemOut);
  }

  @ParameterizedTest
  @MethodSource("setPrintAssertionsDescriptionMethodsFunctions")
  void should_print_assertions_description_when_enabled(Consumer<Boolean> setPrintAssertionsDescriptionFunction) {
    // GIVEN
    setPrintAssertionsDescriptionFunction.accept(true);
    // WHEN
    assertThat("abc").as("printed description").startsWith("a");
    // THEN
    then(systemOutContent).hasToString("printed description%n".formatted());
  }

  @ParameterizedTest
  @MethodSource("setPrintAssertionsDescriptionMethodsFunctions")
  void should_not_print_assertions_description_when_disabled(Consumer<Boolean> setPrintAssertionsDescriptionFunction) {
    // GIVEN
    setPrintAssertionsDescriptionFunction.accept(true);
    setPrintAssertionsDescriptionFunction.accept(false);
    // WHEN
    assertThat("abc").as("not printed description").startsWith("a");
    // THEN
    then(systemOutContent.toString()).isEmpty();
  }

  private static Stream<Consumer<Boolean>> setPrintAssertionsDescriptionMethodsFunctions() {
    return Stream.of(Assertions::setPrintAssertionsDescription,
                     BDDAssertions::setPrintAssertionsDescription,
                     WithAssertions::setPrintAssertionsDescription);
  }

}
