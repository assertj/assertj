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
package org.assertj.tests.core.internal;

import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.BDDAssertions.then;

import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.assertj.core.internal.ConfigurableRecursiveFieldByFieldComparator;
import org.junit.jupiter.api.Test;

class ConfigurableRecursiveFieldByFieldComparator_Test {

  private final ConfigurableRecursiveFieldByFieldComparator comparator = new ConfigurableRecursiveFieldByFieldComparator(new RecursiveComparisonConfiguration());

  @Test
  void should_return_0_when_values_are_recursively_equal() {
    // GIVEN
    Jedi actual = new Jedi("Yoda", new Lightsaber("green"));
    Jedi other = new Jedi("Yoda", new Lightsaber("green"));
    // WHEN
    int comparisonResult = comparator.compare(actual, other);
    // THEN
    then(comparisonResult).isZero();
  }

  @Test
  void should_not_return_0_when_values_are_recursively_different() {
    // GIVEN
    Jedi actual = new Jedi("Yoda", new Lightsaber("green"));
    Jedi other = new Jedi("Yoda", new Lightsaber("blue"));
    // WHEN
    int comparisonResult = comparator.compare(actual, other);
    // THEN
    then(comparisonResult).isNotZero();
  }

  @Test
  void should_compare_values_according_to_the_given_configuration() {
    // GIVEN
    RecursiveComparisonConfiguration configuration = RecursiveComparisonConfiguration.builder()
                                                                                     .withIgnoredFields("lightsaber.color")
                                                                                     .build();
    var configuredComparator = new ConfigurableRecursiveFieldByFieldComparator(configuration);
    Jedi actual = new Jedi("Yoda", new Lightsaber("green"));
    Jedi other = new Jedi("Yoda", new Lightsaber("blue"));
    // WHEN
    int comparisonResult = configuredComparator.compare(actual, other);
    // THEN
    then(comparisonResult).isZero();
  }

  @Test
  void should_return_0_when_both_values_are_null() {
    // WHEN
    int comparisonResult = comparator.compare(null, null);
    // THEN
    then(comparisonResult).isZero();
  }

  @Test
  void should_not_return_0_when_only_one_of_both_value_is_null() {
    // WHEN
    int comparisonResult1 = comparator.compare(null, "foo");
    int comparisonResult2 = comparator.compare("foo", null);
    // THEN
    then(comparisonResult1).isNotZero();
    then(comparisonResult2).isNotZero();
  }

  @Test
  void should_throw_an_NPE_if_given_RecursiveComparisonConfiguration_is_null() {
    // GIVEN
    RecursiveComparisonConfiguration recursiveComparisonConfiguration = null;
    // WHEN
    Throwable throwable = catchThrowable(() -> new ConfigurableRecursiveFieldByFieldComparator(recursiveComparisonConfiguration));
    // THEN
    then(throwable).isInstanceOf(NullPointerException.class)
                   .hasMessage("RecursiveComparisonConfiguration must not be null");
  }

  record Jedi(String name, Lightsaber lightsaber) {
  }

  record Lightsaber(String color) {
  }

}
