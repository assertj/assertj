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
package org.assertj.tests.core.error;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveNoParent.shouldHaveNoParent;

import java.io.File;
import java.nio.file.Path;

import org.assertj.core.error.ShouldHaveNoParent;
import org.assertj.core.presentation.Representation;
import org.assertj.core.presentation.StandardRepresentation;
import org.assertj.tests.core.testkit.TestDescription;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ShouldHaveNoParent#shouldHaveNoParent(File)} and {@link ShouldHaveNoParent#shouldHaveNoParent(Path)}
 *
 * @author Jean-Christophe Gay
 * @author Francis Galiegue
 */
class ShouldHaveNoParent_create_Test {

  private TestDescription description;
  private Representation representation;

  @BeforeEach
  void setup() {
    description = new TestDescription("Test");
    representation = new StandardRepresentation();
  }

  @Test
  void should_create_error_message_when_file_has_a_parent() {
    // GIVEN
    final File parent = new File("unexpected.parent");
    final File file = new File(parent, "file");
    // WHEN
    String actualMessage = shouldHaveNoParent(file).create(description, representation);
    // THEN
    then(actualMessage).isEqualTo("[Test] %nExpecting file (or directory):%n  %s%nnot to have a parent, but parent was:%n  %s".formatted(file.getAbsolutePath(),
                                                                                                                                         parent.getAbsolutePath()));
  }

  @Test
  void should_create_error_message_when_path_has_a_parent() {
    // GIVEN
    final Path parent = Path.of("unexpected.parent");
    final Path path = parent.resolve("file");
    // WHEN
    String actualMessage = shouldHaveNoParent(path).create(description, representation);
    // THEN
    then(actualMessage).isEqualTo("[Test] %nExpected actual path:%n  %s%n not to have a parent, but parent was:%n  %s".formatted(path,
                                                                                                                                 parent));
  }
}
