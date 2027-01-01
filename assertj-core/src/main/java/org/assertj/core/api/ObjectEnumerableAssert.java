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

import java.util.function.Consumer;
import java.util.function.Predicate;

/// Assertions methods applicable to groups of objects (e.g. arrays or collections.)
///
/// @author Yvonne Wang
/// @author Alex Ruiz
/// @author Nicolas François
/// @author Mikhail Mazursky
/// @author Joel Costigliola
/// @author Nicolas François
/// @author Florent Biville
/// @param <SELF> the "self" type of this assertion class. Please read
///          "[Emulating 'self types' using Java Generics to simplify fluent API implementation](http://bit.ly/1IZIRcY)" for
///          more details.
/// @param <ELEMENT> the type of elements of the "actual" value.
public interface ObjectEnumerableAssert<SELF extends ObjectEnumerableAssert<SELF, ELEMENT>, ELEMENT>
    extends EnumerableAssert<SELF, ELEMENT> {

  /// Verifies that the actual group contains the given values, in any order.
  ///
  /// Example:
  /// ```java
  /// Iterable<String> abc = List.of("a", "b", "c");
  ///
  /// // assertions will pass
  /// assertThat(abc).contains("b", "a");
  /// assertThat(abc).contains("b", "a", "b");
  ///
  /// // assertion will fail
  /// assertThat(abc).contains("d");
  /// ```
  ///
  /// If you want to specify the elements to check with an [Iterable], use
  /// [containsAll(Iterable)][#containsAll(Iterable)] instead.
  ///
  /// @param values the given values.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group does not contain the given values.
  @SuppressWarnings("unchecked")
  SELF contains(ELEMENT... values);

  /// Verifies that the actual group contains only the given values and nothing else, in any order and ignoring
  /// duplicates (i.e. once a value is found, its duplicates are also considered found).
  ///
  /// If you need to check exactly the elements and their duplicates use:
  ///
  /// - [containsExactly(Object...)][#containsExactly(Object...)] if the order does matter
  /// - [containsExactlyInAnyOrder(Object...)][#containsExactlyInAnyOrder(Object...)] if the order does not matter
  ///
  /// Example:
  /// ```java
  /// Iterable<String> abc = List.of("a", "b", "c");
  ///
  /// // assertions will pass as order does not matter
  /// assertThat(abc).containsOnly("c", "b", "a");
  /// // duplicates are ignored
  /// assertThat(abc).containsOnly("a", "a", "b", "c", "c");
  /// // ... on both actual and expected values
  /// assertThat(asList("a", "a", "b")).containsOnly("a", "b")
  ///                                  .containsOnly("a", "a", "b", "b");
  ///
  /// // assertion will fail because "c" is missing in the given values
  /// assertThat(abc).containsOnly("a", "b");
  /// // assertion will fail because "d" is missing in abc (use isSubsetOf if you want this assertion to pass)
  /// assertThat(abc).containsOnly("a", "b", "c", "d");
  /// ```
  ///
  /// If you need to check that actual is a subset of the given values, use [#isSubsetOf(Object...)].
  ///
  /// If you want to specify the elements to check with an [Iterable], use
  /// [containsOnlyElementsOf(Iterable)][#containsOnlyElementsOf(Iterable)] instead.
  ///
  /// @param values the given values.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group does not contain the given values, i.e. the actual group contains some
  ///           or none of the given values, or the actual group contains more values than the given ones.
  @SuppressWarnings("unchecked")
  SELF containsOnly(ELEMENT... values);

  /// Verifies that the actual group contains only null elements and nothing else.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// Iterable<String> items = Arrays.asList(null, null, null);
  /// assertThat(items).containsOnlyNulls();
  ///
  /// // assertion will fail because items2 contains a not null element
  /// Iterable<String> items2 = Arrays.asList(null, null, "notNull");
  /// assertThat(items2).containsOnlyNulls();
  ///
  /// // assertion will fail since an empty iterable does not contain any elements and therefore no null ones.
  /// Iterable<String> empty = new ArrayList<>();
  /// assertThat(empty).containsOnlyNulls();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group is empty or contains non-null elements.
  /// @since 2.9.0 / 3.9.0
  SELF containsOnlyNulls();

  /// Verifies that the actual group contains the given values only once.
  ///
  /// Examples :
  /// ```java
  /// // lists are used in the examples but it would also work with arrays
  ///
  /// // assertions will pass
  /// assertThat(newArrayList("winter", "is", "coming")).containsOnlyOnce("winter");
  /// assertThat(newArrayList("winter", "is", "coming")).containsOnlyOnce("coming", "winter");
  ///
  /// // assertions will fail
  /// assertThat(newArrayList("winter", "is", "coming")).containsOnlyOnce("Lannister");
  /// assertThat(newArrayList("Arya", "Stark", "daughter", "of", "Ned", "Stark")).containsOnlyOnce("Stark");
  /// assertThat(newArrayList("Arya", "Stark", "daughter", "of", "Ned", "Stark")).containsOnlyOnce("Stark", "Lannister", "Arya");
  /// ```
  ///
  /// @param values the given values.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group does not contain the given values, i.e. the actual group contains some
  ///           or none of the given values, or the actual group contains more than once these values.
  @SuppressWarnings("unchecked")
  SELF containsOnlyOnce(ELEMENT... values);

  /// Verifies that the actual group contains exactly the given values and nothing else, **in order**.
  /// This assertion should only be used with groups that have a consistent iteration order (i.e. don't use it with
  /// [java.util.HashSet], prefer [#containsOnly(Object...)] in that case).
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// Iterable<Ring> elvesRings = List.of(vilya, nenya, narya);
  ///
  /// // assertion will pass
  /// assertThat(elvesRings).containsExactly(vilya, nenya, narya);
  ///
  /// // assertion will fail as actual and expected order differ
  /// assertThat(elvesRings).containsExactly(nenya, vilya, narya);
  /// ```
  ///
  /// If you want to specify the elements to check with an [Iterable], use
  /// [containsExactlyElementsOf(Iterable)][#containsExactlyElementsOf(Iterable)] instead.
  ///
  /// @param values the given values.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group does not contain the given values with same order, i.e. the actual
  ///           group contains some or none of the given values, or the actual group contains more values than the given ones or
  ///           values are the same but the order is not.
  @SuppressWarnings("unchecked")
  SELF containsExactly(ELEMENT... values);

  /// Verifies that the actual group contains exactly the given values and nothing else, **in any order**.
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// Iterable<Ring> elvesRings = List.of(vilya, nenya, narya, vilya);
  ///
  /// // assertion will pass
  /// assertThat(elvesRings).containsExactlyInAnyOrder(vilya, vilya, nenya, narya);
  ///
  /// // assertion will fail as vilya is contained twice in elvesRings.
  /// assertThat(elvesRings).containsExactlyInAnyOrder(nenya, vilya, narya);
  /// ```
  ///
  /// If you want to specify the elements to check with an [Iterable], use
  /// [containsExactlyInAnyOrderElementsOf(Iterable)][#containsExactlyInAnyOrderElementsOf(Iterable)] instead.
  ///
  /// @param values the given values.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group does not contain the given values, i.e. the actual group
  ///           contains some or none of the given values, or the actual group contains more values than the given ones.
  @SuppressWarnings("unchecked")
  SELF containsExactlyInAnyOrder(ELEMENT... values);

  /// Verifies that the actual group contains exactly the given values and nothing else, **in any order**.
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// Iterable<Ring> elvesRings = List.of(vilya, nenya, narya, vilya);
  /// Iterable<Ring> elvesRingsSomeMissing = List.of(vilya, nenya, narya);
  /// Iterable<Ring> elvesRingsDifferentOrder = List.of(nenya, narya, vilya, vilya);
  ///
  /// // assertion will pass
  /// assertThat(elvesRings).containsExactlyInAnyOrderElementsOf(elvesRingsDifferentOrder);
  ///
  /// // assertion will fail as vilya is contained twice in elvesRings.
  /// assertThat(elvesRings).containsExactlyInAnyOrderElementsOf(elvesRingsSomeMissing);
  /// ```
  ///
  /// If you want to directly specify the elements to check, use
  /// [containsExactlyInAnyOrder(Object...)][#containsExactlyInAnyOrder(Object...)] instead.
  ///
  /// @param values the given values.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group does not contain the given values, i.e. the actual group
  ///           contains some or none of the given values, or the actual group contains more values than the given ones.
  /// @since 2.9.0 / 3.9.0
  SELF containsExactlyInAnyOrderElementsOf(Iterable<? extends ELEMENT> values);

  /// Verifies that the actual group contains the given sequence in the correct order and **without extra values between
  /// the sequence values**.
  ///
  /// Use [#containsSubsequence(Object...)] to allow values between the expected sequence values.
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// Iterable<Ring> elvesRings = List.of(vilya, nenya, narya);
  ///
  /// // assertions will pass
  /// assertThat(elvesRings).containsSequence(vilya, nenya)
  ///                       .containsSequence(nenya, narya);
  ///
  /// // assertions will fail, the elements order is correct but there is a value between them (nenya)
  /// assertThat(elvesRings).containsSequence(vilya, narya);
  /// assertThat(elvesRings).containsSequence(nenya, vilya);
  /// ```
  ///
  /// If you want to specify the sequence to check with an [Iterable], use
  /// [containsSequence(Iterable)][#containsSequence(Iterable)] instead.
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual group does not contain the given sequence.
  @SuppressWarnings("unchecked")
  SELF containsSequence(ELEMENT... sequence);

  /// Verifies that the actual group contains the given sequence in the correct order and **without extra values between
  /// the sequence values**.
  ///
  /// Use [#containsSubsequence(Iterable)] to allow values between the expected sequence values.
  ///
  /// Example:
  /// ```java
  /// Iterable<Ring> elvesRings = List.of(vilya, nenya, narya);
  ///
  /// // assertions will pass
  /// assertThat(elvesRings).containsSequence(newArrayList(vilya, nenya))
  ///                       .containsSequence(newArrayList(nenya, narya));
  ///
  /// // assertions will fail, the elements order is correct but there is a value between them (nenya)
  /// assertThat(elvesRings).containsSequence(newArrayList(vilya, narya));
  /// assertThat(elvesRings).containsSequence(newArrayList(nenya, vilya));
  /// ```
  ///
  /// If you want to directly specify the elements of the sequence to check, use
  /// [containsSequence(Object...)][#containsSequence(Object...)] instead.
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual group does not contain the given sequence.
  SELF containsSequence(Iterable<? extends ELEMENT> sequence);

  /// Verifies that the actual group does not contain the given sequence,
  /// a sequence is defined by an ordered group of values **without extra values between them**.
  ///
  /// Use [#doesNotContainSubsequence(Object...)] to also ensure the sequence does not exist with values between the
  /// expected sequence values.
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// Iterable<Ring> elvesRings = List.of(vilya, nenya, narya);
  ///
  /// // assertions will pass, the elements order is correct but there is a value between them (nenya)
  /// assertThat(elvesRings).doesNotContainSequence(vilya, narya)
  ///                       .doesNotContainSequence(nenya, vilya);
  ///
  /// // assertions will fail
  /// assertThat(elvesRings).doesNotContainSequence(vilya, nenya);
  /// assertThat(elvesRings).doesNotContainSequence(nenya, narya);
  /// ```
  ///
  /// If you want to specify the sequence not to find with an [Iterable], use
  /// [doesNotContainSequence(Iterable)][#doesNotContainSequence(Iterable)] instead.
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual group contains the given sequence.
  @SuppressWarnings("unchecked")
  SELF doesNotContainSequence(ELEMENT... sequence);

  /// Verifies that the actual group does not contain the given sequence,
  /// a sequence is defined by an ordered group of values **without extra values between them**.
  ///
  /// Use [#doesNotContainSubsequence(Iterable)] to also ensure the sequence does not exist with values between the
  /// sequence values.
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// Iterable<Ring> elvesRings = List.of(vilya, nenya, narya);
  ///
  /// // assertions will pass, the elements order is correct but there is a value between them (nenya)
  /// assertThat(elvesRings).doesNotContainSequence(newArrayList(vilya, narya))
  ///                       .doesNotContainSequence(newArrayList(nenya, vilya));
  ///
  /// // assertions will fail
  /// assertThat(elvesRings).doesNotContainSequence(newArrayList(vilya, nenya));
  /// assertThat(elvesRings).doesNotContainSequence(newArrayList(nenya, narya));
  /// ```
  ///
  /// If you want to directly specify the elements of the sequence not to find, use
  /// [doesNotContainSequence(Object...)][#doesNotContainSequence(Object...)] instead.
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual group contains the given sequence.
  SELF doesNotContainSequence(Iterable<? extends ELEMENT> sequence);

  /// Verifies that the actual group contains the given subsequence in the correct order (possibly with other values
  /// between them).
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// Iterable<Ring> elvesRings = List.of(vilya, nenya, narya);
  ///
  /// // assertions will pass
  /// assertThat(elvesRings).containsSubsequence(vilya, nenya)
  ///                       .containsSubsequence(vilya, narya);
  ///
  /// // assertion will fail
  /// assertThat(elvesRings).containsSubsequence(nenya, vilya);
  /// ```
  ///
  /// If you want to specify the elements of the subsequence to check with an [Iterable], use
  /// [containsSubsequence(Iterable)][#containsSubsequence(Iterable)] instead.
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual group does not contain the given subsequence.
  @SuppressWarnings("unchecked")
  SELF containsSubsequence(ELEMENT... sequence);

  /// Verifies that the actual group contains the given subsequence in the correct order (possibly with other values
  /// between them).
  ///
  /// Example:
  /// ```java
  /// Iterable<Ring> elvesRings = List.of(vilya, nenya, narya);
  ///
  /// // assertions will pass
  /// assertThat(elvesRings).containsSubsequence(newArrayList(vilya, nenya))
  ///                       .containsSubsequence(newArrayList(vilya, narya));
  ///
  /// // assertion will fail
  /// assertThat(elvesRings).containsSubsequence(newArrayList(nenya, vilya));
  /// ```
  ///
  /// If you want to directly specify the subsequence to check, use
  /// [containsSubsequence(Object...)][#containsSubsequence(Object...)] instead.
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual group does not contain the given subsequence.
  SELF containsSubsequence(Iterable<? extends ELEMENT> sequence);

  /// Verifies that the actual group does not contain the given subsequence,
  /// a subsequence is defined by an ordered group of values **with possibly extra values between them**.
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// Iterable<Ring> elvesRings = List.of(vilya, nenya, narya);
  ///
  /// // assertions will pass
  /// assertThat(elvesRings).doesNotContainSubsequence(nenya, vilya)
  ///                       .doesNotContainSubsequence(narya, vilya);
  ///
  /// // assertion will fail
  /// assertThat(elvesRings).doesNotContainSubsequence(vilya, nenya);
  /// assertThat(elvesRings).doesNotContainSubsequence(vilya, narya);
  /// ```
  ///
  /// If you want to specify the subsequence not to find with an [Iterable], use
  /// [doesNotContainSubsequence(Iterable)][#doesNotContainSubsequence(Iterable)] instead.
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual group contains the given subsequence.
  @SuppressWarnings("unchecked")
  SELF doesNotContainSubsequence(ELEMENT... sequence);

  /// Verifies that the actual group does not contain the given subsequence,
  /// a subsequence is defined by an ordered group of values **with possibly extra values between them**.
  ///
  /// Example:
  /// ```java
  /// Iterable<Ring> elvesRings = List.of(vilya, nenya, narya);
  ///
  /// // assertions will pass
  /// assertThat(elvesRings).doesNotContainSubsequence(newArrayList(nenya, vilya));
  ///                       .doesNotContainSubsequence(newArrayList(narya, vilya));
  ///
  /// // assertion will fail
  /// assertThat(elvesRings).doesNotContainSubsequence(newArrayList(vilya, nenya));
  /// assertThat(elvesRings).doesNotContainSubsequence(newArrayList(vilya, narya));
  /// ```
  ///
  /// If you want to directly specify the elements of the subsequence not to find, use
  /// [doesNotContainSubsequence(Object...)][#doesNotContainSubsequence(Object...)] instead.
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the given array is `null`.
  /// @throws AssertionError if the actual group contains the given subsequence.
  SELF doesNotContainSubsequence(Iterable<? extends ELEMENT> sequence);

  /// Verifies that the actual group does not contain the given values.
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// Iterable<String> abc = List.of("a", "b", "c");
  ///
  /// // assertions will pass
  /// assertThat(abc).doesNotContain("d")
  ///                .doesNotContain("d", "e");
  ///
  /// // assertions will fail
  /// assertThat(abc).doesNotContain("a");
  /// assertThat(abc).doesNotContain("a", "b");
  /// assertThat(abc).doesNotContain("c", "d");
  /// ```
  ///
  /// If you want to specify the elements not to find with an [Iterable], use
  /// [doesNotContainAnyElementsOf(Iterable)][#doesNotContainAnyElementsOf(Iterable)] instead.
  ///
  /// @param values the given values.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group contains any of the given values.
  @SuppressWarnings("unchecked")
  SELF doesNotContain(ELEMENT... values);

  /// Verifies that the actual group does not contain duplicates.
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// Iterable<String> abc = List.of("a", "b", "c");
  /// Iterable<String> lotsOfAs = List.of("a", "a", "a");
  ///
  /// // assertion will pass
  /// assertThat(abc).doesNotHaveDuplicates();
  ///
  /// // assertion will fail
  /// assertThat(lotsOfAs).doesNotHaveDuplicates();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group contains duplicates.
  SELF doesNotHaveDuplicates();

  /// Verifies that the actual group starts with the given sequence of objects, without any other objects between them.
  /// Similar to [#containsSequence(Object...)], but it also verifies that the first element in the
  /// sequence is also first element of the actual group.
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// Iterable<String> abc = List.of("a", "b", "c");
  ///
  /// // assertions will pass
  /// assertThat(abc).startsWith("a")
  ///                .startsWith("a", "b");
  ///
  /// // assertion will fail
  /// assertThat(abc).startsWith("c");
  /// ```
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group does not start with the given sequence of objects.
  @SuppressWarnings("unchecked")
  SELF startsWith(ELEMENT... sequence);

  /// Verifies that the actual group ends with the given sequence of objects, without any other objects between them.
  /// Similar to [#containsSequence(Object...)], but it also verifies that the last element in the
  /// sequence is also last element of the actual group.
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// Iterable<String> abc = List.of("a", "b", "c");
  ///
  /// // assertions will pass
  /// assertThat(abc).endsWith("c")
  ///                .endsWith("b", "c");
  ///
  /// // assertions will fail
  /// assertThat(abc).endsWith("a");
  /// assertThat(abc).endsWith("a", "b");
  /// ```
  ///
  /// @param first the first element of the sequence of objects to look for.
  /// @param sequence the rest of the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty array.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group does not end with the given sequence of objects.
  @SuppressWarnings("unchecked")
  SELF endsWith(ELEMENT first, ELEMENT... sequence);

  /// Verifies that the actual group ends with the given sequence of objects, without any other objects between them.
  /// Similar to [#containsSequence(Object...)], but it also verifies that the last element in the
  /// sequence is also last element of the actual group.
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// Iterable<String> abc = List.of("a", "b", "c");
  ///
  /// // assertions will pass
  /// assertThat(abc).endsWith(new String[0])
  ///                .endsWith(new String[] { "c" })
  ///                .endsWith(new String[] { "b", "c" });
  ///
  /// // assertions will fail
  /// assertThat(abc).endsWith(new String[] { "a" });
  /// assertThat(abc).endsWith(new String[] { "a", "b" });
  /// ```
  ///
  /// @param sequence the sequence of objects to look for.
  /// @return this assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group does not end with the given sequence of objects.
  SELF endsWith(ELEMENT[] sequence);

  /// Verifies that the actual group contains at least a null element.
  ///
  /// Example:
  /// ```java
  /// Iterable<String> abc = List.of("a", "b", "c");
  /// Iterable<String> abNull = List.of("a", "b", null);
  ///
  /// // assertion will pass
  /// assertThat(abNull).containsNull();
  ///
  /// // assertion will fail
  /// assertThat(abc).containsNull();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group does not contain a null element.
  SELF containsNull();

  /// Verifies that the actual group does not contain null elements.
  ///
  /// Example:
  /// ```java
  /// Iterable<String> abc = List.of("a", "b", "c");
  /// Iterable<String> abNull = newArrayList("a", "b", null);
  ///
  /// // assertion will pass
  /// assertThat(abc).doesNotContainNull();
  ///
  /// // assertion will fail
  /// assertThat(abNull).doesNotContainNull();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group contains a null element.
  SELF doesNotContainNull();

  /// Verifies that each element value satisfies the given condition.
  ///
  /// Example:
  /// ```java
  /// Iterable<String> abc = newArrayList("a", "b", "c");
  /// Iterable<String> abcc = newArrayList("a", "b", "cc");
  ///
  /// Condition<String> singleCharacterString = new Condition<>(s -> s.length() == 1, "single character String");
  ///
  /// // assertion will pass
  /// assertThat(abc).are(singleCharacterString);
  ///
  /// // assertion will fail
  /// assertThat(abcc).are(singleCharacterString);
  /// ```
  ///
  /// @param condition the given condition.
  /// @return `this` object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if one or more elements do not satisfy the given condition.
  SELF are(Condition<? super ELEMENT> condition);

  /// Verifies that each element value does not satisfy the given condition.
  ///
  /// Example:
  /// ```java
  /// Iterable<String> abc = newArrayList("a", "b", "c");
  /// Iterable<String> abcc = newArrayList("a", "b", "cc");
  ///
  /// Condition<String> moreThanOneCharacter =
  ///     = new Condition<>(s -> s.length() > 1, "more than one character");
  ///
  /// // assertion will pass
  /// assertThat(abc).areNot(moreThanOneCharacter);
  ///
  /// // assertion will fail
  /// assertThat(abcc).areNot(moreThanOneCharacter);
  /// ```
  ///
  /// @param condition the given condition.
  /// @return `this` object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if one or more elements satisfy the given condition.
  SELF areNot(Condition<? super ELEMENT> condition);

  /// Verifies that all elements satisfy the given condition.
  ///
  /// Example:
  /// ```java
  /// Iterable<String> abc = newArrayList("a", "b", "c");
  /// Iterable<String> abcc = newArrayList("a", "b", "cc");
  ///
  /// Condition<String> onlyOneCharacter =
  ///     = new Condition<>(s -> s.length() == 1, "only one character");
  ///
  /// // assertion will pass
  /// assertThat(abc).have(onlyOneCharacter);
  ///
  /// // assertion will fail
  /// assertThat(abcc).have(onlyOneCharacter);
  /// ```
  ///
  /// @param condition the given condition.
  /// @return `this` object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if one or more elements do not satisfy the given condition.
  SELF have(Condition<? super ELEMENT> condition);

  /// Verifies that all elements do not satisfy the given condition.
  ///
  /// Example:
  /// ```java
  /// Iterable<String> abc = newArrayList("a", "b", "c");
  /// Iterable<String> abcc = newArrayList("a", "b", "cc");
  ///
  /// Condition<String> moreThanOneCharacter =
  ///     = new Condition<>(s -> s.length() > 1, "more than one character");
  ///
  /// // assertion will pass
  /// assertThat(abc).doNotHave(moreThanOneCharacter);
  ///
  /// // assertion will fail
  /// assertThat(abcc).doNotHave(moreThanOneCharacter);
  /// ```
  ///
  /// @param condition the given condition.
  /// @return `this` object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if one or more elements satisfy the given condition.
  SELF doNotHave(Condition<? super ELEMENT> condition);

  /// Verifies that there are **at least** _n_ elements in the actual group satisfying the given condition.
  ///
  /// Example:
  /// ```java
  /// Iterable<Integer> oneTwoThree = newArrayList(1, 2, 3);
  ///
  /// Condition<Integer> oddNumber = new Condition<>(value % 2 == 1, "odd number");
  ///
  /// // assertion will pass
  /// oneTwoThree.areAtLeast(2, oddNumber);
  ///
  /// // assertion will fail
  /// oneTwoThree.areAtLeast(3, oddNumber);
  /// ```
  ///
  /// @param n the minimum number of times the condition should be verified.
  /// @param condition the given condition.
  /// @return `this` object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if an element can not be cast to T.
  /// @throws AssertionError if the number of elements satisfying the given condition is < n.
  SELF areAtLeast(int n, Condition<? super ELEMENT> condition);

  /// Verifies that there is **at least _one_** element in the actual group satisfying the given condition.
  ///
  /// This method is an alias for `areAtLeast(1, condition)`.
  ///
  /// Example:
  /// ```java
  /// // jedi is a Condition<String>
  /// assertThat(newLinkedHashSet("Luke", "Solo", "Leia")).areAtLeastOne(jedi);
  /// ```
  ///
  /// @param condition the given condition.
  /// @return `this` assertion object.
  /// @see #haveAtLeast(int, Condition)
  SELF areAtLeastOne(Condition<? super ELEMENT> condition);

  /// Verifies that there are **at most** _n_ elements in the actual group satisfying the given condition.
  ///
  /// Example:
  /// ```java
  /// Iterable<Integer> oneTwoThree = newArrayList(1, 2, 3);
  ///
  /// Condition<Integer> oddNumber = new Condition<>(value % 2 == 1, "odd number");
  ///
  /// // assertions will pass
  /// oneTwoThree.areAtMost(2, oddNumber)
  ///            .areAtMost(3, oddNumber);
  ///
  /// // assertion will fail
  /// oneTwoThree.areAtMost(1, oddNumber);
  /// ```
  ///
  /// @param n the number of times the condition should be at most verified.
  /// @param condition the given condition.
  /// @return `this` object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if the number of elements satisfying the given condition is > n.
  SELF areAtMost(int n, Condition<? super ELEMENT> condition);

  /// Verifies that there are **exactly** _n_ elements in the actual group satisfying the given condition.
  ///
  /// Example:
  /// ```java
  /// Iterable<Integer> oneTwoThree = newArrayList(1, 2, 3);
  ///
  /// Condition<Integer> oddNumber = new Condition<>(value % 2 == 1, "odd number");
  ///
  /// // assertion will pass
  /// oneTwoThree.areExactly(2, oddNumber);
  ///
  /// // assertions will fail
  /// oneTwoThree.areExactly(1, oddNumber);
  /// oneTwoThree.areExactly(3, oddNumber);
  /// ```
  ///
  /// @param n the exact number of times the condition should be verified.
  /// @param condition the given condition.
  /// @return `this` object.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if the number of elements satisfying the given condition is ≠ n.
  SELF areExactly(int n, Condition<? super ELEMENT> condition);

  /// Verifies that there is **at least _one_** element in the actual group satisfying the given condition.
  ///
  /// This method is an alias for `haveAtLeast(1, condition)`.
  ///
  /// Example:
  /// ```java
  /// Iterable<BasketBallPlayer> bullsPlayers = newArrayList(butler, rose);
  ///
  /// // potentialMvp is a Condition<BasketBallPlayer>
  /// assertThat(bullsPlayers).haveAtLeastOne(potentialMvp);
  /// ```
  ///
  /// @param condition the given condition.
  /// @return `this` assertion object.
  /// @see #haveAtLeast(int, Condition)
  SELF haveAtLeastOne(Condition<? super ELEMENT> condition);

  /// Verifies that there are **at least _n_** elements in the actual group satisfying the given condition.
  ///
  /// Example:
  /// ```java
  /// Iterable<Integer> oneTwoThree = newArrayList(1, 2, 3);
  ///
  /// Condition<Integer> oddNumber = new Condition<>(value % 2 == 1, "odd number");
  ///
  /// // assertion will pass
  /// oneTwoThree.haveAtLeast(2, oddNumber);
  ///
  /// // assertion will fail
  /// oneTwoThree.haveAtLeast(3, oddNumber);
  /// ```
  ///
  /// This method is an alias for [#areAtLeast(int, Condition)].
  ///
  /// @param n the minimum number of times the condition must hold.
  /// @param condition the given condition.
  /// @return `this` assertion object.
  SELF haveAtLeast(int n, Condition<? super ELEMENT> condition);

  /// Verifies that there are **at most** _n_ elements in the actual group satisfying the given condition.
  ///
  /// Example:
  /// ```java
  /// Iterable<Integer> oneTwoThree = newArrayList(1, 2, 3);
  ///
  /// Condition<Integer> oddNumber = new Condition<>(value % 2 == 1, "odd number");
  ///
  /// // assertions will pass
  /// oneTwoThree.haveAtMost(2, oddNumber);
  /// oneTwoThree.haveAtMost(3, oddNumber);
  ///
  /// // assertion will fail
  /// oneTwoThree.haveAtMost(1, oddNumber);
  /// ```
  ///
  /// This method is an alias [#areAtMost(int, Condition)].
  ///
  /// @param n the maximum number of times the condition must hold.
  /// @param condition the given condition.
  /// @return `this` assertion object.
  SELF haveAtMost(int n, Condition<? super ELEMENT> condition);

  /// Verifies that there are **exactly** _n_ elements in the actual group satisfying the given condition.
  ///
  /// Example:
  /// ```java
  /// Iterable<Integer> oneTwoThree = newArrayList(1, 2, 3);
  ///
  /// Condition<Integer> oddNumber = new Condition<>(value % 2 == 1, "odd number");
  ///
  /// // assertion will pass
  /// oneTwoThree.haveExactly(2, oddNumber);
  ///
  /// // assertions will fail
  /// oneTwoThree.haveExactly(1, oddNumber);
  /// oneTwoThree.haveExactly(3, oddNumber);
  /// ```
  ///
  /// This method is an alias [#areExactly(int, Condition)].
  ///
  /// @param n the exact number of times the condition must hold.
  /// @param condition the given condition.
  /// @return `this` assertion object.
  SELF haveExactly(int n, Condition<? super ELEMENT> condition);

  /// Verifies that the actual group contains all the elements of given `Iterable`, in any order.
  ///
  /// Example:
  /// ```java
  /// Iterable<String> abc = Arrays.asList("a", "b", "c");
  ///
  /// // assertions will pass
  /// assertThat(abc).containsAll(Arrays.asList("b", "c"))
  ///                .containsAll(Arrays.asList("a", "b", "c"));
  ///
  /// // assertions will fail
  /// assertThat(abc).containsAll(Arrays.asList("d"));
  /// assertThat(abc).containsAll(Arrays.asList("a", "b", "c", "d"));
  /// ```
  ///
  /// If you want to directly specify the elements to check, use [contains(Object...)][#contains(Object...)] instead.
  ///
  /// @param iterable the given `Iterable` we will get elements from.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group does not contain all the elements of given `Iterable`.
  SELF containsAll(Iterable<? extends ELEMENT> iterable);

  /// Verifies that the unique element of the [Iterable] satisfies the given assertions expressed as a [Consumer],
  /// if it does not, only the first error is reported, use [SoftAssertions] to get all the errors.
  ///
  /// Example:
  /// ```java
  /// List<Jedi> jedis = asList(new Jedi("Yoda", "red"));
  ///
  /// // assertions will pass
  ///
  /// assertThat(jedis).hasOnlyOneElementSatisfying(yoda -> assertThat(yoda.getName()).startsWith("Y"));
  ///
  /// assertThat(jedis).hasOnlyOneElementSatisfying(yoda -> {
  ///   assertThat(yoda.getName()).isEqualTo("Yoda");
  ///   assertThat(yoda.getLightSaberColor()).isEqualTo("red");
  /// });
  ///
  /// // assertions will fail
  ///
  /// assertThat(jedis).hasOnlyOneElementSatisfying(yoda -> assertThat(yoda.getName()).startsWith("Vad"));
  ///
  /// // fail as one the assertions is not satisfied
  /// assertThat(jedis).hasOnlyOneElementSatisfying(yoda -> {
  ///   assertThat(yoda.getName()).isEqualTo("Yoda");
  ///   assertThat(yoda.getLightSaberColor()).isEqualTo("purple");
  /// });
  ///
  /// // fail but only report the first error
  /// assertThat(jedis).hasOnlyOneElementSatisfying(yoda -> {
  ///   assertThat(yoda.getName()).isEqualTo("Luke");
  ///   assertThat(yoda.getLightSaberColor()).isEqualTo("green");
  /// });
  ///
  /// // fail and reports the errors thanks to Soft assertions
  /// assertThat(jedis).hasOnlyOneElementSatisfying(yoda -> {
  ///   SoftAssertions softly = new SoftAssertions();
  ///   softly.assertThat(yoda.getName()).isEqualTo("Luke");
  ///   softly.assertThat(yoda.getLightSaberColor()).isEqualTo("green");
  ///   softly.assertAll();
  /// });
  ///
  /// // even if the assertion is correct, there are too many jedis!
  /// jedis.add(new Jedi("Luke", "green"));
  /// assertThat(jedis).hasOnlyOneElementSatisfying(yoda -> assertThat(yoda.getName()).startsWith("Yo"));
  /// ```
  ///
  /// @param elementAssertions the assertions to perform on the unique element.
  /// @return `this` assertion object.
  /// @throws AssertionError if the [Iterable] does not have a unique element.
  /// @throws AssertionError if the [Iterable]'s unique element does not satisfy the given assertions.
  /// @since 3.5.0
  SELF hasOnlyOneElementSatisfying(Consumer<? super ELEMENT> elementAssertions);

  /// Verifies that all elements of the actual group are instances of the given types.
  ///
  /// Example:
  /// ```java
  /// Iterable<? extends Object> objects = Arrays.asList("foo", new StringBuilder());
  ///
  /// // assertions will pass
  /// assertThat(objects).hasOnlyElementsOfTypes(CharSequence.class)
  ///                    .hasOnlyElementsOfTypes(String.class, StringBuilder.class);
  ///
  /// // assertions will fail
  /// assertThat(objects).hasOnlyElementsOfTypes(Number.class);
  /// assertThat(objects).hasOnlyElementsOfTypes(String.class, Number.class);
  /// assertThat(objects).hasOnlyElementsOfTypes(String.class);
  /// ```
  ///
  /// @param expectedTypes the expected types
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if not all elements of the actual group are instances of one of the given types
  /// @since 2.7.0 / 3.7.0
  SELF hasOnlyElementsOfTypes(Class<?>... expectedTypes);

  /// Verifies that the actual elements are of the given types in the given order, there should be as many expected
  /// types as there are actual elements.
  ///
  /// Example:
  /// ```java
  /// Iterable<Object> list = Arrays.asList(1, "a", "b", 1.00);
  ///
  /// // assertion succeeds
  /// assertThat(list).hasExactlyElementsOfTypes(Integer.class, String.class, String.class, Double.class);
  ///
  /// // assertions fail
  /// // missing second String type
  /// assertThat(list).hasExactlyElementsOfTypes(Integer.class, String.class, Double.class);
  /// // no Float type in actual
  /// assertThat(list).hasExactlyElementsOfTypes(Float.class, String.class, String.class, Double.class);
  /// // correct types but wrong order
  /// assertThat(list).hasExactlyElementsOfTypes(String.class, Integer.class, String.class, Double.class);
  /// // actual has more elements than the specified expected types
  /// assertThat(list).hasExactlyElementsOfTypes(String.class);
  /// ```
  ///
  /// @param expectedTypes the expected types
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given type array is `null`.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if the actual elements types don't exactly match the given ones (in the given order).
  /// @since 3.20.0
  SELF hasExactlyElementsOfTypes(Class<?>... expectedTypes);

  /// Verifies that at least one element in the actual `Object` group has the specified type (matching
  /// includes subclasses of the given type).
  ///
  /// Example:
  /// ```java
  /// Number[] numbers = { 2, 6L, 8.0 };
  ///
  /// // successful assertion:
  /// assertThat(numbers).hasAtLeastOneElementOfType(Long.class);
  ///
  /// // assertion failure:
  /// assertThat(numbers).hasAtLeastOneElementOfType(Float.class);
  /// ```
  ///
  /// @param expectedType the expected type.
  /// @return this assertion object.
  /// @throws NullPointerException if the given type is `null`.
  /// @throws AssertionError if the actual `Object` group does not have any elements of the given type.
  SELF hasAtLeastOneElementOfType(Class<?> expectedType);

  /// Verifies that all the elements in the actual `Object` group belong to the specified type (matching includes
  /// subclasses of the given type).
  ///
  /// Example:
  /// ```java
  /// Number[] numbers = { 2, 6, 8 };
  ///
  /// // successful assertion:
  /// assertThat(numbers).hasOnlyElementsOfType(Integer.class);
  ///
  /// // assertion failure:
  /// assertThat(numbers).hasOnlyElementsOfType(Long.class);
  /// ```
  ///
  /// @param expectedType the expected type.
  /// @return this assertion object.
  /// @throws NullPointerException if the given type is `null`.
  /// @throws AssertionError if one element is not of the expected type.
  SELF hasOnlyElementsOfType(Class<?> expectedType);

  /// Verifies that all the elements in the actual `Object` group do not belong to the specified types (including
  /// subclasses).
  ///
  /// Example:
  /// ```java
  /// Number[] numbers = { 2, 6, 8.0 };
  ///
  /// // successful assertion:
  /// assertThat(numbers).doesNotHaveAnyElementsOfTypes(Long.class, Float.class);
  ///
  /// // assertion failure:
  /// assertThat(numbers).doesNotHaveAnyElementsOfTypes(Long.class, Integer.class);
  /// ```
  ///
  /// @param unexpectedTypes the not expected types.
  /// @return this assertion object.
  /// @throws NullPointerException if the given type is `null`.
  /// @throws AssertionError if one element's type matches the given types.
  /// @since 2.9.0 / 3.9.0
  SELF doesNotHaveAnyElementsOfTypes(Class<?>... unexpectedTypes);

  /// Same as [#containsExactly(Object...)] but handle the [Iterable] to array conversion : verifies that
  /// actual contains exactly the elements of the given iterable and nothing else **in the same order**.
  ///
  /// Example:
  /// ```java
  /// Iterable<Ring> elvesRings = newArrayList(vilya, nenya, narya);
  ///
  /// // assertion will pass
  /// assertThat(elvesRings).containsExactlyElementsOf(newLinkedList(vilya, nenya, narya));
  ///
  /// // assertion will fail as actual and expected order differ
  /// assertThat(elvesRings).containsExactlyElementsOf(newLinkedList(nenya, vilya, narya));
  /// ```
  ///
  /// If you want to directly specify the elements to check, use
  /// [containsExactly(Object...)][#containsExactly(Object...)] instead.
  ///
  /// @param iterable the given `Iterable` we will get elements from.
  /// @return `this` assertion object.
  SELF containsExactlyElementsOf(Iterable<? extends ELEMENT> iterable);

  /// Same semantic as [#containsOnly(Object\[\])] : verifies that actual contains all the elements of the given
  /// iterable and nothing else, **in any order** and ignoring duplicates (i.e. once a value is found, its duplicates
  /// are also considered found).
  ///
  /// **This assertion has been deprecated because its name is confusing**, users were expecting it to behave like
  /// [#isSubsetOf(Iterable)].
  ///
  /// For example this assertion fails when users expected it to pass:
  /// ```java
  /// Iterable<Ring> rings = list(nenya, vilya);
  ///
  /// // assertion fails because narya is not in rings, confusing!
  /// assertThat(rings).containsOnlyElementsOf(list(nenya, vilya, narya));
  /// ```
  ///
  /// Use [#isSubsetOf(Iterable)] to check that actual is a subset of given iterable, or if you need to same assertion
  /// semantics use [#hasSameElementsAs(Iterable)].
  ///
  /// Examples:
  /// ```java
  /// Iterable<Ring> rings = newArrayList(nenya, vilya);
  ///
  /// // assertion will pass
  /// assertThat(rings).containsOnlyElementsOf(list(nenya, vilya))
  ///                  .containsOnlyElementsOf(list(nenya, nenya, vilya, vilya));
  /// assertThat(list(nenya, nenya, vilya, vilya)).containsOnlyElementsOf(rings);
  ///
  /// // assertion will fail as actual does not contain narya
  /// assertThat(rings).containsOnlyElementsOf(list(nenya, vilya, narya));
  /// // assertion will fail as actual contains nenya
  /// assertThat(rings).containsOnlyElementsOf(list(vilya));
  /// ```
  ///
  /// If you want to directly specify the elements to check, use [containsOnly(Object...)][#containsOnly(Object...)]
  /// instead.
  ///
  /// @param iterable the given `Iterable` we will get elements from.
  /// @return `this` assertion object.
  /// @deprecated
  @Deprecated
  SELF containsOnlyElementsOf(Iterable<? extends ELEMENT> iterable);

  /// Same semantic as [#containsOnlyOnce(Object...)] : verifies that the actual group contains the elements of
  /// the given iterable only once.
  ///
  /// Examples :
  /// ```java
  /// // assertions will pass
  /// assertThat(list("winter", "is", "coming")).containsOnlyOnceElementsOf(list("winter"))
  ///                                           .containsOnlyOnceElementsOf(list("coming", "winter"));
  ///
  /// // assertions will fail
  /// assertThat(list("winter", "is", "coming")).containsOnlyOnceElementsOf(list("Lannister"));
  /// assertThat(list("Arya", "Stark", "daughter", "of", "Ned", "Stark")).containsOnlyOnceElementsOf(list("Stark"));
  /// assertThat(list("Arya", "Stark", "daughter", "of", "Ned", "Stark")).containsOnlyOnceElementsOf(list("Stark", "Lannister",
  ///                                                                                                     "Arya"));
  /// ```
  ///
  /// If you want to directly specify the elements to check with, use [#containsOnlyOnce(Object...)] instead.
  ///
  /// @param iterable the given `Iterable` we will get elements from.
  /// @return `this` assertion object.
  /// @since 3.16.0
  SELF containsOnlyOnceElementsOf(Iterable<? extends ELEMENT> iterable);

  /// Verifies that actual contains all the elements of the given iterable and nothing else, **in any order**
  /// and ignoring duplicates (i.e. once a value is found, its duplicates are also considered found).
  ///
  /// Example:
  /// ```java
  /// Iterable<Ring> elvesRings = newArrayList(vilya, nenya, narya);
  ///
  /// // assertions will pass:
  /// assertThat(elvesRings).hasSameElementsAs(newArrayList(nenya, narya, vilya))
  ///                       .hasSameElementsAs(newArrayList(nenya, narya, vilya, nenya));
  ///
  /// // assertions will fail:
  /// assertThat(elvesRings).hasSameElementsAs(newArrayList(nenya, narya));
  /// assertThat(elvesRings).hasSameElementsAs(newArrayList(nenya, narya, vilya, oneRing));
  /// ```
  ///
  /// @param iterable the Iterable whose elements we expect to be present
  /// @return this assertion object
  /// @throws AssertionError if the actual group is `null`
  /// @throws NullPointerException if the given `Iterable` is `null`
  /// @throws AssertionError if the actual `Iterable` does not have the same elements, in any order, as the given
  ///           `Iterable`
  SELF hasSameElementsAs(Iterable<? extends ELEMENT> iterable);

  /// Verifies that actual does not contain any elements of the given [Iterable] (i.e. none).
  ///
  /// Example:
  /// ```java
  /// Iterable<String> abc = newArrayList("a", "b", "c");
  ///
  /// // assertion succeeds:
  /// assertThat(actual).doesNotContainAnyElementsOf(newArrayList("d", "e"));
  ///
  /// // assertion fails:
  /// assertThat(actual).doesNotContainAnyElementsOf(newArrayList("d", "e", "a"));
  /// ```
  ///
  /// If you want to directly specify the elements not to find, use
  /// [doesNotContain(Object...)][#doesNotContain(Object...)] instead.
  ///
  /// @param iterable the [Iterable] whose elements must not be in the actual group.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given argument is `null`.
  /// @throws IllegalArgumentException if the given argument is an empty iterable.
  /// @throws AssertionError if the actual group is `null`.
  /// @throws AssertionError if the actual group contains some elements of the given [Iterable].
  SELF doesNotContainAnyElementsOf(Iterable<? extends ELEMENT> iterable);

  /// Verifies that all the elements of actual are present in the given `Iterable`.
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// List<Ring> ringsOfPower = newArrayList(oneRing, vilya, nenya, narya, dwarfRing, manRing);
  /// Iterable<Ring> elvesRings = newArrayList(vilya, nenya, narya);
  ///
  /// // assertion will pass:
  /// assertThat(elvesRings).isSubsetOf(ringsOfPower);
  ///
  /// // assertion will fail:
  /// assertThat(elvesRings).isSubsetOf(newArrayList(nenya, narya));
  /// ```
  ///
  /// If you want to directly specify the set of elements, use [isSubsetOf(Object...)][#isSubsetOf(Object...)] instead.
  ///
  /// @param values the `Iterable` that should contain all actual elements.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Iterable` is `null`.
  /// @throws NullPointerException if the given `Iterable` is `null`.
  /// @throws AssertionError if the actual `Iterable` is not subset of set `Iterable`.
  SELF isSubsetOf(Iterable<? extends ELEMENT> values);

  /// Verifies that all the elements of actual are present in the given values.
  ///
  /// Example:
  /// ```java
  /// // an Iterable is used in the example but it would also work with an array
  /// Iterable<Ring> elvesRings = newArrayList(vilya, nenya, narya);
  ///
  /// // assertions will pass:
  /// assertThat(elvesRings).isSubsetOf(vilya, nenya, narya)
  ///                       .isSubsetOf(vilya, nenya, narya, dwarfRing);
  ///
  /// // assertions will fail:
  /// assertThat(elvesRings).isSubsetOf(vilya, nenya);
  /// assertThat(elvesRings).isSubsetOf(vilya, nenya, dwarfRing);
  /// ```
  ///
  /// If you want to specify the set of elements an [Iterable], use [isSubsetOf(Iterable)][#isSubsetOf(Iterable)]
  /// instead.
  ///
  /// @param values the values that should be used for checking the elements of actual.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Iterable` is `null`.
  /// @throws AssertionError if the actual `Iterable` is not subset of the given values.
  @SuppressWarnings("unchecked")
  SELF isSubsetOf(ELEMENT... values);

  /// Verifies that all the elements of actual match the given [Predicate].
  ///
  /// Example :
  /// ```java
  /// Iterable<String> abc = newArrayList("a", "b", "c");
  /// Iterable<String> abcc = newArrayList("a", "b", "cc");
  ///
  /// // assertion will pass
  /// assertThat(abc).allMatch(s -> s.length() == 1);
  ///
  /// // assertion will fail
  /// assertThat(abcc).allMatch(s -> s.length() == 1);
  /// ```
  ///
  /// Note that you can achieve the same result with [are(Condition)][#are(Condition)] or
  /// [have(Condition)][#have(Condition)].
  ///
  /// @param predicate the given [Predicate].
  /// @return `this` object.
  /// @throws NullPointerException if the given predicate is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if one or more elements don't satisfy the given predicate.
  SELF allMatch(Predicate<? super ELEMENT> predicate);

  /// Verifies that all the elements of actual match the given [Predicate]. The predicate description is used
  /// to get an informative error message.
  ///
  /// Example :
  /// ```java
  /// Iterable<String> abc = newArrayList("a", "b", "c");
  /// Iterable<String> abcc = newArrayList("a", "b", "cc");
  ///
  /// // assertion will pass
  /// assertThat(abc).allMatch(s -> s.length() == 1, "length of 1");
  ///
  /// // assertion will fail
  /// assertThat(abcc).allMatch(s -> s.length() == 1, "length of 1");
  /// ```
  ///
  /// The message of the failed assertion would be:
  /// ```java
  /// Expecting all elements of:
  ///  <["a", "b", "cc"]>
  ///  to match 'length of 1' predicate but this element did not:
  ///  <"cc">
  /// ```
  ///
  /// @param predicate the given [Predicate].
  /// @param predicateDescription a description of the [Predicate] used in the error message
  /// @return `this` object.
  /// @throws NullPointerException if the given predicate is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if one or more elements don't satisfy the given predicate.
  /// @since 3.6.0
  SELF allMatch(Predicate<? super ELEMENT> predicate, String predicateDescription);

  /// Verifies that all the elements satisfy the given requirements expressed as a [Consumer].
  ///
  /// This is useful to perform a group of assertions on elements.
  ///
  /// Example:
  /// ```java
  /// assertThat(myIcelanderFriends).allSatisfy(person -> {
  ///   assertThat(person.getCountry()).isEqualTo("Iceland");
  ///   assertThat(person.getPhoneCountryCode()).isEqualTo("+354");
  /// });
  /// ```
  ///
  /// If the actual iterable is empty, this assertion succeeds as there is no elements to check.
  ///
  /// @param requirements the given [Consumer].
  /// @return `this` object.
  /// @throws NullPointerException if the given [Consumer] is `null`.
  /// @throws AssertionError if one or more elements don't satisfy the given requirements.
  /// @since 3.6.0
  SELF allSatisfy(Consumer<? super ELEMENT> requirements);

  /// Verifies that all the elements satisfy the given requirements expressed as a [ThrowingConsumer].
  ///
  /// This is useful to perform a group of assertions on elements.
  ///
  /// This is the same assertion as [#allSatisfy(Consumer)] but the given consumer can throw checked exceptions.
  /// More precisely, [RuntimeException] and [AssertionError] are rethrown as they are and [Throwable] wrapped in a
  /// [RuntimeException].
  ///
  /// Example:
  /// ```java
  /// // read() throws IOException
  /// // note that the code would not compile if isNotEmpty, startsWithA or startsWithZ were declared as a Consumer<Reader>
  /// ThrowingConsumer<Reader> isNotEmpty = reader -> assertThat(reader.read()).isEqualTo(-1);
  /// ThrowingConsumer<Reader> startsWithA = reader -> assertThat(reader.read()).isEqualTo('A');
  ///
  /// // ABC.txt contains: ABC
  /// // XYZ.txt contains: XYZ
  /// Iterable<FileReader> fileReaders = Arrays.asList(new FileReader("ABC.txt"), new FileReader("XYZ.txt"));
  ///
  /// // assertion succeeds as none of the files are empty
  /// assertThat(fileReaders).allSatisfy(isNotEmpty);
  ///
  /// // assertion fails as XYZ.txt does not start with 'A':
  /// assertThat(fileReaders).allSatisfy(startsWithA);
  /// ```
  ///
  /// If the actual iterable is empty, this assertion succeeds as there is nothing to check.
  ///
  /// @param requirements the given [ThrowingConsumer].
  /// @return `this` object.
  /// @throws NullPointerException if given [ThrowingConsumer] is null
  /// @throws RuntimeException rethrown as is by the given [ThrowingConsumer] or wrapping any [Throwable].
  /// @throws AssertionError if one or more elements don't satisfy the given requirements.
  /// @since 3.21.0
  SELF allSatisfy(ThrowingConsumer<? super ELEMENT> requirements);

  /// Verifies that each element satisfies the requirements corresponding to its index, so the first element must
  /// satisfy the first requirements, the second element the second requirements etc...
  ///
  /// Each requirement is expressed as a [Consumer], there must be as many requirements as there are iterable elements.
  ///
  /// Example:
  /// ```java
  /// Iterable<TolkienCharacter> characters = list(frodo, aragorn, legolas);
  ///
  /// // assertions succeed
  /// assertThat(characters).satisfiesExactly(character -> assertThat(character.getRace()).isEqualTo("Hobbit"),
  ///                                         character -> assertThat(character.isMortal()).isTrue(),
  ///                                         character -> assertThat(character.getName()).isEqualTo("Legolas"));
  ///
  /// // you can specify more than one assertion per requirement
  /// assertThat(characters).satisfiesExactly(character -> {
  ///   assertThat(character.getRace()).isEqualTo("Hobbit");
  ///   assertThat(character.getName()).isEqualTo("Frodo");
  /// },
  ///                                         character -> {
  ///                                           assertThat(character.isMortal()).isTrue();
  ///                                           assertThat(character.getName()).isEqualTo("Aragorn");
  ///                                         },
  ///                                         character -> {
  ///                                           assertThat(character.getRace()).isEqualTo("Elf");
  ///                                           assertThat(character.getName()).isEqualTo("Legolas");
  ///                                         });
  ///
  /// // assertion fails as aragorn does not meet the second requirements
  /// assertThat(characters).satisfiesExactly(character -> assertThat(character.getRace()).isEqualTo("Hobbit"),
  ///                                         character -> assertThat(character.isMortal()).isFalse(),
  ///                                         character -> assertThat(character.getName()).isEqualTo("Legolas"));
  /// ```
  ///
  /// @param allRequirements the requirements to meet.
  /// @return `this` to chain assertions.
  /// @throws NullPointerException if given requirements are null.
  /// @throws AssertionError if any element does not satisfy the requirements at the same index
  /// @throws AssertionError if there are not as many requirements as there are iterable elements.
  /// @since 3.19.0
  @SuppressWarnings("unchecked")
  SELF satisfiesExactly(Consumer<? super ELEMENT>... allRequirements);

  /// Verifies that each element satisfies the requirements corresponding to its index, so the first element must
  /// satisfy the first requirements, the second element the second requirements etc...
  ///
  /// Each requirement is expressed as a [ThrowingConsumer], there must be as many requirements as there are iterable
  /// elements.
  ///
  /// This is the same assertion as [#satisfiesExactly(Consumer...)] but the given consumers can throw checked
  /// exceptions.
  /// More precisely, [RuntimeException] and [AssertionError] are rethrown as they are and [Throwable] wrapped in a
  /// [RuntimeException].
  ///
  /// Example:
  /// ```java
  /// Iterable<TolkienCharacter> characters = list(frodo, aragorn, legolas);
  ///
  /// // the code would compile even if TolkienCharacter.getRace(), isMortal() or getName() threw a checked exception
  ///
  /// // assertions succeed
  /// assertThat(characters).satisfiesExactly(character -> assertThat(character.getRace()).isEqualTo("Hobbit"),
  ///                                         character -> assertThat(character.isMortal()).isTrue(),
  ///                                         character -> assertThat(character.getName()).isEqualTo("Legolas"));
  ///
  /// // you can specify more than one assertion per requirement
  /// assertThat(characters).satisfiesExactly(character -> {
  ///   assertThat(character.getRace()).isEqualTo("Hobbit");
  ///   assertThat(character.getName()).isEqualTo("Frodo");
  /// },
  ///                                         character -> {
  ///                                           assertThat(character.isMortal()).isTrue();
  ///                                           assertThat(character.getName()).isEqualTo("Aragorn");
  ///                                         },
  ///                                         character -> {
  ///                                           assertThat(character.getRace()).isEqualTo("Elf");
  ///                                           assertThat(character.getName()).isEqualTo("Legolas");
  ///                                         });
  ///
  /// // assertion fails as aragorn does not meet the second requirements
  /// assertThat(characters).satisfiesExactly(character -> assertThat(character.getRace()).isEqualTo("Hobbit"),
  ///                                         character -> assertThat(character.isMortal()).isFalse(),
  ///                                         character -> assertThat(character.getName()).isEqualTo("Legolas"));
  /// ```
  ///
  /// @param allRequirements the requirements to meet.
  /// @return `this` to chain assertions.
  /// @throws NullPointerException if given requirements are null.
  /// @throws RuntimeException rethrown as is by the given [ThrowingConsumer] or wrapping any [Throwable].
  /// @throws AssertionError if any element does not satisfy the requirements at the same index
  /// @throws AssertionError if there are not as many requirements as there are iterable elements.
  /// @since 3.21.0
  @SuppressWarnings("unchecked")
  SELF satisfiesExactly(ThrowingConsumer<? super ELEMENT>... allRequirements);

  /// Verifies that at least one combination of iterable elements exists that satisfies the consumers in order (there
  /// must be as many consumers as iterable elements and once a consumer is matched it cannot be reused to match other
  /// elements).
  ///
  /// This is a variation of [#satisfiesExactly(Consumer...)] where order does not matter.
  ///
  /// Examples:
  /// ```java
  /// List<String> starWarsCharacterNames = list("Luke", "Leia", "Yoda");
  ///
  /// // these assertions succeed:
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Y"), // matches "Yoda"
  ///                                                               name -> assertThat(name).contains("L"), // matches "Luke" and
  ///                                                                                                       // "Leia"
  ///                                                               name -> {
  ///                                                                 assertThat(name).hasSize(4);
  ///                                                                 assertThat(name).doesNotContain("a"); // matches "Luke" but
  ///                                                                                                       // not "Leia"
  ///                                                               })
  ///                                   .satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Yo"),
  ///                                                               name -> assertThat(name).contains("Lu"),
  ///                                                               name -> assertThat(name).contains("Le"))
  ///                                   .satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Le"),
  ///                                                               name -> assertThat(name).contains("Yo"),
  ///                                                               name -> assertThat(name).contains("Lu"));
  ///
  /// // this assertion fails as 3 consumer/requirements are expected
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Y"),
  ///                                                               name -> assertThat(name).contains("L"));
  ///
  /// // this assertion fails as no element contains "Han" (first consumer/requirements can't be met)
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Han"),
  ///                                                               name -> assertThat(name).contains("L"),
  ///                                                               name -> assertThat(name).contains("Y"));
  ///
  /// // this assertion fails as "Yoda" element can't satisfy any consumers/requirements (even though all consumers/requirements
  /// // are met)
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("L"),
  ///                                                               name -> assertThat(name).contains("L"),
  ///                                                               name -> assertThat(name).contains("L"));
  ///
  /// // this assertion fails as no combination of elements can satisfy the consumers in order
  /// // the problem is if the last consumer is matched by Leia then no other consumer can match Luke (and vice versa)
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Y"),
  ///                                                               name -> assertThat(name).contains("o"),
  ///                                                               name -> assertThat(name).contains("L"));
  /// ```
  ///
  /// @param allRequirements the consumers that are expected to be satisfied by the elements of the given `Iterable`.
  /// @return this assertion object.
  /// @throws NullPointerException if the given consumers array or any consumer is `null`.
  /// @throws AssertionError if there is no permutation of elements that satisfies the individual consumers in order
  /// @throws AssertionError if there are not as many requirements as there are iterable elements.
  /// @since 3.19.0
  @SuppressWarnings("unchecked")
  SELF satisfiesExactlyInAnyOrder(Consumer<? super ELEMENT>... allRequirements);

  /// Verifies that at least one combination of iterable elements exists that satisfies the [ThrowingConsumer]s in order
  /// (there must be as many consumers as iterable elements and once a consumer is matched it cannot be reused to match
  /// other elements).
  ///
  /// This is a variation of [#satisfiesExactly(ThrowingConsumer...)] where order does not matter.
  ///
  /// Examples:
  /// ```java
  /// List<String> starWarsCharacterNames = list("Luke", "Leia", "Yoda");
  ///
  /// // these assertions succeed:
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Y"), // matches "Yoda"
  ///                                                               name -> assertThat(name).contains("L"), // matches "Luke" and
  ///                                                                                                       // "Leia"
  ///                                                               name -> {
  ///                                                                 assertThat(name).hasSize(4);
  ///                                                                 assertThat(name).doesNotContain("a"); // matches "Luke" but
  ///                                                                                                       // not "Leia"
  ///                                                               })
  ///                                   .satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Yo"),
  ///                                                               name -> assertThat(name).contains("Lu"),
  ///                                                               name -> assertThat(name).contains("Le"))
  ///                                   .satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Le"),
  ///                                                               name -> assertThat(name).contains("Yo"),
  ///                                                               name -> assertThat(name).contains("Lu"));
  ///
  /// // this assertion fails as 3 consumers/requirements are expected
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Y"),
  ///                                                               name -> assertThat(name).contains("L"));
  ///
  /// // this assertion fails as no element contains "Han" (first consumer/requirements can't be met)
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Han"),
  ///                                                               name -> assertThat(name).contains("L"),
  ///                                                               name -> assertThat(name).contains("Y"));
  ///
  /// // this assertion fails as "Yoda" element can't satisfy any consumers/requirements (even though all consumers/requirements
  /// // are met)
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("L"),
  ///                                                               name -> assertThat(name).contains("L"),
  ///                                                               name -> assertThat(name).contains("L"));
  ///
  /// // this assertion fails as no combination of elements can satisfy the consumers in order
  /// // the problem is if the last consumer is matched by Leia then no other consumer can match Luke (and vice versa)
  /// assertThat(starWarsCharacterNames).satisfiesExactlyInAnyOrder(name -> assertThat(name).contains("Y"),
  ///                                                               name -> assertThat(name).contains("o"),
  ///                                                               name -> assertThat(name).contains("L"));
  /// ```
  ///
  /// @param allRequirements the consumers that are expected to be satisfied by the elements of the given `Iterable`.
  /// @return this assertion object.
  /// @throws NullPointerException if the given consumers array or any consumer is `null`.
  /// @throws RuntimeException rethrown as is by the given [ThrowingConsumer] or wrapping any [Throwable].
  /// @throws AssertionError if there is no permutation of elements that satisfies the individual consumers in order
  /// @throws AssertionError if there are not as many requirements as there are iterable elements.
  /// @since 3.21.0
  @SuppressWarnings("unchecked")
  SELF satisfiesExactlyInAnyOrder(ThrowingConsumer<? super ELEMENT>... allRequirements);

  /// Verifies that there is exactly one element in the iterable under tests that satisfies the [Consumer].
  ///
  /// Examples:
  /// ```java
  /// List<String> starWarsCharacterNames = list("Luke", "Leia", "Yoda");
  ///
  /// // these assertions succeed:
  /// assertThat(starWarsCharacterNames).satisfiesOnlyOnce(name -> assertThat(name).contains("Y")) // matches only "Yoda"
  ///                                   .satisfiesOnlyOnce(name -> assertThat(name).contains("Lu")) // matches only "Luke"
  ///                                   .satisfiesOnlyOnce(name -> assertThat(name).contains("Le")); // matches only "Leia"
  ///
  /// // this assertion fails because the requirements are satisfied two times
  /// assertThat(starWarsCharacterNames).satisfiesOnlyOnce(name -> assertThat(name).contains("a")); // matches "Leia" and "Yoda"
  ///
  /// // this assertion fails because no element contains "Han"
  /// assertThat(starWarsCharacterNames).satisfiesOnlyOnce(name -> assertThat(name).contains("Han"));
  /// ```
  ///
  /// @param requirements the [Consumer] that is expected to be satisfied only once by the elements of the given
  ///          `Iterable`.
  /// @return this assertion object.
  /// @throws NullPointerException if the given requirements are `null`.
  /// @throws AssertionError if the requirements are not satisfied only once
  /// @since 3.24.0
  SELF satisfiesOnlyOnce(Consumer<? super ELEMENT> requirements);

  /// Verifies that there is exactly one element in the iterable under tests that satisfies the [ThrowingConsumer].
  ///
  /// Examples:
  /// ```java
  /// List<String> starWarsCharacterNames = list("Luke", "Leia", "Yoda");
  ///
  /// // these assertions succeed:
  /// assertThat(starWarsCharacterNames).satisfiesOnlyOnce(name -> assertThat(name).contains("Y")) // matches only "Yoda"
  ///                                   .satisfiesOnlyOnce(name -> assertThat(name).contains("Lu")) // matches only "Luke"
  ///                                   .satisfiesOnlyOnce(name -> assertThat(name).contains("Le")); // matches only "Leia"
  ///
  /// // this assertion fails because the requirements are satisfied two times
  /// assertThat(starWarsCharacterNames).satisfiesOnlyOnce(name -> assertThat(name).contains("a")); // matches "Leia" and "Yoda"
  ///
  /// // this assertion fails because no element contains "Han"
  /// assertThat(starWarsCharacterNames).satisfiesOnlyOnce(name -> assertThat(name).contains("Han"));
  /// ```
  ///
  /// @param requirements the [ThrowingConsumer] that is expected to be satisfied only once by the elements of the given
  ///          `Iterable`.
  /// @return this assertion object.
  /// @throws NullPointerException if the given requirements are `null`.
  /// @throws RuntimeException rethrown as is by the given [ThrowingConsumer] or wrapping any [Throwable].
  /// @throws AssertionError if the requirements are not satisfied only once
  /// @since 3.24.0
  SELF satisfiesOnlyOnce(ThrowingConsumer<? super ELEMENT> requirements);

  /// Verifies whether any elements match the provided [Predicate].
  ///
  /// Example :
  /// ```java
  /// Iterable<String> abcc = newArrayList("a", "b", "cc");
  ///
  /// // assertion will pass
  /// assertThat(abcc).anyMatch(s -> s.length() == 2);
  ///
  /// // assertion will fail
  /// assertThat(abcc).anyMatch(s -> s.length() > 2);
  /// ```
  ///
  /// Note that you can achieve the same result with [areAtLeastOne(Condition)][#areAtLeastOne(Condition)]
  /// or [haveAtLeastOne(Condition)][#haveAtLeastOne(Condition)].
  ///
  /// @param predicate the given [Predicate].
  /// @return `this` object.
  /// @throws NullPointerException if the given predicate is `null`.
  /// @throws AssertionError if no elements satisfy the given predicate.
  /// @since 3.9.0
  SELF anyMatch(Predicate<? super ELEMENT> predicate);

  /// Verifies whether any elements match the provided [Predicate]. The predicate description is used
  /// to get an informative error message.
  ///
  /// Example :
  /// ```java
  /// Iterable<String> abcc = newArrayList("a", "b", "cc");
  ///
  /// // assertion will pass
  /// assertThat(abcc).anyMatch(s -> s.length() == 2, "length of 2");
  ///
  /// // assertion will fail
  /// assertThat(abcc).anyMatch(s -> s.length() > 2, "length greater than 2);
  /// ```
  ///
  /// The message of the failed assertion would be:
  /// ```java
  /// Expecting any elements of:
  ///  <["a", "b", "cc"]>
  ///  to match 'length greater than 2' predicate but none did.
  /// ```
  ///
  /// @param predicate the given [Predicate].
  /// @param predicateDescription a description of the [Predicate] used in the error message
  /// @return `this` object.
  /// @throws NullPointerException if the given predicate is `null`.
  /// @throws AssertionError if no elements satisfy the given predicate.
  /// @since 3.27.0
  SELF anyMatch(Predicate<? super ELEMENT> predicate, String predicateDescription);

  /// Verifies that at least one element satisfies the given requirements expressed as a [Consumer].
  ///
  /// This is useful to check that a group of assertions is verified by (at least) one element.
  ///
  /// If the group of elements to assert is empty, the assertion will fail.
  ///
  /// Example:
  /// ```java
  /// // assume that one icelander in myIcelanderFriends has a name finishing by 'son'
  /// assertThat(myIcelanderFriends).anySatisfy(person -> {
  ///   assertThat(person.getCountry()).isEqualTo("Iceland");
  ///   assertThat(person.getSurname()).endsWith("son");
  /// });
  ///
  /// // assertion fails for empty group, whatever the requirements are.
  /// assertThat(emptyGroup).anySatisfy($ -> assertThat(true).isTrue());
  /// ```
  ///
  /// @param requirements the given [Consumer].
  /// @return `this` object.
  /// @throws NullPointerException if the given [Consumer] is `null`.
  /// @throws AssertionError no elements satisfy the given requirements.
  /// @since 3.7.0
  SELF anySatisfy(Consumer<? super ELEMENT> requirements);

  /// Verifies that at least one element satisfies the given requirements expressed as a [ThrowingConsumer].
  ///
  /// This is useful to check that a group of assertions is verified by (at least) one element.
  ///
  /// This is the same assertion as [#anySatisfy(Consumer)] but the given consumer can throw checked exceptions.
  /// More precisely, [RuntimeException] and [AssertionError] are rethrown as they are and [Throwable] wrapped in a
  /// [RuntimeException].
  ///
  /// Example:
  /// ```java
  /// // read() throws IOException
  /// // note that the code would not compile if startsWithA, startsWithY or startsWithZ were declared as a Consumer<Reader>
  /// ThrowingConsumer<Reader> startsWithA = reader -> assertThat(reader.read()).isEqualTo('A');
  /// ThrowingConsumer<Reader> startsWithZ = reader -> assertThat(reader.read()).isEqualTo('Z');
  ///
  /// // ABC.txt contains: ABC
  /// // XYZ.txt contains: XYZ
  /// Iterable<FileReader> fileReaders = Arrays.asList(new FileReader("ABC.txt"), new FileReader("XYZ.txt"));
  ///
  /// // assertion succeeds as ABC.txt starts with 'A'
  /// assertThat(fileReaders).anySatisfy(startsWithA);
  ///
  /// // assertion fails none of the files starts with 'Z':
  /// assertThat(fileReaders).anySatisfy(startsWithZ);
  /// ```
  ///
  /// If the actual iterable is empty, this assertion succeeds as there is nothing to check.
  ///
  /// @param requirements the given [ThrowingConsumer].
  /// @return `this` object.
  /// @throws NullPointerException if given [ThrowingConsumer] is null
  /// @throws RuntimeException rethrown as is by the given [ThrowingConsumer] or wrapping any [Throwable].
  /// @throws AssertionError no elements satisfy the given requirements.
  /// @since 3.21.0
  SELF anySatisfy(ThrowingConsumer<? super ELEMENT> requirements);

  /// Verifies that no elements satisfy the given restrictions expressed as a [Consumer].
  ///
  /// Example:
  /// ```java
  /// // assume that all icelander in myIcelanderFriends are not from Brazil
  /// assertThat(myIcelanderFriends).noneSatisfy(person -> {
  ///   assertThat(person.getCountry()).isEqualTo("Brazil");
  /// });
  /// ```
  ///
  /// Note that this assertion succeeds if the group (collection, array, ...) is empty whatever the restrictions are.
  ///
  /// @param restrictions the given restrictions as [Consumer] that no elements should meet.
  /// @return `this` object.
  /// @throws NullPointerException if the given [Consumer] is `null`.
  /// @throws AssertionError if one or more elements satisfy the given requirements.
  /// @since 3.10.0
  SELF noneSatisfy(Consumer<? super ELEMENT> restrictions);

  /// Verifies that no elements satisfy the given restrictions expressed as a [Consumer].
  ///
  /// This is useful to check that a group of assertions is verified by (at least) one element.
  ///
  /// This is the same assertion as [#anySatisfy(Consumer)] but the given consumer can throw checked exceptions.
  /// More precisely, [RuntimeException] and [AssertionError] are rethrown as they are and [Throwable] wrapped in a
  /// [RuntimeException].
  ///
  /// Example:
  /// ```java
  /// // read() throws IOException
  /// // note that the code would not compile if startsWithA, startsWithY or startsWithZ were declared as a Consumer<Reader>
  /// ThrowingConsumer<Reader> startsWithA = reader -> assertThat(reader.read()).isEqualTo('A');
  /// ThrowingConsumer<Reader> startsWithZ = reader -> assertThat(reader.read()).isEqualTo('Z');
  ///
  /// // ABC.txt contains: ABC
  /// // XYZ.txt contains: XYZ
  /// Iterable<FileReader> fileReaders = Arrays.asList(new FileReader("ABC.txt"), new FileReader("XYZ.txt"));
  ///
  /// // assertion succeeds as none of the file starts 'Z'
  /// assertThat(fileReaders).noneSatisfy(startsWithZ);
  ///
  /// // assertion fails as ABC.txt starts with 'A':
  /// assertThat(fileReaders).noneSatisfy(startsWithA);
  /// ```
  ///
  /// Note that this assertion succeeds if the group (collection, array, ...) is empty whatever the restrictions are.
  ///
  /// @param restrictions the given [ThrowingConsumer].
  /// @return `this` object.
  /// @throws NullPointerException if given [ThrowingConsumer] is null
  /// @throws RuntimeException rethrown as is by the given [ThrowingConsumer] or wrapping any [Throwable].
  /// @throws AssertionError if one or more elements satisfy the given requirements.
  /// @since 3.21.0
  SELF noneSatisfy(ThrowingConsumer<? super ELEMENT> restrictions);

  /// Verifies that the actual [Iterable] contains at least one of the given values.
  ///
  /// Example:
  /// ```java
  /// Iterable<String> abc = Arrays.asList("a", "b", "c");
  ///
  /// // assertions will pass
  /// assertThat(abc).containsAnyOf("b")
  ///                .containsAnyOf("b", "c")
  ///                .containsAnyOf("a", "b", "c")
  ///                .containsAnyOf("a", "b", "c", "d")
  ///                .containsAnyOf("e", "f", "g", "b");
  ///
  /// // assertions will fail
  /// assertThat(abc).containsAnyOf("d");
  /// assertThat(abc).containsAnyOf("d", "e", "f", "g");
  /// ```
  ///
  /// If you want to specify the elements to check with an [Iterable], use
  /// [containsAnyElementsOf(Iterable)][#containsAnyElementsOf(Iterable)] instead.
  ///
  /// @param values the values whose at least one which is expected to be in the `Iterable` under test.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the array of values is `null`.
  /// @throws IllegalArgumentException if the array of values is empty and the `Iterable` under test is not empty.
  /// @throws AssertionError if the `Iterable` under test is `null`.
  /// @throws AssertionError if the `Iterable` under test does not contain any of the given `values`.
  /// @since 2.9.0 / 3.9.0
  @SuppressWarnings("unchecked")
  SELF containsAnyOf(ELEMENT... values);

  /// Verifies that the [Iterable] under test contains at least one of the given [Iterable] elements.
  ///
  /// Example:
  /// ```java
  /// Iterable<String> abc = Arrays.asList("a", "b", "c");
  ///
  /// // assertions will pass
  /// assertThat(abc).containsAnyElementsOf(Arrays.asList("b"))
  ///                .containsAnyElementsOf(Arrays.asList("b", "c"))
  ///                .containsAnyElementsOf(Arrays.asList("a", "b", "c"))
  ///                .containsAnyElementsOf(Arrays.asList("a", "b", "c", "d"))
  ///                .containsAnyElementsOf(Arrays.asList("e", "f", "g", "b"));
  ///
  /// // assertions will fail
  /// assertThat(abc).containsAnyElementsOf(Arrays.asList("d"));
  /// assertThat(abc).containsAnyElementsOf(Arrays.asList("d", "e", "f", "g"));
  /// ```
  ///
  /// If you want to directly specify the elements to check, use [containsAnyOf(Object...)][#containsAnyOf(Object...)]
  /// instead.
  ///
  /// @param iterable the iterable whose at least one element is expected to be in the `Iterable` under test.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the iterable of expected values is `null`.
  /// @throws IllegalArgumentException if the iterable of expected values is empty and the `Iterable` under test is not
  ///           empty.
  /// @throws AssertionError if the `Iterable` under test is `null`.
  /// @throws AssertionError if the `Iterable` under test does not contain any of elements from the given `Iterable`.
  /// @since 2.9.0 / 3.9.0
  SELF containsAnyElementsOf(Iterable<? extends ELEMENT> iterable);

  /// Verifies that no elements match the given [Predicate].
  ///
  /// Example :
  /// ```java
  /// Iterable<String> abcc = newArrayList("a", "b", "cc");
  ///
  /// // assertion will pass
  /// assertThat(abcc).noneMatch(s -> s.isEmpty());
  ///
  /// // assertion will fail
  /// assertThat(abcc).noneMatch(s -> s.length() == 2);
  /// ```
  ///
  /// Note that you can achieve the same result with [areNot(Condition)][#areNot(Condition)]
  /// or [doNotHave(Condition)][#doNotHave(Condition)].
  ///
  /// @param predicate the given [Predicate].
  /// @return `this` object.
  /// @throws NullPointerException if the given predicate is `null`.
  /// @throws AssertionError if an element cannot be cast to T.
  /// @throws AssertionError if any element satisfy the given predicate.
  /// @since 3.9.0
  SELF noneMatch(Predicate<? super ELEMENT> predicate);

  /// Verifies that no elements match the given [Predicate]. The predicate description is used
  /// to get an informative error message.
  ///
  /// Example :
  /// ```java
  /// Iterable<String> abcc = newArrayList("a", "b", "cc");
  ///
  /// // assertion will pass
  /// assertThat(abcc).noneMatch(s -> s.isEmpty(), "is empty");
  ///
  /// // assertion will fail
  /// assertThat(abcc).noneMatch(s -> s.length() == 2, "length of 2");
  /// ```
  ///
  /// The message of the failed assertion would be:
  /// ```java
  /// Expecting no elements of:
  ///  <["a", "b", "cc"]>
  ///  to match 'length of 2' predicate but this element did:
  ///  <"cc">
  /// ```
  ///
  /// @param predicate the given [Predicate].
  /// @param predicateDescription a description of the [Predicate] used in the error message
  /// @return `this` object.
  /// @throws NullPointerException if the given predicate is `null`.
  /// @throws AssertionError if any elements satisfy the given predicate.
  /// @since 3.27.0
  SELF noneMatch(Predicate<? super ELEMENT> predicate, String predicateDescription);
}
