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
package org.assertj.core.api.recursive.assertion;

import static java.lang.String.format;
import static org.assertj.core.api.recursive.assertion.RecursiveAssertionConfiguration.MapAssertionPolicy.MAP_VALUES_ONLY;
import static org.assertj.core.api.recursive.assertion.RecursiveAssertionConfiguration.OptionalAssertionPolicy.OPTIONAL_VALUE_ONLY;
import static org.assertj.core.configuration.ConfigurationProvider.CONFIGURATION_PROVIDER;

import java.util.Objects;

import org.assertj.core.api.recursive.AbstractRecursiveOperationConfiguration;

// Add support for comparedFields

/// Configuration for recursive assertions.
///
/// @since 3.24.0
public class RecursiveAssertionConfiguration extends AbstractRecursiveOperationConfiguration {

  private boolean ignorePrimitiveFields;
  private final boolean skipJavaLibraryTypeObjects;
  private IterableAssertionPolicy iterableAssertionPolicy;
  private MapAssertionPolicy mapAssertionPolicy;
  private OptionalAssertionPolicy optionalAssertionPolicy;
  private boolean ignoreAllNullFields;
  private RecursiveAssertionIntrospectionStrategy introspectionStrategy;

  private RecursiveAssertionConfiguration(Builder builder) {
    super(builder);
    this.ignorePrimitiveFields = builder.ignorePrimitiveFields;
    this.skipJavaLibraryTypeObjects = builder.skipJavaLibraryTypeObjects;
    this.mapAssertionPolicy = builder.mapAssertionPolicy;
    this.iterableAssertionPolicy = builder.iterableAssertionPolicy;
    this.optionalAssertionPolicy = builder.optionalAssertionPolicy;
    this.ignoreAllNullFields = builder.ignoreAllNullFields;
    this.introspectionStrategy = builder.introspectionStrategy;
  }

  /// Choose between running the [java.util.function.Predicate] in use over the primitive fields of an object in an
  /// object tree or not, by default asserting over primitives is _enabled_.
  ///
  /// For example, consider the following class:
  /// ```java
  /// class Example {
  ///   public int primitiveField;
  ///   public String objectField;
  /// }
  /// ```
  ///
  /// By default, the assertion being applied recursively is applied to `primitiveField` and to
  /// `objectField`. If ignoring primitives it set to true, the assertion will only be applied to `objectField`.
  ///
  /// If you elect to assert over primitives then it is your own responsibility as a developer to ensure that your
  /// [java.util.function.Predicate] can handle (boxed) primitive arguments.
  public void ignorePrimitiveFields(boolean ignorePrimitiveFields) {
    this.ignorePrimitiveFields = ignorePrimitiveFields;
  }

  /// Makes the recursive assertion to ignore all null fields.
  ///
  /// Example: see [org.assertj.core.api.RecursiveAssertionAssert#ignoringAllNullFields()]
  ///
  /// @param ignoreAllNullFields whether to ignore empty optional fields in the recursive comparison
  public void ignoreAllNullFields(boolean ignoreAllNullFields) {
    this.ignoreAllNullFields = ignoreAllNullFields;
  }

  /// Makes the recursive assertion to ignore the specified fields in the object under test.
  ///
  /// When a field is ignored, all its fields are ignored too.
  ///
  /// Example: see [org.assertj.core.api.RecursiveAssertionAssert#ignoringFields(String...)]
  ///
  /// @param fieldsToIgnore the fields to ignore in the object under test.
  @Override
  public void ignoreFields(String... fieldsToIgnore) {
    super.ignoreFields(fieldsToIgnore);
  }

  /// Makes the recursive assertion to ignore the fields matching the specified regexes in the object under test.
  ///
  /// When a field is ignored, all its fields are ignored too.
  ///
  /// Example: see [org.assertj.core.api.RecursiveAssertionAssert#ignoringFieldsMatchingRegexes(String...)]
  ///
  /// @param regexes regexes used to ignore fields in the assertion.
  @Override
  public void ignoreFieldsMatchingRegexes(String... regexes) {
    super.ignoreFieldsMatchingRegexes(regexes);
  }

  /// Makes the recursive assertion to ignore the object under test fields of the given types. The fields are ignored if
  /// their types **exactly match one of the ignored types**, for example if a field is a subtype of an ignored type it
  /// is not ignored.
  ///
  /// If some object under test fields are null it is not possible to evaluate their types and thus these fields are not
  /// ignored.
  ///
  /// When a field is ignored, all its fields are ignored too.
  ///
  /// Example: see [org.assertj.core.api.RecursiveAssertionAssert#ignoringFieldsOfTypes(Class\[\])]
  ///
  /// @param types the types we want to ignore in the object under test fields.
  @Override
  public void ignoreFieldsOfTypes(Class<?>... types) {
    super.ignoreFieldsOfTypes(types);
  }

  /// Makes the recursive assertion to use the specified [OptionalAssertionPolicy].
  ///
  /// @param optionalAssertionPolicy the [OptionalAssertionPolicy] to use.
  public void setOptionalAssertionPolicy(OptionalAssertionPolicy optionalAssertionPolicy) {
    this.optionalAssertionPolicy = optionalAssertionPolicy;
  }

  /// Makes the recursive assertion to use the specified [MapAssertionPolicy].
  ///
  /// @param mapAssertionPolicy the [MapAssertionPolicy] to use.
  public void setMapAssertionPolicy(MapAssertionPolicy mapAssertionPolicy) {
    this.mapAssertionPolicy = mapAssertionPolicy;
  }

  /// Makes the recursive assertion to use the specified [IterableAssertionPolicy].
  ///
  /// @param iterableAssertionPolicy the [IterableAssertionPolicy] to use.
  public void setIterableAssertionPolicy(IterableAssertionPolicy iterableAssertionPolicy) {
    this.iterableAssertionPolicy = iterableAssertionPolicy;
  }

  /// Makes the recursive assertion to use the specified [CollectionAssertionPolicy].
  ///
  /// @param collectionAssertionPolicy the [CollectionAssertionPolicy] to use.
  /// @deprecated use [#setIterableAssertionPolicy(IterableAssertionPolicy)] instead.
  @Deprecated
  public void setCollectionAssertionPolicy(CollectionAssertionPolicy collectionAssertionPolicy) {
    switch (collectionAssertionPolicy) {
    case ELEMENTS_ONLY:
      iterableAssertionPolicy = IterableAssertionPolicy.ELEMENTS_ONLY;
      break;
    case COLLECTION_OBJECT_ONLY:
      iterableAssertionPolicy = IterableAssertionPolicy.ITERABLE_OBJECT_ONLY;
      break;
    case COLLECTION_OBJECT_AND_ELEMENTS:
      iterableAssertionPolicy = IterableAssertionPolicy.ITERABLE_OBJECT_AND_ELEMENTS;
      break;
    }
  }

  /// Defines how objects are introspected in the recursive assertion.
  ///
  /// Default to [DefaultRecursiveAssertionIntrospectionStrategy] that introspects all fields (including inherited
  /// ones).
  ///
  /// @param introspectionStrategy the [RecursiveAssertionIntrospectionStrategy] to use
  public void setIntrospectionStrategy(RecursiveAssertionIntrospectionStrategy introspectionStrategy) {
    this.introspectionStrategy = introspectionStrategy;
  }

  @Override
  public String toString() {
    CONFIGURATION_PROVIDER.representation();
    StringBuilder description = new StringBuilder();
    describeIgnoreAllNullFields(description);
    describeIgnoredFields(description);
    describeIgnoredFieldsRegexes(description);
    describeIgnoredFieldsOfTypes(description);
    describeIgnorePrimitiveFields(description);
    describeSkipJCLTypeObjects(description);
    describeIterableAssertionPolicy(description);
    describeMapAssertionPolicy(description);
    describeOptionalAssertionPolicy(description);
    describeIntrospectionStrategy(description);
    return description.toString();
  }

  boolean shouldIgnorePrimitiveFields() {
    return ignorePrimitiveFields;
  }

  boolean shouldSkipJavaLibraryTypeObjects() {
    return skipJavaLibraryTypeObjects;
  }

  CollectionAssertionPolicy getCollectionAssertionPolicy() {
    switch (iterableAssertionPolicy) {
    case ELEMENTS_ONLY:
      return CollectionAssertionPolicy.ELEMENTS_ONLY;
    case ITERABLE_OBJECT_ONLY:
      return CollectionAssertionPolicy.COLLECTION_OBJECT_ONLY;
    case ITERABLE_OBJECT_AND_ELEMENTS:
      return CollectionAssertionPolicy.COLLECTION_OBJECT_AND_ELEMENTS;
    }
    return CollectionAssertionPolicy.ELEMENTS_ONLY;
  }

  IterableAssertionPolicy getIterableAssertionPolicy() {
    return iterableAssertionPolicy;
  }

  private static IterableAssertionPolicy toIterableAssertionPolicy(CollectionAssertionPolicy policy) {
    switch (policy) {
    case ELEMENTS_ONLY:
      return IterableAssertionPolicy.ELEMENTS_ONLY;
    case COLLECTION_OBJECT_ONLY:
      return IterableAssertionPolicy.ITERABLE_OBJECT_ONLY;
    case COLLECTION_OBJECT_AND_ELEMENTS:
      return IterableAssertionPolicy.ITERABLE_OBJECT_AND_ELEMENTS;
    }
    return IterableAssertionPolicy.ELEMENTS_ONLY;
  }

  MapAssertionPolicy getMapAssertionPolicy() {
    return mapAssertionPolicy;
  }

  OptionalAssertionPolicy getOptionalAssertionPolicy() {
    return optionalAssertionPolicy;
  }

  RecursiveAssertionIntrospectionStrategy getIntrospectionStrategy() {
    return introspectionStrategy;
  }

  boolean shouldIgnoreMap() {
    return mapAssertionPolicy == MAP_VALUES_ONLY;
  }

  boolean shouldIgnoreOptional() {
    return optionalAssertionPolicy == OPTIONAL_VALUE_ONLY;
  }

  boolean shouldIgnoreContainer() {
    return iterableAssertionPolicy == IterableAssertionPolicy.ELEMENTS_ONLY;
  }

  boolean shouldIgnoreAllNullFields() {
    return this.ignoreAllNullFields;
  }

  private void describeIgnoreAllNullFields(StringBuilder description) {
    if (shouldIgnoreAllNullFields()) description.append(format("- all null fields were ignored in the assertion%n"));
  }

  private void describeIgnorePrimitiveFields(StringBuilder description) {
    if (shouldIgnorePrimitiveFields())
      description.append(format("- primitive fields were ignored in the recursive assertion%n"));
  }

  private void describeSkipJCLTypeObjects(StringBuilder description) {
    if (!shouldSkipJavaLibraryTypeObjects())
      description.append(format("- fields from Java Class Library types (java.* or javax.*) were included in the recursive assertion%n"));
    else
      description.append(format("- fields from Java Class Library types (java.* or javax.*) were excluded in the recursive assertion%n"));
  }

  private void describeIterableAssertionPolicy(StringBuilder description) {
    description.append(format("- the iterable/collection assertion policy was %s%n", getIterableAssertionPolicy().name()));
  }

  private void describeMapAssertionPolicy(StringBuilder description) {
    description.append(format("- the map assertion policy was %s%n", getMapAssertionPolicy().name()));
  }

  private void describeOptionalAssertionPolicy(StringBuilder description) {
    description.append(format("- the optional assertion policy was %s%n", getOptionalAssertionPolicy().name()));
  }

  private void describeIgnoredFieldsOfTypes(StringBuilder description) {
    if (!getIgnoredTypes().isEmpty())
      description.append(format("- the following types were ignored in the assertion: %s%n", describeIgnoredTypes()));
  }

  private void describeIntrospectionStrategy(StringBuilder description) {
    description.append(format("- the introspection strategy used was: %s%n", introspectionStrategy.getDescription()));
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    RecursiveAssertionConfiguration that = (RecursiveAssertionConfiguration) o;
    return shouldIgnoreAllNullFields() == that.shouldIgnoreAllNullFields()
           && java.util.Objects.equals(getIgnoredFields(), that.getIgnoredFields())
           && java.util.Objects.equals(getIgnoredFieldsRegexes(), that.getIgnoredFieldsRegexes())
           && shouldIgnorePrimitiveFields() == that.shouldIgnorePrimitiveFields()
           && shouldSkipJavaLibraryTypeObjects() == that.shouldSkipJavaLibraryTypeObjects()
           && getCollectionAssertionPolicy() == that.getCollectionAssertionPolicy()
           && getIterableAssertionPolicy() == that.getIterableAssertionPolicy()
           && getOptionalAssertionPolicy() == that.getOptionalAssertionPolicy()
           && getMapAssertionPolicy() == that.getMapAssertionPolicy();
  }

  @Override
  public int hashCode() {
    return Objects.hash(shouldIgnoreAllNullFields(), getIgnoredFields(), getIgnoredFieldsRegexes(), getIgnoredTypes(),
                        shouldIgnorePrimitiveFields(), shouldSkipJavaLibraryTypeObjects(), getCollectionAssertionPolicy(),
                        getIterableAssertionPolicy(), getOptionalAssertionPolicy(), getMapAssertionPolicy());
  }

  /// @return A [Builder] that will assist the developer in creating a valid instance of
  ///         [RecursiveAssertionConfiguration].
  public static Builder builder() {
    return new Builder();
  }

  /// Builder for [RecursiveAssertionConfiguration]
  ///
  /// @since 3.24.0
  public static class Builder extends AbstractBuilder<Builder> {
    private boolean ignorePrimitiveFields = false;
    private boolean skipJavaLibraryTypeObjects = true;
    private IterableAssertionPolicy iterableAssertionPolicy = IterableAssertionPolicy.ELEMENTS_ONLY;
    private MapAssertionPolicy mapAssertionPolicy = MAP_VALUES_ONLY;
    private OptionalAssertionPolicy optionalAssertionPolicy = OPTIONAL_VALUE_ONLY;
    private boolean ignoreAllNullFields;
    private RecursiveAssertionIntrospectionStrategy introspectionStrategy = new DefaultRecursiveAssertionIntrospectionStrategy();

    private Builder() {
      super(Builder.class);
    }

    /// Makes the recursive assertion to ignore the specified fields in the object under test.
    ///
    /// Example:
    /// ```java
    /// class Person {
    ///   String name;
    ///   String occupation;
    ///   int age;
    ///   Address address = new Address();
    /// }
    ///
    /// class Address {
    ///   int number;
    ///   String street;
    /// }
    ///
    /// Person sherlock = new Person("Sherlock", "Detective", 60);
    /// sherlock.address.street = "Baker Street";
    /// sherlock.address.number = 221;
    ///
    /// RecursiveAssertionConfiguration config = RecursiveAssertionConfiguration.builder()
    ///                                                                         .withIgnoredFields("address", "age")
    ///                                                                         .build();
    ///
    /// // assertion succeeds Person has only String fields except for address and age
    /// assertThat(sherlock).usingRecursiveAssertion(config)
    ///                     .allFieldsSatisfy(field -> field instanceof String);
    ///
    /// // assertion fails because of age, address and address.number fields
    /// assertThat(sherlock).usingRecursiveComparison()
    ///                     .allFieldsSatisfy(field -> field instanceof String);
    /// ```
    ///
    /// @param fieldsToIgnore the fields to ignore in the object under test.
    /// @return this builder.
    @Override
    public Builder withIgnoredFields(String... fieldsToIgnore) {
      return super.withIgnoredFields(fieldsToIgnore);
    }

    /// Makes the recursive assertion to ignore the fields matching the specified regexes in the object under test.
    ///
    /// Example:
    /// ```java
    /// class Person {
    ///   String name;
    ///   String occupation;
    ///   int age;
    ///   Address address = new Address();
    /// }
    ///
    /// class Address {
    ///   int number;
    ///   String street;
    /// }
    ///
    /// Person sherlock = new Person("Sherlock", "Detective", 60);
    /// sherlock.address.street = "Baker Street";
    /// sherlock.address.number = 221;
    ///
    /// RecursiveAssertionConfiguration config = RecursiveAssertionConfiguration.builder()
    ///                                                                         .withIgnoredFieldsMatchingRegexes("ad.*", "ag.")
    ///                                                                         .build();
    ///
    /// // assertion succeeds Person has only String fields except for address and age
    /// assertThat(sherlock).usingRecursiveAssertion(config)
    ///                     .allFieldsSatisfy(field -> field instanceof String);
    ///
    /// // assertion fails because of age, address and address.number fields as by default no fields are ignored
    /// assertThat(sherlock).usingRecursiveComparison()
    ///                     .allFieldsSatisfy(field -> field instanceof String);
    /// ```
    ///
    /// @param regexes regexes used to ignore fields in the assertion.
    /// @return this builder.
    @Override
    public Builder withIgnoredFieldsMatchingRegexes(String... regexes) {
      return super.withIgnoredFieldsMatchingRegexes(regexes);
    }

    /// Makes the recursive assertion to ignore all null fields.
    ///
    /// Example:
    /// ```java
    /// class Person {
    ///   String name;
    ///   String occupation;
    ///   Address address;
    /// }
    ///
    /// class Address {
    ///   int number;
    ///   String street;
    /// }
    ///
    /// Person sherlock = new Person("Sherlock", "Detective");
    /// sherlock.address = null;
    ///
    /// RecursiveAssertionConfiguration config = RecursiveAssertionConfiguration.builder()
    ///                                                                         .withIgnoreAllNullFields(true)
    ///                                                                         .build();
    ///
    /// // assertion succeeds as name and home.address.street fields are ignored in the comparison
    /// assertThat(noName).usingRecursiveAssertion(config)
    ///                   .allFieldsSatisfy(field -> field instanceof String);
    ///
    /// // assertion fails as name and home.address.street fields are populated for sherlock but not for noName.
    /// assertThat(sherlock).usingRecursiveComparison()
    ///                     .allFieldsSatisfy(field -> field instanceof String);
    /// ```
    ///
    /// @param ignoreAllNullFields whether to ignore empty optional fields in the recursive comparison
    /// @return This builder.
    public Builder withIgnoreAllNullFields(boolean ignoreAllNullFields) {
      this.ignoreAllNullFields = ignoreAllNullFields;
      return this;
    }

    /// Choose between running the [java.util.function.Predicate] in use over the primitive fields of an object in an
    /// object tree or not, by default asserting over primitives is _enabled_.
    ///
    /// For example, consider the following class:
    /// ```java
    /// class Example {
    ///   public int primitiveField;
    ///   public String objectField;
    /// }
    /// ```
    ///
    /// By default, the assertion being applied recursively is applied to `primitiveField` and to
    /// `objectField`. If ignoring primitives it set to true, the assertion will only be applied to `objectField`.
    ///
    /// If you elect to assert over primitives then it is your own responsibility as a developer to ensure that your
    /// [java.util.function.Predicate] can handle (boxed) primitive arguments.
    ///
    /// @param ignorePrimitiveFields `true` to avoid asserting over primitives, `false` to enable.
    /// @return This builder.
    public Builder withIgnorePrimitiveFields(final boolean ignorePrimitiveFields) {
      this.ignorePrimitiveFields = ignorePrimitiveFields;
      return this;
    }

    /// Choose whether or not, while recursively applying a [java.util.function.Predicate] to an object tree, the
    /// recursion will dive into types defined in the Java Class Library. That is to say, whether or not to recurse into
    /// objects whose classes are declared in a package starting with java.\* or javax.\* .
    ///
    /// Consider the following example:
    /// ```java
    /// class Example {
    ///   String s = "Don't look at me!";
    /// }
    ///
    /// assertThat(new Example()).usingRecursiveAssertion(...).allFieldsSatisfy(o -> myPredicate(o));
    /// ```
    ///
    /// With no recursion into Java Class Library types, `myPredicate()` is applied to the field `s`
    /// but not to the internal fields of [String]. With recursion into Java standard types active, the internal
    /// fields of String will be examined as well.
    ///
    /// By default, recursion into Java Class Library types is _disabled_.
    ///
    /// @param recursionIntoJavaClassLibraryTypes `true` to enable recursion into Java Class Library types, `false` to
    ///          disable it. Defaults to `false`.
    /// @return This builder.
    public Builder withRecursionIntoJavaClassLibraryTypes(final boolean recursionIntoJavaClassLibraryTypes) {
      this.skipJavaLibraryTypeObjects = !recursionIntoJavaClassLibraryTypes;
      return this;
    }

    /// Makes the recursive assertion to ignore the object under test fields of the given types. The fields are ignored
    /// if their types **exactly match one of the ignored types**, for example if a field is a subtype of an ignored
    /// type it is not ignored.
    ///
    /// If some object under test fields are null it is not possible to evaluate their types and thus these fields are
    /// not ignored.
    ///
    /// Example:
    /// ```java
    /// class Person {
    ///   String name;
    ///   String occupation;
    ///   Address address = new Address();
    /// }
    ///
    /// class Address {
    ///   int number;
    ///   String street;
    /// }
    ///
    /// Person sherlock = new Person("Sherlock", "Detective");
    /// sherlock.address.street = "Baker Street";
    /// sherlock.address.number = 221;
    ///
    /// RecursiveAssertionConfiguration config = RecursiveAssertionConfiguration.builder()
    ///                                                                         .withIgnoredFieldsOfTypes(Address.class)
    ///                                                                         .build();
    ///
    /// // assertion succeeds Person has only String fields except for address
    /// assertThat(sherlock).usingRecursiveAssertion(config)
    ///                     .allFieldsSatisfy(field -> field instanceof String);
    ///
    /// // assertion fails because of address and address.number fields as the default config does not ignore any types.
    /// assertThat(sherlock).usingRecursiveComparison()
    ///                     .allFieldsSatisfy(field -> field instanceof String);
    /// ```
    ///
    /// @param types the types we want to ignore in the object under test fields.
    /// @return This builder.
    @Override
    public Builder withIgnoredFieldsOfTypes(Class<?>... types) {
      return super.withIgnoredFieldsOfTypes(types);
    }

    /// Selects the [IterableAssertionPolicy] to use for recursive application of a [java.util.function.Predicate] to an
    /// object tree. If not set, defaults to [IterableAssertionPolicy#ELEMENTS_ONLY].
    ///
    /// Note that for the purposes of recursive asserting, an array counts as an iterable, so this policy is applied to
    /// arrays as well as children of [Iterable].
    ///
    /// @param policy The policy to use for iterables and arrays in recursive asserting.
    /// @return This builder.
    public Builder withIterableAssertionPolicy(IterableAssertionPolicy policy) {
      iterableAssertionPolicy = policy;
      return this;
    }

    /// Selects the [CollectionAssertionPolicy] to use for recursive application of a [java.util.function.Predicate] to
    /// an object tree. If not set, defaults to [CollectionAssertionPolicy#COLLECTION_OBJECT_AND_ELEMENTS].
    ///
    /// Note that for the purposes of recursive asserting, an array counts as a collection, so this policy is applied to
    /// arrays as well as children of [java.util.Collection].
    ///
    /// @param policy The policy to use for collections and arrays in recursive asserting.
    /// @return This builder.
    /// @deprecated use [#withIterableAssertionPolicy(IterableAssertionPolicy)] instead.
    @Deprecated
    public Builder withCollectionAssertionPolicy(CollectionAssertionPolicy policy) {
      iterableAssertionPolicy = toIterableAssertionPolicy(policy);
      return this;
    }

    /// Selects the [MapAssertionPolicy] to use for recursive application of a [java.util.function.Predicate] to an
    /// object tree. If not set, defaults to [MapAssertionPolicy#MAP_OBJECT_AND_ENTRIES].
    ///
    /// @param policy The policy to use for maps in recursive asserting.
    /// @return This builder.
    public Builder withMapAssertionPolicy(MapAssertionPolicy policy) {
      mapAssertionPolicy = policy;
      return this;
    }

    /// Makes the recursive assertion to use the specified [RecursiveAssertionConfiguration.OptionalAssertionPolicy].
    ///
    /// See [RecursiveAssertionConfiguration.OptionalAssertionPolicy] for the different possible policies, by default
    /// [RecursiveAssertionConfiguration.OptionalAssertionPolicy#OPTIONAL_VALUE_ONLY] is used.
    ///
    /// @param policy the [RecursiveAssertionConfiguration.OptionalAssertionPolicy] to use.
    /// @return This builder.
    public Builder withOptionalAssertionPolicy(RecursiveAssertionConfiguration.OptionalAssertionPolicy policy) {
      optionalAssertionPolicy = policy;
      return this;
    }

    /// Defines how objects are introspected in the recursive assertion.
    ///
    /// Default to [DefaultRecursiveAssertionIntrospectionStrategy] that introspects all fields (including inherited
    /// ones).
    ///
    /// @param introspectionStrategy the [RecursiveAssertionIntrospectionStrategy] to use
    /// @return This builder.
    public Builder withIntrospectionStrategy(RecursiveAssertionIntrospectionStrategy introspectionStrategy) {
      this.introspectionStrategy = introspectionStrategy;
      return this;
    }

    public RecursiveAssertionConfiguration build() {
      return new RecursiveAssertionConfiguration(this);
    }
  }

  /// Possible policies to use regarding iterables (including arrays) when recursively asserting over the fields of an
  /// object tree.
  ///
  /// @author bzt
  public enum IterableAssertionPolicy {
    /// Apply the [java.util.function.Predicate] (recursively) to the elements of the iterable/array but not the
    /// iterable/array itself.
    ///
    /// Consider the following example:
    /// ```java
    /// class Parent {
    ///   List<String> greetings = new ArrayList<>();
    /// }
    ///
    /// Parent parent = new Parent();
    /// parent.greetings.add("Hello");
    /// parent.greetings.add("Salut");
    ///
    /// assertThat(parent).usingRecursiveAssertion()
    ///                   .allFieldsSatisfy(field -> myPredicate(field));
    /// ```
    ///
    /// With this policy, `myPredicate(field)` is applied to the two strings `"Hello"` and `"Salut"` but
    /// not to the `greetings` field.
    ELEMENTS_ONLY,

    /// Apply the [java.util.function.Predicate] to the iterable/array only but not to its elements.
    ///
    /// Consider the following example:
    /// ```java
    /// class Parent {
    ///   List<String> greetings = new ArrayList<>();
    /// }
    ///
    /// Parent parent = new Parent();
    /// parent.greetings.add("Hello");
    /// parent.greetings.add("Salut");
    ///
    /// assertThat(parent).usingRecursiveAssertion()
    ///                   .allFieldsSatisfy(field -> myPredicate(field));
    /// ```
    ///
    /// With this policy, `myPredicate(field)` is applied to the `greetings` ArrayList field
    /// but not to the two strings `"Hello"` and `"Salut"`.
    ITERABLE_OBJECT_ONLY,

    /// Apply the [java.util.function.Predicate] to the iterable/array as well as to (recursively) its elements.
    ///
    /// Consider the following example:
    /// ```java
    /// class Parent {
    ///   List<String> greetings = new ArrayList<>();
    /// }
    ///
    /// Parent parent = new Parent();
    /// parent.greetings.add("Hello");
    /// parent.greetings.add("Salut");
    ///
    /// assertThat(parent).usingRecursiveAssertion()
    ///                   .allFieldsSatisfy(field -> myPredicate(field));
    /// ```
    ///
    /// With this policy, `myPredicate(field)` is applied to the `greetings` ArrayList field and
    /// to the two strings `"Hello"` and `"Salut"`.
    ITERABLE_OBJECT_AND_ELEMENTS
  }

  /// Possible policies to use regarding collections (including arrays) when recursively asserting over the fields of an
  /// object tree.
  ///
  /// @author bzt
  /// @deprecated use [IterableAssertionPolicy] instead.
  @Deprecated
  public enum CollectionAssertionPolicy {
    /// Apply the [java.util.function.Predicate] (recursively) to the elements of the collection/array but not the
    /// collection/array itself.
    ///
    /// Consider the following example:
    /// ```java
    /// class Parent {
    ///   List<String> greetings = new ArrayList<>();
    /// }
    ///
    /// Parent parent = new Parent();
    /// parent.greetings.add("Hello");
    /// parent.greetings.add("Salut");
    ///
    /// assertThat(parent).usingRecursiveAssertion()
    ///                   .allFieldsSatisfy(field -> myPredicate(field));
    /// ```
    ///
    /// With this policy, `myPredicate(field)` is applied to the two strings `"Hello"` and `"Salut"` but
    /// not to the `greetings` field.
    ELEMENTS_ONLY,

    /// Apply the [java.util.function.Predicate] to the collection/array only but not to its elements.
    ///
    /// Consider the following example:
    /// ```java
    /// class Parent {
    ///   List<String> greetings = new ArrayList<>();
    /// }
    ///
    /// Parent parent = new Parent();
    /// parent.greetings.add("Hello");
    /// parent.greetings.add("Salut");
    ///
    /// assertThat(parent).usingRecursiveAssertion()
    ///                   .allFieldsSatisfy(field -> myPredicate(field));
    /// ```
    ///
    /// With this policy, `myPredicate(field)` is applied to the `greetings` ArrayList field
    /// but not to the two strings `"Hello"` and `"Salut"`.
    COLLECTION_OBJECT_ONLY,

    /// Apply the [java.util.function.Predicate] to the collection/array as well as to (recursively) its elements.
    ///
    /// Consider the following example:
    /// ```java
    /// class Parent {
    ///   List<String> greetings = new ArrayList<>();
    /// }
    ///
    /// Parent parent = new Parent();
    /// parent.greetings.add("Hello");
    /// parent.greetings.add("Salut");
    ///
    /// assertThat(parent).usingRecursiveAssertion()
    ///                   .allFieldsSatisfy(field -> myPredicate(field));
    /// ```
    ///
    /// With this policy, `myPredicate(field)` is applied to the `greetings` ArrayList field and
    /// to the two strings `"Hello"` and `"Salut"`.
    COLLECTION_OBJECT_AND_ELEMENTS
  }

  /// Possible policies to use regarding maps when recursively asserting over the fields of an object tree.
  ///
  /// @author bzt
  public enum MapAssertionPolicy {
    /// Apply the [java.util.function.Predicate] to the map but not to its entries.
    ///
    /// Consider the following example:
    ///
    /// ```java
    /// class Parent {
    ///   Map<String, String> greetings = new HashMap<>();
    /// }
    ///
    /// Parent parent = new Parent();
    /// parent.greetings.put("english", "Hi");
    /// parent.greetings.put("french", "Salut");
    ///
    /// assertThat(parent).usingRecursiveAssertion()
    ///                   .allFieldsSatisfy(field -> myPredicate(field));
    /// ```
    ///
    /// With this policy, `myPredicate(field)` is applied to the `greetings` field
    /// but not to the objects contained in the `greetings` map entries.
    MAP_OBJECT_ONLY,

    /// Apply the [java.util.function.Predicate] (recursively) to the map values but not to the map itself or its keys.
    ///
    /// ```java
    /// class Parent {
    ///   Map<String, String> greetings = new HashMap<>();
    /// }
    ///
    /// Parent parent = new Parent();
    /// parent.greetings.put("english", "Hi");
    /// parent.greetings.put("french", "Salut");
    ///
    /// assertThat(parent).usingRecursiveAssertion()
    ///                   .allFieldsSatisfy(field -> myPredicate(field));
    /// ```
    ///
    /// With this policy, `myPredicate(field)` is applied to the `greetings` map values `"Hi"`
    /// and `"Salut"` but not to the `greetings` field itself or its keys.
    MAP_VALUES_ONLY,

    /// Apply the [java.util.function.Predicate] to the map as well as (recursively) to its keys and values.
    ///
    /// Consider the following example:
    ///
    /// ```java
    /// class Parent {
    ///   Map<String, String> greetings = new HashMap<>();
    /// }
    ///
    /// Parent parent = new Parent();
    /// parent.greetings.put("english", "Hi");
    /// parent.greetings.put("french", "Salut");
    ///
    /// assertThat(parent).usingRecursiveAssertion()
    ///                   .allFieldsSatisfy(field -> myPredicate(field));
    /// ```
    ///
    /// With this policy, `myPredicate(field)` is applied to the `greetings` field and also to
    /// the keys and values of the `greetings` map: `"english", "Hi", "french"` and `"Salut"`.
    MAP_OBJECT_AND_ENTRIES
  }

  /// Possible policies to use regarding optionals when recursively asserting over the fields of an object tree.
  public enum OptionalAssertionPolicy {
    /// Apply the [java.util.function.Predicate] (recursively) to the value of the optional field but not the optional
    /// field.
    ///
    /// Consider the following example:
    /// ```java
    /// class Parent {
    ///   Optional<String> greeting = Optional.of("Hi");
    /// }
    ///
    /// Parent parent = new Parent();
    ///
    /// assertThat(parent).usingRecursiveAssertion()
    ///                   .allFieldsSatisfy(field -> myPredicate(field));
    /// ```
    ///
    /// With this policy, `myPredicate(field)` is applied to the optional value "Hi" but not to the `greeting` Optional
    /// field.
    OPTIONAL_VALUE_ONLY,

    /// Apply the [java.util.function.Predicate] to the optional field but not to its value.
    ///
    /// Consider the following example:
    /// ```java
    /// class Parent {
    ///   Optional<String> greeting = Optional.of("Hi");
    /// }
    ///
    /// Parent parent = new Parent();
    ///
    /// assertThat(parent).usingRecursiveAssertion()
    ///                   .allFieldsSatisfy(field -> myPredicate(field));
    /// ```
    ///
    /// With this policy, `myPredicate(field)` is applied to the `greeting` Optional field but not to the optional value
    /// "Hi".
    OPTIONAL_OBJECT_ONLY,

    /// Apply the [java.util.function.Predicate] to the optional field as well as to (recursively) its value.
    ///
    /// Consider the following example:
    /// ```java
    /// class Parent {
    ///   List<String> greetings = new Optional<>();
    /// }
    ///
    /// Parent parent = new Parent();
    /// parent.greetings.add("Hello");
    /// parent.greetings.add("Salut");
    ///
    /// assertThat(parent).usingRecursiveAssertion()
    ///                   .allFieldsSatisfy(field -> myPredicate(field));
    /// ```
    ///
    /// With this policy, `myPredicate(field)` is applied to the `greeting` Optional field and its value "Hi".
    OPTIONAL_OBJECT_AND_VALUE
  }
}
