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

// extends AbstractAssert just for skipping assertion when a soft assertion precondition fails
/// Intermediate assertion providing access to a captured throwable.
@SuppressWarnings("rawtypes")
public class WithThrowable extends AbstractAssert { //
  private final Throwable throwable;

  WithThrowable(Throwable exception) {
    // noinspection unchecked
    super(exception, WithThrowable.class);
    this.throwable = exception;
  }

  // used as a soft assertion fallback where we are skipping any further assertions
  // the skipping assertion behavior is propagated to ThrowableAssertAlternative
  static WithThrowable dummyWithThrowable() {
    return new WithThrowable(new Throwable());
  }

  /// Checks that the underlying throwable is of the given type and returns a [ThrowableAssertAlternative] to chain
  /// further assertions on the underlying throwable.
  ///
  /// Equivalent to `withThrowableThat().isInstanceOf(type)`
  ///
  /// @param type the expected [Throwable] type
  /// @return a [ThrowableAssertAlternative] built with underlying throwable.
  public ThrowableAssertAlternative<?> withThrowableOfType(Class<? extends Throwable> type) {
    return withThrowableThat().isInstanceOf(type);
  }

  /// Returns a [ThrowableAssertAlternative] to chain assertions on the underlying throwable.
  ///
  /// @return a [ThrowableAssertAlternative] built with underlying throwable.
  @CheckReturnValue
  public ThrowableAssertAlternative<?> withThrowableThat() {
    return new ThrowableAssertAlternative<>(throwable).withAssertionState(this);
  }

}
