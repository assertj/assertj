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
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.InstanceOfAssertFactories.STRING;
import static org.assertj.core.api.InstanceOfAssertFactories.THROWABLE;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Future;

import org.assertj.core.api.BDDSoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BDDSoftAssertions_future_Test extends BaseAssertionsTest {

  private static final Duration TEN_MILLIS = Duration.ofMillis(10);
  private BDDSoftAssertions softly;

  @BeforeEach
  void setup() {
    softly = new BDDSoftAssertions();
  }

  @Test
  void should_work_with_CompletionStage() {
    // GIVEN
    CompletionStage<String> completionStage = completedFuture("done");
    // WHEN
    softly.then(completionStage).isDone();
    softly.then(completionStage).describedAs("should be reported").isCancelled();
    softly.then((CompletionStage<String>) null).isNull();
    // THEN
    then(softly.errorsCollected()).singleElement(as(THROWABLE)).hasMessageContaining("should be reported");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_succeedsWithin_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    softly.then(future).succeedsWithin(10, MILLISECONDS).isEqualTo("foo").isEqualTo("bar");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE).hasMessageContaining("Cancelled");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_strongly_typed_succeedsWithin_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    softly.then(future).succeedsWithin(10, MILLISECONDS, as(STRING)).isEqualTo("foo").isEqualTo("bar");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE).hasMessageContaining("Cancelled");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_succeedsWithin_duration_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    softly.then(future).succeedsWithin(TEN_MILLIS).isEqualTo("foo").isEqualTo("bar");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE).hasMessageContaining("Cancelled");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_strongly_typed_succeedsWithin_duration_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    softly.then(future).succeedsWithin(TEN_MILLIS, as(STRING)).isEqualTo("foo").isEqualTo("bar");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE).hasMessageContaining("Cancelled");
  }

  @Test
  void should_not_collect_AssertionError_from_Future_succeedsWithin() {
    // GIVEN
    Future<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    var assertionError = expectAssertionError(() -> softly.then(future).succeedsWithin(10, HOURS));
    // THEN
    then(softly.errorsCollected()).isEmpty();
    then(assertionError).hasMessageContaining("Cancelled");
  }

  @Test
  void should_not_collect_AssertionError_from_Future_succeedsWithin_asString() {
    // GIVEN
    Future<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    var assertionError = expectAssertionError(() -> softly.then(future).succeedsWithin(10, HOURS, as(STRING)));
    // THEN
    then(softly.errorsCollected()).isEmpty();
    then(assertionError).hasMessageContaining("Cancelled");
  }

  @Test
  void should_not_collect_AssertionError_from_Future_succeedsWithin_Duration() {
    // GIVEN
    Future<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    var assertionError = expectAssertionError(() -> softly.then(future).succeedsWithin(TEN_MILLIS));
    // THEN
    then(softly.errorsCollected()).isEmpty();
    then(assertionError).hasMessageContaining("Cancelled");
  }

  @Test
  void should_not_collect_AssertionError_from_Future_succeedsWithin_Duration_asString() {
    // GIVEN
    Future<String> future = new CompletableFuture<>();
    future.cancel(false);
    // WHEN
    var assertionError = expectAssertionError(() -> softly.then(future).succeedsWithin(TEN_MILLIS, as(STRING)));
    // THEN
    then(softly.errorsCollected()).isEmpty();
    then(assertionError).hasMessageContaining("Cancelled");
  }

  @Test
  void should_only_collect_AssertionError_from_Future_failsWithin_and_skip_following_ones() {
    // GIVEN
    Future<String> future = completedFuture("done");
    // WHEN
    softly.then(future).failsWithin(10, MILLISECONDS).withThrowableOfType(IOException.class).withMessage("foo");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE)
                                  .hasMessageContaining("to have failed within 10L MILLISECONDS.");
  }

  @Test
  void should_only_collect_AssertionError_from_Future_failsWithinDuration_and_skip_following_ones() {
    // GIVEN
    Future<String> future = completedFuture("done");
    // WHEN
    softly.then(future).failsWithin(Duration.ofNanos(10)).withThrowableOfType(Exception.class).withMessage("foo");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE)
                                  .hasMessageContaining("to have failed within 0.00000001s.");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_failsWithin_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = completedFuture("done");
    // WHEN
    softly.then(future).failsWithin(10, MILLISECONDS).withThrowableOfType(Exception.class).withMessage("foo");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE)
                                  .hasMessageContaining("to have failed within 10L MILLISECONDS.");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_failsWithinDuration_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = completedFuture("done");
    // WHEN
    softly.then(future).failsWithin(Duration.ofMillis(10)).withThrowableOfType(Exception.class).withMessage("foo");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE)
                                  .hasMessageContaining("to have failed within 0.01s.");
  }

  @Test
  void should_only_collect_AssertionError_from_CompletableFuture_completesExceptionallyWithin_and_skip_following_ones() {
    // GIVEN
    CompletableFuture<String> future = completedFuture("done");
    // WHEN
    softly.then(future).completesExceptionallyWithin(10, MILLISECONDS)
          .withThrowableOfType(Exception.class)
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
    softly.then(future).completesExceptionallyWithin(Duration.ofNanos(10))
          .withThrowableOfType(Exception.class)
          .withMessage("foo");
    // THEN
    then(softly.errorsCollected()).singleElement(THROWABLE)
                                  .hasMessageContaining("to have completed exceptionally within 0.00000001s.");
  }

  @Test
  void should_only_collect_error_from_chained_assertions_performed_after_CompletableFuture_succeedsWithin() {
    // GIVEN
    CompletableFuture<String> completableFuture = completedFuture("done");
    // WHEN
    softly.then(completableFuture)
          .succeedsWithin(20, MILLISECONDS)
          .isEqualTo("not done 20ms")
          .isEqualTo("not ok 20ms");
    softly.then(completableFuture)
          .succeedsWithin(20, MILLISECONDS, as(STRING))
          .contains("not 20ms")
          .containsIgnoringCase("NOT 20ms");
    softly.then(completableFuture)
          .succeedsWithin(TEN_MILLIS)
          .isEqualTo("not done 10ms")
          .isEqualTo("not ok 10ms");
    softly.then(completableFuture)
          .succeedsWithin(TEN_MILLIS, as(STRING))
          .contains("not 10ms")
          .containsIgnoringCase("NOT 10ms");
    // THEN
    then(softly.errorsCollected()).hasSize(8);
    then(softly.errorsCollected().get(0)).hasMessageContaining("not done 20ms");
    then(softly.errorsCollected().get(1)).hasMessageContaining("not ok 20ms");
    then(softly.errorsCollected().get(2)).hasMessageContaining("not 20ms");
    then(softly.errorsCollected().get(3)).hasMessageContaining("NOT 20ms");
    then(softly.errorsCollected().get(4)).hasMessageContaining("not done 10ms");
    then(softly.errorsCollected().get(5)).hasMessageContaining("not ok 10ms");
    then(softly.errorsCollected().get(6)).hasMessageContaining("not 10ms");
    then(softly.errorsCollected().get(7)).hasMessageContaining("NOT 10ms");
  }

  @Test
  void should_only_collect_error_from_chained_assertions_performed_after_Future_succeedsWithin() {
    // GIVEN
    Future<String> future = completedFuture("done");
    // WHEN
    softly.then(future)
          .succeedsWithin(20, MILLISECONDS)
          .isEqualTo("not done 20ms")
          .isEqualTo("not ok 20ms");
    softly.then(future)
          .succeedsWithin(20, MILLISECONDS, as(STRING))
          .contains("not 20ms")
          .containsIgnoringCase("NOT 20ms");
    softly.then(future)
          .succeedsWithin(TEN_MILLIS)
          .isEqualTo("not done 10ms")
          .isEqualTo("not ok 10ms");
    softly.then(future)
          .succeedsWithin(TEN_MILLIS, as(STRING))
          .contains("not 10ms")
          .containsIgnoringCase("NOT 10ms");
    // THEN
    then(softly.errorsCollected()).hasSize(8);
    then(softly.errorsCollected().get(0)).hasMessageContaining("not done 20ms");
    then(softly.errorsCollected().get(1)).hasMessageContaining("not ok 20ms");
    then(softly.errorsCollected().get(2)).hasMessageContaining("not 20ms");
    then(softly.errorsCollected().get(3)).hasMessageContaining("NOT 20ms");
    then(softly.errorsCollected().get(4)).hasMessageContaining("not done 10ms");
    then(softly.errorsCollected().get(5)).hasMessageContaining("not ok 10ms");
    then(softly.errorsCollected().get(6)).hasMessageContaining("not 10ms");
    then(softly.errorsCollected().get(7)).hasMessageContaining("NOT 10ms");
  }

  @Test
  void should_propagate_AssertionError_from_nested_proxied_calls() {
    // nested proxied call to isCompleted
    softly.then(new CompletableFuture<String>()).isCompletedWithValue("done");
    // it must be caught by softly.assertAll()
    then(softly.errorsCollected()).hasSize(1);
  }

}
