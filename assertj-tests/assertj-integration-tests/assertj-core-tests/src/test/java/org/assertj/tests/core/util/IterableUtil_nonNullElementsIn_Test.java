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
import static org.assertj.core.util.Lists.newArrayList;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.Test;

/**
 * Tests for <code>{@link IterableUtil#nonNullElementsIn(Iterable)}</code>.
 * 
 * @author Joel Costigliola
 * @author Alex Ruiz
 */
class IterableUtil_nonNullElementsIn_Test {
  @Test
  void should_return_empty_List_if_given_Iterable_is_null() {
    Collection<?> c = null;
    assertThat(IterableUtil.nonNullElementsIn(c)).isEmpty();
  }

  @Test
  void should_return_empty_List_if_given_Iterable_has_only_null_elements() {
    Collection<String> c = new ArrayList<>();
    c.add(null);
    assertThat(IterableUtil.nonNullElementsIn(c)).isEmpty();
  }

  @Test
  void should_return_empty_List_if_given_Iterable_is_empty() {
    Collection<String> c = new ArrayList<>();
    assertThat(IterableUtil.nonNullElementsIn(c)).isEmpty();
  }

  @Test
  void should_return_a_list_without_null_elements() {
    List<String> c = newArrayList("Frodo", null, "Sam", null);
    List<String> nonNull = IterableUtil.nonNullElementsIn(c);
    assertThat(nonNull.toArray()).isEqualTo(new String[] { "Frodo", "Sam" });
  }
}
