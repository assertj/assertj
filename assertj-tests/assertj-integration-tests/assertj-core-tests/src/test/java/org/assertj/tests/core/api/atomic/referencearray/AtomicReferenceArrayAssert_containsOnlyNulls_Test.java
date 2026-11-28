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
import static org.assertj.core.error.ShouldContainOnlyNulls.shouldContainOnlyNulls;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.core.util.Lists.newArrayList;
import static org.assertj.tests.core.testkit.ObjectArrays.arrayOf;
import static org.assertj.tests.core.testkit.ObjectArrays.emptyArray;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.concurrent.atomic.AtomicReferenceArray;

import org.junit.jupiter.api.Test;

/// @author Billy Yuan
class AtomicReferenceArrayAssert_containsOnlyNulls_Test {

  @Test
  void should_pass_if_actual_contains_only_null_elements() {
    assertThat(new AtomicReferenceArray<>(arrayOf(null, null))).containsOnlyNulls();
  }

  @Test
  void should_fail_if_actual_is_null() {
    // GIVEN
    AtomicReferenceArray<Object> actual = null;
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnlyNulls());
    // THEN
    then(assertionError).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_is_empty() {
    // GIVEN
    AtomicReferenceArray<Object> actual = new AtomicReferenceArray<>(emptyArray());
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnlyNulls());
    // THEN
    then(assertionError).hasMessage(shouldContainOnlyNulls(emptyArray()).create());
  }

  @Test
  void should_fail_if_actual_contains_non_null_elements() {
    // GIVEN
    Object[] elements = arrayOf(null, "Luke", null, "Yoda");
    AtomicReferenceArray<Object> actual = new AtomicReferenceArray<>(elements);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsOnlyNulls());
    // THEN
    then(assertionError).hasMessage(shouldContainOnlyNulls(elements, newArrayList("Luke", "Yoda")).create());
  }

}
