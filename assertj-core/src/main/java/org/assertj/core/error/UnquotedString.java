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
package org.assertj.core.error;

import static java.util.Objects.requireNonNull;

/// Text to include as is in an error message, without the quotes added to regular strings.
///
/// [org.assertj.core.presentation.StandardRepresentation] recognizes this type by its name, rename it with care.
///
/// @param string the text to include
record UnquotedString(String string) implements CharSequence {

  UnquotedString {
    requireNonNull(string, "string is mandatory");
  }

  @Override
  public int length() {
    return string.length();
  }

  @Override
  public char charAt(int index) {
    return string.charAt(index);
  }

  @Override
  public CharSequence subSequence(int start, int end) {
    return string.subSequence(start, end);
  }

  @Override
  public String toString() {
    return string;
  }

}
