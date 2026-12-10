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
import static org.assertj.core.error.ShouldBeIn.shouldBeIn;
import static org.assertj.core.util.Arrays.array;

import java.util.List;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.description.Description;
import org.assertj.core.description.TextDescription;
import org.assertj.core.error.ErrorMessageFactory;
import org.assertj.core.error.ShouldBeIn;
import org.assertj.core.presentation.StandardRepresentation;
import org.assertj.tests.core.testkit.CaseInsensitiveStringComparator;
import org.junit.jupiter.api.Test;

/**
 * Tests for <code>{@link ShouldBeIn#create(Description, org.assertj.core.presentation.Representation)}</code>.
 *
 * @author Yvonne Wang
 * @author Joel Costigliola
 */
class ShouldBeIn_create_Test {

  @Test
  void should_create_error_message() {
    // GIVEN
    ErrorMessageFactory factory = shouldBeIn("Yoda", array("Luke", "Leia"));
    // WHEN
    String message = factory.create(new TextDescription("Test"), new StandardRepresentation());
    // THEN
    then(message).isEqualTo(format("[Test] %n" +
                                   "Expecting actual:%n" +
                                   "  \"Yoda\"%n" +
                                   "to be in:%n" +
                                   "  [\"Luke\", \"Leia\"]%n"));
  }

  @Test
  void should_create_error_message_with_custom_comparison_strategy() {
    // GIVEN
    ErrorMessageFactory factory = shouldBeIn("Yoda", array("Luke", "Leia"),
                                             new ComparatorBasedComparisonStrategy(CaseInsensitiveStringComparator.INSTANCE));
    // WHEN
    String message = factory.create(new TextDescription("Test"), new StandardRepresentation());
    // THEN
    then(message).isEqualTo(format("[Test] %n" +
                                   "Expecting actual:%n" +
                                   "  \"Yoda\"%n" +
                                   "to be in:%n" +
                                   "  [\"Luke\", \"Leia\"]%n" +
                                   "when comparing values using CaseInsensitiveStringComparator"));
  }

  @Test
  void should_create_error_message_when_comparator_cannot_compare_actual_with_a_value_of_another_type() {
    // GIVEN
    ErrorMessageFactory factory = shouldBeIn("Yoda", array(1, "Luke"),
                                             new ComparatorBasedComparisonStrategy(CaseInsensitiveStringComparator.INSTANCE),
                                             List.of(Integer.class));
    // WHEN
    String message = factory.create(new TextDescription("Test"), new StandardRepresentation());
    // THEN
    then(message).isEqualTo(format("[Test] %n" +
                                   "Expecting actual:%n" +
                                   "  \"Yoda\"%n" +
                                   "to be in:%n" +
                                   "  [1, \"Luke\"]%n" +
                                   "when comparing values using CaseInsensitiveStringComparator which can't compare java.lang.String with "
                                   +
                                   "java.lang.Integer, values of different types are not equal"));
  }

  @Test
  void should_create_error_message_when_comparator_cannot_compare_actual_with_values_of_other_types() {
    // GIVEN
    ErrorMessageFactory factory = shouldBeIn("Yoda", array(1, 2L),
                                             new ComparatorBasedComparisonStrategy(CaseInsensitiveStringComparator.INSTANCE),
                                             List.of(Integer.class, Long.class));
    // WHEN
    String message = factory.create(new TextDescription("Test"), new StandardRepresentation());
    // THEN
    then(message).isEqualTo(format("[Test] %n" +
                                   "Expecting actual:%n" +
                                   "  \"Yoda\"%n" +
                                   "to be in:%n" +
                                   "  [1, 2L]%n" +
                                   "when comparing values using CaseInsensitiveStringComparator which can't compare java.lang.String with "
                                   +
                                   "[java.lang.Integer, java.lang.Long], values of different types are not equal"));
  }
}
