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
package org.assertj.tests.core.api.shortarray;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/// Tests `containsExactlyInAnyOrder` on a `Short[]`, the common cases of
/// [org.assertj.core.api.AbstractShortArrayAssert#containsExactlyInAnyOrder(short...)] being covered by
/// `ArrayAssert_containsExactlyInAnyOrder_Test`.
class ShortArrayAssert_containsExactlyInAnyOrder_Test {

  @Test
  void should_pass_if_Short_array_contains_given_values_exactly_in_any_order_with_duplicates() {
    assertThat(new Short[] { 1, 2, 2 }).containsExactlyInAnyOrder((short) 2, (short) 2, (short) 1);
  }

}
