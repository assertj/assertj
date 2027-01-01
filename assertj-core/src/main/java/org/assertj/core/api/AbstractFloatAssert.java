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
import static org.assertj.core.error.ShouldBeGreater.shouldBeGreater;
import static org.assertj.core.error.ShouldBeGreaterOrEqual.shouldBeGreaterOrEqual;
import static org.assertj.core.error.ShouldBeLess.shouldBeLess;
import static org.assertj.core.error.ShouldBeLessOrEqual.shouldBeLessOrEqual;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.internal.ComparableAssertions.assertEqual;
import static org.assertj.core.internal.ComparableAssertions.assertGreaterThan;
import static org.assertj.core.internal.ComparableAssertions.assertGreaterThanOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertIsBetween;
import static org.assertj.core.internal.ComparableAssertions.assertIsStrictlyBetween;
import static org.assertj.core.internal.ComparableAssertions.assertLessThan;
import static org.assertj.core.internal.ComparableAssertions.assertLessThanOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertNotEqual;
import static org.assertj.core.internal.NumberAssertions.assertIsCloseTo;
import static org.assertj.core.internal.NumberAssertions.assertIsCloseToPercentage;
import static org.assertj.core.internal.NumberAssertions.assertIsFinite;
import static org.assertj.core.internal.NumberAssertions.assertIsInfinite;
import static org.assertj.core.internal.NumberAssertions.assertIsNaN;
import static org.assertj.core.internal.NumberAssertions.assertIsNegative;
import static org.assertj.core.internal.NumberAssertions.assertIsNotCloseTo;
import static org.assertj.core.internal.NumberAssertions.assertIsNotCloseToPercentage;
import static org.assertj.core.internal.NumberAssertions.assertIsNotFinite;
import static org.assertj.core.internal.NumberAssertions.assertIsNotInfinite;
import static org.assertj.core.internal.NumberAssertions.assertIsNotNaN;
import static org.assertj.core.internal.NumberAssertions.assertIsNotNegative;
import static org.assertj.core.internal.NumberAssertions.assertIsNotPositive;
import static org.assertj.core.internal.NumberAssertions.assertIsOne;
import static org.assertj.core.internal.NumberAssertions.assertIsPositive;

import java.util.Comparator;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.data.Offset;
import org.assertj.core.data.Percentage;
import org.assertj.core.error.AssertionErrorCreator;
import org.assertj.core.internal.NumberType;

/**
 * Base class for all implementations of assertions for {@link Float}s.
 *
 * @param <SELF> the "self" type of this assertion class. Please read &quot;<a href="https://bit.ly/1IZIRcY"
 *          target="_blank">Emulating 'self types' using Java Generics to simplify fluent API implementation</a>&quot;
 *          for more details.
 *
 * @author Drummond Dawson
 * @author Yvonne Wang
 * @author Alex Ruiz
 * @author Ansgar Konermann
 * @author Mikhail Mazursky
 * @author Nicolas François
 * @author Jin Kwon
 */
public abstract class AbstractFloatAssert<SELF extends AbstractFloatAssert<SELF>> extends AbstractComparableAssert<SELF, Float>
    implements FloatingPointNumberAssert<SELF, Float> {

  /**
   * Creates a new assertion for a boxed {@link Float}.
   *
   * @param actual the actual value to verify
   * @param selfType the type of the concrete assertion
   */
  protected AbstractFloatAssert(Float actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /**
   * Creates a new assertion for a primitive {@code float}.
   *
   * @param actual the actual value to verify
   * @param selfType the type of the concrete assertion
   */
  public AbstractFloatAssert(float actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /** {@inheritDoc} */
  @Override
  public SELF isNaN() {
    return executeAssertion(() -> assertIsNaN(info, NumberType.FLOAT, actual));
  }

  /** {@inheritDoc} */
  @Override
  public SELF isNotNaN() {
    return executeAssertion(() -> assertIsNotNaN(info, NumberType.FLOAT, actual));
  }

  /// Verifies that the actual value is equal to zero.
  ///
  /// The value is compared with `==` so, as for primitives, `-0.0f` is zero whether the actual value is a primitive or a
  /// boxed `Float`.
  /// This assertion does not use the comparator set with [usingComparator][#usingComparator(Comparator)].
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed:
  /// assertThat(0.0f).isZero();
  /// assertThat(-0.0f).isZero();
  /// assertThat(Float.valueOf(-0.0f)).isZero();
  ///
  /// // assertions fail:
  /// assertThat(3.142f).isZero();
  /// assertThat(Float.NaN).isZero();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not equal to zero.
  @Override
  public SELF isZero() {
    return executeAssertion(() -> {
      isNotNull();
      if (actual == 0.0f) return;
      throw AssertionErrorCreator.instance().assertionError(info, shouldBeEqual(actual, 0.0f, info.representation()));
    });
  }

  /// Verifies that the actual value is not equal to zero.
  ///
  /// The value is compared with `==` so, as for primitives, `-0.0f` is zero whether the actual value is a primitive or a
  /// boxed `Float`.
  /// This assertion does not use the comparator set with [usingComparator][#usingComparator(Comparator)].
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed:
  /// assertThat(3.142f).isNotZero();
  /// assertThat(Float.NaN).isNotZero();
  ///
  /// // assertions fail:
  /// assertThat(0.0f).isNotZero();
  /// assertThat(-0.0f).isNotZero();
  /// assertThat(Float.valueOf(-0.0f)).isNotZero();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to zero.
  @Override
  public SELF isNotZero() {
    return executeAssertion(() -> {
      isNotNull();
      if (actual != 0.0f) return;
      throw AssertionErrorCreator.instance().assertionError(info, shouldNotBeEqual(actual, 0.0f));
    });
  }

  /** {@inheritDoc} */
  @Override
  public SELF isOne() {
    return executeAssertion(() -> assertIsOne(info, NumberType.FLOAT, actual));
  }

  /// Verifies that the actual value is positive.
  ///
  /// Unless a specific comparator has been set (with [usingComparator][#usingComparator(Comparator)]) this assertion
  /// uses `>` semantics: `-0.0f` and `0.0f` are zero hence not positive, and `NaN` is not positive.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(1f).isPositive();
  ///
  /// // assertions fail:
  /// assertThat(0.0f).isPositive();
  /// assertThat(-1f).isPositive();
  /// assertThat(Float.NaN).isPositive();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not positive.
  @Override
  public SELF isPositive() {
    return executeAssertion(() -> {
      if (noCustomComparatorSet()) {
        isNotNull();
        if (actual > 0.0f) return;
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeGreater(actual, 0.0f));
      }
      assertIsPositive(info, comparisonStrategy, NumberType.FLOAT, actual);
    });
  }

  /// Verifies that the actual value is negative.
  ///
  /// Unless a specific comparator has been set (with [usingComparator][#usingComparator(Comparator)]) this assertion
  /// uses `<` semantics: `-0.0f` and `0.0f` are zero hence not negative, and `NaN` is not negative.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(-1f).isNegative();
  ///
  /// // assertions fail:
  /// assertThat(-0.0f).isNegative();
  /// assertThat(1f).isNegative();
  /// assertThat(Float.NaN).isNegative();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not negative.
  @Override
  public SELF isNegative() {
    return executeAssertion(() -> {
      if (noCustomComparatorSet()) {
        isNotNull();
        if (actual < 0.0f) return;
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeLess(actual, 0.0f));
      }
      assertIsNegative(info, comparisonStrategy, NumberType.FLOAT, actual);
    });
  }

  /// Verifies that the actual value is not negative, i.e. it is zero or positive.
  ///
  /// Unless a specific comparator has been set (with [usingComparator][#usingComparator(Comparator)]) this assertion
  /// uses `>=` semantics: `-0.0f` and `0.0f` are zero hence not negative, and `NaN` fails as it is neither zero nor positive.
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed:
  /// assertThat(1f).isNotNegative();
  /// assertThat(-0.0f).isNotNegative();
  ///
  /// // assertions fail:
  /// assertThat(-1f).isNotNegative();
  /// assertThat(Float.NaN).isNotNegative();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is negative or `NaN`.
  @Override
  public SELF isNotNegative() {
    return executeAssertion(() -> {
      if (noCustomComparatorSet()) {
        isNotNull();
        if (actual >= 0.0f) return;
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeGreaterOrEqual(actual, 0.0f));
      }
      assertIsNotNegative(info, comparisonStrategy, NumberType.FLOAT, actual);
    });
  }

  /// Verifies that the actual value is not positive, i.e. it is zero or negative.
  ///
  /// Unless a specific comparator has been set (with [usingComparator][#usingComparator(Comparator)]) this assertion
  /// uses `<=` semantics: `-0.0f` and `0.0f` are zero hence not positive, and `NaN` fails as it is neither zero nor negative.
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed:
  /// assertThat(-1f).isNotPositive();
  /// assertThat(0.0f).isNotPositive();
  ///
  /// // assertions fail:
  /// assertThat(1f).isNotPositive();
  /// assertThat(Float.NaN).isNotPositive();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is positive or `NaN`.
  @Override
  public SELF isNotPositive() {
    return executeAssertion(() -> {
      if (noCustomComparatorSet()) {
        isNotNull();
        if (actual <= 0.0f) return;
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeLessOrEqual(actual, 0.0f));
      }
      assertIsNotPositive(info, comparisonStrategy, NumberType.FLOAT, actual);
    });
  }

  /**
   * Verifies that the actual value is equal to the given one.
   * <p>
   * Unless a specific comparator has been set (with {@link #usingComparator(Comparator) usingComparator}) the equality is performed
   * with {@code ==} which is slightly different from {@link Float#equals(Object)} - notably {@code 0.0f == -0.0f}.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(1.0f).isEqualTo(1.0f);
   * assertThat(1f).isEqualTo(1.0f);
   * assertThat(-0.0f).isEqualTo(0.0f);
   *
   * // assertions will fail:
   * assertThat(0.0f).isEqualTo(1.0f);
   * assertThat(-1.0f).isEqualTo(1.0f);</code></pre>
   * <p>
   * Note that this assertion behaves slightly differently from {@link #isEqualTo(Float)}.
   *
   * @param expected the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is not equal to the given one.
   */
  public SELF isEqualTo(float expected) {
    return executeAssertion(() -> {
      if (noCustomComparatorSet()) {
        isNotNull();
        // use primitive comparison since the parameter is a primitive.
        if (expected == actual) return;
        // at this point we know that the assertion failed, if actual and expected are Float.NaN first we want
        // to give a clear error message (we need to use equals to check that as Float.NaN != Float.NaN)
        if (Float.valueOf(expected).equals(Float.NaN) && actual.equals(Float.NaN))
          throw AssertionErrorCreator.instance()
                                     .assertionError("Actual and expected values were compared with == because expected was a primitive float, the assertion failed as both were Float.NaN and Float.NaN != Float.NaN (as per Float#equals javadoc)");
        // standard error message
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeEqual(actual, expected, info.representation()));
      }
      assertEqual(info, comparisonStrategy, actual, expected);
    });
  }

  /**
   * Verifies that the actual value is equal to the given one using {@link Float#equals(Object)} semantics where 0.0f is not equal to -0.0f.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertion will pass:
   * assertThat(1.0f).isEqualTo(Float.valueOf(1.0f));
   *
   * // assertions will fail:
   * assertThat(0.0f).isEqualTo(Float.valueOf(1.0f));
   * assertThat(-1.0f).isEqualTo(Float.valueOf(1.0f));
   * assertThat(-0.0f).isEqualTo(Float.valueOf(0.0f));</code></pre>
   * <p>
   * Note that this assertion behaves slightly differently from {@link #isEqualTo(float)}.
   *
   * @param expected the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is not equal to the given one.
   */
  public SELF isEqualTo(Float expected) {
    // overloaded for javadoc
    return super.isEqualTo(expected);
  }

  /**
   * Verifies that the actual number is close to the given one within the given offset value.
   * <p>
   * When <i>abs(actual - expected) == offset value</i>, the assertion:
   * <ul>
   * <li><b>succeeds</b> when using {@link Assertions#within(Float)} or {@link Assertions#offset(Float)}</li>
   * <li><b>fails</b> when using {@link Assertions#byLessThan(Float)} or {@link Offset#strictOffset(Number)}</li>
   * </ul>
   * <p>
   * <b>Breaking change</b> since 2.9.0/3.9.0: using {@link Assertions#byLessThan(Float)} implies a <b>strict</b> comparison,
   * use {@link Assertions#within(Float)} to get the old behavior.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions succeed
   * assertThat(8.1f).isCloseTo(8.0f, within(0.2f));
   * assertThat(8.1f).isCloseTo(8.0f, offset(0.2f)); // alias of within
   * assertThat(8.1f).isCloseTo(8.0f, byLessThan(0.2f)); // strict
   *
   * // assertions succeed when the difference == offset value ...
   * assertThat(0.1f).isCloseTo(0.0f, within(0.1f));
   * assertThat(0.1f).isCloseTo(0.0f, offset(0.1f));
   * // ... except when using byLessThan which implies a strict comparison
   * assertThat(0.1f).isCloseTo(0.0f, byLessThan(0.1f)); // strict =&gt; fail
   *
   * // this assertion also fails
   * assertThat(8.1f).isCloseTo(8.0f, within(0.001f));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param offset the given positive offset.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is not close to the given one.
   */
  // duplicate javadoc of isCloseTo(Float other, Offset<Float> offset but can't define it in super class
  public SELF isCloseTo(final float expected, final Offset<Float> offset) {
    return executeAssertion(() -> assertIsCloseTo(info, NumberType.FLOAT, actual, expected, offset));
  }

  /**
   * Verifies that the actual number is not close to the given one by less than the given offset.<br>
   * <p>
   * When <i>abs(actual - expected) == offset value</i>, the assertion:
   * <ul>
   * <li><b>succeeds</b> when using {@link Assertions#byLessThan(Float)} or {@link Offset#strictOffset(Number)}</li>
   * <li><b>fails</b> when using {@link Assertions#within(Float)} or {@link Assertions#offset(Float)}</li>
   * </ul>
   * <p>
   * <b>Breaking change</b> since 2.9.0/3.9.0: using {@link Assertions#byLessThan(Float)} implies a <b>strict</b> comparison,
   * use {@link Assertions#within(Float)} to get the old behavior.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions succeed
   * assertThat(8.1f).isNotCloseTo(8.0f, byLessThan(0.01f));
   * assertThat(8.1f).isNotCloseTo(8.0f, within(0.01f));
   * assertThat(8.1f).isNotCloseTo(8.0f, offset(0.01f));
   * // diff == offset but isNotCloseTo succeeds as we use byLessThan
   * assertThat(0.1f).isNotCloseTo(0.0f, byLessThan(0.1f));
   *
   * // assertions fail
   * assertThat(0.1f).isNotCloseTo(0.0f, within(0.1f));
   * assertThat(0.1f).isNotCloseTo(0.0f, offset(0.1f));
   * assertThat(8.1f).isNotCloseTo(8.0f, within(0.2f));
   * assertThat(8.1f).isNotCloseTo(8.0f, offset(0.2f));
   * assertThat(8.1f).isNotCloseTo(8.0f, byLessThan(0.2f));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param offset the given positive offset.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is close to the given one.
   * @see Assertions#byLessThan(Float)
   * @since 2.6.0 / 3.6.0
   */
  // duplicate javadoc of isNotCloseTo(Float other, Offset<Float> offset but can't define it in super class
  public SELF isNotCloseTo(final float expected, final Offset<Float> offset) {
    return executeAssertion(() -> assertIsNotCloseTo(info, NumberType.FLOAT, actual, expected, offset));
  }

  /**
   * Verifies that the actual number is close to the given one within the given offset value.
   * <p>
   * When <i>abs(actual - expected) == offset value</i>, the assertion:
   * <ul>
   * <li><b>succeeds</b> when using {@link Assertions#within(Float)} or {@link Assertions#offset(Float)}</li>
   * <li><b>fails</b> when using {@link Assertions#byLessThan(Float)} or {@link Offset#strictOffset(Number)}</li>
   * </ul>
   * <p>
   * <b>Breaking change</b> since 2.9.0/3.9.0: using {@link Assertions#byLessThan(Float)} implies a <b>strict</b> comparison,
   * use {@link Assertions#within(Float)} to get the old behavior.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions succeed
   * assertThat(8.1f).isCloseTo(8.0f, within(0.2f));
   * assertThat(8.1f).isCloseTo(8.0f, offset(0.2f)); // alias of within
   * assertThat(8.1f).isCloseTo(8.0f, byLessThan(0.2f)); // strict
   *
   * // assertions succeed when the difference == offset value ...
   * assertThat(0.1f).isCloseTo(0.0f, within(0.1f));
   * assertThat(0.1f).isCloseTo(0.0f, offset(0.1f));
   * // ... except when using byLessThan which implies a strict comparison
   * assertThat(0.1f).isCloseTo(0.0f, byLessThan(0.1f)); // strict =&gt; fail
   *
   * // this assertion also fails
   * assertThat(8.1f).isCloseTo(8.0f, within(0.001f));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param offset the given positive offset.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is not close to the given one.
   */
  @Override
  public SELF isCloseTo(Float expected, Offset<Float> offset) {
    return executeAssertion(() -> assertIsCloseTo(info, NumberType.FLOAT, actual, expected, offset));
  }

  /**
   * Verifies that the actual number is not close to the given one by less than the given offset.<br>
   * <p>
   * When <i>abs(actual - expected) == offset value</i>, the assertion:
   * <ul>
   * <li><b>succeeds</b> when using {@link Assertions#byLessThan(Float)} or {@link Offset#strictOffset(Number)}</li>
   * <li><b>fails</b> when using {@link Assertions#within(Float)} or {@link Assertions#offset(Float)}</li>
   * </ul>
   * <p>
   * <b>Breaking change</b> since 2.9.0/3.9.0: using {@link Assertions#byLessThan(Float)} implies a <b>strict</b> comparison,
   * use {@link Assertions#within(Float)} to get the old behavior.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions succeed
   * assertThat(8.1f).isNotCloseTo(8.0f, byLessThan(0.01f));
   * assertThat(8.1f).isNotCloseTo(8.0f, within(0.01f));
   * assertThat(8.1f).isNotCloseTo(8.0f, offset(0.01f));
   * // diff == offset but isNotCloseTo succeeds as we use byLessThan
   * assertThat(0.1f).isNotCloseTo(0.0f, byLessThan(0.1f));
   *
   * // assertions fail
   * assertThat(0.1f).isNotCloseTo(0.0f, within(0.1f));
   * assertThat(0.1f).isNotCloseTo(0.0f, offset(0.1f));
   * assertThat(8.1f).isNotCloseTo(8.0f, within(0.2f));
   * assertThat(8.1f).isNotCloseTo(8.0f, offset(0.2f));
   * assertThat(8.1f).isNotCloseTo(8.0f, byLessThan(0.2f));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param offset the given positive offset.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is close to the given one.
   * @see Assertions#byLessThan(Float)
   * @since 2.6.0 / 3.6.0
   */
  @Override
  public SELF isNotCloseTo(Float expected, Offset<Float> offset) {
    return executeAssertion(() -> assertIsNotCloseTo(info, NumberType.FLOAT, actual, expected, offset));
  }

  /**
   * Verifies that the actual number is close to the given one within the given percentage.<br>
   * If difference is equal to the percentage value, assertion is considered valid.
   * <p>
   * Example with float:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(11.0f).isCloseTo(new Float(10.0f), withinPercentage(20f));
   *
   * // if difference is exactly equals to the computed offset (1.0), it's ok
   * assertThat(11.0f).isCloseTo(new Float(10.0f), withinPercentage(10f));
   *
   * // assertion will fail
   * assertThat(11.0f).isCloseTo(new Float(10.0f), withinPercentage(5f));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param percentage the given positive percentage.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is not close to the given one.
   */
  @Override
  public SELF isCloseTo(Float expected, Percentage percentage) {
    return executeAssertion(() -> assertIsCloseToPercentage(info, NumberType.FLOAT, actual, expected,
                                                            percentage));
  }

  /**
   * Verifies that the actual number is not close to the given one within the given percentage.<br>
   * If difference is equal to the percentage value, the assertion fails.
   * <p>
   * Example with float:
   * <pre><code class='java'> // assertion will pass:
   * assertThat(11.0f).isNotCloseTo(new Float(10.0f), withinPercentage(5f));
   *
   * // assertions will fail
   * assertThat(11.0f).isNotCloseTo(new Float(10.0f), withinPercentage(10f));
   * assertThat(11.0f).isNotCloseTo(new Float(10.0f), withinPercentage(20f));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param percentage the given positive percentage.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is close to the given one.
   * @since 2.6.0 / 3.6.0
   */
  @Override
  public SELF isNotCloseTo(Float expected, Percentage percentage) {
    return executeAssertion(() -> assertIsNotCloseToPercentage(info, NumberType.FLOAT, actual, expected,
                                                               percentage));
  }

  /**
   * Verifies that the actual number is close to the given one within the given percentage.<br>
   * If difference is equal to the percentage value, assertion is considered valid.
   * <p>
   * Example with float:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(11.0f).isCloseTo(10.0f, withinPercentage(20f));
   *
   * // if difference is exactly equals to the computed offset (1.0), it's ok
   * assertThat(11.0f).isCloseTo(10.0f, withinPercentage(10f));
   *
   * // assertion will fail
   * assertThat(11.0f).isCloseTo(10.0f, withinPercentage(5f));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param percentage the given positive percentage.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is not close to the given one.
   */
  public SELF isCloseTo(float expected, Percentage percentage) {
    return executeAssertion(() -> assertIsCloseToPercentage(info, NumberType.FLOAT, actual, expected,
                                                            percentage));
  }

  /**
   * Verifies that the actual number is not close to the given one within the given percentage.<br>
   * If difference is equal to the percentage value, the assertion fails.
   * <p>
   * Example with float:
   * <pre><code class='java'> // assertion will pass:
   * assertThat(11.0f).isNotCloseTo(10.0f, withinPercentage(5f));
   *
   * // assertions will fail
   * assertThat(11.0f).isNotCloseTo(10.0f, withinPercentage(10f));
   * assertThat(11.0f).isNotCloseTo(10.0f, withinPercentage(20f));</code></pre>
   *
   * @param expected the given number to compare the actual value to.
   * @param percentage the given positive percentage.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is close to the given one.
   * @since 2.6.0 / 3.6.0
   */
  public SELF isNotCloseTo(float expected, Percentage percentage) {
    return executeAssertion(() -> assertIsNotCloseToPercentage(info, NumberType.FLOAT, actual, expected,
                                                               percentage));
  }

  /**
   * Verifies that the actual number is close to the given one within the given offset value.
   * <p>
   * This assertion is the same as {@link #isCloseTo(float, Offset)}.
   * <p>
   * When <i>abs(actual - expected) == offset value</i>, the assertion:
   * <ul>
   * <li><b>succeeds</b> when using {@link Assertions#within(Float)} or {@link Assertions#offset(Float)}</li>
   * <li><b>fails</b> when using {@link Assertions#byLessThan(Float)} or {@link Offset#strictOffset(Number)}</li>
   * </ul>
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass
   * assertThat(8.1f).isEqualTo(8.0f, within(0.2f));
   * assertThat(8.1f).isEqualTo(8.0f, offset(0.2f)); // alias of within
   * assertThat(8.1f).isEqualTo(8.0f, byLessThan(0.2f)); // strict
   *
   * // assertions succeed when the difference == offset value ...
   * assertThat(0.1f).isEqualTo(0.0f, within(0.1f));
   * assertThat(0.1f).isEqualTo(0.0f, offset(0.1f));
   * // ... except when using byLessThan which implies a strict comparison
   * assertThat(0.1f).isEqualTo(0.0f, byLessThan(0.1f)); // strict =&gt; fail
   *
   * // this assertion also fails
   * assertThat(0.1f).isEqualTo(0.0f, within(0.001f));</code></pre>
   *
   * @param expected the given value to compare the actual value to.
   * @param offset the given positive offset.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is not equal to the given one.
   */
  @Override
  public SELF isEqualTo(Float expected, Offset<Float> offset) {
    return isCloseTo(expected, offset);
  }

  /**
   * Verifies that the actual number is close to the given one within the given offset value.
   * <p>
   * This assertion is the same as {@link #isCloseTo(float, Offset)}.
   * <p>
   * When <i>abs(actual - expected) == offset value</i>, the assertion:
   * <ul>
   * <li><b>succeeds</b> when using {@link Assertions#within(Float)} or {@link Assertions#offset(Float)}</li>
   * <li><b>fails</b> when using {@link Assertions#byLessThan(Float)} or {@link Offset#strictOffset(Number)}</li>
   * </ul>
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass
   * assertThat(8.1f).isEqualTo(8.0f, within(0.2f));
   * assertThat(8.1f).isEqualTo(8.0f, offset(0.2f)); // alias of within
   * assertThat(8.1f).isEqualTo(8.0f, byLessThan(0.2f)); // strict
   *
   * // assertions succeed when the difference == offset value ...
   * assertThat(0.1f).isEqualTo(0.0f, within(0.1f));
   * assertThat(0.1f).isEqualTo(0.0f, offset(0.1f));
   * // ... except when using byLessThan which implies a strict comparison
   * assertThat(0.1f).isEqualTo(0.0f, byLessThan(0.1f)); // strict =&gt; fail
   *
   * // this assertion also fails
   * assertThat(0.1f).isEqualTo(0.0f, within(0.001f));</code></pre>
   *
   * @param expected the given value to compare the actual value to.
   * @param offset the given positive offset.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given offset is {@code null}.
   * @throws NullPointerException if the expected number is {@code null}.
   * @throws AssertionError if the actual value is not equal to the given one.
   */
  public SELF isEqualTo(float expected, Offset<Float> offset) {
    return isCloseTo(expected, offset);
  }

  /**
   * Verifies that the actual value is not equal to the given one.
   * <p>
   * Unless a specific comparator has been set (with {@link #usingComparator(Comparator) usingComparator}) the equality is performed
   * with {@code !=} which is slightly different from {@link Float#equals(Object)} - notably:
   * <ul>
   * <li>{@code Float.NaN != Float.NaN} but {@code Float.valueOf(Float.NaN).equals(Float.NaN) == true}</li>
   * <li>{@code 0.0f == -0.0f} but {@code Float.valueOf(0.0f).equals(-0.0f) == false}</li>
   * </ul>
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(0.0f).isNotEqualTo(1.0f);
   * assertThat(-1.0f).isNotEqualTo(1.0f);
   * assertThat(Float.NaN).isNotEqualTo(Float.NaN);
   *
   * // assertions will fail:
   * assertThat(1.0f).isNotEqualTo(1.0f);
   * assertThat(1f).isNotEqualTo(1.0f);
   * assertThat(0.0f).isNotEqualTo(-0.0f);</code></pre>
   * <p>
   * Note that this assertion behaves slightly differently from {@link #isNotEqualTo(Float)}.
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is equal to the given one.
   */
  public SELF isNotEqualTo(float other) {
    return executeAssertion(() -> {
      if (noCustomComparatorSet()) {
        isNotNull();
        // use primitive comparison since the parameter is a primitive.
        if (other != actual.doubleValue()) return;
        throw AssertionErrorCreator.instance().assertionError(info, shouldNotBeEqual(actual, other));
      }
      assertNotEqual(info, comparisonStrategy, actual, other);
    });
  }

  /**
   * Verifies that the actual value is not equal to the given {@link Float} using {@link Float#equals(Object)} semantics where
   * <ul>
   * <li>{@code Float.valueOf(Float.NaN).equals(Float.NaN) == true} but {@code Float.NaN != Float.NaN}</li>
   * <li>{@code Float.valueOf(0.0f).equals(-0.0f) == false} but {@code 0.0f == -0.0f}</li>
   * </ul>
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(0.0f).isNotEqualTo(Float.valueOf(1.0));
   * assertThat(-1.0).isNotEqualTo(Float.valueOf(1.0));
   * assertThat(0.0f).isNotEqualTo(Float.valueOf(-0.0f));
   *
   * // assertions will fail:
   * assertThat(1.0).isNotEqualTo(Float.valueOf(1.0));
   * assertThat(0.0f).isNotEqualTo(Float.valueOf(0.0f));
   * assertThat(Float.NaN).isNotEqualTo(Float.valueOf(Float.NaN));</code></pre>
   * <p>
   * Note that this assertion behaves slightly differently from {@link #isNotEqualTo(float)}.
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is equal to the given one.
   */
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
  /// Unless a specific comparator has been set (with [usingComparator][#usingComparator(Comparator)]) this assertion
  /// uses `<` semantics where notably `0.0 == -0.0` and any comparison with `NaN` fails.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(1.0f).isLessThan(2.0f);
  ///
  /// // assertions fail:
  /// assertThat(2.0f).isLessThan(1.0f);
  /// assertThat(1.0f).isLessThan(1.0f);
  /// // 0.0 == -0.0
  /// assertThat(-0.0f).isLessThan(0.0f);
  /// assertThat(Float.NaN).isLessThan(1.0f);
  /// ```
  ///
  /// Note that this assertion behaves differently from the `isLessThan(Float)` overload which uses
  /// [Float#compareTo(Float)] semantics where `-0.0` is less than `0.0` and `NaN` is greater than any other value.
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to or greater than the given one.
  public SELF isLessThan(float other) {
    return executeAssertion(() -> {
      if (noCustomComparatorSet()) {
        isNotNull();
        // use primitive comparison since the parameter is a primitive.
        if (actual < other) return;
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeLess(actual, other));
      }
      assertLessThan(info, comparisonStrategy, actual, other);
    });
  }

  /**
   * Verifies that the actual value is less than or equal to the given one.
   * <p>
   * Unless a specific comparator has been set (with {@link #usingComparator(Comparator) usingComparator})
   * this assertion will use {@code <=} semantics where notably {@code 0.0} == {@code -0.0}.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(-1.0f).isLessThanOrEqualTo(1.0f);
   * assertThat(1.0f).isLessThanOrEqualTo(1.0f);
   * // 0.0f == -0.0f
   * assertThat(-0.0f).isLessThanOrEqualTo(0.0f);
   * assertThat(0.0f).isLessThanOrEqualTo(-0.0f);
   *
   * // assertion will fail:
   * assertThat(2.0f).isLessThanOrEqualTo(1.0f);</code></pre>
   * <p>
   * Note that this assertion behaves differently from {@link #isLessThanOrEqualTo(Float)} which uses {@link Float#compareTo(Float)} semantics.
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is greater than the given one.
   */
  public SELF isLessThanOrEqualTo(float other) {
    return executeAssertion(() -> {
      if (noCustomComparatorSet()) {
        isNotNull();
        // use primitive comparison since the parameter is a primitive.
        if (actual <= other) return;
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeLessOrEqual(actual, other));
      }
      assertLessThanOrEqualTo(info, comparisonStrategy, actual, other);
    });
  }

  /// Verifies that the actual value is less than or equal to the given one using [Float#compareTo(Float)] semantics where
  /// notably `-0.0f` is **strictly** less than `0.0f`.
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
  /// Note that this assertion behaves differently from [#isLessThanOrEqualTo(float)] which uses `<=` semantics.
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
  /// Unless a specific comparator has been set (with [usingComparator][#usingComparator(Comparator)]) this assertion
  /// uses `>` semantics where notably `0.0 == -0.0` and any comparison with `NaN` fails.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds:
  /// assertThat(2.0f).isGreaterThan(1.0f);
  ///
  /// // assertions fail:
  /// assertThat(1.0f).isGreaterThan(1.0f);
  /// assertThat(1.0f).isGreaterThan(2.0f);
  /// // 0.0 == -0.0
  /// assertThat(0.0f).isGreaterThan(-0.0f);
  /// assertThat(Float.NaN).isGreaterThan(1.0f);
  /// ```
  ///
  /// Note that this assertion behaves differently from the `isGreaterThan(Float)` overload which uses
  /// [Float#compareTo(Float)] semantics where `-0.0` is less than `0.0` and `NaN` is greater than any other value.
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is equal to or less than the given one.
  public SELF isGreaterThan(float other) {
    return executeAssertion(() -> {
      if (noCustomComparatorSet()) {
        isNotNull();
        // use primitive comparison since the parameter is a primitive.
        if (actual > other) return;
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeGreater(actual, other));
      }
      assertGreaterThan(info, comparisonStrategy, actual, other);
    });
  }

  /**
   * Verifies that the actual value is greater than or equal to the given one.
   * <p>
   * Unless a specific comparator has been set (with {@link #usingComparator(Comparator) usingComparator})
   * this assertion will use {@code >=} semantics where notably {@code 0.0f} == {@code -0.0f}.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(2.0f).isGreaterThanOrEqualTo(1.0f);
   * assertThat(1.0f).isGreaterThanOrEqualTo(1.0f);
   * assertThat(0.0f).isGreaterThanOrEqualTo(-0.0f);
   *
   * // assertion will fail:
   * assertThat(1.0f).isGreaterThanOrEqualTo(2.0f);</code></pre>
   * <p>
   * Note that this assertion behaves differently from {@link #isGreaterThanOrEqualTo(Float)} which uses {@link Float#compareTo(Float)} semantics.
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is less than the given one.
   */
  public SELF isGreaterThanOrEqualTo(float other) {
    return executeAssertion(() -> {
      if (noCustomComparatorSet()) {
        isNotNull();
        // use primitive comparison since the parameter is a primitive.
        if (actual >= other) return;
        throw AssertionErrorCreator.instance().assertionError(info, shouldBeGreaterOrEqual(actual, other));
      }
      assertGreaterThanOrEqualTo(info, comparisonStrategy, actual, other);
    });
  }

  /**
   * Verifies that the actual value is greater than or equal to the given one using {@link Float#compareTo(Float)} semantics where notably {@code 0.0f} is <b>strictly</b> greater than {@code -0.0f}.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass:
   * assertThat(2.0f).isGreaterThanOrEqualTo(Float.valueOf(1.0f));
   * assertThat(1.0f).isGreaterThanOrEqualTo(Float.valueOf(1.0f));
   * assertThat(0.0f).isGreaterThanOrEqualTo(Float.valueOf(-0.0f));
   *
   * // assertions will fail:
   * assertThat(1.0f).isGreaterThanOrEqualTo(Float.valueOf(2.0f));
   * // 0.0f is not considered equal to -0.0f
   * assertThat(-0.0f).isGreaterThanOrEqualTo(Float.valueOf(0.0f));</code></pre>
   * <p>
   * Note that this assertion behaves differently from {@link #isGreaterThanOrEqualTo(float)} which uses {@code >=} semantics.
   *
   * @param other the given value to compare the actual value to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual value is {@code null}.
   * @throws AssertionError if the actual value is less than the given one.
   */
  @Override
  public SELF isGreaterThanOrEqualTo(Float other) {
    // overridden for javadoc
    return super.isGreaterThanOrEqualTo(other);
  }

  /**
   * Verifies that the actual value is in [start, end] range (start included, end included).
   *
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions will pass
   * assertThat(1f).isBetween(-1f, 2f);
   * assertThat(1f).isBetween(1f, 2f);
   * assertThat(1f).isBetween(0f, 1f);
   *
   * // assertion will fail
   * assertThat(1f).isBetween(2f, 3f);</code></pre>
   */
  @Override
  public SELF isBetween(Float start, Float end) {
    return executeAssertion(() -> assertIsBetween(info, comparisonStrategy, actual, start, end));
  }

  /**
   * Verifies that the actual value is in ]start, end[ range (start excluded, end excluded).
   *
   * <p>
   * Examples:
   * <pre><code class='java'> // assertion will pass
   * assertThat(1f).isStrictlyBetween(-1f, 2f);
   *
   * // assertions will fail
   * assertThat(1f).isStrictlyBetween(1f, 2f);
   * assertThat(1f).isStrictlyBetween(0f, 1f);
   * assertThat(1f).isStrictlyBetween(2f, 3f);</code></pre>
   *
   */
  @Override
  public SELF isStrictlyBetween(Float start, Float end) {
    return executeAssertion(() -> assertIsStrictlyBetween(info, comparisonStrategy, actual, start, end));
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super Float> customComparator) {
    return usingComparator(customComparator, null);
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super Float> customComparator, String customComparatorDescription) {
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    return super.usingDefaultComparator();
  }

  private boolean noCustomComparatorSet() {
    return !(comparisonStrategy instanceof ComparatorBasedComparisonStrategy);
  }

  /**
   * Verifies that the float value is a finite floating-point value.
   * <p>
   * Example:
   * <pre><code class='java'> // assertion succeeds
   * assertThat(1.0f).isFinite();
   *
   * // assertions fail
   * assertThat(Float.NaN).isFinite();
   * assertThat(Float.NEGATIVE_INFINITY).isFinite();
   * assertThat(Float.POSITIVE_INFINITY).isFinite();</code></pre>
   *
   * @return this assertion object.
   * @throws AssertionError if the actual value is not a finite floating-point value.
   * @throws AssertionError if the actual value is null.
   * @see #isNotFinite()
   * @see #isInfinite()
   * @see #isNaN()
   * @see java.lang.Float#isFinite(float)
   * @since 3.19.0
   */
  @Override
  public SELF isFinite() {
    return executeAssertion(() -> assertIsFinite(info, actual));
  }

  /**
   * Verifies that the float value is not a finite floating-point value.
   * <p>
   * Note that 'not finite' is not equivalent to infinite as `NaN` is neither finite nor infinite.
   * <p>
   * Example:
   * <pre><code class='java'> // assertions succeed
   * assertThat(Float.POSITIVE_INFINITY).isNotFinite();
   * assertThat(Float.NEGATIVE_INFINITY).isNotFinite();
   * assertThat(Float.NaN).isNotFinite();
   *
   * // assertion fails
   * assertThat(1.0f).isNotFinite();</code></pre>
   *
   * @return this assertion object.
   * @throws AssertionError if the actual value is a finite floating-point value.
   * @throws AssertionError if the actual value is null.
   * @see #isFinite()
   * @see #isInfinite()
   * @see #isNaN()
   * @see java.lang.Float#isFinite(float)
   * @since 3.20.0
   */
  @Override
  public SELF isNotFinite() {
    return executeAssertion(() -> assertIsNotFinite(info, actual));
  }

  /**
   * Verifies that the float value represents positive infinity or negative infinity.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions succeed
   * assertThat(Float.NEGATIVE_INFINITY).isInfinite();
   * assertThat(Float.POSITIVE_INFINITY).isInfinite();
   *
   * // assertions fail
   * assertThat(1.0f).isInfinite();
   * assertThat(Float.NaN).isInfinite();</code></pre>
   *
   * @return this assertion object.
   * @throws AssertionError if the actual value represents neither positive infinity nor negative infinity.
   * @throws AssertionError if the actual value is null.
   * @see #isNotInfinite()
   * @see #isFinite()
   * @see #isNaN()
   * @see java.lang.Float#isInfinite(float)
   * @since 3.19.0
   */
  @Override
  public SELF isInfinite() {
    return executeAssertion(() -> assertIsInfinite(info, actual));
  }

  /**
   * Verifies that the float value represents neither positive infinity nor negative infinity.
   * <p>
   * Examples:
   * <pre><code class='java'> // assertions succeed
   * assertThat(1.0f).isNotInfinite();
   * assertThat(Float.NaN).isNotInfinite();
   *
   * // assertions fail
   * assertThat(Float.POSITIVE_INFINITY).isNotInfinite();
   * assertThat(Float.NEGATIVE_INFINITY).isNotInfinite();</code></pre>
   *
   * @return this assertion object.
   * @throws AssertionError if the actual value represents positive infinity or negative infinity.
   * @throws AssertionError if the actual value is null.
   * @see #isInfinite()
   * @see #isFinite()
   * @see #isNaN()
   * @see java.lang.Float#isInfinite(float)
   * @since 3.20.0
   */
  @Override
  public SELF isNotInfinite() {
    return executeAssertion(() -> assertIsNotInfinite(info, actual));
  }
}
