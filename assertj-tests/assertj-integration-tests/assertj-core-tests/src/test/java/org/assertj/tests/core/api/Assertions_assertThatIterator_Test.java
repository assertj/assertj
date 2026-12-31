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

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThatIterator;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.util.Sets.newLinkedHashSet;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

import org.assertj.core.api.IteratorAssert;
import org.junit.jupiter.api.Test;

class Assertions_assertThatIterator_Test {

  private final StringIterator actual = new StringIterator();

  @Test
  void should_create_Assert() {
    // GIVEN
    Iterable<Object> actual = newLinkedHashSet();
    // WHEN
    IteratorAssert<Object> iteratorAssert = assertThatIterator(actual.iterator());
    // THEN
    then(iteratorAssert).isNotNull();
  }

  @Test
  void isEqualTo_should_honor_comparing_the_same_iterator() {
    // GIVEN
    Iterator<String> iterator = List.of("Luke", "Leia").iterator();
    // WHEN/THEN
    assertThatIterator(iterator).isEqualTo(iterator);
  }

  @Test
  void should_not_consume_iterator_when_asserting_non_null() {
    // GIVEN
    Iterator<String> iterator = List.of("Luke", "Leia").iterator();
    // WHEN
    assertThatIterator(iterator).isNotNull();
    // THEN
    // elements would be missing if the assertion had consumed the iterator
    then(iterator).toIterable().containsExactly("Luke", "Leia");
  }

  @Test
  void isInstanceOf_should_check_the_original_iterator_without_consuming_it() {
    // GIVEN
    Iterator<String> iterator = List.of("Luke", "Leia").iterator();
    // WHEN
    assertThatIterator(iterator).isInstanceOf(Iterator.class);
    // THEN
    // elements would be missing if the assertion had consumed the iterator
    then(iterator).toIterable().containsExactly("Luke", "Leia");
  }

  @Test
  void isInstanceOfAny_should_check_the_original_iterator_without_consuming_it() {
    // GIVEN
    Iterator<String> iterator = List.of("Luke", "Leia").iterator();
    // WHEN
    then(iterator).isInstanceOfAny(Iterator.class, String.class);
    // THEN
    // elements would be missing if the assertion had consumed the iterator
    then(iterator).toIterable().containsExactly("Luke", "Leia");
  }

  @Test
  void isOfAnyClassIn_should_check_the_original_iterator_without_consuming_it() {
    assertThatIterator(actual).isOfAnyClassIn(Iterator.class, StringIterator.class);
  }

  @Test
  void isExactlyInstanceOf_should_check_the_original_iterator() {
    assertThatIterator(new StringIterator()).isExactlyInstanceOf(StringIterator.class);
  }

  @Test
  void isNotExactlyInstanceOf_should_check_the_original_iterator() {
    // WHEN
    assertThatIterator(actual).isNotExactlyInstanceOf(Iterator.class);
    // THEN
    expectAssertionError(() -> then(actual).isNotExactlyInstanceOf(StringIterator.class));
  }

  @Test
  void isNotInstanceOf_should_check_the_original_iterator() {
    assertThatIterator(actual).isNotInstanceOf(Long.class);
  }

  @Test
  void isNotInstanceOfAny_should_check_the_original_iterator() {
    assertThatIterator(actual).isNotInstanceOfAny(Long.class, String.class);
  }

  @Test
  void isNotOfAnyClassIn_should_check_the_original_iterator() {
    assertThatIterator(actual).isNotOfAnyClassIn(Long.class, String.class);
  }

  @Test
  void isSameAs_should_check_the_original_iterator_without_consuming_it() {
    // GIVEN
    Iterator<String> iterator = List.of("Luke", "Leia").iterator();
    // WHEN
    assertThatIterator(iterator).isSameAs(iterator);
    // THEN
    // elements would be missing if the assertion had consumed the iterator
    then(iterator).toIterable().containsExactly("Luke", "Leia");
  }

  @Test
  void isNotSameAs_should_check_the_original_iterator_without_consuming_it() {
    // GIVEN
    Iterator<String> iterator = List.of("Luke", "Leia").iterator();
    // WHEN
    expectAssertionError(() -> assertThatIterator(iterator).isNotSameAs(iterator));
    // THEN
    // elements would be missing if the assertion had consumed the iterator
    then(iterator).toIterable().containsExactly("Luke", "Leia");
  }

  @Test
  void iterator_can_be_asserted_twice() {
    // GIVEN
    Iterator<String> names = asList("Luke", "Leia").iterator();
    // WHEN/THEN
    assertThatIterator(names).hasNext().hasNext();
  }

  @Test
  void should_provide_iterator_assertions() {
    // GIVEN
    IteratorPredicate<String> actual = new IteratorPredicate<>();
    // WHEN/THEN
    assertThatIterator(actual).isExhausted();
  }

  private static final class StringIterator implements Iterator<String> {
    @Override
    public boolean hasNext() {
      return true;
    }

    @Override
    public String next() {
      return "";
    }

    @Override
    public void remove() {}
  }

  private static class IteratorPredicate<T> implements Iterator<T>, Predicate<T> {

    @Override
    public boolean test(T t) {
      return false;
    }

    @Override
    public boolean hasNext() {
      return false;
    }

    @Override
    public T next() {
      return null;
    }

  }

}
