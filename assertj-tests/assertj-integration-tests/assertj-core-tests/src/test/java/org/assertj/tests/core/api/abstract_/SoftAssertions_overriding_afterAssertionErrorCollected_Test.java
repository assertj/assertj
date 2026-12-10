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
package org.assertj.tests.core.api.abstract_; // Make sure that package-private access is lost

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.Lists.list;
import static org.assertj.tests.core.testkit.TolkienCharacter.Race.HOBBIT;

import java.util.List;

import org.assertj.core.api.SoftAssertions;
import org.assertj.tests.core.testkit.TolkienCharacter;
import org.assertj.tests.core.testkit.TolkienCharacterAssert;
import org.junit.jupiter.api.Test;

class SoftAssertions_overriding_afterAssertionErrorCollected_Test {

  static class RecordingSoftAssertions extends SoftAssertions {

    private List<AssertionError> recordedErrors = list();

    public TolkienCharacterAssert assertThat(TolkienCharacter actual) {
      return soft(new TolkienCharacterAssert(actual));
    }

    @Override
    public void onAssertionErrorCollected(AssertionError assertionError) {
      recordedErrors.add(assertionError);
    }
  }

  @Test
  void should_collect_all_assertion_errors_by_implementing_AfterAssertionErrorCollected() {
    // GIVEN
    var recordingSoftly = new RecordingSoftAssertions();
    var frodo = TolkienCharacter.of("Frodo", 33, HOBBIT);
    // WHEN
    recordingSoftly.assertThat("foo").isNull();
    recordingSoftly.assertThat(frodo).hasName("Bilbo");
    // THEN
    then(recordingSoftly.recordedErrors).containsExactlyElementsOf(recordingSoftly.assertionErrorsCollected());
  }
}
