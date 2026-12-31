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

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.util.Lists.newArrayList;

import java.util.ArrayList;
import java.util.Collections;

import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.Test;

/**
 * Tests for <code>{@link IterableUtil#toArray(Iterable)}</code>.
 *
 * @author Jean-Christophe Gay
 */
class IterableUtil_toArray_Test {

  private final ArrayList<String> values = newArrayList("one", "two");

  @Test
  void should_return_null_when_given_iterable_is_null() {
    assertThat(IterableUtil.toArray((Iterable<String>) null)).isNull();
    assertThat(IterableUtil.toArray(null, Object.class)).isNull();
  }

  @Test
  void should_return_an_object_array_with_given_iterable_elements() {
    Object[] objects = IterableUtil.toArray(values);
    assertThat(objects).containsExactly("one", "two");
    String[] strings = IterableUtil.toArray(values, String.class);
    assertThat(strings).containsExactly("one", "two");
  }

  @Test
  void should_return_empty_array_when_given_iterable_is_empty() {
    assertThat(IterableUtil.toArray(Collections.<Object> emptyList())).isEmpty();
    assertThat(IterableUtil.toArray(emptyList(), Object.class)).isEmpty();
  }

  @Test
  void should_return_an_array_of_given_iterable_type_with_given_iterable_elements() {
    CharSequence[] result = IterableUtil.toArray(values, CharSequence.class);

    assertThat(result).containsExactly("one", "two");
  }
}
