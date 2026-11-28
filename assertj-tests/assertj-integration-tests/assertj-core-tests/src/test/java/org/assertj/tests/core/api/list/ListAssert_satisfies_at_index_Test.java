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
package org.assertj.tests.core.api.list;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.Index.atIndex;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

/// @author Jacek Jackowiak
class ListAssert_satisfies_at_index_Test {

  private static final List<String> JEDIS = List.of("Leia", "Luke", "Yoda");

  private final Consumer<String> shouldBeLuke = jedi -> assertThat(jedi).isEqualTo("Luke");

  @Test
  void should_pass_if_element_at_index_matches_the_requirements() {
    assertThat(JEDIS).satisfies(shouldBeLuke, atIndex(1));
  }

  @Test
  void should_fail_if_element_at_index_does_not_match_the_requirements() {
    // GIVEN
    var expectedError = expectAssertionError(() -> shouldBeLuke.accept("Yoda"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(JEDIS).satisfies(shouldBeLuke, atIndex(2)));
    // THEN
    then(assertionError).hasMessage(expectedError.getMessage());
  }

  @Test
  void should_throw_error_if_index_is_out_of_bounds() {
    // WHEN
    var exception = catchThrowableOfType(IndexOutOfBoundsException.class,
                                         () -> assertThat(JEDIS).satisfies(shouldBeLuke, atIndex(3)));
    // THEN
    then(exception).hasMessageContaining("Index should be between <0> and <2> (inclusive) but was:%n <3>".formatted());
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    List<String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).satisfies(shouldBeLuke, atIndex(1)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_throw_error_if_requirements_are_null() {
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(JEDIS).satisfies(null, atIndex(1)));
    // THEN
    then(exception).hasMessage("The Consumer expressing the assertions requirements must not be null");
  }

  @Test
  void should_throw_error_if_index_is_null() {
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(JEDIS).satisfies(shouldBeLuke, null));
    // THEN
    then(exception).hasMessage("Index should not be null");
  }

}
