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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.Index.atIndex;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.error.ShouldNotContainAtIndex.shouldNotContainAtIndex;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

/// @author Alex Ruiz
/// @author Joel Costigliola
class ListAssert_doesNotContain_at_Index_Test {

  private static final List<String> JEDIS = List.of("Yoda", "Luke", "Leia");

  @Test
  void should_pass_if_actual_does_not_contain_value_at_index() {
    assertThat(JEDIS).doesNotContain("Yoda", atIndex(1));
  }

  @Test
  void should_pass_if_actual_is_empty() {
    assertThat(List.<String> of()).doesNotContain("Yoda", atIndex(0));
  }

  @Test
  void should_pass_if_index_is_out_of_bounds() {
    assertThat(JEDIS).doesNotContain("Yoda", atIndex(6));
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    List<String> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).doesNotContain("Yoda", atIndex(0)));
    // THEN
    then(assertionError).hasMessage(shouldNotBeNull().create());
  }

  @Test
  void should_throw_error_if_index_is_null() {
    // WHEN
    var exception = catchNullPointerException(() -> assertThat(JEDIS).doesNotContain("Yoda", null));
    // THEN
    then(exception).hasMessage("Index should not be null");
  }

  @Test
  void should_fail_if_actual_contains_value_at_index() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(JEDIS).doesNotContain("Yoda", atIndex(0)));
    // THEN
    then(assertionError).hasMessage(shouldNotContainAtIndex(JEDIS, "Yoda", atIndex(0)).create());
  }

  @Test
  void should_pass_if_actual_does_not_contain_value_at_index_according_to_custom_comparison_strategy() {
    assertThat(JEDIS).usingElementComparator(CaseInsensitiveStringComparator.INSTANCE)
                     .doesNotContain("Yoda", atIndex(1));
  }

  @Test
  void should_fail_if_actual_contains_value_at_index_according_to_custom_comparison_strategy() {
    // GIVEN
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(CaseInsensitiveStringComparator.INSTANCE);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(JEDIS).usingElementComparator(CaseInsensitiveStringComparator.INSTANCE)
                                                                     .doesNotContain("YODA", atIndex(0)));
    // THEN
    then(assertionError).hasMessage(shouldNotContainAtIndex(JEDIS, "YODA", atIndex(0), comparisonStrategy).create());
  }

}
