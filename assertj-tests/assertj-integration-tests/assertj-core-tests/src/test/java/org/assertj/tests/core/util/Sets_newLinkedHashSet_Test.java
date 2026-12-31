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
package org.assertj.tests.core.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashSet;

import org.assertj.core.util.Sets;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Sets#newLinkedHashSet()}.
 * 
 * @author Christian Rösch
 */
class Sets_newLinkedHashSet_Test {
  @Test
  void should_return_empty_mutable_Set() {
    LinkedHashSet<Object> set = Sets.newLinkedHashSet();
    assertThat(set).isEmpty();

    set.add("element");
    assertThat(set).containsExactly("element");
  }

  @Test
  void should_return_new_HashSet() {
    LinkedHashSet<Object> set1 = Sets.newLinkedHashSet();
    LinkedHashSet<Object> set2 = Sets.newLinkedHashSet();
    assertThat(set2).isNotSameAs(set1);

    // be sure they have nothing in common
    set1.add("element");
    assertThat(set2).isEmpty();
  }
}
