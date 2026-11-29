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
package org.assertj.tests.core.api.array;

import java.lang.reflect.Array;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.EnumerableAssert;

/// The one-dimensional array types supported by `assertThat`, used to run the array [EnumerableAssert] tests against each of
/// them.
enum ArrayType {

  /// `boolean[]`
  BOOLEAN(boolean.class, true),
  /// `byte[]`
  BYTE(byte.class, (byte) 1),
  /// `char[]`
  CHAR(char.class, 'a'),
  /// `double[]`
  DOUBLE(double.class, 1.0),
  /// `float[]`
  FLOAT(float.class, 1.0f),
  /// `int[]`
  INT(int.class, 1),
  /// `long[]`
  LONG(long.class, 1L),
  /// `Object[]`, tested with `String[]`
  OBJECT(String.class, "a"),
  /// `short[]`
  SHORT(short.class, (short) 1);

  private final Class<?> elementType;
  private final Object element;

  ArrayType(Class<?> elementType, Object element) {
    this.elementType = elementType;
    this.element = element;
  }

  /// Returns the assertion for the given array, which must be of this type or `null`.
  ///
  /// @param actual the array to assert on
  /// @return the type-specific assertion, e.g. `IntArrayAssert` for [#INT]
  EnumerableAssert<?, ?> assertThat(Object actual) {
    return switch (this) {
    case BOOLEAN -> Assertions.assertThat((boolean[]) actual);
    case BYTE -> Assertions.assertThat((byte[]) actual);
    case CHAR -> Assertions.assertThat((char[]) actual);
    case DOUBLE -> Assertions.assertThat((double[]) actual);
    case FLOAT -> Assertions.assertThat((float[]) actual);
    case INT -> Assertions.assertThat((int[]) actual);
    case LONG -> Assertions.assertThat((long[]) actual);
    case OBJECT -> Assertions.assertThat((String[]) actual);
    case SHORT -> Assertions.assertThat((short[]) actual);
    };
  }

  /// Creates an empty array of this type.
  ///
  /// For example, `INT.empty()` returns `new int[] {}`.
  ///
  /// @return the new empty array
  Object empty() {
    return withSize(0);
  }

  /// Creates an array of this type with the given size, every element being a sample value.
  ///
  /// For example, `INT.withSize(2)` returns `{ 1, 1 }`.
  ///
  /// @param size the size of the array
  /// @return the new array
  Object withSize(int size) {
    Object array = Array.newInstance(elementType, size);
    for (int i = 0; i < size; i++) {
      Array.set(array, i, element);
    }
    return array;
  }

  @Override
  public String toString() {
    return elementType.getSimpleName() + "[]";
  }

}
