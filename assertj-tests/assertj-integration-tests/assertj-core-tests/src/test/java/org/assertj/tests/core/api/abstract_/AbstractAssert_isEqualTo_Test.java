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
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.ALWAYS_EQUALS_STRING;
import static org.assertj.tests.core.testkit.ErrorMessagesForTest.shouldBeEqualMessage;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.AbstractStringAssert;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.opentest4j.AssertionFailedError;

/// @author Alex Ruiz
/// @author Joel Costigliola
class AbstractAssert_isEqualTo_Test {

  @Test
  void should_pass_if_actual_is_equal_to_expected() {
    assertThat("Yoda").isEqualTo("Yoda");
  }

  @Test
  void should_pass_if_actual_and_expected_are_null() {
    // GIVEN
    Object actual = null;
    // WHEN/THEN
    then(actual).isEqualTo(null);
  }

  @Test
  void should_fail_if_actual_is_not_equal_to_expected() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat("Luke").isEqualTo("Yoda"));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("\"Luke\"", "\"Yoda\""))
                        .isInstanceOfSatisfying(AssertionFailedError.class, error -> {
                          then(error.getActual().getValue()).isEqualTo("Luke");
                          then(error.getExpected().getValue()).isEqualTo("Yoda");
                        });
  }

  @Test
  void should_fail_if_actual_is_not_null_and_expected_is() {
    // GIVEN
    String expected = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat("Luke").isEqualTo(expected));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage("\"Luke\"", "null"));
  }

  @Test
  void should_pass_if_actual_is_equal_to_expected_according_to_custom_comparator() {
    assertThat("Yoda").usingComparator(CaseInsensitiveStringComparator.INSTANCE).isEqualTo("YODA");
  }

  @ParameterizedTest
  @CsvSource({
      "foo, bar",
      "null, foo",
      "foo, null",
      "null, null"
  })
  void should_not_check_actual_or_expected_before_applying_a_custom_comparator(String actual, String expected) {
    assertThat(actual).usingComparator(ALWAYS_EQUALS_STRING).isEqualTo(expected);
  }

  @Test
  void should_fail_if_actual_is_not_equal_to_expected_according_to_custom_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat("Luke").usingComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                      .isEqualTo("Yoda"));
    // THEN
    then(assertionError).hasMessage(format("%n" +
                                           "expected: \"Yoda\"%n" +
                                           " but was: \"Luke\"%n" +
                                           "when comparing values using CaseInsensitiveStringComparator"));
  }

  @Test
  void should_pass_if_actual_elements_are_equal_to_expected_elements_according_to_element_comparator() {
    // GIVEN
    List<String> actual = List.of("Yoda", "Luke");
    // WHEN/THEN
    then(actual).usingElementComparator(CaseInsensitiveStringComparator.INSTANCE).isEqualTo(List.of("YODA", "LUKE"));
  }

  @Test
  void should_propagate_exception_thrown_by_actual_equals_when_expected_is_null() {
    // WHEN
    Throwable thrown = catchThrowable(() -> assertThat(new MyObject()).isEqualTo(null));
    // THEN
    then(thrown).isInstanceOf(MyObject.NullEqualsException.class);
  }

  @Test
  void should_propagate_exception_thrown_by_actual_equals_when_expected_is_another_type() {
    // WHEN
    Throwable thrown = catchThrowable(() -> assertThat(new MyObject()).isEqualTo("Yoda"));
    // THEN
    then(thrown).isInstanceOf(MyObject.DifferentClassesException.class);
  }

  @Test
  void should_throw_error_if_called_on_an_assertion_object() {
    // GIVEN
    AbstractStringAssert<?> assertion = assertThat("Yoda");
    // WHEN
    Throwable thrown = catchThrowable(() -> assertThat(assertion).isEqualTo(assertion));
    // THEN
    then(thrown).isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("Attempted to compare an assertion object to another object using 'isEqualTo'. "
                            + "This is not supported. Perhaps you meant 'isSameAs' instead?");
  }

  @Test
  void should_compare_assertion_objects_when_equals_exceptions_is_deactivated() {
    // GIVEN
    AbstractStringAssert<?> assertion = assertThat("Yoda");
    AbstractAssert.throwUnsupportedExceptionOnEquals = false;
    try {
      // WHEN/THEN
      assertThat(assertion).isEqualTo(assertion);
    } finally {
      AbstractAssert.throwUnsupportedExceptionOnEquals = true;
    }
  }

  private static class MyObject {

    private final int anInt = 0;

    @Override
    public boolean equals(Object o) {
      if (this == o) return true;
      if (o == null) throw new NullEqualsException();
      if (getClass() != o.getClass()) throw new DifferentClassesException();
      MyObject myObject = (MyObject) o;
      return anInt == myObject.anInt;
    }

    @Override
    public int hashCode() {
      return anInt;
    }

    private static class NullEqualsException extends RuntimeException {
      private static final long serialVersionUID = 6906581676690444515L;
    }

    private static class DifferentClassesException extends RuntimeException {
      private static final long serialVersionUID = -7330747471795712311L;
    }

  }

}
