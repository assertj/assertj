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
package org.assertj.tests.core.perf;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.BDDAssertions.then;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.LongStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/// Ensures a passing `containsExactly` is O(N) rather than O(N^2). With 1 million elements, the quadratic version
/// takes minutes while the linear one takes milliseconds, so the 5 seconds limit clearly tells them apart on any test agent.
///
/// See [assertj/assertj#4518](https://github.com/assertj/assertj/issues/4518).
class ContainsExactlyPerfTest {

  private static final int SIZE = 1_000_000;

  @Test
  @Timeout(value = 5)
  void should_pass_quickly_for_a_long_array_with_1_million_elements() {
    // GIVEN
    long[] actual = LongStream.range(0, SIZE).toArray();
    long[] values = actual.clone();
    // WHEN/THEN
    then(actual).containsExactly(values);
  }

  @Test
  @Timeout(value = 5)
  void should_pass_quickly_for_a_list_with_1_million_elements() {
    // GIVEN
    List<Long> actual = LongStream.range(0, SIZE).boxed().collect(toList());
    List<Long> values = new ArrayList<>(actual);
    // WHEN/THEN
    then(actual).containsExactlyElementsOf(values);
  }

}
