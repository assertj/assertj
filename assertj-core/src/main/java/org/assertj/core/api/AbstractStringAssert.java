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
import static org.assertj.core.error.ShouldBeBase64.shouldBeBase64;
import static org.assertj.core.error.ShouldBeBase64Url.shouldBeBase64Url;
import static org.assertj.core.error.ShouldBeNumeric.NumericType.BYTE;
import static org.assertj.core.error.ShouldBeNumeric.NumericType.DOUBLE;
import static org.assertj.core.error.ShouldBeNumeric.NumericType.FLOAT;
import static org.assertj.core.error.ShouldBeNumeric.NumericType.INTEGER;
import static org.assertj.core.error.ShouldBeNumeric.NumericType.LONG;
import static org.assertj.core.error.ShouldBeNumeric.NumericType.SHORT;
import static org.assertj.core.error.ShouldBeNumeric.shouldBeNumeric;
import static org.assertj.core.internal.ComparableAssertions.assertGreaterThan;
import static org.assertj.core.internal.ComparableAssertions.assertGreaterThanOrEqualTo;
import static org.assertj.core.internal.ComparableAssertions.assertIsBetween;
import static org.assertj.core.internal.ComparableAssertions.assertIsStrictlyBetween;
import static org.assertj.core.internal.ComparableAssertions.assertLessThan;
import static org.assertj.core.internal.ComparableAssertions.assertLessThanOrEqualTo;

import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.util.Base64;
import java.util.Comparator;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.error.AssertionErrorCreator;

/// Base class for assertions on [String] values.
///
/// @param <SELF> the "self" type of this assertion class
public class AbstractStringAssert<SELF extends AbstractStringAssert<SELF>> extends AbstractCharSequenceAssert<SELF, String> {

  private AssertionErrorCreator assertionErrorCreator = AssertionErrorCreator.instance();

  /// Creates a new [String] assertion.
  ///
  /// @param actual the actual string to verify
  /// @param selfType the type of the concrete assertion
  protected AbstractStringAssert(String actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the actual value is less than the given [String] according to [String#compareTo(String)].
  ///
  /// Note that it is possible to change the comparison strategy with
  /// [usingComparator][AssertWithComparator#usingComparator(Comparator)].
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed
  /// assertThat("abc").isLessThan("bcd")
  ///                  .isLessThan("b")
  ///                  .isLessThan("abca")
  ///                  .usingComparator(String.CASE_INSENSITIVE_ORDER)
  ///                  .isLessThan("BCD");
  ///
  /// // assertions fail
  /// assertThat("abc").isLessThan("ab");
  /// assertThat("abc").isLessThan("abc");
  /// assertThat("abc").isLessThan("ABC");
  /// ```
  ///
  /// @param other the [String] to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is greater than or equal to the given one.
  /// @since 3.11.0
  public SELF isLessThan(String other) {
    return executeAssertion(() -> assertLessThan(info, comparisonStrategy, actual, other));
  }

  /// Verifies that the actual value is less than or equal to the given [String] according to
  /// [String#compareTo(String)].
  ///
  /// Note that it is possible to change the comparison strategy with
  /// [usingComparator][AssertWithComparator#usingComparator(Comparator)].
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed
  /// assertThat("abc").isLessThanOrEqualTo("bcd")
  ///                  .isLessThanOrEqualTo("abc")
  ///                  .isLessThanOrEqualTo("b")
  ///                  .isLessThanOrEqualTo("abca")
  ///                  .usingComparator(String.CASE_INSENSITIVE_ORDER)
  ///                  .isLessThanOrEqualTo("ABC");
  ///
  /// // assertions fail
  /// assertThat("abc").isLessThanOrEqualTo("ab");
  /// assertThat("abc").isLessThanOrEqualTo("ABC");
  /// ```
  ///
  /// @param other the [String] to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is greater than the given one.
  /// @since 3.11.0
  public SELF isLessThanOrEqualTo(String other) {
    return executeAssertion(() -> assertLessThanOrEqualTo(info, comparisonStrategy, actual, other));
  }

  /// Verifies that the actual value is greater than the given [String] according to [String#compareTo(String)].
  ///
  /// Note that it is possible to change the comparison strategy with
  /// [usingComparator][AssertWithComparator#usingComparator(Comparator)].
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed
  /// assertThat("xyz").isGreaterThan("abc")
  ///                  .isGreaterThan("xy")
  ///                  .isGreaterThan("ABC");
  /// assertThat("XYZ").usingComparator(String.CASE_INSENSITIVE_ORDER)
  ///                  .isGreaterThan("abc");
  ///
  /// // assertions fail
  /// assertThat("xyz").isGreaterThan("xyzz");
  /// assertThat("xyz").isGreaterThan("xyz");
  /// assertThat("xyz").isGreaterThan("z");
  /// ```
  ///
  /// @param other the [String] to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is less than or equal to the given one.
  /// @since 3.11.0
  public SELF isGreaterThan(String other) {
    return executeAssertion(() -> assertGreaterThan(info, comparisonStrategy, actual, other));
  }

  /// Verifies that the actual value is greater than or equal to the given [String] according to
  /// [String#compareTo(String)].
  ///
  /// Note that it is possible to change the comparison strategy with
  /// [usingComparator][AssertWithComparator#usingComparator(Comparator)].
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed
  /// assertThat("xyz").isGreaterThanOrEqualTo("abc")
  ///                  .isGreaterThanOrEqualTo("xyz")
  ///                  .isGreaterThanOrEqualTo("xy")
  ///                  .isGreaterThanOrEqualTo("ABC");
  /// assertThat("XYZ").usingComparator(String.CASE_INSENSITIVE_ORDER)
  ///                  .isGreaterThanOrEqualTo("abc");
  ///
  /// // assertions fail
  /// assertThat("xyz").isGreaterThanOrEqualTo("xyzz");
  /// assertThat("xyz").isGreaterThanOrEqualTo("z");
  /// ```
  ///
  /// @param other the [String] to compare the actual value to.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is less than the given one.
  /// @since 3.11.0
  public SELF isGreaterThanOrEqualTo(String other) {
    return executeAssertion(() -> assertGreaterThanOrEqualTo(info, comparisonStrategy, actual, other));
  }

  /// Verifies that the actual value is in \[start, end] range (start included, end included) according to
  /// [String#compareTo(String)].
  ///
  /// Note that it is possible to change the comparison strategy with
  /// [usingComparator][AssertWithComparator#usingComparator(Comparator)].
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed
  /// assertThat("ab").isBetween("aa", "ac")
  ///                 .isBetween("ab", "ac")
  ///                 .isBetween("aa", "ab")
  ///                 .isBetween("ab", "ab")
  ///                 .isBetween("a", "c")
  ///                 .usingComparator(String.CASE_INSENSITIVE_ORDER)
  ///                 .isBetween("AA", "AC");
  ///
  /// // assertions fail
  /// assertThat("ab").isBetween("ac", "bc");
  /// assertThat("ab").isBetween("abc", "ac");
  /// ```
  ///
  /// @param startInclusive the start value (inclusive), expected not to be null.
  /// @param endInclusive the end value (inclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws AssertionError if the actual value is not in the \[start, end] range.
  /// @since 3.11.0
  public SELF isBetween(String startInclusive, String endInclusive) {
    return executeAssertion(() -> assertIsBetween(info, comparisonStrategy, actual, startInclusive, endInclusive));
  }

  /// Verifies that the actual value is strictly in `]start, end[` range (start excluded, end excluded) according to
  /// [String#compareTo(String)].
  ///
  /// Note that it is possible to change the comparison strategy with
  /// [usingComparator][AssertWithComparator#usingComparator(Comparator)].
  ///
  /// Examples:
  /// ```java
  /// // assertions succeed
  /// assertThat("ab").isStrictlyBetween("aa", "ac")
  ///                 .isStrictlyBetween("a", "c")
  ///                 .usingComparator(String.CASE_INSENSITIVE_ORDER)
  ///                 .isStrictlyBetween("AA", "AC");
  ///
  /// // assertions fail
  /// assertThat("ab").isStrictlyBetween("ac", "bc");
  /// assertThat("ab").isStrictlyBetween("ab", "ac");
  /// assertThat("ab").isStrictlyBetween("aa", "ab");
  /// assertThat("ab").isStrictlyBetween("abc", "ac");
  /// ```
  ///
  /// @param startExclusive the start value (exclusive), expected not to be null.
  /// @param endExclusive the end value (exclusive), expected not to be null.
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws NullPointerException if start value is `null`.
  /// @throws NullPointerException if end value is `null`.
  /// @throws AssertionError if the actual value is not in `]start, end[` range.
  /// @since 3.11.0
  public SELF isStrictlyBetween(String startExclusive, String endExclusive) {
    return executeAssertion(() -> assertIsStrictlyBetween(info, comparisonStrategy, actual, startExclusive, endExclusive));
  }

  /// Verifies that the actual value is a valid Base64 encoded string.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds
  /// assertThat("QXNzZXJ0Sg==").isBase64();
  ///
  /// // assertion succeeds even without padding as it is optional by specification
  /// assertThat("QXNzZXJ0Sg").isBase64();
  ///
  /// // assertion fails as it has invalid Base64 characters
  /// assertThat("inv@lid").isBase64();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not a valid Base64 encoded string.
  /// @since 3.16.0
  public SELF isBase64() {
    return executeAssertion(() -> {
      isNotNull();
      if (!isDecodable(Base64.getDecoder(), actual)) throw assertionError(shouldBeBase64(actual));
    });
  }

  /// Decodes the actual value as a Base64 encoded string, the decoded bytes becoming the new array under test.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds
  /// assertThat("QXNzZXJ0Sg==").asBase64Decoded().containsExactly("AssertJ".getBytes());
  ///
  /// // assertion succeeds even without padding as it is optional by specification
  /// assertThat("QXNzZXJ0Sg").asBase64Decoded().containsExactly("AssertJ".getBytes());
  ///
  /// // assertion fails as it has invalid Base64 characters
  /// assertThat("inv@lid").asBase64Decoded();
  /// ```
  ///
  /// @return a new [ByteArrayAssert] instance whose array under test is the result of the decoding.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not a valid Base64 encoded string.
  /// @since 3.22.0
  @CheckReturnValue
  public AbstractByteArrayAssert<?> asBase64Decoded() {
    return executeAssertionNavigation(() -> {
      isBase64();
      return new ByteArrayAssert(Base64.getDecoder().decode(actual)).withAssertionState(myself);
    }, ByteArrayAssert::nullByteArrayAssert);
  }

  /// Verifies that the actual value is a valid Base64 URL encoded string.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds
  /// assertThat("QXNzZXJ0SiA_").isBase64Url();
  ///
  /// // assertion fails as it has invalid Base64 URL characters
  /// assertThat("inv@lid").isBase64Url();
  /// ```
  ///
  /// @return this assertion object.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not a valid Base64 URL encoded string.
  /// @since 4.0.0
  public SELF isBase64Url() {
    return executeAssertion(() -> {
      isNotNull();
      if (!isDecodable(Base64.getUrlDecoder(), actual)) throw assertionError(shouldBeBase64Url(actual));
    });
  }

  /// Decodes the actual value as a Base64 URL encoded string (using [Base64#getUrlDecoder()]), the decoded bytes
  /// becoming the new array under test.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds
  /// assertThat("QXNzZXJ0SiA_").asBase64UrlDecoded().containsExactly("AssertJ ?".getBytes());
  ///
  /// // assertion fails as it has invalid Base64 URL characters
  /// assertThat("inv@lid").asBase64UrlDecoded();
  /// ```
  ///
  /// @return a new [ByteArrayAssert] instance whose array under test is the result of the decoding.
  /// @throws AssertionError if the actual value is `null`.
  /// @throws AssertionError if the actual value is not a valid Base64 URL encoded string.
  /// @since 4.0.0
  @CheckReturnValue
  public AbstractByteArrayAssert<?> asBase64UrlDecoded() {
    return executeAssertionNavigation(() -> {
      isBase64Url();
      return new ByteArrayAssert(Base64.getUrlDecoder().decode(actual)).withAssertionState(myself);
    }, ByteArrayAssert::nullByteArrayAssert);
  }

  /// Use the given custom comparator instead of relying on [String] natural comparator for the incoming assertions.
  ///
  /// The custom comparator is bound to an assertion instance, meaning that if a new assertion instance is created
  /// it is forgotten and the default ([String] natural comparator) is used.
  ///
  /// Examples :
  /// ```java
  /// // assertions succeed
  /// assertThat("abc").usingComparator(String.CASE_INSENSITIVE_ORDER)
  ///                  .isEqualTo("Abc")
  ///                  .isEqualTo("ABC");
  ///
  /// // assertion fails as it relies on String natural comparator
  /// assertThat("abc").isEqualTo("ABC");
  /// ```
  ///
  /// @param customComparator the comparator to use for the incoming assertions.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given comparator is `null`.
  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super String> customComparator) {
    return usingComparator(customComparator, null);
  }

  /// Use the given custom comparator instead of relying on [String] natural comparator for the incoming assertions.
  ///
  /// The custom comparator is bound to an assertion instance, meaning that if a new assertion instance is created
  /// it is forgotten and the default ([String] natural comparator) is used.
  ///
  /// Examples :
  /// ```java
  /// // assertions succeed
  /// assertThat("abc").usingComparator(String.CASE_INSENSITIVE_ORDER, "String case insensitive comparator")
  ///                  .isEqualTo("Abc")
  ///                  .isEqualTo("ABC");
  ///
  /// // assertion fails as it relies on String natural comparator
  /// assertThat("abc").isEqualTo("ABC");
  /// ```
  ///
  /// @param customComparator the comparator to use for the incoming assertions.
  /// @param customComparatorDescription comparator description to be used in assertion error messages
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given comparator is `null`.
  @Override
  @CheckReturnValue
  public SELF usingComparator(Comparator<? super String> customComparator, String customComparatorDescription) {
    return super.usingComparator(customComparator, customComparatorDescription);
  }

  @Override
  @CheckReturnValue
  public SELF usingDefaultComparator() {
    return super.usingDefaultComparator();
  }

  /// Verifies that the actual value is equal to expected build using [String#format(String, Object...)].
  ///
  /// Note that for this assertion to be called, **you must use a format template with parameters** otherwise
  /// [#isEqualTo(Object)] is called which does not perform any formatting. For example, if you only use `%n` in the
  /// template they won't be replaced.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds
  /// assertThat("R2D2").isEqualTo("%d%s%d%s", "R", 2, "D", 2);
  ///
  /// // assertion fails
  /// assertThat("C6PO").isEqualTo("%d%s%d%s", "R", 2, "D", 2);
  ///
  /// // assertion fails with java.lang.NullPointerException
  /// assertThat("1,A,2").isEqualTo(null, 1, "A", 2);
  ///
  /// // assertion fails with java.util.IllegalFormatException
  /// assertThat("1").isEqualTo("%s%s", 1);
  /// ```
  ///
  /// @param expectedStringTemplate the format template used to build the expected String.
  /// @param args the arguments referenced by the format specifiers in the format string.
  /// @return this assertion object.
  /// @throws NullPointerException if stringTemplate parameter is `null`.
  /// @throws AssertionError if the actual value is `null` as the template you provide must not be `null`.
  /// @throws java.util.IllegalFormatException as in [String#format(String, Object...)], see
  ///           [Details](https://docs.oracle.com/javase/8/docs/api/java/util/Formatter.html#detail) section of the
  ///           formatter class specification.
  /// @since 3.12.0
  public SELF isEqualTo(String expectedStringTemplate, Object... args) {
    requireNonNull(expectedStringTemplate, "The expectedStringTemplate must not be null");
    return super.isEqualTo(expectedStringTemplate.formatted(args));
  }

  /// Verifies that the actual value is equal to expected.
  ///
  /// This method needs to be overridden because otherwise [#isEqualTo(String, Object...)] is called from tests in
  /// Kotlin without args which breaks whenever the is `%` in the string.
  ///
  /// @param expected the given [String] to compare the actual to.
  /// @return this assertion object.
  /// @see Assert#isEqualTo(java.lang.Object)
  /// @since 3.13.0
  public SELF isEqualTo(String expected) {
    return super.isEqualTo(expected);
  }

  /// Parses the actual value as boolean, the parsed boolean becoming the new value under test.
  ///
  /// Note that only when the string is equal to the string "true", ignoring case, and can have leading and trailing
  /// space, the parsed value will be `true`. Otherwise, the value will be `false`.
  ///
  /// Examples:
  /// ```java
  /// assertThat("truE").asBoolean().isTrue();
  /// assertThat("false").asBoolean().isFalse();
  /// assertThat("foo bar").asBoolean().isFalse();
  /// assertThat((String) null).asBoolean().isFalse();
  /// ```
  ///
  /// @return a new [BooleanAssert] instance whose value under test is the result of the parse.
  /// @since 3.25.0
  public AbstractBooleanAssert<?> asBoolean() {
    return executeAssertionNavigation(() -> InstanceOfAssertFactories.BOOLEAN.createAssert(Boolean.parseBoolean(actual))
                                                                             .withAssertionState(myself),
                                      BooleanAssert::nullBooleanAssert);
  }

  /// Parses the actual value as byte, using radix 10, the parsed byte becoming the new value under test.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds:
  /// assertThat("127").asByte().isEqualTo((byte) 127);
  ///
  /// // assertions fail as the actual value is null or not a valid byte
  /// assertThat((String) null).asByte();
  /// assertThat("1L").asByte();
  /// ```
  ///
  /// @return a new [ByteAssert] instance whose value under test is the result of the parse.
  /// @throws AssertionError if the actual value is null or not a valid byte.
  /// @since 3.25.0
  public AbstractByteAssert<?> asByte() {
    return executeAssertionNavigation(() -> {
      try {
        return InstanceOfAssertFactories.BYTE.createAssert(Byte.parseByte(actual)).withAssertionState(myself);
      } catch (NumberFormatException e) {
        throw assertionErrorCreator.assertionError(info, shouldBeNumeric(actual, BYTE));
      }
    }, ByteAssert::nullByteAssert);
  }

  /// Encodes the actual value as byte array using the platform's [default charset][Charset#defaultCharset()],
  /// the encoded byte array becoming the new value under test.
  ///
  /// Examples:
  /// ```java
  /// assertThat("abc").bytes()
  ///                  .isEqualTo(new byte[] { 'a', 'b', 'c' });
  ///
  /// assertThat("").bytes()
  ///               .isEmpty();
  /// ```
  ///
  /// @return a new [AbstractByteArrayAssert] instance whose value under test is the result of parsing the string.
  /// @throws AssertionError if the actual string is `null`.
  /// @since 3.26.0
  public AbstractByteArrayAssert<?> bytes() {
    return executeAssertionNavigation(() -> {
      isNotNull();
      return InstanceOfAssertFactories.BYTE_ARRAY.createAssert(actual.getBytes()).withAssertionState(myself);
    }, ByteArrayAssert::nullByteArrayAssert);
  }

  /// Encodes the actual value as byte array using a specific [Charset], the encoded byte array becoming the new value
  /// under test.
  ///
  /// Examples:
  /// ```java
  /// assertThat("abc").bytes(StandardCharsets.US_ASCII)
  ///                  .isEqualTo("abc".getBytes(StandardCharsets.US_ASCII));
  ///
  /// assertThat("").bytes(StandardCharsets.US_ASCII)
  ///               .isEmpty();
  /// ```
  ///
  /// @param charset the [Charset] to be used to encode the string.
  /// @return a new [AbstractByteArrayAssert] instance whose value under test is the result of parsing the string.
  /// @throws NullPointerException if charset parameter is `null`.
  /// @throws AssertionError if the actual string is `null`.
  /// @since 3.26.0
  public AbstractByteArrayAssert<?> bytes(Charset charset) {
    return executeAssertionNavigation(() -> {
      isNotNull();
      requireNonNull(charset, "The charset must not be null");
      byte[] bytes = actual.getBytes(charset);
      return InstanceOfAssertFactories.BYTE_ARRAY.createAssert(bytes).withAssertionState(myself);
    }, ByteArrayAssert::nullByteArrayAssert);
  }

  /// Encodes the actual value as byte array using a specific [Charset], the encoded byte array becoming the new value
  /// under test.
  ///
  /// Examples:
  /// ```java
  /// assertThat("abc").bytes(StandardCharsets.US_ASCII)
  ///                  .isEqualTo("abc".getBytes(StandardCharsets.US_ASCII));
  ///
  /// assertThat("").bytes(StandardCharsets.US_ASCII)
  ///               .isEmpty();
  /// ```
  ///
  /// @param charsetName the Charset to be used to encode the string.
  /// @return a new [AbstractByteArrayAssert] instance whose value under test is the result of parsing the string.
  /// @throws NullPointerException if named charset parameter is `null`.
  /// @throws AssertionError if the actual string is `null` or if the named charset parameter is not supported.
  /// @since 3.26.0
  public AbstractByteArrayAssert<?> bytes(String charsetName) {
    return executeAssertionNavigation(() -> {
      isNotNull();
      requireNonNull(charsetName, "The charsetName must not be null");
      try {
        byte[] bytes = actual.getBytes(charsetName);
        return InstanceOfAssertFactories.BYTE_ARRAY.createAssert(bytes).withAssertionState(myself);
      } catch (UnsupportedEncodingException e) {
        throw assertionErrorCreator.assertionError(charsetName + " is not a supported Charset");
      }
    }, ByteArrayAssert::nullByteArrayAssert);
  }

  /// Parses the actual value as short, using radix 10, the parsed short becoming the new value under test.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds:
  /// assertThat("32767").asShort().isEqualTo((short) 32767);
  ///
  /// // assertions fail as the actual value is null or not a valid short:
  /// assertThat((String) null).asShort();
  /// assertThat("-32769").asShort();
  /// ```
  ///
  /// @return a new [ShortAssert] instance whose value under test is the result of the parse.
  /// @throws AssertionError if the actual value is null or not a valid short.
  /// @since 3.25.0
  public AbstractShortAssert<?> asShort() {
    return executeAssertionNavigation(() -> {
      try {
        return InstanceOfAssertFactories.SHORT.createAssert(Short.parseShort(actual)).withAssertionState(myself);
      } catch (NumberFormatException e) {
        throw assertionErrorCreator.assertionError(info, shouldBeNumeric(actual, SHORT));
      }
    }, ShortAssert::nullShortAssert);
  }

  /// Parses the actual value as integer, using radix 10, the parsed integer becoming the new value under test.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds:
  /// assertThat("2147483647").asInt().isEqualTo(2147483647);
  ///
  /// // assertions fail as the actual value is null or not a valid int:
  /// assertThat((String) null).asInt();
  /// assertThat("1e100").asInt();
  /// ```
  ///
  /// @return a new [IntegerAssert] instance whose value under test is the result of the parse.
  /// @throws AssertionError if the actual value is null or not a valid int.
  /// @since 3.25.0
  public AbstractIntegerAssert<?> asInt() {
    return executeAssertionNavigation(() -> {
      try {
        return InstanceOfAssertFactories.INTEGER.createAssert(Integer.parseInt(actual)).withAssertionState(myself);
      } catch (NumberFormatException e) {
        throw assertionErrorCreator.assertionError(info, shouldBeNumeric(actual, INTEGER));
      }
    }, IntegerAssert::nullIntegerAssert);
  }

  /// Parses the actual value as long, using radix 10, the parsed long becoming the new value under test.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds:
  /// assertThat("1").asLong().isEqualTo(1L);
  ///
  /// // assertions fail as the actual value is null or not a long:
  /// assertThat((String) null).asLong();
  /// assertThat("1e100").asLong();
  /// ```
  ///
  /// @return a new [LongAssert] instance whose value under test is the result of the parse.
  /// @throws AssertionError if the actual value is null or not a valid long.
  /// @since 3.25.0
  public AbstractLongAssert<?> asLong() {
    return executeAssertionNavigation(() -> {
      try {
        return InstanceOfAssertFactories.LONG.createAssert(Long.parseLong(actual)).withAssertionState(myself);
      } catch (NumberFormatException e) {
        throw assertionErrorCreator.assertionError(info, shouldBeNumeric(actual, LONG));
      }
    }, LongAssert::nullLongAssert);
  }

  /// Parses the actual value as float, the parsed float becoming the new value under test.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds:
  /// assertThat("1.2f").asFloat().isCloseTo(1.2f, withinPercentage(0.01));
  ///
  /// // assertions fail as the actual value is null or not a float:
  /// assertThat((String) null).asFloat();
  /// assertThat("foo").asFloat();
  /// ```
  ///
  /// @return a new [FloatAssert] instance whose value under test is the result of the parse.
  /// @throws AssertionError if the actual value is null or not a parseable float.
  /// @since 3.25.0
  public AbstractFloatAssert<?> asFloat() {
    return executeAssertionNavigation(() -> {
      try {
        return InstanceOfAssertFactories.FLOAT.createAssert(Float.parseFloat(actual)).withAssertionState(myself);
      } catch (NumberFormatException | NullPointerException e) {
        throw assertionErrorCreator.assertionError(info, shouldBeNumeric(actual, FLOAT));
      }
    }, FloatAssert::nullFloatAssert);
  }

  /// Parses the actual value as double, the parsed double becoming the new value under test.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds:
  /// assertThat("1.2e308").asDouble().isCloseTo(1.2e308, withinPercentage(0.001));
  ///
  /// // assertions fail as the actual value is null or not a double:
  /// assertThat((String) null).asDouble();
  /// assertThat("foo").asDouble();
  /// ```
  ///
  /// @return a new [DoubleAssert] instance whose value under test is the result of the parse.
  /// @throws AssertionError if the actual value is null or not a parseable double.
  /// @since 3.25.0
  public AbstractDoubleAssert<?> asDouble() {
    return executeAssertionNavigation(() -> {
      try {
        return InstanceOfAssertFactories.DOUBLE.createAssert(Double.parseDouble(actual)).withAssertionState(myself);
      } catch (NumberFormatException | NullPointerException e) {
        throw assertionErrorCreator.assertionError(info, shouldBeNumeric(actual, DOUBLE));
      }
    }, DoubleAssert::nullDoubleAssert);
  }

  private static boolean isDecodable(Base64.Decoder decoder, String value) {
    try {
      decoder.decode(value);
      return true;
    } catch (IllegalArgumentException e) {
      return false;
    }
  }
}
