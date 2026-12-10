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
package org.assertj.tests.core.condition;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.condition.Not.not;

import org.assertj.core.api.Condition;
import org.assertj.core.condition.Not;
import org.assertj.tests.core.testkit.TestCondition;
import org.junit.jupiter.api.Test;

/**
 * Tests for <code>{@link Not#not(Condition)}</code>.
 * 
 * @author Nicolas François
 */
class Not_with_condition_Test {

  @Test
  void should_create_new_notOf_with_passed_Conditions() {
    // GIVEN
    TestCondition<Object> condition = new TestCondition<>("test condition");
    // WHEN
    Not<Object> negation = not(condition);
    // THEN
    then(negation).hasToString("not :<test condition>");
    condition.shouldMatch(false);
    then(negation.matches("value")).isTrue();
    condition.shouldMatch(true);
    then(negation.matches("value")).isFalse();
  }

}
