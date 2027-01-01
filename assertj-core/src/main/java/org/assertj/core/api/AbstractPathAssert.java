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

import static java.lang.String.format;
import static java.nio.file.Files.readAllBytes;
import static java.util.Objects.requireNonNull;
import static org.assertj.core.error.ShouldBeHidden.shouldBeHidden;
import static org.assertj.core.error.ShouldNotBeHidden.shouldNotBeHidden;
import static org.assertj.core.util.Preconditions.checkArgument;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.function.Predicate;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.internal.Paths;
import org.assertj.core.util.VisibleForTesting;

/// Assertions for [Path] objects
///
/// Note that some assertions have two versions: a normal one and a "raw" one (for instance, `hasParent()` and
/// `hasParentRaw()`. The difference is that normal assertions will
/// [canonicalize][Path#toRealPath(java.nio.file.LinkOption...)] or [normalize][Path#normalize()] the tested path and,
/// where applicable, the path argument, before performing the actual test. Canonicalization includes normalization.
///
/// Canonicalization may lead to an I/O error if a path does not exist, in which case the given assertions will fail
/// with a [org.assertj.core.api.exception.PathsException]. Also note that [symbolic links][Files#isSymbolicLink(Path)]
/// will be followed if the filesystem supports them. Finally, if a path is not [absolute][Path#isAbsolute()],
/// canonicalization will resolve the path against the process' current working directory.
///
/// These assertions are filesystem independent. You may use them on `Path` instances issued from the default
/// filesystem (ie, instances you get when using [java.nio.file.Paths#get(String, String...)]) or from other
/// filesystems. For more information, see the javadoc for [FileSystem].
///
/// Furthermore:
///
/// - Unless otherwise noted, assertions which accept arguments will not accept `null` arguments; if a null
///   argument is passed, these assertions will throw a [NullPointerException].
/// - It is the caller's responsibility to ensure that paths used in assertions are issued from valid filesystems which
///   are not [closed][FileSystem#close()]. If a filesystems is closed, assertions will throw a
///   [java.nio.file.ClosedFileSystemException].
/// - Some assertions take another [Path] as an argument. If this path is not issued from the same
///   [provider][java.nio.file.spi.FileSystemProvider] as the tested path, assertions will throw a
///   [java.nio.file.ProviderMismatchException].
/// - Some assertions may need to perform I/O on the path's underlying filesystem; if an I/O error occurs when
///   accessing the filesystem, these assertions will throw a [org.assertj.core.api.exception.PathsException].
///
/// @author Valeriy Vyrva
/// @param <SELF> self type
/// @see Path
/// @see java.nio.file.Paths#get(String, String...)
/// @see FileSystem
/// @see FileSystem#getPath(String, String...)
/// @see java.nio.file.FileSystems#getDefault()
/// @see Files
public abstract class AbstractPathAssert<SELF extends AbstractPathAssert<SELF>> extends AbstractComparableAssert<SELF, Path> {

  @VisibleForTesting
  protected Paths paths = Paths.instance();

  @VisibleForTesting
  Charset charset = Charset.defaultCharset();

  protected AbstractPathAssert(final Path actual, final Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the content of the actual `Path` is the same as the given one (both paths must be a readable
  /// files).
  /// The charset to use when reading the actual path can be provided with [#usingCharset(Charset)] or
  /// [#usingCharset(String)] prior to calling this method; if not, the platform's default charset (as returned by
  /// [Charset#defaultCharset()]) will be used.
  ///
  /// Examples:
  /// ```java
  /// // use the default charset
  /// Path xFile = Files.write(Paths.get("xfile.txt"), "The Truth Is Out There".getBytes());
  /// Path xFileUTF8 = Files.write(Paths.get("xfile-clone.txt"), "The Truth Is Out There".getBytes("UTF-8"));
  /// Path xFileClone = Files.write(Paths.get("xfile-clone.txt"), "The Truth Is Out There".getBytes());
  /// Path xFileFrench = Files.write(Paths.get("xfile-french.txt"), "La Vérité Est Ailleurs".getBytes());
  ///
  /// // The following assertion succeeds (default charset is used):
  /// assertThat(xFile).hasSameContentAs(xFileClone);
  /// // The following assertion succeeds (UTF-8 charset is used to read xFile):
  /// assertThat(xFileUTF8).usingCharset("UTF-8").hasSameContentAs(xFileClone);
  ///
  /// // The following assertion fails:
  /// assertThat(xFile).hasSameContentAs(xFileFrench);
  /// ```
  ///
  /// @param expected the given `Path` to compare the actual `Path` to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given `Path` is `null`.
  /// @throws AssertionError if the actual or given `Path` is not an existing readable file.
  /// @throws AssertionError if the actual `Path` is `null`.
  /// @throws AssertionError if the content of the actual `Path` is not equal to the content of the given one.
  /// @throws org.assertj.core.api.exception.PathsException if an I/O error occurs.
  /// @deprecated use [#hasSameTextualContentAs(Path)] instead
  @Deprecated
  public SELF hasSameContentAs(Path expected) {
    return hasSameTextualContentAs(expected);
  }

  /// Verifies that the content of the actual `Path` is the same as the given one (both paths must be a readable
  /// files).
  /// The charset to use when reading the actual path can be provided with [#usingCharset(Charset)] or
  /// [#usingCharset(String)] prior to calling this method; if not, the platform's default charset (as returned by
  /// [Charset#defaultCharset()]) will be used.
  ///
  /// Examples:
  /// ```java
  /// // use the default charset
  /// Path xFile = Files.write(Paths.get("xfile.txt"), "The Truth Is Out There".getBytes());
  /// Path xFileUTF8 = Files.write(Paths.get("xfile-clone.txt"), "The Truth Is Out There".getBytes("UTF-8"));
  /// Path xFileClone = Files.write(Paths.get("xfile-clone.txt"), "The Truth Is Out There".getBytes());
  /// Path xFileFrench = Files.write(Paths.get("xfile-french.txt"), "La Vérité Est Ailleurs".getBytes());
  ///
  /// // The following assertion succeeds (default charset is used):
  /// assertThat(xFile).hasSameTextualContentAs(xFileClone);
  /// // The following assertion succeeds (UTF-8 charset is used to read xFile):
  /// assertThat(xFileUTF8).usingCharset("UTF-8").hasSameTextualContentAs(xFileClone);
  ///
  /// // The following assertion fails:
  /// assertThat(xFile).hasSameTextualContentAs(xFileFrench);
  /// ```
  ///
  /// @param expected the given `Path` to compare the actual `Path` to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given `Path` is `null`.
  /// @throws AssertionError if the actual or given `Path` is not an existing readable file.
  /// @throws AssertionError if the actual `Path` is `null`.
  /// @throws AssertionError if the content of the actual `Path` is not equal to the content of the given one.
  /// @throws org.assertj.core.api.exception.PathsException if an I/O error occurs.
  /// @since 3.15
  public SELF hasSameTextualContentAs(Path expected) {
    paths.assertHasSameTextualContentAs(info, actual, charset, expected, Charset.defaultCharset());
    return myself;
  }

  /// Verifies that the content of the actual `Path` is the same as the expected one, the expected `Path` being read
  /// with the given charset while the charset used to read the actual path can be provided with
  /// [#usingCharset(Charset)] or [#usingCharset(String)] prior to calling this method; if not, the platform's default
  /// charset (as returned by [Charset#defaultCharset()]) will be used.
  ///
  /// Examples:
  /// ```java
  /// Path fileUTF8Charset = Files.write(Paths.get("actual"), Collections.singleton("Gerçek"), StandardCharsets.UTF_8);
  /// Charset turkishCharset = Charset.forName("windows-1254");
  /// Path fileTurkischCharset = Files.write(Paths.get("expected"), Collections.singleton("Gerçek"), turkishCharset);
  ///
  /// // The following assertion succeeds:
  /// assertThat(fileUTF8Charset).usingCharset(StandardCharsets.UTF_8).hasSameTextualContentAs(fileTurkischCharset,
  ///                                                                                          turkishCharset);
  ///
  /// // The following assertion fails:
  /// assertThat(fileUTF8Charset).usingCharset(StandardCharsets.UTF_8).hasSameTextualContentAs(fileTurkischCharset,
  ///                                                                                          StandardCharsets.UTF_8);
  /// ```
  ///
  /// @param expected the given `Path` to compare the actual `Path` to.
  /// @param expectedCharset the [Charset] used to read the content of the expected Path.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given `Path` is `null`.
  /// @throws AssertionError if the actual or given `Path` is not an existing readable file.
  /// @throws AssertionError if the actual `Path` is `null`.
  /// @throws AssertionError if the content of the actual `Path` is not equal to the content of the given one.
  /// @throws org.assertj.core.api.exception.PathsException if an I/O error occurs.
  /// @since 3.15
  public SELF hasSameTextualContentAs(Path expected, Charset expectedCharset) {
    paths.assertHasSameTextualContentAs(info, actual, charset, expected, expectedCharset);
    return myself;
  }

  /// Verifies that the content of the actual `Path` is the same as the expected one, the expected `Path` being read
  /// with the given charset while the charset used to read the actual path can be provided with
  /// [#usingCharset(Charset)] or [#usingCharset(String)] prior to calling this method; if not, the platform's default
  /// charset (as returned by [Charset#defaultCharset()]) will be used.
  ///
  /// Examples:
  /// ```java
  /// Path fileUTF8Charset = Files.write(Paths.get("actual"), Collections.singleton("Gerçek"), StandardCharsets.UTF_8);
  /// Charset turkishCharset = Charset.forName("windows-1254");
  /// Path fileTurkischCharset = Files.write(Paths.get("expected"), Collections.singleton("Gerçek"), turkishCharset);
  ///
  /// // The following assertion succeeds:
  /// assertThat(fileUTF8Charset).usingCharset(StandardCharsets.UTF_8).hasSameContentAs(fileTurkischCharset, turkishCharset);
  ///
  /// // The following assertion fails:
  /// assertThat(fileUTF8Charset).usingCharset(StandardCharsets.UTF_8).hasSameContentAs(fileTurkischCharset,
  ///                                                                                   StandardCharsets.UTF_8);
  /// ```
  ///
  /// @param expected the given `Path` to compare the actual `Path` to.
  /// @param expectedCharset the [Charset] used to read the content of the expected Path.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given `Path` is `null`.
  /// @throws AssertionError if the actual or given `Path` is not an existing readable file.
  /// @throws AssertionError if the actual `Path` is `null`.
  /// @throws AssertionError if the content of the actual `Path` is not equal to the content of the given one.
  /// @throws org.assertj.core.api.exception.PathsException if an I/O error occurs.
  /// @deprecated use [#hasSameTextualContentAs(Path, Charset)] instead
  @Deprecated
  public SELF hasSameContentAs(Path expected, Charset expectedCharset) {
    return hasSameTextualContentAs(expected, expectedCharset);
  }

  /// Verifies that the binary content of the actual `Path` is **exactly** equal to the given one.
  ///
  /// Examples:
  /// ```java
  /// // using the default charset, the following assertion succeeds:
  /// Path xFile = Files.write(Paths.get("xfile.txt"), "The Truth Is Out There".getBytes());
  /// assertThat(xFile).hasBinaryContent("The Truth Is Out There".getBytes());
  ///
  /// // using a specific charset
  /// Charset turkishCharset = Charset.forName("windows-1254");
  /// Path xFileTurkish = Files.write(Paths.get("xfile.turk"), Collections.singleton("Gerçek Başka bir yerde mi"), turkishCharset);
  ///
  /// // The following assertion succeeds:
  /// String expectedContent = "Gerçek Başka bir yerde mi" + org.assertj.core.util.Compatibility.System.lineSeparator();
  /// byte[] binaryContent = expectedContent.getBytes(turkishCharset.name());
  /// assertThat(xFileTurkish).hasBinaryContent(binaryContent);
  ///
  /// // The following assertion fails ... unless you are in Turkey ;-):
  /// assertThat(xFileTurkish).hasBinaryContent("Gerçek Başka bir yerde mi".getBytes());
  /// ```
  ///
  /// @param expected the expected binary content to compare the actual `Path`'s content to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given content is `null`.
  /// @throws AssertionError if the actual `Path` is `null`.
  /// @throws AssertionError if the actual `Path` is not an existing file.
  /// @throws UncheckedIOException if an I/O error occurs.
  /// @throws AssertionError if the content of the actual `Path` is not equal to the given binary content.
  public SELF hasBinaryContent(byte[] expected) {
    paths.assertHasBinaryContent(info, actual, expected);
    return myself;
  }

  /// Verifies that the content of the actual `Path` is equal to the content of the given one, the comparison is done at
  /// the binary level.
  /// For text files, use [#hasSameTextualContentAs(Path)] or [#hasSameTextualContentAs(Path, Charset)].
  ///
  /// Examples:
  /// ```java
  /// // The first two paths have the same contents, the third does not
  /// Path aPath = Files.write(Paths.get("a-file.bin"), new byte[] { 42 });
  /// Path bPath = Files.write(Paths.get("b-file.bin"), new byte[] { 42 });
  /// Path cPath = Files.write(Paths.get("c-file.bin"), new byte[] { 24 });
  ///
  /// // The following assertion succeeds:
  /// assertThat(aPath).hasSameBinaryContentAs(bPath);
  ///
  /// // The following assertion fails:
  /// assertThat(aPath).hasSameBinaryContent(cPath);
  /// ```
  ///
  /// @param expected the given `Path` to compare the actual `Path` to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given `Path` is `null`.
  /// @throws IllegalArgumentException if the given `Path` is not an existing file.
  /// @throws AssertionError if the actual `Path` is `null`.
  /// @throws AssertionError if the actual `Path` is not an existing file.
  /// @throws UncheckedIOException if any I/O error occurs.
  /// @throws AssertionError if the content of the actual `Path` is not equal to the content of the given one.
  /// @since 3.15
  public SELF hasSameBinaryContentAs(Path expected) {
    paths.assertHasSameBinaryContentAs(info, actual, expected);
    return myself;
  }

  /// Specifies the name of the charset to use for text-based assertions on the path's contents (path must be a readable
  /// file).
  ///
  /// Examples:
  /// ```java
  /// Charset turkishCharset = Charset.forName("windows-1254");
  /// Path xFileTurkish = Files.write(Paths.get("xfile.turk"), Collections.singleton("Gerçek Başka bir yerde mi"), turkishCharset);
  ///
  /// // The following assertion succeeds:
  /// assertThat(xFileTurkish).usingCharset("windows-1254").hasContent("Gerçek Başka bir yerde mi");
  /// ```
  ///
  /// @param charsetName the name of the charset to use.
  /// @return `this` assertion object.
  /// @throws IllegalArgumentException if the given encoding is not supported on this platform.
  @CheckReturnValue
  public SELF usingCharset(String charsetName) {
    checkArgument(Charset.isSupported(charsetName), "Charset:<'%s'> is not supported on this system", charsetName);
    return usingCharset(Charset.forName(charsetName));
  }

  /// Specifies the charset to use for text-based assertions on the path's contents (path must be a readable file).
  ///
  /// Examples:
  /// ```java
  /// Charset turkishCharset = Charset.forName("windows-1254");
  /// Path xFileTurkish = Files.write(Paths.get("xfile.turk"), Collections.singleton("Gerçek Başka bir yerde mi"), turkishCharset);
  ///
  /// // The following assertion succeeds:
  /// assertThat(xFileTurkish).usingCharset(turkishCharset).hasContent("Gerçek Başka bir yerde mi");
  /// ```
  ///
  /// @param charset the charset to use.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given charset is `null`.
  @CheckReturnValue
  public SELF usingCharset(Charset charset) {
    this.charset = requireNonNull(charset, "The charset should not be null");
    return myself;
  }

  /// Verifies that the text content of the actual `Path` (which must be a readable file) is **exactly** equal
  /// to the given one **except for newlines wich are ignored**.
  ///
  /// This will change in AssertJ 4.0 where newlines will be taken into account, in the meantime, to get this behavior
  /// one can use [#content()] and then chain with [AbstractStringAssert#isEqualTo(String)].
  ///
  /// The charset to use when reading the actual path should be provided with [#usingCharset(Charset)] or
  /// [#usingCharset(String)] prior to calling this method; if not, the platform's default charset (as returned by
  /// [Charset#defaultCharset()]) will be used.
  ///
  /// Examples:
  /// ```java
  /// // use the default charset
  /// Path xFile = Files.write(Paths.get("xfile.txt"), "The Truth Is Out There".getBytes());
  ///
  /// // The following assertion succeeds (default charset is used):
  /// assertThat(xFile).hasContent("The Truth Is Out There");
  ///
  /// // The following assertion fails:
  /// assertThat(xFile).hasContent("La Vérité Est Ailleurs");
  ///
  /// // using a specific charset
  /// Charset turkishCharset = Charset.forName("windows-1254");
  ///
  /// Path xFileTurkish = Files.write(Paths.get("xfile.turk"), Collections.singleton("Gerçek Başka bir yerde mi"), turkishCharset);
  ///
  /// // The following assertion succeeds:
  /// assertThat(xFileTurkish).usingCharset(turkishCharset).hasContent("Gerçek Başka bir yerde mi");
  ///
  /// // The following assertion fails ... unless you are in Turkey ;-):
  /// assertThat(xFileTurkish).hasContent("Gerçek Başka bir yerde mi");
  /// ```
  ///
  /// @param expected the expected text content to compare the actual `Path`'s content to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given content is `null`.
  /// @throws UncheckedIOException if an I/O error occurs.
  /// @throws AssertionError if the actual `Path` is `null`.
  /// @throws AssertionError if the actual `Path` is not a [readable][Files#isReadable(Path)] file.
  /// @throws AssertionError if the content of the actual `Path` is not equal to the given content.
  public SELF hasContent(String expected) {
    paths.assertHasTextualContent(info, actual, expected, charset);
    return myself;
  }

  /// Verifies that the path has the given file system.
  ///
  /// Examples:
  /// ```java
  /// Path jarFile = Paths.get("assertj-core.jar");
  /// FileSystem mainFileSystem = jarFile.getFileSystem();
  ///
  /// try (FileSystem fs = FileSystems.newFileSystem(jarFile, (ClassLoader) null)) {
  ///   Path manifestFile = fs.getPath("META-INF", "MANIFEST.MF");
  ///
  ///   // Succeeds
  ///   assertThat(manifestFile).hasFileSystem(fs);
  ///
  ///   // Fails
  ///   assertThat(manifestFile).hasFileSystem(mainFileSystem);
  /// }
  /// ```
  ///
  /// @param expected the given `FileSystem` to compare the actual `Path` file system to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given `FileSystem` is `null`.
  /// @throws AssertionError if the actual `FileSystem` is `null`.
  /// @since 3.23.0
  public SELF hasFileSystem(FileSystem expected) {
    paths.assertHasFileSystem(info, actual, expected);
    return myself;
  }

  /// Verifies that the path file system is the same as the given path file system.
  ///
  /// Examples:
  /// ```java
  /// Path jarFile = Paths.get("assertj-core.jar");
  /// try (FileSystem fs = FileSystems.newFileSystem(jarFile, (ClassLoader) null)) {
  ///   Path manifestFile = fs.getPath("META-INF", "MANIFEST.MF");
  ///   Path abstractPathAssertFile = fs.getPath("org", "assertj", "core", "api", "AbstractPathAssert.class");
  ///
  ///   // Succeeds
  ///   assertThat(manifestFile).hasSameFileSystemAs(abstractPathAssertFile);
  ///
  ///   // Fails
  ///   assertThat(manifestFile).hasSameFileSystemAs(jarFile);
  /// }
  /// ```
  ///
  /// @param expected the given `Path` to compare the actual `Path` file system to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given `Path` is `null`.
  /// @throws AssertionError if the actual `Path` is `null`.
  /// @since 3.23.0
  public SELF hasSameFileSystemAs(Path expected) {
    paths.assertHasSameFileSystemAs(info, actual, expected);
    return myself;
  }

  /// Assert that the tested [Path] is a readable file, it checks that the file exists (according to
  /// [Files#exists(Path, java.nio.file.LinkOption...)]) and that it is readable(according to [Files#isReadable(Path)]).
  ///
  /// Examples:
  /// ```java
  /// // Create a file and set permissions to be readable by all.
  /// Path readableFile = Paths.get("readableFile");
  /// Set<PosixFilePermission> perms = PosixFilePermissions.fromString("r--r--r--");
  /// Files.createFile(readableFile, PosixFilePermissions.asFileAttribute(perms));
  ///
  /// final Path symlinkToReadableFile = FileSystems.getDefault().getPath("symlinkToReadableFile");
  /// Files.createSymbolicLink(symlinkToReadableFile, readableFile);
  ///
  /// // Create a file and set permissions not to be readable.
  /// Path nonReadableFile = Paths.get("nonReadableFile");
  /// Set<PosixFilePermission> notReadablePerms = PosixFilePermissions.fromString("-wx------");
  /// Files.createFile(nonReadableFile, PosixFilePermissions.asFileAttribute(notReadablePerms));
  ///
  /// final Path nonExistentPath = FileSystems.getDefault().getPath("nonexistent");
  ///
  /// // The following assertions succeed:
  /// assertThat(readableFile).isReadable();
  /// assertThat(symlinkToReadableFile).isReadable();
  ///
  /// // The following assertions fail:
  /// assertThat(nonReadableFile).isReadable();
  /// assertThat(nonExistentPath).isReadable();
  /// ```
  ///
  /// @return self
  /// @see Files#isReadable(Path)
  public SELF isReadable() {
    paths.assertIsReadable(info, actual);
    return myself;
  }

  /// Assert that the tested [Path] is a writable file, it checks that the file exists (according to
  /// [Files#exists(Path, java.nio.file.LinkOption...)]) and that it is writable(according to [Files#isWritable(Path)]).
  ///
  /// Examples:
  /// ```java
  /// Create a file and set permissions to be writable by all.
  /// Path writableFile = Paths.get("writableFile");
  /// Set<PosixFilePermission> perms = PosixFilePermissions.fromString("rw-rw-rw-");
  /// Files.createFile(writableFile, PosixFilePermissions.asFileAttribute(perms));
  ///
  /// final Path symlinkToWritableFile = FileSystems.getDefault().getPath("symlinkToWritableFile");
  /// Files.createSymbolicLink(symlinkToWritableFile, writableFile);
  ///
  /// // Create a file and set permissions not to be writable.
  /// Path nonWritableFile = Paths.get("nonWritableFile");
  /// perms = PosixFilePermissions.fromString("r--r--r--");
  /// Files.createFile(nonWritableFile, PosixFilePermissions.asFileAttribute(perms));
  ///
  /// final Path nonExistentPath = FileSystems.getDefault().getPath("nonexistent");
  ///
  /// // The following assertions succeed:
  /// assertThat(writableFile).isWritable();
  /// assertThat(symlinkToWritableFile).isWritable();
  ///
  /// // The following assertions fail:
  /// assertThat(nonWritableFile).isWritable();
  /// assertThat(nonExistentPath).isWritable();
  /// ```
  ///
  /// @return self
  /// @see Files#isWritable(Path)
  public SELF isWritable() {
    paths.assertIsWritable(info, actual);
    return myself;
  }

  /// Assert that the tested [Path] is an executable file, it checks that the file exists (according to
  /// [Files#exists(Path, java.nio.file.LinkOption...)]) and that it is executable(according to
  /// [Files#isExecutable(Path)] ).
  ///
  /// Examples:
  /// ```java
  /// // Create a file and set permissions to be executable by all.
  /// Path executableFile = Paths.get("executableFile");
  /// Set<PosixFilePermission> perms = PosixFilePermissions.fromString("r-xr-xr-x");
  /// Files.createFile(executableFile, PosixFilePermissions.asFileAttribute(perms));
  ///
  /// final Path symlinkToExecutableFile = FileSystems.getDefault().getPath("symlinkToExecutableFile");
  /// Files.createSymbolicLink(symlinkToExecutableFile, executableFile);
  ///
  /// // Create a file and set permissions not to be executable.
  /// Path nonExecutableFile = Paths.get("nonExecutableFile");
  /// perms = PosixFilePermissions.fromString("rw-------");
  /// Files.createFile(nonExecutableFile, PosixFilePermissions.asFileAttribute(perms));
  ///
  /// final Path nonExistentPath = FileSystems.getDefault().getPath("nonexistent");
  ///
  /// // The following assertions succeed:
  /// assertThat(executableFile).isExecutable();
  /// assertThat(symlinkToExecutableFile).isExecutable();
  ///
  /// // The following assertions fail:
  /// assertThat(nonExecutableFile).isExecutable();
  /// assertThat(nonExistentPath).isExecutable();
  /// ```
  ///
  /// @return self
  /// @see Files#isExecutable(Path)
  public SELF isExecutable() {
    paths.assertIsExecutable(info, actual);
    return myself;
  }

  /// Verifies that the actual [Path] is hidden, according to [Files#isHidden(Path)].
  ///
  /// Examples:
  ///
  /// ```java
  /// // Create a Unix hidden file
  /// Path hiddenFile = Paths.get(".hiddenFile");
  /// Files.createFile(hiddenFile);
  ///
  /// // Create a visible file.
  /// Path notHiddenFile = Paths.get("notHiddenFile");
  /// Files.createFile(notHiddenFile);
  ///
  /// // The following assertion succeeds:
  /// assertThat(hiddenFile).isHidden();
  ///
  /// // The following assertion fails:
  /// assertThat(notHiddenFile).isHidden();
  /// ```
  ///
  /// @return self
  /// @throws UncheckedIOException if an I/O error occurs.
  /// @see Files#isHidden(Path)
  /// @since 3.28.0
  public SELF isHidden() {
    isNotNull();
    assertIsHidden();
    return myself;
  }

  private void assertIsHidden() {
    try {
      if (!Files.isHidden(actual)) throw assertionError(shouldBeHidden(actual));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /// Verifies that the actual [Path] is not hidden, according to [Files#isHidden(Path)].
  ///
  /// Example:
  ///
  /// ```java
  /// // Create a visible file
  /// Path notHiddenFile = Paths.get("notHiddenFile");
  /// Files.createFile(notHiddenFile);
  ///
  /// // Create a Unix hidden file
  /// Path hiddenFile = Paths.get(".hiddenFile");
  /// Files.createFile(hiddenFile);
  ///
  /// // The following assertion succeeds:
  /// assertThat(notHiddenFile).isNotHidden();
  ///
  /// // The following assertion fails:
  /// assertThat(hiddenFile).isNotHidden();
  /// ```
  ///
  /// @return self
  /// @throws UncheckedIOException if an I/O error occurs.
  /// @see Files#isHidden(Path)
  /// @since 3.28.0
  public SELF isNotHidden() {
    isNotNull();
    assertIsNotHidden();
    return myself;
  }

  private void assertIsNotHidden() {
    try {
      if (Files.isHidden(actual)) throw assertionError(shouldNotBeHidden(actual));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /// Assert that the tested [Path] exists according to
  /// [Files#exists(Path)][Files#exists(Path, java.nio.file.LinkOption...)])
  ///
  /// **Note that this assertion will follow symbolic links before asserting the path's existence.**
  ///
  /// On Windows system, this has no influence. On Unix systems, this means the assertion result will fail if the path
  /// is a symbolic link whose target does not exist. If you want to assert the existence of the symbolic link itself,
  /// use [#existsNoFollowLinks()] instead.
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  /// // Create a regular file, and a symbolic link pointing to it
  /// final Path existingFile = fs.getPath("somefile");
  /// Files.createFile(existingFile);
  /// final Path symlinkToExistingFile = fs.getPath("symlinkToExistingFile");
  /// Files.createSymbolicLink(symlinkToExistingFile, existingFile);
  ///
  /// // Create a symbolic link whose target does not exist
  /// final Path nonExistentPath = fs.getPath("nonexistent");
  /// final Path symlinkToNonExistentPath = fs.getPath("symlinkToNonExistentPath");
  /// Files.createSymbolicLink(symlinkToNonExistentPath, nonExistentPath);
  ///
  /// // The following assertions succeed:
  /// assertThat(existingFile).exists();
  /// assertThat(symlinkToExistingFile).exists();
  ///
  /// // The following assertions fail:
  /// assertThat(nonExistentPath).exists();
  /// assertThat(symlinkToNonExistentPath).exists();
  /// ```
  ///
  /// @return self
  /// @see Files#exists(Path, java.nio.file.LinkOption...)
  public SELF exists() {
    paths.assertExists(info, actual);
    return myself;
  }

  /// Assert that the tested [Path] exists, not following symbolic links, by calling
  /// [Files#exists(Path, LinkOption.NOFOLLOW_LINKS)][Files#exists(Path, java.nio.file.LinkOption...)]).
  ///
  /// This assertion behaves like [#exists()], with the difference that it can be used to assert the existence of a
  /// symbolic link even if its target is invalid.
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  /// // Create a regular file, and a symbolic link pointing to it
  /// final Path existingFile = fs.getPath("somefile");
  /// Files.createFile(existingFile);
  /// final Path symlinkToExistingFile = fs.getPath("symlink");
  /// Files.createSymbolicLink(symlinkToExistingFile, existingFile);
  ///
  /// // Create a symbolic link whose target does not exist
  /// final Path nonExistentPath = fs.getPath("nonexistent");
  /// final Path symlinkToNonExistentPath = fs.getPath("symlinkToNonExistentPath");
  /// Files.createSymbolicLink(symlinkToNonExistentPath, nonExistentPath);
  ///
  /// // The following assertions succeed
  /// assertThat(existingFile).existsNoFollowLinks();
  /// assertThat(symlinkToExistingFile).existsNoFollowLinks();
  /// assertThat(symlinkToNonExistentPath).existsNoFollowLinks();
  ///
  /// // The following assertion fails
  /// assertThat(nonExistentPath).existsNoFollowLinks();
  /// ```
  ///
  /// @return self
  /// @see Files#exists(Path, java.nio.file.LinkOption...)
  public SELF existsNoFollowLinks() {
    paths.assertExistsNoFollowLinks(info, actual);
    return myself;
  }

  /// Assert that the tested [Path] does not exist.
  ///
  /// **IMPORTANT NOTE:** this method will NOT follow symbolic links (provided that the underlying
  /// [FileSystem] of this path supports symbolic links at all).
  ///
  /// This means that even if the link exists this assertion will fail even if the link's target does not exists - note
  /// that this is unlike the default behavior of [#exists()].
  ///
  /// If you are a Windows user, the above does not apply to you; if you are a Unix user however, this is important.
  /// Consider the following:
  /// ```java
  /// // fs is a FileSystem
  /// // Create a regular file, and a symbolic link pointing to it
  /// final Path existingFile = fs.getPath("somefile");
  /// Files.createFile(existingFile);
  /// final Path symlinkToExistingFile = fs.getPath("symlink");
  /// Files.createSymbolicLink(symlinkToExistingFile, existingFile);
  ///
  /// // Create a symbolic link to a nonexistent target file.
  /// final Path nonExistentPath = fs.getPath("nonExistentPath");
  /// final Path symlinkToNonExistentPath = fs.getPath("symlinkToNonExistentPath");
  /// Files.createSymbolicLink(symlinkToNonExistentPath, nonExistentPath);
  ///
  /// // The following assertion succeeds
  /// assertThat(nonExistentPath).doesNotExist();
  ///
  /// // The following assertions fail:
  /// assertThat(existingFile).doesNotExist();
  /// assertThat(symlinkToExistingFile).doesNotExist();
  /// // fail because symlinkToNonExistentPath exists even though its target does not.
  /// assertThat(symlinkToNonExistentPath).doesNotExist();
  /// ```
  ///
  /// @return self
  /// @see Files#notExists(Path, java.nio.file.LinkOption...)
  /// @see java.nio.file.LinkOption#NOFOLLOW_LINKS
  public SELF doesNotExist() {
    paths.assertDoesNotExist(info, actual);
    return myself;
  }

  /// Assert that the tested [Path] is a regular file.
  ///
  /// **Note that this method will follow symbolic links.** If you are a Unix user and wish to assert that a
  /// path is a symbolic link instead, use [#isSymbolicLink()].
  ///
  /// This assertion first asserts the existence of the path (using [#exists()]) then checks whether the path is a
  /// regular file.
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  ///
  /// // Create a regular file, and a symbolic link to that regular file
  /// final Path existingFile = fs.getPath("existingFile");
  /// final Path symlinkToExistingFile = fs.getPath("symlinkToExistingFile");
  /// Files.createFile(existingFile);
  /// Files.createSymbolicLink(symlinkToExistingFile, existingFile);
  ///
  /// // Create a directory, and a symbolic link to that directory
  /// final Path dir = fs.getPath("dir");
  /// final Path dirSymlink = fs.getPath("dirSymlink");
  /// Files.createDirectories(dir);
  /// Files.createSymbolicLink(dirSymlink, dir);
  ///
  /// // Create a nonexistent entry, and a symbolic link to that entry
  /// final Path nonExistentPath = fs.getPath("nonexistent");
  /// final Path symlinkToNonExistentPath = fs.getPath("symlinkToNonExistentPath");
  /// Files.createSymbolicLink(symlinkToNonExistentPath, nonExistentPath);
  ///
  /// // the following assertions succeed:
  /// assertThat(existingFile).isRegularFile();
  /// assertThat(symlinkToExistingFile).isRegularFile();
  ///
  /// // the following assertions fail because paths do not exist:
  /// assertThat(nonExistentPath).isRegularFile();
  /// assertThat(symlinkToNonExistentPath).isRegularFile();
  ///
  /// // the following assertions fail because paths exist but are not regular files:
  /// assertThat(dir).isRegularFile();
  /// assertThat(dirSymlink).isRegularFile();
  /// ```
  ///
  /// @return self
  public SELF isRegularFile() {
    paths.assertIsRegularFile(info, actual);
    return myself;
  }

  /// Assert that the tested [Path] is a directory.
  ///
  /// **Note that this method will follow symbolic links.** If you are a Unix user and wish to assert that a
  /// path is a symbolic link instead, use [#isSymbolicLink()].
  ///
  /// This assertion first asserts the existence of the path (using [#exists()]) then checks whether the path is a
  /// directory.
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  ///
  /// // Create a regular file, and a symbolic link to that regular file
  /// final Path existingFile = fs.getPath("existingFile");
  /// final Path symlinkToExistingFile = fs.getPath("symlinkToExistingFile");
  /// Files.createFile(existingFile);
  /// Files.createSymbolicLink(symlinkToExistingFile, existingFile);
  ///
  /// // Create a directory, and a symbolic link to that directory
  /// final Path dir = fs.getPath("dir");
  /// final Path dirSymlink = fs.getPath("dirSymlink");
  /// Files.createDirectories(dir);
  /// Files.createSymbolicLink(dirSymlink, dir);
  ///
  /// // Create a nonexistent entry, and a symbolic link to that entry
  /// final Path nonExistentPath = fs.getPath("nonexistent");
  /// final Path symlinkToNonExistentPath = fs.getPath("symlinkToNonExistentPath");
  /// Files.createSymbolicLink(symlinkToNonExistentPath, nonExistentPath);
  ///
  /// // the following assertions succeed:
  /// assertThat(dir).isDirectory();
  /// assertThat(dirSymlink).isDirectory();
  ///
  /// // the following assertions fail because paths do not exist:
  /// assertThat(nonExistentPath).isDirectory();
  /// assertThat(symlinkToNonExistentPath).isDirectory();
  ///
  /// // the following assertions fail because paths exist but are not directories:
  /// assertThat(existingFile).isDirectory();
  /// assertThat(symlinkToExistingFile).isDirectory();
  /// ```
  ///
  /// @return self
  public SELF isDirectory() {
    paths.assertIsDirectory(info, actual);
    return myself;
  }

  /// Assert that the tested [Path] is a symbolic link.
  ///
  /// This assertion first asserts the existence of the path (using [#existsNoFollowLinks()]) then checks whether
  /// the path is a symbolic link.
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  ///
  /// // Create a regular file, and a symbolic link to that regular file
  /// final Path existingFile = fs.getPath("existingFile");
  /// final Path symlinkToExistingFile = fs.getPath("symlinkToExistingFile");
  /// Files.createFile(existingFile);
  /// Files.createSymbolicLink(symlinkToExistingFile, existingFile);
  ///
  /// // Create a directory, and a symbolic link to that directory
  /// final Path dir = fs.getPath("dir");
  /// final Path dirSymlink = fs.getPath("dirSymlink");
  /// Files.createDirectories(dir);
  /// Files.createSymbolicLink(dirSymlink, dir);
  ///
  /// // Create a nonexistent entry, and a symbolic link to that entry
  /// final Path nonExistentPath = fs.getPath("nonexistent");
  /// final Path symlinkToNonExistentPath = fs.getPath("symlinkToNonExistentPath");
  /// Files.createSymbolicLink(symlinkToNonExistentPath, nonExistentPath);
  ///
  /// // the following assertions succeed:
  /// assertThat(dirSymlink).isSymbolicLink();
  /// assertThat(symlinkToExistingFile).isSymbolicLink();
  /// assertThat(symlinkToNonExistentPath).isSymbolicLink();
  ///
  /// // the following assertion fails because the path does not exist:
  /// assertThat(nonExistentPath).isSymbolicLink();
  ///
  /// // the following assertions fail because paths exist but are not symbolic links
  /// assertThat(existingFile).isSymbolicLink();
  /// assertThat(dir).isSymbolicLink();
  /// ```
  ///
  /// @return self
  public SELF isSymbolicLink() {
    paths.assertIsSymbolicLink(info, actual);
    return myself;
  }

  /// Assert that the tested [Path] is absolute (the path does not have to exist).
  ///
  /// Note that the fact that a path is absolute does not mean that it is [normalized][Path#normalize()]:
  /// `/foo/..` is absolute, for instance, but it is not normalized.
  ///
  /// Examples:
  /// ```java
  /// // unixFs is a Unix FileSystem
  ///
  /// // The following assertion succeeds:
  /// assertThat(unixFs.getPath("/foo/bar")).isAbsolute();
  ///
  /// // The following assertion fails:
  /// assertThat(unixFs.getPath("foo/bar")).isAbsolute();
  ///
  /// // windowsFs is a Windows FileSystem
  ///
  /// // The following assertion succeeds:
  /// assertThat(windowsFs.getPath("c:\\foo")).isAbsolute();
  ///
  /// // The following assertions fail:
  /// assertThat(windowsFs.getPath("foo\\bar")).isAbsolute();
  /// assertThat(windowsFs.getPath("c:foo")).isAbsolute();
  /// assertThat(windowsFs.getPath("\\foo\\bar")).isAbsolute();
  /// ```
  ///
  /// @return self
  /// @see Path#isAbsolute()
  public SELF isAbsolute() {
    paths.assertIsAbsolute(info, actual);
    return myself;
  }

  /// Assert that the tested [Path] is relative (opposite to [Path#isAbsolute()]).
  ///
  /// Examples:
  /// ```java
  /// // unixFs is a Unix FileSystem
  ///
  /// // The following assertions succeed:
  /// assertThat(unixFs.getPath("./foo/bar")).isRelative();
  /// assertThat(unixFs.getPath("foo/bar")).isRelative();
  ///
  /// // The following assertion fails:
  /// assertThat(unixFs.getPath("/foo/bar")).isRelative();
  ///
  /// // windowsFs is a Windows FileSystem
  ///
  /// // The following assertion succeeds:
  /// assertThat(windowsFs.getPath("foo\\bar")).isRelative();
  /// assertThat(windowsFs.getPath("c:foo")).isRelative();
  /// assertThat(windowsFs.getPath("\\foo\\bar")).isRelative();
  ///
  /// // The following assertions fail:
  /// assertThat(windowsFs.getPath("c:\\foo")).isRelative();
  /// ```
  ///
  /// @return self
  /// @see Path#isAbsolute()
  public SELF isRelative() {
    paths.assertIsRelative(info, actual);
    return myself;
  }

  /// Assert that the tested [Path] is normalized.
  ///
  /// A path is normalized if it has no redundant components; typically, on both Unix and Windows, this means that the
  /// path has no "self" components (`.`) and that its only parent components (`..`), if any, are at the
  /// beginning of the path.
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  ///
  /// // the following assertions succeed:
  /// assertThat(fs.getPath("/usr/lib")).isNormalized();
  /// assertThat(fs.getPath("a/b/c")).isNormalized();
  /// assertThat(fs.getPath("../d")).isNormalized();
  ///
  /// // the following assertions fail:
  /// assertThat(fs.getPath("/a/./b")).isNormalized();
  /// assertThat(fs.getPath("c/b/..")).isNormalized();
  /// assertThat(fs.getPath("/../../e")).isNormalized();
  /// ```
  ///
  /// @return self
  public SELF isNormalized() {
    paths.assertIsNormalized(info, actual);
    return myself;
  }

  /// Assert that the tested [Path] is canonical by comparing it to its
  /// [real path][Path#toRealPath(java.nio.file.LinkOption...)].
  ///
  /// For Windows users, this assertion is no different than [#isAbsolute()] expect that the file must exist. For
  /// Unix users, this assertion ensures that the tested path is the actual file system resource, that is, it is not a
  /// [symbolic link][Files#isSymbolicLink(Path)] to the actual resource, even if the path is absolute.
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  /// // Create a directory
  /// final Path basedir = fs.getPath("/tmp/foo");
  /// Files.createDirectories(basedir);
  ///
  /// // Create a file in this directory
  /// final Path existingFile = basedir.resolve("existingFile");
  /// Files.createFile(existingFile);
  ///
  /// // Create a symbolic link to that file
  /// final Path symlinkToExistingFile = basedir.resolve("symlinkToExistingFile");
  /// Files.createSymbolicLink(symlinkToExistingFile, existingFile);
  ///
  /// // The following assertion succeeds:
  /// assertThat(existingFile).isCanonical();
  ///
  /// // The following assertion fails:
  /// assertThat(symlinkToExistingFile).isCanonical();
  /// ```
  ///
  /// @return self
  /// @throws org.assertj.core.api.exception.PathsException an I/O error occurred while evaluating the path
  /// @see Path#toRealPath(java.nio.file.LinkOption...)
  /// @see Files#isSameFile(Path, Path)
  public SELF isCanonical() {
    paths.assertIsCanonical(info, actual);
    return myself;
  }

  /// Assert that the tested [Path] last element String representation is equal to the given filename.
  ///
  /// Note that the path does not need to exist to check its file name.
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  /// final Path file = fs.getPath("/foo/foo.txt");
  /// final Path symlink = fs.getPath("/home/symlink-to-foo");
  /// Files.createSymbolicLink(symlink, file);
  ///
  /// // the following assertions succeed:
  /// assertThat(fs.getPath("/dir1/file.txt")).hasFileName("file.txt");
  /// assertThat(fs.getPath("/dir1/dir2")).hasFileName("dir2");
  /// // you can check file name on non existent paths
  /// assertThat(file).hasFileName("foo.txt");
  /// assertThat(symlink).hasFileName("symlink-to-foo");
  ///
  /// // the following assertions fail:
  /// assertThat(fs.getPath("/dir1/file.txt").hasFileName("other.txt");
  /// // fail because, last element is "."
  /// assertThat(fs.getPath("/dir1/.")).hasFileName("dir1");
  /// // fail because a link filename is not the same as its target filename
  /// assertThat(symlink).hasFileName("file.txt");
  /// ```
  ///
  /// @param fileName the expected filename
  /// @return self
  /// @throws NullPointerException if the given fileName is null.
  /// @see Path#getFileName()
  public SELF hasFileName(final String fileName) {
    paths.assertHasFileName(info, actual, fileName);
    return myself;
  }

  /// Assert that the tested [Path] has the expected parent path.
  ///
  /// _This assertion will perform canonicalization of the tested path and of the given argument before performing the
  /// test; see the class description for more details. If this is not what you want, use [#hasParentRaw(Path)]
  /// instead._
  ///
  /// Checks that the tested path has the given parent. This assertion will fail both if the tested path has no parent,
  /// or has a different parent than what is expected.
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  /// final Path actual = fs.getPath("/dir1/dir2/file");
  ///
  /// // the following assertion succeeds:
  /// assertThat(actual).hasParent(fs.getPath("/dir1/dir2/."));
  /// // this one too as this path will be normalized to "/dir1/dir2":
  /// assertThat(actual).hasParent(fs.getPath("/dir1/dir3/../dir2/."));
  ///
  /// // the following assertion fails:
  /// assertThat(actual).hasParent(fs.getPath("/dir1"));
  /// ```
  ///
  /// @param expected the expected parent path
  /// @return self
  /// @throws NullPointerException if the given parent path is null.
  /// @throws org.assertj.core.api.exception.PathsException failed to canonicalize the tested path or the path given as
  ///           an argument
  /// @see Path#getParent()
  public SELF hasParent(final Path expected) {
    paths.assertHasParent(info, actual, expected);
    return myself;
  }

  /// Assert that the tested [Path] has the expected parent path.
  ///
  /// _This assertion will not perform any canonicalization of either the tested path or the path given as an argument;
  /// see class description for more details. If this is not what you want, use [#hasParent(Path)] instead._
  ///
  /// This assertion uses [Path#getParent()] with no modification, which means the only criterion for this
  /// assertion's success is the path's components (its root and its name elements).
  ///
  /// This may lead to surprising results if the tested path and the path given as an argument are not normalized. For
  /// instance, if the tested path is `/home/foo/../bar` and the argument is `/home`, the assertion will
  /// _fail_ since the parent of the tested path is not `/home` but... `/home/foo/..`.
  ///
  /// While this may seem counterintuitive, it has to be recalled here that it is not required for a [FileSystem]
  /// to consider that `.` and `..` are name elements for respectively the current directory and the parent
  /// directory respectively. In fact, it is not even required that a [FileSystem] be hierarchical at all.
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  /// final Path actual = fs.getPath("/dir1/dir2/file");
  ///
  /// // the following assertion succeeds:
  /// assertThat(actual).hasParentRaw(fs.getPath("/dir1/dir2"));
  ///
  /// // the following assertions fails:
  /// assertThat(actual).hasParent(fs.getPath("/dir1"));
  /// // ... and this one too as expected path is not canonicalized.
  /// assertThat(actual).hasParentRaw(fs.getPath("/dir1/dir3/../dir2"));
  /// ```
  ///
  /// @param expected the expected parent path
  /// @return self
  /// @throws NullPointerException if the given parent path is null.
  /// @see Path#getParent()
  public SELF hasParentRaw(final Path expected) {
    paths.assertHasParentRaw(info, actual, expected);
    return myself;
  }

  /// Assert that the tested [Path] has no parent.
  ///
  /// _This assertion will first canonicalize the tested path before performing the test; if this is not what you want,
  /// use [#hasNoParentRaw()] instead._
  ///
  /// Check that the tested path, after canonicalization, has no parent. See the class description for more information
  /// about canonicalization.
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  ///
  /// // the following assertion succeeds:
  /// assertThat(fs.getPath("/")).hasNoParent();
  /// // this one too as path will be normalized to "/"
  /// assertThat(fs.getPath("/usr/..")).hasNoParent();
  ///
  /// // the following assertions fail:
  /// assertThat(fs.getPath("/usr/lib")).hasNoParent();
  /// assertThat(fs.getPath("/usr")).hasNoParent();
  /// ```
  ///
  /// @return self
  /// @throws org.assertj.core.api.exception.PathsException failed to canonicalize the tested path
  /// @see Path#getParent()
  public SELF hasNoParent() {
    paths.assertHasNoParent(info, actual);
    return myself;
  }

  /// Assert that the tested [Path] has no parent.
  ///
  /// _This assertion will not canonicalize the tested path before performing the test;
  /// if this is not what you want, use [#hasNoParent()] instead._
  ///
  /// As canonicalization is not performed, this means the only criterion for this assertion's success is the path's
  /// components (its root and its name elements).
  ///
  /// This may lead to surprising results. For instance, path `/usr/..` _does_ have a parent, and this
  /// parent is `/usr`.
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  ///
  /// // the following assertions succeed:
  /// assertThat(fs.getPath("/")).hasNoParentRaw();
  /// assertThat(fs.getPath("foo")).hasNoParentRaw();
  ///
  /// // the following assertions fail:
  /// assertThat(fs.getPath("/usr/lib")).hasNoParentRaw();
  /// assertThat(fs.getPath("/usr")).hasNoParentRaw();
  /// // this one fails as canonicalization is not performed, leading to parent being /usr
  /// assertThat(fs.getPath("/usr/..")).hasNoParent();
  /// ```
  ///
  /// @return self
  /// @see Path#getParent()
  public SELF hasNoParentRaw() {
    paths.assertHasNoParentRaw(info, actual);
    return myself;
  }

  /// Assert that the tested [Path] has the given size in bytes.
  ///
  /// Note that the actual [Path] must exist and be a regular file.
  ///
  /// Examples:
  /// ```java
  /// Path foxPath = Files.write(Paths.get("/fox.txt"), "The Quick Brown Fox.".getBytes());
  ///
  /// // this assertion succeeds
  /// assertThat(foxPath).hasSize(20);
  ///
  /// // this assertion fails
  /// assertThat(foxPath).hasSize(3);
  /// ```
  ///
  /// @param expectedSize the expected `Path` file size in bytes
  /// @return `this` assertion object
  /// @throws AssertionError is the actual `Path` is `null`.
  /// @throws AssertionError if the actual `Path` does not exist.
  /// @throws AssertionError if the actual `Path` is not a regular file.
  /// @throws AssertionError if the actual `Path` file size is not equal to the expected size.
  /// @throws UncheckedIOException if any I/O error occurs.
  /// @since 3.21.0
  public SELF hasSize(long expectedSize) {
    paths.assertHasSize(info, actual, expectedSize);
    return myself;
  }

  /// Assert that the tested [Path] starts with the given path.
  ///
  /// _This assertion will perform canonicalization of both the tested path and the path given as an argument;
  /// see class description for more details. If this is not what you want, use [#startsWithRaw(Path)] instead._
  ///
  /// Checks that the given [Path] starts with another path. Note that the name components matter, not the string
  /// representation; this means that, for example, `/home/foobar/baz` _does not_ start with
  /// `/home/foo`.
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  /// final Path tested = fs.getPath("/home/joe/myfile");
  ///
  /// // the following assertion succeeds:
  /// assertThat(tested).startsWith(fs.getPath("/home"));
  /// assertThat(tested).startsWith(fs.getPath("/home/"));
  /// assertThat(tested).startsWith(fs.getPath("/home/."));
  /// // assertion succeeds because this path will be canonicalized to "/home/joe"
  /// assertThat(tested).startsWith(fs.getPath("/home/jane/../joe/."));
  ///
  /// // the following assertion fails:
  /// assertThat(tested).startsWith(fs.getPath("/home/harry"));
  /// ```
  ///
  /// @param other the other path
  /// @return self
  /// @throws NullPointerException if the given path is null.
  /// @throws org.assertj.core.api.exception.PathsException failed to canonicalize the tested path or the path given as
  ///           an argument
  /// @see Path#startsWith(Path)
  /// @see Path#toRealPath(java.nio.file.LinkOption...)
  public SELF startsWith(final Path other) {
    paths.assertStartsWith(info, actual, other);
    return myself;
  }

  /// Assert that the tested [Path] starts with the given path.
  ///
  /// _This assertions does not perform canonicalization on either the
  /// tested path or the path given as an argument; see class description for
  /// more details. If this is not what you want, use [#startsWith(Path)]
  /// instead._
  ///
  /// Checks that the given [Path] starts with another path, without performing canonicalization on its arguments.
  /// This means that the only criterion to determine whether a path starts with another is the tested path's, and the
  /// argument's, name elements.
  ///
  /// This may lead to some surprising results: for instance, path `/../home/foo` does _not_ start with
  /// `/home` since the first name element of the former (`..`) is different from the first name element of
  /// the latter (`home`).
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  /// final Path tested = fs.getPath("/home/joe/myfile");
  ///
  /// // the following assertion succeeds:
  /// assertThat(tested).startsWithRaw(fs.getPath("/home/joe"));
  ///
  /// // the following assertion fails:
  /// assertThat(tested).startsWithRaw(fs.getPath("/home/harry"));
  /// // .... and this one too as given path is not canonicalized
  /// assertThat(tested).startsWithRaw(fs.getPath("/home/joe/.."));
  /// ```
  ///
  /// @param other the other path
  /// @return self
  /// @throws NullPointerException if the given path is null.
  /// @see Path#startsWith(Path)
  public SELF startsWithRaw(final Path other) {
    paths.assertStartsWithRaw(info, actual, other);
    return myself;
  }

  /// Assert that the tested [Path] ends with the given path.
  ///
  /// This assertion will attempt to canonicalize the tested path and normalize the path given as an argument before
  /// performing the actual test.
  ///
  /// Note that the criterion to determine success is determined by the path's name elements; therefore,
  /// `/home/foobar/baz` does _not_ end with `bar/baz`.
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem.
  /// // the current directory is supposed to be /home.
  /// final Path tested = fs.getPath("/home/joe/myfile");
  /// // as tested will be canonicalized, it could have been written: /home/jane/../joe/myfile
  ///
  /// // the following assertion succeeds:
  /// assertThat(tested).endsWith(fs.getPath("joe/myfile"));
  ///
  /// // the following assertions fail:
  /// assertThat(tested).endsWith(fs.getPath("joe/otherfile"));
  /// // this path will be normalized to joe/otherfile
  /// assertThat(tested).endsWith(fs.getPath("joe/myfile/../otherfile"));
  /// ```
  ///
  /// @param other the other path
  /// @return self
  /// @throws NullPointerException if the given path is null.
  /// @throws org.assertj.core.api.exception.PathsException failed to canonicalize the tested path (see class
  ///           description)
  /// @see Path#endsWith(Path)
  /// @see Path#toRealPath(java.nio.file.LinkOption...)
  public SELF endsWith(final Path other) {
    paths.assertEndsWith(info, actual, other);
    return myself;
  }

  /// Assert that the tested [Path] ends with the given path.
  ///
  /// _This assertion will not perform any canonicalization (on the
  /// tested path) or normalization (on the path given as an argument); see the
  /// class description for more details. If this is not what you want, use
  /// [#endsWith(Path)] instead._
  ///
  /// This may lead to some surprising results; for instance, path `/home/foo` does _not_ end with
  /// `foo/.` since the last name element of the former (`foo`) is different from the last name element of
  /// the latter (`.`).
  ///
  /// Examples:
  /// ```java
  /// // fs is a Unix filesystem
  /// // the current directory is supposed to be /home.
  /// final Path tested = fs.getPath("/home/joe/myfile");
  ///
  /// // The following assertion succeeds:
  /// assertThat(tested).endsWithRaw(fs.getPath("joe/myfile"));
  ///
  /// // But the following assertion fails:
  /// assertThat(tested).endsWithRaw(fs.getPath("harry/myfile"));
  /// // and this one too as the given path is not normalized
  /// assertThat(tested).endsWithRaw(fs.getPath("harry/../joe/myfile"));
  /// ```
  ///
  /// @param other the other path
  /// @return self
  /// @throws NullPointerException if the given path is null.
  /// @see Path#endsWith(Path)
  public SELF endsWithRaw(final Path other) {
    paths.assertEndsWithRaw(info, actual, other);
    return myself;
  }

  /// Verifies that the tested [Path] digest (calculated with the specified [MessageDigest]) is equal to the given one.
  ///
  /// Note that the [Path] must be readable.
  ///
  /// Examples:
  /// ```java
  /// // fs is a filesystem
  /// // assume that the current directory contains
  /// // https://repo1.maven.org/maven2/org/assertj/assertj-core/2.9.0/assertj-core-2.9.0.jar.
  /// Path tested = Paths.get("assertj-core-2.9.0.jar");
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
  /// @param expected the expected binary content to compare the actual `Path`'s content to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given algorithm is `null`.
  /// @throws NullPointerException if the given digest is `null`.
  /// @throws AssertionError if the actual `Path` is `null`.
  /// @throws AssertionError if the actual `Path` does not exist.
  /// @throws AssertionError if the actual `Path` is not an file.
  /// @throws AssertionError if the actual `Path` is not readable.
  /// @throws UncheckedIOException if any I/O error occurs.
  /// @throws AssertionError if the content of the tested `Path`'s digest is not equal to the given one.
  /// @since 3.11.0
  public SELF hasDigest(MessageDigest digest, byte[] expected) {
    paths.assertHasDigest(info, actual, digest, expected);
    return myself;
  }

  /// Verifies that the tested [Path] digest (calculated with the specified [MessageDigest]) is equal to the given one.
  ///
  /// Note that the [Path] must be readable.
  ///
  /// Examples:
  /// ```java
  /// // fs is a filesystem
  /// // assume that the current directory contains
  /// // https://repo1.maven.org/maven2/org/assertj/assertj-core/2.9.0/assertj-core-2.9.0.jar.
  /// Path tested = Paths.get("assertj-core-2.9.0.jar");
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
  /// @param expected the expected binary content to compare the actual `Path`'s content to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given algorithm is `null`.
  /// @throws NullPointerException if the given digest is `null`.
  /// @throws AssertionError if the actual `Path` is `null`.
  /// @throws AssertionError if the actual `Path` does not exist.
  /// @throws AssertionError if the actual `Path` is not an file.
  /// @throws AssertionError if the actual `Path` is not readable.
  /// @throws UncheckedIOException if any I/O error occurs.
  /// @throws AssertionError if the content of the tested `Path`'s digest is not equal to the given one.
  /// @since 3.11.0
  public SELF hasDigest(MessageDigest digest, String expected) {
    paths.assertHasDigest(info, actual, digest, expected);
    return myself;
  }

  /// Verifies that the tested [Path] digest (calculated with the specified algorithm) is equal to the given one.
  ///
  /// Note that the [Path] must be readable.
  ///
  /// Examples:
  /// ```java
  /// // fs is a filesystem
  /// // assume that the current directory contains
  /// // https://repo1.maven.org/maven2/org/assertj/assertj-core/2.9.0/assertj-core-2.9.0.jar.
  /// Path tested = Paths.get("assertj-core-2.9.0.jar");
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
  /// @param algorithm the algorithm used to calculate the digests to compare.
  /// @param expected the expected binary content to compare the actual `Path`'s content to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given algorithm is `null`.
  /// @throws NullPointerException if the given digest is `null`.
  /// @throws AssertionError if the actual `Path` is `null`.
  /// @throws AssertionError if the actual `Path` does not exist.
  /// @throws AssertionError if the actual `Path` is not an file.
  /// @throws AssertionError if the actual `Path` is not readable.
  /// @throws UncheckedIOException if any I/O error occurs.
  /// @throws AssertionError if the content of the tested `Path`'s digest is not equal to the given one.
  /// @since 3.11.0
  public SELF hasDigest(String algorithm, byte[] expected) {
    paths.assertHasDigest(info, actual, algorithm, expected);
    return myself;
  }

  /// Verifies that the tested [Path] digest (calculated with the specified algorithm) is equal to the given one.
  ///
  /// Note that the [Path] must be readable.
  ///
  /// Examples:
  /// ```java
  /// // assume that assertj-core-2.9.0.jar was downloaded from
  /// // https://repo1.maven.org/maven2/org/assertj/assertj-core/2.9.0/assertj-core-2.9.0.jar
  /// Path tested = Paths.get("assertj-core-2.9.0.jar");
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
  /// @param expected the expected digest to compare the actual `Path`'s digest to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given algorithm is `null`.
  /// @throws NullPointerException if the given digest is `null`.
  /// @throws AssertionError if the actual `Path` is `null`.
  /// @throws AssertionError if the actual `Path` does not exist.
  /// @throws AssertionError if the actual `Path` is not an file.
  /// @throws AssertionError if the actual `Path` is not readable.
  /// @throws UncheckedIOException if any I/O error occurs.
  /// @throws AssertionError if the content of the tested `Path`'s digest is not equal to the given one.
  /// @since 3.11.0
  public SELF hasDigest(String algorithm, String expected) {
    paths.assertHasDigest(info, actual, algorithm, expected);
    return myself;
  }

  /// Verify that the actual `Path` is a directory containing at least one file matching the given `Predicate<Path>`.
  ///
  /// This assertion only checks the actual directory direct content, it does not check the subdirectories contents,
  /// nor the actual directory itself.
  ///
  /// To check the actual directory direct content, and its subdirectories use
  /// [#isDirectoryRecursivelyContaining(Predicate)].
  ///
  /// Note that the actual [Path] must exist and be a directory.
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
  /// Path root = Paths.get("root");
  ///
  /// // The following assertions succeed:
  /// assertThat(root).isDirectoryContaining(path -> path.getFileName().toString().startsWith("sub-dir"))
  ///                 .isDirectoryContaining(path -> path.getFileName().toString().startsWith("sub-file"))
  ///                 .isDirectoryContaining(path -> path.getFileName().toString().endsWith(".txt"))
  ///                 .isDirectoryContaining(Files::isDirectory);
  ///
  /// // The following assertions fail:
  /// assertThat(root).isDirectoryContaining(file -> file.getFileName().toString().startsWith("dir"));
  /// // there is a java file, but not directly under root
  /// assertThat(root).isDirectoryContaining(file -> file.getFileName().toString().endsWith("java"));
  /// assertThat(root).isDirectoryContaining(file -> file.getFileName().toString().endsWith(".bin"));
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
  public SELF isDirectoryContaining(Predicate<Path> filter) {
    paths.assertIsDirectoryContaining(info, actual, filter);
    return myself;
  }

  /// Verify that the actual `Path` is a directory containing at least one path matching the given `String`
  /// interpreted as a path matcher (as per [FileSystem#getPathMatcher(String)]).
  ///
  /// This assertion only checks the actual directory direct content, it does not check the subdirectories contents,
  /// nor the actual directory itself.
  ///
  /// To check the actual directory direct content, and its subdirectories use
  /// [#isDirectoryRecursivelyContaining(String)].
  ///
  /// The actual directory content that is matched against the given pattern is interpreted relative to the actual
  /// directory (not as absolute paths).
  /// For example, with `/root/dir/foo.txt`, `assertThat(dir).isDirectoryContaining(somePattern)` will check `foo.txt`
  /// and not `/root/dir/foo.txt`.
  ///
  /// Note that the actual [Path] must exist and be a directory.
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
  /// Path root = Paths.get("root");
  ///
  /// // The following assertions succeed:
  /// assertThat(root).isDirectoryContaining("glob:**sub-dir*")
  ///                 .isDirectoryContaining("glob:**sub-file*")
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
  ///          [FileSystem#getPathMatcher(String)].
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given syntaxAndPattern is `null`.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is not a directory.
  /// @throws AssertionError if actual does not contain any files matching the given path matcher.
  /// @see FileSystem#getPathMatcher(String)
  /// @since 3.13.0
  public SELF isDirectoryContaining(String syntaxAndPattern) {
    paths.assertIsDirectoryContaining(info, actual, syntaxAndPattern);
    return myself;
  }

  /// Verify that the actual `Path` directory or any of its subdirectories (recursively) contains at least one file
  /// matching the given `String` interpreted as a path matcher (as per [FileSystem#getPathMatcher(String)]).
  ///
  /// That methods performs the same assertion as [#isDirectoryContaining(String syntaxAndPattern)] but recursively.
  ///
  /// The actual directory content that is matched against the given pattern is interpreted relative to the actual
  /// directory (not as absolute paths).
  ///
  /// Note that the actual [Path] must exist and be a directory.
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
  /// Path root = Paths.get("root");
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
  ///          [FileSystem#getPathMatcher(String)].
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given syntaxAndPattern is `null`.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is not a directory.
  /// @throws AssertionError if actual does not contain recursively any files matching the given path matcher.
  /// @see FileSystem#getPathMatcher(String)
  /// @since 3.16.0
  public SELF isDirectoryRecursivelyContaining(String syntaxAndPattern) {
    paths.assertIsDirectoryRecursivelyContaining(info, actual, syntaxAndPattern);
    return myself;
  }

  /// Verify that the actual `Path` directory or any of its subdirectories (recursively) contains at least
  /// one file or directory matching the given `Predicate<Path>`.
  ///
  /// That methods performs the same assertion as [#isDirectoryContaining(Predicate filter)] but recursively.
  ///
  /// Note that the actual [Path] must exist and be a directory.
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
  /// Path root = Paths.get("root");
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
  public SELF isDirectoryRecursivelyContaining(Predicate<Path> filter) {
    paths.assertIsDirectoryRecursivelyContaining(info, actual, filter);
    return myself;
  }

  /// Verify that the actual `Path` is a directory that does not contain any files matching the given `Predicate<Path>`.
  ///
  /// Note that the actual [Path] must exist and be a directory.
  ///
  /// Examples:
  /// ```java
  /// // given the following filesystem content
  /// /root/
  /// /root/sub-dir-1/
  /// /root/sub-dir-1/file-1.txt
  /// /root/sub-dir-1/file-2.txt
  /// /root/sub-file-1.txt
  /// /root/sub-file-2.txt
  ///
  /// Path root = Paths.get("root");
  ///
  /// // The following assertions succeed:
  /// assertThat(root).isDirectoryNotContaining(file -> file.getFileName().toString().startsWith("dir"))
  ///                 .isDirectoryNotContaining(file -> file.getFileName().toString().endsWith(".bin"));
  ///
  /// // The following assertions fail:
  /// assertThat(root).isDirectoryNotContaining(path -> path.getFileName().toString().startsWith("sub-dir"));
  /// assertThat(root).isDirectoryNotContaining(path -> path.getFileName().toString().startsWith("sub-file"));
  /// assertThat(root).isDirectoryNotContaining(path -> path.getFileName().toString().endsWith(".txt"));
  /// assertThat(root).isDirectoryNotContaining(Files::isDirectory);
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
  public SELF isDirectoryNotContaining(Predicate<Path> filter) {
    paths.assertIsDirectoryNotContaining(info, actual, filter);
    return myself;
  }

  /// Verify that the actual `Path` is a directory that does not contain any files matching the given `String`
  /// interpreted as a path matcher (as per [FileSystem#getPathMatcher(String)]).
  ///
  /// Note that the actual [Path] must exist and be a directory.
  ///
  /// Examples:
  /// ```java
  /// // given the following filesystem content
  /// /root/
  /// /root/sub-dir-1/
  /// /root/sub-dir-1/file-1.txt
  /// /root/sub-dir-1/file-2.txt
  /// /root/sub-file-1.txt
  /// /root/sub-file-2.txt
  ///
  /// Path root = Paths.get("root");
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
  ///          [FileSystem#getPathMatcher(String)].
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given syntaxAndPattern is `null`.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is not a directory.
  /// @throws AssertionError if actual contains a file matching the given path matcher.
  /// @see FileSystem#getPathMatcher(String)
  /// @since 3.13.0
  public SELF isDirectoryNotContaining(String syntaxAndPattern) {
    paths.assertIsDirectoryNotContaining(info, actual, syntaxAndPattern);
    return myself;
  }

  /// Verify that the actual `Path` is an empty directory.
  ///
  /// Note that the actual [Path] must exist and be a directory.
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
  /// Path root = Paths.get("root");
  ///
  /// // The following assertion succeeds:
  /// assertThat(root.resolve("sub-dir-2")).isEmptyDirectory();
  ///
  /// // The following assertions fail:
  /// assertThat(root).isEmptyDirectory();
  /// assertThat(root.resolve("sub-dir-1")).isEmptyDirectory();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is not a directory.
  /// @throws AssertionError if actual is not empty.
  /// @since 3.13.0
  public SELF isEmptyDirectory() {
    paths.assertIsEmptyDirectory(info, actual);
    return myself;
  }

  /// Verify that the actual `Path` is a non empty directory.
  ///
  /// Note that the actual [Path] must exist and be a directory.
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
  /// Path root = Paths.get("root");
  ///
  /// // The following assertions succeed:
  /// assertThat(root).isNotEmptyDirectory();
  /// assertThat(root.resolve("sub-dir-1")).isNotEmptyDirectory();
  ///
  /// // The following assertion fails:
  /// assertThat(root.resolve("sub-dir-2")).isNotEmptyDirectory();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is not a directory.
  /// @throws AssertionError if actual is empty.
  /// @since 3.13.0
  public SELF isNotEmptyDirectory() {
    paths.assertIsNotEmptyDirectory(info, actual);
    return myself;
  }

  /// Verify that the actual `Path` is an empty regular file.
  ///
  /// Note that the actual [Path] must exist and be a regular file.
  ///
  /// Given the following path structure:
  /// ```java
  /// /root/sub-dir-1/file-1.txt (no content)
  /// /root/sub-dir-1/file-2.txt (content)
  ///
  /// Path withoutContent = Paths.get("/root/sub-dir-1/file-1.txt");
  /// Path withContent = Paths.get("/root/sub-dir-1/file-2.txt");
  ///
  /// // The following assertion succeeds:
  /// assertThat(withoutContent).isEmptyFile();
  ///
  /// // The following assertion fails:
  /// assertThat(withContent).isEmptyFile();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is not empty.
  /// @since 3.19.0
  public SELF isEmptyFile() {
    paths.assertIsEmptyFile(info, actual);
    return myself;
  }

  /// Verify that the actual `Path` is a non-empty regular file.
  ///
  /// Note that the actual [Path] must exist and be a regular file.
  ///
  /// Given the following path structure:
  /// ```java
  /// /root/sub-dir-1/file-1.txt (no content)
  /// /root/sub-dir-1/file-2.txt (content)
  ///
  /// Path withoutContent = Paths.get("/root/sub-dir-1/file-1.txt");
  /// Path withContent = Paths.get("/root/sub-dir-1/file-2.txt");
  ///
  /// // The following assertion succeeds:
  /// assertThat(withContent).isNotEmptyFile();
  ///
  /// // The following assertion fails:
  /// assertThat(withoutContent).isNotEmptyFile();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if actual is `null`.
  /// @throws AssertionError if actual does not exist.
  /// @throws AssertionError if actual is empty.
  /// @since 3.19.0
  public SELF isNotEmptyFile() {
    paths.assertIsNotEmptyFile(info, actual);
    return myself;
  }

  /// Returns `ByteArray` assertions on the content of the actual `Path` read.
  ///
  /// Example:
  /// ```java
  /// Path xFile = Files.write(Paths.get("xfile.txt"), "The Truth Is Out There".getBytes());
  ///
  /// // assertion succeeds
  /// assertThat(xFile).binaryContent().isEqualTo("The Truth Is Out There".getBytes());
  ///
  /// // assertion fails:
  /// assertThat(xFile).binaryContent().isEqualTo("Elsewhere".getBytes());
  /// ```
  ///
  /// @return a [AbstractByteArrayAssert] object with the binary content of the path.
  /// @throws AssertionError if the actual `Path` is not readable as per [Files#isReadable(Path)].
  /// @throws UncheckedIOException when failing to read the actual `Path`.
  public AbstractByteArrayAssert<?> binaryContent() {
    paths.assertIsReadable(info, actual);
    return new ByteArrayAssert(readPath()).withAssertionState(myself);
  }

  /// Returns String assertions on the content of the actual `Path` read with the
  /// [default charset][Charset#defaultCharset()].
  ///
  /// Example:
  /// ```java
  /// Path xFile = Files.write(Paths.get("xfile.txt"), "The Truth Is Out There".getBytes());
  ///
  /// // assertion succeeds (default charset is used to read xFile content):
  /// assertThat(xFile).content().startsWith("The Truth Is ");
  ///
  /// // assertion fails:
  /// assertThat(xFile).content().contains("Elsewhere");
  /// ```
  ///
  /// @return a StringAssert object with the content of the actual `Path` read with the default [Charset].
  /// @throws AssertionError if the actual `Path` is not readable as per [Files#isReadable(Path)].
  /// @throws UncheckedIOException when failing to read the actual `Path`.
  /// @since 3.21.0
  public AbstractStringAssert<?> content() {
    // does not call content(Charset.defaultCharset()) to avoid double proxying in soft assertions.
    return internalContent(Charset.defaultCharset());
  }

  /// Returns String assertions on the content of the actual `Path` read with the given [Charset].
  ///
  /// Example:
  /// ```java
  /// Path utf8Path = Files.write(Paths.get("utf8.txt"), "é à".getBytes());
  ///
  /// // assertion succeeds:
  /// assertThat(utf8Path).content(StandardCharsets.UTF_8).endsWith("é à");
  ///
  /// // assertion fails:
  /// assertThat(utf8Path).content(StandardCharsets.UTF_8).contains("e");
  /// ```
  ///
  /// @param charset the [Charset] to use to read the actual [Path].
  /// @return a [StringAssert] object with the content of the actual `Path` read with the default [Charset].
  /// @throws AssertionError if the actual `Path` is not readable as per [Files#isReadable(Path)].
  /// @throws UncheckedIOException when failing to read the actual `Path`.
  /// @since 3.21.0
  public AbstractStringAssert<?> content(Charset charset) {
    return internalContent(charset);
  }

  // this method was introduced to avoid double proxying in soft assertions for content()
  private AbstractStringAssert<?> internalContent(Charset charset) {
    paths.assertIsReadable(info, actual);
    String pathContent = readPath(charset);
    return new StringAssert(pathContent).withAssertionState(myself);
  }

  /// Returns an `Assert` object that allows performing assertions on the size of the [Path] under test.
  ///
  /// Once this method is called, the object under test is no longer the [Path] but its size;
  /// to perform further assertions on the [Path], call [AbstractPathSizeAssert#returnToPath()].
  ///
  /// Example:
  /// ```java
  /// Path path = Files.write(Files.createTempFile("tmp", "bin"), new byte[] { 1, 1 });
  ///
  /// // assertions succeed
  /// assertThat(path).size().isGreaterThan(1L).isLessThan(5L)
  ///                 .returnToPath().hasBinaryContent(new byte[] { 1, 1 });
  ///
  /// // assertion fails
  /// assertThat(path).size().isBetween(5L, 10L);
  /// ```
  ///
  /// @return AbstractPathSizeAssert built with the `Path`'s size.
  /// @throws NullPointerException if the given `Path` is `null`.
  /// @throws UncheckedIOException when failing to read the size of the actual `Path`.
  /// @since 3.28.0
  @SuppressWarnings({ "rawtypes", "unchecked" })
  @CheckReturnValue
  public AbstractPathSizeAssert<SELF> size() {
    requireNonNull(actual, "Can not perform assertions on the size of a null path.");
    PathSizeAssert result = new PathSizeAssert(this);
    result.withAssertionState(myself);
    if (!result.info.hasDescription()) {
      result.info.description("check size of path: %s", actual);
    }
    return result;
  }

  private byte[] readPath() {
    try {
      return readAllBytes(actual);
    } catch (IOException e) {
      throw new UncheckedIOException(format("Failed to read %s binary content", actual), e);
    }
  }

  private String readPath(Charset charset) {
    try {
      return new String(readAllBytes(actual), charset);
    } catch (IOException e) {
      throw new UncheckedIOException(format("Failed to read %s content with %s charset", actual, charset), e);
    }
  }

  /// Verifies that the actual `Path` has given extension.
  ///
  /// Example:
  /// ```java
  /// Path path = Paths.get("file.java");
  ///
  /// // assertion succeeds
  /// assertThat(path).hasExtension("java");
  ///
  /// // assertion fails
  /// assertThat(path).hasExtension("png");
  /// ```
  ///
  /// @param expectedExtension the expected extension, without the `'.'`.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the expected extension is `null`.
  /// @throws AssertionError if the actual `Path` is `null`.
  /// @throws AssertionError if the actual `Path` is not a regular file.
  /// @throws AssertionError if the actual `Path` does not have the expected extension.
  /// @since 3.21.0
  public SELF hasExtension(String expectedExtension) {
    paths.assertHasExtension(info, actual, expectedExtension);
    return myself;
  }

  /// Verifies that the actual `Path` has no extension.
  ///
  /// Example:
  /// ```java
  /// // assertions succeed
  /// assertThat(Paths.get("file")).hasNoExtension();
  /// assertThat(Paths.get("file.")).hasNoExtension();
  ///
  /// // assertion fails
  /// assertThat(Paths.get("file.txt")).hasNoExtension();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual `Path` is `null`.
  /// @throws AssertionError if the actual `Path` is not a regular file.
  /// @throws AssertionError if the actual `Path` does have an extension.
  public SELF hasNoExtension() {
    paths.assertHasNoExtension(info, actual);
    return myself;
  }

}
