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

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldExist.shouldExist;
import static org.assertj.tests.core.testkit.ClasspathResources.resourcePath;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.nio.file.Path;

import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.AbstractStringAssert;
import org.assertj.core.api.PathAssert;
import org.assertj.tests.core.testkit.NavigationMethodWithComparatorBaseTest;
import org.junit.jupiter.api.Test;

class PathAssert_content_with_charset_Test implements NavigationMethodWithComparatorBaseTest<PathAssert> {

  @Test
  void should_return_StringAssert_on_path_content() {
    // GIVEN
    Path file = resourcePath("utf8.txt");
    // WHEN
    AbstractStringAssert<?> stringAssert = assertThat(file).content(UTF_8);
    // THEN
    stringAssert.contains("é à");
  }

  @Test
  void should_fail_if_actual_does_not_exist() {
    // GIVEN
    Path actual = Path.of("does-not-exist");
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).content(UTF_8));
    // THEN
    then(assertionError).hasMessage(shouldExist(actual).create());
  }

  @Override
  public PathAssert getAssertion() {
    return new PathAssert(resourcePath("utf8.txt"));
  }

  @Override
  public AbstractAssert<?, ?> invoke_navigation_method(PathAssert assertion) {
    return assertion.content(UTF_8);
  }

}
