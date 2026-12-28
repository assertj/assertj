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
package org.assertj.tests.core.testkit;

import static org.assertj.core.api.BDDAssertions.from;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.InstanceOfAssertFactories.type;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import org.assertj.core.api.AssertFactory.ValueProvider;

/// A [ValueProvider] that records the types it is asked for, before delegating to another one.
public class RecordingValueProvider implements ValueProvider<Object> {

  private final ValueProvider<?> delegate;
  private final List<Type> requestedTypes = new ArrayList<>();

  public RecordingValueProvider(ValueProvider<?> delegate) {
    this.delegate = delegate;
  }

  @Override
  public Object provide(Type type) {
    requestedTypes.add(type);
    return delegate.apply(type);
  }

  /// Verifies that a value was requested exactly once, for the given class.
  public void verifyRequestedType(Class<?> expected) {
    then(requestedTypes).containsExactly(expected);
  }

  /// Verifies that a value was requested exactly once, for the parameterized type made of the given classes.
  public void verifyRequestedParameterizedType(Class<?> rawClass, Class<?>... typeArguments) {
    then(requestedTypes).singleElement(type(ParameterizedType.class))
                        .returns(typeArguments, from(ParameterizedType::getActualTypeArguments))
                        .returns(rawClass, from(ParameterizedType::getRawType))
                        .returns(null, from(ParameterizedType::getOwnerType));
  }

}
