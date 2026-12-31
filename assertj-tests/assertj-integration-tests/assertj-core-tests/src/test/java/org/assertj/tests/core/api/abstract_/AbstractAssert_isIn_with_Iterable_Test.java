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

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeIn.shouldBeIn;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Arrays;
import java.util.List;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

/// @author Yvonne Wang
/// @author Joel Costigliola
/// @author Nicolas François
class AbstractAssert_isIn_with_Iterable_Test {

  private static final List<String> VALUES = List.of("Yoda", "Leia");

  @Test
  void should_pass_if_actual_is_in_iterable() {
    assertThat("Yoda").isIn(VALUES);
  }

  @Test
  void should_pass_if_actual_is_null_and_iterable_contains_null() {
    // GIVEN
    Object actual = null;
    // WHEN/THEN
    then(actual).isIn(Arrays.asList("Yoda", null));
  }

  @Test
  void should_throw_error_if_iterable_is_null() {
    // GIVEN
    Iterable<?> values = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat("Yoda").isIn(values));
    // THEN
    then(npe).hasMessage("The given iterable should not be null");
  }

  @Test
  void should_fail_if_actual_is_not_in_iterable() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat("Luke").isIn(VALUES));
    // THEN
    then(assertionError).hasMessage(shouldBeIn("Luke", VALUES).create());
  }

  @Test
  void should_fail_if_iterable_is_empty() {
    // GIVEN
    List<String> values = emptyList();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat("Luke").isIn(values));
    // THEN
    then(assertionError).hasMessage(shouldBeIn("Luke", values).create());
  }

  @Test
  void should_pass_if_actual_is_in_iterable_according_to_custom_comparator() {
    assertThat("YODA").usingComparator(CaseInsensitiveStringComparator.INSTANCE).isIn(VALUES);
  }

  @Test
  void should_fail_if_actual_is_not_in_iterable_according_to_custom_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat("Luke").usingComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                      .isIn(VALUES));
    // THEN
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(CaseInsensitiveStringComparator.INSTANCE);
    then(assertionError).hasMessage(shouldBeIn("Luke", VALUES, comparisonStrategy).create());
  }

}
