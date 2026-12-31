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
package org.assertj.tests.core.api.array2d;

import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.lang.reflect.Array;
import java.util.stream.Stream;

import org.assertj.core.api.Array2DAssert;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.params.provider.Arguments;

/// The two-dimensional array types supported by `assertThat`, used to run the [Array2DAssert] tests against each of them.
enum Array2DType {

  /// `boolean[][]`
  BOOLEAN(boolean.class, true),
  /// `byte[][]`
  BYTE(byte.class, (byte) 1),
  /// `char[][]`
  CHAR(char.class, 'a'),
  /// `double[][]`
  DOUBLE(double.class, 1.0),
  /// `float[][]`
  FLOAT(float.class, 1.0f),
  /// `int[][]`
  INT(int.class, 1),
  /// `long[][]`
  LONG(long.class, 1L),
  /// `Object[][]`, tested with `String[][]`
  OBJECT(String.class, "a"),
  /// `short[][]`
  SHORT(short.class, (short) 1);

  private final Class<?> elementType;
  private final Object element;

  Array2DType(Class<?> elementType, Object element) {
    this.elementType = elementType;
    this.element = element;
  }

  /// Returns the assertion for the given array, which must be of this type or `null`.
  ///
  /// @param actual the array to assert on
  /// @return the type-specific assertion, e.g. `Int2DArrayAssert` for [#INT]
  Array2DAssert<?, ?> assertThat(Object actual) {
    return switch (this) {
    case BOOLEAN -> Assertions.assertThat((boolean[][]) actual);
    case BYTE -> Assertions.assertThat((byte[][]) actual);
    case CHAR -> Assertions.assertThat((char[][]) actual);
    case DOUBLE -> Assertions.assertThat((double[][]) actual);
    case FLOAT -> Assertions.assertThat((float[][]) actual);
    case INT -> Assertions.assertThat((int[][]) actual);
    case LONG -> Assertions.assertThat((long[][]) actual);
    case OBJECT -> Assertions.assertThat((String[][]) actual);
    case SHORT -> Assertions.assertThat((short[][]) actual);
    };
  }

  /// Creates an empty two-dimensional array of this type, i.e. without any rows.
  ///
  /// For example, `INT.empty()` returns `new int[][] {}`.
  ///
  /// @return the new empty two-dimensional array
  Object empty() {
    return Array.newInstance(elementType.arrayType(), 0);
  }

  /// Creates a two-dimensional array of this type with one row per given size, every element being a sample value.
  ///
  /// For example, `INT.withRowSizes(2, 0)` returns `{ { 1, 1 }, {} }`.
  ///
  /// @param rowSizes the size of each row
  /// @return the new two-dimensional array
  Object withRowSizes(int... rowSizes) {
    Object array = Array.newInstance(elementType.arrayType(), rowSizes.length);
    for (int i = 0; i < rowSizes.length; i++) {
      Object row = Array.newInstance(elementType, rowSizes[i]);
      for (int j = 0; j < rowSizes[i]; j++) {
        Array.set(row, j, element);
      }
      Array.set(array, i, row);
    }
    return array;
  }

  /// Returns the `(type, array)` arguments for every type and every given row sizes.
  ///
  /// The arguments are grouped by type, in the declaration order of the constants, each type getting one array per given row
  /// sizes.
  ///
  /// Example:
  /// ```java
  /// everyTypeWithRowSizes(new int[] { 3, 3, 3 }, new int[] { 1, 1, 2 }, new int[] { 2, 1, 3 });
  /// // returns these (type, array) arguments:
  /// // (BOOLEAN, new boolean[][] { { true, true, true }, { true, true, true }, { true, true, true } })
  /// // (BOOLEAN, new boolean[][] { { true }, { true }, { true, true } })
  /// // (BOOLEAN, new boolean[][] { { true, true }, { true }, { true, true, true } })
  /// // ...
  /// // (INT, new int[][] { { 1, 1, 1 }, { 1, 1, 1 }, { 1, 1, 1 } })
  /// // (INT, new int[][] { { 1 }, { 1 }, { 1, 1 } })
  /// // (INT, new int[][] { { 1, 1 }, { 1 }, { 1, 1, 1 } })
  /// // ...
  /// // (SHORT, new short[][] { { 1, 1 }, { 1 }, { 1, 1, 1 } })
  /// ```
  ///
  /// @param rowSizes the row sizes of each array to create, see [#withRowSizes(int...)]
  /// @return the arguments for a parameterized test taking an [Array2DType] and an array of that type
  static Stream<Arguments> everyTypeWithRowSizes(int[]... rowSizes) {
    return Stream.of(values()).flatMap(type -> Stream.of(rowSizes).map(sizes -> arguments(type, type.withRowSizes(sizes))));
  }

  /// @param array a two-dimensional array
  /// @param index the index of the row to return
  /// @return the row at the given index
  static Object row(Object array, int index) {
    return Array.get(array, index);
  }

  @Override
  public String toString() {
    return elementType.getSimpleName() + "[][]";
  }

}
