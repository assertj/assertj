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

import static java.util.Calendar.DECEMBER;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Date;
import java.util.GregorianCalendar;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.apache.commons.lang3.tuple.Pair;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.BDDAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("EntryPoint assertions useDefaultDateFormatsOnly method")
class EntryPointAssertions_useDefaultDateFormatsOnly_Test extends EntryPointAssertionsBaseTest {

  // "yyyyddMM" is not one of the default date formats
  private static final String CHRISTMAS_2002_AS_YYYYDDMM = "20022512";
  private static final Date CHRISTMAS_2002 = new GregorianCalendar(2002, DECEMBER, 25).getTime();

  @ParameterizedTest
  @MethodSource("useDefaultDateFormatsOnlyFunctions")
  void should_set_default_DefaultDateFormatsOnly(Pair<Consumer<String>, Runnable> params) {
    // GIVEN
    params.getLeft().accept("yyyyddMM");
    then(CHRISTMAS_2002).isEqualTo(CHRISTMAS_2002_AS_YYYYDDMM);
    // WHEN
    params.getRight().run();
    // THEN
    var assertionError = expectAssertionError(() -> then(CHRISTMAS_2002).isEqualTo(CHRISTMAS_2002_AS_YYYYDDMM));
    then(assertionError).hasMessageStartingWith("Failed to parse " + CHRISTMAS_2002_AS_YYYYDDMM);
  }

  private static Stream<Pair<Consumer<String>, Runnable>> useDefaultDateFormatsOnlyFunctions() {
    return Stream.of(Pair.of(Assertions::registerCustomDateFormat, () -> Assertions.useDefaultDateFormatsOnly()),
                     Pair.of(BDDAssertions::registerCustomDateFormat, () -> BDDAssertions.useDefaultDateFormatsOnly()),
                     Pair.of(withAssertions::registerCustomDateFormat, () -> withAssertions.useDefaultDateFormatsOnly()));
  }
}
