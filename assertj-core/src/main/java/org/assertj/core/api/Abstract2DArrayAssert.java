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

import static java.util.Objects.deepEquals;
import static org.assertj.core.error.ShouldBeEmpty.shouldBeEmpty;
import static org.assertj.core.error.ShouldBeNullOrEmpty.shouldBeNullOrEmpty;
import static org.assertj.core.error.ShouldContainAtIndex.shouldContainAtIndex;
import static org.assertj.core.error.ShouldHaveDimensions.shouldHaveFirstDimension;
import static org.assertj.core.error.ShouldHaveDimensions.shouldHaveSize;
import static org.assertj.core.error.ShouldHaveSameDimensionsAs.shouldHaveSameDimensionsAs;
import static org.assertj.core.error.ShouldNotBeEmpty.shouldNotBeEmpty;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.error.ShouldNotContainAtIndex.shouldNotContainAtIndex;
import static org.assertj.core.internal.ArrayElementsAssertions.assertIsArray;
import static org.assertj.core.internal.CommonValidations.checkIndexValueIsValid;
import static org.assertj.core.util.Arrays.sizeOf;

import java.lang.reflect.Array;

import org.assertj.core.data.Index;

/**
 * Base class for all two-dimensional array assertions.
 *
 * @param <SELF> the "self" type of this assertion class.
 * @param <ACTUAL> the type of the "actual" value which is a two-dimensional Array of ELEMENT.
 * @param <ELEMENT> the type of the "actual" array element.
 *
 * @author Maciej Wajcht
 * @since 3.17.0
 */
public abstract class Abstract2DArrayAssert<SELF extends Abstract2DArrayAssert<SELF, ACTUAL, ELEMENT>, ACTUAL, ELEMENT>
    extends AbstractAssertWithComparator<SELF, ACTUAL> implements Array2DAssert<SELF, ELEMENT> {

  /**
   * Creates a new two-dimensional array assertion.
   *
   * @param actual the actual array to verify
   * @param selfType the type of the concrete assertion
   */
  protected Abstract2DArrayAssert(final ACTUAL actual, final Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the actual 2D array is **deeply** equal to the given one.
  ///
  /// Two arrays are considered deeply equal if both are `null`
  /// or if they refer to arrays that contain the same number of elements and
  /// all corresponding pairs of elements in the two arrays are deeply equal.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new int[][] { { 1, 2 }, { 3, 4 } }).isDeepEqualTo(new int[][] { { 1, 2 }, { 3, 4 } });
  ///
  /// // assertions will fail
  /// assertThat(new int[][] { { 1, 2 }, { 3, 4 } }).isDeepEqualTo(new int[][] { { 1, 2 }, { 9, 10 } });
  /// assertThat(new int[][] { { 1, 2 }, { 3, 4 } }).isDeepEqualTo(new int[][] { { 1, 2, 3 }, { 4 } });
  /// ```
  ///
  /// @param expected the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual 2D array is not deeply equal to the given one.
  public abstract SELF isDeepEqualTo(ACTUAL expected);

  void assertNullOrEmpty() {
    if (actual != null && countArrayElements() > 0) throwAssertionError(shouldBeNullOrEmpty(actual));
  }

  void assertEmpty() {
    isNotNull();
    // need to check that all rows are empty
    int numberOfRows = sizeOf(actual);
    for (int i = 0; i < numberOfRows; i++) {
      if (sizeOf(Array.get(actual, i)) > 0) throwAssertionError(shouldBeEmpty(actual));
    }
  }

  void assertNotEmpty() {
    isNotNull();
    if (countArrayElements() == 0) throwAssertionError(shouldNotBeEmpty());
  }

  void assertHasDimensions(int expectedNumberOfRows, int expectedRowSize) {
    assertNumberOfRows(expectedNumberOfRows);
    for (int i = 0; i < expectedNumberOfRows; i++) {
      Object actualRow = Array.get(actual, i);
      if (actualRow == null) throwAssertionError(shouldNotBeNull());
      int actualRowSize = sizeOf(actualRow);
      if (actualRowSize != expectedRowSize) throwAssertionError(shouldHaveSize(actualRow, actualRowSize, expectedRowSize, i));
    }
  }

  void assertNumberOfRows(int expectedNumberOfRows) {
    isNotNull();
    int numberOfRows = sizeOf(actual);
    if (numberOfRows != expectedNumberOfRows)
      throwAssertionError(shouldHaveFirstDimension(actual, numberOfRows, expectedNumberOfRows));
  }

  void assertHasSameDimensionsAs(Object other) {
    isNotNull();
    assertIsArray(info, actual);
    assertIsArray(info, other);
    // check first dimension
    int actualFirstDimension = sizeOf(actual);
    int otherFirstDimension = sizeOf(other);
    if (actualFirstDimension != otherFirstDimension)
      throwAssertionError(shouldHaveSameDimensionsAs(actual, other, actualFirstDimension, otherFirstDimension));
    // check second dimensions
    for (int i = 0; i < actualFirstDimension; i++) {
      Object actualRow = Array.get(actual, i);
      assertIsArray(info, actualRow);
      Object otherRow = Array.get(other, i);
      assertIsArray(info, otherRow);
      int actualRowSize = sizeOf(actualRow);
      int otherRowSize = sizeOf(otherRow);
      if (actualRowSize != otherRowSize)
        throwAssertionError(shouldHaveSameDimensionsAs(i, actualRowSize, otherRowSize, actualRow, otherRow, actual, other));
    }
  }

  void assertContains(Object value, Index index) {
    assertNotEmpty();
    checkIndexValueIsValid(index, sizeOf(actual) - 1);
    Object actualElement = Array.get(actual, index.value);
    if (!deepEquals(actualElement, value)) throwAssertionError(shouldContainAtIndex(actual, value, index, actualElement));
  }

  void assertDoesNotContain(Object value, Index index) {
    isNotNull();
    checkIndexValueIsValid(index, Integer.MAX_VALUE);
    if (index.value >= sizeOf(actual)) return;
    if (deepEquals(Array.get(actual, index.value), value)) throwAssertionError(shouldNotContainAtIndex(actual, value, index));
  }

  // even if the array has many rows, they could all be empty
  private int countArrayElements() {
    int numberOfRows = sizeOf(actual);
    int allRowsElementsCount = 0;
    for (int i = 0; i < numberOfRows; i++) {
      allRowsElementsCount += sizeOf(Array.get(actual, i));
    }
    return allRowsElementsCount;
  }

}
