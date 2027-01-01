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

/// Callback invoked after a soft assertion error is collected.
@FunctionalInterface
public interface AfterAssertionErrorCollected {

  /// This method is called **after** each [AssertionError] is collected by soft assertions
  /// (you can't prevent the error to be collected).
  ///
  /// [SoftAssertionsProvider] provides a do-nothing implementation which you can override in your own
  /// custom soft assertions class.
  /// Note that your custom soft assertions class must extend [AbstractSoftAssertions] as this is where the actual soft
  /// assertion errors collection is implemented.
  ///
  /// If you just use the standard soft assertions classes provided by AssertJ, you can register your callback with
  /// [setAfterAssertionErrorCollected(AfterAssertionErrorCollected)][AbstractSoftAssertions#setAfterAssertionErrorCollected(AfterAssertionErrorCollected)]
  /// or
  /// [addAfterAssertionErrorCollected(AfterAssertionErrorCollected)][AbstractSoftAssertions#addAfterAssertionErrorCollected(AfterAssertionErrorCollected)]
  /// if you have many.
  ///
  /// Example with custom soft assertions:
  /// ```java annotated
  /// class TolkienSoftAssertions extends SoftAssertions {
  ///
  ///   public TolkienHeroesAssert assertThat(TolkienHero actual) {
  ///     return proxy(TolkienHeroesAssert.class, TolkienHero.class, actual);
  ///   }
  ///
  ///   @Override
  ///   public void onAssertionErrorCollected(AssertionError assertionError) {
  ///     System.out.println(assertionError);
  ///   }
  /// }
  ///
  /// TolkienSoftAssertions softly = new TolkienSoftAssertions();
  ///
  /// TolkienCharacter frodo = TolkienCharacter.of("Frodo", 33, HOBBIT);
  ///
  /// // the AssertionError corresponding to this failing assertion is printed to the console.
  /// softly.assertThat(frodo).hasName("Bilbo");
  /// ```
  ///
  /// Example with standard soft assertions:
  /// ```java
  /// SoftAssertions softly = new SoftAssertions();
  ///
  /// // register our callback
  /// softly.addAfterAssertionErrorCollected(error -> System.out.println(error));
  ///
  /// // the AssertionError corresponding to this failing assertion is printed to the console.
  /// softly.assertThat("The Beatles").isEqualTo("The Rolling Stones");
  /// ```
  ///
  /// @param assertionError the collected [AssertionError].
  void onAssertionErrorCollected(AssertionError assertionError);

}
