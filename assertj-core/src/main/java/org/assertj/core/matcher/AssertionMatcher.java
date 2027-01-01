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
package org.assertj.core.matcher;

import org.assertj.core.util.Throwables;
import org.hamcrest.BaseMatcher;
import org.hamcrest.Description;

/// Generic Hamcrest [org.hamcrest.Matcher] that reuses AssertJ assertions.
///
/// Overriding classes should only implement [AssertionMatcher#assertion(Object)] method as
/// [org.hamcrest.Matcher#matches(Object)] and [org.hamcrest.Matcher#describeTo(Description)] are provided.
///
/// If the matcher fails, the description will contain the stacktrace of the first failed assertion.
///
/// Example with Mockito:
/// ```java annotated
/// verify(customerRepository).save(argThat(new AssertionMatcher<Customer>() {
///     @Override
///     public void assertion(Customer actual) throws AssertionError {
///       assertThat(actual).hasName("John")
///                         .hasAge(30);
///     }
///   })
/// );
/// ```
///
/// @author Tomasz Kalkosiński
/// @param <T> the type of the object to test
/// @since 2.7.0 / 3.7.0
public abstract class AssertionMatcher<T> extends BaseMatcher<T> {
  private AssertionError firstError;

  /// Creates a new assertion matcher.
  public AssertionMatcher() {}

  /// {@inheritDoc}
  @SuppressWarnings("unchecked")
  @Override
  public boolean matches(Object argument) {
    T actual = (T) argument;
    try {
      assertion(actual);
      return true;
    } catch (AssertionError e) {
      firstError = e;
      return false;
    }
  }

  /// Perform the assertions implemented in this method when the [AssertionMatcher] is used as an Hamcrest
  /// [org.hamcrest.Matcher].
  ///
  /// If the matcher fails, the description will contain the stacktrace of the first failed assertion.
  ///
  /// Example with Mockito:
  /// ```java annotated
  /// verify(customerRepository).save(argThat(new AssertionMatcher<Customer>() {
  ///     @Override
  ///     public void assertion(Customer actual) throws AssertionError {
  ///       assertThat(actual).hasName("John")
  ///                         .hasAge(30);
  ///     }
  ///   })
  /// );
  /// ```
  ///
  /// @param actual assertion object
  /// @throws AssertionError if the assertion object fails assertion
  public abstract void assertion(T actual) throws AssertionError;

  /// {@inheritDoc}
  @Override
  public void describeTo(Description description) {
    if (firstError != null) {
      description.appendText("AssertionError with message: ");
      description.appendText(firstError.getMessage());
      description.appendText("%n%nStacktrace was: ".formatted());
      description.appendText(Throwables.getStackTrace(firstError));
    }
  }
}