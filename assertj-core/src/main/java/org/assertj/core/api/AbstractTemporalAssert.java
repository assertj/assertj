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

import static java.util.Comparator.nullsFirst;
import static java.util.Objects.requireNonNull;
import static org.assertj.core.error.ShouldBeCloseTo.shouldBeCloseTo;
import static org.assertj.core.internal.CommonValidations.assertNotNull;

import java.time.temporal.Temporal;
import java.time.temporal.TemporalUnit;
import java.util.Comparator;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.data.TemporalOffset;
import org.assertj.core.error.AssertionErrorCreator;
import org.assertj.core.internal.DescribableComparator;

/**
 * Base class for all implementations of assertions for {@link Temporal}s.
 *
 * @param <SELF>  the "self" type of this assertion class.
 * @param <TEMPORAL>>  the Temporal type of this assertion class.
 * @since 3.7.0
 */
public abstract class AbstractTemporalAssert<SELF extends AbstractTemporalAssert<SELF, TEMPORAL>, TEMPORAL extends Temporal>
    extends AbstractAssertWithComparator<SELF, TEMPORAL> {

  /**
   * Creates a new <code>{@link org.assertj.core.api.AbstractTemporalAssert}</code>.
   * @param selfType the "self type"
   * @param actual the actual value to verify
   */
  protected AbstractTemporalAssert(TEMPORAL actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /**
   * Verifies that the actual {@link Temporal} is close to the other according to the given {@link TemporalOffset}.
   * <p>
   * You can build the offset parameter using {@link Assertions#within(long, TemporalUnit)} or {@link Assertions#byLessThan(long, TemporalUnit)}.
   * <p>
   * Example:
   * <pre><code class='java'> LocalTime _07_10 = LocalTime.of(7, 10);
   * LocalTime _07_42 = LocalTime.of(7, 42);
   *
   * // assertions succeed:
   * assertThat(_07_10).isCloseTo(_07_42, within(1, ChronoUnit.HOURS));
   * assertThat(_07_10).isCloseTo(_07_42, within(32, ChronoUnit.MINUTES));
   *
   * // assertions fail:
   * assertThat(_07_10).isCloseTo(_07_42, byLessThan(32, ChronoUnit.MINUTES));
   * assertThat(_07_10).isCloseTo(_07_42, within(10, ChronoUnit.SECONDS));</code></pre>
   *
   * @param other the temporal to compare actual to
   * @param offset the offset used for comparison
   * @return this assertion object
   * @throws NullPointerException if {@code Temporal} or {@code TemporalOffset} parameter is {@code null}.
   * @throws AssertionError if the actual {@code Temporal} is {@code null}.
   * @throws AssertionError if the actual {@code Temporal} is not close to the given one for a provided offset.
   */
  public SELF isCloseTo(TEMPORAL other, TemporalOffset<? super TEMPORAL> offset) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      requireNonNull(other, "The temporal object to compare actual with should not be null");
      requireNonNull(offset, "The offset should not be null");
      if (offset.isBeyondOffset(actual, other)) {
        throw AssertionErrorCreator.instance().assertionError(info,
                                                              shouldBeCloseTo(actual, other,
                                                                              offset.getBeyondOffsetDifferenceDescription(actual,
                                                                                                                          other)));
      }
    });
  }

  /**
   * Same assertion as {@link #isCloseTo(Temporal, TemporalOffset)} but the {@code TEMPORAL} is built from a given String that
   * follows predefined ISO date format <a href=
   * "https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html"
   * >Predefined Formatters</a> to allow calling {@link #parse(String)})} method.
   * <p>
   * Example :
   * <pre><code class='java'> assertThat(LocalTime.parse("07:10:30")).isCloseTo("07:12:11", within(5, ChronoUnit.MINUTES));</code></pre>
   * @param otherAsString String representing a {@code TEMPORAL}.
   * @param offset the offset used for comparison
   * @return this assertion object.
   * @throws AssertionError if the actual {@code Temporal} is {@code null}.
   * @throws NullPointerException if temporal string representation or {@code TemporalOffset} parameter is {@code null}.
   * @throws AssertionError if the actual {@code Temporal} is {@code null}.
   * @throws AssertionError if the actual {@code Temporal} is not close to the given within the provided offset.
   */
  public SELF isCloseTo(String otherAsString, TemporalOffset<? super TEMPORAL> offset) {
    requireNonNull(otherAsString, "The String representing of the temporal object to compare actual with should not be null");
    return isCloseTo(parse(otherAsString), offset);
  }

  /**
   * Obtains an instance of {@code TEMPORAL} from a string representation in ISO date format.
   * @param temporalAsString the string to parse, not null
   * @return the parsed {@code TEMPORAL}, not null
   */
  protected abstract TEMPORAL parse(String temporalAsString);

  /** {@inheritDoc} */
  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super TEMPORAL> customComparator) {
    return usingComparator(customComparator, null);
  }

  /** {@inheritDoc} */
  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super TEMPORAL> customComparator, String customComparatorDescription) {
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  /** {@inheritDoc} */
  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    return super.usingDefaultComparator();
  }

  /// Returns whether temporal values are compared with a comparator rather than with their natural order.
  ///
  /// For assertions whose default comparison is the natural order (e.g. [java.time.LocalDate] or [java.time.Instant]),
  /// this tells whether a custom comparator was set with [#usingComparator(Comparator)].
  /// It is always `true` for [java.time.LocalDateTime], [java.time.ZonedDateTime] and [java.time.OffsetDateTime]
  /// assertions, as their default comparison already uses a time-line order comparator.
  ///
  /// @return whether a comparator is used to compare temporal values
  boolean hasCustomComparator() {
    return comparisonStrategy instanceof ComparatorBasedComparisonStrategy;
  }

  // the default comparison strategy of the date-time assertions comparing values on the time-line, null safe so that
  // assertions inherited from AbstractAssert like isIn can compare null values
  static <T> ComparisonStrategy timeLineComparisonStrategy(DescribableComparator<T> comparator) {
    return new ComparatorBasedComparisonStrategy(nullsFirst(comparator), comparator.description());
  }

  /// Returns whether the actual value is equal to the given one according to the comparison strategy in use.
  ///
  /// The given value is passed to the comparator whatever its type, as a comparator written for a broader type (e.g.
  /// [java.time.chrono.ChronoLocalDateTime#timeLineOrder()]) can compare values of other types or chronologies.
  /// A comparator throwing [ClassCastException] for a value of another type than the actual one can't compare it, the
  /// given value is then considered not equal. A [ClassCastException] thrown for a value of the actual type comes from
  /// the comparator itself and is rethrown so that it is not mistaken for a difference.
  ///
  /// @param other the value to compare the actual value to
  /// @return whether the actual value is equal to the given one according to the comparison strategy in use
  /// @throws ClassCastException if the comparator throws it while comparing values of the actual type
  @Override
  boolean isEqualAccordingToComparisonStrategy(Object other) {
    try {
      return comparisonStrategy.areEqual(actual, other);
    } catch (ClassCastException e) {
      if (actual == null || actual.getClass().isInstance(other)) throw e;
      return false;
    }
  }

  // only called once isEqualAccordingToComparisonStrategy has returned false, so a ClassCastException means that other
  // is of another type than actual
  @Override
  boolean canBeComparedWith(Object other) {
    if (actual == null || other == null) return true;
    try {
      comparisonStrategy.areEqual(actual, other);
      return true;
    } catch (ClassCastException e) {
      return false;
    }
  }
}
