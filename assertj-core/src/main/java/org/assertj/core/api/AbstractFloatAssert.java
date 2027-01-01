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

import static org.assertj.core.error.ShouldBeEqual.shouldBeEqual;
import static org.assertj.core.error.ShouldBeGreaterOrEqual.shouldBeGreaterOrEqual;
import static org.assertj.core.error.ShouldBeLessOrEqual.shouldBeLessOrEqual;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;

import java.util.Comparator;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.data.Offset;
import org.assertj.core.data.Percentage;
import org.assertj.core.internal.ComparatorBasedComparisonStrategy;
import org.assertj.core.internal.Failures;
import org.assertj.core.internal.Floats;
import org.assertj.core.util.VisibleForTesting;

/// Base class for all implementations of assertions for [Float]s.
///
/// @author Drummond Dawson
/// @author Yvonne Wang
/// @author Alex Ruiz
/// @author Ansgar Konermann
/// @author Mikhail Mazursky
/// @author Nicolas François
/// @author Jin Kwon
/// @param <SELF> the "self" type of this assertion class. Please read
///          "[Emulating 'self types' using Java Generics to simplify fluent API implementation](http://bit.ly/1IZIRcY)" for
///          more details.
public abstract class AbstractFloatAssert<SELF extends AbstractFloatAssert<SELF>> extends AbstractComparableAssert<SELF, Float>
    implements FloatingPointNumberAssert<SELF, Float> {

  private static final Float NEGATIVE_ZERO = -0.0f;

  @VisibleForTesting
  Floats floats = Floats.instance();

  private final boolean isPrimitive;

  protected AbstractFloatAssert(Float actual, Class<?> selfType) {
    super(actual, selfType);
    this.isPrimitive = false;
  }

  public AbstractFloatAssert(float actual, Class<?> selfType) {
    super(actual, selfType);
    this.isPrimitive = true;
  }

  /// {@inheritDoc}
  @Override
  public SELF isNaN() {
    floats.assertIsNaN(info, actual);
    return myself;
  }

  /// {@inheritDoc}
  @Override
  public SELF isNotNaN() {
    floats.assertIsNotNaN(info, actual);
    return myself;
  }

  /// Verifies that the actual value is equal to zero.
  ///
  /// Although `0.0f == -0.0f` (primitives), `Float(-0.0f)` is not zero as
  /// `Float.floatToIntBits(0.0f) == Float.floatToIntBits(-0.0f)` is false.
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass
  /// assertThat(0.0f).isZero();
  /// assertThat(-0.0f).isZero();
  ///
  /// // assertions will fail
  /// assertThat(new Float(-0.0f)).isZero();
  /// assertThat(3.142f).isZero();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not equal to zero.
  @Override
  public SELF isZero() {
    if (isPrimitive) assertIsPrimitiveZero();
    else floats.assertIsZero(info, actual);
    return myself;
  }

  private void assertIsPrimitiveZero() {
    if (actual == 0.0f) return;
    throw Failures.instance().failure(info, shouldBeEqual(actual, 0.0f, info.representation()));
  }

  private void assertIsPrimitiveNonZero() {
    if (actual != 0.0f) return;
    throw Failures.instance().failure(info, shouldNotBeEqual(actual, 0.0f));
  }

  /// Verifies that the actual value is not equal to zero.
  ///
  /// Although `0.0f == -0.0f` (primitives), `Float(-0.0f)` is not zero as
  /// `Float.floatToIntBits(0.0f) == Float.floatToIntBits(-0.0f)` is false.
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass
  /// assertThat(3.142f).isNotZero();
  /// assertThat(new Float(-0.0f)).isNotZero();
  ///
  /// // assertions will fail
  /// assertThat(0.0f).isNotZero();
  /// assertThat(new Float(0.0f)).isNotZero();
  /// assertThat(-0.0f).isNotZero();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to zero.
  @Override
  public SELF isNotZero() {
    if (isPrimitive) assertIsPrimitiveNonZero();
    else if (NEGATIVE_ZERO.equals(actual)) return myself;
    else floats.assertIsNotZero(info, actual);
    return myself;
  }

  /// {@inheritDoc}
  @Override
  public SELF isOne() {
    floats.assertIsOne(info, actual);
    return myself;
  }

  /// {@inheritDoc}
  @Override
  public SELF isPositive() {
    floats.assertIsPositive(info, actual);
    return myself;
  }

  /// {@inheritDoc}
  @Override
  public SELF isNegative() {
    floats.assertIsNegative(info, actual);
    return myself;
  }

  /// {@inheritDoc}
  @Override
  public SELF isNotNegative() {
    floats.assertIsNotNegative(info, actual);
    return myself;
  }

  /// {@inheritDoc}
  @Override
  public SELF isNotPositive() {
    floats.assertIsNotPositive(info, actual);
    return myself;
  }

  /// Verifies that the actual value is equal to the given one.
  ///
  /// Unless a specific comparator has been set (with [usingComparator][#usingComparator(Comparator)]) the equality is
  /// performed with `==` which is slightly different from [Float#equals(Object)] - notably `0.0f == -0.0f`.
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass:
  /// assertThat(1.0f).isEqualTo(1.0f);
  /// assertThat(1f).isEqualTo(1.0f);
  /// assertThat(-0.0f).isEqualTo(0.0f);
  ///
  /// // assertions will fail:
  /// assertThat(0.0f).isEqualTo(1.0f);
  /// assertThat(-1.0f).isEqualTo(1.0f);
  /// ```
  ///
  /// Note that this assertion behaves slightly differently from [#isEqualTo(Float)].
  ///
  /// @param expected the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not equal to the given one.
  public SELF isEqualTo(float expected) {
    if (noCustomComparatorSet()) {
      // use primitive comparison since the parameter is a primitive.
      if (expected == actual) return myself;
      // at this point we know that the assertion failed, if actual and expected are Float.NaN first we want
      // to give a clear error message (we need to use equals to check that as Float.NaN != Float.NaN)
      if (Float.valueOf(expected).equals(Float.NaN) && actual.equals(Float.NaN))
        throw new AssertionError("Actual and expected values were compared with == because expected was a primitive float, the assertion failed as both were Float.NaN and Float.NaN != Float.NaN (as per Float#equals javadoc)");
      // standard error message
      throw Failures.instance().failure(info, shouldBeEqual(actual, expected, info.representation()));
    }
    floats.assertEqual(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual value is equal to the given one using [Float#equals(Object)] semantics where 0.0f is not
  /// equal to -0.0f.
  ///
  /// Examples:
  /// ```java
  /// // assertion will pass:
  /// assertThat(1.0f).isEqualTo(Float.valueOf(1.0f));
  ///
  /// // assertions will fail:
  /// assertThat(0.0f).isEqualTo(Float.valueOf(1.0f));
  /// assertThat(-1.0f).isEqualTo(Float.valueOf(1.0f));
  /// assertThat(-0.0f).isEqualTo(Float.valueOf(0.0f));
  /// ```
  ///
  /// Note that this assertion behaves slightly differently from [#isEqualTo(float)].
  ///
  /// @param expected the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not equal to the given one.
  public SELF isEqualTo(Float expected) {
    // overloaded for javadoc
    return super.isEqualTo(expected);
  }

  /// Verifies that the actual number is close to the given one within the given offset value.
  ///
  /// When _abs(actual - expected) == offset value_, the assertion:
  ///
  /// - **succeeds** when using [Assertions#within(Float)] or [Assertions#offset(Float)]
  /// - **fails** when using [Assertions#byLessThan(Float)] or [Offset#strictOffset(Number)]
  ///
  /// **Breaking change** since 2.9.0/3.9.0: using [Assertions#byLessThan(Float)] implies a **strict** comparison,
  /// use [Assertions#within(Float)] to get the old behavior.
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed
  /// assertThat(8.1f).isCloseTo(8.0f, within(0.2f));
  /// assertThat(8.1f).isCloseTo(8.0f, offset(0.2f)); // alias of within
  /// assertThat(8.1f).isCloseTo(8.0f, byLessThan(0.2f)); // strict
  ///
  /// // assertions succeed when the difference == offset value ...
  /// assertThat(0.1f).isCloseTo(0.0f, within(0.1f));
  /// assertThat(0.1f).isCloseTo(0.0f, offset(0.1f));
  /// // ... except when using byLessThan which implies a strict comparison
  /// assertThat(0.1f).isCloseTo(0.0f, byLessThan(0.1f)); // strict => fail
  ///
  /// // this assertion also fails
  /// assertThat(8.1f).isCloseTo(8.0f, within(0.001f));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param offset the given positive offset.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is not close to the given one.
  // duplicate javadoc of isCloseTo(Float other, Offset<Float> offset but can't define it in super class
  public SELF isCloseTo(final float expected, final Offset<Float> offset) {
    floats.assertIsCloseTo(info, actual, expected, offset);
    return myself;
  }

  /// Verifies that the actual number is not close to the given one by less than the given offset.
  ///
  /// When _abs(actual - expected) == offset value_, the assertion:
  ///
  /// - **succeeds** when using [Assertions#byLessThan(Float)] or [Offset#strictOffset(Number)]
  /// - **fails** when using [Assertions#within(Float)] or [Assertions#offset(Float)]
  ///
  /// **Breaking change** since 2.9.0/3.9.0: using [Assertions#byLessThan(Float)] implies a **strict** comparison,
  /// use [Assertions#within(Float)] to get the old behavior.
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed
  /// assertThat(8.1f).isNotCloseTo(8.0f, byLessThan(0.01f));
  /// assertThat(8.1f).isNotCloseTo(8.0f, within(0.01f));
  /// assertThat(8.1f).isNotCloseTo(8.0f, offset(0.01f));
  /// // diff == offset but isNotCloseTo succeeds as we use byLessThan
  /// assertThat(0.1f).isNotCloseTo(0.0f, byLessThan(0.1f));
  ///
  /// // assertions fail
  /// assertThat(0.1f).isNotCloseTo(0.0f, within(0.1f));
  /// assertThat(0.1f).isNotCloseTo(0.0f, offset(0.1f));
  /// assertThat(8.1f).isNotCloseTo(8.0f, within(0.2f));
  /// assertThat(8.1f).isNotCloseTo(8.0f, offset(0.2f));
  /// assertThat(8.1f).isNotCloseTo(8.0f, byLessThan(0.2f));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param offset the given positive offset.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is close to the given one.
  /// @see Assertions#byLessThan(Float)
  /// @since 2.6.0 / 3.6.0
  // duplicate javadoc of isNotCloseTo(Float other, Offset<Float> offset but can't define it in super class
  public SELF isNotCloseTo(final float expected, final Offset<Float> offset) {
    floats.assertIsNotCloseTo(info, actual, expected, offset);
    return myself;
  }

  /// Verifies that the actual number is close to the given one within the given offset value.
  ///
  /// When _abs(actual - expected) == offset value_, the assertion:
  ///
  /// - **succeeds** when using [Assertions#within(Float)] or [Assertions#offset(Float)]
  /// - **fails** when using [Assertions#byLessThan(Float)] or [Offset#strictOffset(Number)]
  ///
  /// **Breaking change** since 2.9.0/3.9.0: using [Assertions#byLessThan(Float)] implies a **strict** comparison,
  /// use [Assertions#within(Float)] to get the old behavior.
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed
  /// assertThat(8.1f).isCloseTo(8.0f, within(0.2f));
  /// assertThat(8.1f).isCloseTo(8.0f, offset(0.2f)); // alias of within
  /// assertThat(8.1f).isCloseTo(8.0f, byLessThan(0.2f)); // strict
  ///
  /// // assertions succeed when the difference == offset value ...
  /// assertThat(0.1f).isCloseTo(0.0f, within(0.1f));
  /// assertThat(0.1f).isCloseTo(0.0f, offset(0.1f));
  /// // ... except when using byLessThan which implies a strict comparison
  /// assertThat(0.1f).isCloseTo(0.0f, byLessThan(0.1f)); // strict => fail
  ///
  /// // this assertion also fails
  /// assertThat(8.1f).isCloseTo(8.0f, within(0.001f));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param offset the given positive offset.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is not close to the given one.
  @Override
  public SELF isCloseTo(Float expected, Offset<Float> offset) {
    floats.assertIsCloseTo(info, actual, expected, offset);
    return myself;
  }

  /// Verifies that the actual number is not close to the given one by less than the given offset.
  ///
  /// When _abs(actual - expected) == offset value_, the assertion:
  ///
  /// - **succeeds** when using [Assertions#byLessThan(Float)] or [Offset#strictOffset(Number)]
  /// - **fails** when using [Assertions#within(Float)] or [Assertions#offset(Float)]
  ///
  /// **Breaking change** since 2.9.0/3.9.0: using [Assertions#byLessThan(Float)] implies a **strict** comparison,
  /// use [Assertions#within(Float)] to get the old behavior.
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed
  /// assertThat(8.1f).isNotCloseTo(8.0f, byLessThan(0.01f));
  /// assertThat(8.1f).isNotCloseTo(8.0f, within(0.01f));
  /// assertThat(8.1f).isNotCloseTo(8.0f, offset(0.01f));
  /// // diff == offset but isNotCloseTo succeeds as we use byLessThan
  /// assertThat(0.1f).isNotCloseTo(0.0f, byLessThan(0.1f));
  ///
  /// // assertions fail
  /// assertThat(0.1f).isNotCloseTo(0.0f, within(0.1f));
  /// assertThat(0.1f).isNotCloseTo(0.0f, offset(0.1f));
  /// assertThat(8.1f).isNotCloseTo(8.0f, within(0.2f));
  /// assertThat(8.1f).isNotCloseTo(8.0f, offset(0.2f));
  /// assertThat(8.1f).isNotCloseTo(8.0f, byLessThan(0.2f));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param offset the given positive offset.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is close to the given one.
  /// @see Assertions#byLessThan(Float)
  /// @since 2.6.0 / 3.6.0
  @Override
  public SELF isNotCloseTo(Float expected, Offset<Float> offset) {
    floats.assertIsNotCloseTo(info, actual, expected, offset);
    return myself;
  }

  /// Verifies that the actual number is close to the given one within the given percentage.
  /// If difference is equal to the percentage value, assertion is considered valid.
  ///
  /// Example with float:
  /// ```java
  /// // assertions will pass:
  /// assertThat(11.0f).isCloseTo(new Float(10.0f), withinPercentage(20f));
  ///
  /// // if difference is exactly equals to the computed offset (1.0), it's ok
  /// assertThat(11.0f).isCloseTo(new Float(10.0f), withinPercentage(10f));
  ///
  /// // assertion will fail
  /// assertThat(11.0f).isCloseTo(new Float(10.0f), withinPercentage(5f));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param percentage the given positive percentage.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is not close to the given one.
  @Override
  public SELF isCloseTo(Float expected, Percentage percentage) {
    floats.assertIsCloseToPercentage(info, actual, expected, percentage);
    return myself;
  }

  /// Verifies that the actual number is not close to the given one within the given percentage.
  /// If difference is equal to the percentage value, the assertion fails.
  ///
  /// Example with float:
  /// ```java
  /// // assertion will pass:
  /// assertThat(11.0f).isNotCloseTo(new Float(10.0f), withinPercentage(5f));
  ///
  /// // assertions will fail
  /// assertThat(11.0f).isNotCloseTo(new Float(10.0f), withinPercentage(10f));
  /// assertThat(11.0f).isNotCloseTo(new Float(10.0f), withinPercentage(20f));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param percentage the given positive percentage.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is close to the given one.
  /// @since 2.6.0 / 3.6.0
  @Override
  public SELF isNotCloseTo(Float expected, Percentage percentage) {
    floats.assertIsNotCloseToPercentage(info, actual, expected, percentage);
    return myself;
  }

  /// Verifies that the actual number is close to the given one within the given percentage.
  /// If difference is equal to the percentage value, assertion is considered valid.
  ///
  /// Example with float:
  /// ```java
  /// // assertions will pass:
  /// assertThat(11.0f).isCloseTo(10.0f, withinPercentage(20f));
  ///
  /// // if difference is exactly equals to the computed offset (1.0), it's ok
  /// assertThat(11.0f).isCloseTo(10.0f, withinPercentage(10f));
  ///
  /// // assertion will fail
  /// assertThat(11.0f).isCloseTo(10.0f, withinPercentage(5f));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param percentage the given positive percentage.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is not close to the given one.
  public SELF isCloseTo(float expected, Percentage percentage) {
    floats.assertIsCloseToPercentage(info, actual, expected, percentage);
    return myself;
  }

  /// Verifies that the actual number is not close to the given one within the given percentage.
  /// If difference is equal to the percentage value, the assertion fails.
  ///
  /// Example with float:
  /// ```java
  /// // assertion will pass:
  /// assertThat(11.0f).isNotCloseTo(10.0f, withinPercentage(5f));
  ///
  /// // assertions will fail
  /// assertThat(11.0f).isNotCloseTo(10.0f, withinPercentage(10f));
  /// assertThat(11.0f).isNotCloseTo(10.0f, withinPercentage(20f));
  /// ```
  ///
  /// @param expected the given number to compare the actual value to.
  /// @param percentage the given positive percentage.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is close to the given one.
  /// @since 2.6.0 / 3.6.0
  public SELF isNotCloseTo(float expected, Percentage percentage) {
    floats.assertIsNotCloseToPercentage(info, actual, expected, percentage);
    return myself;
  }

  /// Verifies that the actual number is close to the given one within the given offset value.
  ///
  /// This assertion is the same as [#isCloseTo(float, Offset)].
  ///
  /// When _abs(actual - expected) == offset value_, the assertion:
  ///
  /// - **succeeds** when using [Assertions#within(Float)] or [Assertions#offset(Float)]
  /// - **fails** when using [Assertions#byLessThan(Float)] or [Offset#strictOffset(Number)]
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass
  /// assertThat(8.1f).isEqualTo(8.0f, within(0.2f));
  /// assertThat(8.1f).isEqualTo(8.0f, offset(0.2f)); // alias of within
  /// assertThat(8.1f).isEqualTo(8.0f, byLessThan(0.2f)); // strict
  ///
  /// // assertions succeed when the difference == offset value ...
  /// assertThat(0.1f).isEqualTo(0.0f, within(0.1f));
  /// assertThat(0.1f).isEqualTo(0.0f, offset(0.1f));
  /// // ... except when using byLessThan which implies a strict comparison
  /// assertThat(0.1f).isEqualTo(0.0f, byLessThan(0.1f)); // strict => fail
  ///
  /// // this assertion also fails
  /// assertThat(0.1f).isEqualTo(0.0f, within(0.001f));
  /// ```
  ///
  /// @param expected the given value to compare the actual value to.
  /// @param offset the given positive offset.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is not equal to the given one.
  @Override
  public SELF isEqualTo(Float expected, Offset<Float> offset) {
    return isCloseTo(expected, offset);
  }

  /// Verifies that the actual number is close to the given one within the given offset value.
  ///
  /// This assertion is the same as [#isCloseTo(float, Offset)].
  ///
  /// When _abs(actual - expected) == offset value_, the assertion:
  ///
  /// - **succeeds** when using [Assertions#within(Float)] or [Assertions#offset(Float)]
  /// - **fails** when using [Assertions#byLessThan(Float)] or [Offset#strictOffset(Number)]
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass
  /// assertThat(8.1f).isEqualTo(8.0f, within(0.2f));
  /// assertThat(8.1f).isEqualTo(8.0f, offset(0.2f)); // alias of within
  /// assertThat(8.1f).isEqualTo(8.0f, byLessThan(0.2f)); // strict
  ///
  /// // assertions succeed when the difference == offset value ...
  /// assertThat(0.1f).isEqualTo(0.0f, within(0.1f));
  /// assertThat(0.1f).isEqualTo(0.0f, offset(0.1f));
  /// // ... except when using byLessThan which implies a strict comparison
  /// assertThat(0.1f).isEqualTo(0.0f, byLessThan(0.1f)); // strict => fail
  ///
  /// // this assertion also fails
  /// assertThat(0.1f).isEqualTo(0.0f, within(0.001f));
  /// ```
  ///
  /// @param expected the given value to compare the actual value to.
  /// @param offset the given positive offset.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given offset is `null`.
  /// @throws NullPointerException if the expected number is `null`.
  /// @throws AssertionError if the actual value is not equal to the given one.
  public SELF isEqualTo(float expected, Offset<Float> offset) {
    return isCloseTo(expected, offset);
  }

  /// Verifies that the actual value is not equal to the given one.
  ///
  /// Unless a specific comparator has been set (with [usingComparator][#usingComparator(Comparator)]) the equality is
  /// performed with `!=` which is slightly different from [Float#equals(Object)] - notably:
  ///
  /// - `Float.NaN != Float.NaN` but `Float.valueOf(Float.NaN).equals(Float.NaN) == true`
  /// - `0.0f == -0.0f` but `Float.valueOf(0.0f).equals(-0.0f) == false`
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass:
  /// assertThat(0.0f).isNotEqualTo(1.0f);
  /// assertThat(-1.0f).isNotEqualTo(1.0f);
  /// assertThat(Float.NaN).isNotEqualTo(Float.NaN);
  ///
  /// // assertions will fail:
  /// assertThat(1.0f).isNotEqualTo(1.0f);
  /// assertThat(1f).isNotEqualTo(1.0f);
  /// assertThat(0.0f).isNotEqualTo(-0.0f);
  /// ```
  ///
  /// Note that this assertion behaves slightly differently from [#isNotEqualTo(Float)].
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to the given one.
  public SELF isNotEqualTo(float other) {
    if (noCustomComparatorSet()) {
      // use primitive comparison since the parameter is a primitive.
      if (other != actual.doubleValue()) return myself;
      throw Failures.instance().failure(info, shouldNotBeEqual(actual, other));
    }
    floats.assertNotEqual(info, actual, other);
    return myself;
  }

  /// Verifies that the actual value is not equal to the given [Float] using [Float#equals(Object)] semantics where
  ///
  /// - `Float.valueOf(Float.NaN).equals(Float.NaN) == true` but `Float.NaN != Float.NaN`
  /// - `Float.valueOf(0.0f).equals(-0.0f) == false` but `0.0f == -0.0f`
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass:
  /// assertThat(0.0f).isNotEqualTo(Float.valueOf(1.0));
  /// assertThat(-1.0).isNotEqualTo(Float.valueOf(1.0));
  /// assertThat(0.0f).isNotEqualTo(Float.valueOf(-0.0f));
  ///
  /// // assertions will fail:
  /// assertThat(1.0).isNotEqualTo(Float.valueOf(1.0));
  /// assertThat(0.0f).isNotEqualTo(Float.valueOf(0.0f));
  /// assertThat(Float.NaN).isNotEqualTo(Float.valueOf(Float.NaN));
  /// ```
  ///
  /// Note that this assertion behaves slightly differently from [#isNotEqualTo(float)].
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to the given one.
  public SELF isNotEqualTo(Float other) {
    // overloaded for javadoc
    return super.isNotEqualTo(other);
  }

  /// Verifies that the actual value is the same instance as the given one, comparing **references** and not values.
  ///
  /// Primitive values are boxed before being compared: boxing the same value twice is not guaranteed to give the same instance.
  ///
  /// Example:
  /// ```java
  /// // fails: same value but different references
  /// assertThat(1.0f).isSameAs(1.0f);
  ///
  /// // passes: compares the values
  /// assertThat(1.0f).isEqualTo(1.0f);
  /// ```
  ///
  /// @param expected the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual and given values do not refer to the same instance.
  /// @deprecated use [#isEqualTo(float)] to compare values.
  ///             If you really need to compare [Float] references, use [Assertions#assertThatObject(Object)].
  @Override
  @Deprecated
  public SELF isSameAs(Object expected) {
    return super.isSameAs(expected);
  }

  /// Verifies that the actual value is not the same instance as the given one, comparing **references** and not values.
  ///
  /// Primitive values are boxed before being compared: boxing the same value twice is not guaranteed to give the same instance.
  ///
  /// Example:
  /// ```java
  /// // passes although the values are equal: different references
  /// assertThat(1.0f).isNotSameAs(1.0f);
  ///
  /// // fails as expected: compares the values
  /// assertThat(1.0f).isNotEqualTo(1.0f);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual and given values refer to the same instance.
  /// @deprecated use [#isNotEqualTo(float)] to compare values.
  ///             If you really need to compare [Float] references, use [Assertions#assertThatObject(Object)].
  @Override
  @Deprecated
  public SELF isNotSameAs(Object other) {
    return super.isNotSameAs(other);
  }

  /// Verifies that the actual value is less than the given one.
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass:
  /// assertThat(1.0f).isLessThan(2.0f);
  /// assertThat(1.0f).isLessThan(1.01f);
  ///
  /// // assertions will fail:
  /// assertThat(2.0f).isLessThan(1.0f);
  /// assertThat(1.0f).isLessThan(1.0f);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to or greater than the given one.
  public SELF isLessThan(float other) {
    floats.assertLessThan(info, actual, other);
    return myself;
  }

  /// Verifies that the actual value is less than or equal to the given one.
  ///
  /// Unless a specific comparator has been set (with [usingComparator][#usingComparator(Comparator)])
  /// this assertion will use `<=` semantics where notably `0.0` == `-0.0`.
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass:
  /// assertThat(-1.0f).isLessThanOrEqualTo(1.0f);
  /// assertThat(1.0f).isLessThanOrEqualTo(1.0f);
  /// // 0.0f == -0.0f
  /// assertThat(-0.0f).isLessThanOrEqualTo(0.0f);
  /// assertThat(0.0f).isLessThanOrEqualTo(-0.0f);
  ///
  /// // assertion will fail:
  /// assertThat(2.0f).isLessThanOrEqualTo(1.0f);
  /// ```
  ///
  /// Note that this assertion behaves differently from [#isLessThanOrEqualTo(Float)] which uses
  /// [Float#compareTo(Float)] semantics.
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is greater than the given one.
  public SELF isLessThanOrEqualTo(float other) {
    if (noCustomComparatorSet()) {
      // use primitive comparison since the parameter is a primitive.
      if (actual <= other) return myself;
      throw Failures.instance().failure(info, shouldBeLessOrEqual(actual, other));
    }
    floats.assertLessThanOrEqualTo(info, actual, other);
    return myself;
  }

  /// Verifies that the actual value is less than or equal to the given one using [Float#compareTo(Float)] semantics
  /// where notably `-0.0` is **strictly** less than `0.0`.
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass:
  /// assertThat(-1.0f).isLessThanOrEqualTo(Float.valueOf(1.0f));
  /// assertThat(1.0f).isLessThanOrEqualTo(Float.valueOf(1.0f));
  /// assertThat(-0.0f).isLessThanOrEqualTo(Float.valueOf(0.0f));
  ///
  /// // assertions will fail:
  /// assertThat(2.0f).isLessThanOrEqualTo(Float.valueOf(1.0f));
  /// // 0.0f is not considered equal to -0.0f
  /// assertThat(0.0f).isLessThanOrEqualTo(Float.valueOf(-0.0f));
  /// ```
  ///
  /// Note that this assertion behaves differently from [#isLessThanOrEqualTo(float)] which uses
  /// [Float#compareTo(Float)] semantics.
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is greater than the given one.
  @Override
  public SELF isLessThanOrEqualTo(Float other) {
    // overridden for javadoc
    return super.isLessThanOrEqualTo(other);
  }

  /// Verifies that the actual value is greater than the given one.
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass:
  /// assertThat(2.0f).isGreaterThan(1.0f);
  /// assertThat(2.0f).isGreaterThan(1.99f);
  ///
  /// // assertions will fail:
  /// assertThat(1.0f).isGreaterThan(1.0f);
  /// assertThat(1.0f).isGreaterThan(2.0f);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to or less than the given one.
  public SELF isGreaterThan(float other) {
    floats.assertGreaterThan(info, actual, other);
    return myself;
  }

  /// Verifies that the actual value is greater than or equal to the given one.
  ///
  /// Unless a specific comparator has been set (with [usingComparator][#usingComparator(Comparator)])
  /// this assertion will use `>=` semantics where notably `0.0f` == `-0.0f`.
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass:
  /// assertThat(2.0f).isGreaterThanOrEqualTo(1.0f);
  /// assertThat(1.0f).isGreaterThanOrEqualTo(1.0f);
  /// assertThat(0.0f).isGreaterThanOrEqualTo(-0.0f);
  ///
  /// // assertion will fail:
  /// assertThat(1.0f).isGreaterThanOrEqualTo(2.0f);
  /// ```
  ///
  /// Note that this assertion behaves differently from [#isGreaterThanOrEqualTo(Float)] which uses
  /// [Float#compareTo(Float)] semantics.
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is less than the given one.
  public SELF isGreaterThanOrEqualTo(float other) {
    if (noCustomComparatorSet()) {
      // use primitive comparison since the parameter is a primitive.
      if (actual >= other) return myself;
      throw Failures.instance().failure(info, shouldBeGreaterOrEqual(actual, other));
    }
    floats.assertGreaterThanOrEqualTo(info, actual, other);
    return myself;
  }

  /// Verifies that the actual value is greater than or equal to the given one using [Float#compareTo(Float)] semantics
  /// where notably `0.0f` is **strictly** greater than `-0.0f`.
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass:
  /// assertThat(2.0f).isGreaterThanOrEqualTo(Float.valueOf(1.0f));
  /// assertThat(1.0f).isGreaterThanOrEqualTo(Float.valueOf(1.0f));
  /// assertThat(0.0f).isGreaterThanOrEqualTo(Float.valueOf(-0.0f));
  ///
  /// // assertions will fail:
  /// assertThat(1.0f).isGreaterThanOrEqualTo(Float.valueOf(2.0f));
  /// // 0.0f is not considered equal to -0.0f
  /// assertThat(-0.0f).isGreaterThanOrEqualTo(Float.valueOf(0.0f));
  /// ```
  ///
  /// Note that this assertion behaves differently from [#isGreaterThanOrEqualTo(float)] which uses `>=` semantics.
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is less than the given one.
  @Override
  public SELF isGreaterThanOrEqualTo(Float other) {
    // overridden for javadoc
    return super.isGreaterThanOrEqualTo(other);
  }

  /// Verifies that the actual value is in \[start, end] range (start included, end included).
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass
  /// assertThat(1f).isBetween(-1f, 2f);
  /// assertThat(1f).isBetween(1f, 2f);
  /// assertThat(1f).isBetween(0f, 1f);
  ///
  /// // assertion will fail
  /// assertThat(1f).isBetween(2f, 3f);
  /// ```
  /// 
  @Override
  public SELF isBetween(Float start, Float end) {
    floats.assertIsBetween(info, actual, start, end);
    return myself;
  }

  /// Verifies that the actual value is in `]start, end[` range (start excluded, end excluded).
  ///
  /// Examples:
  /// ```java
  /// // assertion will pass
  /// assertThat(1f).isStrictlyBetween(-1f, 2f);
  ///
  /// // assertions will fail
  /// assertThat(1f).isStrictlyBetween(1f, 2f);
  /// assertThat(1f).isStrictlyBetween(0f, 1f);
  /// assertThat(1f).isStrictlyBetween(2f, 3f);
  /// ```
  /// 
  @Override
  public SELF isStrictlyBetween(Float start, Float end) {
    floats.assertIsStrictlyBetween(info, actual, start, end);
    return myself;
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super Float> customComparator) {
    return usingComparator(customComparator, null);
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super Float> customComparator, String customComparatorDescription) {
    floats = new Floats(new ComparatorBasedComparisonStrategy(customComparator, customComparatorDescription));
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    floats = Floats.instance();
    return super.usingDefaultComparator();
  }

  private boolean noCustomComparatorSet() {
    return floats.getComparator() == null;
  }

  /// Verifies that the float value is a finite floating-point value.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds
  /// assertThat(1.0f).isFinite();
  ///
  /// // assertions fail
  /// assertThat(Float.NaN).isFinite();
  /// assertThat(Float.NEGATIVE_INFINITY).isFinite();
  /// assertThat(Float.POSITIVE_INFINITY).isFinite();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is not a finite floating-point value.
  /// @throws AssertionError if the actual value is null.
  /// @see #isNotFinite()
  /// @see #isInfinite()
  /// @see #isNaN()
  /// @see java.lang.Float#isFinite(float)
  /// @since 3.19.0
  @Override
  public SELF isFinite() {
    floats.assertIsFinite(info, actual);
    return myself;
  }

  /// Verifies that the float value is not a finite floating-point value.
  ///
  /// Note that 'not finite' is not equivalent to infinite as `NaN` is neither finite or infinite.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat(Float.POSITIVE_INFINITY).isNotFinite();
  /// assertThat(Float.NEGATIVE_INFINITY).isNotFinite();
  /// assertThat(Float.NaN).isNotFinite();
  ///
  /// // assertion fails
  /// assertThat(1.0f).isNotFinite();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is a finite floating-point value.
  /// @throws AssertionError if the actual value is null.
  /// @see #isFinite()
  /// @see #isInfinite()
  /// @see #isNaN()
  /// @see java.lang.Float#isFinite(float)
  /// @since 3.20.0
  @Override
  public SELF isNotFinite() {
    floats.assertIsNotFinite(info, actual);
    return myself;
  }

  /// Verifies that the float value represents positive infinity or negative infinity.
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed
  /// assertThat(Float.NEGATIVE_INFINITY).isInfinite();
  /// assertThat(Float.POSITIVE_INFINITY).isInfinite();
  ///
  /// // assertions fail
  /// assertThat(1.0f).isInfinite();
  /// assertThat(Float.NaN).isInfinite();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value represents neither positive infinity nor negative infinity.
  /// @throws AssertionError if the actual value is null.
  /// @see #isNotInfinite()
  /// @see #isFinite()
  /// @see #isNaN()
  /// @see java.lang.Float#isInfinite(float)
  /// @since 3.19.0
  @Override
  public SELF isInfinite() {
    floats.assertIsInfinite(info, actual);
    return myself;
  }

  /// Verifies that the float value represents neither positive infinity nor negative infinity.
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed
  /// assertThat(1.0f).isNotInfinite();
  /// assertThat(Float.NaN).isNotInfinite();
  ///
  /// // assertions fail
  /// assertThat(Float.POSITIVE_INFINITY).isNotInfinite();
  /// assertThat(Float.NEGATIVE_INFINITY).isNotInfinite();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value represents positive infinity or negative infinity.
  /// @throws AssertionError if the actual value is null.
  /// @see #isInfinite()
  /// @see #isFinite()
  /// @see #isNaN()
  /// @see java.lang.Float#isInfinite(float)
  /// @since 3.20.0
  @Override
  public SELF isNotInfinite() {
    floats.assertIsNotInfinite(info, actual);
    return myself;
  }
}
