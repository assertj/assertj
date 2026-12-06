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
package org.assertj.tests.core.api.list;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchNullPointerException;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldHaveSameClass.shouldHaveSameClass;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.assertj.tests.core.testkit.StringStream;
import org.junit.jupiter.api.Test;

class ListAssert_hasSameClassAs_Test {

  @Test
  void should_pass_if_actual_stream_has_same_class_as_other() {
    // GIVEN
    StringStream actual = new StringStream();
    StringStream other = new StringStream();
    // WHEN/THEN
    assertThat(actual).hasSameClassAs(other);
  }

  @Test
  void should_pass_if_actual_jdk_stream_has_same_class_as_other_jdk_stream() {
    // GIVEN
    Stream<String> actual = Stream.of("Luke", "Yoda");
    Stream<String> other = Stream.of("Leia");
    // WHEN/THEN
    assertThat(actual).hasSameClassAs(other);
  }

  @Test
  void should_fail_if_actual_stream_does_not_have_same_class_as_other() {
    // GIVEN
    StringStream actual = new StringStream();
    IntStream other = IntStream.of(1, 2);
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasSameClassAs(other));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameClass(actual, other).create());
  }

  @Test
  void should_fail_if_actual_stream_is_compared_to_a_list() {
    // GIVEN
    Stream<String> actual = Stream.of("Luke", "Yoda");
    List<String> other = new ArrayList<>(List.of("Luke", "Yoda"));
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasSameClassAs(other));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameClass(actual, other).create());
  }

  @Test
  void should_throw_error_if_other_is_null_for_stream() {
    // GIVEN
    StringStream actual = new StringStream();
    Object other = null;
    // WHEN
    var npe = catchNullPointerException(() -> assertThat(actual).hasSameClassAs(other));
    // THEN
    then(npe).hasMessage("The given object should not be null");
  }

  @Test
  void should_pass_if_actual_list_has_same_class_as_other() {
    // GIVEN
    List<String> actual = new ArrayList<>(List.of("Luke"));
    List<String> other = new ArrayList<>();
    // WHEN/THEN
    assertThat(actual).hasSameClassAs(other);
  }

  @Test
  void should_fail_if_actual_list_does_not_have_same_class_as_other() {
    // GIVEN
    List<String> actual = new ArrayList<>(List.of("Luke"));
    List<String> other = new LinkedList<>();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasSameClassAs(other));
    // THEN
    then(assertionError).hasMessage(shouldHaveSameClass(actual, other).create());
  }

}
