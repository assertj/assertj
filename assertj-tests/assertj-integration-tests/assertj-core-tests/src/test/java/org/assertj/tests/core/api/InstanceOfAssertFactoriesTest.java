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

import static java.time.temporal.ChronoUnit.SECONDS;
import static java.util.concurrent.CompletableFuture.completedFuture;
import static org.assertj.core.api.Assertions.entry;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.InstanceOfAssertFactories.ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.ARRAY_2D;
import static org.assertj.core.api.InstanceOfAssertFactories.ATOMIC_BOOLEAN;
import static org.assertj.core.api.InstanceOfAssertFactories.ATOMIC_INTEGER;
import static org.assertj.core.api.InstanceOfAssertFactories.ATOMIC_INTEGER_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.ATOMIC_INTEGER_FIELD_UPDATER;
import static org.assertj.core.api.InstanceOfAssertFactories.ATOMIC_LONG;
import static org.assertj.core.api.InstanceOfAssertFactories.ATOMIC_LONG_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.ATOMIC_LONG_FIELD_UPDATER;
import static org.assertj.core.api.InstanceOfAssertFactories.ATOMIC_MARKABLE_REFERENCE;
import static org.assertj.core.api.InstanceOfAssertFactories.ATOMIC_REFERENCE;
import static org.assertj.core.api.InstanceOfAssertFactories.ATOMIC_REFERENCE_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.ATOMIC_REFERENCE_FIELD_UPDATER;
import static org.assertj.core.api.InstanceOfAssertFactories.ATOMIC_STAMPED_REFERENCE;
import static org.assertj.core.api.InstanceOfAssertFactories.BIG_DECIMAL;
import static org.assertj.core.api.InstanceOfAssertFactories.BIG_INTEGER;
import static org.assertj.core.api.InstanceOfAssertFactories.BOOLEAN;
import static org.assertj.core.api.InstanceOfAssertFactories.BOOLEAN_2D_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.BOOLEAN_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.BYTE;
import static org.assertj.core.api.InstanceOfAssertFactories.BYTE_2D_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.BYTE_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.CHARACTER;
import static org.assertj.core.api.InstanceOfAssertFactories.CHAR_2D_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.CHAR_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.CHAR_SEQUENCE;
import static org.assertj.core.api.InstanceOfAssertFactories.CLASS;
import static org.assertj.core.api.InstanceOfAssertFactories.COLLECTION;
import static org.assertj.core.api.InstanceOfAssertFactories.COMPLETABLE_FUTURE;
import static org.assertj.core.api.InstanceOfAssertFactories.COMPLETION_STAGE;
import static org.assertj.core.api.InstanceOfAssertFactories.DATE;
import static org.assertj.core.api.InstanceOfAssertFactories.DOUBLE;
import static org.assertj.core.api.InstanceOfAssertFactories.DOUBLE_2D_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.DOUBLE_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.DOUBLE_PREDICATE;
import static org.assertj.core.api.InstanceOfAssertFactories.DOUBLE_STREAM;
import static org.assertj.core.api.InstanceOfAssertFactories.DURATION;
import static org.assertj.core.api.InstanceOfAssertFactories.FILE;
import static org.assertj.core.api.InstanceOfAssertFactories.FLOAT;
import static org.assertj.core.api.InstanceOfAssertFactories.FLOAT_2D_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.FLOAT_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.FUTURE;
import static org.assertj.core.api.InstanceOfAssertFactories.HASH_SET;
import static org.assertj.core.api.InstanceOfAssertFactories.INPUT_STREAM;
import static org.assertj.core.api.InstanceOfAssertFactories.INSTANT;
import static org.assertj.core.api.InstanceOfAssertFactories.INTEGER;
import static org.assertj.core.api.InstanceOfAssertFactories.INT_2D_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.INT_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.INT_PREDICATE;
import static org.assertj.core.api.InstanceOfAssertFactories.INT_STREAM;
import static org.assertj.core.api.InstanceOfAssertFactories.ITERABLE;
import static org.assertj.core.api.InstanceOfAssertFactories.ITERATOR;
import static org.assertj.core.api.InstanceOfAssertFactories.LIST;
import static org.assertj.core.api.InstanceOfAssertFactories.LOCAL_DATE;
import static org.assertj.core.api.InstanceOfAssertFactories.LOCAL_DATE_TIME;
import static org.assertj.core.api.InstanceOfAssertFactories.LOCAL_TIME;
import static org.assertj.core.api.InstanceOfAssertFactories.LONG;
import static org.assertj.core.api.InstanceOfAssertFactories.LONG_2D_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.LONG_ADDER;
import static org.assertj.core.api.InstanceOfAssertFactories.LONG_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.LONG_PREDICATE;
import static org.assertj.core.api.InstanceOfAssertFactories.LONG_STREAM;
import static org.assertj.core.api.InstanceOfAssertFactories.MAP;
import static org.assertj.core.api.InstanceOfAssertFactories.MATCHER;
import static org.assertj.core.api.InstanceOfAssertFactories.OFFSET_DATE_TIME;
import static org.assertj.core.api.InstanceOfAssertFactories.OFFSET_TIME;
import static org.assertj.core.api.InstanceOfAssertFactories.OPTIONAL;
import static org.assertj.core.api.InstanceOfAssertFactories.OPTIONAL_DOUBLE;
import static org.assertj.core.api.InstanceOfAssertFactories.OPTIONAL_INT;
import static org.assertj.core.api.InstanceOfAssertFactories.OPTIONAL_LONG;
import static org.assertj.core.api.InstanceOfAssertFactories.PATH;
import static org.assertj.core.api.InstanceOfAssertFactories.PERIOD;
import static org.assertj.core.api.InstanceOfAssertFactories.PREDICATE;
import static org.assertj.core.api.InstanceOfAssertFactories.SET;
import static org.assertj.core.api.InstanceOfAssertFactories.SHORT;
import static org.assertj.core.api.InstanceOfAssertFactories.SHORT_2D_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.SHORT_ARRAY;
import static org.assertj.core.api.InstanceOfAssertFactories.SPLITERATOR;
import static org.assertj.core.api.InstanceOfAssertFactories.SQL_EXCEPTION;
import static org.assertj.core.api.InstanceOfAssertFactories.STREAM;
import static org.assertj.core.api.InstanceOfAssertFactories.STRING;
import static org.assertj.core.api.InstanceOfAssertFactories.STRING_BUFFER;
import static org.assertj.core.api.InstanceOfAssertFactories.STRING_BUILDER;
import static org.assertj.core.api.InstanceOfAssertFactories.TEMPORAL;
import static org.assertj.core.api.InstanceOfAssertFactories.THROWABLE;
import static org.assertj.core.api.InstanceOfAssertFactories.URI_TYPE;
import static org.assertj.core.api.InstanceOfAssertFactories.URL_TYPE;
import static org.assertj.core.api.InstanceOfAssertFactories.YEAR_MONTH;
import static org.assertj.core.api.InstanceOfAssertFactories.ZONED_DATE_TIME;
import static org.assertj.core.api.InstanceOfAssertFactories.array;
import static org.assertj.core.api.InstanceOfAssertFactories.array2D;
import static org.assertj.core.api.InstanceOfAssertFactories.atomicIntegerFieldUpdater;
import static org.assertj.core.api.InstanceOfAssertFactories.atomicLongFieldUpdater;
import static org.assertj.core.api.InstanceOfAssertFactories.atomicMarkableReference;
import static org.assertj.core.api.InstanceOfAssertFactories.atomicReference;
import static org.assertj.core.api.InstanceOfAssertFactories.atomicReferenceArray;
import static org.assertj.core.api.InstanceOfAssertFactories.atomicReferenceFieldUpdater;
import static org.assertj.core.api.InstanceOfAssertFactories.atomicStampedReference;
import static org.assertj.core.api.InstanceOfAssertFactories.collection;
import static org.assertj.core.api.InstanceOfAssertFactories.comparable;
import static org.assertj.core.api.InstanceOfAssertFactories.completableFuture;
import static org.assertj.core.api.InstanceOfAssertFactories.completionStage;
import static org.assertj.core.api.InstanceOfAssertFactories.future;
import static org.assertj.core.api.InstanceOfAssertFactories.hashSet;
import static org.assertj.core.api.InstanceOfAssertFactories.iterable;
import static org.assertj.core.api.InstanceOfAssertFactories.iterator;
import static org.assertj.core.api.InstanceOfAssertFactories.list;
import static org.assertj.core.api.InstanceOfAssertFactories.map;
import static org.assertj.core.api.InstanceOfAssertFactories.optional;
import static org.assertj.core.api.InstanceOfAssertFactories.predicate;
import static org.assertj.core.api.InstanceOfAssertFactories.set;
import static org.assertj.core.api.InstanceOfAssertFactories.spliterator;
import static org.assertj.core.api.InstanceOfAssertFactories.sqlException;
import static org.assertj.core.api.InstanceOfAssertFactories.stream;
import static org.assertj.core.api.InstanceOfAssertFactories.throwable;
import static org.assertj.core.api.InstanceOfAssertFactories.type;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.sql.SQLException;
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
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Set;
import java.util.Spliterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.concurrent.atomic.AtomicLongFieldUpdater;
import java.util.concurrent.atomic.AtomicMarkableReference;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;
import java.util.concurrent.atomic.AtomicStampedReference;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.DoublePredicate;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import org.assertj.core.api.AbstractBigDecimalAssert;
import org.assertj.core.api.AbstractBigIntegerAssert;
import org.assertj.core.api.AbstractBooleanArrayAssert;
import org.assertj.core.api.AbstractBooleanAssert;
import org.assertj.core.api.AbstractByteArrayAssert;
import org.assertj.core.api.AbstractByteAssert;
import org.assertj.core.api.AbstractCharArrayAssert;
import org.assertj.core.api.AbstractCharSequenceAssert;
import org.assertj.core.api.AbstractCharacterAssert;
import org.assertj.core.api.AbstractCollectionAssert;
import org.assertj.core.api.AbstractComparableAssert;
import org.assertj.core.api.AbstractDateAssert;
import org.assertj.core.api.AbstractDoubleArrayAssert;
import org.assertj.core.api.AbstractDoubleAssert;
import org.assertj.core.api.AbstractDurationAssert;
import org.assertj.core.api.AbstractFileAssert;
import org.assertj.core.api.AbstractFloatArrayAssert;
import org.assertj.core.api.AbstractFloatAssert;
import org.assertj.core.api.AbstractInputStreamAssert;
import org.assertj.core.api.AbstractInstantAssert;
import org.assertj.core.api.AbstractIntArrayAssert;
import org.assertj.core.api.AbstractIntegerAssert;
import org.assertj.core.api.AbstractLocalDateAssert;
import org.assertj.core.api.AbstractLocalDateTimeAssert;
import org.assertj.core.api.AbstractLocalTimeAssert;
import org.assertj.core.api.AbstractLongArrayAssert;
import org.assertj.core.api.AbstractLongAssert;
import org.assertj.core.api.AbstractOffsetDateTimeAssert;
import org.assertj.core.api.AbstractOffsetTimeAssert;
import org.assertj.core.api.AbstractPathAssert;
import org.assertj.core.api.AbstractPeriodAssert;
import org.assertj.core.api.AbstractShortArrayAssert;
import org.assertj.core.api.AbstractShortAssert;
import org.assertj.core.api.AbstractStringAssert;
import org.assertj.core.api.AbstractThrowableAssert;
import org.assertj.core.api.AbstractUriAssert;
import org.assertj.core.api.AbstractUrlAssert;
import org.assertj.core.api.AbstractYearMonthAssert;
import org.assertj.core.api.AbstractZonedDateTimeAssert;
import org.assertj.core.api.AssertFactory.ValueProvider;
import org.assertj.core.api.AtomicBooleanAssert;
import org.assertj.core.api.AtomicIntegerArrayAssert;
import org.assertj.core.api.AtomicIntegerAssert;
import org.assertj.core.api.AtomicIntegerFieldUpdaterAssert;
import org.assertj.core.api.AtomicLongArrayAssert;
import org.assertj.core.api.AtomicLongAssert;
import org.assertj.core.api.AtomicLongFieldUpdaterAssert;
import org.assertj.core.api.AtomicMarkableReferenceAssert;
import org.assertj.core.api.AtomicReferenceArrayAssert;
import org.assertj.core.api.AtomicReferenceAssert;
import org.assertj.core.api.AtomicReferenceFieldUpdaterAssert;
import org.assertj.core.api.AtomicStampedReferenceAssert;
import org.assertj.core.api.Boolean2DArrayAssert;
import org.assertj.core.api.Byte2DArrayAssert;
import org.assertj.core.api.Char2DArrayAssert;
import org.assertj.core.api.ClassAssert;
import org.assertj.core.api.CompletableFutureAssert;
import org.assertj.core.api.Double2DArrayAssert;
import org.assertj.core.api.DoublePredicateAssert;
import org.assertj.core.api.Float2DArrayAssert;
import org.assertj.core.api.FutureAssert;
import org.assertj.core.api.HashSetAssert;
import org.assertj.core.api.Int2DArrayAssert;
import org.assertj.core.api.IntPredicateAssert;
import org.assertj.core.api.IterableAssert;
import org.assertj.core.api.IteratorAssert;
import org.assertj.core.api.ListAssert;
import org.assertj.core.api.Long2DArrayAssert;
import org.assertj.core.api.LongAdderAssert;
import org.assertj.core.api.LongPredicateAssert;
import org.assertj.core.api.MapAssert;
import org.assertj.core.api.MatcherAssert;
import org.assertj.core.api.Object2DArrayAssert;
import org.assertj.core.api.ObjectArrayAssert;
import org.assertj.core.api.ObjectAssert;
import org.assertj.core.api.OptionalAssert;
import org.assertj.core.api.OptionalDoubleAssert;
import org.assertj.core.api.OptionalIntAssert;
import org.assertj.core.api.OptionalLongAssert;
import org.assertj.core.api.PredicateAssert;
import org.assertj.core.api.Short2DArrayAssert;
import org.assertj.core.api.SpliteratorAssert;
import org.assertj.core.api.TemporalAssert;
import org.assertj.core.util.Lists;
import org.assertj.core.util.Sets;
import org.assertj.core.util.Strings;
import org.assertj.tests.core.testkit.RecordingValueProvider;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.core.ResolvableType;
import org.springframework.core.convert.TypeDescriptor;
import org.springframework.core.convert.support.DefaultConversionService;

/**
 * @author Stefano Cordio
 */
class InstanceOfAssertFactoriesTest {

  private static final DefaultConversionService SPRING_CONVERSION_SERVICE = new DefaultConversionService();

  @Nested
  class Predicate_Factory {

    private final Object actual = (Predicate<Object>) Objects::isNull;

    @Test
    void createAssert() {
      // WHEN
      PredicateAssert<Object> result = PREDICATE.createAssert(actual);
      // THEN
      result.accepts((Object) null);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      PredicateAssert<Object> result = PREDICATE.createAssert(valueProvider);
      // THEN
      result.accepts((Object) null);
      valueProvider.verifyRequestedParameterizedType(Predicate.class, Object.class);
    }

  }

  @Nested
  class Predicate_Typed_Factory {

    private final Object actual = (Predicate<String>) Strings::isNullOrEmpty;

    @Test
    void createAssert() {
      // WHEN
      PredicateAssert<String> result = predicate(String.class).createAssert(actual);
      // THEN
      result.accepts("");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      PredicateAssert<String> result = predicate(String.class).createAssert(valueProvider);
      // THEN
      result.accepts("");
      valueProvider.verifyRequestedParameterizedType(Predicate.class, String.class);
    }

  }

  @Nested
  class IntPredicate_Factory {

    private final Object actual = (IntPredicate) i -> i == 0;

    @Test
    void createAssert() {
      // WHEN
      IntPredicateAssert result = INT_PREDICATE.createAssert(actual);
      // THEN
      result.accepts(0);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      IntPredicateAssert result = INT_PREDICATE.createAssert(valueProvider);
      // THEN
      result.accepts(0);
      valueProvider.verifyRequestedType(IntPredicate.class);
    }

  }

  @Nested
  class LongPredicate_Factory {

    private final Object actual = (LongPredicate) l -> l == 0L;

    @Test
    void createAssert() {
      // WHEN
      LongPredicateAssert result = LONG_PREDICATE.createAssert(actual);
      // THEN
      result.accepts(0L);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      LongPredicateAssert result = LONG_PREDICATE.createAssert(valueProvider);
      // THEN
      result.accepts(0L);
      valueProvider.verifyRequestedType(LongPredicate.class);
    }

  }

  @Nested
  class DoublePredicate_Factory {

    private final Object actual = (DoublePredicate) d -> d == 0.0;

    @Test
    void createAssert() {
      // WHEN
      DoublePredicateAssert result = DOUBLE_PREDICATE.createAssert(actual);
      // THEN
      result.accepts(0.0);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      DoublePredicateAssert result = DOUBLE_PREDICATE.createAssert(valueProvider);
      // THEN
      result.accepts(0.0);
      valueProvider.verifyRequestedType(DoublePredicate.class);
    }

  }

  @Nested
  class CompletableFuture_Factory {

    private final Object actual = completedFuture("done");

    @Test
    void createAssert() {
      // WHEN
      CompletableFutureAssert<Object> result = COMPLETABLE_FUTURE.createAssert(actual);
      // THEN
      result.isDone();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      CompletableFutureAssert<Object> result = COMPLETABLE_FUTURE.createAssert(valueProvider);
      // THEN
      result.isDone();
      valueProvider.verifyRequestedParameterizedType(CompletableFuture.class, Object.class);
    }

  }

  @Nested
  class CompletableFuture_Typed_Factory {

    private final Object actual = completedFuture("done");

    @Test
    void createAssert() {
      // WHEN
      CompletableFutureAssert<String> result = completableFuture(String.class).createAssert(actual);
      // THEN
      result.isDone();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      CompletableFutureAssert<String> result = completableFuture(String.class).createAssert(valueProvider);
      // THEN
      result.isDone();
      valueProvider.verifyRequestedParameterizedType(CompletableFuture.class, String.class);
    }

  }

  @Nested
  class CompletionStage_Factory {

    private final Object actual = completedFuture("done");

    @Test
    void createAssert() {
      // WHEN
      CompletableFutureAssert<Object> result = COMPLETION_STAGE.createAssert(actual);
      // THEN
      result.isDone();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      CompletableFutureAssert<Object> result = COMPLETION_STAGE.createAssert(valueProvider);
      // THEN
      result.isDone();
      valueProvider.verifyRequestedParameterizedType(CompletionStage.class, Object.class);
    }

  }

  @Nested
  class CompletionStage_Typed_Factory {

    private final Object actual = completedFuture("done");

    @Test
    void createAssert() {
      // WHEN
      CompletableFutureAssert<String> result = completionStage(String.class).createAssert(actual);
      // THEN
      result.isDone();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      CompletableFutureAssert<String> result = completionStage(String.class).createAssert(valueProvider);
      // THEN
      result.isDone();
      valueProvider.verifyRequestedParameterizedType(CompletionStage.class, String.class);
    }

  }

  @Nested
  class Optional_Factory {

    private final Object actual = Optional.of("something");

    @Test
    void createAssert() {
      // WHEN
      OptionalAssert<Object> result = OPTIONAL.createAssert(actual);
      // THEN
      result.isPresent();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      OptionalAssert<Object> result = OPTIONAL.createAssert(valueProvider);
      // THEN
      result.isPresent();
      valueProvider.verifyRequestedParameterizedType(Optional.class, Object.class);
    }

  }

  @Nested
  class Optional_Typed_Factory {

    private final Object actual = Optional.of("something");

    @Test
    void createAssert() {
      // WHEN
      OptionalAssert<String> result = optional(String.class).createAssert(actual);
      // THEN
      result.isPresent();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      OptionalAssert<String> result = optional(String.class).createAssert(valueProvider);
      // THEN
      result.isPresent();
      valueProvider.verifyRequestedParameterizedType(Optional.class, String.class);
    }

  }

  @Nested
  class OptionalDouble_Factory {

    private final Object actual = OptionalDouble.of(0.0);

    @Test
    void createAssert() {
      // WHEN
      OptionalDoubleAssert result = OPTIONAL_DOUBLE.createAssert(actual);
      // THEN
      result.isPresent();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      OptionalDoubleAssert result = OPTIONAL_DOUBLE.createAssert(valueProvider);
      // THEN
      result.isPresent();
      valueProvider.verifyRequestedType(OptionalDouble.class);
    }

  }

  @Nested
  class OptionalInt_Factory {

    private final Object actual = OptionalInt.of(0);

    @Test
    void createAssert() {
      // WHEN
      OptionalIntAssert result = OPTIONAL_INT.createAssert(actual);
      // THEN
      result.isPresent();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      OptionalIntAssert result = OPTIONAL_INT.createAssert(valueProvider);
      // THEN
      result.isPresent();
      valueProvider.verifyRequestedType(OptionalInt.class);
    }

  }

  @Nested
  class OptionalLong_Factory {

    private final Object actual = OptionalLong.of(0L);

    @Test
    void createAssert() {
      // WHEN
      OptionalLongAssert result = OPTIONAL_LONG.createAssert(actual);
      // THEN
      result.isPresent();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      OptionalLongAssert result = OPTIONAL_LONG.createAssert(valueProvider);
      // THEN
      result.isPresent();
      valueProvider.verifyRequestedType(OptionalLong.class);
    }

  }

  @Nested
  class Matcher_Factory {

    private final Object actual = Pattern.compile("a*").matcher("aaa");

    @Test
    void createAssert() {
      // WHEN
      MatcherAssert result = MATCHER.createAssert(actual);
      // THEN
      result.matches();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      MatcherAssert result = MATCHER.createAssert(valueProvider);
      // THEN
      result.matches();
      valueProvider.verifyRequestedType(Matcher.class);
    }

  }

  @Nested
  class BigDecimal_Factory {

    private final Object actual = BigDecimal.valueOf(0.0);

    @Test
    void createAssert() {
      // WHEN
      AbstractBigDecimalAssert<?> result = BIG_DECIMAL.createAssert(actual);
      // THEN
      result.isEqualTo("0.0");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractBigDecimalAssert<?> result = BIG_DECIMAL.createAssert(valueProvider);
      // THEN
      result.isEqualTo("0.0");
      valueProvider.verifyRequestedType(BigDecimal.class);
    }

  }

  @Nested
  class BigInteger_Factory {

    private final Object actual = BigInteger.valueOf(0L);

    @Test
    void createAssert() {
      // WHEN
      AbstractBigIntegerAssert<?> result = BIG_INTEGER.createAssert(actual);
      // THEN
      result.isEqualTo(0L);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractBigIntegerAssert<?> result = BIG_INTEGER.createAssert(valueProvider);
      // THEN
      result.isEqualTo(0L);
      valueProvider.verifyRequestedType(BigInteger.class);
    }

  }

  @Nested
  class URI_Factory {

    private final Object actual = URI.create("http://localhost");

    @Test
    void createAssert() {
      // WHEN
      AbstractUriAssert<?> result = URI_TYPE.createAssert(actual);
      // THEN
      result.hasHost("localhost");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractUriAssert<?> result = URI_TYPE.createAssert(valueProvider);
      // THEN
      result.hasHost("localhost");
      valueProvider.verifyRequestedType(URI.class);
    }

  }

  @Nested
  class URL_Factory {

    private final Object actual = URI.create("http://localhost").toURL();

    URL_Factory() throws MalformedURLException {}

    @Test
    void createAssert() {
      // WHEN
      AbstractUrlAssert<?> result = URL_TYPE.createAssert(actual);
      // THEN
      result.hasHost("localhost");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractUrlAssert<?> result = URL_TYPE.createAssert(valueProvider);
      // THEN
      result.hasHost("localhost");
      valueProvider.verifyRequestedType(URL.class);
    }

  }

  @Nested
  class Boolean_Factory {

    private final Object actual = true;

    @Test
    void createAssert() {
      // WHEN
      AbstractBooleanAssert<?> result = BOOLEAN.createAssert(actual);
      // THEN
      result.isTrue();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractBooleanAssert<?> result = BOOLEAN.createAssert(valueProvider);
      // THEN
      result.isTrue();
      valueProvider.verifyRequestedType(Boolean.class);
    }

  }

  @Nested
  class Boolean_Array_Factory {

    private final Object actual = new boolean[] { true, false };

    @Test
    void createAssert() {
      // WHEN
      AbstractBooleanArrayAssert<?> result = BOOLEAN_ARRAY.createAssert(actual);
      // THEN
      result.containsExactly(true, false);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractBooleanArrayAssert<?> result = BOOLEAN_ARRAY.createAssert(valueProvider);
      // THEN
      result.containsExactly(true, false);
      valueProvider.verifyRequestedType(boolean[].class);
    }

  }

  @Nested
  class Boolean_2D_Array_Factory {

    private final Object actual = new boolean[][] { { true, false }, { false, true } };

    @Test
    void createAssert() {
      // WHEN
      Boolean2DArrayAssert result = BOOLEAN_2D_ARRAY.createAssert(actual);
      // THEN
      result.hasDimensions(2, 2);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      Boolean2DArrayAssert result = BOOLEAN_2D_ARRAY.createAssert(valueProvider);
      // THEN
      result.hasDimensions(2, 2);
      valueProvider.verifyRequestedType(boolean[][].class);
    }

  }

  @Nested
  class Byte_Factory {

    private final Object actual = (byte) 0;

    @Test
    void createAssert() {
      // WHEN
      AbstractByteAssert<?> result = BYTE.createAssert(actual);
      // THEN
      result.isEqualTo((byte) 0);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractByteAssert<?> result = BYTE.createAssert(valueProvider);
      // THEN
      result.isEqualTo((byte) 0);
      valueProvider.verifyRequestedType(Byte.class);
    }

  }

  @Nested
  class Byte_Array_Factory {

    private final Object actual = new byte[] { 0, 1 };

    @Test
    void createAssert() {
      // WHEN
      AbstractByteArrayAssert<?> result = BYTE_ARRAY.createAssert(actual);
      // THEN
      result.containsExactly(0, 1);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractByteArrayAssert<?> result = BYTE_ARRAY.createAssert(valueProvider);
      // THEN
      result.containsExactly(0, 1);
      valueProvider.verifyRequestedType(byte[].class);
    }

  }

  @Nested
  class Byte_2D_Array_Factory {

    private final Object actual = new byte[][] { { 0, 1 }, { 2, 3 } };

    @Test
    void createAssert() {
      // WHEN
      Byte2DArrayAssert result = BYTE_2D_ARRAY.createAssert(actual);
      // THEN
      result.hasDimensions(2, 2);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      Byte2DArrayAssert result = BYTE_2D_ARRAY.createAssert(valueProvider);
      // THEN
      result.hasDimensions(2, 2);
      valueProvider.verifyRequestedType(byte[][].class);
    }

  }

  @Nested
  class Character_Factory {

    private final Object actual = 'a';

    @Test
    void createAssert() {
      // WHEN
      AbstractCharacterAssert<?> result = CHARACTER.createAssert(actual);
      // THEN
      result.isLowerCase();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractCharacterAssert<?> result = CHARACTER.createAssert(valueProvider);
      // THEN
      result.isLowerCase();
      valueProvider.verifyRequestedType(Character.class);
    }

  }

  @Nested
  class Char_Array_Factory {

    private final Object actual = new char[] { 'a', 'b' };

    @Test
    void createAssert() {
      // WHEN
      AbstractCharArrayAssert<?> result = CHAR_ARRAY.createAssert(actual);
      // THEN
      result.doesNotHaveDuplicates();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractCharArrayAssert<?> result = CHAR_ARRAY.createAssert(valueProvider);
      // THEN
      result.doesNotHaveDuplicates();
      valueProvider.verifyRequestedType(char[].class);
    }

  }

  @Nested
  class Char_2D_Array_Factory {

    private final Object actual = new char[][] { { 'a', 'b' }, { 'c', 'd' } };

    @Test
    void createAssert() {
      // WHEN
      Char2DArrayAssert result = CHAR_2D_ARRAY.createAssert(actual);
      // THEN
      result.hasDimensions(2, 2);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      Char2DArrayAssert result = CHAR_2D_ARRAY.createAssert(valueProvider);
      // THEN
      result.hasDimensions(2, 2);
      valueProvider.verifyRequestedType(char[][].class);
    }

  }

  @Nested
  class Class_Factory {

    private final Object actual = Function.class;

    @Test
    void createAssert() {
      // WHEN
      ClassAssert result = CLASS.createAssert(actual);
      // THEN
      result.hasAnnotations(FunctionalInterface.class);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      ClassAssert result = CLASS.createAssert(valueProvider);
      // THEN
      result.hasAnnotations(FunctionalInterface.class);
      valueProvider.verifyRequestedType(Class.class);
    }

  }

  @Nested
  @TestInstance(PER_CLASS)
  class Double_Factory {

    private final Object actual = 0.0;

    @Test
    void createAssert() {
      // WHEN
      AbstractDoubleAssert<?> result = DOUBLE.createAssert(actual);
      // THEN
      result.isZero();
    }

    @ParameterizedTest
    @MethodSource("valueProviders")
    void createAssert_with_ValueProvider(ValueProvider<?> delegate) {
      // GIVEN
      var valueProvider = new RecordingValueProvider(delegate);
      // WHEN
      AbstractDoubleAssert<?> result = DOUBLE.createAssert(valueProvider);
      // THEN
      result.isZero();
      valueProvider.verifyRequestedType(Double.class);
    }

    private Stream<ValueProvider<?>> valueProviders() {
      return Stream.of(type -> actual,
                       type -> convert("0.0", type));
    }

  }

  @Nested
  class Double_Array_Factory {

    private final Object actual = new double[] { 0.0, 1.0 };

    @Test
    void createAssert() {
      // WHEN
      AbstractDoubleArrayAssert<?> result = DOUBLE_ARRAY.createAssert(actual);
      // THEN
      result.containsExactly(0.0, 1.0);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractDoubleArrayAssert<?> result = DOUBLE_ARRAY.createAssert(valueProvider);
      // THEN
      result.containsExactly(0.0, 1.0);
      valueProvider.verifyRequestedType(double[].class);
    }

  }

  @Nested
  class Double_2D_Array_Factory {

    private final Object actual = new double[][] { { 0.0, 1.0 }, { 2.0, 3.0 } };

    @Test
    void createAssert() {
      // WHEN
      Double2DArrayAssert result = DOUBLE_2D_ARRAY.createAssert(actual);
      // THEN
      result.hasDimensions(2, 2);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      Double2DArrayAssert result = DOUBLE_2D_ARRAY.createAssert(valueProvider);
      // THEN
      result.hasDimensions(2, 2);
      valueProvider.verifyRequestedType(double[][].class);
    }

  }

  @Nested
  class File_Factory {

    private final Object actual = new File("non-existing-file");

    @Test
    void createAssert() {
      // WHEN
      AbstractFileAssert<?> result = FILE.createAssert(actual);
      // THEN
      result.doesNotExist();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractFileAssert<?> result = FILE.createAssert(valueProvider);
      // THEN
      result.doesNotExist();
      valueProvider.verifyRequestedType(File.class);
    }

  }

  @Nested
  class Future_Factory {

    private final Object actual = new CompletableFuture<>();

    @Test
    void createAssert() {
      // WHEN
      FutureAssert<Object> result = FUTURE.createAssert(actual);
      // THEN
      result.isNotDone();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      FutureAssert<Object> result = FUTURE.createAssert(valueProvider);
      // THEN
      result.isNotDone();
      valueProvider.verifyRequestedParameterizedType(Future.class, Object.class);
    }

  }

  @Nested
  class Future_Typed_Factory {

    private final Object actual = new CompletableFuture<>();

    @Test
    void createAssert() {
      // WHEN
      FutureAssert<String> result = future(String.class).createAssert(actual);
      // THEN
      result.isNotDone();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      FutureAssert<String> result = future(String.class).createAssert(valueProvider);
      // THEN
      result.isNotDone();
      valueProvider.verifyRequestedParameterizedType(Future.class, String.class);
    }

  }

  @Nested
  class InputStream_Factory {

    private final Object actual = new ByteArrayInputStream("stream".getBytes());

    @Test
    void createAssert() {
      // WHEN
      AbstractInputStreamAssert<?, ?> result = INPUT_STREAM.createAssert(actual);
      // THEN
      result.hasContent("stream");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractInputStreamAssert<?, ?> result = INPUT_STREAM.createAssert(valueProvider);
      // THEN
      result.hasContent("stream");
      valueProvider.verifyRequestedType(InputStream.class);
    }

  }

  @Nested
  class Float_Factory {

    private final Object actual = 0.0f;

    @Test
    void createAssert() {
      // WHEN
      AbstractFloatAssert<?> result = FLOAT.createAssert(actual);
      // THEN
      result.isZero();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractFloatAssert<?> result = FLOAT.createAssert(valueProvider);
      // THEN
      result.isZero();
      valueProvider.verifyRequestedType(Float.class);
    }

  }

  @Nested
  class Float_Array_Factory {

    private final Object actual = new float[] { 0.0f, 1.0f };

    @Test
    void createAssert() {
      // WHEN
      AbstractFloatArrayAssert<?> result = FLOAT_ARRAY.createAssert(actual);
      // THEN
      result.containsExactly(0.0f, 1.0f);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractFloatArrayAssert<?> result = FLOAT_ARRAY.createAssert(valueProvider);
      // THEN
      result.containsExactly(0.0f, 1.0f);
      valueProvider.verifyRequestedType(float[].class);
    }

  }

  @Nested
  class Float_2D_Array_Factory {

    private final Object actual = new float[][] { { 0.0f, 1.0f }, { 2.0f, 3.0f } };

    @Test
    void createAssert() {
      // WHEN
      Float2DArrayAssert result = FLOAT_2D_ARRAY.createAssert(actual);
      // THEN
      result.hasDimensions(2, 2);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      Float2DArrayAssert result = FLOAT_2D_ARRAY.createAssert(valueProvider);
      // THEN
      result.hasDimensions(2, 2);
      valueProvider.verifyRequestedType(float[][].class);
    }

  }

  @Nested
  @TestInstance(PER_CLASS)
  class Integer_Factory {

    private final Object actual = 0;

    @Test
    void createAssert() {
      // WHEN
      AbstractIntegerAssert<?> result = INTEGER.createAssert(actual);
      // THEN
      result.isZero();
    }

    @ParameterizedTest
    @MethodSource("valueProviders")
    void createAssert_with_ValueProvider(ValueProvider<?> delegate) {
      // GIVEN
      var valueProvider = new RecordingValueProvider(delegate);
      // WHEN
      AbstractIntegerAssert<?> result = INTEGER.createAssert(valueProvider);
      // THEN
      result.isZero();
      valueProvider.verifyRequestedType(Integer.class);
    }

    private Stream<ValueProvider<?>> valueProviders() {
      return Stream.of(type -> actual,
                       type -> convert("0", type));
    }

  }

  @Nested
  class Int_Array_Factory {

    private final Object actual = new int[] { 0, 1 };

    @Test
    void createAssert() {
      // WHEN
      AbstractIntArrayAssert<?> result = INT_ARRAY.createAssert(actual);
      // THEN
      result.containsExactly(0, 1);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractIntArrayAssert<?> result = INT_ARRAY.createAssert(valueProvider);
      // THEN
      result.containsExactly(0, 1);
      valueProvider.verifyRequestedType(int[].class);
    }

  }

  @Nested
  class Int_2D_Array_Factory {

    private final Object actual = new int[][] { { 0, 1 }, { 2, 3 } };

    @Test
    void createAssert() {
      // WHEN
      Int2DArrayAssert result = INT_2D_ARRAY.createAssert(actual);
      // THEN
      result.hasDimensions(2, 2);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      Int2DArrayAssert result = INT_2D_ARRAY.createAssert(valueProvider);
      // THEN
      result.hasDimensions(2, 2);
      valueProvider.verifyRequestedType(int[][].class);
    }

  }

  @Nested
  class Long_Factory {

    private final Object actual = 0L;

    @Test
    void createAssert() {
      // WHEN
      AbstractLongAssert<?> result = LONG.createAssert(actual);
      // THEN
      result.isZero();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractLongAssert<?> result = LONG.createAssert(valueProvider);
      // THEN
      result.isZero();
      valueProvider.verifyRequestedType(Long.class);
    }

  }

  @Nested
  class Long_Array_Factory {

    private final Object actual = new long[] { 0L, 1L };

    @Test
    void createAssert() {
      // WHEN
      AbstractLongArrayAssert<?> result = LONG_ARRAY.createAssert(actual);
      // THEN
      result.containsExactly(0L, 1L);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractLongArrayAssert<?> result = LONG_ARRAY.createAssert(valueProvider);
      // THEN
      result.containsExactly(0L, 1L);
      valueProvider.verifyRequestedType(long[].class);
    }

  }

  @Nested
  class Long_2D_Array_Factory {

    private final Object actual = new long[][] { { 0L, 1L }, { 2L, 3L } };

    @Test
    void createAssert() {
      // WHEN
      Long2DArrayAssert result = LONG_2D_ARRAY.createAssert(actual);
      // THEN
      result.hasDimensions(2, 2);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      Long2DArrayAssert result = LONG_2D_ARRAY.createAssert(valueProvider);
      // THEN
      result.hasDimensions(2, 2);
      valueProvider.verifyRequestedType(long[][].class);
    }

  }

  @Nested
  class Type_Factory {

    private final Object actual = "string";

    @Test
    void createAssert() {
      // WHEN
      ObjectAssert<String> result = type(String.class).createAssert(actual);
      // THEN
      result.extracting(String::isEmpty).isEqualTo(false);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      ObjectAssert<String> result = type(String.class).createAssert(valueProvider);
      // THEN
      result.extracting(String::isEmpty).isEqualTo(false);
      valueProvider.verifyRequestedType(String.class);
    }

  }

  @Nested
  @TestInstance(PER_CLASS)
  class Array_Factory {

    private final Object actual = new Object[] { 0, "" };

    @Test
    void createAssert() {
      // WHEN
      ObjectArrayAssert<Object> result = ARRAY.createAssert(actual);
      // THEN
      result.containsExactly(0, "");
    }

    @ParameterizedTest
    @MethodSource("valueProviders")
    void createAssert_with_ValueProvider(ValueProvider<?> delegate) {
      // GIVEN
      var valueProvider = new RecordingValueProvider(delegate);
      // WHEN
      ObjectArrayAssert<Object> result = ARRAY.createAssert(valueProvider);
      // THEN
      result.containsExactly(0, "");
      valueProvider.verifyRequestedType(Object[].class);
    }

    private Stream<ValueProvider<?>> valueProviders() {
      return Stream.of(type -> actual,
                       type -> convert(Lists.list(0, ""), type));
    }

  }

  @Nested
  @TestInstance(PER_CLASS)
  class Array_Typed_Factory {

    private final Object actual = new Integer[] { 0, 1 };

    @Test
    void createAssert() {
      // WHEN
      ObjectArrayAssert<Integer> result = array(Integer.class).createAssert(actual);
      // THEN
      result.containsExactly(0, 1);
    }

    @ParameterizedTest
    @MethodSource("valueProviders")
    void createAssert_with_ValueProvider(ValueProvider<?> delegate) {
      // GIVEN
      var valueProvider = new RecordingValueProvider(delegate);
      // WHEN
      ObjectArrayAssert<Integer> result = array(Integer.class).createAssert(valueProvider);
      // THEN
      result.containsExactly(0, 1);
      valueProvider.verifyRequestedType(Integer[].class);
    }

    private Stream<ValueProvider<?>> valueProviders() {
      return Stream.of(type -> actual,
                       type -> convert("0,1", type));
    }

  }

  @Nested
  class Array_2D_Factory {

    private final Object actual = new Object[][] { { 0, "" }, { 3.0, 'b' } };

    @Test
    void createAssert() {
      // WHEN
      Object2DArrayAssert<Object> result = ARRAY_2D.createAssert(actual);
      // THEN
      result.hasDimensions(2, 2);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      Object2DArrayAssert<Object> result = ARRAY_2D.createAssert(valueProvider);
      // THEN
      result.hasDimensions(2, 2);
      valueProvider.verifyRequestedType(Object[][].class);
    }

  }

  @Nested
  class Array_2D_Typed_Factory {

    private final Object actual = new Integer[][] { { 0, 1 }, { 2, 3 } };

    @Test
    void createAssert() {
      // WHEN
      Object2DArrayAssert<Integer> result = array2D(Integer.class).createAssert(actual);
      // THEN
      result.hasDimensions(2, 2);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      Object2DArrayAssert<Integer> result = array2D(Integer.class).createAssert(valueProvider);
      // THEN
      result.hasDimensions(2, 2);
      valueProvider.verifyRequestedType(Integer[][].class);
    }
  }

  @Nested
  class Short_Factory {

    private final Object actual = (short) 0;

    @Test
    void createAssert() {
      // WHEN
      AbstractShortAssert<?> result = SHORT.createAssert(actual);
      // THEN
      result.isZero();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractShortAssert<?> result = SHORT.createAssert(valueProvider);
      // THEN
      result.isZero();
      valueProvider.verifyRequestedType(Short.class);
    }

  }

  @Nested
  class Short_Array_Factory {

    private final Object actual = new short[] { 0, 1 };

    @Test
    void createAssert() {
      // WHEN
      AbstractShortArrayAssert<?> result = SHORT_ARRAY.createAssert(actual);
      // THEN
      result.containsExactly((short) 0, (short) 1);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractShortArrayAssert<?> result = SHORT_ARRAY.createAssert(valueProvider);
      // THEN
      result.containsExactly((short) 0, (short) 1);
      valueProvider.verifyRequestedType(short[].class);
    }

  }

  @Nested
  class Short_2D_Array_Factory {

    private final Object actual = new short[][] { { 0, 1 }, { 2, 3 } };

    @Test
    void createAssert() {
      // WHEN
      Short2DArrayAssert result = SHORT_2D_ARRAY.createAssert(actual);
      // THEN
      result.hasDimensions(2, 2);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      Short2DArrayAssert result = SHORT_2D_ARRAY.createAssert(valueProvider);
      // THEN
      result.hasDimensions(2, 2);
      valueProvider.verifyRequestedType(short[][].class);
    }

  }

  @Nested
  class Date_Factory {

    private final Object actual = new Date();

    @Test
    void createAssert() {
      // WHEN
      AbstractDateAssert<?> result = DATE.createAssert(actual);
      // THEN
      result.isBeforeOrEqualTo(new Date());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractDateAssert<?> result = DATE.createAssert(valueProvider);
      // THEN
      result.isBeforeOrEqualTo(new Date());
      valueProvider.verifyRequestedType(Date.class);
    }

  }

  @Nested
  class Temporal_Factory {

    private final Object actual = ZonedDateTime.now();

    @Test
    void createAssert() {
      // WHEN
      TemporalAssert result = TEMPORAL.createAssert(actual);
      // THEN
      result.isCloseTo(ZonedDateTime.now(), within(10, SECONDS));
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      TemporalAssert result = TEMPORAL.createAssert(valueProvider);
      // THEN
      result.isCloseTo(ZonedDateTime.now(), within(10, SECONDS));
      valueProvider.verifyRequestedType(Temporal.class);
    }

  }

  @Nested
  class ZonedDateTime_Factory {

    private final Object actual = ZonedDateTime.now();

    @Test
    void createAssert() {
      // WHEN
      AbstractZonedDateTimeAssert<?> result = ZONED_DATE_TIME.createAssert(actual);
      // THEN
      result.isBeforeOrEqualTo(ZonedDateTime.now());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractZonedDateTimeAssert<?> result = ZONED_DATE_TIME.createAssert(valueProvider);
      // THEN
      result.isBeforeOrEqualTo(ZonedDateTime.now());
      valueProvider.verifyRequestedType(ZonedDateTime.class);
    }

  }

  @Nested
  class LocalDateTime_Factory {

    private final Object actual = LocalDateTime.now();

    @Test
    void createAssert() {
      // WHEN
      AbstractLocalDateTimeAssert<?> result = LOCAL_DATE_TIME.createAssert(actual);
      // THEN
      result.isBeforeOrEqualTo(LocalDateTime.now());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractLocalDateTimeAssert<?> result = LOCAL_DATE_TIME.createAssert(valueProvider);
      // THEN
      result.isBeforeOrEqualTo(LocalDateTime.now());
      valueProvider.verifyRequestedType(LocalDateTime.class);
    }

  }

  @Nested
  class OffsetDateTime_Factory {

    private final Object actual = OffsetDateTime.now();

    @Test
    void createAssert() {
      // WHEN
      AbstractOffsetDateTimeAssert<?> result = OFFSET_DATE_TIME.createAssert(actual);
      // THEN
      result.isBeforeOrEqualTo(OffsetDateTime.now());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractOffsetDateTimeAssert<?> result = OFFSET_DATE_TIME.createAssert(valueProvider);
      // THEN
      result.isBeforeOrEqualTo(OffsetDateTime.now());
      valueProvider.verifyRequestedType(OffsetDateTime.class);
    }

  }

  @Nested
  class OffsetTime_Factory {

    private final Object actual = OffsetTime.now();

    @Test
    void createAssert() {
      // WHEN
      AbstractOffsetTimeAssert<?> result = OFFSET_TIME.createAssert(actual);
      // THEN
      result.isBeforeOrEqualTo(OffsetTime.now());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractOffsetTimeAssert<?> result = OFFSET_TIME.createAssert(valueProvider);
      // THEN
      result.isBeforeOrEqualTo(OffsetTime.now());
      valueProvider.verifyRequestedType(OffsetTime.class);
    }

  }

  @Nested
  class LocalTime_Factory {

    private final Object actual = LocalTime.now();

    @Test
    void createAssert() {
      // WHEN
      AbstractLocalTimeAssert<?> result = LOCAL_TIME.createAssert(actual);
      // THEN
      result.isBeforeOrEqualTo(LocalTime.now());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractLocalTimeAssert<?> result = LOCAL_TIME.createAssert(valueProvider);
      // THEN
      result.isBeforeOrEqualTo(LocalTime.now());
      valueProvider.verifyRequestedType(LocalTime.class);
    }

  }

  @Nested
  class LocalDate_Factory {

    private final Object actual = LocalDate.now();

    @Test
    void createAssert() {
      // WHEN
      AbstractLocalDateAssert<?> result = LOCAL_DATE.createAssert(actual);
      // THEN
      result.isBeforeOrEqualTo(LocalDate.now());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractLocalDateAssert<?> result = LOCAL_DATE.createAssert(valueProvider);
      // THEN
      result.isBeforeOrEqualTo(LocalDate.now());
      valueProvider.verifyRequestedType(LocalDate.class);
    }

  }

  @Nested
  class YearMonth_Factory {

    private final Object actual = YearMonth.now();

    @Test
    void createAssert() {
      // WHEN
      AbstractYearMonthAssert<?> result = YEAR_MONTH.createAssert(actual);
      // THEN
      result.isBeforeOrEqualTo(YearMonth.now());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractYearMonthAssert<?> result = YEAR_MONTH.createAssert(valueProvider);
      // THEN
      result.isBeforeOrEqualTo(YearMonth.now());
      valueProvider.verifyRequestedType(YearMonth.class);
    }

  }

  @Nested
  class Instant_Factory {

    private final Object actual = Instant.now();

    @Test
    void createAssert() {
      // WHEN
      AbstractInstantAssert<?> result = INSTANT.createAssert(actual);
      // THEN
      result.isBeforeOrEqualTo(Instant.now());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractInstantAssert<?> result = INSTANT.createAssert(valueProvider);
      // THEN
      result.isBeforeOrEqualTo(Instant.now());
      valueProvider.verifyRequestedType(Instant.class);
    }

  }

  @Nested
  class Duration_Factory {

    private final Object actual = Duration.ofHours(10);

    @Test
    void createAssert() {
      // WHEN
      AbstractDurationAssert<?> result = DURATION.createAssert(actual);
      // THEN
      result.hasHours(10);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractDurationAssert<?> result = DURATION.createAssert(valueProvider);
      // THEN
      result.hasHours(10);
      valueProvider.verifyRequestedType(Duration.class);
    }

  }

  @Nested
  class Period_Factory {

    private final Object actual = Period.ofYears(1);

    @Test
    void createAssert() {
      // WHEN
      AbstractPeriodAssert<?> result = PERIOD.createAssert(actual);
      // THEN
      result.hasYears(1);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractPeriodAssert<?> result = PERIOD.createAssert(valueProvider);
      // THEN
      result.hasYears(1);
      valueProvider.verifyRequestedType(Period.class);
    }

  }

  @Nested
  class AtomicBoolean_Factory {

    private final Object actual = new AtomicBoolean();

    @Test
    void createAssert() {
      // WHEN
      AtomicBooleanAssert result = ATOMIC_BOOLEAN.createAssert(actual);
      // THEN
      result.isFalse();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicBooleanAssert result = ATOMIC_BOOLEAN.createAssert(valueProvider);
      // THEN
      result.isFalse();
      valueProvider.verifyRequestedType(AtomicBoolean.class);
    }

  }

  @Nested
  class AtomicInteger_Factory {

    private final Object actual = new AtomicInteger();

    @Test
    void createAssert() {
      // WHEN
      AtomicIntegerAssert result = ATOMIC_INTEGER.createAssert(actual);
      // THEN
      result.hasValue(0);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicIntegerAssert result = ATOMIC_INTEGER.createAssert(valueProvider);
      // THEN
      result.hasValue(0);
      valueProvider.verifyRequestedType(AtomicInteger.class);
    }

  }

  @Nested
  class AtomicIntegerArray_Factory {

    private final Object actual = new AtomicIntegerArray(new int[] { 0, 1 });

    @Test
    void createAssert() {
      // WHEN
      AtomicIntegerArrayAssert result = ATOMIC_INTEGER_ARRAY.createAssert(actual);
      // THEN
      result.containsExactly(0, 1);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicIntegerArrayAssert result = ATOMIC_INTEGER_ARRAY.createAssert(valueProvider);
      // THEN
      result.containsExactly(0, 1);
      valueProvider.verifyRequestedType(AtomicIntegerArray.class);
    }

  }

  @Nested
  class AtomicIntegerFieldUpdater_Factory {

    private final Object actual = AtomicIntegerFieldUpdater.newUpdater(Container.class, "intField");

    @Test
    void createAssert() {
      // WHEN
      AtomicIntegerFieldUpdaterAssert<Object> result = ATOMIC_INTEGER_FIELD_UPDATER.createAssert(actual);
      // THEN
      result.hasValue(0, new Container());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicIntegerFieldUpdaterAssert<Object> result = ATOMIC_INTEGER_FIELD_UPDATER.createAssert(valueProvider);
      // THEN
      result.hasValue(0, new Container());
      valueProvider.verifyRequestedParameterizedType(AtomicIntegerFieldUpdater.class, Object.class);
    }

    private static class Container {

      volatile int intField;

    }

  }

  @Nested
  class AtomicIntegerFieldUpdater_Typed_Factory {

    private final Object actual = AtomicIntegerFieldUpdater.newUpdater(Container.class, "intField");

    @Test
    void createAssert() {
      // WHEN
      AtomicIntegerFieldUpdaterAssert<Container> result = atomicIntegerFieldUpdater(Container.class).createAssert(actual);
      // THEN
      result.hasValue(0, new Container());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicIntegerFieldUpdaterAssert<Container> result = atomicIntegerFieldUpdater(Container.class).createAssert(valueProvider);
      // THEN
      result.hasValue(0, new Container());
      valueProvider.verifyRequestedParameterizedType(AtomicIntegerFieldUpdater.class, Container.class);
    }

    private static class Container {

      volatile int intField;

    }

  }

  @Nested
  class LongAdder_Factory {

    private final Object actual = new LongAdder();

    @Test
    void createAssert() {
      // WHEN
      LongAdderAssert result = LONG_ADDER.createAssert(actual);
      // THEN
      result.hasValue(0L);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      LongAdderAssert result = LONG_ADDER.createAssert(valueProvider);
      // THEN
      result.hasValue(0L);
      valueProvider.verifyRequestedType(LongAdder.class);
    }

  }

  @Nested
  class AtomicLong_Factory {

    private final Object actual = new AtomicLong();

    @Test
    void createAssert() {
      // WHEN
      AtomicLongAssert result = ATOMIC_LONG.createAssert(actual);
      // THEN
      result.hasValue(0L);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicLongAssert result = ATOMIC_LONG.createAssert(valueProvider);
      // THEN
      result.hasValue(0L);
      valueProvider.verifyRequestedType(AtomicLong.class);
    }

  }

  @Nested
  class AtomicLongArray_Factory {

    private final Object actual = new AtomicLongArray(new long[] { 0L, 1L });

    @Test
    void createAssert() {
      // WHEN
      AtomicLongArrayAssert result = ATOMIC_LONG_ARRAY.createAssert(actual);
      // THEN
      result.containsExactly(0L, 1L);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicLongArrayAssert result = ATOMIC_LONG_ARRAY.createAssert(valueProvider);
      // THEN
      result.containsExactly(0L, 1L);
      valueProvider.verifyRequestedType(AtomicLongArray.class);
    }

  }

  @Nested
  class AtomicLongFieldUpdater_Factory {

    private final Object actual = AtomicLongFieldUpdater.newUpdater(Container.class, "longField");

    @Test
    void createAssert() {
      // WHEN
      AtomicLongFieldUpdaterAssert<Object> result = ATOMIC_LONG_FIELD_UPDATER.createAssert(actual);
      // THEN
      result.hasValue(0L, new Container());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicLongFieldUpdaterAssert<Object> result = ATOMIC_LONG_FIELD_UPDATER.createAssert(valueProvider);
      // THEN
      result.hasValue(0L, new Container());
      valueProvider.verifyRequestedParameterizedType(AtomicLongFieldUpdater.class, Object.class);
    }

    private static class Container {

      volatile long longField;

    }

  }

  @Nested
  class AtomicLongFieldUpdater_Typed_Factory {

    private final Object actual = AtomicLongFieldUpdater.newUpdater(Container.class, "longField");

    @Test
    void createAssert() {
      // WHEN
      AtomicLongFieldUpdaterAssert<Container> result = atomicLongFieldUpdater(Container.class).createAssert(actual);
      // THEN
      result.hasValue(0L, new Container());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicLongFieldUpdaterAssert<Container> result = atomicLongFieldUpdater(Container.class).createAssert(valueProvider);
      // THEN
      result.hasValue(0L, new Container());
      valueProvider.verifyRequestedParameterizedType(AtomicLongFieldUpdater.class, Container.class);
    }

    private static class Container {

      volatile long longField;

    }

  }

  @Nested
  class AtomicReference_Factory {

    private final Object actual = new AtomicReference<>();

    @Test
    void createAssert() {
      // WHEN
      AtomicReferenceAssert<Object> result = ATOMIC_REFERENCE.createAssert(actual);
      // THEN
      result.hasValue(null);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicReferenceAssert<Object> result = ATOMIC_REFERENCE.createAssert(valueProvider);
      // THEN
      result.hasValue(null);
      valueProvider.verifyRequestedParameterizedType(AtomicReference.class, Object.class);
    }

  }

  @Nested
  class AtomicReference_Typed_Factory {

    private final Object actual = new AtomicReference<>(0);

    @Test
    void createAssert() {
      // WHEN
      AtomicReferenceAssert<Integer> result = atomicReference(Integer.class).createAssert(actual);
      // THEN
      result.hasValue(0);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicReferenceAssert<Integer> result = atomicReference(Integer.class).createAssert(valueProvider);
      // THEN
      result.hasValue(0);
      valueProvider.verifyRequestedParameterizedType(AtomicReference.class, Integer.class);
    }

  }

  @Nested
  class AtomicReferenceArray_Factory {

    private final Object actual = new AtomicReferenceArray<>(new Object[] { 0, "" });

    @Test
    void createAssert() {
      // WHEN
      AtomicReferenceArrayAssert<Object> result = ATOMIC_REFERENCE_ARRAY.createAssert(actual);
      // THEN
      result.containsExactly(0, "");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicReferenceArrayAssert<Object> result = ATOMIC_REFERENCE_ARRAY.createAssert(valueProvider);
      // THEN
      result.containsExactly(0, "");
      valueProvider.verifyRequestedParameterizedType(AtomicReferenceArray.class, Object.class);
    }

  }

  @Nested
  class AtomicReferenceArray_Typed_Factory {

    private final Object actual = new AtomicReferenceArray<>(new Integer[] { 0, 1 });

    @Test
    void createAssert() {
      // WHEN
      AtomicReferenceArrayAssert<Integer> result = atomicReferenceArray(Integer.class).createAssert(actual);
      // THEN
      result.containsExactly(0, 1);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicReferenceArrayAssert<Integer> result = atomicReferenceArray(Integer.class).createAssert(valueProvider);
      // THEN
      result.containsExactly(0, 1);
      valueProvider.verifyRequestedParameterizedType(AtomicReferenceArray.class, Integer.class);
    }

  }

  @Nested
  class AtomicReferenceFieldUpdater_Factory {

    private final Object actual = AtomicReferenceFieldUpdater.newUpdater(Container.class, String.class, "stringField");

    @Test
    void createAssert() {
      // WHEN
      AtomicReferenceFieldUpdaterAssert<Object, Object> result = ATOMIC_REFERENCE_FIELD_UPDATER.createAssert(actual);
      // THEN
      result.hasValue(null, new Container());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicReferenceFieldUpdaterAssert<Object, Object> result = ATOMIC_REFERENCE_FIELD_UPDATER.createAssert(valueProvider);
      // THEN
      result.hasValue(null, new Container());
      valueProvider.verifyRequestedParameterizedType(AtomicReferenceFieldUpdater.class, Object.class, Object.class);
    }

    private static class Container {

      volatile String stringField;

    }

  }

  @Nested
  class AtomicReferenceFieldUpdater_Typed_Factory {

    private final Object actual = AtomicReferenceFieldUpdater.newUpdater(Container.class, String.class, "stringField");

    @Test
    void createAssert() {
      // WHEN
      AtomicReferenceFieldUpdaterAssert<String, Container> result = atomicReferenceFieldUpdater(String.class,
                                                                                                Container.class).createAssert(actual);
      // THEN
      result.hasValue(null, new Container());
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicReferenceFieldUpdaterAssert<String, Container> result = atomicReferenceFieldUpdater(String.class,
                                                                                                Container.class).createAssert(valueProvider);
      // THEN
      result.hasValue(null, new Container());
      valueProvider.verifyRequestedParameterizedType(AtomicReferenceFieldUpdater.class, String.class,
                                                     Container.class);
    }

    private static class Container {

      volatile String stringField;

    }

  }

  @Nested
  class AtomicMarkableReference_Factory {

    private final Object actual = new AtomicMarkableReference<>(null, false);

    @Test
    void createAssert() {
      // WHEN
      AtomicMarkableReferenceAssert<Object> result = ATOMIC_MARKABLE_REFERENCE.createAssert(actual);
      // THEN
      result.hasReference(null);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicMarkableReferenceAssert<Object> result = ATOMIC_MARKABLE_REFERENCE.createAssert(valueProvider);
      // THEN
      result.hasReference(null);
      valueProvider.verifyRequestedParameterizedType(AtomicMarkableReference.class, Object.class);
    }

  }

  @Nested
  class AtomicMarkableReference_Typed_Factory {

    private final Object actual = new AtomicMarkableReference<>(0, false);

    @Test
    void createAssert() {
      // WHEN
      AtomicMarkableReferenceAssert<Integer> result = atomicMarkableReference(Integer.class).createAssert(actual);
      // THEN
      result.hasReference(0);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicMarkableReferenceAssert<Integer> result = atomicMarkableReference(Integer.class).createAssert(valueProvider);
      // THEN
      result.hasReference(0);
      valueProvider.verifyRequestedParameterizedType(AtomicMarkableReference.class, Integer.class);
    }

  }

  @Nested
  class AtomicStampedReference_Factory {

    private final Object actual = new AtomicStampedReference<>(null, 0);

    @Test
    void createAssert() {
      // WHEN
      AtomicStampedReferenceAssert<Object> result = ATOMIC_STAMPED_REFERENCE.createAssert(actual);
      // THEN
      result.hasReference(null);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicStampedReferenceAssert<Object> result = ATOMIC_STAMPED_REFERENCE.createAssert(valueProvider);
      // THEN
      result.hasReference(null);
      valueProvider.verifyRequestedParameterizedType(AtomicStampedReference.class, Object.class);
    }

  }

  @Nested
  class AtomicStampedReference_Typed_Factory {

    private final Object actual = new AtomicStampedReference<>(0, 0);

    @Test
    void createAssert() {
      // WHEN
      AtomicStampedReferenceAssert<Integer> result = atomicStampedReference(Integer.class).createAssert(actual);
      // THEN
      result.hasReference(0);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AtomicStampedReferenceAssert<Integer> result = atomicStampedReference(Integer.class).createAssert(valueProvider);
      // THEN
      result.hasReference(0);
      valueProvider.verifyRequestedParameterizedType(AtomicStampedReference.class, Integer.class);
    }

  }

  @Nested
  class Throwable_Factory {

    private final Object actual = new RuntimeException("message");

    @Test
    void createAssert() {
      // WHEN
      AbstractThrowableAssert<?, Throwable> result = THROWABLE.createAssert(actual);
      // THEN
      result.hasMessage("message");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractThrowableAssert<?, Throwable> result = THROWABLE.createAssert(valueProvider);
      // THEN
      result.hasMessage("message");
      valueProvider.verifyRequestedType(Throwable.class);
    }

  }

  @Nested
  class Throwable_Typed_Factory {

    private final Object actual = new RuntimeException("message");

    @Test
    void createAssert() {
      // WHEN
      AbstractThrowableAssert<?, RuntimeException> result = throwable(RuntimeException.class).createAssert(actual);
      // THEN
      result.hasMessage("message");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractThrowableAssert<?, RuntimeException> result = throwable(RuntimeException.class).createAssert(valueProvider);
      // THEN
      result.hasMessage("message");
      valueProvider.verifyRequestedType(RuntimeException.class);
    }

  }

  @Nested
  class SQLException_Factory {

    private final Object actual = new SQLException("message");

    @Test
    void createAssert() {
      // WHEN
      AbstractThrowableAssert<?, SQLException> result = SQL_EXCEPTION.createAssert(actual);
      // THEN
      result.hasMessage("message");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractThrowableAssert<?, SQLException> result = SQL_EXCEPTION.createAssert(valueProvider);
      // THEN
      result.hasMessage("message");
      valueProvider.verifyRequestedType(SQLException.class);
    }
  }

  @Nested
  class SQLException_Typed_Factory {

    private final Object actual = new SQLException("message");

    @Test
    void createAssert() {
      // WHEN
      AbstractThrowableAssert<?, SQLException> result = sqlException(SQLException.class).createAssert(actual);
      // THEN
      result.hasMessage("message");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractThrowableAssert<?, SQLException> result = sqlException(SQLException.class).createAssert(valueProvider);
      // THEN
      result.hasMessage("message");
      valueProvider.verifyRequestedType(SQLException.class);
    }

  }

  @Nested
  class CharSequence_Factory {

    private final Object actual = "string";

    @Test
    void createAssert() {
      // WHEN
      AbstractCharSequenceAssert<?, ? extends CharSequence> result = CHAR_SEQUENCE.createAssert(actual);
      // THEN
      result.startsWith("str");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractCharSequenceAssert<?, ? extends CharSequence> result = CHAR_SEQUENCE.createAssert(valueProvider);
      // THEN
      result.startsWith("str");
      valueProvider.verifyRequestedType(CharSequence.class);
    }

  }

  @Nested
  class StringBuilder_Factory {

    private final Object actual = new StringBuilder("string");

    @Test
    void createAssert() {
      // WHEN
      AbstractCharSequenceAssert<?, ? extends CharSequence> result = STRING_BUILDER.createAssert(actual);
      // THEN
      result.startsWith("str");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractCharSequenceAssert<?, ? extends CharSequence> result = STRING_BUILDER.createAssert(valueProvider);
      // THEN
      result.startsWith("str");
      valueProvider.verifyRequestedType(StringBuilder.class);
    }

  }

  @Nested
  class StringBuffer_Factory {

    private final Object actual = new StringBuffer("string");

    @Test
    void createAssert() {
      // WHEN
      AbstractCharSequenceAssert<?, ? extends CharSequence> result = STRING_BUFFER.createAssert(actual);
      // THEN
      result.startsWith("str");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractCharSequenceAssert<?, ? extends CharSequence> result = STRING_BUFFER.createAssert(valueProvider);
      // THEN
      result.startsWith("str");
      valueProvider.verifyRequestedType(StringBuffer.class);
    }

  }

  @Nested
  class String_Factory {

    private final Object actual = "string";

    @Test
    void createAssert() {
      // WHEN
      AbstractStringAssert<?> result = STRING.createAssert(actual);
      // THEN
      result.startsWith("str");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractStringAssert<?> result = STRING.createAssert(valueProvider);
      // THEN
      result.startsWith("str");
      valueProvider.verifyRequestedType(String.class);
    }

  }

  @Nested
  class Iterable_Factory {

    private final Object actual = Lists.list("Homer", "Marge", "Bart", "Lisa", "Maggie");

    @Test
    void createAssert() {
      // WHEN
      IterableAssert<Object> result = ITERABLE.createAssert(actual);
      // THEN
      result.contains("Bart", "Lisa");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      IterableAssert<Object> result = ITERABLE.createAssert(valueProvider);
      // THEN
      result.contains("Bart", "Lisa");
      valueProvider.verifyRequestedParameterizedType(Iterable.class, Object.class);
    }

  }

  @Nested
  class Iterable_Typed_Factory {

    private final Object actual = Lists.list("Homer", "Marge", "Bart", "Lisa", "Maggie");

    @Test
    void createAssert() {
      // WHEN
      IterableAssert<String> result = iterable(String.class).createAssert(actual);
      // THEN
      result.contains("Bart", "Lisa");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      IterableAssert<String> result = iterable(String.class).createAssert(valueProvider);
      // THEN
      result.contains("Bart", "Lisa");
      valueProvider.verifyRequestedParameterizedType(Iterable.class, String.class);
    }

  }

  @Nested
  class Iterator_Factory {

    private final Object actual = Lists.list("Homer", "Marge", "Bart", "Lisa", "Maggie").iterator();

    @Test
    void createAssert() {
      // WHEN
      IteratorAssert<Object> result = ITERATOR.createAssert(actual);
      // THEN
      result.hasNext();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      IteratorAssert<Object> result = ITERATOR.createAssert(valueProvider);
      // THEN
      result.hasNext();
      valueProvider.verifyRequestedParameterizedType(Iterator.class, Object.class);
    }

  }

  @Nested
  class Iterator_Typed_Factory {

    private final Object actual = Lists.list("Homer", "Marge", "Bart", "Lisa", "Maggie").iterator();

    @Test
    void createAssert() {
      // WHEN
      IteratorAssert<String> result = iterator(String.class).createAssert(actual);
      // THEN
      result.hasNext();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      IteratorAssert<String> result = iterator(String.class).createAssert(valueProvider);
      // THEN
      result.hasNext();
      valueProvider.verifyRequestedParameterizedType(Iterator.class, String.class);
    }

  }

  @Nested
  class Collection_Factory {

    private final Object actual = Lists.list("Homer", "Marge", "Bart", "Lisa", "Maggie");

    @Test
    void createAssert() {
      // WHEN
      AbstractCollectionAssert<?, Collection<?>, Object, ObjectAssert<Object>> result = COLLECTION.createAssert(actual);
      // THEN
      result.contains("Bart", "Lisa");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractCollectionAssert<?, Collection<?>, Object, ObjectAssert<Object>> result = COLLECTION.createAssert(valueProvider);
      // THEN
      result.contains("Bart", "Lisa");
      valueProvider.verifyRequestedParameterizedType(Collection.class, Object.class);
    }

  }

  @Nested
  class Collection_Typed_Factory {

    private final Object actual = Lists.list("Homer", "Marge", "Bart", "Lisa", "Maggie");

    @Test
    void createAssert() {
      // WHEN
      AbstractCollectionAssert<?, Collection<? extends String>, String, ObjectAssert<String>> result = collection(String.class).createAssert(actual);
      // THEN
      result.contains("Bart", "Lisa");
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractCollectionAssert<?, Collection<? extends String>, String, ObjectAssert<String>> result = collection(String.class).createAssert(valueProvider);
      // THEN
      result.contains("Bart", "Lisa");
      valueProvider.verifyRequestedParameterizedType(Collection.class, String.class);
    }

  }

  @Nested
  @TestInstance(PER_CLASS)
  class Set_Factory {

    private final Object actual = Sets.set(123, 456, 789);

    @Test
    void createAssert() {
      // WHEN
      AbstractCollectionAssert<?, Collection<?>, Object, ObjectAssert<Object>> result = SET.createAssert(actual);
      // THEN
      result.contains(456, 789);
    }

    @ParameterizedTest
    @MethodSource("valueProviders")
    void createAssert_with_ValueProvider(ValueProvider<?> delegate) {
      // GIVEN
      var valueProvider = new RecordingValueProvider(delegate);
      // WHEN
      AbstractCollectionAssert<?, Collection<?>, Object, ObjectAssert<Object>> result = SET.createAssert(valueProvider);
      // THEN
      result.contains(456, 789);
      valueProvider.verifyRequestedParameterizedType(Set.class, Object.class);
    }

    private Stream<ValueProvider<?>> valueProviders() {
      return Stream.of(type -> actual,
                       type -> convert(new int[] { 123, 456, 789 }, type));
    }

  }

  @Nested
  @TestInstance(PER_CLASS)
  class Set_Typed_Factory {

    private final Object actual = Sets.set(123, 456, 789);

    @Test
    void createAssert() {
      // WHEN
      AbstractCollectionAssert<?, Collection<? extends Integer>, Integer, ObjectAssert<Integer>> result = set(Integer.class).createAssert(actual);
      // THEN
      result.contains(456, 789);
    }

    @ParameterizedTest
    @MethodSource("valueProviders")
    void createAssert_with_ValueProvider(ValueProvider<?> delegate) {
      // GIVEN
      var valueProvider = new RecordingValueProvider(delegate);
      // WHEN
      AbstractCollectionAssert<?, Collection<? extends Integer>, Integer, ObjectAssert<Integer>> result = set(Integer.class).createAssert(valueProvider);
      // THEN
      result.contains(456, 789);
      valueProvider.verifyRequestedParameterizedType(Set.class, Integer.class);
    }

    private Stream<ValueProvider<?>> valueProviders() {
      return Stream.of(type -> actual,
                       type -> convert(new String[] { "123", "456", "789" }, type));
    }

  }

  @Nested
  @TestInstance(PER_CLASS)
  class List_Factory {

    private final Object actual = Lists.list(123, 456, 789);

    @Test
    void createAssert() {
      // WHEN
      ListAssert<Object> result = LIST.createAssert(actual);
      // THEN
      result.contains(456, 789);
    }

    @ParameterizedTest
    @MethodSource("valueProviders")
    void createAssert_with_ValueProvider(ValueProvider<?> delegate) {
      // GIVEN
      var valueProvider = new RecordingValueProvider(delegate);
      // WHEN
      ListAssert<Object> result = LIST.createAssert(valueProvider);
      // THEN
      result.contains(456, 789);
      valueProvider.verifyRequestedParameterizedType(List.class, Object.class);
    }

    private Stream<ValueProvider<?>> valueProviders() {
      return Stream.of(type -> actual,
                       type -> convert(new int[] { 123, 456, 789 }, type));
    }

  }

  @Nested
  @TestInstance(PER_CLASS)
  class List_Typed_Factory {

    private final Object actual = Lists.list(123, 456, 789);

    @Test
    void createAssert() {
      // WHEN
      ListAssert<Integer> result = list(Integer.class).createAssert(actual);
      // THEN
      result.contains(456, 789);
    }

    @ParameterizedTest
    @MethodSource("valueProviders")
    void createAssert_with_ValueProvider(ValueProvider<?> delegate) {
      // GIVEN
      var valueProvider = new RecordingValueProvider(delegate);
      // WHEN
      ListAssert<Integer> result = list(Integer.class).createAssert(valueProvider);
      // THEN
      result.contains(456, 789);
      valueProvider.verifyRequestedParameterizedType(List.class, Integer.class);
    }

    private Stream<ValueProvider<?>> valueProviders() {
      return Stream.of(type -> actual,
                       type -> convert(new String[] { "123", "456", "789" }, type));
    }

  }

  @Nested
  @TestInstance(PER_CLASS)
  class HashSet_Factory {

    private final Object actual = newLinkedHashSet(123, 456, 789);

    @Test
    void createAssert() {
      // WHEN
      HashSetAssert<Object> result = HASH_SET.createAssert(actual);
      // THEN
      result.contains(456, 789);
    }

    @ParameterizedTest
    @MethodSource("valueProviders")
    void createAssert_with_ValueProvider(ValueProvider<?> delegate) {
      // GIVEN
      var valueProvider = new RecordingValueProvider(delegate);
      // WHEN
      HashSetAssert<Object> result = HASH_SET.createAssert(valueProvider);
      // THEN
      result.contains(456, 789);
      valueProvider.verifyRequestedParameterizedType(HashSet.class, Object.class);
    }

    private Stream<ValueProvider<?>> valueProviders() {
      return Stream.of(type -> actual,
                       type -> convert(new int[] { 123, 456, 789 }, type));
    }

  }

  @Nested
  @TestInstance(PER_CLASS)
  class HashSet_Typed_Factory {

    private final Object actual = newLinkedHashSet(123, 456, 789);

    @Test
    void createAssert() {
      // WHEN
      HashSetAssert<Integer> result = hashSet(Integer.class).createAssert(actual);
      // THEN
      result.contains(456, 789);
    }

    @ParameterizedTest
    @MethodSource("valueProviders")
    void createAssert_with_ValueProvider(ValueProvider<?> delegate) {
      // GIVEN
      var valueProvider = new RecordingValueProvider(delegate);
      // WHEN
      HashSetAssert<Integer> result = hashSet(Integer.class).createAssert(valueProvider);
      // THEN
      result.contains(456, 789);
      valueProvider.verifyRequestedParameterizedType(HashSet.class, Integer.class);
    }

    private Stream<ValueProvider<?>> valueProviders() {
      return Stream.of(type -> actual,
                       type -> convert(new String[] { "123", "456", "789" }, type));
    }

  }

  @Nested
  class Stream_Factory {

    private final Object actual = Stream.of(1, 2, 3);

    @Test
    void createAssert() {
      // WHEN
      ListAssert<Object> result = STREAM.createAssert(actual);
      // THEN
      result.containsExactly(1, 2, 3);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      ListAssert<Object> result = STREAM.createAssert(valueProvider);
      // THEN
      result.containsExactly(1, 2, 3);
      valueProvider.verifyRequestedParameterizedType(Stream.class, Object.class);
    }

  }

  @Nested
  class Stream_Typed_Factory {

    private final Object actual = Stream.of(1, 2, 3);

    @Test
    void createAssert() {
      // WHEN
      ListAssert<Integer> result = stream(Integer.class).createAssert(actual);
      // THEN
      result.containsExactly(1, 2, 3);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      ListAssert<Integer> result = stream(Integer.class).createAssert(valueProvider);
      // THEN
      result.containsExactly(1, 2, 3);
      valueProvider.verifyRequestedParameterizedType(Stream.class, Integer.class);
    }

  }

  @Nested
  class DoubleStream_Factory {

    private final Object actual = DoubleStream.of(1.0, 2.0, 3.0);

    @Test
    void createAssert() {
      // WHEN
      ListAssert<Double> result = DOUBLE_STREAM.createAssert(actual);
      // THEN
      result.containsExactly(1.0, 2.0, 3.0);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      ListAssert<Double> result = DOUBLE_STREAM.createAssert(valueProvider);
      // THEN
      result.containsExactly(1.0, 2.0, 3.0);
      valueProvider.verifyRequestedType(DoubleStream.class);
    }

  }

  @Nested
  class LongStream_Factory {

    private final Object actual = LongStream.of(1L, 2L, 3L);

    @Test
    void createAssert() {
      // WHEN
      ListAssert<Long> result = LONG_STREAM.createAssert(actual);
      // THEN
      result.containsExactly(1L, 2L, 3L);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      ListAssert<Long> result = LONG_STREAM.createAssert(valueProvider);
      // THEN
      result.containsExactly(1L, 2L, 3L);
      valueProvider.verifyRequestedType(LongStream.class);
    }

  }

  @Nested
  class IntStream_Factory {

    private final Object actual = IntStream.of(1, 2, 3);

    @Test
    void createAssert() {
      // WHEN
      ListAssert<Integer> result = INT_STREAM.createAssert(actual);
      // THEN
      result.containsExactly(1, 2, 3);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      ListAssert<Integer> result = INT_STREAM.createAssert(valueProvider);
      // THEN
      result.containsExactly(1, 2, 3);
      valueProvider.verifyRequestedType(IntStream.class);
    }

  }

  @Nested
  class Path_Factory {

    private final Object actual = Path.of("non-existing");

    @Test
    void createAssert() {
      // WHEN
      AbstractPathAssert<?> result = PATH.createAssert(actual);
      // THEN
      result.doesNotExist();
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractPathAssert<?> result = PATH.createAssert(valueProvider);
      // THEN
      result.doesNotExist();
      valueProvider.verifyRequestedType(Path.class);
    }

  }

  @Nested
  class Spliterator_Factory {

    private final Object actual = Stream.of(1, 2).spliterator();

    @Test
    void createAssert() {
      // WHEN
      SpliteratorAssert<Object> result = SPLITERATOR.createAssert(actual);
      // THEN
      result.hasCharacteristics(Spliterator.SIZED);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      SpliteratorAssert<Object> result = SPLITERATOR.createAssert(valueProvider);
      // THEN
      result.hasCharacteristics(Spliterator.SIZED);
      valueProvider.verifyRequestedParameterizedType(Spliterator.class, Object.class);
    }

  }

  @Nested
  class Spliterator_Typed_Factory {

    private final Object actual = Stream.of(1, 2).spliterator();

    @Test
    void createAssert() {
      // WHEN
      SpliteratorAssert<Integer> result = spliterator(Integer.class).createAssert(actual);
      // THEN
      result.hasCharacteristics(Spliterator.SIZED);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      SpliteratorAssert<Integer> result = spliterator(Integer.class).createAssert(valueProvider);
      // THEN
      result.hasCharacteristics(Spliterator.SIZED);
      valueProvider.verifyRequestedParameterizedType(Spliterator.class, Integer.class);
    }

  }

  @Nested
  class Map_Factory {

    private final Object actual = Map.of("key", "value");

    @Test
    void createAssert() {
      // WHEN
      MapAssert<Object, Object> result = MAP.createAssert(actual);
      // THEN
      result.containsExactly(entry("key", "value"));
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      MapAssert<Object, Object> result = MAP.createAssert(valueProvider);
      // THEN
      result.containsExactly(entry("key", "value"));
      valueProvider.verifyRequestedParameterizedType(Map.class, Object.class, Object.class);
    }

  }

  @Nested
  @TestInstance(PER_CLASS)
  class Map_Typed_Factory {

    private final Object actual = Map.of(123, 456);

    @Test
    void createAssert() {
      // WHEN
      MapAssert<Integer, Integer> result = map(Integer.class, Integer.class).createAssert(actual);
      // THEN
      result.containsExactly(entry(123, 456));
    }

    @ParameterizedTest
    @MethodSource("valueProviders")
    void createAssert_with_ValueProvider(ValueProvider<?> delegate) {
      // GIVEN
      var valueProvider = new RecordingValueProvider(delegate);
      // WHEN
      MapAssert<Integer, Integer> result = map(Integer.class, Integer.class).createAssert(valueProvider);
      // THEN
      result.containsExactly(entry(123, 456));
      valueProvider.verifyRequestedParameterizedType(Map.class, Integer.class, Integer.class);
    }

    private Stream<ValueProvider<?>> valueProviders() {
      return Stream.of(type -> actual,
                       type -> convert(actual, type));
    }

  }

  @Nested
  class Comparable_Factory {

    private final Object actual = 0;

    @Test
    void createAssert() {
      // WHEN
      AbstractComparableAssert<?, Integer> result = comparable(Integer.class).createAssert(actual);
      // THEN
      result.isEqualByComparingTo(0);
    }

    @Test
    void createAssert_with_ValueProvider() {
      // GIVEN
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      AbstractComparableAssert<?, Integer> result = comparable(Integer.class).createAssert(valueProvider);
      // THEN
      result.isEqualByComparingTo(0);
      valueProvider.verifyRequestedType(Integer.class);
    }

  }

  @SuppressWarnings("unchecked")
  private static <T> T convert(Object instance, Type type) {
    return (T) SPRING_CONVERSION_SERVICE.convert(instance, new TypeDescriptor(ResolvableType.forType(type), null, null));
  }

}
