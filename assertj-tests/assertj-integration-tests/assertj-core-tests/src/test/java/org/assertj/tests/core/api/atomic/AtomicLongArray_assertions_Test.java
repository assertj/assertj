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
package org.assertj.tests.core.api.atomic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.atIndex;
import static org.assertj.core.api.BDDAssertions.then;

import java.util.concurrent.atomic.AtomicLongArray;

import org.junit.jupiter.api.Test;

class AtomicLongArray_assertions_Test {

  @Test
  void should_accept_null_atomicLongArray() {
    AtomicLongArray actual = null;
    assertThat(actual).isNull();
    then((AtomicLongArray) null).isNull();
  }

  @Test
  void should_be_able_to_use_any_long_array_assertions() {
    AtomicLongArray actual = new AtomicLongArray(new long[] { 1, 2, 3, 4 });
    assertThat(actual).startsWith(1, 2)
                      .contains(3, atIndex(2))
                      .endsWith(4);
    then(actual).containsExactly(1, 2, 3, 4);
  }

}
