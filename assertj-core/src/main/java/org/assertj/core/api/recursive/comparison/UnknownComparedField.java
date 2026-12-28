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

/// A field specified in the compared fields that does not exist in the object under test.
///
/// @param fieldLocation the location of the compared field
/// @param nestingLevel the index of the path element that was not found
/// @param hint explains how to select what the parent holds if it is not done by field name, empty otherwise
record UnknownComparedField(FieldLocation fieldLocation, int nestingLevel, String hint) {

  static UnknownComparedField unknownField(FieldLocation fieldLocation, int nestingLevel) {
    return new UnknownComparedField(fieldLocation, nestingLevel, "");
  }

  static UnknownComparedField unknownFieldInContainer(FieldLocation fieldLocation, int nestingLevel, Object container,
                                                      String child, String childDescription) {
    var parent = parentOf(fieldLocation, nestingLevel);
    var hint = "%s is a %s, use %s to select %s".formatted(describe(parent), container.getClass().getName(), parent.field(child),
                                                           childDescription);
    return new UnknownComparedField(fieldLocation, nestingLevel, hint);
  }

  static UnknownComparedField unknownFieldInMap(FieldLocation fieldLocation, int nestingLevel) {
    var parent = parentOf(fieldLocation, nestingLevel);
    var key = fieldLocation.getDecomposedPath().get(nestingLevel);
    var hint = "%s is a map without any key matching '%s', use %s to select the value of a key".formatted(describe(parent), key,
                                                                                                          parent.field("KEY"));
    return new UnknownComparedField(fieldLocation, nestingLevel, hint);
  }

  static UnknownComparedField unknownFieldInJavaType(FieldLocation fieldLocation, int nestingLevel, Class<?> javaType) {
    var parent = parentOf(fieldLocation, nestingLevel);
    var hint = "%s is a %s which is compared as a whole, its fields can't be selected".formatted(describe(parent),
                                                                                                 javaType.getName());
    return new UnknownComparedField(fieldLocation, nestingLevel, hint);
  }

  String description() {
    var unknownElement = fieldLocation.getDecomposedPath().get(nestingLevel);
    return fieldLocation.isTopLevelField()
        ? "{%s}".formatted(unknownElement)
        : "{%s in %s}".formatted(unknownElement, fieldLocation);
  }

  String hintLine() {
    return hint.isEmpty() ? "" : "%n- %s".formatted(hint);
  }

  private static FieldLocation parentOf(FieldLocation fieldLocation, int nestingLevel) {
    return new FieldLocation(fieldLocation.getDecomposedPath().subList(0, nestingLevel));
  }

  private static String describe(FieldLocation parent) {
    return parent.isRoot() ? "actual" : parent.toString();
  }
}
