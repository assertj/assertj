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

import org.junit.jupiter.api.Test;

/// Tests the [org.assertj.core.api.AbstractObjectArrayAssert#containsOnly(Object...)] cases specific to object arrays, the
/// common cases being covered by `ArrayAssert_containsOnly_Test`.
///
/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Mikhail Mazursky
class ObjectArrayAssert_containsOnly_Test {

  @Test
  void should_pass_if_actual_contains_given_values_only_including_null_elements() {
    assertThat(new String[] { "Luke", null, "Yoda", null, "Leia" }).containsOnly("Luke", "Yoda", "Leia", null);
  }

}
