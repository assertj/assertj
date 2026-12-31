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
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.util.Lists.newArrayList;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.Test;

/**
 * Tests for <code>{@link IterableUtil#sizeOf(Iterable)}</code>.
 * 
 * @author Joel Costigliola
 * @author Alex Ruiz
 */
class IterableUtil_sizeOf_Test {
  @Test
  void should_return_zero_if_iterable_is_empty() {
    assertThat(IterableUtil.sizeOf(new ArrayList<>())).isEqualTo(0);
  }

  @Test
  void should_throws_exception_if_iterable_is_null() {
    assertThatNullPointerException().isThrownBy(() -> IterableUtil.sizeOf(null));
  }

  @Test
  void should_return_iterable_size() {
    List<String> list = newArrayList("Frodo", "Sam");
    assertThat(IterableUtil.sizeOf(list)).isEqualTo(2);
  }

  @Test
  void should_return_correct_size_for_non_collection_iterable() {
    Iterable<Throwable> sqlException = new SQLException(new Exception(new Exception()));
    assertThat(IterableUtil.sizeOf(sqlException)).isEqualTo(3);
  }
}
