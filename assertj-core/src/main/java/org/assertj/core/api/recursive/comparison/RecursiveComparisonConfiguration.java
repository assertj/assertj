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
package org.assertj.core.api.recursive.comparison;

import static java.lang.String.format;
import static java.util.Arrays.stream;
import static java.util.Objects.requireNonNull;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toSet;
import static org.assertj.core.api.recursive.comparison.ComparisonScope.COMPARED;
import static org.assertj.core.api.recursive.comparison.ComparisonScope.IGNORED;
import static org.assertj.core.api.recursive.comparison.ComparisonScope.ON_PATH;
import static org.assertj.core.api.recursive.comparison.ComparisonScope.TRAVERSED_ONLY;
import static org.assertj.core.api.recursive.comparison.DualValue.isContainer;
import static org.assertj.core.api.recursive.comparison.DualValue.isJavaType;
import static org.assertj.core.api.recursive.comparison.UnknownComparedField.unknownField;
import static org.assertj.core.api.recursive.comparison.UnknownComparedField.unknownFieldInContainer;
import static org.assertj.core.api.recursive.comparison.UnknownComparedField.unknownFieldInJavaType;
import static org.assertj.core.api.recursive.comparison.UnknownComparedField.unknownFieldInMap;
import static org.assertj.core.configuration.ConfigurationProvider.CONFIGURATION_PROVIDER;
import static org.assertj.core.internal.TypeComparators.defaultTypeComparators;
import static org.assertj.core.presentation.StandardRepresentation.STANDARD_REPRESENTATION;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Sets.newLinkedHashSet;

import java.lang.reflect.Array;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.assertj.core.api.RecursiveComparisonAssert;
import org.assertj.core.api.recursive.AbstractRecursiveOperationConfiguration;
import org.assertj.core.internal.TypeComparators;
import org.assertj.core.internal.TypeMessages;
import org.assertj.core.presentation.Representation;
import org.assertj.core.util.DualClass;

/** Configuration controlling recursive object graph comparison. */
public class RecursiveComparisonConfiguration extends AbstractRecursiveOperationConfiguration {

  private static final boolean DEFAULT_IGNORE_ALL_OVERRIDDEN_EQUALS = true;
  private static final boolean DEFAULT_TREAT_NULL_AND_EMPTY_COLLECTIONS_AS_EQUAL = false;
  private static final String VALUE_FIELD_NAME = "value";
  private static final Pattern ATOMIC_ARRAY_ELEMENT = Pattern.compile("array\\[(0|[1-9]\\d{0,8})]");
  /** Indentation used for second-level configuration descriptions. */
  public static final String INDENT_LEVEL_2 = "  -";
  private final Representation representation;
  /** Default strategy used to introspect recursively compared objects. */
  public static final RecursiveComparisonIntrospectionStrategy DEFAULT_RECURSIVE_COMPARISON_INTROSPECTION_STRATEGY = new ComparingFields();
  private boolean strictTypeChecking = false;

  // fields to ignore section
  private boolean ignoreAllActualNullFields = false;
  private boolean ignoreAllActualEmptyOptionalFields = false;
  private boolean ignoreAllExpectedNullFields = false;
  private boolean ignoreNonExistentComparedFields = false;

  // fields to compare (no other field will be)
  private Set<FieldLocation> comparedFields = new LinkedHashSet<>();

  // fields of types to compare (no other field will be)
  private Set<Class<?>> comparedTypes = new LinkedHashSet<>();

  // overridden equals method to ignore section
  private final List<Class<?>> ignoredOverriddenEqualsForTypes = new ArrayList<>();
  private List<String> ignoredOverriddenEqualsForFields = new ArrayList<>();
  private final List<Pattern> ignoredOverriddenEqualsForFieldsMatchingRegexes = new ArrayList<>();
  private boolean ignoreAllOverriddenEquals = DEFAULT_IGNORE_ALL_OVERRIDDEN_EQUALS;

  // ignore order in collections section
  private boolean ignoreCollectionOrder = false;
  private boolean ignoreArrayOrder = false;
  private Set<String> ignoredCollectionOrderInFields = new LinkedHashSet<>();
  private final List<Pattern> ignoredCollectionOrderInFieldsMatchingRegexes = new ArrayList<>();
  private boolean treatNullAndEmptyIterablesAsEqual = DEFAULT_TREAT_NULL_AND_EMPTY_COLLECTIONS_AS_EQUAL;

  // registered comparators section
  private TypeComparators typeComparators = defaultTypeComparators();
  private FieldComparators fieldComparators = new FieldComparators();

  // registered messages section
  private TypeMessages typeMessages = new TypeMessages();
  private FieldMessages fieldMessages = new FieldMessages();

  private RecursiveComparisonIntrospectionStrategy introspectionStrategy = DEFAULT_RECURSIVE_COMPARISON_INTROSPECTION_STRATEGY;

  private boolean compareEnumAgainstString = false;

  private RecursiveComparisonConfiguration(Builder builder) {
    super(builder);
    this.ignoreAllActualNullFields = builder.ignoreAllActualNullFields;
    this.ignoreAllActualEmptyOptionalFields = builder.ignoreAllActualEmptyOptionalFields;
    this.strictTypeChecking = builder.strictTypeChecking;
    this.ignoreAllExpectedNullFields = builder.ignoreAllExpectedNullFields;
    this.ignoreNonExistentComparedFields = builder.ignoreNonExistentComparedFields;
    this.comparedFields = newLinkedHashSet(builder.comparedFields);
    this.comparedTypes = newLinkedHashSet(builder.comparedTypes);
    ignoreOverriddenEqualsForTypes(builder.ignoredOverriddenEqualsForTypes);
    this.ignoredOverriddenEqualsForFields = list(builder.ignoredOverriddenEqualsForFields);
    ignoreOverriddenEqualsForFieldsMatchingRegexes(builder.ignoredOverriddenEqualsForFieldsMatchingRegexes);
    this.ignoreAllOverriddenEquals = builder.ignoreAllOverriddenEquals;
    this.ignoreCollectionOrder = builder.ignoreCollectionOrder;
    this.ignoreArrayOrder = builder.ignoreArrayOrder;
    this.ignoredCollectionOrderInFields = newLinkedHashSet(builder.ignoredCollectionOrderInFields);
    ignoreCollectionOrderInFieldsMatchingRegexes(builder.ignoredCollectionOrderInFieldsMatchingRegexes);
    this.typeComparators = builder.typeComparators;
    this.fieldComparators = builder.fieldComparators;
    this.fieldMessages = builder.fieldMessages;
    this.typeMessages = builder.typeMessages;
    this.introspectionStrategy = builder.introspectionStrategy;
    if (builder.ignoreTransientFields) {
      this.introspectionStrategy.ignoreTransientFields();
    }
    this.representation = builder.representation != null ? builder.representation : STANDARD_REPRESENTATION;
    this.treatNullAndEmptyIterablesAsEqual = builder.treatNullAndEmptyIterablesAsEqual;
  }

  /**
   * Creates a recursive comparison configuration.
   *
   * @param representation the representation used in error messages
   */
  public RecursiveComparisonConfiguration(Representation representation) {
    super();
    this.representation = representation;
  }

  /** Creates a recursive comparison configuration using the configured representation. */
  public RecursiveComparisonConfiguration() {
    this(CONFIGURATION_PROVIDER.representation());
  }

  /**
   * Returns the representation used in error messages.
   *
   * @return the representation
   */
  public Representation getRepresentation() {
    return representation;
  }

  /**
   * Checks whether a comparator is registered for a field.
   *
   * @param fieldName the field path
   * @return whether a comparator is registered
   */
  public boolean hasComparatorForField(String fieldName) {
    return fieldComparators.hasComparatorForField(fieldName);
  }

  /**
   * Returns the comparator registered for a field.
   *
   * @param fieldName the field path
   * @return the registered comparator
   */
  public Comparator<?> getComparatorForField(String fieldName) {
    return fieldComparators.getComparatorForField(fieldName);
  }

  /**
   * Checks whether a custom message is registered for a field.
   *
   * @param fieldName the field path
   * @return whether a custom message is registered
   */
  public boolean hasCustomMessageForField(String fieldName) {
    return fieldMessages.hasMessageForField(fieldName);
  }

  /**
   * Returns the custom message registered for a field.
   *
   * @param fieldName the field path
   * @return the registered message
   */
  public String getMessageForField(String fieldName) {
    return fieldMessages.getMessageForField(fieldName);
  }

  /**
   * Returns the field comparator registry.
   *
   * @return the field comparators
   */
  public FieldComparators getFieldComparators() {
    return fieldComparators;
  }

  private boolean hasComparatorForType(Class<?> keyType) {
    return hasComparatorForDualTypes(keyType, null);
  }

  private boolean hasComparatorForDualTypes(Class<?> type1, Class<?> type2) {
    return typeComparators.hasComparatorForDualTypes(type1, type2);
  }

  /**
   * Checks whether any custom comparators are registered.
   *
   * @return whether custom comparators are registered
   */
  public boolean hasCustomComparators() {
    return !typeComparators.isEmpty() || !fieldComparators.isEmpty();
  }

  /**
   * Returns the comparator registered for a field type.
   *
   * @param fieldType the field type
   * @return the registered comparator
   */
  public Comparator<?> getComparatorForDualType(Class<?> fieldType) {
    return getComparatorForDualType(fieldType, null);
  }

  private Comparator<?> getComparatorForDualType(Class<?> fieldType, Class<?> otherFieldType) {
    return typeComparators.getComparatorForDualTypes(fieldType, otherFieldType);
  }

  @SuppressWarnings("rawtypes")
  Comparator getComparator(DualValue dualValue) {
    Class expectedFieldType = dualValue.expected != null ? dualValue.expected.getClass() : null;
    Class actualFieldType = dualValue.actual != null ? dualValue.actual.getClass() : expectedFieldType;
    Comparator typeComparator = getComparatorForDualType(actualFieldType, expectedFieldType);
    if (typeComparator == null) typeComparator = getComparatorForDualType(actualFieldType);
    return typeComparator;
  }

  /**
   * Checks whether a custom message is registered for a type.
   *
   * @param fieldType the field type
   * @return whether a custom message is registered
   */
  public boolean hasCustomMessageForType(Class<?> fieldType) {
    return typeMessages.hasMessageForType(fieldType);
  }

  /**
   * Returns the custom message registered for a type.
   *
   * @param fieldType the field type
   * @return the registered message
   */
  public String getMessageForType(Class<?> fieldType) {
    return typeMessages.getMessageForType(fieldType);
  }

  /**
   * Returns the type comparator registry.
   *
   * @return the type comparators
   */
  public TypeComparators getTypeComparators() {
    return typeComparators;
  }

  /**
   * Returns comparators registered by type pair.
   *
   * @return the type comparator entries
   */
  public Stream<Entry<DualClass<?, ?>, Comparator<?>>> comparatorByTypes() {
    return typeComparators.comparatorByTypes();
  }

  /**
   * Returns whether actual null fields are ignored.
   *
   * @return whether actual null fields are ignored
   */
  public boolean getIgnoreAllActualNullFields() {
    return ignoreAllActualNullFields;
  }

  /**
   * Returns whether expected null fields are ignored.
   *
   * @return whether expected null fields are ignored
   */
  public boolean getIgnoreAllExpectedNullFields() {
    return ignoreAllExpectedNullFields;
  }

  /**
   * Returns whether missing compared fields are ignored.
   *
   * @return whether missing fields are ignored
   */
  public boolean getIgnoreNonExistentComparedFields() {
    return ignoreNonExistentComparedFields;
  }

  /**
   * Returns whether transient fields are ignored.
   *
   * @return whether transient fields are ignored
   */
  public boolean getIgnoreTransientFields() {
    return introspectionStrategy.shouldIgnoreTransientFields();
  }

  /**
   * Makes the recursive comparison to ignore <a href="https://docs.oracle.com/javase/specs/jvms/se6/html/Concepts.doc.html#18858">transient</a> fields.
   * <p>
   * See {@link RecursiveComparisonAssert#ignoringTransientFields()} for examples.
   */
  public void ignoreTransientFields() {
    introspectionStrategy.ignoreTransientFields();
  }

  /**
   * Returns whether all overridden equals methods are ignored.
   *
   * @return whether overridden equals methods are ignored
   */
  public boolean getIgnoreAllOverriddenEquals() {
    return ignoreAllOverriddenEquals;
  }

  /// Sets whether actual empty optional fields are ignored in the recursive comparison.
  ///
  /// See [org.assertj.core.api.RecursiveComparisonAssert#ignoringActualNullFields()] for code examples.
  ///
  /// @param ignoringAllActualEmptyOptionalFields whether to ignore actual empty optional fields in the recursive
  ///          comparison
  public void setIgnoreAllActualEmptyOptionalFields(boolean ignoringAllActualEmptyOptionalFields) {
    this.ignoreAllActualEmptyOptionalFields = ignoringAllActualEmptyOptionalFields;
  }

  /**
   * Returns whether actual empty optional fields are ignored.
   *
   * @return whether actual empty optional fields are ignored
   */
  public boolean getIgnoreAllActualEmptyOptionalFields() {
    return ignoreAllActualEmptyOptionalFields;
  }

  /// Sets whether actual null fields are ignored in the recursive comparison.
  ///
  /// See [org.assertj.core.api.RecursiveComparisonAssert#ignoringActualNullFields()] for code examples.
  ///
  /// @param ignoreAllActualNullFields whether to ignore actual null fields in the recursive comparison
  public void setIgnoreAllActualNullFields(boolean ignoreAllActualNullFields) {
    this.ignoreAllActualNullFields = ignoreAllActualNullFields;
  }

  /// Sets whether expected null fields are ignored in the recursive comparison.
  ///
  /// See [org.assertj.core.api.RecursiveComparisonAssert#ignoringExpectedNullFields()] for code examples.
  ///
  /// @param ignoreAllExpectedNullFields whether to ignore expected null fields in the recursive comparison
  public void setIgnoreAllExpectedNullFields(boolean ignoreAllExpectedNullFields) {
    this.ignoreAllExpectedNullFields = ignoreAllExpectedNullFields;
  }

  /**
   * Sets whether fields that don't exist in the object should be ignored in the recursive comparison.
   * <p>
   * This is useful when comparing polymorphic objects where some fields might not exist in all subtypes.
   * <p>
   * See {@link RecursiveComparisonAssert#ignoringNonExistentComparedFields()} for code examples.
   *
   * @param ignoreNonExistentComparedFields whether to ignore non-existent fields in the recursive comparison
   */
  public void setIgnoreNonExistentComparedFields(boolean ignoreNonExistentComparedFields) {
    this.ignoreNonExistentComparedFields = ignoreNonExistentComparedFields;
  }

  /**
   * Adds the given fields and their subfields to the set of fields from the object under test to compare (no other fields will be compared).
   * <p>
   * The fields are specified by name, not by value, you can specify {@code person.name} but not {@code "Jack"} as {@code "Jack"} is not a field value.
   * <p>
   * Specifying a field will make all its subfields to be compared, for example specifying {@code person} will lead to compare {@code person.name}, {@code person.address} ...
   * on the other hand if you specify {@code person.name}, {@code person} won't be compared but {@code person.name} will be.
   * <p>
   * See {@link RecursiveComparisonAssert#comparingOnlyFields(String...) RecursiveComparisonAssert#comparingOnlyFields(String...)} for examples.
   * <p>
   * Note that the recursive comparison checks whether the fields actually exist and throws an {@link IllegalArgumentException} if some of them don't,
   * this is done to catch typos.
   *
   * @param fieldNamesToCompare the fields of the object under test to compare in the comparison.
   */
  public void compareOnlyFields(String... fieldNamesToCompare) {
    Stream.of(fieldNamesToCompare).map(FieldLocation::new).forEach(comparedFields::add);
  }

  /// Adds the given fields of types and their subfields to the set of fields from the object under test to compare
  /// (fields of other types will not be compared).
  ///
  /// Specifying a field of type will make all its subfields to be compared, for example specifying `Person` will lead
  /// to compare `Person.name`, `Person.address` ...
  ///
  /// See
  /// [RecursiveComparisonAssert#comparingOnlyFieldsOfTypes(Class...)][org.assertj.core.api.RecursiveComparisonAssert#comparingOnlyFieldsOfTypes(Class...)]
  /// for examples.
  ///
  /// @param typesToCompare the types to compare in the recursive comparison.
  public void compareOnlyFieldsOfTypes(Class<?>... typesToCompare) {
    stream(typesToCompare).map(AbstractRecursiveOperationConfiguration::asWrapperIfPrimitiveType)
                          .forEach(comparedTypes::add);
  }

  /// Returns the set of fields to compare from the object under test (no other fields will be compared).
  ///
  /// @return the set of fields from the object under test to compare.
  public Set<FieldLocation> getComparedFields() {
    return comparedFields;
  }

  boolean someComparedFieldsWereSpecified() {
    return !comparedFields.isEmpty();
  }

  /**
   * Checks whether a location is a compared field or its child.
   *
   * @param currentFieldLocation the field location
   * @return whether the location is included by compared fields
   */
  public boolean isOrIsChildOfAnyComparedFields(FieldLocation currentFieldLocation) {
    return comparedFields.stream()
                         .anyMatch(comparedField -> comparedField.equals(currentFieldLocation)
                                                    || comparedField.hasChild(currentFieldLocation));
  }

  /// Returns the set of type to compare from the object under test (fields of other types will not be compared).
  ///
  /// @return the set of types from the object under test to compare.
  public Set<Class<?>> getComparedTypes() {
    return comparedTypes;
  }

  /// Force a recursive comparison on all fields (except java types).
  ///
  /// See [org.assertj.core.api.RecursiveComparisonAssert#ignoringAllOverriddenEquals()] for examples.
  public void ignoreAllOverriddenEquals() {
    ignoreAllOverriddenEquals = true;
  }

  /// Force a recursive comparison on all fields (except java types).
  ///
  /// See [org.assertj.core.api.RecursiveComparisonAssert#usingOverriddenEquals()] for examples.
  public void useOverriddenEquals() {
    ignoreAllOverriddenEquals = false;
  }

  /// Adds the given fields to the list of fields to force a recursive comparison on.
  ///
  /// See
  /// [RecursiveComparisonAssert#ignoringOverriddenEqualsForFields(String...)][org.assertj.core.api.RecursiveComparisonAssert#ignoringOverriddenEqualsForFields(String...)]
  /// for examples.
  ///
  /// @param fields the fields to force a recursive comparison on.
  public void ignoreOverriddenEqualsForFields(String... fields) {
    List<String> fieldLocations = list(fields);
    ignoredOverriddenEqualsForFields.addAll(fieldLocations);
  }

  /// Adds the given regexes to the list of regexes used find the fields to force a recursive comparison on.
  ///
  /// See
  /// [RecursiveComparisonAssert#ignoringOverriddenEqualsForFieldsMatchingRegexes(String...)][org.assertj.core.api.RecursiveComparisonAssert#ignoringOverriddenEqualsForFieldsMatchingRegexes(String...)]
  /// for examples.
  ///
  /// @param regexes regexes used to specify the fields we want to force a recursive comparison on.
  public void ignoreOverriddenEqualsForFieldsMatchingRegexes(String... regexes) {
    ignoredOverriddenEqualsForFieldsMatchingRegexes.addAll(Stream.of(regexes)
                                                                 .map(Pattern::compile)
                                                                 .toList());
  }

  /// Adds the given types to the list of types to force a recursive comparison on.
  ///
  /// See
  /// [RecursiveComparisonAssert#ignoringOverriddenEqualsForTypes(Class...)][org.assertj.core.api.RecursiveComparisonAssert#ignoringOverriddenEqualsForTypes(Class...)]
  /// for examples.
  ///
  /// @param types the types to the list of types to force a recursive comparison on.
  public void ignoreOverriddenEqualsForTypes(Class<?>... types) {
    ignoredOverriddenEqualsForTypes.addAll(list(types));
  }

  /**
   * Returns whether collection order is ignored.
   *
   * @return whether collection order is ignored
   */
  public boolean getIgnoreCollectionOrder() {
    return ignoreCollectionOrder;
  }

  /**
   * Sets whether to ignore array order in the comparison.
   * <p>
   * <b>Important:</b> ignoring array order has a high performance cost because each element of the actual array must
   * be compared to each element of the expected array which is a O(n&sup2;) operation. For example with an array of 100
   * elements, the number of comparisons is 100x100 = 10 000!
   * <p>
   * See {@link RecursiveComparisonAssert#ignoringArrayOrder()} for code examples.
   *
   * @param ignoreArrayOrder whether to ignore array order in the comparison.
   */
  public void ignoreArrayOrder(boolean ignoreArrayOrder) {
    this.ignoreArrayOrder = ignoreArrayOrder;
  }

  /**
   * Sets whether to ignore collection order in the comparison.
   * <p>
   * <b>Important:</b> ignoring collection order has a high performance cost because each element of the actual collection must
   * be compared to each element of the expected collection which is a O(n&sup2;) operation. For example with a collection of 100
   * elements, the number of comparisons is 100x100 = 10 000!
   * <p>
   * See {@link RecursiveComparisonAssert#ignoringCollectionOrder()} for code examples.
   *
   * @param ignoreCollectionOrder whether to ignore collection order in the comparison.
   */
  public void ignoreCollectionOrder(boolean ignoreCollectionOrder) {
    this.ignoreCollectionOrder = ignoreCollectionOrder;
  }

  /// Adds the given fields to the list fields from the object under test to ignore collection order in the recursive
  /// comparison.
  ///
  /// **Important:** ignoring collection order has a high performance cost because each element of the actual collection
  /// must be compared to each element of the expected collection which is a O(n²) operation. For example with a
  /// collection of 100 elements, the number of comparisons is 100x100 = 10 000!
  ///
  /// See
  /// [RecursiveComparisonAssert#ignoringCollectionOrderInFields(String...)][org.assertj.core.api.RecursiveComparisonAssert#ignoringCollectionOrderInFields(String...)]
  /// for examples.
  ///
  /// @param fieldsToIgnoreCollectionOrder the fields of the object under test to ignore collection order in the
  ///          comparison.
  public void ignoreCollectionOrderInFields(String... fieldsToIgnoreCollectionOrder) {
    List<String> fieldLocations = list(fieldsToIgnoreCollectionOrder);
    ignoredCollectionOrderInFields.addAll(fieldLocations);
  }

  /// Returns the list fields from the object under test to ignore collection order in the recursive comparison.
  ///
  /// @return the list fields from the object under test to ignore collection order in the recursive comparison.
  public Set<String> getIgnoredCollectionOrderInFields() {
    return ignoredCollectionOrderInFields;
  }

  /// Adds the given regexes to the list of regexes used to find the object under test fields to ignore collection order
  /// in the recursive comparison.
  ///
  /// See
  /// [RecursiveComparisonAssert#ignoringCollectionOrderInFieldsMatchingRegexes(String...)][org.assertj.core.api.RecursiveComparisonAssert#ignoringCollectionOrderInFieldsMatchingRegexes(String...)]
  /// for examples.
  ///
  /// @param regexes regexes used to find the object under test fields to ignore collection order in the comparison.
  public void ignoreCollectionOrderInFieldsMatchingRegexes(String... regexes) {
    ignoredCollectionOrderInFieldsMatchingRegexes.addAll(Stream.of(regexes)
                                                               .map(Pattern::compile)
                                                               .toList());
  }

  /// Returns the list of regexes used to find the object under test fields to ignore collection order in the recursive
  /// comparison.
  ///
  /// @return the list of regexes used to find the object under test fields to ignore collection order in the recursive
  ///         comparison.
  public List<Pattern> getIgnoredCollectionOrderInFieldsMatchingRegexes() {
    return ignoredCollectionOrderInFieldsMatchingRegexes;
  }

  /**
   * Returns whether null and empty iterables are treated as equal.
   *
   * @return whether null and empty iterables are treated as equal
   */
  public boolean isTreatingNullAndEmptyIterablesAsEqualEnabled() {
    return treatNullAndEmptyIterablesAsEqual;
  }

  /**
   * Makes the recursive comparison to consider empty and null iterables as equal.
   * <p>
   * See {@link RecursiveComparisonAssert#treatingNullAndEmptyIterablesAsEqual()} for examples.
   */
  public void treatNullAndEmptyIterablesAsEqual() {
    treatNullAndEmptyIterablesAsEqual = true;
  }

  /**
   * Registers the given {@link Comparator} to compare the fields with the given type.
   * <p>
   * Comparators registered with this method have less precedence than comparators registered with
   * {@link #registerComparatorForFields(Comparator, String...)}.
   * <p>
   * Note that registering a {@link Comparator} for a given type will override the previously registered BiPredicate/Comparator (if any).
   * <p>
   * See {@link RecursiveComparisonAssert#withComparatorForType(Comparator, Class)} for examples.
   *
   * @param <T>        the class type to register a comparator for
   * @param comparator the {@link java.util.Comparator Comparator} to use to compare the given type
   * @param type       the type to be compared with the given comparator.
   * @throws NullPointerException if the given comparator is null.
   */
  public <T> void registerComparatorForType(Comparator<? super T> comparator, Class<T> type) {
    requireNonNull(comparator, "Expecting a non null Comparator");
    typeComparators.registerComparator(type, comparator);
  }

  /**
   * Registers the given {@link BiPredicate} to compare the fields with the given type.
   * <p>
   * BiPredicates specified with this method have less precedence than the ones registered with
   * {@link #registerEqualsForTypes(BiPredicate, Class, Class)}, {@link #registerEqualsForFields(BiPredicate, String...)}
   * or comparators registered with {@link #registerComparatorForFields(Comparator, String...)}.
   * <p>
   * Note that registering a {@link BiPredicate} for a given type will override the previously registered BiPredicate/Comparator (if any).
   * <p>
   * See {@link RecursiveComparisonAssert#withEqualsForType(BiPredicate, Class)} for examples.
   *
   * @param <T>    the class type to register a comparator for
   * @param equals the equals implementation to compare the given type
   * @param type   the type to be compared with the given equals implementation .
   * @throws NullPointerException if the given BiPredicate is null.
   * @since 3.17.0
   */
  @SuppressWarnings("unchecked")
  public <T> void registerEqualsForType(BiPredicate<? super T, ? super T> equals, Class<T> type) {
    registerComparatorForType(toComparator(equals), type);
  }

  /**
   * Registers the given {@link BiPredicate} to compare the fields with the given types.
   * <p>
   * BiPredicates specified with this method have less precedence than the ones registered with
   * {@link #registerEqualsForFields(BiPredicate, String...)}
   * or comparators registered with {@link #registerComparatorForFields(Comparator, String...)}.
   * <p>
   * Note that registering a {@link BiPredicate} for a given types will override the previously registered BiPredicate/Comparator (if any).
   * <p>
   * See {@link RecursiveComparisonAssert#withEqualsForTypes(BiPredicate, Class, Class)} for examples.
   *
   * @param <T>       the class of the left element to register a comparator for
   * @param <U>       the class of the right element to register a comparator for
   * @param equals    the equals implementation to compare the given type
   * @param type      the type of the left element to be compared with the given equals implementation.
   * @param otherType the type of right left element to be compared with the given equals implementation.
   * @throws NullPointerException if the given BiPredicate is null.
   */
  @SuppressWarnings("unchecked")
  public <T, U> void registerEqualsForTypes(BiPredicate<? super T, ? super U> equals, Class<T> type, Class<U> otherType) {
    requireNonNull(equals, "Expecting a non null BiPredicate");
    typeComparators.registerComparator(type, otherType, toComparator(equals));
  }

  /**
   * Registers the given {@link Comparator} to compare the fields at the given locations.
   * <p>
   * The fields must be specified from the root object, for example if {@code Foo} has a {@code Bar} field and both have an {@code id} field,
   * one can register a comparator for Foo and Bar's {@code id} by calling:
   * <pre><code class='java'> registerComparatorForFields(idComparator, "foo.id", "foo.bar.id")</code></pre>
   * <p>
   * Comparators registered with this method have precedence over comparators registered with {@link #registerComparatorForType(Comparator, Class)}.
   * <p>
   * Note that registering a {@link Comparator} for a given field will override the previously registered BiPredicate/Comparator (if any).
   * <p>
   * See {@link RecursiveComparisonAssert#withComparatorForFields(Comparator, String...) RecursiveComparisonAssert#withComparatorForFields(Comparator, String...)} for examples.
   *
   * @param comparator     the {@link java.util.Comparator Comparator} to use to compare the given field
   * @param fieldLocations the locations from the root object of the fields the comparator should be used for
   * @throws NullPointerException if the given comparator is null.
   */
  public void registerComparatorForFields(Comparator<?> comparator, String... fieldLocations) {
    requireNonNull(comparator, "Expecting a non null Comparator");
    Stream.of(fieldLocations).forEach(fieldLocation -> fieldComparators.registerComparator(fieldLocation, comparator));
  }

  /**
   * Registers the given {@link BiPredicate} to compare the fields at the given locations.
   * <p>
   * The fields must be specified from the root object, for example if {@code Foo} has a {@code Bar} field and both have an {@code id} field,
   * one can register a BiPredicate for Foo and Bar's {@code id} by calling:
   * <pre><code class='java'> registerEqualsForFields(idBiPredicate, "foo.id", "foo.bar.id")</code></pre>
   * <p>
   * BiPredicates registered with this method have precedence over the ones registered with {@link #registerEqualsForType(BiPredicate, Class)}
   * or the comparators registered with {@link #registerComparatorForType(Comparator, Class)}.
   * <p>
   * Note that registering a {@link BiPredicate} for a given field will override the previously registered BiPredicate/Comparator (if any).
   * <p>
   * See {@link RecursiveComparisonAssert#withEqualsForFields(BiPredicate, String...) RecursiveComparisonAssert#withEqualsForFields(BiPredicate, String...)} for examples.
   *
   * @param equals         the equals implementation to compare the given fields.
   * @param fieldLocations the locations from the root object of the fields the comparator should be used for
   * @throws NullPointerException if the given BiPredicate is null.
   * @since 3.17.0
   */
  public void registerEqualsForFields(BiPredicate<?, ?> equals, String... fieldLocations) {
    registerComparatorForFields(toComparator(equals), fieldLocations);
  }

  /**
   * Allows to register a {@link BiPredicate} to compare fields whose location matches the given regexes.
   * A typical usage is to compare double/float fields with a given precision.
   * <p>
   * The fields are evaluated from the root object, for example if {@code Foo} has a {@code Bar} field and both have an {@code id} field,
   * one can register a BiPredicate for Foo and Bar's {@code id} by calling:
   * <pre><code class='java'> registerEqualsForFieldsMatchingRegexes(idBiPredicate, ".*id")</code></pre>
   * or
   * <pre><code class='java'> registerEqualsForFieldsMatchingRegexes(idBiPredicate, "foo.*id")</code></pre>
   * <p>
   * BiPredicates registered with this method have precedence over the ones registered with {@link #registerEqualsForType(BiPredicate, Class)}
   * or the comparators registered with {@link #registerComparatorForType(Comparator, Class)} but don't have precedence over the
   * ones registered with exact location match: {@link #registerEqualsForFields(BiPredicate, String...)} or {@link #registerComparatorForFields(Comparator, String...)}
   * <p>
   * If registered regexes for different {@link BiPredicate} match a given field, the latest registered regexes {@link BiPredicate} wins.
   * <p>
   * Example: see {@link RecursiveComparisonAssert#withEqualsForFieldsMatchingRegexes(BiPredicate, String...)}
   *
   * @param equals  the {@link BiPredicate} to use to compare the fields matching the given regexes
   * @param regexes the regexes from the root object of the fields location the BiPredicate should be used for
   * @throws NullPointerException if the given BiPredicate is null.
   * @since 3.24.0
   */
  public void registerEqualsForFieldsMatchingRegexes(BiPredicate<?, ?> equals, String... regexes) {
    fieldComparators.registerComparatorForFieldsMatchingRegexes(regexes, toComparator(equals));
  }

  /**
   * Registers the giving message which would be shown when differences in the given fields while comparison occurred.
   * <p>
   * The fields must be specified from the root object, for example if {@code Foo} has a {@code Bar} field and both
   * have an {@code id} field, one can register a message for Foo and Bar's {@code id} by calling:
   * <pre><code class='java'> registerErrorMessageForFields("some message", "foo.id", "foo.bar.id")</code></pre>
   * <p>
   * Messages registered with this method have precedence over the ones registered with {@link #registerErrorMessageForType(String, Class)}.
   * <p>
   * In case of {@code null} as message the default error message will be used (See {@link ComparisonDifference#DEFAULT_TEMPLATE}).
   *
   * @param message        the error message that will be thrown when comparison error occurred
   * @param fieldLocations the field locations the error message should be used for
   */
  public void registerErrorMessageForFields(String message, String... fieldLocations) {
    Stream.of(fieldLocations).forEach(fieldLocation -> fieldMessages.registerMessage(fieldLocation, message));
  }

  /**
   * Registers the giving message which would be shown when differences for the giving type while comparison
   * occurred.
   * <p>
   * Message registered with this method have less precedence than the ones registered with {@link #registerErrorMessageForFields(String, String...)}.
   * <p>
   * In case of {@code null} as message the default error message will be used (See {@link ComparisonDifference#DEFAULT_TEMPLATE}).
   *
   * @param message the error message that will be thrown when comparison error occurred
   * @param clazz   the type the error message should be used for
   */
  public void registerErrorMessageForType(String message, Class<?> clazz) {
    typeMessages.registerMessage(clazz, message);
  }

  /**
   * Sets whether the recursive comparison will fail whenever actual and expected have different types (the same applies for each field).
   * <p>
   * See {@link RecursiveComparisonAssert#withStrictTypeChecking()} for code examples.
   *
   * @param strictTypeChecking whether the recursive comparison will fail when actual's type is not equal to expected's type.
   */
  public void strictTypeChecking(boolean strictTypeChecking) {
    this.strictTypeChecking = strictTypeChecking;
  }

  /**
   * Returns whether strict type checking is enabled.
   *
   * @return whether strict type checking is enabled
   */
  public boolean isInStrictTypeCheckingMode() {
    return strictTypeChecking;
  }

  /**
   * Returns types whose overridden equals methods are ignored.
   *
   * @return the configured types
   */
  public List<Class<?>> getIgnoredOverriddenEqualsForTypes() {
    return ignoredOverriddenEqualsForTypes;
  }

  /**
   * Returns fields whose overridden equals methods are ignored.
   *
   * @return the configured field paths
   */
  public List<String> getIgnoredOverriddenEqualsForFields() {
    return ignoredOverriddenEqualsForFields;
  }

  /**
   * Returns field patterns whose overridden equals methods are ignored.
   *
   * @return the configured field patterns
   */
  public List<Pattern> getIgnoredOverriddenEqualsForFieldsMatchingRegexes() {
    return ignoredOverriddenEqualsForFieldsMatchingRegexes;
  }

  /**
   * Returns comparators registered by field path.
   *
   * @return the field comparator entries
   */
  public Stream<Entry<String, Comparator<?>>> comparatorByFields() {
    return fieldComparators.comparatorByFields();
  }

  /**
   * Returns the recursive comparison introspection strategy.
   *
   * @return the introspection strategy
   */
  public RecursiveComparisonIntrospectionStrategy getIntrospectionStrategy() {
    return introspectionStrategy;
  }

  /**
   * Defines how objects are introspected in the recursive comparison.
   * <p>
   * Default to {@link LegacyRecursiveComparisonIntrospectionStrategy}.
   *
   * @param introspectionStrategy the {@link RecursiveComparisonIntrospectionStrategy} to use
   */
  public void setIntrospectionStrategy(RecursiveComparisonIntrospectionStrategy introspectionStrategy) {
    this.introspectionStrategy = introspectionStrategy;
  }

  /// Allows the recursive comparison to compare an enum field against a string field.
  ///
  /// See [org.assertj.core.api.RecursiveComparisonAssert#withEnumStringComparison()] for code examples.
  ///
  /// @param compareEnumAgainstString whether to allow the recursive comparison to compare enum field against string
  ///          field.
  public void allowComparingEnumAgainstString(boolean compareEnumAgainstString) {
    this.compareEnumAgainstString = compareEnumAgainstString;
  }

  /**
   * Returns whether enums may be compared with strings.
   *
   * @return whether enum-to-string comparison is allowed
   */
  public boolean isComparingEnumAgainstStringAllowed() {
    return this.compareEnumAgainstString;
  }

  @Override
  public String toString() {
    return multiLineDescription(CONFIGURATION_PROVIDER.representation());
  }

  @Override
  public int hashCode() {
    return java.util.Objects.hash(fieldComparators, ignoreAllActualEmptyOptionalFields, ignoreAllActualNullFields,
                                  ignoreAllExpectedNullFields, ignoreNonExistentComparedFields, ignoreAllOverriddenEquals,
                                  ignoredCollectionOrderInFields, ignoredCollectionOrderInFieldsMatchingRegexes,
                                  getIgnoredFields(), getIgnoredFieldsRegexes(), ignoredOverriddenEqualsForFields,
                                  ignoredOverriddenEqualsForTypes, ignoredOverriddenEqualsForFieldsMatchingRegexes,
                                  getIgnoredTypes(), strictTypeChecking, typeComparators, comparedFields, comparedTypes,
                                  fieldMessages, typeMessages, compareEnumAgainstString, ignoreArrayOrder);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (obj == null) return false;
    if (getClass() != obj.getClass()) return false;
    RecursiveComparisonConfiguration other = (RecursiveComparisonConfiguration) obj;
    return java.util.Objects.equals(fieldComparators, other.fieldComparators)
           && ignoreAllActualEmptyOptionalFields == other.ignoreAllActualEmptyOptionalFields
           && ignoreAllActualNullFields == other.ignoreAllActualNullFields
           && ignoreAllExpectedNullFields == other.ignoreAllExpectedNullFields
           && ignoreNonExistentComparedFields == other.ignoreNonExistentComparedFields
           && ignoreAllOverriddenEquals == other.ignoreAllOverriddenEquals
           && ignoreCollectionOrder == other.ignoreCollectionOrder
           && ignoreArrayOrder == other.ignoreArrayOrder
           && java.util.Objects.equals(ignoredCollectionOrderInFields, other.ignoredCollectionOrderInFields)
           && java.util.Objects.equals(getIgnoredFields(), other.getIgnoredFields())
           && java.util.Objects.equals(comparedFields, other.comparedFields)
           && java.util.Objects.equals(comparedTypes, other.comparedTypes)
           && java.util.Objects.equals(getIgnoredFieldsRegexes(), other.getIgnoredFieldsRegexes())
           && java.util.Objects.equals(ignoredOverriddenEqualsForFields, other.ignoredOverriddenEqualsForFields)
           && java.util.Objects.equals(ignoredOverriddenEqualsForTypes, other.ignoredOverriddenEqualsForTypes)
           && java.util.Objects.equals(ignoredOverriddenEqualsForFieldsMatchingRegexes,
                                       other.ignoredOverriddenEqualsForFieldsMatchingRegexes)
           && java.util.Objects.equals(getIgnoredTypes(), other.getIgnoredTypes())
           && strictTypeChecking == other.strictTypeChecking
           && java.util.Objects.equals(typeComparators, other.typeComparators)
           && java.util.Objects.equals(ignoredCollectionOrderInFieldsMatchingRegexes,
                                       other.ignoredCollectionOrderInFieldsMatchingRegexes)
           && java.util.Objects.equals(fieldMessages, other.fieldMessages)
           && java.util.Objects.equals(typeMessages, other.typeMessages);
  }

  /**
   * Returns a multiline description of this configuration.
   *
   * @param representation the representation used to format values
   * @return the configuration description
   */
  public String multiLineDescription(Representation representation) {
    StringBuilder description = new StringBuilder();
    describeIgnoreAllActualNullFields(description);
    describeIgnoreAllActualEmptyOptionalFields(description);
    describeIgnoreAllExpectedNullFields(description);
    describeIgnoreNonExistentFields(description);
    describeComparedFields(description);
    describeComparedTypes(description);
    describeIgnoredFields(description);
    describeIgnoredFieldsRegexes(description);
    describeIgnoredTypes(description);
    describeIgnoreTransientFields(description);
    describeIgnoredTypesRegexes(description);
    describeOverriddenEqualsMethodsUsage(description, representation);
    describeIgnoreArrayOrder(description);
    describeIgnoreCollectionOrder(description);
    describeIgnoredCollectionOrderInFields(description);
    describeIgnoredCollectionOrderInFieldsMatchingRegexes(description);
    describeTreatingNullAndEmptyIterablesAsEqual(description);
    describeRegisteredComparatorByTypes(description);
    describeRegisteredComparatorForFields(description);
    describeTypeCheckingStrictness(description);
    describeRegisteredErrorMessagesForFields(description);
    describeRegisteredErrorMessagesForTypes(description);
    describeIntrospectionStrategy(description);
    describeCompareEnumAgainstString(description);
    return description.toString();
  }

  /**
   * Checks whether a dual value should not be evaluated.
   *
   * @param dualValue the dual value
   * @return whether evaluation should be skipped
   */
  public boolean shouldNotEvaluate(DualValue dualValue) {
    // don't use the scope of the value: it is only determined once whereas this configuration can change between two calls
    return shouldIgnore(dualValue) || dualValue.hasAncestor(this::shouldIgnore);
  }

  /**
   * Checks whether a dual value should be ignored.
   *
   * @param dualValue the dual value
   * @return whether the dual value should be ignored
   */
  public boolean shouldIgnore(DualValue dualValue) {
    return shouldIgnoreFieldBasedOnFieldLocation(dualValue.fieldLocation)
           || shouldIgnoreFieldBasedOnFieldValue(dualValue);
  }

  private boolean shouldBeCompared(DualValue dualValue) {
    // no restriction on compared fields => everything must be compared
    if (comparedFields.isEmpty()) return true;
    return comparedFields.stream().anyMatch(matchesComparedField(dualValue.fieldLocation));
  }

  private static Predicate<FieldLocation> matchesComparedField(FieldLocation field) {
    // a field f must be compared if any compared fields is f itself (obviously), a parent of f or a child of f.
    // - "name.first" must be compared if "name" is a compared field so will other "name" subfields like "name.last"
    // - "name" must be compared if "name.first" is a compared field otherwise "name" is ignored and "name.first" too
    return comparedField -> field.isRoot() // always compare root!
                            || field.exactlyMatches(comparedField)
                            || field.hasParent(comparedField) // ex: field "name.first" and "name" compared field
                            || field.hasChild(comparedField); // ex: field "name" and "name.first" compared field
  }

  /**
   * Returns actual child node names eligible for comparison.
   *
   * @param dualValue the parent dual value
   * @return the actual child node names
   */
  public Set<String> getActualChildrenNodeNamesToCompare(DualValue dualValue) {
    Set<String> actualChildrenNodeNames = getChildrenNodeNamesOf(dualValue.actual);
    // if we have some compared types, we can't discard any fields since they could have fields we need to compare.
    // we could evaluate the whole graphs to figure that but that would be bad performance wise so add everything but the
    // ignored fields, differences on fields not to compare are dropped later on according to their scope.
    if (hasComparedTypes()) {
      // only read the field values if needed: expected might not have all the actual fields, in that case they are not compared
      // and reading them could fail, ex: a getter of an entity throwing an exception when the entity is compared to a DTO.
      boolean valuesMatter = hasIgnoredFieldValuesRules();
      return actualChildrenNodeNames.stream()
                                    .filter(fieldName -> !shouldIgnoreFieldBasedOnFieldLocation(dualValue.fieldLocation.field(fieldName)))
                                    .filter(fieldName -> !valuesMatter
                                                         || !shouldIgnoreFieldBasedOnFieldValue(dualValueForField(dualValue,
                                                                                                                  fieldName)))
                                    .collect(toSet());
    }
    // we are doing the same as shouldIgnore(DualValue dualValue) but in two steps for performance reasons:
    // - we filter first ignored nodes by names that don't need building DualValues
    // - then we filter field DualValues with the remaining criteria that need to get the node value
    // DualValues are built by introspecting node values which is expensive.
    return actualChildrenNodeNames.stream()
                                  // evaluate field name ignoring criteria on dualValue field location + field name
                                  .filter(fieldName -> !shouldIgnoreFieldBasedOnFieldLocation(dualValue.fieldLocation.field(fieldName)))
                                  .map(fieldName -> dualValueForField(dualValue, fieldName))
                                  // evaluate field value ignoring criteria
                                  .filter(fieldDualValue -> !shouldIgnoreFieldBasedOnFieldValue(fieldDualValue))
                                  .filter(this::shouldBeCompared)
                                  // back to field name
                                  .map(DualValue::getFieldName)
                                  .filter(fieldName -> !fieldName.isEmpty())
                                  .collect(toSet());
  }

  Set<String> getChildrenNodeNamesOf(Object instance) {
    return introspectionStrategy.getChildrenNodeNamesOf(instance);
  }

  Object getValue(String name, Object instance) {
    return introspectionStrategy.getChildNodeValue(name, instance);
  }

  // non accessible stuff

  private boolean shouldIgnoreFieldBasedOnFieldValue(DualValue dualValue) {
    return matchesAnIgnoredNullField(dualValue)
           || matchesAnIgnoredFieldType(dualValue)
           || matchesAnIgnoredEmptyOptionalField(dualValue);
  }

  // true if we need the value of a field to know whether it is ignored
  private boolean hasIgnoredFieldValuesRules() {
    return ignoreAllActualNullFields || ignoreAllExpectedNullFields || ignoreAllActualEmptyOptionalFields
           || !getIgnoredTypes().isEmpty() || !getIgnoredTypesRegexes().isEmpty();
  }

  private boolean shouldIgnoreFieldBasedOnFieldLocation(FieldLocation fieldLocation) {
    return matchesAnIgnoredField(fieldLocation) || matchesAnIgnoredFieldRegex(fieldLocation);
  }

  private DualValue dualValueForField(DualValue parentDualValue, String fieldName) {
    Object actualFieldValue = getValue(fieldName, parentDualValue.actual);
    // no guarantees we have a field in expected named as fieldName
    Object expectedFieldValue;
    try {
      expectedFieldValue = getValue(fieldName, parentDualValue.expected);
    } catch (@SuppressWarnings("unused") Exception e) {
      // set the field to null to express it is absent, this not 100% accurate as the value could be null,
      // but it works to evaluate if dualValue should be ignored with matchesAnIgnoredFieldType
      expectedFieldValue = null;
    }
    FieldLocation fieldLocation = parentDualValue.fieldLocation.field(fieldName);
    return new DualValue(fieldLocation, actualFieldValue, expectedFieldValue, parentDualValue);
  }

  boolean hasCustomComparator(DualValue dualValue) {
    String fieldName = dualValue.getConcatenatedPath();
    if (hasComparatorForField(fieldName)) return true;
    if (dualValue.actual == null && dualValue.expected == null) return false;
    Class<?> expectedType = dualValue.expected != null ? dualValue.expected.getClass() : null;
    // use expected type when actual is null, we assume here as best effort that actual and expected have the same type
    // even though it's not true as we can compare object of different types.
    Class<?> actualType = dualValue.actual != null ? dualValue.actual.getClass() : expectedType;
    return hasComparatorForDualTypes(actualType, expectedType) || hasComparatorForType(actualType);
  }

  /**
   * Checks whether overridden equals should be ignored for a dual value.
   *
   * @param dualValue the dual value
   * @return whether overridden equals should be ignored
   */
  public boolean shouldIgnoreOverriddenEqualsOf(DualValue dualValue) {
    // root objects are not compared with equals as it makes the recursive comparison pointless (use isEqualsTo instead)
    if (dualValue.fieldLocation.isRoot()) return true;
    // we must compare java basic types otherwise the recursive comparison loops infinitely!
    if (dualValue.isActualJavaType()) return false;
    // enums don't have fields, comparing them field by field makes no sense; we need to use equals, which is overridden and final
    if (dualValue.isActualAnEnum()) return false;
    return !shouldHonorOverriddenEquals(dualValue);
  }

  /**
   * Checks whether overridden equals should be honored for a dual value.
   *
   * @param dualValue the dual value
   * @return whether overridden equals should be honored
   */
  public boolean shouldHonorOverriddenEquals(DualValue dualValue) {
    // root objects are not compared with equals as it makes the recursive comparison pointless (use isEqualsTo instead)
    if (dualValue.fieldLocation.isRoot() && !dualValue.isKeyMapDualValue()) return false;
    // we must only honor overridden equals on compared fields if any, we need to introspect recursively non compared
    // fields in case a direct or indirect child is a compared field
    if (someComparedFieldsWereSpecified() && isNotAComparedField(dualValue)) {
      return false;
    }
    return !ignoreAllOverriddenEquals
           && !matchesAnIgnoredOverriddenEqualsField(dualValue)
           && !shouldIgnoreOverriddenEqualsOf(dualValue.actual.getClass());
  }

  /**
   * Checks whether overridden equals should be ignored for a class.
   *
   * @param clazz the class
   * @return whether overridden equals should be ignored
   */
  public boolean shouldIgnoreOverriddenEqualsOf(Class<?> clazz) {
    return matchesAnIgnoredOverriddenEqualsType(clazz);
  }

  /**
   * Checks whether collection order should be ignored at a field location.
   *
   * @param fieldLocation the field location
   * @return whether collection order should be ignored
   */
  public boolean shouldIgnoreCollectionOrder(FieldLocation fieldLocation) {
    return ignoreCollectionOrder
           || matchesAnIgnoredCollectionOrderInField(fieldLocation)
           || matchesAnIgnoredCollectionOrderInFieldRegex(fieldLocation);
  }

  /**
   * Returns whether array order should be ignored.
   *
   * @return whether array order should be ignored
   */
  public boolean shouldIgnoreArrayOrder() {
    return ignoreArrayOrder;
  }

  private void describeComparedFields(StringBuilder description) {
    if (!comparedFields.isEmpty())
      description.append("- the comparison was performed on the following fields: %s%n".formatted(describeComparedFields()));
  }

  private void describeComparedTypes(StringBuilder description) {
    if (hasComparedTypes())
      description.append("- the comparison was performed on any fields with types: %s%n".formatted(describeComparedTypes()));
  }

  private void describeIgnoredTypes(StringBuilder description) {
    if (!getIgnoredTypes().isEmpty())
      description.append("- the following types were ignored in the comparison: %s%n".formatted(describeIgnoredTypes()));
  }

  private void describeIgnoredTypesRegexes(StringBuilder description) {
    if (!getIgnoredTypesRegexes().isEmpty())
      description.append("- the types matching the following regexes were ignored in the comparison: %s%n".formatted(
                                                                                                                     describeRegexes(getIgnoredTypesRegexes())));
  }

  private void describeIgnoreTransientFields(StringBuilder description) {
    if (getIgnoreTransientFields())
      description.append("- the transient fields were ignored%n".formatted());
  }

  /**
   * Appends the actual-null-field setting to a description.
   *
   * @param description the destination description
   */
  protected void describeIgnoreAllActualNullFields(StringBuilder description) {
    if (ignoreAllActualNullFields)
      description.append("- all actual null fields were ignored in the comparison%n".formatted());
  }

  /**
   * Appends the empty-optional-field setting to a description.
   *
   * @param description the destination description
   */
  protected void describeIgnoreAllActualEmptyOptionalFields(StringBuilder description) {
    if (ignoreAllActualEmptyOptionalFields)
      description.append("- all actual empty optional fields were ignored in the comparison (including Optional, OptionalInt, OptionalLong and OptionalDouble)%n".formatted());
  }

  private void describeIgnoreAllExpectedNullFields(StringBuilder description) {
    if (ignoreAllExpectedNullFields)
      description.append("- all expected null fields were ignored in the comparison%n".formatted());
  }

  private void describeIgnoreNonExistentFields(StringBuilder description) {
    if (ignoreNonExistentComparedFields)
      description.append("- when using compared fields, fields that do not exist in the actual object were ignored in the comparison%n".formatted());
  }

  private void describeOverriddenEqualsMethodsUsage(StringBuilder description, Representation representation) {
    String header = ignoreAllOverriddenEquals
        ? "- no equals methods were used in the comparison EXCEPT for java JDK types since introspecting JDK types is forbidden in java 17+ (use withEqualsForType to register a specific way to compare a JDK type if you need it)"
        : "- equals methods were used in the comparison";
    description.append(header);
    if (isConfiguredToIgnoreSomeButNotAllOverriddenEqualsMethods()) {
      description.append(" except for:%n".formatted());
      describeIgnoredOverriddenEqualsMethods(description, representation);
    } else {
      description.append("%n".formatted());
    }
  }

  private void describeIgnoredOverriddenEqualsMethods(StringBuilder description, Representation representation) {
    if (!ignoredOverriddenEqualsForFields.isEmpty())
      description.append("%s the following fields: %s%n".formatted(INDENT_LEVEL_2,
                                                                   describeIgnoredOverriddenEqualsForFields()));
    if (!ignoredOverriddenEqualsForTypes.isEmpty())
      description.append("%s the following types: %s%n".formatted(INDENT_LEVEL_2,
                                                                  describeIgnoredOverriddenEqualsForTypes(representation)));
    if (!ignoredOverriddenEqualsForFieldsMatchingRegexes.isEmpty())
      description.append("%s the fields matching the following regexes: %s%n".formatted(INDENT_LEVEL_2,
                                                                                        describeRegexes(ignoredOverriddenEqualsForFieldsMatchingRegexes)));
  }

  private String describeIgnoredOverriddenEqualsForTypes(Representation representation) {
    List<String> fieldsDescription = ignoredOverriddenEqualsForTypes.stream()
                                                                    .map(representation::toStringOf)
                                                                    .toList();
    return join(fieldsDescription);
  }

  private String describeIgnoredOverriddenEqualsForFields() {
    return join(ignoredOverriddenEqualsForFields);
  }

  private void describeIgnoreArrayOrder(StringBuilder description) {
    if (ignoreArrayOrder) description.append("- array order was ignored in all fields in the comparison%n".formatted());
  }

  private void describeIgnoreCollectionOrder(StringBuilder description) {
    if (ignoreCollectionOrder)
      description.append("- collection order was ignored in all fields in the comparison%n".formatted());
  }

  private void describeIgnoredCollectionOrderInFields(StringBuilder description) {
    if (!ignoredCollectionOrderInFields.isEmpty())
      description.append("- collection order was ignored in the following fields in the comparison: %s%n".formatted(
                                                                                                                    describeIgnoredCollectionOrderInFields()));
  }

  private void describeIgnoredCollectionOrderInFieldsMatchingRegexes(StringBuilder description) {
    if (!ignoredCollectionOrderInFieldsMatchingRegexes.isEmpty())
      description.append("- collection order was ignored in the fields matching the following regexes in the comparison: %s%n".formatted(
                                                                                                                                         describeRegexes(ignoredCollectionOrderInFieldsMatchingRegexes)));
  }

  private void describeTreatingNullAndEmptyIterablesAsEqual(StringBuilder description) {
    if (treatNullAndEmptyIterablesAsEqual)
      description.append("- null and empty iterables were considered equal%n".formatted());
  }

  private void describeIntrospectionStrategy(StringBuilder description) {
    description.append("- the introspection strategy used was: %s%n".formatted(introspectionStrategy.getDescription()));
  }

  private void describeCompareEnumAgainstString(StringBuilder description) {
    if (compareEnumAgainstString)
      description.append("- enums can be compared against strings (and vice versa), e.g. Color.RED and \"RED\" are considered equal%n".formatted());
  }

  private boolean matchesAnIgnoredOverriddenEqualsRegex(FieldLocation fieldLocation) {
    if (ignoredOverriddenEqualsForFieldsMatchingRegexes.isEmpty()) return false; // shortcut
    String pathToUseInRules = fieldLocation.getPathToUseInRules();
    return ignoredOverriddenEqualsForFieldsMatchingRegexes.stream().anyMatch(regex -> regex.matcher(pathToUseInRules).matches());
  }

  private boolean matchesAnIgnoredOverriddenEqualsType(Class<?> clazz) {
    return ignoredOverriddenEqualsForTypes.contains(clazz);
  }

  private boolean matchesAnIgnoredOverriddenEqualsField(DualValue dualValue) {
    FieldLocation fieldLocation = dualValue.fieldLocation;
    return ignoredOverriddenEqualsForFields.stream().anyMatch(fieldLocation::exactlyMatches)
           || matchesAnIgnoredOverriddenEqualsRegex(fieldLocation);
  }

  private boolean matchesAnIgnoredNullField(DualValue dualValue) {
    return (ignoreAllActualNullFields && dualValue.actual == null)
           || (ignoreAllExpectedNullFields && dualValue.expected == null);
  }

  private boolean matchesAnIgnoredEmptyOptionalField(DualValue dualValue) {
    return ignoreAllActualEmptyOptionalFields && dualValue.isActualAnEmptyOptionalOfAnyType();
  }

  private boolean matchesAnIgnoredFieldType(DualValue dualValue) {
    Object actual = dualValue.actual;
    if (actual != null) return matchesAnIgnoredType(actual);
    Object expected = dualValue.expected;
    // actual is null => we can't evaluate its type, we can only reliably check dualValue.expected's type if
    // strictTypeChecking is enabled which guarantees expected is of the same type.
    if (strictTypeChecking && expected != null) return matchesAnIgnoredType(expected);
    // if strictTypeChecking is disabled, we can't safely ignore the field (if we did, we would ignore all null fields!).
    return false;
  }

  private boolean matchesAnIgnoredType(Object actual) {
    Class<?> actualType = actual.getClass();
    return getIgnoredTypes().contains(actualType)
           || getIgnoredTypesRegexes().stream().anyMatch(regex -> regex.matcher(actualType.getName()).matches());
  }

  private boolean matchesAnIgnoredCollectionOrderInField(FieldLocation fieldLocation) {
    return ignoredCollectionOrderInFields.stream().anyMatch(fieldLocation::exactlyMatches);
  }

  private boolean matchesAnIgnoredCollectionOrderInFieldRegex(FieldLocation fieldLocation) {
    String pathToUseInRules = fieldLocation.getPathToUseInRules();
    return ignoredCollectionOrderInFieldsMatchingRegexes.stream().anyMatch(regex -> regex.matcher(pathToUseInRules).matches());
  }

  private String describeComparedFields() {
    return join(comparedFields.stream().map(FieldLocation::shortDescription).collect(toList()));
  }

  private String describeComparedTypes() {
    List<String> typesDescription = comparedTypes.stream()
                                                 .map(Class::getName)
                                                 .toList();
    return join(typesDescription);
  }

  private String describeIgnoredCollectionOrderInFields() {
    return join(ignoredCollectionOrderInFields);
  }

  private boolean isConfiguredToIgnoreSomeButNotAllOverriddenEqualsMethods() {
    boolean ignoreSomeOverriddenEqualsMethods = !ignoredOverriddenEqualsForFieldsMatchingRegexes.isEmpty()
                                                || !ignoredOverriddenEqualsForTypes.isEmpty()
                                                || !ignoredOverriddenEqualsForFields.isEmpty();
    return !ignoreAllOverriddenEquals && ignoreSomeOverriddenEqualsMethods;
  }

  private void describeRegisteredComparatorByTypes(StringBuilder description) {
    if (!typeComparators.isEmpty()) {
      description.append("- these types were compared with the following comparators:%n".formatted());
      describeComparatorForTypes(description);
    }
  }

  private void describeComparatorForTypes(StringBuilder description) {
    typeComparators.comparatorByTypes()
                   .map(this::formatRegisteredComparatorByType)
                   .forEach(description::append);
  }

  private String formatRegisteredComparatorByType(Entry<DualClass<?, ?>, Comparator<?>> entry) {
    DualClass<?, ?> dualClass = entry.getKey();
    Comparator<?> comparator = entry.getValue();
    return dualClass.hasNoExpected()
        ? format("%s %s -> %s%n", INDENT_LEVEL_2, dualClass.actualDescription(), comparator)
        : format("%s [%s - %s] -> %s%n", INDENT_LEVEL_2, dualClass.actualDescription(), dualClass.expectedDescription(),
                 comparator);
  }

  private void describeRegisteredComparatorForFields(StringBuilder description) {
    if (!fieldComparators.isEmpty()) {
      if (fieldComparators.hasFieldComparators()) {
        description.append("- these fields were compared with the following comparators:%n".formatted());
        describeComparatorForFields(description);
      }
      if (fieldComparators.hasRegexFieldComparators()) {
        description.append("- the fields matching these regexes were compared with the following comparators:%n".formatted());
        describeComparatorForRegexFields(description);
      }
      if (fieldComparators.hasFieldComparators() && fieldComparators.hasRegexFieldComparators()) {
        description.append("- field comparators take precedence over regex field matching comparators.%n".formatted());
      }
      if (!typeComparators.isEmpty()) {
        description.append("- field comparators take precedence over type comparators.%n".formatted());
      }
    }
  }

  private void describeComparatorForFields(StringBuilder description) {
    fieldComparators.comparatorByFields()
                    .map(this::formatRegisteredComparatorForField)
                    .forEach(description::append);
  }

  private void describeComparatorForRegexFields(StringBuilder description) {
    fieldComparators.comparatorByRegexFields()
                    .map(this::formatRegisteredComparatorForRegexFields)
                    .sorted()
                    .forEach(description::append);
  }

  private String formatRegisteredComparatorForField(Entry<String, Comparator<?>> comparatorForField) {
    return "%s %s -> %s%n".formatted(INDENT_LEVEL_2, comparatorForField.getKey(), comparatorForField.getValue());
  }

  private String formatRegisteredComparatorForRegexFields(Entry<List<Pattern>, Comparator<?>> comparatorForRegexFields) {
    return "%s %s -> %s%n".formatted(INDENT_LEVEL_2, comparatorForRegexFields.getKey(), comparatorForRegexFields.getValue());
  }

  private void describeTypeCheckingStrictness(StringBuilder description) {
    String str = strictTypeChecking
        ? "- actual and expected objects and their fields were considered different if their types are not equal even if all their fields match, for example a Person instance will never match a PersonDto (call strictTypeChecking(false) to change that behavior).%n"
        : "- actual and expected objects and their fields were compared field by field recursively even if their types are not equal, this allows for example to compare a Person to a PersonDto (call strictTypeChecking(true) to change that behavior).%n";
    description.append(str.formatted());
  }

  private void describeRegisteredErrorMessagesForFields(StringBuilder description) {
    if (!fieldMessages.isEmpty()) {
      description.append("- these fields had overridden error messages:%n".formatted());
      describeErrorMessagesForFields(description);
      if (!typeMessages.isEmpty()) {
        description.append("- field custom messages take precedence over type messages.%n".formatted());
      }
    }
  }

  private void describeErrorMessagesForFields(StringBuilder description) {
    String fields = fieldMessages.messageByFields()
                                 .map(Entry::getKey)
                                 .collect(joining(DEFAULT_DELIMITER));
    description.append("%s %s%n".formatted(INDENT_LEVEL_2, fields));
  }

  private void describeRegisteredErrorMessagesForTypes(StringBuilder description) {
    if (!typeMessages.isEmpty()) {
      description.append("- these types had overridden error messages:%n".formatted());
      describeErrorMessagesForType(description);
    }
  }

  private void describeErrorMessagesForType(StringBuilder description) {
    String types = typeMessages.messageByTypes()
                               .map(Entry::getKey)
                               .map(this::formatErrorMessageForDualType)
                               .collect(joining(DEFAULT_DELIMITER));
    description.append("%s %s%n".formatted(INDENT_LEVEL_2, types));
  }

  /**
   * Creates builder to build {@link RecursiveComparisonConfiguration}.
   *
   * @return created builder
   */
  public static Builder builder() {
    return new Builder();
  }

  void checkComparedFieldsExist(Object actual) {
    if (ignoreNonExistentComparedFields) return;
    List<UnknownComparedField> unknownComparedFields = comparedFields.stream()
                                                                     .sorted()
                                                                     .map(field -> checkComparedFieldExists(actual, field))
                                                                     .flatMap(Optional::stream)
                                                                     .toList();
    if (!unknownComparedFields.isEmpty()) {
      String fields = unknownComparedFields.stream().map(UnknownComparedField::description).collect(joining());
      String hints = unknownComparedFields.stream().map(UnknownComparedField::hintLine).distinct().collect(joining());
      throw new IllegalArgumentException("The following fields don't exist: " + fields + hints);
    }
  }

  private Optional<UnknownComparedField> checkComparedFieldExists(Object actual, FieldLocation comparedFieldLocation) {
    return checkComparedFieldExists(actual, comparedFieldLocation, 0, false);
  }

  private Optional<UnknownComparedField> checkComparedFieldExists(Object startNode, FieldLocation comparedFieldLocation,
                                                                  int startNestingLevel, boolean startsInElement) {
    Object node = startNode;
    int nestingLevel = startNestingLevel;
    boolean inElement = startsInElement;
    while (nestingLevel < comparedFieldLocation.getDecomposedPath().size()) {
      if (node == null) {
        // won't be able to get children nodes, assume the field is known as we can't check it
        return Optional.empty();
      }
      if (node instanceof Path) {
        // a Path is an Iterable whose elements are Paths, unwrapping it would never end. It is compared as a whole.
        return Optional.of(unknownFieldInJavaType(comparedFieldLocation, nestingLevel, Path.class));
      }
      if (isAtomicArray(node)) {
        // the recursive comparison registers elements under an 'array[index]' field, ex: arrayField.array[0].name
        String elementNodeNameElement = comparedFieldLocation.getDecomposedPath().get(nestingLevel);
        Matcher elementMatcher = ATOMIC_ARRAY_ELEMENT.matcher(elementNodeNameElement);
        if (!elementMatcher.matches()) {
          return Optional.of(unknownFieldInContainer(comparedFieldLocation, nestingLevel, node, "array[0]",
                                                     "its first element"));
        }
        node = getAtomicArrayElement(node, Integer.parseInt(elementMatcher.group(1)));
        nestingLevel++;
        continue;
      }
      if (node instanceof Map<?, ?> map) {
        return checkComparedMapEntryExists(map, comparedFieldLocation, nestingLevel, inElement);
      }
      if (isContainer(node)) {
        inElement = inElement || node instanceof Iterable || node.getClass().isArray();
        if (isValueWrapper(node)) {
          // the recursive comparison registers the wrapped value under a 'value' field, ex: optionalField.value.name
          String valueNodeNameElement = comparedFieldLocation.getDecomposedPath().get(nestingLevel);
          if (!VALUE_FIELD_NAME.equals(valueNodeNameElement)) {
            return Optional.of(unknownFieldInContainer(comparedFieldLocation, nestingLevel, node, VALUE_FIELD_NAME, "its value"));
          }
          nestingLevel++;
        }
        node = unwrapContainer(node);
        continue;
      }
      if (isJavaType(node)) {
        // java types are compared as a whole, they have no fields to select (we can't introspect them since Java 17)
        return Optional.of(unknownFieldInJavaType(comparedFieldLocation, nestingLevel, node.getClass()));
      }
      String comparedFieldNodeNameElement = comparedFieldLocation.getDecomposedPath().get(nestingLevel);
      Set<String> nodeNames = introspectionStrategy.getChildrenNodeNamesOf(node);
      if (!nodeNames.contains(comparedFieldNodeNameElement)) {
        return Optional.of(unknownField(comparedFieldLocation, nestingLevel));
      }
      node = introspectionStrategy.getChildNodeValue(comparedFieldNodeNameElement, node);
      nestingLevel++;
    }
    return Optional.empty();
  }

  // the recursive comparison registers map values under their key, ex: mapField.key.name
  private Optional<UnknownComparedField> checkComparedMapEntryExists(Map<?, ?> map, FieldLocation comparedFieldLocation,
                                                                     int nestingLevel, boolean inElement) {
    // as for other containers, assume the field is known if there is no element to check it
    if (map.isEmpty()) return Optional.empty();
    List<String> decomposedPath = comparedFieldLocation.getDecomposedPath();
    List<String> remainingPath = decomposedPath.subList(nestingLevel, decomposedPath.size());
    Optional<UnknownComparedField> unknownFieldInValues = Optional.empty();
    // several keys can match, ex: "john" and "john.doe" for "john.doe.name", the field is known if it is for one of them
    for (Entry<?, ?> mapEntry : map.entrySet()) {
      List<String> keyPath = keyPathToUseInRules(mapEntry.getKey());
      int commonSize = Math.min(keyPath.size(), remainingPath.size());
      if (!keyPath.subList(0, commonSize).equals(remainingPath.subList(0, commonSize))) continue;
      // if the compared field stops within a key containing dots, nestingLevel is past the end and the field is known
      Optional<UnknownComparedField> unknownFieldInValue = checkComparedFieldExists(mapEntry.getValue(),
                                                                                    comparedFieldLocation,
                                                                                    nestingLevel + keyPath.size(),
                                                                                    inElement);
      if (unknownFieldInValue.isEmpty()) return Optional.empty();
      unknownFieldInValues = unknownFieldInValue;
    }
    if (unknownFieldInValues.isPresent()) return unknownFieldInValues;
    // only the first element of iterables and arrays is checked, the key might exist in the maps of the other elements
    return inElement ? Optional.empty() : Optional.of(unknownFieldInMap(comparedFieldLocation, nestingLevel));
  }

  private static List<String> keyPathToUseInRules(Object key) {
    // null keys are not added to the field location and rules ignore the ones starting with '[' (see FieldLocation)
    if (key == null || key.toString().startsWith("[")) return List.of();
    // field locations given as strings are split on dots, including the ones in keys
    return List.of(key.toString().split("\\.", -1));
  }

  private static boolean isAtomicArray(Object node) {
    return node instanceof AtomicReferenceArray || node instanceof AtomicIntegerArray || node instanceof AtomicLongArray;
  }

  // as for other containers, returns null if there is no element so that the compared field is assumed to be known
  private static Object getAtomicArrayElement(Object atomicArray, int index) {
    if (atomicArray instanceof AtomicReferenceArray<?> array) return index < array.length() ? array.get(index) : null;
    if (atomicArray instanceof AtomicIntegerArray array) return index < array.length() ? array.get(index) : null;
    if (atomicArray instanceof AtomicLongArray array) return index < array.length() ? array.get(index) : null;
    return null;
  }

  private static boolean isValueWrapper(Object node) {
    return node instanceof Optional
           || node instanceof AtomicReference
           || node instanceof AtomicBoolean
           || node instanceof AtomicInteger
           || node instanceof AtomicLong;
  }

  private Object unwrapContainer(Object container) {
    if (container instanceof Optional) {
      return ((Optional<?>) container).orElse(null);
    }
    if (container instanceof AtomicReference) {
      return ((AtomicReference<?>) container).get();
    }
    if (container instanceof AtomicBoolean atomicBoolean) {
      return atomicBoolean.get();
    }
    if (container instanceof AtomicInteger atomicInteger) {
      return atomicInteger.get();
    }
    if (container instanceof AtomicLong atomicLong) {
      return atomicLong.get();
    }
    if (container instanceof Iterable) {
      Iterator<?> iterator = ((Iterable<?>) container).iterator();
      return iterator.hasNext() ? iterator.next() : null;
    }
    if (container.getClass().isArray()) {
      return Array.getLength(container) > 0 ? Array.get(container, 0) : null;
    }
    // To handle other types that might be identified as true by isContainer in the future.
    return null;
  }

  /// Determines what to do with the given value from the scope of its parent, its location and its type.
  ///
  /// Use [DualValue#scope(RecursiveComparisonConfiguration)] to get the scope of a value, it only calls this method once.
  ComparisonScope determineScopeOf(DualValue dualValue) {
    ComparisonScope parentScope = dualValue.parent() == null ? null : dualValue.parent().scope(this);
    // ignored fields and types win over compared ones
    if (parentScope == IGNORED || shouldIgnore(dualValue)) return IGNORED;
    // everything in a compared value is compared
    if (parentScope == COMPARED) return COMPARED;
    if (!hasComparedTypes()) {
      // the location is enough to know if a field is compared, the ones that are not were discarded before getting here
      return isParentOfAnyComparedField(dualValue.fieldLocation) ? ON_PATH : COMPARED;
    }
    if (isComparedFieldOrChildOfOne(dualValue.fieldLocation) || dualValue.isOfTypeIn(comparedTypes)) return COMPARED;
    if (dualValue.isKeyMapDualValue()) {
      // Map keys are compared as a whole to find out which values to compare, whether their type is compared or not.
      // If they are equal we already know which values to compare, the fields not used in their equals method are thus only
      // relevant if they are compared. For example, let's say that Key has a name and an id, but Key.equals only uses the name:
      // - Key("k", id=1) and Key("other", id=1) are different: they are COMPARED and so are their names and ids
      // - Key("k", id=1) and Key("k", id=2) are equal: they are TRAVERSED_ONLY, thus the different ids are not reported
      boolean areDifferentKeys = dualValue.isMapKeyItself() && !java.util.Objects.equals(dualValue.actual, dualValue.expected);
      return areDifferentKeys ? COMPARED : TRAVERSED_ONLY;
    }
    return isParentOfAnyComparedField(dualValue.fieldLocation) ? ON_PATH : TRAVERSED_ONLY;
  }

  boolean hasComparedTypes() {
    return !comparedTypes.isEmpty();
  }

  boolean hasFieldLocationSpecificConfiguration() {
    return !getIgnoredFields().isEmpty()
           || !getIgnoredFieldsRegexes().isEmpty()
           || !comparedFields.isEmpty()
           || !ignoredOverriddenEqualsForFields.isEmpty()
           || !ignoredOverriddenEqualsForFieldsMatchingRegexes.isEmpty()
           || !ignoredCollectionOrderInFields.isEmpty()
           || !ignoredCollectionOrderInFieldsMatchingRegexes.isEmpty()
           || !fieldComparators.isEmpty()
           || !fieldMessages.isEmpty();
  }

  // true if the location is a compared field, a child of one (thus compared too) or a parent of one, a difference on a parent
  // like a null value means that the compared field differs or can't be compared.
  boolean isRelatedToAnyComparedField(FieldLocation fieldLocation) {
    return comparedFields.stream().anyMatch(matchesComparedField(fieldLocation));
  }

  private boolean isComparedFieldOrChildOfOne(FieldLocation fieldLocation) {
    return comparedFields.stream().anyMatch(comparedField -> fieldLocation.exactlyMatches(comparedField)
                                                             || fieldLocation.hasParent(comparedField));
  }

  private boolean isParentOfAnyComparedField(FieldLocation fieldLocation) {
    return !isComparedFieldOrChildOfOne(fieldLocation) && isRelatedToAnyComparedField(fieldLocation);
  }

  boolean isNotAComparedField(DualValue dualValue) {
    return comparedFields.stream().noneMatch(comparedField -> comparedField.exactlyMatches(dualValue.fieldLocation));
  }

  /**
   * Checks whether fields have been explicitly selected for comparison.
   *
   * @return whether compared fields are configured
   */
  public boolean hasComparedFields() {
    return !comparedFields.isEmpty();
  }

  /// Builder to build [RecursiveComparisonConfiguration].
  public static final class Builder extends AbstractBuilder<Builder> {
    private Representation representation;
    private boolean strictTypeChecking;
    private boolean ignoreAllActualNullFields;
    private boolean ignoreAllActualEmptyOptionalFields;
    private boolean ignoreAllExpectedNullFields;
    private boolean ignoreNonExistentComparedFields;
    private boolean ignoreTransientFields;
    private FieldLocation[] comparedFields = {};
    private Class<?>[] comparedTypes = {};
    private Class<?>[] ignoredOverriddenEqualsForTypes = {};
    private String[] ignoredOverriddenEqualsForFields = {};
    private String[] ignoredOverriddenEqualsForFieldsMatchingRegexes = {};
    private boolean ignoreAllOverriddenEquals = DEFAULT_IGNORE_ALL_OVERRIDDEN_EQUALS;
    private boolean ignoreCollectionOrder;
    private boolean ignoreArrayOrder;
    private String[] ignoredCollectionOrderInFields = {};
    private String[] ignoredCollectionOrderInFieldsMatchingRegexes = {};
    private final TypeComparators typeComparators = defaultTypeComparators();
    private final FieldComparators fieldComparators = new FieldComparators();
    private final FieldMessages fieldMessages = new FieldMessages();
    private final TypeMessages typeMessages = new TypeMessages();
    private boolean treatNullAndEmptyIterablesAsEqual = DEFAULT_TREAT_NULL_AND_EMPTY_COLLECTIONS_AS_EQUAL;

    private RecursiveComparisonIntrospectionStrategy introspectionStrategy = DEFAULT_RECURSIVE_COMPARISON_INTROSPECTION_STRATEGY;

    private Builder() {
      super(Builder.class);
    }

    /// Sets the [Representation] used when formatting the differences.
    ///
    /// @param representation the [Representation] used when formatting the differences.
    /// @return this builder.
    public Builder withRepresentation(Representation representation) {
      this.representation = representation;
      return this;
    }

    /**
     * Sets whether the recursive comparison will fail whenever actual and expected have different types (the same applies for each field).
     * <p>
     * See {@link RecursiveComparisonAssert#withStrictTypeChecking()} for code examples.
     *
     * @param strictTypeChecking whether the recursive comparison will fail when actual's type is not equal to expected's type.
     * @return this builder.
     */
    public Builder withStrictTypeChecking(boolean strictTypeChecking) {
      this.strictTypeChecking = strictTypeChecking;
      return this;
    }

    /// Sets whether actual null fields are ignored in the recursive comparison.
    ///
    /// See [org.assertj.core.api.RecursiveComparisonAssert#ignoringActualNullFields()] for code examples.
    ///
    /// @param ignoreAllActualNullFields whether to ignore actual null fields in the recursive comparison
    /// @return this builder.
    public Builder withIgnoreAllActualNullFields(boolean ignoreAllActualNullFields) {
      this.ignoreAllActualNullFields = ignoreAllActualNullFields;
      return this;
    }

    /// Sets whether actual empty optional fields are ignored in the recursive comparison.
    ///
    /// See [org.assertj.core.api.RecursiveComparisonAssert#ignoringActualEmptyOptionalFields()] for code examples.
    ///
    /// @param ignoreAllActualEmptyOptionalFields whether to ignore actual empty optional fields in the recursive
    ///          comparison
    /// @return this builder.
    public Builder withIgnoreAllActualEmptyOptionalFields(boolean ignoreAllActualEmptyOptionalFields) {
      this.ignoreAllActualEmptyOptionalFields = ignoreAllActualEmptyOptionalFields;
      return this;
    }

    /// Sets whether expected null fields are ignored in the recursive comparison.
    ///
    /// See [org.assertj.core.api.RecursiveComparisonAssert#ignoringExpectedNullFields()] for code examples.
    ///
    /// @param ignoreAllExpectedNullFields whether to ignore expected null fields in the recursive comparison
    /// @return this builder.
    public Builder withIgnoreAllExpectedNullFields(boolean ignoreAllExpectedNullFields) {
      this.ignoreAllExpectedNullFields = ignoreAllExpectedNullFields;
      return this;
    }

    /**
     * Sets whether the field existence check should be ignored during recursive comparison.
     * <p>
     * This is useful when comparing polymorphic objects where some fields might not exist in all subtypes.
     *
     * @param ignoreNonExistentComparedFields whether to ignore the field existence check
     * @return this builder.
     */
    public Builder withIgnoreNonExistentComparedFields(boolean ignoreNonExistentComparedFields) {
      this.ignoreNonExistentComparedFields = ignoreNonExistentComparedFields;
      return this;
    }

    /**
     * Adds the given fields to the set of fields from the object under test to compare in the recursive comparison.
     * <p>
     * Nested fields can be specified like this: home.address.street.
     * <p>
     * See {@link RecursiveComparisonAssert#comparingOnlyFields(String...)} for examples.
     *
     * @param fieldsToCompare the fields of the object under test to compare.
     * @return this builder.
     */
    public Builder withComparedFields(String... fieldsToCompare) {
      this.comparedFields = Stream.of(fieldsToCompare).map(FieldLocation::new).toArray(FieldLocation[]::new);
      return this;
    }

    /// Adds the given types to the set of fields from the object under test to compare in the recursive comparison.
    /// See [org.assertj.core.api.RecursiveComparisonAssert#comparingOnlyFieldsOfTypes(Class\[\])] for examples.
    ///
    /// @param comparedTypes the types to compare in the recursive comparison.
    /// @return this builder.
    public Builder withComparedTypes(Class<?>... comparedTypes) {
      this.comparedTypes = comparedTypes;
      return this;
    }

    /// Adds the given types to the list of types to force a recursive comparison on.
    ///
    /// See
    /// [RecursiveComparisonAssert#ignoringOverriddenEqualsForTypes(Class...)][org.assertj.core.api.RecursiveComparisonAssert#ignoringOverriddenEqualsForTypes(Class...)]
    /// for examples.
    ///
    /// @param types the types to the list of types to force a recursive comparison on.
    /// @return this builder.
    public Builder withIgnoredOverriddenEqualsForTypes(Class<?>... types) {
      this.ignoredOverriddenEqualsForTypes = types;
      return this;
    }

    /// Adds the given fields to the list of fields to force a recursive comparison on.
    ///
    /// See
    /// [RecursiveComparisonAssert#ignoringOverriddenEqualsForFields(String...)][org.assertj.core.api.RecursiveComparisonAssert#ignoringOverriddenEqualsForFields(String...)]
    /// for examples.
    ///
    /// @param fields the fields to force a recursive comparison on.
    /// @return this builder.
    public Builder withIgnoredOverriddenEqualsForFields(String... fields) {
      this.ignoredOverriddenEqualsForFields = fields;
      return this;
    }

    /// Adds the given regexes to the list of regexes used find the fields to force a recursive comparison on.
    ///
    /// See
    /// [RecursiveComparisonAssert#ignoringOverriddenEqualsForFieldsMatchingRegexes(String...)][org.assertj.core.api.RecursiveComparisonAssert#ignoringOverriddenEqualsForFieldsMatchingRegexes(String...)]
    /// for examples.
    ///
    /// @param regexes regexes used to specify the fields we want to force a recursive comparison on.
    /// @return this builder.
    public Builder withIgnoredOverriddenEqualsForFieldsMatchingRegexes(String... regexes) {
      this.ignoredOverriddenEqualsForFieldsMatchingRegexes = regexes;
      return this;
    }

    /// Force a recursive comparison on all fields (except java types) if true.
    ///
    /// See [org.assertj.core.api.RecursiveComparisonAssert#ignoringAllOverriddenEquals()] for examples.
    ///
    /// @param ignoreAllOverriddenEquals whether to force a recursive comparison on all fields (except java types) or
    ///          not.
    /// @return this builder.
    public Builder withIgnoreAllOverriddenEquals(boolean ignoreAllOverriddenEquals) {
      this.ignoreAllOverriddenEquals = ignoreAllOverriddenEquals;
      return this;
    }

    /// Sets whether to ignore collection order in the comparison.
    ///
    /// See [org.assertj.core.api.RecursiveComparisonAssert#ignoringCollectionOrder()] for code examples.
    ///
    /// @param ignoreCollectionOrder whether to ignore collection order in the comparison.
    /// @return this builder.
    public Builder withIgnoreCollectionOrder(boolean ignoreCollectionOrder) {
      this.ignoreCollectionOrder = ignoreCollectionOrder;
      return this;
    }

    /**
     * Sets whether to ignore array order in the comparison.
     * <p>
     * See {@link RecursiveComparisonAssert#ignoringArrayOrder()} for code examples.
     *
     * @param ignoreArrayOrder whether to ignore array order in the comparison.
     * @return this builder.
     */
    public Builder withIgnoreArrayOrder(boolean ignoreArrayOrder) {
      this.ignoreArrayOrder = ignoreArrayOrder;
      return this;
    }

    /**
     * Adds the given fields to the list fields from the object under test to ignore collection order in the recursive comparison.
     * <p>
     * See {@link RecursiveComparisonAssert#ignoringCollectionOrderInFields(String...) RecursiveComparisonAssert#ignoringCollectionOrderInFields(String...)} for examples.
     *
     * @param fieldsToIgnoreCollectionOrder the fields of the object under test to ignore collection order in the comparison.
     * @return this builder.
     */
    public Builder withIgnoredCollectionOrderInFields(String... fieldsToIgnoreCollectionOrder) {
      this.ignoredCollectionOrderInFields = fieldsToIgnoreCollectionOrder;
      return this;
    }

    /// Adds the given regexes to the list of regexes used to find the object under test fields to ignore collection
    /// order in the recursive comparison.
    ///
    /// See
    /// [RecursiveComparisonAssert#ignoringCollectionOrderInFieldsMatchingRegexes(String...)][org.assertj.core.api.RecursiveComparisonAssert#ignoringCollectionOrderInFieldsMatchingRegexes(String...)]
    /// for examples.
    ///
    /// @param regexes regexes used to find the object under test fields to ignore collection order in the comparison.
    /// @return this builder.
    public Builder withIgnoredCollectionOrderInFieldsMatchingRegexes(String... regexes) {
      this.ignoredCollectionOrderInFieldsMatchingRegexes = regexes;
      return this;
    }

    /**
     * Registers the given {@link Comparator} to compare the fields with the given type.
     * <p>
     * Comparators registered with this method have less precedence than comparators registered with {@link #withComparatorForFields(Comparator, String...)}
     * or BiPredicate registered with  {@link #withEqualsForFields(BiPredicate, String...)}.
     * <p>
     * Note that registering a {@link Comparator} for a given type will override the previously registered BiPredicate/Comparator (if any).
     * <p>
     * See {@link RecursiveComparisonAssert#withComparatorForType(Comparator, Class)} for examples.
     *
     * @param <T>        the class type to register a comparator for
     * @param comparator the {@link java.util.Comparator Comparator} to use to compare the given field
     * @param type       the type to be compared with the given comparator.
     * @return this builder.
     * @throws NullPointerException if the given Comparator is null.
     */
    public <T> Builder withComparatorForType(Comparator<? super T> comparator, Class<T> type) {
      requireNonNull(comparator, "Expecting a non null Comparator");
      this.typeComparators.registerComparator(type, comparator);
      return this;
    }

    /**
     * Registers the given {@link BiPredicate} to compare the fields with the given type.
     * <p>
     * BiPredicates registered with this method have less precedence than the ones registered with {@link #withEqualsForFields(BiPredicate, String...)}
     * or the comparators registered with {@link #withComparatorForFields(Comparator, String...)}.
     * <p>
     * Note that registering a {@link BiPredicate} for a given type will override the previously registered BiPredicate/Comparator (if any).
     * <p>
     * See {@link RecursiveComparisonAssert#withEqualsForType(BiPredicate, Class)} for examples.
     *
     * @param <T>    the class type to register a BiPredicate for
     * @param equals the {@link BiPredicate} to use to compare the given field
     * @param type   the type to be compared with the given comparator.
     * @return this builder.
     * @throws NullPointerException if the given BiPredicate is null.
     * @since 3.17.0
     */
    @SuppressWarnings("unchecked")
    public <T> Builder withEqualsForType(BiPredicate<? super T, ? super T> equals, Class<T> type) {
      return withComparatorForType(toComparator(equals), type);
    }

    /**
     * Registers the given {@link Comparator} to compare the fields at the given locations.
     * <p>
     * The fields must be specified from the root object, for example if {@code Foo} has a {@code Bar} field and both have an {@code id} field,
     * one can register a comparator for Foo and Bar's {@code id} by calling:
     * <pre><code class='java'> registerComparatorForFields(idComparator, "foo.id", "foo.bar.id")</code></pre>
     * <p>
     * Comparators registered with this method have precedence over comparators registered with {@link #withComparatorForType(Comparator, Class)}
     * or BiPredicate registered with {@link #withEqualsForType(BiPredicate, Class)}.
     * <p>
     * Note that registering a {@link Comparator} for a given field will override the previously registered BiPredicate/Comparator (if any).
     * <p>
     * See {@link RecursiveComparisonAssert#withComparatorForFields(Comparator, String...) RecursiveComparisonAssert#withComparatorForFields(Comparator comparator, String...fields)} for examples.
     *
     * @param comparator the {@link java.util.Comparator Comparator} to use to compare the given field
     * @param fields     the fields the comparator should be used for
     * @return this builder.
     * @throws NullPointerException if the given Comparator is null.
     */
    public Builder withComparatorForFields(Comparator<?> comparator, String... fields) {
      requireNonNull(comparator, "Expecting a non null Comparator");
      Stream.of(fields).forEach(fieldLocation -> fieldComparators.registerComparator(fieldLocation, comparator));
      return this;
    }

    /**
     * Registers the given {@link BiPredicate} to compare the fields at the given locations.
     * <p>
     * The fields must be specified from the root object, for example if {@code Foo} has a {@code Bar} field and both have an {@code id} field,
     * one can register a BiPredicate for Foo and Bar's {@code id} by calling:
     * <pre><code class='java'> withEqualsForFields(idBiPredicate, "foo.id", "foo.bar.id")</code></pre>
     * <p>
     * BiPredicates registered with this method have precedence over the ones registered with {@link #withEqualsForType(BiPredicate, Class)}
     * or the comparators registered with {@link #withComparatorForType(Comparator, Class)}.
     * <p>
     * Note that registering a {@link BiPredicate} for a given field will override the previously registered BiPredicate/Comparator (if any).
     * <p>
     * See {@link RecursiveComparisonAssert#withEqualsForFields(BiPredicate, String...) RecursiveComparisonAssert#withEqualsForFields(BiPredicate equals, String...fields)} for examples.
     *
     * @param equals the {@link BiPredicate} to use to compare the given fields
     * @param fields the fields the BiPredicate should be used for
     * @return this builder.
     * @throws NullPointerException if the given BiPredicate is null.
     * @since 3.17.0
     */
    public Builder withEqualsForFields(BiPredicate<?, ?> equals, String... fields) {
      return withComparatorForFields(toComparator(equals), fields);
    }

    /**
     * Allows to register a {@link BiPredicate} to compare fields whose location matches the given regexes.
     * A typical usage is to compare double/float fields with a given precision.
     * <p>
     * The fields are evaluated from the root object, for example if {@code Foo} has a {@code Bar} field and both have an {@code id} field,
     * one can register a BiPredicate for Foo and Bar's {@code id} by calling:
     * <pre><code class='java'> withEqualsForFields(idBiPredicate, ".*id")</code></pre>
     * or
     * <pre><code class='java'> withEqualsForFields(idBiPredicate, "foo.*id")</code></pre>
     * <p>
     * BiPredicates registered with this method have precedence over the ones registered with {@link #registerEqualsForType(BiPredicate, Class)}
     * or the comparators registered with {@link #registerComparatorForType(Comparator, Class)} but don't have precedence over the
     * ones registered with exact location match: {@link #registerEqualsForFields(BiPredicate, String...)} or {@link #registerComparatorForFields(Comparator, String...)}
     * <p>
     * If registered regexes for different {@link BiPredicate} match a given field, the latest registered regexes {@link BiPredicate} wins.
     * <p>
     * See {@link RecursiveComparisonAssert#withEqualsForFieldsMatchingRegexes(BiPredicate, String...) RecursiveComparisonAssert#withEqualsForFieldsMatchingRegexes(BiPredicate equals, String...fields)} for examples.
     *
     * @param equals  the {@link BiPredicate} to use to compare the fields matching the given regexes
     * @param regexes the regexes to match fields against
     * @return this builder.
     * @throws NullPointerException if the given BiPredicate is null.
     * @since 3.24.0
     */
    public Builder withEqualsForFieldsMatchingRegexes(BiPredicate<?, ?> equals, String... regexes) {
      fieldComparators.registerComparatorForFieldsMatchingRegexes(regexes, toComparator(equals));
      return this;
    }

    /**
     * Registers the giving message which would be shown when differences in the given fields while comparison occurred.
     * <p>
     * The fields must be specified from the root object, for example if {@code Foo} has a {@code Bar} field and both
     * have an {@code id} field, one can register a message for Foo and Bar's {@code id} by calling:
     * <pre><code class='java'> withErrorMessageForFields("some message", "foo.id", "foo.bar.id")</code></pre>
     * <p>
     * Messages registered with this method have precedence over the ones registered with {@link #withErrorMessageForType(String, Class)}.
     * <p>
     * In case of {@code null} as message the default error message will be used (See
     * {@link ComparisonDifference#DEFAULT_TEMPLATE}).
     *
     * @param message the error message that will be thrown when comparison error occurred.
     * @param fields  the fields the error message should be used for.
     * @return this builder.
     * @throws NullPointerException if the giving list of arguments is null.
     */
    public Builder withErrorMessageForFields(String message, String... fields) {
      Stream.of(fields).forEach(fieldLocation -> fieldMessages.registerMessage(fieldLocation, message));
      return this;
    }

    /**
     * Registers the giving message which would be shown when differences for the giving type while comparison
     * occurred.
     * <p>
     * Message registered with this method have less precedence than the ones registered with {@link #withErrorMessageForFields(String, String...)}.
     * <p>
     * In case of {@code null} as message the default error message will be used (See
     * {@link ComparisonDifference#DEFAULT_TEMPLATE}).
     *
     * @param message the error message that will be thrown when comparison error occurred
     * @param type    the type the error message should be used for
     * @return this builder
     */
    public Builder withErrorMessageForType(String message, Class<?> type) {
      this.typeMessages.registerMessage(type, message);
      return this;
    }

    @Override
    public Builder withIgnoredFields(String... fieldsToIgnore) {
      return super.withIgnoredFields(fieldsToIgnore);
    }

    @Override
    public Builder withIgnoredFieldsMatchingRegexes(String... regexes) {
      return super.withIgnoredFieldsMatchingRegexes(regexes);
    }

    @Override
    public Builder withIgnoredFieldsOfTypes(Class<?>... types) {
      return super.withIgnoredFieldsOfTypes(types);
    }

    /**
     * Defines how objects are introspected in the recursive comparison.
     * <p>
     * Default to {@link LegacyRecursiveComparisonIntrospectionStrategy}.
     *
     * @param introspectionStrategy the {@link RecursiveComparisonIntrospectionStrategy} to use
     * @return This builder.
     */
    public RecursiveComparisonConfiguration.Builder withIntrospectionStrategy(RecursiveComparisonIntrospectionStrategy introspectionStrategy) {
      this.introspectionStrategy = introspectionStrategy;
      return this;
    }

    /**
     * Makes the recursive comparison to ignore <a href="https://docs.oracle.com/javase/specs/jvms/se6/html/Concepts.doc.html#18858">transient</a> fields.
     * <p>
     * See {@link RecursiveComparisonAssert#ignoringTransientFields()} for examples.
     *
     * @return this builder
     */
    public Builder withIgnoredTransientFields() {
      ignoreTransientFields = true;
      return this;
    }

    /**
     * Configures null and empty iterables to compare as equal.
     *
     * @return this builder
     */
    public Builder withTreatingNullAndEmptyIterablesAsEqual() {
      this.treatNullAndEmptyIterablesAsEqual = true;
      return this;
    }

    /**
     * Builds the recursive comparison configuration.
     *
     * @return the configured recursive comparison settings
     */
    public RecursiveComparisonConfiguration build() {
      return new RecursiveComparisonConfiguration(this);
    }

  }

  @SuppressWarnings({ "rawtypes", "ComparatorMethodParameterNotUsed", "unchecked" })
  private static Comparator toComparator(BiPredicate equals) {
    requireNonNull(equals, "Expecting a non null BiPredicate");
    return (o1, o2) -> equals.test(o1, o2) ? 0 : 1;
  }

  private String formatErrorMessageForDualType(DualClass<?, ?> dualClass) {
    return dualClass.expected() == null
        ? dualClass.actualDescription()
        : format("[%s - %s]", dualClass.actualDescription(), dualClass.expectedDescription());
  }

}
