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

import static org.assertj.core.internal.ArrayElementsAssertions.assertIsArray;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.internal.ArrayElementsAssertions;

/// Base implementation for Enumerable class assertions.
///
/// @author Joel Costigliola
/// @param <SELF> the "self" type of this assertion class.
/// @param <ACTUAL> the type of the "actual" value which is an Array of ELEMENT.
/// @param <ELEMENT> the type of the "actual" array element.
public abstract class AbstractEnumerableAssert<SELF extends AbstractEnumerableAssert<SELF, ACTUAL, ELEMENT>, ACTUAL, ELEMENT>
    extends AbstractAssertWithComparator<SELF, ACTUAL>
    implements EnumerableAssert<AbstractEnumerableAssert<SELF, ACTUAL, ELEMENT>, ELEMENT> {

  /**
   * Creates a new enumerable assertion.
   *
   * @param actual the actual enumerable value to verify
   * @param selfType the type of the concrete assertion
   */
  protected AbstractEnumerableAssert(final ACTUAL actual, final Class<?> selfType) {
    super(actual, selfType);
  }

  /// {@inheritDoc}
  ///
  /// Example with byte array:
  /// ```java
  /// // assertions will pass
  /// assertThat(new byte[] { 1, 2 }).hasSameSizeAs(new byte[] { 2, 3 });
  /// assertThat(new byte[] { 1, 2 }).hasSameSizeAs(new Byte[] { 2, 3 });
  /// assertThat(new byte[] { 1, 2 }).hasSameSizeAs(new int[] { 2, 3 });
  /// assertThat(new byte[] { 1, 2 }).hasSameSizeAs(new String[] { "1", "2" });
  ///
  /// // assertion will fail
  /// assertThat(new byte[] { 1, 2 }).hasSameSizeAs(new byte[] { 1, 2, 3 });
  /// ```
  /// 
  @Override
  public SELF hasSameSizeAs(Object other) {
    return executeAssertion(() -> {
      assertIsArray(info, other);
      ArrayElementsAssertions.assertHasSameSizeAs(info, actual, other);
    });
  }

  /// Enable hexadecimal object representation of Iterable elements instead of standard java representation in error
  /// messages.
  ///
  /// It can be useful to better understand what the error was with a more meaningful error message.
  ///
  /// Example
  /// ```java
  /// assertThat(new byte[] { 0x10, 0x20 }).inHexadecimal().contains(new byte[] { 0x30 });
  /// ```
  ///
  /// With standard error message:
  /// ```java
  /// Expecting:
  ///  <[16, 32]>
  /// to contain:
  ///  <[48]>
  /// but could not find:
  ///  <[48]>
  /// ```
  ///
  /// With Hexadecimal error message:
  /// ```java
  /// Expecting:
  ///  <[0x10, 0x20]>
  /// to contain:
  ///  <[0x30]>
  /// but could not find:
  ///  <[0x30]>
  /// ```
  ///
  /// @return `this` assertion object.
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

}
