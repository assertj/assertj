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
package org.assertj.tests.core.api.function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.function.ThrowingFunction.of;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.Function;

import org.assertj.core.api.function.ThrowingFunction;
import org.assertj.core.api.iterable.ThrowingExtractor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ThrowingFunction_of_Test {

  @TempDir
  Path tempDir;

  @Test
  void should_use_checked_exception_method_reference_as_a_function() throws IOException {
    // GIVEN
    Path file = Files.writeString(tempDir.resolve("report.txt"), "first");
    Function<Path, Long> function = of(Files::size);
    // WHEN
    Long result = function.apply(file);
    // THEN
    then(result).isEqualTo(5L);
  }

  @Test
  void should_reject_a_null_function() {
    // GIVEN
    ThrowingFunction<String, String> function = null;
    // WHEN
    Throwable thrown = catchThrowable(() -> of(function));
    // THEN
    then(thrown).isInstanceOf(NullPointerException.class).hasMessage("The function must not be null");
  }

  @Test
  void should_wrap_checked_exceptions() {
    // GIVEN
    IOException cause = new IOException("failure");
    Function<String, String> function = of(input -> {
      throw cause;
    });
    // WHEN
    Throwable thrown = catchThrowable(() -> function.apply("first"));
    // THEN
    then(thrown).isExactlyInstanceOf(RuntimeException.class).hasMessage(cause.toString()).hasCause(cause);
  }

  @Test
  void should_allow_callers_to_handle_the_original_checked_exception() {
    // GIVEN
    IOException cause = new IOException("failure");
    ThrowingFunction<String, String> function = of(input -> {
      throw cause;
    });
    // WHEN
    Throwable thrown = catchThrowable(() -> function.applyWithException("first"));
    // THEN
    then(thrown).isSameAs(cause);
  }

  @SuppressWarnings("deprecation")
  @Test
  void should_adapt_an_existing_throwing_extractor() throws IOException {
    // GIVEN
    Path file = Files.writeString(tempDir.resolve("report.txt"), "first");
    ThrowingExtractor<Path, Long, IOException> extractor = Files::size;
    // WHEN
    Function<Path, Long> function = of(extractor::extractThrows);
    // THEN
    then(function.apply(file)).isEqualTo(5L);
  }

  @Test
  void should_propagate_runtime_exceptions_unchanged() {
    // GIVEN
    RuntimeException exception = new IllegalStateException("failure");
    Function<String, String> throwingException = of(input -> {
      throw exception;
    });
    // WHEN
    Throwable thrown = catchThrowable(() -> throwingException.apply("first"));
    // THEN
    then(thrown).isSameAs(exception);
  }

  @Test
  void should_propagate_errors_unchanged() {
    // GIVEN
    AssertionError error = new AssertionError("failure");
    Function<String, String> throwingError = of(input -> {
      throw error;
    });
    // WHEN
    Throwable thrown = catchThrowable(() -> throwingError.apply("first"));
    // THEN
    then(thrown).isSameAs(error);
  }

  @Test
  void should_work_with_iterable_extracting() throws IOException {
    // GIVEN
    List<Path> values = createFiles();
    // WHEN/THEN
    assertThat(values).extracting(of(Files::size))
                      .containsExactly(13L, 12L);
  }

  @Test
  void should_work_with_iterable_map() throws IOException {
    // GIVEN
    List<Path> values = createFiles();
    // WHEN/THEN
    assertThat(values).map(of(Files::size))
                      .containsExactly(13L, 12L);
  }

  @Test
  void should_work_with_iterable_flat_extracting() throws IOException {
    // GIVEN
    List<Path> values = createFiles();
    // WHEN/THEN
    assertThat(values).flatExtracting(of(Files::readAllLines))
                      .containsExactly("first", "content", "second", "value");
  }

  @Test
  void should_work_with_iterable_flat_map() throws IOException {
    // GIVEN
    List<Path> values = createFiles();
    // WHEN/THEN
    assertThat(values).flatMap(of(Files::readAllLines))
                      .containsExactly("first", "content", "second", "value");
  }

  @Test
  void should_work_with_iterable_flat_extracting_multiple_functions() throws IOException {
    // GIVEN
    List<Path> values = createFiles();
    // WHEN/THEN
    assertThat(values).flatExtracting(of(Files::size), of(Files::size))
                      .containsExactly(13L, 13L, 12L, 12L);
  }

  @Test
  void should_work_with_iterable_flat_map_multiple_functions() throws IOException {
    // GIVEN
    List<Path> values = createFiles();
    // WHEN/THEN
    assertThat(values).flatMap(of(Files::size), of(Files::size))
                      .containsExactly(13L, 13L, 12L, 12L);
  }

  @Test
  void should_work_with_array_extracting() throws IOException {
    // GIVEN
    Path[] values = createFiles().toArray(Path[]::new);
    // WHEN/THEN
    assertThat(values).extracting(of(Files::size))
                      .containsExactly(13L, 12L);
  }

  @Test
  void should_work_with_array_flat_extracting() throws IOException {
    // GIVEN
    Path[] values = createFiles().toArray(Path[]::new);
    // WHEN/THEN
    assertThat(values).flatExtracting(of(Files::readAllLines))
                      .containsExactly("first", "content", "second", "value");
  }

  @Test
  void should_work_with_atomic_reference_array_extracting() throws IOException {
    // GIVEN
    Path[] values = createFiles().toArray(Path[]::new);
    // WHEN/THEN
    assertThat(new AtomicReferenceArray<>(values)).extracting(of(Files::size))
                                                  .containsExactly(13L, 12L);
  }

  @Test
  void should_work_with_atomic_reference_array_flat_extracting() throws IOException {
    // GIVEN
    Path[] values = createFiles().toArray(Path[]::new);
    // WHEN/THEN
    assertThat(new AtomicReferenceArray<>(values)).flatExtracting(of(Files::readAllLines))
                                                  .containsExactly("first", "content", "second", "value");
  }

  private List<Path> createFiles() throws IOException {
    Path first = Files.writeString(tempDir.resolve("first.txt"), "first\ncontent");
    Path second = Files.writeString(tempDir.resolve("second.txt"), "second\nvalue");
    return List.of(first, second);
  }

}
