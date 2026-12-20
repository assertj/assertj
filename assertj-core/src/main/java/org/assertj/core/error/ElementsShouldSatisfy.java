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

import static java.util.stream.Collectors.joining;
import static org.assertj.core.error.UnsatisfiedRequirement.unquotedErrors;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.assertj.core.api.AssertionInfo;

/**
 * Creates error messages for elements that do not satisfy requirements.
 */
public class ElementsShouldSatisfy extends BasicErrorMessageFactory {

  /**
   * Creates an error message when no element satisfies any requirement.
   *
   * @param actual the actual elements
   * @param elementsNotSatisfyingRequirements the unsatisfied requirements
   * @param info assertion information
   * @return the error message factory
   */
  public static ErrorMessageFactory elementsShouldSatisfyAny(Object actual,
                                                             List<UnsatisfiedRequirement> elementsNotSatisfyingRequirements,
                                                             AssertionInfo info) {
    return new ElementsShouldSatisfy("%n" +
                                     "Expecting any element of:%n" +
                                     "  %s%n" +
                                     "to satisfy the given assertions requirements but none did:%n%n",
                                     actual, elementsNotSatisfyingRequirements, info);
  }

  /**
   * Creates an error message when elements do not satisfy all requirements.
   *
   * @param actual the actual elements
   * @param elementsNotSatisfyingRestrictions the unsatisfied restrictions
   * @param info assertion information
   * @return the error message factory
   */
  public static ErrorMessageFactory elementsShouldSatisfy(Object actual,
                                                          List<UnsatisfiedRequirement> elementsNotSatisfyingRestrictions,
                                                          AssertionInfo info) {
    return new ElementsShouldSatisfy("%n" +
                                     "Expecting all elements of:%n" +
                                     "  %s%n" +
                                     "to satisfy given requirements, but these elements did not:%n%n",
                                     actual, elementsNotSatisfyingRestrictions, info);
  }

  /**
   * Creates an error message when elements do not satisfy requirements at their indices.
   *
   * @param actual the actual elements
   * @param unsatisfiedRequirements the unsatisfied requirements by index
   * @param info assertion information
   * @return the error message factory
   */
  public static ErrorMessageFactory elementsShouldSatisfyExactly(Object actual,
                                                                 Map<Integer, UnsatisfiedRequirement> unsatisfiedRequirements,
                                                                 AssertionInfo info) {
    return new ElementsShouldSatisfy("%n" +
                                     "Expecting each element of:%n" +
                                     "  %s%n" +
                                     "to satisfy the requirements at its index, but these elements did not:%n%n",
                                     actual, unsatisfiedRequirements, info);
  }

  private ElementsShouldSatisfy(String message, Object actual, List<UnsatisfiedRequirement> elementsNotSatisfyingRequirements,
                                AssertionInfo info) {
    super(message + "%s", actual, unquotedErrors(elementsNotSatisfyingRequirements, info));
  }

  private ElementsShouldSatisfy(String message, Object actual, Map<Integer, UnsatisfiedRequirement> unsatisfiedRequirements,
                                AssertionInfo info) {
    super(message + "%s", actual, describeErrors(unsatisfiedRequirements, info));
  }

  private static CharSequence describeErrors(Map<Integer, UnsatisfiedRequirement> unsatisfiedRequirements, AssertionInfo info) {
    return unquotedString(unsatisfiedRequirements.entrySet().stream()
                                                 .map(requirementAtIndex -> describe(requirementAtIndex, info))
                                                 .collect(joining("%n%n".formatted())));
  }

  private static String describe(Entry<Integer, UnsatisfiedRequirement> requirementsAtIndex, AssertionInfo info) {
    int index = requirementsAtIndex.getKey();
    UnsatisfiedRequirement unsatisfiedRequirement = requirementsAtIndex.getValue();
    return unsatisfiedRequirement.describe(index, info);
  }

}
