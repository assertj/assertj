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

import static java.util.Objects.requireNonNull;
import static org.assertj.core.presentation.StandardRepresentation.STANDARD_REPRESENTATION;
import static org.assertj.core.util.Strings.formatIfArgs;

import org.assertj.core.api.comparisonstrategy.AbstractComparisonStrategy;
import org.assertj.core.description.Description;
import org.assertj.core.presentation.CompositeRepresentation;
import org.assertj.core.presentation.Representation;
import org.assertj.core.presentation.StandardRepresentation;

/**
 * Formats the messages to be included in assertion errors.
 * 
 * @author Alex Ruiz
 */
public class MessageFormatter {
  private static final MessageFormatter INSTANCE = new MessageFormatter();

  /**
   * Returns the shared message formatter.
   *
   * @return the shared formatter
   */
  public static MessageFormatter instance() {
    return INSTANCE;
  }

  private DescriptionFormatter descriptionFormatter = DescriptionFormatter.instance();

  private MessageFormatter() {}

  /// Interprets a printf-style format `String` for failed assertion messages. It is similar to
  /// [String#format(String, Object...)], except for:
  /// 1. the value of the given [Description] is prepended to the formatted message
  /// 2. each of the arguments in the given array is converted to a `String` by invoking
  ///    [Representation#toStringOf(Object)], except unquoted strings which are only converted by
  ///    [StandardRepresentation] and its subclasses.
  ///
  /// Arguments are never interpreted as format strings, thus text only known at runtime must be passed as an argument and not
  /// be part of the format string.
  ///
  /// @param description the description of the failed assertion, may be `null`.
  /// @param representation the Representation used
  /// @param format the format string.
  /// @param args arguments referenced by the format specifiers in the format string.
  /// @return A formatted `String`.
  /// @throws NullPointerException if the format string is `null`.
  public String format(Description description, Representation representation, String format, Object... args) {
    requireNonNull(format);
    requireNonNull(args);
    return descriptionFormatter.format(description) + formatIfArgs(format, format(representation, args));
  }

  private Object[] format(Representation representation, Object[] args) {
    int argCount = args.length;
    String[] formatted = new String[argCount];
    for (int i = 0; i < argCount; i++) {
      formatted[i] = asText(representation, args[i]);
    }
    return formatted;
  }

  private static Representation standardRepresentationOf(Representation representation) {
    if (representation instanceof StandardRepresentation) return representation;
    if (representation instanceof CompositeRepresentation composite) {
      for (Representation candidate : composite.getAllRepresentationsOrderedByPriority()) {
        if (candidate instanceof StandardRepresentation) return candidate;
      }
    }
    return STANDARD_REPRESENTATION;
  }

  private String asText(Representation representation, Object o) {
    if (o instanceof AbstractComparisonStrategy strategy) {
      return strategy.asText(representation);
    }
    if (o instanceof UnquotedString unquotedString) {
      // not all representations know how to deal with unquoted strings, the standard ones do (possibly in a custom way)
      String text = standardRepresentationOf(representation).toStringOf(unquotedString);
      return text == null ? unquotedString.string() : text;
    }
    if (o instanceof IndentWrapper indentWrapper) {
      String text = representation.toStringOf(indentWrapper.value());
      return IndentWrapper.indentAllLines(text);
    }
    return representation.toStringOf(o);
  }
}
