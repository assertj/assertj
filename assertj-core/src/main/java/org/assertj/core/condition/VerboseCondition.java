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
package org.assertj.core.condition;

import static java.util.Objects.requireNonNull;
import static org.assertj.core.util.Strings.formatIfArgs;

import java.util.function.Function;
import java.util.function.Predicate;

import org.assertj.core.annotation.Beta;
import org.assertj.core.api.Condition;

/// [Condition] that shows the value under test when the condition fails thanks to the specified
/// `objectUnderTestDescriptor` function.
///
/// When defining the `objectUnderTestDescriptor` function, you should take in consideration whether the condition is
/// going to be used with [is(Condition)][org.assertj.core.api.AbstractAssert#is(Condition)] or
/// [has(Condition)][org.assertj.core.api.AbstractAssert#has(Condition)] since the start of the error message is
/// different between the two.
///
/// Let's see how it works with an example that works well with
/// [is(Condition)][org.assertj.core.api.AbstractAssert#is(Condition)]:
/// ```java
/// Condition<String> shorterThan4 = VerboseCondition.verboseCondition(actual -> actual.length() < 4,
///                                                                    // predicate description
///                                                                    "shorter than 4",
///                                                                    // value under test description transformation function
///                                                                    s -> String.format(" but length was %s", s.length(), s));
/// ```
/// If we execute:
/// ```java
/// assertThat("foooo").is(shorterThan4);
/// ```
/// it fails with the following assertion error:
/// ```text
/// Expecting actual:
///   "foooo"
/// to be shorter than 4 but length was 5
/// ```
///
/// Note that the beginning of the error message looks nice with
/// [is(Condition)][org.assertj.core.api.AbstractAssert#is(Condition)], but not so much with
/// [has(Condition)][org.assertj.core.api.AbstractAssert#has(Condition)]:
/// ```text
/// Expecting actual:
///   "foooo"
/// to have shorter than 4 but length was 5
/// ```
///
/// The `objectUnderTestDescriptor` must not be null, if you don't need one this probably means you can simply use
/// [Condition#Condition(Predicate, String, Object...)] instead of a `VerboseCondition`.
///
/// @author Stefan Bischof
/// @param <T> the type of object the given condition accept.
@Beta
public final class VerboseCondition<T> extends Condition<T> {

  private Function<T, String> objectUnderTestDescriptor;

  // needed to avoid an incorrect description when matches is run multiple times.
  private String description;

  /// Creates a new [VerboseCondition] to have better control over the condition description when the condition fails
  /// thanks to the `objectUnderTestDescriptor` function parameter.
  ///
  /// When defining the `objectUnderTestDescriptor` function, you should take in consideration whether the condition is
  /// going to be used with [is(Condition)][org.assertj.core.api.AbstractAssert#is(Condition)] or
  /// [has(Condition)][org.assertj.core.api.AbstractAssert#has(Condition)] since the start of the error message is
  /// different between the two.
  ///
  /// Let's see how it works with an example that works well with
  /// [is(Condition)][org.assertj.core.api.AbstractAssert#is(Condition)]:
  /// ```java
  /// Condition<String> shorterThan4 = VerboseCondition.verboseCondition(actual -> actual.length() < 4,
  ///                                                                    // predicate description
  ///                                                                    "shorter than 4",
  ///                                                                    // value under test description transformation function
  ///                                                                    s -> String.format(" but length was %s", s.length(), s));
  /// ```
  /// If we execute:
  /// ```java
  /// assertThat("foooo").is(shorterThan4);
  /// ```
  /// it fails with the following assertion error:
  /// ```text
  /// Expecting actual:
  ///   "foooo"
  /// to be shorter than 4 but length was 5
  /// ```
  ///
  /// Note that the beginning of the error message looks nice with
  /// [is(Condition)][org.assertj.core.api.AbstractAssert#is(Condition)], but not so much with
  /// [has(Condition)][org.assertj.core.api.AbstractAssert#has(Condition)]:
  /// ```text
  /// Expecting actual:
  ///   "foooo"
  /// to have shorter than 4 but length was 5
  /// ```
  ///
  /// The `objectUnderTestDescriptor` must not be null, if you don't need one this probably means you can simply use
  /// [Condition#Condition(Predicate, String, Object...)] instead of a `VerboseCondition`.
  ///
  /// @param <T> the type of object the given condition accept.
  /// @param predicate the Predicate that tests the value to test.
  /// @param description describes the Condition verbal.
  /// @param objectUnderTestDescriptor Function used to describe the value to test when the actual value does not match
  ///          the predicate. must not be null.
  /// @return the created `VerboseCondition`.
  /// @throws NullPointerException if the predicate is `null`.
  /// @throws NullPointerException if the objectUnderTestDescriptor is `null`.
  public static <T> VerboseCondition<T> verboseCondition(Predicate<T> predicate, String description,
                                                         Function<T, String> objectUnderTestDescriptor) {
    return new VerboseCondition<>(predicate, description, objectUnderTestDescriptor);
  }

  private VerboseCondition(Predicate<T> predicate, String description, Function<T, String> objectUnderTestDescriptor) {
    super(predicate, description);
    this.description = description == null ? null : formatIfArgs(description);
    this.objectUnderTestDescriptor = requireNonNull(objectUnderTestDescriptor,
                                                    "The objectUnderTest descriptor function must not be null, if you don't need one, consider using the basic Condition(Predicate<T> predicate, String description, Object... args) constructor");
  }

  @Override
  public boolean matches(T objectUnderTest) {
    boolean matches = super.matches(objectUnderTest);
    describedAs("%s", buildVerboseDescription(objectUnderTest, matches));
    return matches;
  }

  /**
   * Build the verbose condition description when applied with the actual values and the match result.
   *
   * @param objectUnderTest the object to test
   * @param matches the result of the match operation
   * @return the verbose condition description.
   */
  private String buildVerboseDescription(T objectUnderTest, boolean matches) {
    StringBuilder sb = new StringBuilder("%s".formatted(description));
    if (!matches) sb.append(objectUnderTestDescriptor.apply(objectUnderTest));
    return sb.toString();
  }

}
