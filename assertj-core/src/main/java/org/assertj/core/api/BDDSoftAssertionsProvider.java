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

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.Period;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.time.temporal.Temporal;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Spliterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.DoublePredicate;
import java.util.function.IntPredicate;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import org.assertj.core.annotation.CheckReturnValue;

@CheckReturnValue
public interface BDDSoftAssertionsProvider extends Java6BDDSoftAssertionsProvider {

  /// Creates a new, proxied instance of a [PathAssert]
  ///
  /// @param actual the path
  /// @return the created assertion object
  default PathAssert then(Path actual) {
    return proxy(PathAssert.class, Path.class, actual);
  }

  /// Creates a new instance of [PathAssert]
  ///
  /// Use this over [#then(Path)] in case of ambiguous method resolution when the object under test
  /// implements several interfaces Assertj provides `then` for.
  ///
  /// @param actual the path to test
  /// @return the created assertion object
  /// @since 3.23.0
  default AbstractPathAssert<?> thenPath(Path actual) {
    return then(actual);
  }

  /// Create assertion for [Optional].
  ///
  /// @param actual the actual value.
  /// @param <VALUE> the type of the value contained in the [Optional].
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <VALUE> OptionalAssert<VALUE> then(Optional<VALUE> actual) {
    return proxy(OptionalAssert.class, Optional.class, actual);
  }

  /// Create assertion for [java.util.OptionalDouble].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OptionalDoubleAssert then(OptionalDouble actual) {
    return proxy(OptionalDoubleAssert.class, OptionalDouble.class, actual);
  }

  /// Create assertion for [java.util.OptionalInt].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OptionalIntAssert then(OptionalInt actual) {
    return proxy(OptionalIntAssert.class, OptionalInt.class, actual);
  }

  /// Create assertion for [java.util.OptionalLong].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OptionalLongAssert then(OptionalLong actual) {
    return proxy(OptionalLongAssert.class, OptionalLong.class, actual);
  }

  /// Create assertion for [java.util.regex.Matcher].
  ///
  /// @param actual the actual matcher
  /// @return the created assertion object.
  @CheckReturnValue
  default MatcherAssert then(Matcher actual) {
    return proxy(MatcherAssert.class, Matcher.class, actual);
  }

  /// Creates a new instance of [TemporalAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.26.1
  default TemporalAssert thenTemporal(Temporal actual) {
    return proxy(TemporalAssert.class, Temporal.class, actual);
  }

  /// Creates a new instance of [LocalDateAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default LocalDateAssert then(LocalDate actual) {
    return proxy(LocalDateAssert.class, LocalDate.class, actual);
  }

  /// Creates a new instance of [YearMonthAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.26.0
  default YearMonthAssert then(YearMonth actual) {
    return proxy(YearMonthAssert.class, YearMonth.class, actual);
  }

  /// Creates a new instance of [LocalDateTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default LocalDateTimeAssert then(LocalDateTime actual) {
    return proxy(LocalDateTimeAssert.class, LocalDateTime.class, actual);
  }

  /// Creates a new instance of [ZonedDateTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default ZonedDateTimeAssert then(ZonedDateTime actual) {
    return proxy(ZonedDateTimeAssert.class, ZonedDateTime.class, actual);
  }

  /// Creates a new instance of [LocalTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default LocalTimeAssert then(LocalTime actual) {
    return proxy(LocalTimeAssert.class, LocalTime.class, actual);
  }

  /// Creates a new instance of [OffsetTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OffsetTimeAssert then(OffsetTime actual) {
    return proxy(OffsetTimeAssert.class, OffsetTime.class, actual);
  }

  /// Creates a new instance of [OffsetDateTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OffsetDateTimeAssert then(OffsetDateTime actual) {
    return proxy(OffsetDateTimeAssert.class, OffsetDateTime.class, actual);
  }

  /// Creates a new instance of [InstantAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.7.0
  default InstantAssert then(Instant actual) {
    return proxy(InstantAssert.class, Instant.class, actual);
  }

  /// Creates a new instance of [DurationAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.15.0
  default DurationAssert then(Duration actual) {
    return proxy(DurationAssert.class, Duration.class, actual);
  }

  /// Creates a new instance of [PeriodAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  default PeriodAssert then(Period actual) {
    return proxy(PeriodAssert.class, Period.class, actual);
  }

  /// Create assertion for [java.util.concurrent.CompletableFuture].
  ///
  /// @param actual the actual value.
  /// @param <RESULT> the type of the value contained in the [java.util.concurrent.CompletableFuture].
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <RESULT> CompletableFutureAssert<RESULT> then(CompletableFuture<RESULT> actual) {
    return proxy(CompletableFutureAssert.class, CompletableFuture.class, actual);
  }

  /// Create assertion for [java.util.concurrent.CompletionStage] by converting it to a [CompletableFuture] and
  /// returning a [CompletableFutureAssert].
  ///
  /// If the given [java.util.concurrent.CompletionStage] is null, the [CompletableFuture] in the returned
  /// [CompletableFutureAssert] will also be null.
  ///
  /// @param actual the actual value.
  /// @param <RESULT> the type of the value contained in the [java.util.concurrent.CompletionStage].
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <RESULT> CompletableFutureAssert<RESULT> then(CompletionStage<RESULT> actual) {
    return proxy(CompletableFutureAssert.class, CompletionStage.class, actual);
  }

  /// Create assertion for [Predicate].
  ///
  /// @param actual the actual value.
  /// @param <T> the type of the value contained in the [Predicate].
  /// @return the created assertion object.
  /// @since 3.5.0
  @SuppressWarnings("unchecked")
  default <T> PredicateAssert<T> then(Predicate<T> actual) {
    return proxy(PredicateAssert.class, Predicate.class, actual);
  }

  /// Create assertion for [Predicate].
  ///
  /// Use this over [#then(Predicate)] in case of ambiguous method resolution when the object under test
  /// implements several interfaces Assertj provides `then` for.
  ///
  /// @param actual the actual value.
  /// @param <T> the type of the value contained in the [Predicate].
  /// @return the created assertion object.
  /// @since 3.23.0
  default <T> PredicateAssert<T> thenPredicate(Predicate<T> actual) {
    return then(actual);
  }

  /// Create assertion for [IntPredicate].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.5.0
  default IntPredicateAssert then(IntPredicate actual) {
    return proxy(IntPredicateAssert.class, IntPredicate.class, actual);
  }

  /// Create assertion for [DoublePredicate].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.5.0
  default DoublePredicateAssert then(DoublePredicate actual) {
    return proxy(DoublePredicateAssert.class, DoublePredicate.class, actual);
  }

  /// Create assertion for [DoublePredicate].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.5.0
  default LongPredicateAssert then(LongPredicate actual) {
    return proxy(LongPredicateAssert.class, LongPredicate.class, actual);
  }

  /// Creates a new instance of [ListAssert] from the given [Stream].
  ///
  /// **Be aware that to create the returned [ListAssert] the given the [Stream] is consumed so it won't be
  /// possible to use it again.** Calling multiple methods on the returned [ListAssert] is safe as it only
  /// interacts with the [List] built from the [Stream].
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual [Stream] value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <ELEMENT> AbstractListAssert<?, List<? extends ELEMENT>, ELEMENT, ObjectAssert<ELEMENT>> then(Stream<? extends ELEMENT> actual) {
    return proxy(ListAssert.class, Stream.class, actual);
  }

  /// Creates a new instance of [ListAssert] from the given [Stream].
  ///
  /// Use this over [#then(Stream)] in case of ambiguous method resolution when the object under test
  /// implements several interfaces Assertj provides `then` for.
  ///
  /// **Be aware that to create the returned [ListAssert] the given the [Stream] is consumed so it won't be
  /// possible to use it again.** Calling multiple methods on the returned [ListAssert] is safe as it only
  /// interacts with the [List] built from the [Stream].
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.23.0
  @SuppressWarnings("unchecked")
  default <ELEMENT> ListAssert<ELEMENT> thenStream(Stream<? extends ELEMENT> actual) {
    return proxy(ListAssert.class, Stream.class, actual);
  }

  /// Creates a new instance of [ListAssert] from the given [DoubleStream].
  ///
  /// **Be aware that to create the returned [ListAssert] the given the [DoubleStream] is consumed so it won't be
  /// possible to use it again.** Calling multiple methods on the returned [ListAssert] is safe as it only
  /// interacts with the [List] built from the [DoubleStream].
  ///
  /// @param actual the actual [DoubleStream] value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default AbstractListAssert<?, List<? extends Double>, Double, ObjectAssert<Double>> then(DoubleStream actual) {
    return proxy(ListAssert.class, DoubleStream.class, actual);
  }

  /// Creates a new instance of [ListAssert] from the given [LongStream].
  ///
  /// **Be aware that to create the returned [ListAssert] the given the [LongStream] is consumed so it won't be
  /// possible to use it again.** Calling multiple methods on the returned [ListAssert] is safe as it only
  /// interacts with the [List] built from the [LongStream].
  ///
  /// @param actual the actual [LongStream] value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default AbstractListAssert<?, List<? extends Long>, Long, ObjectAssert<Long>> then(LongStream actual) {
    return proxy(ListAssert.class, LongStream.class, actual);
  }

  /// Creates a new instance of [ListAssert] from the given [IntStream].
  ///
  /// **Be aware that to create the returned [ListAssert] the given the [IntStream] is consumed so it won't be
  /// possible to use it again.** Calling multiple methods on the returned [ListAssert] is safe as it only
  /// interacts with the [List] built from the [IntStream].
  ///
  /// @param actual the actual [IntStream] value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default AbstractListAssert<?, List<? extends Integer>, Integer, ObjectAssert<Integer>> then(IntStream actual) {
    return proxy(ListAssert.class, IntStream.class, actual);
  }

  /// Creates a new instance of [SpliteratorAssert] from the given [Spliterator].
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual [Spliterator] value.
  /// @return the created assertion object.
  /// @since 3.14.0
  @SuppressWarnings("unchecked")
  default <ELEMENT> SpliteratorAssert<ELEMENT> then(Spliterator<ELEMENT> actual) {
    return proxy(SpliteratorAssert.class, Spliterator.class, actual);
  }

  /// Create assertion for [LongAdder].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.16.0
  default LongAdderAssert then(LongAdder actual) {
    return proxy(LongAdderAssert.class, LongAdder.class, actual);
  }

}
