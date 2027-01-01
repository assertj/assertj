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

/// Assertion methods for two-dimensional arrays of `double`s.
///
/// To create an instance of this class, invoke [Assertions#assertThat(double\[\]\[\])].
///
/// @author Maciej Wajcht
/// @since 3.17.0
public class Double2DArrayAssert extends Abstract2DArrayAssert<Double2DArrayAssert, double[][], Double> {

  private final AssertionErrorCreator assertionErrorCreator = AssertionErrorCreator.instance();

  /**
   * Creates a new two-dimensional double array assertion.
   *
   * @param actual the actual array to verify
   */
  public Double2DArrayAssert(double[][] actual) {
    super(actual, Double2DArrayAssert.class);
  }

  /// Verifies that the actual `double[][]` is **deeply** equal to the given one.
  ///
  /// Two arrays are considered deeply equal if both are `null`
  /// or if they refer to arrays that contain the same number of elements and
  /// all corresponding pairs of elements in the two arrays are deeply equal.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new double[][] { { 1.0, 2.0 }, { 3.0, 4.0 } }).isDeepEqualTo(new double[][] { { 1.0, 2.0 }, { 3.0, 4.0 } });
  ///
  /// // assertions will fail
  /// assertThat(new double[][] { { 1.0, 2.0 }, { 3.0, 4.0 } }).isDeepEqualTo(new double[][] { { 1.0, 2.0 }, { 9.0, 10.0 } });
  /// assertThat(new double[][] { { 1.0, 2.0 }, { 3.0, 4.0 } }).isDeepEqualTo(new double[][] { { 1.0, 2.0, 3.0 }, { 4.0 } });
  /// ```
  ///
  /// @param expected the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is not deeply equal to the given one.
  @Override
  public Double2DArrayAssert isDeepEqualTo(double[][] expected) {
    return executeAssertion(() -> {
      if (actual == expected) return;
      isNotNull();
      if (expected.length != actual.length) {
        throw assertionErrorCreator.assertionError(info,
                                                   shouldHaveSameSizeAs(actual, expected, actual.length, expected.length));
      }

      for (int i = 0; i < actual.length; i++) {
        double[] actualSubArray = actual[i];
        double[] expectedSubArray = expected[i];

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

  /// Verifies that the actual `double[][]` is equal to the given one.
  ///
  /// **WARNING!** This method will use `equals` to compare (it will compare arrays references only).
  /// Unless you specify a comparator with [#usingComparator(java.util.Comparator)], it is advised to use
  /// [#isDeepEqualTo(double\[\]\[\])] instead.
  ///
  /// Example:
  /// ```java
  /// double[][] array = { { 1.0, 2.0 }, { 3.0, 4.0 } };
  ///
  /// // assertion will pass
  /// assertThat(array).isEqualTo(array);
  ///
  /// // assertion will fail as isEqualTo calls equals which compares arrays references only.
  /// assertThat(array).isEqualTo(new double[][] { { 1.0, 2.0 }, { 3.0, 4.0 } });
  /// ```
  ///
  /// @param expected the given value to compare the actual `double[][]` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `double[][]` is not equal to the given one.
  @Override
  public Double2DArrayAssert isEqualTo(Object expected) {
    return super.isEqualTo(expected);
  }

  /// Verifies that the actual `double[][]` is `null` or empty, empty means the array has no elements,
  /// said otherwise it can have any number of rows but all rows must be empty.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// double[][] array = null;
  /// assertThat(array).isNullOrEmpty();
  /// assertThat(new double[][] {}).isNullOrEmpty();
  /// assertThat(new double[][] { {} }).isNullOrEmpty();
  /// // this is considered empty as there are no elements in the 2d array which is comprised of 3 empty rows.
  /// assertThat(new double[][] { {}, {}, {} }).isNullOrEmpty();
  ///
  /// // assertion will fail
  /// assertThat(new double[][] { { 1.0 }, { 2.0 } }).isNullOrEmpty();
  /// ```
  ///
  /// @throws AssertionError if the actual `double[][]` is not `null` or not empty.
  @Override
  public void isNullOrEmpty() {
    executeAssertion(() -> assertNullOrEmpty());
  }

  /// Verifies that the actual `double[][]` is empty, empty means the array has no elements,
  /// said otherwise it can have any number of rows but all rows must be empty.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new double[][] { {} }).isEmpty();
  /// // this is considered empty as there are no elements in the 2d array which is comprised of 3 empty rows.
  /// assertThat(new double[][] { {}, {}, {} }).isEmpty();
  ///
  /// // assertions will fail
  /// assertThat(new double[][] { { 1.0 }, { 2.0 } }).isEmpty();
  /// double[][] array = null;
  /// assertThat(array).isEmpty();
  /// ```
  ///
  /// @throws AssertionError if the actual `double[][]` is not empty.
  @Override
  public void isEmpty() {
    executeAssertion(() -> assertEmpty());
  }

  /// Verifies that the actual `double[][]` is not empty, not empty means the array has at least one element.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(new double[][] { { 1.0 }, { 2.0 } }).isNotEmpty();
  /// assertThat(new double[][] { {}, { 2.0 } }).isNotEmpty();
  ///
  /// // assertions will fail
  /// assertThat(new double[][] {}).isNotEmpty();
  /// assertThat(new double[][] { {} }).isNotEmpty();
  /// // this is considered empty as there are no elements in the 2d array which is comprised of 3 empty rows.
  /// assertThat(new double[][] { {}, {}, {} }).isNotEmpty();
  /// double[][] array = null;
  /// assertThat(array).isNotEmpty();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `double[][]` is empty or null.
  @Override
  public Double2DArrayAssert isNotEmpty() {
    return executeAssertion(() -> assertNotEmpty());
  }

  /// Verifies that the actual `double[][]` has the given dimensions.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new double[][] { { 1.0, 2.0, 3.0 }, { 4.0, 5.0, 6.0 } }).hasDimensions(2, 3);
  ///
  /// // assertions will fail
  /// assertThat(new double[][] {}).hasSize(1, 1);
  /// assertThat(new double[][] { { 1.0, 2.0, 3.0 }, { 4.0, 5.0, 6.0 } }).hasDimensions(3, 2);
  /// assertThat(new double[][] { { 1.0, 2.0, 3.0 }, { 4.0, 5.0, 6.0, 7.0 } }).hasDimensions(2, 3);
  /// ```
  ///
  /// @param expectedFirstDimension the expected number of values in first dimension of the actual `double[][]`.
  /// @param expectedSecondDimension the expected number of values in second dimension of the actual `double[][]`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `double[][]`'s dimensions are not equal to the given ones.
  @Override
  public Double2DArrayAssert hasDimensions(int expectedFirstDimension, int expectedSecondDimension) {
    return executeAssertion(() -> assertHasDimensions(expectedFirstDimension,
                                                      expectedSecondDimension));
  }

  /// Verifies that the actual two-dimensional array has the given number of rows.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new double[][] { { 1.0, 2.0, 3.0 }, { 4.0, 5.0, 6.0 } }).hasNumberOfRows(2);
  /// assertThat(new double[][] { { 1.0 }, { 1.0, 2.0 }, { 1.0, 2.0, 3.0 } }).hasNumberOfRows(3);
  ///
  /// // assertions will fail
  /// assertThat(new double[][] {}).hasNumberOfRows(1);
  /// assertThat(new double[][] { { 1.0, 2.0, 3.0 }, { 4.0, 5.0, 6.0 } }).hasNumberOfRows(3);
  /// assertThat(new double[][] { { 1.0, 2.0, 3.0 }, { 4.0, 5.0, 6.0, 7.0 } }).hasNumberOfRows(1);
  /// ```
  ///
  /// @param expected the expected number of rows of the two-dimensional array.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual number of rows are not equal to the given one.
  @Override
  public Double2DArrayAssert hasNumberOfRows(int expected) {
    return executeAssertion(() -> assertNumberOfRows(expected));
  }

  /// Verifies that the actual `double[][]` has the same dimensions as the given array.
  ///
  /// Parameter is declared as Object to accept both Object and primitive arrays.
  /// Example:
  /// ```java
  /// double[][] doubleArray = { { 1.0, 2.0, 3.0 }, { 4.0, 5.0, 6.0 } };
  /// char[][] charArray = { { 'a', 'b', 'c' }, { 'd', 'e', 'f' } };
  ///
  /// // assertion will pass
  /// assertThat(doubleArray).hasSameDimensionsAs(charArray);
  ///
  /// // assertions will fail
  /// assertThat(doubleArray).hasSameDimensionsAs(new char[][] { { 'a', 'b' }, { 'c', 'd' }, { 'e', 'f' } });
  /// assertThat(doubleArray).hasSameDimensionsAs(new char[][] { { 'a', 'b' }, { 'c', 'd', 'e' } });
  /// assertThat(doubleArray).hasSameDimensionsAs(new char[][] { { 'a', 'b', 'c' }, { 'd', 'e' } });
  /// ```
  ///
  /// @param array the array to compare dimensions with actual `double[][]`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `double[][]` is `null`.
  /// @throws AssertionError if the array parameter is `null` or is not a true array.
  /// @throws AssertionError if actual `double[][]` and given array don't have the same dimensions.
  @Override
  public Double2DArrayAssert hasSameDimensionsAs(Object array) {
    return executeAssertion(() -> assertHasSameDimensionsAs(array));
  }

  /// Verifies that the actual `double[][]` contains the given double[] at the given index.
  ///
  /// Example:
  /// ```java
  /// double[][] values = new double[][] { { 1.0, 2.0 }, { 3.0, 4.0 }, { 5.0, 6.0 } };
  ///
  /// // assertion will pass
  /// assertThat(values).contains(new double[] { 1.0, 2.0 }, atIndex(0))
  ///                   .contains(new double[] { 5.0, 6.0 }, atIndex(2));
  ///
  /// // assertions will fail
  /// assertThat(values).contains(new double[] { 1.0, 2.0 }, atIndex(1));
  /// assertThat(values).contains(new double[] { 6.0, 10.0 }, atIndex(2));
  /// ```
  ///
  /// @param value the value to look for.
  /// @param index the index where the value should be stored in the actual `double[][]`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `double[][]` is `null` or empty.
  /// @throws NullPointerException if the given `Index` is `null`.
  /// @throws IndexOutOfBoundsException if the value of the given `Index` is equal to or greater than the size of
  ///           the actual `double[][]`.
  /// @throws AssertionError if the actual `double[][]` does not contain the given value at the given index.
  public Double2DArrayAssert contains(double[] value, Index index) {
    return executeAssertion(() -> assertContains(value, index));
  }

  /// Verifies that the actual `double[][]` does not contain the given double[] at the given index.
  ///
  /// Example:
  /// ```java
  /// double[][] values = new double[][] { { 1.0, 2.0 }, { 3.0, 4.0 }, { 5.0, 6.0 } };
  ///
  /// // assertion will pass
  /// assertThat(values).doesNotContain(new double[] { 1.0, 2.0 }, atIndex(1))
  ///                   .doesNotContain(new double[] { 3.0, 4.0 }, atIndex(0));
  ///
  /// // assertion will fail
  /// assertThat(values).doesNotContain(new double[] { 1.0, 2.0 }, atIndex(0));
  /// ```
  ///
  /// @param value the value to look for.
  /// @param index the index where the value should be stored in the actual `double[][]`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `double[][]` is `null`.
  /// @throws NullPointerException if the given `Index` is `null`.
  /// @throws AssertionError if the actual `double[][]` contains the given value at the given index.
  public Double2DArrayAssert doesNotContain(double[] value, Index index) {
    return executeAssertion(() -> assertDoesNotContain(value, index));
  }
}
