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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContain.shouldContain;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.AtomicReferenceArray;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.assertj.core.internal.ConfigurableRecursiveFieldByFieldComparator;
import org.assertj.tests.core.testkit.Name;
import org.assertj.tests.core.testkit.Player;
import org.junit.jupiter.api.Test;

class AtomicReferenceArrayAssert_usingRecursiveFieldByFieldElementComparatorOnFields_Test {

  @Test
  void should_compare_given_fields_recursively_and_none_other() {
    // GIVEN
    Player rose = new Player(new Name("Derrick", "Rose"), "Chicago Bulls");
    rose.nickname = new Name("Crazy", "Dunks");
    Player jalen = new Player(new Name("Jalen", "Rose"), "Chicago Bulls");
    jalen.nickname = new Name("Crazy", "Defense");
    AtomicReferenceArray<Object> actual = new AtomicReferenceArray<>(arrayOf(rose));
    // WHEN/THEN
    then(actual).usingRecursiveFieldByFieldElementComparatorOnFields("name.last", "team", "nickname.first")
                .contains(jalen);
  }

  @Test
  void should_fail_if_elements_differ_on_compared_fields() {
    // GIVEN
    Player rose = new Player(new Name("Derrick", "Rose"), "Chicago Bulls");
    rose.nickname = new Name("Crazy", "Dunks");
    Player jalen = new Player(new Name("Jalen", "Rose"), "Chicago Bulls");
    jalen.nickname = new Name("Crazy", "Defense");
    Object[] elements = arrayOf(rose);
    AtomicReferenceArray<Object> actual = new AtomicReferenceArray<>(elements);
    var configuration = RecursiveComparisonConfiguration.builder()
                                                        .withComparedFields("name.last", "nickname.last")
                                                        .build();
    var comparisonStrategy = new ComparatorBasedComparisonStrategy(new ConfigurableRecursiveFieldByFieldComparator(configuration));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveFieldByFieldElementComparatorOnFields("name.last",
                                                                                                                           "nickname.last")
                                                                      .contains(jalen));
    // THEN
    then(assertionError).hasMessage(shouldContain(elements, arrayOf(jalen), newLinkedHashSet(jalen),
                                                  comparisonStrategy).create());
  }

}
