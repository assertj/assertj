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

import org.assertj.core.annotation.CheckReturnValue;

/**
 * Base class for BigDecimal scale assertions.
 * @param <ORIGIN> originating big decimal assertion
 */
public abstract class AbstractBigDecimalScaleAssert<ORIGIN extends AbstractBigDecimalAssert<ORIGIN>>
    extends AbstractIntegerAssert<AbstractBigDecimalScaleAssert<ORIGIN>> {

  private final AbstractBigDecimalAssert<ORIGIN> originAssert;

  /// Creates a new instance from an origin [AbstractBigDecimalAssert] instance.
  ///
  /// @param originAssert the origin [AbstractBigDecimalAssert] that initiated the navigation.
  /// @since 3.28.0
  protected AbstractBigDecimalScaleAssert(AbstractBigDecimalAssert<ORIGIN> originAssert) {
    super(originAssert.actual.scale(), AbstractBigDecimalScaleAssert.class);
    this.originAssert = originAssert;
  }

  /**
   * @param actualScale the scale
   * @param selfType the self type
   * @deprecated use {@link #AbstractBigDecimalScaleAssert(AbstractBigDecimalAssert)} instead.
   */
  @Deprecated
  protected AbstractBigDecimalScaleAssert(Integer actualScale, Class<?> selfType) {
    super(actualScale, selfType);
    this.originAssert = null;
  }

  /// Returns to the origin [AbstractBigDecimalAssert] instance that initiated the navigation.
  ///
  /// Example:
  /// ```java
  /// assertThat(new BigDecimal("2.313")).scale()
  ///                                    .isGreaterThan(1L)
  ///                                    .isLessThan(5L)
  ///                                    .returnToBigDecimal()
  ///                                    .isPositive();
  /// ```
  ///
  /// @return the origin [AbstractBigDecimalAssert] instance.
  @CheckReturnValue
  public AbstractBigDecimalAssert<ORIGIN> returnToBigDecimal() {
    if (originAssert == null) {
      throw new IllegalStateException("No origin available. Was this assert created from its deprecated constructor?");
    }
    return originAssert;
  }

}
