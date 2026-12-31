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

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.assertj.core.api.AbstractDateAssert;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.BDDAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("EntryPoint assertions registerCustomDateFormat method")
class EntryPointAssertions_registerDateFormat_Test extends EntryPointAssertionsBaseTest {

  // "yyyyddMM" is not one of the default date formats
  private static final String CHRISTMAS_2002_AS_YYYYDDMM = "20022512";
  private static final Date CHRISTMAS_2002 = new GregorianCalendar(2002, DECEMBER, 25).getTime();

  @BeforeEach
  void beforeEachTest() {
    // reset to the default value to avoid side effects on the other tests
    AbstractDateAssert.useDefaultDateFormatsOnly();
  }

  @ParameterizedTest
  @MethodSource("registerCustomDateFormatFunctions")
  void should_register_DateFormat(Consumer<DateFormat> registerCustomDateFormatFunction) {
    // GIVEN
    DateFormat dateFormat = new SimpleDateFormat("yyyyddMM");
    // WHEN
    registerCustomDateFormatFunction.accept(dateFormat);
    // THEN
    then(CHRISTMAS_2002).isEqualTo(CHRISTMAS_2002_AS_YYYYDDMM);
  }

  private static Stream<Consumer<DateFormat>> registerCustomDateFormatFunctions() {
    return Stream.of(Assertions::registerCustomDateFormat,
                     BDDAssertions::registerCustomDateFormat,
                     withAssertions::registerCustomDateFormat);
  }

  @ParameterizedTest
  @MethodSource("registerCustomDateFormatAsStringFunctions")
  void should_register_DateFormat_as_string(Consumer<String> registerCustomDateFormatFunction) {
    // GIVEN
    String dateFormatAsString = "yyyyddMM";
    // WHEN
    registerCustomDateFormatFunction.accept(dateFormatAsString);
    // THEN
    then(CHRISTMAS_2002).isEqualTo(CHRISTMAS_2002_AS_YYYYDDMM);
  }

  private static Stream<Consumer<String>> registerCustomDateFormatAsStringFunctions() {
    return Stream.of(Assertions::registerCustomDateFormat,
                     BDDAssertions::registerCustomDateFormat,
                     withAssertions::registerCustomDateFormat);
  }
}
