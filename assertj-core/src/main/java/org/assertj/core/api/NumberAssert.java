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

import org.assertj.core.data.Offset;
import org.assertj.core.data.Percentage;

/**
 * Assertion methods applicable to <code>{@link Number}</code>s.
 * 
 * @param <SELF> the "self" type of this assertion class. Please read &quot;<a href="https://bit.ly/1IZIRcY"
 *          target="_blank">Emulating
 *          'self types' using Java Generics to simplify fluent API implementation</a>&quot; for more details.
 * @param <ACTUAL> the type of the "actual" value.
 *
 * @author Drummond Dawson
 * @author Alex Ruiz
 * @author Nicolas François
 * @author Mikhail Mazursky
 */
public interface NumberAssert<SELF extends NumberAssert<SELF, ACTUAL>, ACTUAL extends Number> {

  /// Verifies that the actual value is equal to zero.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(0).isZero();
  /// assertThat(0.0).isZero();
  ///
  /// // assertions will fail
  /// assertThat(42).isZero();
  /// assertThat(3.142).isZero();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not equal to zero.
  SELF isZero();

  /// Verifies that the actual value is not equal to zero.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(42).isNotZero();
  /// assertThat(3.142).isNotZero();
  ///
  /// // assertions will fail
  /// assertThat(0).isNotZero();
  /// assertThat(0.0).isNotZero();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to zero.
  SELF isNotZero();

  /// Verifies that the actual value is equal to one.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(1).isOne();
  /// assertThat(1.0).isOne();
  ///
  /// // assertions will fail
  /// assertThat(42).isOne();
  /// assertThat(3.142).isOne();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not equal to one.
  /// @since 2.7.0 / 3.7.0
  SELF isOne();

  /// Verifies that the actual value is positive.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(42).isPositive();
  /// assertThat(3.142).isPositive();
  ///
  /// // assertions will fail
  /// assertThat(0).isPositive();
  /// assertThat(-42).isPositive();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not positive.
  SELF isPositive();

  /// Verifies that the actual value is negative.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(-42).isNegative();
  /// assertThat(-3.124).isNegative();
  ///
  /// // assertions will fail
  /// assertThat(0).isNegative();
  /// assertThat(42).isNegative();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not negative.
  SELF isNegative();

  /// Verifies that the actual value is non negative (positive or equal zero).
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(42).isNotNegative();
  /// assertThat(0).isNotNegative();
  ///
  /// // assertions will fail
  /// assertThat(-42).isNotNegative();
  /// assertThat(-3.124).isNotNegative();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not non negative.
  SELF isNotNegative();

  /// Verifies that the actual value is non positive (negative or equal zero).
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(-42).isNotPositive();
  /// assertThat(0).isNotPositive();
  ///
  /// // assertions will fail
  /// assertThat(42).isNotPositive();
  /// assertThat(3.124).isNotPositive();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not non positive.
  SELF isNotPositive();

  /// Verifies that the actual value is in \[start, end] range (start included, end included).
  ///
  /// Example:
  /// ```java
  /// // these assertions succeed ...
  /// assertThat(12).isBetween(10, 14);
  /// assertThat(12).isBetween(12, 14);
  /// assertThat(12).isBetween(10, 12);
  ///
  /// // ... but this one fails
  /// assertThat(12).isBetween(14, 16);
  /// ```
  ///
  /// @param start the start value (inclusive), expected not to be null.
  /// @param end the end value (inclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws AssertionError if the actual value is not in \[start, end] range.
  SELF isBetween(ACTUAL start, ACTUAL end);

  /// Verifies that the actual value is in `]start, end[` range (start excluded, end excluded).
  ///
  /// Example:
  /// ```java
  /// // this assertion succeeds ...
  /// assertThat(12).isStrictlyBetween(10, 14);
  ///
  /// // ... but these ones fail
  /// assertThat(12).isStrictlyBetween(12, 14);
  /// assertThat(12).isStrictlyBetween(10, 12);
  /// assertThat(12).isStrictlyBetween(16, 18);
  /// ```
  ///
  /// @param start the start value (exclusive), expected not to be null.
  /// @param end the end value (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws AssertionError if the actual value is not in `]start, end[` range.
  SELF isStrictlyBetween(ACTUAL start, ACTUAL end);

  /// Verifies that the actual number is close to the given one within the given offset.
  /// If difference is equal to offset value, assertion is considered valid.
  ///
  /// Example with double:
  /// ```java
  /// // assertions will pass:
  /// assertThat(8.1).isCloseTo(8.0, within(0.2));
  ///
  /// // you can use offset if you prefer
  /// assertThat(8.1).isCloseTo(8.0, offset(0.2));
  ///
  /// // if difference is exactly equals to the offset (0.1), it's ok
  /// assertThat(8.1).isCloseTo(8.0, within(0.1));
  ///
  /// // assertion will fail
  /// assertThat(8.1).isCloseTo(8.0, within(0.01));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param offset the given positive offset.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is not close to the given one.
  SELF isCloseTo(ACTUAL expected, Offset<ACTUAL> offset);

  /// Verifies that the actual number is not close to the given one within the given offset.
  /// If the difference is equal to the offset value, the assertion fails.
  ///
  /// Example with double:
  /// ```java
  /// // assertions will pass:
  /// assertThat(8.1).isNotCloseTo(8.0, byLessThan(0.01));
  ///
  /// // you can use offset if you prefer
  /// assertThat(8.1).isNotCloseTo(8.0, offset(0.01));
  ///
  /// // assertions will fail
  /// assertThat(8.1).isNotCloseTo(8.0, byLessThan(0.1));
  /// assertThat(8.1).isNotCloseTo(8.0, byLessThan(0.2));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param offset the given positive offset.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is close to the given one.
  /// @since 2.6.0 / 3.6.0
  SELF isNotCloseTo(ACTUAL expected, Offset<ACTUAL> offset);

  /// Verifies that the actual number is close to the given one within the given percentage.
  /// If difference is equal to the percentage value, assertion is considered valid.
  ///
  /// Example with double:
  /// ```java
  /// // assertions will pass:
  /// assertThat(11.0).isCloseTo(10.0, withinPercentage(20));
  ///
  /// // if difference is exactly equals to the computed offset (1.0), it's ok
  /// assertThat(11.0).isCloseTo(10.0, withinPercentage(10));
  ///
  /// // assertion will fail
  /// assertThat(11.0).isCloseTo(10.0, withinPercentage(5));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param percentage the given positive percentage.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is close to the given one.
  SELF isCloseTo(ACTUAL expected, Percentage percentage);

  /// Verifies that the actual number is not close to the given one within the given percentage.
  /// If difference is equal to the percentage value, the assertion fails.
  ///
  /// Example with double:
  /// ```java
  /// // assertions will pass:
  /// assertThat(11.0).isNotCloseTo(10.0, withinPercentage(5));
  ///
  /// // assertions will fail
  /// assertThat(11.0).isNotCloseTo(10.0, withinPercentage(10));
  /// assertThat(11.0).isNotCloseTo(10.0, withinPercentage(20));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param percentage the given positive percentage.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is not close to the given one.
  /// @since 2.6.0 / 3.6.0
  SELF isNotCloseTo(ACTUAL expected, Percentage percentage);
}
