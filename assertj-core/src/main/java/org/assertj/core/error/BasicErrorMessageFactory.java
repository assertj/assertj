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

import static java.util.Objects.deepEquals;
import static org.assertj.core.configuration.ConfigurationProvider.CONFIGURATION_PROVIDER;
import static org.assertj.core.util.Objects.HASH_CODE_PRIME;
import static org.assertj.core.util.Objects.hashCodeFor;
import static org.assertj.core.util.Strings.quote;
import static org.assertj.core.util.Throwables.getStackTrace;

import java.util.Arrays;

import org.assertj.core.description.Description;
import org.assertj.core.presentation.Representation;

/**
 * A factory of error messages typically shown when an assertion fails.
 *
 * @author Alex Ruiz
 */
public class BasicErrorMessageFactory implements ErrorMessageFactory {

  /** The error message format. */
  protected final String format;
  /** The error message arguments. */
  protected final Object[] arguments;

  /**
   * Creates a new <code>{@link BasicErrorMessageFactory}</code>.
   *
   * @param format the format string.
   * @param arguments arguments referenced by the format specifiers in the format string.
   */
  public BasicErrorMessageFactory(String format, Object... arguments) {
    this.format = format;
    this.arguments = arguments;
  }

  /** {@inheritDoc} */
  @Override
  public String create(Description description, Representation representation) {
    return MessageFormatter.instance().format(description, representation, format, arguments);
  }

  /// Wraps the given string so that it is included as is in the error message: it is neither quoted nor interpreted as a
  /// format string.
  ///
  /// Use it to pass already rendered text (stack traces, descriptions, ...) as a `%s` argument instead of concatenating it
  /// to the format string, where any `%` it contains would be interpreted as a format specifier.
  ///
  /// @param string the string to include as is, `null` is included as `"null"` without quotes.
  /// @return the wrapped string.
  protected static CharSequence unquotedString(String string) {
    return new UnquotedString(String.valueOf(string));
  }

  /// Returns the stack trace of the given throwable, to pass as a `%s` argument of the error message.
  ///
  /// The stack trace is included as is in the error message, see [#unquotedString(String)].
  ///
  /// @param throwable the throwable to get the stack trace of.
  /// @return the stack trace to include in the error message.
  protected static CharSequence stackTraceOf(Throwable throwable) {
    return unquotedString(getStackTrace(throwable));
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null)
      return false;
    if (getClass() != obj.getClass())
      return false;
    BasicErrorMessageFactory other = (BasicErrorMessageFactory) obj;
    if (!deepEquals(format, other.format))
      return false;
    // because it does not manage array recursively, don't use : Arrays.equals(arguments, other.arguments);
    // example if arguments[1] and other.arguments[1] are logically same arrays but not same object, it will return
    // false
    return deepEquals(arguments, other.arguments);
  }

  @Override
  public int hashCode() {
    int result = 1;
    result = HASH_CODE_PRIME * result + hashCodeFor(format);
    result = HASH_CODE_PRIME * result + Arrays.hashCode(arguments);
    return result;
  }

  @Override
  public String toString() {
    return "%s[format=%s, arguments=%s]".formatted(getClass().getSimpleName(), quote(format),
                                                   CONFIGURATION_PROVIDER.representation().toStringOf(arguments));
  }

}
