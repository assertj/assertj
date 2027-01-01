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

import static org.assertj.core.util.Preconditions.checkArgument;

import java.util.List;

/// Provides helper methods for navigating a list property in a generated assertion class so we can chain assertions
/// through deeply nested models more easily.
///
/// @since 2.5.0 / 3.5.0
/// @deprecated Use [AbstractListAssert#withElementAssert(AssertFactory)] instead.
// @format:off
@Deprecated
public class FactoryBasedNavigableListAssert<SELF extends FactoryBasedNavigableListAssert<SELF, ACTUAL, ELEMENT, ELEMENT_ASSERT>, 
                                             ACTUAL extends List<? extends ELEMENT>, 
                                             ELEMENT, 
                                             ELEMENT_ASSERT extends AbstractAssert<? extends ELEMENT_ASSERT, ELEMENT>>
       extends AbstractListAssert<SELF, ACTUAL, ELEMENT, ELEMENT_ASSERT> {
// @format:on

  private final AssertFactory<ELEMENT, ELEMENT_ASSERT> assertFactory;

  /// This was added to help create type-specific assertions for the elements of a [List] instance.
  /// However, there are better ways to reach the same goal.
  ///
  /// The preferred way is to use navigation method overload that expects an [InstanceOfAssertFactory] parameter.
  /// For example, one of them is
  /// [first(InstanceOfAssertFactory)][AbstractListAssert#first(InstanceOfAssertFactory)]:
  /// ```java
  /// assertThat(hobbits).first(STRING) // static import of InstanceOfAssertFactories.STRING
  ///                    .startsWith("fro")
  ///                    .endsWith("do");
  /// ```
  ///
  /// Its main advantage is easier discoverability and the use of `InstanceOfAssertFactory`, which is the
  /// preferred way to create type-specific assertions in AssertJ API.
  ///
  /// Otherwise, the element assertion factory can be configured on the assertion object via
  /// [withElementAssert][AbstractListAssert#withElementAssert(AssertFactory)]:
  /// ```java
  /// assertThat(hobbits).withElementAssert(Assertions::assertThat)
  ///                    .first()
  ///                    .startsWith("fro")
  ///                    .endsWith("do");
  /// ```
  ///
  /// This ensures that all navigation methods return element-specific assertions without needing additional parameters.
  ///
  /// @deprecated use [AbstractListAssert#withElementAssert(AssertFactory)] instead.
  // @format:off
  @Deprecated
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public static <ACTUAL extends List<? extends ELEMENT>, ELEMENT, ELEMENT_ASSERT extends AbstractAssert<ELEMENT_ASSERT, ELEMENT>>
         FactoryBasedNavigableListAssert<?, ACTUAL, ELEMENT, ELEMENT_ASSERT> assertThat(List<? extends ELEMENT> actual,
                                                                                        AssertFactory<ELEMENT, ELEMENT_ASSERT> assertFactory) {
    return new FactoryBasedNavigableListAssert(actual, FactoryBasedNavigableListAssert.class, assertFactory);
  }
  // @format:on

  public FactoryBasedNavigableListAssert(ACTUAL actual, Class<?> selfType,
                                         AssertFactory<ELEMENT, ELEMENT_ASSERT> assertFactory) {
    super(actual, selfType);
    this.assertFactory = assertFactory;
  }

  @Override
  public ELEMENT_ASSERT toAssert(ELEMENT value, String description) {
    return assertFactory.createAssert(value).as(description);
  }

  @SuppressWarnings("unchecked")
  @Override
  protected SELF newAbstractIterableAssert(Iterable<? extends ELEMENT> iterable) {
    checkArgument(iterable instanceof List, "Expecting %s to be a List", iterable);
    return (SELF) new FactoryBasedNavigableListAssert<>((List<? extends ELEMENT>) iterable,
                                                        FactoryBasedNavigableListAssert.class,
                                                        assertFactory);
  }

}
