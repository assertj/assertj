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
package org.assertj.core.internal;

import static java.util.Objects.requireNonNull;
import static org.assertj.core.error.ActualIsNotEmpty.actualIsNotEmpty;
import static org.assertj.core.error.ShouldHaveLineCount.shouldHaveLinesCount;
import static org.assertj.core.error.ShouldHaveSameSizeAs.shouldHaveSameSizeAs;
import static org.assertj.core.error.ShouldHaveSize.shouldHaveSize;
import static org.assertj.core.error.ShouldHaveSizeBetween.shouldHaveSizeBetween;
import static org.assertj.core.error.ShouldHaveSizeGreaterThan.shouldHaveSizeGreaterThan;
import static org.assertj.core.error.ShouldHaveSizeGreaterThanOrEqualTo.shouldHaveSizeGreaterThanOrEqualTo;
import static org.assertj.core.error.ShouldHaveSizeLessThan.shouldHaveSizeLessThan;
import static org.assertj.core.error.ShouldHaveSizeLessThanOrEqualTo.shouldHaveSizeLessThanOrEqualTo;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.internal.ErrorMessages.nullSequence;
import static org.assertj.core.internal.ErrorMessages.nullSubsequence;
import static org.assertj.core.util.Arrays.isArrayEmpty;
import static org.assertj.core.util.IterableUtil.sizeOf;

import java.lang.reflect.Array;
import java.util.Map;
import java.util.function.Predicate;

import org.assertj.core.api.AssertionInfo;
import org.assertj.core.api.Condition;
import org.assertj.core.data.Index;
import org.assertj.core.data.Offset;
import org.assertj.core.data.Percentage;
import org.assertj.core.error.AssertionErrorCreator;

/**
 * Provides validation helpers shared by internal assertion implementations.
 *
 * @author Alex Ruiz
 * @author Joel Costigliola
 */
public final class CommonValidations {

  private static final AssertionErrorCreator ASSERTION_ERROR_CREATOR = AssertionErrorCreator.instance();

  private CommonValidations() {}

  /// Verifies that the actual value is not `null`.
  ///
  /// @param info contains information about the assertion
  /// @param actual the actual value
  /// @throws AssertionError if the actual value is `null`
  public static void assertNotNull(AssertionInfo info, Object actual) {
    if (actual == null) throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldNotBeNull());
  }

  /// Verifies that the given index is not `null` and that its value is not greater than the given maximum.
  ///
  /// @param index the index to check
  /// @param maximum the maximum allowed index value (inclusive)
  /// @throws NullPointerException if the given index is `null`
  /// @throws IndexOutOfBoundsException if the index value is greater than the given maximum
  public static void checkIndexValueIsValid(Index index, int maximum) {
    requireNonNull(index, "Index should not be null");
    if (index.value <= maximum) return;
    String errorMessage = "Index should be between <0> and <%d> (inclusive) but was:%n <%d>";
    throw new IndexOutOfBoundsException(errorMessage.formatted(maximum, index.value));
  }

  static void checkOffsetIsNotNull(Offset<?> offset) {
    requireNonNull(offset, "The given offset should not be null");
  }

  static void checkPercentageIsNotNull(Percentage percentage) {
    requireNonNull(percentage, "The given percentage should not be null");
  }

  static void checkNumberIsNotNull(Number number) {
    requireNonNull(number, "The given number should not be null");
  }

  private static void checkIsNotEmpty(Iterable<?> iterable) {
    if (!iterable.iterator().hasNext()) throw iterableOfValuesToLookForIsEmpty();
  }

  /**
   * Checks that the values array is not {@code null}.
   *
   * @param values the values to check
   */
  public static void checkIsNotNull(Object[] values) {
    if (values == null) throw arrayOfValuesToLookForIsNull();
  }

  private static void checkIsNotNull(Iterable<?> iterable) {
    if (iterable == null) throw iterableOfValuesToLookForIsNull();
  }

  static void checkIsNotNullAndNotEmpty(Iterable<?> iterable) {
    checkIsNotNull(iterable);
    checkIsNotEmpty(iterable);
  }

  /**
   * Fails when values are empty while the actual value is not.
   *
   * @param info assertion information
   * @param assertionErrorCreator assertionError handler
   * @param actual the actual value
   * @param values the values to check
   */
  public static void failIfEmptySinceActualIsNotEmpty(AssertionInfo info, AssertionErrorCreator assertionErrorCreator,
                                                      Object actual,
                                                      Object values) {
    if (isArrayEmpty(values)) throw assertionErrorCreator.assertionError(info, actualIsNotEmpty(actual));
  }

  /**
   * Verifies that two arrays have the same size.
   *
   * @param info assertion information
   * @param actual the actual value
   * @param other the value to compare with
   * @param sizeOfActual the actual size
   */
  public static void hasSameSizeAsCheck(AssertionInfo info, Object actual, Object other, int sizeOfActual) {
    checkOtherIsNotNull(other, "Array");
    checkSameSizes(info, actual, other, sizeOfActual, Array.getLength(other));
  }

  /**
   * Verifies that an actual value and an iterable have the same size.
   *
   * @param info assertion information
   * @param actual the actual value
   * @param other the iterable to compare with
   * @param sizeOfActual the actual size
   */
  public static void hasSameSizeAsCheck(AssertionInfo info, Object actual, Iterable<?> other, int sizeOfActual) {
    checkOtherIsNotNull(other, "Iterable");
    checkSameSizes(info, actual, other, sizeOfActual, sizeOf(other));
  }

  /**
   * Verifies that an actual value and a map have the same size.
   *
   * @param info assertion information
   * @param actual the actual value
   * @param other the map to compare with
   * @param sizeOfActual the actual size
   */
  public static void hasSameSizeAsCheck(AssertionInfo info, Object actual, Map<?, ?> other, int sizeOfActual) {
    checkOtherIsNotNull(other, "Map");
    checkSameSizes(info, actual, other, sizeOfActual, other.size());
  }

  private static void checkOtherIsNotNull(Object other, String otherType) {
    requireNonNull(other, "The " + otherType + " to compare actual size with should not be null");
  }

  private static void checkSameSizes(AssertionInfo info, Object actual, Object other, int sizeOfActual, int sizeOfOther) {
    if (sizeOfActual != sizeOfOther)
      throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldHaveSameSizeAs(actual, other, sizeOfActual, sizeOfOther));
  }

  /**
   * Verifies that two sizes are equal.
   *
   * @param actual the actual value
   * @param sizeOfActual the actual size
   * @param sizeOfOther the expected size
   * @param info assertion information
   */
  public static void checkSizes(Object actual, int sizeOfActual, int sizeOfOther, AssertionInfo info) {
    if (sizeOfActual != sizeOfOther)
      throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldHaveSize(actual, sizeOfActual, sizeOfOther));
  }

  /**
   * Verifies that the actual size is greater than the boundary.
   *
   * @param actual the actual value
   * @param boundary the size boundary
   * @param sizeOfActual the actual size
   * @param info assertion information
   */
  public static void checkSizeGreaterThan(Object actual, int boundary, int sizeOfActual,
                                          AssertionInfo info) {
    if (!(sizeOfActual > boundary))
      throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldHaveSizeGreaterThan(actual, sizeOfActual, boundary));
  }

  /**
   * Verifies that the actual size is at least the boundary.
   *
   * @param actual the actual value
   * @param boundary the size boundary
   * @param sizeOfActual the actual size
   * @param info assertion information
   */
  public static void checkSizeGreaterThanOrEqualTo(Object actual, int boundary, int sizeOfActual,
                                                   AssertionInfo info) {
    if (!(sizeOfActual >= boundary))
      throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldHaveSizeGreaterThanOrEqualTo(actual, sizeOfActual, boundary));
  }

  /**
   * Verifies that the actual size is less than the boundary.
   *
   * @param actual the actual value
   * @param boundary the size boundary
   * @param sizeOfActual the actual size
   * @param info assertion information
   */
  public static void checkSizeLessThan(Object actual, int boundary, int sizeOfActual,
                                       AssertionInfo info) {
    if (!(sizeOfActual < boundary))
      throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldHaveSizeLessThan(actual, sizeOfActual, boundary));
  }

  /**
   * Verifies that the actual size is at most the boundary.
   *
   * @param actual the actual value
   * @param boundary the size boundary
   * @param sizeOfActual the actual size
   * @param info assertion information
   */
  public static void checkSizeLessThanOrEqualTo(Object actual, int boundary, int sizeOfActual,
                                                AssertionInfo info) {
    if (!(sizeOfActual <= boundary))
      throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldHaveSizeLessThanOrEqualTo(actual, sizeOfActual, boundary));
  }

  /**
   * Verifies that the actual size is between the given boundaries.
   *
   * @param actual the actual value
   * @param lowerBoundary the lower size boundary
   * @param higherBoundary the higher size boundary
   * @param sizeOfActual the actual size
   * @param info assertion information
   */
  public static void checkSizeBetween(Object actual, int lowerBoundary, int higherBoundary,
                                      int sizeOfActual, AssertionInfo info) {
    if (!(higherBoundary >= lowerBoundary))
      throw new IllegalArgumentException("The higher boundary <%s> must be greater than the lower boundary <%s>.".formatted(
                                                                                                                            higherBoundary,
                                                                                                                            lowerBoundary));

    if (!(lowerBoundary <= sizeOfActual && sizeOfActual <= higherBoundary))
      throw ASSERTION_ERROR_CREATOR.assertionError(info,
                                                   shouldHaveSizeBetween(actual, sizeOfActual, lowerBoundary, higherBoundary));
  }

  /**
   * Verifies that two line counts are equal.
   *
   * @param actual the actual value
   * @param lineCountOfActual the actual line count
   * @param lineCountOfOther the expected line count
   * @param info assertion information
   */
  public static void checkLineCounts(Object actual, int lineCountOfActual, int lineCountOfOther, AssertionInfo info) {
    if (lineCountOfActual != lineCountOfOther)
      throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldHaveLinesCount(actual, lineCountOfActual, lineCountOfOther));
  }

  /**
   * Checks that the expected type is not {@code null}.
   *
   * @param expectedType the type to check
   */
  public static void checkTypeIsNotNull(Class<?> expectedType) {
    requireNonNull(expectedType, "The given type should not be null");
  }

  /**
   * Checks that the iterable is not {@code null}.
   *
   * @param set the iterable to check
   */
  public static void checkIterableIsNotNull(Iterable<?> set) {
    requireNonNull(set, "The iterable to look for should not be null");
  }

  /**
   * Checks that the sequence is not {@code null}.
   *
   * @param sequence the sequence to check
   */
  public static void checkSequenceIsNotNull(Object sequence) {
    requireNonNull(sequence, nullSequence());
  }

  /**
   * Checks that the subsequence is not {@code null}.
   *
   * @param subsequence the subsequence to check
   */
  public static void checkSubsequenceIsNotNull(Object subsequence) {
    requireNonNull(subsequence, nullSubsequence());
  }

  /// Verifies that the given condition is not `null`.
  ///
  /// @param condition the condition to check
  /// @throws NullPointerException if the given condition is `null`
  public static void checkConditionIsNotNull(Condition<?> condition) {
    requireNonNull(condition, "The condition to evaluate should not be null");
  }

  /// Verifies that the given predicate is not `null`.
  ///
  /// @param predicate the predicate to check
  /// @throws NullPointerException if the given predicate is `null`
  public static void checkPredicateIsNotNull(Predicate<?> predicate) {
    requireNonNull(predicate, "The predicate to evaluate should not be null");
  }

  /**
   * Creates an exception for a null array of values.
   *
   * @return the exception
   */
  public static NullPointerException arrayOfValuesToLookForIsNull() {
    return new NullPointerException(ErrorMessages.arrayOfValuesToLookForIsNull());
  }

  /**
   * Creates an exception for a null iterable.
   *
   * @return the exception
   */
  public static NullPointerException iterableToLookForIsNull() {
    return new NullPointerException(ErrorMessages.iterableToLookForIsNull());
  }

  /**
   * Creates an exception for a null iterable of values.
   *
   * @return the exception
   */
  public static NullPointerException iterableOfValuesToLookForIsNull() {
    return new NullPointerException(ErrorMessages.iterableValuesToLookForIsNull());
  }

  /**
   * Creates an exception for an empty array of values.
   *
   * @return the exception
   */
  public static IllegalArgumentException arrayOfValuesToLookForIsEmpty() {
    return new IllegalArgumentException(ErrorMessages.arrayOfValuesToLookForIsEmpty());
  }

  /**
   * Creates an exception for an empty iterable of values.
   *
   * @return the exception
   */
  public static IllegalArgumentException iterableOfValuesToLookForIsEmpty() {
    return new IllegalArgumentException(ErrorMessages.iterableValuesToLookForIsEmpty());
  }

  /**
   * Throws an exception for a value that cannot be flat-extracted.
   *
   * @param group the invalid extracted value
   */
  public static void wrongElementTypeForFlatExtracting(Object group) {
    throw new IllegalArgumentException("Flat extracting expects extracted values to be Iterables or arrays but was a "
                                       + group.getClass().getSimpleName());
  }
}
