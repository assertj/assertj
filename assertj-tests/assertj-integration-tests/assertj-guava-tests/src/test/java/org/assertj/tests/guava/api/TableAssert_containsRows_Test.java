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

/**
 * @author Jan Gorman
 */
class TableAssert_containsRows_Test extends TableAssertBaseTest {

  @Test
  void should_pass_if_actual_contains_rows() {
    assertThat(actual).containsRows(1, 2);
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    actual = null;
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).containsRows(1, 2));
    // THEN
    then(error).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_rows_to_look_for_are_null() {
    // GIVEN
    Integer[] rows = null;
    // WHEN
    Throwable throwable = catchThrowable(() -> assertThat(actual).containsRows(rows));
    // THEN
    then(throwable).isInstanceOf(IllegalArgumentException.class)
                   .hasMessage("The rows to look for should not be null.");
  }

  @Test
  void should_fail_if_rows_to_look_for_are_empty() {
    // WHEN
    Throwable throwable = catchThrowable(() -> assertThat(actual).containsRows());
    // THEN
    then(throwable).isInstanceOf(IllegalArgumentException.class)
                   .hasMessage("The rows to look for should not be empty.");
  }

  @Test
  void should_fail_if_actual_does_not_contain_rows() {
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).containsRows(3, 4));
    // THEN
    then(error).hasMessage(format("%n" +
                                  "Expecting:%n" +
                                  "  {1={3=Millard Fillmore, 4=Franklin Pierce}, 2={5=Grover Cleveland}}%n" +
                                  "to contain rows:%n" +
                                  "  [3, 4]%n" +
                                  "but could not find:%n" +
                                  "  [3, 4]"));
  }

}
