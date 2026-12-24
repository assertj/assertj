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
package org.assertj.tests.core.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.HamcrestCondition.matching;
import static org.assertj.core.util.Lists.list;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.core.StringContains.containsString;

import java.util.Collection;

import org.assertj.core.api.Condition;
import org.assertj.core.api.HamcrestCondition;
import org.junit.jupiter.api.Test;

class HamcrestConditionTest {

  @Test
  void should_be_able_to_use_a_hamcrest_matcher_as_a_condition() {
    // GIVEN
    Condition<String> aStringContainingA = new HamcrestCondition<>(containsString("a"));
    // THEN
    then("abc").is(aStringContainingA)
               .has(aStringContainingA)
               .satisfies(aStringContainingA);
    then("bc").isNot(aStringContainingA);
  }

  @Test
  void should_be_able_to_use_a_hamcrest_matcher_with_generic() {
    // GIVEN
    Collection<? extends CharSequence> emptyIterable = list();
    Collection<? extends CharSequence> oneElementIterable = list("item");
    // THEN
    then(emptyIterable).is(new HamcrestCondition<>(empty()))
                       .has(new HamcrestCondition<>(empty()))
                       .satisfies(new HamcrestCondition<>(empty()));
    then(oneElementIterable).isNot(new HamcrestCondition<>(empty()));
  }

  @Test
  void should_be_able_to_use_a_hamcrest_matcher_with_the_matching_static_method() {
    assertThat("abc").is(matching(containsString("a")));
  }

}
