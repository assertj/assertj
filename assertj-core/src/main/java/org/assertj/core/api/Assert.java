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

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

import org.assertj.core.presentation.Representation;
import org.assertj.core.presentation.StandardRepresentation;

/// Base contract of all assertion objects: the minimum functionality that any assertion object should provide.
///
/// @author Yvonne Wang
/// @author Alex Ruiz
/// @author Nicolas François
/// @author Mikhail Mazursky
/// @param <SELF> the "self" type of this assertion class. Please read
///          "[Emulating 'self types' using Java Generics to simplify fluent API implementation](http://bit.ly/1IZIRcY)" for
///          more details.
/// @param <ACTUAL> the type of the "actual" value.
public interface Assert<SELF extends Assert<SELF, ACTUAL>, ACTUAL> extends Descriptable<SELF>, ExtensionPoints<SELF, ACTUAL> {

  /// Verifies that the actual value is equal to the expected one.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat("abc").isEqualTo("abc");
  /// assertThat(new HashMap<String, Integer>()).isEqualTo(new HashMap<String, Integer>());
  ///
  /// // assertions fail
  /// assertThat("abc").isEqualTo("123");
  /// assertThat(new ArrayList<String>()).isEqualTo(1);
  /// ```
  ///
  /// **Note on testing [equals][Object#equals(Object)] and [hashCode][Object#hashCode()]
  /// contracts**
  ///
  /// `isEqualTo` uses a comparison strategy to determine equality and is **not** designed
  /// to validate the correctness of `equals` or `hashCode` implementations. By default,
  /// the comparison strategy delegates to the object's `equals` method (or performs deep
  /// equality for arrays).
  /// This means `isEqualTo` only verifies the _outcome_ of a single equality check;
  /// it does not validate that the full `equals` contract (reflexivity, symmetry,
  /// transitivity, consistency, and null-handling) is satisfied.
  ///
  /// If the `equals` implementation returns an incorrect result, `isEqualTo` will
  /// accept that result without detecting the bug.
  ///
  /// Additionally, the comparison strategy can be customized via
  /// [#usingComparator(Comparator)] or [#usingEquals(BiPredicate)].
  /// In these cases, `isEqualTo` bypasses `equals` entirely in favor of the provided
  /// logic.
  ///
  /// For comprehensive testing of the `equals` and `hashCode` contracts, consider using
  /// dedicated libraries such as:
  ///
  /// - [EqualsVerifier](https://jqno.nl/equalsverifier/)
  /// - Guava's
  ///   [EqualsTester](https://javadoc.io/doc/com.google.guava/guava-testlib/latest/com/google/common/testing/EqualsTester.html)
  ///
  /// To verify that two objects have the same field values without relying on `equals`, use
  /// the [recursive comparison][AbstractObjectAssert#usingRecursiveComparison()].
  ///
  /// @param expected the expected value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is not equal to the given one.
  SELF isEqualTo(Object expected);

  /// Verifies that the actual value is not equal to the expected one.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat("abc").isNotEqualTo("123");
  /// assertThat(new ArrayList<String>()).isNotEqualTo(1);
  ///
  /// // assertions fail
  /// assertThat("abc").isNotEqualTo("abc");
  /// assertThat(new HashMap<String, Integer>()).isNotEqualTo(new HashMap<String, Integer>());
  /// ```
  ///
  /// **Note on testing [equals][Object#equals(Object)] and [hashCode][Object#hashCode()]
  /// contracts**
  ///
  /// `isNotEqualTo` uses a comparison strategy to determine equality and is **not** designed
  /// to validate the correctness of `equals` or `hashCode` implementations. By default,
  /// the comparison strategy delegates to the object's `equals` method (or performs deep
  /// equality for arrays).
  /// This means `isNotEqualTo` only verifies the _outcome_ of a single equality check;
  /// it does not validate that the full `equals` contract (reflexivity, symmetry,
  /// transitivity, consistency, and null-handling) is satisfied.
  ///
  /// If the `equals` implementation returns an incorrect result, `isNotEqualTo` will
  /// accept that result without detecting the bug.
  ///
  /// Additionally, the comparison strategy can be customized via
  /// [#usingComparator(Comparator)] or [#usingEquals(BiPredicate)].
  /// In these cases, `isNotEqualTo` bypasses `equals` entirely in favor of the provided
  /// logic.
  ///
  /// For comprehensive testing of the `equals` and `hashCode` contracts, consider using
  /// dedicated libraries such as:
  ///
  /// - [EqualsVerifier](https://jqno.nl/equalsverifier/)
  /// - Guava's
  ///   [EqualsTester](https://javadoc.io/doc/com.google.guava/guava-testlib/latest/com/google/common/testing/EqualsTester.html)
  ///
  /// To verify that two objects do not have the same field values without relying on `equals`, use
  /// the [recursive comparison][AbstractObjectAssert#usingRecursiveComparison()].
  ///
  /// @param other the expected value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is equal to the given one.
  SELF isNotEqualTo(Object other);

  /// Verifies that the actual value is `null`.
  ///
  /// Example:
  /// ```java
  /// String value = null;
  /// // assertion succeeds
  /// assertThat(value).isNull();
  ///
  /// // assertions fail
  /// assertThat("abc").isNull();
  /// assertThat(new HashMap<String, Integer>()).isNull();
  /// ```
  ///
  /// @throws AssertionError if the actual value is not `null`.
  void isNull();

  /// Verifies that the actual value is not `null`.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat("abc").isNotNull();
  /// assertThat(new HashMap<String, Integer>()).isNotNull();
  ///
  /// // assertions fails
  /// String value = null;
  /// assertThat(value).isNotNull();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  SELF isNotNull();

  /// Verifies that the actual value is the same as the given one, i.e., using == comparison.
  ///
  /// Example:
  /// ```java
  /// // Name is a class with first and last fields, two Names are equals if both first and last are equals.
  /// Name tyrion = new Name("Tyrion", "Lannister");
  /// Name alias = tyrion;
  /// Name clone = new Name("Tyrion", "Lannister");
  ///
  /// // assertions succeed:
  /// assertThat(tyrion).isSameAs(alias)
  ///                   .isEqualTo(clone);
  ///
  /// // assertion fails:
  /// assertThat(tyrion).isSameAs(clone);
  /// ```
  ///
  /// @param expected the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is not the same as the given one.
  SELF isSameAs(Object expected);

  /// Verifies that the actual value is not the same as the given one, i.e., using == comparison.
  ///
  /// Example:
  /// ```java
  /// // Name is a class with first and last fields, two Names are equals if both first and last are equals.
  /// Name tyrion = new Name("Tyrion", "Lannister");
  /// Name alias = tyrion;
  /// Name clone = new Name("Tyrion", "Lannister");
  ///
  /// // assertions succeed:
  /// assertThat(clone).isNotSameAs(tyrion)
  ///                  .isEqualTo(tyrion);
  ///
  /// // assertion fails:
  /// assertThat(alias).isNotSameAs(tyrion);
  /// ```
  ///
  /// @param other the given value to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is the same as the given one.
  SELF isNotSameAs(Object other);

  /// Verifies that the actual value is present in the given array of values.
  ///
  /// This assertion always fails if the given array of values is empty.
  ///
  /// Example:
  /// ```java
  /// Ring[] elvesRings = new Ring[] { vilya, nenya, narya };
  ///
  /// // assertion succeeds
  /// assertThat(nenya).isIn(elvesRings);
  ///
  /// // assertions fail
  /// assertThat(oneRing).isIn(elvesRings);
  /// assertThat(oneRing).isIn(new Ring[0]);
  /// ```
  ///
  /// @param values the given array to search the actual value in.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given array is `null`.
  /// @throws AssertionError if the actual value is not present in the given array.
  SELF isIn(Object... values);

  /// Verifies that the actual value is not present in the given array of values.
  ///
  /// This assertion always succeeds if the given array of values is empty.
  ///
  /// Example:
  /// ```java
  /// Ring[] elvesRings = new Ring[] { vilya, nenya, narya };
  ///
  /// // assertions succeed
  /// assertThat(oneRing).isNotIn(elvesRings);
  /// assertThat(oneRing).isNotIn(new Ring[0]);
  ///
  /// // assertions fails:
  /// assertThat(nenya).isNotIn(elvesRings);
  /// ```
  ///
  /// @param values the given array to search the actual value in.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given array is `null`.
  /// @throws AssertionError if the actual value is present in the given array.
  SELF isNotIn(Object... values);

  /// Verifies that the actual value is present in the given iterable.
  ///
  /// This assertion always fails if the given iterable is empty.
  ///
  /// Example:
  /// ```java
  /// Iterable<Ring> elvesRings = list(vilya, nenya, narya);
  ///
  /// // assertion succeeds
  /// assertThat(nenya).isIn(elvesRings);
  ///
  /// // assertions fail:
  /// assertThat(oneRing).isIn(elvesRings);
  /// assertThat(oneRing).isIn(emptyList());
  /// ```
  ///
  /// @param values the given iterable to search the actual value in.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given collection is `null`.
  /// @throws AssertionError if the actual value is not present in the given iterable.
  SELF isIn(Iterable<?> values);

  /// Verifies that the actual value is not present in the given iterable.
  ///
  /// This assertion always succeeds if the given iterable is empty.
  ///
  /// Example:
  /// ```java
  /// Iterable<Ring> elvesRings = list(vilya, nenya, narya);
  ///
  /// // assertions succeed:
  /// assertThat(oneRing).isNotIn(elvesRings);
  /// assertThat(oneRing).isNotIn(emptyList());
  ///
  /// // assertions fails:
  /// assertThat(nenya).isNotIn(elvesRings);
  /// ```
  ///
  /// @param values the given iterable to search the actual value in.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given iterable is `null`.
  /// @throws AssertionError if the actual value is present in the given iterable.
  SELF isNotIn(Iterable<?> values);

  /// Use the given custom comparator instead of relying on actual type A equals method for incoming assertion checks.
  ///
  /// The custom comparator is bound to assertion instance, meaning that if a new assertion instance is created, the
  /// default comparison strategy will be used.
  ///
  /// Examples :
  /// ```java
  /// // frodo and sam are instances of Character with Hobbit race (obviously :).
  /// // raceComparator implements Comparator<Character>
  /// assertThat(frodo).usingComparator(raceComparator).isEqualTo(sam);
  /// ```
  ///
  /// @param customComparator the comparator to use for the incoming assertion checks.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given comparator is `null`.
  SELF usingComparator(Comparator<? super ACTUAL> customComparator);

  /// Use the given custom comparator instead of relying on actual type A equals method for incoming assertion checks.
  ///
  /// The custom comparator is bound to the current assertion chain, meaning that if a new assertion instance is
  /// created, the default comparison strategy will be used.
  ///
  /// Examples :
  /// ```java
  /// // frodo and sam are instances of Character with Hobbit race (obviously :).
  /// // raceComparator implements Comparator<Character>
  /// assertThat(frodo).usingComparator(raceComparator, "Hobbit Race Comparator").isEqualTo(sam);
  /// ```
  ///
  /// @param customComparator the comparator to use for the incoming assertion checks.
  /// @param customComparatorDescription comparator description to be used in assertion error messages
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given comparator is `null`.
  SELF usingComparator(Comparator<? super ACTUAL> customComparator, String customComparatorDescription);

  /// Uses the given custom [BiPredicate] instead of relying on actual type A `equals` method
  /// for incoming assertion checks.
  ///
  /// The custom equals is bound to the current assertion chain, meaning that if a new assertion instance is created,
  /// the default comparison strategy will be used.
  ///
  /// Examples:
  /// ```java
  /// // frodo and sam are instances of Character of Hobbit race (obviously :).
  /// assertThat(frodo).usingEquals((f, s) -> f.race() == s.race()).isEqualTo(sam);
  /// ```
  ///
  /// @param predicate the predicate to use for the incoming assertion checks.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given biPredicate is `null`.
  SELF usingEquals(BiPredicate<? super ACTUAL, ? super ACTUAL> predicate);

  /// Uses the given custom [BiPredicate] instead of relying on actual type A `equals` method
  /// for incoming assertion checks. The given description is present in the assertion error if the assertion fails.
  ///
  /// The custom equals is bound to the current assertion chain, meaning that if a new assertion instance is created,
  /// the default comparison strategy will be used.
  ///
  /// Examples:
  /// ```java
  /// // frodo and sam are instances of Character of Hobbit race (obviously :).
  /// assertThat(frodo).usingEquals((f, s) -> f.race() == s.race(), "comparing race").isEqualTo(sam);
  /// ```
  ///
  /// @param predicate the predicate to use for the incoming assertion checks.
  /// @param customEqualsDescription comparator description to be used in assertion error messages
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given comparator is `null`.
  SELF usingEquals(BiPredicate<? super ACTUAL, ? super ACTUAL> predicate, String customEqualsDescription);

  /// Revert to standard comparison for the incoming assertion checks.
  ///
  /// This method should be used to disable a custom comparison strategy set by calling
  /// [usingComparator][#usingComparator(Comparator)].
  ///
  /// @return `this` assertion object.
  SELF usingDefaultComparator();

  /// Uses an [InstanceOfAssertFactory] to verify that the actual value is an instance of a given type and to produce
  /// a new [Assert] narrowed to that type (if actual is null, the check succeeds).
  ///
  /// [InstanceOfAssertFactories] provides static factories for all the types supported by `Assertions#assertThat`.
  ///
  /// Additional factories can be created with custom `InstanceOfAssertFactory` instances.
  ///
  /// Example:
  /// ```java
  /// // assertions succeeds
  /// Object string = "abc";
  /// assertThat(string).asInstanceOf(InstanceOfAssertFactories.STRING).startsWith("ab");
  ///
  /// Object integer = 1;
  /// assertThat(integer).asInstanceOf(InstanceOfAssertFactories.INTEGER).isNotZero();
  ///
  /// // assertions fails
  /// assertThat("abc").asInstanceOf(InstanceOfAssertFactories.INTEGER);
  /// ```
  ///
  /// @param <ASSERT> the type of the resulting `Assert`.
  /// @param instanceOfAssertFactory the factory which verifies the type and creates the new `Assert`.
  /// @return the narrowed `Assert` instance.
  /// @throws NullPointerException if the given factory is `null`.
  /// @see InstanceOfAssertFactory
  /// @see InstanceOfAssertFactories
  /// @since 3.13.0
  <ASSERT extends AbstractAssert<?, ?>> ASSERT asInstanceOf(InstanceOfAssertFactory<?, ASSERT> instanceOfAssertFactory);

  /// Verifies that the actual value is an instance of the given type.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat("abc").isInstanceOf(String.class);
  /// assertThat(new HashMap<String, Integer>()).isInstanceOf(HashMap.class);
  /// assertThat(new HashMap<String, Integer>()).isInstanceOf(Map.class);
  ///
  /// // assertions fail
  /// assertThat(1).isInstanceOf(String.class);
  /// assertThat(new ArrayList<String>()).isInstanceOf(LinkedList.class);
  /// ```
  ///
  /// @param type the type to check the actual value against.
  /// @return this assertion object.
  /// @throws NullPointerException if the given type is `null`.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not an instance of the given type.
  SELF isInstanceOf(Class<?> type);

  /// Verifies that the actual value is an instance of the given type satisfying the given requirements expressed as a
  /// [Consumer].
  ///
  /// This is useful to perform a group of assertions on a single object after checking its runtime type.
  ///
  /// Example:
  /// ```java
  /// // second constructor parameter is the light saber color
  /// Object yoda = new Jedi("Yoda", "Green");
  /// Object luke = new Jedi("Luke Skywalker", "Green");
  ///
  /// Consumer<Jedi> jediRequirements = jedi -> {
  ///   assertThat(jedi.getLightSaberColor()).isEqualTo("Green");
  ///   assertThat(jedi.getName()).doesNotContain("Dark");
  /// };
  ///
  /// // assertions succeed:
  /// assertThat(yoda).isInstanceOfSatisfying(Jedi.class, jediRequirements);
  /// assertThat(luke).isInstanceOfSatisfying(Jedi.class, jediRequirements);
  ///
  /// // assertions fail:
  /// Jedi vader = new Jedi("Vader", "Red");
  /// assertThat(vader).isInstanceOfSatisfying(Jedi.class, jediRequirements);
  /// // not a Jedi !
  /// assertThat("foo").isInstanceOfSatisfying(Jedi.class, jediRequirements);
  /// ```
  ///
  /// @param <T> the generic type to check the actual value against.
  /// @param type the type to check the actual value against.
  /// @param requirements the requirements expressed as a [Consumer].
  /// @return this assertion object.
  /// @throws NullPointerException if the given type is `null`.
  /// @throws NullPointerException if the given Consumer is `null`.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not an instance of the given type.
  <T> SELF isInstanceOfSatisfying(Class<T> type, Consumer<T> requirements);

  /// Verifies that the actual value is an instance of any of the given types.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat("abc").isInstanceOfAny(String.class, Integer.class);
  /// assertThat(new ArrayList<String>()).isInstanceOfAny(LinkedList.class, ArrayList.class);
  /// assertThat(new HashMap<String, Integer>()).isInstanceOfAny(TreeMap.class, Map.class);
  ///
  /// // assertions fail
  /// assertThat(1).isInstanceOfAny(Double.class, Float.class);
  /// assertThat(new ArrayList<String>()).isInstanceOfAny(LinkedList.class, Vector.class);
  /// ```
  ///
  /// @param types the types to check the actual value against.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not an instance of any of the given types.
  /// @throws NullPointerException if the given array of types is `null`.
  /// @throws NullPointerException if the given array of types contains `null`s.
  SELF isInstanceOfAny(Class<?>... types);

  /// Verifies that the actual value is not an instance of the given type.
  ///
  /// Example:
  ///
  /// ```java
  /// // assertions succeed
  /// assertThat(1).isNotInstanceOf(Double.class);
  /// assertThat(new ArrayList<String>()).isNotInstanceOf(LinkedList.class);
  /// assertThat(null).isNotInstanceOf(String.class);
  ///
  /// // assertions fail
  /// assertThat("abc").isNotInstanceOf(String.class);
  /// assertThat(new HashMap<String, Integer>()).isNotInstanceOf(HashMap.class);
  /// assertThat(new HashMap<String, Integer>()).isNotInstanceOf(Map.class);
  /// ```
  ///
  /// @param type the type to check the actual value against.
  /// @return this assertion object.
  /// @throws NullPointerException if the given type is `null`.
  /// @throws AssertionError if the actual value is an instance of the given type.
  SELF isNotInstanceOf(Class<?> type);

  /// Verifies that the actual value is not an instance of any of the given types.
  ///
  /// Example:
  ///
  /// ```java
  /// // assertions succeed
  /// assertThat(1).isNotInstanceOfAny(Double.class, Float.class);
  /// assertThat(new ArrayList<String>()).isNotInstanceOfAny(LinkedList.class, Vector.class);
  /// assertThat(null).isNotInstanceOfAny(String.class);
  ///
  /// // assertions fail
  /// assertThat(1).isNotInstanceOfAny(Double.class, Integer.class);
  /// assertThat(new ArrayList<String>()).isNotInstanceOfAny(LinkedList.class, ArrayList.class);
  /// assertThat(new HashMap<String, Integer>()).isNotInstanceOfAny(TreeMap.class, Map.class);
  /// ```
  ///
  /// @param types the types to check the actual value against.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is an instance of any of the given types.
  /// @throws NullPointerException if the given array of types is `null`.
  /// @throws NullPointerException if the given array of types contains `null`s.
  SELF isNotInstanceOfAny(Class<?>... types);

  /// Verifies that the actual value has the same class as the given object.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat(1).hasSameClassAs(2);
  /// assertThat("abc").hasSameClassAs("123");
  /// assertThat(new ArrayList<String>()).hasSameClassAs(new ArrayList<Integer>());
  ///
  /// // assertions fail
  /// assertThat(1).hasSameClassAs("abc");
  /// assertThat(new ArrayList<String>()).hasSameClassAs(new LinkedList<String>());
  /// ```
  ///
  /// @param other the object to check type against.
  /// @return this assertion object.
  /// @throws AssertionError if `actual` has not the same type as the given object.
  /// @throws NullPointerException if the actual value is null.
  /// @throws NullPointerException if the given object is null.
  SELF hasSameClassAs(Object other);

  /// Verifies that actual `actual.toString()` is equal to the given `String`.
  ///
  /// Example :
  /// ```java
  /// CartoonCharacter homer = new CartoonCharacter("Homer");
  ///
  /// // Instead of writing ...
  /// assertThat(homer.toString()).isEqualTo("Homer");
  /// // ... you can simply write:
  /// assertThat(homer).hasToString("Homer");
  /// ```
  ///
  /// @param expectedToString the expected String description of actual.
  /// @return this assertion object.
  /// @throws AssertionError if `actual.toString()` result is not equal to the given `String`.
  /// @throws AssertionError if actual is `null`.
  SELF hasToString(String expectedToString);

  /// Verifies that actual `actual.toString()` is equal to the given `String` when
  /// [formatted][String#format] with the given arguments.
  ///
  /// Example:
  /// ```java
  /// Foo foo = new Foo();
  /// FooWrapper wrapper = new FooWrapper(foo);
  ///
  /// assertThat(wrapper).hasToString("FooWrapper[foo=%s]", foo);
  /// ```
  ///
  /// @param expectedStringTemplate the format string to use.
  /// @param args the arguments to interpolate into the format string.
  /// @return this assertion object.
  /// @throws AssertionError if `actual.toString()` result is not equal to the given `String`.
  /// @throws AssertionError if actual is `null`.
  /// @since 3.25.0
  SELF hasToString(String expectedStringTemplate, Object... args);

  /// Verifies that actual `actual.toString()` is not equal to the given `String`.
  ///
  /// Example :
  /// ```java
  /// CartoonCharacter homer = new CartoonCharacter("Homer");
  ///
  /// // Instead of writing ...
  /// assertThat(homer.toString()).isNotEqualTo("Marge");
  /// // ... you can simply write:
  /// assertThat(homer).doesNotHaveToString("Marge");
  /// ```
  ///
  /// @param otherToString the String to check against.
  /// @return this assertion object.
  /// @throws AssertionError if `actual.toString()` result is equal to the given `String`.
  /// @throws AssertionError if actual is `null`.
  SELF doesNotHaveToString(String otherToString);

  /// Verifies that actual `actual.toString()` is not equal to the given `String`.
  ///
  /// Example:
  /// ```java
  /// Foo foo = new Foo();
  /// Bar bar = new Bar();
  /// FooBarWrapper wrapper = new FooBarWrapper(bar);
  ///
  /// assertThat(wrapper).doesNotHaveToString("FooBarWrapper[%s]", foo);
  /// ```
  ///
  /// @param expectedStringTemplate the format string to use.
  /// @param args the arguments to interpolate into the format string.
  /// @return this assertion object.
  /// @throws AssertionError if `actual.toString()` result is equal to the given `String`.
  /// @throws AssertionError if actual is `null`.
  /// @since 3.25.0
  SELF doesNotHaveToString(String expectedStringTemplate, Object... args);

  /// Verifies that the actual value does not have the same class as the given object.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat(1).doesNotHaveSameClassAs("abc");
  /// assertThat(new ArrayList<String>()).doesNotHaveSameClassAs(new LinkedList<String>());
  ///
  /// // assertions fail
  /// assertThat(1).doesNotHaveSameClassAs(2);
  /// assertThat("abc").doesNotHaveSameClassAs("123");
  /// assertThat(new ArrayList<String>()).doesNotHaveSameClassAs(new ArrayList<Integer>());
  /// ```
  ///
  /// @param other the object to check type against.
  /// @return this assertion object.
  /// @throws AssertionError if `actual` has the same type as the given object.
  /// @throws NullPointerException if the actual value is null.
  /// @throws NullPointerException if the given object is null.
  SELF doesNotHaveSameClassAs(Object other);

  /// Verifies that the actual value is **exactly** an instance of the given type.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat("abc").isExactlyInstanceOf(String.class);
  /// assertThat(new ArrayList<String>()).isExactlyInstanceOf(ArrayList.class);
  /// assertThat(new HashMap<String, Integer>()).isExactlyInstanceOf(HashMap.class);
  ///
  /// // assertions fail
  /// assertThat(1).isExactlyInstanceOf(String.class);
  /// assertThat(new ArrayList<String>()).isExactlyInstanceOf(List.class);
  /// assertThat(new HashMap<String, Integer>()).isExactlyInstanceOf(Map.class);
  /// ```
  ///
  /// @param type the type to check the actual value against.
  /// @return this assertion object.
  /// @throws AssertionError if the actual is not **exactly** an instance of given type.
  /// @throws NullPointerException if the actual value is null.
  /// @throws NullPointerException if the given object is null.
  SELF isExactlyInstanceOf(Class<?> type);

  /// Verifies that the actual value is not **exactly** an instance of given type.
  ///
  /// Example:
  ///
  /// ```java
  /// // assertions succeed
  /// assertThat(1).isNotExactlyInstanceOf(String.class);
  /// assertThat(new ArrayList<String>()).isNotExactlyInstanceOf(List.class);
  /// assertThat(new HashMap<String, Integer>()).isNotExactlyInstanceOf(Map.class);
  /// assertThat(null).isNotExactlyInstanceOf(Collection.class);
  ///
  /// // assertions fail
  /// assertThat("abc").isNotExactlyInstanceOf(String.class);
  /// assertThat(new ArrayList<String>()).isNotExactlyInstanceOf(ArrayList.class);
  /// assertThat(new HashMap<String, Integer>()).isNotExactlyInstanceOf(HashMap.class);
  /// ```
  ///
  /// @param type the type to check the actual value against.
  /// @return this assertion object.
  /// @throws AssertionError if the actual is exactly an instance of given type.
  /// @throws NullPointerException if the given type is `null`.
  SELF isNotExactlyInstanceOf(Class<?> type);

  /// Verifies that the actual value type is in given types.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat(new HashMap<String, Integer>()).isOfAnyClassIn(HashMap.class, TreeMap.class);
  /// assertThat(new ArrayList<String>()).isOfAnyClassIn(ArrayList.class, LinkedList.class);
  ///
  /// // assertions fail
  /// assertThat(new HashMap<String, Integer>()).isOfAnyClassIn(TreeMap.class, Map.class);
  /// assertThat(new ArrayList<String>()).isOfAnyClassIn(LinkedList.class, List.class);
  /// ```
  ///
  /// @param types the types to check the actual value against.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value type is not in given type.
  /// @throws NullPointerException if the actual value is null.
  /// @throws NullPointerException if the given types is null.
  SELF isOfAnyClassIn(Class<?>... types);

  /// Verifies that the actual value type is not in given types.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat(new HashMap<String, Integer>()).isNotOfAnyClassIn(Map.class, TreeMap.class);
  /// assertThat(new ArrayList<String>()).isNotOfAnyClassIn(LinkedList.class, List.class);
  ///
  /// // assertions fail
  /// assertThat(new HashMap<String, Integer>()).isNotOfAnyClassIn(HashMap.class, TreeMap.class);
  /// assertThat(new ArrayList<String>()).isNotOfAnyClassIn(ArrayList.class, LinkedList.class);
  /// ```
  ///
  /// @param types the types to check the actual value against.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value type is in given types.
  /// @throws NullPointerException if the actual value is null.
  /// @throws NullPointerException if the given types is null.
  SELF isNotOfAnyClassIn(Class<?>... types);

  /// Verifies that the actual value is an instance of List,
  /// and returns a list assertion, to allow chaining of list-specific
  /// assertions from this call.
  ///
  /// Example :
  /// ```java
  /// Object sortedListAsObject = Arrays.asList(1, 2, 3);
  ///
  /// // assertion succeeds
  /// assertThat(sortedListAsObject).asList().isSorted();
  ///
  /// Object unsortedListAsObject = Arrays.asList(3, 1, 2);
  ///
  /// // assertions fails
  /// assertThat(unsortedListAsObject).asList().isSorted();
  /// ```
  ///
  /// @return a list assertion object
  /// @deprecated use [asInstanceOf(InstanceOfAssertFactories.LIST)][#asInstanceOf(InstanceOfAssertFactory)] instead
  @Deprecated
  AbstractListAssert<?, List<?>, Object, ObjectAssert<Object>> asList();

  /// Returns a String assertion for the `toString()` of the actual
  /// value, to allow chaining of String-specific assertions from this call.
  ///
  /// Example :
  /// ```java
  /// Object stringAsObject = "hello world";
  ///
  /// // assertion succeeds
  /// assertThat(stringAsObject).asString().contains("hello");
  ///
  /// // assertions fails
  /// assertThat(stringAsObject).asString().contains("holla");
  /// ```
  ///
  /// @return a string assertion object
  AbstractCharSequenceAssert<?, String> asString();

  /// @throws UnsupportedOperationException if this method is called.
  /// @deprecated Throws [UnsupportedOperationException] if called. It is easy to accidentally call
  ///             `equals(Object)` instead of [#isEqualTo(Object)].
  @Override
  @Deprecated
  boolean equals(Object obj);

  /// In case of an assertion error, a thread dump will be printed to [System#err].
  ///
  /// Example :
  /// ```java
  /// assertThat("Messi").withThreadDumpOnError().isEqualTo("Ronaldo");
  /// ```
  ///
  /// will print a thread dump, something similar to this:
  /// ```text
  /// "JDWP Command Reader"
  /// 	java.lang.Thread.State: RUNNABLE
  ///
  /// "JDWP Event Helper Thread"
  /// 	java.lang.Thread.State: RUNNABLE
  ///
  /// "JDWP Transport Listener: dt_socket"
  /// 	java.lang.Thread.State: RUNNABLE
  ///
  /// "Signal Dispatcher"
  /// 	java.lang.Thread.State: RUNNABLE
  ///
  /// "Finalizer"
  /// 	java.lang.Thread.State: WAITING
  /// 		at java.lang.Object.wait(Native Method)
  /// 		at java.lang.ref.ReferenceQueue.remove(ReferenceQueue.java:135)
  /// 		at java.lang.ref.ReferenceQueue.remove(ReferenceQueue.java:151)
  /// 		at java.lang.ref.Finalizer$FinalizerThread.run(Finalizer.java:189)
  ///
  /// "Reference Handler"
  /// 	java.lang.Thread.State: WAITING
  /// 		at java.lang.Object.wait(Native Method)
  /// 		at java.lang.Object.wait(Object.java:503)
  /// 		at java.lang.ref.Reference$ReferenceHandler.run(Reference.java:133)
  ///
  /// "main"
  /// 	java.lang.Thread.State: RUNNABLE
  /// 		at sun.management.ThreadImpl.dumpThreads0(Native Method)
  /// 		at sun.management.ThreadImpl.dumpAllThreads(ThreadImpl.java:446)
  /// 		at org.assertj.core.internal.Failures.threadDumpDescription(Failures.java:193)
  /// 		at org.assertj.core.internal.Failures.printThreadDumpIfNeeded(Failures.java:141)
  /// 		at org.assertj.core.internal.Failures.failure(Failures.java:91)
  /// 		at org.assertj.core.internal.Objects.assertEqual(Objects.java:314)
  /// 		at org.assertj.core.api.AbstractAssert.isEqualTo(AbstractAssert.java:198)
  /// 		at org.assertj.examples.ThreadDumpOnErrorExample.main(ThreadDumpOnErrorExample.java:28)
  /// ```
  ///
  /// @return this assertion object.
  SELF withThreadDumpOnError();

  /**
   * Use the given {@link Representation} to describe/represent values in AssertJ error messages.
   * <p>
   * The usual way to introduce a new {@link Representation} is to extend {@link StandardRepresentation}
   * and override any existing {@code toStringOf} methods that don't suit you. For example you can control
   * {@link Date} formatting by overriding {@link StandardRepresentation#toStringOf(Date)}).
   * <p>
   * You can also control other types format by overriding {@link StandardRepresentation#toStringOf(Object)})
   * calling your formatting method first and then fall back to the default representation by calling {@code super.toStringOf(Object)}.
   * <p>
   * Example :
   * <pre><code class='java'> private class Example {}
   *
   * private class CustomRepresentation extends StandardRepresentation {
   *
   *   // override needed to hook specific formatting
   *   {@literal @}Override
   *   public String toStringOf(Object o) {
   *     if (o instanceof Example) return "Example";
   *     // fall back to default formatting
   *     return super.toStringOf(o);
   *   }
   *
   *   // change String representation
   *   {@literal @}Override
   *   protected String toStringOf(String s) {
   *     return "$" + s + "$";
   *   }
   * }
   *
   * // next assertion fails with error : "expected:&lt;[null]&gt; but was:&lt;[Example]&gt;"
   * Example example = new Example();
   * assertThat(example).withRepresentation(new CustomRepresentation())
   *                    .isNull(); // example is not null !
   *
   * // next assertion fails ...
   * assertThat("foo").withRepresentation(new CustomRepresentation())
   *                  .startsWith("bar");
   * // ... with error :
   * Expecting:
   *  &lt;$foo$&gt;
   * to start with:
   *  &lt;$bar$&gt;</code></pre>
   *
   * @param representation Describe/represent values in AssertJ error messages.
   * @return this assertion object.
   */
  SELF withRepresentation(Representation representation);

  /// Verifies that the actual object has the same hashCode as the given object.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat(42L).hasSameHashCodeAs(42L);
  /// assertThat("The Force").hasSameHashCodeAs("The Force");
  /// assertThat(new Jedi("Yoda", "Blue")).hasSameHashCodeAs(new Jedi("Yoda", "Blue"));
  ///
  /// // assertions fail
  /// assertThat(42L).hasSameHashCodeAs(2501L);
  /// assertThat(null).hasSameHashCodeAs("The Force");
  /// assertThat("The Force").hasSameHashCodeAs("Awakens");
  /// ```
  ///
  /// @param other the object to check hashCode against.
  /// @return this assertion object.
  /// @throws AssertionError if the actual object is null.
  /// @throws NullPointerException if the other object is null.
  /// @throws AssertionError if the actual object has not the same hashCode as the given object.
  /// @since 2.9.0
  SELF hasSameHashCodeAs(Object other);

  /// Verifies that the actual object does not have the same hashCode as the given object.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat(42L).doesNotHaveSameHashCodeAs(2501L);
  /// assertThat("The Force").doesNotHaveSameHashCodeAs("Awakens");
  ///
  /// // assertions fail
  /// assertThat(42L).doesNotHaveSameHashCodeAs(42L);
  /// assertThat("The Force").doesNotHaveSameHashCodeAs("The Force");
  /// assertThat(new Jedi("Yoda", "Blue")).doesNotHaveSameHashCodeAs(new Jedi("Yoda", "Blue"));
  /// ```
  ///
  /// @param other the object to check hashCode against.
  /// @return this assertion object.
  /// @throws AssertionError if the actual object is null.
  /// @throws NullPointerException if the other object is null.
  /// @throws AssertionError if the actual object has the same hashCode as the given object.
  /// @since 3.19.0
  SELF doesNotHaveSameHashCodeAs(Object other);
}
