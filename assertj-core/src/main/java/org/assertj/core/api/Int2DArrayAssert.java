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

/// Assertion methods for two-dimensional arrays of `int`s.
///
/// To create an instance of this class, invoke [Assertions#assertThat(int\[\]\[\])].
///
/// @author Maciej Wajcht
/// @since 3.17.0
public class Int2DArrayAssert extends Abstract2DArrayAssert<Int2DArrayAssert, int[][], Integer> {

  private final AssertionErrorCreator assertionErrorCreator = AssertionErrorCreator.instance();

  /**
   * Creates a new two-dimensional int array assertion.
   *
   * @param actual the actual array to verify
   */
  public Int2DArrayAssert(int[][] actual) {
    super(actual, Int2DArrayAssert.class);
  }

  /// {@inheritDoc}
  @Override
  public Int2DArrayAssert isDeepEqualTo(int[][] expected) {
    return executeAssertion(() -> {
      if (actual == expected) return;
      isNotNull();
      if (expected.length != actual.length) {
        throw assertionErrorCreator.assertionError(info,
                                                   shouldHaveSameSizeAs(actual, expected, actual.length, expected.length));
      }

      for (int i = 0; i < actual.length; i++) {
        int[] actualSubArray = actual[i];
        int[] expectedSubArray = expected[i];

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

  /// Verifies that the actual `int[][]` is equal to the given one.
  ///
  /// **WARNING!** This method will use `equals` to compare (it will compare arrays references only).
  /// Unless you specify a comparator with [#usingComparator(java.util.Comparator)], it is advised to use
  /// [#isDeepEqualTo(int\[\]\[\])] instead.
  ///
  /// Example:
  /// ```java
  /// int[][] array = { { 1, 2 }, { 3, 4 } };
  ///
  /// // assertion will pass
  /// assertThat(array).isEqualTo(array);
  ///
  /// // assertion will fail as isEqualTo calls equals which compares arrays references only.
  /// assertThat(array).isEqualTo(new int[][] { { 1, 2 }, { 3, 4 } });
  /// ```
  ///
  /// @param expected the given value to compare the actual `int[][]` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `int[][]` is not equal to the given one.
  @Override
  public Int2DArrayAssert isEqualTo(Object expected) {
    return super.isEqualTo(expected);
  }

  /// {@inheritDoc}
  @Override
  public void isNullOrEmpty() {
    executeAssertion(() -> assertNullOrEmpty());
  }

  /// {@inheritDoc}
  @Override
  public void isEmpty() {
    executeAssertion(() -> assertEmpty());
  }

  /// {@inheritDoc}
  @Override
  public Int2DArrayAssert isNotEmpty() {
    return executeAssertion(() -> assertNotEmpty());
  }

  /// {@inheritDoc}
  @Override
  public Int2DArrayAssert hasDimensions(int expectedFirstDimension, int expectedSecondDimension) {
    return executeAssertion(() -> assertHasDimensions(expectedFirstDimension,
                                                      expectedSecondDimension));
  }

  /// Verifies that the actual two-dimensional array has the given number of rows.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new int[][] { { 1, 2, 3 }, { 4, 5, 6 } }).hasNumberOfRows(2);
  /// assertThat(new int[][] { { 1 }, { 1, 2 }, { 1, 2, 3 } }).hasNumberOfRows(3);
  ///
  /// // assertions will fail
  /// assertThat(new int[][] {}).hasNumberOfRows(1);
  /// assertThat(new int[][] { { 1, 2, 3 }, { 4, 5, 6 } }).hasNumberOfRows(3);
  /// assertThat(new int[][] { { 1, 2, 3 }, { 4, 5, 6, 7 } }).hasNumberOfRows(1);
  /// ```
  ///
  /// @param expected the expected number of rows of the two-dimensional array.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual number of rows are not equal to the given one.
  @Override
  public Int2DArrayAssert hasNumberOfRows(int expected) {
    return executeAssertion(() -> assertNumberOfRows(expected));
  }

  /// Verifies that the actual `int[][]` has the same dimensions as the given array.
  ///
  /// Parameter is declared as Object to accept both Object and primitive arrays.
  /// Example:
  /// ```java
  /// int[][] intArray = { { 1, 2, 3 }, { 4, 5, 6 } };
  /// char[][] charArray = { { 'a', 'b', 'c' }, { 'd', 'e', 'f' } };
  ///
  /// // assertion will pass
  /// assertThat(intArray).hasSameDimensionsAs(charArray);
  ///
  /// // assertions will fail
  /// assertThat(intArray).hasSameDimensionsAs(new int[][] { { 'a', 'b' }, { 'c', 'd' }, { 'e', 'f' } });
  /// assertThat(intArray).hasSameDimensionsAs(new int[][] { { 'a', 'b' }, { 'c', 'd', 'e' } });
  /// assertThat(intArray).hasSameDimensionsAs(new int[][] { { 'a', 'b', 'c' }, { 'd', 'e' } });
  /// ```
  ///
  /// @param array the array to compare dimensions with actual `int[][]`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `int[][]` is `null`.
  /// @throws AssertionError if the array parameter is `null` or is not a true array.
  /// @throws AssertionError if actual `int[][]` and given array don't have the same dimensions.
  @Override
  public Int2DArrayAssert hasSameDimensionsAs(Object array) {
    return executeAssertion(() -> assertHasSameDimensionsAs(array));
  }

  /// Verifies that the actual array contains the given int[] at the given index.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new int[][] { { 1, 2 }, { 3, 4 }, { 5, 6 } }).contains(new int[] { 3, 4 }, atIndex(1));
  ///
  /// // assertions will fail
  /// assertThat(new int[][] { { 1, 2 }, { 3, 4 }, { 5, 6 } }).contains(new int[] { 3, 4 }, atIndex(0));
  /// assertThat(new int[][] { { 1, 2 }, { 3, 4 }, { 5, 6 } }).contains(new int[] { 7, 8 }, atIndex(2));
  /// ```
  ///
  /// @param value the value to look for.
  /// @param index the index where the value should be stored in the actual array.
  /// @return myself assertion object.
  /// @throws AssertionError if the actual array is `null` or empty.
  /// @throws NullPointerException if the given `Index` is `null`.
  /// @throws IndexOutOfBoundsException if the value of the given `Index` is equal to or greater than the size of
  ///           the actual array.
  /// @throws AssertionError if the actual array does not contain the given value at the given index.
  public Int2DArrayAssert contains(int[] value, Index index) {
    return executeAssertion(() -> assertContains(value, index));
  }

  /// Verifies that the actual array does not contain the given value at the given index.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new int[][] { { 1, 2 }, { 3, 4 }, { 5, 6 } }).doesNotContain(new int[] { 3, 4 }, atIndex(0));
  /// assertThat(new int[][] { { 1, 2 }, { 3, 4 }, { 5, 6 } }).doesNotContain(new int[] { 7, 8 }, atIndex(2));
  ///
  /// // assertion will fail
  /// assertThat(new int[][] { { 1, 2 }, { 3, 4 }, { 5, 6 } }).doesNotContain(new int[] { 3, 4 }, atIndex(1));
  /// ```
  ///
  /// @param value the value to look for.
  /// @param index the index where the value should be stored in the actual array.
  /// @return myself assertion object.
  /// @throws AssertionError if the actual array is `null`.
  /// @throws NullPointerException if the given `Index` is `null`.
  /// @throws AssertionError if the actual array contains the given value at the given index.
  public Int2DArrayAssert doesNotContain(int[] value, Index index) {
    return executeAssertion(() -> assertDoesNotContain(value, index));
  }

}
