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

import static java.util.concurrent.CompletableFuture.completedFuture;
import static java.util.concurrent.TimeUnit.HOURS;
import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static org.assertj.core.api.Assertions.as;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.InstanceOfAssertFactories.STRING;
import static org.assertj.core.api.InstanceOfAssertFactories.THROWABLE;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Future;
import java.util.function.Predicate;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SoftAssertions_future_Test extends BaseAssertionsTest {

  private static final Duration TEN_MILLIS = Duration.ofMillis(10);
  private SoftAssertions softly;

  @BeforeEach
  void setup() {
    softly = new SoftAssertions();
  }

  @Test
  void should_work_with_CompletionStage() {
    // GIVEN
    CompletionStage<String> completionStage = completedFuture("done");
    // WHEN
    softly.assertThat(completionStage).isDone();
    softly.assertThat(completionStage).describedAs("should be reported").isCancelled();
    softly.assertThat((CompletionStage<String>) null).isNull();
    // THEN
    then(softly.errorsCollected()).singleElement(as(THROWABLE)).hasMessageContaining("should be reported");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_succeedsWithin_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    softly.assertThat(future).succeedsWithin(10, MILLISECONDS).isEqualTo("foo").isEqualTo("bar");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE).hasMessageContaining("Cancelled");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_strongly_typed_succeedsWithin_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    softly.assertThat(future).succeedsWithin(10, MILLISECONDS, as(STRING)).isEqualTo("foo").isEqualTo("bar");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE).hasMessageContaining("Cancelled");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_succeedsWithin_duration_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    softly.assertThat(future).succeedsWithin(TEN_MILLIS).isEqualTo("foo").isEqualTo("bar");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE).hasMessageContaining("Cancelled");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_strongly_typed_succeedsWithin_duration_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    softly.assertThat(future).succeedsWithin(TEN_MILLIS, as(STRING)).isEqualTo("foo").isEqualTo("bar");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE).hasMessageContaining("Cancelled");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_isCompletedWithValueMatchingWithin_Duration_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    softly.assertThat(future).isCompletedWithValueMatchingWithin(Predicate.isEqual("bar"), TEN_MILLIS).isEqualTo("foo");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE).hasMessageContaining("Cancelled");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_failsWithin_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = completedFuture("done");
    // WHEN
    softly.assertThat(future).failsWithin(10, MILLISECONDS).withThrowableOfType(Exception.class).withMessage("foo");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE)
                                  .hasMessageContaining("to have failed within 10L MILLISECONDS.");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_failsWithinDuration_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = completedFuture("done");
    // WHEN
    softly.assertThat(future).failsWithin(Duration.ofNanos(10)).withThrowableOfType(Exception.class).withMessage("foo");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE)
                                  .hasMessageContaining("to have failed within 0.00000001s.");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_completesExceptionallyWithin_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = completedFuture("done");
    // WHEN
    softly.assertThat(future).completesExceptionallyWithin(10, MILLISECONDS).withThrowableOfType(Exception.class)
          .withMessage("foo");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE)
                                  .hasMessageContaining("to have completed exceptionally within 10L MILLISECONDS.");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_completesExceptionallyWithinDuration_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = completedFuture("done");
    // WHEN
    softly.assertThat(future).completesExceptionallyWithin(Duration.ofNanos(10)).withThrowableOfType(Exception.class)
          .withMessage("foo");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE)
                                  .hasMessageContaining("to have completed exceptionally within 0.00000001s.");
  }

  @Test
  void should_not_collect_AssertionError_from_Future_succeedsWithin() {
    // GIVEN
    Future<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    var assertionError = expectAssertionError(() -> softly.assertThat(future).succeedsWithin(10, HOURS));
    // THEN
    assertThat(softly.errorsCollected()).isEmpty();
    assertThat(assertionError).hasMessageContaining("Cancelled");
  }

  @Test
  void should_not_collect_AssertionError_from_Future_succeedsWithin_asString() {
    // GIVEN
    Future<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    var assertionError = expectAssertionError(() -> softly.assertThat(future).succeedsWithin(10, HOURS, as(STRING)));
    // THEN
    assertThat(softly.errorsCollected()).isEmpty();
    assertThat(assertionError).hasMessageContaining("Cancelled");
  }

  @Test
  void should_not_collect_AssertionError_from_Future_succeedsWithin_Duration() {
    // GIVEN
    Future<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    var assertionError = expectAssertionError(() -> softly.assertThat(future).succeedsWithin(TEN_MILLIS));
    // THEN
    assertThat(softly.errorsCollected()).isEmpty();
    assertThat(assertionError).hasMessageContaining("Cancelled");
  }

  @Test
  void should_not_collect_AssertionError_from_Future_succeedsWithin_Duration_asString() {
    // GIVEN
    Future<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    var assertionError = expectAssertionError(() -> softly.assertThat(future).succeedsWithin(TEN_MILLIS, as(STRING)));
    // THEN
    assertThat(softly.errorsCollected()).isEmpty();
    assertThat(assertionError).hasMessageContaining("Cancelled");
  }

  @Test
  void should_only_collect_AssertionError_from_Future_failsWithin_and_skip_following_ones() {
    // GIVEN
    Future<String> future = completedFuture("done");
    // WHEN
    softly.assertThat(future).failsWithin(10, MILLISECONDS).withThrowableOfType(IOException.class).withMessage("foo");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE)
                                  .hasMessageContaining("to have failed within 10L MILLISECONDS.");
  }

  @Test
  void should_only_collect_AssertionError_from_Future_failsWithinDuration_and_skip_following_ones() {
    // GIVEN
    Future<String> future = completedFuture("done");
    // WHEN
    softly.assertThat(future).failsWithin(Duration.ofNanos(10)).withThrowableOfType(Exception.class).withMessage("foo");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE)
                                  .hasMessageContaining("to have failed within 0.00000001s.");
  }

  @Test
  void should_only_collect_error_from_chained_assertions_performed_after_CompletableFuture_succeedsWithin() {
    // GIVEN
    CompletableFuture<String> completableFuture = completedFuture("done");
    // WHEN
    softly.assertThat(completableFuture)
          .succeedsWithin(20, MILLISECONDS)
          .isEqualTo("not done 20ms")
          .isEqualTo("not ok 20ms");
    softly.assertThat(completableFuture)
          .succeedsWithin(20, MILLISECONDS, as(STRING))
          .contains("not 20ms")
          .containsIgnoringCase("NOT 20ms");
    softly.assertThat(completableFuture)
          .succeedsWithin(TEN_MILLIS)
          .isEqualTo("not done 10ms")
          .isEqualTo("not ok 10ms");
    softly.assertThat(completableFuture)
          .succeedsWithin(TEN_MILLIS, as(STRING))
          .contains("not 10ms")
          .containsIgnoringCase("NOT 10ms");
    // THEN
    assertThat(softly.errorsCollected()).hasSize(8);
    assertThat(softly.errorsCollected().get(0)).hasMessageContaining("not done 20ms");
    assertThat(softly.errorsCollected().get(1)).hasMessageContaining("not ok 20ms");
    assertThat(softly.errorsCollected().get(2)).hasMessageContaining("not 20ms");
    assertThat(softly.errorsCollected().get(3)).hasMessageContaining("NOT 20ms");
    assertThat(softly.errorsCollected().get(4)).hasMessageContaining("not done 10ms");
    assertThat(softly.errorsCollected().get(5)).hasMessageContaining("not ok 10ms");
    assertThat(softly.errorsCollected().get(6)).hasMessageContaining("not 10ms");
    assertThat(softly.errorsCollected().get(7)).hasMessageContaining("NOT 10ms");
  }

  @Test
  void should_pass_custom_description_to_chained_assertions_performed_after_CompletableFuture_succeedsWithin() {
    // GIVEN
    CompletableFuture<String> completableFuture = completedFuture("done");
    // WHEN
    softly.assertThat(completableFuture)
          .as("custom 20ms")
          .succeedsWithin(20, MILLISECONDS)
          .isEqualTo("not done 20ms")
          .isEqualTo("not ok 20ms");
    softly.assertThat(completableFuture)
          .as("custom 20ms asString")
          .succeedsWithin(20, MILLISECONDS, as(STRING))
          .contains("not 20ms")
          .containsIgnoringCase("NOT 20ms");
    softly.assertThat(completableFuture)
          .as("custom 10ms")
          .succeedsWithin(TEN_MILLIS)
          .isEqualTo("not done 10ms")
          .isEqualTo("not ok 10ms");
    softly.assertThat(completableFuture)
          .as("custom 10ms asString")
          .succeedsWithin(TEN_MILLIS, as(STRING))
          .contains("not 10ms")
          .containsIgnoringCase("NOT 10ms");
    // THEN
    assertThat(softly.errorsCollected()).hasSize(8);
    assertThat(softly.errorsCollected().get(0)).hasMessageStartingWith("[custom 20ms]").hasMessageContaining("not done 20ms");
    assertThat(softly.errorsCollected().get(1)).hasMessageStartingWith("[custom 20ms]").hasMessageContaining("not ok 20ms");
    assertThat(softly.errorsCollected().get(2)).hasMessageStartingWith("[custom 20ms asString]").hasMessageContaining("not 20ms");
    assertThat(softly.errorsCollected().get(3)).hasMessageStartingWith("[custom 20ms asString]").hasMessageContaining("NOT 20ms");
    assertThat(softly.errorsCollected().get(4)).hasMessageStartingWith("[custom 10ms]").hasMessageContaining("not done 10ms");
    assertThat(softly.errorsCollected().get(5)).hasMessageStartingWith("[custom 10ms]").hasMessageContaining("not ok 10ms");
    assertThat(softly.errorsCollected().get(6)).hasMessageStartingWith("[custom 10ms asString]").hasMessageContaining("not 10ms");
    assertThat(softly.errorsCollected().get(7)).hasMessageStartingWith("[custom 10ms asString]").hasMessageContaining("NOT 10ms");
  }

  @Test
  void should_pass_custom_overridingErrorMessage_to_chained_assertions_performed_after_CompletableFuture_succeedsWithin() {
    // GIVEN
    CompletableFuture<String> completableFuture = completedFuture("done");
    // WHEN
    softly.assertThat(completableFuture)
          .overridingErrorMessage("custom 20ms")
          .succeedsWithin(20, MILLISECONDS)
          .isEqualTo("not done 20ms")
          .isEqualTo("not ok 20ms");
    softly.assertThat(completableFuture)
          .overridingErrorMessage("custom 20ms asString")
          .succeedsWithin(20, MILLISECONDS, as(STRING))
          .contains("not 20ms")
          .containsIgnoringCase("NOT 20ms");
    softly.assertThat(completableFuture)
          .overridingErrorMessage("custom 10ms")
          .succeedsWithin(TEN_MILLIS)
          .isEqualTo("not done 10ms")
          .isEqualTo("not ok 10ms");
    softly.assertThat(completableFuture)
          .overridingErrorMessage("custom 10ms asString")
          .succeedsWithin(TEN_MILLIS, as(STRING))
          .contains("not 10ms")
          .containsIgnoringCase("NOT 10ms");
    // THEN
    assertThat(softly.errorsCollected()).hasSize(8);
    assertThat(softly.errorsCollected().get(0)).hasMessage("custom 20ms");
    assertThat(softly.errorsCollected().get(1)).hasMessage("custom 20ms");
    assertThat(softly.errorsCollected().get(2)).hasMessage("custom 20ms asString");
    assertThat(softly.errorsCollected().get(3)).hasMessage("custom 20ms asString");
    assertThat(softly.errorsCollected().get(4)).hasMessage("custom 10ms");
    assertThat(softly.errorsCollected().get(5)).hasMessage("custom 10ms");
    assertThat(softly.errorsCollected().get(6)).hasMessage("custom 10ms asString");
    assertThat(softly.errorsCollected().get(7)).hasMessage("custom 10ms asString");
  }

  @Test
  void should_collect_error_from_chained_assertions_after_CompletableFuture_isCompletedWithValueMatchingWithin() {
    // GIVEN
    CompletableFuture<String> future = completedFuture("done");
    // WHEN
    softly.assertThat(future)
          .isCompletedWithValueMatchingWithin(Predicate.isEqual("test"), TEN_MILLIS)
          .isEqualTo("not done 20ms");
    // THEN
    assertThat(softly.errorsCollected()).hasSize(2);
    assertThat(softly.errorsCollected().get(0)).hasMessageContaining("to match given predicate");
    assertThat(softly.errorsCollected().get(1)).hasMessageContaining("not done 20ms");
  }

  @Test
  void should_only_collect_error_from_chained_assertions_performed_after_Future_succeedsWithin() {
    // GIVEN
    Future<String> future = completedFuture("done");
    // WHEN
    softly.assertThat(future)
          .succeedsWithin(20, MILLISECONDS)
          .isEqualTo("not done 20ms")
          .isEqualTo("not ok 20ms");
    softly.assertThat(future)
          .succeedsWithin(20, MILLISECONDS, as(STRING))
          .contains("not 20ms")
          .containsIgnoringCase("NOT 20ms");
    softly.assertThat(future)
          .succeedsWithin(TEN_MILLIS)
          .isEqualTo("not done 10ms")
          .isEqualTo("not ok 10ms");
    softly.assertThat(future)
          .succeedsWithin(TEN_MILLIS, as(STRING))
          .contains("not 10ms")
          .containsIgnoringCase("NOT 10ms");
    // THEN
    assertThat(softly.errorsCollected()).hasSize(8);
    assertThat(softly.errorsCollected().get(0)).hasMessageContaining("not done 20ms");
    assertThat(softly.errorsCollected().get(1)).hasMessageContaining("not ok 20ms");
    assertThat(softly.errorsCollected().get(2)).hasMessageContaining("not 20ms");
    assertThat(softly.errorsCollected().get(3)).hasMessageContaining("NOT 20ms");
    assertThat(softly.errorsCollected().get(4)).hasMessageContaining("not done 10ms");
    assertThat(softly.errorsCollected().get(5)).hasMessageContaining("not ok 10ms");
    assertThat(softly.errorsCollected().get(6)).hasMessageContaining("not 10ms");
    assertThat(softly.errorsCollected().get(7)).hasMessageContaining("NOT 10ms");
  }

  @Test
  void should_propagate_AssertionError_from_nested_proxied_calls() {
    // nested proxied call to isCompleted
    softly.assertThat(new CompletableFuture<String>()).isCompletedWithValue("done");
    // it must be caught by softly.assertAll()
    assertThat(softly.errorsCollected()).hasSize(1);
  }

}
