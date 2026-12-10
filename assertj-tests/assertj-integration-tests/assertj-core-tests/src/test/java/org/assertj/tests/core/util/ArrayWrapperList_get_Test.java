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
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import org.assertj.core.util.ArrayWrapperList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for <code>{@link ArrayWrapperList#get(int)}</code>.
 * 
 * @author Yvonne Wang
 */
class ArrayWrapperList_get_Test {

  private ArrayWrapperList list;

  @BeforeEach
  public void setUp() {
    int[] array = { 6, 8 };
    list = ArrayWrapperList.wrap(array);
  }

  @Test
  void should_return_value_at_index() {
    assertThat(list.get(1)).isEqualTo(8);
  }

  @Test
  void should_throw_error_if_index_is_negative() {
    assertThatExceptionOfType(IndexOutOfBoundsException.class).isThrownBy(() -> list.get(-1))
                                                              .withMessageContaining("Index should be between 0 and 1 (inclusive) but was -1");
  }

  @Test
  void should_throw_error_if_index_is_equal_to_size() {
    assertThatExceptionOfType(IndexOutOfBoundsException.class).isThrownBy(() -> list.get(2))
                                                              .withMessageContaining("Index should be between 0 and 1 (inclusive) but was 2");
  }

  @Test
  void should_throw_error_if_index_is_greater_than_size() {
    assertThatExceptionOfType(IndexOutOfBoundsException.class).isThrownBy(() -> list.get(6))
                                                              .withMessageContaining("Index should be between 0 and 1 (inclusive) but was 6");
  }
}
