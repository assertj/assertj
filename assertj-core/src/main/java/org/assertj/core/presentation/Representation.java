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
package org.assertj.core.presentation;

import java.util.ServiceLoader;

/// Controls the formatting (String representation) of types in assertion error messages.
///
/// There are several ways to replace the [StandardRepresentation] as the default [Representation]:
///
/// - call [org.assertj.core.api.Assertions#useRepresentation(Representation)], from this point all assertions will use the given
///   representation.
/// - use a [org.assertj.core.configuration.Configuration] overriding the default representation specified with
///   [org.assertj.core.configuration.Configuration#representation()].
/// - register a representation as a service discovered at program startup.
///
/// The advantage of registering a representation (or a configuration overriding the default representation) is that you don't need
/// to do anything in your tests,
/// the java runtime will discover it and AssertJ will use it but it requires a bit more work than a simple call to
/// [org.assertj.core.api.Assertions#useRepresentation(Representation)].
///
/// Note that a [org.assertj.core.configuration.Configuration] overriding the default representation takes
/// precedence over any registered representation.
///
/// To register a [Representation], you need to do several things:
///
/// - create a file named `org.assertj.core.presentation.Representation` file in META-INF/services directory
/// - put the fully qualified class name of your [Representation] in it
/// - make sure `META-INF/services/org.assertj.core.presentation.Representation` is in the runtime classpath, usually putting it in
///   `src/test/resources` is enough
///
/// The [assertj-examples](https://github.com/assertj/assertj-examples/tree/main/assertions-examples) project provides a working
/// example of registering a custom representation.
///
/// Registering a representation has been introduced in AssertJ 2.9.0/3.9.0.
///
/// Since 3.22.0, AssertJ can load multiple representations from the classpath. The idea is that different domain-specific
/// libraries can independently register representations for their respective domain. AssertJ aggregates them in a
/// [CompositeRepresentation] which loops over the different representations and uses the first non-null representation value
/// of the variable to display. If multiple representations overlap, the highest priority one wins (see [#getPriority()]).
/// The [StandardRepresentation] is the fallback option when all the registered representations returned a null representation of
/// the value to display (meaning they did not know how to represent the value).
///
/// @author Mariusz Smykula
public interface Representation {

  /** Default representation priority. */
  int DEFAULT_PRIORITY = 1;

  /**
   * Returns the {@code String} representation of the given object. It may or may not be the object's own implementation of
   * {@code toString}.
   *
   * @param object the object to represent.
   * @return the {@code toString} representation of the given object.
   */
  String toStringOf(Object object);

  /**
   * Override this method to return a {@code String} representation of the given object that is unambiguous so that it can
   * be differentiated from other objects with the same {@link #toStringOf(Object)} representation.
   * <p>
   * The default implementation calls {@link #toStringOf(Object)} but the {@link StandardRepresentation} adds
   * the object hexadecimal identity hash code.
   *
   * @param object          the object to represent.
   * @param withPackageName if the object's representation includes the package name or not
   * @return the unambiguous {@code toString} representation of the given object.
   */
  default String unambiguousToStringOf(Object object, boolean withPackageName) {
    return toStringOf(object);
  }

  /**
   * Override this method to return a {@code String} representation of the given object that is unambiguous so that it can
   * be differentiated from other objects with the same {@link #toStringOf(Object)} representation.
   * <p>
   * The default implementation calls {@link #toStringOf(Object)} but the {@link StandardRepresentation} adds
   * the object hexadecimal identity hash code (but without the package).
   *
   * @param object the object to represent.
   * @return the unambiguous {@code toString} representation of the given object.
   */
  default String unambiguousToStringOf(Object object) {
    return unambiguousToStringOf(object, false);
  }

  /**
   * In case multiple representations are loaded through {@link ServiceLoader} and they can represent the same types the one with the highest priority is selected.
   * If representations have the same priority, there is no guarantee which one is selected (but one will).
   * <p>
   * The {@link StandardRepresentation} is the fallback option when all the registered representations returned a null representation of the value to display (meaning they did not know how to represent the value).
   * <p>
   * The default priority is 1.
   *
   * @return the representation priority.
   */
  default int getPriority() {
    return DEFAULT_PRIORITY;
  }

}
