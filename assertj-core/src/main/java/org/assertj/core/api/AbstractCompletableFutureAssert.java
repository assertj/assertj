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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.error.ShouldBeEqual.shouldBeEqual;
import static org.assertj.core.error.ShouldMatch.shouldMatch;
import static org.assertj.core.error.future.ShouldBeCancelled.shouldBeCancelled;
import static org.assertj.core.error.future.ShouldBeCompleted.shouldBeCompleted;
import static org.assertj.core.error.future.ShouldBeCompletedExceptionally.shouldHaveCompletedExceptionally;
import static org.assertj.core.error.future.ShouldBeDone.shouldBeDone;
import static org.assertj.core.error.future.ShouldHaveFailed.shouldHaveFailed;
import static org.assertj.core.error.future.ShouldNotBeCancelled.shouldNotBeCancelled;
import static org.assertj.core.error.future.ShouldNotBeCompleted.shouldNotBeCompleted;
import static org.assertj.core.error.future.ShouldNotBeCompletedExceptionally.shouldNotHaveCompletedExceptionally;
import static org.assertj.core.error.future.ShouldNotBeDone.shouldNotBeDone;
import static org.assertj.core.error.future.ShouldNotHaveFailed.shouldNotHaveFailed;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import org.assertj.core.internal.Failures;
import org.assertj.core.internal.Futures;
import org.assertj.core.presentation.PredicateDescription;
import org.assertj.core.util.VisibleForTesting;

/// Assertions for [CompletableFuture].
///
/// @param <RESULT> type of the value contained in the [CompletableFuture].
// TODO deprecate completed for succeeds?
public abstract class AbstractCompletableFutureAssert<SELF extends AbstractCompletableFutureAssert<SELF, RESULT>, RESULT> extends
    AbstractAssert<SELF, CompletableFuture<RESULT>> {

  @VisibleForTesting
  Futures futures = Futures.instance();

  protected AbstractCompletableFutureAssert(CompletableFuture<RESULT> actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the [CompletableFuture] is [done][CompletableFuture#isDone()] i.e. completed normally,
  /// exceptionally, or via cancellation.
  ///
  /// Assertion will pass :
  /// ```java
  /// assertThat(CompletableFuture.completedFuture("something")).isDone();
  /// ```
  ///
  /// Assertion will fail :
  /// ```java
  /// assertThat(new CompletableFuture()).isDone();
  /// ```
  ///
  /// @return this assertion object.
  /// @see CompletableFuture#isDone()
  public SELF isDone() {
    isNotNull();
    if (!actual.isDone()) throwAssertionError(shouldBeDone(actual));
    return myself;
  }

  /// Verifies that the [CompletableFuture] is not done.
  ///
  /// Assertion will pass :
  /// ```java
  /// assertThat(new CompletableFuture()).isNotDone();
  /// ```
  ///
  /// Assertion will fail :
  /// ```java
  /// assertThat(CompletableFuture.completedFuture("something")).isNotDone();
  /// ```
  ///
  /// @return this assertion object.
  /// @see CompletableFuture#isDone()
  public SELF isNotDone() {
    isNotNull();
    if (actual.isDone()) throwAssertionError(shouldNotBeDone(actual));
    return myself;
  }

  /// Verifies that the [CompletableFuture] is [completed exceptionally][CompletableFuture#isCompletedExceptionally()].
  ///
  /// Possible causes include cancellation, explicit invocation of completeExceptionally, and abrupt termination of a
  /// CompletionStage action.
  ///
  /// Assertion will pass :
  /// ```java
  /// CompletableFuture future = new CompletableFuture();
  /// future.completeExceptionally(new RuntimeException());
  /// assertThat(future).isCompletedExceptionally();
  /// ```
  ///
  /// Assertion will fail :
  /// ```java
  /// assertThat(CompletableFuture.completedFuture("something")).isCompletedExceptionally();
  /// ```
  ///
  /// @return this assertion object.
  /// @see CompletableFuture#isCompletedExceptionally()
  public SELF isCompletedExceptionally() {
    isNotNull();
    if (!actual.isCompletedExceptionally()) throwAssertionError(shouldHaveCompletedExceptionally(actual));
    return myself;
  }

  /// Verifies that the [CompletableFuture] is not completed exceptionally.
  ///
  /// Assertion will pass :
  /// ```java
  /// assertThat(CompletableFuture.completedFuture("something")).isNotCompletedExceptionally();
  /// ```
  ///
  /// Assertion will fail :
  /// ```java
  /// CompletableFuture future = new CompletableFuture();
  /// future.completeExceptionally(new RuntimeException());
  /// assertThat(future).isNotCompletedExceptionally();
  /// ```
  ///
  /// @return this assertion object.
  /// @see CompletableFuture#isCompletedExceptionally()
  public SELF isNotCompletedExceptionally() {
    isNotNull();
    if (actual.isCompletedExceptionally()) throwAssertionError(shouldNotHaveCompletedExceptionally(actual));
    return myself;
  }

  /// Verifies that the [CompletableFuture] is [cancelled][CompletableFuture#isCancelled()].
  ///
  /// Assertion will pass :
  /// ```java
  /// CompletableFuture future = new CompletableFuture();
  /// future.cancel(true);
  /// assertThat(future).isCancelled();
  /// ```
  ///
  /// Assertion will fail :
  /// ```java
  /// assertThat(new CompletableFuture()).isCancelled();
  /// ```
  ///
  /// @return this assertion object.
  /// @see CompletableFuture#isCancelled()
  public SELF isCancelled() {
    isNotNull();
    if (!actual.isCancelled()) throwAssertionError(shouldBeCancelled(actual));
    return myself;
  }

  /// Verifies that the [CompletableFuture] is not cancelled.
  ///
  /// Assertion will pass :
  /// ```java
  /// assertThat(new CompletableFuture()).isNotCancelled();
  /// ```
  ///
  /// Assertion will fail :
  /// ```java
  /// CompletableFuture future = new CompletableFuture();
  /// future.cancel(true);
  /// assertThat(future).isNotCancelled();
  /// ```
  ///
  /// @return this assertion object.
  /// @see CompletableFuture#isCancelled()
  public SELF isNotCancelled() {
    isNotNull();
    if (actual.isCancelled()) throwAssertionError(shouldNotBeCancelled(actual));
    return myself;
  }

  /// Verifies that the [CompletableFuture] is completed normally (i.e.[done][CompletableFuture#isDone()] but not
  /// [completed exceptionally][CompletableFuture#isCompletedExceptionally()]) or
  /// [cancelled][CompletableFuture#isCancelled()].
  ///
  /// Assertion will pass :
  /// ```java
  /// assertThat(CompletableFuture.completedFuture("something")).isCompleted();
  /// ```
  ///
  /// Assertion will fail :
  /// ```java
  /// assertThat(new CompletableFuture()).isCompleted();
  /// ```
  ///
  /// @return this assertion object.
  public SELF isCompleted() {
    isNotNull();
    // cancelled is included in completed exceptionally
    if (actual.isCompletedExceptionally() || !actual.isDone()) throwAssertionError(shouldBeCompleted(actual));
    return myself;
  }

  /// Verifies that the [CompletableFuture] is not completed normally (i.e. incomplete, failed or cancelled).
  ///
  /// Assertion will pass :
  /// ```java
  /// assertThat(new CompletableFuture()).isNotCompleted();
  /// ```
  ///
  /// Assertion will fail :
  /// ```java
  /// assertThat(CompletableFuture.completedFuture("something")).isNotCompleted();
  /// ```
  ///
  /// @return this assertion object.
  public SELF isNotCompleted() {
    isNotNull();
    if (actual.isDone() && !actual.isCompletedExceptionally()) throwAssertionError(shouldNotBeCompleted(actual));
    return myself;
  }

  /// Verifies that the [CompletableFuture] is completed normally with the `expected` result.
  ///
  /// Assertion will pass :
  /// ```java
  /// assertThat(CompletableFuture.completedFuture("something")).isCompletedWithValue("something");
  /// ```
  ///
  /// Assertion will fail :
  /// ```java
  /// assertThat(CompletableFuture.completedFuture("something")).isCompletedWithValue("something else");
  /// ```
  ///
  /// @param expected the expected result value of the [CompletableFuture].
  /// @return this assertion object.
  public SELF isCompletedWithValue(RESULT expected) {
    isCompleted();

    RESULT actualResult = actual.join();
    if (!Objects.equals(actualResult, expected))
      throw Failures.instance().failure(info, shouldBeEqual(actualResult, expected, info.representation()));

    return myself;
  }

  /// Verifies that the [CompletableFuture] will complete normally withing given [Duration] with a value
  /// that matches the given [Predicate].
  ///
  /// Assertion succeeds:
  /// ```java
  /// assertThat(completedFuture("something")).isCompletedWithValueMatchingWithin(result -> result.equals("something"),
  ///                                                                             Duration.ofSeconds(10));
  /// ```
  ///
  /// Assertions fail:
  /// ```java
  /// assertThat(failedFuture("something")).isCompletedWithValueMatchingWithin(result -> result.equals("something"),
  ///                                                                         Duration.ofSeconds(10));
  /// Future futureCompletedAfterFiveSeconds = ... ;
  /// assertThat(futureCompletedAfterFiveSeconds).isCompletedWithValueMatchingWithin(result -> result.equals("something"),
  ///                                                                                Duration.ofSeconds(10));
  /// ```
  ///
  /// @param resultPredicate the [Predicate] to apply.
  /// @param completionDuration the maximum time to wait
  /// @return a new assertion object on the future's result.
  /// @throws AssertionError if the actual `CompletableFuture` is `null`.
  /// @throws AssertionError if the actual `CompletableFuture` does not succeed within the given timeout with the
  ///           satisfying value.
  public SELF isCompletedWithValueMatchingWithin(Predicate<RESULT> resultPredicate, Duration completionDuration) {
    succeedsWithin(completionDuration).matches(resultPredicate);
    return myself;
  }

  /// Verifies that the [CompletableFuture] is completed normally with a result matching the `predicate`.
  ///
  /// Assertion will pass :
  /// ```java
  /// assertThat(CompletableFuture.completedFuture("something")).isCompletedWithValueMatching(result -> result.equals("something"));
  /// ```
  ///
  /// Assertion will fail :
  /// ```java
  /// assertThat(CompletableFuture.completedFuture("something")).isCompletedWithValueMatching(result -> result.equals("something else"));
  /// ```
  ///
  /// @param predicate the [Predicate] to apply.
  /// @return this assertion object.
  public SELF isCompletedWithValueMatching(Predicate<? super RESULT> predicate) {
    return isCompletedWithValueMatching(predicate, PredicateDescription.GIVEN);
  }

  /// Verifies that the [CompletableFuture] is completed normally with a result matching the `predicate`,
  /// the String parameter is used in the error message.
  ///
  /// Assertion will pass :
  /// ```java
  /// assertThat(CompletableFuture.completedFuture("something")).isCompletedWithValueMatching(result -> result != null,
  ///                                                                                         "expected not null");
  /// ```
  ///
  /// Assertion will fail :
  /// ```java
  /// assertThat(CompletableFuture.completedFuture("something")).isCompletedWithValueMatching(result -> result == null,
  ///                                                                                         "expected null");
  /// ```
  /// Error message is:
  /// ```java
  /// Expecting:
  ///   <"something">
  /// to match 'expected null' predicate.
  /// ```
  ///
  /// @param predicate the [Predicate] to apply on the resulting value.
  /// @param description the [Predicate] description.
  /// @return this assertion object.
  public SELF isCompletedWithValueMatching(Predicate<? super RESULT> predicate, String description) {
    return isCompletedWithValueMatching(predicate, new PredicateDescription(description));
  }

  private SELF isCompletedWithValueMatching(Predicate<? super RESULT> predicate, PredicateDescription description) {
    isCompleted();

    RESULT actualResult = actual.join();
    if (!predicate.test(actualResult))
      throw Failures.instance().failure(info, shouldMatch(actualResult, predicate, description));

    return myself;
  }

  /// Verifies that the [CompletableFuture] has completed exceptionally but has not been cancelled,
  /// this assertion is equivalent to:
  /// ```java
  /// assertThat(future).isCompletedExceptionally()
  ///                   .isNotCancelled();
  /// ```
  ///
  /// Assertion will pass :
  /// ```java
  /// CompletableFuture future = new CompletableFuture();
  /// future.completeExceptionally(new RuntimeException());
  /// assertThat(future).hasFailed();
  /// ```
  ///
  /// Assertion will fail :
  /// ```java
  /// CompletableFuture future = new CompletableFuture();
  /// future.cancel(true);
  /// assertThat(future).hasFailed();
  /// ```
  ///
  /// @return this assertion object.
  /// @deprecated Combine isCompletedExceptionally with isNotCancelled instead:
  ///             `assertThat(future).isCompletedExceptionally().isNotCancelled()`. This assertion is deprecated to change the
  ///             semantics of failed to correspond to [CompletableFuture#get()] failing.
  @Deprecated
  public SELF hasFailed() {
    isNotNull();
    if (!(actual.isCompletedExceptionally() && !actual.isCancelled())) throwAssertionError(shouldHaveFailed(actual));
    return myself;
  }

  /// Verifies that the [CompletableFuture] has not failed i.e: incomplete, completed or cancelled.
  /// This is different from [#isNotCompletedExceptionally()] as a cancelled future has not failed but is completed
  /// exceptionally.
  ///
  /// Assertion will pass :
  /// ```java
  /// CompletableFuture future = new CompletableFuture();
  /// future.cancel(true);
  /// assertThat(future).hasNotFailed();
  /// ```
  ///
  /// Assertion will fail :
  /// ```java
  /// CompletableFuture future = new CompletableFuture();
  /// future.completeExceptionally(new RuntimeException());
  /// assertThat(future).hasNotFailed();
  /// ```
  ///
  /// @return this assertion object.
  /// @deprecated Use matches with the following combination instead:
  ///             `assertThat(future).matches(f -> !f.isCompletedExceptionally() || f.isCancelled())`.
  ///             This assertion is deprecated because its semantic is not obvious.
  @Deprecated
  public SELF hasNotFailed() {
    isNotNull();
    if (actual.isCompletedExceptionally() && !actual.isCancelled()) throwAssertionError(shouldNotHaveFailed(actual));
    return myself;
  }

  /// Waits if necessary for at most the given time for this future to complete, and then returns its result for further
  /// assertions.
  ///
  /// If the future's result is not available for any reason an assertion error is thrown.
  ///
  /// To get assertions for the future result's type use [#succeedsWithin(Duration, InstanceOfAssertFactory)] instead.
  ///
  /// Examples:
  /// ```java
  /// CompletableFuture<String> future = CompletableFuture.completedFuture("ook!");
  /// Duration timeout = Duration.ofMillis(100);
  ///
  /// // assertion succeeds
  /// assertThat(future).succeedsWithin(timeout)
  ///                   .isEqualTo("ook!");
  ///
  /// // fails assuming the future is not done after the given timeout
  /// CompletableFuture<String> future = ... ; // future too long to complete
  /// assertThat(future).succeedsWithin(timeout);
  ///
  /// // fails as the future is cancelled
  /// CompletableFuture future = new CompletableFuture();
  /// future.cancel(false);
  /// assertThat(future).succeedsWithin(timeout);
  /// ```
  ///
  /// @param timeout the maximum time to wait
  /// @return a new assertion object on the future's result.
  /// @throws AssertionError if the actual `CompletableFuture` is `null`.
  /// @throws AssertionError if the actual `CompletableFuture` does not succeed within the given timeout.
  public ObjectAssert<RESULT> succeedsWithin(Duration timeout) {
    return internalSucceedsWithin(timeout);
  }

  private ObjectAssert<RESULT> internalSucceedsWithin(Duration timeout) {
    RESULT result = futures.assertSucceededWithin(info, actual, timeout);
    return newObjectAssert(result);
  }

  // introduced to be proxied for assumptions and soft assertions.
  protected ObjectAssert<RESULT> newObjectAssert(RESULT objectUnderTest) {
    return new ObjectAssert<>(objectUnderTest).withAssertionState(myself);
  }

  /// Waits if necessary for at most the given time for this future to complete, and then returns its result for further
  /// assertions.
  ///
  /// If the future's result is not available for any reason an assertion error is thrown.
  ///
  /// To get assertions for the future result's type use [#succeedsWithin(long, TimeUnit, InstanceOfAssertFactory)]
  /// instead.
  ///
  /// Examples:
  /// ```java
  /// CompletableFuture<String> future = CompletableFuture.completedFuture("ook!");
  ///
  /// // assertion succeeds
  /// assertThat(future).succeedsWithin(100, TimeUnit.MILLISECONDS)
  ///                   .isEqualTo("ook!");
  ///
  /// // fails assuming the future is not done after the given timeout
  /// CompletableFuture<String> future = ... ; // future too long to complete
  /// assertThat(future).succeedsWithin(100, TimeUnit.MILLISECONDS);
  ///
  /// // fails as the future is cancelled
  /// CompletableFuture future = new CompletableFuture();
  /// future.cancel(false);
  /// assertThat(future).succeedsWithin(100, TimeUnit.MILLISECONDS);
  /// ```
  ///
  /// @param timeout the maximum time to wait
  /// @param unit the time unit of the timeout argument
  /// @return a new assertion object on the future's result.
  /// @throws AssertionError if the actual `CompletableFuture` is `null`.
  /// @throws AssertionError if the actual `CompletableFuture` does not succeed within the given timeout.
  public ObjectAssert<RESULT> succeedsWithin(long timeout, TimeUnit unit) {
    return internalSucceedsWithin(timeout, unit);
  }

  private ObjectAssert<RESULT> internalSucceedsWithin(long timeout, TimeUnit unit) {
    RESULT result = futures.assertSucceededWithin(info, actual, timeout, unit);
    return newObjectAssert(result);
  }

  /// Waits if necessary for at most the given time for this future to complete, the [InstanceOfAssertFactory]
  /// parameter is used to return assertions specific to the future's result type.
  ///
  /// If the future's result is not available for any reason an assertion error is thrown.
  ///
  /// Examples:
  /// ```java
  /// CompletableFuture<String> future = CompletableFuture.completedFuture("ook!");
  /// Duration timeout = Duration.ofMillis(100);
  ///
  /// // assertion succeeds
  /// // using asInstanceOf is recommended to get assertions for the future result's type
  /// assertThat(future).succeedsWithin(timeout, InstanceOfAssertFactories.STRING)
  ///                   .contains("ok");
  ///
  /// // assertion fails if the narrowed type for assertions is incompatible with the future's result type.
  /// assertThat(future).succeedsWithin(timeout, InstanceOfAssertFactories.DATE)
  ///                   .isToday();
  /// ```
  ///
  /// @param <ASSERT> the type of the resulting `Assert`
  /// @param timeout the maximum time to wait
  /// @param assertFactory the factory which verifies the type and creates the new `Assert`
  /// @return a new narrowed [Assert] instance for assertions chaining on the value of the [CompletableFuture]
  /// @throws AssertionError if the actual `CompletableFuture` is `null`.
  /// @throws IllegalStateException if the actual `CompletableFuture` does not succeed within the given timeout.
  public <ASSERT extends AbstractAssert<?, ?>> ASSERT succeedsWithin(Duration timeout,
                                                                     InstanceOfAssertFactory<RESULT, ASSERT> assertFactory) {
    return internalSucceedsWithin(timeout).asInstanceOf(assertFactory);
  }

  /// Waits if necessary for at most the given time for this future to complete, the [InstanceOfAssertFactory]
  /// parameter is used to return assertions specific to the future's result type.
  ///
  /// If the future's result is not available for any reason an assertion error is thrown.
  ///
  /// Examples:
  /// ```java
  /// CompletableFuture<String> future = CompletableFuture.completedFuture("ook!");
  ///
  /// // assertion succeeds
  /// // using asInstanceOf is recommended to get assertions for the future result's type
  /// assertThat(future).succeedsWithin(100, TimeUnit.MILLISECONDS, InstanceOfAssertFactories.STRING)
  ///                   .contains("ok");
  ///
  /// // assertion fails if the narrowed type for assertions is incompatible with the future's result type.
  /// assertThat(future).succeedsWithin(100, TimeUnit.MILLISECONDS, InstanceOfAssertFactories.DATE)
  ///                   .isToday();
  /// ```
  ///
  /// @param <ASSERT> the type of the resulting `Assert`
  /// @param timeout the maximum time to wait
  /// @param unit the time unit of the timeout argument
  /// @param assertFactory the factory which verifies the type and creates the new `Assert`
  /// @return a new narrowed [Assert] instance for assertions chaining on the value of the [CompletableFuture]
  /// @throws AssertionError if the actual `CompletableFuture` is `null`.
  /// @throws AssertionError if the actual `CompletableFuture` does not succeed within the given timeout.
  public <ASSERT extends AbstractAssert<?, ?>> ASSERT succeedsWithin(long timeout, TimeUnit unit,
                                                                     InstanceOfAssertFactory<RESULT, ASSERT> assertFactory) {
    return internalSucceedsWithin(timeout, unit).asInstanceOf(assertFactory);
  }

  /// Verifies that the [CompletableFuture] has completed exceptionally and
  /// returns a Throwable assertion object allowing to check the Throwable that has caused the future to fail.
  ///
  /// Assertion will pass :
  /// ```java
  /// CompletableFuture future = new CompletableFuture();
  /// future.completeExceptionally(new RuntimeException("boom!"));
  ///
  /// assertThat(future).hasFailedWithThrowableThat().isInstanceOf(RuntimeException.class)
  ///                   .hasMessage("boom!");
  /// ```
  ///
  /// Assertion will fail :
  /// ```java
  /// CompletableFuture future = new CompletableFuture();
  /// future.completeExceptionally(new RuntimeException());
  ///
  /// assertThat(future).hasFailedWithThrowableThat().isInstanceOf(IllegalArgumentException.class);
  /// ```
  ///
  /// @return an exception assertion object.
  /// @deprecated Although not 100% the same, consider using [#failsWithin(Duration)] or [#failsWithin(long, TimeUnit)]
  ///             instead:
  ///             `assertThat(future).failsWithin(1, TimeUnit.SECONDS).withThrowableOfType(ExecutionException.class)`.
  ///             This assertion is deprecated because it relies on [#hasFailed()] semantics which we want to move away from (they
  ///             are not clear!) and to use failure semantics corresponding to [CompletableFuture#get()] failing.
  @Deprecated
  public AbstractThrowableAssert<?, ? extends Throwable> hasFailedWithThrowableThat() {
    hasFailed();
    try {
      actual.join();
      return assertThat((Throwable) null);
    } catch (CompletionException e) {
      return assertThat(e.getCause());
    }
  }

  /// Checks that the future does not complete within the given time (by calling
  /// [java.util.concurrent.Future#get(long, TimeUnit)]) and returns the exception that caused the failure for further
  /// (exception) assertions, the exception can be any of [InterruptedException],
  /// [java.util.concurrent.ExecutionException], [java.util.concurrent.TimeoutException] or
  /// [java.util.concurrent.CancellationException].
  ///
  /// **WARNING**
  ///
  /// `failsWithin` does not fully integrate with soft assertions, if the future completes the test will fail
  /// immediately (the error is not collected as a soft assertion error), if the assertion succeeds the chained
  /// assertions are executed and any errors will be collected as a soft assertion errors.
  /// The rationale is that if we collect `failsWithin` error as a soft assertion error, the chained assertions would be
  /// executed but that does not make sense since there is no exception to check as the future has completed.
  ///
  /// Examples:
  /// ```java
  /// CompletableFuture<?> future = futureCompletingAfterMs(100);
  ///
  /// // assertion succeeds as the future is not completed after 50ms
  /// assertThat(future).failsWithin(Duration.ofMillis(50))
  ///                   .withThrowableOfType(TimeoutException.class)
  ///                   .withMessage(null);
  ///
  /// // fails as the future is completed after within 200ms
  /// assertThat(future).failsWithin(Duration.ofMillis(200));
  /// ```
  ///
  /// @param timeout the maximum time to wait
  /// @return a new assertion instance on the future's exception.
  /// @throws AssertionError if the actual `CompletableFuture` is `null`.
  /// @throws AssertionError if the actual `CompletableFuture` succeeds within the given timeout.
  /// @since 3.18.0
  public WithThrowable failsWithin(Duration timeout) {
    return internalFailsWithin(timeout);
  }

  /// Checks that the future does not complete within the given time (by calling
  /// [java.util.concurrent.Future#get(long, TimeUnit)]) and returns the exception that caused the failure for further
  /// (exception) assertions, the exception can be any of [InterruptedException],
  /// [java.util.concurrent.ExecutionException], [java.util.concurrent.TimeoutException] or
  /// [java.util.concurrent.CancellationException].
  ///
  /// **WARNING**
  ///
  /// `failsWithin` does not fully integrate with soft assertions, if the future completes the test will fail
  /// immediately (the error is not collected as a soft assertion error), if the assertion succeeds the chained
  /// assertions are executed and any errors will be collected as a soft assertion errors.
  /// The rationale is that if we collect `failsWithin` error as a soft assertion error, the chained assertions would be
  /// executed but that does not make sense since there is no exception to check as the future has completed.
  ///
  /// Examples:
  /// ```java
  /// CompletableFuture<?> future = futureCompletingAfterMs(100);
  ///
  /// // assertion succeeds as the future is not completed after 50ms
  /// assertThat(future).failsWithin(50, TimeUnit.MILLISECONDS)
  ///                   .withThrowableOfType(TimeoutException.class)
  ///                   .withMessage(null);
  ///
  /// // fails as the future is completed after within 200ms
  /// assertThat(future).failsWithin(200, TimeUnit.MILLISECONDS);
  /// ```
  ///
  /// @param timeout the maximum time to wait
  /// @param unit the time unit
  /// @return a new assertion instance on the future's exception.
  /// @throws AssertionError if the actual `CompletableFuture` is `null`.
  /// @throws AssertionError if the actual `CompletableFuture` succeeds within the given timeout.
  /// @since 3.18.0
  public WithThrowable failsWithin(long timeout, TimeUnit unit) {
    return internalFailsWithin(timeout, unit);
  }

  private WithThrowable internalFailsWithin(Duration timeout) {
    Exception exception = futures.assertFailedWithin(info, actual, timeout);
    return new WithThrowable(exception);
  }

  private WithThrowable internalFailsWithin(long timeout, TimeUnit unit) {
    Exception exception = futures.assertFailedWithin(info, actual, timeout, unit);
    return new WithThrowable(exception);
  }

  /// Checks that the future completes exceptionally within the given time (by calling
  /// [java.util.concurrent.Future#get(long, TimeUnit)]) and returns the exception that caused the failure for further
  /// (exception) assertions. The exception can be [java.util.concurrent.ExecutionException] or
  /// [java.util.concurrent.CancellationException].
  ///
  /// Examples:
  /// ```java
  /// CompletableFuture<Void> completableFuture = futureThrowingExceptionAfterMs(100);
  ///
  /// // assertion fails as the future is not completed (neither successfully nor exceptionally) within 1 ms
  /// assertThat(completableFuture).completesExceptionallyWithin(1, MILLISECONDS);
  ///
  /// // assertion succeeds as after a longer wait the future is completed with the expected exception
  /// assertThat(completableFuture).completesExceptionallyWithin(200, MILLISECONDS)
  ///                              .withThrowableOfType(ExecutionException.class)
  ///                              .withMessageContaining("boom!");
  /// ```
  ///
  /// @param timeout the maximum duration to wait
  /// @return a new assertion instance on the future's exception.
  /// @throws AssertionError if the actual `CompletableFuture` is `null`.
  /// @throws AssertionError if the actual `CompletableFuture` succeeds or doesn't complete at all within the given
  ///           timeout.
  /// @since 3.27.0
  public WithThrowable completesExceptionallyWithin(Duration timeout) {
    return internalCompletesExceptionallyWithin(timeout);
  }

  /// Checks that the future completes exceptionally within the given time (by calling
  /// [java.util.concurrent.Future#get(long, TimeUnit)]) and returns the exception that caused the failure for further
  /// (exception) assertions. The exception can be [java.util.concurrent.ExecutionException] or
  /// [java.util.concurrent.CancellationException].
  ///
  /// Examples:
  /// ```java
  /// CompletableFuture<Void> completableFuture = futureThrowingExceptionAfterMs(100);
  ///
  /// // assertion fails as the future is not completed (neither successfully nor exceptionally) within 1 ms
  /// assertThat(completableFuture).completesExceptionallyWithin(Duration.ofMillis(1));
  ///
  /// // assertion succeeds as after a longer wait the future is completed with the expected exception
  /// assertThat(completableFuture).completesExceptionallyWithin(Duration.ofMillis(200))
  ///                              .withThrowableOfType(ExecutionException.class)
  ///                              .withMessageContaining("boom!");
  /// ```
  ///
  /// @param timeout the maximum time to wait
  /// @param unit the timeout unit
  /// @return a new assertion instance on the future's exception.
  /// @throws AssertionError if the actual `CompletableFuture` is `null`.
  /// @throws AssertionError if the actual `CompletableFuture` succeeds or doesn't complete at all within the given
  ///           timeout.
  /// @since 3.27.0
  public WithThrowable completesExceptionallyWithin(long timeout, TimeUnit unit) {
    return internalCompletesExceptionallyWithin(timeout, unit);
  }

  private WithThrowable internalCompletesExceptionallyWithin(Duration timeout) {
    Exception exception = futures.assertCompletedExceptionallyWithin(info, actual, timeout);
    return new WithThrowable(exception);
  }

  private WithThrowable internalCompletesExceptionallyWithin(long timeout, TimeUnit unit) {
    Exception exception = futures.assertCompletedExceptionallyWithin(info, actual, timeout, unit);
    return new WithThrowable(exception);
  }

}
