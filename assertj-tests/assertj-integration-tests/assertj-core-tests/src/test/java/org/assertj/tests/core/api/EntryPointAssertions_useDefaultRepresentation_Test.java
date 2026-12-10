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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.presentation.HexadecimalRepresentation.HEXA_REPRESENTATION;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.function.Consumer;
import java.util.stream.Stream;

import org.apache.commons.lang3.tuple.Pair;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.BDDAssertions;
import org.assertj.core.presentation.Representation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("EntryPoint assertions useDefaultRepresentation method")
class EntryPointAssertions_useDefaultRepresentation_Test extends EntryPointAssertionsBaseTest {

  @ParameterizedTest
  @MethodSource("useRepresentationFunctions")
  void should_use_the_default_representation_in_error_messages(Pair<Consumer<Representation>, Runnable> params) {
    // GIVEN
    params.getLeft().accept(HEXA_REPRESENTATION);
    params.getRight().run();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(10).isEqualTo(11));
    // THEN
    then(assertionError).hasMessage("%nexpected: 11%n but was: 10".formatted());
  }

  private static Stream<Pair<Consumer<Representation>, Runnable>> useRepresentationFunctions() {
    return Stream.of(Pair.of(Assertions::useRepresentation, () -> Assertions.useDefaultRepresentation()),
                     Pair.of(BDDAssertions::useRepresentation, () -> BDDAssertions.useDefaultRepresentation()),
                     Pair.of(withAssertions::useRepresentation, () -> withAssertions.useDefaultRepresentation()));
  }

}
