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

import static java.lang.Class.forName;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;

import java.lang.reflect.Constructor;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.Assert;
import org.assertj.core.api.AssertFactory;
import org.assertj.core.api.InstanceOfAssertFactory;
import org.assertj.tests.core.testkit.RecordingValueProvider;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.InstanceFactory;

/**
 * @author Stefano Cordio
 */
class InstanceOfAssertFactoryTest {

  private final AbstractAssert<?, ?> abstractAssert = assertThat("assert returned by the delegate");

  @Nested
  class With_Class {

    private final AssertFactory<Integer, AbstractAssert<?, ?>> delegate = value -> value == 0 ? abstractAssert : null;
    private final InstanceOfAssertFactory<Integer, AbstractAssert<?, ?>> underTest = new InstanceOfAssertFactory<>(Integer.class,
                                                                                                                   delegate);

    @Test
    void constructor_should_fail_if_type_is_null() {
      // WHEN
      Throwable thrown = catchThrowable(() -> new InstanceOfAssertFactory<>(null, delegate));
      // THEN
      then(thrown).isInstanceOf(NullPointerException.class)
                  .hasMessage(shouldNotBeNull("type").create());
    }

    @Test
    void constructor_should_fail_if_delegate_is_null() {
      // WHEN
      Throwable thrown = catchThrowable(() -> new InstanceOfAssertFactory<>(Object.class, null));
      // THEN
      then(thrown).isInstanceOf(NullPointerException.class)
                  .hasMessage(shouldNotBeNull("delegate").create());
    }

    @Test
    void createAssert_should_return_assert_factory_result_if_actual_is_an_instance_of_given_type() {
      // GIVEN
      int actual = 0;
      // WHEN
      Assert<? extends Assert<?, ?>, ?> result = underTest.createAssert(actual);
      // THEN
      then(result).isSameAs(abstractAssert);
    }

    @Test
    void createAssert_should_throw_assertion_error_if_actual_is_not_an_instance_of_given_type() {
      // GIVEN
      String actual = "string";
      // WHEN
      Throwable throwable = catchThrowable(() -> underTest.createAssert(actual));
      // THEN
      then(throwable).isInstanceOf(ClassCastException.class)
                     .hasMessage("Cannot cast %s to java.lang.Integer", actual.getClass().getName());
    }

    @Test
    void createAssert_with_ValueProvider_should_return_assert_factory_result_if_provided_value_is_an_instance_of_given_type() {
      // GIVEN
      int actual = 0;
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      Assert<? extends Assert<?, ?>, ?> result = underTest.createAssert(valueProvider);
      // THEN
      then(result).isSameAs(abstractAssert);
      valueProvider.verifyRequestedType(Integer.class);
    }

    @Test
    void createAssert_with_ValueProvider_should_throw_assertion_error_if_provided_value_is_not_an_instance_of_given_type() {
      // GIVEN
      String actual = "string";
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      Throwable throwable = catchThrowable(() -> underTest.createAssert(valueProvider));
      // THEN
      then(throwable).isInstanceOf(ClassCastException.class)
                     .hasMessage("Cannot cast %s to java.lang.Integer", actual.getClass().getName());
    }

    @Test
    void toString_should_return_expected_value() {
      // WHEN
      String result = underTest.toString();
      // THEN
      then(result).isEqualTo("InstanceOfAssertFactory for %s", Integer.class.getTypeName());
    }

  }

  @Nested
  class With_Class_and_Type_array {

    @SuppressWarnings("rawtypes")
    private final AssertFactory<List, AbstractAssert<?, ?>> delegate = value -> value.isEmpty() ? abstractAssert : null;

    @SuppressWarnings("rawtypes")
    private final InstanceOfAssertFactory<List, AbstractAssert<?, ?>> underTest = new InstanceOfAssertFactory<>(List.class,
                                                                                                                new Class[] {
                                                                                                                    Integer.class },
                                                                                                                delegate);

    @Test
    void constructor_should_fail_if_rawClass_is_null() {
      // WHEN
      Throwable thrown = catchThrowable(() -> new InstanceOfAssertFactory<>(null, new Class[] { Integer.class }, delegate));
      // THEN
      then(thrown).isInstanceOf(NullPointerException.class)
                  .hasMessage(shouldNotBeNull("rawClass").create());
    }

    @Test
    void constructor_should_fail_if_typeArguments_is_null() {
      // WHEN
      Throwable thrown = catchThrowable(() -> new InstanceOfAssertFactory<>(List.class, null, delegate));
      // THEN
      then(thrown).isInstanceOf(NullPointerException.class)
                  .hasMessage(shouldNotBeNull("typeArguments").create());
    }

    @Test
    void constructor_should_fail_if_delegate_is_null() {
      // WHEN
      Throwable thrown = catchThrowable(() -> new InstanceOfAssertFactory<>(List.class, new Class[] { Integer.class }, null));
      // THEN
      then(thrown).isInstanceOf(NullPointerException.class)
                  .hasMessage(shouldNotBeNull("delegate").create());
    }

    @Test
    void createAssert_should_return_assert_factory_result_if_actual_is_an_instance_of_given_type() {
      // GIVEN
      List<Integer> actual = Collections.emptyList();
      // WHEN
      Assert<? extends Assert<?, ?>, ?> result = underTest.createAssert(actual);
      // THEN
      then(result).isSameAs(abstractAssert);
    }

    @Test
    void createAssert_should_throw_assertion_error_if_actual_is_not_an_instance_of_given_type() {
      // GIVEN
      String actual = "string";
      // WHEN
      Throwable throwable = catchThrowable(() -> underTest.createAssert(actual));
      // THEN
      then(throwable).isInstanceOf(ClassCastException.class)
                     .hasMessage("Cannot cast %s to java.util.List", actual.getClass().getName());
    }

    @Test
    void createAssert_with_ValueProvider_should_return_assert_factory_result_if_provided_value_is_an_instance_of_given_type() {
      // GIVEN
      List<Integer> actual = Collections.emptyList();
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      Assert<? extends Assert<?, ?>, ?> result = underTest.createAssert(valueProvider);
      // THEN
      then(result).isSameAs(abstractAssert);
      valueProvider.verifyRequestedParameterizedType(List.class, Integer.class);
    }

    @Test
    void createAssert_with_ValueProvider_should_throw_assertion_error_if_provided_value_is_not_an_instance_of_given_type() {
      // GIVEN
      String actual = "string";
      var valueProvider = new RecordingValueProvider(type -> actual);
      // WHEN
      Throwable throwable = catchThrowable(() -> underTest.createAssert(valueProvider));
      // THEN
      then(throwable).isInstanceOf(ClassCastException.class)
                     .hasMessage("Cannot cast %s to java.util.List", actual.getClass().getName());
    }

    @Test
    void toString_should_return_expected_value() {
      // WHEN
      String result = underTest.toString();
      // THEN
      then(result).isEqualTo("InstanceOfAssertFactory for %s<%s>", List.class.getTypeName(), Integer.class.getTypeName());
    }

  }

  @Nested
  class SyntheticParameterizedTypeTest {

    private final Class<?> underTest = forName(InstanceOfAssertFactory.class.getName() + "$SyntheticParameterizedType");

    SyntheticParameterizedTypeTest() throws ClassNotFoundException {}

    @Test
    void should_be_private() {
      // WHEN/THEN
      assertThat(underTest).isPrivate();
    }

    @Test
    void should_honor_equals_contract() {
      // WHEN/THEN
      EqualsVerifier.forClass(underTest)
                    .withFactory(instanceFactory(underTest))
                    .withNonnullFields("rawClass", "typeArguments")
                    // explicit values, as Java 28+ prevents EqualsVerifier from instantiating non-serializable types
                    .withPrefabValuesForField("typeArguments", new Type[] { String.class }, new Type[] { Integer.class })
                    .verify();
    }

    // https://github.com/easymock/objenesis/issues/555
    @SuppressWarnings("unchecked")
    private static <T> InstanceFactory<T> instanceFactory(Class<?> underTest) {
      return values -> {
        try {
          Constructor<?> constructor = underTest.getDeclaredConstructor(Class.class, Type[].class);
          constructor.setAccessible(true);
          return (T) constructor.newInstance(values.get("rawClass"), values.get("typeArguments"));
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
      };
    }

  }

}
