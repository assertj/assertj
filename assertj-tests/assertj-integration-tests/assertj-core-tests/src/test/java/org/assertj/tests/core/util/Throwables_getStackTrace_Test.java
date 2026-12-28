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
package org.assertj.tests.core.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;

import java.io.PrintWriter;

import org.assertj.core.util.Throwables;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Throwables#getStackTrace(Throwable)}.
 * 
 * @author Daniel Zlotin
 */
class Throwables_getStackTrace_Test {

  @Test
  void calls_printStackTrace_with_temp_PrintWriter() {
    // GIVEN
    Throwable throwable = new Throwable() {
      @Override
      public void printStackTrace(PrintWriter writer) {
        writer.print("printed stack trace");
      }
    };
    // WHEN
    String stackTrace = Throwables.getStackTrace(throwable);
    // THEN
    then(stackTrace).isEqualTo("printed stack trace");
  }

  @Test
  void should_return_stacktrace_as_String() {
    final Throwable throwable = new Throwable("some message");
    assertThat(Throwables.getStackTrace(throwable)).isInstanceOf(String.class)
                                                   .contains("java.lang.Throwable: some message")
                                                   .containsPattern("\tat .*\\(Throwables_getStackTrace_Test.java:\\d");
  }

}
