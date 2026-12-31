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
package org.assertj.tests.core.api.path;

import static java.nio.file.Files.createDirectory;
import static java.nio.file.Files.createFile;
import static java.nio.file.Files.readAllBytes;
import static java.nio.file.StandardOpenOption.WRITE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldBeReadable.shouldBeReadable;
import static org.assertj.core.error.ShouldExist.shouldExist;
import static org.assertj.core.error.ShouldHaveBinaryContent.shouldHaveBinaryContent;
import static org.assertj.core.util.FailureMessages.actualIsNull;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.junit.jupiter.api.condition.OS.LINUX;
import static org.junit.jupiter.api.condition.OS.WINDOWS;

import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;

import org.assertj.core.error.BinaryDiffResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.opentest4j.AssertionFailedError;
import org.opentest4j.FileInfo;

class PathAssert_hasSameBinaryContentAs_Test {

  @TempDir
  Path tempDir;

  @Test
  void should_fail_if_expected_is_null() throws IOException {
    // GIVEN
    Path actual = createFile(tempDir.resolve("actual"));
    // WHEN
    Throwable thrown = catchThrowable(() -> assertThat(actual).hasSameBinaryContentAs(null));
    // THEN
    then(thrown).isInstanceOf(NullPointerException.class)
                .hasMessage("The given Path to compare actual content to should not be null");
  }

  @Test
  void should_fail_if_expected_does_not_exist() throws IOException {
    // GIVEN
    Path actual = createFile(tempDir.resolve("actual"));
    Path expected = tempDir.resolve("non-existent");
    // WHEN
    Throwable thrown = catchThrowable(() -> assertThat(actual).hasSameBinaryContentAs(expected));
    // THEN
    then(thrown).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The given Path <%s> to compare actual content to should exist", expected);
  }

  @Test
  @DisabledOnOs(value = WINDOWS, disabledReason = "gh-2312")
  void should_fail_if_expected_is_not_readable() throws IOException {
    // GIVEN
    Path actual = createFile(tempDir.resolve("actual"));
    Path expected = createFile(tempDir.resolve("expected"));
    expected.toFile().setReadable(false);
    // WHEN
    Throwable thrown = catchThrowable(() -> assertThat(actual).hasSameBinaryContentAs(expected));
    // THEN
    then(thrown).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The given Path <%s> to compare actual content to should be readable", expected);
  }

  @Test
  void should_fail_if_actual_is_null() throws IOException {
    // GIVEN
    Path actual = null;
    Path expected = createFile(tempDir.resolve("expected"));
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).hasSameBinaryContentAs(expected));
    // THEN
    then(error).hasMessage(actualIsNull());
  }

  @Test
  void should_fail_if_actual_does_not_exist() throws IOException {
    // GIVEN
    Path actual = tempDir.resolve("non-existent");
    Path expected = createFile(tempDir.resolve("expected"));
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).hasSameBinaryContentAs(expected));
    // THEN
    then(error).hasMessage(shouldExist(actual).create());
  }

  @Test
  @DisabledOnOs(value = WINDOWS, disabledReason = "gh-2312")
  void should_fail_if_actual_is_not_readable() throws IOException {
    // GIVEN
    Path actual = createFile(tempDir.resolve("actual"));
    actual.toFile().setReadable(false);
    Path expected = createFile(tempDir.resolve("expected"));
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).hasSameBinaryContentAs(expected));
    // THEN
    then(error).hasMessage(shouldBeReadable(actual).create());
  }

  @ParameterizedTest
  @CsvSource({
      "Content, US-ASCII, US-ASCII",
      "Content, US-ASCII, ISO_8859_1",
      "Content, US-ASCII, UTF-8",
  })
  void should_pass_if_actual_has_the_same_content_as_expected(String content,
                                                              Charset actualCharset,
                                                              Charset expectedCharset) throws IOException {
    // GIVEN
    Path actual = Files.write(tempDir.resolve("actual"), content.getBytes(actualCharset));
    Path expected = Files.write(tempDir.resolve("expected"), content.getBytes(expectedCharset));
    // WHEN/THEN
    then(actual).hasSameBinaryContentAs(expected);
  }

  @ParameterizedTest
  @ValueSource(booleans = { true, false })
  void should_fail_with_wrapped_IOException_when_either_path_is_a_directory(boolean actualIsDirectory) throws IOException {
    // GIVEN
    Path directory = createDirectory(tempDir.resolve("directory"));
    Path file = Files.write(tempDir.resolve("file"), new byte[] { 1 });
    Path actual = actualIsDirectory ? directory : file;
    Path expected = actualIsDirectory ? file : directory;
    // WHEN
    Throwable thrown = catchThrowable(() -> assertThat(actual).hasSameBinaryContentAs(expected));
    // THEN
    then(thrown).isInstanceOf(UncheckedIOException.class)
                .hasMessage("Unable to compare contents of paths:<%s> and:<%s>", actual, expected)
                .hasCauseInstanceOf(IOException.class);
  }

  @ParameterizedTest
  @CsvSource({ "1, 2", "2, 1" })
  void should_fail_with_both_sizes_when_the_files_have_different_sizes(int actualSize, int expectedSize) throws IOException {
    // GIVEN
    byte[] actualBytes = new byte[actualSize];
    byte[] expectedBytes = new byte[expectedSize];
    expectedBytes[0] = 1;
    Path actual = Files.write(tempDir.resolve("actual"), actualBytes);
    Path expected = Files.write(tempDir.resolve("expected"), expectedBytes);
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).hasSameBinaryContentAs(expected));
    // THEN
    then(error).isInstanceOf(AssertionFailedError.class)
               .hasMessageContaining("sizes differ:")
               .hasMessageContaining("expected: %s bytes".formatted(expectedSize))
               .hasMessageContaining("actual: %s bytes".formatted(actualSize))
               .hasMessageNotContaining("offset");
  }

  @ParameterizedTest
  @ValueSource(ints = { 0, 8192, 16384 })
  void should_fail_at_the_first_different_byte_when_the_files_have_the_same_size(int offset) throws IOException {
    // GIVEN
    byte[] actualBytes = new byte[16385];
    byte[] expectedBytes = new byte[actualBytes.length];
    actualBytes[offset] = (byte) 0xA5;
    expectedBytes[offset] = (byte) 0xFE;
    Path actual = Files.write(tempDir.resolve("actual"), actualBytes);
    Path expected = Files.write(tempDir.resolve("expected"), expectedBytes);
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).hasSameBinaryContentAs(expected));
    // THEN
    then(error).isInstanceOf(AssertionFailedError.class)
               .hasMessage(shouldHaveBinaryContent(actual, new BinaryDiffResult(offset, 0xFE, 0xA5)).create());
  }

  @ParameterizedTest
  @ValueSource(ints = { 0, 1024 })
  void should_pass_and_return_the_same_assertion_for_equal_files(int blocks) throws IOException {
    // GIVEN
    byte[] block = new byte[4096];
    block[0] = (byte) 0xFF;
    Path actual = tempDir.resolve("actual");
    try (OutputStream stream = Files.newOutputStream(actual)) {
      for (int i = 0; i < blocks; i++) {
        stream.write(block);
      }
    }
    Path expected = Files.copy(actual, tempDir.resolve("expected"));
    var assertion = assertThat(actual);
    // WHEN
    var result = assertion.hasSameBinaryContentAs(expected);
    // THEN
    then(result).isSameAs(assertion);
  }

  @Test
  void should_fail_with_file_info_actual_and_expected() throws IOException {
    // GIVEN
    Path actual = Files.write(tempDir.resolve("actual"), "actual".getBytes());
    Path expected = Files.write(tempDir.resolve("expected"), "expected".getBytes());
    byte[] actualBytes = readAllBytes(actual);
    byte[] expectedBytes = readAllBytes(expected);
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).hasSameBinaryContentAs(expected));
    // THEN
    then(error).isInstanceOf(AssertionFailedError.class);
    var assertionFailedError = (AssertionFailedError) error;
    then(assertionFailedError.getActual().getValue()).isInstanceOfSatisfying(FileInfo.class, fileInfo -> {
      then(fileInfo.getPath()).isEqualTo(actual.toAbsolutePath().toString());
      then(fileInfo.getContents()).isEqualTo(actualBytes);
    });
    then(assertionFailedError.getExpected().getValue()).isInstanceOfSatisfying(FileInfo.class, fileInfo -> {
      then(fileInfo.getPath()).isEqualTo(expected.toAbsolutePath().toString());
      then(fileInfo.getContents()).isEqualTo(expectedBytes);
    });
  }

  @Test
  void should_fail_without_file_info_when_the_files_are_too_big_to_attach() throws IOException {
    // GIVEN
    int size = 8 * 1024 * 1024 + 1;
    Path actual = createFileOfSize("actual", size);
    Path expected = createFileOfSize("expected", size);
    Files.write(expected, new byte[] { 1 }, WRITE);
    // WHEN
    var error = expectAssertionError(() -> assertThat(actual).hasSameBinaryContentAs(expected));
    // THEN
    then(error).isNotInstanceOf(AssertionFailedError.class)
               .hasMessage(shouldHaveBinaryContent(actual, new BinaryDiffResult(0, 1, 0)).create());
  }

  @Test
  @EnabledOnOs(LINUX)
  void should_compare_the_contents_of_virtual_files_that_report_a_size_of_zero() throws IOException {
    // GIVEN
    Path actual = Path.of("/proc/version");
    Path expected = Files.write(tempDir.resolve("expected"), Files.readAllBytes(actual));
    // WHEN/THEN
    then(actual).hasSameBinaryContentAs(expected);
  }

  private Path createFileOfSize(String name, long size) throws IOException {
    Path path = tempDir.resolve(name);
    try (var file = new RandomAccessFile(path.toFile(), "rw")) {
      file.setLength(size);
    }
    return path;
  }

}
