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

import static org.assertj.core.error.ShouldBeExhausted.shouldBeExhausted;
import static org.assertj.core.error.ShouldBeUnmodifiable.shouldBeUnmodifiable;
import static org.assertj.core.error.ShouldHaveNext.shouldHaveNext;

import java.util.Iterator;

import org.assertj.core.annotation.Beta;

/// Base class for all implementations of assertions for [Iterator]s.
///
/// Note that none of the assertions modify the actual iterator, i.e. they do not consume any elements.
/// In order to use consuming assertions, use [#toIterable()].
///
/// @author Stephan Windmüller
/// @param <SELF> the "self" type of this assertion class.
/// @param <ELEMENT> the type of elements.
/// @since 3.12.0
public abstract class AbstractIteratorAssert<SELF extends AbstractIteratorAssert<SELF, ELEMENT>, ELEMENT>
    extends AbstractAssert<SELF, Iterator<? extends ELEMENT>> {

  /// Creates a new [org.assertj.core.api.AbstractIteratorAssert].
  ///
  /// @param actual the actual value to verify
  /// @param selfType the "self type"
  protected AbstractIteratorAssert(Iterator<? extends ELEMENT> actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the actual `Iterator` has at least one more element.
  ///
  /// Example:
  /// ```java
  /// Iterator<TolkienCharacter> elvesRingBearers = list(galadriel, elrond, gandalf).iterator();
  ///
  /// assertThat(elvesRingBearers).hasNext();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Iterator` is `null` or does not have another element.
  /// @since 3.12.0
  public SELF hasNext() {
    return executeAssertion(() -> {
      isNotNull();
      assertHasNext();
    });
  }

  private void assertHasNext() {
    if (!actual.hasNext()) throw assertionError(shouldHaveNext());
  }

  /// Verifies that the actual `Iterator` has no more elements.
  ///
  /// Example:
  /// ```java
  /// Iterator<String> result = Collections.emptyList().iterator();
  ///
  /// assertThat(result).isExhausted();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Iterator` is `null` or has another element.
  /// @since 3.12.0
  public SELF isExhausted() {
    return executeAssertion(() -> {
      isNotNull();
      assertIsExhausted();
    });
  }

  private void assertIsExhausted() {
    if (actual.hasNext()) throw assertionError(shouldBeExhausted());
  }

  /// Creates a new [IterableAssert] from this [IteratorAssert] which allows for
  /// using any Iterable assertions like [IterableAssert#contains(Object\[\])].
  ///
  /// Example:
  /// ```java
  /// Iterator<String> bestBasketBallPlayers = getBestBasketBallPlayers();
  ///
  /// assertThat(bestBasketBallPlayers).toIterable().contains("Jordan", "Magic", "Lebron");
  /// ```
  ///
  /// @return the new [IterableAssert].
  /// @since 3.12.0
  public IterableAssert<ELEMENT> toIterable() {
    return executeAssertionNavigation(() -> {
      isNotNull();
      return new IterableAssert<ELEMENT>(IterableAssert.toIterable(actual)).withAssertionState(myself);
    }, IterableAssert::nullIterableAssert);
  }

  /// Verifies that the actual iterator is unmodifiable, i.e., throws an [UnsupportedOperationException] with
  /// any attempt to remove from the iterator.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(List.of().iterator()).isUnmodifiable();
  /// assertThat(Set.of().iterator()).isUnmodifiable();
  ///
  /// // assertions will fail
  /// assertThat(new ArrayList<>().iterator()).isUnmodifiable();
  /// assertThat(new HashSet<>().iterator()).isUnmodifiable();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual iterator is modifiable.
  /// @since 3.26.0
  @Beta
  public SELF isUnmodifiable() {
    return executeAssertion(() -> {
      isNotNull();
      assertIsUnmodifiable();
    });
  }

  private void assertIsUnmodifiable() {
    switch (actual.getClass().getName()) {
    case "java.util.Collections$EmptyIterator":
    case "java.util.Collections$EmptyListIterator":
      // immutable by contract, although not all methods throw UnsupportedOperationException
      return;
    }

    expectUnsupportedOperationException(actual::remove, "Iterator.remove()");
  }

  // Same as AbstractCollectionAssert#expectUnsupportedOperationException
  private void expectUnsupportedOperationException(Runnable runnable, String method) {
    try {
      runnable.run();
      throwAssertionError(shouldBeUnmodifiable(method));
    } catch (UnsupportedOperationException e) {
      // happy path
    } catch (RuntimeException e) {
      throwAssertionError(shouldBeUnmodifiable(method, e));
    }
  }

}
