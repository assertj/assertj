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

import static java.nio.file.Files.newInputStream;
import static java.nio.file.Files.readAllBytes;
import static java.nio.file.Files.readString;
import static java.nio.file.Files.walk;
import static java.util.Comparator.comparing;
import static java.util.Objects.requireNonNull;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.FileSizeAssert.nullFileSizeAssert;
import static org.assertj.core.error.ShouldBeAbsolutePath.shouldBeAbsolutePath;
import static org.assertj.core.error.ShouldBeDirectory.shouldBeDirectory;
import static org.assertj.core.error.ShouldBeEmpty.shouldBeEmpty;
import static org.assertj.core.error.ShouldBeEmptyDirectory.shouldBeEmptyDirectory;
import static org.assertj.core.error.ShouldBeExecutable.shouldBeExecutable;
import static org.assertj.core.error.ShouldBeFile.shouldBeFile;
import static org.assertj.core.error.ShouldBeHidden.shouldBeHidden;
import static org.assertj.core.error.ShouldBeReadable.shouldBeReadable;
import static org.assertj.core.error.ShouldBeRelativePath.shouldBeRelativePath;
import static org.assertj.core.error.ShouldBeWritable.shouldBeWritable;
import static org.assertj.core.error.ShouldContain.directoryShouldContain;
import static org.assertj.core.error.ShouldContainRecursively.directoryShouldContainRecursively;
import static org.assertj.core.error.ShouldExist.shouldExist;
import static org.assertj.core.error.ShouldHaveBinaryContent.shouldHaveBinaryContent;
import static org.assertj.core.error.ShouldHaveContent.shouldHaveContent;
import static org.assertj.core.error.ShouldHaveDigest.shouldHaveDigest;
import static org.assertj.core.error.ShouldHaveExtension.shouldHaveExtension;
import static org.assertj.core.error.ShouldHaveName.shouldHaveName;
import static org.assertj.core.error.ShouldHaveNoExtension.shouldHaveNoExtension;
import static org.assertj.core.error.ShouldHaveNoParent.shouldHaveNoParent;
import static org.assertj.core.error.ShouldHaveParent.shouldHaveParent;
import static org.assertj.core.error.ShouldHaveSameContent.shouldHaveSameContent;
import static org.assertj.core.error.ShouldHaveSize.shouldHaveSize;
import static org.assertj.core.error.ShouldNotBeEmpty.shouldNotBeEmpty;
import static org.assertj.core.error.ShouldNotBeHidden.shouldNotBeHidden;
import static org.assertj.core.error.ShouldNotContain.directoryShouldNotContain;
import static org.assertj.core.error.ShouldNotExist.shouldNotExist;
import static org.assertj.core.internal.Digests.digestDiff;
import static org.assertj.core.internal.Digests.fromHex;
import static org.assertj.core.util.Files.getFileNameExtension;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Preconditions.checkArgument;

import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.error.BinaryDiffResult;
import org.assertj.core.error.DigestDiff;
import org.assertj.core.internal.BinaryDiff;
import org.assertj.core.internal.Diff;
import org.assertj.core.internal.FileContent;
import org.assertj.core.util.diff.Delta;

/**
 * Base class for all implementations of assertions for {@link File}s.
 *
 * @param <SELF> the "self" type of this assertion class. Please read &quot;<a href="https://bit.ly/1IZIRcY"
 *          target="_blank">Emulating 'self types' using Java Generics to simplify fluent API implementation</a>&quot;
 *          for more details.
 *
 * @author David DIDIER
 * @author Yvonne Wang
 * @author Alex Ruiz
 * @author Olivier Michallat
 * @author Olivier Demeijer
 * @author Mikhail Mazursky
 * @author Jean-Christophe Gay
 * @author Valeriy Vyrva
 * @author Nikolaos Georgiou
 * @author Rostyslav Ivankiv
 */
public abstract class AbstractFileAssert<SELF extends AbstractFileAssert<SELF>> extends AbstractAssertWithComparator<SELF, File> {

  private static final String UNABLE_TO_COMPARE_FILE_CONTENTS = "Unable to compare contents of files:<%s> and:<%s>";
  private static final FileFilter ANY = any -> true;
  private static final Diff DIFF = new Diff();
  private static final BinaryDiff BINARY_DIFF = new BinaryDiff();

  private Charset charset = Charset.defaultCharset();

  /**
   * Creates a new {@link File} assertion.
   *
   * @param actual the actual file to verify
   * @param selfType the type of the concrete assertion
   */
  protected AbstractFileAssert(File actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the actual `File` exists, regardless it's a file or directory.
  ///
  /// Example:
  /// ```java
  /// File tmpFile = File.createTempFile("tmp", "txt");
  /// File tmpDir = Files.createTempDirectory("tmpDir").toFile();
  ///
  /// // assertions will pass
  /// assertThat(tmpFile).exists();
  /// assertThat(tmpDir).exists();
  ///
  /// tmpFile.delete();
  /// tmpDir.delete();
  ///
  /// // assertions will fail
  /// assertThat(tmpFile).exists();
  /// assertThat(tmpDir).exists();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` does not exist.
  public SELF exists() {
    return executeAssertion(this::assertExists);
  }

  /// Verifies that the actual `File` does not exist.
  ///
  /// Example:
  /// ```java
  /// File parentDir = Files.createTempDirectory("tmpDir").toFile();
  /// File tmpDir = new File(parentDir, "subDir");
  /// File tmpFile = new File(parentDir, "a.txt");
  ///
  /// // assertions will pass
  /// assertThat(tmpDir).doesNotExist();
  /// assertThat(tmpFile).doesNotExist();
  ///
  /// tmpDir.mkdir();
  /// tmpFile.createNewFile();
  ///
  /// // assertions will fail
  /// assertThat(tmpFile).doesNotExist();
  /// assertThat(tmpDir).doesNotExist();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` exists.
  public SELF doesNotExist() {
    return executeAssertion(this::assertDoesNotExist);
  }

  /// Verifies that the actual `File` is an existing file.
  ///
  /// Example:
  /// ```java
  /// File tmpFile = File.createTempFile("tmp", "txt");
  ///
  /// // assertion will pass
  /// assertThat(tmpFile).isFile();
  ///
  /// tmpFile.delete();
  /// File tmpDir = Files.createTempDirectory("tmpDir").toFile();
  ///
  /// // assertions will fail
  /// assertThat(tmpFile).isFile();
  /// assertThat(tmpDir).isFile();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` is not an existing file.
  public SELF isFile() {
    return executeAssertion(this::assertIsFile);
  }

  /// Verifies that the actual `File` is an existing directory.
  ///
  /// Example:
  /// ```java
  /// File tmpDir = Files.createTempDirectory("tmpDir").toFile();
  ///
  /// // assertion will pass
  /// assertThat(tmpDir).isDirectory();
  ///
  /// tmpDir.delete();
  /// File tmpFile = File.createTempFile("tmp", "txt");
  ///
  /// // assertions will fail
  /// assertThat(tmpFile).isDirectory();
  /// assertThat(tmpDir).isDirectory();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` is not an existing file.
  public SELF isDirectory() {
    return executeAssertion(this::assertIsDirectory);
  }

  /// Verifies that the actual `File` is an absolute path.
  ///
  /// Example:
  /// ```java
  /// File absoluteFile = File.createTempFile("tmp", "txt");
  ///
  /// // assertions will pass
  /// assertThat(absoluteFile).isAbsolute();
  ///
  /// File relativeFile = new File("./test");
  ///
  /// // assertion will fail
  /// assertThat(relativeFile).isAbsolute();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` is not an absolute path.
  public SELF isAbsolute() {
    return executeAssertion(this::assertIsAbsolute);
  }

  /// Verifies that the actual `File` is a relative path.
  ///
  /// Example:
  /// ```java
  /// File relativeFile = new File("./test");
  ///
  /// // assertion will pass
  /// assertThat(relativeFile).isRelative();
  ///
  /// File absoluteFile = File.createTempFile("tmp", "txt");
  ///
  /// // assertion will fail
  /// assertThat(absoluteFile).isRelative();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` is not a relative path.
  public SELF isRelative() {
    return executeAssertion(this::assertIsRelative);
  }

  /// Verifies that the actual `File` can be read by the application (alias of [#canRead()])
  ///
  /// Example:
  /// ```java
  /// File tmpFile = File.createTempFile("tmp", "txt");
  /// File tmpDir = Files.createTempDirectory("tmp").toFile();
  ///
  /// // assertions will pass
  /// assertThat(tmpFile).isReadable();
  /// assertThat(tmpDir).isReadable();
  ///
  /// tmpFile.setReadable(false);
  /// tmpDir.setReadable(false);
  ///
  /// // assertions will fail
  /// assertThat(tmpFile).isReadable();
  /// assertThat(tmpDir).isReadable();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` can not be read by the application.
  /// @see #canRead()
  /// @since 3.21.0
  public SELF isReadable() {
    return canRead();
  }

  /// Verifies that the actual `File` is executable.
  ///
  /// Example:
  /// ```java
  /// File tmpFile = java.nio.file.Files.createTempFile("executable_file", ".sh").toFile();
  ///
  /// tmpFile.setExecutable(true);
  /// // assertions succeeds
  /// assertThat(tmpFile).isExecutable();
  ///
  /// tmpFile.setExecutable(false);
  /// // assertions fails
  /// assertThat(tmpFile).isExecutable();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` can not be executed.
  /// @since 3.24.0
  public SELF isExecutable() {
    return executeAssertion(this::assertIsExecutable);
  }

  /**
   * Verifies that the content of the actual {@code File} is equal to the content of the given one.
   * The charset to use when reading the actual file can be provided with {@link #usingCharset(Charset)} or
   * {@link #usingCharset(String)} prior to calling this method; if not, the platform's default charset (as returned by
   * {@link Charset#defaultCharset()}) will be used.
   * <p>
   * Examples:
   * <pre><code class="java"> // use the default charset
   * File xFile = Files.write(Paths.get("xfile.txt"), "The Truth Is Out There".getBytes()).toFile();
   * File xFileClone = Files.write(Paths.get("xfile-clone.txt"), "The Truth Is Out There".getBytes()).toFile();
   * File xFileFrench = Files.write(Paths.get("xfile-french.txt"), "La Vérité Est Ailleurs".getBytes()).toFile();
   * // use UTF-8 charset
   * File xFileUTF8 = Files.write(Paths.get("xfile-clone.txt"), Arrays.asList("The Truth Is Out There"), StandardCharsets.UTF_8).toFile();
   *
   * // The following assertion succeeds (default charset is used):
   * assertThat(xFile).hasSameTextualContentAs(xFileClone);
   * // The following assertion succeeds (UTF-8 charset is used to read xFile):
   * assertThat(xFileUTF8).usingCharset("UTF-8").hasSameTextualContentAs(xFileClone);
   *
   * // The following assertion fails:
   * assertThat(xFile).hasSameTextualContentAs(xFileFrench);</code></pre>
   *
   * @param expected the given {@code File} to compare the actual {@code File} to.
   * @return {@code this} assertion object.
   * @throws NullPointerException if the given {@code File} is {@code null}.
   * @throws IllegalArgumentException if the given {@code File} is not an existing file.
   * @throws AssertionError if the actual {@code File} is {@code null}.
   * @throws AssertionError if the actual {@code File} is not an existing file.
   * @throws UncheckedIOException if an I/O error occurs.
   * @throws AssertionError if the content of the actual {@code File} is not equal to the content of the given one.
   * @since 3.15
   */
  public SELF hasSameTextualContentAs(File expected) {
    return executeAssertion(() -> assertSameContentAs(charset, expected, Charset.defaultCharset()));
  }

  /// Verifies that the content of the actual `File` is equal to the content of the given one, the comparison is done at
  /// the binary level.
  /// For text files, use [#hasSameTextualContentAs(File)].
  ///
  /// Examples:
  /// ```java
  /// // The first two files have the same contents, the third does not
  /// File aFile = Files.write(Paths.get("a-file.bin"), new byte[] { 42 }).toFile();
  /// File bFile = Files.write(Paths.get("b-file.bin"), new byte[] { 42 }).toFile();
  /// File cFile = Files.write(Paths.get("c-file.bin"), new byte[] { 24 }).toFile();
  ///
  /// // The following assertion succeeds:
  /// assertThat(aFile).hasSameBinaryContentAs(bFile);
  ///
  /// // The following assertion fails:
  /// assertThat(aFile).hasSameBinaryContent(cFile);
  /// ```
  ///
  /// @param expected the given `File` to compare the actual `File` to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given `File` is `null`.
  /// @throws IllegalArgumentException if the given `File` is not an existing file.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` is not an existing file.
  /// @throws UncheckedIOException if an I/O error occurs.
  /// @throws AssertionError if the content of the actual `File` is not equal to the content of the given one.
  /// @since 3.15
  public SELF hasSameBinaryContentAs(File expected) {
    return executeAssertion(() -> assertSameBinaryContentAs(expected));
  }

  /// Verifies that the content of the actual `File` is the same as the expected one, the expected `File` being read
  /// with the given charset while the charset used to read the actual path can be provided with
  /// [#usingCharset(Charset)] or [#usingCharset(String)] prior to calling this method; if not, the platform's default
  /// charset (as returned by [Charset#defaultCharset()]) will be used.
  ///
  /// Examples:
  /// ```java
  /// File fileUTF8 = Files.write(Paths.get("actual"), Collections.singleton("Gerçek"), StandardCharsets.UTF_8).toFile();
  /// Charset turkishCharset = Charset.forName("windows-1254");
  /// File fileTurkishCharset = Files.write(Paths.get("expected"), Collections.singleton("Gerçek"), turkishCharset).toFile();
  ///
  /// // The following assertion succeeds:
  /// assertThat(fileUTF8).usingCharset(StandardCharsets.UTF_8).hasSameTextualContentAs(fileTurkishCharset, turkishCharset);
  ///
  /// // The following assertion fails:
  /// assertThat(fileUTF8).usingCharset(StandardCharsets.UTF_8).hasSameTextualContentAs(fileTurkishCharset,
  ///                                                                                   StandardCharsets.UTF_8);
  /// ```
  ///
  /// @param expected the given `File` to compare the actual `File` to.
  /// @param expectedCharset the [Charset] used to read the content of the expected file.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given `File` is `null`.
  /// @throws IllegalArgumentException if the given `File` is not an existing file.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` is not an existing file.
  /// @throws UncheckedIOException if an I/O error occurs.
  /// @throws AssertionError if the content of the actual `File` is not equal to the content of the given one.
  /// @since 3.13
  public SELF hasSameTextualContentAs(File expected, Charset expectedCharset) {
    return executeAssertion(() -> assertSameContentAs(charset, expected, expectedCharset));
  }

  /// Verifies that the binary content of the actual `File` is **exactly** equal to the given one.
  ///
  /// Example:
  /// ```java
  /// File bin = File.createTempFile("tmp", "bin");
  /// Files.write(bin.toPath(), new byte[] { 1, 1 });
  ///
  /// // assertion will pass
  /// assertThat(bin).hasBinaryContent(new byte[] { 1, 1 });
  ///
  /// // assertion will fail
  /// assertThat(bin).hasBinaryContent(new byte[] {});
  /// assertThat(bin).hasBinaryContent(new byte[] { 0, 0 });
  /// ```
  ///
  /// @param expected the expected binary content to compare the actual `File`'s content to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given content is `null`.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` is not an existing file.
  /// @throws UncheckedIOException if an I/O error occurs.
  /// @throws AssertionError if the content of the actual `File` is not equal to the given binary content.
  public SELF hasBinaryContent(byte[] expected) {
    return executeAssertion(() -> assertHasBinaryContent(expected));
  }

  /// Verifies that the size of the `File` under test is **exactly** equal to the given size **in bytes**.
  ///
  /// Example:
  /// ```java
  /// File file = File.createTempFile("tmp", "bin");
  /// Files.write(file.toPath(), new byte[] { 1, 1 });
  ///
  /// // assertion will pass
  /// assertThat(file).hasSize(2);
  ///
  /// // assertions will fail
  /// assertThat(file).hasSize(1);
  /// ```
  ///
  /// @param expectedSizeInBytes the expected `File`'s size in bytes.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` is not an existing file.
  /// @throws AssertionError if the size of the actual `File` is not equal to the given size.
  /// @since 3.14.0
  public SELF hasSize(long expectedSizeInBytes) {
    return executeAssertion(() -> assertHasSizeInBytes(expectedSizeInBytes));
  }

  /// Specifies the name of the charset to use for text-based assertions on the file's contents.
  ///
  /// @param charsetName the name of the charset to use.
  /// @return `this` assertion object.
  /// @throws IllegalArgumentException if the given encoding is not supported on this platform.
  @CheckReturnValue
  public SELF usingCharset(String charsetName) {
    checkArgument(Charset.isSupported(charsetName), "Charset:<'%s'> is not supported on this system", charsetName);
    return usingCharset(Charset.forName(charsetName));
  }

  /// Specifies the charset to use for text-based assertions on the file's contents.
  ///
  /// @param charset the charset to use.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given charset is `null`.
  @CheckReturnValue
  public SELF usingCharset(Charset charset) {
    this.charset = requireNonNull(charset, "The charset should not be null");
    return myself;
  }

  /// Verifies that the text content of the actual `File` is **exactly** equal to the given one, newlines included (but whatever
  /// le lines terminator are).
  ///
  /// The content is compared line by line, `\n`, `\r` and `\r\n` being considered as equivalent line terminators.
  /// A trailing line terminator is taken into account, i.e., a file whose content is `"abc\n"` does not have the content `"abc"`.
  /// To compare the content character by character, use [#content()] and then chain with [AbstractStringAssert#isEqualTo(String)].
  ///
  /// The charset to use when reading the file should be provided with [#usingCharset(Charset)] or
  /// [#usingCharset(String)] prior to calling this method; if not, the platform's default charset (as returned by
  /// [Charset#defaultCharset()]) will be used.
  ///
  /// Example:
  /// ```java
  /// // use the default charset
  /// File xFile = Files.write(Paths.get("xfile.txt"), "The Truth Is Out There".getBytes()).toFile();
  ///
  /// // The following assertion succeeds (default charset is used):
  /// assertThat(xFile).hasContent("The Truth Is Out There");
  ///
  /// // The following assertions fail:
  /// assertThat(xFile).hasContent("La Vérité Est Ailleurs");
  /// assertThat(xFile).hasContent("The Truth Is Out There\n");
  ///
  /// // using a specific charset
  /// Charset turkishCharset = Charset.forName("windows-1254");
  ///
  /// File xFileTurkish = Files.write(Paths.get("xfile.turk"), Collections.singleton("Gerçek"), turkishCharset).toFile();
  ///
  /// // The following assertion succeeds (Files.write adds a line separator after each line):
  /// assertThat(xFileTurkish).usingCharset(turkishCharset).hasContent("Gerçek\n");
  ///
  /// // The following assertion fails:
  /// assertThat(xFileTurkish).usingCharset(StandardCharsets.UTF_8).hasContent("Gerçek\n");
  /// ```
  ///
  /// @param expected the expected text content to compare the actual `File`'s content to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given content is `null`.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` is not an existing file.
  /// @throws UncheckedIOException if an I/O error occurs.
  /// @throws AssertionError if the content of the actual `File` is not equal to the given content.
  public SELF hasContent(String expected) {
    return executeAssertion(() -> assertHasContent(expected, charset));
  }

  /// Verifies that the actual `File` can be modified by the application.
  ///
  /// Example:
  /// ```java
  /// File tmpFile = File.createTempFile("tmp", "txt");
  /// File tmpDir = Files.createTempDirectory("tmp").toFile();
  ///
  /// // assertions will pass
  /// assertThat(tmpFile).canWrite();
  /// assertThat(tmpDir).canWrite();
  ///
  /// tmpFile.setReadOnly();
  /// tmpDir.setReadOnly();
  ///
  /// // assertions will fail
  /// assertThat(tmpFile).canWrite();
  /// assertThat(tmpDir).canWrite();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` can not be modified by the application.
  /// @see #isWritable()
  public SELF canWrite() {
    return executeAssertion(this::assertCanWrite);
  }

  /// Verifies that the actual `File` can be modified by the application (alias of [#canWrite()]).
  ///
  /// Example:
  /// ```java
  /// File tmpFile = File.createTempFile("tmp", "txt");
  /// File tmpDir = Files.createTempDirectory("tmp").toFile();
  ///
  /// // assertions will pass
  /// assertThat(tmpFile).isWritable();
  /// assertThat(tmpDir).isWritable();
  ///
  /// tmpFile.setReadOnly();
  /// tmpDir.setReadOnly();
  ///
  /// // assertions will fail
  /// assertThat(tmpFile).isWritable();
  /// assertThat(tmpDir).isWritable();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` can not be modified by the application.
  /// @see #canWrite()
  /// @since 3.21.0
  public SELF isWritable() {
    return canWrite();
  }

  /// Verifies that the actual `File` can be read by the application.
  ///
  /// Example:
  /// ```java
  /// File tmpFile = File.createTempFile("tmp", "txt");
  /// File tmpDir = Files.createTempDirectory("tmp").toFile();
  ///
  /// // assertions will pass
  /// assertThat(tmpFile).canRead();
  /// assertThat(tmpDir).canRead();
  ///
  /// tmpFile.setReadable(false);
  /// tmpDir.setReadable(false);
  ///
  /// // assertions will fail
  /// assertThat(tmpFile).canRead();
  /// assertThat(tmpDir).canRead();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` can not be read by the application.
  public SELF canRead() {
    return executeAssertion(this::assertCanRead);
  }

  /// Verifies that the actual [File] is hidden, according to [File#isHidden()].
  ///
  /// Example:
  ///
  /// ```java
  /// File tmpDir = Files.createTempDirectory("tmp").toFile();
  /// File hiddenFile = new File(tmpDir, ".hiddenFile");
  /// hiddenFile.createNewFile();
  ///
  /// File notHiddenFile = new File(tmpDir, "notHiddenFile");
  /// notHiddenFile.createNewFile();
  ///
  /// // assertion will pass
  /// assertThat(hiddenFile).isHidden();
  ///
  /// // assertion will fail
  /// assertThat(notHiddenFile).isHidden();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @see File#isHidden()
  /// @since 3.28.0
  public SELF isHidden() {
    return executeAssertion(() -> {
      isNotNull();
      assertIsHidden();
    });
  }

  private void assertIsHidden() {
    if (!actual.isHidden()) throw assertionError(shouldBeHidden(actual));
  }

  /// Verifies that the actual [File] is not hidden, according to [File#isHidden()].
  ///
  /// Example:
  ///
  /// ```java
  /// File tmpDir = Files.createTempDirectory("tmp").toFile();
  /// File notHiddenFile = new File(tmpDir, "notHiddenFile");
  /// notHiddenFile.createNewFile();
  ///
  /// File hiddenFile = new File(tmpDir, ".hiddenFile");
  /// hiddenFile.createNewFile();
  ///
  /// // assertion will pass
  /// assertThat(notHiddenFile).isNotHidden();
  ///
  /// // assertion will fail
  /// assertThat(hiddenFile).isNotHidden();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @see File#isHidden()
  /// @since 3.28.0
  public SELF isNotHidden() {
    return executeAssertion(() -> {
      isNotNull();
      assertIsNotHidden();
    });
  }

  private void assertIsNotHidden() {
    if (actual.isHidden()) throw assertionError(shouldNotBeHidden(actual));
  }

  /// Verifies that the actual `File` has given parent.
  ///
  /// Example:
  /// ```java
  /// File xFile = new File("mulder/xFile");
  ///
  /// // assertion will pass
  /// assertThat(xFile).hasParent(new File("mulder"));
  ///
  /// // assertion will fail
  /// assertThat(xFile).hasParent(new File("scully"));
  /// ```
  ///
  /// @param expected the expected parent `File`.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the expected parent `File` is `null`.
  /// @throws UncheckedIOException if an I/O error occurs.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` parent is not equal to the expected one.
  /// @see java.io.File#getParentFile() parent definition.
  public SELF hasParent(File expected) {
    return executeAssertion(() -> assertHasParent(expected));
  }

  /// Same as [#hasParent(java.io.File)] but takes care of converting given `String` as `File` for you
  ///
  /// Example:
  /// ```java
  /// File xFile = new File("mulder/xFile");
  ///
  /// // assertion will pass
  /// assertThat(xFile).hasParent("mulder");
  ///
  /// // assertion will fail
  /// assertThat(xFile).hasParent("scully");
  /// ```
  ///
  /// @param expected the expected parent file path.
  /// @return `this` assertion object.
  public SELF hasParent(String expected) {
    return executeAssertion(() -> assertHasParent(expected != null ? new File(expected) : null));
  }

  /**
   * Verifies that the actual {@code File} has given extension.
   *
   * <p>
   * Example:
   * <pre><code class='java'> File xFile = new File(&quot;xFile.java&quot;);
   *
   * // assertion will pass
   * assertThat(xFile).hasExtension(&quot;java&quot;);
   *
   * // assertion will fail
   * assertThat(xFile).hasExtension(&quot;png&quot;);</code></pre>
   *
   * @param expected the expected extension, it does not contain the {@code '.'}
   * @return {@code this} assertion object.
   * @throws NullPointerException if the expected extension is {@code null}.
   * @throws AssertionError if the actual {@code File} is {@code null}.
   * @throws AssertionError if the actual {@code File} is not a file (i.e., a directory).
   * @throws AssertionError if the actual {@code File} does not have the expected extension.
   *
   * @see <a href="https://en.wikipedia.org/wiki/Filename_extension">Filename extension</a>
   */
  public SELF hasExtension(String expected) {
    return executeAssertion(() -> assertHasExtension(expected));
  }

  /// Verifies that the actual `File` has given name.
  ///
  /// Example:
  /// ```java
  /// File xFile = new File("somewhere/xFile.java");
  /// File xDirectory = new File("somewhere/xDirectory");
  ///
  /// // assertion will pass
  /// assertThat(xFile).hasName("xFile.java");
  /// assertThat(xDirectory).hasName("xDirectory");
  ///
  /// // assertion will fail
  /// assertThat(xFile).hasName("xFile");
  /// assertThat(xDirectory).hasName("somewhere");
  /// ```
  ///
  /// @param expected the expected `File` name.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the expected name is `null`.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` does not have the expected name.
  /// @see java.io.File#getName() name definition.
  /// @see #hasFileName(String)
  public SELF hasName(String expected) {
    return executeAssertion(() -> assertHasName(expected));
  }

  /// Verifies that the actual `File` has given name (alias of [#hasName(String)]).
  ///
  /// Example:
  /// ```java
  /// File xFile = new File("somewhere/xFile.java");
  /// File xDirectory = new File("somewhere/xDirectory");
  ///
  /// // assertion will pass
  /// assertThat(xFile).hasFileName("xFile.java");
  /// assertThat(xDirectory).hasFileName("xDirectory");
  ///
  /// // assertion will fail
  /// assertThat(xFile).hasFileName("xFile");
  /// assertThat(xDirectory).hasFileName("somewhere");
  /// ```
  ///
  /// @param expected the expected `File` name.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the expected name is `null`.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` does not have the expected name.
  /// @see java.io.File#getName() name definition.
  /// @see #hasName(String)
  /// @since 3.21.0
  public SELF hasFileName(String expected) {
    return hasName(expected);
  }

  /// Verifies that the actual `File` does not have a parent.
  ///
  /// Example:
  /// ```java
  /// File xFile = new File("somewhere/xFile.java");
  /// File xDirectory = new File("xDirectory");
  ///
  /// // assertion will pass
  /// assertThat(xDirectory).hasNoParent();
  ///
  /// // assertion will fail
  /// assertThat(xFile).hasNoParent();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` has a parent.
  public SELF hasNoParent() {
    return executeAssertion(this::assertHasNoParent);
  }

  /// Verifies that the tested [File] digest (calculated with the specified [MessageDigest]) is equal to the given one.
  ///
  /// Note that the [File] must be readable.
  ///
  /// Examples:
  /// ```java
  /// // assume that assertj-core-2.9.0.jar was downloaded from
  /// // https://repo1.maven.org/maven2/org/assertj/assertj-core/2.9.0/assertj-core-2.9.0.jar
  /// File tested = new File("assertj-core-2.9.0.jar");
  ///
  /// // The following assertions succeed:
  /// assertThat(tested).hasDigest(MessageDigest.getInstance("SHA1"), new byte[] { 92, 90, -28, 91, 88, -15, 32, 35, -127, 122,
  ///     -66, 73, 36, 71, -51, -57, -111, 44, 26, 44 });
  /// assertThat(tested).hasDigest(MessageDigest.getInstance("MD5"),
  ///                              new byte[] { -36, -77, 1, 92, -46, -124, 71, 100, 76, -127, 10, -13, 82, -125, 44, 25 });
  ///
  /// // The following assertions fail:
  /// assertThat(tested).hasDigest(MessageDigest.getInstance("SHA1"), "93b9ced2ee5b3f0f4c8e640e77470dab031d4cad".getBytes());
  /// assertThat(tested).hasDigest(MessageDigest.getInstance("MD5"), "3735dff8e1f9df0492a34ef075205b8f".getBytes());
  /// ```
  ///
  /// @param digest the MessageDigest used to calculate the digests.
  /// @param expected the expected binary content to compare the actual `File`'s content to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given algorithm is `null`.
  /// @throws NullPointerException if the given digest is `null`.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` does not exist.
  /// @throws AssertionError if the actual `File` is not a file.
  /// @throws AssertionError if the actual `File` is not readable.
  /// @throws UncheckedIOException if an I/O error occurs.
  /// @throws AssertionError if the content of the tested `File`'s digest is not equal to the given one.
  /// @since 3.11.0
  public SELF hasDigest(MessageDigest digest, byte[] expected) {
    return executeAssertion(() -> assertHasDigest(digest, expected));
  }

  /// Verifies that the tested [File] digest (calculated with the specified [MessageDigest]) is equal to the given one.
  ///
  /// Note that the [File] must be readable.
  ///
  /// Examples:
  /// ```java
  /// // assume that assertj-core-2.9.0.jar was downloaded from
  /// // https://repo1.maven.org/maven2/org/assertj/assertj-core/2.9.0/assertj-core-2.9.0.jar
  /// File tested = new File("assertj-core-2.9.0.jar");
  ///
  /// // The following assertions succeed:
  /// assertThat(tested).hasDigest(MessageDigest.getInstance("SHA1"), "5c5ae45b58f12023817abe492447cdc7912c1a2c");
  /// assertThat(tested).hasDigest(MessageDigest.getInstance("MD5"), "dcb3015cd28447644c810af352832c19");
  ///
  /// // The following assertions fail:
  /// assertThat(tested).hasDigest(MessageDigest.getInstance("SHA1"), "93b9ced2ee5b3f0f4c8e640e77470dab031d4cad");
  /// assertThat(tested).hasDigest(MessageDigest.getInstance("MD5"), "3735dff8e1f9df0492a34ef075205b8f");
  /// ```
  ///
  /// @param digest the MessageDigest used to calculate the digests.
  /// @param expected the expected binary content to compare the actual `File`'s content to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given algorithm is `null`.
  /// @throws NullPointerException if the given digest is `null`.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` does not exist.
  /// @throws AssertionError if the actual `File` is not a file.
  /// @throws AssertionError if the actual `File` is not readable.
  /// @throws UncheckedIOException if an I/O error occurs.
  /// @throws AssertionError if the content of the tested `File`'s digest is not equal to the given one.
  /// @since 3.11.0
  public SELF hasDigest(MessageDigest digest, String expected) {
    return executeAssertion(() -> assertHasDigest(digest, expected));
  }

  /// Verifies that the tested [File] digest (calculated with the specified algorithm) is equal to the given one.
  ///
  /// Note that the [File] must be readable.
  ///
  /// Examples:
  /// ```java
  /// // assume that assertj-core-2.9.0.jar was downloaded from
  /// // https://repo1.maven.org/maven2/org/assertj/assertj-core/2.9.0/assertj-core-2.9.0.jar
  /// File tested = new File("assertj-core-2.9.0.jar");
  ///
  /// // The following assertions succeed:
  /// assertThat(tested).hasDigest("SHA1", new byte[] { 92, 90, -28, 91, 88, -15, 32, 35, -127, 122, -66, 73, 36, 71, -51, -57,
  ///     -111, 44, 26, 44 });
  /// assertThat(tested).hasDigest("MD5", new byte[] { -36, -77, 1, 92, -46, -124, 71, 100, 76, -127, 10, -13, 82, -125, 44, 25 });
  ///
  /// // The following assertions fail:
  /// assertThat(tested).hasDigest("SHA1", "93b9ced2ee5b3f0f4c8e640e77470dab031d4cad".getBytes());
  /// assertThat(tested).hasDigest("MD5", "3735dff8e1f9df0492a34ef075205b8f".getBytes());
  /// ```
  ///
  /// @param algorithm the algorithm used to calculate the digests.
  /// @param expected the expected digest to compare the actual `File`'s digest to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given algorithm is `null`.
  /// @throws NullPointerException if the given digest is `null`.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` does not exist.
  /// @throws AssertionError if the actual `File` is not a file.
  /// @throws AssertionError if the actual `File` is not readable.
  /// @throws UncheckedIOException if any I/O error occurs.
  /// @throws AssertionError if the content of the tested `File`'s digest is not equal to the given one.
  /// @since 3.11.0
  public SELF hasDigest(String algorithm, byte[] expected) {
    return executeAssertion(() -> assertHasDigest(algorithm, expected));
  }

  /// Verifies that the tested [File] digest (calculated with the specified algorithm) is equal to the given one.
  ///
  /// Note that the [File] must be readable.
  ///
  /// Examples:
  /// ```java
  /// // assume that assertj-core-2.9.0.jar was downloaded from
  /// // https://repo1.maven.org/maven2/org/assertj/assertj-core/2.9.0/assertj-core-2.9.0.jar
  /// File tested = new File("assertj-core-2.9.0.jar");
  ///
  /// // The following assertions succeed:
  /// assertThat(tested).hasDigest("SHA1", "5c5ae45b58f12023817abe492447cdc7912c1a2c");
  /// assertThat(tested).hasDigest("MD5", "dcb3015cd28447644c810af352832c19");
  ///
  /// // The following assertions fail:
  /// assertThat(tested).hasDigest("SHA1", "93b9ced2ee5b3f0f4c8e640e77470dab031d4cad");
  /// assertThat(tested).hasDigest("MD5", "3735dff8e1f9df0492a34ef075205b8f");
  /// ```
  ///
  /// @param algorithm the algorithm used to calculate the digests.
  /// @param expected the expected digest to compare the actual `File`'s digest to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given algorithm is `null`.
  /// @throws NullPointerException if the given digest is `null`.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` does not exist.
  /// @throws AssertionError if the actual `File` is not a file.
  /// @throws AssertionError if the actual `File` is not readable.
  /// @throws UncheckedIOException if any I/O error occurs.
  /// @throws AssertionError if the content of the tested `File`'s digest is not equal to the given one.
  /// @since 3.11.0
  public SELF hasDigest(String algorithm, String expected) {
    return executeAssertion(() -> assertHasDigest(algorithm, expected));
  }

  /// Verify that the actual `File` is a directory containing at least one file/directory matching the given
  /// `Predicate<File>`.
  ///
  /// This assertion only checks the actual directory direct content, it does not check the subdirectories contents,
  /// nor the actual directory itself.
  ///
  /// To check the actual directory direct content, and its subdirectories use
  /// [#isDirectoryRecursivelyContaining(Predicate)].
  ///
  /// Note that the actual [File] must exist and be a directory.
  ///
  /// Examples:
  /// ```java
  /// // given the following filesystem content
  /// /root/
  /// /root/sub-dir-1/
  /// /root/sub-dir-1/file.txt
  /// /root/sub-dir-1/file.java
  /// /root/sub-file-1.txt
  /// /root/sub-file-2.txt
  ///
  /// File root = new File("root");
  ///
  /// // The following assertions succeed:
  /// assertThat(root).isDirectoryContaining(file -> file.getName().startsWith("sub-dir"))
  ///                 .isDirectoryContaining(file -> file.getName().startsWith("sub-file"))
  ///                 .isDirectoryContaining(file -> file.getName().endsWith(".txt"))
  ///                 .isDirectoryContaining(File::isDirectory);
  ///
  /// // The following assertions fail:
  /// assertThat(root).isDirectoryContaining(file -> file.getName().startsWith("dir"));
  /// // the current directory is not checked, only its content
  /// assertThat(root).isDirectoryContaining(file -> file.getName().startsWith("roo"));
  /// // there is a java file, but not directly under root
  /// assertThat(root).isDirectoryContaining(file -> file.getFileName().toString().endsWith("java"));
  /// assertThat(root).isDirectoryContaining(file -> file.getName().endsWith(".bin"));
  /// ```
  ///
  /// @param filter the filter for files located inside `actual`'s directory.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given filter is `null`.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is not a directory.
  /// @throws AssertionError if actual does not contain any files matching the given predicate.
  /// @since 3.13.0
  public SELF isDirectoryContaining(Predicate<File> filter) {
    return executeAssertion(() -> assertIsDirectoryContaining(filter));
  }

  /// Verify that the actual `File` is a directory containing at least one file or directory matching the given `String`
  /// interpreted as a path matcher (as per [java.nio.file.FileSystem#getPathMatcher(String)]).
  ///
  /// This assertion only checks the actual directory direct content, it does not check the subdirectories contents,
  /// nor the actual directory itself.
  ///
  /// To check the actual directory direct content, and its subdirectories use
  /// [#isDirectoryRecursivelyContaining(Predicate)].
  ///
  /// The actual directory content that is matched against the given pattern is interpreted relative to the actual
  /// directory (not as absolute paths).
  /// For example, with `/root/dir/foo.txt`, `assertThat(dir).isDirectoryContaining(somePattern)` will check `foo.txt`
  /// and not `/root/dir/foo.txt`.
  ///
  /// Note that the actual [File] must exist and be a directory.
  ///
  /// Examples:
  /// ```java
  /// // given the following filesystem content
  /// /root/
  /// /root/sub-dir-1/
  /// /root/sub-dir-1/file.txt
  /// /root/sub-dir-1/file.java
  /// /root/sub-file-1.txt
  /// /root/sub-file-2.txt
  ///
  /// File root = new File("root");
  ///
  /// // The following assertions succeed:
  /// assertThat(root).isDirectoryContaining("glob:**sub-dir*")
  ///                 .isDirectoryContaining("glob:**sub-file*")
  ///                 .isDirectoryContaining("glob:*.txt")
  ///                 .isDirectoryContaining("glob:**.txt")
  ///                 .isDirectoryContaining("regex:.*txt")
  ///                 .isDirectoryContaining("glob:**.{txt,bin"});
  ///
  /// // The following assertions fail:
  /// assertThat(root).isDirectoryContaining("glob:**dir");
  /// // the current directory is not checked, only its content
  /// assertThat(root).isDirectoryContaining("glob:roo*");
  /// // fails because isDirectoryContaining only checks the current directory content, not its subdirectories
  /// assertThat(root).isDirectoryContaining("glob:**.java");
  /// assertThat(root).isDirectoryContaining("glob:**.bin}");
  /// ```
  ///
  /// @param syntaxAndPattern the syntax and pattern for [java.nio.file.PathMatcher] as described in
  ///          [java.nio.file.FileSystem#getPathMatcher(String)].
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given syntaxAndPattern is `null`.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is not a directory.
  /// @throws AssertionError if actual does not contain any files matching the given path matcher.
  /// @see java.nio.file.FileSystem#getPathMatcher(String)
  /// @since 3.13.0
  public SELF isDirectoryContaining(String syntaxAndPattern) {
    return executeAssertion(() -> assertIsDirectoryContaining(syntaxAndPattern));
  }

  /// Verify that the actual `File` directory or any of its subdirectories (recursively) contains at least one file
  /// matching the given `String` interpreted as a path matcher (as per
  /// [java.nio.file.FileSystem#getPathMatcher(String)]).
  ///
  /// That methods perform the same assertion as [#isDirectoryContaining(String syntaxAndPattern)] but recursively.
  ///
  /// The actual directory content that is matched against the given pattern is interpreted relative to the actual
  /// directory (not as absolute paths).
  ///
  /// Note that the actual [File] must exist and be a directory.
  ///
  /// Examples:
  /// ```java
  /// // given the following filesystem content
  /// root
  /// |—— foo
  /// |    |—— foobar
  /// |         |—— foo-file-1.txt
  /// |—— foo-file-2.txt
  ///
  /// the directory content is check as relative paths, given the root directory, the checked content is:
  /// - foo
  /// - foo/foobar
  /// - foo/foobar/foo-file-1.txt
  /// - foo-file-2.txt
  ///
  /// File root = new File("root");
  ///
  /// // The following assertions succeed:
  /// assertThat(root).isDirectoryRecursivelyContaining("glob:**foo")
  ///                 .isDirectoryRecursivelyContaining("glob:**ooba*")
  ///                 .isDirectoryRecursivelyContaining("glob:**file-1.txt")
  ///                 .isDirectoryRecursivelyContaining("regex:.*file-2.*")
  ///                 .isDirectoryRecursivelyContaining("glob:**.{txt,dummy}");
  ///
  /// // The following assertions fail:
  /// assertThat(root).isDirectoryRecursivelyContaining("glob:**fooba");
  /// assertThat(root).isDirectoryRecursivelyContaining("glob:**.bin");
  /// assertThat(root).isDirectoryRecursivelyContaining("glob:**.{java,class}");
  /// ```
  ///
  /// @param syntaxAndPattern the syntax and pattern for [java.nio.file.PathMatcher] as described in
  ///          [java.nio.file.FileSystem#getPathMatcher(String)].
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given syntaxAndPattern is `null`.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is not a directory.
  /// @throws AssertionError if actual does not contain recursively any files matching the given path matcher.
  /// @see java.nio.file.FileSystem#getPathMatcher(String)
  /// @since 3.16.0
  public SELF isDirectoryRecursivelyContaining(String syntaxAndPattern) {
    return executeAssertion(() -> assertIsDirectoryRecursivelyContaining(syntaxAndPattern));
  }

  /// Verify that the actual `File` directory or any of its subdirectories (recursively) contains at least one
  /// file or directory matching the given `Predicate<File>`.
  ///
  /// That methods perform the same assertion as [#isDirectoryContaining(Predicate filter)] but recursively.
  ///
  /// Note that the actual [File] must exist and be a directory.
  ///
  /// Examples:
  /// ```java
  /// // given the following filesystem content
  /// root
  /// |—— foo
  /// |    |—— foobar
  /// |         |—— foo-file-1.txt
  /// |—— foo-file-2.txt
  ///
  /// File root = new File("root");
  ///
  /// // The following assertions succeed:
  /// assertThat(root).isDirectoryRecursivelyContaining(file -> file.getName().startsWith("foo-file-1"))
  ///                 .isDirectoryRecursivelyContaining(file -> file.getName().endsWith("file-2.txt"))
  ///                 .isDirectoryRecursivelyContaining(file -> file.getName().equals("foo"))
  ///                 .isDirectoryRecursivelyContaining(file -> file.getName().equals("foobar"))
  ///                 .isDirectoryRecursivelyContaining(file -> file.getParentFile().getName().equals("foo"));
  ///
  /// // The following assertions fail:
  /// assertThat(root).isDirectoryRecursivelyContaining(file -> file.getName().equals("foo-file-1"));
  /// assertThat(root).isDirectoryRecursivelyContaining(file -> file.getName().endsWith(".java"));
  /// assertThat(root).isDirectoryRecursivelyContaining(file -> file.getName().equals("foo/foobar"));
  /// ```
  ///
  /// @param filter the filter for files located inside `actual`'s directory.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given filter is `null`.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is not a directory.
  /// @throws AssertionError if actual does not contain recursively any files matching the given predicate.
  /// @since 3.16.0
  public SELF isDirectoryRecursivelyContaining(Predicate<File> filter) {
    return executeAssertion(() -> assertIsDirectoryRecursivelyContaining(filter));
  }

  /// Verify that the actual `File` is a directory that does not contain any files matching the given `Predicate<File>`.
  ///
  /// This assertion only checks the actual directory direct content, not its subdirectories content nor the actual
  /// directory itself. use [#isDirectoryRecursivelyContaining(Predicate)] to also check the subdirectories.
  ///
  /// Note that the actual [File] must exist and be a directory.
  ///
  /// Examples:
  /// ```java
  /// // given the following filesystem content
  /// /root/
  /// /root/sub-dir-1/
  /// /root/sub-dir-1/file-1.txt
  /// /root/sub-dir-1/file-2.txt
  /// /root/sub-dir-1/file-3.java
  /// /root/sub-file-1.txt
  /// /root/sub-file-2.txt
  ///
  /// File root = new File("root");
  ///
  /// // The following assertions succeed:
  /// assertThat(root).isDirectoryNotContaining(file -> file.getName().startsWith("dir"))
  ///                 .isDirectoryNotContaining(file -> file.getName().endsWith(".bin"))
  ///                 .isDirectoryNotContaining(file -> file.getName().endsWith(".txt"));
  ///
  /// // The following assertions fail:
  /// assertThat(root).isDirectoryNotContaining(file -> file.getName().startsWith("sub-dir"));
  /// assertThat(root).isDirectoryNotContaining(file -> file.getName().startsWith("sub-file"));
  /// assertThat(root).isDirectoryNotContaining(file -> file.getName().endsWith(".txt"));
  /// assertThat(root).isDirectoryNotContaining(File::isDirectory);
  /// ```
  ///
  /// @param filter the filter for files located inside `actual`'s directory.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given filter is `null`.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is not a directory.
  /// @throws AssertionError if actual contains a file matching the given predicate.
  /// @since 3.13.0
  public SELF isDirectoryNotContaining(Predicate<File> filter) {
    return executeAssertion(() -> assertIsDirectoryNotContaining(filter));
  }

  /// Verify that the actual `File` is a directory that does not contain any files matching the given `String`
  /// interpreted as a path matcher (as per [java.nio.file.FileSystem#getPathMatcher(String)]).
  ///
  /// Note that the actual [File] must exist and be a directory.
  ///
  /// Examples::
  /// ```java
  /// // given the following filesystem content
  /// root/
  /// /root/sub-dir-1/
  /// /root/sub-dir-1/file-1.txt
  /// /root/sub-dir-1/file-2.txt
  /// /root/sub-file-1.txt
  /// /root/sub-file-2.txt
  ///
  /// File root = new File("root");
  ///
  /// // The following assertions succeed:
  /// assertThat(root).isDirectoryNotContaining("glob:**dir")
  ///                 .isDirectoryNotContaining("glob:**.bin")
  ///                 .isDirectoryNotContaining("regex:.*bin")
  ///                 .isDirectoryNotContaining("glob:**.{java,class}");
  ///
  /// // The following assertions fail:
  /// assertThat(root).isDirectoryNotContaining("glob:**sub-dir*");
  /// assertThat(root).isDirectoryNotContaining("glob:**sub-file*");
  /// assertThat(root).isDirectoryNotContaining("glob:**.txt");
  /// assertThat(root).isDirectoryNotContaining("regex:.*txt");
  /// assertThat(root).isDirectoryNotContaining("glob:**.{txt,bin"});
  /// ```
  ///
  /// @param syntaxAndPattern the syntax and pattern for [java.nio.file.PathMatcher] as described in
  ///          [java.nio.file.FileSystem#getPathMatcher(String)].
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given syntaxAndPattern is `null`.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is not a directory.
  /// @throws AssertionError if actual contains a file matching the given path matcher.
  /// @see java.nio.file.FileSystem#getPathMatcher(String)
  /// @since 3.13.0
  public SELF isDirectoryNotContaining(String syntaxAndPattern) {
    return executeAssertion(() -> assertIsDirectoryNotContaining(syntaxAndPattern));
  }

  /// Verify that the actual `File` is an empty directory.
  ///
  /// Note that the actual [File] must exist and be a directory.
  ///
  /// Examples::
  /// ```java
  /// // given the following filesystem content
  /// /root/
  /// /root/sub-dir-1/
  /// /root/sub-dir-1/file-1.txt
  /// /root/sub-dir-1/file-2.txt
  /// /root/sub-dir-2/
  /// /root/sub-file-1.txt
  /// /root/sub-file-2.txt
  ///
  /// File root = new File("root");
  ///
  /// // The following assertion succeeds:
  /// assertThat(new File(root, "sub-dir-2")).isEmptyDirectory();
  ///
  /// // The following assertions fail:
  /// assertThat(root).isEmptyDirectory();
  /// assertThat(new File(root, "sub-dir-1")).isEmptyDirectory();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is not a directory.
  /// @throws AssertionError if actual is not empty.
  /// @since 3.13.0
  public SELF isEmptyDirectory() {
    return executeAssertion(this::assertIsEmptyDirectory);
  }

  /// Verify that the actual `File` is a non-empty directory.
  ///
  /// Note that the actual [File] must exist and be a directory.
  ///
  /// Examples:
  /// ```java
  /// // given the following filesystem content
  /// /root/
  /// /root/sub-dir-1/
  /// /root/sub-dir-1/file-1.txt
  /// /root/sub-dir-1/file-2.txt
  /// /root/sub-dir-2/
  /// /root/sub-file-1.txt
  /// /root/sub-file-2.txt
  ///
  /// File root = new File("root");
  ///
  /// // The following assertions succeed:
  /// assertThat(root).isNotEmptyDirectory();
  /// assertThat(new File(root, "sub-dir-1")).isNotEmptyDirectory();
  ///
  /// // The following assertions fail:
  /// assertThat(new File(root, "sub-dir-2")).isNotEmptyDirectory();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is not a directory.
  /// @throws AssertionError if actual is empty.
  /// @since 3.13.0
  public SELF isNotEmptyDirectory() {
    return executeAssertion(this::assertIsNotEmptyDirectory);
  }

  /// Verify that the actual `File` is empty (i.e. the file size = 0).
  ///
  /// Example:
  /// ```java
  /// File file = File.createTempFile("tmp", "txt");
  ///
  /// // assertion will pass
  /// assertThat(file).isEmpty();
  ///
  /// Files.write(file.toPath(), new byte[] { 1, 1 });
  ///
  /// // assertion will fail
  /// assertThat(file).isEmpty();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` does not exist.
  /// @throws AssertionError if the actual `File` is not empty.
  /// @since 3.14.0
  public SELF isEmpty() {
    return executeAssertion(this::assertIsEmptyFile);
  }

  /// Verify that the actual `File` is not empty (i.e. the file size > 0).
  ///
  /// Example:
  /// ```java
  /// File file = File.createTempFile("tmp", "txt");
  /// Files.write(file.toPath(), new byte[] { 1, 1 });
  ///
  /// // assertion will pass
  /// assertThat(file).isNotEmpty();
  ///
  /// file = File.createTempFile("tmp", "txt");
  ///
  /// // assertion will fail
  /// assertThat(file).isNotEmpty();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` does not exist.
  /// @throws AssertionError if the actual `File` is empty.
  /// @since 3.14.0
  public SELF isNotEmpty() {
    return executeAssertion(this::assertIsNotEmptyFile);
  }

  /// Returns `ByteArray` assertions on the content of the actual `File` read.
  ///
  /// Example:
  /// ```java
  /// File xFile = Files.write(Paths.get("xfile.txt"), "The Truth Is Out There".getBytes()).toFile();
  ///
  /// // assertion succeeds
  /// assertThat(xFile).binaryContent().isEqualTo("The Truth Is Out There".getBytes());
  ///
  /// // assertion fails:
  /// assertThat(xFile).binaryContent().isEqualTo("Elsewhere".getBytes());
  /// ```
  ///
  /// @return a [AbstractByteArrayAssert] object with the binary content of the file.
  /// @throws AssertionError if the actual `File` is not readable as per
  ///           [java.nio.file.Files#isReadable(java.nio.file.Path)].
  /// @throws UncheckedIOException when failing to read the actual `File`.
  public AbstractByteArrayAssert<?> binaryContent() {
    return executeAssertionNavigation(() -> {
      assertCanRead();
      return new ByteArrayAssert(readFile()).withAssertionState(myself);
    }, ByteArrayAssert::nullByteArrayAssert);
  }

  /// Returns String assertions on the content of the actual `File` read with the
  /// [default charset][Charset#defaultCharset()].
  ///
  /// Example:
  /// ```java
  /// File xFile = Files.write(Paths.get("xfile.txt"), "The Truth Is Out There".getBytes()).toFile();
  ///
  /// // assertion succeeds (default charset is used to read xFile content):
  /// assertThat(xFile).content().startsWith("The Truth Is ");
  ///
  /// // assertion fails:
  /// assertThat(xFile).content().contains("Elsewhere");
  /// ```
  ///
  /// @return a StringAssert object with the content of the actual `File` read with the default [Charset].
  /// @throws AssertionError if the actual `File` is not readable.
  /// @throws UncheckedIOException when failing to read the actual `File`.
  /// @since 3.21.0
  public AbstractStringAssert<?> content() {
    return content(Charset.defaultCharset());
  }

  /// Returns String assertions on the content of the actual `File` read with the given [Charset].
  ///
  /// Example:
  /// ```java
  /// File utf8File = Files.write(Paths.get("utf8.txt"), "é à".getBytes()).toFile();
  ///
  /// // assertion succeeds:
  /// assertThat(utf8File).content(StandardCharsets.UTF_8).endsWith("é à");
  ///
  /// // assertion fails:
  /// assertThat(utf8File).content(StandardCharsets.UTF_8).contains("e");
  /// ```
  ///
  /// @param charset the [Charset] to use to read the actual [File].
  /// @return a [StringAssert] object with the content of the actual `File` read with the default [Charset].
  /// @throws AssertionError if the actual `File` is not readable.
  /// @throws UncheckedIOException when failing to read the actual `File`.
  /// @since 3.21.0
  public AbstractStringAssert<?> content(Charset charset) {
    return executeAssertionNavigation(() -> {
      assertCanRead();
      String fileContent = readFile(charset);
      return new StringAssert(fileContent).withAssertionState(myself);
    }, StringAssert::nullStringAssert);
  }

  /// Verifies that the actual `File` has no extension.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat(new File("file")).hasNoExtension();
  /// assertThat(new File("file.")).hasNoExtension();
  ///
  /// // assertion fails
  /// assertThat(new File("file.txt")).hasNoExtension();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `File` is `null`.
  /// @throws AssertionError if the actual `File` is not a file (i.e., a directory or does not exist).
  /// @throws AssertionError if the actual `File` does have an extension.
  public SELF hasNoExtension() {
    return executeAssertion(this::assertHasNoExtension);
  }

  /// Returns an `Assert` object that allows performing assertions on the size of the [File] under test.
  ///
  /// Once this method is called, the object under test is no longer the [File] but its size;
  /// to perform further assertions on the [File], call [AbstractFileSizeAssert#returnToFile()].
  ///
  /// Example:
  /// ```java
  /// File file = File.createTempFile("tmp", "bin");
  /// Files.write(file.toPath(), new byte[] { 1, 1 });
  ///
  /// // assertions succeed
  /// assertThat(file).size().isGreaterThan(1L).isLessThan(5L)
  ///                 .returnToFile().hasBinaryContent(new byte[] { 1, 1 });
  ///
  /// // assertions fails
  /// assertThat(file).size().isBetween(5L, 10L);
  /// ```
  ///
  /// @return AbstractFileSizeAssert built with the `File`'s size.
  /// @throws NullPointerException if the given `File` is `null`.
  /// @since 3.22.0
  @SuppressWarnings({ "rawtypes", "unchecked" })
  @CheckReturnValue
  public AbstractFileSizeAssert<SELF> size() {
    return executeAssertionNavigation(() -> {
      isNotNull();
      FileSizeAssert result = new FileSizeAssert(this);
      result.withAssertionState(myself);
      return result;
    }, () -> nullFileSizeAssert(this));

  }

  private void assertSameContentAs(Charset actualCharset, File expected, Charset expectedCharset) {
    verifyIsFile(expected);
    assertIsFile();
    try {
      List<Delta<String>> diffs = DIFF.diff(actual, actualCharset, expected, expectedCharset);
      if (diffs.isEmpty()) return;
      throw assertionErrorCreator.assertionError(info, shouldHaveSameContent(actual, expected, diffs),
                                                 FileContent.of(actual), FileContent.of(expected));
    } catch (MalformedInputException e) {
      try {
        // MalformedInputException is thrown by readLine() called in diff
        // compute a binary diff, if there is a binary diff, it shows the offset of the malformed input
        BinaryDiffResult binaryDiffResult = BINARY_DIFF.diff(actual, readAllBytes(expected.toPath()));
        if (binaryDiffResult.hasNoDiff()) {
          // fall back to the UncheckedIOException : not throwing an error is wrong as there was one in the first place.
          throw e;
        }
        throw assertionErrorCreator.assertionError(info, shouldHaveBinaryContent(actual, binaryDiffResult),
                                                   FileContent.of(actual), FileContent.of(expected));
      } catch (IOException ioe) {
        throw new UncheckedIOException(UNABLE_TO_COMPARE_FILE_CONTENTS.formatted(actual, expected), ioe);
      }
    } catch (IOException e) {
      throw new UncheckedIOException(UNABLE_TO_COMPARE_FILE_CONTENTS.formatted(actual, expected), e);
    }
  }

  private void assertSameBinaryContentAs(File expected) {
    verifyIsFile(expected);
    assertIsFile();
    try {
      BinaryDiffResult binaryDiffResult = BINARY_DIFF.diff(actual, readAllBytes(expected.toPath()));
      if (binaryDiffResult.hasDiff())
        throw assertionErrorCreator.assertionError(info, shouldHaveBinaryContent(actual, binaryDiffResult),
                                                   FileContent.of(actual), FileContent.of(expected));
    } catch (IOException ioe) {
      throw new UncheckedIOException(UNABLE_TO_COMPARE_FILE_CONTENTS.formatted(actual, expected), ioe);
    }
  }

  private void assertHasBinaryContent(byte[] expected) {
    requireNonNull(expected, "The binary content to compare to should not be null");
    assertIsFile();
    try {
      BinaryDiffResult result = BINARY_DIFF.diff(actual, expected);
      if (result.hasDiff()) throw assertionError(shouldHaveBinaryContent(actual, result));
    } catch (IOException e) {
      throw new UncheckedIOException("Unable to verify binary contents of file:<%s>".formatted(actual), e);
    }
  }

  private void assertHasSizeInBytes(long expectedSizeInBytes) {
    assertIsFile();
    if (expectedSizeInBytes != actual.length()) throw assertionError(shouldHaveSize(actual, expectedSizeInBytes));
  }

  private void assertHasContent(String expected, Charset charset) {
    requireNonNull(expected, "The text to compare to should not be null");
    assertIsFile();
    try {
      List<Delta<String>> diffs = DIFF.diff(actual, expected, charset);
      if (!diffs.isEmpty()) throw assertionError(shouldHaveContent(actual, charset, diffs));
    } catch (IOException e) {
      throw new UncheckedIOException("Unable to verify text contents of file:<%s>".formatted(actual), e);
    }
  }

  private void assertIsFile() {
    isNotNull();
    if (!actual.isFile()) throw assertionError(shouldBeFile(actual));
  }

  private void assertIsDirectory() {
    isNotNull();
    if (!actual.isDirectory()) throw assertionError(shouldBeDirectory(actual));
  }

  private void assertIsAbsolute() {
    isNotNull();
    if (!actual.isAbsolute()) throw assertionError(shouldBeAbsolutePath(actual));
  }

  private void assertIsRelative() {
    isNotNull();
    if (actual.isAbsolute()) throw assertionError(shouldBeRelativePath(actual));
  }

  private void assertExists() {
    isNotNull();
    if (!actual.exists()) throw assertionError(shouldExist(actual));
  }

  private void assertDoesNotExist() {
    isNotNull();
    if (actual.exists()) throw assertionError(shouldNotExist(actual));
  }

  private void assertCanWrite() {
    isNotNull();
    if (!actual.canWrite()) throw assertionError(shouldBeWritable(actual));
  }

  private void assertCanRead() {
    isNotNull();
    if (!actual.canRead()) throw assertionError(shouldBeReadable(actual));
  }

  private void assertIsExecutable() {
    isNotNull();
    if (!actual.canExecute()) throw assertionError(shouldBeExecutable(actual));
  }

  private void assertIsEmptyFile() {
    assertIsFile();
    if (actual.length() != 0) throw assertionError(shouldBeEmpty(actual));
  }

  private void assertIsNotEmptyFile() {
    assertIsFile();
    if (actual.length() == 0) throw assertionError(shouldNotBeEmpty(actual));
  }

  private void assertHasParent(File expected) {
    requireNonNull(expected, "The expected parent file should not be null.");
    isNotNull();
    try {
      if (actual.getParentFile() != null
          && java.util.Objects.equals(expected.getCanonicalFile(), actual.getParentFile().getCanonicalFile()))
        return;
    } catch (IOException e) {
      throw new UncheckedIOException("Unable to get canonical form of [%s] or [%s].".formatted(actual, expected), e);
    }
    throw assertionError(shouldHaveParent(actual, expected));
  }

  private void assertHasExtension(String expected) {
    requireNonNull(expected, "The expected extension should not be null.");
    assertIsFile();
    String extension = getFileExtension().orElseThrow(() -> assertionError(shouldHaveExtension(actual, expected)));
    if (!expected.equals(extension)) throw assertionError(shouldHaveExtension(actual, extension, expected));
  }

  private void assertHasNoExtension() {
    assertIsFile();
    Optional<String> extension = getFileExtension();
    if (extension.isPresent()) throw assertionError(shouldHaveNoExtension(actual, extension.get()));
  }

  private void assertHasName(String expected) {
    isNotNull();
    requireNonNull(expected, "The expected name should not be null.");
    if (!expected.equals(actual.getName())) throw assertionError(shouldHaveName(actual, expected));
  }

  private void assertHasNoParent() {
    isNotNull();
    if (actual.getParentFile() != null) throw assertionError(shouldHaveNoParent(actual));
  }

  private void assertHasDigest(MessageDigest digest, byte[] expected) {
    requireNonNull(digest, "The message digest algorithm should not be null");
    requireNonNull(expected, "The binary representation of digest to compare to should not be null");
    assertExists();
    assertIsFile();
    assertCanRead();
    try (InputStream actualStream = newInputStream(actual.toPath())) {
      DigestDiff digestDiff = digestDiff(actualStream, digest, expected);
      if (digestDiff.digestsDiffer()) throw assertionError(shouldHaveDigest(actual, digestDiff));
    } catch (IOException e) {
      throw new UncheckedIOException("Unable to calculate digest of path:<%s>".formatted(actual), e);
    }
  }

  private void assertHasDigest(MessageDigest digest, String expected) {
    requireNonNull(expected, "The string representation of digest to compare to should not be null");
    assertHasDigest(digest, fromHex(expected));
  }

  private void assertHasDigest(String algorithm, byte[] expected) {
    requireNonNull(algorithm, "The message digest algorithm should not be null");
    try {
      assertHasDigest(MessageDigest.getInstance(algorithm), expected);
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("Unable to find digest implementation for: <%s>".formatted(algorithm), e);
    }
  }

  private void assertHasDigest(String algorithm, String expected) {
    requireNonNull(expected, "The string representation of digest to compare to should not be null");
    assertHasDigest(algorithm, fromHex(expected));
  }

  private void assertIsEmptyDirectory() {
    List<File> files = directoryContent();
    if (!files.isEmpty()) throw assertionError(shouldBeEmptyDirectory(actual, files));
  }

  private void assertIsNotEmptyDirectory() {
    if (directoryContent().isEmpty()) throw assertionError(shouldNotBeEmpty());
  }

  private void assertIsDirectoryContaining(Predicate<File> filter) {
    assertIsDirectoryContaining(filter, "the given filter");
  }

  private void assertIsDirectoryContaining(String syntaxAndPattern) {
    requireNonNull(syntaxAndPattern, "The syntax and pattern should not be null");
    Predicate<File> filePredicate = fileFilter(syntaxAndPattern)::accept;
    assertIsDirectoryContaining(filePredicate, "the '%s' pattern".formatted(syntaxAndPattern));
  }

  private void assertIsDirectoryContaining(Predicate<File> filter, String filterDescription) {
    requireNonNull(filter, "The files filter should not be null");
    if (!isDirectoryContaining(filter, false))
      throw assertionError(directoryShouldContain(actual, directoryContent(), filterDescription));
  }

  private void assertIsDirectoryRecursivelyContaining(String syntaxAndPattern) {
    requireNonNull(syntaxAndPattern, "The syntax and pattern should not be null");
    Predicate<File> filePredicate = fileFilter(syntaxAndPattern)::accept;
    assertIsDirectoryRecursivelyContaining(filePredicate, "the '%s' pattern".formatted(syntaxAndPattern));
  }

  private void assertIsDirectoryRecursivelyContaining(Predicate<File> filter) {
    requireNonNull(filter, "The files filter should not be null");
    assertIsDirectoryRecursivelyContaining(filter, "the given filter");
  }

  private void assertIsDirectoryRecursivelyContaining(Predicate<File> filter, String filterPresentation) {
    if (!isDirectoryContaining(filter, true))
      throw assertionError(directoryShouldContainRecursively(actual, sortedRecursiveRelativeContentOf(actual),
                                                             filterPresentation));
  }

  private void assertIsDirectoryNotContaining(Predicate<File> filter) {
    requireNonNull(filter, "The files filter should not be null");
    assertIsDirectoryNotContaining(filter::test, "the given filter");
  }

  private void assertIsDirectoryNotContaining(String syntaxAndPattern) {
    requireNonNull(syntaxAndPattern, "The syntax and pattern should not be null");
    assertIsDirectoryNotContaining(fileFilter(syntaxAndPattern), "the '%s' pattern".formatted(syntaxAndPattern));
  }

  private void assertIsDirectoryNotContaining(FileFilter filter, String filterPresentation) {
    List<File> matchingFiles = filterDirectory(filter);
    if (!matchingFiles.isEmpty()) throw assertionError(directoryShouldNotContain(actual, matchingFiles, filterPresentation));
  }

  private List<File> filterDirectory(FileFilter filter) {
    assertIsDirectory();
    File[] items = actual.listFiles(filter);
    requireNonNull(items, "Directory listing should not be null");
    List<File> files = list(items);
    // sort files for test consistency and nicer error message output
    files.sort(comparing(File::toString));
    return files;
  }

  private List<File> directoryContent() {
    return filterDirectory(ANY);
  }

  private boolean isDirectoryContaining(Predicate<File> filter, boolean recursively) {
    assertIsDirectory();
    Path directoryPath = actual.toPath();
    // don't use actual.listFiles(filter) for non-recursive mode as it checks absolute paths, walk does not
    try (Stream<Path> pathStream = recursively ? walk(directoryPath) : walk(directoryPath, 1)) {
      return pathStream.filter(path -> !path.equals(directoryPath))
                       .map(directoryPath::relativize)
                       .map(Path::toFile)
                       .anyMatch(filter);
    } catch (IOException e) {
      throw new UncheckedIOException("Unable to walk %sdirectory: <%s>".formatted(recursively ? "recursively " : "",
                                                                                  directoryPath),
                                     e);
    }
  }

  private static List<File> sortedRecursiveRelativeContentOf(File directory) {
    Path directoryPath = directory.toPath();
    try (Stream<Path> pathStream = walk(directoryPath)) {
      return pathStream.filter(path -> !path.equals(directoryPath))
                       .map(directoryPath::relativize)
                       .map(Path::toFile)
                       .sorted()
                       .collect(toList());
    } catch (IOException e) {
      throw new UncheckedIOException("Unable to walk recursively the directory :<%s>".formatted(directoryPath), e);
    }
  }

  private FileFilter fileFilter(String syntaxAndPattern) {
    isNotNull();
    PathMatcher matcher = actual.toPath().getFileSystem().getPathMatcher(syntaxAndPattern);
    return file -> matcher.matches(file.toPath());
  }

  private Optional<String> getFileExtension() {
    return getFileNameExtension(actual.getName());
  }

  private static void verifyIsFile(File expected) {
    requireNonNull(expected, "The file to compare to should not be null");
    checkArgument(expected.isFile(), "Expected file:<'%s'> should be an existing file", expected);
  }

  private byte[] readFile() {
    try {
      return readAllBytes(actual.toPath());
    } catch (IOException e) {
      throw new UncheckedIOException("Failed to read %s content".formatted(actual), e);
    }
  }

  private String readFile(Charset charset) {
    try {
      return readString(actual.toPath(), charset);
    } catch (IOException e) {
      throw new UncheckedIOException("Failed to read %s content with %s charset".formatted(actual, charset), e);
    }
  }
}
