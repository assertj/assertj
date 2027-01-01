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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.error.OptionalShouldBeEmpty.shouldBeEmpty;
import static org.assertj.core.error.OptionalShouldBePresent.shouldBePresent;
import static org.assertj.core.error.OptionalShouldContain.shouldContain;
import static org.assertj.core.error.OptionalShouldContain.shouldContainSame;
import static org.assertj.core.error.OptionalShouldContainInstanceOf.shouldContainInstanceOf;
import static org.assertj.core.error.ShouldMatch.shouldMatch;
import static org.assertj.core.error.ShouldNotContainValue.shouldNotContainValue;
import static org.assertj.core.util.Preconditions.checkArgument;

import java.util.Comparator;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import org.assertj.core.annotation.Beta;
import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.recursive.assertion.RecursiveAssertionConfiguration;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.assertj.core.internal.ComparatorBasedComparisonStrategy;
import org.assertj.core.internal.ComparisonStrategy;
import org.assertj.core.internal.Failures;
import org.assertj.core.internal.FieldByFieldComparator;
import org.assertj.core.internal.StandardComparisonStrategy;
import org.assertj.core.presentation.PredicateDescription;

/// [Optional] assertions.
///
/// @param <SELF> the "self" type of this assertion class.
/// @param <VALUE> type of the value contained in the [Optional].
///
/// @author Jean-Christophe Gay
/// @author Nicolai Parlog
/// @author Grzegorz Piwowarek
/// @author JongJun Kim
public abstract class AbstractOptionalAssert<SELF extends AbstractOptionalAssert<SELF, VALUE>, VALUE> extends
    AbstractAssert<SELF, Optional<VALUE>> {

  private ComparisonStrategy optionalValueComparisonStrategy;

  /// Creates a new [Optional] assertion.
  ///
  /// @param actual the actual optional to verify
  /// @param selfType the type of the concrete assertion
  @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
  protected AbstractOptionalAssert(Optional<VALUE> actual, Class<?> selfType) {
    super(actual, selfType);
    this.optionalValueComparisonStrategy = StandardComparisonStrategy.instance();
  }

  /// Verifies that there is a value present in the actual [Optional].
  ///
  /// Assertion succeeds:
  /// ```java
  /// assertThat(Optional.of("something")).isPresent();
  /// ```
  ///
  /// Assertion fails:
  /// ```java
  /// assertThat(Optional.empty()).isPresent();
  /// ```
  ///
  /// @return this assertion object.
  public SELF isPresent() {
    assertValueIsPresent();
    return myself;
  }

  /// Verifies that there is a value present in the actual [Optional], it's an alias of [#isPresent()].
  ///
  /// Assertion succeeds:
  /// ```java
  /// assertThat(Optional.of("something")).isNotEmpty();
  /// ```
  ///
  /// Assertion fails:
  /// ```java
  /// assertThat(Optional.empty()).isNotEmpty();
  /// ```
  ///
  /// @return this assertion object.
  public SELF isNotEmpty() {
    return isPresent();
  }

  /// Verifies that the actual [Optional] is empty.
  ///
  /// Assertion succeeds:
  /// ```java
  /// assertThat(Optional.empty()).isEmpty();
  /// ```
  ///
  /// Assertion fails:
  /// ```java
  /// assertThat(Optional.of("something")).isEmpty();
  /// ```
  ///
  /// @return this assertion object.
  public SELF isEmpty() {
    isNotNull();
    if (actual.isPresent()) throwAssertionError(shouldBeEmpty(actual));
    return myself;
  }

  /// Verifies that the actual [Optional] is empty (alias of [#isEmpty()]).
  ///
  /// Assertion succeeds:
  /// ```java
  /// assertThat(Optional.empty()).isNotPresent();
  /// ```
  ///
  /// Assertion fails:
  /// ```java
  /// assertThat(Optional.of("something")).isNotPresent();
  /// ```
  ///
  /// @return this assertion object.
  public SELF isNotPresent() {
    return isEmpty();
  }

  /// Verifies that the actual [Optional] contains the given value (alias of [#hasValue(Object)]).
  ///
  /// Assertion succeeds:
  /// ```java
  /// assertThat(Optional.of("something")).contains("something");
  /// assertThat(Optional.of(10)).contains(10);
  /// ```
  ///
  /// Assertion fails:
  /// ```java
  /// assertThat(Optional.of("something")).contains("something else");
  /// assertThat(Optional.of(20)).contains(10);
  /// ```
  ///
  /// @param expectedValue the expected value inside the [Optional].
  /// @return this assertion object.
  @SuppressWarnings("OptionalGetWithoutIsPresent")
  public SELF contains(VALUE expectedValue) {
    isNotNull();
    checkNotNull(expectedValue);
    if (!actual.isPresent()) throwAssertionError(shouldContain(expectedValue));
    if (!optionalValueComparisonStrategy.areEqual(actual.get(), expectedValue))
      throw Failures.instance().failure(info, shouldContain(actual, expectedValue), actual.get(), expectedValue);
    return myself;
  }

  /// Verifies that the actual [Optional] contains a value and gives this value to the given
  /// [Consumer] for further assertions. Should be used as a way of deeper asserting on the
  /// containing object, as further requirement(s) for the value.
  ///
  /// Assertions succeeds:
  /// ```java
  /// // one requirement
  /// assertThat(Optional.of(10)).hasValueSatisfying(i -> {
  ///   assertThat(i).isGreaterThan(9);
  /// });
  ///
  /// // multiple requirements
  /// assertThat(Optional.of(someString)).hasValueSatisfying(s -> {
  ///   assertThat(s).isEqualTo("something");
  ///   assertThat(s).startsWith("some");
  ///   assertThat(s).endsWith("thing");
  /// });
  /// ```
  ///
  /// Assertions will fail :
  /// ```java
  /// assertThat(Optional.of("something")).hasValueSatisfying(s -> {
  ///   assertThat(s).isEqualTo("something else");
  /// });
  ///
  /// // fail because optional is empty, there is no value to perform assertion on
  /// assertThat(Optional.empty()).hasValueSatisfying(o -> {});
  /// ```
  ///
  /// @param requirement to further assert on the object contained inside the [Optional].
  /// @return this assertion object.
  @SuppressWarnings("OptionalGetWithoutIsPresent")
  public SELF hasValueSatisfying(Consumer<VALUE> requirement) {
    assertValueIsPresent();
    requirement.accept(actual.get());
    return myself;
  }

  /// Verifies that the actual [Optional] contains a value which satisfies the given [Condition].
  ///
  /// Examples:
  /// ```java
  /// Condition<TolkienCharacter> isAnElf = new Condition<>(character -> character.getRace() == ELF, "an elf");
  ///
  /// TolkienCharacter legolas = new TolkienCharacter("Legolas", 1000, ELF);
  /// TolkienCharacter frodo = new TolkienCharacter("Frodo", 33, HOBBIT);
  ///
  /// // assertion succeeds
  /// assertThat(Optional.of(legolas)).hasValueSatisfying(isAnElf);
  ///
  /// // assertion fails
  /// assertThat(Optional.of(frodo)).hasValueSatisfying(isAnElf);
  /// ```
  ///
  /// @param condition the given condition.
  /// @return this assertion object.
  /// @throws AssertionError if the actual [Optional] is null or empty.
  /// @throws NullPointerException if the given condition is `null`.
  /// @throws AssertionError if the actual value does not satisfy the given condition.
  /// @since 3.6.0
  @SuppressWarnings("OptionalGetWithoutIsPresent")
  public SELF hasValueSatisfying(Condition<? super VALUE> condition) {
    assertValueIsPresent();
    conditions.assertIs(info, actual.get(), condition);
    return myself;
  }

  /// Verifies that the actual [Optional] contains the given value (alias of [#contains(Object)]).
  ///
  /// Assertion succeeds:
  /// ```java
  /// assertThat(Optional.of("something")).hasValue("something");
  /// assertThat(Optional.of(10)).contains(10);
  /// ```
  ///
  /// Assertion fails:
  /// ```java
  /// assertThat(Optional.of("something")).hasValue("something else");
  /// assertThat(Optional.of(20)).contains(10);
  /// ```
  ///
  /// @param expectedValue the expected value inside the [Optional].
  /// @return this assertion object.
  public SELF hasValue(VALUE expectedValue) {
    return contains(expectedValue);
  }

  /// Verifies that the actual [Optional] does not contain the given value.
  ///
  /// Assertion succeeds:
  /// ```java
  /// assertThat(Optional.of("something")).doesNotHaveValue("something else");
  /// ```
  ///
  /// Assertion fails:
  /// ```java
  /// assertThat(Optional.of("something")).doesNotHaveValue("something");
  /// ```
  ///
  /// @param expectedValue the expected value inside the [Optional].
  /// @return this assertion object.
  /// @throws NullPointerException if the given value is `null`; use [#isNotPresent()] or [#isNotEmpty()] instead.
  /// @since 3.28.0
  public SELF doesNotHaveValue(VALUE expectedValue) {
    isNotNull();
    if (actual.isPresent() && optionalValueComparisonStrategy.areEqual(actual.get(), expectedValue)) {
      throw Failures.instance().failure(info, shouldNotContainValue(actual.get(), expectedValue));
    }
    return myself;
  }

  /// Verifies that the actual [Optional] contains a value that is an instance of the argument.
  ///
  /// Assertions succeeds:
  ///
  /// ```java
  /// assertThat(Optional.of("something")).containsInstanceOf(String.class)
  ///                                     .containsInstanceOf(Object.class);
  ///
  /// assertThat(Optional.of(10)).containsInstanceOf(Integer.class);
  /// ```
  ///
  /// Assertion fails:
  ///
  /// ```java
  /// assertThat(Optional.of("something")).containsInstanceOf(Integer.class);
  /// ```
  ///
  /// @param clazz the expected class of the value inside the [Optional].
  /// @return this assertion object.
  @SuppressWarnings("OptionalGetWithoutIsPresent")
  public SELF containsInstanceOf(Class<?> clazz) {
    assertValueIsPresent();
    if (!clazz.isInstance(actual.get())) throwAssertionError(shouldContainInstanceOf(actual, clazz));
    return myself;
  }

  ///
  /// Verifies that the value in the actual [Optional] matches the given predicate.
  ///
  /// ```java
  /// // assertion succeeds
  /// assertThat(Optional.of("something")).hasValueMatching(s -> s.startsWith("some"));
  ///
  /// // assertions fail:
  /// assertThat(Optional.of("something")).hasValueMatching(s -> s.startsWith("else"));
  /// assertThat(Optional.empty()).hasValueMatching(s -> true);
  /// ```
  ///
  /// @param predicate the predicate to match.
  /// @return this assertion object.
  /// @since 3.28.0
  public SELF hasValueMatching(Predicate<? super VALUE> predicate) {
    return hasValueMatching(predicate, PredicateDescription.GIVEN);
  }

  ///
  /// Verifies that the value in the actual [Optional] matches the given predicate.
  ///
  /// ```java
  /// // assertion succeeds
  /// assertThat(Optional.of("something")).hasValueMatching(s -> s.startsWith("some"), "starts with 'some'");
  ///
  /// // assertions fail:
  /// assertThat(Optional.of("something")).hasValueMatching(s -> s.startsWith("else"), "starts with 'else'");
  /// assertThat(Optional.empty()).hasValueMatching(s -> true, "any");
  /// ```
  ///
  /// @param predicate the predicate to match.
  /// @param description the description of the predicate.
  /// @return this assertion object.
  /// @since 3.28.0
  public SELF hasValueMatching(Predicate<? super VALUE> predicate, String description) {
    return hasValueMatching(predicate, new PredicateDescription(description));
  }

  @SuppressWarnings("OptionalGetWithoutIsPresent")
  private SELF hasValueMatching(Predicate<? super VALUE> predicate, PredicateDescription description) {
    assertValueIsPresent();
    if (!predicate.test(actual.get())) {
      throwAssertionError(shouldMatch(actual.get(), predicate, description));
    }
    return myself;
  }

  /// Use field/property by field/property comparison (including inherited fields/properties) instead of relying on
  /// actual type A `equals` method to compare the [Optional] value's object for incoming assertion
  /// checks. Private fields are included but this can be disabled using [Assertions#setAllowExtractingPrivateFields(boolean)].
  ///
  /// This can be handy if `equals` method of the [Optional] value's object to compare does not suit
  /// you. Note that the comparison is **not** recursive, if one of the fields/properties is an Object, it will be
  /// compared to the other field/property using its `equals` method.
  ///
  /// Example:
  ///
  /// ```java
  /// TolkienCharacter frodo = new TolkienCharacter("Frodo", 33, HOBBIT);
  /// TolkienCharacter frodoClone = new TolkienCharacter("Frodo", 33, HOBBIT);
  ///
  /// // Fail if equals has not been overridden in TolkienCharacter as equals default implementation only compares references
  /// assertThat(Optional.of(frodo)).contains(frodoClone);
  ///
  /// // frodo and frodoClone are equals when doing a field by field comparison.
  /// assertThat(Optional.of(frodo)).usingFieldByFieldValueComparator().contains(frodoClone);
  /// ```
  /// The recursive alternative is:
  ///
  /// ```java
  /// assertThat(Optional.of(frodo)).get().usingRecursiveComparison()
  ///                               .isEqualTo(frodoClone);
  /// ```
  ///
  /// @return `this` assertion object.
  /// @deprecated This method is deprecated because it performs a **shallow** field by field comparison, i.e. elements are compared
  ///             field by field but the fields are compared with equals, use [#get()] chained with
  ///             [AbstractObjectAssert#usingRecursiveComparison()] instead.
  @Deprecated
  @CheckReturnValue
  public SELF usingFieldByFieldValueComparator() {
    return usingValueComparator(new FieldByFieldComparator());
  }

  /// Use given custom comparator instead of relying on actual type A `equals` method to compare the
  /// [Optional] value's object for incoming assertion checks.
  ///
  /// Custom comparator is bound to assertion instance, meaning that if a new assertion is created, it will use default
  /// comparison strategy.
  ///
  /// Examples :
  ///
  /// ```java
  /// TolkienCharacter frodo = new TolkienCharacter("Frodo", 33, HOBBIT);
  /// TolkienCharacter frodoClone = new TolkienCharacter("Frodo", 33, HOBBIT);
  ///
  /// // Fail if equals has not been overridden in TolkienCharacter as equals default implementation only compares references
  /// assertThat(Optional.of(frodo)).contains(frodoClone);
  ///
  /// // frodo and frodoClone are equals when doing a field by field comparison.
  /// assertThat(Optional.of(frodo)).usingValueComparator(new FieldByFieldComparator()).contains(frodoClone);
  /// ```
  ///
  /// @param customComparator the comparator to use for incoming assertion checks.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given comparator is `null`.
  @CheckReturnValue
  public SELF usingValueComparator(Comparator<? super VALUE> customComparator) {
    optionalValueComparisonStrategy = new ComparatorBasedComparisonStrategy(customComparator);
    return myself;
  }

  /// Revert to standard comparison for incoming assertion [Optional] value checks.
  ///
  /// This method should be used to disable a custom comparison strategy set by calling
  /// [#usingValueComparator(Comparator)].
  ///
  /// @return `this` assertion object.
  @CheckReturnValue
  public SELF usingDefaultValueComparator() {
    // fall back to default strategy to compare actual with other objects.
    optionalValueComparisonStrategy = StandardComparisonStrategy.instance();
    return myself;
  }

  /// Verifies that the actual [Optional] contains the instance given as an argument (i.e. it must be the
  /// same instance).
  ///
  /// Assertion succeeds:
  ///
  /// ```java
  /// String someString = "something";
  /// assertThat(Optional.of(someString)).containsSame(someString);
  ///
  /// // Java will create the same 'Integer' instance when boxing small ints
  /// assertThat(Optional.of(10)).containsSame(10);
  /// ```
  ///
  /// Assertion fails:
  ///
  /// ```java
  /// // not even equal:
  /// assertThat(Optional.of("something")).containsSame("something else");
  /// assertThat(Optional.of(20)).containsSame(10);
  ///
  /// // equal but not the same:
  /// assertThat(Optional.of(new String("something"))).containsSame(new String("something"));
  /// assertThat(Optional.of(new Integer(10))).containsSame(new Integer(10));
  /// ```
  ///
  /// @param expectedValue the expected value inside the [Optional].
  /// @return this assertion object.
  @SuppressWarnings("OptionalGetWithoutIsPresent")
  public SELF containsSame(VALUE expectedValue) {
    isNotNull();
    checkNotNull(expectedValue);
    if (!actual.isPresent()) throwAssertionError(shouldContain(expectedValue));
    if (actual.get() != expectedValue) throwAssertionError(shouldContainSame(actual, expectedValue));
    return myself;
  }

  /// Call [flatMap][Optional#flatMap(Function)] on the `Optional` under test, assertions chained afterwards are
  /// performed on the `Optional` resulting from the flatMap call.
  ///
  /// Examples:
  /// ```java
  /// Function<String, Optional<String>> UPPER_CASE_OPTIONAL_STRING = s -> s == null ? Optional.empty()
  ///     : Optional.of(s.toUpperCase());
  ///
  /// // assertions succeed
  /// assertThat(Optional.of("something")).contains("something")
  ///                                     .flatMap(UPPER_CASE_OPTIONAL_STRING)
  ///                                     .contains("SOMETHING");
  ///
  /// assertThat(Optional.<String> empty()).flatMap(UPPER_CASE_OPTIONAL_STRING)
  ///                                      .isEmpty();
  ///
  /// assertThat(Optional.<String> ofNullable(null)).flatMap(UPPER_CASE_OPTIONAL_STRING)
  ///                                               .isEmpty();
  ///
  /// // assertion fails
  /// assertThat(Optional.of("something")).flatMap(UPPER_CASE_OPTIONAL_STRING)
  ///                                     .contains("something");
  /// ```
  ///
  /// @param <U> the type wrapped in the [Optional] after the [flatMap][Optional#flatMap(Function)] operation.
  /// @param mapper the [Function] to use in the [flatMap][Optional#flatMap(Function)] operation.
  /// @return a new [AbstractOptionalAssert] for assertions chaining on the flatMap of the Optional.
  /// @throws AssertionError if the actual [Optional] is null.
  /// @since 3.6.0
  @CheckReturnValue
  public <U> AbstractOptionalAssert<?, U> flatMap(Function<? super VALUE, Optional<U>> mapper) {
    isNotNull();
    return assertThat(actual.flatMap(mapper));
  }

  /// Call [map][Optional#map(Function)] on the `Optional` under test, assertions chained afterwards are performed on the
  /// `Optional` resulting from the map call.
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed
  /// assertThat(Optional.<String> empty()).map(String::length)
  ///                                      .isEmpty();
  ///
  /// assertThat(Optional.of("42")).contains("42")
  ///                              .map(String::length)
  ///                              .contains(2);
  ///
  /// // assertion fails
  /// assertThat(Optional.of("42")).map(String::length)
  ///                              .contains(3);
  /// ```
  ///
  /// **Mappers returning a wildcard-parameterized type**
  ///
  /// Since Java 26, a mapper returning a type with wildcards, such as `Class<?>`, makes the inferred `U` a captured type
  /// that rejects the expected value. Specifying `U` explicitly avoids the issue, see also
  /// [AbstractIterableAssert#extracting(Function)]:
  ///
  /// ```java
  /// assertThat(Optional.of("text")).<Class<?>> map(Object::getClass).contains(String.class);
  /// ```
  ///
  /// @param <U> the type wrapped in the [Optional] after the [map][Optional#map(Function)] operation.
  /// @param mapper the [Function] to use in the [map][Optional#map(Function)] operation.
  /// @return a new [AbstractOptionalAssert] for assertions chaining on the map of the Optional.
  /// @throws AssertionError if the actual [Optional] is null.
  /// @since 3.6.0
  @CheckReturnValue
  public <U> AbstractOptionalAssert<?, U> map(Function<? super VALUE, ? extends U> mapper) {
    isNotNull();
    return assertThat(actual.map(mapper));
  }

  /// Verifies that the actual [Optional] is not `null` and not empty and returns an Object assertion
  /// that allows chaining (object) assertions on the optional value.
  ///
  /// Note that it is only possible to return Object assertions after calling this method due to java generics
  /// limitations.
  ///
  /// Example:
  /// ```java
  /// TolkienCharacter frodo = new TolkienCharacter("Frodo", 33, HOBBIT);
  /// TolkienCharacter sam = new TolkienCharacter("Sam", 38, null);
  ///
  /// // assertion succeeds since all frodo's fields are set
  /// assertThat(Optional.of(frodo)).get().hasNoNullFieldsOrProperties();
  ///
  /// // assertion does not succeed because sam does not have its race set
  /// assertThat(Optional.of(sam)).get().hasNoNullFieldsOrProperties();
  /// ```
  ///
  /// @return a new [AbstractObjectAssert] for assertions chaining on the value of the Optional.
  /// @throws AssertionError if the actual [Optional] is null.
  /// @throws AssertionError if the actual [Optional] is empty.
  /// @see #get(InstanceOfAssertFactory)
  /// @since 3.9.0
  @CheckReturnValue
  public AbstractObjectAssert<?, VALUE> get() {
    return internalGet();
  }

  /// Verifies that the actual [Optional] is not `null` and not empty and returns an new assertion instance
  /// to chain assertions on the optional value.
  ///
  /// The `assertFactory` parameter allows to specify an [InstanceOfAssertFactory], which is used to get the
  /// assertions narrowed to the factory type.
  ///
  /// Wrapping the given [InstanceOfAssertFactory] with [Assertions#as(InstanceOfAssertFactory)] makes the
  /// assertion more readable.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds
  /// assertThat(Optional.of("frodo")).get(as(InstanceOfAssertFactories.STRING)).startsWith("fro");
  ///
  /// // assertion does not succeed because frodo is not an Integer
  /// assertThat(Optional.of("frodo")).get(as(InstanceOfAssertFactories.INTEGER)).isZero();
  /// ```
  ///
  /// @param <ASSERT> the type of the resulting `Assert`
  /// @param assertFactory the factory which verifies the type and creates the new `Assert`
  /// @return a new narrowed [Assert] instance for assertions chaining on the value of the Optional
  /// @throws NullPointerException if the given factory is `null`
  /// @throws AssertionError if the actual [Optional] is null
  /// @throws AssertionError if the actual [Optional] is empty
  /// @since 3.14.0
  @CheckReturnValue
  public <ASSERT extends AbstractAssert<?, ?>> ASSERT get(InstanceOfAssertFactory<?, ASSERT> assertFactory) {
    return internalGet().asInstanceOf(assertFactory);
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
  /// Person sheldon = new Person("Sheldon Cooper", true);
  ///
  /// Optional<Doctor> doctor = Optional.of(drSheldon);
  /// Optional<Person> person = Optional.of(sheldon);
  ///
  /// // assertion succeeds as both maps contains equivalent items.
  /// assertThat(doctor).usingRecursiveComparison()
  ///                   .isEqualTo(person);
  ///
  /// // assertion fails because leonard names are different.
  /// drSheldon.setName("Sheldon Kooper");
  /// assertThat(doctor).usingRecursiveComparison()
  ///                   .isEqualTo(person);
  /// ```
  /// See [RecursiveComparisonAssert#isEqualTo(Object)] for recursive comparison details.
  ///
  /// The default recursive comparison behavior is [configured][RecursiveComparisonConfiguration] as follows:
  ///
  /// - different types of contained values can be compared by default as in the example, this can be turned off by calling
  ///   [withStrictTypeChecking][RecursiveComparisonAssert#withStrictTypeChecking()].
  /// - overridden equals methods are ignored by default except for Java types; use
  ///   [RecursiveComparisonAssert#usingOverriddenEquals()] to enable them
  /// - the following types are compared with these comparators:
  ///   - `java.lang.Double`: `DoubleComparator` with precision of 1.0E-15
  ///   - `java.lang.Float`: `FloatComparator` with precision of 1.0E-6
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
  /// the [Predicate] applied to them (including primitive fields), no fields are excluded, but:
  ///
  /// - The recursion does not enter into Java Class Library types (java.\*, javax.\*)
  /// - The [Predicate] is applied to [Iterable] and array elements (but not the iterable/array itself)
  /// - The [Predicate] is applied to [java.util.Map] values but not the map itself or its keys
  /// - The [Predicate] is applied to [Optional] and primitive optional values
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
  ///
  /// Author pramodSadalage = new Author("Pramod Sadalage", "p.sadalage@recursive.test");
  /// Author martinFowler = new Author("Martin Fowler", "m.fowler@recursive.test");
  /// Author kentBeck = new Author("Kent Beck", "k.beck@recursive.test");
  ///
  /// Book noSqlDistilled = new Book("NoSql Distilled", new Author[] { pramodSadalage, martinFowler });
  /// pramodSadalage.books.add(noSqlDistilled);
  /// martinFowler.books.add(noSqlDistilled);
  ///
  /// Book refactoring = new Book("Refactoring", new Author[] { martinFowler, kentBeck });
  /// martinFowler.books.add(refactoring);
  /// kentBeck.books.add(refactoring);
  ///
  /// // assertion succeeds
  /// assertThat(Optional.of(pramodSadalage)).usingRecursiveAssertion()
  ///                                        .allFieldsSatisfy(field -> field != null);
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

  @SuppressWarnings("OptionalGetWithoutIsPresent")
  private AbstractObjectAssert<?, VALUE> internalGet() {
    isPresent();
    return assertThat(actual.get()).withAssertionState(myself);
  }

  private void checkNotNull(Object expectedValue) {
    checkArgument(expectedValue != null, "The expected value should not be <null>.");
  }

  private void assertValueIsPresent() {
    isNotNull();
    if (!actual.isPresent()) throwAssertionError(shouldBePresent(actual));
  }

}
