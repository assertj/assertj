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
package org.assertj.tests.core.api.comparable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeLess.shouldBeLess;
import static org.assertj.tests.core.testkit.TestData.someInfo;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.assertj.tests.core.util.AssertionsUtil.shouldBeEqualMessage;

import org.assertj.tests.core.testkit.Person;
import org.assertj.tests.core.testkit.PersonCaseInsensitiveNameComparator;
import org.junit.jupiter.api.Test;

/// @author Filip Hrisafov
class AbstractComparableAssert_usingDefaultComparator_Test {

  private static final PersonCaseInsensitiveNameComparator CASE_INSENSITIVE_COMPARATOR = new PersonCaseInsensitiveNameComparator();

  @Test
  void should_revert_to_default_comparator_for_comparison_assertions() {
    assertThat(new Person("Luke")).usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                  .usingDefaultComparator()
                                  .isLessThan(new Person("han"));
  }

  @Test
  void should_revert_to_default_comparator_for_equality_assertions() {
    // GIVEN
    Person actual = new Person("Yoda");
    Person other = new Person("YODA");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .usingDefaultComparator()
                                                                      .isEqualTo(other));
    // THEN
    then(assertionError).hasMessage(shouldBeEqualMessage(someInfo(), actual, other));
  }

  @Test
  void should_fail_with_default_comparison_after_reverting_to_default_comparator() {
    // GIVEN
    Person actual = new Person("han");
    Person other = new Person("Luke");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).usingComparator(CASE_INSENSITIVE_COMPARATOR)
                                                                      .usingDefaultComparator()
                                                                      .isLessThan(other));
    // THEN
    then(assertionError).hasMessage(shouldBeLess(actual, other).create());
  }

}
