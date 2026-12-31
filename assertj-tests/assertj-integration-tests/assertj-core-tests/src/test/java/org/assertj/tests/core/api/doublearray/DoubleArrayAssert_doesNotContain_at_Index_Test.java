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
package org.assertj.tests.core.api.doublearray;

import static org.assertj.core.api.Assertions.withPrecision;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.Index.atIndex;
import static org.assertj.tests.core.testkit.DoubleArrays.arrayOf;

import org.junit.jupiter.api.Test;

/// Tests the precision variants of the [org.assertj.core.api.AbstractDoubleArrayAssert] `doesNotContain(value, index)`
/// assertions,
/// the common cases being covered by `ArrayAssert_doesNotContain_at_Index_Test`.
///
/// @author Alex Ruiz
/// @author Joel Costigliola
class DoubleArrayAssert_doesNotContain_at_Index_Test {

  @Test
  void should_pass_with_precision_specified_as_last_argument() {
    // GIVEN
    double[] actual = arrayOf(1.0, 2.0);
    // WHEN/THEN
    then(actual).doesNotContain(1.01, atIndex(0), withPrecision(0.0001));
  }

  @Test
  void should_pass_with_precision_specified_in_comparator() {
    // GIVEN
    double[] actual = arrayOf(1.0, 2.0);
    // WHEN/THEN
    then(actual).usingComparatorWithPrecision(0.1)
                .doesNotContain(2.2, atIndex(1));
  }

}
