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

import static org.assertj.core.configuration.ConfigurationProvider.CONFIGURATION_PROVIDER;

import java.util.Comparator;
import java.util.function.Function;

/// Compares values by wrapping each one in its holder and comparing the holders with the given comparator.
///
/// This lets value assertions such as [AtomicIntegerAssert#hasValueGreaterThan(int)] use a comparator given for the
/// holder type, e.g. a `Comparator<AtomicInteger>`.
/// Its [#toString()] is the representation of the holder comparator, so error messages describe the comparator the
/// user gave.
///
/// @param <V> the value type
/// @param <H> the holder type
final class ValueHolderComparator<V, H> implements Comparator<V> {

  private final Comparator<? super H> holderComparator;
  private final Function<V, H> toHolder;

  ValueHolderComparator(Comparator<? super H> holderComparator, Function<V, H> toHolder) {
    this.holderComparator = holderComparator;
    this.toHolder = toHolder;
  }

  @Override
  public int compare(V value1, V value2) {
    return holderComparator.compare(toHolder.apply(value1), toHolder.apply(value2));
  }

  @Override
  public String toString() {
    return CONFIGURATION_PROVIDER.representation().toStringOf(holderComparator);
  }

}
