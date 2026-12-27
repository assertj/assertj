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
package org.assertj.tests.core.api.recursive.comparison.dualvalue;

import static java.util.Objects.hash;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.api.recursive.data.DualValueUtil.rootDualValue;

import java.util.Objects;

import org.assertj.core.api.recursive.comparison.DualValue;
import org.assertj.core.api.recursive.comparison.FieldLocation;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class DualValue_Test {

  @Test
  void should_honor_equals_contract() {
    EqualsVerifier.forClass(DualValue.class)
                  .withFactory(values -> new DualValue(values.get("fieldLocation"), values.get("actual"),
                                                       values.get("expected"), null, values.getBoolean("isKeyMapDualValue")))
                  // explicit values and copies, as Java 28+ prevents EqualsVerifier from instantiating non-serializable types
                  .withPrefabValues(FieldLocation.class, new FieldLocation("a"), new FieldLocation("b"), new FieldLocation("a"))
                  // also required as parentDualValue makes DualValue recursive
                  .withPrefabValues(DualValue.class, rootDualValue("actual1", "expected1"), rootDualValue("actual2", "expected2"),
                                    rootDualValue("actual1", "expected1"))
                  .withNonnullFields("fieldLocation")
                  .withIgnoredFields("hashCode")
                  .withIgnoredFields("parentDualValue")
                  .withIgnoredFields("scope")
                  .verify();
  }

  private static final class MutableType {
    String changeMe;

    private MutableType(String startingValue) {
      changeMe = startingValue;
    }

    private void setChangeMe(String nextValue) {
      changeMe = nextValue;
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) return true;
      if (o == null || getClass() != o.getClass()) return false;
      MutableType that = (MutableType) o;
      return Objects.equals(changeMe, that.changeMe);
    }

    @Override
    public int hashCode() {
      return hash(changeMe);
    }
  }

  @Test
  void should_return_same_hashcode_after_mutation() {
    // GIVEN
    MutableType actual = new MutableType("One");
    MutableType expected = new MutableType("One");
    DualValue dualValue1 = rootDualValue(actual, expected);
    DualValue dualValue2 = rootDualValue(actual, expected);
    int hashCodeBeforeMutation = dualValue1.hashCode();
    // WHEN
    actual.setChangeMe("Another value");
    // THEN
    then(dualValue1).isEqualTo(dualValue2)
                    .hasSameHashCodeAs(dualValue2);
    int hashCodeAfterMutation = dualValue1.hashCode();
    then(hashCodeAfterMutation).isEqualTo(hashCodeBeforeMutation);
  }

}
