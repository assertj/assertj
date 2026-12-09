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

import static org.assertj.core.configuration.ConfigurationProvider.CONFIGURATION_PROVIDER;

import java.util.Comparator;
import java.util.Date;

import org.assertj.core.api.comparisonstrategy.ComparatorBasedComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.configuration.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

/**
 * Abstract base of all DateAssert tests.
 * 
 * @author Joel Costigliola
 */
public abstract class DateAssertBaseTest {

  protected DateAssert assertions;

  @BeforeEach
  protected void setUp() {
    assertions = new DateAssert(new Date());
  }

  // TODO delete once moved to `assertj-core-tests`
  @AfterEach
  void tearDown() {
    Configuration configuration = CONFIGURATION_PROVIDER.configuration();
    configuration.setDefaults();
    configuration.apply();
  }

  protected Date parse(String dateAsString) {
    return assertions.parse(dateAsString);
  }

  protected AssertionInfo getInfo(DateAssert someAssertions) {
    return someAssertions.info;
  }

  protected Date getActual(DateAssert someAssertions) {
    return someAssertions.actual;
  }

  protected ComparisonStrategy getComparisonStrategy(DateAssert someAssertions) {
    return someAssertions.comparisonStrategy;
  }

  protected Comparator<?> getComparator(DateAssert someAssertions) {
    return someAssertions.comparisonStrategy instanceof ComparatorBasedComparisonStrategy strategy ? strategy.getComparator()
        : null;
  }

}
