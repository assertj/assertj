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
package org.assertj.tests.core.api;

import static org.mockito.Answers.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;

import org.assertj.core.api.WithAssertions;
import org.assertj.core.configuration.Configuration;
import org.assertj.core.configuration.ConfigurationProvider;
import org.junit.jupiter.api.AfterEach;

public class EntryPointAssertionsBaseTest {

  protected static final WithAssertions withAssertions = mock(WithAssertions.class, CALLS_REAL_METHODS);

  // TODO delete once moved to `assertj-core-tests`
  @AfterEach
  void afterEach() {
    resetGlobalConfiguration();
  }

  private static void resetGlobalConfiguration() {
    Configuration configuration = ConfigurationProvider.CONFIGURATION_PROVIDER.configuration();
    configuration.setDefaults();
    configuration.apply();
  }

}
