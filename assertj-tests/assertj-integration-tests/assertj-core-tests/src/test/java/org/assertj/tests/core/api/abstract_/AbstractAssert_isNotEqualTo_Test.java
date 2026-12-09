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
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.AbstractStringAssert;
import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class AbstractAssert_isNotEqualTo_Test {

  @Test
  void should_pass_if_actual_is_not_equal_to_other() {
    assertThat("Yoda").isNotEqualTo("Luke");
  }

  @Test
  void should_pass_if_actual_is_null_and_other_is_not() {
    // GIVEN
    Object actual = null;
    // WHEN/THEN
    then(actual).isNotEqualTo("Luke");
  }

  @Test
  void should_fail_if_actual_is_equal_to_other() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat("Yoda").isNotEqualTo("Yoda"));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual("Yoda", "Yoda").create());
  }

  @Test
  void should_fail_if_actual_and_other_are_null() {
    // GIVEN
    Object actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).isNotEqualTo(null));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(null, null).create());
  }

  @Test
  void should_pass_if_actual_is_not_equal_to_other_according_to_custom_comparator() {
    assertThat("Yoda").usingComparator(CaseInsensitiveStringComparator.INSTANCE).isNotEqualTo("Luke");
  }

  @Test
  void should_fail_if_actual_is_equal_to_other_according_to_custom_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat("YoDA").usingComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                      .isNotEqualTo("Yoda"));
    // THEN
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(CaseInsensitiveStringComparator.INSTANCE);
    then(assertionError).hasMessage(shouldNotBeEqual("YoDA", "Yoda", comparisonStrategy).create());
  }

  @Test
  void should_fail_if_actual_elements_are_equal_to_other_elements_according_to_element_comparator() {
    // GIVEN
    List<String> actual = List.of("Yoda", "Luke");
    List<String> other = List.of("YODA", "LUKE");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingElementComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                      .isNotEqualTo(other));
    // THEN
    then(assertionError).hasMessageContainingAll("Expecting actual:", "not to be equal to:",
                                                 "when comparing elements using CaseInsensitiveStringComparator");
  }

  @Test
  void should_throw_error_if_called_on_an_assertion_object() {
    // GIVEN
    AbstractStringAssert<?> assertion = assertThat("Yoda");
    // WHEN
    Throwable thrown = catchThrowable(() -> assertThat(assertion).isNotEqualTo(assertion));
    // THEN
    then(thrown).isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("Attempted to compare an assertion object to another object using 'isNotEqualTo'. "
                            + "This is not supported. Perhaps you meant 'isNotSameAs' instead?");
  }

  @Test
  void should_compare_assertion_objects_when_equals_exceptions_is_deactivated() {
    // GIVEN
    AbstractStringAssert<?> assertion = assertThat("Yoda");
    AbstractAssert.throwUnsupportedExceptionOnEquals = false;
    try {
      // WHEN/THEN
      assertThat(assertion).isNotEqualTo(assertThat("Luke"));
    } finally {
      AbstractAssert.throwUnsupportedExceptionOnEquals = true;
    }
  }

}
