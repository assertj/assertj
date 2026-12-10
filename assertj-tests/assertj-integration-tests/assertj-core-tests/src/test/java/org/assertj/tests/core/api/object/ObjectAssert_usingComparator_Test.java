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
package org.assertj.tests.core.api.object;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Comparator;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.tests.core.testkit.Jedi;
import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Mikhail Mazursky
class ObjectAssert_usingComparator_Test {

  private static final Comparator<Jedi> ALWAYS_EQUAL = alwaysEqual();
  private static final Jedi YODA = new Jedi("Yoda", "green");
  private static final Jedi LUKE = new Jedi("Luke", "green");

  @Test
  void should_use_given_comparator_for_equality_assertions() {
    assertThat(YODA).usingComparator(ALWAYS_EQUAL).isEqualTo(LUKE);
  }

  @Test
  void should_fail_according_to_given_comparator() {
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(YODA).usingComparator(ALWAYS_EQUAL).isNotEqualTo(LUKE));
    // THEN
    then(assertionError).hasMessage(shouldNotBeEqual(YODA, LUKE, new ComparatorBasedComparisonStrategy(ALWAYS_EQUAL)).create());
  }

}
