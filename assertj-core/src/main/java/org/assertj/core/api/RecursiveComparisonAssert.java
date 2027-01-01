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

import static org.assertj.core.error.ShouldBeEqualByComparingFieldByFieldRecursively.shouldBeEqualByComparingFieldByFieldRecursively;
import static org.assertj.core.error.ShouldNotBeEqualComparingFieldByFieldRecursively.shouldNotBeEqualComparingFieldByFieldRecursively;

import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.function.BiPredicate;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.recursive.comparison.ComparisonDifference;
import org.assertj.core.api.recursive.comparison.RecursiveComparator;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonDifferenceCalculator;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonIntrospectionStrategy;
import org.assertj.core.internal.TypeComparators;

public class RecursiveComparisonAssert<SELF extends RecursiveComparisonAssert<SELF>> extends AbstractAssert<SELF, Object> {

  private final RecursiveComparisonConfiguration recursiveComparisonConfiguration;
  private final RecursiveComparisonDifferenceCalculator recursiveComparisonDifferenceCalculator;

  public RecursiveComparisonAssert(Object actual, RecursiveComparisonConfiguration recursiveComparisonConfiguration) {
    super(actual, RecursiveComparisonAssert.class);
    this.recursiveComparisonConfiguration = recursiveComparisonConfiguration;
    this.recursiveComparisonDifferenceCalculator = new RecursiveComparisonDifferenceCalculator();
  }

  /// Asserts that the object under test (actual) is equal to the given object when compared field by field recursively,
  /// including inherited fields. On failure, reports the differences and the effective
  /// [RecursiveComparisonConfiguration].
  ///
  /// This is typically useful when actual's `equals` was not overridden.
  ///
  /// The comparison is **not symmetrical** since it is **limited to actual's fields**, the algorithm gather all actual's fields
  /// and then compare them to the corresponding expected's fields.
  ///
  /// It is then possible for the expected object to have more fields than actual which is handy when comparing a base
  /// type to a subtype.
  /// The default introspection strategy discovers fields on the actual object. For each field it resolves the value using
  /// a getter first, then the field, and finally a matching map key when applicable. Bare-name property methods can be
  /// enabled with [Assertions#setExtractBareNamePropertyMethods(boolean)]. Use
  /// [#withIntrospectionStrategy(RecursiveComparisonIntrospectionStrategy)] to customize discovery and value
  /// resolution.
  /// **Strict/lenient recursive comparison**
  ///
  /// By default, the objects to compare can be of different types but must have the same properties/fields. For example if object
  /// under test has a `work` field of type `Address`,
  /// the expected object to compare the object under test to must also have one, but it can of a different type like `AddressDto`.
  ///
  /// It is possible to enforce strict type checking by calling [#withStrictTypeChecking()] and make the comparison
  /// fail whenever the compared objects or their fields are not compatible.
  ///
  /// Compatible means that the expected object/field types are the same or a subtype of actual/field types, for example
  /// if actual is an `Animal` and expected a `Dog`, they will be compared field by field in strict type
  /// checking mode.
  /// **Ignoring null fields in the recursive comparison**
  ///
  /// When an object is partially populated, it can still be interesting to see if its populated values are correct against a fully
  /// populated object.
  ///
  /// Call [#ignoringActualNullFields()] to ignore actual null fields, or [#ignoringExpectedNullFields()] to
  /// ignore expected null fields. [#ignoringActualEmptyOptionalFields()] ignores empty actual optionals, including
  /// primitive optionals; it does not ignore empty expected optionals. Fields can also be excluded by
  /// [name][#ignoringFields(String...)], [pattern][#ignoringFieldsMatchingRegexes(String...)] or
  /// [type][#ignoringFieldsOfTypes(Class...)].
  ///
  /// **Recursive comparison use of overridden `equals` methods**
  ///
  /// By default, fields are compared recursively even when their classes override `equals`. Java types are compared
  /// using their equals methods. Call [#usingOverriddenEquals()] before the assertion to use overridden equals
  /// methods for other types as well. After enabling them, [#ignoringOverriddenEqualsForTypes(Class...)],
  /// [#ignoringOverriddenEqualsForFields(String...)] and
  /// [#ignoringOverriddenEqualsForFieldsMatchingRegexes(String...)] can restore recursive comparison for specific
  /// types or fields; [#ignoringAllOverriddenEquals()] restores the default.
  ///
  /// **Recursive comparison and cycles**
  ///
  /// The recursive comparison handles cycles.
  ///
  /// **Comparator used in the recursive comparison**
  ///
  /// By default `floats` are compared with a precision of 1.0E-6 and `doubles` with 1.0E-15.
  ///
  /// You can specify a custom comparator or equals BiPredicate per (nested) fields or type with the methods below (but
  /// before calling `isEqualTo` otherwise this has no effect!):
  ///
  /// - [#withEqualsForType(BiPredicate, Class)] for a given type
  /// - [#withEqualsForFields(BiPredicate, String...)] for one or multiple fields
  /// - [#withComparatorForType(Comparator, Class)] for a given type
  /// - [#withComparatorForFields(Comparator, String...)] for one or multiple fields
  ///
  /// Note that field comparators always take precedence over type comparators. Failure messages can likewise be
  /// customized by [field][#withErrorMessageForFields(String, String...)] or
  /// [type][#withErrorMessageForType(String, Class)]; field messages take precedence.
  ///
  /// **Example**
  ///
  /// Here is a basic example with a default [RecursiveComparisonConfiguration], you can find other examples for each of the
  /// methods changing the recursive comparison behavior
  /// like [#ignoringFields(String...)].
  ///
  /// ```java
  /// class Person {
  ///   String name;
  ///   double height;
  ///   Home home = new Home();
  /// }
  ///
  /// class Home {
  ///   Address address = new Address();
  ///   Date ownedSince;
  /// }
  ///
  /// class Address {
  ///   int number;
  ///   String street;
  /// }
  ///
  /// Person sherlock = new Person("Sherlock", 1.80);
  /// sherlock.home.ownedSince = new Date(123);
  /// sherlock.home.address.street = "Baker Street";
  /// sherlock.home.address.number = 221;
  ///
  /// Person sherlock2 = new Person("Sherlock", 1.80);
  /// sherlock2.home.ownedSince = new Date(123);
  /// sherlock2.home.address.street = "Baker Street";
  /// sherlock2.home.address.number = 221;
  ///
  /// // assertion succeeds as the data of both objects are the same.
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .isEqualTo(sherlock2);
  /// ```
  ///
  /// @param expected the object to compare `actual` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual object is `null`.
  /// @throws AssertionError if the actual and the given objects are not deeply equal property/field by property/field.
  /// @throws org.assertj.core.util.introspection.IntrospectionError if one property/field to compare cannot be found.
  @Override
  public SELF isEqualTo(Object expected) {
    // deals with both actual and expected being null
    if (actual == expected) return myself;
    if (expected == null) {
      // for the assertion to pass, actual must be null, but this is not the case since actual != expected
      objects.assertNull(info, actual);
    }
    // at this point expected is not null, which means actual must not be null for the assertion to pass
    objects.assertNotNull(info, actual);
    // at this point, both actual and expected are not null, we can compare them recursively!
    List<ComparisonDifference> differences = determineDifferencesWith(expected);
    if (!differences.isEmpty()) throw objects.getFailures().failure(info, shouldBeEqualByComparingFieldByFieldRecursively(actual,
                                                                                                                          expected,
                                                                                                                          differences,
                                                                                                                          recursiveComparisonConfiguration,
                                                                                                                          info.representation()));
    return myself;
  }

  /// Asserts that actual object is not equal to the given object based on a recursive property/field by property/field
  /// comparison (including inherited ones).
  ///
  /// This is typically useful when actual's `equals` was not overridden.
  ///
  /// The comparison is **not symmetrical** since it is **limited to actual's fields**, the algorithm gather all
  /// actual's fields and then compare them to the corresponding expected's fields.
  /// It is then possible for the expected object to have more fields than actual which is handy when comparing
  /// a base type to a subtype.
  ///
  /// This method is based on [#isEqualTo(Object)], you can check out more usages in that method.
  ///
  /// Example
  /// ```java
  /// // equals not overridden in TolkienCharacter
  /// TolkienCharacter frodo = new TolkienCharacter("Frodo", 33, HOBBIT);
  /// TolkienCharacter frodoClone = new TolkienCharacter("Frodo", 33, HOBBIT);
  /// TolkienCharacter youngFrodo = new TolkienCharacter("Frodo", 22, HOBBIT);
  ///
  /// // Pass as equals compares object references
  /// assertThat(frodo).isNotEqualTo(frodoClone);
  ///
  /// // Fail as frodo and frodoClone are equals when doing a field by field comparison.
  /// assertThat(frodo).usingRecursiveComparison()
  ///                  .isNotEqualTo(frodoClone);
  ///
  /// // Pass as one the age fields differ between frodo and youngFrodo.
  /// assertThat(frodo).usingRecursiveComparison()
  ///                  .isNotEqualTo(youngFrodo);
  /// ```
  ///
  /// @param other the object to compare `actual` to.
  /// @return `this` assertions object
  /// @throws AssertionError if the actual object and the given objects are both `null`.
  /// @throws AssertionError if the actual and the given objects are equals property/field by property/field
  ///           recursively.
  /// @see #isEqualTo(Object)
  /// @since 3.17.0
  @Override
  public SELF isNotEqualTo(Object other) {
    if (actual == other) throw objects.getFailures().failure(info, shouldNotBeEqualComparingFieldByFieldRecursively(actual, other,
                                                                                                                    recursiveComparisonConfiguration,
                                                                                                                    info.representation()));
    if (other != null && actual != null) {
      List<ComparisonDifference> differences = determineDifferencesWith(other);
      if (differences.isEmpty())
        throw objects.getFailures().failure(info, shouldNotBeEqualComparingFieldByFieldRecursively(actual, other,
                                                                                                   recursiveComparisonConfiguration,
                                                                                                   info.representation()));
    }
    // either actual or other was null (but not both) or there were no differences
    return myself;
  }

  /// Verifies that the actual value is present in the given array of values, comparing values with the recursive
  /// comparison.
  ///
  /// This assertion always fails if the given array of values is empty.
  ///
  /// **Example**
  ///
  /// ```java
  /// class Person {
  ///   String name;
  ///   double height;
  ///   Home home = new Home();
  /// }
  ///
  /// class Home {
  ///   Address address = new Address();
  ///   Date ownedSince;
  /// }
  ///
  /// class Address {
  ///   int number;
  ///   String street;
  /// }
  ///
  /// Person sherlock = new Person("Sherlock", 1.80);
  /// sherlock.home.ownedSince = new Date(123);
  /// sherlock.home.address.street = "Baker Street";
  /// sherlock.home.address.number = 221;
  ///
  /// Person sherlock2 = new Person("Sherlock", 1.80);
  /// sherlock2.home.ownedSince = new Date(123);
  /// sherlock2.home.address.street = "Baker Street";
  /// sherlock2.home.address.number = 221;
  ///
  /// Person moriarty = new Person("Moriarty", 1.80);
  /// moriarty.home.ownedSince = new Date(123);
  /// moriarty.home.address.street = "Butcher Street";
  /// moriarty.home.address.number = 221;
  ///
  /// // assertion succeeds as sherlock and sherlock2 data are the same.
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .isIn(sherlock2, moriarty);
  /// ```
  ///
  /// @param values the given array to search the actual value in.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given array is `null`.
  /// @throws AssertionError if the actual value is not present in the given array.
  @Override
  public SELF isIn(Object... values) {
    usingRecursiveComparator();
    return super.isIn(values);
  }

  /// Verifies that the actual value is present in the given iterable, comparing values with the recursive comparison.
  ///
  /// This assertion always fails if the given iterable is
  /// empty. **Example**
  ///
  /// ```java
  /// class Person {
  ///   String name;
  ///   double height;
  ///   Home home = new Home();
  /// }
  ///
  /// class Home {
  ///   Address address = new Address();
  ///   Date ownedSince;
  /// }
  ///
  /// class Address {
  ///   int number;
  ///   String street;
  /// }
  ///
  /// Person sherlock = new Person("Sherlock", 1.80);
  /// sherlock.home.ownedSince = new Date(123);
  /// sherlock.home.address.street = "Baker Street";
  /// sherlock.home.address.number = 221;
  ///
  /// Person sherlock2 = new Person("Sherlock", 1.80);
  /// sherlock2.home.ownedSince = new Date(123);
  /// sherlock2.home.address.street = "Baker Street";
  /// sherlock2.home.address.number = 221;
  ///
  /// Person moriarty = new Person("Moriarty", 1.80);
  /// moriarty.home.ownedSince = new Date(123);
  /// moriarty.home.address.street = "Butcher Street";
  /// moriarty.home.address.number = 221;
  ///
  /// // assertion succeeds as sherlock and sherlock2 data are the same.
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .isIn(Arrays.asList(sherlock2, moriarty));
  /// ```
  ///
  /// @param values the given iterable to search the actual value in.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given iterable is `null`.
  /// @throws AssertionError if the actual value is not present in the given iterable.
  @Override
  public SELF isIn(Iterable<?> values) {
    usingRecursiveComparator();
    return super.isIn(values);
  }

  /// Verifies that the actual value is not present in the given array of values, comparing values with the recursive
  /// comparison.
  ///
  /// This assertion always succeeds if the given array of values is empty.
  ///
  /// **Example**
  ///
  /// ```java
  /// class Person {
  ///   String name;
  ///   double height;
  ///   Home home = new Home();
  /// }
  ///
  /// class Home {
  ///   Address address = new Address();
  ///   Date ownedSince;
  /// }
  ///
  /// class Address {
  ///   int number;
  ///   String street;
  /// }
  ///
  /// Person sherlock = new Person("Sherlock", 1.80);
  /// sherlock.home.ownedSince = new Date(123);
  /// sherlock.home.address.street = "Baker Street";
  /// sherlock.home.address.number = 221;
  ///
  /// Person watson = new Person("Watson", 1.70);
  /// watson.home.ownedSince = new Date(123);
  /// watson.home.address.street = "Baker Street";
  /// watson.home.address.number = 221;
  ///
  /// Person moriarty = new Person("Moriarty", 1.80);
  /// moriarty.home.ownedSince = new Date(123);
  /// moriarty.home.address.street = "Butcher Street";
  /// moriarty.home.address.number = 221;
  ///
  /// // assertion succeeds as sherlock data is different from watson and moriarty
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .isNotIn(watson, moriarty);
  /// ```
  ///
  /// @param values the given array to search the actual value in.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given array is `null`.
  /// @throws AssertionError if the actual value is present in the given array.
  @Override
  public SELF isNotIn(Object... values) {
    usingRecursiveComparator();
    return super.isNotIn(values);
  }

  /// Verifies that the actual value is not present in the given iterable, comparing values with the recursive
  /// comparison.
  ///
  /// This assertion always succeeds if the given iterable is empty.
  ///
  /// **Example**
  ///
  /// ```java
  /// class Person {
  ///   String name;
  ///   double height;
  ///   Home home = new Home();
  /// }
  ///
  /// class Home {
  ///   Address address = new Address();
  ///   Date ownedSince;
  /// }
  ///
  /// class Address {
  ///   int number;
  ///   String street;
  /// }
  ///
  /// Person sherlock = new Person("Sherlock", 1.80);
  /// sherlock.home.ownedSince = new Date(123);
  /// sherlock.home.address.street = "Baker Street";
  /// sherlock.home.address.number = 221;
  ///
  /// Person watson = new Person("Watson", 1.70);
  /// watson.home.ownedSince = new Date(123);
  /// watson.home.address.street = "Baker Street";
  /// watson.home.address.number = 221;
  ///
  /// Person moriarty = new Person("Moriarty", 1.80);
  /// moriarty.home.ownedSince = new Date(123);
  /// moriarty.home.address.street = "Butcher Street";
  /// moriarty.home.address.number = 221;
  ///
  /// // assertion succeeds as sherlock data is different from watson and moriarty
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .isNotIn(Arrays.asList(watson, moriarty));
  /// ```
  ///
  /// @param values the given iterable to search the actual value in.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given iterable is `null`.
  /// @throws AssertionError if the actual value is present in the given iterable.
  @Override
  public SELF isNotIn(Iterable<?> values) {
    usingRecursiveComparator();
    return super.isNotIn(values);
  }

  /// use a comparator performing a recursive comparison with the current recursiveComparisonConfiguration.
  private void usingRecursiveComparator() {
    RecursiveComparator recursiveComparator = new RecursiveComparator(recursiveComparisonConfiguration);
    usingComparator(recursiveComparator, recursiveComparator.getDescription());
  }

  /// Makes the recursive comparison to only compare given actual fields and their subfields (no other fields will be
  /// compared).
  ///
  /// Specifying a field will make all its subfields to be compared, for example specifying `person` will lead to
  /// compare `person.name`, `person.address` and all other Person fields.
  /// On the other hand if you specify `person.name`, `person` won't be compared but `person.name` will be.
  ///
  /// The fields are specified by name, not by value, for example you can specify `person.name` but not `"Jack"`
  /// as `"Jack"` is not a field value.
  ///
  /// `comparingOnlyFields` can be combined with ignoring fields methods to restrict further the fields actually
  /// compared, the resulting compared fields = {specified compared fields} `-` {specified ignored fields}.
  /// For example if the specified compared fields = {"foo", "bar", "baz"}
  /// and the ignored fields = {"bar"} then only {"foo", "baz"} fields will be compared.
  ///
  /// Usage example:
  /// ```java
  /// class Person {
  ///   String name;
  ///   double height;
  ///   Home home = new Home();
  /// }
  ///
  /// class Home {
  ///   Address address = new Address();
  /// }
  ///
  /// class Address {
  ///   int number;
  ///   String street;
  /// }
  ///
  /// Person sherlock = new Person("Sherlock", 1.80);
  /// sherlock.home.address.street = "Baker Street";
  /// sherlock.home.address.number = 221;
  ///
  /// Person moriarty = new Person("Moriarty", 1.80);
  /// moriarty.home.address.street = "Butcher Street";
  /// moriarty.home.address.number = 221;
  ///
  /// // assertion succeeds as name and home.address.street fields are not compared.
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .comparingOnlyFields("height", "home.address.number")
  ///                     .isEqualTo(moriarty);
  ///
  /// // assertion fails as home.address.street fields differ.
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .comparingOnlyFields("height", "home")
  ///                     .isEqualTo(moriarty);
  /// ```
  ///
  /// @param fieldNamesToCompare the fields of the object under test to compare in the comparison.
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  public SELF comparingOnlyFields(String... fieldNamesToCompare) {
    recursiveComparisonConfiguration.compareOnlyFields(fieldNamesToCompare);
    return myself;
  }

  /// Makes the recursive comparison to only compare given actual fields of the specified types and their subfields (no
  /// other fields will be compared).
  ///
  /// Specifying a compared type will make any fields of this type and its subfields to be compared, for example
  /// specifying the `Person` type will lead to compare `Person.name`, `Person.address` and all other `Person` fields.
  /// In case actual's field is null, expected's field type will be checked to match one of the given types (we assume
  /// actual and expected fields have the same type).
  ///
  /// `comparingOnlyFieldsOfTypes` can be combined with [#comparingOnlyFields(String...)] to compare fields of the given
  /// types **or** names (union of both sets of fields).
  ///
  /// `comparingOnlyFieldsOfTypes` can be also combined with ignoring fields to restrict further the fields actually
  /// compared, the resulting compared fields = {specified compared fields of types} `-` {specified ignored fields}.
  /// For example, we specify the following compared types: `{String.class, Integer.class, Double.class}`, and the
  /// object to compare has fields `String foo`, `Integer baz` and `Double bar`, if we ignore the {"bar"} field with
  /// [RecursiveComparisonAssert#ignoringFields(String...)] the comparison will only report differences on `{foo, baz}`
  /// fields.
  ///
  /// Usage example:
  /// ```java
  /// class Person {
  ///   String name;
  ///   double height;
  ///   Home home = new Home();
  /// }
  ///
  /// class Home {
  ///   Address address = new Address();
  /// }
  ///
  /// class Address {
  ///   int number;
  ///   String street;
  /// }
  ///
  /// Person sherlock = new Person("Sherlock", 1.80);
  /// sherlock.home.address.street = "Baker Street";
  /// sherlock.home.address.number = 221;
  ///
  /// Person moriarty = new Person("Moriarty", 1.80);
  /// moriarty.home.address.street = "Butcher Street";
  /// moriarty.home.address.number = 221;
  ///
  /// // assertion succeeds as it only compared fields height and home.address.number since their types match compared types
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .comparingOnlyFieldsOfTypes(Integer.class, Double.class)
  ///                     .isEqualTo(moriarty);
  ///
  /// // assertion fails as home.address.street fields differ (Home fields and its subfields were compared)
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .comparingOnlyFieldsOfTypes(Home.class)
  ///                     .isEqualTo(moriarty);
  /// ```
  ///
  /// Note that the recursive comparison checks whether the fields actually exist and throws an
  /// [IllegalArgumentException] if some of them don't, this is done to catch typos.
  ///
  /// @param typesToCompare the types to compare in the recursive comparison.
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  public SELF comparingOnlyFieldsOfTypes(Class<?>... typesToCompare) {
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(typesToCompare);
    return myself;
  }

  /// Makes the recursive comparison to ignore all **actual null fields** (but note that the expected object null fields
  /// are used in the comparison).
  ///
  /// Example:
  /// ```java
  /// class Person {
  ///   String name;
  ///   double height;
  ///   Home home = new Home();
  /// }
  ///
  /// class Home {
  ///   Address address = new Address();
  /// }
  ///
  /// class Address {
  ///   int number;
  ///   String street;
  /// }
  ///
  /// Person noName = new Person(null, 1.80);
  /// noName.home.address.street = null;
  /// noName.home.address.number = 221;
  ///
  /// Person sherlock = new Person("Sherlock", 1.80);
  /// sherlock.home.address.street = "Baker Street";
  /// sherlock.home.address.number = 221;
  ///
  /// // assertion succeeds as name and home.address.street fields are ignored in the comparison
  /// assertThat(noName).usingRecursiveComparison()
  ///                   .ignoringActualNullFields()
  ///                   .isEqualTo(sherlock);
  ///
  /// // assertion fails as name and home.address.street fields are populated for sherlock but not for noName.
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .ignoringActualNullFields()
  ///                     .isEqualTo(noName);
  /// ```
  ///
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  @CheckReturnValue
  public SELF ignoringActualNullFields() {
    recursiveComparisonConfiguration.setIgnoreAllActualNullFields(true);
    return myself;
  }

  /// Makes the recursive comparison to ignore all **actual empty optional fields** (including [Optional],
  /// [java.util.OptionalInt], [java.util.OptionalLong] and [java.util.OptionalDouble]), note that the expected object
  /// empty optional fields are not ignored, this only applies to actual's fields.
  ///
  /// Example:
  /// ```java
  /// class Person {
  ///   String name;
  ///   OptionalInt age;
  ///   OptionalLong id;
  ///   OptionalDouble height;
  ///   Home home = new Home();
  /// }
  ///
  /// class Home {
  ///   String address;
  ///   Optional<String> phone;
  /// }
  ///
  /// Person homerWithoutDetails = new Person("Homer Simpson");
  /// homerWithoutDetails.home.address.street = "Evergreen Terrace";
  /// homerWithoutDetails.home.address.number = 742;
  /// homerWithoutDetails.home.phone = Optional.empty();
  /// homerWithoutDetails.age = OptionalInt.empty();
  /// homerWithoutDetails.id = OptionalLong.empty();
  /// homerWithoutDetails.height = OptionalDouble.empty();
  ///
  /// Person homerWithDetails = new Person("Homer Simpson");
  /// homerWithDetails.home.address.street = "Evergreen Terrace";
  /// homerWithDetails.home.address.number = 742;
  /// homerWithDetails.home.phone = Optional.of("(939) 555-0113");
  /// homerWithDetails.age = OptionalInt.of(39);
  /// homerWithDetails.id = OptionalLong.of(123456);
  /// homerWithDetails.height = OptionalDouble.of(1.83);
  ///
  /// // assertion succeeds as phone is ignored in the comparison
  /// assertThat(homerWithoutDetails).usingRecursiveComparison()
  ///                                .ignoringActualEmptyOptionalFields()
  ///                                .isEqualTo(homerWithDetails);
  ///
  /// // assertion fails as phone, age, id and height are not ignored and are populated for homerWithDetails but not for
  /// // homerWithoutDetails.
  /// assertThat(homerWithDetails).usingRecursiveComparison()
  ///                             .ignoringActualEmptyOptionalFields()
  ///                             .isEqualTo(homerWithoutDetails);
  /// ```
  ///
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  @CheckReturnValue
  public SELF ignoringActualEmptyOptionalFields() {
    recursiveComparisonConfiguration.setIgnoreAllActualEmptyOptionalFields(true);
    return myself;
  }

  /// Makes the recursive comparison to ignore all **expected null fields**.
  ///
  /// Example:
  /// ```java
  /// class Person {
  ///   String name;
  ///   double height;
  ///   Home home = new Home();
  /// }
  ///
  /// class Home {
  ///   Address address = new Address();
  /// }
  ///
  /// class Address {
  ///   int number;
  ///   String street;
  /// }
  ///
  /// Person sherlock = new Person("Sherlock", 1.80);
  /// sherlock.home.address.street = "Baker Street";
  /// sherlock.home.address.number = 221;
  ///
  /// Person noName = new Person(null, 1.80);
  /// noName.home.address.street = null;
  /// noName.home.address.number = 221;
  ///
  /// // assertion succeeds as name and home.address.street fields are ignored in the comparison
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .ignoringExpectedNullFields()
  ///                     .isEqualTo(noName);
  ///
  /// // assertion fails as name and home.address.street fields are populated for sherlock but not for noName.
  /// assertThat(noName).usingRecursiveComparison()
  ///                   .ignoringExpectedNullFields()
  ///                   .isEqualTo(sherlock);
  /// ```
  ///
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  @CheckReturnValue
  public SELF ignoringExpectedNullFields() {
    recursiveComparisonConfiguration.setIgnoreAllExpectedNullFields(true);
    return myself;
  }

  /// Makes the recursive comparison to ignore the given object under test fields. Nested fields can be specified like
  /// this: `home.address.street`.
  ///
  /// The given fieldNamesToIgnore are matched against field names, not field values.
  ///
  /// Example:
  /// ```java
  /// class Person {
  ///   String name;
  ///   double height;
  ///   Home home = new Home();
  /// }
  ///
  /// class Home {
  ///   Address address = new Address();
  /// }
  ///
  /// class Address {
  ///   int number;
  ///   String street;
  /// }
  ///
  /// Person sherlock = new Person("Sherlock", 1.80);
  /// sherlock.home.address.street = "Baker Street";
  /// sherlock.home.address.number = 221;
  ///
  /// Person noName = new Person(null, 1.80);
  /// noName.home.address.street = null;
  /// noName.home.address.number = 221;
  ///
  /// // assertion succeeds as name and home.address.street fields are ignored in the comparison
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .ignoringFields("name", "home.address.street")
  ///                     .isEqualTo(noName);
  ///
  /// // assertion fails as home.address.street fields differ and is not ignored.
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .ignoringFields("name")
  ///                     .isEqualTo(noName);
  /// ```
  ///
  /// @param fieldNamesToIgnore the field names of the object under test to ignore in the comparison.
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  @CheckReturnValue
  public SELF ignoringFields(String... fieldNamesToIgnore) {
    recursiveComparisonConfiguration.ignoreFields(fieldNamesToIgnore);
    return myself;
  }

  /// Makes the recursive comparison to ignore the object under test fields whose name matches the given regexes.
  ///
  /// Nested fields can be specified by using dots like this: `home\.address\.street` (`\` is used to escape
  /// dots since they have a special meaning in regexes).
  ///
  /// Example:
  /// ```java
  /// class Person {
  ///   String name;
  ///   double height;
  ///   Home home = new Home();
  /// }
  ///
  /// class Home {
  ///   Address address = new Address();
  /// }
  ///
  /// class Address {
  ///   int number;
  ///   String street;
  /// }
  ///
  /// Person sherlock = new Person("Sherlock", 1.80);
  /// sherlock.home.address.street = "Baker Street";
  /// sherlock.home.address.number = 221;
  ///
  /// Person noName = new Person(null, 1.80);
  /// noName.home.address.street = "Butcher Street";
  /// noName.home.address.number = 222;
  ///
  /// // assertion succeeds as name and all home fields are ignored in the comparison
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .ignoringFieldsMatchingRegexes("n.me", "home.*")
  ///                     .isEqualTo(noName);
  ///
  /// // although home fields are ignored, assertion fails as name fields differ.
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .ignoringFieldsMatchingRegexes("home.*")
  ///                     .isEqualTo(noName);
  /// ```
  ///
  /// @param regexes regexes used to ignore fields in the comparison.
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  @CheckReturnValue
  public SELF ignoringFieldsMatchingRegexes(String... regexes) {
    recursiveComparisonConfiguration.ignoreFieldsMatchingRegexes(regexes);
    return myself;
  }

  /// Makes the recursive comparison to ignore the object under test fields of the given types.
  ///
  /// The fields are ignored if their types **exactly match one of the ignored types**, for example,
  /// if a field is a subtype of an ignored type it is not ignored.
  ///
  /// If `strictTypeChecking` mode is disabled then null fields are ignored since their types cannot be known.
  ///
  /// If `strictTypeChecking` mode is enabled and a field of the object under test is null, the recursive
  /// comparison evaluates the corresponding expected field's type.
  ///
  /// Example:
  /// ```java
  /// class Person {
  ///   String name;
  ///   double height;
  ///   Home home = new Home();
  /// }
  ///
  /// class Home {
  ///   Address address = new Address();
  /// }
  ///
  /// class Address {
  ///   int number;
  ///   String street;
  /// }
  ///
  /// Person sherlock = new Person("Sherlock", 1.80);
  /// sherlock.home.address.street = "Baker Street";
  /// sherlock.home.address.number = 221;
  ///
  /// Person sherlock2 = new Person("Sherlock", 1.90);
  /// sherlock2.home.address.street = "Butcher Street";
  /// sherlock2.home.address.number = 221;
  ///
  /// // assertion succeeds as we ignore Address and height
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .ignoringFieldsOfTypes(double.class, Address.class)
  ///                     .isEqualTo(sherlock2);
  ///
  /// // now this assertion fails as expected since the home.address.street fields and height differ
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .isEqualTo(sherlock2);
  /// ```
  ///
  /// @param typesToIgnore the types we want to ignore in the object under test fields.
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  public RecursiveComparisonAssert<?> ignoringFieldsOfTypes(Class<?>... typesToIgnore) {
    recursiveComparisonConfiguration.ignoreFieldsOfTypes(typesToIgnore);
    return myself;
  }

  /// Makes the recursive comparison to ignore the fields of the object under test having types matching one of the
  /// given regexes. The fields are ignored if their types **exactly match one of the regexes**, if a field is a subtype
  /// of a matched type it is not ignored.
  ///
  /// One use case of this method is to ignore types that can't be introspected.
  ///
  /// If `strictTypeChecking` mode is enabled and a field of the object under test is null, the recursive comparison
  /// evaluates the corresponding expected field's type (if not null), if it is disabled then the field is evaluated as
  /// usual (i.e. it is not ignored).
  ///
  /// **Warning**: primitive types are not directly supported because under the hood they are converted to their
  /// corresponding wrapping types, for example `int` to `java.lang.Integer`. The preferred way to ignore
  /// primitive types is to use [#ignoringFieldsOfTypes(Class\[\])].
  /// Another way is to ignore the wrapping type, for example ignoring `java.lang.Integer` ignores both
  /// `java.lang.Integer` and `int` fields.
  ///
  /// Example:
  /// ```java
  /// class Person {
  ///   String name;
  ///   double height;
  ///   Home home = new Home();
  /// }
  ///
  /// class Home {
  ///   Address address = new Address();
  /// }
  ///
  /// class Address {
  ///   int number;
  ///   String street;
  /// }
  ///
  /// Person sherlock = new Person("Sherlock", 1.80);
  /// sherlock.home.address.street = "Baker Street";
  /// sherlock.home.address.number = 221;
  ///
  /// Person cherlock = new Person("Cherlock", 1.80);
  /// cherlock.home.address.street = "Butcher Street";
  /// cherlock.home.address.number = 221;
  ///
  /// // assertion succeeds as we ignore Address and height
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .ignoringFieldsOfTypes(".*Address", "java\\.util\\.String")
  ///                     .isEqualTo(cherlock);
  ///
  /// // now this assertion fails as expected since the home.address.street fields and name differ
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .isEqualTo(cherlock);
  /// ```
  ///
  /// @param regexes regexes specifying the types to ignore.
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  public RecursiveComparisonAssert<?> ignoringFieldsOfTypesMatchingRegexes(String... regexes) {
    recursiveComparisonConfiguration.ignoreFieldsOfTypesMatchingRegexes(regexes);
    return myself;
  }

  /**
   * This method instructs the recursive comparison to compare recursively all fields including the one whose type have overridden equals,
   * <b>except fields with java types</b> (at some point we need to compare something!).
   * <p>
   * Since 3.17.0 this is the default behavior for recursive comparisons, to revert to the previous behavior call {@link #usingOverriddenEquals()}.
   * <p>
   * Example:
   * <pre><code class='java'> class Person {
   *   String name;
   *   double height;
   *   Home home = new Home();
   * }
   *
   * class Home {
   *   Address address = new Address();
   * }
   *
   * class Address {
   *   int number;
   *   String street;
   *
   *   // only compares number, ouch!
   *   {@literal @}Override
   *   public boolean equals(final Object other) {
   *     if (!(other instanceof Address)) return false;
   *     Address castOther = (Address) other;
   *     return Objects.equals(number, castOther.number);
   *   }
   * }
   *
   * Person sherlock = new Person("Sherlock", 1.80);
   * sherlock.home.address.street = "Baker Street";
   * sherlock.home.address.number = 221;
   *
   * Person sherlock2 = new Person("Sherlock", 1.80);
   * sherlock2.home.address.street = "Butcher Street";
   * sherlock2.home.address.number = 221;
   *
   * // Assertion succeeds because:
   * // - overridden equals are used
   * // - Address has overridden equals and does not compare street fields.
   * assertThat(sherlock).usingRecursiveComparison()
   *                     .usingOverriddenEquals()
   *                     .isEqualTo(sherlock2);
   *
   * // To avoid using Address overridden equals, don't call usingOverriddenEquals() or call ignoringAllOverriddenEquals()
   * // (calling ignoringAllOverriddenEquals() is actually not required as this is the default behavior).
   * // This assertion fails as it will compare home.address.street fields which differ
   * assertThat(sherlock).usingRecursiveComparison()
   *                      //.ignoringAllOverriddenEquals() // not needed as this is the default
   *                     .isEqualTo(sherlock2);</code></pre>
   *
   * @return this {@link RecursiveComparisonAssert} to chain other methods.
   */
  public SELF ignoringAllOverriddenEquals() {
    recursiveComparisonConfiguration.ignoreAllOverriddenEquals();
    return myself;
  }

  /**
   * By default, the recursive comparison compare recursively all fields including the ones whose type have overridden equals
   * <b>except fields with java types</b> (at some point we need to compare something!).
   * <p>
   * This method instructs the recursive comparison to use overridden equals.
   * <p>
   * Example:
   * <pre><code class='java'> class Person {
   *   String name;
   *   double height;
   *   Home home = new Home();
   * }
   *
   * class Home {
   *   Address address = new Address();
   * }
   *
   * class Address {
   *   int number;
   *   String street;
   *
   *   // only compares number!
   *   {@literal @}Override
   *   public boolean equals(final Object other) {
   *     if (!(other instanceof Address)) return false;
   *     Address castOther = (Address) other;
   *     return Objects.equals(number, castOther.number);
   *   }
   * }
   *
   * Person sherlock = new Person("Sherlock", 1.80);
   * sherlock.home.address.street = "Baker Street";
   * sherlock.home.address.number = 221;
   *
   * Person sherlock2 = new Person("Sherlock", 1.80);
   * sherlock2.home.address.street = "Butcher Street";
   * sherlock2.home.address.number = 221;
   *
   * // assertion succeeds because Address equals does not compare street fields.
   * assertThat(sherlock).usingRecursiveComparison()
   *                     .usingOverriddenEquals()
   *                     .isEqualTo(sherlock2);
   *
   * // Assertion fails because:
   * // - Address equals is not used.
   * // - street fields are compared and differ.
   * assertThat(sherlock).usingRecursiveComparison()
   *                     .isEqualTo(sherlock2);</code></pre>
   *
   * @return this {@link RecursiveComparisonAssert} to chain other methods.
   * @since 3.17.0
   */
  public SELF usingOverriddenEquals() {
    recursiveComparisonConfiguration.useOverriddenEquals();
    return myself;
  }

  /**
   * In case you have instructed the recursive to use overridden {@code equals} with {@link #usingOverriddenEquals()},
   * this method allows ignoring overridden {@code equals} for the given fields (it adds them to the already registered ones).
   * <p>
   * Since 3.17.0 all overridden {@code equals} so this method is only relevant if you have called {@link #usingOverriddenEquals()} before.
   * <p>
   * Nested fields can be specified by using dots like this: {@code home.address.street}
   * <p>
   * Example:
   * <pre><code class='java'> class Person {
   *   String name;
   *   double height;
   *   Home home = new Home();
   * }
   *
   * class Home {
   *   Address address = new Address();
   * }
   *
   * class Address {
   *   int number;
   *   String street;
   *
   *   // only compares number
   *   {@literal @}Override
   *   public boolean equals(final Object other) {
   *     if (!(other instanceof Address)) return false;
   *     Address castOther = (Address) other;
   *     return Objects.equals(number, castOther.number);
   *   }
   * }
   *
   * Person sherlock = new Person("Sherlock", 1.80);
   * sherlock.home.address.street = "Baker Street";
   * sherlock.home.address.number = 221;
   *
   * Person sherlock2 = new Person("Sherlock", 1.80);
   * sherlock2.home.address.street = "Butcher Street";
   * sherlock2.home.address.number = 221;
   *
   * // Assertion succeeds because:
   * // - overridden equals are used
   * // - Address has overridden equals and does not compare street fields.
   * assertThat(sherlock).usingRecursiveComparison()
   *                     .usingOverriddenEquals()
   *                     .isEqualTo(sherlock2);
   *
   * // ignoringOverriddenEqualsForFields force a recursive comparison on the given field
   * // Assertion fails because:
   * // - Address equals is not used.
   * // - street fields are compared and differ.
   * assertThat(sherlock).usingRecursiveComparison()
   *                     .usingOverriddenEquals()
   *                     .ignoringOverriddenEqualsForFields("home.address")
   *                     .isEqualTo(sherlock2);</code></pre>
   *
   * @param fields the fields we want to force a recursive comparison on.
   * @return this {@link RecursiveComparisonAssert} to chain other methods.
   */
  @CheckReturnValue
  public SELF ignoringOverriddenEqualsForFields(String... fields) {
    recursiveComparisonConfiguration.ignoreOverriddenEqualsForFields(fields);
    return myself;
  }

  /**
   * By default, the recursive comparison uses overridden {@code equals} methods to compare fields,
   * this method allows forcing a recursive comparison for all fields of the given types (it adds them to the already registered ones).
   * <p>
   * Since 3.17.0 all overridden {@code equals} so this method is only relevant if you have called {@link #usingOverriddenEquals()} before.
   * <p>
   * Example:
   * <pre><code class='java'> class Person {
   *   String name;
   *   double height;
   *   Home home = new Home();
   * }
   *
   * class Home {
   *   Address address = new Address();
   * }
   *
   * class Address {
   *   int number;
   *   String street;
   *
   *   // only compares number, ouch!
   *   {@literal @}Override
   *   public boolean equals(final Object other) {
   *     if (!(other instanceof Address)) return false;
   *     Address castOther = (Address) other;
   *     return Objects.equals(number, castOther.number);
   *   }
   * }
   *
   * Person sherlock = new Person("Sherlock", 1.80);
   * sherlock.home.address.street = "Baker Street";
   * sherlock.home.address.number = 221;
   *
   * Person sherlock2 = new Person("Sherlock", 1.80);
   * sherlock2.home.address.street = "Butcher Street";
   * sherlock2.home.address.number = 221;
   *
   * // Assertion succeeds because:
   * // - overridden equals are used
   * // - Address has overridden equals and does not compare street fields.
   * assertThat(sherlock).usingRecursiveComparison()
   *                     .usingOverriddenEquals()
   *                     .isEqualTo(sherlock2);
   *
   * // ignoringOverriddenEqualsForTypes force a recursive comparison on the given types.
   * // Assertion fails because:
   * // - Address equals is not used.
   * // - street fields are compared and differ.
   * assertThat(sherlock).usingRecursiveComparison()
   *                     .usingOverriddenEquals()
   *                     .ignoringOverriddenEqualsForTypes(Address.class)
   *                     .isEqualTo(sherlock2);</code></pre>
   *
   * @param types the types we want to force a recursive comparison on.
   * @return this {@link RecursiveComparisonAssert} to chain other methods.
   */
  @CheckReturnValue
  public SELF ignoringOverriddenEqualsForTypes(Class<?>... types) {
    recursiveComparisonConfiguration.ignoreOverriddenEqualsForTypes(types);
    return myself;
  }

  /**
   * In case you have instructed the recursive comparison to use overridden {@code equals} with {@link #usingOverriddenEquals()},
   * this method allows forcing a recursive comparison for the fields matching the given regexes (it adds them to the already registered ones).
   * <p>
   * Since 3.17.0 all overridden {@code equals} so this method is only relevant if you have called {@link #usingOverriddenEquals()} before.
   * <p>
   * Nested fields can be specified by using dots like: {@code home\.address\.street} ({@code \} is used to escape
   * dots since they have a special meaning in regexes).
   * <p>
   * Example:
   * <pre><code class='java'> class Person {
   *   String name;
   *   double height;
   *   Home home = new Home();
   * }
   *
   * class Home {
   *   Address address = new Address();
   * }
   *
   * class Address {
   *   int number;
   *   String street;
   *
   *   // only compares number, ouch!
   *   {@literal @}Override
   *   public boolean equals(final Object other) {
   *     if (!(other instanceof Address)) return false;
   *     Address castOther = (Address) other;
   *     return Objects.equals(number, castOther.number);
   *   }
   * }
   *
   * Person sherlock = new Person("Sherlock", 1.80);
   * sherlock.home.address.street = "Baker Street";
   * sherlock.home.address.number = 221;
   *
   * Person sherlock2 = new Person("Sherlock", 1.80);
   * sherlock2.home.address.street = "Butcher Street";
   * sherlock2.home.address.number = 221;
   *
   * // assertion succeeds because overridden equals are used and thus street fields are mot compared
   * assertThat(sherlock).usingRecursiveComparison()
   *                     .usingOverriddenEquals()
   *                     .isEqualTo(sherlock2);
   *
   * // ignoringOverriddenEqualsForFields force a recursive comparison on the field matching the regex
   * // now this assertion fails as we expect since the home.address.street fields differ
   * assertThat(sherlock).usingRecursiveComparison()
   *                     .usingOverriddenEquals()
   *                     .ignoringOverriddenEqualsForFieldsMatchingRegexes("home.*")
   *                     .isEqualTo(sherlock2);</code></pre>
   *
   * @param regexes regexes used to specify the fields we want to force a recursive comparison on.
   * @return this {@link RecursiveComparisonAssert} to chain other methods.
   */
  @CheckReturnValue
  public SELF ignoringOverriddenEqualsForFieldsMatchingRegexes(String... regexes) {
    recursiveComparisonConfiguration.ignoreOverriddenEqualsForFieldsMatchingRegexes(regexes);
    return myself;
  }

  /// Makes the recursive comparison to ignore collection order in all fields in the object under test.
  ///
  /// **Important:** ignoring collection order has a high performance cost because each element of the actual collection
  /// must be compared to each element of the expected collection which is an O(n²) operation. For example with a
  /// collection of 100 elements, the number of comparisons is 100x100 = 10 000!
  ///
  /// Example:
  /// ```java
  /// class Person {
  ///   String name;
  ///   List<Person> friends = new ArrayList<>();
  /// }
  ///
  /// Person sherlock1 = new Person("Sherlock Holmes");
  /// sherlock1.friends.add(new Person("Dr. John Watson"));
  /// sherlock1.friends.add(new Person("Molly Hooper"));
  ///
  /// Person sherlock2 = new Person("Sherlock Holmes");
  /// sherlock2.friends.add(new Person("Molly Hooper"));
  /// sherlock2.friends.add(new Person("Dr. John Watson"));
  ///
  /// // assertion succeeds as all fields collection order is ignored in the comparison
  /// assertThat(sherlock1).usingRecursiveComparison()
  ///                      .ignoringCollectionOrder()
  ///                      .isEqualTo(sherlock2);
  ///
  /// // assertion fails as fields collection order is not ignored in the comparison
  /// assertThat(sherlock1).usingRecursiveComparison()
  ///                      .isEqualTo(sherlock2);
  /// ```
  ///
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  @CheckReturnValue
  public SELF ignoringCollectionOrder() {
    recursiveComparisonConfiguration.ignoreCollectionOrder(true);
    return myself;
  }

  /// Makes the recursive comparison to ignore collection order in the object under test specified fields. Nested fields
  /// can be specified like this: `home.address.street`.
  ///
  /// **Important:** ignoring collection order has a high performance cost because each element of the actual collection
  /// must be compared to each element of the expected collection which is a O(n²) operation. For example with a
  /// collection of 100 elements, the number of comparisons is 100x100 = 10 000!
  ///
  /// Example:
  /// ```java
  /// class Person {
  ///   String name;
  ///   List<Person> friends = new ArrayList<>();
  ///   List<Person> enemies = new ArrayList<>();
  /// }
  ///
  /// Person sherlock1 = new Person("Sherlock Holmes");
  /// sherlock1.friends.add(new Person("Dr. John Watson"));
  /// sherlock1.friends.add(new Person("Molly Hooper"));
  /// sherlock1.enemies.add(new Person("Jim Moriarty"));
  /// sherlock1.enemies.add(new Person("Irene Adler"));
  ///
  /// Person sherlock2 = new Person("Sherlock Holmes");
  /// sherlock2.friends.add(new Person("Molly Hooper"));
  /// sherlock2.friends.add(new Person("Dr. John Watson"));
  /// sherlock2.enemies.add(new Person("Irene Adler"));
  /// sherlock2.enemies.add(new Person("Jim Moriarty"));
  ///
  /// // assertion succeeds as friends and enemies fields collection order is ignored in the comparison
  /// assertThat(sherlock1).usingRecursiveComparison()
  ///                      .ignoringCollectionOrderInFields("friends", "enemies")
  ///                      .isEqualTo(sherlock2);
  ///
  /// // assertion fails as enemies field collection order differ and it is not ignored
  /// assertThat(sherlock1).usingRecursiveComparison()
  ///                      .ignoringCollectionOrderInFields("friends")
  ///                      .isEqualTo(sherlock2);
  /// ```
  ///
  /// @param fieldsToIgnoreCollectionOrder the fields of the object under test to ignore collection order in the
  ///          comparison.
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  @CheckReturnValue
  public SELF ignoringCollectionOrderInFields(String... fieldsToIgnoreCollectionOrder) {
    recursiveComparisonConfiguration.ignoreCollectionOrderInFields(fieldsToIgnoreCollectionOrder);
    return myself;
  }

  /// Makes the recursive comparison to ignore collection order in the object under test fields matching the specified
  /// regexes.
  ///
  /// Nested fields can be specified by using dots like this: `home\.address\.street` (`\` is used to escape
  /// dots since they have a special meaning in regexes).
  ///
  /// **Important:** ignoring collection order has a high performance cost because each element of the actual collection
  /// must be compared to each element of the expected collection which is a O(n²) operation. For example with a
  /// collection of 100 elements, the number of comparisons is 100x100 = 10 000!
  ///
  /// Example:
  /// ```java
  /// class Person {
  ///   String name;
  ///   List<Person> friends = new ArrayList<>();
  ///   List<Person> enemies = new ArrayList<>();
  /// }
  ///
  /// Person sherlock1 = new Person("Sherlock Holmes");
  /// sherlock1.friends.add(new Person("Dr. John Watson"));
  /// sherlock1.friends.add(new Person("Molly Hooper"));
  /// sherlock1.enemies.add(new Person("Jim Moriarty"));
  /// sherlock1.enemies.add(new Person("Irene Adler"));
  ///
  /// Person sherlock2 = new Person("Sherlock Holmes");
  /// sherlock2.friends.add(new Person("Molly Hooper"));
  /// sherlock2.friends.add(new Person("Dr. John Watson"));
  /// sherlock2.enemies.add(new Person("Irene Adler"));
  /// sherlock2.enemies.add(new Person("Jim Moriarty"));
  ///
  /// // assertion succeeds as friends and enemies fields collection order is ignored in the comparison
  /// assertThat(sherlock1).usingRecursiveComparison()
  ///                      .ignoringCollectionOrderInFieldsMatchingRegexes("friend.", "enemie.")
  ///                      .isEqualTo(sherlock2);
  ///
  /// // assertion fails as enemies field collection order differ and it is not ignored
  /// assertThat(sherlock1).usingRecursiveComparison()
  ///                      .ignoringCollectionOrderInFields("friend.")
  ///                      .isEqualTo(sherlock2);
  /// ```
  ///
  /// @param regexes regexes used to find the object under test fields to ignore collection order in the comparison.
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  @CheckReturnValue
  public SELF ignoringCollectionOrderInFieldsMatchingRegexes(String... regexes) {
    recursiveComparisonConfiguration.ignoreCollectionOrderInFieldsMatchingRegexes(regexes);
    return myself;
  }

  /// Makes the recursive comparison to check that actual's type is compatible with expected's type (and do the same for
  /// each field).
  /// Compatible means that the expected's type is the same or a subclass of actual's type.
  ///
  /// Examples:
  /// ```java
  /// class Person {
  ///   String name;
  ///   double height;
  ///   Person bestFriend;
  /// }
  ///
  /// Person sherlock = new Person("Sherlock", 1.80);
  /// sherlock.bestFriend = new Person("Watson", 1.70);
  ///
  /// Person sherlockClone = new Person("Sherlock", 1.80);
  /// sherlockClone.bestFriend = new Person("Watson", 1.70);
  ///
  /// // assertion succeeds as sherlock and sherlockClone have the same data and types
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .withStrictTypeChecking()
  ///                     .isEqualTo(sherlockClone);
  ///
  /// // Let's now define a data structure similar to Person
  ///
  /// public class PersonDTO {
  ///   String name;
  ///   double height;
  ///   PersonDTO bestFriend;
  /// }
  ///
  /// PersonDTO sherlockDto = new PersonDTO("Sherlock", 1.80);
  /// sherlockDto.bestFriend = new PersonDTO("Watson", 1.70);
  ///
  /// // assertion fails as Person and PersonDTO are not compatible even though they have the same data
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .withStrictTypeChecking()
  ///                     .isEqualTo(noName);
  ///
  /// // Let's define a subclass of Person
  ///
  /// public class Detective extends Person {
  ///   boolean busy;
  /// }
  ///
  /// Detective detectiveSherlock = new Detective("Sherlock", 1.80);
  /// detectiveSherlock.bestFriend = new Person("Watson", 1.70);
  /// detectiveSherlock.busy = true;
  ///
  /// // assertion succeeds as Detective inherits from Person and
  /// // only Person's fields are included into the comparison.
  /// assertThat(sherlock).usingRecursiveComparison()
  ///                     .withStrictTypeChecking()
  ///                     .isEqualTo(detectiveSherlock);
  /// ```
  ///
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  @CheckReturnValue
  public SELF withStrictTypeChecking() {
    recursiveComparisonConfiguration.strictTypeChecking(true);
    return myself;
  }

  /// Allows registering a [BiPredicate] to compare fields with the given locations.
  /// A typical usage is to compare double/float fields with a given precision.
  ///
  /// BiPredicates specified with this method have precedence over the ones registered with
  /// [#withEqualsForType(BiPredicate, Class)] or the comparators registered with
  /// [#withComparatorForType(Comparator, Class)].
  ///
  /// Note that registering a [BiPredicate] for a given field will override the previously registered one (if any).
  ///
  /// The field locations must be specified from the root object, for example if `Foo` has a `Bar` field which has an
  /// `id`, one can register to a comparator for Bar's `id` by calling:
  /// ```java
  /// withEqualsForFields(idBiPredicate, "foo.id", "foo.bar.id")
  /// ```
  ///
  /// Complete example:
  /// ```java
  /// public class TolkienCharacter {
  ///   String name;
  ///   double height;
  /// }
  ///
  /// TolkienCharacter frodo = new TolkienCharacter("Frodo", 1.2);
  /// TolkienCharacter tallerFrodo = new TolkienCharacter("Frodo", 1.3);
  /// TolkienCharacter reallyTallFrodo = new TolkienCharacter("Frodo", 1.9);
  ///
  /// BiPredicate<Double, Double> closeEnough = (d1, d2) -> Math.abs(d1 - d2) <= 0.5;
  ///
  /// // assertion succeeds
  /// assertThat(frodo).usingRecursiveComparison()
  ///                  .withEqualsForFields(closeEnough, "height")
  ///                  .isEqualTo(tallerFrodo);
  ///
  /// // assertion fails
  /// assertThat(frodo).usingRecursiveComparison()
  ///                  .withEqualsForFields(closeEnough, "height")
  ///                  .isEqualTo(reallyTallFrodo);
  /// ```
  ///
  /// @param equals the [BiPredicate] to use to compare the given fields
  /// @param fieldLocations the location from the root object of the fields the BiPredicate should be used for
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  /// @throws NullPointerException if the given BiPredicate is null.
  @CheckReturnValue
  public SELF withEqualsForFields(BiPredicate<?, ?> equals, String... fieldLocations) {
    recursiveComparisonConfiguration.registerEqualsForFields(equals, fieldLocations);
    return myself;
  }

  /// Allows registering a [BiPredicate] to compare fields whose location matches the given regexes.
  /// A typical usage is to compare double/float fields with a given precision.
  ///
  /// The fields are evaluated from the root object, for example if `Foo` has a `Bar` field and both have an `id` field,
  /// one can register a BiPredicate for Foo and Bar's `id` by calling:
  /// ```java
  /// withEqualsForFieldsMatchingRegexes(idBiPredicate, ".*id")
  /// ```
  /// or
  /// ```java
  /// withEqualsForFieldsMatchingRegexes(idBiPredicate, "foo.*id")
  /// ```
  ///
  /// BiPredicates registered with this method have precedence over the ones registered with
  /// [#withEqualsForType(BiPredicate, Class)] or the comparators registered with
  /// [#withComparatorForType(Comparator, Class)] but don't have precedence over the ones registered with exact location
  /// match: [#withEqualsForFields(BiPredicate, String...)] or [#withComparatorForFields(Comparator, String...)]
  ///
  /// If registered regexes for different [BiPredicate] match a given field, the latest registered regexes [BiPredicate]
  /// wins.
  ///
  /// Example:
  /// ```java
  /// class TolkienCharacter {
  ///   String name;
  ///   double height;
  ///   double weight;
  /// }
  ///
  /// TolkienCharacter frodo = new TolkienCharacter("Frodo", 1.2, 40);
  /// TolkienCharacter tallerFrodo = new TolkienCharacter("Frodo", 1.3, 40.5);
  /// TolkienCharacter hugeFrodo = new TolkienCharacter("Frodo", 1.9, 45);
  ///
  /// BiPredicate<Double, Double> closeEnough = (d1, d2) -> Math.abs(d1 - d2) <= 0.5;
  ///
  /// // assertion succeeds
  /// assertThat(frodo).usingRecursiveComparison()
  ///                  .withEqualsForFieldsMatchingRegexes(closeEnough, ".eight")
  ///                  .isEqualTo(tallerFrodo);
  ///
  /// // assertion fails
  /// assertThat(frodo).usingRecursiveComparison()
  ///                  .withEqualsForFieldsMatchingRegexes(closeEnough, ".eight")
  ///                  .isEqualTo(hugeFrodo);
  /// ```
  ///
  /// @param equals the [BiPredicate] to use to compare the fields matching the given regexes
  /// @param regexes the regexes from the root object of the field locations the BiPredicate should be used for
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  /// @throws NullPointerException if the given BiPredicate is null.
  /// @since 3.24.0
  public SELF withEqualsForFieldsMatchingRegexes(BiPredicate<?, ?> equals, String... regexes) {
    recursiveComparisonConfiguration.registerEqualsForFieldsMatchingRegexes(equals, regexes);
    return myself;
  }

  /// Allows registering a comparator to compare fields with the given locations.
  /// A typical usage is to compare double/float fields with a given precision.
  ///
  /// Comparators registered with this method have precedence over comparators registered with
  /// [#withComparatorForType(Comparator, Class)] or [BiPredicate] registered with
  /// [#withEqualsForType(BiPredicate, Class)].
  ///
  /// The field locations must be specified from the root object, for example if `Foo` has a `Bar` field which has an
  /// `id`, one can register to a comparator for Bar's `id` by calling:
  /// ```java
  /// withComparatorForFields(idComparator, "foo.id", "foo.bar.id")
  /// ```
  ///
  /// Note that registering a [Comparator] for a given field will override the previously registered
  /// BiPredicate/Comparator (if any).
  ///
  /// Complete example:
  /// ```java
  /// public class TolkienCharacter {
  ///   String name;
  ///   double height;
  /// }
  ///
  /// TolkienCharacter frodo = new TolkienCharacter("Frodo", 1.2);
  /// TolkienCharacter tallerFrodo = new TolkienCharacter("Frodo", 1.3);
  /// TolkienCharacter reallyTallFrodo = new TolkienCharacter("Frodo", 1.9);
  ///
  /// Comparator<Double> closeEnough = (d1, d2) -> Math.abs(d1 - d2) <= 0.5 ? 0 : 1;
  ///
  /// // assertion succeeds
  /// assertThat(frodo).usingRecursiveComparison()
  ///                  .withComparatorForFields(closeEnough, "height")
  ///                  .isEqualTo(tallerFrodo);
  ///
  /// // assertion fails
  /// assertThat(frodo).usingRecursiveComparison()
  ///                  .withComparatorForFields(closeEnough, "height")
  ///                  .isEqualTo(reallyTallFrodo);
  /// ```
  ///
  /// @param comparator the [Comparator][java.util.Comparator] to use to compare the given fields
  /// @param fieldLocations the location from the root object of the fields the comparator should be used for
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  /// @throws NullPointerException if the given comparator is null.
  @CheckReturnValue
  public SELF withComparatorForFields(Comparator<?> comparator, String... fieldLocations) {
    recursiveComparisonConfiguration.registerComparatorForFields(comparator, fieldLocations);
    return myself;
  }

  /// Allows registering a comparator to compare the fields with the given type.
  /// A typical usage is to compare double/float fields with a given precision.
  ///
  /// Comparators registered with this method have less precedence than comparators registered with
  /// [withComparatorForFields(Comparator, String...)][#withComparatorForFields(Comparator, String...)] or BiPredicate
  /// registered with [withEqualsForFields(BiPredicate, String...)][#withEqualsForFields(BiPredicate, String...)].
  ///
  /// Note that registering a [Comparator] for a given type will override the previously registered
  /// BiPredicate/Comparator (if any).
  ///
  /// Example:
  /// ```java
  /// public class TolkienCharacter {
  ///   String name;
  ///   double height;
  /// }
  ///
  /// TolkienCharacter frodo = new TolkienCharacter("Frodo", 1.2);
  /// TolkienCharacter tallerFrodo = new TolkienCharacter("Frodo", 1.3);
  /// TolkienCharacter reallyTallFrodo = new TolkienCharacter("Frodo", 1.9);
  ///
  /// Comparator<Double> closeEnough = (d1, d2) -> Math.abs(d1 - d2) <= 0.5 ? 0 : 1;
  ///
  /// // assertion succeeds
  /// assertThat(frodo).usingRecursiveComparison()
  ///                  .withComparatorForType(closeEnough, Double.class)
  ///                  .isEqualTo(tallerFrodo);
  ///
  /// // assertion fails
  /// assertThat(frodo).usingRecursiveComparison()
  ///                  .withComparatorForType(closeEnough, Double.class)
  ///                  .isEqualTo(reallyTallFrodo);
  /// ```
  ///
  /// @param <T> the class type to register a comparator for
  /// @param comparator the [Comparator][java.util.Comparator] to use to compare the given fields
  /// @param type the type to be compared with the given comparator.
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  /// @throws NullPointerException if the given comparator is null.
  @CheckReturnValue
  public <T> SELF withComparatorForType(Comparator<? super T> comparator, Class<T> type) {
    recursiveComparisonConfiguration.registerComparatorForType(comparator, type);
    return myself;
  }

  /// Allows registering a [BiPredicate] to compare the fields with the given type.
  /// A typical usage is to compare double/float fields with a given precision.
  ///
  /// BiPredicates registered with this method have less precedence than the one registered with
  /// [withEqualsForFields(BiPredicate, String...)][#withEqualsForFields(BiPredicate, String...)] or comparators
  /// registered with [withComparatorForFields(Comparator, String...)][#withComparatorForFields(Comparator, String...)].
  ///
  /// Note that registering a [BiPredicate] for a given type will override the previously registered
  /// BiPredicate/Comparator (if any).
  ///
  /// Example:
  /// ```java
  /// public class TolkienCharacter {
  ///   String name;
  ///   double height;
  /// }
  ///
  /// TolkienCharacter frodo = new TolkienCharacter("Frodo", 1.2);
  /// TolkienCharacter tallerFrodo = new TolkienCharacter("Frodo", 1.3);
  /// TolkienCharacter reallyTallFrodo = new TolkienCharacter("Frodo", 1.9);
  ///
  /// BiPredicate<Double, Double> closeEnough = (d1, d2) -> Math.abs(d1 - d2) <= 0.5;
  ///
  /// // assertion succeeds
  /// assertThat(frodo).usingRecursiveComparison()
  ///                  .withEqualsForType(closeEnough, Double.class)
  ///                  .isEqualTo(tallerFrodo);
  ///
  /// // assertion fails
  /// assertThat(frodo).usingRecursiveComparison()
  ///                  .withEqualsForType(closeEnough, Double.class)
  ///                  .isEqualTo(reallyTallFrodo);
  /// ```
  ///
  /// @param <T> the class type to register a BiPredicate for
  /// @param equals the [BiPredicate] to use to compare the given fields
  /// @param type the type to be compared with the given comparator.
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  /// @throws NullPointerException if the given BiPredicate is null.
  @CheckReturnValue
  public <T> SELF withEqualsForType(BiPredicate<? super T, ? super T> equals, Class<T> type) {
    recursiveComparisonConfiguration.registerEqualsForType(equals, type);
    return myself;
  }

  /// Overrides an error message which would be shown when differences in the given fields while comparison occurred
  /// with the giving error message.
  ///
  /// The fields must be specified from the root object, for example if `Foo` has a `Bar` field and both
  /// have an `id` field, one can register a message for Foo and Bar's `id` by calling:
  /// ```java
  /// withErrorMessageForFields("some message", "foo.id", "foo.bar.id")
  /// ```
  ///
  /// Messages registered with this method have precedence over the ones registered with
  /// [#withErrorMessageForType(String, Class)].
  ///
  /// In case of `null` as message the default error message will be used (See
  /// [ComparisonDifference#DEFAULT_TEMPLATE]).
  ///
  /// Example:
  /// ```java
  /// public class TolkienCharacter {
  ///   String name;
  ///   double height;
  /// }
  ///
  /// TolkienCharacter frodo = new TolkienCharacter("Frodo", 1.2);
  /// TolkienCharacter tallerFrodo = new TolkienCharacter("Frodon", 1.4);
  ///
  /// String message = "The field 'height' differ.";
  ///
  /// // assertion fails
  /// assertThat(frodo).usingRecursiveComparison()
  ///                  .withErrorMessageForFields(message, "height")
  ///                  .isEqualTo(tallerFrodo);
  /// ```
  /// and the error will report the height field with the given overridden message instead of the one computed by
  /// AssertJ as with the name error:
  /// ```java
  /// Expecting actual:
  ///   TolkienCharacter [name=Frodo, height=1.2]
  /// to be equal to:
  ///   TolkienCharacter [name=Frodon, height=1.4]
  /// when recursively comparing field by field, but found the following 2 differences:
  ///
  /// The field 'height' differ.
  ///
  /// field/property 'name' differ:
  /// - actual value  : "Frodo"
  /// - expected value: "Frodon"
  ///
  /// The recursive comparison was performed with this configuration:
  /// - no overridden equals methods were used in the comparison (except for java types)
  /// - these types were compared with the following comparators:
  ///   - java.lang.Double -> DoubleComparator[precision=1.0E-15]
  ///   - java.lang.Float -> FloatComparator[precision=1.0E-6]
  ///   - java.nio.file.Path -> lexicographic comparator (Path natural order)
  /// - actual and expected objects and their fields were compared field by field recursively even if they were not of the same type, this allows for example to compare a Person to a PersonDto (call strictTypeChecking(true) to change that behavior).
  /// - these fields had overridden error messages:
  ///   - height
  /// ```
  ///
  /// @param message the error message that will be thrown when comparison error occurred.
  /// @param fieldLocations the fields the error message should be used for.
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  @CheckReturnValue
  public SELF withErrorMessageForFields(String message, String... fieldLocations) {
    recursiveComparisonConfiguration.registerErrorMessageForFields(message, fieldLocations);
    return myself;
  }

  /// Overrides an error message which would be shown when differences for the giving type while comparison occurred
  /// with the giving error message.
  ///
  /// Message registered with this method have less precedence than the ones registered with
  /// [#withErrorMessageForFields(String, String...)].
  ///
  /// In case of `null` as message the default error message will be used (See
  /// [ComparisonDifference#DEFAULT_TEMPLATE]).
  ///
  /// Example:
  /// ```java
  /// public class TolkienCharacter {
  ///   String name;
  ///   double height;
  /// }
  ///
  /// TolkienCharacter frodo = new TolkienCharacter("Frodo", 1.2);
  /// TolkienCharacter tallerFrodo = new TolkienCharacter("Frodon", 1.4);
  ///
  /// String message = "Double field differ.";
  ///
  /// // assertion fails
  /// assertThat(frodo).usingRecursiveComparison()
  ///                  .withErrorMessageForType(message, Double.class)
  ///                  .isEqualTo(tallerFrodo);
  /// ```
  /// and the error will report the height field with the given overridden message instead of the one computed by
  /// AssertJ as with the name error:
  /// ```java
  /// Expecting actual:
  ///   TolkienCharacter [name=Frodo, height=1.2]
  /// to be equal to:
  ///   TolkienCharacter [name=Frodon, height=1.4]
  /// when recursively comparing field by field, but found the following 2 differences:
  ///
  /// Double field differ.
  ///
  /// field/property 'name' differ:
  /// - actual value  : "Frodo"
  /// - expected value: "Frodon"
  ///
  /// The recursive comparison was performed with this configuration:
  /// - no overridden equals methods were used in the comparison (except for java types)
  /// - these types were compared with the following comparators:
  ///   - java.lang.Double -> DoubleComparator[precision=1.0E-15]
  ///   - java.lang.Float -> FloatComparator[precision=1.0E-6]
  ///   - java.nio.file.Path -> lexicographic comparator (Path natural order)
  /// - actual and expected objects and their fields were compared field by field recursively even if they were not of the same type, this allows for example to compare a Person to a PersonDto (call strictTypeChecking(true) to change that behavior).
  /// - these types had overridden error messages:
  ///   - height
  /// ```
  ///
  /// @param message the error message that will be thrown when comparison error occurred.
  /// @param type the type the error message should be used for.
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  @CheckReturnValue
  public SELF withErrorMessageForType(String message, Class<?> type) {
    recursiveComparisonConfiguration.registerErrorMessageForType(message, type);
    return myself;
  }

  /// Defines how objects are introspected in the recursive comparison, that is:
  ///
  /// - how to traverse the graph of nodes to compare
  /// - how to get a node value
  ///
  /// Default to [org.assertj.core.api.recursive.comparison.DefaultRecursiveComparisonIntrospectionStrategy] that
  /// introspects all fields (including inherited ones).
  ///
  /// @param introspectionStrategy the [RecursiveComparisonIntrospectionStrategy] to use
  /// @return this [RecursiveComparisonAssert] to chain other methods.
  @CheckReturnValue
  public SELF withIntrospectionStrategy(RecursiveComparisonIntrospectionStrategy introspectionStrategy) {
    recursiveComparisonConfiguration.setIntrospectionStrategy(introspectionStrategy);
    return myself;
  }

  /// Allows the recursive comparison to compare an enum field against a String field and vice versa.
  ///
  /// Example:
  /// ```java
  /// LightString actual = new LightString("GREEN");
  /// Light expected = new Light(GREEN);
  ///
  /// // compares "GREEN" to GREEN
  /// assertThat(actual).usingRecursiveComparison()
  ///                   .withEnumStringComparison()
  ///                   .isEqualTo(expected);
  ///
  /// // compares GREEN to "GREEN"
  /// assertThat(expected).usingRecursiveComparison()
  ///                     .withEnumStringComparison()
  ///                     .isEqualTo(actual);
  /// ```
  /// where `Light` and `LightString` are defined as:
  /// ```java
  /// class Light {
  ///   Color color;
  /// 
  ///   Light(Color value) {
  ///     this.color = value;
  ///   }
  /// }
  ///
  /// class LightString {
  ///   String color;
  /// 
  ///   LightString(String value) {
  ///     this.color = value;
  ///   }
  /// }
  /// ```
  /// 
  @CheckReturnValue
  public SELF withEnumStringComparison() {
    recursiveComparisonConfiguration.allowComparingEnumAgainstString(true);
    return myself;
  }

  SELF withTypeComparators(TypeComparators typeComparators) {
    Optional.ofNullable(typeComparators)
            .map(TypeComparators::comparatorByTypes)
            .ifPresent(comparatorByTypes -> comparatorByTypes.forEach(this::registerComparatorForType));
    return myself;
  }

  @SuppressWarnings({ "unchecked", "rawtypes" })
  private void registerComparatorForType(Entry<Class<?>, Comparator<?>> entry) {
    withComparatorForType((Comparator) entry.getValue(), entry.getKey());
  }

  /// Returns the [RecursiveComparisonConfiguration] currently used.
  ///
  /// @return the [RecursiveComparisonConfiguration] currently used
  public RecursiveComparisonConfiguration getRecursiveComparisonConfiguration() {
    return recursiveComparisonConfiguration;
  }

  private List<ComparisonDifference> determineDifferencesWith(Object expected) {
    return recursiveComparisonDifferenceCalculator.determineDifferences(actual, expected, recursiveComparisonConfiguration);
  }
}
