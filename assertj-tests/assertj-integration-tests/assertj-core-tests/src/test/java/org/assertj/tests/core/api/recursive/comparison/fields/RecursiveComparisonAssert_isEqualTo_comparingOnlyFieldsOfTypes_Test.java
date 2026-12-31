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

import static java.time.Duration.ofSeconds;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.Lists.list;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import org.assertj.core.api.recursive.comparison.ComparingProperties;
import org.assertj.core.api.recursive.comparison.ComparisonDifference;
import org.assertj.tests.core.api.recursive.data.Giant;
import org.assertj.tests.core.api.recursive.data.Home;
import org.assertj.tests.core.api.recursive.data.Person;
import org.assertj.tests.core.api.recursive.data.WithObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class RecursiveComparisonAssert_isEqualTo_comparingOnlyFieldsOfTypes_Test
    extends WithComparingFieldsIntrospectionStrategyBaseTest {

  static Person billie;
  static Person anotherBillie;
  static Person john;
  static Person jill;
  static Person tom;
  static Person jess;
  static Person tim;

  @BeforeAll
  static void setupTestData() {
    tom = new Person("Tom");
    tom.age = OptionalInt.of(60);
    tom.home.address.number = 777;

    jess = new Person("Jess");
    jess.age = OptionalInt.of(70);
    jess.home.address.number = 555;

    // same age (OptionalInt) and weight (OptionalDouble) as John
    billie = new Person("Billie");
    billie.id = OptionalLong.of(1000);
    billie.age = OptionalInt.of(25);
    billie.weight = OptionalDouble.of(70.21);

    // same neighbour with another Jill
    anotherBillie = new Person("Billie");
    anotherBillie.id = OptionalLong.of(1001);
    anotherBillie.age = OptionalInt.of(35);
    anotherBillie.weight = OptionalDouble.of(80.21);
    anotherBillie.neighbour = jess;

    // same age (OptionalInt) and weight (OptionalDouble) as Billie
    john = new Person("John");
    john.id = OptionalLong.of(1002);
    john.age = OptionalInt.of(billie.age.getAsInt());
    john.weight = OptionalDouble.of(billie.weight.getAsDouble());
    john.neighbour = tom;
    john.home.address.number = 10;

    // same neighbour with another Billie
    jill = new Person("Jill");
    jill.id = OptionalLong.of(1003);
    jill.age = OptionalInt.of(billie.age.getAsInt());
    jill.weight = OptionalDouble.of(60.22);
    jill.neighbour = jess;
    jill.home.address.number = 150;

    // tom and tim share the same home
    tim = new Person("Tim");
    tim.age = OptionalInt.of(50);
    tim.home.address.number = 777;

  }

  @ParameterizedTest(name = "{3}: actual={0} / expected={1}, compared types: ")
  @MethodSource("passComparingFieldsOfTypes")
  void should_pass_when_comparing_only_fields_of_types(Object actual, Object expected, Class<?>[] typesToCompare,
                                                       @SuppressWarnings("unused") String testDescription) {
    assertThat(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                      .comparingOnlyFieldsOfTypes(typesToCompare)
                      .isEqualTo(expected);
  }

  private static Stream<Arguments> passComparingFieldsOfTypes() {
    return Stream.of(arguments(billie, jill, types(OptionalInt.class), "same age"),
                     arguments(billie, john, types(OptionalInt.class, OptionalDouble.class), "same age and weight"),
                     arguments(billie, anotherBillie, types(String.class), "same name"),
                     arguments(tim, tom, types(Home.class), "same home"));
  }

  private static Class<?>[] types(Class<?>... classes) {
    return classes;
  }

  @ParameterizedTest(name = "{3}: actual={0} / expected={1}, compared types: ")
  @MethodSource
  void should_fail_when_actual_differs_from_expected_on_compared_fields_of_types(Object actual, Object expected,
                                                                                 Class<?>[] typesToCompare,
                                                                                 @SuppressWarnings("unused") String testDescription,
                                                                                 ComparisonDifference[] differences) {
    // GIVEN
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(typesToCompare);
    // WHEN/THEN
    compareRecursivelyFailsWithDifferences(actual, expected, differences);
  }

  private static Stream<Arguments> should_fail_when_actual_differs_from_expected_on_compared_fields_of_types() {
    return Stream.of(arguments(billie, john, types(String.class), "different name",
                               array(javaTypeDiff("name", billie.name, john.name))),
                     arguments(billie, anotherBillie, types(OptionalInt.class, OptionalDouble.class), "different age and weight",
                               array(javaTypeDiff("age", billie.age, anotherBillie.age),
                                     javaTypeDiff("weight", billie.weight, anotherBillie.weight))));
  }

  @Test
  void should_pass_when_combined_with_comparingOnlyFields() {
    assertThat(billie).usingRecursiveComparison(recursiveComparisonConfiguration)
                      .comparingOnlyFieldsOfTypes(OptionalInt.class) // age field
                      .comparingOnlyFields("weight")
                      .isEqualTo(john);
  }

  @Test
  void should_fail_when_combined_with_comparingOnlyFields() {
    // GIVEN
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(OptionalInt.class);
    recursiveComparisonConfiguration.compareOnlyFields("weight");
    // WHEN/THEN
    ComparisonDifference ageDifference = javaTypeDiff("age", billie.age, anotherBillie.age);
    ComparisonDifference weightDifference = javaTypeDiff("weight", billie.weight, anotherBillie.weight);
    compareRecursivelyFailsWithDifferences(billie, anotherBillie, ageDifference, weightDifference);
  }

  @ParameterizedTest
  @MethodSource
  void should_fail_when_combined_with_comparingOnlyFields_and_difference_is_on_a_parent_or_child_of_a_compared_field(Object actualValue,
                                                                                                                     Object expectedValue,
                                                                                                                     String comparedField,
                                                                                                                     String differentField) {
    // GIVEN
    var actual = WithObject.of(actualValue);
    var expected = WithObject.of(expectedValue);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                                                                      .comparingOnlyFields(comparedField)
                                                                      .comparingOnlyFieldsOfTypes(OptionalDouble.class)
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessageContaining("field/property '%s' differ".formatted(differentField));
  }

  private static Stream<Arguments> should_fail_when_combined_with_comparingOnlyFields_and_difference_is_on_a_parent_or_child_of_a_compared_field() {
    var joe = new Person("Joe");
    var jim = new Person("Jim");
    return Stream.of(arguments(joe, null, "value.name", "value"),
                     arguments(null, joe, "value.name", "value"),
                     arguments(Optional.of(joe), Optional.empty(), "value.value.name", "value"),
                     arguments(new AtomicReference<>(joe), new AtomicReference<>(), "value.value.name", "value.value"),
                     arguments(joe, jim, "value", "value.name"),
                     arguments(joe, new Dog(new Breed("Akita")), "value.name", "value"),
                     arguments(list(joe), list(joe, jim), "value.name", "value"),
                     arguments(Set.of(joe), Set.of(jim), "value.name", "value"),
                     arguments(array(joe), array(joe, jim), "value.name", "value"),
                     arguments(Map.of("k", joe), Map.of("k", jim), "value.k.name", "value.k.name"),
                     arguments(Map.of("k", joe), Map.of("l", joe), "value.k.name", "value"),
                     arguments(new TreeMap<>(Map.of("k", joe)), new TreeMap<>(Map.of("k", jim)), "value.k.name", "value.k.name"));
  }

  @ParameterizedTest
  @MethodSource
  void should_pass_when_combined_with_comparingOnlyFields_and_differences_are_not_related_to_compared_fields(Object actualValue,
                                                                                                             Object expectedValue,
                                                                                                             String comparedField) {
    // GIVEN
    var actual = WithObject.of(actualValue);
    var expected = WithObject.of(expectedValue);
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .comparingOnlyFields(comparedField)
                .comparingOnlyFieldsOfTypes(OptionalDouble.class)
                .isEqualTo(expected);
  }

  private static Stream<Arguments> should_pass_when_combined_with_comparingOnlyFields_and_differences_are_not_related_to_compared_fields() {
    var joe = new Person("Joe");
    var olderJoe = new Person("Joe");
    olderJoe.age = OptionalInt.of(60);
    // Giant has an additional height field
    var giantJoe = new Giant("Joe", 3.0);
    return Stream.of(arguments(joe, olderJoe, "value.name"),
                     arguments(giantJoe, joe, "value.name"),
                     arguments(joe, giantJoe, "value.name"),
                     arguments(list(joe), list(olderJoe), "value.name"),
                     arguments(Set.of(joe), Set.of(olderJoe), "value.name"),
                     arguments(Map.of("k", joe), Map.of("k", olderJoe), "value.k.name"));
  }

  @Test
  void should_pass_when_combined_with_ignoringFields() {
    // john and jill have the same age, that's the only field they have in common
    assertThat(john).usingRecursiveComparison(recursiveComparisonConfiguration)
                    .comparingOnlyFieldsOfTypes(String.class, OptionalInt.class) // name and age fields
                    .ignoringFieldsMatchingRegexes("name", "neighbour")
                    .isEqualTo(jill);
  }

  @Test
  void should_fail_when_combined_with_ignoringFields() {
    // GIVEN
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(String.class, OptionalLong.class); // name and id fields
    recursiveComparisonConfiguration.ignoreFields("id", "neighbour");
    // WHEN/THEN
    ComparisonDifference idDifference = javaTypeDiff("name", john.name, jill.name);
    compareRecursivelyFailsWithDifferences(john, jill, idDifference);
  }

  @Test
  void should_pass_when_combined_with_ignoringFieldsMatchingRegexes() {
    assertThat(john).usingRecursiveComparison(recursiveComparisonConfiguration)
                    .comparingOnlyFieldsOfTypes(String.class, OptionalInt.class) // name and age fields
                    .ignoringFieldsMatchingRegexes(".*ame", ".*age")
                    .isEqualTo(jill);
  }

  @Test
  void should_fail_when_combined_with_ignoringFieldsMatchingRegexes() {
    // GIVEN
    // name, age and weight fields
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(String.class, OptionalInt.class, OptionalDouble.class);
    recursiveComparisonConfiguration.ignoreFieldsMatchingRegexes("w..ght", "neighbour");
    // WHEN/THEN
    ComparisonDifference nameDifference = javaTypeDiff("name", john.name, jill.name);
    compareRecursivelyFailsWithDifferences(john, jill, nameDifference);
  }

  @Test
  void should_pass_when_combined_with_ignoringFieldsOfTypes() {
    // john and jill have the same age, that's the only field they have in common
    assertThat(john).usingRecursiveComparison(recursiveComparisonConfiguration)
                    .comparingOnlyFieldsOfTypes(String.class, OptionalInt.class) // name and age fields
                    .ignoringFieldsOfTypes(String.class)
                    .ignoringFields("neighbour")
                    .isEqualTo(jill);
  }

  @Test
  void should_fail_when_combined_with_ignoringFieldsOfTypes() {
    // GIVEN
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(OptionalInt.class, OptionalDouble.class);
    recursiveComparisonConfiguration.ignoreFieldsOfTypes(OptionalInt.class);
    // WHEN/THEN
    ComparisonDifference weightDifference = javaTypeDiff("weight", billie.weight, anotherBillie.weight);
    compareRecursivelyFailsWithDifferences(billie, anotherBillie, weightDifference);
  }

  @Test
  void should_pass_when_all_compared_types_are_ignored() {
    assertThat(billie).usingRecursiveComparison(recursiveComparisonConfiguration)
                      .comparingOnlyFieldsOfTypes(String.class, OptionalInt.class)
                      .ignoringFieldsOfTypes(String.class, OptionalInt.class)
                      .isEqualTo(anotherBillie);
    assertThat(billie).usingRecursiveComparison(recursiveComparisonConfiguration)
                      .ignoringFieldsOfTypes(String.class, OptionalInt.class)
                      .comparingOnlyFieldsOfTypes(String.class, OptionalInt.class)
                      .isEqualTo(anotherBillie);
    assertThat(billie).usingRecursiveComparison(recursiveComparisonConfiguration)
                      .comparingOnlyFieldsOfTypes(OptionalInt.class, OptionalDouble.class)
                      .ignoringFieldsOfTypes(OptionalInt.class)
                      .ignoringFieldsOfTypes(OptionalDouble.class)
                      .isEqualTo(anotherBillie);
  }

  @Test
  void should_fail_and_only_report_differences_on_the_compared_types() {
    // GIVEN
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(OptionalInt.class, OptionalDouble.class);
    recursiveComparisonConfiguration.ignoreFieldsOfTypes(String.class);
    // WHEN/THEN
    compareRecursivelyFailsWithDifferences(billie, anotherBillie,
                                           javaTypeDiff("age", billie.age, anotherBillie.age),
                                           javaTypeDiff("weight", billie.weight, anotherBillie.weight));
  }

  @Test
  void should_fail_when_the_non_ignored_compared_type_differ() {
    // GIVEN
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(String.class, OptionalInt.class, OptionalDouble.class);
    recursiveComparisonConfiguration.ignoreFieldsOfTypes(OptionalInt.class, OptionalDouble.class);
    // WHEN/THEN
    compareRecursivelyFailsWithDifferences(billie, john, javaTypeDiff("name", billie.name, john.name));
  }

  @Test
  void should_fail_if_compared_nested_fields_of_compared_type_differ() {
    // GIVEN
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(int.class);
    // WHEN/THEN
    compareRecursivelyFailsWithDifferences(sherlockAt(221), sherlockAt(222), javaTypeDiff("home.address.number", 221, 222));
  }

  @Test
  void should_ignore_primitive_field_when_ignored_type_is_primitive_and_compared_type_is_wrapper() {
    assertThat(sherlockAt(221)).usingRecursiveComparison(recursiveComparisonConfiguration)
                               .comparingOnlyFieldsOfTypes(Integer.class)
                               .ignoringFieldsOfTypes(int.class)
                               .isEqualTo(sherlockAt(222));
  }

  @Test
  void should_fail_when_specifying_wrapper_compared_type_and_compared_primitive_fields_differ() {
    // GIVEN
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(Integer.class);
    // WHEN/THEN home.address.number is int not Integer but they are considered equivalent types
    compareRecursivelyFailsWithDifferences(sherlockAt(221), sherlockAt(222), javaTypeDiff("home.address.number", 221, 222));
  }

  @Test
  void should_ignore_map_values_of_ignored_type() {
    // GIVEN
    var actual = WithObject.of(Map.of("k", "a"));
    var expected = WithObject.of(Map.of("k", "b"));
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .comparingOnlyFieldsOfTypes(String.class)
                .ignoringFieldsOfTypes(String.class)
                .isEqualTo(expected);
  }

  @Test
  void should_ignore_fields_of_ignored_type_when_actual_and_expected_have_different_types() {
    // GIVEN
    var actual = WithObject.of(new Person("joe"));
    var expected = WithObject.of(new Giant("joe", 3.0));
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .comparingOnlyFieldsOfTypes(String.class)
                .isEqualTo(expected);
  }

  @Test
  void should_ignore_fields_of_ignored_type_even_if_registered_equals_would_fail() {
    // GIVEN
    Person actual = new Person("JOHN");
    Person expected = new Person("john");
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .comparingOnlyFieldsOfTypes(String.class)
                .ignoringFieldsOfTypes(String.class)
                .withEqualsForType((a, b) -> false, String.class)
                .isEqualTo(expected);
  }

  @Test
  void should_not_compare_nested_fields_of_compared_type_when_parent_field_type_is_ignored() {
    assertThat(sherlockAt(221)).usingRecursiveComparison(recursiveComparisonConfiguration)
                               .comparingOnlyFieldsOfTypes(Integer.class)
                               .ignoringFieldsOfTypes(Home.class)
                               .isEqualTo(sherlockAt(222));
  }

  private static Person sherlockAt(int number) {
    Person sherlock = new Person("Sherlock");
    sherlock.home.address.number = number;
    return sherlock;
  }

  @Test
  void succeeding_javadoc_example_should_pass() {
    // GIVEN
    Person sherlock = new Person("Sherlock");
    sherlock.home.address.number = 221;
    Person moriarty = new Person("Moriarty");
    moriarty.home.address.number = 221;
    // WHEN/THEN
    then(sherlock).usingRecursiveComparison(recursiveComparisonConfiguration)
                  .comparingOnlyFieldsOfTypes(Double.class, Integer.class)
                  .isEqualTo(moriarty);
  }

  @Test
  void failing_javadoc_example_should_fail() {
    // GIVEN
    Person sherlock = new Person("Sherlock");
    sherlock.home.address.number = 221;
    Person moriarty = new Person("Moriarty");
    moriarty.home.address.number = 222;
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(Home.class);
    // WHEN/THEN
    compareRecursivelyFailsWithDifferences(sherlock, moriarty, javaTypeDiff("home.address.number", 221, 222));
  }

  @Test
  void should_pass_when_actual_compared_fields_are_specified_and_expected_has_extra_fields() {
    // GIVEN
    var actual = WithObject.of(new Person("joe"));
    var expected = WithObject.of(new Giant("joe", 3.0));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFieldsOfTypes(String.class)
                .isEqualTo(expected);
  }

  @Test
  void should_compare_fields_of_specified_compared_types_even_if_parent_field_is_not_of_any_compared_types() {
    // GIVEN
    Dog lassie = new Dog(new Breed("Collie"));
    Dog snoopy = new Dog(new Breed("Beagle"));
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(String.class);
    // WHEN/THEN
    ComparisonDifference weightDifference = javaTypeDiff("breed.name", lassie.breed.name, snoopy.breed.name);
    compareRecursivelyFailsWithDifferences(lassie, snoopy, weightDifference);
  }

  @Test
  void should_treat_primitive_types_as_their_wrapper_types() {
    // GIVEN
    Person actual = new Person("Sherlock");
    actual.home.address.number = 221;
    Person expected = new Person("Moriarty");
    expected.home.address.number = 222;
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(int.class);
    // WHEN/THEN
    compareRecursivelyFailsWithDifferences(actual, expected, javaTypeDiff("home.address.number", 221, 222));
  }

  @Test
  void should_pass_when_no_field_has_one_of_the_compared_types_even_if_other_fields_differ() {
    assertThat(billie).usingRecursiveComparison(recursiveComparisonConfiguration)
                      .comparingOnlyFieldsOfTypes(Boolean.class)
                      .isEqualTo(john);
  }

  @Test
  void should_fail_when_actual_field_is_null_and_expected_field_is_of_compared_type() {
    // GIVEN
    var actual = WithObject.of(null);
    var expected = WithObject.of("foo");
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(String.class);
    // WHEN/THEN
    compareRecursivelyFailsWithDifferences(actual, expected, diff("value", null, "foo"));
  }

  @Test
  void should_fail_when_expected_field_is_null_and_actual_field_is_of_compared_type() {
    // GIVEN
    var actual = WithObject.of("foo");
    var expected = WithObject.of(null);
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(String.class);
    // WHEN/THEN
    compareRecursivelyFailsWithDifferences(actual, expected, diff("value", "foo", null));
  }

  @Test
  void should_pass_when_both_fields_are_null() {
    // GIVEN
    var actual = WithObject.of(null);
    var expected = WithObject.of(null);
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .comparingOnlyFieldsOfTypes(String.class)
                .isEqualTo(expected);
  }

  // TODO maybe we should do it ?
  @Test
  void should_not_compare_fields_whose_type_is_a_subtype_of_a_compared_type() {
    // GIVEN
    var actual = WithObject.of("foo");
    var expected = WithObject.of("bar");
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .comparingOnlyFieldsOfTypes(CharSequence.class)
                .isEqualTo(expected);
  }

  @Test
  void should_compare_elements_of_compared_type_in_collections() {
    // GIVEN
    var actual = WithObject.of(List.of("a", "b"));
    var expected = WithObject.of(List.of("a", "c"));
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(String.class);
    // WHEN/THEN
    compareRecursivelyFailsWithDifferences(actual, expected, javaTypeDiff("value[1]", "b", "c"));
  }

  @Test
  void should_compare_elements_of_compared_type_in_arrays() {
    // GIVEN
    var actual = WithObject.of(new String[] { "a", "b" });
    var expected = WithObject.of(new String[] { "a", "c" });
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(String.class);
    // WHEN/THEN
    compareRecursivelyFailsWithDifferences(actual, expected, javaTypeDiff("value[1]", "b", "c"));
  }

  @Test
  void should_ignore_elements_not_of_compared_type_in_collections() {
    // GIVEN
    var actual = WithObject.of(List.of(1, 2));
    var expected = WithObject.of(List.of(1, 3));
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .comparingOnlyFieldsOfTypes(String.class)
                .isEqualTo(expected);
  }

  @Test
  void should_use_registered_equals_for_compared_type_fields() {
    // GIVEN
    Person actual = new Person("JOHN");
    Person expected = new Person("john");
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .comparingOnlyFieldsOfTypes(String.class)
                .withEqualsForType(String::equalsIgnoreCase, String.class)
                .isEqualTo(expected);
  }

  @Test
  void should_fail_when_map_values_of_compared_type_differ() {
    // GIVEN
    var actual = WithObject.of(Map.of("k", "a"));
    var expected = WithObject.of(Map.of("k", "b"));
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(String.class);
    // WHEN/THEN
    compareRecursivelyFailsWithDifferences(actual, expected, javaTypeDiff("value.k", "a", "b"));
  }

  @Test
  void should_fail_when_map_values_of_compared_type_differ_multiple() {
    // GIVEN
    var actual = WithObject.of(Map.of("k1", "a1", "k2", "a2", "k3", "a3"));
    var expected = WithObject.of(Map.of("k1", "b1", "k2", "b2", "k3", "a3"));
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(String.class);
    // WHEN/THEN
    compareRecursivelyFailsWithDifferences(actual, expected,
                                           javaTypeDiff("value.k1", "a1", "b1"),
                                           javaTypeDiff("value.k2", "a2", "b2"));
  }

  @Test
  void should_fail_when_compared_type_fields_differ_and_actual_and_expected_have_different_types() {
    // GIVEN
    var actual = WithObject.of(new Person("joe"));
    var expected = WithObject.of(new Giant("jim", 3.0));
    recursiveComparisonConfiguration.compareOnlyFieldsOfTypes(String.class);
    // WHEN/THEN
    compareRecursivelyFailsWithDifferences(actual, expected, javaTypeDiff("value.name", "joe", "jim"));
  }

  @ParameterizedTest
  @MethodSource("mapValuesNotToCompare")
  void should_ignore_map_entries_that_are_not_compared(Object actualValue, Object expectedValue) {
    // GIVEN
    var actualMap = mapOf("k", new Person("Joe"), "l", actualValue);
    var expectedMap = mapOf("k", new Person("Joe"), "l", expectedValue);
    var actual = WithObject.of(actualMap);
    var expected = WithObject.of(expectedMap);
    var actualSorted = WithObject.of(new TreeMap<>(actualMap));
    var expectedSorted = WithObject.of(new TreeMap<>(expectedMap));
    // WHEN/THEN
    then(actual).usingRecursiveComparison().comparingOnlyFieldsOfTypes(Person.class).isEqualTo(expected);
    then(actualSorted).usingRecursiveComparison().comparingOnlyFieldsOfTypes(Person.class).isEqualTo(expectedSorted);
  }

  @ParameterizedTest
  @MethodSource("mapValuesNotToCompare")
  void should_ignore_map_entries_that_are_not_compared_when_combined_with_comparingOnlyFields(Object actualValue,
                                                                                              Object expectedValue) {
    // GIVEN
    var actualMap = mapOf("k", new Person("Joe"), "l", actualValue);
    var expectedMap = mapOf("k", new Person("Joe"), "l", expectedValue);
    var actual = WithObject.of(actualMap);
    var expected = WithObject.of(expectedMap);
    var actualSorted = WithObject.of(new TreeMap<>(actualMap));
    var expectedSorted = WithObject.of(new TreeMap<>(expectedMap));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFields("value.k.name")
                .comparingOnlyFieldsOfTypes(Person.class)
                .isEqualTo(expected);
    then(actualSorted).usingRecursiveComparison()
                      .comparingOnlyFields("value.k.name")
                      .comparingOnlyFieldsOfTypes(Person.class)
                      .isEqualTo(expectedSorted);
  }

  private static Stream<Arguments> mapValuesNotToCompare() {
    // a field type is the one of its actual value, or of its expected value if actual is null
    return Stream.of(arguments("Ann", null),
                     arguments(null, "Ann"),
                     arguments("Ann", "Bob"),
                     arguments("Ann", new Person("Ann")),
                     arguments(new Giant("Ann", 3.0), new Person("Ann")));
  }

  @ParameterizedTest
  @MethodSource
  void should_fail_when_sorted_map_entry_of_compared_type_is_missing(Map<String, Object> actualMap,
                                                                     Map<String, Object> expectedMap) {
    // GIVEN
    var actual = WithObject.of(new TreeMap<>(actualMap));
    var expected = WithObject.of(new TreeMap<>(expectedMap));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                      .comparingOnlyFieldsOfTypes(Person.class)
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessageContainingAll("map key difference", "\"l\"");
  }

  private static Stream<Arguments> should_fail_when_sorted_map_entry_of_compared_type_is_missing() {
    var ann = new Person("Ann");
    return Stream.of(arguments(Map.of("k", "Joe"), Map.of("k", "Joe", "l", ann)),
                     arguments(Map.of("k", "Joe", "l", ann), Map.of("k", "Joe")));
  }

  private static Map<String, Object> mapOf(String key1, Object value1, String key2, Object value2) {
    Map<String, Object> map = new HashMap<>();
    map.put(key1, value1);
    map.put(key2, value2);
    return map;
  }

  @ParameterizedTest
  @MethodSource
  void should_fail_when_containers_differ_on_values_of_compared_type(Object actualValue, Object expectedValue) {
    // GIVEN
    var actual = WithObject.of(actualValue);
    var expected = WithObject.of(expectedValue);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                      .comparingOnlyFieldsOfTypes(Person.class)
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessageContaining("field/property 'value");
  }

  private static Stream<Arguments> should_fail_when_containers_differ_on_values_of_compared_type() {
    var joe = new Person("Joe");
    var ann = new Person("Ann");
    return Stream.of(arguments(Map.of("k", joe, "l", ann), Map.of("k", joe)),
                     arguments(Map.of("k", joe), Map.of("k", joe, "l", ann)),
                     arguments(Map.of("k", joe, "l", ann), Map.of("k", ann, "l", joe)),
                     arguments(Map.of("k", joe), Map.of("l", joe)),
                     arguments(new TreeMap<>(Map.of("k", joe)), new TreeMap<>(Map.of("l", joe))),
                     // keys are compared as a whole, even if they are maps
                     arguments(Map.of(Map.of("a", 1), joe), Map.of(Map.of("b", 1), joe)),
                     arguments(Set.of(joe), Set.of(ann)),
                     arguments(Set.of(joe, ann), Set.of(joe)),
                     arguments(Set.of(joe), Set.of(joe, ann)),
                     // same size but not the same number of persons
                     arguments(Set.of(joe, 1), Set.of(joe, ann)),
                     arguments(list(joe, ann), list(joe)),
                     arguments(list(joe), list(joe, ann)),
                     arguments(array(joe, ann), array(joe)));
  }

  @ParameterizedTest
  @MethodSource
  void should_pass_when_containers_only_differ_on_values_not_of_compared_type(Object actualValue, Object expectedValue) {
    // GIVEN
    var actual = WithObject.of(actualValue);
    var expected = WithObject.of(expectedValue);
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFieldsOfTypes(Person.class)
                .isEqualTo(expected);
    then(actual).usingRecursiveComparison()
                .ignoringCollectionOrder()
                .comparingOnlyFieldsOfTypes(Person.class)
                .isEqualTo(expected);
  }

  private static Stream<Arguments> should_pass_when_containers_only_differ_on_values_not_of_compared_type() {
    var joe = new Person("Joe");
    var otherJoe = new Person("Joe");
    return Stream.of(arguments(Map.of("k", joe, "l", 1), Map.of("k", otherJoe, "l", 2)),
                     arguments(Map.of("k", joe, "l", 1), Map.of("k", otherJoe)),
                     arguments(Map.of("k", joe), Map.of("k", otherJoe, "m", 1)),
                     arguments(Set.of(joe, 1), Set.of(otherJoe, 2)),
                     arguments(Set.of(joe, 1, 2), Set.of(otherJoe, 3)),
                     arguments(list(joe, 1), list(otherJoe, 2)),
                     arguments(list(joe, 1), list(otherJoe)),
                     arguments(new Object[] { joe, 1 }, new Object[] { otherJoe }),
                     // keys not overriding equals
                     arguments(Map.of(new Breed("Akita"), joe), Map.of(new Breed("Akita"), otherJoe)));
  }

  @ParameterizedTest
  @MethodSource
  void should_fail_when_nested_fields_of_compared_type_differ_in_container_values(Object actualValue, Object expectedValue) {
    // GIVEN
    var actual = WithObject.of(actualValue);
    var expected = WithObject.of(expectedValue);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                      .comparingOnlyFieldsOfTypes(String.class)
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessageContaining("field/property 'value");
  }

  private static Stream<Arguments> should_fail_when_nested_fields_of_compared_type_differ_in_container_values() {
    var akita = new Dog(new Breed("Akita"));
    var boxer = new Dog(new Breed("Boxer"));
    return Stream.of(arguments(Map.of(1, akita), Map.of(1, boxer)),
                     arguments(new TreeMap<>(Map.of(1, akita)), new TreeMap<>(Map.of(1, boxer))),
                     arguments(Set.of(akita), Set.of(boxer)),
                     // 1 and 2 must not be matched with the dogs
                     arguments(Set.of(akita, 1), Set.of(boxer, 2)),
                     arguments(list(akita), list(boxer, 1)));
  }

  @Test
  void should_ignore_container_differences_when_container_is_ignored() {
    // GIVEN
    var actual = WithObject.of(Set.of(new Person("Joe")));
    var expected = WithObject.of(Set.of(new Person("Ann")));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFieldsOfTypes(Person.class)
                .ignoringFields("value")
                .isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource
  void should_compare_maps_with_many_different_keys_in_a_reasonable_time(Map<String, Object> actualMap,
                                                                         Map<String, Object> expectedMap) {
    // GIVEN
    for (int i = 0; i < 1000; i++) {
      actualMap.put("actual" + i, i);
      expectedMap.put("expected" + i, i);
    }
    actualMap.put("k", new Breed("Akita"));
    expectedMap.put("k", new Breed("Akita"));
    var actual = WithObject.of(actualMap);
    var expected = WithObject.of(expectedMap);
    // WHEN/THEN
    assertTimeoutPreemptively(ofSeconds(10), () -> {
      then(actual).usingRecursiveComparison().comparingOnlyFieldsOfTypes(Breed.class).isEqualTo(expected);
      then(actual).usingRecursiveComparison().comparingOnlyFields("value.k.name").isEqualTo(expected);
    });
  }

  private static Stream<Arguments> should_compare_maps_with_many_different_keys_in_a_reasonable_time() {
    return Stream.of(arguments(new HashMap<>(), new HashMap<>()),
                     arguments(new TreeMap<>(), new TreeMap<>()));
  }

  @ParameterizedTest
  @MethodSource
  void should_support_cycles_when_combined_with_comparingOnlyFields(Object actualValue, Object expectedValue) {
    // GIVEN
    var actual = WithObject.of(actualValue);
    var expected = WithObject.of(expectedValue);
    // WHEN/THEN
    assertTimeoutPreemptively(ofSeconds(10), () -> then(actual).usingRecursiveComparison()
                                                               .comparingOnlyFields("value.name")
                                                               .comparingOnlyFieldsOfTypes(OptionalDouble.class)
                                                               .isEqualTo(expected));
  }

  private static Stream<Arguments> should_support_cycles_when_combined_with_comparingOnlyFields() {
    var nodeWithAdditionalLink = nodeInListCycle();
    ((List<Object>) nodeWithAdditionalLink.links).add(1);
    return Stream.of(arguments(nodeInMapCycle(), nodeInMapCycle()),
                     arguments(nodeInListCycle(), nodeInListCycle()),
                     arguments(nodeWithAdditionalLink, nodeInListCycle()));
  }

  @Test
  void should_compare_field_reached_through_a_cycle_when_combined_with_comparingOnlyFields() {
    // GIVEN value.links.n.links.n is value itself
    var actual = WithObject.of(nodeInMapCycle());
    var expectedNode = nodeInMapCycle();
    expectedNode.name = "other";
    var expected = WithObject.of(expectedNode);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                      .comparingOnlyFields("value.links.n.links.n.name")
                                                                      .comparingOnlyFieldsOfTypes(OptionalDouble.class)
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessageContaining("field/property 'value.links.n.links.n.name' differ");
  }

  @ParameterizedTest
  @MethodSource
  void should_match_unordered_elements_of_different_types(Object actualValue, Object expectedValue) {
    // GIVEN
    var actual = WithObject.of(actualValue);
    var expected = WithObject.of(expectedValue);
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .ignoringCollectionOrder()
                .ignoringArrayOrder()
                .comparingOnlyFieldsOfTypes(Breed.class)
                .isEqualTo(expected);
  }

  private static Stream<Arguments> should_match_unordered_elements_of_different_types() {
    var akita = new Breed("Akita");
    var akitaDto = new BreedDto("Akita");
    var boxer = new Breed("Boxer");
    var boxerDto = new BreedDto("Boxer");
    return Stream.of(arguments(Set.of(akita), Set.of(akitaDto)),
                     arguments(Set.of(akitaDto), Set.of(akita)),
                     arguments(Set.of(akita, boxer, 1), Set.of(boxerDto, akitaDto, 2)),
                     arguments(Set.of(akita, 1), Set.of(akitaDto)),
                     arguments(Set.of(akita), Set.of(akitaDto, 1)),
                     arguments(list(akita, boxer), list(boxerDto, akitaDto)),
                     arguments(array(akita, boxer), array(boxerDto, akitaDto)),
                     // as for fields, an actual value of a subtype is not compared
                     arguments(Set.of(new RareBreed("Akita", 10)), Set.of(akita)));
  }

  @ParameterizedTest
  @MethodSource
  void should_fail_when_unordered_elements_of_different_types_differ(Object actualValue, Object expectedValue) {
    // GIVEN
    var actual = WithObject.of(actualValue);
    var expected = WithObject.of(expectedValue);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                      .ignoringArrayOrder()
                                                                      .comparingOnlyFieldsOfTypes(Breed.class)
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessageContaining("field/property 'value' differ");
  }

  private static Stream<Arguments> should_fail_when_unordered_elements_of_different_types_differ() {
    var akita = new Breed("Akita");
    var boxer = new Breed("Boxer");
    var boxerDto = new BreedDto("Boxer");
    return Stream.of(arguments(Set.of(akita), Set.of(boxerDto)),
                     arguments(Set.of(boxerDto), Set.of(akita)),
                     arguments(Set.of(akita, 1), Set.of(boxerDto)),
                     arguments(Set.of(akita, boxer), Set.of(boxerDto)),
                     arguments(Set.of(1), Set.of(akita)),
                     arguments(Set.of(1, 2), Set.of(akita)),
                     arguments(array(akita), array(boxer)));
  }

  @Test
  void should_match_unordered_elements_whatever_their_iteration_order() {
    // GIVEN hash codes making 1 a candidate for akita before the actual akita
    var actual = WithObject.of(list(new DogWithHashCode("Akita", 10), new DogWithHashCode("Boxer", 5), 1));
    var expected = WithObject.of(list(new DogWithHashCode("Akita", 20), 1, new DogWithHashCode("Boxer", 30)));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .ignoringCollectionOrder()
                .comparingOnlyFieldsOfTypes(String.class)
                .isEqualTo(expected);
  }

  @Test
  void should_revise_match_of_unordered_element_when_another_element_needs_it() {
    // GIVEN Box(1) matches both expected boxes as only strings are compared, but Box("x") only matches Box("x")
    var actual = WithObject.of(list(new Box(1), new Box("x")));
    var expected = WithObject.of(list(new Box("x"), new Box(2)));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .ignoringCollectionOrder()
                .comparingOnlyFieldsOfTypes(String.class)
                .isEqualTo(expected);
  }

  @Test
  void should_not_compare_ignored_fields_of_map_keys() {
    // GIVEN
    var actual = WithObject.of(Map.of(new BreedKey("k", 1), new Breed("Akita")));
    var expected = WithObject.of(Map.of(new BreedKey("k", 2), new Breed("Akita")));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFieldsOfTypes(Breed.class)
                .ignoringFields("value.id")
                .isEqualTo(expected);
    then(actual).usingRecursiveComparison()
                .comparingOnlyFieldsOfTypes(Breed.class)
                .ignoringFieldsOfTypes(Integer.class)
                .isEqualTo(expected);
  }

  @Test
  void should_fail_when_map_keys_differ_on_a_field_not_ignored() {
    // GIVEN
    var actual = WithObject.of(Map.of(new BreedKey("k", 1), new Breed("Akita")));
    var expected = WithObject.of(Map.of(new BreedKey("k", 2), new Breed("Akita")));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                      .comparingOnlyFieldsOfTypes(Breed.class)
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessageContaining("field/property 'value' differ");
  }

  @ParameterizedTest
  @MethodSource
  void should_ignore_missing_elements_of_an_ignored_type(Object actualValue, Object expectedValue) {
    // GIVEN
    var actual = WithObject.of(actualValue);
    var expected = WithObject.of(expectedValue);
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFieldsOfTypes(Breed.class)
                .ignoringFieldsOfTypes(Breed.class)
                .isEqualTo(expected);
  }

  private static Stream<Arguments> should_ignore_missing_elements_of_an_ignored_type() {
    var akita = new Breed("Akita");
    return Stream.of(arguments(Map.of("k", akita), Map.of()),
                     arguments(Map.of(), Map.of("k", akita)),
                     arguments(new TreeMap<>(Map.of("k", akita)), new TreeMap<>()),
                     arguments(Set.of(akita), Set.of()),
                     arguments(Set.of(), Set.of(akita)),
                     arguments(list(akita), list()),
                     arguments(array(akita), new Breed[0]));
  }

  @Test
  void should_ignore_additional_actual_fields_that_are_ignored_when_combined_with_comparingOnlyFields() {
    // GIVEN
    var actual = WithObject.of(WithObject.of(new RareBreed("Akita", 10)));
    var expected = WithObject.of(WithObject.of(new Breed("Akita")));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFields("value")
                .comparingOnlyFieldsOfTypes(OptionalDouble.class)
                .ignoringFields("value.value.population")
                .isEqualTo(expected);
    then(actual).usingRecursiveComparison()
                .comparingOnlyFields("value")
                .comparingOnlyFieldsOfTypes(OptionalDouble.class)
                .ignoringFieldsOfTypes(Integer.class)
                .isEqualTo(expected);
  }

  @Test
  void should_only_compare_fields_of_compared_types_in_equal_map_keys() {
    // GIVEN keys are equal as only their name is used in equals
    var actualMap = Map.of(new NamedKey("k", 1), "Ann", new NamedKey("l", 1), new Breed("Akita"));
    var expectedMap = Map.of(new NamedKey("k", 2), "Ann", new NamedKey("l", 2), new Breed("Akita"));
    var actual = WithObject.of(actualMap);
    var expected = WithObject.of(expectedMap);
    var actualSorted = WithObject.of(new TreeMap<>(actualMap));
    var expectedSorted = WithObject.of(new TreeMap<>(expectedMap));
    // WHEN/THEN
    then(actual).usingRecursiveComparison().comparingOnlyFieldsOfTypes(Breed.class).isEqualTo(expected);
    then(actualSorted).usingRecursiveComparison().comparingOnlyFieldsOfTypes(Breed.class).isEqualTo(expectedSorted);
  }

  @Test
  void should_fail_when_equal_map_keys_differ_on_a_field_of_compared_type() {
    // GIVEN keys are equal as only their name is used in equals
    var actual = WithObject.of(Map.of(new NamedKey("k", 1), "Ann"));
    var expected = WithObject.of(Map.of(new NamedKey("k", 2), "Ann"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                      .comparingOnlyFieldsOfTypes(Integer.class)
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessageContaining("field/property 'value' differ");
  }

  private static Node nodeInMapCycle() {
    var node = new Node("node");
    var otherNode = new Node("other node");
    node.links = new HashMap<>(Map.of("n", otherNode));
    otherNode.links = new HashMap<>(Map.of("n", node));
    return node;
  }

  private static Node nodeInListCycle() {
    var node = new Node("node");
    var otherNode = new Node("other node");
    node.links = new ArrayList<>(list(otherNode));
    otherNode.links = new ArrayList<>(list(node));
    return node;
  }

  @Test
  void should_pass_when_set_keys_differ_and_neither_keys_nor_values_are_of_compared_types() {
    // GIVEN
    // the keys are different even if they contain the same strings, the values are thus not compared with each other
    var actual = Map.of(Set.of("name", 1), new Dog(new Breed("Akita")));
    var expected = Map.of(Set.of("name"), new Dog(new Breed("Boxer")));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFieldsOfTypes(String.class)
                .isEqualTo(expected);
  }

  @Test
  void should_fail_when_set_keys_differ_and_values_are_of_compared_types() {
    // GIVEN
    // the values are the same but not their keys, even if they contain the same strings
    var actual = Map.of(Set.of("name", 1), "Akita");
    var expected = Map.of(Set.of("name"), "Akita");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                      .comparingOnlyFieldsOfTypes(String.class)
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessageContaining("The following expected entries were not matched in the actual");
  }

  @Test
  void should_not_read_actual_properties_missing_in_expected() {
    // GIVEN
    var actual = new PersonEntity("John");
    var expected = new PersonDto("John");
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .withIntrospectionStrategy(new ComparingProperties())
                .comparingOnlyFieldsOfTypes(String.class)
                .isEqualTo(expected);
  }

  @Test
  void should_not_read_ignored_properties() {
    // GIVEN
    var actual = new PersonEntity("John");
    var expected = new PersonEntity("John");
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .withIntrospectionStrategy(new ComparingProperties())
                .comparingOnlyFieldsOfTypes(String.class)
                .ignoringFields("orders")
                .isEqualTo(expected);
  }

  @Test
  void should_not_report_ignored_field_missing_in_expected() {
    // GIVEN
    var actual = new Box(new Giant("Goliath", 3.0));
    var expected = new Box(new Person("Goliath"));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFieldsOfTypes(Giant.class)
                .ignoringFields("content.height")
                .isEqualTo(expected);
  }

  @Test
  void should_not_report_field_missing_in_expected_when_ignoring_expected_null_fields() {
    // GIVEN
    var actual = new Box(new Giant("Goliath", 3.0));
    var expected = new Box(new Person("Goliath"));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFieldsOfTypes(Giant.class)
                .ignoringExpectedNullFields()
                .isEqualTo(expected);
  }

  @Test
  void should_not_report_type_difference_of_ignored_field_in_strict_type_checking_mode() {
    // GIVEN
    var actual = new Box(new Person("Goliath"));
    var expected = new Box(new Giant("Goliath", 3.0));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFieldsOfTypes(String.class)
                .ignoringFields("content")
                .withStrictTypeChecking()
                .isEqualTo(expected);
  }

  @Test
  void should_not_report_map_key_difference_in_ignored_type() {
    // GIVEN
    var actual = new Box(new Box(new TreeMap<>()));
    var expected = new Box(new Box(new TreeMap<>(Map.of("key", "value"))));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFieldsOfTypes(String.class)
                .ignoringFieldsOfTypes(Box.class)
                .isEqualTo(expected);
  }

  static class Node {
    String name;
    Object links;

    Node(String name) {
      this.name = name;
    }
  }

  static class RareBreed extends Breed {
    Integer population;

    RareBreed(String name, Integer population) {
      super(name);
      this.population = population;
    }
  }

  static class BreedDto {
    String name;

    BreedDto(String name) {
      this.name = name;
    }
  }

  static class BreedKey {
    String name;
    Integer id;

    BreedKey(String name, Integer id) {
      this.name = name;
      this.id = id;
    }
  }

  static class NamedKey extends BreedKey implements Comparable<NamedKey> {

    NamedKey(String name, Integer id) {
      super(name, id);
    }

    @Override
    public boolean equals(Object other) {
      return other instanceof NamedKey that && name.equals(that.name);
    }

    @Override
    public int hashCode() {
      return name.hashCode();
    }

    @Override
    public int compareTo(NamedKey other) {
      return name.compareTo(other.name);
    }
  }

  static class Box {
    Object content;

    Box(Object content) {
      this.content = content;
    }
  }

  static class DogWithHashCode {
    String breed;
    // not compared as only strings are
    int hashCode;

    DogWithHashCode(String breed, int hashCode) {
      this.breed = breed;
      this.hashCode = hashCode;
    }

    @Override
    public boolean equals(Object other) {
      return this == other;
    }

    @Override
    public int hashCode() {
      return hashCode;
    }
  }

  static class Dog {
    Breed breed;

    Dog(Breed breed) {
      this.breed = breed;
    }
  }

  static class Breed {
    String name;

    Breed(String name) {
      this.name = name;
    }
  }

  public static class PersonDto {
    private final String name;

    PersonDto(String name) {
      this.name = name;
    }

    public String getName() {
      return name;
    }
  }

  public static class PersonEntity extends PersonDto {

    PersonEntity(String name) {
      super(name);
    }

    public List<String> getOrders() {
      throw new IllegalStateException("orders are not loaded");
    }
  }

}
