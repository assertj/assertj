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

/// Assertion methods for two-dimensional arrays of `boolean`s.
///
/// To create an instance of this class, invoke [Assertions#assertThat(boolean\[\]\[\])].
///
/// @author Maciej Wajcht
/// @since 3.17.0
public class Boolean2DArrayAssert extends Abstract2DArrayAssert<Boolean2DArrayAssert, boolean[][], Boolean> {

  private final AssertionErrorCreator assertionErrorCreator = AssertionErrorCreator.instance();

  /**
   * Creates a new two-dimensional boolean array assertion.
   *
   * @param actual the actual array to verify
   */
  public Boolean2DArrayAssert(boolean[][] actual) {
    super(actual, Boolean2DArrayAssert.class);
  }

  /// Verifies that the actual `boolean[][]` is **deeply** equal to the given one.
  ///
  /// Two arrays are considered deeply equal if both are `null`
  /// or if they refer to arrays that contain the same number of elements and
  /// all corresponding pairs of elements in the two arrays are deeply equal.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new boolean[][] { { true, false }, { false, true } }).isDeepEqualTo(new boolean[][] { { true, false },
  ///     { false, true } });
  ///
  /// // assertions will fail
  /// assertThat(new boolean[][] { { true, false }, { false, true } }).isDeepEqualTo(new boolean[][] { { true, false },
  ///     { true, true } });
  /// assertThat(new boolean[][] { { true, false }, { false, true } }).isDeepEqualTo(new boolean[][] { { true },
  ///     { false, false, true } });
  /// ```
  ///
  /// @param expected the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is not deeply equal to the given one.
  @Override
  public Boolean2DArrayAssert isDeepEqualTo(boolean[][] expected) {
    // boolean[][] actual = new boolean[][] { { true, false }, { false, true } };
    return executeAssertion(() -> {
      if (actual == expected) return;
      isNotNull();
      if (expected.length != actual.length) {
        throw assertionErrorCreator.assertionError(info,
                                                   shouldHaveSameSizeAs(actual, expected, actual.length, expected.length));
      }

      for (int i = 0; i < actual.length; i++) {
        boolean[] actualSubArray = actual[i];
        boolean[] expectedSubArray = expected[i];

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

  /// Verifies that the actual `boolean[][]` is equal to the given one.
  ///
  /// **WARNING!** This method will use `equals` to compare (it will compare arrays references only).
  /// Unless you specify a comparator with [#usingComparator(java.util.Comparator)], it is advised to use
  /// [#isDeepEqualTo(boolean\[\]\[\])] instead.
  ///
  /// Example:
  /// ```java
  /// boolean[][] array = { { true, true }, { false, false } };
  ///
  /// // assertion will pass
  /// assertThat(array).isEqualTo(array);
  ///
  /// // assertion will fail as isEqualTo calls equals which compares arrays references only.
  /// assertThat(array).isEqualTo(new boolean[][] { { true, true }, { false, false } });
  /// ```
  ///
  /// @param expected the given value to compare the actual `boolean[][]` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `boolean[][]` is not equal to the given one.
  @Override
  public Boolean2DArrayAssert isEqualTo(Object expected) {
    return super.isEqualTo(expected);
  }

  /// Verifies that the actual `boolean[][]`is `null` or empty, empty means the array has no elements,
  /// said otherwise it can have any number of rows but all rows must be empty.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// boolean[][] array = null;
  /// assertThat(array).isNullOrEmpty();
  /// assertThat(new boolean[][] {}).isNullOrEmpty();
  /// assertThat(new boolean[][] { {} }).isNullOrEmpty();
  /// // this is considered empty as there are no elements in the 2d array which is comprised of 3 empty rows.
  /// assertThat(new boolean[][] { {}, {}, {} }).isNullOrEmpty();
  ///
  /// // assertion will fail
  /// assertThat(new String[][] { { "a" }, { "b" } }).isNullOrEmpty();
  /// ```
  ///
  /// @throws AssertionError if the actual `boolean[][]`is not `null` or not empty.
  @Override
  public void isNullOrEmpty() {
    executeAssertion(() -> assertNullOrEmpty());
  }

  /// Verifies that the actual `boolean[][]`is empty, empty means the array has no elements,
  /// said otherwise it can have any number of rows but all rows must be empty.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new boolean[][] { {} }).isEmpty();
  /// // this is considered empty as there are no elements in the 2d array which is comprised of 3 empty rows.
  /// assertThat(new boolean[][] { {}, {}, {} }).isEmpty();
  ///
  /// // assertions will fail
  /// assertThat(new boolean[][] { { true }, { false } }).isEmpty();
  /// boolean[][] array = null;
  /// assertThat(array).isEmpty();
  /// ```
  ///
  /// @throws AssertionError if the actual `boolean[][]`is not empty.
  @Override
  public void isEmpty() {
    executeAssertion(() -> assertEmpty());
  }

  /// Verifies that the actual `boolean[][]`is not empty, not empty means the array has at least one element.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new boolean[][] { { true }, { false } }).isNotEmpty();
  /// assertThat(new boolean[][] { {}, { false } }).isNotEmpty();
  ///
  /// // assertions will fail
  /// assertThat(new boolean[][] {}).isNotEmpty();
  /// assertThat(new boolean[][] { {} }).isNotEmpty();
  /// // this is considered empty as there are no elements in the 2d array which is comprised of 3 empty rows.
  /// assertThat(new boolean[][] { {}, {}, {} }).isNotEmpty();
  /// boolean[][] array = null;
  /// assertThat(array).isNotEmpty();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `boolean[][]`is empty or null.
  @Override
  public Boolean2DArrayAssert isNotEmpty() {
    return executeAssertion(() -> assertNotEmpty());
  }

  /// Verifies that the actual 2D array has the given dimensions.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new boolean[][] { { true, true, true }, { false, false, false } }).hasDimensions(2, 3);
  ///
  /// // assertions will fail
  /// assertThat(new boolean[][] {}).hasSize(1, 1);
  /// assertThat(new boolean[][] { { true, true, true }, { false, false, false } }).hasDimensions(3, 2);
  /// assertThat(new boolean[][] { { true, true, true }, { false, false, false, false } }).hasDimensions(2, 3);
  /// ```
  ///
  /// @param expectedFirstDimension the expected number of values in first dimension of the actual array.
  /// @param expectedSecondDimension the expected number of values in second dimension of the actual array.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual array's dimensions are not equal to the given ones.
  @Override
  public Boolean2DArrayAssert hasDimensions(int expectedFirstDimension, int expectedSecondDimension) {
    return executeAssertion(() -> assertHasDimensions(expectedFirstDimension,
                                                      expectedSecondDimension));
  }

  /// Verifies that the actual two-dimensional array has the given number of rows.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new boolean[][] { { true, true, true }, { false, false, false } }).hasNumberOfRows(2);
  /// assertThat(new boolean[][] { { true }, { true, false }, { true, false, false } }).hasNumberOfRows(3);
  ///
  /// // assertions will fail
  /// assertThat(new boolean[][] {}).hasNumberOfRows(1);
  /// assertThat(new boolean[][] { { true, true, true }, { false, false, false } }).hasNumberOfRows(3);
  /// assertThat(new boolean[][] { { true, true, true }, { false, false, false, false } }).hasNumberOfRows(1);
  /// ```
  ///
  /// @param expected the expected number of rows of the two-dimensional array.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual number of rows are not equal to the given one.
  @Override
  public Boolean2DArrayAssert hasNumberOfRows(int expected) {
    return executeAssertion(() -> assertNumberOfRows(expected));
  }

  /// Verifies that the actual `boolean[][]` has the same dimensions as the given array.
  ///
  /// Parameter is declared as Object to accept both Object and primitive arrays.
  /// Example:
  /// ```java
  /// boolean[][] booleanArray = { { true, true, false }, { false, false, true } };
  /// char[][] charArray = { { 'a', 'b', 'c' }, { 'd', 'e', 'f' } };
  ///
  /// // assertion will pass
  /// assertThat(booleanArray).hasSameDimensionsAs(charArray);
  ///
  /// // assertions will fail
  /// assertThat(booleanArray).hasSameDimensionsAs(new char[][] { { 'a', 'b' }, { 'c', 'd' }, { 'e', 'f' } });
  /// assertThat(booleanArray).hasSameDimensionsAs(new char[][] { { 'a', 'b' }, { 'c', 'd', 'e' } });
  /// assertThat(booleanArray).hasSameDimensionsAs(new char[][] { { 'a', 'b', 'c' }, { 'd', 'e' } });
  /// ```
  ///
  /// @param array the array to compare dimensions with actual `boolean[][]`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `boolean[][]` is `null`.
  /// @throws AssertionError if the array parameter is `null` or is not a true array.
  /// @throws AssertionError if actual `boolean[][]` and given array don't have the same dimensions.
  @Override
  public Boolean2DArrayAssert hasSameDimensionsAs(Object array) {
    return executeAssertion(() -> assertHasSameDimensionsAs(array));
  }

  /// Verifies that the actual `boolean[][]`contains the given boolean[] at the given index.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new boolean[][] { { true, false }, { false, true } }).contains(new boolean[] { true, false }, info);
  ///
  /// // assertion will fail
  /// assertThat(new boolean[][] { { true, false }, { false, true } }).contains(new boolean[] { true, false }, atIndex(1));
  /// ```
  ///
  /// @param value the value to look for.
  /// @param index the index where the value should be stored in the actual array.
  /// @return myself assertion object.
  /// @throws AssertionError if the actual `boolean[][]`is `null` or empty.
  /// @throws NullPointerException if the given `Index` is `null`.
  /// @throws IndexOutOfBoundsException if the value of the given `Index` is equal to or greater than the size of
  ///           the actual array.
  /// @throws AssertionError if the actual `boolean[][]`does not contain the given value at the given index.
  public Boolean2DArrayAssert contains(boolean[] value, Index index) {
    return executeAssertion(() -> assertContains(value, index));
  }

  /// Verifies that the actual `boolean[][]`does not contain the given boolean[] at the given index.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new boolean[][] { { true, false }, { false, true } }).doesNotContain(new boolean[] { true, false }, atIndex(1));
  ///
  /// // assertion will fail
  /// assertThat(new boolean[][] { { true, false }, { false, true } }).doesNotContain(new boolean[] { true, false }, atIndex(0));
  /// ```
  ///
  /// @param value the value to look for.
  /// @param index the index where the value should be stored in the actual array.
  /// @return myself assertion object.
  /// @throws AssertionError if the actual `boolean[][]`is `null`.
  /// @throws NullPointerException if the given `Index` is `null`.
  /// @throws AssertionError if the actual `boolean[][]`contains the given value at the given index.
  public Boolean2DArrayAssert doesNotContain(boolean[] value, Index index) {
    return executeAssertion(() -> assertDoesNotContain(value, index));
  }
}
