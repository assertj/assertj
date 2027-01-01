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

import java.util.function.Supplier;

import org.assertj.core.description.Description;
import org.assertj.core.description.LazyTextDescription;
import org.assertj.core.description.TextDescription;

/// An object that has a description.
///
/// @author Alex Ruiz
/// @author Yvonne Wang
/// @author Mikhail Mazursky
/// @param <SELF> the "self" type of this assertion class.
public interface Descriptable<SELF> {

  /// Sets the description of the assertion that is going to be called after.
  ///
  /// You must set it **before** calling the assertion otherwise it is ignored as the failing assertion breaks
  /// the chained call by throwing an AssertionError.
  ///
  /// The description follows [String#format(String, Object...)] syntax.
  ///
  /// Example :
  /// ```java
  /// try {
  ///   // set an incorrect age to Mr Frodo which is really 33 years old.
  ///   frodo.setAge(50);
  ///   // specify a test description (call as() before the assertion !), it supports String format syntax.
  ///   assertThat(frodo.getAge()).as("check %s's age", frodo.getName()).isEqualTo(33);
  /// } catch (AssertionError e) {
  ///   assertThat(e).hasMessage("[check Frodo's age]\n
  ///                             expected: 33\n
  ///                              but was: 50");
  /// }
  /// ```
  ///
  /// @param description the new description to set.
  /// @param args optional parameter if description is a format String.
  /// @return `this` object.
  /// @throws NullPointerException if the description is `null`.
  /// @see #describedAs(String, Object...)
  default SELF as(String description, Object... args) {
    return describedAs(description, args);
  }

  /// Lazily specifies the description of the assertion that is going to be called, the given description is **not**
  /// evaluated if the assertion succeeds.
  ///
  /// The description must be set **before** calling the assertion otherwise it is ignored as the failing assertion
  /// breaks the chained call by throwing an AssertionError.
  ///
  /// Example :
  /// ```java
  /// // set an incorrect age to Mr Frodo which we all know is 33 years old.
  /// frodo.setAge(50);
  ///
  /// // the lazy test description is not evaluated as the assertion succeeds
  /// assertThat(frodo.getAge()).as(() -> "check Frodo's age").isEqualTo(50);
  ///
  /// try
  /// {
  ///   // the lazy test description is evaluated as the assertion fails
  ///   assertThat(frodo.getAge()).as(() -> "check Frodo's age").isEqualTo(33);
  /// }
  /// catch (AssertionError e)
  /// {
  ///   assertThat(e).hasMessage("[check Frodo's age]\n
  ///                             expected: 33\n
  ///                              but was: 50");
  /// }
  /// ```
  ///
  /// @param descriptionSupplier the description [Supplier].
  /// @return `this` object.
  /// @throws IllegalStateException if the descriptionSupplier is `null` when evaluated.
  default SELF as(final Supplier<String> descriptionSupplier) {
    return describedAs(descriptionSupplier);
  }

  /// Sets the description of the assertion that is going to be called after.
  ///
  /// You must set it **before** calling the assertion otherwise it is ignored as the failing assertion breaks
  /// the chained call by throwing an AssertionError.
  ///
  /// This overloaded version of "describedAs" offers more flexibility than the one taking a `String` by allowing
  /// users to pass their own implementation of a description. For example, a description that creates its value lazily,
  /// only when an assertion failure occurs.
  ///
  /// @param description the new description to set.
  /// @return `this` object.
  /// @throws NullPointerException if the description is `null`.
  /// @see #describedAs(Description)
  default SELF as(Description description) {
    return describedAs(description);
  }

  /**
   * Sets the description of the assertion that is going to be called after.
   * <p>
   * You must set it <b>before</b> calling the assertion otherwise it is ignored as the failing assertion breaks
   * the chained call by throwing an AssertionError.
   * <p>
   * Alias for <code>{@link #as(String, Object...)}</code> since "as" is a keyword in <a
   * href="https://groovy-lang.org/" target="_blank">Groovy</a>.
   *
   * @param description the new description to set.
   * @param args optional parameter if description is a format String.
   * @return {@code this} object.
   * @throws NullPointerException if the description is {@code null}.
   */
  default SELF describedAs(String description, Object... args) {
    return describedAs(new TextDescription(description, args));
  }

  /// Lazily specifies the description of the assertion that is going to be called, the given description is **not**
  /// evaluated if the assertion succeeds.
  ///
  /// The description must be set **before** calling the assertion otherwise it is ignored as the failing assertion
  /// breaks the chained call by throwing an AssertionError.
  ///
  /// Example :
  /// ```java
  /// // set an incorrect age to Mr Frodo which we all know is 33 years old.
  /// frodo.setAge(50);
  ///
  /// // the lazy test description is not evaluated as the assertion succeeds
  /// assertThat(frodo.getAge()).as(() -> "check Frodo's age").isEqualTo(50);
  ///
  /// try
  /// {
  ///   // the lazy test description is evaluated as the assertion fails
  ///   assertThat(frodo.getAge()).as(() -> "check Frodo's age").isEqualTo(33);
  /// }
  /// catch (AssertionError e)
  /// {
  ///   assertThat(e).hasMessage("[check Frodo's age]\n
  ///                             expected: 33\n
  ///                              but was: 50");
  /// }
  /// ```
  ///
  /// @param descriptionSupplier the description [Supplier].
  /// @return `this` object.
  /// @throws IllegalStateException if the descriptionSupplier is `null` when evaluated.
  default SELF describedAs(final Supplier<String> descriptionSupplier) {
    return describedAs(new LazyTextDescription(descriptionSupplier));
  }

  /// Sets the description of the assertion that is going to be called after.
  ///
  /// You must set it **before** calling the assertion otherwise it is ignored as the failing assertion breaks
  /// the chained call by throwing an AssertionError.
  ///
  /// This overloaded version of "describedAs" offers more flexibility than the one taking a `String` by allowing
  /// users to pass their own implementation of a description. For example, a description that creates its value lazily,
  /// only when an assertion failure occurs.
  ///
  /// @param description the new description to set.
  /// @return `this` object.
  /// @throws NullPointerException if the description is `null`.
  SELF describedAs(Description description);
}
