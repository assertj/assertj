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
package org.assertj.tests.core.api.atomic.referencearray;

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.configuration.ConfigurationProvider.CONFIGURATION_PROVIDER;
import static org.assertj.core.error.ShouldContain.shouldContain;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.ErrorMessagesForTest.shouldBeEqualMessage;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.AtomicReferenceArray;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.assertj.core.internal.ConfigurableRecursiveFieldByFieldComparator;
import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_usingRecursiveFieldByFieldElementComparator_Test {

  private static final String DEFAULT_RECURSIVE_COMPARATOR_DESCRIPTION = CONFIGURATION_PROVIDER.representation()
                                                                                               .toStringOf(new ConfigurableRecursiveFieldByFieldComparator(new RecursiveComparisonConfiguration()));

  @Test
  void should_pass_element_assertions_for_elements_equal_field_by_field() {
    // GIVEN
    AtomicReferenceArray<Foo> actual = atomicArrayOf(new Foo("id", new Bar(1)), new Foo("id2", new Bar(2)));
    // WHEN/THEN
    then(actual).usingRecursiveFieldByFieldElementComparator()
                .contains(new Foo("id", new Bar(1)))
                .containsExactly(new Foo("id", new Bar(1)), new Foo("id2", new Bar(2)))
                .doesNotContain(new Foo("id", new Bar(2)));
  }

  @Test
  void should_fail_element_assertion_for_elements_not_equal_field_by_field() {
    // GIVEN
    AtomicReferenceArray<Foo> actual = atomicArrayOf(new Foo("id", new Bar(1)));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveFieldByFieldElementComparator()
                                                                      .contains(new Foo("id", new Bar(2))));
    // THEN
    then(assertionError).hasMessageContainingAll("Foo(id=id, bar=Bar(id=2))",
                                                 "when comparing values using " + DEFAULT_RECURSIVE_COMPARATOR_DESCRIPTION);
  }

  @Test
  void successful_isEqualTo_assertion_using_recursive_field_by_field_element_comparator() {
    // GIVEN
    AtomicReferenceArray<Foo> array1 = atomicArrayOf(new Foo("id", new Bar(1)));
    Foo[] array2 = { new Foo("id", new Bar(1)) };
    // WHEN/THEN
    then(array1).usingRecursiveFieldByFieldElementComparator().isEqualTo(array2);
  }

  @Test
  void successful_isIn_assertion_using_recursive_field_by_field_element_comparator() {
    // GIVEN
    AtomicReferenceArray<Foo> array1 = atomicArrayOf(new Foo("id", new Bar(1)));
    Foo[] array2 = { new Foo("id", new Bar(1)) };
    // WHEN/THEN
    then(array1).usingRecursiveFieldByFieldElementComparator().isIn(new Object[] { array2 });
  }

  @Test
  void failed_isEqualTo_assertion_using_recursive_field_by_field_element_comparator() {
    // GIVEN
    AtomicReferenceArray<Foo> array1 = atomicArrayOf(new Foo("id", new Bar(1)));
    Foo[] array2 = { new Foo("id", new Bar(2)) };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(array1).usingRecursiveFieldByFieldElementComparator()
                                                                      .isEqualTo(array2));
    // THEN
    then(assertionError).hasMessage(format(shouldBeEqualMessage("[Foo(id=id, bar=Bar(id=1))]", "[Foo(id=id, bar=Bar(id=2))]") +
                                           "%n" +
                                           "when comparing elements using %s", DEFAULT_RECURSIVE_COMPARATOR_DESCRIPTION));
  }

  @Test
  void failed_isIn_assertion_using_recursive_field_by_field_element_comparator() {
    // GIVEN
    AtomicReferenceArray<Foo> array1 = atomicArrayOf(new Foo("id", new Bar(1)));
    Foo[] array2 = { new Foo("id", new Bar(2)) };
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(array1).usingRecursiveFieldByFieldElementComparator()
                                                                      .isIn(new Object[] { array2 }));
    // THEN
    then(assertionError).hasMessage(format("%nExpecting actual:%n" +
                                           "  [Foo(id=id, bar=Bar(id=1))]%n" +
                                           "to be in:%n" +
                                           "  [[Foo(id=id, bar=Bar(id=2))]]%n" +
                                           "when comparing elements using %s", DEFAULT_RECURSIVE_COMPARATOR_DESCRIPTION));
  }

  @Test
  void should_be_able_to_use_specific_RecursiveComparisonConfiguration_when_using_recursive_field_by_field_element_comparator() {
    // GIVEN
    AtomicReferenceArray<Foo> actual = atomicArrayOf(new Foo("1", new Bar(1)));
    Foo other = new Foo("2", new Bar(1));
    RecursiveComparisonConfiguration configuration = new RecursiveComparisonConfiguration();
    configuration.ignoreFields("id");
    // WHEN/THEN
    then(actual).usingRecursiveFieldByFieldElementComparator(configuration)
                .contains(other);
  }

  @Test
  void should_fail_if_elements_differ_according_to_given_RecursiveComparisonConfiguration() {
    // GIVEN
    Object[] elements = arrayOf(new Foo("1", new Bar(1)));
    AtomicReferenceArray<Object> actual = new AtomicReferenceArray<>(elements);
    Foo other = new Foo("2", new Bar(1));
    RecursiveComparisonConfiguration configuration = new RecursiveComparisonConfiguration();
    configuration.ignoreFields("bar");
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(new ConfigurableRecursiveFieldByFieldComparator(configuration));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveFieldByFieldElementComparator(configuration)
                                                                      .contains(other));
    // THEN
    then(assertionError).hasMessage(shouldContain(elements, arrayOf(other), newLinkedHashSet(other),
                                                  comparisonStrategy).create());
  }

  @SafeVarargs
  private static <T> AtomicReferenceArray<T> atomicArrayOf(T... elements) {
    return new AtomicReferenceArray<>(elements);
  }

  public static class Foo {
    public String id;
    public Bar bar;

    public Foo(String id, Bar bar) {
      this.id = id;
      this.bar = bar;
    }

    @Override
    public String toString() {
      return "Foo(id=" + id + ", bar=" + bar + ")";
    }
  }

  public static class Bar {
    public int id;

    public Bar(int id) {
      this.id = id;
    }

    @Override
    public String toString() {
      return "Bar(id=" + id + ")";
    }
  }

}
