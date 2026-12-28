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

import static com.google.common.collect.Sets.newHashSet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchIllegalArgumentException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Sets.set;
import static org.assertj.tests.core.api.recursive.data.FriendlyPerson.friend;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import org.assertj.core.api.recursive.comparison.ComparisonDifference;
import org.assertj.tests.core.api.recursive.data.FriendlyPerson;
import org.assertj.tests.core.api.recursive.data.Giant;
import org.assertj.tests.core.api.recursive.data.Human;
import org.assertj.tests.core.api.recursive.data.Person;
import org.assertj.tests.core.api.recursive.data.WithObject;
import org.assertj.tests.core.api.recursive.data.Worker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@SuppressWarnings("unused")
class RecursiveComparisonAssert_isEqualTo_comparingOnlyFields_Test extends WithComparingFieldsIntrospectionStrategyBaseTest {

  @ParameterizedTest(name = "{2}: actual={0} / expected={1}")
  @MethodSource
  void should_only_compare_given_fields(Object actual, Object expected, String[] fieldNamesToCompare) {
    assertThat(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                      .comparingOnlyFields(fieldNamesToCompare)
                      .isEqualTo(expected);
  }

  private static Stream<Arguments> should_only_compare_given_fields() {
    Person person1 = new Person("John");
    person1.home.address.number = 1;

    Person person2 = new Person("John");
    person2.home.address.number = 2;

    Person john = new Person("John");
    john.home.address.number = 1;
    john.dateOfBirth = new Date(123);
    john.neighbour = new Person("Jim");
    john.neighbour.home.address.number = 123;
    john.neighbour.neighbour = new Person("James");
    john.neighbour.neighbour.home.address.number = 124;

    Person jack = new Person("Jack");
    jack.home.address.number = 1;
    jack.dateOfBirth = new Date(456);
    jack.neighbour = new Person("Jack");
    jack.neighbour.home.address.number = 456;
    jack.neighbour.neighbour = new Person("James");
    jack.neighbour.neighbour.home.address.number = 124;

    Human person4 = new Human();
    person4.name = "John";
    person4.home.address.number = 1;

    Human person5 = new Human();
    person5.home.address.number = 1;

    return Stream.of(arguments(person1, person2, array("name")),
                     arguments(person1, person4, array("name")),
                     arguments(person1, person5, array("home")),
                     arguments(person1, person5, array("home.address")),
                     arguments(person1, person5, array("home.address.number")),
                     arguments(john, jack, array("home", "neighbour.neighbour")),
                     arguments(john, jack, array("home.address", "neighbour.neighbour")),
                     arguments(john, jack, array("home.address.number", "neighbour.neighbour")),
                     arguments(john, jack, array("home", "neighbour.neighbour.home")),
                     arguments(john, jack, array("home.address", "neighbour.neighbour")));
  }

  @Test
  void should_fail_when_actual_differs_from_expected_on_compared_fields() {
    // GIVEN
    Person actual = new Person("John");
    actual.home.address.number = 1;
    actual.dateOfBirth = new Date(123);
    actual.neighbour = new Person("Jim");
    actual.neighbour.home.address.number = 123;
    actual.neighbour.neighbour = new Person("James");
    actual.neighbour.neighbour.home.address.number = 124;

    Person expected = new Person("John");
    expected.home.address.number = 1;
    expected.dateOfBirth = new Date(456);
    expected.neighbour = new Person("Jack");
    expected.neighbour.home.address.number = 123;
    expected.neighbour.neighbour = new Person("James");
    expected.neighbour.neighbour.home.address.number = 125;

    recursiveComparisonConfiguration.compareOnlyFields("name", "home", "dateOfBirth", "neighbour");

    // WHEN/THEN
    ComparisonDifference dateOfBirthDifference = javaTypeDiff("dateOfBirth", actual.dateOfBirth, expected.dateOfBirth);
    ComparisonDifference neighbourNameDifference = javaTypeDiff("neighbour.name", actual.neighbour.name, expected.neighbour.name);
    ComparisonDifference numberDifference = javaTypeDiff("neighbour.neighbour.home.address.number",
                                                         actual.neighbour.neighbour.home.address.number,
                                                         expected.neighbour.neighbour.home.address.number);
    compareRecursivelyFailsWithDifferences(actual, expected, dateOfBirthDifference, neighbourNameDifference, numberDifference);
  }

  @Test
  void can_be_combined_with_ignoringFields() {
    // GIVEN
    Person actual = new Person("John");
    actual.home.address.number = 1;
    actual.dateOfBirth = new Date(123);
    actual.neighbour = new Person("Jim");
    actual.neighbour.home.address.number = 123;
    actual.neighbour.neighbour = new Person("James");
    actual.neighbour.neighbour.home.address.number = 124;

    Person expected = new Person(actual.name);
    expected.home.address.number = 2;
    expected.dateOfBirth = new Date(456);
    expected.neighbour = new Person("Jack");
    expected.neighbour.home.address.number = actual.neighbour.home.address.number;
    expected.neighbour.neighbour = new Person(actual.neighbour.neighbour.name);
    expected.neighbour.neighbour.home.address.number = 125;

    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .comparingOnlyFields("name", "home", "neighbour")
                // ignores all different fields from the compared fields
                .ignoringFields("home.address.number", "neighbour.name", "neighbour.neighbour.home.address.number")
                .isEqualTo(expected);
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                // ignores all different fields from the compared fields
                .ignoringFields("home.address.number", "neighbour.name", "neighbour.neighbour.home.address.number")
                .comparingOnlyFields("name", "home", "neighbour")
                .isEqualTo(expected);
  }

  @SuppressWarnings({ "unused", "FieldCanBeLocal" })
  static class Staff {

    private Boolean deleted;
    private ZonedDateTime deletedAt;
    private String defaultRole;
    private String defaultRoleName;

    void setDeleted(Boolean deleted) {
      this.deleted = deleted;
    }

    void setDeletedAt(ZonedDateTime deletedAt) {
      this.deletedAt = deletedAt;
    }

    void setDefaultRole(String defaultRole) {
      this.defaultRole = defaultRole;
    }

    void setDefaultRoleName(String defaultRoleName) {
      this.defaultRoleName = defaultRoleName;
    }

  }

  // #2359
  @Test
  void should_not_compare_given_fields_starting_with_given_name_but_fully_matching_name() {
    // GIVEN
    Staff actual = new Staff();
    actual.setDeleted(true);
    actual.setDeletedAt(ZonedDateTime.parse("2021-10-05T04:21:05.863+00:00"));
    actual.setDefaultRole("MANAGER");
    actual.setDefaultRoleName("MANAGER");
    Staff expected = new Staff();
    expected.setDeleted(true);
    expected.setDeletedAt(null);
    expected.setDefaultRole("MANAGER");
    expected.setDefaultRoleName("UX MANAGER");
    // WHEN/THEN
    // defaultRoleName or deletedAt should not be compared.
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .comparingOnlyFields("defaultRole", "deleted")
                .isEqualTo(expected);
  }

  static class StaffWithLessFields {
    Boolean deleted;
  }

  @Test
  void should_fail_when_actual_differs_from_expected_on_compared_fields_independent_of_object_order() {
    // GIVEN
    Staff staff = new Staff();
    StaffWithLessFields staffWithLessFields = new StaffWithLessFields();
    staff.setDeleted(Boolean.TRUE);
    staffWithLessFields.deleted = Boolean.FALSE;
    // WHEN
    recursiveComparisonConfiguration.compareOnlyFields("deleted");
    // THEN
    compareRecursivelyFailsWithDifferences(staffWithLessFields, staff,
                                           javaTypeDiff("deleted", staffWithLessFields.deleted, staff.deleted));
    compareRecursivelyFailsWithDifferences(staff, staffWithLessFields,
                                           javaTypeDiff("deleted", staff.deleted, staffWithLessFields.deleted));
  }

  // https://github.com/assertj/assertj/issues/2610
  static class A1 {
    final int a, b;

    A1(int a, int b) {
      this.a = a;
      this.b = b;
    }
  }

  static class A2 {
    final int a;

    A2(int a) {
      this.a = a;
    }
  }

  @Test
  void should_fix_2610() {
    // GIVEN
    A1 actual = new A1(1, 2);
    A2 expected = new A2(2);
    recursiveComparisonConfiguration.compareOnlyFields("a");
    // WHEN/THEN
    ComparisonDifference difference = javaTypeDiff("a", actual.a, expected.a);
    compareRecursivelyFailsWithDifferences(actual, expected, difference);
  }

  @ParameterizedTest(name = "actual={0} / expected={1}")
  @MethodSource
  void should_fail_when_actual_is_a_container_whose_elements_differs_from_expected_on_compared_fields(Object actual,
                                                                                                      Object expected,
                                                                                                      ComparisonDifference difference) {
    // GIVEN
    recursiveComparisonConfiguration.compareOnlyFields("name", "subject");
    // WHEN/THEN
    compareRecursivelyFailsWithDifferences(actual, expected, difference);
  }

  private static Stream<Arguments> should_fail_when_actual_is_a_container_whose_elements_differs_from_expected_on_compared_fields() {
    Student john1 = new Student("John", "math", 1);
    Student john2 = new Student("John", "math", 1);
    Student rohit = new Student("Rohit", "english", 2);
    Student rohyt = new Student("Rohyt", "english", 2);
    ComparisonDifference difference = javaTypeDiff("[1].name", "Rohit", "Rohyt");
    return Stream.of(arguments(list(john1, rohit), list(john2, rohyt), difference),
                     arguments(array(john1, rohit), array(john2, rohyt), difference),
                     arguments(set(john1, rohit), set(john2, rohyt), difference));

  }

  // #3129
  @ParameterizedTest(name = "{2}: actual={0} / expected={1}")
  @MethodSource
  void should_fail_when_non_existent_fields_specified(Object actual, Object expected, String[] fieldNamesToCompare,
                                                      String unknownFields) {
    // GIVEN
    recursiveComparisonConfiguration.compareOnlyFields(fieldNamesToCompare);
    // WHEN
    var iae = catchIllegalArgumentException(() -> assertThat(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                                                                    .comparingOnlyFields(fieldNamesToCompare)
                                                                    .isEqualTo(expected));
    // THEN
    then(iae).hasMessage("The following fields don't exist: " + unknownFields);
  }

  private static Stream<Arguments> should_fail_when_non_existent_fields_specified() {
    Person john = new Person("John");
    Person alice = new Person("Alice");
    Person jack = new Person("Jack");
    Person joan = new Person("Joan");
    john.neighbour = jack;
    alice.neighbour = joan;
    jack.neighbour = john;
    joan.neighbour = alice;

    FriendlyPerson sherlockHolmes = friend("Sherlock Holmes");
    FriendlyPerson drWatson = friend("Dr. John Watson");
    FriendlyPerson mollyHooper = friend("Molly Hooper");
    sherlockHolmes.friends.add(drWatson);
    sherlockHolmes.friends.add(mollyHooper);
    drWatson.friends.add(mollyHooper);
    drWatson.friends.add(sherlockHolmes);

    PersonWrappers wrappedJohn = new PersonWrappers(john);
    PersonWrappers wrappedAlice = new PersonWrappers(alice);

    return Stream.of(arguments(john, alice, array("naame"), "{naame}"),
                     arguments(wrappedJohn, wrappedAlice, array("optionalPerson.name"),
                               "{name in <optionalPerson.name>}%n- <optionalPerson> is a java.util.Optional, use <optionalPerson.value> to select its value".formatted()),
                     arguments(wrappedJohn, wrappedAlice, array("personReference.name"),
                               "{name in <personReference.name>}%n- <personReference> is a java.util.concurrent.atomic.AtomicReference, use <personReference.value> to select its value".formatted()),
                     arguments(wrappedJohn, wrappedAlice, array("optionalPerson.value.naame"),
                               "{naame in <optionalPerson.value.naame>}"),
                     arguments(wrappedJohn, wrappedAlice, array("personReference.value.naame"),
                               "{naame in <personReference.value.naame>}"),
                     arguments(john, alice, array("name", "neighbour", "number"), "{number}"),
                     arguments(john, alice, array("neighbor"), "{neighbor}"),
                     arguments(john, alice, array("neighbour.neighbor.name"), "{neighbor in <neighbour.neighbor.name>}"),
                     arguments(sherlockHolmes, drWatson, array("friends.other"), "{other in <friends.other>}"),
                     arguments(sherlockHolmes, drWatson, array("friends.friends.other"), "{other in <friends.friends.other>}"),
                     arguments(john, alice, array("neighbour.neighbour.name", "neighbour.neighbour.number"),
                               "{number in <neighbour.neighbour.number>}"));
  }

  @Test
  void should_fail_when_actual_differs_from_expected_lists_on_compared_fields() {
    // GIVEN
    Person john = new Person("John");
    Person alice = new Person("Alice");
    Person jack = new Person("Jack");
    Person joan = new Person("Joan");
    john.neighbour = jack;
    alice.neighbour = joan;
    jack.neighbour = john;
    joan.neighbour = alice;
    List<Person> actual = list(john, alice);
    List<Person> expected = list(jack, joan);

    recursiveComparisonConfiguration.compareOnlyFields("neighbour.neighbour.name");

    // WHEN/THEN
    ComparisonDifference difference1 = javaTypeDiff("[0].neighbour.neighbour.name", "John", "Jack");
    ComparisonDifference difference2 = javaTypeDiff("[1].neighbour.neighbour.name", "Alice", "Joan");
    compareRecursivelyFailsWithDifferences(actual, expected, difference1, difference2);
  }

  // #3129
  @Test
  void should_pass_when_fields_are_nested() {
    // GIVEN
    Person john = new Person("John");
    Person alice = new Person("Alice");
    Person jack = new Person("Jack");
    Person joan = new Person("Joan");
    john.neighbour = jack;
    alice.neighbour = joan;
    jack.neighbour = jack;
    joan.neighbour = jack;
    // WHEN/THEN
    then(john).usingRecursiveComparison(recursiveComparisonConfiguration)
              .comparingOnlyFields("neighbour.neighbour.name")
              .isEqualTo(alice);
  }

  @Test
  void should_pass_with_cycles() {
    // GIVEN
    Person john = new Person("John");
    Person alice = new Person("Alice");
    Person jack = new Person("Jack");
    Person joan = new Person("Joan");
    john.neighbour = jack;
    alice.neighbour = joan;
    jack.neighbour = jack;
    joan.neighbour = jack;
    // WHEN/THEN
    then(john).usingRecursiveComparison(recursiveComparisonConfiguration)
              .comparingOnlyFields("neighbour.neighbour.neighbour.neighbour")
              .isEqualTo(alice);
  }

  @Test
  void cannot_report_unknown_compared_fields_if_parent_object_is_null() {
    // GIVEN
    Person john = new Person("John");
    Person alice = new Person("Alice");
    // WHEN/THEN
    // badField is not detected as an unknown field since john.neighbour is null
    // neighbour fields are compared and match since they are both null
    then(john).usingRecursiveComparison(recursiveComparisonConfiguration)
              .comparingOnlyFields("neighbour.badField")
              .isEqualTo(alice);
  }

  static class Student {
    String name;
    String subject;
    int rollNo;

    Student(String name, String subject, int rollNo) {
      this.name = name;
      this.subject = subject;
      this.rollNo = rollNo;
    }

    @Override
    public String toString() {
      return "Student[name=%s, subject=%s, rollNo=%s]".formatted(this.name, this.subject, this.rollNo);
    }
  }

  @Test
  void should_only_check_compared_fields_existence_at_the_root_level() {
    // GIVEN
    Collection<Name> names = newHashSet(new Name("john", "doe"), new Name("jane", "smith"));
    WithNames actual = new WithNames(newHashSet(names));
    WithNames expected = new WithNames(newHashSet(names));
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .comparingOnlyFields("names")
                .isEqualTo(expected);
  }

  static class WithNames {
    Collection<Name> names;

    public WithNames(Collection<Name> names) {
      this.names = names;
    }
  }

  static class Name {
    String first;
    String last;

    public Name(String first, String last) {
      this.first = first;
      this.last = last;
    }
  }

  // https://github.com/assertj/assertj/issues/3354
  @Test
  void checking_compared_fields_existence_should_skip_containers_in_field_location() {
    // GIVEN
    FriendlyPerson sherlock1 = new FriendlyPerson("Sherlock Holmes");
    sherlock1.friends.add(new FriendlyPerson("Dr. John Watson"));
    FriendlyPerson sherlock2 = new FriendlyPerson("Sherlock Holmes");
    sherlock2.friends.add(new FriendlyPerson("Dr. John Watson"));
    // WHEN/THEN
    then(sherlock1).usingRecursiveComparison(recursiveComparisonConfiguration)
                   .comparingOnlyFields("friends.name")
                   .isEqualTo(sherlock2);
  }

  @Test
  void should_only_compare_given_fields_of_optional_and_atomic_reference_values() {
    // GIVEN
    Person john = new Person("John");
    john.home.address.number = 1;
    Person otherJohn = new Person("John");
    otherJohn.home.address.number = 2;
    var actual = new PersonWrappers(john);
    var expected = new PersonWrappers(otherJohn);
    // WHEN/THEN
    then(actual).usingRecursiveComparison(recursiveComparisonConfiguration)
                .comparingOnlyFields("optionalPerson.value.name", "personReference.value.name")
                .isEqualTo(expected);
  }

  @Test
  void should_fail_when_actual_differs_from_expected_on_compared_fields_of_optional_and_atomic_reference_values() {
    // GIVEN
    var actual = new PersonWrappers(new Person("John"));
    var expected = new PersonWrappers(new Person("Jack"));
    recursiveComparisonConfiguration.compareOnlyFields("optionalPerson.value.name", "personReference.value.name");
    // WHEN/THEN
    ComparisonDifference difference1 = javaTypeDiff("optionalPerson.value.name", "John", "Jack");
    ComparisonDifference difference2 = javaTypeDiff("personReference.value.name", "John", "Jack");
    compareRecursivelyFailsWithDifferences(actual, expected, difference1, difference2);
  }

  static class PersonWrappers {
    final Optional<Person> optionalPerson;
    final AtomicReference<Person> personReference;

    PersonWrappers(Person person) {
      this.optionalPerson = Optional.of(person);
      this.personReference = new AtomicReference<>(person);
    }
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
  void should_pass_when_actual_does_not_have_all_compared_fields_and_ignoringNonExistentComparedFields_is_enabled() {
    // GIVEN
    BaseClass actual = new SubType1();
    BaseClass expected = new SubType2();
    // WHEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFields("common", "inSubType1", "inSubType2")
                .ignoringNonExistentComparedFields()
                .isEqualTo(expected);
  }

  @Test
  void should_fail_when_actual_does_not_have_all_compared_fields() {
    // GIVEN
    BaseClass actual = new SubType1();
    BaseClass expected = new SubType2();
    // WHEN
    var iae = catchIllegalArgumentException(() -> assertThat(actual).usingRecursiveComparison()
                                                                    .comparingOnlyFields("common", "inSubType1", "inSubType2")
                                                                    .isEqualTo(expected));
    // THEN
    then(iae).hasMessage("The following fields don't exist: {inSubType2}");
  }

  @Test
  void should_report_nested_extra_actual_compared_fields() {
    // GIVEN
    var actual = WithObject.of(new Giant("joe", 3.0));
    var expected = WithObject.of(new Worker("joe", "teacher"));
    // WHEN
    recursiveComparisonConfiguration.compareOnlyFields("value.height");
    // THEN
    var comparisonDifference = diff("value", actual.value, expected.value,
                                    "actual value had more fields to compare than expected value, actual value had more fields to compare than expected value, these actual fields could not be found in expected: [height]");
    compareRecursivelyFailsWithDifferences(actual, expected, comparisonDifference);
  }

  @Test
  void should_pass_when_actual_compared_fields_are_specified_and_expected_has_extra_fields() {
    // GIVEN
    var actual = WithObject.of(new Person("joe"));
    var expected = WithObject.of(new Giant("joe", 3.0));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFields("value.name")
                .isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource
  void should_ignore_map_entries_that_are_not_compared(Map<?, ?> actualMap, Map<?, ?> expectedMap, String comparedField) {
    // GIVEN
    var actual = WithObject.of(actualMap);
    var expected = WithObject.of(expectedMap);
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .comparingOnlyFields(comparedField)
                .isEqualTo(expected);
    then(WithObject.of(new TreeMap<>(actualMap))).usingRecursiveComparison()
                                                 .comparingOnlyFields(comparedField)
                                                 .isEqualTo(WithObject.of(new TreeMap<>(expectedMap)));
  }

  private static Stream<Arguments> should_ignore_map_entries_that_are_not_compared() {
    var joe = new Person("Joe");
    var otherJoe = new Person("Joe");
    return Stream.of(arguments(Map.of("k", joe, "l", "Ann"), Map.of("k", otherJoe, "l", "Bob"), "value.k.name"),
                     arguments(Map.of("k", joe, "l", "Ann"), Map.of("k", otherJoe, "l", "Bob"), "value.k"),
                     arguments(Map.of("k", joe, "l", new Person("Ann")), Map.of("k", otherJoe, "l", "Bob"), "value.k.name"),
                     arguments(Map.of("k", joe, "l", "Ann"), mapOf("k", otherJoe, "l", null), "value.k.name"),
                     arguments(Map.of("k", joe, "l", "Ann"), Map.of("k", otherJoe), "value.k.name"),
                     arguments(Map.of("k", joe), Map.of("k", otherJoe, "l", "Ann"), "value.k.name"),
                     // a is before k
                     arguments(Map.of("a", "Ann", "k", joe), Map.of("k", otherJoe, "l", "Ann"), "value.k.name"));
  }

  @ParameterizedTest
  @MethodSource
  void should_fail_when_compared_map_entries_differ(Map<?, ?> actualMap, Map<?, ?> expectedMap, String comparedField,
                                                    String differentField) {
    // GIVEN
    var actual = WithObject.of(actualMap);
    var expected = WithObject.of(expectedMap);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                      .comparingOnlyFields(comparedField)
                                                                      .isEqualTo(expected));
    // THEN
    then(assertionError).hasMessageContaining("field/property '%s' differ".formatted(differentField));
  }

  private static Stream<Arguments> should_fail_when_compared_map_entries_differ() {
    var joe = new Person("Joe");
    var jim = new Person("Jim");
    return Stream.of(arguments(Map.of("k", joe, "l", "Ann"), Map.of("k", jim, "l", "Ann"), "value.k.name", "value"),
                     arguments(Map.of("k", joe, "l", "Ann"), Map.of("l", "Ann"), "value.k.name", "value"),
                     arguments(Map.of("k", joe, "l", "Ann"), Map.of("k", joe, "l", "Bob"), "value", "value"),
                     arguments(new TreeMap<>(Map.of("k", joe, "l", "Ann")), new TreeMap<>(Map.of("k", jim, "l", "Ann")),
                               "value.k.name", "value.k.name"),
                     arguments(new TreeMap<>(Map.of("k", joe, "l", "Ann")), new TreeMap<>(Map.of("l", "Ann")),
                               "value.k.name", "value"),
                     // keys are compared as a whole, even if they are maps
                     arguments(Map.of(Map.of("a", 1), "Ann"), Map.of(Map.of("a", 2), "Ann"), "value.{a=1}", "value"));
  }

  @Test
  void should_compare_selected_map_entry_when_expected_key_only_matches_with_registered_equals() {
    // GIVEN
    var actual = WithObject.of(Map.of("K", new Person("Joe"), "l", "Ann"));
    var expected = WithObject.of(Map.of("k", new Person("Joe"), "l", "Bob"));
    // WHEN/THEN
    then(actual).usingRecursiveComparison()
                .withEqualsForType(String::equalsIgnoreCase, String.class)
                .comparingOnlyFields("value.K.name")
                .isEqualTo(expected);
  }

  private static Map<String, Object> mapOf(String key1, Object value1, String key2, Object value2) {
    Map<String, Object> map = new HashMap<>();
    map.put(key1, value1);
    map.put(key2, value2);
    return map;
  }
}
