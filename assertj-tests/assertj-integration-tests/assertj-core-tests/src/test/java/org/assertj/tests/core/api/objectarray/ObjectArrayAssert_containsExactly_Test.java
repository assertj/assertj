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
package org.assertj.tests.core.api.objectarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContainExactly.shouldContainExactly;
import static org.assertj.core.util.Arrays.asList;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

/// Tests the [org.assertj.core.api.AbstractObjectArrayAssert#containsExactly(Object...)] cases specific to object arrays, the
/// common cases being covered by `ArrayAssert_containsExactly_Test`.
///
/// @author Nicolas François
class ObjectArrayAssert_containsExactly_Test {

  @Test
  void should_pass_if_actual_contains_given_values_exactly_with_null_elements() {
    assertThat(new String[] { "Luke", "Yoda", "Leia", null }).containsExactly("Luke", "Yoda", "Leia", null);
  }

  @Test
  void should_pass_in_linear_time_if_actual_contains_exactly_given_values() {
    // GIVEN
    AtomicInteger comparisons = new AtomicInteger();
    int size = 1_000;
    Integer[] actual = IntStream.range(0, size).boxed().toArray(Integer[]::new);
    // WHEN
    assertThat(actual).usingElementComparator((a, b) -> {
      comparisons.incrementAndGet();
      return a.compareTo(b);
    }).containsExactly(actual.clone());
    // THEN
    then(comparisons).hasValue(size);
  }

  @Test
  void should_fail_reporting_missing_and_unexpected_duplicate_elements() {
    // GIVEN
    String[] actual = { "#", "#", "$" };
    String[] values = { "$", "$", "#" };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactly(values));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(actual, asList(values), List.of("$"), List.of("#")).create());
  }

  @Test
  void should_fail_reporting_missing_and_unexpected_duplicate_elements_compared_by_identity() {
    // GIVEN
    Foo foo1 = new Foo();
    Foo foo2 = new Foo();
    Foo[] actual = { foo1, foo1, foo2 };
    Foo[] values = { foo1, foo2, foo2 };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsExactly(values));
    // THEN
    then(assertionError).hasMessage(shouldContainExactly(actual, asList(values), List.of(foo2), List.of(foo1)).create());
  }

  private static class Foo {
  }

}
