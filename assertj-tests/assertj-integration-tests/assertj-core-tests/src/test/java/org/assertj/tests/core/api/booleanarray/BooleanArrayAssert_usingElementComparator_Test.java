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
package org.assertj.tests.core.api.booleanarray;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.testkit.AlwaysEqualComparator.alwaysEqual;
import static org.assertj.tests.core.testkit.BooleanArrays.arrayOf;

import org.junit.jupiter.api.Test;

/// @author Joel Costigliola
/// @author Mikhail Mazursky
class BooleanArrayAssert_usingElementComparator_Test {

  @Test
  @SuppressWarnings("deprecation")
  void should_throw_UnsupportedOperationException() {
    // GIVEN
    boolean[] actual = arrayOf(true, false);
    // WHEN
    var exception = catchThrowableOfType(UnsupportedOperationException.class,
                                         () -> assertThat(actual).usingElementComparator(alwaysEqual()));
    // THEN
    then(exception).hasMessage("custom element Comparator is not supported for Boolean array comparison");
  }

}
