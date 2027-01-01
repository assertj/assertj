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
public interface StandardSoftAssertionsProvider extends Java6StandardSoftAssertionsProvider {

  /// Creates a new, proxied instance of a [PathAssert]
  ///
  /// @param actual the path
  /// @return the created assertion object
  default PathAssert assertThat(Path actual) {
    return proxy(PathAssert.class, Path.class, actual);
  }

  /// Creates a new, proxied instance of a [PathAssert]
  ///
  /// Use this over [#assertThat(Path)] in case of ambiguous method resolution when the object under test
  /// implements several interfaces Assertj provides `assertThat` for.
  ///
  /// @param actual the path to test
  /// @return the created assertion object
  /// @since 3.23.0
  default AbstractPathAssert<?> assertThatPath(Path actual) {
    return assertThat(actual);
  }

  /// Create assertion for [java.util.Optional].
  ///
  /// @param actual the actual value.
  /// @param <VALUE> the type of the value contained in the [java.util.Optional].
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <VALUE> OptionalAssert<VALUE> assertThat(Optional<VALUE> actual) {
    return proxy(OptionalAssert.class, Optional.class, actual);
  }

  /// Create assertion for [java.util.OptionalDouble].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OptionalDoubleAssert assertThat(OptionalDouble actual) {
    return proxy(OptionalDoubleAssert.class, OptionalDouble.class, actual);
  }

  /// Create assertion for [java.util.OptionalLong].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OptionalLongAssert assertThat(OptionalLong actual) {
    return proxy(OptionalLongAssert.class, OptionalLong.class, actual);
  }

  /// Create assertion for [java.util.regex.Matcher]
  ///
  /// @param actual the actual matcher
  /// @return the created assertion object.
  default MatcherAssert assertThat(Matcher actual) {
    return proxy(MatcherAssert.class, Matcher.class, actual);
  }

  /// Create assertion for [java.util.OptionalInt].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OptionalIntAssert assertThat(OptionalInt actual) {
    return proxy(OptionalIntAssert.class, OptionalInt.class, actual);
  }

  /// Creates a new instance of [LocalDateAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default LocalDateAssert assertThat(LocalDate actual) {
    return proxy(LocalDateAssert.class, LocalDate.class, actual);
  }

  /// Creates a new instance of [YearMonthAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.26.0
  default YearMonthAssert assertThat(YearMonth actual) {
    return proxy(YearMonthAssert.class, YearMonth.class, actual);
  }

  /// Creates a new instance of [LocalDateTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default LocalDateTimeAssert assertThat(LocalDateTime actual) {
    return proxy(LocalDateTimeAssert.class, LocalDateTime.class, actual);
  }

  /// Creates a new instance of [ZonedDateTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default ZonedDateTimeAssert assertThat(ZonedDateTime actual) {
    return proxy(ZonedDateTimeAssert.class, ZonedDateTime.class, actual);
  }

  /// Creates a new instance of [LocalTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default LocalTimeAssert assertThat(LocalTime actual) {
    return proxy(LocalTimeAssert.class, LocalTime.class, actual);
  }

  /// Creates a new instance of [OffsetTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OffsetTimeAssert assertThat(OffsetTime actual) {
    return proxy(OffsetTimeAssert.class, OffsetTime.class, actual);
  }

  /// Creates a new instance of [OffsetDateTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OffsetDateTimeAssert assertThat(OffsetDateTime actual) {
    return proxy(OffsetDateTimeAssert.class, OffsetDateTime.class, actual);
  }

  /// Creates a new instance of [InstantAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.7.0
  default InstantAssert assertThat(Instant actual) {
    return proxy(InstantAssert.class, Instant.class, actual);
  }

  /// Creates a new instance of [DurationAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.15.0
  default DurationAssert assertThat(Duration actual) {
    return proxy(DurationAssert.class, Duration.class, actual);
  }

  /// Creates a new instance of [PeriodAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  default PeriodAssert assertThat(Period actual) {
    return proxy(PeriodAssert.class, Period.class, actual);
  }

  /// Create assertion for [java.util.concurrent.CompletableFuture].
  ///
  /// @param actual the actual value.
  /// @param <RESULT> the type of the value contained in the [java.util.concurrent.CompletableFuture].
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <RESULT> CompletableFutureAssert<RESULT> assertThat(CompletableFuture<RESULT> actual) {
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
  default <RESULT> CompletableFutureAssert<RESULT> assertThat(CompletionStage<RESULT> actual) {
    return proxy(CompletableFutureAssert.class, CompletionStage.class, actual);
  }

  /// Create assertion for [Predicate].
  ///
  /// @param actual the actual value.
  /// @param <T> the type of the value contained in the [Predicate].
  /// @return the created assertion object.
  /// @since 3.5.0
  @SuppressWarnings("unchecked")
  default <T> PredicateAssert<T> assertThat(Predicate<T> actual) {
    return proxy(PredicateAssert.class, Predicate.class, actual);
  }

  /// Create assertion for [Predicate].
  ///
  /// Use this over [#assertThat(Iterable)] in case of ambiguous method resolution when the object under test
  /// implements several interfaces Assertj provides `assertThat` for.
  ///
  /// @param actual the actual value.
  /// @param <T> the type of the value contained in the [Predicate].
  /// @return the created assertion object.
  /// @since 3.23.0
  default <T> PredicateAssert<T> assertThatPredicate(Predicate<T> actual) {
    return assertThat(actual);
  }

  /// Create assertion for [IntPredicate].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.5.0
  default IntPredicateAssert assertThat(IntPredicate actual) {
    return proxy(IntPredicateAssert.class, IntPredicate.class, actual);
  }

  /// Create assertion for [DoublePredicate].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.5.0
  default DoublePredicateAssert assertThat(DoublePredicate actual) {
    return proxy(DoublePredicateAssert.class, DoublePredicate.class, actual);
  }

  /// Create assertion for [DoublePredicate].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.5.0
  default LongPredicateAssert assertThat(LongPredicate actual) {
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
  default <ELEMENT> AbstractListAssert<?, List<? extends ELEMENT>, ELEMENT, ObjectAssert<ELEMENT>> assertThat(Stream<? extends ELEMENT> actual) {
    return proxy(ListAssert.class, Stream.class, actual);
  }

  /// Creates a new instance of [ListAssert] from the given [Stream].
  ///
  /// Use this over [#assertThat(Stream)] in case of ambiguous method resolution when the object under test
  /// implements several interfaces Assertj provides `assertThat` for.
  ///
  /// **Be aware that to create the returned [ListAssert] the given the [Stream] is consumed so it won't be
  /// possible to use it again.** Calling multiple methods on the returned [ListAssert] is safe as it only
  /// interacts with the [List] built from the [Stream].
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.23.0
  default <ELEMENT> AbstractListAssert<?, List<? extends ELEMENT>, ELEMENT, ObjectAssert<ELEMENT>> assertThatStream(Stream<? extends ELEMENT> actual) {
    return assertThat(actual);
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
  default AbstractListAssert<?, List<? extends Double>, Double, ObjectAssert<Double>> assertThat(DoubleStream actual) {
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
  default AbstractListAssert<?, List<? extends Long>, Long, ObjectAssert<Long>> assertThat(LongStream actual) {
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
  default AbstractListAssert<?, List<? extends Integer>, Integer, ObjectAssert<Integer>> assertThat(IntStream actual) {
    return proxy(ListAssert.class, IntStream.class, actual);
  }

  /// Creates a new instance of [SpliteratorAssert] from the given [Spliterator].
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual [Spliterator] value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <ELEMENT> SpliteratorAssert<ELEMENT> assertThat(Spliterator<ELEMENT> actual) {
    return proxy(SpliteratorAssert.class, Spliterator.class, actual);
  }

  /// Create assertion for [LongAdder].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default LongAdderAssert assertThat(LongAdder actual) {
    return proxy(LongAdderAssert.class, LongAdder.class, actual);
  }

  /// Create assertion for [TemporalAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.26.1
  default TemporalAssert assertThatTemporal(Temporal actual) {
    return proxy(TemporalAssert.class, Temporal.class, actual);
  }

}
