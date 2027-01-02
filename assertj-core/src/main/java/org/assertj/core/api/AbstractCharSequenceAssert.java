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

import static java.lang.Character.isDigit;
import static java.lang.Character.isWhitespace;
import static java.util.Arrays.stream;
import static java.util.Locale.ROOT;
import static java.util.Objects.requireNonNull;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toCollection;
import static java.util.stream.Collectors.toMap;
import static org.assertj.core.error.ShouldBeASCII.shouldBeASCII;
import static org.assertj.core.error.ShouldBeAlphabetic.shouldBeAlphabetic;
import static org.assertj.core.error.ShouldBeAlphanumeric.shouldBeAlphanumeric;
import static org.assertj.core.error.ShouldBeBlank.shouldBeBlank;
import static org.assertj.core.error.ShouldBeEmpty.shouldBeEmpty;
import static org.assertj.core.error.ShouldBeEqualIgnoringNewLineDifferences.shouldBeEqualIgnoringNewLineDifferences;
import static org.assertj.core.error.ShouldBeEqualIgnoringNewLines.shouldBeEqualIgnoringNewLines;
import static org.assertj.core.error.ShouldBeEqualIgnoringWhitespace.shouldBeEqualIgnoringWhitespace;
import static org.assertj.core.error.ShouldBeEqualNormalizingPunctuationAndWhitespace.shouldBeEqualNormalizingPunctuationAndWhitespace;
import static org.assertj.core.error.ShouldBeEqualNormalizingUnicode.shouldBeEqualNormalizingUnicode;
import static org.assertj.core.error.ShouldBeEqualNormalizingWhitespace.shouldBeEqualNormalizingWhitespace;
import static org.assertj.core.error.ShouldBeHexadecimal.shouldBeHexadecimal;
import static org.assertj.core.error.ShouldBeLowerCase.shouldBeLowerCase;
import static org.assertj.core.error.ShouldBeMixedCase.shouldBeMixedCase;
import static org.assertj.core.error.ShouldBeNullOrEmpty.shouldBeNullOrEmpty;
import static org.assertj.core.error.ShouldBePrintable.shouldBePrintable;
import static org.assertj.core.error.ShouldBeSubstring.shouldBeSubstring;
import static org.assertj.core.error.ShouldBeUpperCase.shouldBeUpperCase;
import static org.assertj.core.error.ShouldBeVisible.shouldBeVisible;
import static org.assertj.core.error.ShouldContainAnyOf.shouldContainAnyOf;
import static org.assertj.core.error.ShouldContainCharSequence.containsIgnoringNewLines;
import static org.assertj.core.error.ShouldContainCharSequence.shouldContain;
import static org.assertj.core.error.ShouldContainCharSequence.shouldContainIgnoringCase;
import static org.assertj.core.error.ShouldContainCharSequence.shouldContainIgnoringWhitespaces;
import static org.assertj.core.error.ShouldContainCharSequenceOnlyOnce.shouldContainOnlyOnce;
import static org.assertj.core.error.ShouldContainOneOrMoreWhitespaces.shouldContainOneOrMoreWhitespaces;
import static org.assertj.core.error.ShouldContainOnlyDigits.shouldContainOnlyDigits;
import static org.assertj.core.error.ShouldContainOnlyWhitespaces.shouldContainOnlyWhitespaces;
import static org.assertj.core.error.ShouldContainPattern.shouldContainPattern;
import static org.assertj.core.error.ShouldContainSequenceOfCharSequence.shouldContainSequence;
import static org.assertj.core.error.ShouldContainSubsequenceOfCharSequence.shouldContainSubsequence;
import static org.assertj.core.error.ShouldEndWith.shouldEndWith;
import static org.assertj.core.error.ShouldEndWithIgnoringCase.shouldEndWithIgnoringCase;
import static org.assertj.core.error.ShouldHaveSameSizeAs.shouldHaveSameSizeAs;
import static org.assertj.core.error.ShouldHaveSizeGreaterThan.shouldHaveSizeGreaterThan;
import static org.assertj.core.error.ShouldHaveSizeGreaterThanOrEqualTo.shouldHaveSizeGreaterThanOrEqualTo;
import static org.assertj.core.error.ShouldHaveSizeLessThan.shouldHaveSizeLessThan;
import static org.assertj.core.error.ShouldHaveSizeLessThanOrEqualTo.shouldHaveSizeLessThanOrEqualTo;
import static org.assertj.core.error.ShouldMatchPattern.shouldMatch;
import static org.assertj.core.error.ShouldNotBeBlank.shouldNotBeBlank;
import static org.assertj.core.error.ShouldNotBeEmpty.shouldNotBeEmpty;
import static org.assertj.core.error.ShouldNotBeEqualIgnoringCase.shouldNotBeEqualIgnoringCase;
import static org.assertj.core.error.ShouldNotBeEqualIgnoringWhitespace.shouldNotBeEqualIgnoringWhitespace;
import static org.assertj.core.error.ShouldNotBeEqualNormalizingWhitespace.shouldNotBeEqualNormalizingWhitespace;
import static org.assertj.core.error.ShouldNotContainAnyWhitespaces.shouldNotContainAnyWhitespaces;
import static org.assertj.core.error.ShouldNotContainCharSequence.shouldNotContain;
import static org.assertj.core.error.ShouldNotContainCharSequence.shouldNotContainIgnoringCase;
import static org.assertj.core.error.ShouldNotContainOnlyWhitespaces.shouldNotContainOnlyWhitespaces;
import static org.assertj.core.error.ShouldNotContainPattern.shouldNotContainPattern;
import static org.assertj.core.error.ShouldNotContainSequenceOfCharSequence.shouldNotContainSequence;
import static org.assertj.core.error.ShouldNotContainSubsequenceOfCharSequence.shouldNotContainSubsequence;
import static org.assertj.core.error.ShouldNotEndWith.shouldNotEndWith;
import static org.assertj.core.error.ShouldNotEndWithIgnoringCase.shouldNotEndWithIgnoringCase;
import static org.assertj.core.error.ShouldNotEndWithWhitespaces.shouldNotEndWithWhitespaces;
import static org.assertj.core.error.ShouldNotMatchPattern.shouldNotMatch;
import static org.assertj.core.error.ShouldNotStartWith.shouldNotStartWith;
import static org.assertj.core.error.ShouldNotStartWithIgnoringCase.shouldNotStartWithIgnoringCase;
import static org.assertj.core.error.ShouldNotStartWithWhitespaces.shouldNotStartWithWhitespaces;
import static org.assertj.core.error.ShouldStartWith.shouldStartWith;
import static org.assertj.core.error.ShouldStartWithIgnoringCase.shouldStartWithIgnoringCase;
import static org.assertj.core.internal.ArrayElementsAssertions.assertIsArray;
import static org.assertj.core.internal.CommonValidations.arrayOfValuesToLookForIsEmpty;
import static org.assertj.core.internal.CommonValidations.arrayOfValuesToLookForIsNull;
import static org.assertj.core.internal.CommonValidations.checkLineCounts;
import static org.assertj.core.internal.CommonValidations.checkSizeBetween;
import static org.assertj.core.internal.CommonValidations.checkSizes;
import static org.assertj.core.internal.CommonValidations.hasSameSizeAsCheck;
import static org.assertj.core.util.IterableUtil.toArray;

import java.io.IOException;
import java.io.LineNumberReader;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.error.ShouldBeEqualIgnoringCase;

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
///          "[Emulating 'self types' using Java Generics to simplify fluent API implementation](https://bit.ly/1IZIRcY)" for
///          more details.
/// @param <ACTUAL> the type of the "actual" value.
public abstract class AbstractCharSequenceAssert<SELF extends AbstractCharSequenceAssert<SELF, ACTUAL>, ACTUAL extends CharSequence>
    extends AbstractAssertWithComparator<SELF, ACTUAL> implements EnumerableAssert<SELF, Character> {

  private static final Set<Character> NON_BREAKING_SPACES = Set.of('\u00A0', '\u2007', '\u202F');
  private static final String PUNCTUATION_REGEX = "\\p{Punct}";

  /// Creates a new character sequence assertion.
  ///
  /// @param actual the actual value to verify
  /// @param selfType the type of the concrete assertion
  protected AbstractCharSequenceAssert(ACTUAL actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the actual `CharSequence` is empty, i.e., it has a length of 0, or is `null`.
  ///
  /// If you do not want to accept a `null` value, use
  /// [org.assertj.core.api.AbstractCharSequenceAssert#isEmpty()] instead.
  ///
  /// Both of these assertions succeeds:
  /// ```java
  /// String emptyString = ""
  /// assertThat(emptyString).isNullOrEmpty();
  ///
  /// String nullString = null;
  /// assertThat(nullString).isNullOrEmpty();
  /// ```
  ///
  /// Whereas these assertions fail:
  /// ```java
  /// assertThat("a").isNullOrEmpty();
  /// assertThat("   ").isNullOrEmpty();
  /// ```
  ///
  /// @throws AssertionError if the actual `CharSequence` has a non-zero length.
  @Override
  public void isNullOrEmpty() {
    executeAssertion(() -> assertNullOrEmpty());
  }

  /// Verifies that the actual `CharSequence` is empty, i.e., it has a length of 0 and is not `null`.
  ///
  /// If you want to accept a `null` value as well as a 0 length, use
  /// [org.assertj.core.api.AbstractCharSequenceAssert#isNullOrEmpty()] instead.
  ///
  /// This assertion succeeds:
  /// ```java
  /// String emptyString = ""
  /// assertThat(emptyString).isEmpty();
  /// ```
  ///
  /// Whereas these assertions fail:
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
    executeAssertion(() -> assertEmpty());
  }

  /// Verifies that the actual `CharSequence` is not empty, i.e., is not `null` and has a length of 1 or
  /// more.
  ///
  /// This assertion succeeds:
  /// ```java
  /// String bookName = "A Game of Thrones"
  /// assertThat(bookName).isNotEmpty();
  /// ```
  ///
  /// Whereas these assertions fail:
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
    return executeAssertion(() -> assertNotEmpty());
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
    return executeAssertion(this::assertBlank);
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
    return executeAssertion(this::assertNotBlank);
  }

  private void assertNotBlank() {
    if (isBlank(actual)) throw assertionError(shouldNotBeBlank(actual));
  }

  /// Verifies that the actual `CharSequence` contains one or more whitespace characters (according to
  /// [Character#isWhitespace(char)]).
  ///
  /// These assertions succeed:
  /// ```java
  /// assertThat(" ").containsWhitespaces();
  /// assertThat("a b").containsWhitespaces();
  /// assertThat(" c ").containsWhitespaces();
  /// ```
  ///
  /// Whereas these assertions fail:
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
    return executeAssertion(this::assertContainsWhitespaces);
  }

  private void assertContainsWhitespaces() {
    if (!containsWhitespaces(actual)) throw assertionError(shouldContainOneOrMoreWhitespaces(actual));
  }

  /// Verifies that the actual `CharSequence` consists of one or more whitespace characters (according to
  /// [Character#isWhitespace(char)]).
  ///
  /// These assertions succeed:
  /// ```java
  /// assertThat(" ").containsOnlyWhitespaces();
  /// assertThat("    ").containsOnlyWhitespaces();
  /// ```
  ///
  /// Whereas these assertions fail:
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
    return executeAssertion(this::assertContainsOnlyWhitespaces);
  }

  private void assertContainsOnlyWhitespaces() {
    if (!containsOnlyWhitespaces(actual)) throw assertionError(shouldContainOnlyWhitespaces(actual));
  }

  /// Verifies that the actual `CharSequence` is either `null`, empty or does not contain any whitespace characters
  /// (according to [Character#isWhitespace(char)]).
  ///
  /// These assertions succeed:
  /// ```java
  /// assertThat("a").doesNotContainAnyWhitespaces();
  /// assertThat("").doesNotContainAnyWhitespaces();
  /// assertThat("ab").doesNotContainAnyWhitespaces();
  ///
  /// String nullString = null;
  /// assertThat(nullString).doesNotContainAnyWhitespaces();
  /// ```
  ///
  /// Whereas these assertions fail:
  /// ```java
  /// assertThat(" ").doesNotContainAnyWhitespaces();
  /// assertThat(" a").doesNotContainAnyWhitespaces();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` contains one or more whitespace characters.
  /// @since 3.11.0
  public SELF doesNotContainAnyWhitespaces() {
    return executeAssertion(this::assertDoesNotContainAnyWhitespaces);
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
  /// These assertions succeed:
  /// ```java
  /// assertThat("a").doesNotContainOnlyWhitespaces();
  /// assertThat("").doesNotContainOnlyWhitespaces();
  /// assertThat(" b").doesNotContainOnlyWhitespaces();
  /// assertThat(" c ").doesNotContainOnlyWhitespaces();
  /// String nullString = null;
  /// assertThat(nullString).doesNotContainOnlyWhitespaces();
  /// ```
  ///
  /// Whereas these assertions fail:
  /// ```java
  /// assertThat(" ").doesNotContainOnlyWhitespaces();
  /// assertThat("    ").doesNotContainOnlyWhitespaces();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is blank.
  /// @since 2.9.0 / 3.9.0
  public SELF doesNotContainOnlyWhitespaces() {
    return executeAssertion(this::assertDoesNotContainOnlyWhitespaces);
  }

  private void assertDoesNotContainOnlyWhitespaces() {
    if (containsOnlyWhitespaces(actual)) throw assertionError(shouldNotContainOnlyWhitespaces(actual));
  }

  /// Verifies that the actual `CharSequence` has the expected length using the `length()` method.
  ///
  /// This assertion succeeds:
  /// ```java
  /// String bookName = "A Game of Thrones"
  /// assertThat(bookName).hasSize(17);
  /// ```
  ///
  /// Whereas this assertion fails:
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
    return executeAssertion(() -> assertHasSize(expected));
  }

  /// Verifies that the actual `CharSequence` has a length less than the given value using the `length()` method.
  ///
  /// This assertion succeeds:
  /// ```java
  /// assertThat("abc").hasSizeLessThan(4);
  /// ```
  ///
  /// Whereas this assertion fails:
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
    return executeAssertion(() -> assertHasSizeLessThan(expected));
  }

  /// Verifies that the actual `CharSequence` has a length less than or equal to the given value using the `length()`
  /// method.
  ///
  /// This assertion succeeds:
  /// ```java
  /// assertThat("abc").hasSizeLessThanOrEqualTo(3);
  /// ```
  ///
  /// Whereas this assertion fails:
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
    return executeAssertion(() -> assertHasSizeLessThanOrEqualTo(expected));
  }

  /// Verifies that the actual `CharSequence` has a length greater than the given value using the `length()` method.
  ///
  /// This assertion succeeds:
  /// ```java
  /// assertThat("abcs").hasSizeGreaterThan(2);
  /// ```
  ///
  /// Whereas this assertion fails:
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
    return executeAssertion(() -> assertHasSizeGreaterThan(expected));
  }

  /// Verifies that the actual `CharSequence` has a length greater than or equal to the given value using the `length()`
  /// method.
  ///
  /// This assertion succeeds:
  /// ```java
  /// assertThat("abc").hasSizeGreaterThanOrEqualTo(3);
  /// ```
  ///
  /// Whereas this assertion fails:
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
    return executeAssertion(() -> assertHasSizeGreaterThanOrEqualTo(expected));
  }

  /// Verifies that the actual `CharSequence` has length between the given boundaries (inclusive)
  /// using the `length()` method.
  ///
  /// This assertion succeeds:
  /// ```java
  /// String bookName = "A Game of Thrones"
  /// assertThat(bookName).hasSizeBetween(5, 25);
  /// assertThat(bookName).hasSizeBetween(16, 17);
  /// ```
  ///
  /// Whereas this assertion fails:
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
    return executeAssertion(() -> assertHasSizeBetween(lowerBoundary, higherBoundary));
  }

  /// Verifies that the actual `CharSequence` has the expected line count.
  ///
  /// A line is considered to be _terminated_ by any one of a line feed (`'\n'`), a carriage return (`'\r'`),
  /// or a carriage return followed immediately by a linefeed (see [java.io.LineNumberReader]).
  ///
  /// This assertion succeeds:
  /// ```java
  /// String multiLine = "First line\n" +
  ///                    "Last line";
  /// assertThat(multiLine).hasLineCount(2);
  /// ```
  ///
  /// Whereas this assertion fails:
  /// ```java
  /// String bookName = "A Clash of Kings";
  /// assertThat(bookName).hasLineCount(3);
  /// ```
  ///
  /// @param expectedLineCount the expected line count of the actual `CharSequence`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual line count is not equal to the expected one.
  public SELF hasLineCount(int expectedLineCount) {
    return executeAssertion(() -> assertHasLineCount(expectedLineCount));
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
    return executeAssertion(() -> assertHasSameSizeAs(other));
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
    return executeAssertion(() -> assertHasSameSizeAs(other));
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
    return executeAssertion(() -> assertHasSameSizeAs(other));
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
    return executeAssertion(() -> assertEqualsIgnoringCase(expected));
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
    return executeAssertion(() -> assertNotEqualsIgnoringCase(expected));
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
    return executeAssertion(() -> assertContainsOnlyDigits());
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
    return executeAssertion(() -> assertContainsOnlyOnce(sequence));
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
    return executeAssertion(() -> assertContains(values));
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
    return executeAssertion(() -> assertContainsAnyOf(values));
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
    return executeAssertion(() -> assertContains(toArray(values, CharSequence.class)));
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
    return executeAssertion(() -> assertContainsSequence(values));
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
    return executeAssertion(() -> assertContainsSequence(toArray(values, CharSequence.class)));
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
    return executeAssertion(() -> assertContainsSubsequence(values));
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
    return executeAssertion(() -> assertContainsSubsequence(toArray(values, CharSequence.class)));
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
    return executeAssertion(() -> assertContainsIgnoringCase(sequence));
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
    return executeAssertion(() -> assertContainsIgnoringWhitespaces(values));
  }

  private void assertContainsIgnoringWhitespaces(CharSequence... values) {
    doCommonCheckForCharSequence(values);
    String actualWithoutWhitespace = removeAllWhitespaces(actual);
    Set<CharSequence> notFound = stream(values).map(AbstractCharSequenceAssert::removeAllWhitespaces)
                                               .filter(value -> !comparisonStrategy.stringContains(actualWithoutWhitespace,
                                                                                                   value))
                                               .collect(toCollection(LinkedHashSet::new));
    if (notFound.isEmpty()) return;
    if (values.length == 1) {
      throw assertionError(shouldContainIgnoringWhitespaces(actual, values[0], comparisonStrategy));
    }
    throw assertionError(shouldContainIgnoringWhitespaces(actual, values, notFound, comparisonStrategy));
  }

  /// Verifies that the actual `CharSequence` contains all the given values ignoring newline differences.
  ///
  /// You can use one or several `CharSequence`s as in this example:
  ///
  /// ```java
  /// // assertions succeed:
  /// assertThat("Gandalf\nthe\ngrey").containsIgnoringNewlines("alf")
  ///                                 .containsIgnoringNewlines("alf", "grey")
  ///                                 .containsIgnoringNewlines("thegrey")
  ///                                 .containsIgnoringNewlines("thegr\ney")
  ///                                 .containsIgnoringNewlines("t\nh\ne\ng\nr\ney");
  /// // assertions fail:
  /// assertThat("Gandalf\nthe\ngrey").containsIgnoringNewlines("alF")
  /// assertThat("Gandalf\nthe\ngrey").containsIgnoringNewlines("t\nh\ne\ng\nr\t\r\ney")
  /// ```
  ///
  /// @param values the values to look for.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given list of values is `null`.
  /// @throws IllegalArgumentException if the list of given values is empty.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not contain all the given values.
  public SELF containsIgnoringNewlines(final CharSequence... values) {
    return executeAssertion(() -> assertContainsIgnoringNewlines(values));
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
    return executeAssertion(() -> assertDoesNotContain(values));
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
    return executeAssertion(() -> assertDoesNotContain(toArray(values, CharSequence.class)));
  }

  /// Verifies that the actual `CharSequence` does not contain the given sequence;
  /// a sequence is defined as a group of values arranged **in the given order without any other values
  /// between them**.
  ///
  /// Example:
  /// ```java
  /// String book = "{ 'title':'A Game of Thrones', 'author':'George Martin' }";
  ///
  /// // assertions will pass
  /// assertThat(book).doesNotContainSequence("A Game of ", "Shadows");
  /// assertThat(book).doesNotContainSequence("A Game of ", "George Martin");
  ///
  /// // assertions will fail
  /// assertThat(book).doesNotContainSequence("A Game of ", "Thrones");
  /// ```
  ///
  /// @param sequence the sequence to look for.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given values is `null`.
  /// @throws IllegalArgumentException if the given values is empty.
  /// @throws AssertionError if the given `CharSequence` is `null`.
  /// @throws AssertionError if the given `CharSequence` contains the given values in the given order
  ///           without any characters between them.
  public SELF doesNotContainSequence(CharSequence... sequence) {
    return executeAssertion(() -> assertDoesNotContainSequence(sequence));
  }

  /// Verifies that the actual `CharSequence` does not contain the given sequence;
  /// a sequence is defined as a group of values arranged **in the given order without any other values
  /// between them**.
  ///
  /// Example:
  /// ```java
  /// String book = "{ 'title':'A Game of Thrones', 'author':'George Martin' }";
  ///
  /// // assertions will pass
  /// assertThat(book).doesNotContainSequence(asList("A Game of ", "Shadows"));
  /// assertThat(book).doesNotContainSequence(asList("A Game of ", "George Martin"));
  ///
  /// // assertions will fail
  /// assertThat(book).doesNotContainSequence(asList("A Game of ", "Thrones"));
  /// ```
  ///
  /// @param sequence the sequence to look for.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given values is `null`.
  /// @throws IllegalArgumentException if the given values is empty.
  /// @throws AssertionError if the given `CharSequence` is `null`.
  /// @throws AssertionError if the given `CharSequence` contains the given values in the given order
  ///           without any characters between them.
  public SELF doesNotContainSequence(Iterable<? extends CharSequence> sequence) {
    return executeAssertion(() -> assertDoesNotContainSequence(toArray(sequence, CharSequence.class)));
  }

  /// Verifies that the actual `CharSequence` does not contain the given subsequence;
  /// a subsequence is defined as a group of values arranged **in the given order, possibly with some values
  /// between them**.
  ///
  /// Example:
  /// ```java
  /// String book = "{ 'title':'A Game of Thrones', 'author':'George Martin' }";
  ///
  /// // assertions will pass
  /// assertThat(book).doesNotContainSubsequence("A Game of ", "Shadows");
  ///
  /// // assertions will fail
  /// assertThat(book).doesNotContainSubsequence("A Game of ", "George Martin");
  /// assertThat(book).doesNotContainSubsequence("A Game of ", "Thrones");
  /// ```
  ///
  /// @param subsequence the subsequence to look for.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given values is `null`.
  /// @throws IllegalArgumentException if the given values is empty.
  /// @throws AssertionError if the given `CharSequence` is `null`.
  /// @throws AssertionError if the given `CharSequence` contains the given values in the given order,
  ///           possibly with other characters between them.
  public SELF doesNotContainSubsequence(CharSequence... subsequence) {
    return executeAssertion(() -> assertDoesNotContainSubsequence(subsequence));
  }

  /// Verifies that the actual `CharSequence` does not contain the given subsequence;
  /// a subsequence is defined as a group of values arranged **in the given order, possibly with some values
  /// between them**.
  ///
  /// Example:
  /// ```java
  /// String book = "{ 'title':'A Game of Thrones', 'author':'George Martin' }";
  ///
  /// // assertions will pass
  /// assertThat(book).doesNotContainSubsequence(asList("A Game of ", "Shadows"));
  ///
  /// // assertions will fail
  /// assertThat(book).doesNotContainSubsequence(asList("A Game of ", "George Martin"));
  /// assertThat(book).doesNotContainSubsequence(asList("A Game of ", "Thrones"));
  /// ```
  ///
  /// @param subsequence the subsequence to look for.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given values is `null`.
  /// @throws IllegalArgumentException if the given values is empty.
  /// @throws AssertionError if the given `CharSequence` is `null`.
  /// @throws AssertionError if the given `CharSequence` contains the given values in the given order,
  ///           possibly with other characters between them.
  public SELF doesNotContainSubsequence(Iterable<? extends CharSequence> subsequence) {
    return executeAssertion(() -> assertDoesNotContainSubsequence(toArray(subsequence, CharSequence.class)));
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
    return executeAssertion(() -> assertDoesNotContainIgnoringCase(values));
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
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the given regular expression can be found in the actual `CharSequence`.
  /// @since 2.7.0 / 3.7.0
  public SELF doesNotContainPattern(CharSequence pattern) {
    return executeAssertion(() -> assertDoesNotContainPattern(pattern));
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
    return executeAssertion(() -> assertDoesNotContainPattern(pattern));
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
    return executeAssertion(() -> assertStartsWith(prefix));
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
    return executeAssertion(() -> assertStartsWithIgnoringCase(prefix));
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
    return executeAssertion(() -> assertDoesNotStartWith(prefix));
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
    return executeAssertion(() -> assertDoesNotStartWithIgnoringCase(prefix));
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
    return executeAssertion(() -> assertEndsWith(suffix));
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
    return executeAssertion(() -> assertEndsWithIgnoringCase(suffix));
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
    return executeAssertion(() -> assertDoesNotEndWith(suffix));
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
    return executeAssertion(() -> assertDoesNotEndWithIgnoringCase(suffix));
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
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` does not match the given regular expression.
  public SELF matches(CharSequence regex) {
    return executeAssertion(() -> assertMatches(regex));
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
    return matchesSatisfying(Pattern.compile(regex.toString()), matchSatisfies);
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
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` matches the given regular expression.
  public SELF doesNotMatch(CharSequence regex) {
    return executeAssertion(() -> assertDoesNotMatch(regex));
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
    return executeAssertion(() -> assertMatches(pattern));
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
    return executeAssertion(() -> {
      Matcher matcher = pattern.matcher(actual);
      assertMatches(matcher);
      matchSatisfies.accept(matcher);
    });
  }

  // internal method to avoid double proxying if one assertion calls another one

  /// Verifies that the actual `CharSequence` does not match the given regular expression pattern.
  ///
  /// Example:
  /// ```java
  /// // assertion will pass
  /// assertThat("Frodo").doesNotMatch(Pattern.compile(".*d"));
  ///
  /// // assertions will fail
  /// assertThat("Frodo").doesNotMatch(Pattern.compile("..o.o"));
  /// assertThat((String) null).doesNotMatch(Pattern.compile(".*d"));
  /// ```
  ///
  /// @param pattern the regular expression to which the actual `CharSequence` is to be matched.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given pattern is `null`.
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the actual `CharSequence` matches the given regular expression.
  public SELF doesNotMatch(Pattern pattern) {
    return executeAssertion(() -> assertDoesNotMatch(pattern));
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
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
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
   * Use Unicode character representation instead of standard representation in error messages.
   * <p>
   * It can be useful when comparing UNICODE characters - many Unicode chars have duplicate characters assigned, it is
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
   * <p>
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
    return executeAssertion(() -> assertEqualsIgnoringWhitespace(expected));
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
    return executeAssertion(() -> assertNotEqualsIgnoringWhitespace(expected));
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
  ///                              .isEqualToNormalizingWhitespace("Game of Thrones")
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
    return executeAssertion(() -> assertEqualsNormalizingWhitespace(expected));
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
    return executeAssertion(() -> assertNotEqualsNormalizingWhitespace(expected));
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
    return executeAssertion(() -> assertEqualsNormalizingPunctuationAndWhitespace(expected));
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
    return executeAssertion(() -> assertIsSubstringOf(sequence));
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
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the given regular expression cannot be found in the actual `CharSequence`.
  public SELF containsPattern(CharSequence regex) {
    return executeAssertion(() -> assertContainsPattern(regex));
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
  /// @throws AssertionError if the actual `CharSequence` is `null`.
  /// @throws AssertionError if the given regular expression cannot be found in the actual `CharSequence`.
  public SELF containsPatternSatisfying(CharSequence regex, Consumer<Matcher> matchSatisfies) {
    return containsPatternSatisfying(Pattern.compile(regex.toString()), matchSatisfies);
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
    return executeAssertion(() -> assertContainsPattern(pattern));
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
    return executeAssertion(() -> {
      Matcher matcher = pattern.matcher(actual);
      assertContainsPattern(matcher);
      matchSatisfies.accept(matcher);
    });
  }

  /// Verifies that the actual `CharSequence` is equals to another
  /// `CharSequence` after normalizing new line characters
  /// (i.e. '\\r\\n' == '\\n').
  ///
  /// This assertion succeeds:
  /// ```java
  /// String bookName = "Lord of the Rings\r\n";
  /// assertThat(bookName).isEqualToNormalizingNewlines("Lord of the Rings\n");
  /// ```
  ///
  /// Whereas this assertion fails:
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
    return executeAssertion(() -> assertIsEqualToNormalizingNewlines(expected));
  }

  /// Verifies that the actual `CharSequence` is equal to the given one after both strings newlines (\\n, \\r\\n) have
  /// been removed.
  ///
  /// Example:
  /// ```java
  /// // assertions will pass
  /// assertThat("Some textWith new lines").isEqualToIgnoringNewlines("Some text\nWith new lines")
  ///                                      .isEqualToIgnoringNewlines("Some text\r\nWith new lines")
  ///                                      .isEqualToIgnoringNewlines("Some text\n\nWith new lines");
  ///
  /// assertThat("Some text\nWith new lines").isEqualToIgnoringNewlines("Some text\nWith new lines")
  ///                                        .isEqualToIgnoringNewlines("Some text\r\nWith new lines")
  ///                                        .isEqualToIgnoringNewlines("Some text\n\nWith new lines");
  ///
  /// // assertions will fail
  /// assertThat("Some text\nWith new lines").isEqualToIgnoringNewlines("Some text With new lines");
  /// assertThat("Some text\r\nWith new lines").isEqualToIgnoringNewlines("Some text With new lines");
  /// ```
  ///
  /// @param expected the given `CharSequence` to compare the actual `CharSequence` to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not equal to the given one after new lines have been
  ///           removed.
  public SELF isEqualToIgnoringNewlines(CharSequence expected) {
    return executeAssertion(() -> assertIsEqualToIgnoringNewlines(expected));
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
    return executeAssertion(() -> assertLowerCase());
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
    return executeAssertion(() -> assertMixedCase());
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
    return executeAssertion(() -> assertUpperCase());
  }

  /**
   * Verifies that the actual {@code CharSequence} is equal to the given one after they have been normalized
   * according to the {@link java.text.Normalizer.Form#NFC} form, which is a canonical decomposition followed by canonical composition.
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
   * @throws AssertionError       if the actual {@code CharSequence} is not equal to the given one
   *                              after both strings have been normalized to according to the {@link java.text.Normalizer.Form#NFC} form .
   * @throws NullPointerException if the actual {@code CharSequence} is not null and the given is.
   * @since 3.19.0
   */
  public SELF isEqualToNormalizingUnicode(CharSequence expected) {
    return executeAssertion(() -> assertEqualsToNormalizingUnicode(expected));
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
    return executeAssertion(() -> {
      isNotNull();
      if (!Pattern.matches("\\p{Alpha}+", actual)) throwAssertionError(shouldBeAlphabetic(actual));
    });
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
    return executeAssertion(() -> {
      isNotNull();
      if (!Pattern.matches("\\p{Alnum}+", actual)) throwAssertionError(shouldBeAlphanumeric(actual));
    });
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
  /// assertThat("⌃").isASCII();
  /// assertThat("L3go123⌃00abc").isASCII();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `CharSequence` is not ASCII.
  /// @see <a href="https://docs.oracle.com/javase/8/docs/api/java/util/regex/Pattern.html">java.util.regex.Pattern</a>
  public SELF isASCII() {
    return executeAssertion(() -> {
      isNotNull();
      if (!Pattern.matches("\\p{ASCII}+", actual)) throwAssertionError(shouldBeASCII(actual));
    });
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
    return executeAssertion(() -> {
      isNotNull();
      if (!Pattern.matches("\\p{XDigit}+", actual)) throwAssertionError(shouldBeHexadecimal(actual));
    });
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
    return executeAssertion(() -> {
      isNotNull();
      if (!Pattern.matches("\\p{Print}+", actual)) throwAssertionError(shouldBePrintable(actual));
    });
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
    return executeAssertion(() -> {
      isNotNull();
      if (!Pattern.matches("\\p{Graph}+", actual)) throwAssertionError(shouldBeVisible(actual));
    });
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
    return executeAssertion(() -> {
      isNotNull();
      actual.codePoints().boxed().findFirst().filter(Character::isWhitespace)
            .ifPresent(__ -> throwAssertionError(shouldNotStartWithWhitespaces(actual)));
    });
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
    return executeAssertion(() -> {
      isNotNull();
      actual.codePoints().boxed().reduce((v1, v2) -> v2).filter(Character::isWhitespace)
            .ifPresent(__ -> throwAssertionError(shouldNotEndWithWhitespaces(actual)));
    });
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
    return actual == null || actual.isEmpty();
  }

  private static boolean strictlyContainsWhitespaces(CharSequence actual) {
    return actual.chars().allMatch(Character::isWhitespace);
  }

  private static boolean containsOneOrMoreWhitespaces(CharSequence actual) {
    return actual.chars().anyMatch(Character::isWhitespace);
  }

  // internal assertions

  private void assertNullOrEmpty() {
    if (actual != null && hasContent(actual)) throw assertionError(shouldBeNullOrEmpty(actual));
  }

  private void assertEmpty() {
    isNotNull();
    if (hasContent(actual)) throw assertionError(shouldBeEmpty(actual));
  }

  private void assertNotEmpty() {
    isNotNull();
    if (!hasContent(actual)) throw assertionError(shouldNotBeEmpty());
  }

  private static boolean hasContent(CharSequence s) {
    return s.length() > 0;
  }

  private void assertHasSize(int expectedSize) {
    isNotNull();
    checkSizes(actual, actual.length(), expectedSize, info);
  }

  private void assertHasSizeLessThan(int expectedMaxSizeExcluded) {
    isNotNull();
    if (actual.length() >= expectedMaxSizeExcluded)
      throw assertionError(shouldHaveSizeLessThan(actual, actual.length(), expectedMaxSizeExcluded));
  }

  private void assertHasSizeLessThanOrEqualTo(int expectedMaxSizeIncluded) {
    isNotNull();
    if (actual.length() > expectedMaxSizeIncluded)
      throw assertionError(shouldHaveSizeLessThanOrEqualTo(actual, actual.length(), expectedMaxSizeIncluded));
  }

  private void assertHasSizeGreaterThan(int expectedMinSizeExcluded) {
    isNotNull();
    if (actual.length() <= expectedMinSizeExcluded)
      throw assertionError(shouldHaveSizeGreaterThan(actual, actual.length(), expectedMinSizeExcluded));
  }

  private void assertHasSizeGreaterThanOrEqualTo(int expectedMinSizeIncluded) {
    isNotNull();
    if (actual.length() < expectedMinSizeIncluded)
      throw assertionError(shouldHaveSizeGreaterThanOrEqualTo(actual, actual.length(), expectedMinSizeIncluded));
  }

  private void assertHasSizeBetween(int lowerBoundary, int higherBoundary) {
    isNotNull();
    checkSizeBetween(actual, lowerBoundary, higherBoundary, actual.length(), info);
  }

  private void assertHasLineCount(int expectedLineCount) {
    isNotNull();
    LineNumberReader reader = new LineNumberReader(new StringReader(actual.toString()));
    try {
      while (reader.readLine() != null);
    } catch (IOException e) {
      throw new UncheckedIOException("Unable to count lines in `%s`".formatted(actual), e);
    }
    checkLineCounts(actual, reader.getLineNumber(), expectedLineCount, info);
  }

  private void assertHasSameSizeAs(Iterable<?> other) {
    isNotNull();
    hasSameSizeAsCheck(info, actual, other, actual.length());
  }

  private void assertHasSameSizeAs(Object array) {
    isNotNull();
    assertIsArray(info, array);
    hasSameSizeAsCheck(info, actual, array, actual.length());
  }

  private void assertHasSameSizeAs(CharSequence other) {
    isNotNull();
    requireNonNull(other, "The CharSequence or String to compare actual size with should not be null");
    if (actual.length() != other.length())
      throw assertionError(shouldHaveSameSizeAs(actual, other, actual.length(), other.length()));
  }

  private void assertContains(CharSequence... values) {
    doCommonCheckForCharSequence(values);
    Set<CharSequence> notFound = stream(values).filter(value -> !stringContains(actual, value))
                                               .collect(toCollection(LinkedHashSet::new));
    if (notFound.isEmpty()) return;
    if (notFound.size() == 1 && values.length == 1)
      throw assertionError(shouldContain(actual, values[0], getComparisonStrategy()));
    throw assertionError(shouldContain(actual, values, notFound, getComparisonStrategy()));
  }

  private void assertContainsAnyOf(CharSequence[] values) {
    doCommonCheckForCharSequence(values);
    boolean found = stream(values).anyMatch(value -> stringContains(actual, value));
    if (!found) throw assertionError(shouldContainAnyOf(actual, values, getComparisonStrategy()));
  }

  private void assertContainsOnlyDigits() {
    isNotNull();
    if (actual.length() == 0) throw assertionError(shouldContainOnlyDigits(actual));
    for (int index = 0; index < actual.length(); index++) {
      char character = actual.charAt(index);
      if (!isDigit(character)) throw assertionError(shouldContainOnlyDigits(actual, character, index));
    }
  }

  private boolean stringContains(CharSequence text, CharSequence sequence) {
    return getComparisonStrategy().stringContains(text.toString(), sequence.toString());
  }

  private void assertContainsIgnoringCase(CharSequence sequence) {
    checkCharSequenceIsNotNull(sequence);
    isNotNull();
    if (!containsIgnoreCase(actual, sequence)) throw assertionError(shouldContainIgnoringCase(actual, sequence));
  }

  private boolean containsIgnoreCase(CharSequence text, CharSequence sequence) {
    return getComparisonStrategy().stringContains(text.toString().toLowerCase(ROOT), sequence.toString().toLowerCase(ROOT));
  }

  private void assertContainsIgnoringNewlines(CharSequence... values) {
    doCommonCheckForCharSequence(values);
    String actualNoNewLines = removeNewlines(actual);
    Set<CharSequence> notFound = stream(values).filter(value -> !stringContains(actualNoNewLines, removeNewlines(value)))
                                               .collect(toCollection(LinkedHashSet::new));
    if (notFound.isEmpty()) return;
    throw assertionError(containsIgnoringNewLines(actual, values, notFound, getComparisonStrategy()));
  }

  private void assertDoesNotContainIgnoringCase(CharSequence... values) {
    doCommonCheckForCharSequence(values);
    Set<CharSequence> foundValues = stream(values).filter(value -> containsIgnoreCase(actual, value))
                                                  .collect(toCollection(LinkedHashSet::new));
    if (foundValues.isEmpty()) return;
    if (foundValues.size() == 1 && values.length == 1) throw assertionError(shouldNotContainIgnoringCase(actual, values[0]));
    throw assertionError(shouldNotContainIgnoringCase(actual, values, foundValues));
  }

  private void assertDoesNotContain(CharSequence... values) {
    doCommonCheckForCharSequence(values);
    Set<CharSequence> found = stream(values).filter(value -> stringContains(actual, value))
                                            .collect(toCollection(LinkedHashSet::new));
    if (found.isEmpty()) return;
    if (found.size() == 1 && values.length == 1)
      throw assertionError(shouldNotContain(actual, values[0], getComparisonStrategy()));
    throw assertionError(shouldNotContain(actual, values, found, getComparisonStrategy()));
  }

  private static void checkCharSequenceIsNotNull(CharSequence sequence) {
    requireNonNull(sequence, "The char sequence to look for should not be null");
  }

  private void assertEqualsIgnoringCase(CharSequence expected) {
    if (!areEqualIgnoringCase(actual, expected))
      throw assertionError(ShouldBeEqualIgnoringCase.shouldBeEqual(actual, expected), actual, expected);
  }

  private void assertNotEqualsIgnoringCase(CharSequence expected) {
    if (areEqualIgnoringCase(actual, expected)) throw assertionError(shouldNotBeEqualIgnoringCase(actual, expected));
  }

  private static boolean areEqualIgnoringCase(CharSequence actual, CharSequence expected) {
    if (actual == null) return expected == null;
    if (expected == null) return false;
    return actual.toString().equalsIgnoreCase(expected.toString());
  }

  private void assertIsEqualToNormalizingNewlines(CharSequence expected) {
    String normalizedActual = normalizeNewlines(actual);
    String normalizedExpected = normalizeNewlines(expected);
    if (!java.util.Objects.equals(normalizedActual, normalizedExpected))
      throw assertionError(shouldBeEqualIgnoringNewLineDifferences(actual, expected), normalizedActual, normalizedExpected);
  }

  private static String normalizeNewlines(CharSequence charSequence) {
    return charSequence != null ? charSequence.toString().replace("\r\n", "\n") : null;
  }

  private void assertEqualsIgnoringWhitespace(CharSequence expected) {
    if (!areEqualIgnoringWhitespace(actual, expected))
      throw assertionError(shouldBeEqualIgnoringWhitespace(actual, expected), actual, expected);
  }

  private void assertNotEqualsIgnoringWhitespace(CharSequence expected) {
    if (areEqualIgnoringWhitespace(actual, expected)) throw assertionError(shouldNotBeEqualIgnoringWhitespace(actual, expected));
  }

  private static boolean areEqualIgnoringWhitespace(CharSequence actual, CharSequence expected) {
    if (actual == null) return expected == null;
    checkCharSequenceIsNotNull(expected);
    return removeAllWhitespaces(actual).equals(removeAllWhitespaces(expected));
  }

  private static String removeAllWhitespaces(CharSequence toBeStripped) {
    StringBuilder result = new StringBuilder(toBeStripped.length());
    for (int i = 0; i < toBeStripped.length(); i++) {
      char c = toBeStripped.charAt(i);
      if (!isWhitespace(c)) result.append(c);
    }
    return result.toString();
  }

  private void assertEqualsNormalizingWhitespace(CharSequence expected) {
    if (actual != null) checkCharSequenceIsNotNull(expected);
    String normalizedActual = normalizeWhitespace(actual);
    String normalizedExpected = normalizeWhitespace(expected);
    if (!java.util.Objects.equals(normalizedActual, normalizedExpected))
      throw assertionError(shouldBeEqualNormalizingWhitespace(actual, expected), normalizedActual, normalizedExpected);
  }

  private void assertNotEqualsNormalizingWhitespace(CharSequence expected) {
    if (actual != null) checkCharSequenceIsNotNull(expected);
    String normalizedActual = normalizeWhitespace(actual);
    String normalizedExpected = normalizeWhitespace(expected);
    if (java.util.Objects.equals(normalizedActual, normalizedExpected))
      throw assertionError(shouldNotBeEqualNormalizingWhitespace(actual, expected));
  }

  private static String normalizeWhitespace(CharSequence toNormalize) {
    if (toNormalize == null) return null;
    StringBuilder result = new StringBuilder(toNormalize.length());
    boolean lastWasSpace = true;
    for (int i = 0; i < toNormalize.length(); i++) {
      char c = toNormalize.charAt(i);
      if (isWhitespace(c) || NON_BREAKING_SPACES.contains(c)) {
        if (!lastWasSpace) result.append(' ');
        lastWasSpace = true;
      } else {
        result.append(c);
        lastWasSpace = false;
      }
    }
    return result.toString().trim();
  }

  private void assertEqualsNormalizingPunctuationAndWhitespace(CharSequence expected) {
    if (actual != null) checkCharSequenceIsNotNull(expected);
    String normalizedActual = normalizeWhitespaceAndPunctuation(actual);
    String normalizedExpected = normalizeWhitespaceAndPunctuation(expected);
    if (!java.util.Objects.equals(normalizedActual, normalizedExpected))
      throw assertionError(shouldBeEqualNormalizingPunctuationAndWhitespace(actual, expected), normalizedActual,
                           normalizedExpected);
  }

  private static String normalizeWhitespaceAndPunctuation(CharSequence input) {
    return input == null ? null : normalizeWhitespace(input.toString().replaceAll(PUNCTUATION_REGEX, ""));
  }

  private void assertEqualsToNormalizingUnicode(CharSequence expected) {
    if (actual != null) checkCharSequenceIsNotNull(expected);
    String normalizedActual = Normalizer.normalize(actual, Normalizer.Form.NFC);
    String normalizedExpected = Normalizer.normalize(expected, Normalizer.Form.NFC);
    if (!java.util.Objects.equals(normalizedActual, normalizedExpected))
      throw assertionError(shouldBeEqualNormalizingUnicode(actual, expected, normalizedActual, normalizedExpected),
                           normalizedActual, normalizedExpected);
  }

  private void assertContainsOnlyOnce(CharSequence sequence) {
    checkCharSequenceIsNotNull(sequence);
    isNotNull();
    int sequenceOccurrencesInActual = countOccurrences(sequence, actual);
    if (sequenceOccurrencesInActual == 1) return;
    throw assertionError(shouldContainOnlyOnce(actual, sequence, sequenceOccurrencesInActual, getComparisonStrategy()));
  }

  private int countOccurrences(CharSequence sequenceToSearch, CharSequence text) {
    String strToSearch = sequenceToSearch.toString();
    String strText = text.toString();
    int occurrences = 0;
    for (int i = 0; i <= (strText.length() - strToSearch.length()); i++) {
      if (getComparisonStrategy().areEqual(strText.substring(i, i + sequenceToSearch.length()), strToSearch)) occurrences++;
    }
    return occurrences;
  }

  private void assertStartsWith(CharSequence prefix) {
    failIfPrefixIsNull(prefix);
    isNotNull();
    if (!startsWithPrefix(prefix, false)) throw assertionError(shouldStartWith(actual, prefix, getComparisonStrategy()));
  }

  private void assertStartsWithIgnoringCase(CharSequence prefix) {
    failIfPrefixIsNull(prefix);
    isNotNull();
    if (!startsWithPrefix(prefix, true))
      throw assertionError(shouldStartWithIgnoringCase(actual, prefix, getComparisonStrategy()));
  }

  private void assertDoesNotStartWith(CharSequence prefix) {
    failIfPrefixIsNull(prefix);
    isNotNull();
    if (startsWithPrefix(prefix, false)) throw assertionError(shouldNotStartWith(actual, prefix, getComparisonStrategy()));
  }

  private void assertDoesNotStartWithIgnoringCase(CharSequence prefix) {
    failIfPrefixIsNull(prefix);
    isNotNull();
    if (startsWithPrefix(prefix, true))
      throw assertionError(shouldNotStartWithIgnoringCase(actual, prefix, getComparisonStrategy()));
  }

  private static void failIfPrefixIsNull(CharSequence prefix) {
    requireNonNull(prefix, "The given prefix should not be null");
  }

  private boolean startsWithPrefix(CharSequence prefix, boolean ignoreCase) {
    return ignoreCase
        ? getComparisonStrategy().stringStartsWith(actual.toString().toLowerCase(ROOT), prefix.toString().toLowerCase(ROOT))
        : getComparisonStrategy().stringStartsWith(actual.toString(), prefix.toString());
  }

  private void assertEndsWith(CharSequence suffix) {
    failIfSuffixIsNull(suffix);
    isNotNull();
    if (!endsWithSuffix(suffix, false)) throw assertionError(shouldEndWith(actual, suffix, getComparisonStrategy()));
  }

  private void assertEndsWithIgnoringCase(CharSequence suffix) {
    failIfSuffixIsNull(suffix);
    isNotNull();
    if (!endsWithSuffix(suffix, true)) throw assertionError(shouldEndWithIgnoringCase(actual, suffix, getComparisonStrategy()));
  }

  private void assertDoesNotEndWith(CharSequence suffix) {
    failIfSuffixIsNull(suffix);
    isNotNull();
    if (endsWithSuffix(suffix, false)) throw assertionError(shouldNotEndWith(actual, suffix, getComparisonStrategy()));
  }

  private void assertDoesNotEndWithIgnoringCase(CharSequence suffix) {
    failIfSuffixIsNull(suffix);
    isNotNull();
    if (endsWithSuffix(suffix, true))
      throw assertionError(shouldNotEndWithIgnoringCase(actual, suffix, getComparisonStrategy()));
  }

  private static void failIfSuffixIsNull(CharSequence suffix) {
    requireNonNull(suffix, "The given suffix should not be null");
  }

  private boolean endsWithSuffix(CharSequence suffix, boolean ignoreCase) {
    return ignoreCase
        ? getComparisonStrategy().stringEndsWith(actual.toString().toLowerCase(ROOT), suffix.toString().toLowerCase(ROOT))
        : getComparisonStrategy().stringEndsWith(actual.toString(), suffix.toString());
  }

  private void assertMatches(CharSequence regex) {
    checkRegexIsNotNull(regex);
    isNotNull();
    if (!Pattern.matches(regex.toString(), actual)) throw assertionError(shouldMatch(actual, regex));
  }

  private void assertDoesNotMatch(CharSequence regex) {
    checkRegexIsNotNull(regex);
    isNotNull();
    if (Pattern.matches(regex.toString(), actual)) throw assertionError(shouldNotMatch(actual, regex));
  }

  private static void checkRegexIsNotNull(CharSequence regex) {
    if (regex == null) throw patternToMatchIsNull();
  }

  private void assertMatches(Pattern pattern) {
    checkPatternIsNotNull(pattern);
    isNotNull();
    assertMatches(pattern.matcher(actual));
  }

  private void assertMatches(Matcher matcher) {
    checkMatcherIsNotNull(matcher);
    isNotNull();
    if (!matcher.matches()) throw assertionError(shouldMatch(actual, matcher.pattern().pattern()));
  }

  private void assertDoesNotMatch(Pattern pattern) {
    checkPatternIsNotNull(pattern);
    isNotNull();
    if (pattern.matcher(actual).matches()) throw assertionError(shouldNotMatch(actual, pattern.pattern()));
  }

  private static void checkPatternIsNotNull(Pattern pattern) {
    if (pattern == null) throw patternToMatchIsNull();
  }

  private static NullPointerException patternToMatchIsNull() {
    return new NullPointerException("The regular expression pattern to match should not be null");
  }

  private static void checkMatcherIsNotNull(Matcher matcher) {
    if (matcher == null) throw new NullPointerException("The matcher should not be null");
  }

  private void assertContainsSequence(CharSequence[] sequence) {
    doCommonCheckForCharSequence(sequence);
    Set<CharSequence> notFound = stream(sequence).filter(value -> !stringContains(actual, value))
                                                 .collect(toCollection(LinkedHashSet::new));
    if (!notFound.isEmpty()) {
      // don't bother looking for a sequence, some of the sequence elements were not found !
      if (notFound.size() == 1 && sequence.length == 1)
        throw assertionError(shouldContain(actual, sequence[0], getComparisonStrategy()));
      throw assertionError(shouldContain(actual, sequence, notFound, getComparisonStrategy()));
    }
    // we have found all the given values but were they in the expected order ?
    if (sequence.length == 1) return; // no order check needed for a one element sequence
    // convert all values to one char sequence to compare with the actual char sequence
    if (!stringContains(actual.toString(), String.join("", sequence)))
      throw assertionError(shouldContainSequence(actual, sequence, getComparisonStrategy()));
  }

  private void assertContainsSubsequence(CharSequence[] subsequence) {
    doCommonCheckForCharSequence(subsequence);
    Map<CharSequence, Integer> notFound = getNotFoundSubsequence(subsequence);
    handleNotFound(subsequence, notFound);
    // we have found all the given values but were they in the expected order ?
    if (subsequence.length == 1) return; // no order check needed for a one element subsequence
    // the values are in the correct order if after removing the start of actual up to the
    // subsequence element included, we are able to find the next subsequence element, ex:
    // "{ George Martin }" with subsequence ["George", " ", "Martin"]:
    // - remove up to "George" in "{ George Martin }" -> " Martin }", does it contain " " ?
    // - remove up to " " in " Martin }" -> "Martin }", does it contain "Martin" ?
    // ...
    String actualRest = removeUpTo(actual.toString(), subsequence[0]);
    // check the subsequence second element since we already know the first is present
    for (int i = 1; i < subsequence.length; i++) {
      if (stringContains(actualRest, subsequence[i])) actualRest = removeUpTo(actualRest, subsequence[i]);
      else throw assertionError(shouldContainSubsequence(actual, subsequence, i - 1, getComparisonStrategy()));
    }
  }

  // Handles the scenario where some subsequence elements were not found (or not found enough times) in actual.
  private void handleNotFound(CharSequence[] subsequence, Map<CharSequence, Integer> notFound) {
    if (notFound.isEmpty()) return;
    // only one missing element, and we were only looking for one
    if (notFound.size() == 1 && subsequence.length == 1)
      throw assertionError(shouldContain(actual, subsequence[0], getComparisonStrategy()));
    // if every not found element was found at least once, they were found but not as many times as expected
    boolean anyDuplicateSubsequenceFound = notFound.values().stream().allMatch(count -> count > 0);
    if (anyDuplicateSubsequenceFound)
      throw assertionError(shouldContainSubsequence(actual, subsequence, notFound, getComparisonStrategy()));
    // otherwise report the elements that were not found at all
    Set<CharSequence> notFoundAtAll = notFound.entrySet().stream()
                                              .filter(entry -> entry.getValue() == 0)
                                              .map(Map.Entry::getKey)
                                              .collect(Collectors.toSet());
    throw assertionError(shouldContain(actual, subsequence, notFoundAtAll, getComparisonStrategy()));
  }

  // Returns the subsequence elements that appear more times in subsequence than in actual, mapped to their number of
  // occurrences in actual.
  private Map<CharSequence, Integer> getNotFoundSubsequence(CharSequence[] subsequence) {
    Map<CharSequence, Integer> actualCounts = new HashMap<>();
    Map<CharSequence, Long> subsequenceCounts = stream(subsequence).collect(groupingBy(identity(), counting()));
    for (CharSequence value : subsequence) {
      actualCounts.computeIfAbsent(value, key -> countOccurrences(key, actual));
    }
    return subsequenceCounts.entrySet().stream()
                            .filter(entry -> entry.getValue() > actualCounts.getOrDefault(entry.getKey(), 0))
                            .collect(toMap(Map.Entry::getKey, entry -> actualCounts.get(entry.getKey()),
                                           (existing, replacement) -> existing, LinkedHashMap::new));
  }

  private String removeUpTo(String string, CharSequence toRemove) {
    // toRemove is known to be in string at this point
    int index = indexOf(string, toRemove.toString(), 0);
    return string.substring(index + toRemove.length());
  }

  private int indexOf(String str, String toFind, int fromIndex) {
    if (str.isEmpty() && toFind.isEmpty()) return 0;
    for (int i = fromIndex; i < str.length(); i++) {
      if (getComparisonStrategy().stringStartsWith(str.substring(i), toFind)) return i;
    }
    return -1;
  }

  private void assertDoesNotContainSequence(CharSequence[] sequence) {
    doCommonCheckForCharSequence(sequence);
    int index = indexOf(actual.toString(), String.join("", sequence), 0);
    if (index != -1) throw assertionError(shouldNotContainSequence(actual, sequence, index, getComparisonStrategy()));
  }

  private void assertDoesNotContainSubsequence(CharSequence[] subsequence) {
    doCommonCheckForCharSequence(subsequence);
    String strActual = actual.toString();
    int startIndex = 0;
    int[] subsequenceIndexes = new int[subsequence.length];
    for (int i = 0; i < subsequence.length; i++) {
      String strSubsequenceItem = subsequence[i].toString();
      int index = indexOf(strActual, strSubsequenceItem, startIndex);
      if (index == -1) return;
      subsequenceIndexes[i] = index;
      startIndex = index + strSubsequenceItem.length();
    }
    throw assertionError(shouldNotContainSubsequence(actual, subsequence, subsequenceIndexes, getComparisonStrategy()));
  }

  private void assertIsSubstringOf(CharSequence sequence) {
    isNotNull();
    requireNonNull(sequence, "Expecting CharSequence not to be null");
    if (!stringContains(sequence.toString(), actual.toString()))
      throw assertionError(shouldBeSubstring(actual, sequence, getComparisonStrategy()));
  }

  private void assertContainsPattern(CharSequence regex) {
    checkRegexIsNotNull(regex);
    assertContainsPattern(Pattern.compile(regex.toString()));
  }

  private void assertContainsPattern(Matcher matcher) {
    isNotNull();
    checkMatcherIsNotNull(matcher);
    if (!matcher.find()) throw assertionError(shouldContainPattern(actual, matcher.pattern().pattern()));
  }

  private void assertContainsPattern(Pattern pattern) {
    checkPatternIsNotNull(pattern);
    isNotNull();
    if (!pattern.matcher(actual).find()) throw assertionError(shouldContainPattern(actual, pattern.pattern()));
  }

  private void assertDoesNotContainPattern(CharSequence regex) {
    checkRegexIsNotNull(regex);
    assertDoesNotContainPattern(Pattern.compile(regex.toString()));
  }

  private void assertDoesNotContainPattern(Pattern pattern) {
    checkPatternIsNotNull(pattern);
    isNotNull();
    if (pattern.matcher(actual).find()) throw assertionError(shouldNotContainPattern(actual, pattern.pattern()));
  }

  private void assertIsEqualToIgnoringNewlines(CharSequence expected) {
    String actualWithoutNewLines = removeNewlines(actual);
    String expectedWithoutNewLines = removeNewlines(expected);
    if (!actualWithoutNewLines.equals(expectedWithoutNewLines))
      throw assertionError(shouldBeEqualIgnoringNewLines(actual, expected), actual, expected);
  }

  private void assertLowerCase() {
    isNotNull();
    if (!isAllLowerCase(actual)) throw assertionError(shouldBeLowerCase(actual));
  }

  private static boolean isAllLowerCase(CharSequence text) {
    String string = text.toString();
    return string.equals(string.toLowerCase());
  }

  private void assertUpperCase() {
    isNotNull();
    if (!isAllUpperCase(actual)) throw assertionError(shouldBeUpperCase(actual));
  }

  private static boolean isAllUpperCase(CharSequence text) {
    String string = text.toString();
    return string.equals(string.toUpperCase());
  }

  private void assertMixedCase() {
    isNotNull();
    if (isAllLowerCase(actual) != isAllUpperCase(actual)) throw assertionError(shouldBeMixedCase(actual));
  }

  private static String removeNewlines(CharSequence text) {
    return normalizeNewlines(text).replace("\n", "");
  }

  private void doCommonCheckForCharSequence(CharSequence[] values) {
    isNotNull();
    if (values == null) throw arrayOfValuesToLookForIsNull();
    if (values.length == 0) throw arrayOfValuesToLookForIsEmpty();
    if (values.length == 1) {
      checkCharSequenceIsNotNull(values[0]);
    } else {
      for (int i = 0; i < values.length; i++) {
        requireNonNull(values[i], "Expecting CharSequence elements not to be null but found one at index " + i);
      }
    }
  }

}
