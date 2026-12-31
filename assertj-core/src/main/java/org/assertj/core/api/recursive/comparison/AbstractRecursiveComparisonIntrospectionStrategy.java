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
package org.assertj.core.api.recursive.comparison;

import static java.lang.reflect.Modifier.isTransient;
import static java.util.stream.Collectors.toSet;
import static org.assertj.core.util.introspection.ClassUtils.getDeclaredFieldsIncludingInherited;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Base introspection strategy for recursive comparison.
 */
public abstract class AbstractRecursiveComparisonIntrospectionStrategy implements RecursiveComparisonIntrospectionStrategy {

  private boolean ignoreTransientFields = false;

  /** Creates a new introspection strategy. */
  public AbstractRecursiveComparisonIntrospectionStrategy() {}

  /** Configures this strategy to ignore transient fields. */
  public void ignoreTransientFields() {
    ignoreTransientFields = true;
  }

  @Override
  public boolean shouldIgnoreTransientFields() {
    return ignoreTransientFields;
  }

  /**
   * Returns the names of the fields declared by the given class and its superclasses.
   *
   * @param clazz the class to inspect
   * @return the field names
   */
  protected Set<String> getFieldsNames(Class<?> clazz) {
    return getDeclaredFieldsIncludingInherited(clazz).stream()
                                                     .filter(field -> !(ignoreTransientFields
                                                                        && isTransient(field.getModifiers())))
                                                     .map(Field::getName)
                                                     .collect(toSet());
  }

}
