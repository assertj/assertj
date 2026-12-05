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
import static org.assertj.core.error.ShouldBeBetween.shouldBeBetween;
import static org.assertj.core.error.ShouldBeEqual.shouldBeEqual;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.util.Preconditions.checkArgument;

import org.assertj.core.api.AssertionInfo;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.error.AssertionErrorCreator;
import org.assertj.core.error.ErrorMessageFactory;
import org.assertj.core.error.ShouldBeAfter;
import org.assertj.core.error.ShouldBeAfterOrEqualTo;
import org.assertj.core.error.ShouldBeBefore;
import org.assertj.core.error.ShouldBeBeforeOrEqualTo;
import org.assertj.core.error.ShouldBeGreater;
import org.assertj.core.error.ShouldBeGreaterOrEqual;
import org.assertj.core.error.ShouldBeLess;
import org.assertj.core.error.ShouldBeLessOrEqual;
import org.assertj.core.util.TriFunction;

/// Reusable assertions for [Comparable]s and values compared with a [ComparisonStrategy].
///
/// The methods are static and stateless: each one takes the comparison strategy to use, except the `*ByComparison`
/// ones which always rely on [Comparable#compareTo(Object)].
public final class ComparableAssertions {

  private static final AssertionErrorCreator ASSERTION_ERROR_CREATOR = AssertionErrorCreator.instance();

  private ComparableAssertions() {}

  /// Asserts that two values are equal according to the given comparison strategy.
  ///
  /// @param <T> the type of the values
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare the values.
  /// @param actual the actual value.
  /// @param expected the expected value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not equal to the expected one.
  public static <T> void assertEqual(AssertionInfo info, ComparisonStrategy comparisonStrategy, T actual, T expected) {
    assertNotNull(info, actual);
    if (comparisonStrategy.areEqual(actual, expected)) return;
    throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldBeEqual(actual, expected, comparisonStrategy,
                                                                     info.representation()));
  }

  /// Asserts that two values are not equal according to the given comparison strategy.
  ///
  /// @param <T> the type of the values
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare the values.
  /// @param actual the actual value.
  /// @param other the value to compare the actual value to.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to the other one.
  public static <T> void assertNotEqual(AssertionInfo info, ComparisonStrategy comparisonStrategy, T actual, T other) {
    assertNotNull(info, actual);
    if (!comparisonStrategy.areEqual(actual, other)) return;
    throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldNotBeEqual(actual, other, comparisonStrategy));
  }

  /// Asserts that two [Comparable]s are equal by invoking [Comparable#compareTo(Object)].
  ///
  /// It ignores any custom comparison strategy, as this assertion makes it clear it relies on [Comparable].
  ///
  /// @param <T> used to guarantee that two objects of the same type are being compared against each other.
  /// @param info contains information about the assertion.
  /// @param actual the actual value.
  /// @param expected the expected value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not equal to the expected one.
  public static <T> void assertEqualByComparison(AssertionInfo info, Comparable<? super T> actual, T expected) {
    assertNotNull(info, actual);
    if (actual.compareTo(expected) != 0)
      throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldBeEqual(actual, expected, info.representation()));
  }

  /// Asserts that two [Comparable]s are not equal by invoking [Comparable#compareTo(Object)].
  ///
  /// It ignores any custom comparison strategy, as this assertion makes it clear it relies on [Comparable].
  ///
  /// @param <T> used to guarantee that two objects of the same type are being compared against each other.
  /// @param info contains information about the assertion.
  /// @param actual the actual value.
  /// @param other the value to compare the actual value to.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to the other one.
  public static <T> void assertNotEqualByComparison(AssertionInfo info, Comparable<? super T> actual, T other) {
    assertNotNull(info, actual);
    if (actual.compareTo(other) == 0) throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldNotBeEqual(actual, other));
  }

  /// Asserts that the actual value is less than the other one according to the given comparison strategy.
  ///
  /// @param <T> used to guarantee that two objects of the same type are being compared against each other.
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare the values.
  /// @param actual the actual value.
  /// @param other the value to compare the actual value to.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not less than the other one: this assertion will fail if the actual
  ///           value is equal to or greater than the other value.
  public static <T> void assertLessThan(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                        Comparable<? super T> actual, T other) {
    assertLessThan(info, comparisonStrategy, actual, other, ShouldBeLess::shouldBeLess);
  }

  /// Asserts that the actual value is before the other one according to the given comparison strategy.
  ///
  /// @param <T> used to guarantee that two objects of the same type are being compared against each other.
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare the values.
  /// @param actual the actual value.
  /// @param other the value to compare the actual value to.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not before the other one.
  public static <T> void assertIsBefore(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                        Comparable<? super T> actual, T other) {
    assertLessThan(info, comparisonStrategy, actual, other, ShouldBeBefore::shouldBeBefore);
  }

  /// Asserts that the actual value is less than or equal to the other one according to the given comparison strategy.
  ///
  /// @param <T> used to guarantee that two objects of the same type are being compared against each other.
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare the values.
  /// @param actual the actual value.
  /// @param other the value to compare the actual value to.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is greater than the other one.
  public static <T> void assertLessThanOrEqualTo(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                                 Comparable<? super T> actual, T other) {
    assertLessThanOrEqualTo(info, comparisonStrategy, actual, other, ShouldBeLessOrEqual::shouldBeLessOrEqual);
  }

  /// Asserts that the actual value is before or equal to the other one according to the given comparison strategy.
  ///
  /// @param <T> used to guarantee that two objects of the same type are being compared against each other.
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare the values.
  /// @param actual the actual value.
  /// @param other the value to compare the actual value to.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is after the other one.
  public static <T> void assertIsBeforeOrEqualTo(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                                 Comparable<? super T> actual, T other) {
    assertLessThanOrEqualTo(info, comparisonStrategy, actual, other, ShouldBeBeforeOrEqualTo::shouldBeBeforeOrEqualTo);
  }

  /// Asserts that the actual value is greater than the other one according to the given comparison strategy.
  ///
  /// @param <T> used to guarantee that two objects of the same type are being compared against each other.
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare the values.
  /// @param actual the actual value.
  /// @param other the value to compare the actual value to.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not greater than the other one: this assertion will fail if the
  ///           actual value is equal to or less than the other value.
  public static <T> void assertGreaterThan(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                           Comparable<? super T> actual, T other) {
    assertGreaterThan(info, comparisonStrategy, actual, other, ShouldBeGreater::shouldBeGreater);
  }

  /// Asserts that the actual value is after the other one according to the given comparison strategy.
  ///
  /// @param <T> used to guarantee that two objects of the same type are being compared against each other.
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare the values.
  /// @param actual the actual value.
  /// @param other the value to compare the actual value to.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not after the other one.
  public static <T> void assertIsAfter(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                       Comparable<? super T> actual, T other) {
    assertGreaterThan(info, comparisonStrategy, actual, other, ShouldBeAfter::shouldBeAfter);
  }

  /// Asserts that the actual value is greater than or equal to the other one according to the given comparison
  /// strategy.
  ///
  /// @param <T> used to guarantee that two objects of the same type are being compared against each other.
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare the values.
  /// @param actual the actual value.
  /// @param other the value to compare the actual value to.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is less than the other one.
  public static <T> void assertGreaterThanOrEqualTo(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                                    Comparable<? super T> actual, T other) {
    assertGreaterThanOrEqualTo(info, comparisonStrategy, actual, other, ShouldBeGreaterOrEqual::shouldBeGreaterOrEqual);
  }

  /// Asserts that the actual value is after or equal to the other one according to the given comparison strategy.
  ///
  /// @param <T> used to guarantee that two objects of the same type are being compared against each other.
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare the values.
  /// @param actual the actual value.
  /// @param other the value to compare the actual value to.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is before the other one.
  public static <T> void assertIsAfterOrEqualTo(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                                Comparable<? super T> actual, T other) {
    assertGreaterThanOrEqualTo(info, comparisonStrategy, actual, other, ShouldBeAfterOrEqualTo::shouldBeAfterOrEqualTo);
  }

  /// Asserts that the actual value is in [start, end] range (start included, end included) according to the given
  /// comparison strategy.
  ///
  /// @param <T> used to guarantee that two objects of the same type are being compared against each other.
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare the values.
  /// @param actual the actual value.
  /// @param start the range start value.
  /// @param end the range end value.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start or end is `null`.
  /// @throws IllegalArgumentException if the end value is less than the start value.
  /// @throws AssertionError if the actual value is not in [start, end] range.
  public static <T> void assertIsBetween(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                         Comparable<? super T> actual, T start, T end) {
    assertIsInRange(info, comparisonStrategy, actual, start, end, true);
  }

  /// Asserts that the actual value is in ]start, end[ range (start excluded, end excluded) according to the given
  /// comparison strategy.
  ///
  /// @param <T> used to guarantee that two objects of the same type are being compared against each other.
  /// @param info contains information about the assertion.
  /// @param comparisonStrategy the comparison strategy used to compare the values.
  /// @param actual the actual value.
  /// @param start the range start value (exclusive).
  /// @param end the range end value (exclusive).
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start or end is `null`.
  /// @throws IllegalArgumentException if the end value is less than or equal to the start value.
  /// @throws AssertionError if the actual value is not in ]start, end[ range.
  public static <T> void assertIsStrictlyBetween(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                                 Comparable<? super T> actual, T start, T end) {
    assertIsInRange(info, comparisonStrategy, actual, start, end, false);
  }

  /// Asserts that the given value is not `null`.
  ///
  /// @param info contains information about the assertion.
  /// @param actual the actual value.
  /// @throws AssertionError if the actual value is `null`.
  public static void assertNotNull(AssertionInfo info, Object actual) {
    Objects.instance().assertNotNull(info, actual);
  }

  private static <T> void assertLessThan(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                         Comparable<? super T> actual, T other,
                                         TriFunction<Comparable<? super T>, T, ComparisonStrategy, ErrorMessageFactory> errorMessageFactory) {
    assertNotNull(info, actual);
    if (comparisonStrategy.isLessThan(actual, other)) return;
    throw ASSERTION_ERROR_CREATOR.assertionError(info, errorMessageFactory.apply(actual, other, comparisonStrategy));
  }

  private static <T> void assertLessThanOrEqualTo(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                                  Comparable<? super T> actual, T other,
                                                  TriFunction<Comparable<? super T>, T, ComparisonStrategy, ErrorMessageFactory> errorMessageFactory) {
    assertNotNull(info, actual);
    if (!comparisonStrategy.isGreaterThan(actual, other)) return;
    throw ASSERTION_ERROR_CREATOR.assertionError(info, errorMessageFactory.apply(actual, other, comparisonStrategy));
  }

  private static <T> void assertGreaterThan(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                            Comparable<? super T> actual, T other,
                                            TriFunction<Comparable<? super T>, T, ComparisonStrategy, ErrorMessageFactory> errorMessageFactory) {
    assertNotNull(info, actual);
    if (comparisonStrategy.isGreaterThan(actual, other)) return;
    throw ASSERTION_ERROR_CREATOR.assertionError(info, errorMessageFactory.apply(actual, other, comparisonStrategy));
  }

  private static <T> void assertGreaterThanOrEqualTo(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                                     Comparable<? super T> actual, T other,
                                                     TriFunction<Comparable<? super T>, T, ComparisonStrategy, ErrorMessageFactory> errorMessageFactory) {
    assertNotNull(info, actual);
    if (!comparisonStrategy.isLessThan(actual, other)) return;
    throw ASSERTION_ERROR_CREATOR.assertionError(info, errorMessageFactory.apply(actual, other, comparisonStrategy));
  }

  private static <T> void assertIsInRange(AssertionInfo info, ComparisonStrategy comparisonStrategy,
                                          Comparable<? super T> actual, T start, T end, boolean inclusive) {
    assertNotNull(info, actual);
    requireNonNull(start, "The start range to compare actual with should not be null");
    requireNonNull(end, "The end range to compare actual with should not be null");
    checkBoundsValidity(comparisonStrategy, start, end, inclusive);
    boolean checkLowerBoundaryRange = inclusive
        ? !comparisonStrategy.isGreaterThan(start, actual)
        : comparisonStrategy.isLessThan(start, actual);
    boolean checkUpperBoundaryRange = inclusive
        ? !comparisonStrategy.isGreaterThan(actual, end)
        : comparisonStrategy.isLessThan(actual, end);
    if (checkLowerBoundaryRange && checkUpperBoundaryRange) return;
    throw ASSERTION_ERROR_CREATOR.assertionError(info, shouldBeBetween(actual, start, end, inclusive, inclusive,
                                                                       comparisonStrategy));
  }

  private static <T> void checkBoundsValidity(ComparisonStrategy comparisonStrategy, T start, T end, boolean inclusive) {
    // don't use isLessThanOrEqualTo or isGreaterThanOrEqualTo to avoid equal comparison which makes BigDecimal
    // to fail when start = end with different precision, ex: [10.0, 10.00].
    boolean validBounds = inclusive
        ? !comparisonStrategy.isGreaterThan(start, end)
        : comparisonStrategy.isLessThan(start, end);
    checkArgument(validBounds, () -> {
      String operator = inclusive ? "less than" : "less than or equal to";
      return "The end value <%s> must not be %s the start value <%s>%s!".formatted(end, operator, start,
                                                                                   comparisonStrategy.isStandard() ? ""
                                                                                       : " (using " + comparisonStrategy
                                                                                         + ")");
    });
  }

}
