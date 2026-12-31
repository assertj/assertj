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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.BDDAssertions.then;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.assertj.tests.core.util.Employee;
import org.junit.jupiter.api.Test;

/**
 * @author Joel Costigliola
 */
class StandardComparisonStrategy_isGreaterThan_Test extends AbstractTest_StandardComparisonStrategy {

  @Test
  void verify_that_isGreaterThan_delegates_to_compare_method() {
    // GIVEN
    List<Employee> comparedEmployees = new ArrayList<>();
    Employee boss = new Employee(10000, 35) {
      @Override
      public int compareTo(Employee other) {
        comparedEmployees.add(other);
        return super.compareTo(other);
      }
    };
    Employee young = new Employee(10000, 25);
    // WHEN
    standardComparisonStrategy.isGreaterThan(boss, young);
    // THEN
    then(comparedEmployees).containsExactly(young);
  }

  @Test
  void should_pass() {
    Employee boss = new Employee(10000, 35);
    Employee young = new Employee(10000, 25);
    assertThat(standardComparisonStrategy.isGreaterThan(boss, young)).isTrue();
    assertThat(standardComparisonStrategy.isGreaterThan(young, boss)).isFalse();
    assertThat(standardComparisonStrategy.isGreaterThan(boss, boss)).isFalse();
  }

  @Test
  void should_fail_if_first_parameter_is_not_comparable() {
    assertThatIllegalArgumentException().isThrownBy(() -> standardComparisonStrategy.isGreaterThan(Locale.ROOT, Locale.US));
  }
}
