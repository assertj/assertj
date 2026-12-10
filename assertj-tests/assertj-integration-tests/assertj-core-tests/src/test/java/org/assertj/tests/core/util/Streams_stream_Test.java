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
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Streams.stream;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class Streams_stream_Test {

  @Test
  void should_build_stream_from_iterable() {
    // GIVEN
    Iterable<String> iterable = list("a", "b", "c");
    // WHEN
    Stream<String> stream = stream(iterable);
    // THEN
    assertThat(stream).containsExactly("a", "b", "c");
  }

}
