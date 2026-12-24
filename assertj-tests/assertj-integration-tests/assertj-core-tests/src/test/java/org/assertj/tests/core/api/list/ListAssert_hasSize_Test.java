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
package org.assertj.tests.core.api.list;

import static org.assertj.core.api.BDDAssertions.then;

import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class ListAssert_hasSize_Test {

  @Test
  void should_pass_with_upper_bounded_stream() {
    // GIVEN
    Stream<? extends Number> actual = Stream.of(1, 2, 3);
    // WHEN/THEN
    then(actual).hasSize(3);
  }

  @Test
  void should_pass_with_int_stream() {
    // GIVEN
    IntStream actual = IntStream.of(123, 5674, 363);
    // WHEN/THEN
    then(actual).hasSize(3);
  }

  @Test
  void should_pass_with_long_stream() {
    // GIVEN
    LongStream actual = LongStream.of(123L, 5674L, 363L);
    // WHEN/THEN
    then(actual).hasSize(3);
  }

  @Test
  void should_pass_with_double_stream() {
    // GIVEN
    DoubleStream actual = DoubleStream.of(123.3, 5674.5, 363.4);
    // WHEN/THEN
    then(actual).hasSize(3);
  }

}
