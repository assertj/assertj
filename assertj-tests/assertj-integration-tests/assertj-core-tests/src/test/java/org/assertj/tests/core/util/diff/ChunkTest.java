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
package org.assertj.tests.core.util.diff;

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.tests.core.testkit.EqualsHashCodeContractAssert.assertEqualsIsReflexive;
import static org.assertj.tests.core.testkit.EqualsHashCodeContractAssert.assertEqualsIsSymmetric;
import static org.assertj.tests.core.testkit.EqualsHashCodeContractAssert.assertEqualsIsTransitive;
import static org.assertj.tests.core.testkit.EqualsHashCodeContractAssert.assertMaintainsEqualsAndHashCodeContract;

import org.assertj.core.util.diff.Chunk;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChunkTest {

  private Chunk<String> chunk;

  @BeforeEach
  public void setUp() {
    chunk = new Chunk<>(1, emptyList());
  }

  @Test
  void should_have_reflexive_equals() {
    assertEqualsIsReflexive(chunk);
  }

  @Test
  void should_have_symmetric_equals() {
    assertEqualsIsSymmetric(chunk, new Chunk<>(1, emptyList()));
  }

  @Test
  void should_have_transitive_equals() {
    assertEqualsIsTransitive(chunk, new Chunk<>(1, emptyList()), new Chunk<>(1, emptyList()));
  }

  @Test
  void should_maintain_equals_and_hashCode_contract() {
    assertMaintainsEqualsAndHashCodeContract(chunk, new Chunk<>(1, emptyList()));
  }

  @Test
  void should_not_be_equal_to_Object_of_different_type() {
    assertThat(chunk.equals("8")).isFalse();
  }

  @Test
  void should_not_be_equal_to_null() {
    assertThat(chunk.equals(null)).isFalse();
  }

  @Test
  void should_not_be_equal_to_Chunk_with_different_value() {
    assertThat(chunk.equals(new Chunk<>(2, emptyList()))).isFalse();
  }

  @Test
  void should_have_nice_toString_value() {
    assertThat(chunk).hasToString("[position: 1, size: 0, lines: []]");
  }
}
