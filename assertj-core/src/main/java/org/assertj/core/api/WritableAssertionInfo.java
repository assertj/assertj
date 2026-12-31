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

import static java.util.Objects.requireNonNull;
import static org.assertj.core.configuration.ConfigurationProvider.CONFIGURATION_PROVIDER;
import static org.assertj.core.util.Preconditions.checkState;
import static org.assertj.core.util.Strings.formatIfArgs;
import static org.assertj.core.util.Strings.isNullOrEmpty;
import static org.assertj.core.util.Strings.quote;

import java.util.function.Supplier;

import org.assertj.core.description.Description;
import org.assertj.core.description.EmptyTextDescription;
import org.assertj.core.description.TextDescription;
import org.assertj.core.presentation.BinaryRepresentation;
import org.assertj.core.presentation.HexadecimalRepresentation;
import org.assertj.core.presentation.Representation;
import org.assertj.core.presentation.UnicodeRepresentation;

/**
 * Writable information about an assertion.
 *
 * @author Alex Ruiz
 * @author Yvonne Wang
 */
public class WritableAssertionInfo implements AssertionInfo {

  private static final String EMPTY_STRING = "";
  private Supplier<String> overridingErrorMessageSupplier;
  private String overridingErrorMessage;
  private Description description;
  private Representation representation;
  private boolean printThreadDumpOnError;

  /**
   * Creates assertion information using the given representation.
   *
   * @param customRepresentation the custom representation, or {@code null} for the default
   */
  public WritableAssertionInfo(Representation customRepresentation) {
    useRepresentation(customRepresentation == null ? CONFIGURATION_PROVIDER.representation() : customRepresentation);
  }

  /** Creates assertion information using the default representation. */
  public WritableAssertionInfo() {
    useRepresentation(CONFIGURATION_PROVIDER.representation());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String overridingErrorMessage() {
    // at this point we can have only one of overridingErrorMessageSupplier or overridingErrorMessage
    return overridingErrorMessageSupplier != null ? overridingErrorMessageSupplier.get() : overridingErrorMessage;
  }

  /// Sets the message that will replace the default message of an assertion failure.
  ///
  /// Any `%n` in the message is replaced by a line separator, other `%` characters are kept as is.
  ///
  /// @param newErrorMessage the new message. It can be `null`.
  /// @throws IllegalStateException if the message has already been overridden with [#overridingErrorMessage(Supplier)].
  public void overridingErrorMessage(String newErrorMessage) {
    formattedOverridingErrorMessage(expandNewLines(newErrorMessage));
  }

  /// Same as [#overridingErrorMessage(String)] for an already formatted message: it is used as is, including any `%n`.
  ///
  /// @param newErrorMessage the new message. It can be `null`.
  /// @throws IllegalStateException if the message has already been overridden with [#overridingErrorMessage(Supplier)].
  void formattedOverridingErrorMessage(String newErrorMessage) {
    checkState(overridingErrorMessageSupplier == null,
               "An error message has already been set with overridingErrorMessage(Supplier<String> supplier)");
    overridingErrorMessage = newErrorMessage;
  }

  /// Sets the lazy fail message that will replace the default message of an assertion failure by using a supplier.
  ///
  /// Any `%n` in the supplied message is replaced by a line separator, other `%` characters are kept as is.
  ///
  /// @param supplier the new message by a supplier. It can be `null`.
  /// @throws IllegalStateException if the message has already been overridden with [#overridingErrorMessage(String)].
  public void overridingErrorMessage(Supplier<String> supplier) {
    checkState(overridingErrorMessage == null,
               "An error message has already been set with overridingErrorMessage(String newErrorMessage)");
    overridingErrorMessageSupplier = supplier == null ? null : () -> expandNewLines(supplier.get());
  }

  private static String expandNewLines(String message) {
    return message == null ? null : formatIfArgs(message);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Description description() {
    return description;
  }

  /**
   * Returns the text of this object's description, it is an empty String if no description was set.
   *
   * @return the text of this object's description.
   */
  public String descriptionText() {
    return description == null ? EMPTY_STRING : description.value();
  }

  /**
   * Returns whether the text of this object's description was set.
   *
   * @return whether the text of this object's description was set.
   */
  public boolean hasDescription() {
    return description != null && !isNullOrEmpty(description.value());
  }

  /// Returns the current description if set, otherwise a description made of the given text.
  ///
  /// The text is used as is, it is not interpreted as a format string.
  ///
  /// @param defaultDescription the text to use if no description was set.
  /// @return the current description if set, otherwise a description made of the given text.
  Description descriptionOrDefault(String defaultDescription) {
    return hasDescription() ? description : new TextDescription("%s", defaultDescription);
  }

  /**
   * Sets the description of an assertion, if given null an empty {@link Description} is set.
   *
   * @param newDescription the new description.
   * @param args           if {@code newDescription} is a format String, {@code args} is argument of {@link String#format(String, Object...)}
   * @see #description(Description)
   */
  public void description(String newDescription, Object... args) {
    description = new TextDescription(newDescription, args);
  }

  /**
   * Sets the description of an assertion, if given null an empty {@link Description} is set.
   * <p>
   * To remove or clear the description, pass a <code>{@link EmptyTextDescription}</code> as
   * argument.
   *
   * @param newDescription the new description.
   */
  public void description(Description newDescription) {
    description = Description.emptyIfNull(newDescription);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Representation representation() {
    return representation;
  }

  /** Uses hexadecimal representation for assertion values. */
  public void useHexadecimalRepresentation() {
    representation = new HexadecimalRepresentation();
  }

  /** Uses Unicode representation for assertion values. */
  public void useUnicodeRepresentation() {
    representation = new UnicodeRepresentation();
  }

  /** Uses binary representation for assertion values. */
  public void useBinaryRepresentation() {
    representation = new BinaryRepresentation();
  }

  /**
   * Uses the given representation for assertion values.
   *
   * @param newRepresentation the representation to use
   */
  public void useRepresentation(Representation newRepresentation) {
    requireNonNull(newRepresentation, "The representation to use should not be null.");
    representation = newRepresentation;
  }

  /**
   * Returns the existing description when available, otherwise the given one.
   *
   * @param info assertion information
   * @param newDescription the fallback description
   * @return the most relevant description
   */
  public static String mostRelevantDescriptionIn(WritableAssertionInfo info, String newDescription) {
    return info.hasDescription() ? info.descriptionText() : newDescription;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String toString() {
    String format = "%s[overridingErrorMessage=%s, description=%s, representation=%s]";
    return format.formatted(getClass().getSimpleName(), quote(overridingErrorMessage()), quote(descriptionText()),
                            quote(representation()));
  }

  /** Requests a thread dump to be printed when the assertion fails. */
  public void enablePrintThreadDumpOnError() {
    printThreadDumpOnError = true;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean printThreadDumpOnError() {
    return printThreadDumpOnError;
  }
}
