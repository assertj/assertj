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

import static java.lang.Character.isWhitespace;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toCollection;
import static org.assertj.core.api.Assertions.contentOf;
import static org.assertj.core.error.ShouldBeASCII.shouldBeASCII;
import static org.assertj.core.error.ShouldBeAlphabetic.shouldBeAlphabetic;
import static org.assertj.core.error.ShouldBeAlphanumeric.shouldBeAlphanumeric;
import static org.assertj.core.error.ShouldBeBlank.shouldBeBlank;
import static org.assertj.core.error.ShouldBeHexadecimal.shouldBeHexadecimal;
import static org.assertj.core.error.ShouldBePrintable.shouldBePrintable;
import static org.assertj.core.error.ShouldBeVisible.shouldBeVisible;
import static org.assertj.core.error.ShouldContainCharSequence.shouldContainIgnoringWhitespaces;
import static org.assertj.core.error.ShouldContainOneOrMoreWhitespaces.shouldContainOneOrMoreWhitespaces;
import static org.assertj.core.error.ShouldContainOnlyWhitespaces.shouldContainOnlyWhitespaces;
import static org.assertj.core.error.ShouldNotBeBlank.shouldNotBeBlank;
import static org.assertj.core.error.ShouldNotContainAnyWhitespaces.shouldNotContainAnyWhitespaces;
import static org.assertj.core.error.ShouldNotContainOnlyWhitespaces.shouldNotContainOnlyWhitespaces;
import static org.assertj.core.error.ShouldNotEndWithWhitespaces.shouldNotEndWithWhitespaces;
import static org.assertj.core.error.ShouldNotStartWithWhitespaces.shouldNotStartWithWhitespaces;
import static org.assertj.core.internal.Strings.doCommonCheckForCharSequence;
import static org.assertj.core.internal.Strings.removeAllWhitespaces;
import static org.assertj.core.util.IterableUtil.toArray;

import java.io.File;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.internal.ComparatorBasedComparisonStrategy;
import org.assertj.core.internal.Strings;
import org.assertj.core.util.VisibleForTesting;

/// Base class for all implementations of assertions for `CharSequence`s.
///
/// @author Yvonne Wang
/// @author David DIDIER
/// @author Alex Ruiz
/// @author Joel Costigliola
/// @author Mikhail Mazursky
/// @author Nicolas Francois
/// @author Daniel Weber
/// @param <SELF> the "self" type of this assertion class. Please read
///          "[Emulating 'self types' using Java Generics to simplify fluent API implementation](http://bit.ly/1IZIRcY)" for
///          more details.
/// @param <ACTUAL> the type of the "actual" value.
public abstract class AbstractCharSequenceAssert<SELF extends AbstractCharSequenceAssert<SELF, ACTUAL>, ACTUAL extends CharSequence>
    extends AbstractAssert<SELF, ACTUAL> implements EnumerableAssert<SELF, Character> {

  @VisibleForTesting
  Strings strings = Strings.instance();

  protected AbstractCharSequenceAssert(ACTUAL actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the actual `CharSequence` is empty, i.e., it has a length of 0, or is `null`.
  ///
  /// If you do not want to accept a `null` value, use
  /// [org.assertj.core.api.AbstractCharSequenceAssert#isEmpty()] instead.
  ///
  /// Both of these assertions will succeed:
  /// ```java
  /// String emptyString = ""
  /// assertThat(emptyString).isNullOrEmpty();
  ///
  /// String nullString = null;
  /// assertThat(nullString).isNullOrEmpty();
  /// ```
  ///
  /// Whereas these assertions will fail:
  /// ```java
  /// assertThat("a").isNullOrEmpty();
  /// assertThat("   ").isNullOrEmpty();
  /// ```
  ///
  /// @throws AssertionError if the actual `CharSequence` has a non-zero length.
  @Override
  public void isNullOrEmpty() {
    strings.assertNullOrEmpty(info, actual);
  }

  /// Verifies that the actual `CharSequence` is empty, i.e., it has a length of 0 and is not `null`.
  ///
  /// If you want to accept a `null` value as well as a 0 length, use
  /// [org.assertj.core.api.AbstractCharSequenceAssert#isNullOrEmpty()] instead.
  ///
  /// This assertion will succeed:
  /// ```java
  /// String emptyString = ""
  /// assertThat(emptyString).isEmpty();
  /// ```
  ///
  /// Whereas these assertions will fail:
  /// ```java
  /// String nullString = null;
  /// assertThat(nullString).isEmpty();
  /// assertThat("a").isEmpty();
  /// assertThat("   ").isEmpty();
  /// ```
  ///
  /// @throws AssertionError if the actual `CharSequence` has a non-zero length or is null.
  @Override
  public void isEmpty() {
    strings.assertEmpty(info, actual);
  }

  /// Verifies that the actual `CharSequence` is not empty, i.e., is not `null` and has a length of 1 or
  /// more.
  ///
  /// This assertion will succeed:
  /// ```java
  /// String bookName = "A Game of Thrones"
  /// assertThat(bookName).isNotEmpty();
  /// ```
  ///
  /// Whereas these assertions will fail:
  /// ```java
  /// String emptyString = ""
  /// assertThat(emptyString).isNotEmpty();
  ///
  /// String nullString = null;
  /// assertThat(nullString).isNotEmpty();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is empty (has a length of 0).
  @Override
  public SELF isNotEmpty() {
    strings.assertNotEmpty(info, actual);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is blank, i.e. is `null`, empty or consists of one or more
  /// whitespace characters (according to [Character#isWhitespace(char)]).
  ///
  /// The definition of this method has changed, the old behaviour is now under [#containsOnlyWhitespaces()].
  ///
  /// These assertions succeed:
  /// ```java
  /// assertThat(" ").isBlank();
  /// assertThat("").isBlank();
  /// assertThat("    ").isBlank();
  /// String nullString = null;
  /// assertThat(nullString).isBlank();
  /// ```
  ///
  /// Whereas these assertions fail:
  /// ```java
  /// assertThat("a").isBlank();
  /// assertThat(" b").isBlank();
  /// assertThat(" c ").isBlank();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not blank.
  /// @since 2.6.0 / 3.6.0
  public SELF isBlank() {
    assertBlank();
    return myself;
  }

  private void assertBlank() {
    if (!isBlank(actual)) throw assertionError(shouldBeBlank(actual));
  }

  /// Verifies that the actual `CharSequence` is:
  ///
  /// - **not** `null`
  /// - **not** empty
  /// - contains at least one non-whitespace character (according to [Character#isWhitespace(char)])
  ///
  /// The definition of this method has changed, the old behaviour is now under [#doesNotContainOnlyWhitespaces()].
  ///
  /// These assertions succeed:
  /// ```java
  /// assertThat("a").isNotBlank();
  /// assertThat(" b").isNotBlank();
  /// assertThat(" c ").isNotBlank();
  /// ```
  ///
  /// Whereas these assertions fail:
  /// ```java
  /// assertThat(" ").isNotBlank();
  /// assertThat("").isNotBlank();
  /// assertThat("    ").isNotBlank();
  /// String nullString = null;
  /// assertThat(nullString).isNotBlank();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is blank.
  /// @since 2.6.0 / 3.6.0
  public SELF isNotBlank() {
    assertNotBlank();
    return myself;
  }

  private void assertNotBlank() {
    if (isBlank(actual)) throw assertionError(shouldNotBeBlank(actual));
  }

  /// Verifies that the actual `CharSequence` contains one or more whitespace characters (according to
  /// [Character#isWhitespace(char)]).
  ///
  /// These assertions will succeed:
  /// ```java
  /// assertThat(" ").containsWhitespaces();
  /// assertThat("a b").containsWhitespaces();
  /// assertThat(" c ").containsWhitespaces();
  /// ```
  ///
  /// Whereas these assertions will fail:
  /// ```java
  /// assertThat("").containsWhitespaces();
  /// assertThat("a").containsWhitespaces();
  /// String nullString = null;
  /// assertThat(nullString).containsWhitespaces();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` does not contain any whitespace characters.
  /// @since 3.11.0
  public SELF containsWhitespaces() {
    assertContainsWhitespaces();
    return myself;
  }

  private void assertContainsWhitespaces() {
    if (!containsWhitespaces(actual)) throw assertionError(shouldContainOneOrMoreWhitespaces(actual));
  }

  /// Verifies that the actual `CharSequence` consists of one or more whitespace characters (according to
  /// [Character#isWhitespace(char)]).
  ///
  /// These assertions will succeed:
  /// ```java
  /// assertThat(" ").containsOnlyWhitespaces();
  /// assertThat("    ").containsOnlyWhitespaces();
  /// ```
  ///
  /// Whereas these assertions will fail:
  /// ```java
  /// assertThat("a").containsOnlyWhitespaces();
  /// assertThat("").containsOnlyWhitespaces();
  /// assertThat(" b").containsOnlyWhitespaces();
  /// assertThat(" c ").containsOnlyWhitespaces();
  ///
  /// String nullString = null;
  /// assertThat(nullString).containsOnlyWhitespaces();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not blank.
  /// @since 2.9.0 / 3.9.0
  public SELF containsOnlyWhitespaces() {
    assertContainsOnlyWhitespaces();
    return myself;
  }

  private void assertContainsOnlyWhitespaces() {
    if (!containsOnlyWhitespaces(actual)) throw assertionError(shouldContainOnlyWhitespaces(actual));
  }

  /// Verifies that the actual `CharSequence` is either `null`, empty or does not contain any whitespace characters
  /// (according to [Character#isWhitespace(char)]).
  ///
  /// These assertions will succeed:
  /// ```java
  /// assertThat("a").doesNotContainAnyWhitespaces();
  /// assertThat("").doesNotContainAnyWhitespaces();
  /// assertThat("ab").doesNotContainAnyWhitespaces();
  ///
  /// String nullString = null;
  /// assertThat(nullString).doesNotContainAnyWhitespaces();
  /// ```
  ///
  /// Whereas these assertions will fail:
  /// ```java
  /// assertThat(" ").doesNotContainAnyWhitespaces();
  /// assertThat(" a").doesNotContainAnyWhitespaces();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` contains one or more whitespace characters.
  /// @since 3.11.0
  public SELF doesNotContainAnyWhitespaces() {
    assertDoesNotContainAnyWhitespaces();
    return myself;
  }

  private void assertDoesNotContainAnyWhitespaces() {
    if (containsWhitespaces(actual)) throw assertionError(shouldNotContainAnyWhitespaces(actual));
  }

  /// Verifies that the actual `CharSequence` is either:
  ///
  /// - `null`
  /// - empty
  /// - contains at least one non-whitespace character (according to [Character#isWhitespace(char)]).
  ///
  /// The main difference with [#isNotBlank()] is that it accepts null or empty `CharSequence`.
  ///
  /// These assertions will succeed:
  /// ```java
  /// assertThat("a").doesNotContainOnlyWhitespaces();
  /// assertThat("").doesNotContainOnlyWhitespaces();
  /// assertThat(" b").doesNotContainOnlyWhitespaces();
  /// assertThat(" c ").doesNotContainOnlyWhitespaces();
  /// String nullString = null;
  /// assertThat(nullString).doesNotContainOnlyWhitespaces();
  /// ```
  ///
  /// Whereas these assertions will fail:
  /// ```java
  /// assertThat(" ").doesNotContainOnlyWhitespaces();
  /// assertThat("    ").doesNotContainOnlyWhitespaces();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is blank.
  /// @since 2.9.0 / 3.9.0
  public SELF doesNotContainOnlyWhitespaces() {
    assertDoesNotContainOnlyWhitespaces();
    return myself;
  }

  private void assertDoesNotContainOnlyWhitespaces() {
    if (containsOnlyWhitespaces(actual)) throw assertionError(shouldNotContainOnlyWhitespaces(actual));
  }

  /// Verifies that the actual `CharSequence` is blank, i.e. consists of one or more whitespace characters
  /// (according to [Character#isWhitespace(char)]).
  ///
  /// These assertions will succeed:
  /// ```java
  /// assertThat(" ").isJavaBlank();
  /// assertThat("     ").isJavaBlank();
  /// ```
  ///
  /// Whereas these assertions will fail:
  /// ```java
  /// assertThat("a").isJavaBlank();
  /// assertThat(" b").isJavaBlank();
  /// assertThat("").isJavaBlank();
  /// String nullString = null;
  /// assertThat(nullString).isJavaBlank();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not blank.
  /// @since 2.6.0 / 3.6.0
  /// @deprecated Use [#isBlank()] instead.
  @Deprecated
  public SELF isJavaBlank() {
    assertJavaBlank();
    return myself;
  }

  private void assertJavaBlank() {
    if (!containsOnlyWhitespaces(actual)) throw assertionError(shouldBeBlank(actual));
  }

  /// Verifies that the actual `CharSequence` is not blank, i.e. either is `null`, empty or
  /// contains at least one non-whitespace character (according to [Character#isWhitespace(char)]).
  ///
  /// These assertions will succeed:
  /// ```java
  /// assertThat("a").isNotJavaBlank();
  /// assertThat(" b").isNotJavaBlank();
  /// assertThat(" c ").isNotJavaBlank();
  /// assertThat("").isNotJavaBlank();
  /// String nullString = null;
  /// assertThat(nullString).isNotJavaBlank();
  /// ```
  ///
  /// Whereas these assertions will fail:
  /// ```java
  /// assertThat(" ").isNotJavaBlank();
  /// assertThat("   ").isNotJavaBlank();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is blank.
  /// @since 2.6.0 / 3.6.0
  /// @deprecated Use [#isNotBlank()] instead.
  @Deprecated
  public SELF isNotJavaBlank() {
    assertNotJavaBlank();
    return myself;
  }

  private void assertNotJavaBlank() {
    if (containsOnlyWhitespaces(actual)) throw assertionError(shouldNotBeBlank(actual));
  }

  /// Verifies that the actual `CharSequence` has the expected length using the `length()` method.
  ///
  /// This assertion will succeed:
  /// ```java
  /// String bookName = "A Game of Thrones"
  /// assertThat(bookName).hasSize(17);
  /// ```
  ///
  /// Whereas this assertion will fail:
  /// ```java
  /// String bookName = "A Clash of Kings"
  /// assertThat(bookName).hasSize(4);
  /// ```
  ///
  /// @param expected the expected length of the actual `CharSequence`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual length is not equal to the expected length.
  @Override
  public SELF hasSize(int expected) {
    strings.assertHasSize(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` has has a length less than the given value using the `length()` method.
  ///
  /// This assertion will succeed:
  /// ```java
  /// assertThat("abc").hasSizeLessThan(4);
  /// ```
  ///
  /// Whereas this assertion will fail:
  /// ```java
  /// assertThat("abc").hasSizeLessThan(3);
  /// ```
  ///
  /// @param expected the expected maximum length of the actual `CharSequence`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual length is equal or greater than the expected length.
  /// @since 3.12.0
  @Override
  public SELF hasSizeLessThan(int expected) {
    strings.assertHasSizeLessThan(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` has a length less than or equal to the given value using the `length()`
  /// method.
  ///
  /// This assertion will succeed:
  /// ```java
  /// assertThat("abc").hasSizeLessThanOrEqualTo(3);
  /// ```
  ///
  /// Whereas this assertion will fail:
  /// ```java
  /// assertThat("abc").hasSizeLessThanOrEqualTo(2);
  /// ```
  ///
  /// @param expected the expected maximum length of the actual `CharSequence`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual length is greater than the expected length.
  /// @since 3.12.0
  @Override
  public SELF hasSizeLessThanOrEqualTo(int expected) {
    strings.assertHasSizeLessThanOrEqualTo(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` has a length greater than the given value using the `length()` method.
  ///
  /// This assertion will succeed:
  /// ```java
  /// assertThat("abcs").hasSizeGreaterThan(2);
  /// ```
  ///
  /// Whereas this assertion will fail:
  /// ```java
  /// assertThat("abc").hasSizeGreaterThan(3);
  /// ```
  ///
  /// @param expected the expected minimum length of the actual `CharSequence`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual length is equal or less than the expected length.
  /// @since 3.12.0
  @Override
  public SELF hasSizeGreaterThan(int expected) {
    strings.assertHasSizeGreaterThan(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` has a length greater than or equal to the given value using the `length()`
  /// method.
  ///
  /// This assertion will succeed:
  /// ```java
  /// assertThat("abc").hasSizeGreaterThanOrEqualTo(3);
  /// ```
  ///
  /// Whereas this assertion will fail:
  /// ```java
  /// assertThat("abc").hasSizeGreaterThanOrEqualTo(3);
  /// ```
  ///
  /// @param expected the expected minimum length of the actual `CharSequence`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual length is less than the expected length.
  /// @since 3.12.0
  @Override
  public SELF hasSizeGreaterThanOrEqualTo(int expected) {
    strings.assertHasSizeGreaterThanOrEqualTo(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` has length between the given boundaries (inclusive)
  /// using the `length()` method.
  ///
  /// This assertion will succeed:
  /// ```java
  /// String bookName = "A Game of Thrones"
  /// assertThat(bookName).hasSizeBetween(5, 25);
  /// assertThat(bookName).hasSizeBetween(16, 17);
  /// ```
  ///
  /// Whereas this assertion will fail:
  /// ```java
  /// String bookName = "A Clash of Kings"
  /// assertThat(bookName).hasSizeBetween(2, 5);
  /// ```
  ///
  /// @param lowerBoundary the lower boundary compared to which actual length should be greater than or equal to.
  /// @param higherBoundary the higher boundary compared to which actual length should be less than or equal to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual length is not between the boundaries.
  /// @since 3.12.0
  @Override
  public SELF hasSizeBetween(int lowerBoundary, int higherBoundary) {
    strings.assertHasSizeBetween(info, actual, lowerBoundary, higherBoundary);
    return myself;
  }

  /// Verifies that the actual `CharSequence` has the expected line count.
  ///
  /// A line is considered to be _terminated_ by any one of a line feed (`'\n'`), a carriage return (`'\r'`),
  /// or a carriage return followed immediately by a linefeed (see [java.io.LineNumberReader]).
  ///
  /// This assertion will succeed:
  /// ```java
  /// String multiLine = "First line\n" +
  ///                    "Last line";
  /// assertThat(multiLine).hasLineCount(2);
  /// ```
  ///
  /// Whereas this assertion will fail:
  /// ```java
  /// String bookName = "A Clash of Kings";
  /// assertThat(bookName).hasLineCount(3);
  /// ```
  ///
  /// @param expectedLineCount the expected line count of the actual `CharSequence`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual line count is not equal to the expected one.
  public SELF hasLineCount(int expectedLineCount) {
    strings.assertHasLineCount(info, actual, expectedLineCount);
    return myself;
  }

  /// Verifies that the actual `CharSequence` has a length that's the same as the length of the given
  /// `CharSequence`.
  ///
  /// Examples :
  /// ```java
  /// // assertion will pass
  /// assertThat("C-3PO").hasSameSizeAs("R2-D2");
  ///
  /// // assertion will fail as actual and expected sizes differ
  /// assertThat("C-3PO").hasSameSizeAs("B1 battle droid");
  /// ```
  ///
  /// @param other the given `CharSequence` to be used for size comparison.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` has a length that's different from the length of the
  ///           given `CharSequence`.
  /// @throws NullPointerException if the given `CharSequence` is `null`.
  public SELF hasSameSizeAs(CharSequence other) {
    strings.assertHasSameSizeAs(info, actual, other);
    return myself;
  }

  /// Verifies that the actual `CharSequence` has a length that's the same as the number of elements in the given
  /// array.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("12").hasSameSizeAs(new char[] { 'a', 'b' });
  ///
  /// // assertion will fail
  /// assertThat("12").hasSameSizeAs(new char[] { 'a', 'b', 'c' });
  /// ```
  ///
  /// @param other the given array to be used for size comparison.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` has a length that's different from the number of elements
  ///           in the array.
  /// @throws NullPointerException if the given array is `null`.
  @Override
  public SELF hasSameSizeAs(Object other) {
    strings.assertHasSameSizeAs(info, actual, other);
    return myself;
  }

  /// Verifies that the actual `CharSequence` has a length that's the same as the number of elements in the given
  /// Iterable.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("abc").hasSameSizeAs(Arrays.asList(1, 2, 3));
  ///
  /// // assertion will fail
  /// assertThat("ab").hasSameSizeAs(Arrays.asList(1, 2, 3));
  /// ```
  ///
  /// @param other the given `Iterable` to be used for size comparison.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` has a length that's different from the number of elements
  ///           in the `Iterable`.
  /// @throws NullPointerException if the given `Iterable` is `null`.
  @Override
  public SELF hasSameSizeAs(Iterable<?> other) {
    strings.assertHasSameSizeAs(info, actual, other);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is equal to the given one, ignoring case considerations.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Gandalf the grey").isEqualToIgnoringCase("GaNdAlF tHe GREY");
  /// assertThat("Gandalf the grey").isEqualToIgnoringCase("Gandalf the grey");
  ///
  /// // assertion will fail
  /// assertThat("Gandalf the grey").isEqualToIgnoringCase("Gandalf the white");
  /// ```
  ///
  /// @param expected the given `CharSequence` to compare the actual `CharSequence` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not equal to the given one.
  public SELF isEqualToIgnoringCase(CharSequence expected) {
    strings.assertEqualsIgnoringCase(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is not equal to the given one, ignoring case considerations.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("Gandalf").isNotEqualToIgnoringCase("Hobbit");
  /// assertThat("Gandalf").isNotEqualToIgnoringCase("HOBit");
  /// assertThat((String) null).isNotEqualToIgnoringCase("Gandalf");
  /// assertThat("Gandalf").isNotEqualToIgnoringCase(null);
  ///
  /// // assertions will fail
  /// assertThat("Gandalf").isNotEqualToIgnoringCase("Gandalf");
  /// assertThat("Gandalf").isNotEqualToIgnoringCase("GaNDalf");
  /// assertThat((String) null).isNotEqualToIgnoringCase(null);
  /// ```
  ///
  /// @param expected the given `CharSequence` to compare the actual `CharSequence` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not equal to the given one.
  public SELF isNotEqualToIgnoringCase(CharSequence expected) {
    strings.assertNotEqualsIgnoringCase(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` contains only digits. It fails if it contains non-digit
  /// characters or is empty.
  ///
  /// This assertion succeeds:
  /// ```java
  /// assertThat("10").containsOnlyDigits();
  /// ```
  ///
  /// Whereas these assertions fail:
  /// ```java
  /// assertThat("10$").containsOnlyDigits();
  /// assertThat("").containsOnlyDigits();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` contains non-digit characters or is `null`.
  public SELF containsOnlyDigits() {
    strings.assertContainsOnlyDigits(info, actual);
    return myself;
  }

  /// Verifies that the actual `CharSequence` contains the given sequence **only once**.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").containsOnlyOnce("do");
  ///
  /// // assertions will fail
  /// assertThat("Frodo").containsOnlyOnce("o");
  /// assertThat("Frodo").containsOnlyOnce("y");
  /// ```
  ///
  /// @param sequence the sequence to search for.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` either does not contain the given one at all, or contains
  ///           it more than once.
  public SELF containsOnlyOnce(CharSequence sequence) {
    strings.assertContainsOnlyOnce(info, actual, sequence);
    return myself;
  }

  /// Verifies that the actual `CharSequence` contains all the given values.
  ///
  /// You can use one or several `CharSequence`s as in this example:
  /// ```java
  /// assertThat("Gandalf the grey").contains("alf");
  /// assertThat("Gandalf the grey").contains("alf", "grey");
  /// ```
  ///
  /// @param values the values to look for.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given list of values is `null`.
  /// @throws IllegalArgumentException if the list of given values is empty.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not contain all the given values.
  public SELF contains(CharSequence... values) {
    strings.assertContains(info, actual, values);
    return myself;
  }

  /// Verifies that the actual `CharSequence` contains any of the given values.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds
  /// assertThat("Gandalf the grey").containsAnyOf("grey", "black");
  ///
  /// // assertion fails
  /// assertThat("Gandalf the grey").containsAnyOf("white", "black");
  /// ```
  ///
  /// @param values the values to look for.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given list of values is `null`.
  /// @throws IllegalArgumentException if the list of given values is empty.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not contain any of the given values.
  /// @since 3.21.0
  public SELF containsAnyOf(CharSequence... values) {
    strings.assertContainsAnyOf(info, actual, values);
    return myself;
  }

  /// Verifies that the actual `CharSequence` contains all the `CharSequence`s of the given Iterable.
  ///
  /// Examples:
  /// ```java
  /// assertThat("Gandalf the grey").contains(Arrays.asList("alf"));
  /// assertThat("Gandalf the grey").contains(Arrays.asList("alf", "grey"));
  /// ```
  ///
  /// @param values the values to look for.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given list of values is `null`.
  /// @throws IllegalArgumentException if the list of given values is empty.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not contain all the given values.
  public SELF contains(Iterable<? extends CharSequence> values) {
    strings.assertContains(info, actual, toArray(values, CharSequence.class));
    return myself;
  }

  /// Verifies that the actual [CharSequence] contains the given sequence of values **in the given order without any other values
  /// between them**.
  ///
  /// **Breaking change since 2.9.0**: in previous versions this assertion behaved like
  /// [containsSubsequence][#containsSubsequence(CharSequence...)] and allowed other values between the sequence values.
  ///
  /// Example:
  /// ```java
  /// String book = "{ 'title':'A Game of Thrones', 'author':'George Martin'}";
  ///
  /// // this assertion succeeds
  /// assertThat(book).containsSequence("'title'", ":", "'A Game of Thrones'");
  ///
  /// // this assertion fails because there are values between the expected sequence (e.g. "'title':'")
  /// assertThat(book).containsSequence("{", "A Game of Thrones", "George Martin", "}");
  ///
  /// // this one fails as ":" must come after "'title'"
  /// assertThat(book).containsSequence(":", "'title'", "'A Game of Thrones'");
  /// ```
  ///
  /// @param values the sequence of charSequence to look for, in order.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given sequence of charSequence is `null`.
  /// @throws IllegalArgumentException if the given sequence of charSequence is empty.
  /// @throws AssertionError if the actual [CharSequence] is `null`.
  /// @throws AssertionError if the actual [CharSequence] does not contain the given sequence of values in the given order without
  ///           any other values between them.
  public SELF containsSequence(CharSequence... values) {
    strings.assertContainsSequence(info, actual, values);
    return myself;
  }

  /// Verifies that the actual `CharSequence` contains all the values of the given Iterable **in the Iterable
  /// iteration order without any other values between them**.
  ///
  /// **Breaking change since 2.9.0**: in previous versions this assertion behaved like
  /// [containsSubsequence][#containsSubsequence(Iterable)] and allowed other values between the sequence values.
  ///
  /// Example:
  /// ```java
  /// String book = "{ 'title':'A Game of Thrones', 'author':'George Martin'}";
  ///
  /// // this assertion succeeds
  /// assertThat(book).containsSequence(asList("'title'", ":", "'A Game of Thrones'"));
  ///
  /// // this assertion will fail because there are values between the expected sequence (e.g "'title':'")
  /// assertThat(book).containsSequence(asList("{", "A Game of Thrones", "George Martin", "}"));
  ///
  /// // this one fails as "author" must come after "A Game of Thrones"
  /// assertThat(book).containsSequence(asList("author", "A Game of Thrones"));
  /// ```
  ///
  /// @param values the sequence of charSequence to look for, in order.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given sequence of charSequence is `null`.
  /// @throws IllegalArgumentException if the given sequence of charSequence is empty.
  /// @throws AssertionError if the given `CharSequence` is `null`.
  /// @throws AssertionError if the given `CharSequence` does not contain the given sequence of values in the given
  ///           order without any other charvalues between them.
  public SELF containsSequence(Iterable<? extends CharSequence> values) {
    strings.assertContainsSequence(info, actual, toArray(values, CharSequence.class));
    return myself;
  }

  /// Verifies that the actual `CharSequence` contains all the given values **in the given order,
  /// possibly with other values between them**.
  ///
  /// Example:
  /// ```java
  /// String book = "{ 'title':'A Game of Thrones', 'author':'George Martin'}";
  ///
  /// // this assertion succeeds
  /// assertThat(book).containsSubsequence("'title'", ":", "'A Game of Thrones'");
  ///
  /// // these ones succeed even if there are values between the given values
  /// assertThat(book).containsSubsequence("{", "A Game of Thrones", "George Martin", "}");
  /// assertThat(book).containsSubsequence("A", "Game", "of", "George");
  ///
  /// // this one fails as "author" must come after "A Game of Thrones"
  /// assertThat(book).containsSubsequence("{", "author", "A Game of Thrones", "}");
  /// ```
  ///
  /// @param values the Strings to look for, in order.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given values is `null`.
  /// @throws IllegalArgumentException if the given values is empty.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not contain all the given values in the given order.
  public SELF containsSubsequence(CharSequence... values) {
    strings.assertContainsSubsequence(info, actual, values);
    return myself;
  }

  /// Verifies that the actual `CharSequence` contains all the values of the given Iterable **in the Iterable
  /// iteration order (possibly with other values between them)**.
  ///
  /// Example:
  /// ```java
  /// String book = "{ 'title':'A Game of Thrones', 'author':'George Martin'}";
  ///
  /// // this assertion succeeds
  /// assertThat(book).containsSubsequence(asList("'title'", ":", "'A Game of Thrones'"));
  ///
  /// // these ones succeed even if there are values between the given values
  /// assertThat(book).containsSubsequence(asList("{", "A Game of Thrones", "George Martin", "}"));
  /// assertThat(book).containsSubsequence(asList("A", "Game", "of", "George"));
  ///
  /// // but this one fails as "author" must come after "A Game of Thrones"
  /// assertThat(book).containsSubsequence(asList("{", "author", "A Game of Thrones", "}"));
  /// ```
  ///
  /// @param values the Strings to look for, in order.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given values is `null`.
  /// @throws IllegalArgumentException if the given values is empty.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not contain all the given values in the given order.
  public SELF containsSubsequence(Iterable<? extends CharSequence> values) {
    strings.assertContainsSubsequence(info, actual, toArray(values, CharSequence.class));
    return myself;
  }

  /// Verifies that the actual `CharSequence` contains the given sequence, ignoring case considerations.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Gandalf the grey").containsIgnoringCase("gandalf");
  ///
  /// // assertion will fail
  /// assertThat("Gandalf the grey").containsIgnoringCase("white");
  /// ```
  ///
  /// @param sequence the sequence to search for.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given sequence is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not contain the given one.
  public SELF containsIgnoringCase(CharSequence sequence) {
    strings.assertContainsIgnoringCase(info, actual, sequence);
    return myself;
  }

  /// Verifies that the actual `CharSequence` contains all the given values, ignoring whitespace differences.
  ///
  /// You can use one or several `CharSequence`s as in this example:
  /// ```java
  /// // assertions succeed:
  /// assertThat("Gandalf the grey").containsIgnoringWhitespaces("alf")
  ///                               .containsIgnoringWhitespaces("alf", "grey")
  ///                               .containsIgnoringWhitespaces("thegrey")
  ///                               .containsIgnoringWhitespaces("thegr  ey")
  ///                               .containsIgnoringWhitespaces("t h e g r\t\r\n ey");
  /// // assertion fails:
  /// assertThat("Gandalf the grey").containsIgnoringWhitespaces("alF")
  /// ```
  ///
  /// @param values the values to look for.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given list of values is `null`.
  /// @throws IllegalArgumentException if the list of given values is empty.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not contain all the given values.
  public SELF containsIgnoringWhitespaces(CharSequence... values) {
    assertContainsIgnoringWhitespaces(values);
    return myself;
  }

  private void assertContainsIgnoringWhitespaces(CharSequence... values) {
    doCommonCheckForCharSequence(info, actual, values);
    String actualWithoutWhitespace = removeAllWhitespaces(actual);
    Set<CharSequence> notFound = stream(values).map(Strings::removeAllWhitespaces)
                                               .filter(value -> !objects.getComparisonStrategy()
                                                                        .stringContains(actualWithoutWhitespace, value))
                                               .collect(toCollection(LinkedHashSet::new));
    if (notFound.isEmpty()) return;
    if (values.length == 1) {
      throw assertionError(shouldContainIgnoringWhitespaces(actual, values[0], objects.getComparisonStrategy()));
    }
    throw assertionError(shouldContainIgnoringWhitespaces(actual, values, notFound, objects.getComparisonStrategy()));
  }

  /// Verifies that the actual `CharSequence` contains all the given values ignoring new line differences.
  ///
  /// You can use one or several `CharSequence`s as in this example:
  ///
  /// ```java
  /// // assertions succeed:
  /// assertThat("Gandalf\nthe\ngrey").containsIgnoringNewLines("alf")
  ///                                 .containsIgnoringNewLines("alf", "grey")
  ///                                 .containsIgnoringNewLines("thegrey")
  ///                                 .containsIgnoringNewLines("thegr\ney")
  ///                                 .containsIgnoringNewLines("t\nh\ne\ng\nr\ney");
  /// // assertions fail:
  /// assertThat("Gandalf\nthe\ngrey").containsIgnoringNewLines("alF")
  /// assertThat("Gandalf\nthe\ngrey").containsIgnoringNewLines("t\nh\ne\ng\nr\t\r\ney")
  /// ```
  ///
  /// @param values the values to look for.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given list of values is `null`.
  /// @throws IllegalArgumentException if the list of given values is empty.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not contain all the given values.
  public SELF containsIgnoringNewLines(final CharSequence... values) {
    strings.assertContainsIgnoringNewLines(info, actual, values);
    return myself;
  }

  /// Verifies that the actual `CharSequence` does not contain any of the given values.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").doesNotContain("pippin")
  ///                    .doesNotContain("fro", "sam");
  ///
  /// // assertion will fail
  /// assertThat("Frodo").doesNotContain("Fro", "Gimli", "Legolas");
  /// ```
  ///
  /// @param values the CharSequences to search for.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given list of values is `null`.
  /// @throws IllegalArgumentException if the list of given values is empty.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` contains any of the given values.
  public SELF doesNotContain(CharSequence... values) {
    strings.assertDoesNotContain(info, actual, values);
    return myself;
  }

  /// Verifies that the actual `CharSequence` does not contain any of the given Iterable.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").doesNotContain(Arrays.asList(""))
  ///                    .doesNotContain(Arrays.asList("fro", "sam"));
  ///
  /// // assertion will fail
  /// assertThat("Frodo").doesNotContain(Arrays.asList("Fro", "Gimli", "Legolas"));
  /// ```
  ///
  /// @param values the CharSequences to search for.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given list of values is `null`.
  /// @throws IllegalArgumentException if the list of given values is empty.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` contains any of the given values.
  public SELF doesNotContain(Iterable<? extends CharSequence> values) {
    strings.assertDoesNotContain(info, actual, toArray(values, CharSequence.class));
    return myself;
  }

  /// Verifies that the actual `CharSequence` does not contain any of the given values, ignoring case considerations.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("Frodo").doesNotContainIgnoringCase("pippin")
  ///                    .doesNotContainIgnoringCase("Merry", "sam");
  ///
  /// // assertions will fail
  /// assertThat("Frodo").doesNotContainIgnoringCase("Fro", "Gimli", "Legolas");
  /// assertThat("Frodo").doesNotContainIgnoringCase("fro");
  /// ```
  ///
  /// @param values the CharSequences to search for.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given list of values is `null`.
  /// @throws NullPointerException if any one of the given values is `null`.
  /// @throws IllegalArgumentException if the list of given values is empty.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` contains any one of the given values, ignoring case
  ///           considerations.
  /// @since 3.17.0
  public SELF doesNotContainIgnoringCase(CharSequence... values) {
    strings.assertDoesNotContainIgnoringCase(info, actual, values);
    return myself;
  }

  /// Verifies that the actual `CharSequence` does not contain the given regular expression.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").doesNotContainPattern("Fr.ud");
  ///
  /// // assertion will fail
  /// assertThat("Freud").doesNotContainPattern("Fr.ud");
  /// ```
  ///
  /// @param pattern the regular expression to find in the actual `CharSequence`.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given pattern is `null`.
  /// @throws java.util.regex.PatternSyntaxException if the regular expression's syntax is invalid.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the given regular expression can be found in the actual `CharSequence`.
  /// @since 2.7.0 / 3.7.0
  public SELF doesNotContainPattern(CharSequence pattern) {
    strings.assertDoesNotContainPattern(info, actual, pattern);
    return myself;
  }

  /// Verifies that the actual `CharSequence` does not contain the given regular expression.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").doesNotContainPattern(Pattern.compile("Fr.ud"));
  ///
  /// // assertion will fail
  /// assertThat("Freud").doesNotContainPattern(Pattern.compile("Fr.ud"));
  /// ```
  ///
  /// @param pattern the regular expression to find in the actual `CharSequence`.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given pattern is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the given regular expression can be found in the actual `CharSequence`.
  /// @since 2.7.0 / 3.7.0
  public SELF doesNotContainPattern(Pattern pattern) {
    strings.assertDoesNotContainPattern(info, actual, pattern);
    return myself;
  }

  /// Verifies that the actual `CharSequence` starts with the given prefix.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("Frodo").startsWith("Fro");
  /// assertThat("Gandalf the grey").startsWith("Gandalf");
  ///
  /// // assertions will fail
  /// assertThat("Frodo").startsWith("fro");
  /// assertThat("Gandalf the grey").startsWith("grey");
  /// ```
  ///
  /// @param prefix the given prefix.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given prefix is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not start with the given prefix.
  public SELF startsWith(CharSequence prefix) {
    strings.assertStartsWith(info, actual, prefix);
    return myself;
  }

  /// Verifies that the actual `CharSequence` starts with the given prefix, ignoring case considerations.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("Gandalf the grey").startsWithIgnoringCase("Gandalf");
  /// assertThat("Gandalf the grey").startsWithIgnoringCase("gandalf");
  ///
  /// // assertion will fail
  /// assertThat("Gandalf the grey").startsWithIgnoringCase("grey");
  /// ```
  ///
  /// @param prefix the given prefix.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given prefix is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not start with the given prefix, ignoring case.
  /// @since 3.23.0
  public SELF startsWithIgnoringCase(CharSequence prefix) {
    strings.assertStartsWithIgnoringCase(info, actual, prefix);
    return myself;
  }

  /// Verifies that the actual `CharSequence` does not start with the given prefix.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("Frodo").doesNotStartWith("fro");
  /// assertThat("Gandalf the grey").doesNotStartWith("grey");
  ///
  /// // assertions will fail
  /// assertThat("Gandalf the grey").doesNotStartWith("Gandalf");
  /// assertThat("Frodo").doesNotStartWith("");
  /// ```
  ///
  /// @param prefix the given prefix.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given prefix is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` starts with the given prefix.
  public SELF doesNotStartWith(CharSequence prefix) {
    strings.assertDoesNotStartWith(info, actual, prefix);
    return myself;
  }

  /// Verifies that the actual `CharSequence` does not start with the given prefix, ignoring case considerations.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("Gandalf the grey").doesNotStartWithIgnoringCase("fro");
  /// assertThat("Gandalf the grey").doesNotStartWithIgnoringCase("grey");
  ///
  /// // assertions will fail
  /// assertThat("Gandalf the grey").doesNotStartWithIgnoringCase("Gandalf");
  /// assertThat("Gandalf the grey").doesNotStartWithIgnoringCase("gandalf");
  /// ```
  ///
  /// @param prefix the given prefix.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given prefix is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` starts with the given prefix, ignoring case.
  /// @since 3.23.0
  public SELF doesNotStartWithIgnoringCase(CharSequence prefix) {
    strings.assertDoesNotStartWithIgnoringCase(info, actual, prefix);
    return myself;
  }

  /// Verifies that the actual `CharSequence` ends with the given suffix, ignoring case considerations.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").endsWith("do");
  ///
  /// // assertion will fail
  /// assertThat("Frodo").endsWith("Fro");
  /// ```
  ///
  /// @param suffix the given suffix.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given suffix is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not end with the given suffix.
  public SELF endsWith(CharSequence suffix) {
    strings.assertEndsWith(info, actual, suffix);
    return myself;
  }

  /// Verifies that the actual `CharSequence` ends with the given suffix, ignoring case considerations.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("Frodo").endsWithIgnoringCase("do");
  /// assertThat("Frodo").endsWithIgnoringCase("DO");
  ///
  /// // assertion will fail
  /// assertThat("Frodo").endsWithIgnoringCase("Fro");
  /// ```
  ///
  /// @param suffix the given suffix.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given suffix is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not end with the given suffix, ignoring case.
  /// @since 3.23.0
  public SELF endsWithIgnoringCase(CharSequence suffix) {
    strings.assertEndsWithIgnoringCase(info, actual, suffix);
    return myself;
  }

  /// Verifies that the actual `CharSequence` does not end with the given suffix.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").doesNotEndWith("Fro");
  ///
  /// // assertions will fail
  /// assertThat("Frodo").doesNotEndWith("do");
  /// assertThat("Frodo").doesNotEndWith("");
  /// ```
  ///
  /// @param suffix the given suffix.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given suffix is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` ends with the given suffix.
  public SELF doesNotEndWith(CharSequence suffix) {
    strings.assertDoesNotEndWith(info, actual, suffix);
    return myself;
  }

  /// Verifies that the actual `CharSequence` does not end with the given suffix, ignoring case considerations.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").doesNotEndWithIgnoringCase("Fro");
  ///
  /// // assertions will fail
  /// assertThat("Frodo").doesNotEndWithIgnoringCase("do");
  /// assertThat("Frodo").doesNotEndWithIgnoringCase("DO");
  /// ```
  ///
  /// @param suffix the given suffix.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given suffix is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` ends with the given suffix, ignoring case.
  /// @since 3.23.0
  public SELF doesNotEndWithIgnoringCase(CharSequence suffix) {
    strings.assertDoesNotEndWithIgnoringCase(info, actual, suffix);
    return myself;
  }

  /// Verifies that the actual `CharSequence` matches the given regular expression.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").matches("..o.o");
  ///
  /// // assertion will fail
  /// assertThat("Frodo").matches(".*d");
  /// ```
  ///
  /// @param regex the regular expression to which the actual `CharSequence` is to be matched.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given pattern is `null`.
  /// @throws java.util.regex.PatternSyntaxException if the regular expression's syntax is invalid.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not match the given regular expression.
  public SELF matches(CharSequence regex) {
    strings.assertMatches(info, actual, regex);
    return myself;
  }

  /// Verifies that the actual `CharSequence` matches the given regular expression pattern, then accepts the given
  /// `Consumer<Matcher>` to do further verification on the matcher.
  ///
  /// Example:
  /// ```java
  /// // assertion succeeds:
  /// assertThat("Frodo").matchesSatisfying("..(o.o)", matcher -> assertThat(matcher.group(1)).isEqualTo("odo"));
  /// ```
  ///
  /// @param regex the regular expression to which the actual `CharSequence` is to be matched.
  /// @param matchSatisfies a consumer of the found match to do further verification
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given pattern is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not match the given regular expression.
  public SELF matchesSatisfying(CharSequence regex, Consumer<Matcher> matchSatisfies) {
    return internalMatchesSatisfying(Pattern.compile(regex.toString()), matchSatisfies);
  }

  /// Verifies that the actual `CharSequence` does not match the given regular expression.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").doesNotMatch(".*d");
  ///
  /// // assertion will fail
  /// assertThat("Frodo").doesNotMatch("..o.o");
  /// ```
  ///
  /// @param regex the regular expression to which the actual `CharSequence` is to be matched.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given pattern is `null`.
  /// @throws java.util.regex.PatternSyntaxException if the regular expression's syntax is invalid.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` matches the given regular expression.
  public SELF doesNotMatch(CharSequence regex) {
    strings.assertDoesNotMatch(info, actual, regex);
    return myself;
  }

  /// Verifies that the actual `CharSequence` matches the given regular expression pattern.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").matches(Pattern.compile("..o.o"));
  ///
  /// // assertion will fail
  /// assertThat("Frodo").matches(Pattern.compile(".*d"));
  /// ```
  ///
  /// @param pattern the regular expression to which the actual `CharSequence` is to be matched.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given pattern is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not match the given regular expression.
  public SELF matches(Pattern pattern) {
    strings.assertMatches(info, actual, pattern);
    return myself;
  }

  /// Verifies that the actual `CharSequence` matches the given regular expression pattern, then accepts the given
  /// `Consumer<Matcher>` to do further verification on the matcher.
  ///
  /// Example:
  /// ```java
  /// Pattern pattern = Pattern.compile("..(o.o)");
  ///
  /// // assertion succeeds:
  /// assertThat("Frodo").matchesSatisfying(pattern, matcher -> assertThat(matcher.group(1)).isEqualTo("odo"));
  /// ```
  ///
  /// @param pattern the regular expression to which the actual `CharSequence` is to be matched.
  /// @param matchSatisfies a consumer of the found match to do further verification
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given pattern is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not match the given regular expression.
  public SELF matchesSatisfying(Pattern pattern, Consumer<Matcher> matchSatisfies) {
    return internalMatchesSatisfying(pattern, matchSatisfies);
  }

  // internal method to avoid double proxying if one assertion calls another one
  private SELF internalMatchesSatisfying(Pattern pattern, Consumer<Matcher> matchSatisfies) {
    Matcher matcher = pattern.matcher(actual);
    strings.assertMatches(info, actual, matcher);
    matchSatisfies.accept(matcher);
    return myself;
  }

  /// Verifies that the actual `CharSequence` does not match the given regular expression pattern.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").doesNotMatch(Pattern.compile(".*d"));
  ///
  /// // assertion will fail
  /// assertThat("Frodo").doesNotMatch(Pattern.compile("..o.o"));
  /// ```
  ///
  /// @param pattern the regular expression to which the actual `CharSequence` is to be matched.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given pattern is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not match the given regular expression.
  public SELF doesNotMatch(Pattern pattern) {
    strings.assertDoesNotMatch(info, actual, pattern);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is equal to the given XML `CharSequence` after both have been
  /// formatted the same way.
  ///
  /// Example:
  /// ```java
  /// String expectedXml = "<rings>\n" +
  ///                      "  <bearer>\n" +
  ///                      "    <name>Frodo</name>\n" +
  ///                      "    <ring>\n" +
  ///                      "      <name>one ring</name>\n" +
  ///                      "      <createdBy>Sauron</createdBy>\n" +
  ///                      "    </ring>\n" +
  ///                      "  </bearer>\n" +
  ///                      "</rings>";
  ///
  /// // No matter how your xml string is formatted, isXmlEqualTo is able to compare it's content with another xml String.
  /// String oneLineXml = "<rings><bearer><name>Frodo</name><ring><name>one ring</name><createdBy>Sauron</createdBy></ring></bearer></rings>";
  /// assertThat(oneLineXml).isXmlEqualTo(expectedXml);
  ///
  /// String xmlWithNewLine = "<rings>\n" +
  ///                         "<bearer>   \n" +
  ///                         "  <name>Frodo</name>\n" +
  ///                         "  <ring>\n" +
  ///                         "    <name>one ring</name>\n" +
  ///                         "    <createdBy>Sauron</createdBy>\n" +
  ///                         "  </ring>\n" +
  ///                         "</bearer>\n" +
  ///                         "</rings>";
  /// assertThat(xmlWithNewLine).isXmlEqualTo(expectedXml);
  ///
  /// // You can compare it with oneLineXml
  /// assertThat(xmlWithNewLine).isXmlEqualTo(oneLineXml);
  ///
  /// // Tip : use isXmlEqualToContentOf assertion to compare your XML String with the content of an XML file :
  /// assertThat(oneLineXml).isXmlEqualToContentOf(new File("src/test/resources/formatted.xml"));
  /// ```
  ///
  /// @param expectedXml the XML `CharSequence` to which the actual `CharSequence` is to be compared to.
  /// @return `this` assertion object to chain other assertions.
  /// @throws NullPointerException if the given `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null` or is not the same XML as the given XML
  ///           `CharSequence`.
  /// @see <a href="https://github.com/xmlunit/user-guide/wiki">XML Unit</a>
  /// @see <a href="https://github.com/xmlunit/user-guide/wiki/Providing-Input-to-XMLUnit">XML Unit XML source input</a>
  /// @deprecated This assertion has some limitations, for example it does not handle tab vs space and would fail if
  ///             elements are the same but in a different order. The recommended approach is
  ///             [XML Unit](https://github.com/xmlunit/user-guide/wiki) which is able to deal with these limitations and provides
  ///             many more features like XPath support and schema validation.
  @Deprecated
  public SELF isXmlEqualTo(CharSequence expectedXml) {
    strings.assertXmlEqualsTo(info, actual, expectedXml);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is equal to the content of the given file.
  ///
  /// This is a handy shortcut that calls : `isXmlEqualTo(contentOf(xmlFile))`
  /// Example:
  /// ```java
  /// // You can easily compare your XML String to the content of an XML file, whatever how formatted they are.
  /// String oneLineXml = "<rings><bearer><name>Frodo</name><ring><name>one ring</name><createdBy>Sauron</createdBy></ring></bearer></rings>";
  /// assertThat(oneLineXml).isXmlEqualToContentOf(new File("src/test/resources/formatted.xml"));
  /// ```
  ///
  /// @param xmlFile the file to read the expected XML String to compare with actual `CharSequence`
  /// @return `this` assertion object to chain other assertions.
  /// @throws NullPointerException if the given `File` is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null` or is not the same XML as the content of
  ///           given `File`.
  @Deprecated
  public SELF isXmlEqualToContentOf(File xmlFile) {
    isXmlEqualTo(contentOf(xmlFile));
    return myself;
  }

  /// Do not use this method.
  ///
  /// @throws UnsupportedOperationException if this method is called.
  /// @deprecated Custom element Comparator is not supported for CharSequence comparison.
  @Override
  @Deprecated
  public final SELF usingElementComparator(Comparator<? super Character> customComparator) {
    throw new UnsupportedOperationException("custom element Comparator is not supported for CharSequence comparison");
  }

  /// Do not use this method.
  ///
  /// @throws UnsupportedOperationException if this method is called.
  /// @deprecated Custom element Comparator is not supported for CharSequence comparison.
  @Override
  @Deprecated
  public final SELF usingDefaultElementComparator() {
    throw new UnsupportedOperationException("custom element Comparator is not supported for CharSequence comparison");
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super ACTUAL> customComparator) {
    return usingComparator(customComparator, null);
  }

  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super ACTUAL> customComparator, String customComparatorDescription) {
    this.strings = new Strings(new ComparatorBasedComparisonStrategy(customComparator, customComparatorDescription));
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    this.strings = Strings.instance();
    return super.usingDefaultComparator();
  }

  @Override
  @CheckReturnValue
  public SELF inHexadecimal() {
    return super.inHexadecimal();
  }

  @Override
  @CheckReturnValue
  public SELF inBinary() {
    return super.inBinary();
  }

  /**
   * Use unicode character representation instead of standard representation in error messages.
   * <p>
   * It can be useful when comparing UNICODE characters - many unicode chars have duplicate characters assigned, it is
   * thus impossible to find differences from the standard error message:
   * <p>
   * With standard message:
   * <pre><code class='java'> assertThat("µµµ").contains("μμμ");
   *
   * java.lang.AssertionError:
   * Expecting:
   *   &lt;"µµµ"&gt;
   * to contain:
   *   &lt;"μμμ"&gt;</code></pre>
   *
   * With Hexadecimal message:
   * <pre><code class='java'> assertThat("µµµ").inUnicode().contains("μμμ");
   *
   * java.lang.AssertionError:
   * Expecting:
   *   &lt;&bsol;u00b5&bsol;u00b5&bsol;u00b5&gt;
   * to contain:
   *   &lt;&bsol;u03bc&bsol;u03bc&bsol;u03bc&gt;</code></pre>
   *
   * @return {@code this} assertion object.
   */
  @CheckReturnValue
  public SELF inUnicode() {
    info.useUnicodeRepresentation();
    return myself;
  }

  /// Verifies that the actual `CharSequence` is equal to the given one, ignoring whitespace differences
  ///
  /// Examples :
  /// ```java
  /// // assertions will pass
  /// assertThat("Game of Thrones").isEqualToIgnoringWhitespace("Game   of   Thrones")
  ///                              .isEqualToIgnoringWhitespace("  Game of   Thrones  ")
  ///                              .isEqualToIgnoringWhitespace("  Game of Thrones  ")
  ///                              .isEqualToIgnoringWhitespace("Gameof      Thrones")
  ///                              .isEqualToIgnoringWhitespace("Game of\tThrones")
  ///                              .isEqualToIgnoringWhitespace("GameofThrones");
  ///
  /// // assertion will fail
  /// assertThat("Game of Thrones").isEqualToIgnoringWhitespace("Game OF Thrones");
  /// ```
  ///
  /// This assertion behavior has changed in 2.8.0 to really ignore all whitespaces,
  /// the old behaviour has been kept in the better named [#isEqualToNormalizingWhitespace(CharSequence)].
  ///
  /// @param expected the given `CharSequence` to compare the actual `CharSequence` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not equal ignoring whitespace differences to the given
  ///           one.
  public SELF isEqualToIgnoringWhitespace(CharSequence expected) {
    strings.assertEqualsIgnoringWhitespace(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is not equal to the given one, ignoring whitespace differences.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(" my\tfoo bar ").isNotEqualToIgnoringWhitespace("myfoo");
  /// assertThat(" my\tfoo").isNotEqualToIgnoringWhitespace(" my bar");
  ///
  /// // assertions will fail
  /// assertThat("my      foo bar").isNotEqualToIgnoringWhitespace("my foo bar");
  /// assertThat("  my foo bar  ").isNotEqualToIgnoringWhitespace("my foo bar");
  /// assertThat(" my     foo bar ").isNotEqualToIgnoringWhitespace("my foo bar");
  /// assertThat(" my\tfoo bar ").isNotEqualToIgnoringWhitespace(" my foo bar");
  /// assertThat("my foo bar").isNotEqualToIgnoringWhitespace("   my foo bar   ");
  /// ```
  ///
  /// @param expected the given `CharSequence` to compare the actual `CharSequence` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is equal ignoring whitespace differences to the given
  ///           one.
  public SELF isNotEqualToIgnoringWhitespace(CharSequence expected) {
    strings.assertNotEqualsIgnoringWhitespace(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is equal to the given one, after the whitespace
  /// of both strings has been normalized.
  /// To be exact, the following rules are applied:
  ///
  /// - all leading and trailing whitespace of both actual and expected strings are ignored
  /// - any remaining whitespace (including non-breaking spaces), appearing within either string, is collapsed to a
  ///   single space before comparison
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("Game of Thrones").isEqualToNormalizingWhitespace("Game   of   Thrones")
  ///                              .isEqualToNormalizingWhitespace("Game of     Thrones")
  ///                              .isEqualToNormalizingWhitespace("Game     of Thrones")
  ///                              .isEqualToNormalizingWhitespace("  Game of Thrones  ")
  ///                              .isEqualToNormalizingWhitespace("  Game of   Thrones  ")
  ///                              .isEqualToNormalizingWhitespace("Game of\tThrones")
  ///                              .isEqualToNormalizingWhitespace("Game of Thrones");
  ///                              .isEqualToNormalizingWhitespace("Game\u00A0of Thrones");
  ///
  /// // assertions will fail
  /// assertThat("Game of Thrones").isEqualToNormalizingWhitespace("Game ofThrones");
  /// assertThat("Game of Thrones").isEqualToNormalizingWhitespace("Gameo fThrones");
  /// assertThat("Game of Thrones").isEqualToNormalizingWhitespace("Gameof Thrones");
  /// ```
  ///
  /// @param expected the given `CharSequence` to compare the actual `CharSequence` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not equal to the given one
  ///           after whitespace has been normalized.
  /// @since 2.8.0 / 3.8.0
  public SELF isEqualToNormalizingWhitespace(CharSequence expected) {
    strings.assertEqualsNormalizingWhitespace(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is not equal to the given one, after the whitespace
  /// of both strings has been normalized.
  /// To be exact, the following rules are applied:
  ///
  /// - all leading and trailing whitespace of both actual and expected strings are ignored
  /// - any remaining whitespace (including non-breaking spaces), appearing within either string, is collapsed to a
  ///   single space before comparison
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat(" my\tfoo").isNotEqualToNormalizingWhitespace(" my bar");
  /// assertThat(" my\tfoo bar ").isNotEqualToNormalizingWhitespace(" my foobar");
  ///
  /// // assertions will fail
  /// assertThat("my      foo bar").isNotEqualToNormalizingWhitespace("my foo bar");
  /// assertThat("  my foo bar  ").isNotEqualToNormalizingWhitespace("my foo bar");
  /// assertThat(" my     foo bar ").isNotEqualToNormalizingWhitespace("my foo bar");
  /// assertThat(" my\tfoo bar ").isNotEqualToNormalizingWhitespace(" my foo bar");
  /// assertThat("my foo bar").isNotEqualToNormalizingWhitespace("   my foo bar   ");
  /// ```
  ///
  /// @param expected the given `CharSequence` to compare the actual `CharSequence` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is equal to the given one
  ///           after whitespace has been normalized.
  /// @since 2.8.0 / 3.8.0
  public SELF isNotEqualToNormalizingWhitespace(CharSequence expected) {
    strings.assertNotEqualsNormalizingWhitespace(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is equal to the given one, after the punctuation
  /// of both strings has been normalized.
  ///
  /// To be exact, the following rules are applied:
  ///
  /// - All punctuation of actual and expected strings are ignored and whitespaces (including non-breaking spaces) are
  ///   normalized
  /// - Punctuation is any of the following character **`` !"#$%&'()*+,-./:;<=>?@[\]^_`{|}~ ``**
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("Game'of'Thrones").isEqualToNormalizingPunctuationAndWhitespace("GameofThrones")
  /// assertThat("Game of Throne's").isEqualToNormalizingPunctuationAndWhitespace("Game of Thrones")
  /// assertThat(":Game of Thrones:").isEqualToNormalizingPunctuationAndWhitespace("Game of Thrones")
  /// assertThat(":Game-of-Thrones:").isEqualToNormalizingPunctuationAndWhitespace("Game of Thrones")
  /// assertThat("Game of Thrones?").isEqualToNormalizingPunctuationAndWhitespace("Game of Thrones")
  /// assertThat("Game of Thrones!!!").isEqualToNormalizingPunctuationAndWhitespace("Game of Thrones")
  /// assertThat("Game of  {{(!)}}    Thrones!!!").isEqualToNormalizingPunctuationAndWhitespace("Game of Thrones")
  /// assertThat("{(Game)-(of)-(Thrones)!!!}").isEqualToNormalizingPunctuationAndWhitespace("GameofThrones");
  ///
  /// // assertions will fail
  /// assertThat("Game-of-Thrones").isEqualToNormalizingPunctuationAndWhitespace("Game of Thrones");
  /// assertThat("{Game:of:Thrones}").isEqualToNormalizingPunctuationAndWhitespace("Game of Thrones");
  /// assertThat("{(Game)-(of)-(Thrones)!!!}").isEqualToNormalizingPunctuationAndWhitespace("Game of Thrones");
  /// ```
  ///
  /// @param expected the given `CharSequence` to compare the actual `CharSequence` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not equal to the given one
  ///           after punctuation have been normalized.
  /// @since 3.16.0
  public SELF isEqualToNormalizingPunctuationAndWhitespace(CharSequence expected) {
    strings.assertEqualsNormalizingPunctuationAndWhitespace(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is a substring of the given one (opposite assertion of
  /// [contains(CharSequence cs)][#contains(CharSequence...)].
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("Lego").isSubstringOf("Legolas");
  /// assertThat("Legolas").isSubstringOf("Legolas");
  ///
  /// // assertion will fail
  /// assertThat("Frodo").isSubstringOf("Frod");
  /// ```
  ///
  /// @param sequence the sequence that is expected to contain actual.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not a substring of the given parameter.
  public SELF isSubstringOf(CharSequence sequence) {
    strings.assertIsSubstringOf(info, actual, sequence);
    return myself;
  }

  /// Verifies that the actual `CharSequence` contains the given regular expression.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").containsPattern("Fr.d");
  ///
  /// // assertion will fail
  /// assertThat("Frodo").containsPattern("Frodod");
  /// ```
  ///
  /// @param regex the regular expression to find in the actual `CharSequence`.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given pattern is `null`.
  /// @throws java.util.regex.PatternSyntaxException if the regular expression's syntax is invalid.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the given regular expression cannot be found in the actual `CharSequence`.
  public SELF containsPattern(CharSequence regex) {
    strings.assertContainsPattern(info, actual, regex);
    return myself;
  }

  /// Verifies that the actual `CharSequence` contains the given regular expression pattern, then accepts the given
  /// `Consumer<Matcher>` for further verification on the matcher.
  ///
  /// Example :
  /// ```java
  /// // assertion succeeds:
  /// assertThat("Frodo").containsPatternSatisfying(".o(.o)", matcher -> assertThat(matcher.group(1)).isEqualTo("do"));
  /// ```
  ///
  /// @param regex the regular expression to find in the actual `CharSequence`.
  /// @param matchSatisfies a consumer for further verifying the Matcher.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given pattern is `null`.
  /// @throws java.util.regex.PatternSyntaxException if the regular expression's syntax is invalid.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the given regular expression cannot be found in the actual `CharSequence`.
  public SELF containsPatternSatisfying(CharSequence regex, Consumer<Matcher> matchSatisfies) {
    return internalContainsPatternSatisfying(Pattern.compile(regex.toString()), matchSatisfies);
  }

  /// Verifies that the actual `CharSequence` contains the given regular expression pattern.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").containsPattern(Pattern.compile("Fr.d"));
  ///
  /// // assertion will fail
  /// assertThat("Frodo").containsPattern(Pattern.compile("Frodod"));
  /// ```
  ///
  /// @param pattern the regular expression to find in the actual `CharSequence`.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given pattern is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the given regular expression cannot be found in the actual `CharSequence`.
  public SELF containsPattern(Pattern pattern) {
    strings.assertContainsPattern(info, actual, pattern);
    return myself;
  }

  /// Verifies that the actual `CharSequence` contains the given regular expression pattern, then accepts the given
  /// `Consumer<Matcher>` for further verification on the matcher.
  ///
  /// Example :
  /// ```java
  /// Pattern pattern = Pattern.compile(".o(.o)");
  ///
  /// // assertion succeeds:
  /// assertThat("Frodo").containsPatternSatisfying(pattern, matcher -> assertThat(matcher.group(1)).isEqualTo("do"));
  /// ```
  ///
  /// @param pattern the regular expression to find in the actual `CharSequence`.
  /// @param matchSatisfies a consumer for further verifying the Matcher.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given pattern is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the given regular expression cannot be found in the actual `CharSequence`.
  public SELF containsPatternSatisfying(Pattern pattern, Consumer<Matcher> matchSatisfies) {
    return internalContainsPatternSatisfying(pattern, matchSatisfies);
  }

  private SELF internalContainsPatternSatisfying(Pattern pattern, Consumer<Matcher> matchSatisfies) {
    Matcher matcher = pattern.matcher(actual);
    strings.assertContainsPattern(info, actual, matcher);
    matchSatisfies.accept(matcher);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is equals to another
  /// `CharSequence` after normalizing new line characters
  /// (i.e. '\\r\\n' == '\\n').
  ///
  /// This assertion will succeed:
  /// ```java
  /// String bookName = "Lord of the Rings\r\n";
  /// assertThat(bookName).isEqualToNormalizingNewlines("Lord of the Rings\n");
  /// ```
  ///
  /// Whereas this assertion will fail:
  /// ```java
  /// String singleLine = "\n";
  /// assertThat(singleLine).isEqualToNormalizingNewlines("");
  /// ```
  ///
  /// @param expected the given `CharSequence` to compare the actual `CharSequence` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` and the given `CharSequence` are different
  ///           after new lines are normalized.
  /// @since 2.7.0 / 3.7.0
  public SELF isEqualToNormalizingNewlines(CharSequence expected) {
    strings.assertIsEqualToNormalizingNewlines(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is equal to the given one after both strings new lines (\\n, \\r\\n) have
  /// been removed.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("Some textWith new lines").isEqualToIgnoringNewLines("Some text\nWith new lines")
  ///                                      .isEqualToIgnoringNewLines("Some text\r\nWith new lines")
  ///                                      .isEqualToIgnoringNewLines("Some text\n\nWith new lines");
  ///
  /// assertThat("Some text\nWith new lines").isEqualToIgnoringNewLines("Some text\nWith new lines")
  ///                                        .isEqualToIgnoringNewLines("Some text\r\nWith new lines")
  ///                                        .isEqualToIgnoringNewLines("Some text\n\nWith new lines");
  ///
  /// // assertions will fail
  /// assertThat("Some text\nWith new lines").isEqualToIgnoringNewLines("Some text With new lines");
  /// assertThat("Some text\r\nWith new lines").isEqualToIgnoringNewLines("Some text With new lines");
  /// ```
  ///
  /// @param expected the given `CharSequence` to compare the actual `CharSequence` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not equal to the given one after new lines have been
  ///           removed.
  public SELF isEqualToIgnoringNewLines(CharSequence expected) {
    strings.assertIsEqualToIgnoringNewLines(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is a lowercase `CharSequence` by comparing it to
  /// a lowercase `actual` built with [String#toLowerCase()].
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("lego").isLowerCase();
  /// assertThat("").isLowerCase();
  /// assertThat(" ").isLowerCase();
  /// assertThat(".").isLowerCase();
  /// assertThat("7").isLowerCase();
  /// assertThat("a.7").isLowerCase();
  ///
  /// // assertions will fail
  /// assertThat("Lego").isLowerCase();
  /// assertThat("LEGO").isLowerCase();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not lowercase.
  /// @see #isMixedCase()
  /// @see #isUpperCase()
  public SELF isLowerCase() {
    strings.assertLowerCase(info, actual);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is a mixed case `CharSequence`, i.e.,
  /// neither uppercase nor lowercase.
  ///
  /// If actual is empty or contains only case-independent characters, the assertion will pass.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("Capitalized").isMixedCase();
  /// assertThat("camelCase").isMixedCase();
  /// assertThat("rAndOMcAse1234").isMixedCase();
  /// assertThat("1@3$567").isMixedCase();
  /// assertThat("").isMixedCase();
  ///
  /// // assertions will fail
  /// assertThat("I AM GROOT!").isMixedCase();
  /// assertThat("please be quiet").isMixedCase();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not mixed case.
  /// @see #isLowerCase()
  /// @see #isUpperCase()
  /// @since 3.21.0
  public SELF isMixedCase() {
    strings.assertMixedCase(info, actual);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is an uppercase `CharSequence` by comparing it to
  /// an uppercase `actual` built with [String#toUpperCase()].
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("LEGO").isUpperCase();
  /// assertThat("").isUpperCase();
  /// assertThat(" ").isUpperCase();
  /// assertThat(".").isUpperCase();
  /// assertThat("7").isUpperCase();
  /// assertThat("A.7").isUpperCase();
  ///
  /// // assertions will fail
  /// assertThat("Lego").isUpperCase();
  /// assertThat("lego").isUpperCase();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not uppercase.
  /// @see #isLowerCase()
  /// @see #isMixedCase()
  public SELF isUpperCase() {
    strings.assertUpperCase(info, actual);
    return myself;
  }

  /**
   * Verifies that the actual {@code CharSequence} is equal to the given one after they have been normalized
   * according to the {@link Normalizer.Form#NFC} form, which is a canonical decomposition followed by canonical composition.
   * <p>
   * Example:
   * <pre><code class='java'> // assertions succeed:
   *
   * // Ä = &#92;u00C4 - Ä = &#92;u0041&#92;u0308
   * assertThat(&quot;Ä&quot;).isEqualToNormalizingUnicode(&quot;Ä&quot;);
   * assertThat(&quot;&#92;u00C4&quot;).isEqualToNormalizingUnicode(&quot;&#92;u0041&#92;u0308&quot;);
   *
   * // Amélie = u0041&#92;u006d&#92;u00e9&#92;u006c&#92;u0069&#92;u0065 - Amélie = &#92;u0041&#92;u006d&#92;u0065&#92;u0301&#92;u006c&#92;u0069&#92;u0065
   * assertThat(&quot;Amélie&quot;).isEqualToNormalizingUnicode(&quot;Amélie&quot;);
   *
   * // assertions fail:
   * assertThat(&quot;ñ&quot;).isEqualToNormalizingUnicode(&quot;n&quot;);
   * assertThat(&quot;Ä&quot;).isEqualToNormalizingUnicode(&quot;b&quot;);</code></pre>
   *
   * @param expected the given {@code CharSequence} to compare the actual {@code CharSequence} to.
   * @return {@code this} assertion object.
   * @throws AssertionError if the actual {@code CharSequence} is not equal to the given one
   *           after both strings have been normalized to according to the {@link Normalizer.Form#NFC} form .
   * @throws NullPointerException if the actual {@code CharSequence} is not null and the given is.
   * @since 3.19.0
   */
  public SELF isEqualToNormalizingUnicode(CharSequence expected) {
    strings.assertEqualsToNormalizingUnicode(info, actual, expected);
    return myself;
  }

  /// Verifies that the actual `CharSequence` is alphabetic by checking it against the `\p{Alpha}+` regex pattern
  /// POSIX character classes (US-ASCII only).
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("lego").isAlphabetic();
  /// assertThat("a").isAlphabetic();
  /// assertThat("Lego").isAlphabetic();
  ///
  /// // assertions will fail
  /// assertThat("1").isAlphabetic();
  /// assertThat(" ").isAlphabetic();
  /// assertThat("").isAlphabetic();
  /// assertThat("L3go").isAlphabetic();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not alphabetic.
  /// @see <a href="https://docs.oracle.com/javase/8/docs/api/java/util/regex/Pattern.html">java.util.regex.Pattern</a>
  public SELF isAlphabetic() {
    isNotNull();
    if (!Pattern.matches("\\p{Alpha}+", actual)) throwAssertionError(shouldBeAlphabetic(actual));
    return myself;
  }

  /// Verifies that the actual `CharSequence` is alphanumeric by checking it against the `\p{Alnum}+` regex pattern
  /// POSIX character classes (US-ASCII only).
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("lego").isAlphanumeric();
  /// assertThat("a1").isAlphanumeric();
  /// assertThat("L3go").isAlphanumeric();
  ///
  /// // assertions will fail
  /// assertThat("!").isAlphanumeric();
  /// assertThat("").isAlphanumeric();
  /// assertThat(" ").isAlphanumeric();
  /// assertThat("L3go!").isAlphanumeric();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not alphanumeric.
  /// @see <a href="https://docs.oracle.com/javase/8/docs/api/java/util/regex/Pattern.html">java.util.regex.Pattern</a>
  public SELF isAlphanumeric() {
    isNotNull();
    if (!Pattern.matches("\\p{Alnum}+", actual)) throwAssertionError(shouldBeAlphanumeric(actual));
    return myself;
  }

  /// Verifies that the actual `CharSequence` is ASCII by checking it against the `\p{ASCII}+` regex pattern
  /// POSIX character classes (US-ASCII only).
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("lego").isASCII();
  /// assertThat("a1").isASCII();
  /// assertThat("L3go").isASCII();
  ///
  /// // assertions will fail
  /// assertThat("").isASCII();
  /// assertThat("♪").isASCII();
  /// assertThat("\u2303").isASCII();
  /// assertThat("L3go123\u230300abc").isASCII();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not ASCII.
  /// @see <a href="https://docs.oracle.com/javase/8/docs/api/java/util/regex/Pattern.html">java.util.regex.Pattern</a>
  public SELF isASCII() {
    isNotNull();
    if (!Pattern.matches("\\p{ASCII}+", actual)) throwAssertionError(shouldBeASCII(actual));
    return myself;
  }

  /// Verifies that the actual `CharSequence` is hexadecimal by checking it against the `\p{XDigit}+` regex pattern
  /// POSIX character classes (US-ASCII only).
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("A").isHexadecimal();
  /// assertThat("2").isHexadecimal();
  ///
  /// // assertions will fail
  /// assertThat("!").isHexadecimal();
  /// assertThat("").isHexadecimal();
  /// assertThat(" ").isHexadecimal();
  /// assertThat("Z").isHexadecimal();
  /// assertThat("L3go!").isHexadecimal();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not hexadecimal.
  /// @see <a href="https://docs.oracle.com/javase/8/docs/api/java/util/regex/Pattern.html">java.util.regex.Pattern</a>
  public SELF isHexadecimal() {
    isNotNull();
    if (!Pattern.matches("\\p{XDigit}+", actual)) throwAssertionError(shouldBeHexadecimal(actual));
    return myself;
  }

  /// Verifies that the actual `CharSequence` is printable by checking it against the `\p{Print}+` regex pattern
  /// POSIX character classes (US-ASCII only).
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("2").isPrintable();
  /// assertThat("a").isPrintable();
  /// assertThat("~").isPrintable();
  /// assertThat("").isPrintable();
  ///
  /// // assertions will fail
  /// assertThat("\t").isPrintable();
  /// assertThat("§").isPrintable();
  /// assertThat("©").isPrintable();
  /// assertThat("\n").isPrintable();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not printable.
  /// @see <a href="https://docs.oracle.com/javase/8/docs/api/java/util/regex/Pattern.html">java.util.regex.Pattern</a>
  public SELF isPrintable() {
    isNotNull();
    if (!Pattern.matches("\\p{Print}+", actual)) throwAssertionError(shouldBePrintable(actual));
    return myself;
  }

  /// Verifies that the actual `CharSequence` is visible by checking it against the `\p{Graph}+` regex pattern
  /// POSIX character classes (US-ASCII only).
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("2").isVisible();
  /// assertThat("a").isVisible();
  /// assertThat(".").isVisible();
  ///
  /// // assertions will fail
  /// assertThat("\t").isVisible();
  /// assertThat("\n").isVisible();
  /// assertThat("").isVisible();
  /// assertThat(" ").isVisible();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not visible.
  /// @see <a href="https://docs.oracle.com/javase/8/docs/api/java/util/regex/Pattern.html">java.util.regex.Pattern</a>
  public SELF isVisible() {
    isNotNull();
    if (!Pattern.matches("\\p{Graph}+", actual)) throwAssertionError(shouldBeVisible(actual));
    return myself;
  }

  /// Verifies that the actual `CharSequence` does not start with whitespaces (as per
  /// [Character#isWhitespace(int)] definition), it also checks it is not null as a prerequisite.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed:
  /// assertThat("abc").doesNotStartWithWhitespaces();
  /// assertThat("abc  ").doesNotStartWithWhitespaces();
  /// assertThat("abc\t\t").doesNotStartWithWhitespaces();
  /// assertThat("").doesNotStartWithWhitespaces();
  ///
  /// // assertions fail:
  /// assertThat("  abc").doesNotStartWithWhitespaces();
  /// assertThat("  abc  ").doesNotStartWithWhitespaces();
  /// assertThat("\r\nabc").doesNotStartWithWhitespaces();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` starts with whitespace or is null.
  /// @see Character#isWhitespace(int)
  /// @since 3.26.0
  public SELF doesNotStartWithWhitespaces() {
    isNotNull();
    if (actual.length() > 0 && isWhitespace(actual.codePoints().findFirst().getAsInt()))
      throwAssertionError(shouldNotStartWithWhitespaces(actual));
    return myself;
  }

  /// Verifies that the actual `CharSequence` does not end with whitespaces (as per
  /// [Character#isWhitespace(int)] definition), it also checks it is not null as a prerequisite.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed:
  /// assertThat("abc").doesNotEndWithWhitespaces();
  /// assertThat("  abc").doesNotEndWithWhitespaces();
  /// assertThat("\t\tabc").doesNotEndWithWhitespaces();
  /// assertThat("").doesNotEndWithWhitespaces();
  ///
  /// // assertions fail:
  /// assertThat("abc  ").doesNotEndWithWhitespaces();
  /// assertThat("  abc  ").doesNotEndWithWhitespaces();
  /// assertThat("abc\r\n").doesNotEndWithWhitespaces();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` ends with whitespace or is null.
  /// @see Character#isWhitespace(int)
  /// @since 3.26.0
  public SELF doesNotEndWithWhitespaces() {
    isNotNull();
    if (actual.length() > 0 && Character.isWhitespace(actual.codePoints().reduce((v1, v2) -> v2).getAsInt()))
      throwAssertionError(shouldNotEndWithWhitespaces(actual));
    return myself;
  }

  private static boolean isBlank(CharSequence actual) {
    return isNullOrEmpty(actual) || strictlyContainsWhitespaces(actual);
  }

  private static boolean containsOnlyWhitespaces(CharSequence actual) {
    return !isNullOrEmpty(actual) && strictlyContainsWhitespaces(actual);
  }

  private static boolean containsWhitespaces(CharSequence actual) {
    return !isNullOrEmpty(actual) && containsOneOrMoreWhitespaces(actual);
  }

  private static boolean isNullOrEmpty(CharSequence actual) {
    return actual == null || actual.length() == 0;
  }

  private static boolean strictlyContainsWhitespaces(CharSequence actual) {
    return actual.chars().allMatch(Character::isWhitespace);
  }

  private static boolean containsOneOrMoreWhitespaces(CharSequence actual) {
    return actual.chars().anyMatch(Character::isWhitespace);
  }

}
