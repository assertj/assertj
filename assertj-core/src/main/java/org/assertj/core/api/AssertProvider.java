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

/// Provides a [Assert] for the current object.
///
/// Used to map an object to its Assert without having to create a new "Assertions" class.
///
/// Usage:
/// ```java
/// public class Button implements AssertProvider<ButtonAssert> {
///   public ButtonAssert assertThat() {
///     return new ButtonAssert(this);
///   }
/// }
///
/// public class ButtonAssert extends Assert<ButtonAssert, Button> {
///   public ButtonAssert containsText(String text) {
///     ...
///   }
/// }
///
/// void testMethod() {
///   Button button = ...;
///
///   // First option
///   Assertions.assertThat(button).containsText("Test");
///
///   // Second option
///   button.assertThat().containsText("Test");
/// }
/// ```
///
/// @author Tobias Liefke
/// @param <A> the type of the assert (not typed - to allow any kind of assert)
public interface AssertProvider<A> {

  /// Returns the associated [Assert] for this object.
  ///
  /// @return the assert object for use in conjunction with [Assertions#assertThat(AssertProvider)]
  A assertThat();

}
