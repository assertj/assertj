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

import static org.assertj.core.api.Assertions.assertThatComparable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveNoNullFields.shouldHaveNoNullFieldsExcept;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.tests.core.testkit.Person;
import org.junit.jupiter.api.Test;

/// Tests that [org.assertj.core.api.ObjectAssert] methods are available from
/// [org.assertj.core.api.AbstractUniversalComparableAssert].
class AbstractUniversalComparableAssert_canCallObjectAssertMethod_Test {

  @Test
  void should_pass_when_calling_an_object_assertion() {
    assertThatComparable(new Person("Yoda")).hasNoNullFieldsOrProperties();
  }

  @Test
  void should_fail_when_calling_an_object_assertion() {
    // GIVEN
    Person nobody = new Person(null);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThatComparable(nobody).hasNoNullFieldsOrProperties());
    // THEN
    then(assertionError).hasMessage(shouldHaveNoNullFieldsExcept(nobody, List.of("name"), List.of()).create());
  }

}
