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
package org.assertj.core.api.recursive;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.util.Lists.list;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.assertj.core.api.RecursiveComparisonAssert;
import org.assertj.core.api.recursive.comparison.FieldLocation;
import org.assertj.core.util.Strings;

/**
 * Base configuration for recursive operations.
 */
public abstract class AbstractRecursiveOperationConfiguration {

  /** The default delimiter used in configuration descriptions. */
  protected static final String DEFAULT_DELIMITER = ", ";

  private final Set<String> ignoredFields = new LinkedHashSet<>();
  private final List<Pattern> ignoredFieldsRegexes = new ArrayList<>();
  private final Set<Class<?>> ignoredTypes = new LinkedHashSet<>();
  private final List<Pattern> ignoredTypesRegexes = new ArrayList<>();

  /**
   * Creates a configuration from the given builder.
   *
   * @param builder the builder containing the configuration
   */
  protected AbstractRecursiveOperationConfiguration(AbstractBuilder<?> builder) {
    ignoreFields(builder.ignoredFields);
    ignoreFieldsMatchingRegexes(builder.ignoredFieldsMatchingRegexes);
    ignoreFieldsOfTypes(builder.ignoredTypes);
  }

  /** Creates an empty recursive operation configuration. */
  protected AbstractRecursiveOperationConfiguration() {}

  /// Adds the given fields to the set of fields from the object under test to ignore in the recursive comparison.
  ///
  /// The fields are ignored by name, not by value.
  ///
  /// See
  /// [RecursiveComparisonAssert#ignoringFields(String...)][org.assertj.core.api.RecursiveComparisonAssert#ignoringFields(String...)]
  /// for examples.
  ///
  /// @param fieldsToIgnore the fields of the object under test to ignore in the comparison.
  public void ignoreFields(String... fieldsToIgnore) {
    List<String> fieldLocations = list(fieldsToIgnore);
    ignoredFields.addAll(fieldLocations);
  }

  /// Returns the set of fields from the object under test to ignore in the recursive comparison.
  ///
  /// @return the set of fields from the object under test to ignore in the recursive comparison.
  public Set<String> getIgnoredFields() {
    return ignoredFields;
  }

  /// Allows to ignore in the recursive comparison the object under test fields matching the given regexes. The given
  /// regexes are added to the already registered ones.
  ///
  /// See
  /// [RecursiveComparisonAssert#ignoringFieldsMatchingRegexes(String...)][org.assertj.core.api.RecursiveComparisonAssert#ignoringFieldsMatchingRegexes(String...)]
  /// for examples.
  ///
  /// @param regexes regexes used to ignore fields in the comparison.
  public void ignoreFieldsMatchingRegexes(String... regexes) {
    List<Pattern> patterns = toPatterns(regexes);
    ignoredFieldsRegexes.addAll(patterns);
  }

  /**
   * Returns the regexes used to ignore fields.
   *
   * @return the ignored field regexes
   */
  public List<Pattern> getIgnoredFieldsRegexes() {
    return ignoredFieldsRegexes;
  }

  /**
   * Returns true if some {@link #ignoredFields} or {@link #ignoredFieldsRegexes} were set, false otherwise.
   *
   * @return true if some {@link #ignoredFields} or {@link #ignoredFieldsRegexes} were set, false otherwise.
   */
  public boolean hasIgnoredFieldsRules() {
    return !ignoredFields.isEmpty() || !ignoredFieldsRegexes.isEmpty();
  }

  /**
   * Makes the recursive assertion to ignore the object under test fields of the given types.
   * The fields are ignored if their types <b>exactly match one of the ignored types</b>, for example if a field is a subtype of an ignored type it is not ignored.
   * <p>
   * If some object under test fields are null it is not possible to evaluate their types and thus these fields are not ignored.
   * <p>
   * Example: see {@link RecursiveComparisonAssert#ignoringFieldsOfTypes(Class[])}.
   *
   * @param types the types of the object under test to ignore in the comparison.
   */
  public void ignoreFieldsOfTypes(Class<?>... types) {
    stream(types).map(AbstractRecursiveOperationConfiguration::asWrapperIfPrimitiveType).forEach(ignoredTypes::add);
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
  /// primitive types is to use [#ignoreFieldsOfTypes(Class\[\])].
  /// Another way is to ignore the wrapping type, for example ignoring `java.lang.Integer` ignores both
  /// `java.lang.Integer` and `int` fields.
  ///
  /// Example: see [org.assertj.core.api.RecursiveComparisonAssert#ignoringFieldsOfTypesMatchingRegexes(String...)].
  ///
  /// @param regexes regexes specifying the types to ignore.
  public void ignoreFieldsOfTypesMatchingRegexes(String... regexes) {
    List<Pattern> patterns = toPatterns(regexes);
    ignoredTypesRegexes.addAll(patterns);
  }

  /**
   * Returns the wrapper type for a primitive type, or the type itself otherwise.
   *
   * @param type the type to convert
   * @return the corresponding wrapper type or the original type
   */
  protected static Class<?> asWrapperIfPrimitiveType(Class<?> type) {
    if (!type.isPrimitive()) return type;
    if (type.equals(boolean.class)) return Boolean.class;
    if (type.equals(byte.class)) return Byte.class;
    if (type.equals(int.class)) return Integer.class;
    if (type.equals(short.class)) return Short.class;
    if (type.equals(char.class)) return Character.class;
    if (type.equals(float.class)) return Float.class;
    if (type.equals(double.class)) return Double.class;
    // should not arrive here since we have tested primitive types first
    return type;
  }

  /// Returns the set of fields from the object under test types to ignore in the recursive comparison.
  ///
  /// @return the set of fields from the object under test types to ignore in the recursive comparison.
  public Set<Class<?>> getIgnoredTypes() {
    return ignoredTypes;
  }

  /// Returns the regexes that will be used to ignore fields with types matching these regexes in the recursive
  /// comparison.
  ///
  /// @return the regexes that will be used to ignore fields with types matching these regexes in the recursive
  ///         comparison.
  public List<Pattern> getIgnoredTypesRegexes() {
    return ignoredTypesRegexes;
  }

  /**
   * Appends the ignored fields to the given description.
   *
   * @param description the description to update
   */
  protected void describeIgnoredFields(StringBuilder description) {
    if (!getIgnoredFields().isEmpty())
      description.append("- the following fields were ignored in the comparison: %s%n".formatted(describeIgnoredFields()));
  }

  /**
   * Appends the ignored field regexes to the given description.
   *
   * @param description the description to update
   */
  protected void describeIgnoredFieldsRegexes(StringBuilder description) {
    if (!getIgnoredFieldsRegexes().isEmpty())
      description.append("- the fields matching the following regexes were ignored in the comparison: %s%n".formatted(
                                                                                                                      describeRegexes(getIgnoredFieldsRegexes())));
  }

  /**
   * Describes the ignored field types.
   *
   * @return the ignored field types description
   */
  protected String describeIgnoredTypes() {
    List<String> typesDescription = getIgnoredTypes().stream()
                                                     .map(Class::getName)
                                                     .collect(toList());
    return join(typesDescription);
  }

  /**
   * Describes the given regular expression patterns.
   *
   * @param regexes the patterns to describe
   * @return the patterns description
   */
  protected String describeRegexes(List<Pattern> regexes) {
    List<String> fieldsDescription = regexes.stream()
                                            .map(Pattern::pattern)
                                            .toList();
    return join(fieldsDescription);
  }

  /**
   * Joins the given description elements.
   *
   * @param typesDescription the elements to join
   * @return the joined description
   */
  protected static String join(Collection<String> typesDescription) {
    return Strings.join(typesDescription).with(DEFAULT_DELIMITER);
  }

  /**
   * Checks whether the given field location matches an ignored field regex.
   *
   * @param fieldLocation the field location to check
   * @return whether the field matches an ignored regex
   */
  public boolean matchesAnIgnoredFieldRegex(FieldLocation fieldLocation) {
    // checks parent fields as if a parent field is ignored all subfields (including this field location) should be too.
    return getIgnoredFieldsRegexes().stream().anyMatch(fieldLocation::hierarchyMatchesRegex);
  }

  /**
   * Checks whether the given field location matches an ignored field.
   *
   * @param fieldLocation the field location to check
   * @return whether the field is ignored
   */
  public boolean matchesAnIgnoredField(FieldLocation fieldLocation) {
    // checks parent fields as if a parent field is ignored all subfields (including this field location) should be too.
    return getIgnoredFields().stream().anyMatch(fieldLocation::hierarchyMatches);
  }

  private String describeIgnoredFields() {
    return join(getIgnoredFields());
  }

  /**
   * Base builder for recursive operation configurations.
   *
   * @param <BUILDER_TYPE> the concrete builder type
   */
  protected static class AbstractBuilder<BUILDER_TYPE extends AbstractBuilder<BUILDER_TYPE>> {
    private final BUILDER_TYPE thisBuilder;

    private String[] ignoredFields = {};
    private String[] ignoredFieldsMatchingRegexes = {};
    private Class<?>[] ignoredTypes = {};

    /**
     * Creates a new builder.
     *
     * @param selfType the concrete builder type
     */
    @SuppressWarnings("unchecked")
    protected AbstractBuilder(Class<? extends AbstractBuilder<BUILDER_TYPE>> selfType) {
      thisBuilder = (BUILDER_TYPE) selfType.cast(this);
    }

    /// Adds the given fields to the set of fields from the object under test to ignore in the recursive comparison.
    /// Nested fields can be specified like this: home.address.street.
    ///
    /// See
    /// [RecursiveComparisonAssert#ignoringFields(String...)][org.assertj.core.api.RecursiveComparisonAssert#ignoringFields(String...)]
    /// for examples.
    ///
    /// @param fieldsToIgnore the fields of the object under test to ignore in the comparison.
    /// @return this builder.
    public BUILDER_TYPE withIgnoredFields(String... fieldsToIgnore) {
      this.ignoredFields = fieldsToIgnore;
      return thisBuilder;
    }

    /// Allows to ignore in the recursive comparison the object under test fields matching the given regexes. The given
    /// regexes are added to the already registered ones.
    ///
    /// See
    /// [RecursiveComparisonAssert#ignoringFieldsMatchingRegexes(String...)][org.assertj.core.api.RecursiveComparisonAssert#ignoringFieldsMatchingRegexes(String...)]
    /// for examples.
    ///
    /// @param regexes regexes used to ignore fields in the comparison.
    /// @return this builder.
    public BUILDER_TYPE withIgnoredFieldsMatchingRegexes(String... regexes) {
      this.ignoredFieldsMatchingRegexes = regexes;
      return thisBuilder;
    }

    /// Adds the given types to the list fields from the object under test types to ignore in the recursive comparison.
    /// The fields are ignored if their types exactly match one of the ignored types, if a field is a subtype of an
    /// ignored type it won't be ignored.
    ///
    /// Note that if some object under test fields are null, they are not ignored by this method as their type can't be
    /// evaluated.
    ///
    /// See
    /// [RecursiveComparisonAssert#ignoringFieldsOfTypes(Class...)][org.assertj.core.api.RecursiveComparisonAssert#ignoringFields(String...)]
    /// for examples.
    ///
    /// @param types the types of the object under test to ignore in the comparison.
    /// @return this builder.
    public BUILDER_TYPE withIgnoredFieldsOfTypes(Class<?>... types) {
      this.ignoredTypes = types;
      return thisBuilder;
    }
  }

  private static List<Pattern> toPatterns(String[] regexes) {
    return Stream.of(regexes)
                 .map(Pattern::compile)
                 .collect(toList());
  }

}
