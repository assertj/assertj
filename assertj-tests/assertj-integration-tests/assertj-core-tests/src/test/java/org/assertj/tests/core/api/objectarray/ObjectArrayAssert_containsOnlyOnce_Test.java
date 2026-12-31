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

import static org.assertj.core.api.BDDAssertions.then;

import java.util.Locale;

import org.junit.jupiter.api.Test;

/// Tests the [org.assertj.core.api.AbstractObjectArrayAssert#containsOnlyOnce(Object...)] cases specific to object arrays, the
/// common cases being covered by `ArrayAssert_containsOnlyOnce_Test`.
///
/// @author William Delanoue
class ObjectArrayAssert_containsOnlyOnce_Test {

  @Test
  void should_pass_if_actual_contains_given_values_only_once_even_if_actual_type_is_not_comparable() {
    // GIVEN
    // Locale class does not implement Comparable
    Locale[] actual = { Locale.ROOT, Locale.US, Locale.US };
    // WHEN/THEN
    then(actual).containsOnlyOnce(Locale.ROOT);
  }

}
