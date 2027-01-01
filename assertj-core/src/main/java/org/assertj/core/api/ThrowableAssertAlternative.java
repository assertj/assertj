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

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.description.Description;

/// Assertion methods for [Throwable] similar to [ThrowableAssert] but with assertions methods named
/// differently to make testing code fluent (e.g.: `withMessage` instead of `hasMessage`).
/// ```java
/// assertThatExceptionOfType(IOException.class).isThrownBy(() -> { throw new IOException("boom! tcha!"); });
///           .withMessage("boom! %s", "tcha!");
/// ```
/// This class is linked with the [ThrowableTypeAssert] and allow to check that an exception
/// type is thrown by a lambda.
public class ThrowableAssertAlternative<ACTUAL extends Throwable>
    extends AbstractObjectAssert<ThrowableAssertAlternative<ACTUAL>, ACTUAL> {

  private final ThrowableAssert<ACTUAL> delegate;

  public ThrowableAssertAlternative(final ACTUAL actual) {
    super(actual, ThrowableAssertAlternative.class);
    delegate = new ThrowableAssert<>(actual);
  }

  protected ThrowableAssert<ACTUAL> getDelegate() {
    return delegate;
  }

  @Override
  public ThrowableAssertAlternative<ACTUAL> as(Description description) {
    return super.as(description);
  }

  /// Verifies that the message of the actual `Throwable` is equal to the given one.
  ///
  /// Examples:
  /// ```java
  /// Throwable illegalArgumentException = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessage("wrong amount 123");
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessage("wrong amount 123 euros");
  /// ```
  ///
  /// @param message the expected message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` is not equal to the given one.
  /// @see AbstractThrowableAssert#hasMessage(String)
  public ThrowableAssertAlternative<ACTUAL> withMessage(String message) {
    getDelegate().hasMessage(message);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` is equal to the given one built using
  /// [String#format(String, Object...)] syntax.
  ///
  /// Examples:
  /// ```java
  /// Throwable illegalArgumentException = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {throw illegalArgumentException;})
  ///           .withMessage("wrong amount %s, "123");
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {throw illegalArgumentException;})
  ///           .withMessage("wrong amount 123 euros");
  /// ```
  ///
  /// @param message a format string representing the expected message
  /// @param parameters argument referenced by the format specifiers in the format string
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` is not equal to the given one.
  /// @see AbstractThrowableAssert#hasMessage(String)
  public ThrowableAssertAlternative<ACTUAL> withMessage(String message, Object... parameters) {
    getDelegate().hasMessage(message, parameters);
    return myself;
  }

  /// Verifies that the actual `Throwable` has a cause similar to the given one, that is with same type and message
  /// (it does not use [equals][Throwable#equals(Object)] method for comparison).
  ///
  /// Example:
  /// ```java
  /// Throwable illegalArgumentException = new IllegalArgumentException("invalid arg");
  /// Throwable wrappingException = new Throwable(illegalArgumentException);
  ///
  /// // This assertion succeeds:
  ///
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw wrappingException;
  /// }).withCause(illegalArgumentException);
  ///
  /// // These assertions fail:
  ///
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw wrappingException;
  /// }).withCause(new IllegalArgumentException("bad arg"));
  ///
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw wrappingException;
  /// }).withCause(new NullPointerException());
  ///
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw wrappingException;
  /// }).withCause(null);
  /// ```
  ///
  /// @param cause the expected cause.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has not the given cause.
  /// @see AbstractThrowableAssert#hasCause(Throwable)
  public ThrowableAssertAlternative<ACTUAL> withCause(Throwable cause) {
    getDelegate().hasCause(cause);
    return myself;
  }

  /// Verifies that the actual `Throwable` does not have a cause.
  ///
  /// Example:
  /// ```java
  /// IllegalArgumentException exception = new IllegalArgumentException();
  ///
  /// // This assertion succeeds:
  /// assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> {
  ///   throw exception;
  /// }).withNoCause();
  ///
  /// // These assertion fails:
  /// Throwable illegalArgumentException = new Throwable(exception);
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withNoCause();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has a cause.
  /// @see AbstractThrowableAssert#hasNoCause()
  public ThrowableAssertAlternative<ACTUAL> withNoCause() {
    getDelegate().hasNoCause();
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` starts with the given description.
  ///
  /// Examples:
  /// ```java
  /// Throwable illegalArgumentException = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageStartingWith("wrong amount");
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageStartingWith("right amount");
  /// ```
  ///
  /// @param description the description expected to start the actual `Throwable`'s message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not start with the given description.
  /// @see AbstractThrowableAssert#hasMessageStartingWith(String)
  public ThrowableAssertAlternative<ACTUAL> withMessageStartingWith(String description) {
    getDelegate().hasMessageStartingWith(description);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` starts with the given description, after being formatted using
  /// the [String#format] method.
  ///
  /// Examples:
  /// ```java
  /// Throwable illegalArgumentException = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageStartingWith("%s amount", "wrong");
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageStartingWith("%s amount", "right");
  /// ```
  ///
  /// @param description the description expected to start the actual `Throwable`'s message.
  /// @param parameters argument referenced by the format specifiers in the format string
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not start with the given description.
  /// @throws java.util.IllegalFormatException if the message contains an illegal syntax according to
  ///           [String#format(String, Object...)].
  /// @see AbstractThrowableAssert#hasMessageStartingWith(String, Object...)
  public ThrowableAssertAlternative<ACTUAL> withMessageStartingWith(String description, Object... parameters) {
    getDelegate().hasMessageStartingWith(description, parameters);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` contains the given description.
  ///
  /// Examples:
  /// ```java
  /// Throwable illegalArgumentException = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageContaining("amount");
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageContaining("456");
  /// ```
  ///
  /// @param description the description expected to be contained in the actual `Throwable`'s message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not contain the given description.
  /// @see AbstractThrowableAssert#hasMessageContaining(String)
  public ThrowableAssertAlternative<ACTUAL> withMessageContaining(String description) {
    getDelegate().hasMessageContaining(description);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` contains the given description, after being formatted using
  /// the [String#format] method.
  ///
  /// Examples:
  /// ```java
  /// Throwable illegalArgumentException = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageContaining("%s", amount);
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageContaining("%d", 456);
  /// ```
  ///
  /// @param description the description expected to be contained in the actual `Throwable`'s message.
  /// @param parameters argument referenced by the format specifiers in the format string
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not contain the given description.
  /// @throws java.util.IllegalFormatException if the message contains an illegal syntax according to
  ///           [String#format(String, Object...)].
  /// @see AbstractThrowableAssert#hasMessageContaining(String, Object...)
  public ThrowableAssertAlternative<ACTUAL> withMessageContaining(String description, Object... parameters) {
    getDelegate().hasMessageContaining(description, parameters);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` contains all the given values.
  ///
  /// Examples:
  /// ```java
  /// Throwable illegalArgumentException = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageContainingAll("amount", "123");
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageContainingAll("456");
  /// ```
  ///
  /// @param values the Strings expected to be contained in the actual `Throwable`'s message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not contain all the given values.
  /// @see AbstractThrowableAssert#hasMessageContainingAll(CharSequence...)
  public ThrowableAssertAlternative<ACTUAL> withMessageContainingAll(CharSequence... values) {
    getDelegate().hasMessageContainingAll(values);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` does not contain the given content or is null.
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass
  /// assertThatExceptionOfType(Exception.class).isThrownBy(codeThrowing(new Exception("boom")))
  ///                                           .withMessageNotContaining("bam");
  ///
  /// assertThatExceptionOfType(Exception.class).isThrownBy(codeThrowing(new Exception()))
  ///                                           .withMessageNotContaining("bam");
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Exception.class).isThrownBy(codeThrowing(new Exception("boom")))
  ///                                           .withMessageNotContaining("boom");
  /// ```
  ///
  /// @param content the content expected to not be contained in the actual `Throwable`'s message.
  /// @return this assertion object
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` contains the given content.
  /// @see AbstractThrowableAssert#hasMessageNotContaining(String)
  public ThrowableAssertAlternative<ACTUAL> withMessageNotContaining(String content) {
    getDelegate().hasMessageNotContaining(content);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` does not contain any of the given values or is `null`.
  ///
  /// Examples:
  /// ```java
  /// // assertions will pass
  /// assertThatExceptionOfType(Exception.class).isThrownBy(codeThrowing(new Exception("boom")))
  ///                                           .withMessageNotContainingAny("bam");
  ///
  /// assertThatExceptionOfType(Exception.class).isThrownBy(codeThrowing(new Exception()))
  ///                                           .withMessageNotContainingAny("bam");
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Exception.class).isThrownBy(codeThrowing(new Exception("boom")))
  ///                                           .withMessageNotContainingAny("bam", "boom");
  /// ```
  ///
  /// @param values the contents expected to not be contained in the actual `Throwable`'s message.
  /// @return this assertion object
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` contains any of the given values.
  /// @see AbstractThrowableAssert#hasMessageNotContainingAny(CharSequence...)
  public ThrowableAssertAlternative<ACTUAL> withMessageNotContainingAny(CharSequence... values) {
    getDelegate().hasMessageNotContainingAny(values);
    return myself;
  }

  /// Verifies that the stack trace of the actual `Throwable` contains with the given description.
  ///
  /// Examples:
  /// ```java
  /// Throwable illegalArgumentException = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withStackTraceContaining("amount");
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withStackTraceContaining("456");
  /// ```
  ///
  /// @param description the description expected to be contained in the actual `Throwable`'s stack trace.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the stack trace of the actual `Throwable` does not contain the given description.
  /// @see AbstractThrowableAssert#hasStackTraceContaining(String)
  public ThrowableAssertAlternative<ACTUAL> withStackTraceContaining(String description) {
    getDelegate().hasStackTraceContaining(description);
    return myself;
  }

  /// Verifies that the stack trace of the actual `Throwable` contains with the given description, after being formatted
  /// using the [String#format] method.
  ///
  /// Examples:
  /// ```java
  /// Throwable illegalArgumentException = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withStackTraceContaining("%s", amount);
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withStackTraceContaining("%d", 456);
  /// ```
  ///
  /// @param description the description expected to be contained in the actual `Throwable`'s stack trace.
  /// @param parameters argument referenced by the format specifiers in the format string
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the stack trace of the actual `Throwable` does not contain the given description.
  /// @throws java.util.IllegalFormatException if the message contains an illegal syntax according to
  ///           [String#format(String, Object...)].
  /// @see AbstractThrowableAssert#hasStackTraceContaining(String, Object...)
  public ThrowableAssertAlternative<ACTUAL> withStackTraceContaining(String description, Object... parameters) {
    getDelegate().hasStackTraceContaining(description, parameters);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` matches with the given regular expression.
  ///
  /// Examples:
  /// ```java
  /// Throwable illegalArgumentException = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageMatching("wrong amount [0-9]*");
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageMatching("wrong amount [0-9]* euros");
  /// ```
  ///
  /// @param regex the regular expression of value expected to be matched the actual `Throwable`'s message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not match the given regular expression.
  /// @throws NullPointerException if the regex is null
  /// @see AbstractThrowableAssert#hasMessageMatching(String)
  public ThrowableAssertAlternative<ACTUAL> withMessageMatching(String regex) {
    getDelegate().hasMessageMatching(regex);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` ends with the given description.
  ///
  /// Examples:
  /// ```java
  /// Throwable illegalArgumentException = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageEndingWith("123");
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageEndingWith("456");
  /// ```
  ///
  /// @param description the description expected to end the actual `Throwable`'s message.
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not end with the given description.
  /// @see AbstractThrowableAssert#hasMessageEndingWith(String)
  public ThrowableAssertAlternative<ACTUAL> withMessageEndingWith(String description) {
    getDelegate().hasMessageEndingWith(description);
    return myself;
  }

  /// Verifies that the message of the actual `Throwable` ends with the given description, after being formatted using
  /// the [String#format] method.
  ///
  /// Examples:
  /// ```java
  /// Throwable illegalArgumentException = new IllegalArgumentException("wrong amount 123");
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageEndingWith("%d", 123);
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw illegalArgumentException;
  /// }).withMessageEndingWith("%d", 456);
  /// ```
  ///
  /// @param description the description expected to end the actual `Throwable`'s message.
  /// @param parameters argument referenced by the format specifiers in the format string
  /// @return this assertion object.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the message of the actual `Throwable` does not end with the given description.
  /// @throws java.util.IllegalFormatException if the message contains an illegal syntax according to
  ///           [String#format(String, Object...)].
  /// @see AbstractThrowableAssert#hasMessageEndingWith(String, Object...)
  public ThrowableAssertAlternative<ACTUAL> withMessageEndingWith(String description, Object... parameters) {
    getDelegate().hasMessageEndingWith(description, parameters);
    return myself;
  }

  /// Verifies that the cause of the actual `Throwable` is an instance of the given type.
  ///
  /// Example:
  /// ```java
  /// Throwable throwable = new Throwable(new NullPointerException());
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw throwable;
  /// }).withCauseInstanceOf(NullPointerException.class);
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw throwable;
  /// }).withCauseInstanceOf(RuntimeException.class);
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw throwable;
  /// }).withCauseInstanceOf(IllegalArgumentException.class);
  /// ```
  ///
  /// @param type the expected cause type.
  /// @return this assertion object.
  /// @throws NullPointerException if given type is `null`.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has no cause.
  /// @throws AssertionError if the cause of the actual `Throwable` is not an instance of the given type.
  /// @see AbstractThrowableAssert#hasCauseInstanceOf(Class)
  public ThrowableAssertAlternative<ACTUAL> withCauseInstanceOf(Class<? extends Throwable> type) {
    getDelegate().hasCauseInstanceOf(type);
    return myself;
  }

  /// Verifies that the cause of the actual `Throwable` is **exactly** an instance of the given type.
  ///
  /// Example:
  /// ```java
  /// Throwable throwable = new Throwable(new NullPointerException());
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw throwable;
  /// }).withCauseExactlyInstanceOf(NullPointerException.class);
  ///
  /// // assertions will fail (even if NullPointerException is a RuntimeException since we want an exact match)
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw throwable;
  /// }).withCauseExactlyInstanceOf(RuntimeException.class);
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw throwable;
  /// }).withCauseExactlyInstanceOf(IllegalArgumentException.class);
  /// ```
  ///
  /// @param type the expected cause type.
  /// @return this assertion object.
  /// @throws NullPointerException if given type is `null`.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has no cause.
  /// @throws AssertionError if the cause of the actual `Throwable` is not **exactly** an instance of the given
  ///           type.
  /// @see AbstractThrowableAssert#hasCauseExactlyInstanceOf(Class)
  public ThrowableAssertAlternative<ACTUAL> withCauseExactlyInstanceOf(Class<? extends Throwable> type) {
    getDelegate().hasCauseExactlyInstanceOf(type);
    return myself;
  }

  /// Verifies that the root cause of the actual `Throwable` is an instance of the given type.
  ///
  /// Example:
  /// ```java
  /// Throwable throwable = new Throwable(new IllegalStateException(new NullPointerException()));
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw throwable;
  /// }).withRootCauseInstanceOf(NullPointerException.class);
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw throwable;
  /// }).withRootCauseInstanceOf(RuntimeException.class);
  ///
  /// // assertion fails:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw throwable;
  /// }).withRootCauseInstanceOf(IllegalStateException.class);
  /// ```
  ///
  /// @param type the expected cause type.
  /// @return this assertion object.
  /// @throws NullPointerException if given type is `null`.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has no cause.
  /// @throws AssertionError if the cause of the actual `Throwable` is not an instance of the given type.
  /// @see AbstractThrowableAssert#hasRootCauseInstanceOf(Class)
  public ThrowableAssertAlternative<ACTUAL> withRootCauseInstanceOf(Class<? extends Throwable> type) {
    getDelegate().hasRootCauseInstanceOf(type);
    return myself;
  }

  /// Verifies that the root cause of the actual `Throwable` is **exactly** an instance of the given type.
  ///
  /// Example:
  /// ```java
  /// Throwable throwable = new Throwable(new IllegalStateException(new NullPointerException()));
  ///
  /// // assertion succeeds:
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw throwable;
  /// }).withRootCauseExactlyInstanceOf(NullPointerException.class);
  ///
  /// // assertion fails (even if NullPointerException is a RuntimeException since we want an exact match)
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw throwable;
  /// }).withRootCauseExactlyInstanceOf(RuntimeException.class);
  /// assertThatExceptionOfType(Throwable.class).isThrownBy(() -> {
  ///   throw throwable;
  /// }).withRootCauseExactlyInstanceOf(IllegalStateException.class);
  /// ```
  ///
  /// @param type the expected cause type.
  /// @return this assertion object.
  /// @throws NullPointerException if given type is `null`.
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has no cause.
  /// @throws AssertionError if the root cause of the actual `Throwable` is not **exactly** an instance of the
  ///           given type.
  /// @see AbstractThrowableAssert#hasRootCauseExactlyInstanceOf(Class)
  public ThrowableAssertAlternative<ACTUAL> withRootCauseExactlyInstanceOf(Class<? extends Throwable> type) {
    getDelegate().hasRootCauseExactlyInstanceOf(type);
    return myself;
  }

  /// {@inheritDoc}
  @Override
  @CheckReturnValue
  public ThrowableAssertAlternative<ACTUAL> describedAs(String description, Object... args) {
    getDelegate().describedAs(description, args);
    return super.describedAs(description, args);
  }

  /// {@inheritDoc}
  @Override
  @CheckReturnValue
  public ThrowableAssertAlternative<ACTUAL> describedAs(Description description) {
    getDelegate().describedAs(description);
    return super.describedAs(description);
  }

  /// Checks if the actual [Throwable] has a cause and returns a new assertion object where the
  /// cause becomes the actual Throwable in order to further assert properties of the cause [Throwable]
  ///
  /// @return a new assertion object with the cause of the current actual becoming the new actual
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has no cause.
  /// @since 3.16.0
  public ThrowableAssertAlternative<?> havingCause() {
    AbstractThrowableAssert<?, ?> causeAssert = getDelegate().cause();
    return new ThrowableAssertAlternative<>(causeAssert.actual);
  }

  /// Checks if the actual [Throwable] has a root cause and returns a new assertion object where the
  /// root cause becomes the actual Throwable in order to further assert properties of the cause [Throwable]
  ///
  /// @return a new assertion object with the root cause of the current actual becoming the new actual
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @throws AssertionError if the actual `Throwable` has no root cause.
  /// @since 3.16.0
  public ThrowableAssertAlternative<?> havingRootCause() {
    AbstractThrowableAssert<?, ?> rootCauseAssert = getDelegate().rootCause();
    return new ThrowableAssertAlternative<>(rootCauseAssert.actual);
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
  /// Exception exception = new Exception("boom!");
  /// Exception illegalArgumentException = new IllegalArgumentException("invalid argument");
  /// Exception ioException = new IOException("IO error");
  /// exception.addSuppressed(illegalArgumentException);
  /// exception.addSuppressed(ioException);
  ///
  /// // these assertions succeed:
  /// assertThatException().isThrownBy(() -> {
  ///   throw exception;
  /// }).withSuppressedExceptionsThat()
  ///                      .containsOnly(illegalArgumentException, ioException)
  ///                      .returnToThrowable()
  ///                      .hasMessage("boom!");
  ///
  /// // this assertion fails:
  /// assertThatException().isThrownBy(() -> {
  ///   throw exception;
  /// }).withSuppressedExceptionsThat()
  ///                      .isEmpty();
  /// ```
  ///
  /// @return a new assertion object
  /// @throws AssertionError if the actual `Throwable` is `null`.
  /// @since 3.28.0
  public SuppressedExceptionsAssert<ThrowableAssert<ACTUAL>, ACTUAL> withSuppressedExceptionsThat() {
    return getDelegate().suppressedExceptions();
  }

}
