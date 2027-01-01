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
package org.assertj.core.api;

import static java.lang.String.format;
import static org.assertj.core.error.ShouldNotHaveThrown.shouldNotHaveThrown;
import static org.assertj.core.error.ShouldNotHaveThrownExcept.shouldNotHaveThrownExcept;

import java.util.Arrays;
import java.util.function.Supplier;
import java.util.regex.Pattern;

import org.assertj.core.error.BasicErrorMessageFactory;
import org.assertj.core.internal.Failures;
import org.assertj.core.internal.Throwables;
import org.assertj.core.util.VisibleForTesting;

/// Base class for all implementations of assertions for [Throwable]s.
///
/// @author David DIDIER
/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Mikhail Mazursky
/// @author Jack Gough
/// @author Mike Gilchrist
/// @author Paweł Baczyński
/// @param <SELF> the "self" type of this assertion class. Please read
///          "[Emulating 'self types' using Java Generics to simplify fluent API implementation](http://bit.ly/1IZIRcY)" for
///          more details.
/// @param <ACTUAL> the type of the "actual" value.
public abstract class AbstractThrowableAssert<SELF extends AbstractThrowableAssert<SELF, ACTUAL>, ACTUAL extends Throwable>
    extends AbstractObjectAssert<SELF, ACTUAL> {

  @VisibleForTesting
  Throwables throwables = Throwables.instance();

  protected AbstractThrowableAssert(ACTUAL actual, Class<?> selfType) {
    super(actual, selfType);
  }

  protected SELF hasBeenThrown() {
    if (actual == null) {
      throw Failures.instance().failure(info, new BasicErrorMessageFactory("%nExpecting code to raise a throwable."));
    }
    return myself;
  }

  /// Sets the description of the assertion that is going to be called **after**.
  ///
  /// You must set it **before** calling the assertion otherwise it is ignored as the failing assertion breaks
  /// the chained call by throwing an AssertionError.
  ///
  /// Example:
  /// ```java
  /// // WRONG: assertion fails in assertThatThrown but "display me" won't appear in the error message
  /// assertThatThrownBy(() -> {}).as("display me").isInstanceOf(Exception.class);
  ///
  /// // CORRECT: assertion fails in assertThatThrown AND "display me" will appear in the error message
  /// assertThatThrownBy(() -> {}, "display me").isInstanceOf(Exception.class);
  /// ```
  ///
  /// This overloaded version of "describedAs" offers more flexibility than the one taking a `String` by allowing
  /// users to pass their own implementation of a description. For example, a description that creates its value lazily,
  /// only when an assertion failure occurs.
  ///
  /// @param description the new description to set.
  /// @return `this` object.
  /// @throws NullPointerException if the description is `null`.
  /// @see #describedAs(org.assertj.core.description.Description)
  @Override
  public SELF as(String description, Object... args) {
    return super.as(description, args);
  }

  /// Lazily specifies the description of the assertion that is going to be called, the given description is **not**
  /// evaluated if the assertion succeeds.
  ///
  /// Example :
  /// ```java
  /// // set an incorrect age to Mr Frodo which we all know is 33 years old.
  /// frodo.setAge(50);
  ///
  /// // the lazy test description is not evaluated as the assertion succeeds
  /// assertThat(frodo.getAge()).as(() -> "check Frodo's age").isEqualTo(50);
  ///
  /// try {
  ///   // the lazy test description is evaluated as the assertion fails
  ///   assertThat(frodo.getAge()).as(() -> "check Frodo's age").isEqualTo(33);
  /// } catch (AssertionError e) {
  ///   assertThat(e).hasMessageContaining("[check Frodo's age]");
  /// }
  /// ```
  ///
  /// The description must be set **before** calling the assertion otherwise it is ignored as the failing assertion
  /// breaks the chained call by throwing an AssertionError.
  ///
  /// Example:
  /// ```java
  /// // WRONG: assertion fails in assertThatThrownBy but "display me" won't appear in the error message
  /// assertThatThrownBy(() -> {}).as(() -> "display me").isInstanceOf(Exception.class);
  ///
  /// // CORRECT: assertion fails in assertThatThrownBy AND "display me" will appear in the error message
  /// assertThatThrownBy(() -> {}, "display me").isInstanceOf(Exception.class);
  /// ```
  ///
  /// @param descriptionSupplier the description [Supplier].
  /// @return `this` object.
  /// @throws IllegalStateException if the descriptionSupplier is `null` when evaluated.
  @Override
  public SELF as(Supplier<String> descriptionSupplier) {
    return super.as(descriptionSupplier);
  }

  /// Verifies that the message of the actual `Throwable` is equal to the given one.
  ///
  /// @param message the expected message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` is not equal to the given one.
  public SELF hasMessage(String message) {
    throwables.assertHasMessage(info, actual, message);
    return myself;
  }

  /// Verifies that the message of the actual (@code Throwable) is equal to the given one, after being formatted using
  /// the [String#format] method.
  ///
  /// Example:
  /// ```java
  /// Throwable invalidArgException = new IllegalArgumentException("foo is not a valid input");
  /// Throwable throwable = new Throwable(invalidArgException);
  ///
  /// // This assertion succeeds:
  /// assertThat(throwable).hasMessage("%s is not a valid input", "foo");
  ///
  /// // These assertions fail:
  /// assertThat(throwable).hasMessage("%s is not a valid input", "bar");
  /// assertThat(throwable).hasMessage("%s is not a valid input", 12);
  /// assertThat(null).hasMessage("%s is not a valid input", "foo");
  /// ```
  ///
  /// @param message a format string representing the expected message
  /// @param parameters argument referenced by the format specifiers in the format string
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` is not equal to the given one.
  /// @throws java.util.IllegalFormatException if the message contains an illegal syntax according to
  ///           [String#format(String, Object...)].
  public SELF hasMessage(String message, Object... parameters) {
    return hasMessage(format(message, parameters));
  }

  /// Verifies that the actual `Throwable` has a cause similar to the given one, that is with the same type and message
  /// (it does not use the [equals][Throwable#equals(Object)] method for comparison).
  ///
  /// Example:
  /// ```java
  /// Throwable invalidArgException = new IllegalArgumentException("invalid arg");
  /// Throwable throwable = new Throwable(invalidArgException);
  ///
  /// // This assertion succeeds:
  /// assertThat(throwable).hasCause(invalidArgException);
  ///
  /// // These assertions fail:
  /// assertThat(throwable).hasCause(new IllegalArgumentException("bad arg"));
  /// assertThat(throwable).hasCause(new NullPointerException());
  /// assertThat(throwable).hasCause(null); // prefer hasNoCause()
  /// ```
  ///
  /// @param cause the expected cause
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has not the given cause.
  public SELF hasCause(Throwable cause) {
    throwables.assertHasCause(info, actual, cause);
    return myself;
  }

  /// Verifies that the actual `Throwable` has a cause that refers to the given one, i.e., using == comparison
  ///
  /// Example:
  /// ```java
  /// Throwable invalidArgException = new IllegalArgumentException("invalid arg");
  /// Throwable throwable = new Throwable(invalidArgException);
  ///
  /// // This assertion succeeds:
  /// assertThat(throwable).hasCauseReference(invalidArgException);
  /// // same assertion but more idiomatic in future versions
  /// assertThat(throwable).cause().isSameAs(invalidArgException);
  ///
  /// // These assertions fail:
  /// assertThat(throwable).hasCauseReference(new IllegalArgumentException("invalid arg"));
  /// assertThat(throwable).hasCauseReference(new NullPointerException());
  /// assertThat(throwable).hasCauseReference(null); // prefer hasNoCause()
  /// ```
  ///
  /// @param expected the expected cause
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has a cause that does not refer to the given (i.e.
  ///           actual.getCause() != cause)
  /// @see #cause()
  /// @since 3.13.0
  /// @deprecated use `cause().isSameAs(expected)` instead.
  @Deprecated
  public SELF hasCauseReference(Throwable expected) {
    throwables.assertHasCauseReference(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `Throwable` does not have a cause.
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has a cause.
  public SELF hasNoCause() {
    throwables.assertHasNoCause(info, actual);
    return myself;
  }

  /// Returns a new assertion object that uses the cause of the current Throwable as the actual Throwable under test.
  ///
  /// Examples:
  /// ```java
  /// Throwable cause = new IllegalArgumentException("wrong amount 123");
  /// Throwable exception = new Exception("boom!", cause);
  ///
  /// // typical use:
  /// assertThat(throwableWithMessage).cause()
  ///                                 .hasMessageStartingWith("wrong amount");
  /// ```
  ///
  /// @return a new assertion object
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` does not have a cause.
  /// @since 3.23.0
  public AbstractThrowableAssert<?, ?> cause() {
    throwables.assertHasCause(info, actual);
    return new ThrowableAssert<>(actual.getCause()).withAssertionState(myself);
  }

  /// Returns a new assertion object that uses the cause of the current Throwable as the actual Throwable under test.
  ///
  /// Examples:
  /// ```java
  /// Throwable cause = new IllegalArgumentException("wrong amount 123");
  /// Throwable exception = new Exception("boom!", cause);
  ///
  /// // typical use:
  /// assertThat(throwableWithMessage).getCause()
  ///                                 .hasMessageStartingWith("wrong amount");
  /// ```
  ///
  /// @return a new assertion object
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` does not have a cause.
  /// @since 3.16.0
  /// @deprecated use [#cause()] instead.
  @Deprecated
  public AbstractThrowableAssert<?, ?> getCause() {
    throwables.assertHasCause(info, actual);
    return new ThrowableAssert<>(actual.getCause()).withAssertionState(myself);
  }

  /// Returns a new assertion object that uses the root cause of the current Throwable as the actual Throwable under
  /// test.
  ///
  /// Examples:
  /// ```java
  /// Throwable rootCause = new JdbcException("invalid query");
  /// Throwable cause = new RuntimeException(rootCause);
  /// Throwable exception = new Exception("boom!", cause);
  ///
  /// // typical use:
  /// assertThat(throwableWithMessage).rootCause()
  ///                                 .hasMessageStartingWith("invalid");
  /// ```
  ///
  /// @return a new assertion object
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` does not have a root cause.
  /// @since 3.23.0
  public AbstractThrowableAssert<?, ?> rootCause() {
    throwables.assertHasRootCause(info, actual);
    return new ThrowableAssert<>(org.assertj.core.util.Throwables.getRootCause(actual)).withAssertionState(myself);
  }

  /// Returns a new assertion object that uses the root cause of the current Throwable as the actual Throwable under
  /// test.
  ///
  /// Examples:
  /// ```java
  /// Throwable rootCause = new JdbcException("invalid query");
  /// Throwable cause = new RuntimeException(rootCause);
  /// Throwable exception = new Exception("boom!", cause);
  ///
  /// // typical use:
  /// assertThat(throwableWithMessage).getRootCause()
  ///                                 .hasMessageStartingWith("invalid");
  /// ```
  ///
  /// @return a new assertion object
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` does not have a root cause.
  /// @since 3.16.0
  /// @deprecated use [#rootCause()] instead.
  @Deprecated
  public AbstractThrowableAssert<?, ?> getRootCause() {
    throwables.assertHasRootCause(info, actual);
    return new ThrowableAssert<>(org.assertj.core.util.Throwables.getRootCause(actual)).withAssertionState(myself);
  }

  /// Verifies that the message of the actual `Throwable` starts with the given description.
  ///
  /// Examples:
  /// ```java
  /// Throwable throwableWithMessage = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion will pass:
  /// assertThat(throwableWithMessage).hasMessageStartingWith("wrong amount");
  ///
  /// // assertions will fail:
  /// assertThat(throwableWithMessage).hasMessageStartingWith("right amount");
  /// ```
  ///
  /// @param description the description expected to start the actual `Throwable`'s message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not start with the given description.
  public SELF hasMessageStartingWith(String description) {
    throwables.assertHasMessageStartingWith(info, actual, description);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` starts with the given description, after being formatted using
  /// the [String#format] method.
  ///
  /// Examples:
  /// ```java
  /// Throwable throwableWithMessage = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion will pass:
  /// assertThat(throwableWithMessage).hasMessageStartingWith("%s amount", "wrong");
  ///
  /// // assertions will fail:
  /// assertThat(throwableWithMessage).hasMessageStartingWith("%s amount", "right");
  /// ```
  ///
  /// @param description the description expected to start the actual `Throwable`'s message.
  /// @param parameters argument referenced by the format specifiers in the format string
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not start with the given description.
  /// @throws java.util.IllegalFormatException if the message contains an illegal syntax according to
  ///           [String#format(String, Object...)].
  public SELF hasMessageStartingWith(String description, Object... parameters) {
    throwables.assertHasMessageStartingWith(info, actual, format(description, parameters));
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` contains the given description.
  ///
  /// Examples:
  /// ```java
  /// Throwable throwableWithMessage = new IllegalArgumentException("wrong amount 123");
  /// Throwable throwableWithoutMessage = new IllegalArgumentException();
  ///
  /// // assertion will pass:
  /// assertThat(throwableWithMessage).hasMessageContaining("123");
  ///
  /// // assertions will fail:
  /// assertThat(throwableWithoutMessage).hasMessageContaining("123");
  /// assertThat(throwableWithMessage).hasMessageContaining("234");
  /// ```
  ///
  /// @param description the description expected to be contained in the actual `Throwable`'s message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not contain the given description.
  public SELF hasMessageContaining(String description) {
    throwables.assertHasMessageContaining(info, actual, description);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` contains the given description, after being formatted using
  /// the [String#format] method.
  ///
  /// Examples:
  /// ```java
  /// Throwable throwableWithMessage = new IllegalArgumentException("wrong amount 123");
  /// Throwable throwableWithoutMessage = new IllegalArgumentException();
  ///
  /// // assertion will pass:
  /// assertThat(throwableWithMessage).hasMessageContaining("amount %d", 123);
  ///
  /// // assertions will fail:
  /// assertThat(throwableWithoutMessage).hasMessageContaining("amount %d", 123);
  /// assertThat(throwableWithMessage).hasMessageContaining("%s amount", "right");
  /// ```
  ///
  /// @param description the description expected to be contained in the actual `Throwable`'s message.
  /// @param parameters argument referenced by the format specifiers in the format string
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not contain the given description.
  /// @throws java.util.IllegalFormatException if the message contains an illegal syntax according to
  ///           [String#format(String, Object...)].
  public SELF hasMessageContaining(String description, Object... parameters) {
    throwables.assertHasMessageContaining(info, actual, format(description, parameters));
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` contains all the given values.
  ///
  /// Examples:
  /// ```java
  /// Throwable throwableWithMessage = new IllegalArgumentException("wrong amount 123");
  /// Throwable throwableWithoutMessage = new IllegalArgumentException();
  ///
  /// // assertion will pass:
  /// assertThat(throwableWithMessage).hasMessageContainingAll("amount", "123");
  ///
  /// // assertions will fail:
  /// assertThat(throwableWithoutMessage).hasMessageContainingAll("123");
  /// assertThat(throwableWithMessage).hasMessageContainingAll("234");
  /// ```
  ///
  /// @param values the Strings expected to be contained in the actual `Throwable`'s message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not contain all the given values.
  public SELF hasMessageContainingAll(CharSequence... values) {
    throwables.assertHasMessageContainingAll(info, actual, values);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` does not contain the given content or is `null`.
  ///
  /// Examples:
  /// ```java
  /// Throwable throwableWithMessage = new IllegalArgumentException("wrong amount 123");
  /// Throwable throwableWithoutMessage = new IllegalArgumentException();
  ///
  /// // assertions will pass:
  /// assertThat(throwableWithMessage).hasMessageNotContaining("234");
  /// assertThat(throwableWithoutMessage).hasMessageNotContaining("foo");
  ///
  /// // assertion will fail:
  /// assertThat(throwableWithMessage).hasMessageNotContaining("amount");
  /// ```
  ///
  /// @param content the content expected not to be contained in the actual `Throwable`'s message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` contains the given content.
  /// @since 3.12.0
  public SELF hasMessageNotContaining(String content) {
    throwables.assertHasMessageNotContaining(info, actual, content);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` does not contain any of the given values or is `null`.
  ///
  /// Examples:
  /// ```java
  /// Throwable throwableWithMessage = new IllegalArgumentException("wrong amount 123");
  /// Throwable throwableWithoutMessage = new IllegalArgumentException();
  ///
  /// // assertions will pass:
  /// assertThat(throwableWithMessage).hasMessageNotContainingAny("234");
  /// assertThat(throwableWithoutMessage).hasMessageNotContainingAny("foo");
  ///
  /// // assertion will fail:
  /// assertThat(throwableWithMessage).hasMessageNotContainingAny("foo", "amount");
  /// ```
  ///
  /// @param values the contents expected to not be contained in the actual `Throwable`'s message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` contains any of the given values.
  /// @since 3.12.0
  public SELF hasMessageNotContainingAny(CharSequence... values) {
    throwables.assertHasMessageNotContainingAny(info, actual, values);
    return myself;
  }

  /// Verifies that the stack trace of the actual `Throwable` contains the given description.
  ///
  /// Examples:
  /// ```java
  /// Throwable throwableWithMessage = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion will pass
  /// assertThat(throwableWithMessage).hasStackTraceContaining("amount 123");
  ///
  /// // assertion will fail
  /// assertThat(throwableWithMessage).hasStackTraceContaining("456");
  /// ```
  ///
  /// @param description the description expected to be contained in the actual `Throwable`'s stack trace.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the stack trace of the actual `Throwable` does not contain the given description.
  public SELF hasStackTraceContaining(String description) {
    throwables.assertHasStackTraceContaining(info, actual, description);
    return myself;
  }

  /// Verifies that the stack trace of the actual `Throwable` contains the given description, after being formatted
  /// using the [String#format] method.
  ///
  /// Examples:
  /// ```java
  /// Throwable throwableWithMessage = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds
  /// assertThat(throwableWithMessage).hasStackTraceContaining("%s", amount);
  ///
  /// // assertion fails
  /// assertThat(throwableWithMessage).hasStackTraceContaining("%d", 456);
  /// ```
  ///
  /// @param description the description expected to be contained in the actual `Throwable`'s stack trace.
  /// @param parameters argument referenced by the format specifiers in the format string
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the stack trace of the actual `Throwable` does not contain the given description.
  /// @throws java.util.IllegalFormatException if the message contains an illegal syntax according to
  ///           [String#format(String, Object...)].
  public SELF hasStackTraceContaining(String description, Object... parameters) {
    throwables.assertHasStackTraceContaining(info, actual, format(description, parameters));
    return myself;
  }

  /// Verifies that the message of the `Throwable` under test matches the given regular expression.
  ///
  /// Examples:
  /// ```java
  /// Throwable throwable = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds
  /// assertThat(throwable).hasMessageMatching("wrong amount [0-9]*");
  ///
  /// // assertion fails
  /// assertThat(throwable).hasMessageMatching("wrong amount [0-9]* euros");
  /// ```
  ///
  /// @param regex the regular expression of value expected to be matched the actual `Throwable`'s message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not match the given regular expression.
  /// @throws NullPointerException if the regex is null
  public SELF hasMessageMatching(String regex) {
    throwables.assertHasMessageMatching(info, actual, regex);
    return myself;
  }

  /// Verifies that the message of the `Throwable` under test matches the given regular expression [Pattern].
  ///
  /// Examples:
  /// ```java
  /// Throwable throwable = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds
  /// assertThat(throwable).hasMessageMatching(Pattern.compile("wrong amount [0-9]*"));
  ///
  /// // assertion fails
  /// assertThat(throwable).hasMessageMatching(Pattern.compile("wrong amount [0-9]* euros"));
  /// ```
  ///
  /// @param regex the regular expression of value expected to be matched the actual `Throwable`'s message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not match the given regular expression.
  /// @throws NullPointerException if the regex is null
  public SELF hasMessageMatching(Pattern regex) {
    throwables.assertHasMessageMatching(info, actual, regex);
    return myself;
  }

  /// Verifies that a sequence of the message of the actual `Throwable` matches with
  /// the given regular expression (see [java.util.regex.Matcher#find()]).
  /// The [Pattern] used under the hood enables the [Pattern#DOTALL] mode.
  ///
  /// Examples:
  /// ```java
  /// Throwable throwable = new IllegalArgumentException("Dear John,\n" +
  ///                                                    "it' s a wrong amount");
  /// // assertion will pass
  /// assertThat(throwable).hasMessageFindingMatch("wrong amount");
  /// assertThat(throwable).hasMessageFindingMatch("Dear John");
  /// assertThat(throwable).hasMessageFindingMatch("wrong amount$");
  ///
  /// // assertion will fail
  /// assertThat(throwable).hasMessageFindingMatch("Dear John$");
  /// ```
  ///
  /// @param regex the regular expression expected to be found in the actual `Throwable`'s message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` doesn't contain any sequence matching with the
  ///           given regular expression
  /// @throws NullPointerException if the regex is null
  /// @since 3.12.0
  public SELF hasMessageFindingMatch(String regex) {
    throwables.assertHasMessageFindingMatch(info, actual, regex);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` ends with the given description.
  ///
  /// Examples:
  /// ```java
  /// Throwable throwableWithMessage = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion will pass
  /// assertThat(throwableWithMessage).hasMessageEndingWith("123");
  ///
  /// // assertion will fail
  /// assertThat(throwableWithMessage).hasMessageEndingWith("456");
  /// ```
  ///
  /// @param description the description expected to end the actual `Throwable`'s message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not end with the given description.
  public SELF hasMessageEndingWith(String description) {
    throwables.assertHasMessageEndingWith(info, actual, description);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` ends with the given description, after being formatted using
  /// the [String#format] method.
  ///
  /// Examples:
  /// ```java
  /// Throwable throwableWithMessage = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion will pass
  /// assertThat(throwableWithMessage).hasMessageEndingWith("%s 123", "amount");
  ///
  /// // assertion will fail
  /// assertThat(throwableWithMessage).hasMessageEndingWith("amount %d", 456);
  /// ```
  ///
  /// @param description the description expected to end the actual `Throwable`'s message.
  /// @param parameters argument referenced by the format specifiers in the format string
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not end with the given description.
  /// @throws java.util.IllegalFormatException if the message contains an illegal syntax according to
  ///           [String#format(String, Object...)].
  public SELF hasMessageEndingWith(String description, Object... parameters) {
    throwables.assertHasMessageEndingWith(info, actual, format(description, parameters));
    return myself;
  }

  /// Verifies that the cause of the actual `Throwable` is an instance of the given type.
  ///
  /// Example:
  /// ```java
  /// Throwable throwable = new Throwable(new NullPointerException());
  ///
  /// // assertions will pass
  /// assertThat(throwable).hasCauseInstanceOf(NullPointerException.class);
  /// assertThat(throwable).hasCauseInstanceOf(RuntimeException.class);
  ///
  /// // assertion will fail
  /// assertThat(throwable).hasCauseInstanceOf(IllegalArgumentException.class);
  /// ```
  ///
  /// @param type the expected cause type.
  /// @return this assertion object.
  /// @throws NullPointerException if given type is `null`.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has no cause.
  /// @throws AssertionError if the cause of the actual `Throwable` is not an instance of the given type.
  public SELF hasCauseInstanceOf(Class<? extends Throwable> type) {
    throwables.assertHasCauseInstanceOf(info, actual, type);
    return myself;
  }

  /// Verifies that the cause of the actual `Throwable` is **exactly** an instance of the given type.
  ///
  /// Example:
  /// ```java
  /// Throwable throwable = new Throwable(new NullPointerException());
  ///
  /// // assertion will pass
  /// assertThat(throwable).hasCauseExactlyInstanceOf(NullPointerException.class);
  ///
  /// // assertions will fail (even if NullPointerException is a RuntimeException since we want an exact match)
  /// assertThat(throwable).hasCauseExactlyInstanceOf(RuntimeException.class);
  /// assertThat(throwable).hasCauseExactlyInstanceOf(IllegalArgumentException.class);
  /// ```
  ///
  /// @param type the expected cause type.
  /// @return this assertion object.
  /// @throws NullPointerException if given type is `null`.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has no cause.
  /// @throws AssertionError if the cause of the actual `Throwable` is not **exactly** an instance of the given
  ///           type.
  public SELF hasCauseExactlyInstanceOf(Class<? extends Throwable> type) {
    throwables.assertHasCauseExactlyInstanceOf(info, actual, type);
    return myself;
  }

  /// Verifies that the actual `Throwable` has a root cause similar to the given one, that is with the same type and
  /// message (it does not use the [equals][Throwable#equals(Object)] method for comparison).
  ///
  /// Example:
  /// ```java
  /// Throwable invalidArgException = new IllegalArgumentException("invalid arg");
  /// Throwable throwable = new Throwable(new RuntimeException(invalidArgException));
  ///
  /// // This assertion succeeds:
  /// assertThat(throwable).hasRootCause(invalidArgException);
  ///
  /// // These assertions fail:
  /// assertThat(throwable).hasRootCause(new IllegalArgumentException("bad arg"));
  /// assertThat(throwable).hasRootCause(new RuntimeException());
  /// assertThat(throwable).hasRootCause(null); // prefer hasNoCause()
  /// ```
  ///
  /// @param cause the expected root cause
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has not the given cause.
  /// @since 3.12.0
  public SELF hasRootCause(Throwable cause) {
    throwables.assertHasRootCause(info, actual, cause);
    return myself;
  }

  /// Verifies that the root cause of the actual `Throwable` is an instance of the given type.
  ///
  /// Example:
  /// ```java
  /// Throwable throwable = new Throwable(new IllegalStateException(new NullPointerException()));
  ///
  /// // assertions will pass
  /// assertThat(throwable).hasRootCauseInstanceOf(NullPointerException.class);
  /// assertThat(throwable).hasRootCauseInstanceOf(RuntimeException.class);
  ///
  /// // assertion will fail
  /// assertThat(throwable).hasRootCauseInstanceOf(IllegalStateException.class);
  /// ```
  ///
  /// @param type the expected cause type.
  /// @return this assertion object.
  /// @throws NullPointerException if given type is `null`.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has no cause.
  /// @throws AssertionError if the cause of the actual `Throwable` is not an instance of the given type.
  public SELF hasRootCauseInstanceOf(Class<? extends Throwable> type) {
    throwables.assertHasRootCauseInstanceOf(info, actual, type);
    return myself;
  }

  /// Verifies that the root cause of the actual `Throwable` is **exactly** an instance of the given type.
  ///
  /// Example:
  /// ```java
  /// Throwable throwable = new Throwable(new IllegalStateException(new NullPointerException()));
  ///
  /// // assertion will pass
  /// assertThat(throwable).hasRootCauseExactlyInstanceOf(NullPointerException.class);
  ///
  /// // assertions will fail (even if NullPointerException is a RuntimeException since we want an exact match)
  /// assertThat(throwable).hasRootCauseExactlyInstanceOf(RuntimeException.class);
  /// assertThat(throwable).hasRootCauseExactlyInstanceOf(IllegalStateException.class);
  /// ```
  ///
  /// @param type the expected cause type.
  /// @return this assertion object.
  /// @throws NullPointerException if given type is `null`.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has no cause.
  /// @throws AssertionError if the root cause of the actual `Throwable` is not **exactly** an instance of the
  ///           given type.
  public SELF hasRootCauseExactlyInstanceOf(Class<? extends Throwable> type) {
    throwables.assertHasRootCauseExactlyInstanceOf(info, actual, type);
    return myself;
  }

  /// Verifies that the message of the root cause of the actual `Throwable` is equal to the given one.
  ///
  /// Example:
  /// ```java
  /// Throwable throwable = new Throwable(new IllegalStateException(new NullPointerException("object")));
  ///
  /// // assertion will pass
  /// assertThat(throwable).hasRootCauseMessage("object");
  ///
  /// // assertions will fail
  /// assertThat((Throwable) null).hasRootCauseMessage("object");
  /// assertThat(throwable).hasRootCauseMessage("another object");
  /// assertThat(new Throwable()).hasRootCauseMessage("object");
  /// assertThat(new Throwable(new NullPointerException())).hasRootCauseMessage("object");
  /// ```
  ///
  /// @param message the expected root cause message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the root cause of the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the root cause of the actual `Throwable` is not equal to
  ///           the given one.
  /// @since 3.14.0
  public SELF hasRootCauseMessage(String message) {
    throwables.assertHasRootCauseMessage(info, actual, message);
    return myself;
  }

  /// Verifies that the message of the root cause of the actual `Throwable` is equal to the given one, after
  /// being formatted using [String#format(String, Object...)] method.
  ///
  /// Example:
  /// ```java
  /// Throwable throwable = new Throwable(new IllegalStateException(new NullPointerException("expected message")));
  ///
  /// // assertion will pass
  /// assertThat(throwable).hasRootCauseMessage("%s %s", "expected", "message");
  ///
  /// // assertions will fail
  /// assertThat((Throwable) null).hasRootCauseMessage("%s %s", "expected", "message");
  /// assertThat(throwable).hasRootCauseMessage("%s", "message");
  /// assertThat(new Throwable()).hasRootCauseMessage("%s %s", "expected", "message");
  /// assertThat(new Throwable(new NullPointerException())).hasRootCauseMessage("%s %s", "expected", "message");
  /// ```
  ///
  /// @param message the expected root cause message.
  /// @param parameters argument referenced by the format specifiers in the format string.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the root cause of the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the root cause of the actual `Throwable` is not equal to the given one.
  /// @throws java.util.IllegalFormatException if the message contains an illegal syntax according to
  ///           [String#format(String, Object...)].
  /// @since 3.14.0
  public SELF hasRootCauseMessage(String message, Object... parameters) {
    return hasRootCauseMessage(format(message, parameters));
  }

  /// Verifies that the actual `Throwable` has no suppressed exceptions.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat(new Throwable()).hasNoSuppressedExceptions();
  ///
  /// // assertion will fail
  /// Throwable throwableWithSuppressedException = new Throwable();
  /// throwableWithSuppressedException.addSuppressed(new IllegalArgumentException());
  /// assertThat(throwableWithSuppressedException).hasNoSuppressedExceptions();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws NullPointerException if given type is `null`.
  /// @throws AssertionError if the actual `Throwable` has any suppressed exceptions.
  /// @since 2.6.0 / 3.6.0
  public SELF hasNoSuppressedExceptions() {
    throwables.assertHasNoSuppressedExceptions(info, actual);
    return myself;
  }

  /// Verifies that the actual `Throwable` has a suppressed exception similar to the given one, that is with the same
  /// type and message (it does not use the [equals][Throwable#equals(Object)] method for comparison).
  ///
  /// Example:
  /// ```java
  /// Throwable throwable = new Throwable();
  /// Throwable invalidArgException = new IllegalArgumentException("invalid argument");
  /// throwable.addSuppressed(invalidArgException);
  ///
  /// // These assertions succeed:
  /// assertThat(throwable).hasSuppressedException(invalidArgException);
  /// assertThat(throwable).hasSuppressedException(new IllegalArgumentException("invalid argument"));
  ///
  /// // These assertions fail:
  /// assertThat(throwable).hasSuppressedException(new IllegalArgumentException("invalid parameter"));
  /// assertThat(throwable).hasSuppressedException(new NullPointerException());
  /// ```
  ///
  /// @param suppressedException the expected suppressed exception
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` does not have the given suppressed exception.
  /// @since 2.6.0 / 3.6.0
  public SELF hasSuppressedException(Throwable suppressedException) {
    throwables.assertHasSuppressedException(info, actual, suppressedException);
    return myself;
  }

  /// Returns a new assertion object with the current [Throwable] suppressed exceptions as the object under test.
  ///
  /// As suppressed exceptions are contained in a `Throwable[]` instance,
  /// [array assertions][AbstractObjectArrayAssert] can be chained after this invocation.
  ///
  /// You can navigate back to the current `Throwable` with
  /// [returnToThrowable()][SuppressedExceptionsAssert#returnToThrowable()].
  ///
  /// Examples:
  /// ```java
  /// Throwable throwable = new Throwable("boom!");
  /// Throwable invalidArgException = new IllegalArgumentException("invalid argument");
  /// Throwable ioException = new IOException("IO error");
  /// throwable.addSuppressed(invalidArgException);
  /// throwable.addSuppressed(ioException);
  ///
  /// // these assertions succeed:
  /// assertThat(throwable).suppressedExceptions()
  ///                      .containsOnly(invalidArgException, ioException)
  ///                      .returnToThrowable()
  ///                      .hasMessage("boom!");
  ///
  /// // this assertion fails:
  /// assertThat(throwable).suppressedExceptions()
  ///                      .isEmpty();
  /// ```
  ///
  /// @return a new assertion object
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @since 3.28.0
  public SuppressedExceptionsAssert<SELF, ACTUAL> suppressedExceptions() {
    isNotNull();
    return SuppressedExceptionsAssert.from(myself)
                                     .describedAs("checking suppressed exceptions");
  }

  /// Verifies that the [org.assertj.core.api.ThrowableAssert.ThrowingCallable] didn't raise a throwable.
  ///
  /// Example :
  /// ```java
  /// assertThatCode(() -> foo.bar()).doesNotThrowAnyException();
  /// ```
  ///
  /// @throws AssertionError if the actual statement raised a `Throwable`.
  /// @since 3.7.0
  public void doesNotThrowAnyException() {
    if (actual != null) throw Failures.instance().failure(info, shouldNotHaveThrown(actual));
  }

  /// Verifies that the [org.assertj.core.api.ThrowableAssert.ThrowingCallable] didn't raise a throwable
  /// except matching the provided type(s).
  ///
  /// Example:
  /// ```java
  /// void foo() {
  ///   throw new IllegalArgumentException();
  /// }
  ///
  /// void bar() {
  /// }
  ///
  /// // assertions succeed:
  /// assertThatCode(() -> foo()).doesNotThrowAnyExceptionExcept(IllegalArgumentException.class);
  /// assertThatCode(() -> foo()).doesNotThrowAnyExceptionExcept(RuntimeException.class);
  /// assertThatCode(() -> foo()).doesNotThrowAnyExceptionExcept(IllegalArgumentException.class, IllegalStateException.class);
  /// assertThatCode(() -> bar()).doesNotThrowAnyExceptionExcept();
  ///
  /// // assertions fails:
  /// assertThatCode(() -> foo()).doesNotThrowAnyExceptionExcept();
  /// assertThatCode(() -> foo()).doesNotThrowAnyExceptionExcept(NumberFormatException.class);
  /// assertThatCode(() -> foo()).doesNotThrowAnyExceptionExcept(NumberFormatException.class, IOException.class);
  /// ```
  ///
  /// @param ignoredExceptionTypes types allowed to be thrown.
  /// @throws AssertionError if the actual statement raised a `Throwable` with type other than provided one(s).
  /// @since 3.26.0
  @SafeVarargs
  public final void doesNotThrowAnyExceptionExcept(Class<? extends Throwable>... ignoredExceptionTypes) {
    if (isNotAnInstanceOfAny(ignoredExceptionTypes))
      throwAssertionError(shouldNotHaveThrownExcept(actual, ignoredExceptionTypes));
  }

  private boolean isNotAnInstanceOfAny(Class<? extends Throwable>[] exceptionTypes) {
    if (actual == null) return false;
    return Arrays.stream(exceptionTypes).noneMatch(ex -> ex.isAssignableFrom(actual.getClass()));
  }

  /// A shortcut for `extracting(Throwable::getMessage, as(InstanceOfAssertFactories.STRING))` which allows
  /// to extract a throwable's message and then execute assertions on it.
  ///
  /// Note that once you have navigated to the throwable's message you can't navigate back to the throwable.
  ///
  /// Example :
  /// ```java
  /// Throwable throwable = new Throwable("boom!");
  ///
  /// // assertions succeed:
  /// assertThat(throwable).message().startsWith("boo")
  ///                      .endsWith("!");
  ///
  /// // assertion fails:
  /// assertThat(throwable).message().isEmpty();
  /// ```
  ///
  /// @return the created [StringAssert] on the throwable message.
  /// @since 3.22.0
  public AbstractStringAssert<?> message() {
    objects.assertNotNull(info, actual);
    return new StringAssert(actual.getMessage());
  }

}
