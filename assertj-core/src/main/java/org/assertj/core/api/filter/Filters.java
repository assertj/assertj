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
package org.assertj.core.api.filter;

import static java.util.Objects.deepEquals;
import static java.util.Objects.requireNonNull;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.util.Lists.newArrayList;
import static org.assertj.core.util.Preconditions.checkArgument;

import java.util.List;

import org.assertj.core.api.Condition;
import org.assertj.core.util.Strings;
import org.assertj.core.util.introspection.PropertyOrFieldSupport;

/// Filters the elements of a given [Iterable] or array according to the specified filter criteria.
///
/// Filter criteria can be expressed using [Condition] in two different ways:
///
/// - on the iterable elements themselves using [Filters#being(Condition)] or [Filters#having(Condition)].
/// - using a pseudo filter language on element properties or fields using [Filters#with(String)] followed by
///   a call to [Filters#matching(Condition)]
///
/// Additionally, you can also filter on element properties or fields using [Filters#equalsTo(Object)] or
/// [Filters#notEqualsTo(Object)].
///
/// Example of usage filtering on the elements themselves using a [Condition][Condition]:
/// ```java
/// List<Player> players = ...;
///
/// Condition<Player> potentialMVP = new Condition<Player>("is a possible MVP") {
///   public boolean matches(Player player) {
///     return player.getPointsPerGame() > 20 && player.getAssistsPerGame() > 7;
///   };
/// };
///
/// // use filter static method to build Filters
/// assertThat(filter(players).being(potentialMVP).get()).containsOnly(james, rose);
/// ```
///
/// Example of usage with selection of properties and fields using matching:
/// ```java
/// Condition<Integer> greaterThan20 = new Condition<>(i -> i > 20, "> 20");
/// Condition<Integer> greaterThan7 = new Condition<>(i -> i > 7, "> 7");
///
/// List<Player> filtered = filter(players).with("pointsPerGame").matching(greaterThan20)
///                                        .with("assistsPerGame").matching(greaterThan7).get();
/// assertThat(filtered).containsOnly(jordan);
/// ```
///
/// @author Joel Costigliola
/// @author Mikhail Mazursky
/// @param <E> the type of element of the iterable to filter.
public class Filters<E> {

  // initialIterable is never modified, it represents the group before any filters have been performed
  private final Iterable<E> initialIterable;
  private List<E> filteredIterable;

  private static final PropertyOrFieldSupport PROPERTY_OR_FIELD_SUPPORT = PropertyOrFieldSupport.EXTRACTION;

  /// The name of the property used for filtering.
  private String propertyOrFieldNameToFilterOn;

  /// Creates a new [Filters] with the [Iterable] to filter.
  ///
  /// Chain this call to express filter criteria either by a [Condition] or a pseudo filter language on elements
  /// properties or fields (reading private fields is supported but disabled by calling
  /// [Assertions.setAllowExtractingPrivateFields(false)][org.assertj.core.api.Assertions#setAllowExtractingPrivateFields(boolean)].
  ///
  /// Note that the given [Iterable] is not modified, the filters are performed on a copy.
  ///
  /// With fluent filter language on element properties/fields :
  /// ```java
  /// List<Player> players = ...;
  ///
  /// Condition<Integer> greaterThan20 = new Condition<>(i -> i > 20, "> 20");
  /// Condition<Integer> greaterThan7 = new Condition<>(i -> i > 7, "> 7");
  ///
  /// List<Player> filtered = filter(players).with("pointsPerGame").matching(greaterThan20)
  ///                                        .and("assistsPerGame").matching(greaterThan7).get();
  /// assertThat(filtered).containsOnly(james, rose);
  /// ```
  ///
  /// With [Condition] :
  /// ```java
  /// Condition<Player> potentialMVP = new Condition<Player>("is a possible MVP") {
  ///   public boolean matches(Player player) {
  ///     return player.getPointsPerGame() > 20 && player.getAssistsPerGame() > 7;
  ///   };
  /// };
  ///
  /// // use filter static method to build Filters
  /// assertThat(filter(players).being(potentialMVP).get()).containsOnly(james, rose);
  /// ```
  ///
  /// @param <E> the iterable elements type.
  /// @param iterable the `Iterable` to filter.
  /// @return the created [Filters].
  /// @throws NullPointerException if the given iterable is `null`.
  public static <E> Filters<E> filter(Iterable<E> iterable) {
    return new Filters<>(requireNonNull(iterable, "The iterable to filter should not be null"));
  }

  /// Creates a new [Filters] with the array to filter.
  ///
  /// Chain this call to express filter criteria either by a [Condition] or a pseudo filter language on elements
  /// properties.
  ///
  /// Note that the given array is not modified, the filters are performed on an [Iterable] copy of the array.
  ///
  /// With [Condition] :
  /// ```java
  /// Player[] players = ...;
  ///
  /// Condition<Integer> greaterThan20 = new Condition<>(i -> i > 20, "> 20");
  /// Condition<Integer> greaterThan7 = new Condition<>(i -> i > 7, "> 7");
  ///
  /// List<Player> filtered = filter(players).with("pointsPerGame").matching(greaterThan20)
  ///                                        .and("assistsPerGame").matching(greaterThan7).get();
  /// assertThat(filtered).containsOnly(james, rose);
  /// ```
  ///
  /// With [Condition] :
  /// ```java
  /// Condition<Player> potentialMVP = new Condition<Player>("is a possible MVP") {
  ///   public boolean matches(Player player) {
  ///     return player.getPointsPerGame() > 20 && player.getAssistsPerGame() > 7;
  ///   };
  /// };
  ///
  /// // use filter static method to build Filters
  /// assertThat(filter(players).being(potentialMVP).get()).containsOnly(james, rose);
  /// ```
  ///
  /// @param <E> the array elements type.
  /// @param array the array to filter.
  /// @return the created [Filters].
  /// @throws NullPointerException if the given array is `null`.
  public static <E> Filters<E> filter(E[] array) {
    return new Filters<>(requireNonNull(array, "The array to filter should not be null"));
  }

  private Filters(Iterable<E> iterable) {
    this.initialIterable = iterable;
    // copy list to avoid modifying iterable
    this.filteredIterable = newArrayList(iterable);
  }

  private Filters(E[] array) {
    this(newArrayList(array));
  }

  /// Filter the underlying group, keeping only elements satisfying the given [Condition].
  /// Same as [#having(Condition)] - pick the method you prefer to have the most readable code.
  ///
  /// ```java
  /// List<Player> players = ...;
  ///
  /// Condition<Player> potentialMVP = new Condition<Player>("is a possible MVP") {
  ///   public boolean matches(Player player) {
  ///     return player.getPointsPerGame() > 20 && player.getAssistsPerGame() > 7;
  ///   };
  /// };
  ///
  /// // use filter static method to build Filters
  /// assertThat(filter(players).being(potentialMVP).get()).containsOnly(james, rose);
  /// ```
  ///
  /// @param condition the filter [Condition].
  /// @return this [Filters] to chain other filter operations.
  /// @throws IllegalArgumentException if the given condition is `null`.
  public Filters<E> being(Condition<? super E> condition) {
    return having(condition);
  }

  /// Filter the underlying group, keeping only elements satisfying the given [Condition].
  /// Same as [#being(Condition)] - pick the method you prefer to have the most readable code.
  ///
  /// ```java
  /// List<Player> players = ...;
  ///
  /// Condition<Player> mvpStats = new Condition<Player>("is a possible MVP") {
  ///   public boolean matches(Player player) {
  ///     return player.getPointsPerGame() > 20 && player.getAssistsPerGame() > 7;
  ///   };
  /// };
  ///
  /// // use filter static method to build Filters
  /// assertThat(filter(players).having(mvpStats).get()).containsOnly(james, rose);
  /// ```
  ///
  /// @param condition the filter [Condition].
  /// @return this [Filters] to chain other filter operations.
  /// @throws IllegalArgumentException if the given condition is `null`.
  public Filters<E> having(Condition<? super E> condition) {
    checkArgument(condition != null, "The filter condition should not be null");
    return applyFilterCondition(condition);
  }

  private Filters<E> applyFilterCondition(Condition<? super E> condition) {
    this.filteredIterable = filteredIterable.stream().filter(condition::matches).collect(toList());
    return this;
  }

  /// Filter the underlying group, keeping only elements with a property equals to given value, it may be a nested
  /// property like`"address.street.name"`.
  ///
  /// If the field is an array or a list, you can access a specific elements using brackets notation,
  /// ex: `friends[1]` to get the second element of the friends array/list field.
  ///
  /// Let's, for example, filter Employees with name "Alex":
  /// ```java
  /// filter(employees).with("name", "Alex").get();
  /// ```
  ///
  /// which is shortcut of:
  /// ```java
  /// filter(employees).with("name").equalsTo("Alex").get();
  /// ```
  ///
  /// @param propertyOrFieldName the name of the property/field whose value will compared to given value. It may be a
  ///          nested property.
  /// @param propertyValue the expected property value.
  /// @return this [Filters] to chain other filter operations.
  /// @throws org.assertj.core.util.introspection.IntrospectionError if an element in the given `Iterable` does not have
  ///           a property with a given propertyOrFieldName.
  /// @throws IllegalArgumentException if the given propertyOrFieldName is `null`.
  public Filters<E> with(String propertyOrFieldName, Object propertyValue) {
    validatePropertyOrFieldName(propertyOrFieldName);
    propertyOrFieldNameToFilterOn = propertyOrFieldName;
    return equalsTo(propertyValue);
  }

  /// Sets the name of the property used for filtering, it may be a nested property like
  /// `"address.street.name"`.
  ///
  /// If the field is an array or a list, you can access a specific elements using brackets notation,
  /// ex: `friends[1]` to get the second element of the friends array/list field.
  ///
  /// The typical usage is to chain this call with a comparison method, for example :
  /// ```java
  /// filter(employees).with("name").equalsTo("Alex").get();
  /// ```
  ///
  /// @param propertyOrFieldName the name of the property/field used for filtering. It may be a nested property.
  /// @return this [Filters] to chain other filter operation.
  /// @throws IllegalArgumentException if the given propertyOrFieldName is `null`.
  public Filters<E> with(String propertyOrFieldName) {
    validatePropertyOrFieldName(propertyOrFieldName);
    propertyOrFieldNameToFilterOn = propertyOrFieldName;
    return this;
  }

  private void validatePropertyOrFieldName(String propertyOrFieldName) {
    checkArgument(!Strings.isNullOrEmpty(propertyOrFieldName),
                  "The property/field name to filter on should not be null or empty");
  }

  /// Alias of [#with(String)] for synthetic sugar to write things like :
  /// ```java
  /// filter(employees).with("name").equalsTo("Alex").and("job").notEqualsTo("lawyer").get();
  /// ```
  ///
  /// @param propertyOrFieldName the name of the property/field used for filtering. It may be a nested property.
  /// @return this [Filters] to chain other filter operation.
  /// @throws IllegalArgumentException if the given propertyOrFieldName is `null`.
  public Filters<E> and(String propertyOrFieldName) {
    return with(propertyOrFieldName);
  }

  /// Filters the underlying iterable to keep elements with the property (specified by [#with(String)]) that
  /// are **equal to** the given value.
  ///
  /// Typical usage :
  /// ```java
  /// filter(employees).with("name").equalsTo("Luke").get();
  /// ```
  ///
  /// @param propertyValue the filter value.
  /// @return this [Filters] to chain other filter operation.
  /// @throws IllegalArgumentException if the property name to filter on has not been set.
  public Filters<E> equalsTo(Object propertyValue) {
    checkPropertyNameToFilterOnIsNotNull();
    return matching(new Condition<>(elem -> deepEquals(elem, propertyValue), "equalsTo(%s)", propertyValue));
  }

  /// Filters the underlying iterable to keep elements with the property (specified by [#with(String)]) that
  /// are **not equal to** the given value.
  ///
  /// Typical usage :
  /// ```java
  /// filter(employees).with("name").notEqualsTo("Vader").get();
  /// ```
  ///
  /// @param propertyValue the filter value.
  /// @return this [Filters] to chain other filter operation.
  /// @throws IllegalArgumentException if the property name to filter on has not been set.
  public Filters<E> notEqualsTo(Object propertyValue) {
    checkPropertyNameToFilterOnIsNotNull();
    return matching(new Condition<>(elem -> !deepEquals(elem, propertyValue), "notEqualsTo(%s)", propertyValue));
  }

  /// Filters the underlying iterable to keep elements with the property (specified by [#with(String)])
  /// that **match** the given condition.
  ///
  /// Typical usage :
  /// ```java
  /// Condition<String> minor = new Condition<>(age -> age < 19, "minor");
  ///
  /// filter(employees).with("age").matching(minor).get();
  /// ```
  ///
  /// @param <T> the condition input type
  /// @param condition the condition to match
  /// @return this [Filters] to chain other filter operation.
  /// @throws IllegalArgumentException if the property name to filter on has not been set.
  /// @throws IllegalArgumentException if the given condition is `null` or the type does not match
  ///           the type of the selected property.
  public <T> Filters<E> matching(Condition<T> condition) {
    checkPropertyNameToFilterOnIsNotNull();
    checkArgument(condition != null, "The filter condition should not be null");
    this.filteredIterable = filteredIterable.stream().filter(element -> {
      Object propertyValueOfCurrentElement = PROPERTY_OR_FIELD_SUPPORT.getValueOf(propertyOrFieldNameToFilterOn, element);
      try {
        return condition.matches((T) propertyValueOfCurrentElement);
      } catch (ClassCastException e) {
        throw new IllegalArgumentException("Condition type does not match the property type.");
      }
    }).toList();
    return this;
  }

  private void checkPropertyNameToFilterOnIsNotNull() {
    checkArgument(propertyOrFieldNameToFilterOn != null,
                  "The property name to filter on has not been set - no filtering is possible");
  }

  /// Filters the underlying iterable to keep object with property (specified by [#with(String)]) **equals to**
  /// one of the given values.
  ///
  /// Typical usage :
  /// ```java
  /// filter(players).with("team").in("Bulls", "Lakers").get();
  /// ```
  ///
  /// @param propertyValues the filter values.
  /// @return this [Filters] to chain other filter operation.
  /// @throws IllegalArgumentException if the property name to filter on has not been set.
  public Filters<E> in(Object... propertyValues) {
    checkPropertyNameToFilterOnIsNotNull();
    this.filteredIterable = filteredIterable.stream().filter(element -> {
      Object propertyValueOfCurrentElement = PROPERTY_OR_FIELD_SUPPORT.getValueOf(propertyOrFieldNameToFilterOn, element);
      return isItemInArray(propertyValueOfCurrentElement, propertyValues);
    }).collect(toList());
    return this;
  }

  /// Filters the underlying iterable to keep object with property (specified by [#with(String)]) **not in** the
  /// given values.
  ///
  /// Typical usage :
  /// ```java
  /// filter(players).with("team").notIn("Heat", "Lakers").get();
  /// ```
  ///
  /// @param propertyValues the filter values.
  /// @return this [Filters] to chain other filter operation.
  /// @throws IllegalArgumentException if the property name to filter on has not been set.
  public Filters<E> notIn(Object... propertyValues) {
    checkPropertyNameToFilterOnIsNotNull();
    this.filteredIterable = filteredIterable.stream().filter(element -> {
      Object propertyValueOfCurrentElement = PROPERTY_OR_FIELD_SUPPORT.getValueOf(propertyOrFieldNameToFilterOn, element);
      return !isItemInArray(propertyValueOfCurrentElement, propertyValues);
    }).collect(toList());
    return this;
  }

  /// Returns `true` if given item is in given array, `false` otherwise.
  ///
  /// @param item the object to look for in arrayOfValues
  /// @param arrayOfValues the array of values
  /// @return `true` if given item is in given array, `false` otherwise.
  private static boolean isItemInArray(Object item, Object[] arrayOfValues) {
    for (Object value : arrayOfValues)
      if (deepEquals(value, item)) return true;
    return false;
  }

  /// Returns the resulting filtered Iterable\<E> (even if the constructor parameter type was an array).
  ///
  /// @return the Iterable\<E> containing the filtered elements.
  public List<E> get() {
    return filteredIterable;
  }

}
