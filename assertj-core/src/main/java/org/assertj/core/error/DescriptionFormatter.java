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

import static org.assertj.core.util.Strings.isNullOrEmpty;

import org.assertj.core.description.Description;
import org.assertj.core.util.VisibleForTesting;

/// Formats the [Description]s to be included in assertion errors.
///
/// @author Alex Ruiz
public class DescriptionFormatter {

  private static final DescriptionFormatter INSTANCE = new DescriptionFormatter();

  /// Returns the singleton instance of this class.
  ///
  /// @return the singleton instance of this class.
  public static DescriptionFormatter instance() {
    return INSTANCE;
  }

  @VisibleForTesting
  DescriptionFormatter() {}

  /// Formats the given [Description] by surrounding its text value with square brackets and adding a space at
  /// the end.
  ///
  /// @param d the description to format. It can be `null`.
  /// @return the formatted description, or an empty `String` if the `Description` is `null`.
  public String format(Description d) {
    String s = (d != null) ? d.value() : null;
    if (isNullOrEmpty(s)) return "";
    return String.format("[%s] ", s);
  }

}
