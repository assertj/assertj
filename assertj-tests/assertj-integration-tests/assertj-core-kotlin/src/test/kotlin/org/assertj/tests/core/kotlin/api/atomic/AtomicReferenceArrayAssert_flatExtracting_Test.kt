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
package org.assertj.tests.core.kotlin.api.atomic

import java.util.concurrent.atomic.AtomicReferenceArray
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.util.function.ThrowingFunction
import org.junit.jupiter.api.Test

class AtomicReferenceArrayAssert_flatExtracting_Test {

  @Test
  fun `should support a lambda without an adapter`() {
    // GIVEN
    val assertion = assertThat(AtomicReferenceArray(arrayOf("ab", "cd")))
    // WHEN
    val result = assertion.flatExtracting { it.toList() }
    // THEN
    result.containsExactly('a', 'b', 'c', 'd')
  }

  @Test
  fun `should support ThrowingFunction`() {
    // GIVEN
    val values = AtomicReferenceArray(arrayOf("ab", "cd"))
    val assertion = assertThat(values)
    // WHEN
    val result = assertion.flatExtracting(ThrowingFunction.of(String::toList))
    // THEN
    result.containsExactly('a', 'b', 'c', 'd')
  }

}
