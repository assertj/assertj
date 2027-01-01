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

import static java.util.Collections.singleton;
import static java.util.Objects.requireNonNull;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.assertj.core.description.Description.mostRelevantDescription;
import static org.assertj.core.error.ShouldBeUnmodifiable.shouldBeUnmodifiable;
import static org.assertj.core.extractor.Extractors.byName;
import static org.assertj.core.extractor.Extractors.extractedDescriptionOf;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.Arrays.isArray;
import static org.assertj.core.util.IterableUtil.toCollection;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import org.assertj.core.annotation.Beta;
import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.recursive.assertion.RecursiveAssertionConfiguration;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.assertj.core.description.Description;
import org.assertj.core.groups.Tuple;
import org.assertj.core.internal.Maps;
import org.assertj.core.util.VisibleForTesting;

/// Base class for all implementations of assertions for [Map]s.
///
/// @author David DIDIER
/// @author Yvonne Wang
/// @author Alex Ruiz
/// @author Mikhail Mazursky
/// @author Nicolas François
/// @author dorzey
/// @author Filip Hrisafov
/// @param <SELF> the "self" type of this assertion class. Please read
///          "[Emulating 'self types' using Java Generics to simplify fluent API implementation](http://bit.ly/1IZIRcY)" for
///          more details.
/// @param <ACTUAL> the type of the "actual" value.
/// @param <K> the type of keys in the map.
/// @param <V> the type of values in the map.
public abstract class AbstractMapAssert<SELF extends AbstractMapAssert<SELF, ACTUAL, K, V>, ACTUAL extends Map<K, V>, K, V>
    extends AbstractObjectAssert<SELF, ACTUAL> implements EnumerableAssert<SELF, Map.Entry<? extends K, ? extends V>> {

  @VisibleForTesting
  Maps maps = Maps.instance();

  protected AbstractMapAssert(ACTUAL actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that all the actual map entries satisfy the given `entryRequirements` .
  ///
  /// Example:
  /// ```java
  /// Map<TolkienCharacter, Ring> elvesRingBearers = new HashMap<>();
  /// elvesRingBearers.put(galadriel, nenya);
  /// elvesRingBearers.put(gandalf, narya);
  /// elvesRingBearers.put(elrond, vilya);
  ///
  /// // this assertion succeeds:
  /// assertThat(elvesRingBearers).allSatisfy((character, ring) -> {
  ///   assertThat(character.getRace()).isIn(ELF, MAIA);
  ///   assertThat(ring).isIn(nenya, narya, vilya);
  /// });
  ///
  /// // this assertion fails as Gandalf is a maia and not an elf:
  /// assertThat(elvesRingBearers).allSatisfy((character, ring) -> {
  ///   assertThat(character.getRace()).isEqualTo(ELF);
  ///   assertThat(ring).isIn(nenya, narya, vilya);
  /// });
  /// ```
  ///
  /// If the actual map is empty, this assertion succeeds as there is nothing to check.
  ///
  /// @param entryRequirements the given requirements that each entry must satisfy.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given entryRequirements [BiConsumer] is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if one or more entries don't satisfy the given requirements.
  /// @since 3.9.0
  public SELF allSatisfy(BiConsumer<? super K, ? super V> entryRequirements) {
    maps.assertAllSatisfy(info, actual, entryRequirements);
    return myself;
  }

  /// Verifies that at least one map entry satisfies the given `entryRequirements` .
  ///
  /// Example:
  /// ```java
  /// Map<TolkienCharacter, Ring> elvesRingBearers = new HashMap<>();
  /// elvesRingBearers.put(galadriel, nenya);
  /// elvesRingBearers.put(gandalf, narya);
  /// elvesRingBearers.put(elrond, vilya);
  ///
  /// // this assertion succeeds as gandalf is a maia wearing narya:
  /// assertThat(elvesRingBearers).anySatisfy((character, ring) -> {
  ///   assertThat(character.getRace()).isEqualTo(MAIA);
  ///   assertThat(ring).isEqualTo(narya);
  /// });
  ///
  /// // this assertion fails, gandalf is a maia but he does not wear the One Ring:
  /// assertThat(elvesRingBearers).anySatisfy((character, ring) -> {
  ///   assertThat(character.getRace()).isIn(MAIA, HOBBIT);
  ///   assertThat(ring).isEqualTo(oneRing);
  /// });
  /// ```
  ///
  /// @param entryRequirements the given requirements that at least one entry must satisfy.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given entryRequirements [BiConsumer] is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if no entries satisfy the given requirements.
  /// @since 3.12.0
  public SELF anySatisfy(BiConsumer<? super K, ? super V> entryRequirements) {
    maps.assertAnySatisfy(info, actual, entryRequirements);
    return myself;
  }

  /// Verifies that no map entry satisfies the given `entryRequirements` .
  ///
  /// Example:
  /// ```java
  /// Map<TolkienCharacter, Ring> elvesRingBearers = new HashMap<>();
  /// elvesRingBearers.put(galadriel, nenya);
  /// elvesRingBearers.put(gandalf, narya);
  /// elvesRingBearers.put(elrond, vilya);
  ///
  /// // this assertion succeeds:
  /// assertThat(elvesRingBearers).noneSatisfy((character, ring) -> {
  ///   assertThat(character.getRace()).isIn(HOBBIT, DWARF);M
  ///   assertThat(ring).isIn(nenya, narya, vilya);
  /// });
  ///
  /// // this assertion fails as Gandalf is a maia.
  /// assertThat(elvesRingBearers).noneSatisfy((character, ring) -> {
  ///   assertThat(character.getRace()).isEqualTo(MAIA);
  ///   assertThat(ring).isIn(nenya, narya, vilya);
  /// });
  /// ```
  ///
  /// If the actual map is empty, this assertion succeeds as there is nothing to check.
  ///
  /// @param entryRequirements the given requirements that each entry must not satisfy.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given entryRequirements [BiConsumer] is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if one or more entries satisfies the given requirements.
  /// @since 3.12.0
  public SELF noneSatisfy(BiConsumer<? super K, ? super V> entryRequirements) {
    maps.assertNoneSatisfy(info, actual, entryRequirements);
    return myself;
  }

  /// Verifies that the [Map] is `null` or empty.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// Map<Integer, String> map = null;
  /// assertThat(map).isNullOrEmpty();
  /// assertThat(new HashMap()).isNullOrEmpty();
  ///
  /// // assertion will fail
  /// Map<String, String> keyToValue = new HashMap();
  /// keyToValue.put("key", "value");
  /// assertThat(keyToValue).isNullOrEmpty()
  /// ```
  ///
  /// @throws AssertionError if the [Map] is not `null` or not empty.
  @Override
  public void isNullOrEmpty() {
    maps.assertNullOrEmpty(info, actual);
  }

  /// Verifies that the [Map] is empty.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new HashMap()).isEmpty();
  ///
  /// // assertion will fail
  /// Map<String, String> map = new HashMap();
  /// map.put("key", "value");
  /// assertThat(map).isEmpty();
  /// ```
  ///
  /// @throws AssertionError if the [Map] of values is not empty.
  @Override
  public void isEmpty() {
    maps.assertEmpty(info, actual);
  }

  /// Verifies that the [Map] is not empty.
  ///
  /// Example:
  /// ```java
  /// Map<String, String> map = new HashMap();
  /// map.put("key", "value");
  ///
  /// // assertion will pass
  /// assertThat(map).isNotEmpty();
  ///
  /// // assertion will fail
  /// assertThat(new HashMap()).isNotEmpty();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the [Map] is empty.
  @Override
  public SELF isNotEmpty() {
    maps.assertNotEmpty(info, actual);
    return myself;
  }

  /// Verifies that the number of values in the [Map] is equal to the given one.
  ///
  /// Example:
  /// ```java
  /// Map<String, String> map = new HashMap();
  /// map.put("key", "value");
  ///
  /// // assertion will pass
  /// assertThat(map).hasSize(1);
  ///
  /// // assertions will fail
  /// assertThat(map).hasSize(0);
  /// assertThat(map).hasSize(2);
  /// ```
  ///
  /// @param expected the expected number of values in the [Map].
  /// @return `this` assertion object.
  /// @throws AssertionError if the number of values of the [Map] is not equal to the given one.
  @Override
  public SELF hasSize(int expected) {
    maps.assertHasSize(info, actual, expected);
    return myself;
  }

  /// Verifies that the number of values in the [Map] is greater than the boundary.
  ///
  /// Example:
  /// ```java
  /// Map<String, String> map = new HashMap();
  /// map.put("key", "value");
  /// map.put("key2", "value2");
  ///
  /// // assertion will pass
  /// assertThat(map).hasSizeGreaterThan(1);
  ///
  /// // assertions will fail
  /// assertThat(map).hasSizeGreaterThan(3);
  /// ```
  ///
  /// @param boundary the given value to compare the size of `actual` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the number of values of the [Map] is not greater than the boundary.
  /// @since 3.12.0
  @Override
  public SELF hasSizeGreaterThan(int boundary) {
    maps.assertHasSizeGreaterThan(info, actual, boundary);
    return myself;
  }

  /// Verifies that the number of values in the [Map] is greater than or equal to the boundary.
  ///
  /// Example:
  /// ```java
  /// Map<String, String> map = new HashMap();
  /// map.put("key", "value");
  /// map.put("key2", "value2");
  ///
  /// // assertions will pass
  /// assertThat(map).hasSizeGreaterThanOrEqualTo(1)
  ///                .hasSizeGreaterThanOrEqualTo(2);
  ///
  /// // assertions will fail
  /// assertThat(map).hasSizeGreaterThanOrEqualTo(3);
  /// assertThat(map).hasSizeGreaterThanOrEqualTo(5);
  /// ```
  ///
  /// @param boundary the given value to compare the size of `actual` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the number of values of the [Map] is not greater than or equal to the boundary.
  /// @since 3.12.0
  @Override
  public SELF hasSizeGreaterThanOrEqualTo(int boundary) {
    maps.assertHasSizeGreaterThanOrEqualTo(info, actual, boundary);
    return myself;
  }

  /// Verifies that the number of values in the [Map] is less than the boundary.
  ///
  /// Example:
  /// ```java
  /// Map<String, String> map = new HashMap();
  /// map.put("key", "value");
  /// map.put("key2", "value2");
  ///
  /// // assertion will pass
  /// assertThat(map).hasSizeLessThan(3);
  ///
  /// // assertions will fail
  /// assertThat(map).hasSizeLessThan(1);
  /// assertThat(map).hasSizeLessThan(2);
  /// ```
  ///
  /// @param boundary the given value to compare the size of `actual` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the number of values of the [Map] is not less than the boundary.
  /// @since 3.12.0
  @Override
  public SELF hasSizeLessThan(int boundary) {
    maps.assertHasSizeLessThan(info, actual, boundary);
    return myself;
  }

  /// Verifies that the number of values in the [Map] is less than or equal to the boundary.
  ///
  /// Example:
  /// ```java
  /// Map<String, String> map = new HashMap();
  /// map.put("key", "value");
  /// map.put("key2", "value2");
  ///
  /// // assertions will pass
  /// assertThat(map).hasSizeLessThanOrEqualTo(2)
  ///                .hasSizeLessThanOrEqualTo(3);
  ///
  /// // assertions will fail
  /// assertThat(map).hasSizeLessThanOrEqualTo(0);
  /// assertThat(map).hasSizeLessThanOrEqualTo(1);
  /// ```
  ///
  /// @param boundary the given value to compare the size of `actual` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the number of values of the [Map] is not less than the boundary.
  /// @since 3.12.0
  @Override
  public SELF hasSizeLessThanOrEqualTo(int boundary) {
    maps.assertHasSizeLessThanOrEqualTo(info, actual, boundary);
    return myself;
  }

  /// Verifies that the number of values in the [Map] is between the given boundaries (inclusive).
  ///
  /// Example:
  /// ```java
  /// Map<String, String> map = new HashMap();
  /// map.put("key", "value");
  /// map.put("key2", "value2");
  ///
  /// // assertions will pass
  /// assertThat(map).hasSizeBetween(1, 3)
  ///                .hasSizeBetween(2, 2);
  ///
  /// // assertions will fail
  /// assertThat(map).hasSizeBetween(3, 4);
  /// ```
  ///
  /// @param lowerBoundary the lower boundary compared to which actual size should be greater than or equal to.
  /// @param higherBoundary the higher boundary compared to which actual size should be less than or equal to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the number of values of the [Map] is not between the boundaries.
  /// @since 3.12.0
  @Override
  public SELF hasSizeBetween(int lowerBoundary, int higherBoundary) {
    maps.assertHasSizeBetween(info, actual, lowerBoundary, higherBoundary);
    return myself;
  }

  /// Verifies that the actual map has the same size as the given array.
  ///
  /// Parameter is declared as Object to accept both Object[] and primitive arrays (e.g. int[]).
  ///
  /// Example:
  /// ```java
  /// int[] oneTwoThree = { 1, 2, 3 };
  ///
  /// Map<Ring, TolkienCharacter> elvesRingBearers = new HashMap<>();
  /// elvesRingBearers.put(nenya, galadriel);
  /// elvesRingBearers.put(narya, gandalf);
  /// elvesRingBearers.put(vilya, elrond);
  ///
  /// // assertion will pass
  /// assertThat(elvesRingBearers).hasSameSizeAs(oneTwoThree);
  ///
  /// // assertions will fail
  /// assertThat(elvesRingBearers).hasSameSizeAs(new int[] { 1 });
  /// assertThat(keyToValue).hasSameSizeAs(new char[] { 'a', 'b', 'c', 'd' });
  /// ```
  ///
  /// @param other the array to compare size with actual group.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the array parameter is `null` or is not a true array.
  /// @throws AssertionError if actual group and given array don't have the same size.
  @Override
  public SELF hasSameSizeAs(Object other) {
    maps.assertHasSameSizeAs(info, actual, other);
    return myself;
  }

  /// Verifies that the actual map has the same size as the given [Iterable].
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> elvesRingBearers = new HashMap<>();
  /// elvesRingBearers.put(nenya, galadriel);
  /// elvesRingBearers.put(narya, gandalf);
  /// elvesRingBearers.put(vilya, elrond);
  ///
  /// // assertion will pass
  /// assertThat(elvesRingBearers).hasSameSizeAs(Array.asList(vilya, nenya, narya));
  ///
  /// // assertions will fail
  /// assertThat(elvesRingBearers).hasSameSizeAs(Array.asList(1));
  /// assertThat(keyToValue).hasSameSizeAs(Array.asList('a', 'b', 'c', 'd'));
  /// ```
  ///
  /// @param other the `Iterable` to compare size with actual group.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the other `Iterable` is `null`.
  /// @throws AssertionError if the actual map and the given `Iterable` don't have the same size
  @Override
  public SELF hasSameSizeAs(Iterable<?> other) {
    maps.assertHasSameSizeAs(info, actual, other);
    return myself;
  }

  /// Verifies that the actual map has the same size as the given [Map].
  ///
  /// Examples:
  /// ```java
  /// import static com.google.common.collect.ImmutableMap.of;
  ///
  /// Map<Ring, TolkienCharacter> ringBearers = ImmutableMap.of(nenya, galadriel,
  ///                                                           narya, gandalf,
  ///                                                           vilya, elrond,
  ///                                                           oneRing, frodo);
  ///
  /// // assertion succeeds:
  /// assertThat(ringBearers).hasSameSizeAs(ImmutableMap.of(oneRing, frodo,
  ///                                                       narya, gandalf,
  ///                                                       nenya, galadriel,
  ///                                                       vilya, elrond));
  ///
  /// // assertions fails:
  /// assertThat(ringBearers).hasSameSizeAs(Collections.emptyMap());
  /// assertThat(ringBearers).hasSameSizeAs(ImmutableMap.of(nenya, galadriel,
  ///                                                       narya, gandalf,
  ///                                                       vilya, elrond));
  /// ```
  ///
  /// @param other the `Map` to compare size with actual map
  /// @return `this` assertion object
  /// @throws NullPointerException if the other `Map` is `null`
  /// @throws AssertionError if the actual map is `null`
  /// @throws AssertionError if the actual map and the given `Map` don't have the same size
  public SELF hasSameSizeAs(Map<?, ?> other) {
    maps.assertHasSameSizeAs(info, actual, other);
    return myself;
  }

  /// Verifies that the actual map contains the given entries, in any order.
  ///
  /// This assertion succeeds if both actual map and given entries are empty.
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// // assertions will pass
  /// assertThat(ringBearers).contains(entry(oneRing, frodo), entry(nenya, galadriel));
  /// assertThat(emptyMap).contains();
  ///
  /// // assertions will fail
  /// assertThat(ringBearers).contains(entry(oneRing, sauron));
  /// assertThat(ringBearers).contains(entry(oneRing, sauron), entry(oneRing, aragorn));
  /// assertThat(ringBearers).contains(entry(narya, gandalf), entry(oneRing, sauron));
  /// ```
  ///
  /// @param entries the given entries.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws NullPointerException if any of the entries in the given array is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map does not contain the given entries.
  @SafeVarargs
  public final SELF contains(Map.Entry<? extends K, ? extends V>... entries) {
    return containsForProxy(entries);
  }

  // This method is protected in order to be proxied for SoftAssertions / Assumptions.
  // The public method for it (the one not ending with "ForProxy") is marked as final and annotated with @SafeVarargs
  // in order to avoid compiler warning in user code
  protected SELF containsForProxy(Map.Entry<? extends K, ? extends V>[] entries) {
    maps.assertContains(info, actual, entries);
    return myself;
  }

  /// Verifies that the actual map contains at least one of the given entries.
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// // assertions will pass
  /// assertThat(ringBearers).containsAnyOf(entry(oneRing, frodo), entry(oneRing, sauron));
  /// assertThat(emptyMap).containsAnyOf();
  ///
  /// // assertion will fail
  /// assertThat(ringBearers).containsAnyOf(entry(oneRing, gandalf), entry(oneRing, aragorn));
  /// ```
  ///
  /// @param entries the given entries.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws NullPointerException if any of the entries in the given array is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map does not contain any of the given entries.
  /// @since 3.6.0
  @SafeVarargs
  public final SELF containsAnyOf(Map.Entry<? extends K, ? extends V>... entries) {
    return containsAnyOfForProxy(entries);
  }

  // This method is protected in order to be proxied for SoftAssertions / Assumptions.
  // The public method for it (the one not ending with "ForProxy") is marked as final and annotated with @SafeVarargs
  // in order to avoid compiler warning in user code
  protected SELF containsAnyOfForProxy(Map.Entry<? extends K, ? extends V>[] entries) {
    maps.assertContainsAnyOf(info, actual, entries);
    return myself;
  }

  /// Verifies that the actual map contains all entries of the given map, in any order.
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// Map<Ring, TolkienCharacter> elvesRingBearers = new HashMap<>();
  /// elvesRingBearers.put(nenya, galadriel);
  /// elvesRingBearers.put(narya, gandalf);
  /// elvesRingBearers.put(vilya, elrond);
  ///
  /// // assertions succeed
  /// assertThat(ringBearers).containsAllEntriesOf(elvesRingBearers);
  /// assertThat(ringBearers).containsAllEntriesOf(emptyMap);
  ///
  /// // assertion fails
  /// assertThat(elvesRingBearers).containsAllEntriesOf(ringBearers);
  /// ```
  ///
  /// @param other the map with the given entries.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws NullPointerException if any of the entries in the given map is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map does not contain the given entries.
  public SELF containsAllEntriesOf(Map<? extends K, ? extends V> other) {
    maps.assertContainsAllEntriesOf(info, actual, other);
    return myself;
  }

  /// Same as [#containsExactly(Map.Entry\[\])] but handles the conversion of [Map#entrySet()] to array.
  ///
  /// Verifies that the actual map contains only the entries of the given map and nothing else, **in order**.
  /// This assertion should only be used with maps that have a consistent iteration order (i.e. don't use it with
  /// [java.util.HashMap], prefer [#containsExactlyInAnyOrderEntriesOf(java.util.Map)] in that case).
  ///
  /// **Warning**: this assertion only works for maps that use key's equals method for key comparison, for example,
  /// it won't work for maps using case-insensitive string keys (the underlying reason is we need to know the map's key
  /// comparison strategy when checking the entries ordering, but that comparison strategy is not exposed in a [Map]).
  ///
  /// Examples:
  /// ```java
  /// // newLinkedHashMap builds a Map with iteration order corresponding to the insertion order
  /// Map<Ring, TolkienCharacter> ringBearers = newLinkedHashMap(entry(oneRing, frodo),
  ///                                                            entry(nenya, galadriel),
  ///                                                            entry(narya, gandalf));
  /// // assertion will pass
  /// assertThat(ringBearers).containsExactlyEntriesOf(newLinkedHashMap(entry(oneRing, frodo),
  ///                                                                   entry(nenya, galadriel),
  ///                                                                   entry(narya, gandalf)));
  ///
  /// // assertion will fail as actual and expected order differ
  /// assertThat(ringBearers).containsExactlyEntriesOf(newLinkedHashMap(entry(nenya, galadriel),
  ///                                                                   entry(narya, gandalf),
  ///                                                                   entry(oneRing, frodo)));
  /// // assertion will fail as actual and expected have different sizes
  /// assertThat(ringBearers).containsExactlyEntriesOf(newLinkedHashMap(entry(oneRing, frodo),
  ///                                                                   entry(nenya, galadriel),
  ///                                                                   entry(narya, gandalf),
  ///                                                                   entry(narya, gandalf)));
  /// ```
  ///
  /// @param map the given [Map] with the expected entries to be found in actual.
  /// @return `this` assertions object
  /// @throws NullPointerException if the given map is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws IllegalArgumentException if the given map is empty.
  /// @throws AssertionError if the actual map does not contain the entries of the given map with same order, i.e.
  ///           the actual map contains some or none of the entries of the given map, or the actual map contains more
  ///           entries than the entries of the given map or entries are the same but the order is not.
  /// @since 3.12.0
  public SELF containsExactlyEntriesOf(Map<? extends K, ? extends V> map) {
    return containsExactly(toEntries(map));
  }

  /// Same as [#containsOnly(Map.Entry\[\])] but handles the conversion of [Map#entrySet()] to array.
  ///
  /// Verifies that the actual map contains only the given entries and nothing else, in any order.
  ///
  /// Examples:
  /// ```java
  /// // newLinkedHashMap builds a Map with iteration order corresponding to the insertion order
  /// Map<Ring, TolkienCharacter> ringBearers = newLinkedHashMap(entry(oneRing, frodo),
  ///                                                            entry(nenya, galadriel),
  ///                                                            entry(narya, gandalf));
  ///
  /// // assertion will pass
  /// assertThat(ringBearers).containsExactlyInAnyOrderEntriesOf(newLinkedHashMap(entry(oneRing, frodo),
  ///                                                                             entry(nenya, galadriel),
  ///                                                                             entry(narya, gandalf)));
  ///
  /// // assertion will pass although actual and expected order differ
  /// assertThat(ringBearers).containsExactlyInAnyOrderEntriesOf(newLinkedHashMap(entry(nenya, galadriel),
  ///                                                                             entry(narya, gandalf),
  ///                                                                             entry(oneRing, frodo)));
  /// // assertion will fail as actual does not contain all expected entries
  /// assertThat(ringBearers).containsExactlyInAnyOrderEntriesOf(newLinkedHashMap(entry(oneRing, frodo),
  ///                                                                             entry(nenya, galadriel),
  ///                                                                             entry(vilya, elrond)));
  /// // assertion will fail as actual and expected have different sizes
  /// assertThat(ringBearers).containsExactlyInAnyOrderEntriesOf(newLinkedHashMap(entry(oneRing, frodo),
  ///                                                                             entry(nenya, galadriel),
  ///                                                                             entry(narya, gandalf),
  ///                                                                             entry(narya, gandalf)));
  /// ```
  ///
  /// @param map the given [Map] with the expected entries to be found in actual.
  /// @return `this` assertions object
  /// @throws NullPointerException if the given map is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws IllegalArgumentException if the given map is empty.
  /// @throws AssertionError if the actual map does not contain the entries of the given map, i.e. the actual map
  ///           contains some or none of the entries of the given map, or the actual map contains more entries than the entries
  ///           of the given map.
  /// @since 3.13.0
  public SELF containsExactlyInAnyOrderEntriesOf(Map<? extends K, ? extends V> map) {
    return containsOnly(toEntries(map));
  }

  private Map.Entry<? extends K, ? extends V>[] toEntries(Map<? extends K, ? extends V> map) {
    return map.entrySet().toArray(new Map.Entry[0]);
  }

  /// Verifies that the actual map contains the given entry.
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// // assertions will pass
  /// assertThat(ringBearers).containsEntry(oneRing, frodo).containsEntry(nenya, galadriel);
  ///
  /// // assertion will fail
  /// assertThat(ringBearers).containsEntry(oneRing, sauron);
  /// ```
  ///
  /// @param key the given key to check.
  /// @param value the given value to check.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws NullPointerException if any of the entries in the given array is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map does not contain the given entries.
  public SELF containsEntry(K key, V value) {
    maps.assertContains(info, actual, array(entry(key, value)));
    return myself;
  }

  /// Verifies that the actual map contains a value for the given `key` that satisfies the given `valueCondition`.
  ///
  /// Example:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// Condition<TolkienCharacter> elfBearer = new Condition<>("an elf bearer") {
  ///   public boolean matches(TolkienCharacter character) {
  ///     return character.getRace() == ELF;
  ///   }
  /// };
  ///
  /// // this assertion will pass
  /// assertThat(ringBearers).hasEntrySatisfying(nenya, elfBearer);
  ///
  /// // this assertion will fail
  /// assertThat(ringBearers).hasEntrySatisfying(oneRing, elfBearer);
  /// ```
  ///
  /// @param key the given key to check.
  /// @param valueCondition the given condition for check value.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given values is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map not contains the given `key`.
  /// @throws AssertionError if the actual map contains the given key, but value not match the given `valueCondition`.
  /// @since 2.6.0 / 3.6.0
  public SELF hasEntrySatisfying(K key, Condition<? super V> valueCondition) {
    maps.assertHasEntrySatisfying(info, actual, key, valueCondition);
    return myself;
  }

  /// Verifies that the actual map contains the value for given `key` that satisfy given `valueRequirements`.
  ///
  /// Example:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// // this assertion will pass
  /// assertThat(ringBearers).hasEntrySatisfying(nenya, character -> {
  ///   assertThat(character.getName()).contains("driel");
  ///   assertThat(character.getRace()).isEqualTo(ELF);
  /// });
  ///
  /// // this assertion will fail
  /// assertThat(ringBearers).hasEntrySatisfying(oneRing, character -> {
  ///   assertThat(character.getRace()).isEqualTo(ELF);
  /// });
  /// ```
  ///
  /// @param key the given key to check.
  /// @param valueRequirements the given requirements for check value.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given values is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map not contains the given `key`.
  /// @throws AssertionError if the actual map contains the given key, but value not pass the given `valueRequirements`.
  /// @since 3.6.0
  public SELF hasEntrySatisfying(K key, Consumer<? super V> valueRequirements) {
    maps.assertHasEntrySatisfying(info, actual, key, valueRequirements);
    return myself;
  }

  /// Verifies that the actual map contains an entry satisfying the given `entryCondition`.
  ///
  /// Example:
  /// ```java
  /// Map<TolkienCharacter, Ring> ringBearers = new HashMap<>();
  /// ringBearers.put(galadriel, nenya);
  /// ringBearers.put(gandalf, narya);
  /// ringBearers.put(elrond, vilya);
  /// ringBearers.put(frodo, oneRing);
  ///
  /// Condition<Map.Entry<TolkienCharacter, Ring>> oneRingManBearer = new Condition<Map.Entry<TolkienCharacter, Ring>>("One ring man bearer") {
  ///   public boolean matches(Map.Entry<TolkienCharacter, Ring> entry) {
  ///     return entry.getKey().getRace() == MAN && entry.getValue() == oneRing;
  ///   }
  /// };
  ///
  /// // assertion will fail
  /// assertThat(ringBearers).hasEntrySatisfying(oneRingManBearer);
  ///
  /// ringBearers.put(isildur, oneRing);
  ///
  /// // now assertion will pass
  /// assertThat(ringBearers).hasEntrySatisfying(oneRingManBearer);
  /// ```
  ///
  /// @param entryCondition the condition for searching entry.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if there is no entry matching given `entryCondition`.
  /// @since 2.7.0 / 3.7.0
  public SELF hasEntrySatisfying(Condition<? super Map.Entry<K, V>> entryCondition) {
    maps.assertHasEntrySatisfying(info, actual, entryCondition);
    return myself;
  }

  /// Verifies that the actual map contains an entry with a key satisfying the given `keyCondition`
  /// and a value satisfying the given `valueCondition`.
  ///
  /// Example:
  /// ```java
  /// Map<TolkienCharacter, Ring> ringBearers = new HashMap<>();
  /// ringBearers.put(galadriel, nenya);
  /// ringBearers.put(gandalf, narya);
  /// ringBearers.put(elrond, vilya);
  /// ringBearers.put(frodo, oneRing);
  ///
  /// Condition<TolkienCharacter> isMan = new Condition<TolkienCharacter>("is man") {
  ///   public boolean matches(TolkienCharacter tolkienCharacter) {
  ///     return tolkienCharacter.getRace() == MAN;
  ///   }
  /// };
  ///
  /// Condition<Ring> oneRingBearer = new Condition<Ring>("One ring bearer") {
  ///   public boolean matches(Ring ring) {
  ///     return ring == oneRing;
  ///   }
  /// };
  ///
  /// // assertion will fail
  /// assertThat(ringBearers).hasEntrySatisfying(isMan, oneRingBearer);
  ///
  /// ringBearers.put(isildur, oneRing);
  ///
  /// // now assertion will pass
  /// assertThat(ringBearers).hasEntrySatisfying(isMan, oneRingBearer);
  /// ```
  ///
  /// @param keyCondition the condition to be matched by the entry's key.
  /// @param valueCondition the condition to be matched by the entry's value.
  /// @return `this` assertion object.
  /// @throws NullPointerException if any of the given conditions is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if there is no entry with a key matching `keyCondition` and a value matching
  ///           `valueCondition`.
  /// @since 2.7.0 / 3.7.0
  public SELF hasEntrySatisfying(Condition<? super K> keyCondition, Condition<? super V> valueCondition) {
    maps.assertHasEntrySatisfyingConditions(info, actual, keyCondition, valueCondition);
    return myself;
  }

  /// Verifies that the actual map contains an entry with a key satisfying the given `keyCondition`.
  ///
  /// Example:
  /// ```java
  /// Map<TolkienCharacter, Ring> ringBearers = new HashMap<>();
  /// ringBearers.put(galadriel, nenya);
  /// ringBearers.put(gandalf, narya);
  /// ringBearers.put(elrond, vilya);
  /// ringBearers.put(frodo, oneRing);
  ///
  /// Condition<TolkienCharacter> isElf = new Condition<TolkienCharacter>("is elf") {
  ///   public boolean matches(TolkienCharacter tolkienCharacter) {
  ///     return tolkienCharacter.getRace() == ELF;
  ///   }
  /// };
  ///
  /// Condition<TolkienCharacter> isOrc = new Condition<TolkienCharacter>("is orc") {
  ///   public boolean matches(TolkienCharacter tolkienCharacter) {
  ///     return tolkienCharacter.getRace() == ORC;
  ///   }
  /// };
  ///
  /// // assertion will pass
  /// assertThat(ringBearers).hasKeySatisfying(isElf);
  ///
  /// // assertion will fail
  /// assertThat(ringBearers).hasKeySatisfying(isOrc);
  /// ```
  ///
  /// @param keyCondition the condition to be matched by the entry's key.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if there is no key matching the given `keyCondition`.
  /// @since 2.7.0 / 3.7.0
  public SELF hasKeySatisfying(Condition<? super K> keyCondition) {
    maps.assertHasKeySatisfying(info, actual, keyCondition);
    return myself;
  }

  /// Verifies that the actual map contains an entry with a value satisfying the given `valueCondition`.
  ///
  /// Example:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// Condition<TolkienCharacter> isElf = new Condition<TolkienCharacter>("is elf") {
  ///   public boolean matches(TolkienCharacter tolkienCharacter) {
  ///     return tolkienCharacter.getRace() == ELF;
  ///   }
  /// };
  ///
  /// Condition<TolkienCharacter> isOrc = new Condition<TolkienCharacter>("is orc") {
  ///   public boolean matches(TolkienCharacter tolkienCharacter) {
  ///     return tolkienCharacter.getRace() == ORC;
  ///   }
  /// };
  ///
  /// // assertion will pass
  ///
  /// assertThat(ringBearers).hasValueSatisfying(isElf);
  /// // assertion will fail
  /// assertThat(ringBearers).hasValueSatisfying(isOrc);
  /// ```
  ///
  /// @param valueCondition the condition to be matched by the entry's value.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if there is no value matching the given `valueCondition`.
  /// @since 2.7.0 / 3.7.0
  public SELF hasValueSatisfying(Condition<? super V> valueCondition) {
    maps.assertHasValueSatisfying(info, actual, valueCondition);
    return myself;
  }

  /// Verifies that the actual map does not contain the given entries.
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// // assertion will pass
  /// assertThat(ringBearers).doesNotContain(entry(oneRing, aragorn), entry(oneRing, sauron));
  ///
  /// // assertions will fail
  /// assertThat(ringBearers).doesNotContain(entry(oneRing, frodo));
  /// assertThat(ringBearers).doesNotContain(entry(oneRing, frodo), entry(oneRing, aragorn));
  /// ```
  ///
  /// @param entries the given entries.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map contains any of the given entries.
  @SafeVarargs
  public final SELF doesNotContain(Map.Entry<? extends K, ? extends V>... entries) {
    return doesNotContainForProxy(entries);
  }

  // This method is protected in order to be proxied for SoftAssertions / Assumptions.
  // The public method for it (the one not ending with "ForProxy") is marked as final and annotated with @SafeVarargs
  // in order to avoid compiler warning in user code
  protected SELF doesNotContainForProxy(Map.Entry<? extends K, ? extends V>[] entries) {
    maps.assertDoesNotContain(info, actual, entries);
    return myself;
  }

  /// Verifies that the actual map does not contain the given entry.
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// // assertion will pass
  /// assertThat(ringBearers).doesNotContainEntry(oneRing, aragorn);
  ///
  /// // assertion will fail
  /// assertThat(ringBearers).doesNotContain(oneRing, frodo);
  /// ```
  ///
  /// @param key key of the entry.
  /// @param value value of the entry.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map contains any of the given entries.
  public SELF doesNotContainEntry(K key, V value) {
    maps.assertDoesNotContain(info, actual, array(entry(key, value)));
    return myself;
  }

  /// Verifies that the actual map contains the given key.
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  ///
  /// // assertion will pass
  /// assertThat(ringBearers).containsKey(vilya);
  ///
  /// // assertion will fail
  /// assertThat(ringBearers).containsKey(oneRing);
  /// ```
  ///
  /// @param key the given key
  /// @return `this` assertions object
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map does not contain the given key.
  public SELF containsKey(K key) {
    return containsKeys(key);
  }

  /// Verifies that the actual map contains the given keys.
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// // assertions will pass
  /// assertThat(ringBearers).containsKeys(nenya, oneRing);
  ///
  /// // assertions will fail
  /// assertThat(ringBearers).containsKeys(vilya);
  /// assertThat(ringBearers).containsKeys(vilya, oneRing);
  /// ```
  ///
  /// @param keys the given keys
  /// @return `this` assertions object
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map does not contain the given key.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  @SafeVarargs
  public final SELF containsKeys(K... keys) {
    return containsKeysForProxy(keys);
  }

  // This method is protected in order to be proxied for SoftAssertions / Assumptions.
  // The public method for it (the one not ending with "ForProxy") is marked as final and annotated with @SafeVarargs
  // in order to avoid compiler warning in user code
  protected SELF containsKeysForProxy(K[] keys) {
    maps.assertContainsKeys(info, actual, keys);
    return myself;
  }

  /// Verifies that the actual map does not contain the given key.
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> elvesRingBearers = new HashMap<>();
  /// elvesRingBearers.put(nenya, galadriel);
  /// elvesRingBearers.put(narya, gandalf);
  /// elvesRingBearers.put(vilya, elrond);
  ///
  /// // assertion will pass
  /// assertThat(elvesRingBearers).doesNotContainKey(oneRing);
  ///
  /// // assertion will fail
  /// assertThat(elvesRingBearers).doesNotContainKey(vilya);
  /// ```
  ///
  /// @param key the given key
  /// @return `this` assertions object
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map contains the given key.
  public SELF doesNotContainKey(K key) {
    return doesNotContainKeys(key);
  }

  /// Verifies that the actual map does not contain any of the given keys.
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> elvesRingBearers = new HashMap<>();
  /// elvesRingBearers.put(nenya, galadriel);
  /// elvesRingBearers.put(narya, gandalf);
  /// elvesRingBearers.put(vilya, elrond);
  ///
  /// // assertion will pass
  /// assertThat(elvesRingBearers).doesNotContainKeys(oneRing, someManRing);
  ///
  /// // assertions will fail
  /// assertThat(elvesRingBearers).doesNotContainKeys(vilya, nenya);
  /// assertThat(elvesRingBearers).doesNotContainKeys(vilya, oneRing);
  /// ```
  ///
  /// @param keys the given keys
  /// @return `this` assertions object
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map contains the given key.
  @SafeVarargs
  public final SELF doesNotContainKeys(K... keys) {
    return doesNotContainKeysForProxy(keys);
  }

  // This method is protected in order to be proxied for SoftAssertions / Assumptions.
  // The public method for it (the one not ending with "ForProxy") is marked as final and annotated with @SafeVarargs
  // in order to avoid compiler warning in user code
  protected SELF doesNotContainKeysForProxy(K[] keys) {
    maps.assertDoesNotContainKeys(info, actual, keys);
    return myself;
  }

  /// Verifies that the actual map contains only the given keys and nothing else, in any order.
  ///
  /// The verification tries to honor the key comparison semantic of the underlying map implementation.
  /// The map under test has to be cloned to identify unexpected elements, but depending on the map implementation
  /// this may not always be possible. In case it is not possible, a regular map is used and the key comparison strategy
  /// may not be the same as the map under test.
  ///
  /// Examples :
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// // assertion will pass
  /// assertThat(ringBearers).containsOnlyKeys(oneRing, nenya, narya, vilya);
  ///
  /// // assertion will fail
  /// assertThat(ringBearers).containsOnlyKeys(oneRing, nenya);
  /// ```
  ///
  /// @param keys the given keys that should be in the actual map.
  /// @return `this` assertions object
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map does not contain the given keys, i.e. the actual map contains some or
  ///           none of the given keys, or the actual map contains more entries than the given ones.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  @SafeVarargs
  public final SELF containsOnlyKeys(K... keys) {
    return containsOnlyKeysForProxy(keys);
  }

  // This method is protected in order to be proxied for SoftAssertions / Assumptions.
  // The public method for it (the one not ending with "ForProxy") is marked as final and annotated with @SafeVarargs
  // in order to avoid compiler warning in user code
  protected SELF containsOnlyKeysForProxy(K[] keys) {
    maps.assertContainsOnlyKeys(info, actual, keys);
    return myself;
  }

  /// Verifies that the actual map contains only the given keys and nothing else, in any order.
  ///
  /// The verification tries to honor the key comparison semantic of the underlying map implementation.
  /// The map under test has to be cloned to identify unexpected elements, but depending on the map implementation
  /// this may not always be possible. In case it is not possible, a regular map is used and the key comparison strategy
  /// may not be the same as the map under test.
  ///
  /// Examples :
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// // assertion will pass
  /// assertThat(ringBearers).containsOnlyKeys(Arrays.asList(oneRing, nenya, narya, vilya));
  ///
  /// // assertions will fail
  /// assertThat(ringBearers).containsOnlyKeys(Arrays.asList(oneRing, nenya));
  /// assertThat(ringBearers).containsOnlyKeys(Arrays.asList(oneRing, nenya, narya, vilya, nibelungRing));
  /// ```
  ///
  /// @param keys the given keys that should be in the actual map.
  /// @return `this` assertions object
  /// @throws AssertionError if the actual map is `null` or empty.
  /// @throws AssertionError if the actual map does not contain the given keys, i.e. the actual map contains some or
  ///           none of the given keys, or the actual map's keys contains keys not in the given ones.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @since 3.12.0
  public SELF containsOnlyKeys(Iterable<? extends K> keys) {
    if (keys instanceof Path) {
      // do not treat Path as an Iterable
      K path = (K) keys;
      maps.assertContainsOnlyKeys(info, actual, singleton(path));
    } else {
      maps.assertContainsOnlyKeys(info, actual, keys);
    }
    return myself;
  }

  /// Verifies that the actual map contains the given value.
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// // assertion will pass
  /// assertThat(ringBearers).containsValue(frodo);
  ///
  /// // assertion will fail
  /// assertThat(ringBearers).containsValue(sauron);
  /// ```
  ///
  /// @param value the value to look for.
  /// @return `this` assertions object
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map does not contain the given value.
  public SELF containsValue(V value) {
    maps.assertContainsValue(info, actual, value);
    return myself;
  }

  /// Verifies that the actual map contains the given values.
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// // assertion will pass
  /// assertThat(ringBearers).containsValues(frodo, galadriel);
  ///
  /// // assertions will fail
  /// assertThat(ringBearers).containsValues(sauron, aragorn);
  /// assertThat(ringBearers).containsValues(sauron, frodo);
  /// ```
  ///
  /// @param values the values to look for in the actual map.
  /// @return `this` assertions object
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map does not contain the given values.
  @SafeVarargs
  public final SELF containsValues(V... values) {
    return containsValuesForProxy(values);
  }

  // This method is protected in order to be proxied for SoftAssertions / Assumptions.
  // The public method for it (the one not ending with "ForProxy") is marked as final and annotated with @SafeVarargs
  // in order to avoid compiler warning in user code
  protected SELF containsValuesForProxy(V[] values) {
    maps.assertContainsValues(info, actual, values);
    return myself;
  }

  /// Verifies that the actual map does not contain the given value.
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// // assertion will pass
  /// assertThat(ringBearers).doesNotContainValue(aragorn);
  ///
  /// // assertion will fail
  /// assertThat(ringBearers).doesNotContainValue(frodo);
  /// ```
  ///
  /// @param value the value that should not be in actual map.
  /// @return `this` assertions object
  /// @throws AssertionError if the actual map is `null`.
  /// @throws AssertionError if the actual map contains the given value.
  public SELF doesNotContainValue(V value) {
    maps.assertDoesNotContainValue(info, actual, value);
    return myself;
  }

  /// Verifies that the actual map contains only the given entries and nothing else, in any order.
  ///
  /// The verification tries to honor the key comparison semantic of the underlying map implementation.
  /// The map under test has to be cloned to identify unexpected elements, but depending on the map implementation
  /// this may not always be possible. In case it is not possible, a regular map is used and the key comparison strategy
  /// may not be the same as the map under test.
  ///
  /// Examples :
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = new HashMap<>();
  /// ringBearers.put(nenya, galadriel);
  /// ringBearers.put(narya, gandalf);
  /// ringBearers.put(vilya, elrond);
  /// ringBearers.put(oneRing, frodo);
  ///
  /// // assertions will pass
  /// assertThat(ringBearers).containsOnly(entry(oneRing, frodo),
  ///                                      entry(nenya, galadriel),
  ///                                      entry(narya, gandalf),
  ///                                      entry(vilya, elrond));
  ///
  /// assertThat(Collections.emptyMap()).containsOnly();
  ///
  /// // assertion will fail
  /// assertThat(ringBearers).containsOnly(entry(oneRing, frodo), entry(nenya, galadriel));
  /// ```
  ///
  /// @param entries the entries that should be in the actual map.
  /// @return `this` assertions object
  /// @throws AssertionError if the actual map is `null`.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws AssertionError if the actual map does not contain the given entries, i.e. the actual map contains some or
  ///           none of the given entries, or the actual map contains more entries than the given ones.
  @SafeVarargs
  public final SELF containsOnly(Map.Entry<? extends K, ? extends V>... entries) {
    return containsOnlyForProxy(entries);
  }

  // This method is protected in order to be proxied for SoftAssertions / Assumptions.
  // The public method for it (the one not ending with "ForProxy") is marked as final and annotated with @SafeVarargs
  // in order to avoid compiler warning in user code
  protected SELF containsOnlyForProxy(Map.Entry<? extends K, ? extends V>[] entries) {
    maps.assertContainsOnly(info, actual, entries);
    return myself;
  }

  /// Verifies that the actual map contains only the given entries and nothing else, **in order**.
  /// This assertion should only be used with maps that have a consistent iteration order (i.e. don't use it with
  /// [java.util.HashMap], prefer [#containsOnly(java.util.Map.Entry...)] in that case).
  ///
  /// **Warning**: this assertion only works for maps that use key's equals method for key comparison, for example,
  /// it won't work for maps using case-insensitive string keys (the underlying reason is we need to know the map's key
  /// comparison strategy when checking the entries ordering, but that comparison strategy is not exposed in a [Map]).
  ///
  /// Examples:
  /// ```java
  /// // newLinkedHashMap builds a Map with iteration order corresponding to the insertion order
  /// Map<Ring, TolkienCharacter> ringBearers = newLinkedHashMap(entry(oneRing, frodo),
  ///                                                            entry(nenya, galadriel),
  ///                                                            entry(narya, gandalf));
  /// // assertions will pass
  /// assertThat(ringBearers).containsExactly(entry(oneRing, frodo),
  ///                                         entry(nenya, galadriel),
  ///                                         entry(narya, gandalf));
  ///
  /// assertThat(Collections.emptyMap()).containsExactly();
  ///
  /// // assertion will fail as actual and expected order differ
  /// assertThat(ringBearers).containsExactly(entry(nenya, galadriel),
  ///                                         entry(narya, gandalf),
  ///                                         entry(oneRing, frodo));
  /// ```
  ///
  /// @param entries the given entries.
  /// @return `this` assertions object
  /// @throws NullPointerException if the given entries array is `null`.
  /// @throws AssertionError if the actual map is `null`.
  /// @throws IllegalArgumentException if the given entries array is empty.
  /// @throws AssertionError if the actual map does not contain the given entries with same order, i.e. the actual map
  ///           contains some or none of the given entries, or the actual map contains more entries than the given ones
  ///           or entries are the same but the order is not.
  @SafeVarargs
  public final SELF containsExactly(Map.Entry<? extends K, ? extends V>... entries) {
    return containsExactlyForProxy(entries);
  }

  // This method is protected in order to be proxied for SoftAssertions / Assumptions.
  // The public method for it (the one not ending with "ForProxy") is marked as final and annotated with @SafeVarargs
  // in order to avoid compiler warning in user code
  protected SELF containsExactlyForProxy(Map.Entry<? extends K, ? extends V>[] entries) {
    maps.assertContainsExactly(info, actual, entries);
    return myself;
  }

  /// Verifies that the actual map is unmodifiable, i.e. throws an [UnsupportedOperationException] with
  /// any attempt to modify the map.
  ///
  /// Example:
  /// ```java
  /// // assertions succeeds
  /// assertThat(Collections.unmodifiableMap(new HashMap<>())).isUnmodifiable();
  ///
  /// // assertions fails
  /// assertThat(new HashMap<>()).isUnmodifiable();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual collection is modifiable.
  /// @see java.util.Collections#unmodifiableMap(Map)
  /// @since 3.24.0
  @Beta
  public SELF isUnmodifiable() {
    isNotNull();
    assertIsUnmodifiable();
    return myself;
  }

  private void assertIsUnmodifiable() {
    switch (actual.getClass().getName()) {
    case "java.util.Collections$EmptyNavigableMap":
    case "java.util.Collections$EmptyMap":
    case "java.util.Collections$EmptySortedMap":
    case "java.util.Collections$SingletonMap":
      // unmodifiable by contract, although not all methods throw UnsupportedOperationException
      return;
    }

    expectUnsupportedOperationException(actual::clear, "Map.clear()");
    expectUnsupportedOperationException(() -> actual.compute(null, (k, v) -> v), "Map.compute(null, (k, v) -> v)");
    expectUnsupportedOperationException(() -> actual.computeIfAbsent(null, k -> null), "Map.computeIfAbsent(null, k -> null)");
    expectUnsupportedOperationException(() -> actual.computeIfPresent(null, (k, v) -> v),
                                        "Map.computeIfPresent(null, (k, v) -> v)");
    expectUnsupportedOperationException(() -> actual.merge(null, null, (v1, v2) -> v1), "Map.merge(null, null, (v1, v2) -> v1))");
    expectUnsupportedOperationException(() -> actual.put(null, null), "Map.put(null, null)");
    expectUnsupportedOperationException(() -> actual.putAll(new HashMap<>()), "Map.putAll(new HashMap<>())");
    expectUnsupportedOperationException(() -> actual.putIfAbsent(null, null), "Map.putIfAbsent(null, null)");
    expectUnsupportedOperationException(() -> actual.replace(null, null, null), "Map.replace(null, null, null)");
    expectUnsupportedOperationException(() -> actual.replace(null, null), "Map.replace(null, null)");
    expectUnsupportedOperationException(() -> actual.remove(null), "Map.remove(null)");
    expectUnsupportedOperationException(() -> actual.remove(null, null), "Map.remove(null, null)");
    expectUnsupportedOperationException(() -> actual.replaceAll((k, v) -> v), "Map.replaceAll((k, v) -> v)");

    if (actual instanceof NavigableMap) {
      NavigableMap<K, V> navigableMap = (NavigableMap<K, V>) actual;
      expectUnsupportedOperationException(navigableMap::pollFirstEntry, "NavigableMap.pollFirstEntry()");
      expectUnsupportedOperationException(navigableMap::pollLastEntry, "NavigableMap.pollLastEntry()");
    }
  }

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

  /// Do not use this method.
  ///
  /// @throws UnsupportedOperationException if this method is called.
  /// @deprecated Custom element Comparator is not supported for MapEntry comparison.
  @Override
  @Deprecated
  public SELF usingElementComparator(Comparator<? super Map.Entry<? extends K, ? extends V>> customComparator) {
    throw new UnsupportedOperationException("custom element Comparator is not supported for MapEntry comparison");
  }

  /// Do not use this method.
  ///
  /// @throws UnsupportedOperationException if this method is called.
  /// @deprecated Custom element Comparator is not supported for MapEntry comparison.
  @Override
  @Deprecated
  public SELF usingDefaultElementComparator() {
    throw new UnsupportedOperationException("custom element Comparator is not supported for MapEntry comparison");
  }

  // override methods to avoid compilation error when chaining an AbstractAssert method with a AbstractMapAssert one
  // this is pretty sad, a better fix for that would be welcome

  @Override
  @CheckReturnValue
  public SELF as(String description, Object... args) {
    return super.as(description, args);
  }

  @Override
  @CheckReturnValue
  public SELF as(Description description) {
    return super.as(description);
  }

  @Override
  @CheckReturnValue
  public SELF describedAs(Description description) {
    return super.describedAs(description);
  }

  @Override
  @CheckReturnValue
  public SELF describedAs(String description, Object... args) {
    return super.describedAs(description, args);
  }

  @Override
  public SELF doesNotHave(Condition<? super ACTUAL> condition) {
    return super.doesNotHave(condition);
  }

  @Override
  public SELF doesNotHaveSameClassAs(Object other) {
    return super.doesNotHaveSameClassAs(other);
  }

  @Override
  public SELF has(Condition<? super ACTUAL> condition) {
    return super.has(condition);
  }

  @Override
  public SELF hasSameClassAs(Object other) {
    return super.hasSameClassAs(other);
  }

  @Override
  public SELF hasToString(String expectedToString) {
    return super.hasToString(expectedToString);
  }

  @Override
  public SELF is(Condition<? super ACTUAL> condition) {
    return super.is(condition);
  }

  @Override
  public SELF isEqualTo(Object expected) {
    return super.isEqualTo(expected);
  }

  @Override
  public SELF isExactlyInstanceOf(Class<?> type) {
    return super.isExactlyInstanceOf(type);
  }

  @Override
  public SELF isIn(Iterable<?> values) {
    return super.isIn(values);
  }

  @Override
  public SELF isIn(Object... values) {
    return super.isIn(values);
  }

  @Override
  public SELF isInstanceOf(Class<?> type) {
    return super.isInstanceOf(type);
  }

  @Override
  public SELF isInstanceOfAny(Class<?>... types) {
    return super.isInstanceOfAny(types);
  }

  @Override
  public SELF isNot(Condition<? super ACTUAL> condition) {
    return super.isNot(condition);
  }

  @Override
  public SELF isNotEqualTo(Object other) {
    return super.isNotEqualTo(other);
  }

  @Override
  public SELF isNotExactlyInstanceOf(Class<?> type) {
    return super.isNotExactlyInstanceOf(type);
  }

  @Override
  public SELF isNotIn(Iterable<?> values) {
    return super.isNotIn(values);
  }

  @Override
  public SELF isNotIn(Object... values) {
    return super.isNotIn(values);
  }

  @Override
  public SELF isNotInstanceOf(Class<?> type) {
    return super.isNotInstanceOf(type);
  }

  @Override
  public SELF isNotInstanceOfAny(Class<?>... types) {
    return super.isNotInstanceOfAny(types);
  }

  @Override
  public SELF isNotOfAnyClassIn(Class<?>... types) {
    return super.isNotOfAnyClassIn(types);
  }

  @Override
  public SELF isNotNull() {
    return super.isNotNull();
  }

  @Override
  public SELF isNotSameAs(Object other) {
    return super.isNotSameAs(other);
  }

  @Override
  public SELF isOfAnyClassIn(Class<?>... types) {
    return super.isOfAnyClassIn(types);
  }

  @Override
  public SELF isSameAs(Object expected) {
    return super.isSameAs(expected);
  }

  @Override
  @CheckReturnValue
  public SELF overridingErrorMessage(String newErrorMessage, Object... args) {
    return super.overridingErrorMessage(newErrorMessage, args);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    return super.usingDefaultComparator();
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super ACTUAL> customComparator) {
    return usingComparator(customComparator, null);
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super ACTUAL> customComparator, String customComparatorDescription) {
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF withFailMessage(String newErrorMessage, Object... args) {
    return super.withFailMessage(newErrorMessage, args);
  }

  @Override
  @CheckReturnValue
  public SELF withThreadDumpOnError() {
    return super.withThreadDumpOnError();
  }

  /// Returns an `Assert` object that allows performing assertions on the size of the [Map] under test.
  ///
  /// Once this method is called, the object under test is no longer the [Map] but its size,
  /// to perform assertions on the [Map], call [AbstractMapSizeAssert#returnToMap()].
  ///
  /// Examples:
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = newHashMap(entry(oneRing, frodo),
  ///                                                      entry(nenya, galadriel),
  ///                                                      entry(narya, gandalf));
  ///
  /// // assertion will pass:
  /// assertThat(ringBearers).size().isGreaterThan(1)
  ///                        .isLessThanOrEqualTo(3)
  ///                        .returnToMap().contains(entry(oneRing, frodo),
  ///                                                entry(nenya, galadriel),
  ///                                                entry(narya, gandalf));
  ///
  /// // assertion will fail:
  /// assertThat(ringBearers).size().isGreaterThan(5);
  /// ```
  ///
  /// @return a [AbstractMapSizeAssert] to allow assertions on the number of key-value mappings in this map
  /// @throws NullPointerException if the given map is `null`.
  @SuppressWarnings({ "unchecked", "rawtypes" }) // FIXME gh-4210
  @CheckReturnValue
  public AbstractMapSizeAssert<SELF, ACTUAL, K, V> size() {
    requireNonNull(actual, "Can not perform assertions on the size of a null map.");
    return new MapSizeAssert(this);
  }

  /// Extract the values of given keys from the map under test into an array, this new array becoming
  /// the object under test.
  ///
  /// For example, if you specify "id", "name" and "email" keys then the array will contain the map values for
  /// these keys, you can then perform array assertions on the extracted values.
  ///
  /// If a given key is not present in the map under test, a null value is extracted.
  ///
  /// Example:
  /// ```java
  /// Map<String, Object> map = new HashMap<>();
  /// map.put("name", "kawhi");
  /// map.put("age", 25);
  ///
  /// assertThat(map).extracting("name", "age")
  ///                .contains("kawhi", 25);
  /// ```
  ///
  /// Note that the order of extracted keys value is consistent with the iteration order of the array under test.
  ///
  /// Nested keys are not yet supported, passing "name.first" won't get a value for "name" and then try to extract
  /// "first" from the previously extracted value, instead it will simply look for a value under "name.first" key.
  ///
  /// @param keys the keys used to get values from the map under test
  /// @return a new assertion object whose object under test is the array containing the extracted map values
  /// @deprecated use [#extractingByKeys(Object\[\])] instead
  @Deprecated
  @CheckReturnValue
  public AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> extracting(Object... keys) {
    isNotNull();
    List<Object> extractedValues = Stream.of(keys).map(actual::get).collect(toList());
    String extractedPropertiesOrFieldsDescription = extractedDescriptionOf(keys);
    String description = mostRelevantDescription(info.description(), extractedPropertiesOrFieldsDescription);
    return newListAssertInstance(extractedValues).as(description);
  }

  /// Extract the values of given keys from the map under test into an array, this new array becoming
  /// the object under test.
  ///
  /// For example, if you specify "id", "name" and "email" keys then the array will contain the map values for
  /// these keys, you can then perform array assertions on the extracted values.
  ///
  /// If a given key is not present in the map under test, a null value is extracted.
  ///
  /// Example:
  /// ```java
  /// Map<String, Object> map = new HashMap<>();
  /// map.put("name", "kawhi");
  /// map.put("age", 25);
  ///
  /// assertThat(map).extractingByKeys("name", "age")
  ///                .contains("kawhi", 25);
  /// ```
  ///
  /// Note that:
  ///
  /// - The order of the extracted key values is consistent with the iteration order of given keys.
  /// - Providing no keys will result in an empty list.
  ///
  /// @param keys the keys used to get values from the map under test
  /// @return a new assertion object whose object under test is the array containing the extracted map values
  /// @since 3.14.0
  @CheckReturnValue
  @SafeVarargs
  public final AbstractListAssert<?, List<? extends V>, V, ObjectAssert<V>> extractingByKeys(K... keys) {
    return extractingByKeysForProxy(keys);
  }

  // This method is protected in order to be proxied for SoftAssertions / Assumptions.
  // The public method for it (the one not ending with "ForProxy") is marked as final and annotated with @SafeVarargs
  // in order to avoid compiler warning in user code
  protected AbstractListAssert<?, List<? extends V>, V, ObjectAssert<V>> extractingByKeysForProxy(K[] keys) {
    isNotNull();
    List<V> extractedValues = Stream.of(keys).map(actual::get).collect(toList());
    String extractedPropertiesOrFieldsDescription = extractedDescriptionOf((Object[]) keys);
    String description = mostRelevantDescription(info.description(), extractedPropertiesOrFieldsDescription);
    return newListAssertInstance(extractedValues).withAssertionState(myself).as(description);
  }

  /// Extract the value of given key from the map under test, the extracted value becoming the new object under test.
  ///
  /// For example, if you specify "id" key, then the object under test will be the map value for this key.
  ///
  /// If a given key is not present in the map under test, a null value is extracted.
  ///
  /// Example:
  /// ```java
  /// Map<String, Object> map = new HashMap<>();
  /// map.put("name", "kawhi");
  ///
  /// assertThat(map).extracting("name")
  ///                .isEqualTo("kawhi");
  /// ```
  ///
  /// Nested keys are not yet supported, passing "name.first" won't get a value for "name" and then try to extract
  /// "first" from the previously extracted value, instead it will simply look for a value under "name.first" key.
  ///
  /// @param key the key used to get value from the map under test
  /// @return a new [ObjectAssert] instance whose object under test is the extracted map value
  /// @since 3.13.0
  /// @deprecated use [#extractingByKey(Object)] instead
  @Deprecated
  @CheckReturnValue
  public AbstractObjectAssert<?, ?> extracting(Object key) {
    isNotNull();
    Object extractedValue = actual.get(key);
    String extractedPropertyOrFieldDescription = extractedDescriptionOf(key);
    String description = mostRelevantDescription(info.description(), extractedPropertyOrFieldDescription);
    return newObjectAssert(extractedValue).as(description);
  }

  /// Extract the value of given key from the map under test, the extracted value becoming the new object under test.
  ///
  /// For example, if you specify "id" key, then the object under test will be the map value for this key.
  ///
  /// If a given key is not present in the map under test, a null value is extracted.
  ///
  /// Example:
  /// ```java
  /// Map<String, Object> map = new HashMap<>();
  /// map.put("name", "kawhi");
  ///
  /// assertThat(map).extractingByKey("name")
  ///                .isEqualTo("kawhi");
  /// ```
  ///
  /// @param key the key used to get value from the map under test
  /// @return a new [ObjectAssert] instance whose object under test is the extracted map value
  /// @see #extractingByKey(Object, InstanceOfAssertFactory)
  /// @since 3.14.0
  @CheckReturnValue
  public AbstractObjectAssert<?, V> extractingByKey(K key) {
    return internalExtractingByKey(key);
  }

  /// Extract the value of given key from the map under test, the extracted value becoming the new object under test.
  ///
  /// For example, if you specify "id" key, then the object under test will be the map value for this key.
  ///
  /// If a given key is not present in the map under test, the assertion will fail.
  ///
  /// The `assertFactory` parameter allows to specify an [InstanceOfAssertFactory], which is used to get the
  /// assertions narrowed to the factory type.
  ///
  /// Wrapping the given [InstanceOfAssertFactory] with [Assertions#as(InstanceOfAssertFactory)] makes the
  /// assertion more readable.
  ///
  /// Example:
  /// ```java
  /// Map<String, Object> map = new HashMap<>();
  /// map.put("name", "kawhi");
  ///
  /// assertThat(map).extractingByKey("name", as(InstanceOfAssertFactories.STRING))
  ///                .startsWith("kaw");
  /// ```
  ///
  /// Nested keys are not yet supported, passing "name.first" won't get a value for "name" and then try to extract
  /// "first" from the previously extracted value, instead it will simply look for a value under "name.first" key.
  ///
  /// @param <ASSERT> the type of the resulting `Assert`
  /// @param key the key used to get value from the map under test
  /// @param assertFactory the factory which verifies the type and creates the new `Assert`
  /// @return a new narrowed [Assert] instance whose object under test is the extracted map value
  /// @throws NullPointerException if the given factory is `null`
  /// @since 3.14.0
  @CheckReturnValue
  public <ASSERT extends AbstractAssert<?, ?>> ASSERT extractingByKey(K key, InstanceOfAssertFactory<?, ASSERT> assertFactory) {
    return internalExtractingByKey(key).asInstanceOf(assertFactory);
  }

  private AbstractObjectAssert<?, V> internalExtractingByKey(K key) {
    isNotNull();
    V extractedValue = actual.get(key);
    String extractedPropertyOrFieldDescription = extractedDescriptionOf(key);
    String description = mostRelevantDescription(info.description(), extractedPropertyOrFieldDescription);
    return newObjectAssert(extractedValue).withAssertionState(myself).as(description);
  }

  /// Use the given [Function] to extract a value from the [Map]'s entries.
  /// The extracted values are stored in a new list becoming the object under test.
  ///
  /// Let's take a look at an example to make things clearer :
  /// ```java
  /// // Build a Map that associates family roles and name of the Simpson family
  /// Map<String, CartoonCharacter> characters = new HashMap<>();
  /// characters.put("dad", new CartoonCharacter("Homer"));
  /// characters.put("mom", new CartoonCharacter("Marge"));
  /// characters.put("girl", new CartoonCharacter("Lisa"));
  /// characters.put("boy", new CartoonCharacter("Bart"));
  ///
  /// assertThat(characters).extractingFromEntries(e -> e.getValue().getName())
  ///                       .containsOnly("Homer", "Marge", "Lisa", "Bart");
  /// ```
  ///
  /// @param extractor the extractor function to extract a value from an entry of the Map under test.
  /// @return a new assertion object whose object under test is the list of values extracted
  /// @since 3.12.0
  @CheckReturnValue
  public AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> extractingFromEntries(Function<? super Map.Entry<K, V>, Object> extractor) {
    isNotNull();
    List<Object> extractedObjects = actual.entrySet().stream()
                                          .map(extractor)
                                          .collect(toList());
    return newListAssertInstance(extractedObjects).withAssertionState(myself).as(info.description());
  }

  /// Use the given [Function]s to extract values from the [Map]'s entries. The extracted values are stored in a new
  /// list composed of [Tuple]s (a simple data structure containing the extracted values), this new list becoming the
  /// object under test.
  ///
  /// This method works as [AbstractMapAssert#extractingFromEntries(java.util.function.Function)] except
  /// that it is designed to extract multiple values from the [Map] entries.
  /// That's why here the new object under test is a List of [Tuple]s.
  ///
  /// The Tuple data corresponds to the extracted values from the Map's entries, for instance if you pass functions
  /// extracting the "id", "name" and "email" values then each Tuple data will be composed of an id, a name and an email
  /// extracted from the entry of the Map (the Tuple's data order is the same as the given functions order).
  ///
  /// Let's take a look at an example to make things clearer :
  /// ```java
  /// // Build a Map that associates family roles and name of the Simpson family
  /// Map<String, CartoonCharacter> characters = new HashMap<>();
  /// characters.put("dad", new CartoonCharacter("Homer"));
  /// characters.put("mom", new CartoonCharacter("Marge"));
  /// characters.put("girl", new CartoonCharacter("Lisa"));
  /// characters.put("boy", new CartoonCharacter("Bart"));
  ///
  /// assertThat(characters).extractingFromEntries(e -> e.getKey(), e -> e.getValue().getName())
  ///                       .containsOnly(tuple("dad", "Homer"),
  ///                                     tuple("mom", "Marge"),
  ///                                     tuple("girl", "Lisa"),
  ///                                     tuple("boy", "Bart"));
  /// ```
  ///
  /// Note that the order of extracted property/field values is consistent with the iteration order of the Iterable
  /// under test, for example if it's a [java.util.HashSet], you won't be able to make any assumptions on the extracted
  /// values order.
  ///
  /// @param extractors the extractor functions to extract values from an entry of the Map under test.
  /// @return a new assertion object whose object under test is the list of Tuples containing the extracted values.
  /// @since 3.12.0
  @CheckReturnValue
  @SafeVarargs
  public final AbstractListAssert<?, List<? extends Tuple>, Tuple, ObjectAssert<Tuple>> extractingFromEntries(Function<? super Map.Entry<K, V>, Object>... extractors) {
    return extractingFromEntriesForProxy(extractors);
  }

  // This method is protected in order to be proxied for SoftAssertions / Assumptions.
  // The public method for it (the one not ending with "ForProxy") is marked as final and annotated with @SafeVarargs
  // in order to avoid compiler warning in user code
  protected AbstractListAssert<?, List<? extends Tuple>, Tuple, ObjectAssert<Tuple>> extractingFromEntriesForProxy(Function<? super Map.Entry<K, V>, Object>[] extractors) {
    isNotNull();
    // combine all extractors into one function
    Function<Map.Entry<K, V>, Tuple> tupleExtractor = objectToExtractValueFrom -> new Tuple(Stream.of(extractors)
                                                                                                  .map(extractor -> extractor.apply(objectToExtractValueFrom))
                                                                                                  .toArray());
    List<Tuple> extractedTuples = actual.entrySet().stream()
                                        .map(tupleExtractor)
                                        .collect(toList());
    return newListAssertInstance(extractedTuples).withAssertionState(myself).as(info.description());
  }

  /// Flatten the values of the given keys from the actual map under test into a new array, this new array becoming the
  /// object under test.
  ///
  /// If a given key is not present in the map under test, a `null` value is extracted.
  ///
  /// If a given key value is not an [Iterable] or an array, it is simply extracted but (obviously) not flattened.
  ///
  /// Example:
  /// ```java
  /// List<String> names = asList("Dave", "Jeff");
  /// LinkedHashSet<String> jobs = newLinkedHashSet("Plumber", "Builder");
  /// Iterable<String> cities = asList("Dover", "Boston", "Paris");
  /// int[] ranks = { 1, 2, 3 };
  ///
  /// Map<String, Object> map = new LinkedHashMap<>();
  /// map.put("name", names);
  /// map.put("job", jobs);
  /// map.put("city", cities);
  /// map.put("rank", ranks);
  ///
  /// assertThat(map).flatExtracting("name","job","city", "rank")
  ///                .containsExactly("Dave", "Jeff",
  ///                                 "Plumber", "Builder",
  ///                                 "Dover", "Boston", "Paris",
  ///                                 1, 2, 3);
  ///
  /// // the order of values in the resulting array is the order of map keys then key values:
  /// assertThat(map).flatExtracting("city", "job", "name")
  ///                .containsExactly("Dover", "Boston", "Paris",
  ///                                 "Plumber", "Builder",
  ///                                 "Dave", "Jeff");
  ///
  /// // contains exactly null twice (one for each unknown keys)
  /// assertThat(map).flatExtracting("foo", "name", "bar")
  ///                .containsExactly(null, "Dave", "Jeff", null);
  ///
  /// // if the key value is not an iterable/array, it will be simply extracted but not flattened.
  /// map.put("year", 2017));
  /// assertThat(map).flatExtracting("name","job","year")
  ///                .containsExactly("Dave", "Jeff", "Plumber", "Builder", "Dover", 2017);
  /// ```
  ///
  /// Note that the order of values in the resulting array is the order of the map keys iteration then key values.
  ///
  /// @param keys the keys used to get values from the map under test
  /// @return a new assertion object whose object under test is the array containing the extracted flattened map values
  @CheckReturnValue
  public AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> flatExtracting(String... keys) {
    Tuple values = byName(keys).apply(actual);
    List<Object> valuesFlattened = flatten(values.toList());
    String extractedPropertiesOrFieldsDescription = extractedDescriptionOf(keys);
    String description = mostRelevantDescription(info.description(), extractedPropertiesOrFieldsDescription);
    return newListAssertInstance(valuesFlattened).as(description);
  }

  /// Enable using a recursive field by field comparison strategy when calling the chained [RecursiveComparisonAssert],
  ///
  /// Example:
  ///
  /// ```java
  /// public class Person {
  ///   String name;
  ///   boolean hasPhd;
  /// }
  ///
  /// public class Doctor {
  ///   String name;
  ///   boolean hasPhd;
  /// }
  ///
  /// Doctor drSheldon = new Doctor("Sheldon Cooper", true);
  /// Doctor drLeonard = new Doctor("Leonard Hofstadter", true);
  /// Doctor drRaj = new Doctor("Raj Koothrappali", true);
  ///
  /// Person sheldon = new Person("Sheldon Cooper", true);
  /// Person leonard = new Person("Leonard Hofstadter", true);
  /// Person raj = new Person("Raj Koothrappali", true);
  ///
  /// Map<String, Doctor> doctors = mapOf(entry(drSheldon.name, drSheldon),
  ///                                     entry(drLeonard.name, drLeonard),
  ///                                     entry(drRaj.name, drRaj));
  /// Map<String, Person> people = mapOf(entry(sheldon.name, sheldon),
  ///                                    entry(leonard.name, leonard),
  ///                                    entry(raj.name, raj));
  ///
  /// // assertion succeeds as both maps contains equivalent items.
  /// assertThat(doctors).usingRecursiveComparison()
  ///                    .isEqualTo(people);
  ///
  /// // assertion fails because leonard names are different.
  /// leonard.setName("Leonard Ofstater");
  /// assertThat(doctors).usingRecursiveComparison()
  ///                    .isEqualTo(people);
  /// ```
  /// See [RecursiveComparisonAssert#isEqualTo(Object)] for recursive comparison details.
  ///
  /// The default recursive comparison behavior is [configured][RecursiveComparisonConfiguration] as follows:
  ///
  /// - different types of map can be compared by default, this allows to compare for example an
  ///   `HashMap<Person>` and a `LinkedHashMap<PersonDto>`.
  ///   This behavior can be turned off by calling
  ///   [withStrictTypeChecking][RecursiveComparisonAssert#withStrictTypeChecking()].
  /// - overridden equals methods are ignored by default except for Java types; use
  ///   [RecursiveComparisonAssert#usingOverriddenEquals()] to enable them
  /// - the following types are compared with these comparators:
  ///   - `java.lang.Double`: `DoubleComparator` with precision of 1.0E-15
  ///   - `java.lang.Float`: `FloatComparator` with precision of 1.0E-6
  ///
  /// Both [isEqualTo][RecursiveComparisonAssert#isEqualTo(Object)] and
  /// [isNotEqualTo][RecursiveComparisonAssert#isNotEqualTo(Object)] are available.
  ///
  /// @return a new [RecursiveComparisonAssert] instance
  /// @see RecursiveComparisonConfiguration RecursiveComparisonConfiguration
  @Override
  @Beta
  public RecursiveComparisonAssert<?> usingRecursiveComparison() {
    // overridden for javadoc and to make this method public
    return super.usingRecursiveComparison();
  }

  /// Same as [#usingRecursiveComparison()] but allows to specify your own [RecursiveComparisonConfiguration].
  ///
  /// @param recursiveComparisonConfiguration the [RecursiveComparisonConfiguration] used in the chained
  ///          [isEqualTo][RecursiveComparisonAssert#isEqualTo(Object)] assertion.
  /// @return a new [RecursiveComparisonAssert] instance built with the given [RecursiveComparisonConfiguration].
  @Override
  public RecursiveComparisonAssert<?> usingRecursiveComparison(RecursiveComparisonConfiguration recursiveComparisonConfiguration) {
    // overridden for javadoc and to make this method public
    return super.usingRecursiveComparison(recursiveComparisonConfiguration);
  }

  /// Asserts that the given predicate is met for all fields of the object under test **recursively** (but not the
  /// object itself).
  ///
  /// For example if the object under test is an instance of class A, A has a B field and B a C field then the assertion
  /// checks A's B field and B's C field and all C's fields.
  ///
  /// The recursive algorithm employs cycle detection, so object graphs with cyclic references can safely be asserted
  /// over without causing looping.
  ///
  /// This method enables recursive asserting using default configuration, which means all fields of all objects have
  /// the [java.util.function.Predicate] applied to them (including primitive fields), no fields are excluded, but:
  ///
  /// - The recursion does not enter into Java Class Library types (java.\*, javax.\*)
  /// - The [java.util.function.Predicate] is applied to [Iterable] and array elements (but not the iterable/array
  ///   itself)
  /// - The [java.util.function.Predicate] is applied to [java.util.Map] values but not the map itself or its keys
  /// - The [java.util.function.Predicate] is applied to [java.util.Optional] and primitive optional values
  ///
  /// You can change how the recursive assertion deals with arrays, iterables, maps and optionals, see:
  ///
  /// - [RecursiveAssertionAssert#withIterableAssertionPolicy(RecursiveAssertionConfiguration.IterableAssertionPolicy)]
  ///   for iterables and arrays
  /// - [RecursiveAssertionAssert#withMapAssertionPolicy(RecursiveAssertionConfiguration.MapAssertionPolicy)] for maps
  /// - [RecursiveAssertionAssert#withOptionalAssertionPolicy(RecursiveAssertionConfiguration.OptionalAssertionPolicy)]
  ///   for optionals
  ///
  /// It is possible to assert several predicates over the object graph in a row.
  ///
  /// The classes used in recursive asserting are _not_ thread safe. Care must be taken when running tests in parallel
  /// not to run assertions over object graphs that are being shared between tests.
  ///
  /// **Example**
  /// ```java
  /// class Author {
  ///   String name;
  ///   String email;
  ///   List<Book> books = new ArrayList<>();
  ///
  ///   Author(String name, String email) {
  ///     this.name = name;
  ///     this.email = email;
  ///   }
  /// }
  ///
  /// class Book {
  ///   String title;
  ///   Author[] authors;
  ///
  ///   Book(String title, Author[] authors) {
  ///     this.title = title;
  ///     this.authors = authors;
  ///   }
  /// }
  ///  ...
  ///
  /// Author pramodSadalage = new Author("Pramod Sadalage", "p.sadalage@recursive.test");
  /// Author martinFowler = new Author("Martin Fowler", "m.fowler@recursive.test");
  /// Author kentBeck = new Author("Kent Beck", "k.beck@recursive.test");
  ///
  /// Book noSqlDistilled = new Book("NoSql Distilled", new Author[] {pramodSadalage, martinFowler});
  /// pramodSadalage.books.add(noSqlDistilled);
  /// martinFowler.books.add(noSqlDistilled);
  ///
  /// Book refactoring = new Book("Refactoring", new Author[] {martinFowler, kentBeck});
  /// martinFowler.books.add(refactoring);
  /// kentBeck.books.add(refactoring);
  ///
  /// // assertion succeeds
  /// Map<String, Author> authors = new HashMap<>();
  /// authors.put("MF", martinFowler);
  /// authors.put("KB", kentBeck);
  /// assertThat(authors).usingRecursiveAssertion()
  ///                    .allFieldsSatisfy(field -> field != null);
  /// ```
  ///
  /// In case one or more fields in the object graph fails the predicate test, the entire assertion will fail. Failing
  /// fields will be listed in the failure report using a JSON path-ish notation.
  ///
  /// @return A new instance of [RecursiveAssertionAssert] built with a default [RecursiveAssertionConfiguration].
  @Override
  public RecursiveAssertionAssert usingRecursiveAssertion() {
    return super.usingRecursiveAssertion();
  }

  /// The same as [#usingRecursiveAssertion()], but this method allows the developer to pass in an explicit recursion
  /// configuration. This configuration gives fine-grained control over what to include in the recursion, such as:
  ///
  /// - Exclusion of fields that are null
  /// - Exclusion of fields by path
  /// - Exclusion of fields by type
  /// - Exclusion of primitive fields
  /// - Inclusion of Java Class Library types in the recursive execution
  /// - Treatment of [Iterable] and array objects
  /// - Treatment of [java.util.Map] objects
  /// - Treatment of Optional and primitive Optional objects
  ///
  /// Please refer to the documentation of [RecursiveAssertionConfiguration.Builder] for more details.
  ///
  /// @param recursiveAssertionConfiguration The recursion configuration described above.
  /// @return A new instance of [RecursiveAssertionAssert] built with a default [RecursiveAssertionConfiguration].
  @Override
  public RecursiveAssertionAssert usingRecursiveAssertion(RecursiveAssertionConfiguration recursiveAssertionConfiguration) {
    return super.usingRecursiveAssertion(recursiveAssertionConfiguration);
  }

  private static List<Object> flatten(Iterable<Object> collectionToFlatten) {
    List<Object> result = new ArrayList<>();
    for (Object item : collectionToFlatten) {
      if (item instanceof Iterable<?>) result.addAll(toCollection((Iterable<?>) item));
      else if (isArray(item)) result.addAll(org.assertj.core.util.Arrays.asList(item));
      else result.add(item);
    }
    return result;
  }

  /// Returns an [AbstractCollectionAssert] to make assertions on the values of the map
  ///
  /// **Example**
  /// ```java
  /// TolkienCharacter pippin = new TolkienCharacter("Pippin", 28, HOBBIT);
  /// TolkienCharacter frodo = new TolkienCharacter("Frodo", 33, HOBBIT);
  /// TolkienCharacter merry = new TolkienCharacter("Merry", 36, HOBBIT);
  ///
  /// Map<String, TolkienCharacter> characters = mapOf(entry("Pippin", pippin),
  ///                                                  entry("Frodo", frodo),
  ///                                                  entry("Merry", merry));
  /// assertThat(characters).values()
  ///                       .contains(frodo, pippin, merry);
  /// ```
  ///
  /// @return An [AbstractCollectionAssert] to make collections assertion only on map values.
  /// @throws NullPointerException if the map under test is null
  /// @since 3.26.0
  public AbstractCollectionAssert<?, Collection<? extends V>, V, ObjectAssert<V>> values() {
    requireNonNull(actual, "Can not extract values from a null map.");
    return assertThat(actual.values());
  }
}
