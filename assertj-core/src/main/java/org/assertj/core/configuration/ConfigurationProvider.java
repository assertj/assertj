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
package org.assertj.core.configuration;

import static org.assertj.core.configuration.Configuration.DEFAULT_CONFIGURATION;

import java.util.List;

import org.assertj.core.presentation.CompositeRepresentation;
import org.assertj.core.presentation.Representation;

/// Provider for all the configuration settings / parameters within AssertJ.
///
/// All the configuration possibilities are registered via an SPI.
///
/// @author Filip Hrisafov
/// @since 2.9.0 / 3.9.0
public final class ConfigurationProvider {

  /// Shared configuration provider instance.
  public static final ConfigurationProvider CONFIGURATION_PROVIDER = new ConfigurationProvider();
  private final Configuration configuration;
  private final CompositeRepresentation compositeRepresentation;

  private ConfigurationProvider() {
    configuration = Services.get(Configuration.class, DEFAULT_CONFIGURATION);
    if (configuration != DEFAULT_CONFIGURATION) {
      configuration.applyAndDisplay();
    }
    List<Representation> representations = Services.getAll(Representation.class);
    compositeRepresentation = new CompositeRepresentation(representations);
    if (!configuration.hasCustomRepresentation()) {
      // registered representations are only used if the configuration representation
      if (representations.size() == 1) {
        System.out.println("AssertJ has found one registered representation: %s, AssertJ will use it first and then fall back to standard representation if it returned a null representation of the value to display.".formatted(
                                                                                                                                                                                                                                  representations.get(0)));
      } else if (representations.size() > 1) {
        System.out.println("AssertJ has found %s registered representations, AssertJ will use them first and then fall back to standard representation if they returned a null representation of the value to display, the order (by highest priority first) of use will be: %s".formatted(
                                                                                                                                                                                                                                                                                           representations.size(),
                                                                                                                                                                                                                                                                                           compositeRepresentation.getAllRepresentationsOrderedByPriority()));
      }
    } else if (!representations.isEmpty()) {
      System.out.println("AssertJ has found these representations %s in the classpath but they won't be used as the loaded configuration has specified a custom representation which takes precedence over representations loaded with the java ServiceLoader: %s".formatted(
                                                                                                                                                                                                                                                                             representations,
                                                                                                                                                                                                                                                                             representation()));
    }
  }

  /// Returns the [Representation] that AssertJ will use, which is taken first from:
  ///
  /// - the representation returned by a custom [Configuration] through [Configuration#representation()] but only if it
  ///   is different from the [org.assertj.core.presentation.StandardRepresentation]
  /// - the [Representation] with highest priority loaded from the classpath by the [java.util.ServiceLoader]
  ///
  /// If no custom representation was registered or overridden in a specific [Configuration], the
  /// [org.assertj.core.presentation.StandardRepresentation] is used.
  ///
  /// @return the default [Representation] that needs to be used within AssertJ
  /// @since 2.9.0 / 3.9.0
  /// @since 3.22.0 support for registered multiple [Representation]s with priority.
  public Representation representation() {
    return configuration.hasCustomRepresentation() ? configuration.representation() : compositeRepresentation;
  }

  /// Returns the configuration used in for all tests.
  ///
  /// @return the configuration applied for all tests.
  /// @since 3.13.0
  public Configuration configuration() {
    return configuration;
  }

  /// Triggers loading any registered [Configuration].
  ///
  /// This method should be called before any user configuration changes to make sure these are not overridden by a
  /// registered [Configuration] later on.
  public static void loadRegisteredConfiguration() {
    // does nothing but results in loading any registered Configuration as CONFIGURATION_PROVIDER is initialized
  }
}
