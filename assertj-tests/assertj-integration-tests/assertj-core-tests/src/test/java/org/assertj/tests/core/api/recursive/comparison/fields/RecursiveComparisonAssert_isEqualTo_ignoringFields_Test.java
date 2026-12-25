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
package org.assertj.tests.core.api.recursive.comparison.fields;

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.data.MapEntry.entry;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Sets.newHashSet;
import static org.assertj.tests.core.api.recursive.data.WithMap.withMap;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.testkit.Maps.treeMapOf;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.stream.Stream;

import org.assertj.core.api.recursive.comparison.ComparisonDifference;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.assertj.core.data.MapEntry;
import org.assertj.tests.core.api.recursive.data.Address;
import org.assertj.tests.core.api.recursive.data.Giant;
import org.assertj.tests.core.api.recursive.data.Human;
import org.assertj.tests.core.api.recursive.data.Person;
import org.assertj.tests.core.api.recursive.data.WithObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@SuppressWarnings("unused")
class RecursiveComparisonAssert_isEqualTo_ignoringFields_Test extends WithComparingFieldsIntrospectionStrategyBaseTest {

  @ParameterizedTest(name = "{2}: actual={0} / expected={1}")
  @MethodSource("recursivelyEqualObjectsIgnoringActualNullValues")
  void should_pass_when_actual_null_fields_are_ignored(Object actual, Object expected, String testDescription) {
    assertThat(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                      .ignoringActualNullFields()
                      .isEqualTo(expected);
  }

  private static Stream<Arguments> recursivelyEqualObjectsIgnoringActualNullValues() {
    Person person1 = new Person(null);
    person1.home.address.number = 1;

    Person person2 = new Person("John");
    person2.home.address.number = 1;

    Person person3 = new Person(null);
    person3.home = null;

    Human person4 = new Human();
    person4.name = "John";
    person4.home.address.number = 1;

    Human person5 = new Human();
    person5.home.address.number = 1;

    Person person6 = new Person();
    person6.name = "John";
    person6.neighbour = null;
    person6.dateOfBirth = null;
    person6.home.address = null;

    Person person7 = new Person();
    person7.name = "John";
    person7.neighbour = new Person("Jack");
    person7.neighbour.home = null;
    person7.neighbour.neighbour = new Person("James");
    person7.neighbour.neighbour.home.address = null;
    person7.home.address = null;

    Person person8 = new Person();
    person8.name = "John";
    person8.neighbour = new Person("Jack");
    person8.neighbour.home.address.number = 123;
    person8.neighbour.neighbour = new Person("James");
    person8.neighbour.neighbour.home.address.number = 456;

    return Stream.of(arguments(person1, person2, "same data, same type, except for actual null fields"),
                     arguments(person3, person1, "all actual fields are null, should be equal to anything"),
                     arguments(person3, person2, "all actual fields are null, should be equal to anything"),
                     arguments(person3, person3, "all actual fields are null, should be equal to anything"),
                     arguments(person3, person4, "same data, different type, actual has null fields"),
                     arguments(person5, person2, "same data, different type, actual has null fields"),
                     arguments(person6, person2, "same data, different type, actual has only non null name"),
                     arguments(person6, person7, "same data, actual has only non null name"),
                     arguments(person6, person8, "same data, actual has only non null name"),
                     arguments(person7, person8, "same data, actual has null fields deep in its graph"));
  }

  @Test
  void should_fail_when_actual_differs_from_expected_even_when_all_empty_optional_actual_fields_are_ignored() {
    // GIVEN
    Person actual = new Person("John");
    actual.home.address.number = 1;
    actual.phone = Optional.empty();
    actual.age = OptionalInt.empty();
    actual.id = OptionalLong.empty();
    actual.weight = OptionalDouble.empty();

    Person expected = new Person("John");
    expected.home.address.number = 2;
    expected.phone = Optional.of("123-456-789");
    expected.age = OptionalInt.of(33);
    expected.id = OptionalLong.of(123456);
    expected.weight = OptionalDouble.of(1.80);

    recursiveComparisonConfiguration.setIgnoreAllActualEmptyOptionalFields(true);

    // WHEN/THEN
    ComparisonDifference comparisonDifference = javaTypeDiff("home.address.number", 1, 2);
    compareRecursivelyFailsWithDifferences(actual, expected, comparisonDifference);
  }

  @Test
  void should_fail_when_actual_differs_from_expected_even_when_all_null_actual_fields_are_ignored() {
    // GIVEN
    Person actual = new Person(null);
    actual.home.address.number = 1;
    actual.dateOfBirth = null;
    actual.neighbour = null;
    Person expected = new Person("John");
    expected.home.address.number = 2;
    recursiveComparisonConfiguration.setIgnoreAllActualNullFields(true);
    // WHEN/THEN
    ComparisonDifference comparisonDifference = javaTypeDiff("home.address.number", 1, 2);
    compareRecursivelyFailsWithDifferences(actual, expected, comparisonDifference);
  }

  @Test
  void should_fail_when_actual_differs_from_expected_even_when_all_null_expected_fields_are_ignored() {
    // GIVEN
    Person actual = new Person("John");
    actual.home.address.number = 1;
    actual.dateOfBirth = new Date();
    actual.neighbour = new Person("Jack");
    Person expected = new Person(null);
    expected.home.address.number = 2;
    expected.dateOfBirth = null;
    expected.neighbour = null;
    recursiveComparisonConfiguration.setIgnoreAllExpectedNullFields(true);
    // WHEN/THEN
    ComparisonDifference comparisonDifference = javaTypeDiff("home.address.number", 1, 2);
    compareRecursivelyFailsWithDifferences(actual, expected, comparisonDifference);
  }

  @SuppressWarnings("unused")
  @ParameterizedTest(name = "{2}: actual={0} / expected={1} / ignored fields={3}")
  @MethodSource
  void should_pass_for_objects_with_the_same_data_when_given_fields_are_ignored(Object actual,
                                                                                Object expected,
                                                                                String testDescription,
                                                                                String[] ignoredFields) {
    assertThat(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                      .ignoringFields(ignoredFields)
                      .isEqualTo(expected);
  }

  private static Stream<Arguments> should_pass_for_objects_with_the_same_data_when_given_fields_are_ignored() {
    Person person1 = new Person("John");
    person1.home.address.number = 1;

    Giant giant1 = new Giant("Giant John", 3.1);
    giant1.home.address.number = 1;

    Person person2 = new Person("Jack");
    person2.home.address.number = 1;

    Person person3 = new Person("John");
    person3.home.address.number = 123;

    Human person4 = new Human();
    person4.name = "Jack";
    person4.home.address.number = 456;

    Person person5 = new Person();
    person5.home.address.number = 1;

    Person person6 = new Person();
    person6.home.address.number = 2;

    Person person7 = new Person("John");
    person7.neighbour = new Person("Jack");
    person7.neighbour.home.address.number = 123;
    person7.neighbour.neighbour = new Person("James");
    person7.neighbour.neighbour.home.address.number = 124;

    Person person8 = new Person("John");
    person8.neighbour = new Person("Jim");
    person8.neighbour.home.address.number = 123;
    person8.neighbour.neighbour = new Person("James");
    person8.neighbour.neighbour.home.address.number = 457;

    return Stream.of(arguments(person1, person2, "same data and type, except for one ignored field",
                               array("name")),
                     arguments(list(person1), list(person2), "list of same data and type, except for one ignored field",
                               array("name")),
                     arguments(array(person1), array(person2), "array of same data and type, except for one ignored field",
                               array("name")),
                     arguments(list(person1, giant1), list(person2, person1),
                               "list of same data except name and height which is not even a field from person1",
                               array("name", "height")),
                     arguments(array(person1, giant1), array(person2, person1),
                               "list of same data except name and height which is not even a field from person1",
                               array("name", "height")),
                     arguments(list(person3, person7), list(person4, person8),
                               "list of same data except name and height which is not even a field from person1",
                               array("name", "home.address.number", "neighbour.neighbour.home.address.number", "neighbour.name")),
                     arguments(array(person3, person7), array(person4, person8),
                               "array of same data except name and height which is not even a field from person1",
                               array("name", "home.address.number", "neighbour.neighbour.home.address.number", "neighbour.name")),
                     arguments(giant1, person1,
                               "different type, same data except name and height which is not even a field from person1",
                               array("name", "height")),
                     arguments(person3, person4, "same data, different type, except for several ignored fields",
                               array("name", "home.address.number")),
                     arguments(person5, person6, "same data except for one subfield of an ignored field",
                               array("home")),
                     arguments(person7, person8, "same data except for one subfield of an ignored field",
                               array("neighbour.neighbour.home.address.number", "neighbour.name")));
  }

  @SuppressWarnings("unused")
  @ParameterizedTest(name = "{2}: actual={0} / expected={1} / ignored fields={3}")
  @MethodSource
  void should_pass_for_maps_when_given_fields_are_ignored(Object actual,
                                                          Object expected,
                                                          String testDescription,
                                                          String[] ignoredFields) {
    assertThat(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                      .ignoringFields(ignoredFields)
                      .isEqualTo(expected);
  }

  private static Stream<Arguments> should_pass_for_maps_when_given_fields_are_ignored() {
    MapEntry<String, Person> tim = entry("spurs", new Person("Tim Duncan"));
    MapEntry<String, Person> manu = entry("spurs", new Person("Manu Ginobili"));
    MapEntry<String, Person> kobe = entry("lakers", new Person("Kobe Bryant"));
    MapEntry<String, String> firstNameJohn = entry("firstName", "John");
    MapEntry<String, String> lastNameDoe = entry("lastName", "Doe");
    MapEntry<String, String> lastNameWick = entry("lastName", "Wick");
    return Stream.of(arguments(mapOf(firstNameJohn, lastNameDoe),
                               mapOf(firstNameJohn, lastNameWick),
                               "maps with same size, one common root field ignored", array("lastName")),
                     arguments(mapOf(firstNameJohn, lastNameDoe),
                               mapOf(firstNameJohn, lastNameDoe, entry("age", "25")),
                               "maps of different size, one ignored field: 'age'", array("age")),
                     arguments(mapOf(firstNameJohn, lastNameDoe),
                               mapOf(firstNameJohn, lastNameWick, entry("age", "25")),
                               "maps of different size, two ignored fields: 'age', 'lastName'", array("age", "lastName")),
                     arguments(mapOf(firstNameJohn, lastNameDoe),
                               mapOf(firstNameJohn, lastNameWick, entry("age", "25")),
                               "maps of different size, all fields ignored", array("age", "lastName", "firstName")),
                     arguments(withMap(mapOf(firstNameJohn, lastNameDoe)),
                               withMap(mapOf(firstNameJohn, lastNameWick)),
                               "maps with same size, one common inner field ignored", array("map.lastName")),
                     arguments(withMap(mapOf(tim, kobe)),
                               withMap(mapOf(manu, kobe)),
                               "maps with same keys but the one where Person values differs is ignored",
                               array("map.spurs")),
                     arguments(treeMapOf(firstNameJohn, lastNameDoe),
                               treeMapOf(firstNameJohn, lastNameWick),
                               "ordered maps with same size, one common root field ignored", array("lastName")),
                     arguments(treeMapOf(firstNameJohn, lastNameDoe),
                               treeMapOf(firstNameJohn, lastNameDoe, entry("age", "25")),
                               "ordered maps of different size, one ignored field: 'age'", array("age")),
                     arguments(treeMapOf(firstNameJohn, lastNameDoe),
                               treeMapOf(firstNameJohn, lastNameWick, entry("age", "25")),
                               "ordered maps of different size, two ignored fields: 'age', 'lastName'", array("age", "lastName")),
                     arguments(treeMapOf(firstNameJohn, lastNameDoe),
                               treeMapOf(firstNameJohn, lastNameWick, entry("age", "25")),
                               "ordered maps of different size, all fields ignored", array("age", "lastName", "firstName")),
                     arguments(withMap(treeMapOf(firstNameJohn, lastNameDoe)),
                               withMap(treeMapOf(firstNameJohn, lastNameWick)),
                               "ordered maps with same size, one common inner field ignored", array("map.lastName")),
                     arguments(withMap(treeMapOf(tim, kobe)),
                               withMap(treeMapOf(manu, kobe)),
                               "ordered maps with same keys but the one where Person values differs is ignored",
                               array("map.spurs")));
  }

  @ParameterizedTest(name = "{2}: actual={0} / expected={1} / ignored fields regex={3}")
  @MethodSource
  void should_pass_for_maps_with_the_various_sizes_when_given_fields_are_ignored_by_regex(Object actual,
                                                                                          Object expected,
                                                                                          String testDescription,
                                                                                          String regex) {
    assertThat(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                      .ignoringFieldsMatchingRegexes(regex)
                      .isEqualTo(expected);
  }

  private static Stream<Arguments> should_pass_for_maps_with_the_various_sizes_when_given_fields_are_ignored_by_regex() {
    MapEntry<String, Person> tim = entry("spurs", new Person("Tim Duncan"));
    MapEntry<String, Person> manu = entry("spurs", new Person("Manu Ginobili"));
    MapEntry<String, Person> kobe = entry("lakers", new Person("Kobe Bryant"));
    MapEntry<String, String> firstNameJohn = entry("firstName", "John");
    MapEntry<String, String> lastNameDoe = entry("lastName", "Doe");
    MapEntry<String, String> lastNameWick = entry("lastName", "Wick");
    return Stream.of(arguments(mapOf(firstNameJohn, lastNameDoe),
                               mapOf(firstNameJohn, lastNameWick),
                               "maps with same size, one common root field ignored", ".astNa.."),
                     arguments(mapOf(firstNameJohn, lastNameDoe),
                               mapOf(firstNameJohn, lastNameDoe, entry("age", "25")),
                               "maps of different size, one ignored field: 'age'", "ag."),
                     arguments(mapOf(firstNameJohn, lastNameDoe),
                               mapOf(firstNameJohn, lastNameWick, entry("age", "25")),
                               "maps of different size, two ignored fields: 'age', 'lastName'", "age|lastName"),
                     arguments(mapOf(firstNameJohn, lastNameDoe),
                               mapOf(firstNameJohn, lastNameWick, entry("age", "25")),
                               "maps of different size, all fields ignored", "age|lastName|firstName"),
                     arguments(withMap(mapOf(firstNameJohn, lastNameDoe)),
                               withMap(mapOf(firstNameJohn, lastNameWick)),
                               "maps with same size, one common inner field ignored", "map\\.last.*"),
                     arguments(withMap(mapOf(tim, kobe)),
                               withMap(mapOf(manu, kobe)),
                               "maps with same keys but the one where Person values differs is ignored", "map\\.sp.*s"),
                     arguments(treeMapOf(firstNameJohn, lastNameDoe),
                               treeMapOf(firstNameJohn, lastNameWick),
                               "ordered maps with same size, one common root field ignored", "last.*"),
                     arguments(treeMapOf(firstNameJohn, lastNameDoe),
                               treeMapOf(firstNameJohn, lastNameDoe, entry("age", "25")),
                               "ordered maps of different size, one ignored field: 'age'", "a.e"),
                     arguments(treeMapOf(firstNameJohn, lastNameDoe),
                               treeMapOf(firstNameJohn, lastNameWick, entry("age", "25")),
                               "ordered maps of different size, two ignored fields: 'age', 'lastName'", "age|lastName"),
                     arguments(treeMapOf(firstNameJohn, lastNameDoe),
                               treeMapOf(firstNameJohn, lastNameWick, entry("age", "25")),
                               "ordered maps of different size, all fields ignored", "age|lastName|firstName"),
                     arguments(withMap(treeMapOf(firstNameJohn, lastNameDoe)),
                               withMap(treeMapOf(firstNameJohn, lastNameWick)),
                               "ordered maps with same size, one common inner field ignored", "map\\.la..Name"),
                     arguments(withMap(treeMapOf(tim, kobe)),
                               withMap(treeMapOf(manu, kobe)),
                               "maps with same keys but the one where Person values differs is ignored", "map\\.sp.*s"));
  }

  @ParameterizedTest(name = "{4}: actual={0} / expected={1} / ignored fields={2} / ignored fields={3}")
  @MethodSource
  void should_fail_as_ignored_field_is_not_matched_in_map(Object actual, Object expected, String[] ignoredFields,
                                                          ComparisonDifference difference, String testDescription) {
    // WHEN
    recursiveComparisonConfiguration.ignoreFields(ignoredFields);
    // THEN
    compareRecursivelyFailsWithDifferences(actual, expected, difference);
  }

  private static Stream<Arguments> should_fail_as_ignored_field_is_not_matched_in_map() {
    var actual1 = withMap(mapOf(entry("firstName", "John"), entry("lastName", "Doe")));
    var expected1 = withMap(mapOf(entry("firstName", "John"), entry("lastName", "Wick")));
    ComparisonDifference difference1 = diff("map", actual1.map, expected1.map,
                                            format("The following expected entries were not matched in the actual LinkedHashMap:%n  [{\"lastName\"=\"Wick\"}]"));

    Object actual2 = withMap(treeMapOf(entry("firstName", "John"), entry("lastName", "Doe")));
    Object expected2 = withMap(treeMapOf(entry("firstName", "John"), entry("lastName", "Wick")));
    ComparisonDifference difference2 = javaTypeDiff("map.lastName", "Doe", "Wick");

    return Stream.of(
                     arguments(actual1, expected1, array("lastName"), difference1,
                               "unordered maps, ignored field is not matched"),
                     arguments(actual2, expected2, array("lastName"), difference2, "ordered maps, ignored field is not matched"));
  }

  @ParameterizedTest(name = "{4}: actual={0} / expected={1} / ignored fields regex={2} / ignored fields={3}")
  @MethodSource
  void should_fail_as_ignored_field_by_regex_is_not_matched_in_map(Object actual, Object expected, String regex,
                                                                   ComparisonDifference difference, String testDescription) {
    // WHEN
    recursiveComparisonConfiguration.ignoreFieldsMatchingRegexes(regex);
    // THEN
    compareRecursivelyFailsWithDifferences(actual, expected, difference);
  }

  private static Stream<Arguments> should_fail_as_ignored_field_by_regex_is_not_matched_in_map() {
    var actual1 = withMap(mapOf(entry("firstName", "John"), entry("lastName", "Doe")));
    var expected1 = withMap(mapOf(entry("firstName", "John"), entry("lastName", "Wick")));
    ComparisonDifference difference1 = diff("map", actual1.map, expected1.map,
                                            format("The following expected entries were not matched in the actual LinkedHashMap:%n  [{\"lastName\"=\"Wick\"}]"));

    Object actual2 = withMap(treeMapOf(entry("firstName", "John"), entry("lastName", "Doe")));
    Object expected2 = withMap(treeMapOf(entry("firstName", "John"), entry("lastName", "Wick")));
    ComparisonDifference difference2 = javaTypeDiff("map.lastName", "Doe", "Wick");

    return Stream.of(arguments(actual1, expected1, ".ast.*", difference1, "unordered maps, ignored field is not matched"),
                     arguments(actual2, expected2, ".ast.*", difference2, "ordered maps, ignored field is not matched"));
  }

  @Test
  void should_fail_when_actual_differs_from_expected_even_when_some_fields_are_ignored() {
    // GIVEN
    Person actual = new Person("John");
    actual.home.address.number = 1;
    actual.dateOfBirth = new Date(123);
    actual.neighbour = new Person("Jack");
    actual.neighbour.home.address.number = 123;
    actual.neighbour.neighbour = new Person("James");
    actual.neighbour.neighbour.home.address.number = 124;

    Person expected = new Person("Jack");
    expected.home.address.number = 2;
    expected.dateOfBirth = new Date(456);
    expected.neighbour = new Person("Jim");
    expected.neighbour.home.address.number = 123;
    expected.neighbour.neighbour = new Person("James");
    expected.neighbour.neighbour.home.address.number = 457;

    recursiveComparisonConfiguration.ignoreFields("name", "home.address.number");

    // WHEN/THEN
    ComparisonDifference dateOfBirthDifference = javaTypeDiff("dateOfBirth", actual.dateOfBirth, expected.dateOfBirth);
    ComparisonDifference neighbourNameDifference = javaTypeDiff("neighbour.name",
                                                                actual.neighbour.name,
                                                                expected.neighbour.name);
    ComparisonDifference numberDifference = javaTypeDiff("neighbour.neighbour.home.address.number",
                                                         actual.neighbour.neighbour.home.address.number,
                                                         expected.neighbour.neighbour.home.address.number);
    compareRecursivelyFailsWithDifferences(actual, expected, dateOfBirthDifference, neighbourNameDifference, numberDifference);
  }

  @ParameterizedTest(name = "{2}: actual={0} / expected={1} / ignored fields regex={3}")
  @MethodSource
  void should_pass_when_fields_matching_given_regexes_are_ignored(Object actual,
                                                                  Object expected,
                                                                  String testDescription,
                                                                  String[] ignoredFieldRegexes) {
    assertThat(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                      .ignoringFieldsMatchingRegexes(ignoredFieldRegexes)
                      .isEqualTo(expected);
  }

  private static Stream<Arguments> should_pass_when_fields_matching_given_regexes_are_ignored() {
    Person person1 = new Person("John");
    person1.home.address.number = 1;

    Giant giant1 = new Giant("Giant John", 3.1);
    giant1.home.address.number = 1;

    Person person2 = new Person("Jack");
    person2.home.address.number = 1;

    Person person3 = new Person("John");
    person3.home.address.number = 123;

    Human person4 = new Human();
    person4.name = "Jack";
    person4.home.address.number = 456;

    Person person5 = new Person();
    person5.home.address.number = 1;

    Person person6 = new Person();
    person6.home.address.number = 2;

    Person person7 = new Person("John");
    person7.neighbour = new Person("Jack");
    person7.neighbour.home.address.number = 123;
    person7.neighbour.neighbour = new Person("James");
    person7.neighbour.neighbour.home.address.number = 124;

    Person person8 = new Person("John");
    person8.neighbour = new Person("Jim");
    person8.neighbour.home.address.number = 123;
    person8.neighbour.neighbour = new Person("James");
    person8.neighbour.neighbour.home.address.number = 457;

    // @format:off
    return Stream.of(arguments(person1, person2, "same data and type, except for one ignored field", array("nam.")),
                     arguments(giant1, person1, "different type, same data except name and height which is not even a field from person1", array(".am.", "height")),
                     arguments(person3, person4, "same data, different type, except for name and home.address.number", array(".*n.m.*")),
                     arguments(person5, person6, "same data except for one subfield of an ignored field", array("home.*")),
                     arguments(person7, person8, "same data except for one subfield of an ignored field", array("neighbour.*")),
                     arguments(person7, person8, "should not stack overflow with regexes", array(".*neighbour[\\D]+", ".*update[\\D]+")));
    // @format:on
  }

  @Test
  void should_fail_when_actual_differs_from_expected_even_when_some_fields_are_ignored_by_regexes() {
    // GIVEN
    Person actual = new Person("John");
    actual.home.address.number = 1;
    actual.dateOfBirth = new Date(123);
    actual.neighbour = new Person("Jack");
    actual.neighbour.dateOfBirth = new Date(123);
    actual.neighbour.home.address.number = 123;
    actual.neighbour.neighbour = new Person("James");
    actual.neighbour.neighbour.home.address.number = 124;

    Person expected = new Person("Jack");
    expected.home.address.number = 2;
    expected.dateOfBirth = new Date(456);
    expected.neighbour = new Person("Jim");
    expected.neighbour.dateOfBirth = new Date(456);
    expected.neighbour.home.address.number = 234;
    expected.neighbour.neighbour = new Person("James");
    expected.neighbour.neighbour.home.address.number = 457;

    recursiveComparisonConfiguration.ignoreFieldsMatchingRegexes(".*name", ".*home.*number");

    // WHEN/THEN
    ComparisonDifference dateOfBirthDifference = javaTypeDiff("dateOfBirth", actual.dateOfBirth, expected.dateOfBirth);
    ComparisonDifference neighbourDateOfBirthDifference = javaTypeDiff("neighbour.dateOfBirth",
                                                                       actual.neighbour.dateOfBirth,
                                                                       expected.neighbour.dateOfBirth);
    compareRecursivelyFailsWithDifferences(actual, expected,
                                           dateOfBirthDifference, neighbourDateOfBirthDifference);
  }

  @ParameterizedTest(name = "{2}: actual={0} / expected={1} / ignored types={3}")
  @MethodSource("recursivelyEqualObjectsIgnoringGivenTypes")
  void should_pass_when_fields_with_given_types_are_ignored(Object actual,
                                                            Object expected,
                                                            @SuppressWarnings("unused") String testDescription,
                                                            List<Class<?>> ignoredTypes) {
    assertThat(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                      .ignoringFieldsOfTypes(ignoredTypes.toArray(new Class<?>[0]))
                      .isEqualTo(expected);
  }

  private static Stream<Arguments> recursivelyEqualObjectsIgnoringGivenTypes() {
    Person person1 = new Person("John");
    person1.home.address.number = 1;

    Person person2 = new Person("Jack");
    person2.home.address.number = 1;

    Person person3 = new Person("John");
    person3.dateOfBirth = new Date(123);

    Human person4 = new Human();
    person4.name = "Jack";
    person4.dateOfBirth = new Date(456);

    Person person5 = new Person();
    person5.home.address.number = 1;

    Person person6 = new Person();
    person6.home.address.number = 2;

    Person person7 = new Person("John");
    person7.neighbour = new Person("Jack");
    person7.neighbour.home.address.number = 123;

    Person person8 = new Person("John");
    person8.neighbour = new Person("Jim");
    person8.neighbour.home.address.number = 456;

    return Stream.of(arguments(person1, person2, "same data and type, except for one ignored type", list(String.class)),
                     arguments(person3, person4, "same data, different type, except for several ignored types",
                               list(String.class, Date.class)),
                     arguments(person5, person6, "same data except for one subfield of an ignored type", list(Address.class)),
                     arguments(person7, person8,
                               "same data except for several subfields of ignored types, including a primitive type",
                               list(Integer.class, String.class)));
  }

  @Test
  void should_fail_when_actual_differs_from_expected_even_when_some_fields_are_ignored_for_types() {
    // GIVEN
    Person actual = new Person("John");
    actual.home.address = null;
    actual.neighbour = new Person("Jack");
    actual.neighbour.home.address.number = 123;
    actual.neighbour.neighbour = new Person("James");
    actual.neighbour.neighbour.dateOfBirth = new Date(123);

    Person expected = new Person("Jack");
    expected.home.address.number = 2;
    expected.neighbour = new Person("Jim");
    expected.neighbour.home.address.number = 456;
    expected.neighbour.neighbour = new Person("James");
    expected.neighbour.neighbour.dateOfBirth = new Date(456);

    recursiveComparisonConfiguration.ignoreFieldsOfTypes(String.class, Address.class);

    // WHEN/THEN
    ComparisonDifference addressDifference = diff("home.address", actual.home.address, expected.home.address);
    ComparisonDifference neighbourDateOfBirthDifference = javaTypeDiff("neighbour.neighbour.dateOfBirth",
                                                                       actual.neighbour.neighbour.dateOfBirth,
                                                                       expected.neighbour.neighbour.dateOfBirth);
    compareRecursivelyFailsWithDifferences(actual, expected, addressDifference, neighbourDateOfBirthDifference);
  }

  static class NumberHolder {
    private final Number number;

    NumberHolder(final Number number) {
      this.number = number;
    }

    public Number getNumber() {
      return number;
    }

    @Override
    public String toString() {
      return number.toString();
    }
  }

  @Test
  void should_pass_when_fields_with_given_types_are_ignored_on_unordered_collections() {

    class WithNumberHolderCollection {
      private final Collection<NumberHolder> holders;

      WithNumberHolderCollection(Collection<NumberHolder> holders) {
        this.holders = holders;
      }

      Collection<NumberHolder> getNumberHolders() {
        return holders;
      }
    }

    // GIVEN
    final Number intValue = 12;
    final Double doubleValueA = 12.34;
    final Double doubleValueB = 56.78;
    final List<NumberHolder> holdersA = list(new NumberHolder(intValue), new NumberHolder(doubleValueA));
    final List<NumberHolder> holdersB = list(new NumberHolder(intValue), new NumberHolder(doubleValueB));
    WithNumberHolderCollection actual = new WithNumberHolderCollection(newHashSet(holdersA));
    recursiveComparisonConfiguration.ignoreFieldsOfTypes(NumberHolder.class);
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .isEqualTo(new WithNumberHolderCollection(newHashSet(holdersB)));
    // bonus check also ordered collection
    actual = new WithNumberHolderCollection(new ArrayList<>(holdersA));
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .isEqualTo(new WithNumberHolderCollection(new ArrayList<>(holdersB)));
  }

  @Test
  void should_pass_when_fields_with_given_types_are_ignored_on_unordered_maps() {
    class WithNumberHolderMap {
      private final Map<String, NumberHolder> holders;

      WithNumberHolderMap(NumberHolder... holders) {
        this.holders = new HashMap<>();
        for (int i = 0; i < holders.length; i++) {
          this.holders.put("key " + i, holders[i]);
        }
      }

      Map<String, NumberHolder> getNumberHoldersMap() {
        return holders;
      }
    }

    // GIVEN
    final Number intValue = 12;
    final Double doubleValueA = 12.34;
    final Double doubleValueB = 56.78;
    final NumberHolder[] holdersA = array(new NumberHolder(intValue), new NumberHolder(doubleValueA));
    final NumberHolder[] holdersB = array(new NumberHolder(intValue), new NumberHolder(doubleValueB));
    recursiveComparisonConfiguration.ignoreFieldsOfTypes(NumberHolder.class);
    // WHEN/THEN
    then(new WithNumberHolderMap(holdersA)).usingRecursiveComparison(recursiveComparisonConfiguration)
                                           .isEqualTo(new WithNumberHolderMap(holdersB));
  }

  private static String[] arrayOf(List<String> list) {
    return list.toArray(new String[0]);
  }

  @Test
  void should_honor_ignored_fields() {
    // GIVEN
    Data actual = new Data(new Data.InnerData("match", "nonMatch"), null);
    Data expected = new Data(new Data.InnerData("match", "hctaMnon"), null);
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .ignoringFields("innerData.field2")
                .isEqualTo(expected);
  }

  @Test
  void should_honor_ignored_fields_regex_in_inner_list() {
    // GIVEN
    Data actual = new Data(null, list(new Data.InnerData("match", "nonMatch")));
    Data expected = new Data(null, list(new Data.InnerData("match", "hctaMnon")));
    RecursiveComparisonConfiguration conf = new RecursiveComparisonConfiguration();
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .ignoringFieldsMatchingRegexes(".*field2")
                .isEqualTo(expected);
  }

  @Test
  void should_ignore_elements_of_collection_field_matching_ignored_regex() {
    // GIVEN
    var actual = WithObject.of(List.of("a", "b"));
    var expected = WithObject.of(List.of("a", "c"));
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .ignoringFieldsMatchingRegexes("val.*")
                .isEqualTo(expected);
  }

  @Test
  void should_ignore_elements_of_array_field_matching_ignored_regex() {
    // GIVEN
    var actual = WithObject.of(new String[] { "a", "b" });
    var expected = WithObject.of(new String[] { "a", "c" });
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .ignoringFieldsMatchingRegexes("value")
                .isEqualTo(expected);
  }

  @Test
  void should_honor_ignored_fields_regex() {
    // GIVEN
    Data actual = new Data(new Data.InnerData("match", "nonMatch"), null);
    Data expected = new Data(new Data.InnerData("match", "hctaMnon"), null);
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .ignoringFieldsMatchingRegexes(".*field2")
                .isEqualTo(expected);
  }

  @Test
  public void should_honor_ignored_fields_in_nested_map() {
    // GIVEN
    Map<String, Object> mapA = Map.of("foo", "bar",
                                      "description", "foobar",
                                      "submap", Map.of("subFoo", "subBar", "description", "subFooBar"));
    Map<String, Object> mapB = Map.of("foo", "bar",
                                      "description", "barfoo",
                                      "submap", Map.of("subFoo", "subBar"));
    // WHEN/THEN
    then(mapA).usingRecursiveComparison(recursiveComparisonConfiguration)
              .ignoringFields("description", "submap.description")
              .isEqualTo(mapB);
    then(mapA).usingRecursiveComparison(recursiveComparisonConfiguration)
              .ignoringFieldsMatchingRegexes(".*description")
              .isEqualTo(mapB);
  }

  @Test
  void should_honor_ignored_fields_in_map_with_null_key() {
    // GIVEN
    Map<String, String> actual = new HashMap<>();
    actual.put("foo", "value1");
    actual.put(null, "value");
    Map<String, String> expected = new HashMap<>();
    expected.put("foo", "value2");
    expected.put(null, "value");
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .ignoringFields("foo")
                .isEqualTo(expected);
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .ignoringFieldsMatchingRegexes("f.o")
                .isEqualTo(expected);
  }

  @Test
  void should_honor_ignored_fields_in_map_with_null_value() {
    // GIVEN
    Map<String, String> actual = new HashMap<>();
    actual.put("foo", "value1");
    actual.put("bar", null);

    Map<String, String> expected = new HashMap<>();
    expected.put("foo", "value2");
    expected.put("bar", null);
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .ignoringFields("foo")
                .isEqualTo(expected);
  }

  @Test
  void should_fail_when_ignored_field_does_not_exist() {
    // GIVEN
    Person actual = new Person("John");
    Person expected = new Person("John");
    // WHEN
    var iae = catchIllegalArgumentException(() -> assertThat(actual).usingRecursiveComparison()
                                                                    .ignoringFields("nme")
                                                                    .isEqualTo(expected));
    // THEN
    then(iae).hasMessage("The following fields don't exist: {nme}");
  }

  @Test
  void should_fail_when_nested_ignored_field_does_not_exist() {
    // GIVEN
    Person actual = new Person("John");
    Person expected = new Person("John");
    // WHEN
    var iae = catchIllegalArgumentException(() -> assertThat(actual).usingRecursiveComparison()
                                                                    .ignoringFields("home.address.stret")
                                                                    .isEqualTo(expected));
    // THEN
    then(iae).hasMessage("The following fields don't exist: {stret in <home.address.stret>}");
  }

  @Test
  void should_pass_when_ignored_field_does_not_exist_and_ignoringNonExistentComparedFields_is_enabled() {
    // GIVEN
    Person actual = new Person("John");
    Person expected = new Person("John");
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .ignoringFields("nme")
                .ignoringNonExistentComparedFields()
                .isEqualTo(expected);
  }

  static class BaseClass {
    final String common = "same";
  }

  static class SubType1 extends BaseClass {
    // No 'inSubType2' field
    final String inSubType1 = "type1";
  }

  static class SubType2 extends SubType1 {
    final String inSubType2 = "type2";
  }

  @Test
  void should_pass_when_ignored_field_only_exists_in_another_subtype_and_ignoringNonExistentComparedFields_is_enabled() {
    // GIVEN
    BaseClass actual = new SubType1();
    BaseClass expected = new SubType1();
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .ignoringFields("inSubType1", "inSubType2")
                .ignoringNonExistentComparedFields()
                .isEqualTo(expected);
  }

  @Test
  void should_pass_when_ignored_field_exists_in_collection_elements() {
    // GIVEN
    List<Person> actual = list(new Person("John"));
    List<Person> expected = list(new Person("Jack"));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .ignoringFields("name")
                .isEqualTo(expected);
  }

  @Test
  void should_pass_when_ignored_nested_field_cannot_be_checked_because_parent_is_null() {
    // GIVEN
    Person actual = new Person("John");
    actual.home = null;
    Person expected = new Person("John");
    expected.home = null;
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .ignoringFields("home.address.street")
                .isEqualTo(expected);
  }

  static class Data {
    private final InnerData innerData;
    private final List<InnerData> innerDataList;

    public Data(InnerData innerData, List<InnerData> innerDataList) {
      this.innerData = innerData;
      this.innerDataList = innerDataList;
    }

    public InnerData getInnerData() {
      return innerData;
    }

    public List<InnerData> getInnerDataList() {
      return innerDataList;
    }

    static class InnerData {
      private final String field1;
      private final String field2;

      public InnerData(String field1, String field2) {
        this.field1 = field1;
        this.field2 = field2;
      }

      public String getField2() {
        return field2;
      }

      public String getField1() {
        return field1;
      }
    }
  }

}
