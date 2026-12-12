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
package example.core;

// @formatter:off

import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.util.Objects;

import org.assertj.core.api.AbstractThrowableAssert;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;

import example.data.DetailException;

// tag::custom_exception_assert[]
public class DetailExceptionAssert extends AbstractThrowableAssert<DetailExceptionAssert, DetailException> { // <1>

  public DetailExceptionAssert(DetailException actual) { // <2>
    super(actual, DetailExceptionAssert.class);
  }

  public static DetailExceptionAssert assertThatDetailException() { // <3>
    return new DetailExceptionAssert(null);
  }

  public DetailExceptionAssert isThrownBy(ThrowingCallable shouldRaiseThrowable) { // <4>
    return new DetailExceptionAssert(catchThrowableOfType(DetailException.class, shouldRaiseThrowable));
  }

  public DetailExceptionAssert withDetail(String expectedDetail) { // <5>
    // check that actual DetailException we want to make assertions on is not null.
    isNotNull();
    // check assertion logic
    if (!Objects.equals(actual.getDetail(), expectedDetail)) {
      failWithMessage("Expected exception's detail to be <%s> but was <%s>", expectedDetail, actual.getDetail());
    }
    // return this to allow chaining other assertion methods
    return this;
  }
}
// end::custom_exception_assert[]
// @formatter:on
