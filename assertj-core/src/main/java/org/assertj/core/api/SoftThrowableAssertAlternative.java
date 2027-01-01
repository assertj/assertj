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

import org.assertj.core.description.Description;

/// [ThrowableAssertAlternative] subclass used in soft assertions.
///
/// Assertion methods for [java.lang.Throwable] similar to [ThrowableAssert] but with assertions methods named
/// differently to make testing code fluent (ex : `withMessage` instead of `hasMessage`).
/// ```java
/// SoftAssertions softly = new SoftAssertions();
///
/// softly.assertThatExceptionOfType(IOException.class).isThrownBy(() -> { throw new IOException("boom! tcha!"); });
///           .withMessage("boom! %s", "tcha!");
/// ```
///
/// This class is linked with the [ThrowableTypeAssert] and allow to check that an exception type is thrown by a lambda.
///
/// @param <ACTUAL> the actual throwable type
/// @since 3.23.0
public class SoftThrowableAssertAlternative<ACTUAL extends Throwable> extends ThrowableAssertAlternative<ACTUAL> {

  private final ThrowableAssert<ACTUAL> softThrowableAssert;

  /// Creates a soft throwable assertion.
  ///
  /// @param actual the actual throwable
  /// @param softAssertionsProvider the soft assertions provider
  public SoftThrowableAssertAlternative(final ACTUAL actual, SoftAssertionsProvider softAssertionsProvider) {
    super(actual);
    softThrowableAssert = softAssertionsProvider.soft(new ThrowableAssert<>(actual));
  }

  @Override
  public SoftThrowableAssertAlternative<ACTUAL> as(Description description) {
    super.as(description);
    return this;
  }

  @Override
  protected ThrowableAssert<ACTUAL> getDelegate() {
    return softThrowableAssert;
  }
}
