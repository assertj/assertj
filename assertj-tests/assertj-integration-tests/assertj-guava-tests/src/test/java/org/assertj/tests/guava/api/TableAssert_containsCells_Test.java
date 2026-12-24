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
class TableAssert_containsCells_Test extends TableAssertBaseTest {

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    actual = null;
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).containsCell(1, 2, ""));
    // THEN
    then(error).hasMessage(actualIsNull());
  }

  @Test
  void should_pass_if_actual_contains_cell() {
    assertThat(actual).containsCell(1, 3, "Millard Fillmore");
  }

  @Test
  void should_fail_if_actual_does_not_contain_cell() {
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).containsCell(1, 4, "Millard Fillmore"));
    // THEN
    then(error).hasMessage(format("%n" +
                                  "Expecting row: 1 and column: 4 to have value:%n" +
                                  "  Millard Fillmore%n" +
                                  "but was:%n" +
                                  "  Franklin Pierce%n" +
                                  "in:%n" +
                                  "  {1={3=Millard Fillmore, 4=Franklin Pierce}, 2={5=Grover Cleveland}}"));

  }

  @Test
  void should_fail_if_row_is_null() {
    // GIVEN
    Integer row = null;
    // WHEN
    Throwable throwable = catchThrowable(() -> assertThat(actual).containsCell(row, 1, "Millard Fillmore"));
    // THEN
    then(throwable).isInstanceOf(IllegalArgumentException.class)
                   .hasMessage("The row to look for should not be null.");
  }

  @Test
  void should_fail_if_column_is_null() {
    // GIVEN
    Integer column = null;
    // WHEN
    Throwable throwable = catchThrowable(() -> assertThat(actual).containsCell(1, column, "Millard Fillmore"));
    // THEN
    then(throwable).isInstanceOf(IllegalArgumentException.class)
                   .hasMessage("The column to look for should not be null.");
  }

  @Test
  void should_fail_if_value_is_null() {
    // GIVEN
    String value = null;
    // WHEN
    Throwable throwable = catchThrowable(() -> assertThat(actual).containsCell(1, 2, value));
    // THEN
    then(throwable).isInstanceOf(IllegalArgumentException.class)
                   .hasMessage("The value to look for should not be null.");
  }
}
