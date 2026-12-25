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
package org.assertj.tests.core.util.function;

import static org.assertj.core.api.BDDAssertions.catchRuntimeException;
import static org.assertj.core.api.BDDAssertions.catchThrowable;
import static org.assertj.core.api.BDDAssertions.then;

import java.io.IOException;

import org.assertj.core.util.function.ThrowingConsumer;
import org.junit.jupiter.api.Test;

class ThrowingConsumerTest {

  @Test
  void accept_should_rethrow_unchecked_exception() {
    // GIVEN
    ThrowingConsumer<Object> underTest = this::throwIllegalArgumentException;
    // WHEN
    RuntimeException exception = catchRuntimeException(() -> underTest.accept(this));
    // THEN
    then(exception).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void accept_should_rethrow_error() {
    // GIVEN
    ThrowingConsumer<Object> underTest = this::throwError;
    // WHEN
    Throwable throwable = catchThrowable(() -> underTest.accept(this));
    // THEN
    then(throwable).isInstanceOf(Error.class);
  }

  @Test
  void accept_should_wrap_checked_exception() {
    // GIVEN
    ThrowingConsumer<Object> underTest = this::throwIOException;
    // WHEN
    RuntimeException exception = catchRuntimeException(() -> underTest.accept(this));
    // THEN
    then(exception).hasCauseInstanceOf(IOException.class);
  }

  @Test
  void accept_should_wrap_throwable() {
    // GIVEN
    ThrowingConsumer<Object> underTest = this::throwThrowable;
    // WHEN
    Throwable throwable = catchThrowable(() -> underTest.accept(this));
    // THEN
    then(throwable).hasCauseInstanceOf(Throwable.class);
  }

  @Test
  void of_should_accept_method_reference_throwing_checked_exception() {
    // GIVEN
    ThrowingConsumer<Object> underTest = ThrowingConsumer.of(this::throwIOException);
    // WHEN
    RuntimeException exception = catchRuntimeException(() -> underTest.accept(this));
    // THEN
    then(exception).hasCauseInstanceOf(IOException.class);
  }

  @Test
  void of_should_accept_method_reference_throwing_throwable() {
    // GIVEN
    ThrowingConsumer<Object> underTest = ThrowingConsumer.of(this::throwThrowable);
    // WHEN
    RuntimeException exception = catchRuntimeException(() -> underTest.accept(this));
    // THEN
    then(exception).hasCauseInstanceOf(Throwable.class);
  }

  private void throwIllegalArgumentException(Object input) {
    throw new IllegalArgumentException();
  }

  private void throwIOException(Object input) throws IOException {
    throw new IOException();
  }

  private void throwError(Object input) {
    throw new Error();
  }

  private void throwThrowable(Object input) throws Throwable {
    throw new Throwable();
  }

}
