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

import static java.util.Arrays.stream;
import static java.util.Objects.requireNonNull;
import static org.assertj.core.configuration.ConfigurationProvider.CONFIGURATION_PROVIDER;
import static org.assertj.core.data.Percentage.withPercentage;
import static org.assertj.core.util.Preconditions.checkArgument;
import static org.assertj.core.util.Throwables.getStackTrace;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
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
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalUnit;
import java.util.ArrayList;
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
import java.util.function.Consumer;
import java.util.function.DoublePredicate;
import java.util.function.Function;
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
import org.assertj.core.api.filter.Filters;
import org.assertj.core.api.filter.InFilter;
import org.assertj.core.api.filter.NotFilter;
import org.assertj.core.api.filter.NotInFilter;
import org.assertj.core.api.throwing.ThrowingSupplier;
import org.assertj.core.condition.AllOf;
import org.assertj.core.condition.AnyOf;
import org.assertj.core.condition.DoesNotHave;
import org.assertj.core.condition.Not;
import org.assertj.core.configuration.Configuration;
import org.assertj.core.configuration.ConfigurationProvider;
import org.assertj.core.data.Index;
import org.assertj.core.data.MapEntry;
import org.assertj.core.data.Offset;
import org.assertj.core.data.Percentage;
import org.assertj.core.data.TemporalUnitLessThanOffset;
import org.assertj.core.data.TemporalUnitOffset;
import org.assertj.core.data.TemporalUnitWithinOffset;
import org.assertj.core.description.Description;
import org.assertj.core.error.AssertionErrorCreator;
import org.assertj.core.groups.Properties;
import org.assertj.core.groups.Tuple;
import org.assertj.core.internal.annotation.Contract;
import org.assertj.core.presentation.Representation;
import org.assertj.core.presentation.StandardRepresentation;
import org.assertj.core.util.Executable;
import org.assertj.core.util.Files;
import org.assertj.core.util.Paths;
import org.assertj.core.util.URLs;
import org.assertj.core.util.introspection.FieldSupport;
import org.assertj.core.util.introspection.Introspection;

/// Entry point for assertion methods for different types. Each method in this class is a factory method for a
/// type-specific assertion object.
///
/// For example:
///
/// ```java
/// int removed = employees.removeFired();
/// assertThat(removed).isZero();
///
/// List<Employee> newEmployees = employees.hired(TODAY);
/// assertThat(newEmployees).hasSize(6);
/// ```
///
/// When a compiler ambiguity error occurs (e.g., for types that implement multiple interfaces each having a
/// corresponding `assertThat` overload), use the explicit `assertThat<Type>` helpers such as
/// [#assertThatCharSequence], [#assertThatIterable], [#assertThatComparable],
/// or [#assertThatObject].
///
/// @author Alex Ruiz
/// @author Yvonne Wang
/// @author David DIDIER
/// @author Ted Young
/// @author Joel Costigliola
/// @author Matthieu Baechler
/// @author Mikhail Mazursky
/// @author Nicolas François
/// @author Julien Meddah
/// @author William Bakker
/// @author William Delanoue
@CheckReturnValue
public class Assertions implements InstanceOfAssertFactories {

  static {
    // just call a method to trigger loading the ConfigurationProvider and thus look for any registered Configuration
    ConfigurationProvider.class.hashCode();
  }

  /// Creates a new [Assertions].
  protected Assertions() {}

  /// Create assertion for [Predicate].
  ///
  /// @param actual the actual value.
  /// @param <T> the type of the value contained in the [Predicate].
  /// @return the created assertion object.
  /// @since 3.5.0
  public static <T> PredicateAssert<T> assertThat(Predicate<T> actual) {
    return PredicateAssert.assertThatPredicate(actual);
  }

  /**
   * Create assertion for {@link Predicate}.
   * <p>
   * Use this over {@link #assertThat(Predicate)} in case of ambiguous method resolution when the object under test
   * implements several interfaces Assertj provides <code>assertThat</code> for.
   *
   * @param actual the actual value.
   * @param <T> the type of the value contained in the {@link Predicate}.
   * @return the created assertion object.
   * @since 3.23.0
   */
  public static <T> PredicateAssert<T> assertThatPredicate(Predicate<T> actual) {
    return assertThat(actual);
  }

  /// Create assertion for [IntPredicate].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.5.0
  public static IntPredicateAssert assertThat(IntPredicate actual) {
    return IntPredicateAssert.assertThatIntPredicate(actual);
  }

  /// Create assertion for [LongPredicate].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.5.0
  public static LongPredicateAssert assertThat(LongPredicate actual) {
    return LongPredicateAssert.assertThatLongPredicate(actual);
  }

  /// Create assertion for [DoublePredicate].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.5.0
  public static DoublePredicateAssert assertThat(DoublePredicate actual) {
    return DoublePredicateAssert.assertThatDoublePredicate(actual);
  }

  /// Create assertion for [java.util.concurrent.CompletableFuture].
  ///
  /// @param actual the actual value.
  /// @param <RESULT> the type of the value contained in the [java.util.concurrent.CompletableFuture].
  /// @return the created assertion object.
  public static <RESULT> CompletableFutureAssert<RESULT> assertThat(CompletableFuture<RESULT> actual) {
    return new CompletableFutureAssert<>(actual);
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
  public static <RESULT> CompletableFutureAssert<RESULT> assertThat(CompletionStage<RESULT> actual) {
    return CompletableFutureAssert.assertThatCompletionStage(actual);
  }

  /// Create assertion for [java.util.Optional].
  ///
  /// @param actual the actual value.
  /// @param <VALUE> the type of the value contained in the [java.util.Optional].
  /// @return the created assertion object.
  public static <VALUE> OptionalAssert<VALUE> assertThat(Optional<VALUE> actual) {
    return new OptionalAssert<>(actual);
  }

  /// Create assertion for [java.util.OptionalDouble].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static OptionalDoubleAssert assertThat(OptionalDouble actual) {
    return new OptionalDoubleAssert(actual);
  }

  /// Create assertion for [java.util.OptionalInt].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static OptionalIntAssert assertThat(OptionalInt actual) {
    return new OptionalIntAssert(actual);
  }

  /// Create assertion for [java.util.OptionalInt].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static OptionalLongAssert assertThat(OptionalLong actual) {
    return new OptionalLongAssert(actual);
  }

  /// Create assertion for [java.util.regex.Matcher].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static MatcherAssert assertThat(Matcher actual) {
    return new MatcherAssert(actual);
  }

  /// Creates a new instance of [BigDecimalAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractBigDecimalAssert<?> assertThat(BigDecimal actual) {
    return new BigDecimalAssert(actual);
  }

  /// Creates a new instance of [BigDecimalAssert].
  ///
  /// Use this over [#assertThat(BigDecimal)] in case of ambiguous method resolution when the object under test
  /// is a bounded generic type, e.g., `<T extends BigDecimal>`.
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.28.0
  public static AbstractBigDecimalAssert<?> assertThatBigDecimal(BigDecimal actual) {
    return assertThat(actual);
  }

  /// Creates a new instance of [BigIntegerAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  public static AbstractBigIntegerAssert<?> assertThat(BigInteger actual) {
    return new BigIntegerAssert(actual);
  }

  /// Creates a new instance of [BigIntegerAssert].
  ///
  /// Use this over [#assertThat(BigInteger)] in case of ambiguous method resolution when the object under test
  /// is a bounded generic type, e.g., `<T extends BigInteger>`.
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.28.0
  public static AbstractBigIntegerAssert<?> assertThatBigInteger(BigInteger actual) {
    return assertThat(actual);
  }

  /// Creates a new instance of [UriAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractUriAssert<?> assertThat(URI actual) {
    return new UriAssert(actual);
  }

  /// Creates a new instance of [UrlAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractUrlAssert<?> assertThat(URL actual) {
    return new UrlAssert(actual);
  }

  /// Creates a new instance of [BooleanAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractBooleanAssert<?> assertThat(boolean actual) {
    return new BooleanAssert(actual);
  }

  /// Creates a new instance of [BooleanAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractBooleanAssert<?> assertThat(Boolean actual) {
    return new BooleanAssert(actual);
  }

  /// Creates a new instance of [BooleanArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractBooleanArrayAssert<?> assertThat(boolean[] actual) {
    return new BooleanArrayAssert(actual);
  }

  /// Creates a new instance of [Boolean2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  public static Boolean2DArrayAssert assertThat(boolean[][] actual) {
    return new Boolean2DArrayAssert(actual);
  }

  /// Creates a new instance of [ByteAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractByteAssert<?> assertThat(byte actual) {
    return new ByteAssert(actual);
  }

  /// Creates a new instance of [ByteAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractByteAssert<?> assertThat(Byte actual) {
    return new ByteAssert(actual);
  }

  /// Creates a new instance of [ByteArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractByteArrayAssert<?> assertThat(byte[] actual) {
    return new ByteArrayAssert(actual);
  }

  /// Creates a new instance of [Byte2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  public static Byte2DArrayAssert assertThat(byte[][] actual) {
    return new Byte2DArrayAssert(actual);
  }

  /// Creates a new instance of [CharacterAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractCharacterAssert<?> assertThat(char actual) {
    return new CharacterAssert(actual);
  }

  /// Creates a new instance of [CharArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractCharArrayAssert<?> assertThat(char[] actual) {
    return new CharArrayAssert(actual);
  }

  /// Creates a new instance of [CharArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  public static Char2DArrayAssert assertThat(char[][] actual) {
    return new Char2DArrayAssert(actual);
  }

  /// Creates a new instance of [CharacterAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractCharacterAssert<?> assertThat(Character actual) {
    return new CharacterAssert(actual);
  }

  /// Creates a new instance of [ClassAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static ClassAssert assertThat(Class<?> actual) {
    return new ClassAssert(actual);
  }

  /// Creates a new instance of [DoubleAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractDoubleAssert<?> assertThat(double actual) {
    return new DoubleAssert(actual);
  }

  /// Creates a new instance of [DoubleAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractDoubleAssert<?> assertThat(Double actual) {
    return new DoubleAssert(actual);
  }

  /// Creates a new instance of [DoubleArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractDoubleArrayAssert<?> assertThat(double[] actual) {
    return new DoubleArrayAssert(actual);
  }

  /// Creates a new instance of [Double2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  public static Double2DArrayAssert assertThat(double[][] actual) {
    return new Double2DArrayAssert(actual);
  }

  /// Creates a new instance of [FileAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractFileAssert<?> assertThat(File actual) {
    return new FileAssert(actual);
  }

  /// Creates a new instance of [FileAssert].
  ///
  /// Use this over [#assertThat(File)] in case of ambiguous method resolution when the object under test
  /// is a bounded generic type, e.g., `<T extends File>`.
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.28.0
  public static AbstractFileAssert<?> assertThatFile(File actual) {
    return assertThat(actual);
  }

  /// Create assertion for [java.util.concurrent.Future].
  ///
  /// @param actual the actual value.
  /// @param <RESULT> the type of the value contained in the [java.util.concurrent.Future].
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  public static <RESULT> FutureAssert<RESULT> assertThat(Future<RESULT> actual) {
    return new FutureAssert<>(actual);
  }

  /// Creates a new instance of [InputStreamAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractInputStreamAssert<?, ? extends InputStream> assertThat(InputStream actual) {
    return new InputStreamAssert(actual);
  }

  /// Creates a new instance of [FloatAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractFloatAssert<?> assertThat(float actual) {
    return new FloatAssert(actual);
  }

  /// Creates a new instance of [FloatAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractFloatAssert<?> assertThat(Float actual) {
    return new FloatAssert(actual);
  }

  /// Creates a new instance of [FloatArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractFloatArrayAssert<?> assertThat(float[] actual) {
    return new FloatArrayAssert(actual);
  }

  /// Creates a new instance of [IntegerAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractIntegerAssert<?> assertThat(int actual) {
    return new IntegerAssert(actual);
  }

  /// Creates a new instance of [IntArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractIntArrayAssert<?> assertThat(int[] actual) {
    return new IntArrayAssert(actual);
  }

  /// Creates a new instance of [Int2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  public static Int2DArrayAssert assertThat(int[][] actual) {
    return new Int2DArrayAssert(actual);
  }

  /// Creates a new instance of [Float2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  public static Float2DArrayAssert assertThat(float[][] actual) {
    return new Float2DArrayAssert(actual);
  }

  /// Creates a new instance of [IntegerAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractIntegerAssert<?> assertThat(Integer actual) {
    return new IntegerAssert(actual);
  }

  /**
   * Creates a new instance of <code>{@link LongAssert}</code>.
   *
   * @param actual the actual value.
   * @return the created assertion object.
   */
  public static AbstractLongAssert<?> assertThat(long actual) {
    return new LongAssert(actual);
  }

  /// Creates a new instance of [LongAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractLongAssert<?> assertThat(Long actual) {
    return new LongAssert(actual);
  }

  /// Creates a new instance of [LongArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractLongArrayAssert<?> assertThat(long[] actual) {
    return new LongArrayAssert(actual);
  }

  /// Creates a new instance of [Long2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  public static Long2DArrayAssert assertThat(long[][] actual) {
    return new Long2DArrayAssert(actual);
  }

  /// Creates a new instance of [ObjectAssert].
  ///
  /// @param <T> the type of the actual value.
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static <T> ObjectAssert<T> assertThat(T actual) {
    return new ObjectAssert<>(actual);
  }

  /// Creates a new instance of [ObjectArrayAssert].
  ///
  /// @param <T> the actual's elements type.
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static <T> ObjectArrayAssert<T> assertThat(T[] actual) {
    return new ObjectArrayAssert<>(actual);
  }

  /// Creates a new instance of [Object2DArrayAssert].
  ///
  /// @param <T> the actual's elements type.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  public static <T> Object2DArrayAssert<T> assertThat(T[][] actual) {
    return new Object2DArrayAssert<>(actual);
  }

  /// Creates a new instance of [ShortAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractShortAssert<?> assertThat(short actual) {
    return new ShortAssert(actual);
  }

  /// Creates a new instance of [ShortAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractShortAssert<?> assertThat(Short actual) {
    return new ShortAssert(actual);
  }

  /// Creates a new instance of [ShortArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractShortArrayAssert<?> assertThat(short[] actual) {
    return new ShortArrayAssert(actual);
  }

  /// Creates a new instance of [Short2DArrayAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  public static Short2DArrayAssert assertThat(short[][] actual) {
    return new Short2DArrayAssert(actual);
  }

  /// Creates a new instance of [DateAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractDateAssert<?> assertThat(Date actual) {
    return new DateAssert(actual);
  }

  /// Creates a new instance of [DateAssert].
  ///
  /// Use this over [#assertThat(Date)] in case of ambiguous method resolution when the object under test
  /// is a bounded generic type, e.g., `<T extends Date>`.
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.28.0
  public static AbstractDateAssert<?> assertThatDate(Date actual) {
    return assertThat(actual);
  }

  /// Creates a new instance of [ZonedDateTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractZonedDateTimeAssert<?> assertThat(ZonedDateTime actual) {
    return new ZonedDateTimeAssert(actual);
  }

  /// Creates a new instance of [TemporalAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.26.1
  public static TemporalAssert assertThatTemporal(Temporal actual) {
    return new TemporalAssert(actual);
  }

  /// Creates a new instance of [LocalDateTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractLocalDateTimeAssert<?> assertThat(LocalDateTime actual) {
    return new LocalDateTimeAssert(actual);
  }

  /// Creates a new instance of [java.time.OffsetDateTime].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractOffsetDateTimeAssert<?> assertThat(OffsetDateTime actual) {
    return new OffsetDateTimeAssert(actual);
  }

  /// Create assertion for [java.time.OffsetTime].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractOffsetTimeAssert<?> assertThat(OffsetTime actual) {
    return new OffsetTimeAssert(actual);
  }

  /// Creates a new instance of [LocalTimeAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractLocalTimeAssert<?> assertThat(LocalTime actual) {
    return new LocalTimeAssert(actual);
  }

  /// Creates a new instance of [LocalDateAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractLocalDateAssert<?> assertThat(LocalDate actual) {
    return new LocalDateAssert(actual);
  }

  /// Creates a new instance of [YearMonthAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.26.0
  public static AbstractYearMonthAssert<?> assertThat(YearMonth actual) {
    return new YearMonthAssert(actual);
  }

  /// Creates a new instance of [InstantAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.7.0
  public static AbstractInstantAssert<?> assertThat(Instant actual) {
    return new InstantAssert(actual);
  }

  /// Creates a new instance of [DurationAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.15.0
  public static AbstractDurationAssert<?> assertThat(Duration actual) {
    return new DurationAssert(actual);
  }

  /// Creates a new instance of [PeriodAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.17.0
  public static AbstractPeriodAssert<?> assertThat(Period actual) {
    return new PeriodAssert(actual);
  }

  /// Create assertion for [AtomicBoolean].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  public static AtomicBooleanAssert assertThat(AtomicBoolean actual) {
    return new AtomicBooleanAssert(actual);
  }

  /// Create assertion for [AtomicInteger].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  public static AtomicIntegerAssert assertThat(AtomicInteger actual) {
    return new AtomicIntegerAssert(actual);
  }

  /// Create int[] assertion for [AtomicIntegerArray].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  public static AtomicIntegerArrayAssert assertThat(AtomicIntegerArray actual) {
    return new AtomicIntegerArrayAssert(actual);
  }

  /// Create assertion for [AtomicIntegerFieldUpdater].
  ///
  /// @param actual the actual value.
  /// @param <OBJECT> the type of the object holding the updatable field.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  public static <OBJECT> AtomicIntegerFieldUpdaterAssert<OBJECT> assertThat(AtomicIntegerFieldUpdater<OBJECT> actual) {
    return new AtomicIntegerFieldUpdaterAssert<>(actual);
  }

  /// Create assertion for [LongAdder].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.16.0
  public static LongAdderAssert assertThat(LongAdder actual) {
    return new LongAdderAssert(actual);
  }

  /// Create assertion for [AtomicLong].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  public static AtomicLongAssert assertThat(AtomicLong actual) {
    return new AtomicLongAssert(actual);
  }

  /// Create assertion for [AtomicLongArray].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  public static AtomicLongArrayAssert assertThat(AtomicLongArray actual) {
    return new AtomicLongArrayAssert(actual);
  }

  /// Create assertion for [AtomicLongFieldUpdater].
  ///
  /// @param actual the actual value.
  /// @param <OBJECT> the type of the object holding the updatable field.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  public static <OBJECT> AtomicLongFieldUpdaterAssert<OBJECT> assertThat(AtomicLongFieldUpdater<OBJECT> actual) {
    return new AtomicLongFieldUpdaterAssert<>(actual);
  }

  /// Create assertion for [AtomicReference].
  ///
  /// @param actual the actual value.
  /// @param <VALUE> the type of the value contained in the [AtomicReference].
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  public static <VALUE> AtomicReferenceAssert<VALUE> assertThat(AtomicReference<VALUE> actual) {
    return new AtomicReferenceAssert<>(actual);
  }

  /// Create assertion for [AtomicReferenceArray].
  ///
  /// @param actual the actual value.
  /// @param <ELEMENT> the type of the value contained in the [AtomicReferenceArray].
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  public static <ELEMENT> AtomicReferenceArrayAssert<ELEMENT> assertThat(AtomicReferenceArray<ELEMENT> actual) {
    return new AtomicReferenceArrayAssert<>(actual);
  }

  /// Create assertion for [AtomicReferenceFieldUpdater].
  ///
  /// @param actual the actual value.
  /// @param <FIELD> the type of the field which gets updated by the [AtomicReferenceFieldUpdater].
  /// @param <OBJECT> the type of the object holding the updatable field.
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  public static <FIELD, OBJECT> AtomicReferenceFieldUpdaterAssert<FIELD, OBJECT> assertThat(AtomicReferenceFieldUpdater<OBJECT, FIELD> actual) {
    return new AtomicReferenceFieldUpdaterAssert<>(actual);
  }

  /// Create assertion for [AtomicMarkableReference].
  ///
  /// @param actual the actual value.
  /// @param <VALUE> the type of the value contained in the [AtomicMarkableReference].
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  public static <VALUE> AtomicMarkableReferenceAssert<VALUE> assertThat(AtomicMarkableReference<VALUE> actual) {
    return new AtomicMarkableReferenceAssert<>(actual);
  }

  /// Create assertion for [AtomicStampedReference].
  ///
  /// @param actual the actual value.
  /// @param <VALUE> the type of the value contained in the [AtomicStampedReference].
  /// @return the created assertion object.
  /// @since 2.7.0 / 3.7.0
  public static <VALUE> AtomicStampedReferenceAssert<VALUE> assertThat(AtomicStampedReference<VALUE> actual) {
    return new AtomicStampedReferenceAssert<>(actual);
  }

  /// Creates a new instance of [ThrowableAssert].
  ///
  /// @param <T> the type of the actual throwable.
  /// @param actual the actual value.
  /// @return the created [ThrowableAssert].
  public static <T extends Throwable> AbstractThrowableAssert<?, T> assertThat(T actual) {
    return new ThrowableAssert<>(actual);
  }

  /**
   * Creates a new instance of <code>{@link ThrowableAssert}</code>.
   * <p>
   * This overload's purpose is to disambiguate the call for <code>{@link SQLException}</code>.
   * Indeed, this class implements <code>{@link Iterable}</code> and is considered ambiguous.
   *
   * @param <T> the type of the actual SQL exception.
   * @param actual the actual value.
   * @return the created {@link ThrowableAssert}.
   * @since 4.0.0
   */
  public static <T extends SQLException> AbstractThrowableAssert<?, T> assertThat(T actual) {
    return new ThrowableAssert<>(actual);
  }

  /**
   * Allows to capture and then assert on a {@link Throwable} (easier done with lambdas).
   * <p>
   * Java 8 example :
   * <pre><code class='java'> {@literal @}Test
   *  public void testException() {
   *    assertThatThrownBy(() -&gt; { throw new Exception("boom!"); }).isInstanceOf(Exception.class)
   *                                                               .hasMessageContaining("boom");
   * }</code></pre>
   *
   * If the provided {@link ThrowingCallable} does not raise an exception, an error is immediately thrown,
   * in that case the test description provided with {@link AbstractAssert#as(String, Object...) as(String, Object...)} is not honored.<br>
   * To use a test description, use {@link #catchThrowable(ThrowingCallable)} as shown below:
   * <pre><code class='java'> // assertion will fail but "display me" won't appear in the error
   * assertThatThrownBy(() -&gt; {}).as("display me")
   *                             .isInstanceOf(Exception.class);
   *
   * // assertion will fail AND "display me" will appear in the error
   * Throwable thrown = catchThrowable(() -&gt; {});
   * assertThat(thrown).as("display me")
   *                   .isInstanceOf(Exception.class);</code></pre>
   *
   * Alternatively you can also use <code>assertThatCode(ThrowingCallable)</code> for the test description provided
   * with {@link AbstractAssert#as(String, Object...) as(String, Object...)} to always be honored.
   *
   * @param shouldRaiseThrowable The {@link ThrowingCallable} or lambda with the code that should raise the throwable.
   * @return the created {@link ThrowableAssert}.
   */
  @CanIgnoreReturnValue
  public static AbstractThrowableAssert<?, ? extends Throwable> assertThatThrownBy(ThrowingCallable shouldRaiseThrowable) {
    return assertThat(catchThrowable(shouldRaiseThrowable)).hasBeenThrown();
  }

  /// Captures the throwable raised by a supplier for further assertions.
  /// If the supplier returns normally, fails immediately and includes its returned value in the error message.
  /// The supplier is invoked exactly once.
  ///
  /// ```java
  /// // assertion succeeds
  /// assertThatThrownBySupplier(() -> Integer.parseInt("not a number")).isInstanceOf(NumberFormatException.class);
  ///
  /// // assertion fails with a message including the returned value, 42
  /// assertThatThrownBySupplier(() -> 42);
  /// ```
  ///
  /// A description chained with `as(...)` cannot describe this immediate failure.
  /// Use [#assertThatThrownBySupplier(ThrowingSupplier, String, Object...)] instead.
  ///
  /// @param supplier the supplier that should raise a throwable
  /// @return the created throwable assertion
  /// @throws AssertionError if the supplier returns normally
  /// @throws NullPointerException if the supplier is null
  /// @since 4.0.0
  @CanIgnoreReturnValue
  public static AbstractThrowableAssert<?, ? extends Throwable> assertThatThrownBySupplier(ThrowingSupplier<?> supplier) {
    return ThrowableAssert.assertThrownBySupplier(supplier, Assertions::assertThat);
  }

  /// Captures the throwable raised by a supplier, using the given assertion description.
  /// If the supplier returns normally, fails immediately with the description and returned value.
  /// The supplier is invoked exactly once.
  ///
  /// ```java
  /// // assertion succeeds
  /// assertThatThrownBySupplier(() -> Integer.parseInt("NaN"), "parsing %s", "NaN").isInstanceOf(NumberFormatException.class);
  ///
  /// // assertion fails with a message including the returned value, 42 and the given description "parsing NaN"
  /// assertThatThrownBySupplier(() -> 42, "parsing %s", "NaN");
  /// ```
  ///
  /// @param supplier the supplier that should raise a throwable
  /// @param description the assertion description
  /// @param args optional arguments if the description is a format string
  /// @return the created throwable assertion
  /// @throws AssertionError if the supplier returns normally
  /// @throws NullPointerException if the supplier is null
  /// @see #assertThatThrownBySupplier(ThrowingSupplier)
  /// @since 4.0.0
  @CanIgnoreReturnValue
  public static AbstractThrowableAssert<?, ? extends Throwable> assertThatThrownBySupplier(ThrowingSupplier<?> supplier,
                                                                                           String description, Object... args) {
    return ThrowableAssert.assertThrownBySupplier(supplier, throwable -> assertThat(throwable).as(description, args));
  }

  /**
   * Allows to capture and then assert on a {@link Throwable} like {@code assertThatThrownBy(ThrowingCallable)} but this method
   * let you set the assertion description the same way you do with {@link AbstractAssert#as(String, Object...) as(String, Object...)}.
   * <p>
   * Example:
   * <pre><code class='java'> {@literal @}Test
   *  public void testException() {
   *    // if this assertion failed (but it doesn't), the error message would start with [Test explosive code]
   *    assertThatThrownBy(() -&gt; { throw new IOException("boom!"); }, "Test explosive code")
   *             .isInstanceOf(IOException.class)
   *             .hasMessageContaining("boom");
   * }</code></pre>
   *
   * If the provided {@link ThrowingCallable ThrowingCallable} does not raise an exception, an error is immediately thrown.
   * <p>
   * The test description provided is honored but not the one with {@link AbstractAssert#as(String, Object...) as(String, Object...)}, example:
   * <pre><code class='java'> // assertion will fail but "display me" won't appear in the error message
   * assertThatThrownBy(() -&gt; {}).as("display me")
   *                             .isInstanceOf(Exception.class);
   *
   * // assertion will fail AND "display me" will appear in the error message
   * assertThatThrownBy(() -&gt; {}, "display me")
   *                             .isInstanceOf(Exception.class);</code></pre>
   *
   * @param shouldRaiseThrowable The {@link ThrowingCallable} or lambda with the code that should raise the throwable.
   * @param description the new description to set.
   * @param args optional parameter if description is a format String.
   *
   * @return the created {@link ThrowableAssert}.
   *
   * @since 3.9.0
   */
  @CanIgnoreReturnValue
  public static AbstractThrowableAssert<?, ? extends Throwable> assertThatThrownBy(ThrowingCallable shouldRaiseThrowable,
                                                                                   String description, Object... args) {
    return assertThat(catchThrowable(shouldRaiseThrowable)).as(description, args).hasBeenThrown();
  }

  /// Allows to capture and then assert on a [Throwable] (easier done with lambdas).
  ///
  /// The main difference with `assertThatThrownBy(ThrowingCallable)` is that
  /// this method does not fail if no exception was thrown.
  ///
  /// Example :
  /// ```java
  /// ThrowingCallable boomCode = () -> {
  ///   throw new Exception("boom!");
  /// };
  /// ThrowingCallable doNothing = () -> {};
  ///
  /// // assertions succeed
  /// assertThatCode(doNothing).doesNotThrowAnyException();
  /// assertThatCode(boomCode).isInstanceOf(Exception.class)
  ///                         .hasMessageContaining("boom");
  ///
  /// // assertion fails
  /// assertThatCode(boomCode).doesNotThrowAnyException();
  /// ```
  ///
  /// Contrary to `assertThatThrownBy(ThrowingCallable)` the test description provided with
  /// [as(String, Object...)][AbstractAssert#as(String, Object...)] is always honored as shown below.
  ///
  /// ```java
  /// ThrowingCallable doNothing = () -> {};
  ///
  /// // assertion fails and "display me" appears in the assertion error
  /// assertThatCode(doNothing).as("display me")
  ///                          .isInstanceOf(Exception.class);
  /// ```
  ///
  /// This method was not named `assertThat` because the java compiler reported it ambiguous when used directly with a
  /// lambda :(
  ///
  /// @param shouldRaiseOrNotThrowable The [ThrowingCallable] or lambda with the code that should raise the throwable.
  /// @return the created [ThrowableAssert].
  /// @since 3.7.0
  public static AbstractThrowableAssert<?, ? extends Throwable> assertThatCode(ThrowingCallable shouldRaiseOrNotThrowable) {
    Throwable actual = null;
    try {
      actual = catchThrowable(shouldRaiseOrNotThrowable);
    } catch (AssertionError e) {
      // do nothing to keep previous catchThrowable behavior
    }
    return assertThat(actual);
  }

  /// Creates a new instance of [ObjectAssert] for any object.
  ///
  /// This overload is useful, when an overloaded method of assertThat(...) takes precedence over the generic
  /// [#assertThat(Object)].
  ///
  /// Example:
  ///
  /// Cast necessary because [#assertThat(List)] "forgets" actual type:
  /// ```text
  /// assertThat(new LinkedList<>(asList("abc"))).matches(list -> ((Deque<String>) list).getFirst().equals("abc"));
  /// ```
  /// No cast needed, but also no additional list assertions:
  /// ```text
  /// assertThatObject(new LinkedList<>(asList("abc"))).matches(list -> list.getFirst().equals("abc"));
  /// ```
  ///
  /// @param <T> the type of the actual value.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.12.0
  public static <T> ObjectAssert<T> assertThatObject(T actual) {
    return assertThat(actual);
  }

  /// Uses the given instance as the instance under test for all the assertions expressed as the passed [Consumer].
  ///
  /// This is useful to avoid repeating getting the instance to test, a bit like a
  /// [with](https://mrhaki.blogspot.com/2009/09/groovy-goodness-with-method.html) block which turns the target into the
  /// equivalent of `this` (as in Groovy for example).
  ///
  /// Example:
  /// ```java
  /// assertWith(team.getPlayers().get(0).getStats(),
  ///            stats -> {
  ///              assertThat(stats.pointPerGame).isGreaterThan(25.7);
  ///              assertThat(stats.assistsPerGame).isGreaterThan(7.2);
  ///              assertThat(stats.reboundsPerGame).isBetween(9, 12);
  ///            });
  /// ```
  ///
  /// `assertWith` is variation of [AbstractAssert#satisfies(Consumer\[\])] hopefully easier to find for some users.
  ///
  /// @param <T> the type of the actual value.
  /// @param actual the actual value.
  /// @param requirements to assert on the actual object - must not be null.
  /// @return the created assertion object.
  /// @since 3.20.0
  @CanIgnoreReturnValue
  @SafeVarargs
  public static <T> ObjectAssert<T> assertWith(T actual, Consumer<T>... requirements) {
    return assertThat(actual).satisfies(requirements);
  }

  /**
   * Allows catching a {@link Throwable} more easily when used with Java 8 lambdas.
   * <p>
   * This caught {@link Throwable} can then be asserted.
   * <p>
   * If no throwable is thrown, this method throws an {@link AssertionError}.
   * <p>
   * If you need to assert on the real type of Throwable caught (e.g. IOException), use
   * {@link #catchThrowableOfType(Class, ThrowingCallable)}.
   * <p>
   * Example:
   * <pre><code class='java'>{@literal @}Test
   * public void testException() {
   *   // when
   *   Throwable thrown = catchThrowable(() -&gt; { throw new Exception("boom!"); });
   *
   *   // then
   *   assertThat(thrown).isInstanceOf(Exception.class)
   *                     .hasMessageContaining("boom");
   * } </code></pre>
   *
   * @param shouldRaiseThrowable The lambda with the code that should raise the throwable.
   * @return The captured throwable.
   * @throws AssertionError if shouldRaiseThrowable did not throw any throwable.
   * @see #catchThrowableOfType(Class, ThrowingCallable)
   */
  public static Throwable catchThrowable(ThrowingCallable shouldRaiseThrowable) {
    return ThrowableAssert.catchThrowable(shouldRaiseThrowable);
  }

  /**
   * Allows catching a {@link Throwable} of a specific type.
   * <p>
   * If no throwable is thrown, this method throws an {@link AssertionError}.
   * <p>
   * Example:
   * <pre><code class='java'> class TextException extends Exception {
   *   int line;
   *   int column;
   *
   *   public TextException(String msg, int line, int column) {
   *     super(msg);
   *     this.line = line;
   *     this.column = column;
   *   }
   * }
   *
   * TextException textException = catchThrowableOfType(TextException.class,
   *                                                    () -&gt; { throw new TextException("boom!", 1, 5); });
   * // assertions succeed:
   * assertThat(textException).hasMessage("boom!");
   * assertThat(textException.line).isEqualTo(1);
   * assertThat(textException.column).isEqualTo(5);
   *
   *
   * // fails as TextException is not a RuntimeException
   * catchThrowableOfType(RuntimeException.class, () -&gt; { throw new TextException("boom!", 1, 5); });
   *
   * // fails as no exception is thrown
   * catchThrowableOfType(Exception.class, () -&gt; {});</code></pre>
   *
   * @param <THROWABLE> the {@link Throwable} type.
   * @param shouldRaiseThrowable The lambda with the code that should raise the throwable.
   * @param type The type of throwable that the code is expected to raise.
   * @return The captured throwable.
   * @throws AssertionError if shouldRaiseThrowable did not throw any throwable.
   * @see #catchThrowable(ThrowingCallable)
   * @since 3.26.0
   */
  public static <THROWABLE extends Throwable> THROWABLE catchThrowableOfType(Class<THROWABLE> type,
                                                                             ThrowingCallable shouldRaiseThrowable) {
    return ThrowableAssert.catchThrowableOfType(type, shouldRaiseThrowable);
  }

  /**
   * Allows catching an instance of {@link Exception}.
   * <p>
   * If no {@link Exception} is thrown, this method throws an {@link AssertionError}.
   * <p>
   * Example:
   * <pre><code class='java'>
   * Exception exception = catchException(() -&gt; {throw new Exception("boom!");});
   * // assertions succeed
   * assertThat(exception).hasMessage("boom!");
   *
   * // fails as the thrown instance is not an Exception
   * catchException(() -&gt; {throw new Throwable("boom!");});
   *
   *  // fails as no exception is thrown
   *  catchException(() -&gt; {});</code></pre>
   *
   * @param throwingCallable The lambda with the code that should raise the exception.
   * @return The captured exception.
   * @throws AssertionError if throwingCallable did not throw any {@link Exception}.
   * @see #catchThrowable(ThrowingCallable)
   * @since 3.22.0
   */
  public static Exception catchException(ThrowingCallable throwingCallable) {
    return catchThrowableOfType(Exception.class, throwingCallable);
  }

  /**
   * Allows catching an instance of {@link RuntimeException}.
   * <p>
   * If no {@link RuntimeException} is thrown, this method throws an {@link AssertionError}.
   * <p>
   * Example:
   * <pre><code class='java'> RuntimeException runtimeException = catchRuntimeException(() -&gt; {throw new RuntimeException("boom!");});
   * // assertion succeeds:
   * assertThat(runtimeException).hasMessage("boom!");
   *
   * // fails as the thrown instance is not an RuntimeException
   * catchRuntimeException(() -&gt; {throw new Exception("boom!");});
   *
   *  // fails as no RuntimeException is thrown
   *  catchRuntimeException(() -&gt; {});</code></pre>
   *
   * @param throwingCallable The lambda with the code that should raise the exception.
   * @return The captured exception.
   * @throws AssertionError if throwingCallable did not throw any {@link RuntimeException}.
   * @see #catchThrowableOfType(Class, ThrowingCallable)
   * @since 3.22.0
   */
  public static RuntimeException catchRuntimeException(ThrowingCallable throwingCallable) {
    return catchThrowableOfType(RuntimeException.class, throwingCallable);
  }

  /**
   * Allows catching an instance of {@link NullPointerException}.
   * <p>
   * If no {@link NullPointerException} is thrown, this method throws an {@link AssertionError}.
   * <p>
   * Example:
   * <pre><code class='java'>
   * NullPointerException nullPointerException = catchNullPointerException(() -&gt; {throw new NullPointerException("boom!");});
   * // assertion succeeds:
   * assertThat(nullPointerException).hasMessage("boom!");
   *
   * // fails as the thrown instance is not an NullPointerException
   * catchNullPointerException(() -&gt; {throw new Exception("boom!");});
   *
   *  // fails as no NullPointerException is thrown
   *  catchNullPointerException(() -&gt; {});</code></pre>
   *
   * @param throwingCallable The lambda with the code that should raise the exception.
   * @return The captured exception.
   * @throws AssertionError if throwingCallable did not throw any {@link NullPointerException}.
   * @see #catchThrowableOfType(Class, ThrowingCallable)
   * @since 3.22.0
   */
  public static NullPointerException catchNullPointerException(ThrowingCallable throwingCallable) {
    return catchThrowableOfType(NullPointerException.class, throwingCallable);
  }

  /**
   * Allows catching an instance of {@link IllegalArgumentException}.
   * <p>
   * If no {@link IllegalArgumentException} is thrown, this method throws an {@link AssertionError}.
   * <p>
   * Example:
   * <pre><code class='java'>
   * IllegalArgumentException illegalArgumentException = catchIllegalArgumentException(() -&gt; {throw new IllegalArgumentException("boom!");});
   * // assertion succeeds:
   * assertThat(illegalArgumentException).hasMessage("boom!");
   *
   * // fails as the thrown instance is not an IllegalArgumentException
   * catchIllegalArgumentException(() -&gt; {throw new Exception("boom!");});
   *
   *  // fails as no IllegalArgumentException is thrown
   *  catchIllegalArgumentException(() -&gt; {});</code></pre>
   *
   * @param throwingCallable The lambda with the code that should raise the exception.
   * @return The captured exception.
   * @throws AssertionError if throwingCallable did not throw any {@link IllegalArgumentException}.
   * @see #catchThrowableOfType(Class, ThrowingCallable)
   * @since 3.22.0
   */
  public static IllegalArgumentException catchIllegalArgumentException(ThrowingCallable throwingCallable) {
    return catchThrowableOfType(IllegalArgumentException.class, throwingCallable);
  }

  /**
   * Allows catching an instance of {@link IOException}.
   * <p>
   * If no {@link IOException} is thrown, this method throws an {@link AssertionError}.
   * <p>
   * Example:
   * <pre><code class='java'>
   * IOException ioException = catchIOException(() -&gt; {throw new IOException("boom!");});
   * // assertion succeeds:
   * assertThat(ioException).hasMessage("boom!");
   *
   * // fails as the thrown instance is not an IOException
   * catchIOException(() -&gt; {throw new Exception("boom!");});
   *
   *  // fails as no IOException is thrown
   *  catchIOException(() -&gt; {});</code></pre>
   *
   * @param throwingCallable The lambda with the code that should raise the exception.
   * @return The captured exception.
   * @throws AssertionError if throwingCallable did not throw any {@link IOException}.
   * @see #catchThrowableOfType(Class, ThrowingCallable)
   * @since 3.22.0
   */
  public static IOException catchIOException(ThrowingCallable throwingCallable) {
    return catchThrowableOfType(IOException.class, throwingCallable);
  }

  /**
   * Allows catching an instance of {@link ReflectiveOperationException}.
   * <p>
   * If no {@link ReflectiveOperationException} is thrown, this method throws an {@link AssertionError}.
   * <p>
   * Example:
   * <pre><code class='java'>
   * ReflectiveOperationException reflectiveOperationException = catchReflectiveOperationException(() -&gt; {throw new ReflectiveOperationException("boom!");});
   * // assertion succeeds:
   * assertThat(reflectiveOperationException).hasMessage("boom!");
   *
   * // fails as the thrown instance is not an ReflectiveOperationException
   * catchReflectiveOperationException(() -&gt; {throw new Exception("boom!");});
   *
   *  // fails as no ReflectiveOperationException is thrown
   *  catchReflectiveOperationException(() -&gt; {});</code></pre>
   *
   * @param throwingCallable The lambda with the code that should raise the exception.
   * @return The captured exception.
   * @throws AssertionError if throwingCallable did not throw any {@link ReflectiveOperationException}.
   * @see #catchThrowableOfType(Class, ThrowingCallable)
   * @since 3.22.0
   */
  public static ReflectiveOperationException catchReflectiveOperationException(ThrowingCallable throwingCallable) {
    return catchThrowableOfType(ReflectiveOperationException.class, throwingCallable);
  }

  /**
   * Allows catching an instance of {@link IllegalStateException}.
   * <p>
   * If no {@link IllegalStateException} is thrown, this method throws an {@link AssertionError}.
   * <p>
   * Example:
   * <pre><code class='java'>
   * IllegalStateException illegalStateException = catchIllegalStateException(() -&gt; {throw new IllegalStateException("boom!");});
   * // assertion succeeds:
   * assertThat(illegalStateException).hasMessage("boom!");
   *
   * // fails as the thrown instance is not an IllegalStateException
   * catchIllegalStateException(() -&gt; {throw new Exception("boom!");});
   *
   *  // fails as no IllegalStateException is thrown
   *  catchIllegalStateException(() -&gt; {});</code></pre>
   *
   * @param throwingCallable The lambda with the code that should raise the exception.
   * @return The captured exception.
   * @throws AssertionError if throwingCallable did not throw any {@link IllegalStateException}.
   * @see #catchThrowableOfType(Class, ThrowingCallable)
   * @since 3.22.0
   */
  public static IllegalStateException catchIllegalStateException(ThrowingCallable throwingCallable) {
    return catchThrowableOfType(IllegalStateException.class, throwingCallable);
  }

  /**
   * Allows catching an instance of {@link IndexOutOfBoundsException}.
   * <p>
   * If no {@link IndexOutOfBoundsException} is thrown, this method throws an {@link AssertionError}.
   * <p>
   * Example:
   * <pre><code class='java'>
   * IndexOutOfBoundsException indexOutOfBoundsException = catchIndexOutOfBoundsException(() -&gt; {throw new IndexOutOfBoundsException("boom!");});
   * // assertion succeeds:
   * assertThat(indexOutOfBoundsException).hasMessage("boom!");
   *
   * // fails as the thrown instance is not an IndexOutOfBoundsException
   * catchIndexOutOfBoundsException(() -&gt; {throw new Exception("boom!");});
   *
   *  // fails as no IndexOutOfBoundsException is thrown
   *  catchIndexOutOfBoundsException(() -&gt; {});</code></pre>
   *
   * @param throwingCallable The lambda with the code that should raise the exception.
   * @return The captured exception.
   * @throws AssertionError if throwingCallable did not throw any {@link IndexOutOfBoundsException}.
   * @see #catchThrowableOfType(Class, ThrowingCallable)
   * @since 3.22.0
   */
  public static IndexOutOfBoundsException catchIndexOutOfBoundsException(ThrowingCallable throwingCallable) {
    return catchThrowableOfType(IndexOutOfBoundsException.class, throwingCallable);
  }

  /// Entry point to check that an exception of type T is thrown by a given `throwingCallable`
  /// which allows chaining assertions on the thrown exception.
  ///
  /// Example:
  /// ```java
  /// assertThatExceptionOfType(IOException.class).isThrownBy(() -> {
  ///   throw new IOException("boom!");
  /// }).withMessage("boom!");
  /// ```
  ///
  /// This method is more or less the same of [#assertThatThrownBy(ThrowingCallable)] but in a more natural way.
  ///
  /// @param <T> the exception type.
  /// @param exceptionType the exception type class.
  /// @return the created [ThrowableTypeAssert].
  public static <T extends Throwable> ThrowableTypeAssert<T> assertThatExceptionOfType(final Class<? extends T> exceptionType) {
    return new ThrowableTypeAssert<>(exceptionType);
  }

  /// Entry point to check that no exception of any type is thrown by a given `throwingCallable`.
  ///
  /// Example:
  /// ```java
  /// assertThatNoException().isThrownBy(() -> System.out.println("OK"));
  /// ```
  ///
  /// This method is more or less the same of `assertThatCode(...).doesNotThrowAnyException();` but in a more natural
  /// way.
  ///
  /// @return the created [NotThrownAssert].
  /// @since 3.17.0
  public static NotThrownAssert assertThatNoException() {
    return new NotThrownAssert();
  }

  /// Alias for [#assertThatExceptionOfType(Class)] for [NullPointerException].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.7.0
  public static ThrowableTypeAssert<NullPointerException> assertThatNullPointerException() {
    return assertThatExceptionOfType(NullPointerException.class);
  }

  /// Alias for [#assertThatExceptionOfType(Class)] for [IllegalArgumentException].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.7.0
  public static ThrowableTypeAssert<IllegalArgumentException> assertThatIllegalArgumentException() {
    return assertThatExceptionOfType(IllegalArgumentException.class);
  }

  /// Alias for [#assertThatExceptionOfType(Class)] for [IOException].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.7.0
  public static ThrowableTypeAssert<IOException> assertThatIOException() {
    return assertThatExceptionOfType(IOException.class);
  }

  /// Alias for [#assertThatExceptionOfType(Class)] for [IllegalStateException].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.7.0
  public static ThrowableTypeAssert<IllegalStateException> assertThatIllegalStateException() {
    return assertThatExceptionOfType(IllegalStateException.class);
  }

  /// Alias for [#assertThatExceptionOfType(Class)] for [Exception].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.23.0
  public static ThrowableTypeAssert<Exception> assertThatException() {
    return assertThatExceptionOfType(Exception.class);
  }

  /// Alias for [#assertThatExceptionOfType(Class)] for [RuntimeException].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.23.0
  public static ThrowableTypeAssert<RuntimeException> assertThatRuntimeException() {
    return assertThatExceptionOfType(RuntimeException.class);
  }

  /// Alias for [#assertThatExceptionOfType(Class)] for [ReflectiveOperationException].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.23.0
  public static ThrowableTypeAssert<ReflectiveOperationException> assertThatReflectiveOperationException() {
    return assertThatExceptionOfType(ReflectiveOperationException.class);
  }

  /// Alias for [#assertThatExceptionOfType(Class)] for [IndexOutOfBoundsException].
  ///
  /// @return the created [ThrowableTypeAssert].
  /// @since 3.23.0
  public static ThrowableTypeAssert<IndexOutOfBoundsException> assertThatIndexOutOfBoundsException() {
    return assertThatExceptionOfType(IndexOutOfBoundsException.class);
  }

  // -------------------------------------------------------------------------------------------------
  // fail methods : not assertions but here to have a single entry point to all AssertJ features.
  // -------------------------------------------------------------------------------------------------

  /// Sets whether we remove elements related to AssertJ from assertion error stack trace.
  ///
  /// Default is {@value org.assertj.core.configuration.Configuration#REMOVE_ASSERTJ_RELATED_ELEMENTS_FROM_STACK_TRACE}.
  ///
  /// @param removeAssertJRelatedElementsFromStackTrace flag.
  public static void setRemoveAssertJRelatedElementsFromStackTrace(boolean removeAssertJRelatedElementsFromStackTrace) {
    Fail.setRemoveAssertJRelatedElementsFromStackTrace(removeAssertJRelatedElementsFromStackTrace);
  }

  /// Throws an [AssertionError] with the given message.
  ///
  /// @param <T> dummy return value type
  /// @param failureMessage error message.
  /// @return nothing, it's just to be used in `doSomething(optional.orElseGet(() -> fail("boom")));`.
  /// @throws AssertionError with the given message.
  @CanIgnoreReturnValue
  @Contract("_ -> fail")
  public static <T> T fail(String failureMessage) {
    return Fail.fail(failureMessage);
  }

  /// Throws an [AssertionError] with an empty message to be used in code like:
  /// ```java
  /// doSomething(optional.orElseGet(() -> fail()));
  /// ```
  ///
  /// @param <T> dummy return value type
  /// @return nothing, it's just to be used in `doSomething(optional.orElseGet(() -> fail()));`.
  /// @throws AssertionError with an empty message.
  /// @since 3.26.0
  @CanIgnoreReturnValue
  @Contract(" -> fail")
  public static <T> T fail() {
    return Fail.fail();
  }

  /// Throws an [AssertionError] with the given message built as [String#format(String, Object...)].
  ///
  /// @param <T> dummy return value type
  /// @param failureMessage error message.
  /// @param args Arguments referenced by the format specifiers in the format string.
  /// @return nothing, it's just to be used in `doSomething(optional.orElseGet(() -> fail("b%s", "oom")));`.
  /// @throws AssertionError with the given built message.
  @CanIgnoreReturnValue
  @Contract("_, _ -> fail")
  public static <T> T fail(String failureMessage, Object... args) {
    return Fail.fail(failureMessage, args);
  }

  /// Throws an [AssertionError] with the given message and with the [Throwable] that caused the failure.
  ///
  /// @param <T> dummy return value type
  /// @param failureMessage the description of the failed assertion. It can be `null`.
  /// @param realCause cause of the error.
  /// @return nothing, it's just to be used in `doSomething(optional.orElseGet(() -> fail("boom", cause)));`.
  /// @throws AssertionError with the given message and with the [Throwable] that caused the failure.
  @CanIgnoreReturnValue
  @Contract("_, _ -> fail")
  public static <T> T fail(String failureMessage, Throwable realCause) {
    return Fail.fail(failureMessage, realCause);
  }

  /**
   * Throws an {@link AssertionError} with the {@link Throwable} that caused the failure and an empty message.
   * <p>
   * Example:
   * <pre><code class='java'> doSomething(optional.orElseGet(() -> fail(cause)));</code></pre>
   *
   * @param <T> dummy return value type
   * @param realCause cause of the error.
   * @return nothing, it's just to be used in {@code doSomething(optional.orElseGet(() -> fail(cause)));}.
   * @throws AssertionError with the {@link Throwable} that caused the failure.
   */
  @CanIgnoreReturnValue
  @Contract("_ -> fail")
  public static <T> T fail(Throwable realCause) {
    // pass an empty string because passing null results in a "null" error message.
    return fail("", realCause);
  }

  /**
   * Throws an {@link AssertionError} with a message explaining that a {@link Throwable} of given class was expected to be thrown
   * but had not been.
   * <p>
   * {@link Assertions#shouldHaveThrown(Class)} can be used as a replacement.
   * @param <T> dummy return value type
   * @param throwableClass the Throwable class that was expected to be thrown.
   * @return nothing, it's just to be used in {@code doSomething(optional.orElseGet(() -> failBecauseExceptionWasNotThrown(IOException.class)));}.
   * @throws AssertionError with a message explaining that a {@link Throwable} of given class was expected to be thrown but had
   *           not been.
   */
  @CanIgnoreReturnValue
  @Contract("_ -> fail")
  public static <T> T failBecauseExceptionWasNotThrown(Class<? extends Throwable> throwableClass) {
    return Fail.shouldHaveThrown(throwableClass);
  }

  /// Throws an [AssertionError] with a message explaining that a [Throwable] of given class was expected to be thrown
  /// but had not been.
  ///
  /// @param <T> dummy return value type
  /// @param throwableClass the Throwable class that was expected to be thrown.
  /// @return nothing, it's just to be used in
  ///         `doSomething(optional.orElseGet(() -> shouldHaveThrown(IOException.class)));`.
  /// @throws AssertionError with a message explaining that a [Throwable] of given class was expected to be thrown but
  ///           had not been.
  @CanIgnoreReturnValue
  @Contract("_ -> fail")
  public static <T> T shouldHaveThrown(Class<? extends Throwable> throwableClass) {
    return Fail.shouldHaveThrown(throwableClass);
  }

  /// In error messages, sets the threshold when iterable/array formatting will be on one line (if their String
  /// description length <= this parameter) or it will be formatted with one element per line.
  ///
  /// The default value for maxLengthForSingleLineDescription is
  /// {@value Configuration#MAX_LENGTH_FOR_SINGLE_LINE_DESCRIPTION}.
  ///
  /// The following array will be formatted on one line as its length <= 80:
  /// ```java
  /// String[] greatBooks = array("A Game of Thrones", "The Lord of the Rings", "Assassin's Apprentice");
  /// // formatted as:
  /// ["A Game of Thrones", "The Lord of the Rings", "Assassin's Apprentice"]
  /// ```
  /// whereas this array is formatted on multiple lines (one element per line)
  ///
  /// ```java
  /// String[] greatBooks = array("A Game of Thrones", "The Lord of the Rings", "Assassin's Apprentice", "Guards! Guards! (Discworld)");
  /// // formatted as:
  /// ["A Game of Thrones",
  ///  "The Lord of the Rings",
  ///  "Assassin's Apprentice",
  ///  "Guards! Guards! (Discworld)"]
  /// ```
  ///
  /// @param maxLengthForSingleLineDescription the maximum length for an iterable/array to be displayed on one line
  public static void setMaxLengthForSingleLineDescription(int maxLengthForSingleLineDescription) {
    StandardRepresentation.setMaxLengthForSingleLineDescription(maxLengthForSingleLineDescription);
  }

  /// Sets the maximum number of elements to display in error messages for iterables, arrays and map .
  ///
  /// Example with a value of `4`.
  ///
  /// The following array will be formatted entirely as it's length is <= 4:
  /// ```java
  /// String[] greatBooks = array("A Game of Thrones", "The Lord of the Rings", "Assassin's Apprentice");
  /// // formatted as:
  /// ["A Game of Thrones", "The Lord of the Rings", "Assassin's Apprentice"]
  /// ```
  ///
  /// whereas for this 6 elements array, only the first and last two elements are displayed (4 in total):
  /// ```java
  /// String[] greatBooks = array("A Game of Thrones", "The Lord of the Rings", "Assassin's Apprentice", "Guards! Guards!", "The Lies of Locke Lamora", "Aux Ombres d’Abyme");
  /// // formatted as:
  /// ["A Game of Thrones", "The Lord of the Rings", ... "The Lies of Locke Lamora", "Aux Ombres d’Abyme"]
  /// ```
  ///
  /// @param maxElementsForPrinting the maximum elements that would be printed for iterables, arrays and maps.
  /// @since 2.6.0 / 3.6.0
  public static void setMaxElementsForPrinting(int maxElementsForPrinting) {
    StandardRepresentation.setMaxElementsForPrinting(maxElementsForPrinting);
  }

  /// Enable/disable printing assertions description to the console (disabled by default).
  ///
  /// The printed assertions description include all the successful assertions description and respectively the first
  /// failed one for standard assertions and all failed ones for soft assertions.
  ///
  /// If you want to process the description differently, create a [Consumer\<Description>][Consumer] and register it
  /// with [#setDescriptionConsumer(Consumer)].
  ///
  /// @param printAssertionsDescription whether to print assertions description.
  /// @since 3.17.0
  public static void setPrintAssertionsDescription(boolean printAssertionsDescription) {
    AbstractAssert.setPrintAssertionsDescription(printAssertionsDescription);
  }

  /// All assertions description will be consumed by the given [Consumer\<Description>][Consumer] allowing for example
  /// to record them in a file.
  ///
  /// The consumed descriptions include all the successful assertions description and respectively the first failed one
  /// for standard assertions and all failed ones for soft assertions.
  ///
  /// To unset the descriptionConsumer, call `setDescriptionConsumer(null);`
  ///
  /// @param descriptionConsumer the [Description] consumer
  /// @since 3.17.0
  public static void setDescriptionConsumer(Consumer<Description> descriptionConsumer) {
    AbstractAssert.setDescriptionConsumer(descriptionConsumer);
  }

  /// Sets how many stacktrace elements are included in [Throwable] representation (by default this set to 3).
  ///
  /// Examples:
  /// ```java
  /// static class Test1 {
  ///
  ///   static void boom() {
  ///     Test2.boom2();
  ///   }
  ///
  ///   static class Test2 {
  ///     static void boom2() {
  ///       throw new RuntimeException();
  ///     }
  ///   }
  /// }
  /// ```
  ///
  /// `Test1.boom()` exception should be represented like this in error messages:
  /// ```text
  /// java.lang.RuntimeException
  /// 	at org.assertj.core.presentation.Test1$Test2.boom2(StandardRepresentation_throwable_format_Test.java:35)
  /// 	at org.assertj.core.presentation.Test1.boom(StandardRepresentation_throwable_format_Test.java:40);java.lang.RuntimeException
  /// 	at org.assertj.core.presentation.Test1.lambda$1(StandardRepresentation_throwable_format_Test.java:63)org.assertj.core.util.Throwables_Description_Test$test1$test2.exception_layer_2(Throwables_Description_Test.java:24)
  /// 	...(69 remaining lines not displayed - this can be changed with Assertions.setMaxStackTraceElementsDisplayed)org.assertj.core.util.Throwables_Description_Test$test1.exception_layer_1(Throwables_Description_Test.java:30)
  /// ```
  ///
  /// @param maxStackTraceElementsDisplayed the maximum number of lines for a stacktrace to be displayed on one throw.
  /// @see org.assertj.core.configuration.Configuration
  /// @since 3.19.0
  public static void setMaxStackTraceElementsDisplayed(int maxStackTraceElementsDisplayed) {
    StandardRepresentation.setMaxStackTraceElementsDisplayed(maxStackTraceElementsDisplayed);
  }

  // ------------------------------------------------------------------------------------------------------
  // properties methods : not assertions but here to have a single entry point to all AssertJ features.
  // ------------------------------------------------------------------------------------------------------

  /// Only delegate to [Properties#extractProperty(String)] so that Assertions offers a full feature entry point
  /// to
  /// all AssertJ features (but you can use [Properties] if you prefer).
  ///
  /// Typical usage is to chain `extractProperty` with `from` method, see examples below :
  ///
  /// ```java
  /// // extract simple property values having a java standard type (here String)
  /// assertThat(extractProperty("name", String.class).from(fellowshipOfTheRing)).contains("Boromir", "Gandalf", "Frodo", "Legolas")
  ///                                                                            .doesNotContain("Sauron", "Elrond");
  ///
  /// // extracting property works also with user's types (here Race)
  /// assertThat(extractProperty("race", String.class).from(fellowshipOfTheRing)).contains(HOBBIT, ELF).doesNotContain(ORC);
  ///
  /// // extract nested property on Race
  /// assertThat(extractProperty("race.name", String.class).from(fellowshipOfTheRing)).contains("Hobbit", "Elf")
  ///                                                                                 .doesNotContain("Orc");
  /// ```
  ///
  /// @param <T> the type of value to extract.
  /// @param propertyName the name of the property to be read from the elements of a `Iterable`. It may be a nested
  ///          property (e.g. "address.street.number").
  /// @param propertyType the type of property to extract
  /// @return the created `Properties`.
  /// @throws NullPointerException if the given property name is `null`.
  /// @throws IllegalArgumentException if the given property name is empty.
  public static <T> Properties<T> extractProperty(String propertyName, Class<T> propertyType) {
    return Properties.extractProperty(propertyName, propertyType);
  }

  /// Only delegate to [Properties#extractProperty(String)] so that Assertions offers a full feature entry point
  /// to
  /// all AssertJ features (but you can use [Properties] if you prefer).
  ///
  /// Typical usage is to chain `extractProperty` with `from` method, see examples below :
  ///
  /// ```java
  /// // extract simple property values, as no type has been defined the extracted property will be considered as Object
  /// // to define the real property type (here String) use extractProperty("name", String.class) instead.
  /// assertThat(extractProperty("name").from(fellowshipOfTheRing)).contains("Boromir", "Gandalf", "Frodo", "Legolas")
  ///                                                              .doesNotContain("Sauron", "Elrond");
  ///
  /// // extracting property works also with user's types (here Race), even though it will be considered as Object
  /// // to define the real property type (here String) use extractProperty("name", Race.class) instead.
  /// assertThat(extractProperty("race").from(fellowshipOfTheRing)).contains(HOBBIT, ELF).doesNotContain(ORC);
  ///
  /// // extract nested property on Race
  /// assertThat(extractProperty("race.name").from(fellowshipOfTheRing)).contains("Hobbit", "Elf").doesNotContain("Orc");
  /// ```
  ///
  /// @param propertyName the name of the property to be read from the elements of a `Iterable`. It may be a nested
  ///          property (e.g. "address.street.number").
  /// @return the created `Properties`.
  /// @throws NullPointerException if the given property name is `null`.
  /// @throws IllegalArgumentException if the given property name is empty.
  public static Properties<Object> extractProperty(String propertyName) {
    return Properties.extractProperty(propertyName);
  }

  /// Utility method to build nicely a [Tuple] when working with [IterableAssert#extracting(String...)] or
  /// [ObjectArrayAssert#extracting(String...)]
  ///
  /// @param values the values stored in the [Tuple]
  /// @return the built [Tuple]
  public static Tuple tuple(Object... values) {
    return Tuple.tuple(values);
  }

  /// Globally sets whether
  /// [IterableAssert#extracting(String)][org.assertj.core.api.AbstractIterableAssert#extracting(String)]
  /// and
  /// [ObjectArrayAssert#extracting(String)][org.assertj.core.api.AbstractObjectArrayAssert#extracting(String)]
  /// should be allowed to extract private fields, if not and they try it fails with exception.
  ///
  /// @param allowExtractingPrivateFields allow private fields extraction. Default is
  ///          {@value org.assertj.core.configuration.Configuration#ALLOW_EXTRACTING_PRIVATE_FIELDS}.
  public static void setAllowExtractingPrivateFields(boolean allowExtractingPrivateFields) {
    FieldSupport.extraction().setAllowUsingPrivateFields(allowExtractingPrivateFields);
  }

  /**
   * Globally sets whether the use of private fields is allowed for comparison.
   * <p>
   * If the value is <code>false</code> and these methods try to compare private fields, it will fail with an exception.
   *
   * @param allowComparingPrivateFields allow private fields comparison. Default is {@value org.assertj.core.configuration.Configuration#ALLOW_COMPARING_PRIVATE_FIELDS}.
   */
  public static void setAllowComparingPrivateFields(boolean allowComparingPrivateFields) {
    FieldSupport.comparison().setAllowUsingPrivateFields(allowComparingPrivateFields);
  }

  /// Globally sets whether the extractor considers bare-named property methods like `String name()`.
  /// Defaults to enabled.
  ///
  /// @param barenamePropertyMethods whether bare-named property methods are found
  public static void setExtractBareNamePropertyMethods(boolean barenamePropertyMethods) {
    Introspection.setExtractBareNamePropertyMethods(barenamePropertyMethods);
  }

  // ------------------------------------------------------------------------------------------------------
  // Data utility methods : not assertions but here to have a single entry point to all AssertJ features.
  // ------------------------------------------------------------------------------------------------------

  /// Only delegate to [MapEntry#entry(Object, Object)] so that Assertions offers a full feature entry point to
  /// all
  /// AssertJ features (but you can use [MapEntry] if you prefer).
  ///
  /// Typical usage is to call `entry` in MapAssert `contains` assertion, see examples below :
  ///
  /// ```java
  /// Map<Ring, TolkienCharacter> ringBearers = ... // init omitted
  ///
  /// assertThat(ringBearers).contains(entry(oneRing, frodo), entry(nenya, galadriel));
  /// ```
  ///
  /// @param <K> the type of keys in the map.
  /// @param <V> the type of values in the map.
  /// @param key the key of the entry to create.
  /// @param value the value of the entry to create.
  /// @return the created `MapEntry`.
  public static <K, V> MapEntry<K, V> entry(K key, V value) {
    return MapEntry.entry(key, value);
  }

  /// Only delegate to [Index#atIndex(int)] so that Assertions offers a full feature entry point to all AssertJ
  /// features (but you can use [Index] if you prefer).
  ///
  /// Typical usage :
  /// ```java
  /// List<Ring> elvesRings = List.of(vilya, nenya, narya);
  /// assertThat(elvesRings).contains(vilya, atIndex(0)).contains(nenya, atIndex(1)).contains(narya, atIndex(2));
  /// ```
  ///
  /// @param index the value of the index.
  /// @return the created `Index`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Index atIndex(int index) {
    return Index.atIndex(index);
  }

  /// Assertions entry point for double [Offset].
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(0.1).isEqualTo(0.0, offset(0.1));
  /// ```
  ///
  /// @param value the allowed offset
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Double> offset(Double value) {
    return Offset.offset(value);
  }

  /// Assertions entry point for float [Offset].
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(0.2f).isCloseTo(0.0f, offset(0.2f));
  /// ```
  ///
  /// @param value the allowed offset
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Float> offset(Float value) {
    return Offset.offset(value);
  }

  /// Alias for [#offset(Double)] to use with isCloseTo assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(0.1).isCloseTo(0.0, within(0.1));
  /// ```
  ///
  /// @param value the allowed offset
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Double> within(Double value) {
    return Offset.offset(value);
  }

  /// Alias for [#offset(Double)] to use with real number assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(0.1).isEqualTo(0.0, withPrecision(0.1));
  /// ```
  ///
  /// @param value the required precision
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Double> withPrecision(Double value) {
    return Offset.offset(value);
  }

  /// Alias for [#offset(Float)] to use with isCloseTo assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(8.2f).isCloseTo(8.0f, within(0.2f));
  /// ```
  ///
  /// @param value the allowed offset
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Float> within(Float value) {
    return Offset.offset(value);
  }

  /// Alias for [#offset(Float)] to use with real number assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(0.2f).isEqualTo(0.0f, withPrecision(0.2f));
  /// ```
  ///
  /// @param value the required precision
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Float> withPrecision(Float value) {
    return Offset.offset(value);
  }

  /// Assertions entry point for BigDecimal [Offset] to use with isCloseTo assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(BigDecimal.TEN).isCloseTo(new BigDecimal("10.5"), within(BigDecimal.ONE));
  /// ```
  ///
  /// @param value the allowed offset
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<BigDecimal> within(BigDecimal value) {
    return Offset.offset(value);
  }

  /// Assertions entry point for BigInteger [Offset] to use with isCloseTo assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(BigInteger.TEN).isCloseTo(new BigInteger("11"), within(new BigInteger("2")));
  /// ```
  ///
  /// @param value the allowed offset
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  /// @since 2.7.0 / 3.7.0
  /// @since 2.7.0 / 3.7.0
  public static Offset<BigInteger> within(BigInteger value) {
    return Offset.offset(value);
  }

  /// Assertions entry point for Byte [Offset] to use with isCloseTo assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat((byte) 10).isCloseTo((byte) 11, within((byte) 1));
  /// ```
  ///
  /// @param value the value of the offset.
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Byte> within(Byte value) {
    return Offset.offset(value);
  }

  /// Assertions entry point for Integer [Offset] to use with isCloseTo assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(10).isCloseTo(11, within(1));
  /// ```
  ///
  /// @param value the value of the offset.
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Integer> within(Integer value) {
    return Offset.offset(value);
  }

  /// Assertions entry point for Short [Offset] to use with isCloseTo assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(10).isCloseTo(11, within(1));
  /// ```
  ///
  /// @param value the allowed offset
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Short> within(Short value) {
    return Offset.offset(value);
  }

  /// Assertions entry point for Long [Offset] to use with [isCloseTo][AbstractLongAssert#isCloseTo(long, Offset)]
  /// assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(5l).isCloseTo(7l, within(2l));
  /// ```
  ///
  /// @param value the allowed offset
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Long> within(Long value) {
    return Offset.offset(value);
  }

  /// Assertions entry point for [Duration] with less than or equal condition to use with isCloseTo temporal assertions.
  ///
  /// Typical usage:
  /// ```java
  /// LocalTime _07_10 = LocalTime.of(7, 10);
  /// LocalTime _07_12 = LocalTime.of(7, 12);
  /// assertThat(_07_10).isCloseTo(_07_12, within(Duration.ofMinutes(5)));
  /// ```
  ///
  /// @param duration the [Duration] of the offset
  /// @return the created `Offset`.
  /// @see #byLessThan(Duration)
  /// @since 3.27.0
  public static TemporalUnitOffset within(Duration duration) {
    requireNonNull(duration, "non null duration expected");
    return new TemporalUnitWithinOffset(duration.toNanos(), ChronoUnit.NANOS);
  }

  /// Assertions entry point for [TemporalUnitOffset] with less than or equal condition
  /// to use with isCloseTo temporal assertions.
  ///
  /// Typical usage :
  /// ```java
  /// LocalTime _07_10 = LocalTime.of(7, 10);
  /// LocalTime _07_12 = LocalTime.of(7, 12);
  /// assertThat(_07_10).isCloseTo(_07_12, within(5, ChronoUnit.MINUTES));
  /// ```
  ///
  /// @param value the allowed offset
  /// @param unit the [TemporalUnit] of the offset
  /// @return the created `Offset`.
  /// @see #byLessThan(long, TemporalUnit)
  /// @since 3.7.0
  public static TemporalUnitOffset within(long value, TemporalUnit unit) {
    return new TemporalUnitWithinOffset(value, unit);
  }

  /// Syntactic sugar method to use with [AbstractDurationAssert#isCloseTo(Duration, Duration)] assertion.
  ///
  /// Example:
  /// ```java
  /// assertThat(Duration.ofMinutes(2)).isCloseTo(Duration.ofMinutes(3), withMarginOf(Duration.ofMinutes(1)));
  /// ```
  ///
  /// @param allowedDifference the allowed difference [Duration].
  /// @return the given value.
  public static Duration withMarginOf(Duration allowedDifference) {
    return allowedDifference;
  }

  /// Assertions entry point for Double [org.assertj.core.data.Percentage] to use with isCloseTo assertions for
  /// percentages.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(11.0).isCloseTo(10.0, withinPercentage(10.0));
  /// ```
  ///
  /// @param value the required precision percentage
  /// @return the created `Percentage`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Percentage withinPercentage(Double value) {
    return withPercentage(value);
  }

  /// Assertions entry point for Integer [org.assertj.core.data.Percentage] to use with isCloseTo assertions for
  /// percentages.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(11).isCloseTo(10, withinPercentage(10));
  /// ```
  ///
  /// @param value the required precision percentage
  /// @return the created `Percentage`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Percentage withinPercentage(Integer value) {
    return withPercentage(value);
  }

  /// Assertions entry point for Long [org.assertj.core.data.Percentage] to use with isCloseTo assertions for
  /// percentages.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(11L).isCloseTo(10L, withinPercentage(10L));
  /// ```
  ///
  /// @param value the required precision percentage
  /// @return the created `Percentage`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Percentage withinPercentage(Long value) {
    return withPercentage(value);
  }

  /// Build a [**strict** Offset][Offset#strictOffset(Number)] to use with
  /// [AbstractDoubleAssert#isCloseTo(double, Offset)] and [AbstractDoubleAssert#isNotCloseTo(double, Offset)]
  /// assertions.
  ///
  /// A strict offset implies a strict comparison which means that `isCloseTo` will fail when _abs(actual - expected) ==
  /// offset_.
  ///
  /// Examples:
  /// ```java
  /// // assertion succeeds
  /// assertThat(8.1).isCloseTo(8.0, byLessThan(0.2));
  ///
  /// // assertions fail
  /// assertThat(8.1).isCloseTo(8.0, byLessThan(0.1)); // strict comparison!
  /// assertThat(8.1).isCloseTo(8.0, byLessThan(0.01));
  /// ```
  ///
  /// @param value the value of the offset.
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Double> byLessThan(Double value) {
    return Offset.strictOffset(value);
  }

  /// Alias for [#offset(Float)] to use with isCloseTo assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(8.2f).isCloseTo(8.0f, byLessThan(0.5f));
  /// ```
  ///
  /// @param value the value of the offset.
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Float> byLessThan(Float value) {
    return Offset.strictOffset(value);
  }

  /// Assertions entry point for BigDecimal [Offset] to use with isCloseTo assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(BigDecimal.TEN).isCloseTo(new BigDecimal("10.5"), byLessThan(BigDecimal.ONE));
  /// ```
  ///
  /// @param value the value of the offset.
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<BigDecimal> byLessThan(BigDecimal value) {
    return Offset.strictOffset(value);
  }

  /// Assertions entry point for BigInteger [Offset] to use with isCloseTo assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(BigInteger.TEN).isCloseTo(new BigInteger("11"), byLessThan(new BigInteger("2")));
  /// ```
  ///
  /// @param value the value of the offset.
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  /// @since 2.7.0 / 3.7.0
  public static Offset<BigInteger> byLessThan(BigInteger value) {
    return Offset.strictOffset(value);
  }

  /// Assertions entry point for Byte [Offset] to use with isCloseTo assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat((byte) 10).isCloseTo((byte) 11, byLessThan((byte) 2));
  /// ```
  ///
  /// @param value the value of the offset.
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Byte> byLessThan(Byte value) {
    return Offset.strictOffset(value);
  }

  /// Assertions entry point for Long [Offset] to use with strict
  /// [isCloseTo][AbstractIntegerAssert#isCloseTo(int, Offset)] assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(10).isCloseTo(12, byLessThan(1));
  /// ```
  ///
  /// @param value the value of the offset.
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Integer> byLessThan(Integer value) {
    return Offset.strictOffset(value);
  }

  /// Assertions entry point for Short [Offset] to use with isCloseTo assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat((short) 10).isCloseTo((short) 11, byLessThan((short) 2));
  /// ```
  ///
  /// @param value the value of the offset.
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Short> byLessThan(Short value) {
    return Offset.strictOffset(value);
  }

  /// Assertions entry point for Long [Offset] to use with strict
  /// [isCloseTo][AbstractLongAssert#isCloseTo(long, Offset)] assertions.
  ///
  /// Typical usage :
  /// ```java
  /// assertThat(5l).isCloseTo(7l, byLessThan(3l));
  /// ```
  ///
  /// @param value the value of the offset.
  /// @return the created `Offset`.
  /// @throws NullPointerException if the given value is `null`.
  /// @throws IllegalArgumentException if the given value is negative.
  public static Offset<Long> byLessThan(Long value) {
    return Offset.strictOffset(value);
  }

  /// Assertions entry point for [Duration] with strict less than condition to use with `isCloseTo` temporal assertions.
  ///
  /// Typical usage:
  /// ```java
  /// LocalTime _07_10 = LocalTime.of(7, 10);
  /// LocalTime _07_12 = LocalTime.of(7, 12);
  /// assertThat(_07_10).isCloseTo(_07_12, byLessThan(Duration.ofMinutes(5)));
  /// ```
  ///
  /// @param duration the [Duration] of the offset.
  /// @return the created `Offset`.
  /// @see #within(Duration)
  /// @since 3.27.0
  public static TemporalUnitOffset byLessThan(Duration duration) {
    requireNonNull(duration, "non null duration expected");
    return new TemporalUnitLessThanOffset(duration.toNanos(), ChronoUnit.NANOS);
  }

  /**
   * Assertions entry point for {@link TemporalUnitOffset} with strict less than condition
   * to use with {@code isCloseTo} temporal assertions.
   * <p>
   * Typical usage :
   * <pre><code class='java'> LocalTime _07_10 = LocalTime.of(7, 10);
   * LocalTime _07_12 = LocalTime.of(7, 12);
   * assertThat(_07_10).isCloseTo(_07_12, byLessThan(5, ChronoUnit.MINUTES));</code></pre>
   *
   * @param value the value of the offset.
   * @param unit the {@link TemporalUnit} of the offset.
   * @return the created {@code Offset}.
   * @since 3.7.0
   * @see #within(long, TemporalUnit)
   */
  public static TemporalUnitOffset byLessThan(long value, TemporalUnit unit) {
    return new TemporalUnitLessThanOffset(value, unit);
  }

  /// A syntax sugar to write fluent assertion using [ObjectAssert#returns(Object, Function)] and
  /// [ObjectAssert#doesNotReturn(Object, Function)].
  ///
  /// Example:
  /// ```java
  /// Jedi yoda = new Jedi("Yoda", "Green");
  /// assertThat(yoda).returns("Yoda", from(Jedi::getName))
  ///                 .returns(2.4, from(Jedi::getHeight))
  ///                 .doesNotReturn(null, from(Jedi::getWeight));
  /// ```
  ///
  /// @param extractor A function to extract test subject's property
  /// @param <F> Type of test subject
  /// @param <T> Type of the property under the assertion
  /// @return same instance of `extractor`
  public static <F, T> Function<F, T> from(Function<F, T> extractor) {
    return extractor;
  }

  /// A syntax sugar to write fluent assertion with methods having an [InstanceOfAssertFactory] parameter.
  ///
  /// Example:
  /// ```java
  /// Jedi yoda = new Jedi("Yoda", "Green");
  /// assertThat(yoda).extracting(Jedi::getName, as(InstanceOfAssertFactories.STRING))
  ///                 .startsWith("Yo");
  /// ```
  ///
  /// @param assertFactory the factory which verifies the type and creates the new `Assert`
  /// @param <T> the type to use for the cast.
  /// @param <ASSERT> the type of the resulting `Assert`
  /// @return same instance of `assertFactory`
  /// @see AbstractObjectAssert#extracting(String, InstanceOfAssertFactory)
  /// @see AbstractObjectAssert#extracting(Function, InstanceOfAssertFactory)
  /// @see AbstractMapAssert#extractingByKey(Object, InstanceOfAssertFactory)
  /// @see AbstractOptionalAssert#get(InstanceOfAssertFactory)
  /// @see AbstractIterableAssert#first(InstanceOfAssertFactory)
  /// @see AbstractIterableAssert#last(InstanceOfAssertFactory)
  /// @see AbstractIterableAssert#element(int, InstanceOfAssertFactory)
  /// @since 3.14.0
  public static <T, ASSERT extends AbstractAssert<?, ?>> InstanceOfAssertFactory<T, ASSERT> as(InstanceOfAssertFactory<T, ASSERT> assertFactory) {
    return assertFactory;
  }

  // ------------------------------------------------------------------------------------------------------
  // Condition methods : not assertions but here to have a single entry point to all AssertJ features.
  // ------------------------------------------------------------------------------------------------------

  /// Creates a new [AllOf]
  ///
  /// @param <T> the type of object the given condition accept.
  /// @param conditions the conditions to evaluate.
  /// @return the created `AllOf`.
  /// @throws NullPointerException if the given array is `null`.
  /// @throws NullPointerException if any of the elements in the given array is `null`.
  @SafeVarargs
  public static <T> Condition<T> allOf(Condition<? super T>... conditions) {
    return AllOf.allOf(conditions);
  }

  /// Creates a new [AllOf]
  ///
  /// @param <T> the type of object the given condition accept.
  /// @param conditions the conditions to evaluate.
  /// @return the created `AllOf`.
  /// @throws NullPointerException if the given iterable is `null`.
  /// @throws NullPointerException if any of the elements in the given iterable is `null`.
  public static <T> Condition<T> allOf(Iterable<? extends Condition<? super T>> conditions) {
    return AllOf.allOf(conditions);
  }

  /// Create a new [ThrowingConsumer] that delegates the evaluation of the
  /// given consumers to [AbstractAssert#satisfies(ThrowingConsumer\[\])].
  ///
  /// @param <T> the type of object the given consumers accept
  /// @param consumers the consumers to evaluate
  /// @return the `ThrowingConsumer` instance
  /// @since 3.25.0
  @SafeVarargs
  public static <T> ThrowingConsumer<T> allOf(ThrowingConsumer<? super T>... consumers) {
    return actual -> assertThat(actual).satisfies(consumers);
  }

  /// Only delegate to [AnyOf#anyOf(Condition...)] so that Assertions offers a full feature entry point to all
  /// AssertJ features (but you can use [AnyOf] if you prefer).
  ///
  /// Typical usage (`jedi` and `sith` are [Condition]) :
  ///
  /// ```java
  /// assertThat("Vader").is(anyOf(jedi, sith));
  /// ```
  ///
  /// @param <T> the type of object the given condition accept.
  /// @param conditions the conditions to evaluate.
  /// @return the created `AnyOf`.
  @SafeVarargs
  public static <T> Condition<T> anyOf(Condition<? super T>... conditions) {
    return AnyOf.anyOf(conditions);
  }

  /// Creates a new [AnyOf]
  ///
  /// @param <T> the type of object the given condition accept.
  /// @param conditions the conditions to evaluate.
  /// @return the created `AnyOf`.
  /// @throws NullPointerException if the given iterable is `null`.
  /// @throws NullPointerException if any of the elements in the given iterable is `null`.
  public static <T> Condition<T> anyOf(Iterable<? extends Condition<? super T>> conditions) {
    return AnyOf.anyOf(conditions);
  }

  /// Create a new [ThrowingConsumer] that delegates the evaluation of the
  /// given consumers to [AbstractAssert#satisfiesAnyOf(ThrowingConsumer\[\])].
  ///
  /// @param <T> the type of object the given consumers accept
  /// @param consumers the consumers to evaluate
  /// @return the `ThrowingConsumer` instance
  /// @since 3.25.0
  @SafeVarargs
  public static <T> ThrowingConsumer<T> anyOf(ThrowingConsumer<? super T>... consumers) {
    return actual -> assertThat(actual).satisfiesAnyOf(consumers);
  }

  /// Creates a new [DoesNotHave].
  ///
  /// @param <T> the type of object the given condition accept.
  /// @param condition the condition to inverse.
  /// @return The DoesNotHave condition created.
  public static <T> DoesNotHave<T> doesNotHave(Condition<? super T> condition) {
    return DoesNotHave.doesNotHave(condition);
  }

  /// Creates a new [Not].
  ///
  /// @param <T> the type of object the given condition accept.
  /// @param condition the condition to inverse.
  /// @return The Not condition created.
  public static <T> Not<T> not(Condition<? super T> condition) {
    return Not.not(condition);
  }

  // --------------------------------------------------------------------------------------------------
  // Filter methods : not assertions but here to have a single entry point to all AssertJ features.
  // --------------------------------------------------------------------------------------------------

  /// Only delegate to [Filters#filter(Object\[\])] so that Assertions offers a full feature entry point to all
  /// AssertJ features (but you can use [Filters] if you prefer).
  ///
  /// Note that the given array is not modified, the filters are performed on an [Iterable] copy of the array.
  ///
  /// Typical usage with [Condition] :
  ///
  /// ```java
  /// assertThat(filter(players).being(potentialMVP).get()).containsOnly(james, rose);
  /// ```
  ///
  /// and with filter language based on java bean property :
  ///
  /// ```java
  /// Condition<Integer> greaterThan20 = new Condition<>(i -> i > 20, "> 20");
  /// Condition<Integer> greaterThan7 = new Condition<>(i -> i > 7, "> 7");
  ///
  /// List<Player> filtered = filter(players).with("pointsPerGame").matching(greaterThan20)
  ///                                        .and("assistsPerGame").matching(greaterThan7).get();
  /// assertThat(filtered).containsOnly(james, rose);
  /// ```
  ///
  /// @param <E> the array elements type.
  /// @param array the array to filter.
  /// @return the created [Filters].
  public static <E> Filters<E> filter(E[] array) {
    return Filters.filter(array);
  }

  /// Only delegate to [Filters#filter(Object\[\])] so that Assertions offers a full feature entry point to all
  /// AssertJ features (but you can use [Filters] if you prefer).
  ///
  /// Note that the given [Iterable] is not modified, the filters are performed on a copy.
  ///
  /// Typical usage with [Condition] :
  ///
  /// ```java
  /// assertThat(filter(players).being(potentialMVP).get()).containsOnly(james, rose);
  /// ```
  ///
  /// and with filter language based on java bean property :
  ///
  /// ```java
  /// Condition<Integer> greaterThan20 = new Condition<>(i -> i > 20, "> 20");
  /// Condition<Integer> greaterThan7 = new Condition<>(i -> i > 7, "> 7");
  ///
  /// List<Player> filtered = filter(players).with("pointsPerGame").matching(greaterThan20)
  ///                                        .and("assistsPerGame").matching(greaterThan7).get();
  /// assertThat(filtered).containsOnly(james, rose);
  /// ```
  ///
  /// @param <E> the [Iterable] elements type.
  /// @param iterableToFilter the `Iterable` to filter.
  /// @return the created [Filters].
  public static <E> Filters<E> filter(Iterable<E> iterableToFilter) {
    return Filters.filter(iterableToFilter);
  }

  /// Create a [org.assertj.core.api.filter.FilterOperator] to use in
  /// [filteredOn(String, FilterOperation)][AbstractIterableAssert#filteredOn(String, org.assertj.core.api.filter.FilterOperator)]
  /// to express a filter keeping all Iterable elements whose property/field value matches one of the given values.
  ///
  /// As often, an example helps:
  /// ```java
  /// Employee yoda = new Employee(1L, new Name("Yoda"), 800);
  /// Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
  /// Employee luke = new Employee(3L, new Name("Luke", "Skywalker"), 26);
  /// Employee noname = new Employee(4L, null, 50);
  ///
  /// List<Employee> employees = List.of(yoda, luke, obiwan, noname);
  ///
  /// assertThat(employees).filteredOn("age", in(800, 26))
  ///                      .containsOnly(yoda, obiwan, luke);
  /// ```
  ///
  /// @param values values to match (one match is sufficient)
  /// @return the created "in" filter
  public static InFilter in(Object... values) {
    return InFilter.in(values);
  }

  /// Create a [org.assertj.core.api.filter.FilterOperator] to use in
  /// [filteredOn(String, FilterOperation)][AbstractIterableAssert#filteredOn(String, org.assertj.core.api.filter.FilterOperator)]
  /// to express a filter keeping all Iterable elements whose property/field value matches does not match any of the
  /// given values.
  ///
  /// As often, an example helps:
  /// ```java
  /// Employee yoda = new Employee(1L, new Name("Yoda"), 800);
  /// Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
  /// Employee luke = new Employee(3L, new Name("Luke", "Skywalker"), 26);
  /// Employee noname = new Employee(4L, null, 50);
  ///
  /// List<Employee> employees = List.of(yoda, luke, obiwan, noname);
  ///
  /// assertThat(employees).filteredOn("age", notIn(800, 50))
  ///                      .containsOnly(luke);
  /// ```
  ///
  /// @param valuesNotToMatch values not to match (none of the values must match)
  /// @return the created "not in" filter
  public static NotInFilter notIn(Object... valuesNotToMatch) {
    return NotInFilter.notIn(valuesNotToMatch);
  }

  /// Create a [org.assertj.core.api.filter.FilterOperator] to use in
  /// [filteredOn(String, FilterOperation)][AbstractIterableAssert#filteredOn(String, org.assertj.core.api.filter.FilterOperator)]
  /// to express a filter keeping all Iterable elements whose property/field value matches does not match the given
  /// value.
  ///
  /// As often, an example helps:
  /// ```java
  /// Employee yoda = new Employee(1L, new Name("Yoda"), 800);
  /// Employee obiwan = new Employee(2L, new Name("Obiwan"), 800);
  /// Employee luke = new Employee(3L, new Name("Luke", "Skywalker"), 26);
  /// Employee noname = new Employee(4L, null, 50);
  ///
  /// List<Employee> employees = List.of(yoda, luke, obiwan, noname);
  ///
  /// assertThat(employees).filteredOn("age", not(800))
  ///                      .containsOnly(luke, noname);
  /// ```
  ///
  /// @param valueNotToMatch the value not to match
  /// @return the created "not" filter
  public static NotFilter not(Object valueNotToMatch) {
    return NotFilter.not(valueNotToMatch);
  }

  // --------------------------------------------------------------------------------------------------
  // File methods : not assertions but here to have a single entry point to all AssertJ features.
  // --------------------------------------------------------------------------------------------------

  /// Loads the text content of a file, so that it can be passed to [#assertThat(String)].
  ///
  /// Note that this will load the entire file in memory; for larger files, there might be a more efficient alternative
  /// with [#assertThat(File)].
  ///
  /// @param file the file.
  /// @param charset the character set to use.
  /// @return the content of the file.
  /// @throws NullPointerException if the given charset is `null`.
  /// @throws java.io.UncheckedIOException if an I/O exception occurs.
  public static String contentOf(File file, Charset charset) {
    return Files.contentOf(file, charset);
  }

  /// Loads the text content of a file, so that it can be passed to [#assertThat(String)].
  ///
  /// Note that this will load the entire file in memory; for larger files, there might be a more efficient alternative
  /// with [#assertThat(File)].
  ///
  /// @param file the file.
  /// @param charsetName the name of the character set to use.
  /// @return the content of the file.
  /// @throws IllegalArgumentException if the given character set is not supported on this platform.
  /// @throws java.io.UncheckedIOException if an I/O exception occurs.
  public static String contentOf(File file, String charsetName) {
    return Files.contentOf(file, charsetName);
  }

  /**
   * Loads the text content of a file with the {@link Charset#defaultCharset() default charset},
   * so that it can be passed to {@link #assertThat(String)}.
   * <p>
   * Note that this will load the entire file in memory; for larger files, there might be a more efficient alternative
   * with {@link #assertThat(File)}.
   * </p>
   *
   * @param file the file.
   * @return the content of the file.
   * @throws UncheckedIOException if an I/O exception occurs.
   */
  public static String contentOf(File file) {
    return Files.contentOf(file, Charset.defaultCharset());
  }

  /**
   * Loads the text content of a file into a list of strings with the {@link Charset#defaultCharset() default charset},
   * each string corresponding to a line.
   * The line endings are either \n, \r or \r\n.
   *
   * @param file the file.
   * @return the content of the file.
   * @throws NullPointerException if the given charset is {@code null}.
   * @throws UncheckedIOException if an I/O exception occurs.
   */
  public static List<String> linesOf(File file) {
    return Files.linesOf(file, Charset.defaultCharset());
  }

  /// Loads the text content of a file into a list of strings, each string corresponding to a line.
  /// The line endings are either \\n, \\r or \\r\\n.
  ///
  /// @param file the file.
  /// @param charset the character set to use.
  /// @return the content of the file.
  /// @throws NullPointerException if the given charset is `null`.
  /// @throws java.io.UncheckedIOException if an I/O exception occurs.
  public static List<String> linesOf(File file, Charset charset) {
    return Files.linesOf(file, charset);
  }

  /// Loads the text content of a file into a list of strings, each string corresponding to a line. The line endings are
  /// either \\n, \\r or \\r\\n.
  ///
  /// @param file the file.
  /// @param charsetName the name of the character set to use.
  /// @return the content of the file.
  /// @throws NullPointerException if the given charset is `null`.
  /// @throws java.io.UncheckedIOException if an I/O exception occurs.
  public static List<String> linesOf(File file, String charsetName) {
    return Files.linesOf(file, charsetName);
  }

  /**
   * Loads the text content of a file at a given path into a list of strings with the {@link Charset#defaultCharset() default charset},
   * each string corresponding to a line.
   * The line endings are either \n, \r or \r\n.
   *
   * @param path the path.
   * @return the content of the file at the given path.
   * @throws NullPointerException if the given charset is {@code null}.
   * @throws UncheckedIOException if an I/O exception occurs.
   *
   * @since 3.23.0
   */
  public static List<String> linesOf(Path path) {
    return Paths.linesOf(path, Charset.defaultCharset());
  }

  /// Loads the text content of a file at a given path into a list of strings, each string corresponding to a line.
  /// The line endings are either \\n, \\r or \\r\\n.
  ///
  /// @param path the path.
  /// @param charset the character set to use.
  /// @return the content of the file at the given path.
  /// @throws NullPointerException if the given charset is `null`.
  /// @throws java.io.UncheckedIOException if an I/O exception occurs.
  /// @since 3.23.0
  public static List<String> linesOf(Path path, Charset charset) {
    return Paths.linesOf(path, charset);
  }

  /// Loads the text content of a file at a given path into a list of strings, each string corresponding to a line. The
  /// line endings are either \\n, \\r or \\r\\n.
  ///
  /// @param path the path.
  /// @param charsetName the name of the character set to use.
  /// @return the content of the file at the given path.
  /// @throws NullPointerException if the given charset is `null`.
  /// @throws java.io.UncheckedIOException if an I/O exception occurs.
  /// @since 3.23.0
  public static List<String> linesOf(Path path, String charsetName) {
    return Paths.linesOf(path, charsetName);
  }

  // --------------------------------------------------------------------------------------------------
  // URL/Resource methods : not assertions but here to have a single entry point to all AssertJ features.
  // --------------------------------------------------------------------------------------------------

  /// Loads the text content of a URL, so that it can be passed to [#assertThat(String)].
  ///
  /// Note that this will load the entire contents in memory.
  ///
  /// @param url the URL.
  /// @param charset the character set to use.
  /// @return the content of the URL.
  /// @throws NullPointerException if the given charset is `null`.
  /// @throws java.io.UncheckedIOException if an I/O exception occurs.
  public static String contentOf(URL url, Charset charset) {
    return URLs.contentOf(url, charset);
  }

  /// Loads the text content of a URL, so that it can be passed to [#assertThat(String)].
  ///
  /// Note that this will load the entire contents in memory.
  ///
  /// @param url the URL.
  /// @param charsetName the name of the character set to use.
  /// @return the content of the URL.
  /// @throws IllegalArgumentException if the given character set is not supported on this platform.
  /// @throws java.io.UncheckedIOException if an I/O exception occurs.
  public static String contentOf(URL url, String charsetName) {
    return URLs.contentOf(url, charsetName);
  }

  /**
   * Loads the text content of a URL with the {@link Charset#defaultCharset() default charset}, so that it can be passed to
   * {@link #assertThat(String)}.
   * <p>
   * Note that this will load the entire file in memory; for larger files.
   * </p>
   *
   * @param url the URL.
   * @return the content of the file.
   * @throws UncheckedIOException if an I/O exception occurs.
   */
  public static String contentOf(URL url) {
    return URLs.contentOf(url, Charset.defaultCharset());
  }

  /**
   * Loads the text content of a URL into a list of strings with the {@link Charset#defaultCharset() default charset},
   * each string corresponding to a line.
   * The line endings are either \n, \r or \r\n.
   *
   * @param url the URL.
   * @return the content of the file.
   * @throws NullPointerException if the given charset is {@code null}.
   * @throws UncheckedIOException if an I/O exception occurs.
   */
  public static List<String> linesOf(URL url) {
    return URLs.linesOf(url, Charset.defaultCharset());
  }

  /// Loads the text content of a URL into a list of strings, each string corresponding to a line.
  /// The line endings are either \\n, \\r or \\r\\n.
  ///
  /// @param url the URL.
  /// @param charset the character set to use.
  /// @return the content of the file.
  /// @throws NullPointerException if the given charset is `null`.
  /// @throws java.io.UncheckedIOException if an I/O exception occurs.
  public static List<String> linesOf(URL url, Charset charset) {
    return URLs.linesOf(url, charset);
  }

  /// Loads the text content of a URL into a list of strings, each string corresponding to a line. The line endings are
  /// either \\n, \\r or \\r\\n.
  ///
  /// @param url the URL.
  /// @param charsetName the name of the character set to use.
  /// @return the content of the file.
  /// @throws NullPointerException if the given charset is `null`.
  /// @throws java.io.UncheckedIOException if an I/O exception occurs.
  public static List<String> linesOf(URL url, String charsetName) {
    return URLs.linesOf(url, charsetName);
  }

  // --------------------------------------------------------------------------------------------------
  // Date formatting methods : not assertions but here to have a single entry point to all AssertJ features.
  // --------------------------------------------------------------------------------------------------

  /**
   * Add the given date format to the ones used to parse date String in String based Date assertions like
   * {@link org.assertj.core.api.AbstractDateAssert#isEqualTo(String)}.
   * <p>
   * User date formats are used before default ones in the order they have been registered (first registered, first
   * used).
   * <p>
   * AssertJ is gonna use any date formats registered with one of these methods :
   * <ul>
   * <li>{@link org.assertj.core.api.AbstractDateAssert#withDateFormat(String)}</li>
   * <li>{@link org.assertj.core.api.AbstractDateAssert#withDateFormat(java.text.DateFormat)}</li>
   * <li>{@link #registerCustomDateFormat(java.text.DateFormat)}</li>
   * <li>{@link #registerCustomDateFormat(String)}</li>
   * </ul>
   * <p>
   * Beware that AssertJ will use the newly registered format for <b>all remaining Date assertions in the test suite</b>
   * <p>
   * To revert to default formats only, call {@link #useDefaultDateFormatsOnly()} or
   * {@link org.assertj.core.api.AbstractDateAssert#withDefaultDateFormatsOnly()}.
   * <p>
   * Code examples:
   * <pre><code class='java'> Date date = ... // set to 2003 April the 26th
   * assertThat(date).isEqualTo("2003-04-26");
   *
   * try {
   *   // date with a custom format : failure since the default formats don't match.
   *   assertThat(date).isEqualTo("2003/04/26");
   * } catch (AssertionError e) {
   *   assertThat(e).hasMessage("Failed to parse 2003/04/26 with any of these date formats: " +
   *                            "[yyyy-MM-dd'T'HH:mm:ss.SSSX, yyyy-MM-dd'T'HH:mm:ss.SSS, " +
   *                            "yyyy-MM-dd'T'HH:mm:ssX, " +
   *                            "yyyy-MM-dd'T'HH:mm:ss, yyyy-MM-dd]");
   * }
   *
   * // registering a custom date format to make the assertion pass
   * registerCustomDateFormat(new SimpleDateFormat("yyyy/MM/dd")); // registerCustomDateFormat("yyyy/MM/dd") would work to.
   * assertThat(date).isEqualTo("2003/04/26");
   *
   * // the default formats are still available and should work
   * assertThat(date).isEqualTo("2003-04-26");</code></pre>
   *
   * @param userCustomDateFormat the new Date format used for String based Date assertions.
   */
  public static void registerCustomDateFormat(DateFormat userCustomDateFormat) {
    AbstractDateAssert.registerCustomDateFormat(userCustomDateFormat);
  }

  /// Add the given date format to the ones used to parse date String in String based Date assertions like
  /// [org.assertj.core.api.AbstractDateAssert#isEqualTo(String)].
  ///
  /// User date formats are used before default ones in the order they have been registered (first registered, first
  /// used).
  ///
  /// AssertJ is gonna use any date formats registered with one of these methods :
  ///
  /// - [org.assertj.core.api.AbstractDateAssert#withDateFormat(String)]
  /// - [org.assertj.core.api.AbstractDateAssert#withDateFormat(java.text.DateFormat)]
  /// - [#registerCustomDateFormat(java.text.DateFormat)]
  /// - [#registerCustomDateFormat(String)]
  ///
  /// Beware that AssertJ will use the newly registered format for **all remaining Date assertions in the test suite**.
  ///
  /// To revert to default formats only, call [#useDefaultDateFormatsOnly()] or
  /// [org.assertj.core.api.AbstractDateAssert#withDefaultDateFormatsOnly()].
  ///
  /// Code examples:
  /// ```java
  /// Date date = ... // set to 2003 April the 26th
  /// assertThat(date).isEqualTo("2003-04-26");
  ///
  /// try {
  ///   // date with a custom format : failure since the default formats don't match.
  ///   assertThat(date).isEqualTo("2003/04/26");
  /// } catch (AssertionError e) {
  ///   assertThat(e).hasMessage("Failed to parse 2003/04/26 with any of these date formats: " +
  ///                            "[yyyy-MM-dd'T'HH:mm:ss.SSSX, yyyy-MM-dd'T'HH:mm:ss.SSS, " +
  ///                            "yyyy-MM-dd'T'HH:mm:ssX, " +
  ///                            "yyyy-MM-dd'T'HH:mm:ss, yyyy-MM-dd]");
  /// }
  ///
  /// // registering a custom date format to make the assertion pass
  /// registerCustomDateFormat("yyyy/MM/dd");
  /// assertThat(date).isEqualTo("2003/04/26");
  ///
  /// // the default formats are still available and should work
  /// assertThat(date).isEqualTo("2003-04-26");
  /// ```
  ///
  /// @param userCustomDateFormatPattern the new Date format pattern used for String based Date assertions.
  public static void registerCustomDateFormat(String userCustomDateFormatPattern) {
    AbstractDateAssert.registerCustomDateFormat(userCustomDateFormatPattern);
  }

  /**
   * Remove all registered custom date formats =&gt; use only the defaults date formats to parse string as date.
   * <p>
   * Beware that the default formats are expressed in the current local timezone.
   * <p>
   * Defaults date format are:
   * <ul>
   * <li>{@link java.time.format.DateTimeFormatter#ISO_OFFSET_DATE_TIME ISO_OFFSET_DATE_TIME}</li>
   * <li>{@link java.time.format.DateTimeFormatter#ISO_LOCAL_DATE_TIME ISO_LOCAL_DATE_TIME}</li>
   * <li>{@link java.time.format.DateTimeFormatter#ISO_LOCAL_DATE ISO_LOCAL_DATE}</li>
   * <li>{@link Timestamp} format as supported by {@link Timestamp#valueOf(String)}</li>
   * </ul>
   * <p>
   * Example of valid string date representations:
   * <ul>
   * <li><code>2003-04-26T03:01:02.000000001Z</code> (nanos precision)</li>
   * <li><code>2003-04-26T03:01:02.758+02:00</code></li>
   * <li><code>2003-04-26T03:01:02.999</code></li>
   * <li><code>2003-04-26 03:01:02.999</code></li>
   * <li><code>2003-04-26T03:01:02+05:00</code></li>
   * <li><code>2003-04-26T03:01:02</code></li>
   * <li><code>2003-04-26 03:01:02</code></li>
   * <li><code>2003-04-26</code></li>
   * </ul>
   */
  public static void useDefaultDateFormatsOnly() {
    AbstractDateAssert.useDefaultDateFormatsOnly();
  }

  /// Delegates the creation of the [Assert] to the [AssertProvider#assertThat()] of the given component.
  ///
  /// Read the comments on [AssertProvider] for an example of its usage.
  ///
  /// @param <T> the AssertProvider wrapped type.
  /// @param component the component that creates its own assert
  /// @return the associated [Assert] of the given component
  public static <T> T assertThat(final AssertProvider<T> component) {
    return component.assertThat();
  }

  /// Creates a new instance of [CharSequenceAssert].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractCharSequenceAssert<?, ? extends CharSequence> assertThat(CharSequence actual) {
    return CharSequenceAssert.assertThatCharSequence(actual);
  }

  /// Creates a new instance of [CharSequenceAssert].
  ///
  /// Use this over [#assertThat(CharSequence)] in case of ambiguous method resolution when the object under test
  /// implements several interfaces AssertJ provides `assertThat` for.
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.25.0
  public static AbstractCharSequenceAssert<?, ? extends CharSequence> assertThatCharSequence(CharSequence actual) {
    return assertThat(actual);
  }

  /// Creates a new instance of [CharSequenceAssert] from a [StringBuilder].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.11.0
  public static AbstractCharSequenceAssert<?, ? extends CharSequence> assertThat(StringBuilder actual) {
    return new CharSequenceAssert(actual);
  }

  /// Creates a new instance of [CharSequenceAssert] from a [StringBuffer].
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.11.0
  public static AbstractCharSequenceAssert<?, ? extends CharSequence> assertThat(StringBuffer actual) {
    return new CharSequenceAssert(actual);
  }

  /// Creates a new instance of `StringAssertfrom a String`.
  ///
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static AbstractStringAssert<?> assertThat(String actual) {
    return new StringAssert(actual);
  }

  /// Creates a new instance of [IterableAssert].
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static <ELEMENT> IterableAssert<ELEMENT> assertThat(Iterable<? extends ELEMENT> actual) {
    return IterableAssert.assertThatIterable(actual);
  }

  /**
   * Creates a new instance of <code>{@link IterableAssert}</code>.
   * <p>
   * Use this over {@link #assertThat(Iterable)} in case of ambiguous method resolution when the object under test
   * implements several interfaces Assertj provides <code>assertThat</code> for.
   *
   * @param <ELEMENT> the type of elements.
   * @param actual the actual value.
   * @return the created assertion object.
   * @since 3.23.0
   */
  public static <ELEMENT> IterableAssert<ELEMENT> assertThatIterable(Iterable<? extends ELEMENT> actual) {
    return assertThat(actual);
  }

  /// Creates a new instance of [IteratorAssert].
  ///
  /// **Breaking change in version 3.12.0:** this method does not return anymore an [IterableAssert] but an
  /// [IteratorAssert].
  /// In order to access assertions from [IterableAssert], use [IteratorAssert#toIterable()].
  ///
  /// [IteratorAssert] instances have limited assertions because it does not consume iterator's elements.
  ///
  /// Examples:
  /// ```java
  /// Iterator<String> bestBasketBallPlayers = getBestBasketBallPlayers();
  ///
  /// assertThat(bestBasketBallPlayers).hasNext() // Iterator assertion
  ///                                  .toIterable() // switch to Iterable assertions
  ///                                  .contains("Jordan", "Magic", "Lebron"); // Iterable assertion
  /// ```
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static <ELEMENT> IteratorAssert<ELEMENT> assertThat(Iterator<? extends ELEMENT> actual) {
    return IteratorAssert.assertThatIterator(actual);
  }

  /**
   * Creates a new instance of <code>{@link IteratorAssert}</code>.
   * <p>
   * Use this over {@link #assertThat(Iterator)} in case of ambiguous method resolution when the object under test
   * implements several interfaces Assertj provides <code>assertThat</code> for.
   *
   * @param <ELEMENT> the type of elements.
   * @param actual the actual value.
   * @return the created assertion object.
   * @since 3.23.0
   */
  public static <ELEMENT> IteratorAssert<ELEMENT> assertThatIterator(Iterator<? extends ELEMENT> actual) {
    return assertThat(actual);
  }

  /// Creates a new instance of [CollectionAssert].
  ///
  /// @param <E> the type of elements.
  /// @param actual the actual value.
  /// @return the created assertion object.
  /// @since 3.21.0
  public static <E> AbstractCollectionAssert<?, Collection<? extends E>, E, ObjectAssert<E>> assertThat(Collection<? extends E> actual) {
    return CollectionAssert.assertThatCollection(actual);
  }

  /**
   * Creates a new instance of <code>{@link CollectionAssert}</code>.
   * <p>
   * Use this over {@link #assertThat(Collection)} in case of ambiguous method resolution when the object under test
   * implements several interfaces Assertj provides <code>assertThat</code> for.
   *
   * @param <E> the type of elements.
   * @param actual the actual value.
   * @return the created assertion object.
   * @since 3.23.0
   */
  public static <E> AbstractCollectionAssert<?, Collection<? extends E>, E, ObjectAssert<E>> assertThatCollection(Collection<? extends E> actual) {
    return assertThat(actual);
  }

  /**
   * Creates a new instance of <code>{@link HashSetAssert}</code>.
   *
   * @param <ELEMENT> the type of elements.
   * @param actual the actual value.
   * @return the created assertion object.
   */
  public static <ELEMENT> HashSetAssert<ELEMENT> assertThat(HashSet<? extends ELEMENT> actual) {
    return new HashSetAssert<>(actual);
  }

  /**
   * Creates a new instance of <code>{@link ListAssert}</code>.
   *
   * @param <ELEMENT> the type of elements.
   * @param actual the actual value.
   * @return the created assertion object.
   */
  public static <ELEMENT> ListAssert<ELEMENT> assertThat(List<? extends ELEMENT> actual) {
    return ListAssert.assertThatList(actual);
  }

  /**
   * Creates a new instance of <code>{@link ListAssert}</code>.
   * <p>
   * Use this over {@link #assertThat(List)} in case of ambiguous method resolution when the object under test
   * implements several interfaces Assertj provides <code>assertThat</code> for.
   *
   * @param <ELEMENT> the type of elements.
   * @param actual the actual value.
   * @return the created assertion object.
   * @since 3.23.0
   */
  public static <ELEMENT> ListAssert<ELEMENT> assertThatList(List<? extends ELEMENT> actual) {
    return assertThat(actual);
  }

  /// Creates a new instance of [ListAssert] from the given [Stream].
  ///
  /// **Be aware that the `Stream` under test will be converted to a `List` when an assertion requires to inspect its
  /// content. Once this is done the `Stream` can't be reused as it has already been consumed.**
  ///
  /// Calling multiple methods on the returned [ListAssert] is safe as it only interacts with the [List] built from the
  /// [Stream].
  ///
  /// Examples:
  /// ```java
  /// // you can chain multiple assertions on the Stream as it is converted to a List
  /// assertThat(Stream.of(1, 2, 3)).contains(1)
  ///                               .doesNotContain(42);
  /// ```
  ///
  /// The following assertion fails as the Stream under test is converted to a List before being compared to the
  /// expected Stream:
  /// ```java
  /// // FAIL: the Stream under test is converted to a List and compared to a Stream but a List is not a Stream.
  /// assertThat(Stream.of(1, 2, 3)).isEqualTo(Stream.of(1, 2, 3));
  /// ```
  ///
  /// These assertions succeed as `isEqualTo` and `isSameAs` checks references which does not require to convert the
  /// Stream to a List.
  /// ```java
  /// // The following assertions succeed as it only performs reference checking which does not require to convert the Stream to a
  /// // List
  /// Stream<Integer> stream = Stream.of(1, 2, 3);
  /// assertThat(stream).isEqualTo(stream)
  ///                   .isSameAs(stream);
  /// ```
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the actual [Stream] value.
  /// @return the created assertion object.
  public static <ELEMENT> ListAssert<ELEMENT> assertThat(Stream<? extends ELEMENT> actual) {
    return ListAssert.assertThatStream(actual);
  }

  /**
   * Creates a new instance of <code>{@link ListAssert}</code> from the given {@link Stream}.
   * <p>
   * Use this over {@link #assertThat(Stream)} in case of ambiguous method resolution when the object under test
   * implements several interfaces Assertj provides <code>assertThat</code> for.
   * <p>
   * <b>Be aware that the {@code Stream} under test will be converted to a {@code List} when an assertions require to inspect its content.
   * Once this is done the {@code Stream} can't reused as it would have been consumed.</b>
   * <p>
   * Calling multiple methods on the returned {@link ListAssert} is safe as it only interacts with the {@link List} built from the {@link Stream}.
   * <p>
   * Examples:
   * <pre><code class='java'> // you can chain multiple assertions on the Stream as it is converted to a List
   * assertThat(Stream.of(1, 2, 3)).contains(1)
   *                               .doesNotContain(42);</code></pre>
   * <p>
   * The following assertion fails as the Stream under test is converted to a List before being compared to the expected Stream:
   * <pre><code class='java'> // FAIL: the Stream under test is converted to a List and compared to a Stream but a List is not a Stream.
   * assertThat(Stream.of(1, 2, 3)).isEqualTo(Stream.of(1, 2, 3));</code></pre>
   * <p>
   * These assertions succeed as {@code isEqualTo} and {@code isSameAs} checks references which does not require to convert the Stream to a List.
   * <pre><code class='java'> // The following assertions succeed as it only performs reference checking which does not require to convert the Stream to a List
   * Stream&lt;Integer&gt; stream = Stream.of(1, 2, 3);
   * assertThat(stream).isEqualTo(stream)
   *                   .isSameAs(stream);</code></pre>
   *
   * @param <ELEMENT> the type of elements.
   * @param actual the actual value.
   * @return the created assertion object.
   * @since 3.23.0
   */
  public static <ELEMENT> ListAssert<ELEMENT> assertThatStream(Stream<? extends ELEMENT> actual) {
    return assertThat(actual);
  }

  /**
   * Verifies that at least one of the executables does not fail.
   * <p>
   * This allows users to perform OR like assertions or just verify that at least one of the executables does not fail.
   * <p>
   * This is similar in intent to {@link org.assertj.core.api.AbstractAssert#satisfiesAnyOf(Consumer[]) satisfiesAnyOf},
   * but useful for cases where there is no object under test and only the behavior of code blocks (executables) is being verified.
   * <p>
   * If all the executables fail,
   * an {@link AssertionError} is thrown with a message listing all the stack traces of the thrown exceptions,
   * numbered by the indices of the executables in the array.
   * <p>
   * Example:
   * <pre><code class='java'> Executable[] executablesWithOneNotFailing = new Executable[] {
   *   () -> { throw new Throwable("Failure message 1"); },
   *   () -> { throw new Throwable("Failure message 2"); },
   *   () -> {}
   * };
   * // assertion succeeds:
   * assertAny(executablesWithOneNotFailing);
   *
   * Executable[] allFailingExecutables = new Executable[] {
   *   () -> { throw new Throwable("Failure message 1"); },
   *   () -> { throw new Throwable("Failure message 2"); }
   * };
   * // assertion fails:
   * assertAny(allFailingExecutables); </code></pre>
   *
   * @param executables the group of executables to execute, must not be null.
   * @throws IllegalArgumentException if any of the executables is null.
   */
  public static void assertAny(Executable... executables) {
    checkArgument(stream(executables).allMatch(java.util.Objects::nonNull), "No executable can be null");
    List<Throwable> exceptionsThrown = new ArrayList<>();
    for (Executable executable : executables) {
      try {
        executable.execute();
        return;
      } catch (Throwable e) {
        exceptionsThrown.add(e);
      }
    }

    StringBuilder messageBuilder = new StringBuilder();
    messageBuilder.append("None of the provided executables succeeded.");
    for (int i = 0; i < executables.length; i++) {
      messageBuilder.append("%nExecutable #%d failed with:%n%s".formatted(i, getStackTrace(exceptionsThrown.get(i))));
    }

    throw AssertionErrorCreator.instance().assertionError(messageBuilder.toString());
  }

  /**
   * Creates a new instance of <code>{@link ListAssert}</code> from the given {@link DoubleStream}.
   * <p>
   * <b>Be aware that the {@code DoubleStream} under test will be converted to a {@code List} when an assertion requires to inspect its content.
   * Once this is done the {@code DoubleStream} can't reused as it has already been consumed.</b>
   * <p>
   * Calling multiple methods on the returned {@link ListAssert} is safe as it only interacts with the {@link List} built from the {@link DoubleStream}.
   * <p>
   * Examples:
   * <pre><code class='java'> // you can chain multiple assertions on the DoubleStream as it is converted to a List
   * assertThat(DoubleStream.of(1.0, 2.0, 3.0)).contains(1.0)
   *                                           .doesNotContain(42.0);</code></pre>
   * <p>
   * The following assertion fails as the DoubleStream under test is converted to a List before being compared to the expected DoubleStream:
   * <pre><code class='java'> // FAIL: the DoubleStream under test is converted to a List and compared to a DoubleStream but a List is not a DoubleStream.
   * assertThat(DoubleStream.of(1.0, 2.0, 3.0)).isEqualTo(DoubleStream.of(1.0, 2.0, 3.0));</code></pre>
   * <p>
   * These assertions succeed as {@code isEqualTo} and {@code isSameAs} checks references which does not require to convert the DoubleStream to a List.
   * <pre><code class='java'> // The following assertions succeed as it only performs reference checking which does not require to convert the DoubleStream to a List
   * DoubleStream stream = DoubleStream.of(1.0, 2.0, 3.0);
   * assertThat(stream).isEqualTo(stream)
   *                   .isSameAs(stream);</code></pre>
   *
   * @param actual the actual {@link DoubleStream} value.
   * @return the created assertion object.
   */
  public static ListAssert<Double> assertThat(DoubleStream actual) {
    return ListAssert.assertThatDoubleStream(actual);
  }

  /// Creates a new instance of [ListAssert] from the given [LongStream].
  ///
  /// **Be aware that the `LongStream` under test will be converted to a `List` when an assertion requires to inspect
  /// its content. Once this is done the `LongStream` can't reused as it has already been consumed.**
  ///
  /// Calling multiple methods on the returned [ListAssert] is safe as it only interacts with the [List] built from the
  /// [LongStream].
  ///
  /// Examples:
  /// ```java
  /// // you can chain multiple assertions on the LongStream as it is converted to a List
  /// assertThat(LongStream.of(1, 2, 3)).contains(1)
  ///                                   .doesNotContain(42);
  /// ```
  ///
  /// The following assertion fails as the LongStream under test is converted to a List before being compared to the
  /// expected LongStream:
  /// ```java
  /// // FAIL: the LongStream under test is converted to a List and compared to a LongStream but a List is not a LongStream.
  /// assertThat(LongStream.of(1, 2, 3)).isEqualTo(LongStream.of(1, 2, 3));
  /// ```
  ///
  /// These assertions succeed as `isEqualTo` and `isSameAs` checks references which does not require to convert the
  /// LongStream to a List.
  /// ```java
  /// // The following assertions succeed as it only performs reference checking which does not require to convert the LongStream to
  /// // a List
  /// LongStream stream = LongStream.of(1, 2, 3);
  /// assertThat(stream).isEqualTo(stream)
  ///                   .isSameAs(stream);
  /// ```
  ///
  /// @param actual the actual [LongStream] value.
  /// @return the created assertion object.
  public static ListAssert<Long> assertThat(LongStream actual) {
    return ListAssert.assertThatLongStream(actual);
  }

  /// Creates a new instance of [ListAssert] from the given [IntStream].
  ///
  /// **Be aware that the `IntStream` under test will be converted to a `List` when an assertion requires to inspect its
  /// content. Once this is done the `IntStream` can't reused as it has already been consumed.**
  ///
  /// Calling multiple methods on the returned [ListAssert] is safe as it only interacts with the [List] built from the
  /// [IntStream].
  ///
  /// Examples:
  /// ```java
  /// // you can chain multiple assertions on the IntStream as it is converted to a List
  /// assertThat(IntStream.of(1, 2, 3)).contains(1)
  ///                                  .doesNotContain(42);
  /// ```
  ///
  /// The following assertion fails as the IntStream under test is converted to a List before being compared to the
  /// expected IntStream:
  /// ```java
  /// // FAIL: the IntStream under test is converted to a List and compared to a IntStream but a List is not a IntStream.
  /// assertThat(IntStream.of(1, 2, 3)).isEqualTo(IntStream.of(1, 2, 3));
  /// ```
  ///
  /// These assertions succeed as `isEqualTo` and `isSameAs` checks references which does not require to convert the
  /// IntStream to a List.
  /// ```java
  /// // The following assertions succeed as it only performs reference checking which does not require to convert the IntStream to a
  /// // List
  /// IntStream stream = IntStream.of(1, 2, 3);
  /// assertThat(stream).isEqualTo(stream)
  ///                   .isSameAs(stream);
  /// ```
  ///
  /// @param actual the actual [IntStream] value.
  /// @return the created assertion object.
  public static ListAssert<Integer> assertThat(IntStream actual) {
    return ListAssert.assertThatIntStream(actual);
  }

  /// Creates a new instance of [SpliteratorAssert] from the given [Spliterator].
  ///
  /// Example:
  /// ```java
  /// Spliterator<Integer> spliterator = Stream.of(1, 2, 3).spliterator();
  /// assertThat(spliterator).hasCharacteristics(Spliterator.SIZED);
  /// ```
  ///
  /// @param <ELEMENT> the type of elements.
  /// @param actual the spliterator to test.
  /// @return the created assertion object.
  /// @since 3.14.0
  public static <ELEMENT> SpliteratorAssert<ELEMENT> assertThat(Spliterator<ELEMENT> actual) {
    return SpliteratorAssert.assertThatSpliterator(actual);
  }

  /// Creates a new instance of [PathAssert]
  ///
  /// @param actual the path to test
  /// @return the created assertion object
  public static AbstractPathAssert<?> assertThat(Path actual) {
    return PathAssert.assertThatPath(actual);
  }

  /**
   * Creates a new instance of {@link PathAssert}
   * <p>
   * Use this over {@link #assertThat(Path)} in case of ambiguous method resolution when the object under test
   * implements several interfaces Assertj provides <code>assertThat</code> for.
   *
   * @param actual the path to test
   * @return the created assertion object
   * @since 3.23.0
   */
  public static AbstractPathAssert<?> assertThatPath(Path actual) {
    return assertThat(actual);
  }

  /// Creates a new instance of [MapAssert].
  ///
  /// Returned type is [MapAssert] as it overrides method to annotate them with [SafeVarargs] avoiding
  /// annoying warnings.
  ///
  /// @param <K> the type of keys in the map.
  /// @param <V> the type of values in the map.
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static <K, V> MapAssert<K, V> assertThat(Map<K, V> actual) {
    return MapAssert.assertThatMap(actual);
  }

  /// Creates a new instance of [GenericComparableAssert] with
  /// standard comparison semantics.
  ///
  /// @param <T> the type of actual.
  /// @param actual the actual value.
  /// @return the created assertion object.
  public static <T extends Comparable<? super T>> AbstractComparableAssert<?, T> assertThat(T actual) {
    return new GenericComparableAssert<>(actual);
  }

  /**
   * Creates a new instance of <code>{@link UniversalComparableAssert}</code> with
   * standard comparison semantics.
   * <p>
   * Use this over {@link #assertThat(Comparable)} in case of ambiguous method resolution when the object under test
   * implements several interfaces Assertj provides <code>assertThat</code> for.
   *
   * @param <T> the type of actual.
   * @param actual the actual value.
   * @return the created assertion object.
   * @since 3.23.0
   */
  public static <T> AbstractUniversalComparableAssert<?, T> assertThatComparable(Comparable<T> actual) {
    return new UniversalComparableAssert<>(actual);
  }

  /**
   * Returns the given assertion. This method improves code readability by surrounding the given assertion with
   * <code>assertThat</code>.
   * <p>
   * Consider for example the following MyButton and MyButtonAssert classes:
   * <pre><code class='java'> public class MyButton extends JButton {
   *
   *   private boolean blinking;
   *
   *   public boolean isBlinking() { return this.blinking; }
   *
   *   public void setBlinking(boolean blink) { this.blinking = blink; }
   *
   * }
   *
   * private static class MyButtonAssert implements AssertDelegateTarget {
   *
   *   private MyButton button;
   *   MyButtonAssert(MyButton button) { this.button = button; }
   *
   *   void isBlinking() {
   *     // standard assertion from core Assertions.assertThat
   *     assertThat(button.isBlinking()).isTrue();
   *   }
   *
   *   void isNotBlinking() {
   *     // standard assertion from core Assertions.assertThat
   *     assertThat(button.isBlinking()).isFalse();
   *   }
   * }</code></pre>
   *
   * As MyButtonAssert implements AssertDelegateTarget, you can use <code>assertThat(buttonAssert).isBlinking();</code>
   * instead of <code>buttonAssert.isBlinking();</code> to have easier to read assertions:
   * <pre><code class='java'> {@literal @}Test
   * public void AssertDelegateTarget_example() {
   *
   *   MyButton button = new MyButton();
   *   MyButtonAssert buttonAssert = new MyButtonAssert(button);
   *
   *   // you can encapsulate MyButtonAssert assertions methods within assertThat
   *   assertThat(buttonAssert).isNotBlinking(); // same as : buttonAssert.isNotBlinking();
   *
   *   button.setBlinking(true);
   *
   *   assertThat(buttonAssert).isBlinking(); // same as : buttonAssert.isBlinking();
   * }</code></pre>
   *
   * @param <T> the generic type of the user-defined assert.
   * @param assertion the assertion to return.
   * @return the given assertion.
   */
  public static <T extends AssertDelegateTarget> T assertThat(T assertion) {
    return assertion;
  }

  /**
   * Use the given {@link Representation} in all remaining tests assertions.
   * <p>
   * {@link Representation} are used to format types in assertions error messages.
   * <p>
   * An alternative way of using a different representation is to register one as a service,
   * this approach is described in {@link Representation}, it requires more work than this method
   * but has the advantage of not having to do anything in your tests and it would be applied to all the tests globally
   * <p>
   * Example :
   * <pre><code class='java'> private class Example {}
   *
   * private class CustomRepresentation extends StandardRepresentation {
   *
   *   // override needed to hook specific formatting
   *   {@literal @}Override
   *   public String toStringOf(Object o) {
   *     if (o instanceof Example) return "Example";
   *     // fallback to default formatting.
   *     return super.toStringOf(o);
   *   }
   *
   *   // change String representation
   *   {@literal @}Override
   *   protected String toStringOf(String s) {
   *     return "$" + s + "$";
   *   }
   * }
   *
   * Assertions.useRepresentation(new CustomRepresentation());
   *
   * // this assertion fails ...
   * assertThat(new Example()).isNull();
   * // ... with error :
   * // "expected:&lt;[null]&gt; but was:&lt;[Example]&gt;"
   *
   * // this one fails ...
   * assertThat("foo").startsWith("bar");
   * // ... with error :
   * // Expecting:
   * //   &lt;$foo$&gt;
   * // to start with:
   * //   &lt;$bar$&gt;</code></pre>
   *
   * @param customRepresentation the {@link Representation} to use
   * @since 2.5.0 / 3.5.0
   */
  public static void useRepresentation(Representation customRepresentation) {
    AbstractAssert.setCustomRepresentation(customRepresentation);
  }

  /// Assertions error messages uses a [Representation] to format the different types involved, using this method
  /// you can control the formatting of a given type by providing a specific formatter.
  ///
  /// Registering a formatter makes it available for all AssertJ [Representation][Representation]:
  ///
  /// - [StandardRepresentation]
  /// - [org.assertj.core.presentation.UnicodeRepresentation]
  /// - [org.assertj.core.presentation.HexadecimalRepresentation]
  /// - [org.assertj.core.presentation.BinaryRepresentation]
  ///
  /// Example :
  /// ```java
  /// // without specific formatter
  /// assertThat(STANDARD_REPRESENTATION.toStringOf(123L)).isEqualTo("123L");
  ///
  /// // register a formatter for Long
  /// Assertions.registerFormatterForType(Long.class, value -> "$" + value + "$");
  ///
  /// // now Long will be formatted between in $$ in error message.
  /// assertThat(STANDARD_REPRESENTATION.toStringOf(longNumber)).isEqualTo("$123$");
  ///
  /// // fails with error : expected:<$456$> but was:<$123$>
  /// assertThat(123L).isEqualTo(456L);
  /// ```
  ///
  /// @param <T> the type of format.
  /// @param type the class of the type to format
  /// @param formatter the formatter [Function]
  /// @since 3.5.0
  public static <T> void registerFormatterForType(Class<T> type, Function<T, String> formatter) {
    StandardRepresentation.registerFormatterForType(type, formatter);
  }

  /**
   * Reset the representation being used to the one from the {@link Configuration} to revert the effect of calling {@link #useRepresentation(Representation)}.
   * <p>
   * Unless a specific {@link Configuration} is in use, this method resets the representation to the {@link StandardRepresentation}.
   *
   * @since 2.5.0 / 3.5.0
   */
  public static void useDefaultRepresentation() {
    AbstractAssert.setCustomRepresentation(CONFIGURATION_PROVIDER.representation());
  }

}
