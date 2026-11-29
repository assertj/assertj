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
import java.util.Arrays;
import java.util.Comparator;
import java.util.function.IntFunction;
import java.util.stream.Stream;

import org.assertj.core.api.AbstractBooleanArrayAssert;
import org.assertj.core.api.AbstractByteArrayAssert;
import org.assertj.core.api.AbstractCharArrayAssert;
import org.assertj.core.api.AbstractDoubleArrayAssert;
import org.assertj.core.api.AbstractFloatArrayAssert;
import org.assertj.core.api.AbstractIntArrayAssert;
import org.assertj.core.api.AbstractLongArrayAssert;
import org.assertj.core.api.AbstractObjectArrayAssert;
import org.assertj.core.api.AbstractShortArrayAssert;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.EnumerableAssert;
import org.assertj.core.data.Index;
import org.assertj.tests.core.testkit.AbsValueComparator;
import org.assertj.tests.core.testkit.CaseInsensitiveCharacterComparator;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;

/// The one-dimensional array types supported by `assertThat`, used to run the array assertion tests against each of them.
enum ArrayType {

  /// `boolean[]`, whose elements are `false` for id `0` and `true` otherwise, without element comparator
  BOOLEAN(boolean.class, id -> id != 0, null, null),
  /// `byte[]`
  BYTE(byte.class, id -> (byte) id, id -> (byte) -id, new AbsValueComparator<Byte>()),
  /// `char[]`, whose elements are lower case letters, compared case-insensitively
  CHAR(char.class, id -> (char) ('a' + id), id -> (char) ('A' + id), CaseInsensitiveCharacterComparator.INSTANCE),
  /// `double[]`
  DOUBLE(double.class, id -> (double) id, id -> (double) -id, new AbsValueComparator<Double>()),
  /// `float[]`
  FLOAT(float.class, id -> (float) id, id -> (float) -id, new AbsValueComparator<Float>()),
  /// `int[]`
  INT(int.class, id -> id, id -> -id, new AbsValueComparator<Integer>()),
  /// `long[]`
  LONG(long.class, id -> (long) id, id -> (long) -id, new AbsValueComparator<Long>()),
  /// `Object[]`, tested with `String[]` whose elements are lower case strings, compared case-insensitively
  OBJECT(String.class, id -> "s" + id, id -> "S" + id, CaseInsensitiveStringComparator.INSTANCE),
  /// `short[]`
  SHORT(short.class, id -> (short) id, id -> (short) -id, new AbsValueComparator<Short>());

  private final Class<?> elementType;
  private final IntFunction<Object> element;
  private final IntFunction<Object> equivalent;
  private final Comparator<?> elementComparator;

  /// Numeric elements are compared by absolute value, so that the equivalent of an element is its opposite.
  ///
  /// @param elementType the type of the array elements
  /// @param element creates the element with the given id, two different ids giving two different elements
  /// @param equivalent creates an element different from the one with the given id, but equal to it according to the
  ///          element comparator
  /// @param elementComparator the element comparator to test `usingElementComparator` with
  ArrayType(Class<?> elementType, IntFunction<Object> element, IntFunction<Object> equivalent,
            Comparator<?> elementComparator) {
    this.elementType = elementType;
    this.element = element;
    this.equivalent = equivalent;
    this.elementComparator = elementComparator;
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

  /// Returns the assertion for the given array using this type's element comparator, see [#elementComparator()].
  ///
  /// Not supported for [#BOOLEAN], which has no element comparator.
  ///
  /// @param actual the array to assert on, which must be of this type or `null`
  /// @return the type-specific assertion using this type's element comparator
  @SuppressWarnings({ "unchecked", "rawtypes" })
  EnumerableAssert<?, ?> assertThatUsingElementComparator(Object actual) {
    return ((EnumerableAssert) assertThat(actual)).usingElementComparator((Comparator) elementComparator);
  }

  /// Returns the element comparator to test `usingElementComparator` with: absolute value for numbers, case-insensitive for
  /// `char` and `String`, none for [#BOOLEAN].
  ///
  /// @return this type's element comparator, `null` for [#BOOLEAN]
  Comparator<?> elementComparator() {
    return elementComparator;
  }

  /// Returns the element with the given id, two different ids giving two different elements (except for [#BOOLEAN]).
  ///
  /// For example, `INT.element(2)` returns `2` and `CHAR.element(2)` returns `'c'`.
  ///
  /// @param id the id of the element
  /// @return the element with the given id
  Object element(int id) {
    return element.apply(id);
  }

  /// Returns an element different from the one with the given id, but equal to it according to [#elementComparator()].
  ///
  /// For example, `INT.equivalent(2)` returns `-2` and `CHAR.equivalent(2)` returns `'C'`.
  ///
  /// @param id the id of the element
  /// @return the equivalent of the element with the given id
  Object equivalent(int id) {
    return equivalent.apply(id);
  }

  /// Creates an array of this type with the elements of the given ids, see [#element(int)].
  ///
  /// For example:
  /// - `INT.array(1, 2)` returns `new int[] { 1, 2 }`
  /// - `CHAR.array(1, 2)` returns `new char[] { 'b', 'c' }`
  /// - `OBJECT.array(1, 2)` returns `new String[] { "s1", "s2" }`
  ///
  /// @param ids the ids of the elements
  /// @return the new array
  Object array(int... ids) {
    return arrayOf(element, ids);
  }

  /// Creates an array of this type with the equivalents of the elements of the given ids, see [#equivalent(int)].
  ///
  /// For example, `INT.equivalentArray(1, 2)` returns `{ -1, -2 }` and `CHAR.equivalentArray(1, 2)` returns `{ 'B', 'C' }`.
  ///
  /// @param ids the ids of the elements
  /// @return the new array
  Object equivalentArray(int... ids) {
    return arrayOf(equivalent, ids);
  }

  private Object arrayOf(IntFunction<Object> elementFactory, int... ids) {
    Object array = Array.newInstance(elementType, ids.length);
    for (int i = 0; i < ids.length; i++) {
      Array.set(array, i, elementFactory.apply(ids[i]));
    }
    return array;
  }

  /// Concatenates the given arrays of the same type, e.g. to mix elements and their equivalents.
  ///
  /// For example, `concat(INT.array(1, 2), INT.equivalentArray(2))` returns `{ 1, 2, -2 }`.
  ///
  /// @param arrays the arrays to concatenate, all of the same type
  /// @return a new array with the elements of the given arrays, in order
  static Object concat(Object... arrays) {
    int length = Stream.of(arrays).mapToInt(Array::getLength).sum();
    Object result = Array.newInstance(arrays[0].getClass().getComponentType(), length);
    int position = 0;
    for (Object array : arrays) {
      int arrayLength = Array.getLength(array);
      System.arraycopy(array, 0, result, position, arrayLength);
      position += arrayLength;
    }
    return result;
  }

  /// Creates an empty array of this type.
  ///
  /// For example, `INT.emptyArray()` returns `new int[] {}`.
  ///
  /// @return the new empty array
  Object emptyArray() {
    return withSize(0);
  }

  /// Creates an array of this type with the given size, every element being the same sample value.
  ///
  /// For example, `INT.withSize(2)` returns `{ 1, 1 }`.
  ///
  /// @param size the size of the array
  /// @return the new array
  Object withSize(int size) {
    int[] ids = new int[size];
    Arrays.fill(ids, 1);
    return array(ids);
  }

  // Dispatch of the assertions taking elements, which are declared by each array assertion type rather than by a common
  // interface.

  /// Calls the `contains(values)` assertion specific to this type on the given assertion, e.g.
  /// [org.assertj.core.api.AbstractIntArrayAssert#contains(int...)] for [#INT].
  ///
  /// @param assertion an assertion created by [#assertThat(Object)] or [#assertThatUsingElementComparator(Object)]
  /// @param values the values to pass, an array of this type or `null`
  @SuppressWarnings("unchecked")
  void contains(EnumerableAssert<?, ?> assertion, Object values) {
    switch (this) {
    case BOOLEAN -> ((AbstractBooleanArrayAssert<?>) assertion).contains((boolean[]) values);
    case BYTE -> ((AbstractByteArrayAssert<?>) assertion).contains((byte[]) values);
    case CHAR -> ((AbstractCharArrayAssert<?>) assertion).contains((char[]) values);
    case DOUBLE -> ((AbstractDoubleArrayAssert<?>) assertion).contains((double[]) values);
    case FLOAT -> ((AbstractFloatArrayAssert<?>) assertion).contains((float[]) values);
    case INT -> ((AbstractIntArrayAssert<?>) assertion).contains((int[]) values);
    case LONG -> ((AbstractLongArrayAssert<?>) assertion).contains((long[]) values);
    case OBJECT -> ((AbstractObjectArrayAssert<?, String>) assertion).contains((String[]) values);
    case SHORT -> ((AbstractShortArrayAssert<?>) assertion).contains((short[]) values);
    }
  }

  /// Calls the `containsOnly(values)` assertion specific to this type on the given assertion, e.g.
  /// [org.assertj.core.api.AbstractIntArrayAssert#containsOnly(int...)] for [#INT].
  ///
  /// @param assertion an assertion created by [#assertThat(Object)] or [#assertThatUsingElementComparator(Object)]
  /// @param values the values to pass, an array of this type or `null`
  @SuppressWarnings("unchecked")
  void containsOnly(EnumerableAssert<?, ?> assertion, Object values) {
    switch (this) {
    case BOOLEAN -> ((AbstractBooleanArrayAssert<?>) assertion).containsOnly((boolean[]) values);
    case BYTE -> ((AbstractByteArrayAssert<?>) assertion).containsOnly((byte[]) values);
    case CHAR -> ((AbstractCharArrayAssert<?>) assertion).containsOnly((char[]) values);
    case DOUBLE -> ((AbstractDoubleArrayAssert<?>) assertion).containsOnly((double[]) values);
    case FLOAT -> ((AbstractFloatArrayAssert<?>) assertion).containsOnly((float[]) values);
    case INT -> ((AbstractIntArrayAssert<?>) assertion).containsOnly((int[]) values);
    case LONG -> ((AbstractLongArrayAssert<?>) assertion).containsOnly((long[]) values);
    case OBJECT -> ((AbstractObjectArrayAssert<?, String>) assertion).containsOnly((String[]) values);
    case SHORT -> ((AbstractShortArrayAssert<?>) assertion).containsOnly((short[]) values);
    }
  }

  /// Calls the `containsOnlyOnce(values)` assertion specific to this type on the given assertion, e.g.
  /// [org.assertj.core.api.AbstractIntArrayAssert#containsOnlyOnce(int...)] for [#INT].
  ///
  /// @param assertion an assertion created by [#assertThat(Object)] or [#assertThatUsingElementComparator(Object)]
  /// @param values the values to pass, an array of this type or `null`
  @SuppressWarnings("unchecked")
  void containsOnlyOnce(EnumerableAssert<?, ?> assertion, Object values) {
    switch (this) {
    case BOOLEAN -> ((AbstractBooleanArrayAssert<?>) assertion).containsOnlyOnce((boolean[]) values);
    case BYTE -> ((AbstractByteArrayAssert<?>) assertion).containsOnlyOnce((byte[]) values);
    case CHAR -> ((AbstractCharArrayAssert<?>) assertion).containsOnlyOnce((char[]) values);
    case DOUBLE -> ((AbstractDoubleArrayAssert<?>) assertion).containsOnlyOnce((double[]) values);
    case FLOAT -> ((AbstractFloatArrayAssert<?>) assertion).containsOnlyOnce((float[]) values);
    case INT -> ((AbstractIntArrayAssert<?>) assertion).containsOnlyOnce((int[]) values);
    case LONG -> ((AbstractLongArrayAssert<?>) assertion).containsOnlyOnce((long[]) values);
    case OBJECT -> ((AbstractObjectArrayAssert<?, String>) assertion).containsOnlyOnce((String[]) values);
    case SHORT -> ((AbstractShortArrayAssert<?>) assertion).containsOnlyOnce((short[]) values);
    }
  }

  /// Calls the `containsExactly(values)` assertion specific to this type on the given assertion, e.g.
  /// [org.assertj.core.api.AbstractIntArrayAssert#containsExactly(int...)] for [#INT].
  ///
  /// @param assertion an assertion created by [#assertThat(Object)] or [#assertThatUsingElementComparator(Object)]
  /// @param values the values to pass, an array of this type or `null`
  @SuppressWarnings("unchecked")
  void containsExactly(EnumerableAssert<?, ?> assertion, Object values) {
    switch (this) {
    case BOOLEAN -> ((AbstractBooleanArrayAssert<?>) assertion).containsExactly((boolean[]) values);
    case BYTE -> ((AbstractByteArrayAssert<?>) assertion).containsExactly((byte[]) values);
    case CHAR -> ((AbstractCharArrayAssert<?>) assertion).containsExactly((char[]) values);
    case DOUBLE -> ((AbstractDoubleArrayAssert<?>) assertion).containsExactly((double[]) values);
    case FLOAT -> ((AbstractFloatArrayAssert<?>) assertion).containsExactly((float[]) values);
    case INT -> ((AbstractIntArrayAssert<?>) assertion).containsExactly((int[]) values);
    case LONG -> ((AbstractLongArrayAssert<?>) assertion).containsExactly((long[]) values);
    case OBJECT -> ((AbstractObjectArrayAssert<?, String>) assertion).containsExactly((String[]) values);
    case SHORT -> ((AbstractShortArrayAssert<?>) assertion).containsExactly((short[]) values);
    }
  }

  /// Calls the `containsExactlyInAnyOrder(values)` assertion specific to this type on the given assertion, e.g.
  /// [org.assertj.core.api.AbstractIntArrayAssert#containsExactlyInAnyOrder(int...)] for [#INT].
  ///
  /// @param assertion an assertion created by [#assertThat(Object)] or [#assertThatUsingElementComparator(Object)]
  /// @param values the values to pass, an array of this type or `null`
  @SuppressWarnings("unchecked")
  void containsExactlyInAnyOrder(EnumerableAssert<?, ?> assertion, Object values) {
    switch (this) {
    case BOOLEAN -> ((AbstractBooleanArrayAssert<?>) assertion).containsExactlyInAnyOrder((boolean[]) values);
    case BYTE -> ((AbstractByteArrayAssert<?>) assertion).containsExactlyInAnyOrder((byte[]) values);
    case CHAR -> ((AbstractCharArrayAssert<?>) assertion).containsExactlyInAnyOrder((char[]) values);
    case DOUBLE -> ((AbstractDoubleArrayAssert<?>) assertion).containsExactlyInAnyOrder((double[]) values);
    case FLOAT -> ((AbstractFloatArrayAssert<?>) assertion).containsExactlyInAnyOrder((float[]) values);
    case INT -> ((AbstractIntArrayAssert<?>) assertion).containsExactlyInAnyOrder((int[]) values);
    case LONG -> ((AbstractLongArrayAssert<?>) assertion).containsExactlyInAnyOrder((long[]) values);
    case OBJECT -> ((AbstractObjectArrayAssert<?, String>) assertion).containsExactlyInAnyOrder((String[]) values);
    case SHORT -> ((AbstractShortArrayAssert<?>) assertion).containsExactlyInAnyOrder((short[]) values);
    }
  }

  /// Calls the `containsAnyOf(values)` assertion specific to this type on the given assertion, e.g.
  /// [org.assertj.core.api.AbstractIntArrayAssert#containsAnyOf(int...)] for [#INT].
  ///
  /// @param assertion an assertion created by [#assertThat(Object)] or [#assertThatUsingElementComparator(Object)]
  /// @param values the values to pass, an array of this type or `null`
  @SuppressWarnings("unchecked")
  void containsAnyOf(EnumerableAssert<?, ?> assertion, Object values) {
    switch (this) {
    case BOOLEAN -> ((AbstractBooleanArrayAssert<?>) assertion).containsAnyOf((boolean[]) values);
    case BYTE -> ((AbstractByteArrayAssert<?>) assertion).containsAnyOf((byte[]) values);
    case CHAR -> ((AbstractCharArrayAssert<?>) assertion).containsAnyOf((char[]) values);
    case DOUBLE -> ((AbstractDoubleArrayAssert<?>) assertion).containsAnyOf((double[]) values);
    case FLOAT -> ((AbstractFloatArrayAssert<?>) assertion).containsAnyOf((float[]) values);
    case INT -> ((AbstractIntArrayAssert<?>) assertion).containsAnyOf((int[]) values);
    case LONG -> ((AbstractLongArrayAssert<?>) assertion).containsAnyOf((long[]) values);
    case OBJECT -> ((AbstractObjectArrayAssert<?, String>) assertion).containsAnyOf((String[]) values);
    case SHORT -> ((AbstractShortArrayAssert<?>) assertion).containsAnyOf((short[]) values);
    }
  }

  /// Calls the `containsSequence(values)` assertion specific to this type on the given assertion, e.g.
  /// [org.assertj.core.api.AbstractIntArrayAssert#containsSequence(int...)] for [#INT].
  ///
  /// @param assertion an assertion created by [#assertThat(Object)] or [#assertThatUsingElementComparator(Object)]
  /// @param values the values to pass, an array of this type or `null`
  @SuppressWarnings("unchecked")
  void containsSequence(EnumerableAssert<?, ?> assertion, Object values) {
    switch (this) {
    case BOOLEAN -> ((AbstractBooleanArrayAssert<?>) assertion).containsSequence((boolean[]) values);
    case BYTE -> ((AbstractByteArrayAssert<?>) assertion).containsSequence((byte[]) values);
    case CHAR -> ((AbstractCharArrayAssert<?>) assertion).containsSequence((char[]) values);
    case DOUBLE -> ((AbstractDoubleArrayAssert<?>) assertion).containsSequence((double[]) values);
    case FLOAT -> ((AbstractFloatArrayAssert<?>) assertion).containsSequence((float[]) values);
    case INT -> ((AbstractIntArrayAssert<?>) assertion).containsSequence((int[]) values);
    case LONG -> ((AbstractLongArrayAssert<?>) assertion).containsSequence((long[]) values);
    case OBJECT -> ((AbstractObjectArrayAssert<?, String>) assertion).containsSequence((String[]) values);
    case SHORT -> ((AbstractShortArrayAssert<?>) assertion).containsSequence((short[]) values);
    }
  }

  /// Calls the `containsSubsequence(values)` assertion specific to this type on the given assertion, e.g.
  /// [org.assertj.core.api.AbstractIntArrayAssert#containsSubsequence(int...)] for [#INT].
  ///
  /// @param assertion an assertion created by [#assertThat(Object)] or [#assertThatUsingElementComparator(Object)]
  /// @param values the values to pass, an array of this type or `null`
  @SuppressWarnings("unchecked")
  void containsSubsequence(EnumerableAssert<?, ?> assertion, Object values) {
    switch (this) {
    case BOOLEAN -> ((AbstractBooleanArrayAssert<?>) assertion).containsSubsequence((boolean[]) values);
    case BYTE -> ((AbstractByteArrayAssert<?>) assertion).containsSubsequence((byte[]) values);
    case CHAR -> ((AbstractCharArrayAssert<?>) assertion).containsSubsequence((char[]) values);
    case DOUBLE -> ((AbstractDoubleArrayAssert<?>) assertion).containsSubsequence((double[]) values);
    case FLOAT -> ((AbstractFloatArrayAssert<?>) assertion).containsSubsequence((float[]) values);
    case INT -> ((AbstractIntArrayAssert<?>) assertion).containsSubsequence((int[]) values);
    case LONG -> ((AbstractLongArrayAssert<?>) assertion).containsSubsequence((long[]) values);
    case OBJECT -> ((AbstractObjectArrayAssert<?, String>) assertion).containsSubsequence((String[]) values);
    case SHORT -> ((AbstractShortArrayAssert<?>) assertion).containsSubsequence((short[]) values);
    }
  }

  /// Calls the `doesNotContain(values)` assertion specific to this type on the given assertion, e.g.
  /// [org.assertj.core.api.AbstractIntArrayAssert#doesNotContain(int...)] for [#INT].
  ///
  /// @param assertion an assertion created by [#assertThat(Object)] or [#assertThatUsingElementComparator(Object)]
  /// @param values the values to pass, an array of this type or `null`
  @SuppressWarnings("unchecked")
  void doesNotContain(EnumerableAssert<?, ?> assertion, Object values) {
    switch (this) {
    case BOOLEAN -> ((AbstractBooleanArrayAssert<?>) assertion).doesNotContain((boolean[]) values);
    case BYTE -> ((AbstractByteArrayAssert<?>) assertion).doesNotContain((byte[]) values);
    case CHAR -> ((AbstractCharArrayAssert<?>) assertion).doesNotContain((char[]) values);
    case DOUBLE -> ((AbstractDoubleArrayAssert<?>) assertion).doesNotContain((double[]) values);
    case FLOAT -> ((AbstractFloatArrayAssert<?>) assertion).doesNotContain((float[]) values);
    case INT -> ((AbstractIntArrayAssert<?>) assertion).doesNotContain((int[]) values);
    case LONG -> ((AbstractLongArrayAssert<?>) assertion).doesNotContain((long[]) values);
    case OBJECT -> ((AbstractObjectArrayAssert<?, String>) assertion).doesNotContain((String[]) values);
    case SHORT -> ((AbstractShortArrayAssert<?>) assertion).doesNotContain((short[]) values);
    }
  }

  /// Calls the `startsWith(values)` assertion specific to this type on the given assertion, e.g.
  /// [org.assertj.core.api.AbstractIntArrayAssert#startsWith(int...)] for [#INT].
  ///
  /// @param assertion an assertion created by [#assertThat(Object)] or [#assertThatUsingElementComparator(Object)]
  /// @param values the values to pass, an array of this type or `null`
  @SuppressWarnings("unchecked")
  void startsWith(EnumerableAssert<?, ?> assertion, Object values) {
    switch (this) {
    case BOOLEAN -> ((AbstractBooleanArrayAssert<?>) assertion).startsWith((boolean[]) values);
    case BYTE -> ((AbstractByteArrayAssert<?>) assertion).startsWith((byte[]) values);
    case CHAR -> ((AbstractCharArrayAssert<?>) assertion).startsWith((char[]) values);
    case DOUBLE -> ((AbstractDoubleArrayAssert<?>) assertion).startsWith((double[]) values);
    case FLOAT -> ((AbstractFloatArrayAssert<?>) assertion).startsWith((float[]) values);
    case INT -> ((AbstractIntArrayAssert<?>) assertion).startsWith((int[]) values);
    case LONG -> ((AbstractLongArrayAssert<?>) assertion).startsWith((long[]) values);
    case OBJECT -> ((AbstractObjectArrayAssert<?, String>) assertion).startsWith((String[]) values);
    case SHORT -> ((AbstractShortArrayAssert<?>) assertion).startsWith((short[]) values);
    }
  }

  /// Calls the `endsWith(values)` assertion specific to this type on the given assertion, e.g.
  /// [org.assertj.core.api.AbstractIntArrayAssert#endsWith(int...)] for [#INT].
  ///
  /// @param assertion an assertion created by [#assertThat(Object)] or [#assertThatUsingElementComparator(Object)]
  /// @param values the values to pass, an array of this type or `null`
  @SuppressWarnings("unchecked")
  void endsWith(EnumerableAssert<?, ?> assertion, Object values) {
    switch (this) {
    case BOOLEAN -> ((AbstractBooleanArrayAssert<?>) assertion).endsWith((boolean[]) values);
    case BYTE -> ((AbstractByteArrayAssert<?>) assertion).endsWith((byte[]) values);
    case CHAR -> ((AbstractCharArrayAssert<?>) assertion).endsWith((char[]) values);
    case DOUBLE -> ((AbstractDoubleArrayAssert<?>) assertion).endsWith((double[]) values);
    case FLOAT -> ((AbstractFloatArrayAssert<?>) assertion).endsWith((float[]) values);
    case INT -> ((AbstractIntArrayAssert<?>) assertion).endsWith((int[]) values);
    case LONG -> ((AbstractLongArrayAssert<?>) assertion).endsWith((long[]) values);
    case OBJECT -> ((AbstractObjectArrayAssert<?, String>) assertion).endsWith((String[]) values);
    case SHORT -> ((AbstractShortArrayAssert<?>) assertion).endsWith((short[]) values);
    }
  }

  /// Calls the `doesNotHaveDuplicates()` assertion specific to this type on the given assertion, e.g.
  /// [org.assertj.core.api.AbstractIntArrayAssert#doesNotHaveDuplicates()] for [#INT].
  ///
  /// @param assertion an assertion created by [#assertThat(Object)] or [#assertThatUsingElementComparator(Object)]
  @SuppressWarnings("unchecked")
  void doesNotHaveDuplicates(EnumerableAssert<?, ?> assertion) {
    switch (this) {
    case BOOLEAN -> ((AbstractBooleanArrayAssert<?>) assertion).doesNotHaveDuplicates();
    case BYTE -> ((AbstractByteArrayAssert<?>) assertion).doesNotHaveDuplicates();
    case CHAR -> ((AbstractCharArrayAssert<?>) assertion).doesNotHaveDuplicates();
    case DOUBLE -> ((AbstractDoubleArrayAssert<?>) assertion).doesNotHaveDuplicates();
    case FLOAT -> ((AbstractFloatArrayAssert<?>) assertion).doesNotHaveDuplicates();
    case INT -> ((AbstractIntArrayAssert<?>) assertion).doesNotHaveDuplicates();
    case LONG -> ((AbstractLongArrayAssert<?>) assertion).doesNotHaveDuplicates();
    case OBJECT -> ((AbstractObjectArrayAssert<?, String>) assertion).doesNotHaveDuplicates();
    case SHORT -> ((AbstractShortArrayAssert<?>) assertion).doesNotHaveDuplicates();
    }
  }

  /// Calls the `contains(value, index)` assertion specific to this type on the given assertion, e.g.
  /// [org.assertj.core.api.AbstractIntArrayAssert#contains(int, Index)] for [#INT].
  ///
  /// @param assertion an assertion created by [#assertThat(Object)] or [#assertThatUsingElementComparator(Object)]
  /// @param value the value to pass, an element of this type, see [#element(int)]
  /// @param index the index to pass
  @SuppressWarnings("unchecked")
  void containsAtIndex(EnumerableAssert<?, ?> assertion, Object value, Index index) {
    switch (this) {
    case BOOLEAN -> ((AbstractBooleanArrayAssert<?>) assertion).contains((boolean) value, index);
    case BYTE -> ((AbstractByteArrayAssert<?>) assertion).contains((byte) value, index);
    case CHAR -> ((AbstractCharArrayAssert<?>) assertion).contains((char) value, index);
    case DOUBLE -> ((AbstractDoubleArrayAssert<?>) assertion).contains((double) value, index);
    case FLOAT -> ((AbstractFloatArrayAssert<?>) assertion).contains((float) value, index);
    case INT -> ((AbstractIntArrayAssert<?>) assertion).contains((int) value, index);
    case LONG -> ((AbstractLongArrayAssert<?>) assertion).contains((long) value, index);
    case OBJECT -> ((AbstractObjectArrayAssert<?, String>) assertion).contains((String) value, index);
    case SHORT -> ((AbstractShortArrayAssert<?>) assertion).contains((short) value, index);
    }
  }

  /// Calls the `doesNotContain(value, index)` assertion specific to this type on the given assertion, e.g.
  /// [org.assertj.core.api.AbstractIntArrayAssert#doesNotContain(int, Index)] for [#INT].
  ///
  /// @param assertion an assertion created by [#assertThat(Object)] or [#assertThatUsingElementComparator(Object)]
  /// @param value the value to pass, an element of this type, see [#element(int)]
  /// @param index the index to pass
  @SuppressWarnings("unchecked")
  void doesNotContainAtIndex(EnumerableAssert<?, ?> assertion, Object value, Index index) {
    switch (this) {
    case BOOLEAN -> ((AbstractBooleanArrayAssert<?>) assertion).doesNotContain((boolean) value, index);
    case BYTE -> ((AbstractByteArrayAssert<?>) assertion).doesNotContain((byte) value, index);
    case CHAR -> ((AbstractCharArrayAssert<?>) assertion).doesNotContain((char) value, index);
    case DOUBLE -> ((AbstractDoubleArrayAssert<?>) assertion).doesNotContain((double) value, index);
    case FLOAT -> ((AbstractFloatArrayAssert<?>) assertion).doesNotContain((float) value, index);
    case INT -> ((AbstractIntArrayAssert<?>) assertion).doesNotContain((int) value, index);
    case LONG -> ((AbstractLongArrayAssert<?>) assertion).doesNotContain((long) value, index);
    case OBJECT -> ((AbstractObjectArrayAssert<?, String>) assertion).doesNotContain((String) value, index);
    case SHORT -> ((AbstractShortArrayAssert<?>) assertion).doesNotContain((short) value, index);
    }
  }

  /// Returns the types having an element comparator, i.e. every type but [#BOOLEAN], to run the custom comparison strategy
  /// tests against.
  ///
  /// @return the types whose [#elementComparator()] is not `null`
  static Stream<ArrayType> typesWithElementComparator() {
    return Stream.of(values()).filter(type -> type.elementComparator() != null);
  }

  /// Returns the types having more than two distinct values, i.e. every type but [#BOOLEAN], to run the tests needing at least
  /// three distinct values against.
  ///
  /// @return every type but [#BOOLEAN]
  static Stream<ArrayType> typesWithMoreThanTwoValues() {
    return Stream.of(values()).filter(type -> type != BOOLEAN);
  }

  @Override
  public String toString() {
    return elementType.getSimpleName() + "[]";
  }

}
