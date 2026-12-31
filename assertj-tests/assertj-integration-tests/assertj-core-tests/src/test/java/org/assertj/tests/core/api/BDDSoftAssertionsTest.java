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

import static java.lang.String.format;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.Collections.emptyList;
import static java.util.Spliterators.emptySpliterator;
import static org.assertj.core.api.Assertions.as;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.assertj.core.api.Assertions.entry;
import static org.assertj.core.api.Assertions.in;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.InstanceOfAssertFactories.STRING;
import static org.assertj.core.api.InstanceOfAssertFactories.THROWABLE;
import static org.assertj.core.api.InstanceOfAssertFactories.type;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.assertj.core.util.Arrays.array;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.testkit.ClasspathResources.resourceFile;
import static org.assertj.tests.core.testkit.ClasspathResources.resourcePath;
import static org.assertj.tests.core.testkit.Dates.parseDatetime;
import static org.assertj.tests.core.testkit.ErrorMessagesForTest.shouldBeEqualMessage;
import static org.assertj.tests.core.testkit.Maps.mapOf;
import static org.assertj.tests.core.testkit.Name.name;
import static org.assertj.tests.core.testkit.TolkienCharacter.Race.ELF;
import static org.assertj.tests.core.testkit.TolkienCharacter.Race.HOBBIT;
import static org.assertj.tests.core.testkit.TolkienCharacter.Race.MAN;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetTime;
import java.time.Period;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Consumer;
import java.util.function.DoublePredicate;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.AutoCloseableBDDSoftAssertions;
import org.assertj.core.api.BDDSoftAssertions;
import org.assertj.core.api.Condition;
import org.assertj.core.api.SoftAssertions;
import org.assertj.core.data.MapEntry;
import org.assertj.core.error.MultipleAssertionsError;
import org.assertj.core.util.function.ThrowingFunction;
import org.assertj.tests.core.testkit.Animal;
import org.assertj.tests.core.testkit.AnnotatedClass;
import org.assertj.tests.core.testkit.AnnotatedClass.AnotherAnnotation;
import org.assertj.tests.core.testkit.AnnotatedClass.MyAnnotation;
import org.assertj.tests.core.testkit.CartoonCharacter;
import org.assertj.tests.core.testkit.ComparableExample;
import org.assertj.tests.core.testkit.Name;
import org.assertj.tests.core.testkit.Person;
import org.assertj.tests.core.testkit.TolkienCharacter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class BDDSoftAssertionsTest extends BaseAssertionsTest {

  private BDDSoftAssertions softly;

  private CartoonCharacter homer;
  private CartoonCharacter fred;
  private CartoonCharacter lisa;
  private CartoonCharacter maggie;
  private CartoonCharacter bart;

  private Map<String, Object> iterableMap;

  private ThrowingFunction<Name, String> throwingFirstNameExtractor;
  private ThrowingFunction<Name, String> throwingLastNameExtractor;
  private Function<Name, String> firstNameFunction;
  private Function<Name, String> lastNameFunction;

  private Function<? super CartoonCharacter, ? extends Collection<CartoonCharacter>> childrenExtractor;

  @BeforeEach
  void setup() {
    softly = new BDDSoftAssertions();

    bart = new CartoonCharacter("Bart Simpson");
    lisa = new CartoonCharacter("Lisa Simpson");
    maggie = new CartoonCharacter("Maggie Simpson");

    homer = new CartoonCharacter("Homer Simpson");
    homer.getChildren().add(bart);
    homer.getChildren().add(lisa);
    homer.getChildren().add(maggie);

    CartoonCharacter pebbles = new CartoonCharacter("Pebbles Flintstone");
    fred = new CartoonCharacter("Fred Flintstone");
    fred.getChildren().add(pebbles);

    List<String> names = list("Dave", "Jeff");
    LinkedHashSet<String> jobs = newLinkedHashSet("Plumber", "Builder");
    Iterable<String> cities = list("Dover", "Boston", "Paris");
    int[] ranks = { 1, 2, 3 };

    iterableMap = new LinkedHashMap<>();
    iterableMap.put("name", names);
    iterableMap.put("job", jobs);
    iterableMap.put("city", cities);
    iterableMap.put("rank", ranks);

    throwingFirstNameExtractor = Name::getFirst;
    throwingLastNameExtractor = Name::getLast;
    firstNameFunction = Name::getFirst;
    lastNameFunction = Name::getLast;

    childrenExtractor = CartoonCharacter::getChildren;
  }

  @Test
  void all_assertions_should_pass() {
    softly.then(1).isEqualTo(1);
    softly.then(list(1, 2)).containsOnly(1, 2);
    softly.assertAll();
  }

  @Test
  void should_be_able_to_catch_exceptions_thrown_by_map_assertions() {
    // GIVEN
    Map<String, String> map = mapOf(MapEntry.entry("54", "55"));
    // WHEN
    softly.then(map).contains(MapEntry.entry("1", "2")).isEmpty();
    // THEN
    List<Throwable> errors = softly.errorsCollected();
    then(errors).hasSize(2);
    then(errors.get(0)).hasMessageContaining(format("Expecting map:%n"
                                                    + "  {\"54\"=\"55\"}%n"
                                                    + "to contain entries:%n"
                                                    + "  [\"1\"=\"2\"]%n"
                                                    + "but could not find the following map keys:%n"
                                                    + "  [\"1\"]"));
    then(errors.get(1)).hasMessageContaining("Expecting empty but was: {\"54\"=\"55\"}");
  }

  @SuppressWarnings({ "deprecation" })
  @Test
  void should_be_able_to_catch_exceptions_thrown_by_other_methods() throws MalformedURLException {
    // GIVEN
    softly.then(BigDecimal.ZERO).isEqualTo(BigDecimal.ONE);
    softly.then(Boolean.FALSE).isTrue();
    softly.then(false).isTrue();
    softly.then(new boolean[] { false }).isEqualTo(new boolean[] { true });
    softly.then(Byte.valueOf((byte) 0)).isEqualTo((byte) 1);
    softly.then((byte) 2).inHexadecimal().isEqualTo((byte) 3);
    softly.then(new byte[] { 4 }).isEqualTo(new byte[] { 5 });
    softly.then(Character.valueOf((char) 65)).isEqualTo(Character.valueOf((char) 66));
    softly.then((char) 67).isEqualTo((char) 68);
    softly.then(new char[] { 69 }).isEqualTo(new char[] { 70 });
    softly.then(new StringBuilder("a")).isEqualTo(new StringBuilder("b"));
    softly.then(Object.class).isEqualTo(String.class);
    softly.then(parseDatetime("1999-12-31T23:59:59")).isEqualTo(parseDatetime("2000-01-01T00:00:01"));
    softly.then(Double.valueOf(6.0d)).isEqualTo(Double.valueOf(7.0d));
    softly.then(8.0d).isEqualTo(9.0d);
    softly.then(new double[] { 10.0d }).isEqualTo(new double[] { 11.0d });
    softly.then(new File("a"))
          .overridingErrorMessage(shouldBeEqualMessage("File(a)", "File(b)"))
          .isEqualTo(new File("b"));
    softly.then(Float.valueOf(12f)).isEqualTo(Float.valueOf(13f));
    softly.then(14f).isEqualTo(15f);
    softly.then(new float[] { 16f }).isEqualTo(new float[] { 17f });
    softly.then(new ByteArrayInputStream(new byte[] { (byte) 65 }))
          .hasSameContentAs(new ByteArrayInputStream(new byte[] { (byte) 66 }));
    softly.then(Integer.valueOf(20)).isEqualTo(Integer.valueOf(21));
    softly.then(22).isEqualTo(23);
    softly.then(new int[] { 24 }).isEqualTo(new int[] { 25 });
    softly.then((Iterable<String>) list("26")).isEqualTo(list("27"));
    softly.then(list("28").iterator()).isExhausted();
    softly.then(list("30")).isEqualTo(list("31"));
    softly.then(Long.valueOf(32L)).isEqualTo(Long.valueOf(33L));
    softly.then(34L).isEqualTo(35L);
    softly.then(new long[] { 36L }).isEqualTo(new long[] { 37L });
    softly.then(mapOf(MapEntry.entry("38", "39"))).isEqualTo(mapOf(MapEntry.entry("40", "41")));
    softly.then(Short.valueOf((short) 42)).isEqualTo(Short.valueOf((short) 43));
    softly.then((short) 44).isEqualTo((short) 45);
    softly.then(new short[] { (short) 46 }).isEqualTo(new short[] { (short) 47 });
    softly.then("48").isEqualTo("49");
    softly.then(new Object() {
      @Override
      public String toString() {
        return "50";
      }
    }).isEqualTo(new Object() {
      @Override
      public String toString() {
        return "51";
      }
    });
    softly.then(new Object[] { new Object() {
      @Override
      public String toString() {
        return "52";
      }
    } }).isEqualTo(new Object[] { new Object() {
      @Override
      public String toString() {
        return "53";
      }
    } });
    final IllegalArgumentException illegalArgumentException = new IllegalArgumentException("IllegalArgumentException message");
    softly.then(illegalArgumentException).hasMessage("NullPointerException message");
    softly.thenThrownBy(() -> {
      throw new Exception("something was wrong");
    }).hasMessage("something was good");
    softly.then(mapOf(MapEntry.entry("54", "55"))).contains(MapEntry.entry("1", "2"));
    softly.then(LocalTime.of(12, 0)).isEqualTo(LocalTime.of(13, 0));
    softly.then(OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC))
          .isEqualTo(OffsetTime.of(13, 0, 0, 0, ZoneOffset.UTC));
    softly.then(Optional.of("not empty")).isEqualTo("empty");
    softly.then(OptionalInt.of(0)).isEqualTo(1);
    softly.then(OptionalDouble.of(0.0)).isEqualTo(1.0);
    softly.then(OptionalLong.of(0L)).isEqualTo(1L);
    softly.then(URI.create("http://assertj.org")).hasPort(8888);
    softly.then((Predicate<String>) s -> s.equals("something")).accepts("something else");
    softly.then((IntPredicate) s -> s == 1).accepts(2);
    softly.then((LongPredicate) s -> s == 1).accepts(2);
    softly.then((DoublePredicate) s -> s == 1).accepts(2);
    softly.then(URI.create("http://assertj.org:80").toURL()).hasNoPort();
    softly.then(Path.of("does-not-exist")).exists();
    softly.then(Period.ZERO).hasYears(2000);
    softly.then(Duration.ZERO).withFailMessage("duration check").hasHours(23);
    softly.then(Instant.now()).withFailMessage("instant check").isBefore(Instant.now().minusSeconds(10));
    softly.then(ZonedDateTime.now()).withFailMessage("ZonedDateTime check").isBefore(ZonedDateTime.now().minusSeconds(10));
    softly.then(LocalDateTime.now()).withFailMessage("LocalDateTime check").isBefore(LocalDateTime.now().minusSeconds(10));
    softly.then(LocalDate.now()).withFailMessage("LocalDate check").isBefore(LocalDate.now().minusDays(1));
    softly.then(emptySpliterator()).withFailMessage("Spliterator check").hasCharacteristics(123);
    softly.then(new LongAdder()).withFailMessage("LongAdder check").hasValue(123L);
    // WHEN
    var error = catchThrowableOfType(MultipleAssertionsError.class, () -> softly.assertAll());
    // THEN
    List<String> errors = error.getErrors().stream().map(Object::toString).toList();
    then(errors).hasSize(61);
    then(errors.get(0)).contains(shouldBeEqualMessage("0", "1"));
    then(errors.get(1)).contains("%nExpecting value to be true but was false".formatted());
    then(errors.get(2)).contains("%nExpecting value to be true but was false".formatted());
    then(errors.get(3)).contains(shouldBeEqualMessage("[false]", "[true]"));
    then(errors.get(4)).contains(shouldBeEqualMessage("0", "1"));
    then(errors.get(5)).contains(shouldBeEqualMessage("0x02", "0x03"));
    then(errors.get(6)).contains(shouldBeEqualMessage("[4]", "[5]"));
    then(errors.get(7)).contains(shouldBeEqualMessage("'A'", "'B'"));
    then(errors.get(8)).contains(shouldBeEqualMessage("'C'", "'D'"));
    then(errors.get(9)).contains(shouldBeEqualMessage("['E']", "['F']"));
    then(errors.get(10)).contains(shouldBeEqualMessage("\"a\"", "\"b\""));
    then(errors.get(11)).contains(shouldBeEqualMessage("java.lang.Object", "java.lang.String"));
    then(errors.get(12)).contains(shouldBeEqualMessage("1999-12-31T23:59:59.000 (java.util.Date)",
                                                       "2000-01-01T00:00:01.000 (java.util.Date)"));
    then(errors.get(13)).contains(shouldBeEqualMessage("6.0", "7.0"));
    then(errors.get(14)).contains(shouldBeEqualMessage("8.0", "9.0"));
    then(errors.get(15)).contains(shouldBeEqualMessage("[10.0]", "[11.0]"));
    then(errors.get(16)).contains(shouldBeEqualMessage("File(a)", "File(b)"));
    then(errors.get(17)).contains(shouldBeEqualMessage("12.0f", "13.0f"));
    then(errors.get(18)).contains(shouldBeEqualMessage("14.0f", "15.0f"));
    then(errors.get(19)).contains(shouldBeEqualMessage("[16.0f]", "[17.0f]"));
    then(errors.get(20)).contains(format("%nInputStreams do not have same content:%n%n"
                                         + "Changed content at line 1:%n"
                                         + "expecting:%n"
                                         + "  [\"B\"]%n"
                                         + "but was:%n"
                                         + "  [\"A\"]%n"));
    then(errors.get(21)).contains(shouldBeEqualMessage("20", "21"));
    then(errors.get(22)).contains(shouldBeEqualMessage("22", "23"));
    then(errors.get(23)).contains(shouldBeEqualMessage("[24]", "[25]"));
    then(errors.get(24)).contains(shouldBeEqualMessage("[\"26\"]", "[\"27\"]"));
    then(errors.get(25)).contains("Expecting the iterator under test to be exhausted".formatted());
    then(errors.get(26)).contains(shouldBeEqualMessage("[\"30\"]", "[\"31\"]"));
    then(errors.get(27)).contains(shouldBeEqualMessage("32L", "33L"));
    then(errors.get(28)).contains(shouldBeEqualMessage("34L", "35L"));
    then(errors.get(29)).contains(shouldBeEqualMessage("[36L]", "[37L]"));
    then(errors.get(30)).contains(shouldBeEqualMessage("{\"38\"=\"39\"}", "{\"40\"=\"41\"}"));
    then(errors.get(31)).contains(shouldBeEqualMessage("42", "43"));
    then(errors.get(32)).contains(shouldBeEqualMessage("44", "45"));
    then(errors.get(33)).contains(shouldBeEqualMessage("[46]", "[47]"));
    then(errors.get(34)).contains(shouldBeEqualMessage("\"48\"", "\"49\""));
    then(errors.get(35)).contains(shouldBeEqualMessage("50", "51"));
    then(errors.get(36)).contains(shouldBeEqualMessage("[52]", "[53]"));
    then(errors.get(37)).contains(format("%nExpecting message to be:%n"
                                         + "  \"NullPointerException message\"%n"
                                         + "but was:%n"
                                         + "  \"IllegalArgumentException message\""));
    then(errors.get(38)).contains(format("%nExpecting message to be:%n"
                                         + "  \"something was good\"%n"
                                         + "but was:%n"
                                         + "  \"something was wrong\""));
    then(errors.get(39)).contains(format("%nExpecting map:%n"
                                         + "  {\"54\"=\"55\"}%n"
                                         + "to contain entries:%n"
                                         + "  [\"1\"=\"2\"]%n"
                                         + "but could not find the following map keys:%n"
                                         + "  [\"1\"]"));
    then(errors.get(40)).contains(shouldBeEqualMessage("12:00", "13:00"));
    then(errors.get(41)).contains(shouldBeEqualMessage("12:00Z", "13:00Z"));
    then(errors.get(42)).contains(shouldBeEqualMessage("Optional[not empty]", "\"empty\""));
    then(errors.get(43)).contains(shouldBeEqualMessage("OptionalInt[0]", "1"));
    then(errors.get(44)).contains(shouldBeEqualMessage("OptionalDouble[0.0]", "1.0"));
    then(errors.get(45)).contains(shouldBeEqualMessage("OptionalLong[0]", "1L"));
    then(errors.get(46)).contains("Expecting port of");
    then(errors.get(47)).contains(format("%nExpecting actual:%n  given predicate%n"
                                         + "to accept \"something else\" but it did not."));
    then(errors.get(48)).contains(format("%nExpecting actual:%n  given predicate%n"
                                         + "to accept 2 but it did not."));
    then(errors.get(49)).contains(format("%nExpecting actual:%n  given predicate%n"
                                         + "to accept 2L but it did not."));
    then(errors.get(50)).contains(format("%nExpecting actual:%n  given predicate%n"
                                         + "to accept 2.0 but it did not."));
    then(errors.get(51)).contains(format("%nExpecting actual:%n"
                                         + "  <http://assertj.org:80>%n"
                                         + "not to have a port but had:%n"
                                         + "  <80>"));
    then(errors.get(52)).contains("does-not-exist");
    then(errors.get(53)).contains("2000");
    then(errors.get(54)).contains("duration check");
    then(errors.get(55)).contains("instant check");
    then(errors.get(56)).contains("ZonedDateTime check");
    then(errors.get(57)).contains("LocalDateTime check");
    then(errors.get(58)).contains("LocalDate check");
    then(errors.get(59)).contains("Spliterator check");
    then(errors.get(60)).contains("LongAdder check");
  }

  @Test
  void should_pass_when_using_extracting_with_object() {
    // GIVEN
    Name name = name("John", "Doe");
    // WHEN
    softly.then(name)
          .extracting("first", "last")
          .contains("John", "Doe");
    softly.then(name)
          .extracting(Name::getFirst, Name::getLast)
          .contains("John", "Doe");
    softly.then(name)
          .extracting(Name::getFirst)
          .isEqualTo("John");
    // THEN
    then(softly.errorsCollected()).isEmpty();
  }

  @Test
  void should_pass_when_using_extracting_with_list() {
    // GIVEN
    List<Name> names = list(Name.name("John", "Doe"), name("Jane", "Doe"));
    // WHEN
    softly.then(names)
          .extracting("first")
          .as("using extracting()")
          .contains("John")
          .contains("Jane")
          .contains("Foo1");

    softly.then(names)
          .extracting(Name::getFirst)
          .as("using extracting(Extractor)")
          .contains("John")
          .contains("Jane")
          .contains("Foo2");

    softly.then(names)
          .extracting("first", String.class)
          .as("using extracting(..., Class)")
          .contains("John")
          .contains("Jane")
          .contains("Foo3");

    softly.then(names)
          .extracting("first", "last")
          .as("using extracting(...)")
          .contains(tuple("John", "Doe"))
          .contains(tuple("Jane", "Doe"))
          .contains(tuple("Foo", "4"));

    softly.then(names)
          .extractingResultOf("getFirst", String.class)
          .as("using extractingResultOf(method, Class)")
          .contains("John")
          .contains("Jane")
          .contains("Foo5");

    softly.then(names)
          .extractingResultOf("getFirst")
          .as("using extractingResultOf(method)")
          .contains("John")
          .contains("Jane")
          .contains("Foo6");
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(6);
    then(errorsCollected.get(0)).hasMessageContaining("Foo1");
    then(errorsCollected.get(1)).hasMessageContaining("Foo2");
    then(errorsCollected.get(2)).hasMessageContaining("Foo3");
    then(errorsCollected.get(3)).hasMessageContaining("Foo")
                                .hasMessageContaining("4");
    then(errorsCollected.get(4)).hasMessageContaining("Foo5");
    then(errorsCollected.get(5)).hasMessageContaining("Foo6");
  }

  @Test
  void should_pass_when_using_extracting_with_iterable() {

    Iterable<Name> names = list(name("John", "Doe"), name("Jane", "Doe"));

    try (AutoCloseableBDDSoftAssertions softly = new AutoCloseableBDDSoftAssertions()) {
      softly.then(names)
            .extracting("first")
            .as("using extracting()")
            .contains("John")
            .contains("Jane");

      softly.then(names)
            .extracting(Name::getFirst)
            .as("using extracting(Extractor)")
            .contains("John")
            .contains("Jane");

      softly.then(names)
            .extracting("first", String.class)
            .as("using extracting(..., Class)")
            .contains("John")
            .contains("Jane");

      softly.then(names)
            .extracting("first", "last")
            .as("using extracting(...)")
            .contains(tuple("John", "Doe"))
            .contains(tuple("Jane", "Doe"));

      softly.then(names)
            .extractingResultOf("getFirst", String.class)
            .as("using extractingResultOf(method, Class)")
            .contains("John")
            .contains("Jane");

      softly.then(names)
            .extractingResultOf("getFirst")
            .as("using extractingResultOf(method)")
            .contains("John")
            .contains("Jane");
    }
  }

  @Test
  void should_work_when_using_extracting_with_array() {

    Name[] namesAsArray = { name("John", "Doe"), name("Jane", "Doe") };

    try (AutoCloseableBDDSoftAssertions softly = new AutoCloseableBDDSoftAssertions()) {
      softly.then(namesAsArray)
            .extracting("first")
            .as("using extracting()")
            .contains("John")
            .contains("Jane");

      softly.then(namesAsArray)
            .extracting(Name::getFirst)
            .as("using extracting(Extractor)")
            .contains("John")
            .contains("Jane");

      softly.then(namesAsArray)
            .extracting("first", String.class)
            .as("using extracting(..., Class)")
            .contains("John")
            .contains("Jane");

      softly.then(namesAsArray)
            .extracting("first", "last")
            .as("using extracting(...)")
            .contains(tuple("John", "Doe"))
            .contains(tuple("Jane", "Doe"));

      softly.then(namesAsArray)
            .extractingResultOf("getFirst", String.class)
            .as("using extractingResultOf(method, Class)")
            .contains("John")
            .contains("Jane");

      softly.then(namesAsArray)
            .extractingResultOf("getFirst")
            .as("using extractingResultOf(method)")
            .contains("John")
            .contains("Jane");
    }
  }

  @Test
  void should_work_with_flat_extracting() {
    // GIVEN
    List<CartoonCharacter> characters = list(homer, fred);
    CartoonCharacter[] charactersAsArray = characters.toArray(new CartoonCharacter[0]);
    // WHEN
    softly.then(characters)
          .flatExtracting(CartoonCharacter::getChildren)
          .as("using flatExtracting on Iterable")
          .containsAnyOf(homer, fred)
          .hasSize(123);
    softly.then(charactersAsArray)
          .flatExtracting(CartoonCharacter::getChildren)
          .as("using flatExtracting on array")
          .containsAnyOf(homer, fred)
          .hasSize(456);
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(4);
    then(errorsCollected.get(0)).hasMessageContaining(homer.toString());
    then(errorsCollected.get(1)).hasMessageContaining("123");
    then(errorsCollected.get(2)).hasMessageContaining(fred.toString());
    then(errorsCollected.get(3)).hasMessageContaining("456");
  }

  @Test
  void should_collect_all_errors_when_using_extracting() {
    // GIVEN
    List<Name> names = list(name("John", "Doe"), name("Jane", "Doe"));
    // WHEN
    softly.then(names)
          .extracting("first")
          .overridingErrorMessage("error 1")
          .contains("gandalf")
          .overridingErrorMessage("error 2")
          .contains("frodo");
    softly.then(names)
          .extracting("last")
          .overridingErrorMessage("error 3")
          .isEmpty();
    // THEN
    then(softly.errorsCollected()).extracting(Throwable::getMessage)
                                  .containsExactly("[Extracted: first] error 1",
                                                   "[Extracted: first] error 2",
                                                   "[Extracted: last] error 3");
  }

  @Test
  void should_collect_all_errors_when_using_flat_extracting() {
    // GIVEN
    List<CartoonCharacter> characters = list(homer, fred);
    // WHEN
    softly.then(characters)
          .flatExtracting(CartoonCharacter::getChildren)
          .overridingErrorMessage("error 1")
          .hasSize(0)
          .overridingErrorMessage("error 2")
          .isEmpty();
    // THEN
    then(softly.errorsCollected()).extracting(Throwable::getMessage)
                                  .containsExactly("[flatExtracting] error 1", "[flatExtracting] error 2");
  }

  @Test
  void should_collect_all_errors_when_using_filtering() {
    // GIVEN
    LinkedHashSet<CartoonCharacter> dads = newLinkedHashSet(homer, fred);
    // WHEN
    softly.then(dads)
          .filteredOn("name", "Homer Simpson")
          .hasSize(10)
          .isEmpty();
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(2);
    then(errorsCollected.get(0)).hasMessageStartingWith("%nExpected size: 10 but was: 1 in:%n[CartoonCharacter [name=Homer Simpson]]".formatted());
    then(errorsCollected.get(1)).hasMessageStartingWith("%nExpecting empty but was: [CartoonCharacter [name=Homer Simpson]]".formatted());
  }

  @Test
  void should_collect_all_errors_when_using_predicate_filtering() {
    // GIVEN
    LinkedHashSet<CartoonCharacter> dads = newLinkedHashSet(homer, fred);
    // WHEN
    softly.then(dads)
          .filteredOn(c -> c.getName().equals("Homer Simpson"))
          .hasSize(10)
          .isEmpty();
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(2);
    then(errorsCollected.get(0)).hasMessageStartingWith("%nExpected size: 10 but was: 1 in:%n[CartoonCharacter [name=Homer Simpson]]".formatted());
    then(errorsCollected.get(1)).hasMessageStartingWith("%nExpecting empty but was: [CartoonCharacter [name=Homer Simpson]]".formatted());
  }

  @Test
  void should_work_with_comparable() {
    // GIVEN
    ComparableExample example1 = new ComparableExample(0);
    ComparableExample example2 = new ComparableExample(0);
    ComparableExample example3 = new ComparableExample(123);
    // WHEN
    softly.then(example1).isEqualByComparingTo(example2);
    softly.then(example1).isEqualByComparingTo(example3);
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(1);
    then(errorsCollected.get(0)).hasMessageContaining("123");
  }

  @Test
  void should_work_with_stream() {
    // WHEN
    softly.then(Stream.of("a", "b", "c")).contains("a", "foo");
    softly.then(IntStream.of(1, 2, 3)).contains(2, 4, 6);
    softly.then(LongStream.of(1, 2, 3)).contains(-1L, -2L, -3L);
    softly.then(DoubleStream.of(1, 2, 3)).contains(10.0, 20.0, 30.0);
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(4);
    then(errorsCollected.get(0)).hasMessageContaining("foo");
    then(errorsCollected.get(1)).hasMessageContaining("6");
    then(errorsCollected.get(2)).hasMessageContaining("-3");
    then(errorsCollected.get(3)).hasMessageContaining("30.0");
  }

  @Test
  void should_work_with_predicate() {
    // GIVEN
    Predicate<String> lowercasePredicate = s -> s.equals(s.toLowerCase());
    // WHEN
    softly.then(lowercasePredicate).accepts("a", "b", "c");
    softly.then(lowercasePredicate).accepts("a", "b", "C");
    // THEN
    then(softly.errorsCollected()).hasSize(1);
    then(softly.errorsCollected().get(0)).hasMessageContaining("C");
  }

  @Test
  void should_work_with_optional() {
    // GIVEN
    Optional<String> optional = Optional.of("Gandalf");
    // WHEN
    softly.then(optional).contains("Gandalf");
    // THEN
    softly.assertAll();
  }

  @Test
  void should_work_with_optional_chained_with_map() {
    // GIVEN
    Optional<String> optional = Optional.of("Gandalf");
    // WHEN
    softly.then(optional)
          .contains("Gandalf")
          .map(String::length)
          .contains(7);
    // THEN
    softly.assertAll();
  }

  @Test
  void should_collect_all_errors_when_using_map() {
    // GIVEN
    Optional<String> optional = Optional.of("Gandalf");
    // WHEN
    softly.then(optional)
          .contains("Sauron");
    softly.then(optional)
          .contains("Gandalf")
          .map(String::length)
          .contains(1);
    // THEN
    then(softly.errorsCollected()).hasSize(2);
  }

  @Test
  void should_collect_all_errors_when_using_flatMap() {
    // GIVEN
    Optional<String> optional = Optional.of("Gandalf");
    // WHEN
    softly.then(optional)
          .contains("Sauron");
    softly.then(optional)
          .flatMap(s -> Optional.of(s.length()))
          .contains(1);
    // THEN
    then(softly.errorsCollected()).hasSize(2);
  }

  @Test
  void should_propagate_AssertionError_from_nested_calls() {
    // the nested proxied call to isNotEmpty() throw an Assertion error that must be propagated to the caller.
    softly.then(emptyList()).first();
    // the nested proxied call to isNotEmpty() throw an Assertion error that must be propagated to the caller.
    softly.then(emptyList()).first(as(STRING));
    // the nested proxied call to isNotEmpty() throw an Assertion error that must be propagated to the caller.
    softly.then(emptyList()).last();
    // the nested proxied call to isNotEmpty() throw an Assertion error that must be propagated to the caller.
    softly.then(emptyList()).last(as(STRING));
    // the nested proxied call to isNotEmpty() throw an Assertion error that must be propagated to the caller.
    softly.then(emptyList()).element(1);
    // the nested proxied call to isNotEmpty() throw an Assertion error that must be propagated to the caller.
    softly.then(emptyList()).element(1, as(STRING));
    // the nested proxied call to isNotEmpty() throw an Assertion error that must be propagated to the caller.
    softly.then(emptyList()).elements(0, 1, 2);
    // the nested proxied call to checkIndexValidity throw an Assertion error that must be propagated to the caller.
    softly.then(list("a", "b")).elements(0, 5);
    // the nested proxied call to assertHasSize() throw an Assertion error that must be propagated to the caller.
    softly.then(emptyList()).singleElement();
    // the nested proxied call to assertHasSize() throw an Assertion error that must be propagated to the caller.
    softly.then(emptyList()).singleElement(as(STRING));
    // nested proxied call to throwAssertionError when checking that is optional is present
    softly.then(Optional.empty()).contains("Foo");
    // nested proxied call to isNotNull
    softly.then((Predicate<String>) null).accepts("a", "b", "c");
    // nested proxied call to isCompleted
    softly.then(new CompletableFuture<String>()).isCompletedWithValue("done");
    // it must be caught by softly.assertAll()
    assertThat(softly.errorsCollected()).hasSize(13);
  }

  // bug #447

  public static class TolkienHero {
    String name;
    int age;
  }

  @Test
  void check_477_bugfix() {
    // GIVEN
    TolkienHero frodo = new TolkienHero();
    TolkienHero samnullGamgee = null;
    TolkienSoftAssertions softly = new TolkienSoftAssertions();
    // WHEN
    softly.then(frodo).hasAge(10); // Expect assertionError - age will be 0 due to not being initialized.
    softly.then(samnullGamgee).hasAge(11); // Expect assertionError - argument is null.
    // THEN
    then(softly.errorsCollected()).hasSize(2);
  }

  public static class TolkienHeroesAssert extends AbstractAssert<TolkienHeroesAssert, TolkienHero> {

    public TolkienHeroesAssert(TolkienHero actual) {
      super(actual, TolkienHeroesAssert.class);
    }

    public static TolkienHeroesAssert assertThat(TolkienHero actual) {
      return new TolkienHeroesAssert(actual);
    }

    // 4 - a specific assertion !
    public TolkienHeroesAssert hasName(String name) {
      return executeAssertion(() -> {
        // check that actual TolkienCharacter we want to make assertions on is not null.
        isNotNull();

        // check condition
        if (!Objects.equals(actual.name, name)) {
          failWithMessage("Expected character's name to be <%s> but was <%s>", name, actual.name);
        }
      });
    }

    // 4 - another specific assertion !
    public TolkienHeroesAssert hasAge(int age) {
      return executeAssertion(() -> {
        // check that actual TolkienCharacter we want to make assertions on is not null.
        isNotNull();

        // check condition
        if (actual.age != age) {
          failWithMessage("Expected character's age to be <%s> but was <%s>", age, actual.age);
        }
      });
    }
  }

  public static class TolkienSoftAssertions extends SoftAssertions {

    public TolkienHeroesAssert then(TolkienHero actual) {
      return soft(new TolkienHeroesAssert(actual));
    }

    @Override
    public void onAssertionErrorCollected(AssertionError assertionError) {
      System.out.println(assertionError);
    }
  }

  @Test
  void should_return_failure_after_fail_without_message() {
    // WHEN
    softly.fail();
    // THEN
    then(softly.errorsCollected()).singleElement(as(THROWABLE))
                                  .message().isEmpty();
  }

  @Test
  void should_return_failure_after_fail() {
    // GIVEN
    String failureMessage = "Should not reach here";
    // WHEN
    softly.fail(failureMessage);
    // THEN
    then(softly.errorsCollected()).singleElement(as(THROWABLE))
                                  .hasMessageStartingWith(failureMessage);
  }

  @Test
  void should_return_failure_after_fail_with_parameters() {
    // GIVEN
    String failureMessage = "Should not reach %s or %s";
    // WHEN
    softly.fail(failureMessage, "here", "here");
    // THEN
    then(softly.errorsCollected()).singleElement(as(THROWABLE))
                                  .hasMessageStartingWith("Should not reach here or here");
  }

  @Test
  void should_return_failure_after_fail_with_cause() {
    // GIVEN
    IllegalStateException realCause = new IllegalStateException();
    // WHEN
    softly.fail(realCause);
    // THEN
    then(softly.errorsCollected()).singleElement(as(THROWABLE))
                                  .hasMessage("")
                                  .cause().isEqualTo(realCause);
  }

  @Test
  void should_return_failure_after_fail_with_message_and_cause() {
    // GIVEN
    String failureMessage = "Should not reach here";
    IllegalStateException realCause = new IllegalStateException();
    // WHEN
    softly.fail(failureMessage, realCause);
    // THEN
    then(softly.errorsCollected()).singleElement(as(THROWABLE))
                                  .hasMessageStartingWith(failureMessage)
                                  .cause().isEqualTo(realCause);
  }

  @Test
  void should_return_failure_after_shouldHaveThrown() {
    // WHEN
    softly.shouldHaveThrown(IllegalArgumentException.class);
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(1);
    then(errorsCollected.get(0)).hasMessageStartingWith("IllegalArgumentException should have been thrown");
  }

  @Test
  void should_assert_using_assertSoftly() {
    assertThatThrownBy(() -> assertSoftly(assertions -> {
      assertions.assertThat(true).isFalse();
      assertions.assertThat(42).isEqualTo("meaning of life");
      assertions.assertThat("red").isEqualTo("blue");
    })).as("it should call assertAll() and fail with multiple validation errors")
       .hasMessageContaining("meaning of life")
       .hasMessageContaining("blue");
  }

  @Test
  void should_work_with_atomic() {
    // WHEN
    // simple atomic value
    softly.then(new AtomicBoolean(true)).isTrue().isFalse();
    softly.then(new AtomicInteger(1)).hasValueGreaterThan(0).hasNegativeValue();
    softly.then(new AtomicLong(1L)).hasValueGreaterThan(0L).hasNegativeValue();
    softly.then(new AtomicReference<>("abc")).hasValue("abc").hasValue("def");
    // atomic array value
    softly.then(new AtomicIntegerArray(new int[] { 1, 2, 3 })).containsExactly(1, 2, 3).isEmpty();
    softly.then(new AtomicLongArray(new long[] { 1L, 2L, 3L })).containsExactly(1L, 2L, 3L).contains(0);
    softly.then(new AtomicReferenceArray<>(array("a", "b", "c"))).containsExactly("a", "b", "c").contains("123");
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(7);
    then(errorsCollected.get(0)).hasMessageContaining("false");
    then(errorsCollected.get(1)).hasMessageContaining("0");
    then(errorsCollected.get(2)).hasMessageContaining("0L");
    then(errorsCollected.get(3)).hasMessageContaining("def");
    then(errorsCollected.get(4)).hasMessageContaining("empty");
    then(errorsCollected.get(5)).hasMessageContaining("0");
    then(errorsCollected.get(6)).hasMessageContaining("123");
  }

  @Test
  void should_fix_bug_1146() {
    // GIVEN
    Map<String, String> numbers = mapOf(entry("one", "1"),
                                        entry("two", "2"),
                                        entry("three", "3"));
    // THEN
    try (final AutoCloseableBDDSoftAssertions softly = new AutoCloseableBDDSoftAssertions()) {
      softly.then(numbers)
            .extractingByKeys("one", "two")
            .containsExactly("1", "2");
      softly.then(numbers)
            .extractingByKey("one")
            .isEqualTo("1");
    }
  }

  @Test
  void iterable_soft_assertions_should_work_with_navigation_methods() {
    // GIVEN
    Iterable<Name> names = list(name("John", "Doe"), name("Jane", "Doe"));
    // WHEN
    softly.then(names)
          .size()
          .isGreaterThan(10);
    softly.then(names)
          .size()
          .isGreaterThan(22)
          .returnToIterable()
          .isEmpty();
    softly.then(names)
          .first()
          .as("first element")
          .isNull();
    softly.then(names)
          .element(0)
          .as("element(0)")
          .isNull();
    softly.then(names)
          .last()
          .as("last element")
          .isNull();
    softly.then(names)
          .as("elements(0, 1)")
          .overridingErrorMessage("error message")
          .elements(0, 1)
          .isNull();
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(7);
    then(errorsCollected.get(0)).hasMessageContaining("10");
    then(errorsCollected.get(1)).hasMessageContaining("22");
    then(errorsCollected.get(2)).hasMessageContaining("empty");
    then(errorsCollected.get(3)).hasMessageContaining("first element");
    then(errorsCollected.get(4)).hasMessageContaining("element(0)");
    then(errorsCollected.get(5)).hasMessageContaining("last element");
    then(errorsCollected.get(6)).hasMessage("[elements(0, 1)] error message");
  }

  @Test
  void list_soft_assertions_should_work_with_navigation_methods() {
    // GIVEN
    List<Name> names = list(name("John", "Doe"), name("Jane", "Doe"));
    // WHEN
    softly.then(names)
          .size()
          .isGreaterThan(10);
    softly.then(names)
          .size()
          .isGreaterThan(22)
          .returnToIterable()
          .isEmpty();
    softly.then(names)
          .first()
          .as("first element")
          .isNull();
    softly.then(names)
          .element(0)
          .as("element(0)")
          .isNull();
    softly.then(names)
          .last()
          .as("last element")
          .isNull();
    softly.then(names)
          .as("elements(0, 1)")
          .overridingErrorMessage("error message")
          .elements(0, 1)
          .isNull();
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(7);
    then(errorsCollected.get(0)).hasMessageContaining("10");
    then(errorsCollected.get(1)).hasMessageContaining("22");
    then(errorsCollected.get(2)).hasMessageContaining("empty");
    then(errorsCollected.get(3)).hasMessageContaining("first element");
    then(errorsCollected.get(4)).hasMessageContaining("element(0)");
    then(errorsCollected.get(5)).hasMessageContaining("last element");
    then(errorsCollected.get(5)).hasMessageContaining("last element");
  }

  @Test
  void iterable_soft_assertions_should_work_with_singleElement_navigation() {
    // GIVEN
    Iterable<Name> names = list(name("Jane", "Doe"));
    // WHEN
    softly.then(names)
          .as("single element")
          .singleElement()
          .isNotNull();
    softly.then(names)
          .singleElement()
          .as("single element")
          .isNull();
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).singleElement(as(THROWABLE))
                         .hasMessageContaining("single element");
  }

  @Test
  void array_soft_assertions_should_work_with_singleElement_navigation() {
    // GIVEN
    Name[] names = array(name("Jane", "Doe"));
    // WHEN
    softly.then(names)
          .as("single element")
          .singleElement()
          .isNotNull();
    softly.then(names)
          .as("single element")
          .overridingErrorMessage("error message")
          .singleElement()
          .isNull();
    softly.then(names)
          .as("single element as Name")
          .overridingErrorMessage("error message")
          .singleElement(as(type(Name.class)))
          .isNull();
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(2);
    then(errorsCollected.get(0)).hasMessage("[single element check single element] error message");
    then(errorsCollected.get(1)).hasMessage("[single element as Name check single element] error message");
  }

  @Test
  void list_soft_assertions_should_work_with_singleElement_navigation() {
    // GIVEN
    List<Name> names = list(name("Jane", "Doe"));
    // WHEN
    softly.then(names)
          .as("single element")
          .singleElement()
          .isNotNull();
    softly.then(names)
          .singleElement()
          .as("single element")
          .isNull();
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).singleElement(as(THROWABLE))
                         .hasMessageContaining("single element");
  }

  // the test would fail if any method was not proxyable as the assertion error would not be softly caught
  @Test
  void iterable_soft_assertions_should_report_errors_on_final_methods_and_methods_that_switch_the_object_under_test() {
    // GIVEN
    Iterable<Name> names = list(name("John", "Doe"), name("Jane", "Doe"));
    Iterable<CartoonCharacter> characters = list(homer, fred);
    softly.then(names)
          .extracting(throwingFirstNameExtractor)
          .contains("gandalf")
          .contains("frodo");
    softly.then(names)
          .extracting("last")
          .containsExactly("foo", "bar");
    softly.then(characters)
          .flatExtracting(childrenExtractor)
          .as("using flatExtracting on Iterable")
          .hasSize(1)
          .containsAnyOf(homer, fred);
    softly.then(characters)
          .flatExtracting(ThrowingFunction.of(CartoonCharacter::getChildrenWithException))
          .as("using flatExtracting on Iterable with exception")
          .containsExactlyInAnyOrder(homer, fred);
    softly.then(characters)
          .containsOnly(bart);
    softly.then(characters)
          .containsOnlyOnce(maggie, bart);
    softly.then(characters)
          .containsSequence(homer, bart);
    softly.then(characters)
          .containsSubsequence(homer, maggie);
    softly.then(characters)
          .doesNotContain(homer, maggie);
    softly.then(characters)
          .doesNotContainSequence(fred);
    softly.then(characters)
          .doesNotContainSubsequence(homer, fred);
    softly.then(characters)
          .isSubsetOf(homer, bart);
    softly.then(characters)
          .startsWith(fred);
    softly.then(characters)
          .endsWith(bart);
    softly.then(names)
          .extracting(firstNameFunction, lastNameFunction)
          .contains(tuple("John", "Doe"))
          .contains(tuple("Frodo", "Baggins"));
    softly.then(names)
          .extracting("first", "last")
          .contains(tuple("John", "Doe"))
          .contains(tuple("Bilbo", "Baggins"));
    softly.then(names)
          .extracting(firstNameFunction)
          .contains("John")
          .contains("sam");
    softly.then(names)
          .extracting("first", String.class)
          .contains("John")
          .contains("Aragorn");
    softly.then(names)
          .filteredOn(name -> name.first.startsWith("Jo"))
          .hasSize(123);
    softly.then(names)
          .filteredOn(name -> name.first.startsWith("Jo"))
          .extracting(firstNameFunction)
          .contains("Sauron");
    softly.then(names)
          .flatExtracting(firstNameFunction, lastNameFunction)
          .as("flatExtracting with multiple Extractors")
          .contains("John", "Jane", "Doe")
          .contains("Sauron");
    softly.then(names)
          .flatExtracting(throwingFirstNameExtractor, throwingLastNameExtractor)
          .as("flatExtracting with multiple ThrowingFunctions")
          .contains("John", "Jane", "Doe")
          .contains("Sauron");
    softly.then(names)
          .extractingResultOf("getFirst")
          .contains("John", "Jane")
          .contains("Sam", "Aragorn");
    softly.then(names)
          .extractingResultOf("getFirst", String.class)
          .contains("John", "Jane")
          .contains("Messi", "Ronaldo");
    softly.then(names)
          .filteredOn(new Condition<>(name -> name.first.startsWith("Jo"), "startsWith Jo"))
          .as("filteredOn with condition")
          .hasSize(5);
    softly.then(names)
          .filteredOn("first", in("John", "Frodo"))
          .as("filteredOn firstName in {John, Frodo}")
          .isEmpty();
    softly.then(names)
          .filteredOn("first", "John")
          .as("filteredOn firstName = John")
          .isEmpty();
    softly.then(names)
          .filteredOnNull("first")
          .as("filteredOn firstName = null")
          .isNotEmpty();
    softly.then(names)
          .flatExtracting("first", "last")
          .as("using flatExtracting(String... fieldOrPropertyNames)")
          .contains("John", "Jane", "Doe")
          .contains("Sauron");
    softly.then(characters)
          .flatExtracting("children")
          .as("using flatExtracting(String fieldOrPropertyName)")
          .contains(bart, maggie)
          .contains("Sauron");
    softly.then(names)
          .filteredOnAssertions(name -> assertThat(name.first).startsWith("Jo"))
          .as("filteredOn with consumer")
          .hasSize(5);
    softly.then(characters)
          .flatMap(childrenExtractor)
          .as("using flatMap on Iterable")
          .containsAnyOf(homer, fred);
    softly.then(characters)
          .flatMap(ThrowingFunction.of(CartoonCharacter::getChildrenWithException))
          .as("using flatMap on Iterable with exception")
          .containsExactlyInAnyOrder(homer, fred);
    softly.then(names)
          .flatMap(firstNameFunction, lastNameFunction)
          .as("flatMap with multiple Extractors")
          .contains("John", "Jane", "Doe")
          .contains("Sauron");
    softly.then(names)
          .flatMap(throwingFirstNameExtractor, throwingLastNameExtractor)
          .as("flatMap with multiple ThrowingFunctions")
          .contains("John", "Jane", "Doe")
          .contains("Sauron");
    softly.then(names)
          .map(throwingFirstNameExtractor)
          .as("map with ThrowingFunction")
          .contains("frodo");
    softly.then(names)
          .map(firstNameFunction)
          .as("map with function")
          .contains("sam");
    softly.then(names)
          .map(firstNameFunction, lastNameFunction)
          .as("map with multiple functions")
          .contains(tuple("John", "Doe"))
          .contains(tuple("Frodo", "Baggins"));
    softly.then(names)
          .as("satisfiesExactly")
          .satisfiesExactly(name -> assertThat(name).isNull(),
                            name -> assertThat(name).isNotNull());
    softly.then(names)
          .as("satisfiesExactlyInAnyOrder")
          .satisfiesExactlyInAnyOrder(name -> assertThat(name).isNull(),
                                      name -> assertThat(name).isNotNull());
    softly.then(names)
          .as("satisfiesOnlyOnce")
          .satisfiesOnlyOnce(name -> assertThat(name).isNull());
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(43);
    then(errorsCollected.get(0)).hasMessageContaining("gandalf");
    then(errorsCollected.get(1)).hasMessageContaining("frodo");
    then(errorsCollected.get(2)).hasMessageContaining("foo")
                                .hasMessageContaining("bar");
    then(errorsCollected.get(3)).hasMessageContaining("size");
    then(errorsCollected.get(4)).hasMessageContaining(fred.toString());
    then(errorsCollected.get(5)).hasMessageContaining(homer.toString());
    then(errorsCollected.get(6)).hasMessageContaining(bart.toString());
    then(errorsCollected.get(7)).hasMessageContaining(maggie.toString());
    then(errorsCollected.get(8)).hasMessageContaining(bart.toString());
    then(errorsCollected.get(9)).hasMessageContaining(maggie.toString());
    then(errorsCollected.get(10)).hasMessageContaining(homer.toString());
    then(errorsCollected.get(11)).hasMessageContaining(fred.toString());
    then(errorsCollected.get(12)).hasMessageContaining(homer.toString());
    then(errorsCollected.get(13)).hasMessageContaining(bart.toString());
    then(errorsCollected.get(14)).hasMessageContaining(fred.toString());
    then(errorsCollected.get(15)).hasMessageContaining(bart.toString());
    then(errorsCollected.get(16)).hasMessageContaining("Baggins");
    then(errorsCollected.get(17)).hasMessageContaining("Bilbo");
    then(errorsCollected.get(18)).hasMessageContaining("sam");
    then(errorsCollected.get(19)).hasMessageContaining("Aragorn");
    then(errorsCollected.get(20)).hasMessageContaining("123");
    then(errorsCollected.get(21)).hasMessageContaining("Sauron");
    then(errorsCollected.get(22)).hasMessageContaining("flatExtracting with multiple Extractors");
    then(errorsCollected.get(23)).hasMessageContaining("flatExtracting with multiple ThrowingFunctions");
    then(errorsCollected.get(24)).hasMessageContaining("Sam");
    then(errorsCollected.get(25)).hasMessageContaining("Ronaldo");
    then(errorsCollected.get(26)).hasMessageContaining("filteredOn with condition");
    then(errorsCollected.get(27)).hasMessageContaining("filteredOn firstName in {John, Frodo}");
    then(errorsCollected.get(28)).hasMessageContaining("filteredOn firstName = John");
    then(errorsCollected.get(29)).hasMessageContaining("filteredOn firstName = null");
    then(errorsCollected.get(30)).hasMessageContaining("using flatExtracting(String... fieldOrPropertyNames)");
    then(errorsCollected.get(31)).hasMessageContaining("using flatExtracting(String fieldOrPropertyName)");
    then(errorsCollected.get(32)).hasMessageContaining("filteredOn with consumer");
    then(errorsCollected.get(33)).hasMessageContaining("using flatMap on Iterable");
    then(errorsCollected.get(34)).hasMessageContaining("using flatMap on Iterable with exception");
    then(errorsCollected.get(35)).hasMessageContaining("flatMap with multiple Extractors");
    then(errorsCollected.get(36)).hasMessageContaining("flatMap with multiple ThrowingFunctions");
    then(errorsCollected.get(37)).hasMessageContaining("map with ThrowingFunction");
    then(errorsCollected.get(38)).hasMessageContaining("map with function");
    then(errorsCollected.get(39)).hasMessageContaining("map with multiple functions");
    then(errorsCollected.get(40)).hasMessageContaining("satisfiesExactly");
    then(errorsCollected.get(41)).hasMessageContaining("satisfiesExactlyInAnyOrder");
    then(errorsCollected.get(42)).hasMessageContaining("satisfiesOnlyOnce");
  }

  // the test would fail if any method was not proxyable as the assertion error would not be softly caught
  @Test
  void list_soft_assertions_should_report_errors_on_final_methods_and_methods_that_switch_the_object_under_test() {
    // GIVEN
    List<Name> names = list(name("John", "Doe"), name("Jane", "Doe"));
    List<CartoonCharacter> characters = list(homer, fred);
    // WHEN
    softly.then(names)
          .extracting(Name::getFirst)
          .contains("gandalf")
          .contains("frodo");
    softly.then(names)
          .extracting("last")
          .containsExactly("foo", "bar");
    softly.then(characters)
          .flatExtracting(CartoonCharacter::getChildren)
          .as("using flatExtracting on Iterable")
          .hasSize(1)
          .containsAnyOf(homer, fred);
    softly.then(characters)
          .flatExtracting(ThrowingFunction.of(CartoonCharacter::getChildrenWithException))
          .as("using flatExtracting on Iterable with exception")
          .containsExactlyInAnyOrder(homer, fred);
    softly.then(characters)
          .containsOnly(bart);
    softly.then(characters)
          .containsOnlyOnce(maggie, bart);
    softly.then(characters)
          .containsSequence(homer, bart);
    softly.then(characters)
          .containsSubsequence(homer, maggie);
    softly.then(characters)
          .doesNotContain(homer, maggie);
    softly.then(characters)
          .doesNotContainSequence(fred);
    softly.then(characters)
          .doesNotContainSubsequence(homer, fred);
    softly.then(characters)
          .isSubsetOf(homer, bart);
    softly.then(characters)
          .startsWith(fred);
    softly.then(characters)
          .endsWith(bart);
    softly.then(names)
          .extracting(Name::getFirst, Name::getLast)
          .contains(tuple("John", "Doe"))
          .contains(tuple("Frodo", "Baggins"));
    softly.then(names)
          .extracting("first", "last")
          .contains(tuple("John", "Doe"))
          .contains(tuple("Bilbo", "Baggins"));
    softly.then(names)
          .extracting(firstNameFunction)
          .contains("John")
          .contains("sam");
    softly.then(names)
          .extracting("first", String.class)
          .contains("John")
          .contains("Aragorn");
    softly.then(names)
          .filteredOn(name -> name.first.startsWith("Jo"))
          .hasSize(123);
    softly.then(names)
          .filteredOn(name -> name.first.startsWith("Jo"))
          .extracting(firstNameFunction)
          .contains("Sauron");
    softly.then(names)
          .flatExtracting(firstNameFunction, lastNameFunction)
          .as("flatExtracting with multiple Extractors")
          .contains("John", "Jane", "Doe")
          .contains("Sauron");
    softly.then(names)
          .flatExtracting(throwingFirstNameExtractor, throwingLastNameExtractor)
          .as("flatExtracting with multiple ThrowingFunctions")
          .contains("John", "Jane", "Doe")
          .contains("Sauron");
    softly.then(names)
          .extractingResultOf("getFirst")
          .contains("John", "Jane")
          .contains("Sam", "Aragorn");
    softly.then(names)
          .extractingResultOf("getFirst", String.class)
          .contains("John", "Jane")
          .contains("Messi", "Ronaldo");
    softly.then(names)
          .filteredOn(new Condition<>(name -> name.first.startsWith("Jo"), "startsWith Jo"))
          .as("filteredOn with condition")
          .hasSize(5);
    softly.then(names)
          .filteredOn("first", in("John", "Frodo"))
          .as("filteredOn firstName in {John, Frodo}")
          .isEmpty();
    softly.then(names)
          .filteredOn("first", "John")
          .as("filteredOn firstName = John")
          .isEmpty();
    softly.then(names)
          .filteredOnNull("first")
          .as("filteredOn firstName = null")
          .isNotEmpty();
    softly.then(names)
          .flatExtracting("first", "last")
          .as("using flatExtracting(String... fieldOrPropertyNames)")
          .contains("John", "Jane", "Doe")
          .contains("Sauron");
    softly.then(characters)
          .flatExtracting("children")
          .as("using flatExtracting(String fieldOrPropertyName)")
          .contains(bart, maggie)
          .contains("Sauron");
    softly.then(names)
          .filteredOnAssertions(name -> assertThat(name.first).startsWith("Jo"))
          .as("filteredOn with consumer")
          .hasSize(5);
    softly.then(names)
          .flatMap(firstNameFunction, lastNameFunction)
          .as("flatMap with multiple Extractors")
          .contains("John", "Jane", "Doe")
          .contains("Sauron");
    softly.then(names)
          .flatMap(throwingFirstNameExtractor, throwingLastNameExtractor)
          .as("flatMap with multiple ThrowingFunctions")
          .contains("John", "Jane", "Doe")
          .contains("Sauron");
    softly.then(characters)
          .flatMap(CartoonCharacter::getChildren)
          .as("using flatMap on Iterable")
          .containsAnyOf(homer, fred);
    softly.then(characters)
          .flatMap(ThrowingFunction.of(CartoonCharacter::getChildrenWithException))
          .as("using flatMap on Iterable with exception")
          .containsExactlyInAnyOrder(homer, fred);
    softly.then(names)
          .map(throwingFirstNameExtractor)
          .as("using map with ThrowingFunction")
          .contains("frodo");
    softly.then(names)
          .map(firstNameFunction)
          .as("map with function")
          .contains("sam");
    softly.then(names)
          .map(firstNameFunction, lastNameFunction)
          .as("map with multiple functions")
          .contains(tuple("John", "Doe"))
          .contains(tuple("Frodo", "Baggins"));
    softly.then(names)
          .as("satisfiesExactly")
          .satisfiesExactly(name -> assertThat(name).isNull(),
                            name -> assertThat(name).isNotNull());
    softly.then(names)
          .as("satisfiesExactlyInAnyOrder")
          .satisfiesExactlyInAnyOrder(name -> assertThat(name).isNull(),
                                      name -> assertThat(name).isNotNull());
    softly.then(names)
          .as("satisfiesOnlyOnce")
          .satisfiesOnlyOnce(name -> assertThat(name).isNull());
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(43);
    then(errorsCollected.get(0)).hasMessageContaining("gandalf");
    then(errorsCollected.get(1)).hasMessageContaining("frodo");
    then(errorsCollected.get(2)).hasMessageContaining("foo")
                                .hasMessageContaining("bar");
    then(errorsCollected.get(3)).hasMessageContaining("size");
    then(errorsCollected.get(4)).hasMessageContaining(fred.toString());
    then(errorsCollected.get(5)).hasMessageContaining(homer.toString());
    then(errorsCollected.get(6)).hasMessageContaining(bart.toString());
    then(errorsCollected.get(7)).hasMessageContaining(maggie.toString());
    then(errorsCollected.get(8)).hasMessageContaining(bart.toString());
    then(errorsCollected.get(9)).hasMessageContaining(maggie.toString());
    then(errorsCollected.get(10)).hasMessageContaining(homer.toString());
    then(errorsCollected.get(11)).hasMessageContaining(fred.toString());
    then(errorsCollected.get(12)).hasMessageContaining(homer.toString());
    then(errorsCollected.get(13)).hasMessageContaining(bart.toString());
    then(errorsCollected.get(14)).hasMessageContaining(fred.toString());
    then(errorsCollected.get(15)).hasMessageContaining(bart.toString());
    then(errorsCollected.get(16)).hasMessageContaining("Baggins");
    then(errorsCollected.get(17)).hasMessageContaining("Bilbo");
    then(errorsCollected.get(18)).hasMessageContaining("sam");
    then(errorsCollected.get(19)).hasMessageContaining("Aragorn");
    then(errorsCollected.get(20)).hasMessageContaining("123");
    then(errorsCollected.get(21)).hasMessageContaining("Sauron");
    then(errorsCollected.get(22)).hasMessageContaining("flatExtracting with multiple Extractors");
    then(errorsCollected.get(23)).hasMessageContaining("flatExtracting with multiple ThrowingFunctions");
    then(errorsCollected.get(24)).hasMessageContaining("Sam");
    then(errorsCollected.get(25)).hasMessageContaining("Ronaldo");
    then(errorsCollected.get(26)).hasMessageContaining("filteredOn with condition");
    then(errorsCollected.get(27)).hasMessageContaining("filteredOn firstName in {John, Frodo}");
    then(errorsCollected.get(28)).hasMessageContaining("filteredOn firstName = John");
    then(errorsCollected.get(29)).hasMessageContaining("filteredOn firstName = null");
    then(errorsCollected.get(30)).hasMessageContaining("using flatExtracting(String... fieldOrPropertyNames)");
    then(errorsCollected.get(31)).hasMessageContaining("using flatExtracting(String fieldOrPropertyName)");
    then(errorsCollected.get(32)).hasMessageContaining("filteredOn with consumer");
    then(errorsCollected.get(33)).hasMessageContaining("flatMap with multiple Extractors");
    then(errorsCollected.get(34)).hasMessageContaining("flatMap with multiple ThrowingFunctions");
    then(errorsCollected.get(35)).hasMessageContaining("using flatMap on Iterable");
    then(errorsCollected.get(36)).hasMessageContaining("using flatMap on Iterable with exception");
    then(errorsCollected.get(37)).hasMessageContaining("using map with ThrowingFunction");
    then(errorsCollected.get(38)).hasMessageContaining("map with function");
    then(errorsCollected.get(39)).hasMessageContaining("map with multiple functions");
    then(errorsCollected.get(40)).hasMessageContaining("satisfiesExactly");
    then(errorsCollected.get(41)).hasMessageContaining("satisfiesExactlyInAnyOrder");
    then(errorsCollected.get(42)).hasMessageContaining("satisfiesOnlyOnce");
  }

  // the test would fail if any method was not proxyable as the assertion error would not be softly caught
  @Test
  void object_array_soft_assertions_should_report_errors_on_final_methods_and_methods_that_switch_the_object_under_test() {
    // GIVEN
    Name[] names = array(name("John", "Doe"), name("Jane", "Doe"));
    CartoonCharacter[] characters = array(homer, fred);
    // WHEN
    softly.then(names)
          .extracting(Name::getFirst)
          .contains("gandalf")
          .contains("frodo");
    softly.then(names)
          .extracting("last")
          .containsExactly("foo", "bar");
    softly.then(characters)
          .flatExtracting(CartoonCharacter::getChildren)
          .as("using flatExtracting on Iterable")
          .hasSize(1)
          .containsAnyOf(homer, fred);
    softly.then(characters)
          .flatExtracting(ThrowingFunction.of(CartoonCharacter::getChildrenWithException))
          .as("using flatExtracting on Iterable with exception")
          .containsExactlyInAnyOrder(homer, fred);
    softly.then(characters)
          .containsOnly(bart);
    softly.then(characters)
          .containsOnlyOnce(maggie, bart);
    softly.then(characters)
          .containsSequence(homer, bart);
    softly.then(characters)
          .containsSubsequence(homer, maggie);
    softly.then(characters)
          .doesNotContain(homer, maggie);
    softly.then(characters)
          .doesNotContainSequence(fred);
    softly.then(characters)
          .doesNotContainSubsequence(homer, fred);
    softly.then(characters)
          .isSubsetOf(homer, bart);
    softly.then(characters)
          .startsWith(fred);
    softly.then(characters)
          .endsWith(bart);
    softly.then(names)
          .extracting(Name::getFirst, Name::getLast)
          .contains(tuple("John", "Doe"))
          .contains(tuple("Frodo", "Baggins"));
    softly.then(names)
          .extracting("first", "last")
          .contains(tuple("John", "Doe"))
          .contains(tuple("Bilbo", "Baggins"));
    softly.then(names)
          .extracting(firstNameFunction)
          .contains("John")
          .contains("sam");
    softly.then(names)
          .extracting("first", String.class)
          .contains("John")
          .contains("Aragorn");
    softly.then(names)
          .filteredOn(name -> name.first.startsWith("Jo"))
          .hasSize(123);
    softly.then(names)
          .filteredOn(name -> name.first.startsWith("Jo"))
          .extracting(firstNameFunction)
          .contains("Sauron");
    softly.then(names)
          .extractingResultOf("getFirst")
          .contains("John", "Jane")
          .contains("Sam", "Aragorn");
    softly.then(names)
          .extractingResultOf("getFirst", String.class)
          .contains("John", "Jane")
          .contains("Messi", "Ronaldo");
    softly.then(names)
          .filteredOn(new Condition<>(name -> name.first.startsWith("Jo"), "startsWith Jo"))
          .as("filteredOn with condition")
          .hasSize(5);
    softly.then(names)
          .filteredOn("first", in("John", "Frodo"))
          .as("filteredOn firstName in {John, Frodo}")
          .isEmpty();
    softly.then(names)
          .filteredOn("first", "John")
          .as("filteredOn firstName = John")
          .isEmpty();
    softly.then(names)
          .filteredOnNull("first")
          .as("filteredOn firstName = null")
          .isNotEmpty();
    softly.then(characters)
          .flatExtracting("children")
          .as("using flatExtracting(String fieldOrPropertyName)")
          .contains(bart, maggie)
          .contains("Sauron");
    softly.then(names)
          .filteredOnAssertions(name -> assertThat(name.first).startsWith("Jo"))
          .as("filteredOn with consumer")
          .hasSize(5);
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(30);
    then(errorsCollected.get(0)).hasMessageContaining("gandalf");
    then(errorsCollected.get(1)).hasMessageContaining("frodo");
    then(errorsCollected.get(2)).hasMessageContaining("foo")
                                .hasMessageContaining("bar");
    then(errorsCollected.get(3)).hasMessageContaining("size");
    then(errorsCollected.get(4)).hasMessageContaining(fred.toString());
    then(errorsCollected.get(5)).hasMessageContaining(homer.toString());
    then(errorsCollected.get(6)).hasMessageContaining(bart.toString());
    then(errorsCollected.get(7)).hasMessageContaining(maggie.toString());
    then(errorsCollected.get(8)).hasMessageContaining(bart.toString());
    then(errorsCollected.get(9)).hasMessageContaining(maggie.toString());
    then(errorsCollected.get(10)).hasMessageContaining(homer.toString());
    then(errorsCollected.get(11)).hasMessageContaining(fred.toString());
    then(errorsCollected.get(12)).hasMessageContaining(homer.toString());
    then(errorsCollected.get(13)).hasMessageContaining(bart.toString());
    then(errorsCollected.get(14)).hasMessageContaining(fred.toString());
    then(errorsCollected.get(15)).hasMessageContaining(bart.toString());
    then(errorsCollected.get(16)).hasMessageContaining("Baggins");
    then(errorsCollected.get(17)).hasMessageContaining("Bilbo");
    then(errorsCollected.get(18)).hasMessageContaining("sam");
    then(errorsCollected.get(19)).hasMessageContaining("Aragorn");
    then(errorsCollected.get(20)).hasMessageContaining("123");
    then(errorsCollected.get(21)).hasMessageContaining("Sauron");
    then(errorsCollected.get(22)).hasMessageContaining("Sam");
    then(errorsCollected.get(23)).hasMessageContaining("Ronaldo");
    then(errorsCollected.get(24)).hasMessageContaining("filteredOn with condition");
    then(errorsCollected.get(25)).hasMessageContaining("filteredOn firstName in {John, Frodo}");
    then(errorsCollected.get(26)).hasMessageContaining("filteredOn firstName = John");
    then(errorsCollected.get(27)).hasMessageContaining("filteredOn firstName = null");
    then(errorsCollected.get(28)).hasMessageContaining("using flatExtracting(String fieldOrPropertyName)");
    then(errorsCollected.get(29)).hasMessageContaining("filteredOn with consumer");
  }

  // the test would fail if any method was not proxyable as the assertion error would not be softly caught
  @Test
  void class_soft_assertions_should_report_errors_on_final_methods() {
    // GIVEN
    Class<AnnotatedClass> actual = AnnotatedClass.class;
    // WHEN
    softly.then(actual)
          .hasAnnotations(MyAnnotation.class, AnotherAnnotation.class)
          .hasAnnotations(SafeVarargs.class);
    // THEN
    then(softly.errorsCollected()).singleElement(as(THROWABLE)).hasMessageContaining("SafeVarargs");
  }

  // the test would fail if any method was not proxyable as the assertion error would not be softly caught
  @SuppressWarnings("deprecation")
  @Test
  void object_soft_assertions_should_report_errors_on_final_methods_and_methods_that_switch_the_object_under_test() {
    // GIVEN
    Name name = name("John", "Doe");
    Object alphabet = "abcdefghijklmnopqrstuvwxyz";
    Object vowels = list("a", "e", "i", "o", "u");
    // WHEN
    softly.then(name)
          .extracting("first", "last")
          .contains("John")
          .contains("gandalf");
    softly.then(name)
          .extracting(Name::getFirst, Name::getLast)
          .contains("John")
          .contains("frodo");
    softly.then(alphabet)
          .asString()
          .startsWith("abc")
          .startsWith("123");
    softly.then(name)
          .as("extracting(Name::getFirst)")
          .overridingErrorMessage("error message")
          .extracting(Name::getFirst)
          .isEqualTo("Jack");
    softly.then(name)
          .as("extracting(first)")
          .overridingErrorMessage("error message")
          .extracting("first")
          .isEqualTo("Jack");
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(5);
    then(errorsCollected.get(0)).hasMessageContaining("gandalf");
    then(errorsCollected.get(1)).hasMessageContaining("frodo");
    then(errorsCollected.get(2)).hasMessageContaining("123");
    then(errorsCollected.get(3)).hasMessage("[extracting(Name::getFirst)] error message");
    then(errorsCollected.get(4)).hasMessage("[extracting(first)] error message");
  }

  // the test would fail if any method was not proxyable as the assertion error would not be softly caught
  @Test
  void map_soft_assertions_should_report_errors_on_final_methods_and_methods_that_switch_the_object_under_test() {
    // GIVEN
    Map<String, String> map = mapOf(entry("a", "1"), entry("b", "2"), entry("c", "3"));
    // WHEN
    softly.then(map).contains(entry("abc", "ABC"), entry("def", "DEF")).isEmpty();
    softly.then(map).containsAnyOf(entry("gh", "GH"), entry("ij", "IJ"));
    softly.then(map).containsExactly(entry("kl", "KL"), entry("mn", "MN"));
    softly.then(map).containsKeys("K1", "K2");
    softly.then(map).containsOnly(entry("op", "OP"), entry("qr", "QR"));
    softly.then(map).containsOnlyKeys("K3", "K4");
    softly.then(map).containsValues("V1", "V2");
    softly.then(map).doesNotContain(entry("a", "1"), entry("abc", "ABC"));
    softly.then(map).doesNotContainKeys("a", "b");
    softly.then(map).extractingByKeys("a", "b").contains("456");
    softly.then(iterableMap)
          .flatExtracting("name", "job", "city", "rank")
          .contains("Unexpected", "Builder", "Dover", "Boston", "Paris", 1, 2, 3);
    softly.then(map)
          .as("size()")
          .overridingErrorMessage("error message")
          .size()
          .isGreaterThan(1000);
    softly.then(map).containsExactlyEntriesOf(mapOf(entry("kl", "KL"), entry("mn", "MN")));
    softly.then(map).containsExactlyInAnyOrderEntriesOf(mapOf(entry("a", "1"), entry("b", "2")));
    softly.then(map)
          .as("extracting(\"a\")")
          .overridingErrorMessage("error message")
          .extractingByKey("a")
          .isEqualTo("456");
    // THEN
    List<Throwable> errors = softly.errorsCollected();
    then(errors).hasSize(16);
    then(errors.get(0)).hasMessageContaining("\"abc\"=\"ABC\"");
    then(errors.get(1)).hasMessageContaining("empty");
    then(errors.get(2)).hasMessageContaining("gh")
                       .hasMessageContaining("IJ");
    then(errors.get(3)).hasMessageContaining("\"a\"=\"1\"");
    then(errors.get(4)).hasMessageContaining("K2");
    then(errors.get(5)).hasMessageContaining("OP");
    then(errors.get(6)).hasMessageContaining("K4");
    then(errors.get(7)).hasMessageContaining("V2");
    then(errors.get(8)).hasMessageContaining("ABC");
    then(errors.get(9)).hasMessageContaining("b");
    then(errors.get(10)).hasMessageContaining("456");
    then(errors.get(11)).hasMessageContaining("Unexpected");
    then(errors.get(12)).hasMessage("[size()] error message");
    then(errors.get(13)).hasMessageContaining("\"a\"=\"1\"");
    then(errors.get(14)).hasMessageContaining("to contain only");
    then(errors.get(15)).hasMessage("[extracting(\"a\")] error message");
  }

  @Test
  void map_soft_assertions_should_work_with_navigation_methods() {
    // GIVEN
    Map<String, String> map = mapOf(entry("a", "1"), entry("b", "2"), entry("c", "3"));
    // WHEN
    softly.then(map)
          .size()
          .isGreaterThan(10);
    softly.then(map)
          .size()
          .isGreaterThan(1)
          .returnToMap()
          .as("returnToMap")
          .isEmpty();
    softly.then(map)
          .size()
          .isGreaterThan(1)
          .returnToMap()
          .containsKey("nope")
          .size()
          .as("check size after navigating back")
          .isLessThan(2);
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(4);
    then(errorsCollected.get(0)).hasMessageContaining("10");
    then(errorsCollected.get(1)).hasMessageContaining("returnToMap");
    then(errorsCollected.get(2)).hasMessageContaining("nope");
    then(errorsCollected.get(3)).hasMessageContaining("check size after navigating back");
  }

  @Test
  void predicate_soft_assertions_should_report_errors_on_final_methods() {
    // GIVEN
    Predicate<MapEntry<String, String>> ballSportPredicate = sport -> sport.value.contains("ball");
    // WHEN
    softly.then(ballSportPredicate)
          .accepts(entry("sport", "boxing"), entry("sport", "marathon"))
          .rejects(entry("sport", "football"), entry("sport", "basketball"));
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(2);
    then(errorsCollected.get(0)).hasMessageContaining("boxing");
    then(errorsCollected.get(1)).hasMessageContaining("basketball");
  }

  @Test
  void soft_assertions_should_work_with_satisfiesAnyOf() {
    // GIVEN
    TolkienCharacter legolas = TolkienCharacter.of("Legolas", 1000, ELF);
    Consumer<TolkienCharacter> isHobbit = tolkienCharacter -> assertThat(tolkienCharacter.getRace()).isEqualTo(HOBBIT);
    Consumer<TolkienCharacter> isMan = tolkienCharacter -> assertThat(tolkienCharacter.getRace()).isEqualTo(MAN);
    // WHEN
    softly.then(legolas)
          .as("satisfiesAnyOf")
          .satisfiesAnyOf(isHobbit, isMan);
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(1);
    then(errorsCollected.get(0)).hasMessageContaining("[satisfiesAnyOf] ")
                                .hasMessageContaining("HOBBIT")
                                .hasMessageContaining("ELF")
                                .hasMessageContaining("MAN");
  }

  @Test
  void soft_assertions_should_work_with_satisfies() {
    // GIVEN
    TolkienCharacter legolas = TolkienCharacter.of("Legolas", 1000, ELF);
    Consumer<TolkienCharacter> isHobbit = tolkienCharacter -> assertThat(tolkienCharacter.getRace()).isEqualTo(HOBBIT);
    Consumer<TolkienCharacter> isElf = tolkienCharacter -> assertThat(tolkienCharacter.getRace()).isEqualTo(ELF);
    Consumer<TolkienCharacter> isMan = tolkienCharacter -> assertThat(tolkienCharacter.getRace()).isEqualTo(MAN);
    // WHEN
    softly.then(legolas).as("satisfies").satisfies(isHobbit, isElf, isMan);
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(1);
    then(errorsCollected.get(0)).hasMessageContaining("[satisfies] ")
                                .hasMessageContaining("HOBBIT")
                                .hasMessageContaining("MAN");
  }

  @Test
  void soft_assertions_should_work_with_thenObject() {
    // GIVEN
    TolkienCharacter legolas = TolkienCharacter.of("Legolas", 1000, ELF);
    Deque<TolkienCharacter> characters = new LinkedList<>(list(legolas));
    Consumer<Deque<TolkienCharacter>> isFirstHobbit = tolkienCharacters -> assertThat(tolkienCharacters.getFirst()
                                                                                                       .getRace()).isEqualTo(HOBBIT);
    Consumer<Deque<TolkienCharacter>> isFirstMan = tolkienCharacters -> assertThat(tolkienCharacters.getFirst()
                                                                                                    .getRace()).isEqualTo(MAN);
    // WHEN
    softly.thenObject(characters)
          .as("assertThatObject#satisfiesAnyOf")
          .satisfiesAnyOf(isFirstHobbit, isFirstMan);
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(1);
    then(errorsCollected.get(0)).hasMessageContaining("[assertThatObject#satisfiesAnyOf] ")
                                .hasMessageContaining("HOBBIT")
                                .hasMessageContaining("ELF")
                                .hasMessageContaining("MAN");
  }

  @Test
  void soft_assertions_should_work_with_asInstanceOf() {
    // GIVEN
    Object s = "abc";
    // WHEN
    softly.then(s)
          .as("startsWith")
          .asInstanceOf(STRING)
          .startsWith("b");
    // THEN
    List<Throwable> errorsCollected = softly.errorsCollected();
    then(errorsCollected).hasSize(1);
    then(errorsCollected.get(0)).hasMessageContaining("[startsWith]");
  }

  @Nested
  class ExtractingFromEntries {

    // GIVEN
    Person aceVentura = new Person("ace ventura");
    Person david = new Person("david");

    Map<Person, List<Animal>> map = mapOf(MapEntry.entry(aceVentura, list(new Animal("spike"))),
                                          MapEntry.entry(david, list(new Animal("scoubi"), new Animal("peter"))));

    @Test
    void should_pass_when_using_extractingFromEntries_with_map() {
      // WHEN
      softly.then(map)
            .extractingFromEntries(Map.Entry::getKey)
            .containsExactlyInAnyOrder(aceVentura, david);

      softly.then(map)
            .extractingFromEntries(Map.Entry::getKey, entry -> entry.getValue().size())
            .containsExactlyInAnyOrder(tuple(aceVentura, 1), tuple(david, 2));

      // THEN
      softly.assertAll();
    }

    @Test
    void should_collect_errors_when_using_extractingFromEntries_with_map() {
      // WHEN
      softly.then(map)
            .extractingFromEntries(Map.Entry::getKey)
            .containsExactlyInAnyOrder(tuple(aceVentura), tuple(new Person("stranger")));

      softly.then(map)
            .overridingErrorMessage("overridingErrorMessage with extractingFromEntries")
            .extractingFromEntries(entry -> entry.getKey().getName())
            .containsExactlyInAnyOrder(tuple("ace ventura", tuple("johnny")));

      softly.then(map)
            .extractingFromEntries(Map.Entry::getKey, entry -> entry.getValue().size())
            .containsExactlyInAnyOrder(tuple(aceVentura, 10), tuple(david, 2));

      // THEN
      List<Throwable> errorsCollected = softly.errorsCollected();
      then(errorsCollected).hasSize(3);
      then(errorsCollected.get(0)).hasMessageFindingMatch("not found:.*stranger.*not expected:.*david");
      then(errorsCollected.get(1)).hasMessage("[extractingFromEntries] overridingErrorMessage with extractingFromEntries");
      then(errorsCollected.get(2)).hasMessageFindingMatch("not found:.*10.*not expected:.*1");
    }
  }

  @Test
  void path_soft_assertions_should_report_errors_on_methods_that_switch_the_object_under_test() {
    // GIVEN
    Path path = resourcePath("actual_file.txt");
    // WHEN
    softly.then(path)
          .overridingErrorMessage("error message")
          .as("content()")
          .content()
          .startsWith("actual")
          .startsWith("123");
    softly.then(path)
          .overridingErrorMessage("error message")
          .as("content(UTF_8)")
          .content(UTF_8)
          .startsWith("actual")
          .startsWith("123");
    // THEN
    then(softly.errorsCollected()).extracting(Throwable::getMessage)
                                  .containsExactly("[content()] error message",
                                                   "[content(UTF_8)] error message");
  }

  @Test
  void file_soft_assertions_should_report_errors_on_methods_that_switch_the_object_under_test() {
    // GIVEN
    File file = resourceFile("actual_file.txt");
    // WHEN
    softly.then(file)
          .overridingErrorMessage("error message")
          .as("content()")
          .content()
          .startsWith("actual")
          .startsWith("123");
    softly.then(file)
          .overridingErrorMessage("error message")
          .as("content(UTF_8)")
          .content(UTF_8)
          .startsWith("actual")
          .startsWith("123");
    // THEN
    then(softly.errorsCollected()).extracting(Throwable::getMessage)
                                  .containsExactly("[content()] error message",
                                                   "[content(UTF_8)] error message");
  }

  @Test
  void file_soft_assertions_should_work_with_navigation_methods() {
    // GIVEN
    File file = resourceFile("actual_file.txt");
    // WHEN
    softly.then(file)
          .overridingErrorMessage("error message")
          .as("size()")
          .size()
          .isGreaterThan(0)
          .isLessThan(1)
          .returnToFile()
          .as("content()")
          .content()
          .startsWith("actual")
          .startsWith("123");
    // THEN
    then(softly.errorsCollected()).extracting(Throwable::getMessage)
                                  .containsExactly("[size()] error message", "[content()] error message");
  }

  @Test
  void path_soft_assertions_should_work_with_size() {
    // GIVEN
    Path path = resourcePath("actual_file.txt");
    // WHEN
    softly.then(path)
          .size()
          .overridingErrorMessage("size error message")
          .isGreaterThan(0)
          .isLessThan(1)
          .returnToPath()
          .overridingErrorMessage("isNull error message")
          .isNull();
    // THEN
    // THEN
    var errorsCollected = softly.errorsCollected();
    then(errorsCollected.get(0)).hasMessageContaining("size error message");
    then(errorsCollected.get(1)).hasMessageContaining("isNull error message");
  }

  @Test
  void throwable_soft_assertions_should_work_with_message_navigation_method() {
    // GIVEN
    Throwable throwable = new Throwable("Boom!");
    // WHEN
    softly.then(throwable)
          .message()
          .overridingErrorMessage("startsWith")
          .startsWith("bar")
          .overridingErrorMessage("endsWith")
          .endsWith("?");
    // THEN
    then(softly.errorsCollected()).extracting(Throwable::getMessage)
                                  .containsExactly("startsWith", "endsWith");
  }

  @Test
  void big_decimal_soft_assertions_should_work_with_scale_navigation_method() {
    // GIVEN
    BigDecimal bigDecimal = new BigDecimal(BigInteger.TEN, 5);
    // WHEN
    softly.then(bigDecimal)
          .scale()
          .overridingErrorMessage("isGreaterThan")
          .isGreaterThan(6)
          .overridingErrorMessage("isLessThan")
          .isLessThan(4);
    // THEN
    then(softly.errorsCollected()).extracting(Throwable::getMessage)
                                  .containsExactly("isGreaterThan", "isLessThan");
  }

  @Test
  void soft_assertions_should_work_with_comparable() {
    // GIVEN
    Comparable<Name> name1 = new Name("abc");
    Comparable<Name> name2 = new Name("abc");
    Name name3 = new Name("bcd");
    Name name4 = new Name("cde");
    // WHEN/THEN
    softly.thenComparable(name1).isEqualByComparingTo(new Name("abc"));
    softly.thenComparable(name1).isNotEqualByComparingTo(name3);
    softly.thenComparable(name1).isLessThan(name3);
    softly.thenComparable(name1).isLessThanOrEqualTo(name3);
    softly.thenComparable(name3).isBetween(new Name("abc"), name4);
    softly.thenComparable(name3).isGreaterThan(new Name("abc"));
    softly.thenComparable(name3).isGreaterThanOrEqualTo(new Name("abc"));
    softly.thenComparable(name3).isStrictlyBetween(new Name("abc"), name4);
  }

}
