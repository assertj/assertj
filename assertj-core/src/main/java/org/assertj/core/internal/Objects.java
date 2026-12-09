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
package org.assertj.core.internal;

import static java.lang.reflect.Modifier.isStatic;
import static java.util.Arrays.asList;
import static java.util.Arrays.stream;
import static java.util.Objects.deepEquals;
import static java.util.Objects.requireNonNull;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.error.ShouldBeEqual.shouldBeEqual;
import static org.assertj.core.error.ShouldBeIn.shouldBeIn;
import static org.assertj.core.error.ShouldBeSame.shouldBeSame;
import static org.assertj.core.error.ShouldContainOnly.shouldContainOnly;
import static org.assertj.core.error.ShouldHaveAllNullFields.shouldHaveAllNullFields;
import static org.assertj.core.error.ShouldHaveFields.shouldHaveDeclaredFields;
import static org.assertj.core.error.ShouldHaveNoNullFields.shouldHaveNoNullFieldsExcept;
import static org.assertj.core.error.ShouldHavePropertyOrField.shouldHavePropertyOrField;
import static org.assertj.core.error.ShouldHavePropertyOrFieldWithValue.shouldHavePropertyOrFieldWithValue;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.error.ShouldNotBeIn.shouldNotBeIn;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.error.ShouldNotBeSame.shouldNotBeSame;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Lists.newArrayList;
import static org.assertj.core.util.Preconditions.checkArgument;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.core.util.introspection.ClassUtils.getDeclaredFieldsIncludingInherited;

import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.assertj.core.api.AssertionInfo;
import org.assertj.core.api.WritableAssertionInfo;
import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.core.error.AssertionErrorCreator;
import org.assertj.core.error.GroupTypeDescription;
import org.assertj.core.util.introspection.FieldSupport;
import org.assertj.core.util.introspection.IntrospectionError;
import org.assertj.core.util.introspection.PropertyOrFieldSupport;
import org.assertj.core.util.introspection.PropertySupport;

/**
 * Reusable assertions for {@code Object}s.
 *
 * @author Yvonne Wang
 * @author Alex Ruiz
 * @author Nicolas François
 * @author Mikhail Mazursky
 */
public class Objects {

  private static final Objects INSTANCE = new Objects();
  private static final GroupTypeDescription FIELDS_GROUP_DESCRIPTION = new GroupTypeDescription("non static/synthetic fields of",
                                                                                                "fields");

  // TODO reduce the visibility of the fields annotated with @VisibleForTesting
  final PropertySupport propertySupport = PropertySupport.instance();
  private final ComparisonStrategy comparisonStrategy;
  // TODO reduce the visibility of the fields annotated with @VisibleForTesting
  AssertionErrorCreator assertionErrorCreator = AssertionErrorCreator.instance();
  private final FieldSupport fieldSupport = FieldSupport.comparison();

  /**
   * Returns the shared object assertions instance.
   *
   * @return the shared instance
   */
  public static Objects instance() {
    return INSTANCE;
  }

  // TODO reduce the visibility of the fields annotated with @VisibleForTesting
  Objects() {
    this(StandardComparisonStrategy.instance());
  }

  /**
   * Creates object assertions using the given comparison strategy.
   *
   * @param comparisonStrategy the comparison strategy
   */
  public Objects(ComparisonStrategy comparisonStrategy) {
    this.comparisonStrategy = comparisonStrategy;
  }

  // TODO reduce the visibility of the fields annotated with @VisibleForTesting
  /**
   * Returns the comparator used by the comparison strategy.
   *
   * @return the configured comparator
   */
  public Comparator<?> getComparator() {
    return comparisonStrategy instanceof ComparatorBasedComparisonStrategy strategy ? strategy.getComparator() : null;
  }

  /**
   * Returns the comparison strategy.
   *
   * @return the comparison strategy
   */
  public ComparisonStrategy getComparisonStrategy() {
    return comparisonStrategy;
  }

  /**
   * Returns the assertion assertionError provider.
   *
   * @return the assertionError provider
   */
  public AssertionErrorCreator getAssertionErrorCreator() {
    return assertionErrorCreator;
  }

  /**
   * Verifies that two objects are equal.
   *
   * @param info assertion information
   * @param actual the actual object
   * @param expected the expected object
   */
  public void assertEqual(AssertionInfo info, Object actual, Object expected) {
    if (!areEqual(actual, expected))
      throw assertionErrorCreator.assertionError(info,
                                                 shouldBeEqual(actual, expected, comparisonStrategy, info.representation()));
  }

  /**
   * Verifies that two objects are not equal.
   *
   * @param info assertion information
   * @param actual the actual object
   * @param other the comparison object
   */
  public void assertNotEqual(AssertionInfo info, Object actual, Object other) {
    if (areEqual(actual, other))
      throw assertionErrorCreator.assertionError(info, shouldNotBeEqual(actual, other, comparisonStrategy));
  }

  private boolean areEqual(Object actual, Object other) {
    return comparisonStrategy.areEqual(actual, other);
  }

  /**
   * Verifies that the object is {@code null}.
   *
   * @param info assertion information
   * @param actual the actual object
   */
  public void assertNull(AssertionInfo info, Object actual) {
    if (actual != null)
      throw assertionErrorCreator.assertionError(info, shouldBeEqual(actual, null, comparisonStrategy, info.representation()));
  }

  /**
   * Verifies that the object is not {@code null}.
   *
   * @param info assertion information
   * @param actual the actual object
   */
  public void assertNotNull(AssertionInfo info, Object actual) {
    if (actual == null) throw assertionErrorCreator.assertionError(info, shouldNotBeNull());
  }

  /**
   * Verifies that the labeled object is not {@code null}.
   *
   * @param info assertion information
   * @param actual the actual object
   * @param label the object label
   */
  public void assertNotNull(AssertionInfo info, Object actual, String label) {
    if (actual == null) throw assertionErrorCreator.assertionError(info, shouldNotBeNull(label));
  }

  /**
   * Verifies that two references are identical.
   *
   * @param info assertion information
   * @param actual the actual object
   * @param expected the expected reference
   */
  public void assertSame(AssertionInfo info, Object actual, Object expected) {
    if (actual != expected) throw assertionErrorCreator.assertionError(info, shouldBeSame(actual, expected));
  }

  /**
   * Verifies that two references are different.
   *
   * @param info assertion information
   * @param actual the actual object
   * @param other the comparison reference
   */
  public void assertNotSame(AssertionInfo info, Object actual, Object other) {
    if (actual == other) throw assertionErrorCreator.assertionError(info, shouldNotBeSame(actual));
  }

  /**
   * Verifies that the object is in the given array.
   *
   * @param info assertion information
   * @param actual the actual object
   * @param values the candidate values
   */
  public void assertIsIn(AssertionInfo info, Object actual, Object[] values) {
    checkArrayIsNotNull(values);
    assertIsIn(info, actual, asList(values));
  }

  /**
   * Verifies that the object is not in the given array.
   *
   * @param info assertion information
   * @param actual the actual object
   * @param values the prohibited values
   */
  public void assertIsNotIn(AssertionInfo info, Object actual, Object[] values) {
    checkArrayIsNotNull(values);
    assertIsNotIn(info, actual, asList(values));
  }

  private void checkArrayIsNotNull(Object[] values) {
    requireNonNull(values, "The given array should not be null");
  }

  /**
   * Verifies that the object is in the given iterable.
   *
   * @param info assertion information
   * @param actual the actual object
   * @param values the candidate values
   */
  public void assertIsIn(AssertionInfo info, Object actual, Iterable<?> values) {
    checkNotNullIterable(values);
    if (!isActualIn(actual, values))
      throw assertionErrorCreator.assertionError(info, shouldBeIn(actual, values, comparisonStrategy));
  }

  /**
   * Verifies that the object is not in the given iterable.
   *
   * @param info assertion information
   * @param actual the actual object
   * @param values the prohibited values
   */
  public void assertIsNotIn(AssertionInfo info, Object actual, Iterable<?> values) {
    checkNotNullIterable(values);
    if (isActualIn(actual, values))
      throw assertionErrorCreator.assertionError(info, shouldNotBeIn(actual, values, comparisonStrategy));
  }

  private void checkNotNullIterable(Iterable<?> values) {
    requireNonNull(values, "The given iterable should not be null");
  }

  private boolean isActualIn(Object actual, Iterable<?> values) {
    for (Object value : values) {
      if (areEqual(actual, value)) {
        return true;
      }
    }
    return false;
  }

  private <A> boolean canReadFieldValue(Field field, A actual) {
    return fieldSupport.isAllowedToRead(field) || propertySupport.publicGetterExistsFor(field.getName(), actual);
  }

  /**
   * Verifies that readable fields are non-null except those ignored.
   *
   * @param <A> the actual object type
   * @param info assertion information
   * @param actual the actual object
   * @param propertiesOrFieldsToIgnore the fields or properties to ignore
   */
  public <A> void assertHasNoNullFieldsOrPropertiesExcept(AssertionInfo info, A actual,
                                                          String... propertiesOrFieldsToIgnore) {
    assertNotNull(info, actual);
    Set<Field> declaredFieldsIncludingInherited = getDeclaredFieldsIncludingInherited(actual.getClass());
    List<String> nullFieldNames = new LinkedList<>();
    Set<String> ignoredFields = newLinkedHashSet(propertiesOrFieldsToIgnore);
    for (Field field : declaredFieldsIncludingInherited) {
      // ignore private field if user has decided not to use them in comparison
      String fieldName = field.getName();
      if (ignoredFields.remove(fieldName)) continue;
      if (!canReadFieldValue(field, actual)) continue;
      Object actualFieldValue = getPropertyOrFieldValue(actual, fieldName);
      if (actualFieldValue == null) nullFieldNames.add(fieldName);
    }
    if (!ignoredFields.isEmpty()) {
      WritableAssertionInfo amendedInfo = new WritableAssertionInfo(info.representation());
      String newDescription = info.description() == null ? "" : info.description().value() + " - ";
      amendedInfo.description(newDescription + "ignored fields existence check");
      if (info.overridingErrorMessage() != null) {
        amendedInfo.overridingErrorMessage(info.overridingErrorMessage());
      }
      throw assertionErrorCreator.assertionError(amendedInfo,
                                                 shouldHaveDeclaredFields(actual.getClass(),
                                                                          newLinkedHashSet(propertiesOrFieldsToIgnore),
                                                                          ignoredFields));
    }
    if (!nullFieldNames.isEmpty())
      throw assertionErrorCreator.assertionError(info, shouldHaveNoNullFieldsExcept(actual, nullFieldNames,
                                                                                    newArrayList(propertiesOrFieldsToIgnore)));
  }

  /**
   * Verifies that readable fields are null except those ignored.
   *
   * @param <A> the actual object type
   * @param info assertion information
   * @param actual the actual object
   * @param propertiesOrFieldsToIgnore the fields or properties to ignore
   */
  public <A> void assertHasAllNullFieldsOrPropertiesExcept(AssertionInfo info, A actual,
                                                           String... propertiesOrFieldsToIgnore) {
    assertNotNull(info, actual);
    Set<Field> declaredFields = getDeclaredFieldsIncludingInherited(actual.getClass());
    Set<String> ignoredFields = newLinkedHashSet(propertiesOrFieldsToIgnore);
    List<String> nonNullFieldNames = declaredFields.stream()
                                                   .filter(field -> !ignoredFields.contains(field.getName()))
                                                   .filter(field -> canReadFieldValue(field, actual))
                                                   .map(Field::getName)
                                                   .filter(name -> getPropertyOrFieldValue(actual, name) != null)
                                                   .collect(toList());
    if (!nonNullFieldNames.isEmpty()) {
      throw assertionErrorCreator.assertionError(info, shouldHaveAllNullFields(actual, nonNullFieldNames,
                                                                               list(propertiesOrFieldsToIgnore)));
    }
  }

  private <A> Object getPropertyOrFieldValue(A a, String fieldName) {
    return PropertyOrFieldSupport.COMPARISON.getValueOf(fieldName, a);
  }

  /**
   * Verifies that the object has the named field or property.
   *
   * @param <A> the actual object type
   * @param info assertion information
   * @param actual the actual object
   * @param name the field or property name
   */
  public <A> void assertHasFieldOrProperty(AssertionInfo info, A actual, String name) {
    assertNotNull(info, actual);
    try {
      extractPropertyOrField(actual, name);
    } catch (IntrospectionError error) {
      error.getterInvocationException()
           .ifPresent(this::throwAsRuntime);
      throw assertionErrorCreator.assertionError(info, shouldHavePropertyOrField(actual, name));
    }
  }

  /**
   * Verifies the value of a named field or property.
   *
   * @param <A> the actual object type
   * @param info assertion information
   * @param actual the actual object
   * @param name the field or property name
   * @param expectedValue the expected value
   */
  public <A> void assertHasFieldOrPropertyWithValue(AssertionInfo info, A actual, String name, Object expectedValue) {
    assertHasFieldOrProperty(info, actual, name);
    Object value = extractPropertyOrField(actual, name);
    if (!deepEquals(value, expectedValue))
      throw assertionErrorCreator.assertionError(info, shouldHavePropertyOrFieldWithValue(actual, name, expectedValue, value));
  }

  /**
   * Verifies that the object declares only the named fields.
   *
   * @param <A> the actual object type
   * @param info assertion information
   * @param actual the actual object
   * @param names the expected field names
   */
  public <A> void assertHasOnlyFields(AssertionInfo info, A actual, String... names) {
    assertNotNull(info, actual);
    checkArgument(names != null, "Given fields/properties are null");
    List<String> expectedFields = stream(names).sorted().toList();
    Field[] declaredFields = actual.getClass().getDeclaredFields();
    List<String> actualFields = stream(declaredFields).filter(field -> !isStatic(field.getModifiers()))
                                                      .filter(field -> !field.isSynthetic())
                                                      .map(Field::getName)
                                                      .sorted()
                                                      .toList();
    if (!expectedFields.equals(actualFields)) {
      List<String> fieldsNotFound = stream(names).filter(name -> !actualFields.contains(name)).collect(toList());
      List<String> extraFields = actualFields.stream()
                                             .filter(actualField -> !expectedFields.contains(actualField))
                                             .collect(toList());
      throw assertionErrorCreator.assertionError(info, shouldContainOnly(actual, names, fieldsNotFound, extraFields,
                                                                         FIELDS_GROUP_DESCRIPTION));
    }
  }

  private <A> Object extractPropertyOrField(A actual, String name) {
    return PropertyOrFieldSupport.EXTRACTION.getValueOf(name, actual);
  }

  private void throwAsRuntime(Throwable ex) {
    if (ex instanceof RuntimeException exception) {
      throw exception;
    }
    throw new RuntimeException(ex);
  }
}
