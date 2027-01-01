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
package org.assertj.core.api;

import static org.assertj.core.error.ShouldHaveSameSizeAs.shouldHaveSameSizeAs;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.error.SubarraysShouldHaveSameSize.subarraysShouldHaveSameSize;
import static org.assertj.core.error.array2d.Array2dElementShouldBeDeepEqual.elementShouldBeEqual;

import org.assertj.core.data.Index;
import org.assertj.core.error.AssertionErrorCreator;

/// Assertion methods for arrays of `short`s.
///
/// To create an instance of this class, invoke [Assertions#assertThat(short\[\]\[\])].
///
/// @author Maciej Wajcht
/// @since 3.17.0
public class Short2DArrayAssert extends Abstract2DArrayAssert<Short2DArrayAssert, short[][], Short> {

  private final AssertionErrorCreator assertionErrorCreator = AssertionErrorCreator.instance();

  /**
   * Creates a new two-dimensional short array assertion.
   *
   * @param actual the actual array to verify
   */
  public Short2DArrayAssert(short[][] actual) {
    super(actual, Short2DArrayAssert.class);
  }

  /// Verifies that the actual `short[][]` is **deeply** equal to the given one.
  ///
  /// Two arrays are considered deeply equal if both are `null`
  /// or if they refer to arrays that contain the same number of elements and
  /// all corresponding pairs of elements in the two arrays are deeply equal.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new short[][] { { 1, 2 }, { 3, 4 } }).isDeepEqualTo(new short[][] { { 1, 2 }, { 3, 4 } });
  ///
  /// // assertions will fail
  /// assertThat(new short[][] { { 1, 2 }, { 3, 4 } }).isDeepEqualTo(new short[][] { { 1, 2 }, { 9, 10 } });
  /// assertThat(new short[][] { { 1, 2 }, { 3, 4 } }).isDeepEqualTo(new short[][] { { 1, 2, 3 }, { 4 } });
  /// ```
  ///
  /// @param expected the given value to compare the actual `short[][]` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `short[][]` is not deeply equal to the given one.
  @Override
  public Short2DArrayAssert isDeepEqualTo(short[][] expected) {
    return executeAssertion(() -> {
      if (actual == expected) return;
      isNotNull();
      if (expected.length != actual.length) {
        throw assertionErrorCreator.assertionError(info,
                                                   shouldHaveSameSizeAs(actual, expected, actual.length, expected.length));
      }
      for (int i = 0; i < actual.length; i++) {
        short[] actualSubArray = actual[i];
        short[] expectedSubArray = expected[i];

        if (actualSubArray == expectedSubArray) continue;
        if (actualSubArray == null) throw assertionErrorCreator.assertionError(info, shouldNotBeNull("actual[" + i + "]"));
        if (expectedSubArray.length != actualSubArray.length) {
          throw assertionErrorCreator.assertionError(info,
                                                     subarraysShouldHaveSameSize(actual, expected, actualSubArray,
                                                                                 actualSubArray.length,
                                                                                 expectedSubArray, expectedSubArray.length, i),
                                                     info.representation().toStringOf(actual),
                                                     info.representation().toStringOf(expected));
        }
        for (int j = 0; j < actualSubArray.length; j++) {
          if (actualSubArray[j] != expectedSubArray[j]) {
            throw assertionErrorCreator.assertionError(info, elementShouldBeEqual(actualSubArray[j], expectedSubArray[j], i, j),
                                                       info.representation().toStringOf(actual),
                                                       info.representation().toStringOf(expected));
          }
        }
      }
    });
  }

  /// Verifies that the actual `short[][]` is equal to the given one.
  ///
  /// **WARNING!** This method will use `equals` to compare (it will compare arrays references only).
  /// Unless you specify a comparator with [#usingComparator(java.util.Comparator)], it is advised to use
  /// [#isDeepEqualTo(short\[\]\[\])] instead.
  ///
  /// Example:
  /// ```java
  /// short[][] array = { { 1, 2 }, { 3, 4 } };
  ///
  /// // assertion will pass
  /// assertThat(array).isEqualTo(array);
  ///
  /// // assertion will fail as isEqualTo calls equals which compares arrays references only.
  /// assertThat(array).isEqualTo(new short[][] { { 1, 2 }, { 3, 4 } });
  /// ```
  ///
  /// @param expected the given value to compare the actual `short[][]` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `short[][]` is not equal to the given one.
  @Override
  public Short2DArrayAssert isEqualTo(Object expected) {
    return super.isEqualTo(expected);
  }

  /// Verifies that the actual `short[][]` is `null` or empty, empty means the array has no elements,
  /// said otherwise it can have any number of rows but all rows must be empty.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// short[][] array = null;
  /// assertThat(array).isNullOrEmpty();
  /// assertThat(new short[][] {}).isNullOrEmpty();
  /// assertThat(new short[][] { {} }).isNullOrEmpty();
  /// // this is considered empty as there are no elements in the 2d array which is comprised of 3 empty rows.
  /// assertThat(new short[][] { {}, {}, {} }).isNullOrEmpty();
  ///
  /// // assertion will fail
  /// assertThat(new short[][] { { 1 }, { 2 } }).isNullOrEmpty();
  /// ```
  ///
  /// @throws AssertionError if the actual `short[][]` is not `null` or not empty.
  @Override
  public void isNullOrEmpty() {
    executeAssertion(() -> assertNullOrEmpty());
  }

  /// Verifies that the actual `short[][]` is empty, empty means the array has no elements,
  /// said otherwise it can have any number of rows but all rows must be empty.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new short[][] { {} }).isEmpty();
  /// assertThat(new short[][] { {} }).isNullOrEmpty();
  /// // this is considered empty as there are no elements in the 2d array which is comprised of 3 empty rows.
  /// assertThat(new short[][] { {}, {}, {} }).isNullOrEmpty();
  ///
  /// // assertions will fail
  /// assertThat(new short[][] { { 1 }, { 2 } }).isEmpty();
  /// short[][] array = null;
  /// assertThat(array).isEmpty();
  /// ```
  ///
  /// @throws AssertionError if the actual `short[][]` is not empty.
  @Override
  public void isEmpty() {
    executeAssertion(() -> assertEmpty());
  }

  /// Verifies that the actual `short[][]` is not empty, not empty means the array has at least one element.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new short[][] { { 1 }, { 2 } }).isNotEmpty();
  /// assertThat(new short[][] { {}, { 2 } }).isNotEmpty();
  ///
  /// // assertions will fail
  /// assertThat(new short[][] {}).isNotEmpty();
  /// assertThat(new short[][] { {} }).isNotEmpty();
  /// // this is considered empty as there are no elements in the 2d array which is comprised of 3 empty rows.
  /// assertThat(new short[][] { {}, {}, {} }).isNotEmpty();
  /// short[][] array = null;
  /// assertThat(array).isNotEmpty();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `short[][]` is empty or null.
  @Override
  public Short2DArrayAssert isNotEmpty() {
    return executeAssertion(() -> assertNotEmpty());
  }

  /// Verifies that the actual 2D array has the given dimensions.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new short[][] { { 1, 2, 3 }, { 4, 5, 6 } }).hasDimensions(2, 3);
  ///
  /// // assertions will fail
  /// assertThat(new short[][] {}).hasSize(1, 1);
  /// assertThat(new short[][] { { 1, 2, 3 }, { 4, 5, 6 } }).hasDimensions(3, 2);
  /// assertThat(new short[][] { { 1, 2, 3 }, { 4, 5, 6, 7 } }).hasDimensions(2, 3);
  /// ```
  ///
  /// @param expectedFirstDimension the expected number of values in first dimension of the actual `short[][]`.
  /// @param expectedSecondDimension the expected number of values in second dimension of the actual `short[][]`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `short[][]`'s dimensions are not equal to the given ones.
  @Override
  public Short2DArrayAssert hasDimensions(int expectedFirstDimension, int expectedSecondDimension) {
    return executeAssertion(() -> assertHasDimensions(expectedFirstDimension,
                                                      expectedSecondDimension));
  }

  /// Verifies that the actual two-dimensional array has the given number of rows.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new short[][] { { 1, 2, 3 }, { 4, 5, 6 } }).hasNumberOfRows(2);
  /// assertThat(new short[][] { { 1 }, { 1, 2 }, { 1, 2, 3 } }).hasNumberOfRows(3);
  ///
  /// // assertions will fail
  /// assertThat(new short[][] {}).hasNumberOfRows(1);
  /// assertThat(new short[][] { { 1, 2, 3 }, { 4, 5, 6 } }).hasNumberOfRows(3);
  /// assertThat(new short[][] { { 1, 2, 3 }, { 4, 5, 6, 7 } }).hasNumberOfRows(1);
  /// ```
  ///
  /// @param expected the expected number of rows of the two-dimensional array.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual number of rows are not equal to the given one.
  @Override
  public Short2DArrayAssert hasNumberOfRows(int expected) {
    return executeAssertion(() -> assertNumberOfRows(expected));
  }

  /// Verifies that the actual `short[][]` has the same dimensions as the given array.
  ///
  /// Parameter is declared as Object to accept both Object and primitive arrays.
  /// Example:
  /// ```java
  /// short[][] shortArray = { { 1, 2, 3 }, { 4, 5, 6 } };
  /// char[][] charArray = { { 'a', 'b', 'c' }, { 'd', 'e', 'f' } };
  ///
  /// // assertion will pass
  /// assertThat(shortArray).hasSameDimensionsAs(charArray);
  ///
  /// // assertions will fail
  /// assertThat(shortArray).hasSameDimensionsAs(new char[][] { { 'a', 'b' }, { 'c', 'd' }, { 'e', 'f' } });
  /// assertThat(shortArray).hasSameDimensionsAs(new char[][] { { 'a', 'b' }, { 'c', 'd', 'e' } });
  /// assertThat(shortArray).hasSameDimensionsAs(new char[][] { { 'a', 'b', 'c' }, { 'd', 'e' } });
  /// ```
  ///
  /// @param array the array to compare dimensions with actual `short[][]`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `short[][]` is `null`.
  /// @throws AssertionError if the array parameter is `null` or is not a true array.
  /// @throws AssertionError if actual `short[][]` and given array don't have the same dimensions.
  @Override
  public Short2DArrayAssert hasSameDimensionsAs(Object array) {
    return executeAssertion(() -> assertHasSameDimensionsAs(array));
  }

  /// Verifies that the actual `short[][]` contains the given short[] at the given index.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new short[][] { { 1, 2 }, { 3, 4 }, { 5, 6 } }).contains(new short[] { 3, 4 }, atIndex(1));
  ///
  /// // assertions will fail
  /// assertThat(new short[][] { { 1, 2 }, { 3, 4 }, { 5, 6 } }).contains(new short[] { 3, 4 }, atIndex(0));
  /// assertThat(new short[][] { { 1, 2 }, { 3, 4 }, { 5, 6 } }).contains(new short[] { 7, 8 }, atIndex(2));
  /// ```
  ///
  /// @param value the value to look for.
  /// @param index the index where the value should be stored in the actual `short[][]`.
  /// @return myself assertion object.
  /// @throws AssertionError if the actual `short[][]` is `null` or empty.
  /// @throws NullPointerException if the given `Index` is `null`.
  /// @throws IndexOutOfBoundsException if the value of the given `Index` is equal to or greater than the size of
  ///           the actual `short[][]`.
  /// @throws AssertionError if the actual `short[][]` does not contain the given value at the given index.
  public Short2DArrayAssert contains(short[] value, Index index) {
    return executeAssertion(() -> assertContains(value, index));
  }

  /// Verifies that the actual `short[][]` contains the given short[] at the given index.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new short[][] { { 1, 2 }, { 3, 4 }, { 5, 6 } }).doesNotContain(new short[] { 3, 4 }, atIndex(0));
  /// assertThat(new short[][] { { 1, 2 }, { 3, 4 }, { 5, 6 } }).doesNotContain(new short[] { 7, 8 }, atIndex(2));
  ///
  /// // assertion will fail
  /// assertThat(new short[][] { { 1, 2 }, { 3, 4 }, { 5, 6 } }).doesNotContain(new short[] { 3, 4 }, atIndex(1));
  /// ```
  ///
  /// @param value the value to look for.
  /// @param index the index where the value should be stored in the actual `short[][]`.
  /// @return myself assertion object.
  /// @throws AssertionError if the actual `short[][]` is `null` or empty.
  /// @throws NullPointerException if the given `Index` is `null`.
  /// @throws IndexOutOfBoundsException if the value of the given `Index` is equal to or greater than the size of
  ///           the actual `short[][]`.
  /// @throws AssertionError if the actual `short[][]` does not contain the given value at the given index.
  public Short2DArrayAssert contains(int[] value, Index index) {
    return executeAssertion(() -> assertContains(toShort(value), index));
  }

  /// Verifies that the actual `short[][]` does not contain the given short[] at the given index.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new short[] { 1, 2, 3 }).doesNotContain((short) 1, atIndex(1));
  /// assertThat(new short[] { 1, 2, 3 }).doesNotContain((short) 2, atIndex(0));
  ///
  /// // assertions will fail
  /// assertThat(new short[] { 1, 2, 3 }).doesNotContain((short) 1, atIndex(0));
  /// assertThat(new short[] { 1, 2, 3 }).doesNotContain((short) 2, atIndex(1));
  /// ```
  ///
  /// @param value the value to look for.
  /// @param index the index where the value should be stored in the actual `short[][]`.
  /// @return myself assertion object.
  /// @throws AssertionError if the actual `short[][]` is `null`.
  /// @throws NullPointerException if the given `Index` is `null`.
  /// @throws AssertionError if the actual `short[][]` contains the given value at the given index.
  public Short2DArrayAssert doesNotContain(short[] value, Index index) {
    return executeAssertion(() -> assertDoesNotContain(value, index));
  }

  /// Verifies that the actual `short[][]` does not contain the given short[] at the given index.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new short[] { 1, 2, 3 }).doesNotContain(1, atIndex(1));
  /// assertThat(new short[] { 1, 2, 3 }).doesNotContain(2, atIndex(0));
  ///
  /// // assertions will fail
  /// assertThat(new short[] { 1, 2, 3 }).doesNotContain(1, atIndex(0));
  /// assertThat(new short[] { 1, 2, 3 }).doesNotContain(2, atIndex(1));
  /// ```
  ///
  /// @param value the value to look for.
  /// @param index the index where the value should be stored in the actual `short[][]`.
  /// @return myself assertion object.
  /// @throws AssertionError if the actual `short[][]` is `null`.
  /// @throws NullPointerException if the given `Index` is `null`.
  /// @throws AssertionError if the actual `short[][]` contains the given value at the given index.
  public Short2DArrayAssert doesNotContain(int[] value, Index index) {
    return executeAssertion(() -> assertDoesNotContain(toShort(value), index));
  }

  private static short[] toShort(int[] value) {
    short[] shortArray = new short[value.length];
    for (int i = 0; i < value.length; i++) {
      shortArray[i] = (short) value[i];
    }
    return shortArray;
  }
}
