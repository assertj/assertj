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
package org.assertj.tests.core.error;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.UnsatisfiedRequirement.describeErrors;

import java.util.List;

import org.assertj.core.api.WritableAssertionInfo;
import org.assertj.core.error.UnsatisfiedRequirement;
import org.junit.jupiter.api.Test;

class UnsatisfiedRequirement_describeErrors_Test {

  @Test
  void should_escape_percent_to_allow_concatenation_to_a_format_string() {
    // GIVEN
    var unsatisfiedRequirement = new UnsatisfiedRequirement("5%q", new AssertionError("50%name"));
    // WHEN
    String description = describeErrors(List.of(unsatisfiedRequirement), new WritableAssertionInfo());
    // THEN
    then(description.formatted()).contains("5%q", "50%name");
  }

}
