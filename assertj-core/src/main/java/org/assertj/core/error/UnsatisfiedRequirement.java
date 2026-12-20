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
package org.assertj.core.error;

import static java.lang.String.format;
import static java.util.stream.Collectors.joining;
import static org.assertj.core.util.Strings.escapePercent;

import java.util.List;

import org.assertj.core.api.AssertionInfo;
import org.assertj.core.presentation.Representation;

/** Describes an element that did not satisfy an assertion requirement. */
public class UnsatisfiedRequirement {

  private final Object elementNotSatisfyingRequirements;
  private final String errorMessage;
  private final AssertionError error;

  /**
   * Creates an unsatisfied requirement.
   *
   * @param elementNotSatisfyingRequirements the failing element
   * @param error the assertion error
   */
  public UnsatisfiedRequirement(Object elementNotSatisfyingRequirements, AssertionError error) {
    this.elementNotSatisfyingRequirements = elementNotSatisfyingRequirements;
    this.errorMessage = error.getMessage();
    this.error = error;
  }

  /**
   * Describes this failure.
   *
   * @param info assertion information
   * @return the failure description
   */
  public String describe(AssertionInfo info) {
    Representation representation = info.representation();
    return "%s%nerror: %s".formatted(representation.toStringOf(elementNotSatisfyingRequirements), describeError(representation));
  }

  @Override
  public String toString() {
    return "%s %s".formatted(elementNotSatisfyingRequirements, errorMessage);
  }

  /**
   * Describes this failure at the given index.
   *
   * @param index the element index
   * @param info assertion information
   * @return the failure description
   */
  public String describe(int index, AssertionInfo info) {
    Representation representation = info.representation();
    return format("%s%n" +
                  "- element index: %s%n" +
                  "- error: %s",
                  representation.toStringOf(elementNotSatisfyingRequirements), index, describeError(representation));
  }

  /// Describes all unsatisfied requirements.
  ///
  /// Any `%` is escaped so that the description can be concatenated to a format string.
  ///
  /// @param unsatisfiedRequirements the unsatisfied requirements
  /// @param info assertion information
  /// @return the combined description
  public static String describeErrors(List<UnsatisfiedRequirement> unsatisfiedRequirements, AssertionInfo info) {
    return escapePercent(joinDescriptions(unsatisfiedRequirements, info));
  }

  /// Same as [#describeErrors(List, AssertionInfo)] but to pass as a `%s` argument: nothing is escaped, nor quoted.
  static CharSequence unquotedErrors(List<UnsatisfiedRequirement> unsatisfiedRequirements, AssertionInfo info) {
    return new UnquotedString(joinDescriptions(unsatisfiedRequirements, info));
  }

  private static String joinDescriptions(List<UnsatisfiedRequirement> unsatisfiedRequirements, AssertionInfo info) {
    return unsatisfiedRequirements.stream()
                                  .map(unsatisfiedRequirement -> unsatisfiedRequirement.describe(info))
                                  .collect(joining("%n%n".formatted()));
  }

  private String describeError(Representation representation) {
    return error != null ? representation.toStringOf(error) : errorMessage;
  }
}
