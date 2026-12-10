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
package org.assertj.tests.core.presentation;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.presentation.BinaryRepresentation.BINARY_REPRESENTATION;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class BinaryRepresentation_toStringOf_Test {

  @ParameterizedTest(name = "{0} should be represented as {1}")
  @MethodSource
  void should_group_binary_digits_by_bytes(Object value, String expected) {
    // WHEN
    String representation = BINARY_REPRESENTATION.toStringOf(value);
    // THEN
    then(representation).isEqualTo(expected);
  }

  static Stream<Arguments> should_group_binary_digits_by_bytes() {
    return Stream.of(Arguments.of((byte) 3, "0b00000011"),
                     Arguments.of((short) 0x8003, "0b10000000_00000011"),
                     Arguments.of(3, "0b00000000_00000000_00000000_00000011"));
  }

}
