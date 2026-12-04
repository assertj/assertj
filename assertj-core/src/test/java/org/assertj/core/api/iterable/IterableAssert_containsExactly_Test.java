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
package org.assertj.core.api.iterable;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import org.assertj.core.api.AbstractIterableAssert;
import org.assertj.core.api.ConcreteIterableAssert;
import org.assertj.core.api.IterableAssertBaseTest;
import org.junit.jupiter.api.Test;

/**
 * Tests for <code>{@link AbstractIterableAssert#containsExactly(Object...)}</code>.
 * 
 * @author Nicolas François
 */
class IterableAssert_containsExactly_Test extends IterableAssertBaseTest {

  @Override
  protected ConcreteIterableAssert<Object> invoke_api_method() {
    return assertions.containsExactly("Yoda", "Luke");
  }

  @Override
  protected void verify_internal_effects() {
    Object[] values = { "Yoda", "Luke" };
    verify(iterables).assertContainsExactly(getInfo(assertions), getActual(assertions), values);
  }

  @Test
  void should_pass_in_linear_time_if_actual_contains_exactly_given_values() {
    // GIVEN
    AtomicInteger comparisons = new AtomicInteger();
    int size = 1_000;
    List<Integer> actual = IntStream.range(0, size).boxed().collect(toList());
    // WHEN
    assertThat(actual).usingElementComparator((a, b) -> {
      comparisons.incrementAndGet();
      return a.compareTo(b);
    }).containsExactly(actual.toArray(new Integer[0]));
    // THEN
    then(comparisons).hasValue(size);
  }

}
