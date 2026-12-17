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
package org.assertj.tests.core.api.hashset;

import static java.time.Instant.EPOCH;
import static org.assertj.core.api.BDDAssertions.then;

import java.util.Date;
import java.util.HashSet;

import org.assertj.core.api.SoftAssertions;

class HashSetAssert_skippingHashCodeComparison_Test {

  @HashSetTest
  void should_pass_if_hashCode_has_changed(HashSetFactory hashSetFactory) {
    // GIVEN
    Date first = Date.from(EPOCH.plusSeconds(1));
    Date second = Date.from(EPOCH.plusSeconds(2));
    HashSet<Date> dates = hashSetFactory.createWith(first, second);
    first.setTime(3_000);
    // WHEN/THEN
    then(dates).skippingHashCodeComparison()
               .contains(first, second);
  }

  @HashSetTest
  void should_skip_hashCode_comparison_with_soft_assertions(HashSetFactory hashSetFactory) {
    // GIVEN
    Date first = Date.from(EPOCH.plusSeconds(1));
    Date second = Date.from(EPOCH.plusSeconds(2));
    HashSet<Date> dates = hashSetFactory.createWith(first, second);
    first.setTime(3_000);
    SoftAssertions softly = new SoftAssertions();
    // WHEN
    softly.assertThat(dates).skippingHashCodeComparison()
          .contains(first, second);
    // THEN
    then(softly.assertionErrorsCollected()).isEmpty();
  }

  @HashSetTest
  void should_collect_errors_of_chained_assertions_with_soft_assertions(HashSetFactory hashSetFactory) {
    // GIVEN
    HashSet<String> hashSet = hashSetFactory.createWith("Yoda", "Luke");
    SoftAssertions softly = new SoftAssertions();
    // WHEN
    softly.assertThat(hashSet).skippingHashCodeComparison()
          .contains("Han");
    // THEN
    then(softly.assertionErrorsCollected()).hasSize(1);
  }

}
