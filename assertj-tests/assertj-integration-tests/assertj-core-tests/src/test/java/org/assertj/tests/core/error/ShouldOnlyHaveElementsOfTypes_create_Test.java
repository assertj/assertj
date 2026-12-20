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

import static java.lang.String.format;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldOnlyHaveElementsOfTypes.shouldOnlyHaveElementsOfTypes;
import static org.assertj.core.presentation.HexadecimalRepresentation.HEXA_REPRESENTATION;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.Lists.list;

import org.assertj.core.error.ErrorMessageFactory;
import org.assertj.core.presentation.StandardRepresentation;
import org.assertj.tests.core.testkit.TestDescription;
import org.junit.jupiter.api.Test;

/**
 * @author Martin Winandy
 */
class ShouldOnlyHaveElementsOfTypes_create_Test {

  @Test
  void should_create_error_message() {
    // GIVEN
    ErrorMessageFactory factory = shouldOnlyHaveElementsOfTypes(list("Yoda", 42, "Luke"),
                                                                array(Number.class, Long.class),
                                                                list("Yoda", "Luke"));
    // WHEN
    String message = factory.create(new TestDescription("Test"), new StandardRepresentation());
    // THEN
    then(message).isEqualTo(format("[Test] %n" +
                                   "Expecting actual:%n" +
                                   "  [\"Yoda\", 42, \"Luke\"]%n" +
                                   "to only have instances of:%n" +
                                   "  [java.lang.Number, java.lang.Long]%n" +
                                   "but these elements are not:%n" +
                                   "  [\"Yoda\" (java.lang.String), \"Luke\" (java.lang.String)]"));
  }

  @Test
  void should_describe_non_matching_elements_with_given_representation() {
    // GIVEN
    ErrorMessageFactory factory = shouldOnlyHaveElementsOfTypes(list(42), array(String.class), list(42));
    // WHEN
    String message = factory.create(new TestDescription("Test"), HEXA_REPRESENTATION);
    // THEN
    then(message).contains("[0x0000_002A (java.lang.Integer)]");
  }

}
