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

/// A marker interface that can be used to wrap your assertion within assertThat method for better readability.
///
/// Consider the following MyButton and MyButtonAssert classes:
/// ```java
/// public class MyButton extends JButton {
///
///   private boolean blinking;
///
///   public boolean isBlinking() {
///     return this.blinking;
///   }
///
///   public void setBlinking(boolean blink) {
///     this.blinking = blink;
///   }
///
/// }
///
/// private static class MyButtonAssert implements AssertDelegateTarget {
///
///   private MyButton button;
/// 
///   MyButtonAssert(MyButton button) {
///     this.button = button;
///   }
///
///   void isBlinking() {
///     // standard assertion from core Assertions.assertThat
///     assertThat(button.isBlinking()).isTrue();
///   }
///
///   void isNotBlinking() {
///     // standard assertion from core Assertions.assertThat
///     assertThat(button.isBlinking()).isFalse();
///   }
/// }
/// ```
///
/// As MyButtonAssert implements AssertDelegateTarget, you can use `assertThat(buttonAssert).isBlinking();`
/// instead of `buttonAssert.isBlinking();` to have easier to read assertions.
///
/// ```java annotated
/// @Test
/// public void AssertDelegateTarget_example() {
///
///   MyButton button = new MyButton();
///   MyButtonAssert buttonAssert = new MyButtonAssert(button);
///
///   // you can encapsulate MyButtonAssert assertions methods within assertThat
///   assertThat(buttonAssert).isNotBlinking(); // same as : buttonAssert.isNotBlinking();
///
///   button.setBlinking(true);
///
///   assertThat(buttonAssert).isBlinking(); // same as : buttonAssert.isBlinking();
/// }
/// ```
///
/// @author Christian Rösch
public interface AssertDelegateTarget {
}
