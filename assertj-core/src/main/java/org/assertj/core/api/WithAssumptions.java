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

import static org.assertj.core.api.Assertions.catchThrowable;

import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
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
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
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
import java.util.function.IntPredicate;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.assertj.core.configuration.PreferredAssumptionException;

/// A unified entry point to all assumptions from both the new Java 8 core API and the pre-Java 8 core API.
///
/// As a convenience, the methods are defined in an interface so that no static imports are necessary if the test class
/// implements this interface.
@CheckReturnValue
public interface WithAssumptions {

  /// Creates a new instance of [ObjectArrayAssert] assumption.
  ///
  /// @param <T> the type of elements.
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default <T> ObjectArrayAssert<T> assumeThat(final T[] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [Object2DArrayAssert] assumption.
  ///
  /// @param <T> the type of elements.
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.17.0
  default <T> Object2DArrayAssert<T> assumeThat(final T[][] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [MapAssert] assumption.
  ///
  /// @param <K> the type of keys in the map.
  /// @param <V> the type of values in the map.
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default <K, V> MapAssert<K, V> assumeThat(final Map<K, V> actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [ShortAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractShortAssert<?> assumeThat(final short actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [LongAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractLongAssert<?> assumeThat(final long actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [LongAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractLongAssert<?> assumeThat(final Long actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [LongArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractLongArrayAssert<?> assumeThat(final long[] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [Long2DArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.17.0
  default Long2DArrayAssert assumeThat(final long[][] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [ObjectAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @param <T> the type of the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default <T> ObjectAssert<T> assumeThat(final T actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [StringAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractStringAssert<?> assumeThat(final String actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [DateAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractDateAssert<?> assumeThat(final Date actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [ThrowableAssert] assumption.
  ///
  /// @param <T> the type of the actual value.
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default <T extends Throwable> AbstractThrowableAssert<?, T> assumeThat(final T actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [BigDecimalAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractBigDecimalAssert<?> assumeThat(final BigDecimal actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [BigIntegerAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractBigIntegerAssert<?> assumeThat(BigInteger actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [AtomicBooleanAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AtomicBooleanAssert assumeThat(AtomicBoolean actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [AtomicIntegerAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default AtomicIntegerAssert assumeThat(AtomicInteger actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates int[] assumption for [AtomicIntegerArray].
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AtomicIntegerArrayAssert assumeThat(AtomicIntegerArray actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [AtomicIntegerFieldUpdaterAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @param <OBJECT> the type of the object holding the updatable field.
  /// @return the created assertion object.
  default <OBJECT> AtomicIntegerFieldUpdaterAssert<OBJECT> assumeThat(AtomicIntegerFieldUpdater<OBJECT> actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [LongAdderAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default LongAdderAssert assumeThat(LongAdder actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [AtomicLongAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default AtomicLongAssert assumeThat(AtomicLong actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [AtomicLongArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default AtomicLongArrayAssert assumeThat(AtomicLongArray actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [AtomicLongFieldUpdaterAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @param <OBJECT> the type of the object holding the updatable field.
  /// @return the created assertion object.
  default <OBJECT> AtomicLongFieldUpdaterAssert<OBJECT> assumeThat(AtomicLongFieldUpdater<OBJECT> actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [AtomicReferenceAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @param <VALUE> the type of the value contained in the [AtomicReference].
  /// @return the created assertion object.
  default <VALUE> AtomicReferenceAssert<VALUE> assumeThat(AtomicReference<VALUE> actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [AtomicReferenceArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @param <ELEMENT> the type of the value contained in the [AtomicReferenceArray].
  /// @return the created assertion object.
  default <ELEMENT> AtomicReferenceArrayAssert<ELEMENT> assumeThat(AtomicReferenceArray<ELEMENT> actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [AtomicReferenceFieldUpdaterAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @param <FIELD> the type of the field which gets updated by the [AtomicReferenceFieldUpdater].
  /// @param <OBJECT> the type of the object holding the updatable field.
  /// @return the created assertion object.
  default <FIELD, OBJECT> AtomicReferenceFieldUpdaterAssert<FIELD, OBJECT> assumeThat(AtomicReferenceFieldUpdater<OBJECT, FIELD> actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [AtomicMarkableReferenceAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @param <VALUE> the type of the value contained in the [AtomicMarkableReference].
  /// @return the created assertion object.
  default <VALUE> AtomicMarkableReferenceAssert<VALUE> assumeThat(AtomicMarkableReference<VALUE> actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [AtomicStampedReferenceAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @param <VALUE> the type of the value contained in the [AtomicStampedReference].
  /// @return the created assertion object.
  default <VALUE> AtomicStampedReferenceAssert<VALUE> assumeThat(AtomicStampedReference<VALUE> actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [CharSequenceAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractCharSequenceAssert<?, ? extends CharSequence> assumeThat(final CharSequence actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [CharSequenceAssert] assumption from a [StringBuilder].
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.11.0
  default AbstractCharSequenceAssert<?, ? extends CharSequence> assumeThat(final StringBuilder actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [CharSequenceAssert] assumption from a [StringBuffer].
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.11.0
  default AbstractCharSequenceAssert<?, ? extends CharSequence> assumeThat(final StringBuffer actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [ShortArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractShortArrayAssert<?> assumeThat(final short[] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [Short2DArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.17.0
  default Short2DArrayAssert assumeThat(final short[][] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [ShortAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractShortAssert<?> assumeThat(final Short actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [ClassAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default ClassAssert assumeThat(final Class<?> actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [CharacterAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractCharacterAssert<?> assumeThat(final Character actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [CharArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractCharArrayAssert<?> assumeThat(final char[] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [Char2DArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.17.0
  default Char2DArrayAssert assumeThat(final char[][] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [CharacterAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractCharacterAssert<?> assumeThat(final char actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [GenericComparableAssert] assumption.
  ///
  /// @param <T> the type of actual.
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default <T extends Comparable<? super T>> AbstractComparableAssert<?, T> assumeThat(final T actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [IterableAssert] assumption.
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default <ELEMENT> IterableAssert<ELEMENT> assumeThat(final Iterable<? extends ELEMENT> actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [IteratorAssert] assumption.
  ///
  /// **Breaking change in version 3.12.0:** this method does not return anymore an [IterableAssert] but an
  /// [IteratorAssert].
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default <ELEMENT> IteratorAssert<ELEMENT> assumeThat(final Iterator<? extends ELEMENT> actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [BooleanAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractBooleanAssert<?> assumeThat(final Boolean actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [BooleanArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractBooleanArrayAssert<?> assumeThat(final boolean[] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [Boolean2DArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.17.0
  default Boolean2DArrayAssert assumeThat(final boolean[][] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [ByteAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractByteAssert<?> assumeThat(final byte actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [ByteAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractByteAssert<?> assumeThat(final Byte actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [ByteArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractByteArrayAssert<?> assumeThat(final byte[] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [Byte2DArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.17.0
  default Byte2DArrayAssert assumeThat(final byte[][] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [BooleanAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractBooleanAssert<?> assumeThat(final boolean actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [FloatAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractFloatAssert<?> assumeThat(final float actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [InputStreamAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractInputStreamAssert<?, ? extends InputStream> assumeThat(final InputStream actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [FileAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractFileAssert<?> assumeThat(final File actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Create assertion for [FutureAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @param <RESULT> the type of the value contained in the [java.util.concurrent.Future].
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default <RESULT> AbstractFutureAssert<?, ? extends Future<? extends RESULT>, RESULT> assumeThat(Future<RESULT> actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [PathAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractPathAssert<?> assumeThat(final Path actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [IntArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractIntArrayAssert<?> assumeThat(final int[] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [Int2DArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.17.0
  default Int2DArrayAssert assumeThat(final int[][] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [FloatAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractFloatAssert<?> assumeThat(final Float actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [Float2DArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.17.0
  default Float2DArrayAssert assumeThat(final float[][] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [IntegerAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractIntegerAssert<?> assumeThat(final int actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [FloatArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractFloatArrayAssert<?> assumeThat(final float[] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [IntegerAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractIntegerAssert<?> assumeThat(final Integer actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [DoubleAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractDoubleAssert<?> assumeThat(final double actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [DoubleAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractDoubleAssert<?> assumeThat(final Double actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [ListAssert] assumption.
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param list the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default <ELEMENT> FactoryBasedNavigableListAssert<ListAssert<ELEMENT>, List<? extends ELEMENT>, ELEMENT, ObjectAssert<ELEMENT>> assumeThat(List<? extends ELEMENT> list) {
    return Assumptions.assumeThat(list);
  }

  /// Creates a new instance of [ListAssert] assumption from the given [Stream].
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param stream the Stream to test
  /// @return the created assumption for assertion object.
  /// @since 3.9.0
  default <ELEMENT> AbstractListAssert<?, List<? extends ELEMENT>, ELEMENT, ObjectAssert<ELEMENT>> assumeThat(Stream<? extends ELEMENT> stream) {
    return Assumptions.assumeThat(stream);
  }

  /// Creates a new instance of [ListAssert] assumption from the given [DoubleStream].
  ///
  /// @param doubleStream the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractListAssert<?, List<? extends Double>, Double, ObjectAssert<Double>> assumeThat(DoubleStream doubleStream) {
    return Assumptions.assumeThat(doubleStream);
  }

  /// Creates a new instance of [ListAssert] assumption from the given [LongStream].
  ///
  /// @param longStream the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractListAssert<?, List<? extends Long>, Long, ObjectAssert<Long>> assumeThat(LongStream longStream) {
    return Assumptions.assumeThat(longStream);
  }

  /// Creates a new instance of [ListAssert] assumption from the given [IntStream].
  ///
  /// @param intStream the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractListAssert<?, List<? extends Integer>, Integer, ObjectAssert<Integer>> assumeThat(IntStream intStream) {
    return Assumptions.assumeThat(intStream);
  }

  /// Creates a new instance of [DoubleArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractDoubleArrayAssert<?> assumeThat(final double[] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [Double2DArrayAssert] assumption.
  ///
  /// @param actual the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.17.0
  default Double2DArrayAssert assumeThat(final double[][] actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [ZonedDateTimeAssert] assumption.
  ///
  /// @param zonedDateTime the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.9.0
  default AbstractZonedDateTimeAssert<?> assumeThat(final ZonedDateTime zonedDateTime) {
    return Assumptions.assumeThat(zonedDateTime);
  }

  /// Creates a new instance of [CompletableFutureAssert] assumption.
  ///
  /// @param <RESULT> the CompletableFuture wrapped type.
  /// @param future the CompletableFuture to test
  /// @return the created assumption for assertion object.
  /// @since 3.9.0
  default <RESULT> CompletableFutureAssert<RESULT> assumeThat(final CompletableFuture<RESULT> future) {
    return Assumptions.assumeThat(future);
  }

  /// Creates a new instance of [CompletableFutureAssert] assumption for a [java.util.concurrent.CompletionStage]
  /// by converting it to a [CompletableFuture] and returning a [CompletableFutureAssert].
  ///
  /// If the given [java.util.concurrent.CompletionStage] is null, the [CompletableFuture] in the returned
  /// [CompletableFutureAssert] will also be null.
  ///
  /// @param <RESULT> the CompletableFuture wrapped type.
  /// @param actual the CompletableFuture to test
  /// @return the created assumption for assertion object.
  /// @since 3.9.0
  default <RESULT> CompletableFutureAssert<RESULT> assumeThat(CompletionStage<RESULT> actual) {
    return Assumptions.assumeThat(actual);
  }

  /// Creates a new instance of [OptionalAssert] assumption.
  ///
  /// @param <VALUE> the Optional wrapped type.
  /// @param optional the Optional to test
  /// @return the created assumption for assertion object.
  /// @since 3.9.0
  default <VALUE> OptionalAssert<VALUE> assumeThat(final Optional<VALUE> optional) {
    return Assumptions.assumeThat(optional);
  }

  /// Creates a new instance of [OptionalDoubleAssert] assumption.
  ///
  /// @param optionalDouble the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default OptionalDoubleAssert assumeThat(final OptionalDouble optionalDouble) {
    return Assumptions.assumeThat(optionalDouble);
  }

  /// Creates a new instance of [OptionalIntAssert] assumption.
  ///
  /// @param optionalInt the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default OptionalIntAssert assumeThat(final OptionalInt optionalInt) {
    return Assumptions.assumeThat(optionalInt);
  }

  /// Creates a new instance of [OptionalLongAssert] assumption.
  ///
  /// @param optionalLong the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default OptionalLongAssert assumeThat(final OptionalLong optionalLong) {
    return Assumptions.assumeThat(optionalLong);
  }

  /// Creates a new instance of [MatcherAssert] assumption.
  ///
  /// @param matcher the actual Matcher.
  /// @return the created assumption for assertion object.
  default MatcherAssert assumeThat(final Matcher matcher) {
    return Assumptions.assumeThat(matcher);
  }

  /// Creates a new instance of [LocalDateTimeAssert] assumption.
  ///
  /// @param localDateTime the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractLocalDateTimeAssert<?> assumeThat(final LocalDateTime localDateTime) {
    return Assumptions.assumeThat(localDateTime);
  }

  /// Creates a new instance of [LocalDateAssert] assumption.
  ///
  /// @param localDate the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractLocalDateAssert<?> assumeThat(final LocalDate localDate) {
    return Assumptions.assumeThat(localDate);
  }

  /// Creates a new instance of [YearMonthAssert] assumption.
  ///
  /// @param yearMonth the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.26.0
  default AbstractYearMonthAssert<?> assumeThat(final YearMonth yearMonth) {
    return Assumptions.assumeThat(yearMonth);
  }

  /// Creates a new instance of [LocalTimeAssert] assumption.
  ///
  /// @param localTime the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractLocalTimeAssert<?> assumeThat(final LocalTime localTime) {
    return Assumptions.assumeThat(localTime);
  }

  /// Creates a new instance of [InstantAssert] assumption.
  ///
  /// @param instant the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractInstantAssert<?> assumeThat(final Instant instant) {
    return Assumptions.assumeThat(instant);
  }

  /// Creates a new instance of [DurationAssert] assumption.
  ///
  /// @param duration the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.15.0
  default AbstractDurationAssert<?> assumeThat(final Duration duration) {
    return Assumptions.assumeThat(duration);
  }

  /// Creates a new instance of [PeriodAssert] assumption.
  ///
  /// @param period the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.17.0
  default AbstractPeriodAssert<?> assumeThat(final Period period) {
    return Assumptions.assumeThat(period);
  }

  /// Creates a new instance of [OffsetTimeAssert] assumption.
  ///
  /// @param offsetTime the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractOffsetTimeAssert<?> assumeThat(final OffsetTime offsetTime) {
    return Assumptions.assumeThat(offsetTime);
  }

  /// Creates a new instance of [OffsetDateTimeAssert] assumption.
  ///
  /// @param offsetDateTime the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractOffsetDateTimeAssert<?> assumeThat(final OffsetDateTime offsetDateTime) {
    return Assumptions.assumeThat(offsetDateTime);
  }

  /**
   * Allows to capture and then assume on a {@link Throwable} (easier done with lambdas).
   * <p>
   * Example :
   * <pre><code class='java'>  {@literal @}Test
   *  public void testException() {
   *    assumeThatThrownBy(() -&gt; { throw new Exception("boom!") }).isInstanceOf(Exception.class)
   *                                                              .hasMessageContaining("boom");
   * }</code></pre>
   *
   * @param shouldRaiseThrowable The {@link ThrowingCallable} or lambda with the code that should raise the throwable.
   * @return the created assumption for assertion object.
   * @since 2.9.0 / 3.9.0
   */
  default AbstractThrowableAssert<?, ? extends Throwable> assumeThatThrownBy(final ThrowingCallable shouldRaiseThrowable) {
    return Assumptions.assumeThatThrownBy(shouldRaiseThrowable);
  }

  /// Allows to capture and then assume on a [Throwable] (easier done with lambdas).
  ///
  /// Example :
  /// ```java
  /// ThrowingCallable callable = () -> {
  ///   throw new Exception("boom!");
  /// };
  ///
  /// // assertion succeeds
  /// assumeThatCode(callable).isInstanceOf(Exception.class)
  ///                         .hasMessageContaining("boom");
  ///
  /// // assertion fails
  /// assumeThatCode(callable).doesNotThrowAnyException();
  /// ```
  ///
  /// This method was not named `assumeThat` because the java compiler reported it ambiguous when used directly with a
  /// lambda :(
  ///
  /// @param shouldRaiseOrNotThrowable The [ThrowingCallable] or lambda with the code that should raise the throwable.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractThrowableAssert<?, ? extends Throwable> assumeThatCode(ThrowingCallable shouldRaiseOrNotThrowable) {
    return assumeThat(catchThrowable(shouldRaiseOrNotThrowable));
  }

  /// Creates a new instance of [ObjectAssert] for any object.
  ///
  /// This overload is useful, when an overloaded method of assertThat(...) takes precedence over the generic
  /// [#assumeThat(Object)].
  ///
  /// Example:
  ///
  /// Cast necessary because [#assumeThat(List)] "forgets" actual type:
  /// ```text
  /// assumeThat(new LinkedList<>(asList("abc"))).matches(list -> ((Deque<String>) list).getFirst().equals("abc"));
  /// ```
  /// No cast needed, but also no additional list assertions:
  /// ```text
  /// assumeThatObject(new LinkedList<>(asList("abc"))).matches(list -> list.getFirst().equals("abc"));
  /// ```
  ///
  /// @param <T> the type of the actual value.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.12.0
  default <T> ObjectAssert<T> assumeThatObject(T actual) {
    return assumeThat(actual);
  }

  /// Creates a new instance of [PredicateAssert] assumption.
  ///
  /// @param <T> the [Predicate] type.
  /// @param predicate the Predicate to test
  /// @return the created assumption for assertion object.
  /// @since 3.9.0
  default <T> PredicateAssert<T> assumeThat(final Predicate<T> predicate) {
    return Assumptions.assumeThat(predicate);
  }

  /// Creates a new instance of [IntPredicateAssert] assumption.
  ///
  /// @param intPredicate the IntPredicate to test
  /// @return the created assumption for assertion object.
  /// @since 3.9.0
  default IntPredicateAssert assumeThat(final IntPredicate intPredicate) {
    return Assumptions.assumeThat(intPredicate);
  }

  /// Creates a new instance of [LongPredicateAssert] assumption.
  ///
  /// @param longPredicate the LongPredicate to test
  /// @return the created assumption for assertion object.
  /// @since 3.9.0
  default LongPredicateAssert assumeThat(final LongPredicate longPredicate) {
    return Assumptions.assumeThat(longPredicate);
  }

  /// Creates a new instance of [DoublePredicateAssert] assumption.
  ///
  /// @param doublePredicate the DoublePredicate to test
  /// @return the created assumption for assertion object.
  /// @since 3.9.0
  default DoublePredicateAssert assumeThat(final DoublePredicate doublePredicate) {
    return Assumptions.assumeThat(doublePredicate);
  }

  /// Creates a new instance of [UrlAssert] assumption.
  ///
  /// @param url the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractUrlAssert<?> assumeThat(final URL url) {
    return Assumptions.assumeThat(url);
  }

  /// Creates a new instance of [UriAssert] assumption.
  ///
  /// @param uri the actual value.
  /// @return the created assumption for assertion object.
  /// @since 2.9.0 / 3.9.0
  default AbstractUriAssert<?> assumeThat(final URI uri) {
    return Assumptions.assumeThat(uri);
  }

  /// Creates a new instance of [SpliteratorAssert] assumption.
  ///
  /// @param <ELEMENT> the type of the elements.
  /// @param spliterator the actual value.
  /// @return the created assumption for assertion object.
  /// @since 3.14.0
  default <ELEMENT> AbstractSpliteratorAssert<?, ELEMENT> assumeThat(final Spliterator<ELEMENT> spliterator) {
    return Assumptions.assumeThat(spliterator);
  }

  /// Sets which exception is thrown if an assumption is not met.
  ///
  /// This method is useful if you are using a testing framework that supports assumptions and expect a specific
  /// exception to be thrown when an assumption is not met.
  ///
  /// You can choose one of:
  ///
  /// - [PreferredAssumptionException#TEST_NG] to throw a `org.testng.SkipException` if you are using TestNG
  /// - [PreferredAssumptionException#JUNIT4] to throw a `org.junit.AssumptionViolatedException` if you are using JUnit
  ///   4
  /// - [PreferredAssumptionException#JUNIT5] a `org.opentest4j.TestAbortedException` if you are using JUnit 5
  /// - [PreferredAssumptionException#AUTO_DETECT] to get the default behavior where AssertJ tries different exception
  ///   (explained later on)
  ///
  /// Make sure that the exception you choose can be found in the classpath otherwise AssertJ will throw an
  /// [IllegalStateException].
  ///
  /// For example JUnit4 expects `org.junit.AssumptionViolatedException`, you can tell AssertJ to use it as shown below:
  /// ```java
  /// // after this call, AssertJ will throw an org.junit.AssumptionViolatedException when an assumption is not met
  /// Assertions.setPreferredAssumptionExceptions(PreferredAssumptionException.JUNIT4);
  /// ```
  ///
  /// By default, AssertJ uses the [AUTO_DETECT][PreferredAssumptionException#AUTO_DETECT] mode and tries to throw one
  /// of the following exceptions, in this order:
  ///
  /// 1. `org.testng.SkipException` for TestNG (if available in the classpath)
  /// 2. `org.junit.AssumptionViolatedException` for JUnit 4 (if available in the classpath)
  /// 3. `org.opentest4j.TestAbortedException` for JUnit 5
  ///
  /// @param preferredAssumptionException the preferred exception to use with [Assumptions].
  /// @since 3.21.0
  default void setPreferredAssumptionException(PreferredAssumptionException preferredAssumptionException) {
    Assumptions.setPreferredAssumptionException(preferredAssumptionException);
  }
}
