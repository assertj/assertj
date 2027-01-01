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
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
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

import org.assertj.core.annotation.CanIgnoreReturnValue;
import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.assertj.core.api.throwing.ThrowingSupplier;

/// Provides BDD-style proxied assertions that collect assertion errors.
@CheckReturnValue
public interface BDDSoftAssertionsProvider extends SoftAssertionsProvider {

  /// Creates a new instance of [BigDecimalAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default BigDecimalAssert then(BigDecimal actual) {
    return (BigDecimalAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [BigDecimalAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default AbstractBigDecimalAssert<?> thenBigDecimal(BigDecimal actual) {
    return soft(BDDAssertions.thenBigDecimal(actual));
  }

  /// Creates a new instance of [BigIntegerAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  default BigIntegerAssert then(BigInteger actual) {
    return (BigIntegerAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [BigIntegerAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default AbstractBigIntegerAssert<?> thenBigInteger(BigInteger actual) {
    return soft(BDDAssertions.thenBigInteger(actual));
  }

  /// Creates a new instance of [BooleanAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default BooleanAssert then(boolean actual) {
    return (BooleanAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [BooleanAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default BooleanAssert then(Boolean actual) {
    return (BooleanAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [BooleanArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default BooleanArrayAssert then(boolean[] actual) {
    return (BooleanArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [Boolean2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  default Boolean2DArrayAssert then(boolean[][] actual) {
    return (Boolean2DArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ByteAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default ByteAssert then(byte actual) {
    return (ByteAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ByteAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default ByteAssert then(Byte actual) {
    return (ByteAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ByteArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default ByteArrayAssert then(byte[] actual) {
    return (ByteArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [Byte2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  default Byte2DArrayAssert then(byte[][] actual) {
    return (Byte2DArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [CharacterAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default CharacterAssert then(char actual) {
    return (CharacterAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [CharArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default CharArrayAssert then(char[] actual) {
    return (CharArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [Char2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  default Char2DArrayAssert then(char[][] actual) {
    return (Char2DArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [CharacterAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default CharacterAssert then(Character actual) {
    return (CharacterAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ClassAssert]
  ///
  /// We don't return [ClassAssert] as it has overridden methods to annotated with [SafeVarargs].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default ClassAssert then(Class<?> actual) {
    return (ClassAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [CollectionAssert].
  ///
  /// @param <T> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.21.0
  @SuppressWarnings({ "rawtypes", "unchecked" })
  default <T> CollectionAssert<T> then(Collection<? extends T> actual) {
    return (CollectionAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [CollectionAssert].
  ///
  /// Use this over [#then(Collection)] in case of ambiguous method resolution when the object under test
  /// implements several interfaces Assertj provides `then` for.
  ///
  /// @param <E> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.23.0
  default <E> AbstractCollectionAssert<?, Collection<? extends E>, E, ObjectAssert<E>> thenCollection(Collection<? extends E> actual) {
    return then(actual);
  }

  /// Creates a new instance of [GenericComparableAssert] with standard comparison semantics.
  ///
  /// @param <T> the type of actual.
  /// @param actual the actual value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <T extends Comparable<? super T>> AbstractComparableAssert<?, T> then(T actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [UniversalComparableAssert] with standard comparison semantics.
  ///
  /// Use this over [#then(Comparable)] in case of ambiguous method resolution when the object under test
  /// implements several interfaces Assertj provides `then` for.
  ///
  /// @param <T> the type of actual.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.23.0
  @SuppressWarnings("unchecked")
  default <T> AbstractUniversalComparableAssert<?, T> thenComparable(Comparable<T> actual) {
    return soft(Assertions.assertThatComparable(actual));
  }

  /// Creates a new instance of [IterableAssert].
  ///
  /// @param <T> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <T> IterableAssert<T> then(Iterable<? extends T> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [IterableAssert].
  ///
  /// Use this over [#then(Iterable)] in case of ambiguous method resolution when the object under test
  /// implements several interfaces Assertj provides `then` for.
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.23.0
  default <ELEMENT> IterableAssert<ELEMENT> thenIterable(Iterable<? extends ELEMENT> actual) {
    return then(actual);
  }

  /// Creates a new instance of [IteratorAssert].
  ///
  /// **This is a breaking change in version 3.12.0:** this method used to return an [IterableAssert].
  ///
  /// @param <T> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <T> IteratorAssert<T> then(Iterator<? extends T> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [IteratorAssert].
  ///
  /// Use this over [#then(Iterator)] in case of ambiguous method resolution when the object under test
  /// implements several interfaces Assertj provides `then` for.
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.23.0
  default <ELEMENT> IteratorAssert<ELEMENT> thenIterator(Iterator<? extends ELEMENT> actual) {
    return then(actual);
  }

  /// Creates a new instance of [DoubleAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default DoubleAssert then(double actual) {
    return (DoubleAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [DoubleAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default DoubleAssert then(Double actual) {
    return (DoubleAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [DoubleArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default DoubleArrayAssert then(double[] actual) {
    return (DoubleArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [Double2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  default Double2DArrayAssert then(double[][] actual) {
    return (Double2DArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [FileAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default FileAssert then(File actual) {
    return (FileAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [FileAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default AbstractFileAssert<?> thenFile(File actual) {
    return soft(BDDAssertions.thenFile(actual));
  }

  /// Creates a new instance of [FutureAssert].
  ///
  /// @param <RESULT> the type of the value contained in the [java.util.concurrent.Future].
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  @SuppressWarnings("unchecked")
  default <RESULT> FutureAssert<RESULT> then(Future<RESULT> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [InputStreamAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default InputStreamAssert then(InputStream actual) {
    return (InputStreamAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [FloatAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default FloatAssert then(float actual) {
    return (FloatAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [FloatAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default FloatAssert then(Float actual) {
    return (FloatAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [FloatArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default FloatArrayAssert then(float[] actual) {
    return (FloatArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [Float2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  default Float2DArrayAssert then(float[][] actual) {
    return (Float2DArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [IntegerAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default IntegerAssert then(int actual) {
    return (IntegerAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [IntArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default IntArrayAssert then(int[] actual) {
    return (IntArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [Int2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  default Int2DArrayAssert then(int[][] actual) {
    return (Int2DArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [IntegerAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default IntegerAssert then(Integer actual) {
    return (IntegerAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ListAssert].
  ///
  /// @param <T> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <T> ListAssert<T> then(List<? extends T> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ListAssert].
  ///
  /// Use this over [#then(List)] in case of ambiguous method resolution when the object under test
  /// implements several interfaces Assertj provides `then` for.
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.23.0
  default <ELEMENT> ListAssert<ELEMENT> thenList(List<? extends ELEMENT> actual) {
    return then(actual);
  }

  /// Creates a new instance of [LongAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default LongAssert then(long actual) {
    return (LongAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [LongAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default LongAssert then(Long actual) {
    return (LongAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [LongArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default LongArrayAssert then(long[] actual) {
    return (LongArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [Long2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  default Long2DArrayAssert then(long[][] actual) {
    return (Long2DArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ObjectAssert].
  ///
  /// @param actual the actual value.
  /// @param <T> the type of the actual value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <T> ObjectAssert<T> then(T actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ObjectArrayAssert].
  ///
  /// @param <T> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <T> ObjectArrayAssert<T> then(T[] actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [Object2DArrayAssert].
  ///
  /// @param <T> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  @SuppressWarnings("unchecked")
  default <T> Object2DArrayAssert<T> then(T[][] actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [MapAssert].
  ///
  /// We don't return [MapAssert] as it has overridden methods to annotated with [SafeVarargs].
  ///
  /// @param <K> the type of keys in the map.
  /// @param <V> the type of values in the map.
  /// @param actual the actual value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <K, V> MapAssert<K, V> then(Map<K, V> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ShortAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default ShortAssert then(short actual) {
    return (ShortAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ShortAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default ShortAssert then(Short actual) {
    return (ShortAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ShortArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default ShortArrayAssert then(short[] actual) {
    return (ShortArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [Short2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  default Short2DArrayAssert then(short[][] actual) {
    return (Short2DArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [CharSequenceAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default CharSequenceAssert then(CharSequence actual) {
    return (CharSequenceAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [CharSequenceAssert].
  ///
  /// Use this over [#then(CharSequence)] in case of ambiguous method resolution when the object under test
  /// implements several interfaces Assertj provides `then` for.
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.25.0
  default CharSequenceAssert thenCharSequence(CharSequence actual) {
    return then(actual);
  }

  /// Creates a new instance of [CharSequenceAssert] from a [StringBuilder].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.11.0
  default CharSequenceAssert then(StringBuilder actual) {
    return (CharSequenceAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [CharSequenceAssert] from a [StringBuffer].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.11.0
  default CharSequenceAssert then(StringBuffer actual) {
    return (CharSequenceAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [StringAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default StringAssert then(String actual) {
    return (StringAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [DateAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default DateAssert then(Date actual) {
    return (DateAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [DateAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default AbstractDateAssert<?> thenDate(Date actual) {
    return soft(BDDAssertions.thenDate(actual));
  }

  /// Create assertion for [AtomicBoolean].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  default AtomicBooleanAssert then(AtomicBoolean actual) {
    return (AtomicBooleanAssert) soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [AtomicInteger].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  default AtomicIntegerAssert then(AtomicInteger actual) {
    return (AtomicIntegerAssert) soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [AtomicIntegerArray].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  default AtomicIntegerArrayAssert then(AtomicIntegerArray actual) {
    return (AtomicIntegerArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [AtomicIntegerFieldUpdater].
  ///
  /// @param <OBJECT> The type of the object holding the updatable field
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  @SuppressWarnings("unchecked")
  default <OBJECT> AtomicIntegerFieldUpdaterAssert<OBJECT> then(AtomicIntegerFieldUpdater<OBJECT> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [AtomicLong].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  default AtomicLongAssert then(AtomicLong actual) {
    return (AtomicLongAssert) soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [AtomicLongArray].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  default AtomicLongArrayAssert then(AtomicLongArray actual) {
    return (AtomicLongArrayAssert) soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [AtomicLongFieldUpdater].
  ///
  /// @param actual the actual value.
  /// @param <OBJECT> the type of the object holding the updatable field
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  @SuppressWarnings("unchecked")
  default <OBJECT> AtomicLongFieldUpdaterAssert<OBJECT> then(AtomicLongFieldUpdater<OBJECT> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [AtomicReference].
  ///
  /// @param actual the actual value.
  /// @param <VALUE> the type of object referred to by this reference
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  @SuppressWarnings("unchecked")
  default <VALUE> AtomicReferenceAssert<VALUE> then(AtomicReference<VALUE> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [AtomicReferenceArray].
  ///
  /// @param actual the actual value.
  /// @param <ELEMENT> the type of object referred to by the [AtomicReferenceArray].
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  @SuppressWarnings("unchecked")
  default <ELEMENT> AtomicReferenceArrayAssert<ELEMENT> then(AtomicReferenceArray<ELEMENT> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [AtomicReferenceFieldUpdater].
  ///
  /// @param <FIELD> The type of the field
  /// @param <OBJECT> the type of the object holding the updatable field
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  @SuppressWarnings("unchecked")
  default <FIELD, OBJECT> AtomicReferenceFieldUpdaterAssert<FIELD, OBJECT> then(AtomicReferenceFieldUpdater<OBJECT, FIELD> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [AtomicMarkableReference].
  ///
  /// @param <VALUE> the type of object referred to by this reference
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  @SuppressWarnings("unchecked")
  default <VALUE> AtomicMarkableReferenceAssert<VALUE> then(AtomicMarkableReference<VALUE> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [AtomicStampedReference].
  ///
  /// @param <VALUE> the type of value referred to by this reference
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  @SuppressWarnings("unchecked")
  default <VALUE> AtomicStampedReferenceAssert<VALUE> then(AtomicStampedReference<VALUE> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ThrowableAssert].
  ///
  /// @param <T> the type of the actual throwable.
  /// @param actual the actual value.
  /// @return the created assertion Throwable.
  @SuppressWarnings({ "rawtypes", "unchecked" })
  default <T extends Throwable> ThrowableAssert<T> then(T actual) {
    return (ThrowableAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ThrowableAssert] with a [SQLException].
  ///
  /// @param <T> the type of the actual SQLException.
  /// @param actual the actual value.
  /// @return the created assertion for SQLException.
  @SuppressWarnings({ "rawtypes", "unchecked" })
  default <T extends SQLException> ThrowableAssert<T> then(T actual) {
    return (ThrowableAssert) soft(Assertions.assertThat(actual));
  }

  /**
   * Allows to capture and then assert on a {@link Throwable} more easily when used with Java 8 lambdas.
   *
   * <p>
   * Java 8 example :
   * <pre><code class='java'> {@literal @}Test
   *  default void testException() {
   *    BDDSoftAssertions softly = new BDDSoftAssertions();
   *    softly.thenThrownBy(() -&gt; { throw new Exception("boom!"); }).isInstanceOf(Exception.class)
   *                                                                .hasMessageContaining("boom");
   *  }</code></pre>
   * <p>
   * Java 7 example :
   * <pre><code class='java'> BDDSoftAssertions softly = new BDDSoftAssertions();
   * softly.thenThrownBy(new ThrowingCallable() {
   *
   *   {@literal @}Override
   *   default Void call() throws Exception {
   *     throw new Exception("boom!");
   *   }
   *
   * }).isInstanceOf(Exception.class)
   *   .hasMessageContaining("boom");</code></pre>
   * <p>
   * If the provided {@link ThrowingCallable} does not raise an exception, an error is immediately thrown,
   * in that case the test description provided with {@link AbstractAssert#as(String, Object...) as(String, Object...)} is not honored.<br>
   * To use a test description, use {@link Assertions#catchThrowable(ThrowingCallable)} as shown below:
   * <pre><code class='java'> // assertion will fail but "display me" won't appear in the error
   * softly.thenThrownBy(() -&gt; {}).as("display me")
   *                              .isInstanceOf(Exception.class);
   *
   * // assertion will fail AND "display me" will appear in the error
   * Throwable thrown = catchThrowable(() -&gt; {});
   * softly.then(thrown).as("display me")
   *                    .isInstanceOf(Exception.class); </code></pre>
   * <p>
   * Alternatively you can also use {@code thenCode(ThrowingCallable)} for the test description provided
   * with {@link AbstractAssert#as(String, Object...) as(String, Object...)} to always be honored.
   *
   * @param shouldRaiseThrowable The {@link ThrowingCallable} or lambda with the code that should raise the throwable.
   * @return The captured exception or <code>null</code> if none was raised by the callable.
   */
  @CanIgnoreReturnValue
  default AbstractThrowableAssert<?, ? extends Throwable> thenThrownBy(ThrowingCallable shouldRaiseThrowable) {
    return then(catchThrowable(shouldRaiseThrowable)).hasBeenThrown();
  }

  /// Captures the throwable raised by a supplier for soft assertions.
  /// If the supplier returns normally, collects a failure including its returned value.
  /// The supplier is invoked exactly once.
  ///
  /// ```java
  /// BDDSoftAssertions softly = new BDDSoftAssertions();
  ///
  /// // assertion succeeds
  /// softly.thenThrownBySupplier(() -> Integer.parseInt("not a number")).isInstanceOf(NumberFormatException.class);
  ///
  /// // assertion collects a failure with a message including the returned value, 42
  /// softly.thenThrownBySupplier(() -> 42);
  ///
  /// softly.assertAll();
  /// ```
  ///
  /// A description chained with `as(...)` cannot describe this already collected failure.
  /// Use [#thenThrownBySupplier(ThrowingSupplier, String, Object...)] instead.
  ///
  /// @param supplier the supplier that should raise a throwable
  /// @return the created soft throwable assertion
  /// @throws NullPointerException if the supplier is null
  /// @see Assertions#assertThatThrownBySupplier(ThrowingSupplier)
  /// @since 4.0.0
  @CanIgnoreReturnValue
  default AbstractThrowableAssert<?, ? extends Throwable> thenThrownBySupplier(ThrowingSupplier<?> supplier) {
    return ThrowableAssert.assertThrownBySupplier(supplier, this::then);
  }

  /// Captures the throwable raised by a supplier for soft assertions, using the given description.
  /// If the supplier returns normally, collects a failure including the description and returned value.
  /// The supplier is invoked exactly once.
  ///
  /// ```java
  /// BDDSoftAssertions softly = new BDDSoftAssertions();
  ///
  /// // assertion succeeds
  /// softly.thenThrownBySupplier(() -> Integer.parseInt("NaN"), "parsing %s", "NaN").isInstanceOf(NumberFormatException.class);
  ///
  /// // assertion collects a failure with a message including the returned value, 42 and the given description "parsing NaN"
  /// softly.thenThrownBySupplier(() -> 42, "parsing %s", "NaN");
  ///
  /// softly.assertAll();
  /// ```
  ///
  /// @param supplier the supplier that should raise a throwable
  /// @param description the assertion description
  /// @param args optional arguments if the description is a format string
  /// @return the created soft throwable assertion
  /// @throws NullPointerException if the supplier is null
  /// @see Assertions#assertThatThrownBySupplier(ThrowingSupplier, String, Object...)
  /// @since 4.0.0
  @CanIgnoreReturnValue
  default AbstractThrowableAssert<?, ? extends Throwable> thenThrownBySupplier(ThrowingSupplier<?> supplier,
                                                                               String description, Object... args) {
    return ThrowableAssert.assertThrownBySupplier(supplier, throwable -> then(throwable).as(description, args));
  }

  /**
   * Allows to capture and then assert on a {@link Throwable} like {@code thenThrownBy(ThrowingCallable)} but this method
   * let you set the assertion description the same way you do with {@link AbstractAssert#as(String, Object...) as(String, Object...)}.
   * <p>
   * Example:
   * <pre><code class='java'> {@literal @}Test
   *  default void testException() {
   *    BDDSoftAssertions softly = new BDDSoftAssertions();
   *    // if this assertion failed (but it doesn't), the error message would start with [Test explosive code]
   *    softly.thenThrownBy(() -&gt; { throw new IOException("boom!") }, "Test explosive code")
   *             .isInstanceOf(IOException.class)
   *             .hasMessageContaining("boom");
   * }</code></pre>
   * <p>
   * If the provided {@link ThrowingCallable ThrowingCallable} does not raise an exception, an error is immediately thrown.
   * <p>
   * The test description provided is honored but not the one with {@link AbstractAssert#as(String, Object...) as(String, Object...)}, example:
   * <pre><code class='java'> // assertion will fail but "display me" won't appear in the error message
   * softly.thenThrownBy(() -&gt; {}).as("display me")
   *                              .isInstanceOf(Exception.class);
   *
   * // assertion will fail AND "display me" will appear in the error message
   * softly.thenThrownBy(() -&gt; {}, "display me")
   *                               .isInstanceOf(Exception.class);</code></pre>
   *
   * @param shouldRaiseThrowable The {@link ThrowingCallable} or lambda with the code that should raise the throwable.
   * @param description          the new description to set.
   * @param args                 optional parameter if description is a format String.
   * @return the created {@link ThrowableAssert}.
   * @since 3.9.0
   */
  @CanIgnoreReturnValue
  default AbstractThrowableAssert<?, ? extends Throwable> thenThrownBy(ThrowingCallable shouldRaiseThrowable,
                                                                       String description, Object... args) {
    return then(catchThrowable(shouldRaiseThrowable)).as(description, args).hasBeenThrown();
  }

  /// Allows to capture and then assert on a [Throwable] more easily when used with Java 8 lambdas.
  ///
  /// Example :
  ///
  /// ```java
  /// ThrowingCallable callable = () -> {
  ///   throw new Exception("boom!");
  /// };
  ///
  /// // assertion succeeds
  /// thenCode(callable).isInstanceOf(Exception.class)
  ///                   .hasMessageContaining("boom");
  ///
  /// // assertion fails
  /// thenCode(callable).doesNotThrowAnyException();
  /// ```
  ///
  /// Contrary to `thenThrownBy(ThrowingCallable)` the test description provided with
  /// [as(String, Object...)][AbstractAssert#as(String, Object...)] is always honored as shown below.
  ///
  /// ```java
  /// ThrowingCallable doNothing = () -> {
  ///   // do nothing
  /// };
  ///
  /// // assertion fails and "display me" appears in the assertion error
  /// thenCode(doNothing).as("display me")
  ///                    .isInstanceOf(Exception.class);
  /// ```
  ///
  /// This method was not named `then` because the java compiler reported it ambiguous when used directly with a lambda
  /// :(
  ///
  /// @param shouldRaiseOrNotThrowable The [ThrowingCallable] or lambda with the code that should raise the throwable.
  /// @return The captured exception or `null` if none was raised by the callable.
  /// @since 3.7.0
  default AbstractThrowableAssert<?, ? extends Throwable> thenCode(ThrowingCallable shouldRaiseOrNotThrowable) {
    Throwable actual = null;
    try {
      actual = catchThrowable(shouldRaiseOrNotThrowable);
    } catch (AssertionError e) {
      // do nothing to keep previous catchThrowable behavior
    }
    return then(actual);
  }

  /// Creates a new instance of [org.assertj.core.api.ObjectAssert] for any object.
  ///
  /// This overload is useful, when an overloaded method of then(...) takes precedence over the generic [#then(Object)].
  ///
  /// Example:
  ///
  /// Cast necessary because [#then(List)] "forgets" actual type:
  /// ```text
  /// then(new LinkedList<>(asList("abc"))).matches(list -> ((Deque<String>) list).getFirst().equals("abc"));
  /// ```
  /// No cast needed, but also no additional list assertions:
  /// ```text
  /// thenObject(new LinkedList<>(asList("abc"))).matches(list -> list.getFirst().equals("abc"));
  /// ```
  ///
  /// @param <T> the type of the actual value.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.12.0
  default <T> ObjectAssert<T> thenObject(T actual) {
    return then(actual);
  }

  /// Creates a new instance of [UriAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default UriAssert then(URI actual) {
    return (UriAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [UrlAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default AbstractUrlAssert<?> then(URL actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Entry point to check that an exception of type T is thrown by a given `throwingCallable`
  /// which allows to chain assertions on the thrown exception.
  ///
  /// Example:
  /// ```java
  /// softly.thenExceptionOfType(IOException.class).isThrownBy(() -> {
  ///   throw new IOException("boom!");
  /// })
  ///       .withMessage("boom!");
  /// ```
  ///
  /// This method is more or less the same of [#thenThrownBy(ThrowingCallable)] but in a more natural way.
  ///
  /// @param <T> the Throwable type.
  /// @param throwableType the Throwable type class.
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.23.0.
  default <T extends Throwable> ThrowableTypeAssert<T> thenExceptionOfType(final Class<T> throwableType) {
    return new SoftThrowableTypeAssert<>(throwableType, this);
  }

  /// Alias for [#thenExceptionOfType(Class)] for [RuntimeException].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.23.0
  default ThrowableTypeAssert<RuntimeException> thenRuntimeException() {
    return thenExceptionOfType(RuntimeException.class);
  }

  /// Alias for [#thenExceptionOfType(Class)] for [NullPointerException].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.23.0
  default ThrowableTypeAssert<NullPointerException> thenNullPointerException() {
    return thenExceptionOfType(NullPointerException.class);
  }

  /// Alias for [#thenExceptionOfType(Class)] for [IllegalArgumentException].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.23.0
  default ThrowableTypeAssert<IllegalArgumentException> thenIllegalArgumentException() {
    return thenExceptionOfType(IllegalArgumentException.class);
  }

  /// Alias for [#thenExceptionOfType(Class)] for [IOException].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.23.0
  default ThrowableTypeAssert<IOException> thenIOException() {
    return thenExceptionOfType(IOException.class);
  }

  /// Alias for [#thenExceptionOfType(Class)] for [IllegalStateException].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.23.0
  default ThrowableTypeAssert<IllegalStateException> thenIllegalStateException() {
    return thenExceptionOfType(IllegalStateException.class);
  }

  /// Alias for [#thenExceptionOfType(Class)] for [Exception].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.23.0
  default ThrowableTypeAssert<Exception> thenException() {
    return thenExceptionOfType(Exception.class);
  }

  /// Alias for [#thenExceptionOfType(Class)] for [ReflectiveOperationException].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.23.0
  default ThrowableTypeAssert<ReflectiveOperationException> thenReflectiveOperationException() {
    return thenExceptionOfType(ReflectiveOperationException.class);
  }

  /// Alias for [#thenExceptionOfType(Class)] for [IndexOutOfBoundsException].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.23.0
  default ThrowableTypeAssert<IndexOutOfBoundsException> thenIndexOutOfBoundsException() {
    return thenExceptionOfType(IndexOutOfBoundsException.class);
  }

  /// Creates a new, proxied instance of a [PathAssert]
  ///
  /// @param actual the path
  /// @return the created assertion object
  default PathAssert then(Path actual) {
    return (PathAssert) soft(Assertions.assertThat(actual));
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
    return soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [java.util.OptionalDouble].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OptionalDoubleAssert then(OptionalDouble actual) {
    return (OptionalDoubleAssert) soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [java.util.OptionalInt].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OptionalIntAssert then(OptionalInt actual) {
    return (OptionalIntAssert) soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [java.util.OptionalLong].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OptionalLongAssert then(OptionalLong actual) {
    return (OptionalLongAssert) soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [java.util.regex.Matcher].
  ///
  /// @param actual the actual matcher
  /// @return the created assertion object.
  @CheckReturnValue
  default MatcherAssert then(Matcher actual) {
    return (MatcherAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [TemporalAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.26.1
  default TemporalAssert thenTemporal(Temporal actual) {
    return soft(Assertions.assertThatTemporal(actual));
  }

  /// Creates a new instance of [LocalDateAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default LocalDateAssert then(LocalDate actual) {
    return (LocalDateAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [YearMonthAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.26.0
  default YearMonthAssert then(YearMonth actual) {
    return (YearMonthAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [LocalDateTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default LocalDateTimeAssert then(LocalDateTime actual) {
    return (LocalDateTimeAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ZonedDateTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default ZonedDateTimeAssert then(ZonedDateTime actual) {
    return (ZonedDateTimeAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [LocalTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default LocalTimeAssert then(LocalTime actual) {
    return (LocalTimeAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [OffsetTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OffsetTimeAssert then(OffsetTime actual) {
    return (OffsetTimeAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [OffsetDateTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  default OffsetDateTimeAssert then(OffsetDateTime actual) {
    return (OffsetDateTimeAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [InstantAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.7.0
  default InstantAssert then(Instant actual) {
    return (InstantAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [DurationAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.15.0
  default DurationAssert then(Duration actual) {
    return (DurationAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [PeriodAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  default PeriodAssert then(Period actual) {
    return (PeriodAssert) soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [java.util.concurrent.CompletableFuture].
  ///
  /// @param actual the actual value.
  /// @param <RESULT> the type of the value contained in the [java.util.concurrent.CompletableFuture].
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <RESULT> CompletableFutureAssert<RESULT> then(CompletableFuture<RESULT> actual) {
    return soft(Assertions.assertThat(actual));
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
    return soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [Predicate].
  ///
  /// @param actual the actual value.
  /// @param <T> the type of the value contained in the [Predicate].
  /// @return the created assertion object.
  /// @since 3.5.0
  @SuppressWarnings("unchecked")
  default <T> PredicateAssert<T> then(Predicate<T> actual) {
    return soft(Assertions.assertThat(actual));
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
    return (IntPredicateAssert) soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [DoublePredicate].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.5.0
  default DoublePredicateAssert then(DoublePredicate actual) {
    return (DoublePredicateAssert) soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [DoublePredicate].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.5.0
  default LongPredicateAssert then(LongPredicate actual) {
    return (LongPredicateAssert) soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ListAssert] from the given [Stream].
  ///
  /// **Be aware that to create the returned [ListAssert] the given the [Stream] is consumed so it won't be
  /// possible to use it again.** Calling multiple methods on the returned [ListAssert] is safe as it only
  /// interacts with the [List] built from the [Stream]. The stream is closed after the list is built.
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual [Stream] value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default <ELEMENT> AbstractListAssert<?, List<? extends ELEMENT>, ELEMENT, ObjectAssert<ELEMENT>> then(Stream<? extends ELEMENT> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ListAssert] from the given [Stream].
  ///
  /// Use this over [#then(Stream)] in case of ambiguous method resolution when the object under test
  /// implements several interfaces Assertj provides `then` for.
  ///
  /// **Be aware that to create the returned [ListAssert] the given the [Stream] is consumed so it won't be
  /// possible to use it again.** Calling multiple methods on the returned [ListAssert] is safe as it only
  /// interacts with the [List] built from the [Stream]. The stream is closed after the list is built.
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.23.0
  @SuppressWarnings("unchecked")
  default <ELEMENT> ListAssert<ELEMENT> thenStream(Stream<? extends ELEMENT> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ListAssert] from the given [DoubleStream].
  ///
  /// **Be aware that to create the returned [ListAssert] the given the [DoubleStream] is consumed so it won't be
  /// possible to use it again.** Calling multiple methods on the returned [ListAssert] is safe as it only
  /// interacts with the [List] built from the [DoubleStream]. The stream is closed after the list is built.
  ///
  /// @param actual the actual [DoubleStream] value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default AbstractListAssert<?, List<? extends Double>, Double, ObjectAssert<Double>> then(DoubleStream actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ListAssert] from the given [LongStream].
  ///
  /// **Be aware that to create the returned [ListAssert] the given the [LongStream] is consumed so it won't be
  /// possible to use it again.** Calling multiple methods on the returned [ListAssert] is safe as it only
  /// interacts with the [List] built from the [LongStream]. The stream is closed after the list is built.
  ///
  /// @param actual the actual [LongStream] value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default AbstractListAssert<?, List<? extends Long>, Long, ObjectAssert<Long>> then(LongStream actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [ListAssert] from the given [IntStream].
  ///
  /// **Be aware that to create the returned [ListAssert] the given the [IntStream] is consumed so it won't be
  /// possible to use it again.** Calling multiple methods on the returned [ListAssert] is safe as it only
  /// interacts with the [List] built from the [IntStream]. The stream is closed after the list is built.
  ///
  /// @param actual the actual [IntStream] value.
  /// @return the created assertion object.
  @SuppressWarnings("unchecked")
  default AbstractListAssert<?, List<? extends Integer>, Integer, ObjectAssert<Integer>> then(IntStream actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [SpliteratorAssert] from the given [Spliterator].
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual [Spliterator] value.
  /// @return the created assertion object.
  /// @since 3.14.0
  @SuppressWarnings("unchecked")
  default <ELEMENT> SpliteratorAssert<ELEMENT> then(Spliterator<ELEMENT> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Creates a new instance of [HashSetAssert].
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 4.0.0
  default <ELEMENT> HashSetAssert<ELEMENT> then(HashSet<? extends ELEMENT> actual) {
    return soft(Assertions.assertThat(actual));
  }

  /// Create assertion for [LongAdder].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.16.0
  default LongAdderAssert then(LongAdder actual) {
    return (LongAdderAssert) soft(Assertions.assertThat(actual));
  }

}
