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

import static org.assertj.core.error.ShouldAccept.shouldAccept;
import static org.assertj.core.error.ShouldNotAccept.shouldNotAccept;
import static org.assertj.core.util.Lists.list;

import java.util.function.Predicate;

import org.assertj.core.internal.IterableElementsAssertions;
import org.assertj.core.presentation.PredicateDescription;

/**
 * Assertions for {@link Predicate}.
 *
 * @param <SELF>  the "self" type of this assertion class.
 * @param <T> type of the value contained in the {@link Predicate}.
 *
 * @author Filip Hrisafov
 */
public abstract class AbstractPredicateAssert<SELF extends AbstractPredicateAssert<SELF, T>, T> extends
    AbstractAssertWithComparator<SELF, Predicate<T>> {

  /**
   * Creates a new {@link Predicate} assertion.
   *
   * @param actual the actual predicate to verify
   * @param selfType the type of the concrete assertion
   */
  protected AbstractPredicateAssert(Predicate<T> actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the [Predicate] evaluates all given values to `true`.
  ///
  /// Example:
  /// ```java
  /// Predicate<String> ballSportPredicate = sport -> sport.contains("ball");
  ///
  /// // assertion succeeds:
  /// assertThat(ballSportPredicate).accepts("football")
  ///                               .accepts("football", "basketball", "handball");
  ///
  /// // assertions fail because of curling:
  /// assertThat(ballSportPredicate).accepts("curling");
  /// assertThat(ballSportPredicate).accepts("football", "basketball", "curling");
  /// ```
  ///
  /// `accepts(null)` passes a `null` varargs array, not a single `null` value.
  /// To test a single `null` value, cast it to the predicate's input type:
  /// ```java
  /// Predicate<String> isNull = value -> value == null;
  /// assertThat(isNull).accepts((String) null);
  /// ```
  ///
  /// @param values values the actual [Predicate] should accept.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the `values` array is `null`.
  /// @throws AssertionError if the actual [Predicate] does not accept all the given values.
  @SafeVarargs
  public final SELF accepts(T... values) {
    return executeAssertion(() -> assertAccepts(values));
  }

  /**
   * Verifies that the actual predicate accepts all the given values.
   *
   * @param values the values expected to be accepted
   */
  protected void assertAccepts(T[] values) {
    isNotNull();
    if (values.length == 1) {
      if (!actual.test(values[0])) throwAssertionError(shouldAccept(actual, values[0], PredicateDescription.GIVEN));
    } else {
      IterableElementsAssertions.assertAllMatch(info, list(values), actual, PredicateDescription.GIVEN);
    }
  }

  /// Verifies that the [Predicate] evaluates all given values to `false`.
  ///
  /// Example:
  /// ```java
  /// Predicate<String> ballSportPredicate = sport -> sport.contains("ball");
  ///
  /// // assertion succeeds:
  /// assertThat(ballSportPredicate).rejects("curling")
  ///                               .rejects("curling", "judo", "marathon");
  ///
  /// // assertions fail because of football:
  /// assertThat(ballSportPredicate).rejects("football");
  /// assertThat(ballSportPredicate).rejects("curling", "judo", "football");
  /// ```
  ///
  /// `rejects(null)` passes a `null` varargs array, not a single `null` value.
  /// To test a single `null` value, cast it to the predicate's input type:
  /// ```java
  /// Predicate<String> isNotNull = value -> value != null;
  /// assertThat(isNotNull).rejects((String) null);
  /// ```
  ///
  /// @param values values the actual [Predicate] should reject.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the `values` array is `null`.
  /// @throws AssertionError if the actual [Predicate] accepts any of the given values.
  @SafeVarargs
  public final SELF rejects(T... values) {
    return executeAssertion(() -> assertRejects(values));
  }

  /**
   * Verifies that the actual predicate rejects all the given values.
   *
   * @param values the values expected to be rejected
   */
  protected void assertRejects(T[] values) {
    isNotNull();
    if (values.length == 1) {
      if (actual.test(values[0])) throwAssertionError(shouldNotAccept(actual, values[0], PredicateDescription.GIVEN));
    } else {
      IterableElementsAssertions.assertNoneMatch(info, list(values), actual, PredicateDescription.GIVEN);
    }
  }

  /**
   * Verifies that the {@link Predicate} evaluates all given {@link Iterable}'s elements to {@code true}.
   * <p>
   * Example :
   * <pre><code class='java'> Predicate&lt;String&gt; ballSportPredicate = sport -&gt; sport.contains("ball");
   *
   * // assertion succeeds:
   * assertThat(ballSportPredicate).acceptsAll(list("football", "basketball", "handball"));
   *
   * // assertion fails because of curling :p
   * assertThat(ballSportPredicate).acceptsAll(list("football", "basketball", "curling"));</code></pre>
   *
   * @param iterable {@code Iterable} whose elements the actual {@code Predicate} should accept.
   * @return this assertion object.
   * @throws AssertionError if the actual {@code Predicate} does not accept all the given {@code Iterable}'s elements.
   */
  public SELF acceptsAll(Iterable<? extends T> iterable) {
    return executeAssertion(() -> {
      isNotNull();
      IterableElementsAssertions.assertAllMatch(info, iterable, actual, PredicateDescription.GIVEN);
    });
  }

  /**
   * Verifies that the {@link Predicate} evaluates all given {@link Iterable}'s elements to {@code false}.
   * <p>
   * Example :
   * <pre><code class='java'> Predicate&lt;String&gt; ballSportPredicate = sport -&gt; sport.contains("ball");
   *
   * // assertion succeeds:
   * assertThat(ballSportPredicate).rejectsAll(list("curling", "judo", "marathon"));
   *
   * // assertion fails because of football:
   * assertThat(ballSportPredicate).rejectsAll(list("curling", "judo", "football"));</code></pre>
   *
   * @param iterable {@code Iterable} whose elements the actual {@code Predicate} should reject.
   * @return this assertion object.
   * @throws AssertionError if the actual {@code Predicate} accepts one of the given {@code Iterable}'s elements.
   */
  public SELF rejectsAll(Iterable<? extends T> iterable) {
    return executeAssertion(() -> {
      isNotNull();
      IterableElementsAssertions.assertNoneMatch(info, iterable, actual, PredicateDescription.GIVEN);
    });
  }
}
