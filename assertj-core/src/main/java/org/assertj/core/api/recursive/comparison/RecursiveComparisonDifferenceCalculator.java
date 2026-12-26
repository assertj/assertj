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

import static java.lang.String.format;
import static java.util.Objects.deepEquals;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;
import static java.util.stream.StreamSupport.stream;
import static org.assertj.core.api.recursive.comparison.DualValue.DEFAULT_ORDERED_COLLECTION_TYPES;
import static org.assertj.core.api.recursive.comparison.DualValue.rootDualValue;
import static org.assertj.core.util.IterableUtil.isNullOrEmpty;
import static org.assertj.core.util.IterableUtil.sizeOf;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Sets.newHashSet;
import static org.assertj.core.util.Sets.removeAll;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/// Computes the differences between two objects compared field by field recursively, as configured by a
/// [RecursiveComparisonConfiguration].
///
/// Originally based on the deep equals implementation of [java-util](https://github.com/jdereg/java-util).
///
/// @author John DeRegnaucourt (john@cedarsoftware.com)
/// @author Pascal Schumacher
public class RecursiveComparisonDifferenceCalculator {

  /**
   * Creates a recursive comparison difference calculator.
   */
  public RecursiveComparisonDifferenceCalculator() {}

  private static final String ACTUAL_FIELD_TYPE_DIFFERENT_FROM_EXPECTED_FIELD_TYPE = "actual field is a %s but expected field is not (%s)";
  private static final String DIFFERENT_ACTUAL_AND_EXPECTED_FIELD_TYPES = "expected field is %s but actual field is not (%s)";
  private static final String ACTUAL_IS_AN_ENUM_WHILE_EXPECTED_IS_NOT = "expected field is a %s but actual field is an enum";
  private static final String ACTUAL_NOT_ORDERED_COLLECTION = "expected field is an ordered collection but actual field is not (%s), ordered collections are: "
                                                              + describeOrderedCollectionTypes();

  private static final String VALUE_FIELD_NAME = "value";
  private static final String ARRAY_FIELD_NAME = "array";
  private static final String STRICT_TYPE_ERROR = "the compared values are considered different since the recursive comparison enforces strict type checking and the actual value type %s is not equal to the expected value type %s";
  private static final String UNMATCHED_ACTUAL_ELEMENTS_ERROR = "The following actual elements of the compared types were not matched in the expected value:%n  %s";
  private static final String DIFFERENT_SIZE_ERROR = "actual and expected values are %s of different size, actual size=%s when expected size=%s";
  private static final String MISSING_ACTUAL_FIELDS = "actual value had less fields to compare than expected value, it did not have these fields: %s";
  private static final String EXTRA_ACTUAL_FIELDS = "actual value had more fields to compare than expected value, actual value had more fields to compare than expected value, these actual fields could not be found in expected: %s";
  private static final String MISSING_AND_EXTRA_ACTUAL_FIELDS = "actual value and expected value fields to compare differ:%n" +
                                                                "- actual value had less fields to compare than expected value, it did not have these fields: %s%n"
                                                                +
                                                                "- actual value had more fields to compare than expected value, these actual fields could not be found in expected: %s";
  private static final Map<Class<?>, Boolean> customEquals = new ConcurrentHashMap<>();

  private static class ComparisonState {
    // Not using a Set as we want to precisely track visited values, a set would remove duplicates
    VisitedDualValues visitedDualValues;
    List<ComparisonDifference> differences = new ArrayList<>();
    DualValueDeque dualValuesToCompare;
    RecursiveComparisonConfiguration recursiveComparisonConfiguration;

    public ComparisonState(VisitedDualValues visitedDualValues,
                           RecursiveComparisonConfiguration recursiveComparisonConfiguration) {
      this.visitedDualValues = visitedDualValues;
      this.dualValuesToCompare = new DualValueDeque(recursiveComparisonConfiguration);
      this.recursiveComparisonConfiguration = recursiveComparisonConfiguration;
    }

    void addDifference(ComparisonDifference comparisonDifference) {
      differences.add(comparisonDifference);
    }

    void addDifference(DualValue dualValue) {
      addDifference(dualValue, null);
    }

    void addDifference(DualValue dualValue, String description) {
      // to evaluate differences on fields of compared types, we have to traverse the whole graph of objects to compare
      // and decide afterward if differences were relevant, for example if we compare only the Employee type, and we
      // come across a Company having a list of Employee, we should evaluate the Company but ignore any of its
      // differences unless the ones on Employees.
      if (recursiveComparisonConfiguration.hasComparedTypes()) {
        if (!isRelevantWhenComparingTypes(dualValue)) return;
        // must be checked for map keys too: ignored fields are not discarded beforehand when there are compared types, so
        // keys differing only on an ignored field would not match and their entries would be reported as missing.
        if (shouldIgnoreValueOrAncestor(dualValue)) return;
      }
      addDifferenceIgnoringComparedTypes(dualValue, description);
    }

    private boolean isRelevantWhenComparingTypes(DualValue dualValue) {
      if (dualValue.isKeyMapDualValue()) {
        // map keys are compared as a whole to find out which values to compare, whether their type is compared or not.
        if (!dualValue.isOrIsNestedInEqualMapKeys()) return true;
        // equal keys already tell which values to compare, the fields not used in their equals method are thus only relevant
        // if they are compared, ex: with keys equal by name, a different id is not relevant when we only compare Person.
        return recursiveComparisonConfiguration.isComparedFieldOrChildOfOne(dualValue.fieldLocation)
               || recursiveComparisonConfiguration.resolveToAnyComparedTypes(dualValue);
      }
      // the comparison includes the union of fields of compared types, child of compared types and compared fields,
      // if the difference is on a field whose type is not resolved from compared types, we should ignore the
      // difference unless it was on a field from the set of compared fields or one of their children or parents.
      return recursiveComparisonConfiguration.isRelatedToAnyComparedField(dualValue.fieldLocation)
             || recursiveComparisonConfiguration.resolveToAnyComparedTypes(dualValue);
    }

    // adds a difference caused by the elements or entries to compare of a container, it is relevant even if the container
    // itself is not of a compared type, ex: a missing Employee in a Set when we compare only the Employee type.
    void addContainerDifference(DualValue dualValue, String description) {
      if (recursiveComparisonConfiguration.hasComparedTypes() && shouldIgnoreValueOrAncestor(dualValue)) return;
      addDifferenceIgnoringComparedTypes(dualValue, description);
    }

    // check if the value was meant to be ignored, if it is the case simply skip the difference
    // a difference on a descendant of an ignored value must be skipped too
    private boolean shouldIgnoreValueOrAncestor(DualValue dualValue) {
      return recursiveComparisonConfiguration.shouldIgnore(dualValue)
             || dualValue.hasAncestor(recursiveComparisonConfiguration::shouldIgnore);
    }

    /// Returns true if we only go through the given collection or array to find elements of the compared types, false if the
    /// container is itself compared, in which case all its elements are.
    ///
    /// We need to know it because a different size is not always a difference when comparing only some types. For example, when
    /// comparing only `Person`:
    /// - `[joe, 1]` and `[joe]` must match as they have the same persons
    /// - `[joe, ann]` and `[joe]` must not match as `ann` is missing
    ///
    /// Always reporting the size difference would make the first case fail, and ignoring it because a list is not a `Person`
    /// would make the second one pass. When this method returns true, the elements must thus be checked one by one.
    ///
    /// When it returns false the size matters, for example when comparing only `Team`, `[joe, 1]` and `[joe]` must not match if
    /// they are the members of a `Team` since everything in a `Team` is compared.
    ///
    /// Unordered containers need it even if they have the same size: with `{joe, 1}` and `{joe, ann}`, `1` could be matched with
    /// `ann` as differences on an `Integer` are ignored, hiding that `ann` is missing. Elements of the compared types must thus
    /// be matched first.
    boolean comparesOnlySomeElementsOf(DualValue container) {
      return recursiveComparisonConfiguration.hasComparedTypes()
             && !recursiveComparisonConfiguration.isRelatedToAnyComparedField(container.fieldLocation)
             && !recursiveComparisonConfiguration.resolveToAnyComparedTypes(container);
    }

    /// Returns true if the given element of a collection or array has to be compared because of its type.
    ///
    /// We need to know it for the elements without counterpart, as their absence is only a difference if they have to be
    /// compared. For example, when comparing only `Person`:
    /// - `[joe, 1]` and `[joe]` must match: `1` has no counterpart, but it is not a `Person`
    /// - `[joe, ann]` and `[joe]` must not match: `ann` has no counterpart and is a `Person`
    ///
    /// For the same reason, it tells which elements of unordered containers must find a match: `joe` and `ann` but not `1`.
    ///
    /// Ignored types win over compared types: if `Person` is also ignored, this returns false for `ann` whose absence is not a
    /// difference.
    boolean isOfComparedType(Object element, DualValue container) {
      // the rules apply to a pair of values but we only have one, use it for both as a null could be ignored by some rules
      DualValue elementDualValue = new DualValue(container.fieldLocation, element, element, container);
      return recursiveComparisonConfiguration.resolveToAnyComparedTypes(elementDualValue)
             && !recursiveComparisonConfiguration.shouldIgnore(elementDualValue);
    }

    /// Returns true if the given value leads back to itself and following the cycle again is pointless.
    ///
    /// We need it when combining compared fields and types: we go through values that are not compared to find the ones of the
    /// compared types, but visited values are only tracked for compared fields, so nothing else would stop us in a cycle.
    ///
    /// For example, let's compare objects with a `Node node` field, where `Node` is:
    /// ```java
    /// class Node {
    ///   String name;
    ///   Map<String, Node> links;
    /// }
    /// ```
    /// `a` and `b` are two `Node` linked to each other: `a.links = {"b"=b}` and `b.links = {"a"=a}`. With
    /// `comparingOnlyFields("node.name")` and `comparingOnlyFieldsOfTypes(Person.class)`, starting from `node = a`, we look for
    /// `Person` values in:
    /// 1. `node`, which is `a`
    /// 2. `node.links.b`, which is `b`
    /// 3. `node.links.b.links.a`, which is `a` again: this returns true and we stop here
    ///
    /// Without this check we would go on with `node.links.b.links.a.links.b` and so on until running out of memory.
    ///
    /// Finding the same value again is not enough to stop though. With `comparingOnlyFields("node.links.b.links.a.name")`, this
    /// returns false at step 3 as we have not reached the name to compare yet.
    boolean isInUntrackedCycle(DualValue dualValue) {
      if (!recursiveComparisonConfiguration.hasComparedFields() || !recursiveComparisonConfiguration.hasComparedTypes())
        return false;
      FieldLocation fieldLocation = dualValue.fieldLocation;
      return dualValue.hasAncestor(ancestor -> ancestor.sameValues(dualValue)
                                               // following the cycle can still lead to a compared field, ex: neighbour.neighbour
                                               // can be the root object when comparing neighbour.neighbour.name. This stops at
                                               // some point as the location gets longer, unless it is the same as the ancestor's
                                               // one (indexes are not part of it), ex: a list containing itself.
                                               && (ancestor.fieldLocation.exactlyMatches(fieldLocation)
                                                   || !recursiveComparisonConfiguration.isRelatedToAnyComparedField(fieldLocation))
                                               // the value was not compared the first time if it was not in a compared type
                                               && recursiveComparisonConfiguration.resolveToAnyComparedTypes(ancestor) == recursiveComparisonConfiguration.resolveToAnyComparedTypes(dualValue));
    }

    void addDifferenceIgnoringComparedTypes(DualValue dualValue, String description) {
      String customErrorMessage = getCustomErrorMessage(dualValue);
      ComparisonDifference comparisonDifference = new ComparisonDifference(dualValue, description, customErrorMessage);
      differences.add(comparisonDifference);
      visitedDualValues.registerComparisonDifference(dualValue, comparisonDifference,
                                                     recursiveComparisonConfiguration.hasFieldLocationSpecificConfiguration());
    }

    void addKeyDifference(DualValue parentDualValue, Object actualKey, Object expectedKey) {
      differences.add(new ComparisonKeyDifference(parentDualValue, actualKey, expectedKey));
    }

    public List<ComparisonDifference> getDifferences() {
      Collections.sort(differences);
      return differences;
    }

    public DualValue pickDualValueToCompare() {
      return dualValuesToCompare.removeFirst();
    }

    private void registerForComparison(DualValue dualValue) {
      dualValuesToCompare.addFirst(dualValue);
    }

    private void initDualValuesToCompare(DualValue dualValue) {
      // We must check compared fields existence only once and at the root level, if we don't as we use the recursive
      // comparison to compare unordered collection elements, we would check the compared fields at the wrong level.
      if (dualValue.fieldLocation.isRoot() && recursiveComparisonConfiguration.someComparedFieldsWereSpecified()
          && !dualValue.isKeyMapDualValue()) {
        recursiveComparisonConfiguration.checkComparedFieldsExist(dualValue.actual);
      }
      if (recursiveComparisonConfiguration.shouldNotEvaluate(dualValue)) return;
      registerForComparison(dualValue);
    }

    private String getCustomErrorMessage(DualValue dualValue) {
      String fieldName = dualValue.getConcatenatedPath();
      // field custom messages take precedence over type messages
      if (recursiveComparisonConfiguration.hasCustomMessageForField(fieldName)) {
        return recursiveComparisonConfiguration.getMessageForField(fieldName);
      }

      Class<?> fieldType = null;
      if (dualValue.actual != null) {
        fieldType = dualValue.actual.getClass();
      } else if (dualValue.expected != null) {
        fieldType = dualValue.expected.getClass();
      }

      if (fieldType != null && recursiveComparisonConfiguration.hasCustomMessageForType(fieldType)) {
        return recursiveComparisonConfiguration.getMessageForType(fieldType);
      }

      return null;
    }

    String toStringOf(Object value) {
      return recursiveComparisonConfiguration.getRepresentation().toStringOf(value);
    }
  }

  /**
   * Compare two objects for differences by doing a 'deep' comparison. This will traverse the
   * Object graph and perform either a field-by-field comparison on each
   * object (if not .equals() method has been overridden from Object), or it
   * will call the customized .equals() method if it exists.
   * <p>
   * This method handles cycles correctly, for example A-&gt;B-&gt;C-&gt;A.
   * Suppose a1 and a2 are two separate instances of the A with the same values
   * for all fields on A, B, and C. Then a1.deepEquals(a2) will return an empty list. It
   * uses cycle detection storing visited objects in a Set to prevent endless
   * loops.
   *
   * @param actual                           Object one to compare
   * @param expected                         Object two to compare
   * @param recursiveComparisonConfiguration the recursive comparison configuration
   * @return the list of differences found or an empty list if objects are equivalent.
   * Equivalent means that all field values of both sub-graphs are the same,
   * either at the field level or via the respectively encountered overridden
   * .equals() methods during traversal.
   */
  public List<ComparisonDifference> determineDifferences(Object actual, Object expected,
                                                         RecursiveComparisonConfiguration recursiveComparisonConfiguration) {
    DualValue rootDualValue = rootDualValue(actual, expected);
    if (recursiveComparisonConfiguration.isInStrictTypeCheckingMode() && typesDiffer(rootDualValue)) {
      return list(typeDifference(rootDualValue));
    }
    return determineDifferences(rootDualValue, new VisitedDualValues(), recursiveComparisonConfiguration);
  }

  private static ComparisonDifference typeDifference(DualValue dualValue) {
    String detail = STRICT_TYPE_ERROR.formatted(dualValue.getActualTypeDescription(), dualValue.getExpectedTypeDescription());
    return new ComparisonDifference(dualValue, detail);
  }

  // TODO keep track of ignored fields in an RecursiveComparisonExecution class ?

  private static boolean hasNoDifferences(DualValue dualValue, ComparisonState comparisonState) {
    var differences = determineDifferences(dualValue, comparisonState.visitedDualValues,
                                           comparisonState.recursiveComparisonConfiguration);
    return differences.isEmpty();
  }

  private static List<ComparisonDifference> determineDifferences(DualValue dualValue,
                                                                 VisitedDualValues visitedDualValues,
                                                                 RecursiveComparisonConfiguration recursiveComparisonConfiguration) {
    ComparisonState comparisonState = new ComparisonState(visitedDualValues, recursiveComparisonConfiguration);
    comparisonState.initDualValuesToCompare(dualValue);

    while (!comparisonState.dualValuesToCompare.isEmpty()) {

      dualValue = comparisonState.pickDualValueToCompare();
      // if we have already visited the dual value, no need to compute the comparison differences again, this also avoid cycles
      Optional<Set<ComparisonDifference>> comparisonDifferences = comparisonState.visitedDualValues.getRegisteredComparisonDifferencesOf(
                                                                                                                                         dualValue,
                                                                                                                                         recursiveComparisonConfiguration.hasFieldLocationSpecificConfiguration());
      if (comparisonDifferences.isPresent()) {
        if (!comparisonDifferences.get().isEmpty()) {
          comparisonState.addDifference(dualValue, "already visited node but now location is: " + dualValue.fieldLocation);
        }
        continue;
      }
      if (comparisonState.isInUntrackedCycle(dualValue)) continue;

      // first time we evaluate this dual value, perform the usual recursive comparison from there
      // visited dual values are tracked to avoid cycle
      if (recursiveComparisonConfiguration.someComparedFieldsWereSpecified()) {
        // only track dual values if their field location is a compared field or a child of one that could have cycles,
        // before we get to a compared field, tracking dual values is wrong, ex: given a person root object with a
        // neighbour.neighbour field that cycles back to itself, and we compare neighbour.neighbour.name, if we track
        // visited all dual values, we would not introspect neighbour.neighbour as it was already visited as root.
        if (recursiveComparisonConfiguration.isOrIsChildOfAnyComparedFields(dualValue.fieldLocation)
            && dualValue.hasPotentialCyclingValues()) {
          comparisonState.visitedDualValues.registerVisitedDualValue(dualValue);
        }
      } else if (dualValue.hasPotentialCyclingValues()) {
        comparisonState.visitedDualValues.registerVisitedDualValue(dualValue);
      }

      // Custom comparators take precedence over all other types of comparison
      if (recursiveComparisonConfiguration.hasCustomComparator(dualValue)) {
        if (!areDualValueEqual(dualValue, recursiveComparisonConfiguration)) comparisonState.addDifference(dualValue);
        // since we used a custom comparator we don't need to inspect the nested fields any further
        continue;
      }

      if (dualValue.actual == dualValue.expected) continue;

      if (recursiveComparisonConfiguration.isTreatingNullAndEmptyIterablesAsEqualEnabled()
          && (dualValue.actual == null || dualValue.isActualAnIterable())
          && (dualValue.expected == null || dualValue.isExpectedAnIterable())
          && isNullOrEmpty((Iterable<?>) dualValue.actual)
          && isNullOrEmpty((Iterable<?>) dualValue.expected)) {
        // we know one of the value is not null since actualFieldValue != expectedFieldValue and is an iterable
        // if the other value is null, we can't know if it was an iterable, we just assume so, this is true if actual
        // and expected root values had the same type, but could be false if the types are different and both have a
        // field with the same name but the field type is not an iterable in one of them.
        // TODO add type to introspection strategy ?
        continue;
      }

      if (dualValue.actual == null || dualValue.expected == null) {
        // one of the value is null while the other is not as we already know that actualFieldValue != expectedFieldValue
        comparisonState.addDifference(dualValue);
        continue;
      }

      if (dualValue.hasProxyAndNonProxyValue()) {
        throw new IllegalArgumentException("can't compare a proxied value with a non proxied one: %s".formatted(dualValue.valuesDescription()));
      }

      if (dualValue.isActualAnEnum() || dualValue.isExpectedAnEnum()) {
        compareAsEnums(dualValue, comparisonState, recursiveComparisonConfiguration);
        continue;
      }

      if (dualValue.isExpectedAThrowable()) {
        compareAsThrowables(dualValue, comparisonState);
        continue;
      }
      // TODO move hasFieldTypesDifference check into each compareXXX

      if (dualValue.isExpectedAnArray()) {
        if (!dualValue.isActualAnArray()) {
          // at the moment we only allow comparing arrays with arrays, but we might allow comparing to collections later on
          // but only if we are not in strict type mode.
          comparisonState.addDifference(dualValue, differentTypeErrorMessage(dualValue, "an array"));
          continue;
        }
        if (recursiveComparisonConfiguration.shouldIgnoreArrayOrder()) {
          compareUnorderedArrays(dualValue, comparisonState);
        } else {
          compareArrays(dualValue, comparisonState);
        }
        continue;
      }

      // we compare ordered collections specifically as to be matching, each pair of elements at a given index must match.
      // concretely we compare: (col1[0] vs col2[0]), (col1[1] vs col2[1])...(col1[n] vs col2[n])
      if (dualValue.isExpectedAnOrderedCollection()
          && !recursiveComparisonConfiguration.shouldIgnoreCollectionOrder(dualValue.fieldLocation)) {
        compareOrderedCollections(dualValue, comparisonState);
        continue;
      }

      if (dualValue.isExpectedAnIterable()) {
        compareUnorderedIterables(dualValue, comparisonState);
        continue;
      }

      if (dualValue.isExpectedAnOptional()) {
        compareOptional(dualValue, comparisonState);
        continue;
      }

      // Compare two SortedMaps taking advantage of the fact that these Maps can be compared in O(N) time due to their ordering
      if (dualValue.isExpectedASortedMap()) {
        compareSortedMap(dualValue, comparisonState);
        continue;
      }

      // Compare two Unordered Maps. This is a slightly more expensive comparison because order cannot be assumed, therefore a
      // temporary Map must be created, however the comparison still runs in O(N) time.
      if (dualValue.isExpectedAMap()) {
        compareUnorderedMap(dualValue, comparisonState);
        continue;
      }

      // compare Atomic types by value manually as they are container type, and we can't use introspection in java 17+
      if (dualValue.isExpectedAnAtomicBoolean()) {
        compareAtomicBoolean(dualValue, comparisonState);
        continue;
      }
      if (dualValue.isExpectedAnAtomicInteger()) {
        compareAtomicInteger(dualValue, comparisonState);
        continue;
      }
      if (dualValue.isExpectedAnAtomicIntegerArray()) {
        compareAtomicIntegerArray(dualValue, comparisonState);
        continue;
      }
      if (dualValue.isExpectedAnAtomicLong()) {
        compareAtomicLong(dualValue, comparisonState);
        continue;
      }
      if (dualValue.isExpectedAnAtomicLongArray()) {
        compareAtomicLongArray(dualValue, comparisonState);
        continue;
      }
      if (dualValue.isExpectedAnAtomicReference()) {
        compareAtomicReference(dualValue, comparisonState);
        continue;
      }
      if (dualValue.isExpectedAnAtomicReferenceArray()) {
        compareAtomicReferenceArray(dualValue, comparisonState);
        continue;
      }

      // Taking expected as the reference, we have checked all java special cases (containers, enum, ...)
      // If both actual and expected are java types, we compare them with equals because we need to compare values
      // at some point (and we can't introspect java types anymore since Java 17).
      boolean javaTypesOnly = dualValue.isActualJavaType() && dualValue.isExpectedJavaType();
      if (javaTypesOnly) {
        if (!deepEquals(dualValue.actual, dualValue.expected)) {
          String description = dualValue.getActualTypeDescription().equals(dualValue.getExpectedTypeDescription())
              ? "Actual and expected value are both java types (%s) and thus were compared to with equals".formatted(dualValue.getActualTypeDescription())
              : "Actual and expected value are both java types (%s and %s) and thus were compared to with actual equals method".formatted(dualValue.getActualTypeDescription(),
                                                                                                                                          dualValue.getExpectedTypeDescription());
          comparisonState.addDifference(dualValue, description);
        }
        continue;
      }
      // If either actual or expected is a java types and the other is not, we compare them with equals since we
      // can't introspect java types (it's the best we can at this point).
      boolean oneJavaType = dualValue.isActualJavaType() || dualValue.isExpectedJavaType();
      if (oneJavaType && !dualValue.actual.equals(dualValue.expected)) {
        String description = dualValue.isActualJavaType()
            ? "Actual was compared to expected with equals because it is a java type (%s) and expected is not (%s)".formatted(dualValue.getActualTypeDescription(),
                                                                                                                              dualValue.getExpectedTypeDescription())
            : "Actual was compared to expected with equals because expected is a java type (%s) and actual is not (%s)".formatted(dualValue.getExpectedTypeDescription(),
                                                                                                                                  dualValue.getActualTypeDescription());
        comparisonState.addDifference(dualValue, description);
        continue;
      }
      // both actual and expected are not java types, we compare them recursively unless we were told to use equals
      boolean shouldHonorOverriddenEquals = recursiveComparisonConfiguration.shouldHonorOverriddenEquals(dualValue);
      if (shouldHonorOverriddenEquals && hasOverriddenEquals(dualValue.actual.getClass())) {
        if (!dualValue.actual.equals(dualValue.expected)) {
          comparisonState.addDifference(dualValue,
                                        "Actual was compared to expected with equals as the recursive comparison was configured to do so.");
        }
        continue;
      }

      if (recursiveComparisonConfiguration.isInStrictTypeCheckingMode() && typesDiffer(dualValue)) {
        comparisonState.addDifference(typeDifference(dualValue));
        continue;
      }

      Set<String> actualChildrenNodeNamesToCompare = recursiveComparisonConfiguration.getActualChildrenNodeNamesToCompare(dualValue);
      if (reportActualHasMissingOrExtraFields(dualValue, actualChildrenNodeNamesToCompare, comparisonState)) {
        if (!recursiveComparisonConfiguration.hasComparedTypes()) continue;
        // the difference on this node may have been dropped as it is not on a compared type, in that case we still
        // need to compare the children existing in both actual and expected as they might be of a compared type.
        // ex: we compare strings of Person and Giant (inherits Person and has an additional height field),
        // the comparison drops the Person/Giant difference (the height field) because we only compare strings,
        // but they have string fields we need to compare them
        var expectedChildrenNodeNames = recursiveComparisonConfiguration.getChildrenNodeNamesOf(dualValue.expected);
        actualChildrenNodeNamesToCompare = new HashSet<>(actualChildrenNodeNamesToCompare);
        actualChildrenNodeNamesToCompare.retainAll(expectedChildrenNodeNames);
      }
      // compare actual and expected nodes
      for (String nodeNameToCompare : actualChildrenNodeNamesToCompare) {
        var nodeDualValue = new DualValue(dualValue.fieldLocation.field(nodeNameToCompare),
                                          recursiveComparisonConfiguration.getValue(nodeNameToCompare, dualValue.actual),
                                          recursiveComparisonConfiguration.getValue(nodeNameToCompare, dualValue.expected),
                                          dualValue);
        comparisonState.registerForComparison(nodeDualValue);
      }
    }
    return comparisonState.getDifferences();
  }

  private static boolean reportActualHasMissingOrExtraFields(DualValue dualValue, Set<String> actualChildrenNodeNamesToCompare,
                                                             ComparisonState comparisonState) {
    RecursiveComparisonConfiguration recursiveComparisonConfiguration = comparisonState.recursiveComparisonConfiguration;
    if (typesDiffer(dualValue)) {
      // check missing or extra actual fields, to do so, we get actual ignored fields, remove them from expected
      // fields and see if there are any differences.
      Set<String> actualChildrenNodesNames = recursiveComparisonConfiguration.getChildrenNodeNamesOf(dualValue.actual);
      Set<String> actualIgnoredChildrenNodesNames = removeAll(actualChildrenNodesNames, actualChildrenNodeNamesToCompare);
      Set<String> expectedChildrenNodesNames = recursiveComparisonConfiguration.getChildrenNodeNamesOf(dualValue.expected);
      Set<String> expectedChildrenNodesNamesToCompare = removeAll(expectedChildrenNodesNames, actualIgnoredChildrenNodesNames);
      // if we have compared fields, we should only check they are in expected and ignore extra expected fields
      if (recursiveComparisonConfiguration.hasComparedFields()) {
        if (!expectedChildrenNodesNamesToCompare.containsAll(actualChildrenNodeNamesToCompare)) {
          Set<String> actualNodesNamesNotInExpected = removeAll(actualChildrenNodeNamesToCompare,
                                                                expectedChildrenNodesNamesToCompare);
          if (recursiveComparisonConfiguration.hasComparedTypes()) {
            // with compared types, getActualChildrenNodeNamesToCompare returns all the actual fields including the ignored ones
            actualNodesNamesNotInExpected.removeIf(name -> recursiveComparisonConfiguration.shouldIgnoreField(dualValue, name));
            if (!recursiveComparisonConfiguration.resolveToAnyComparedTypes(dualValue)) {
              // for the same reason, actual fields were not restricted to the compared ones, only report these
              actualNodesNamesNotInExpected.removeIf(name -> !recursiveComparisonConfiguration.isRelatedToAnyComparedField(dualValue.fieldLocation.field(name)));
            }
          }
          if (!actualNodesNamesNotInExpected.isEmpty()) {
            comparisonState.addDifference(dualValue, EXTRA_ACTUAL_FIELDS.formatted(actualNodesNamesNotInExpected));
          }
          return true;
        }
        // all good, we ignore extra expected fields, which means we only check actual compared fields
        expectedChildrenNodesNamesToCompare = actualChildrenNodeNamesToCompare;
      }

      if (!expectedChildrenNodesNamesToCompare.equals(actualChildrenNodeNamesToCompare)) {
        // report expected nodes not in actual
        Set<String> expectedNodesNamesNotInActual = newHashSet(expectedChildrenNodesNamesToCompare);
        expectedNodesNamesNotInActual.removeAll(actualChildrenNodeNamesToCompare);
        // report extra nodes in actual
        Set<String> actualNodesNamesNotInExpected = newHashSet(actualChildrenNodeNamesToCompare);
        actualNodesNamesNotInExpected.removeAll(expectedChildrenNodesNamesToCompare);
        if (!expectedNodesNamesNotInActual.isEmpty() && !actualNodesNamesNotInExpected.isEmpty()) {
          comparisonState.addDifference(dualValue, MISSING_AND_EXTRA_ACTUAL_FIELDS.formatted(expectedNodesNamesNotInActual,
                                                                                             actualNodesNamesNotInExpected));
        } else if (!expectedNodesNamesNotInActual.isEmpty()) {
          comparisonState.addDifference(dualValue, MISSING_ACTUAL_FIELDS.formatted(expectedNodesNamesNotInActual));
          return true;
        } else if (!actualNodesNamesNotInExpected.isEmpty()) {
          comparisonState.addDifference(dualValue, EXTRA_ACTUAL_FIELDS.formatted(actualNodesNamesNotInExpected));
        }
        return true;
      }
    }
    return false;
  }

  // avoid comparing enum recursively since they contain static fields which are ignored in recursive comparison
  // this would make different field enum value to be considered the same!
  private static void compareAsEnums(final DualValue dualValue, ComparisonState comparisonState,
                                     RecursiveComparisonConfiguration recursiveComparisonConfiguration) {
    if (recursiveComparisonConfiguration.isInStrictTypeCheckingMode()) {
      // use == to check that both actual and expected values and types are the same
      if (dualValue.actual != dualValue.expected) comparisonState.addDifference(dualValue);
      return;
    }
    if (dualValue.isActualAnEnum() && dualValue.isExpectedAnEnum()) {
      Enum<?> expectedEnum = (Enum<?>) dualValue.expected;
      Enum<?> actualEnum = (Enum<?>) dualValue.actual;
      // we must only compare actual and expected enum by value but not by type
      if (!actualEnum.name().equals(expectedEnum.name())) comparisonState.addDifference(dualValue);
      return;
    }
    if (!recursiveComparisonConfiguration.isComparingEnumAgainstStringAllowed()) {
      // either actual or expected is not an enum, not ok as we haven't allowed comparing enums to string fields
      enumComparedToDifferentTypeError(dualValue, comparisonState);
      return;
    }
    if (dualValue.isExpectedAnEnum() && dualValue.actual instanceof String) {
      Enum<?> expectedEnum = (Enum<?>) dualValue.expected;
      if (!expectedEnum.name().equals(dualValue.actual.toString())) comparisonState.addDifference(dualValue);
      return;
    }
    if (dualValue.isActualAnEnum() && dualValue.expected instanceof String) {
      Enum<?> actualEnum = (Enum<?>) dualValue.actual;
      if (!actualEnum.name().equals(dualValue.expected.toString())) comparisonState.addDifference(dualValue);
      return;
    }
    // either actual or expected is not an enum and the other type is not a string so invalid type
    enumComparedToDifferentTypeError(dualValue, comparisonState);
  }

  private static void enumComparedToDifferentTypeError(DualValue dualValue, ComparisonState comparisonState) {
    String typeErrorMessage = dualValue.isExpectedAnEnum()
        ? differentTypeErrorMessage(dualValue, "an enum")
        : ACTUAL_IS_AN_ENUM_WHILE_EXPECTED_IS_NOT.formatted(dualValue.getExpectedTypeDescription());
    comparisonState.addDifference(dualValue, typeErrorMessage);
  }

  private static void compareAsThrowables(final DualValue dualValue, ComparisonState comparisonState) {
    if (!dualValue.isActualAThrowable()) {
      comparisonState.addDifference(dualValue, actualFieldTypeDifferentFromExpectedErrorMessage(dualValue));
      return;
    }
    Throwable actual = (Throwable) dualValue.actual;
    Throwable expected = (Throwable) dualValue.expected;
    Class<? extends Throwable> actualClass = actual.getClass();
    Class<? extends Throwable> expectedClass = expected.getClass();
    if (comparisonState.recursiveComparisonConfiguration.isInStrictTypeCheckingMode()) {
      if (!actualClass.equals(expectedClass)) {
        comparisonState.addDifference(dualValue, differentTypeMessage(actualClass, expectedClass));
        return;
      }
    }
    if (!expectedClass.isAssignableFrom(actualClass)) {
      comparisonState.addDifference(dualValue, differentTypeMessage(actualClass, expectedClass));
      return;
    }

    comparisonState.registerForComparison(new DualValue(dualValue.fieldLocation.field("detailMessage"),
                                                        actual.getMessage(), expected.getMessage(), dualValue));
    comparisonState.registerForComparison(new DualValue(dualValue.fieldLocation.field("cause"),
                                                        actual.getCause(), expected.getCause(), dualValue));
    comparisonState.registerForComparison(new DualValue(dualValue.fieldLocation.field("suppressed"),
                                                        actual.getSuppressed(), expected.getSuppressed(), dualValue));
  }

  private static String differentTypeMessage(Class<? extends Throwable> actualClass, Class<? extends Throwable> expectedClass) {
    return "actual is a %s but expected is not (%s)".formatted(actualClass.getName(), expectedClass.getName());
  }

  private static void compareArrays(DualValue dualValue, ComparisonState comparisonState) {
    int actualArrayLength = Array.getLength(dualValue.actual);
    int expectedArrayLength = Array.getLength(dualValue.expected);
    if (actualArrayLength != expectedArrayLength) {
      String description = DIFFERENT_SIZE_ERROR.formatted("arrays", actualArrayLength, expectedArrayLength);
      if (comparisonState.comparesOnlySomeElementsOf(dualValue)) {
        compareOrderedElementsOfDifferentSizes(dualValue, asList(dualValue.actual, actualArrayLength),
                                               asList(dualValue.expected, expectedArrayLength), description, comparisonState);
      } else {
        comparisonState.addDifference(dualValue, description);
      }
      // no need to inspect elements, arrays are not equal as they don't have the same size
      return;
    }
    // register each pair of actual/expected elements for recursive comparison
    FieldLocation arrayFieldLocation = dualValue.fieldLocation;
    for (int i = 0; i < actualArrayLength; i++) {
      Object actualElement = Array.get(dualValue.actual, i);
      Object expectedElement = Array.get(dualValue.expected, i);
      FieldLocation elementFieldLocation = arrayFieldLocation.field("[%d]".formatted(i));
      comparisonState.registerForComparison(new DualValue(elementFieldLocation, actualElement, expectedElement, dualValue));
    }
  }

  private static void compareUnorderedArrays(DualValue dualValue, ComparisonState comparisonState) {
    int actualArrayLength = Array.getLength(dualValue.actual);
    int expectedArrayLength = Array.getLength(dualValue.expected);
    if (comparisonState.comparesOnlySomeElementsOf(dualValue)) {
      compareUnorderedElementsToCompare(dualValue, asList(dualValue.actual, actualArrayLength),
                                        asList(dualValue.expected, expectedArrayLength), comparisonState);
      return;
    }
    if (actualArrayLength != expectedArrayLength) {
      comparisonState.addDifference(dualValue, DIFFERENT_SIZE_ERROR.formatted("arrays", actualArrayLength, expectedArrayLength));
      // no need to inspect elements, arrays are not equal as they don't have the same size
      return;
    }
    // convert to iterables to reuse the compared unordered iterables algorithm
    Iterable<Object> actual = asList(dualValue.actual, actualArrayLength);
    Iterable<Object> expected = asList(dualValue.expected, expectedArrayLength);
    doCompareUnorderedIterables(dualValue, actual, expected, comparisonState);
  }

  private static List<Object> asList(Object array, int arrayLength) {
    List<Object> list = new ArrayList<>(arrayLength);
    for (int i = 0; i < arrayLength; i++) {
      list.add(Array.get(array, i));
    }
    return list;
  }

  /*
   * Deeply compare two Collections that must be same length and in same order.
   */
  private static void compareOrderedCollections(DualValue dualValue, ComparisonState comparisonState) {
    if (!dualValue.isActualAnOrderedCollection()) {
      // at the moment if expected is an ordered collection then actual should also be one
      comparisonState.addDifference(dualValue, ACTUAL_NOT_ORDERED_COLLECTION.formatted(dualValue.getActualTypeDescription()));
      return;
    }

    Collection<?> actualCollection = (Collection<?>) dualValue.actual;
    Collection<?> expectedCollection = (Collection<?>) dualValue.expected;
    if (actualCollection.size() != expectedCollection.size()) {
      String description = DIFFERENT_SIZE_ERROR.formatted("collections", actualCollection.size(), expectedCollection.size());
      if (comparisonState.comparesOnlySomeElementsOf(dualValue)) {
        compareOrderedElementsOfDifferentSizes(dualValue, new ArrayList<>(actualCollection), new ArrayList<>(expectedCollection),
                                               description, comparisonState);
      } else {
        comparisonState.addDifference(dualValue, description);
      }
      // no need to inspect elements, arrays are not equal as they don't have the same size
      return;
    }
    // register a pair of elements with same index for later comparison as we compare elements in order
    Iterator<?> expectedIterator = expectedCollection.iterator();
    int i = 0;
    for (Object element : actualCollection) {
      FieldLocation elementFieldLocation = dualValue.fieldLocation.field("[%d]".formatted(i));
      DualValue elementDualValue = new DualValue(elementFieldLocation, element, expectedIterator.next(), dualValue);
      comparisonState.registerForComparison(elementDualValue);
      i++;
    }
  }

  /// Compares ordered collections or arrays of different sizes when only some of their elements have to be compared (see
  /// [ComparisonState#comparesOnlySomeElementsOf(DualValue)]), otherwise the different size is a difference by itself.
  ///
  /// This is done in two steps:
  /// 1. Elements with the same index are registered to be compared, differences not on a compared type are dropped later on.
  /// 2. The extra elements of the longest container have no counterpart, the different size is reported if at least one of them
  ///    is of a compared type.
  ///
  /// For example, when comparing only `Person`:
  /// - `[joe, 1]` and `[joe]` match: the extra `1` is not a `Person`
  /// - `[joe]` and `[joe, ann]` don't match: the extra `ann` is a `Person`
  /// - `[joe, 1]` and `[jim]` don't match: `joe` and `jim` have the same index but are different
  /// - `[1, joe]` and `[joe]` don't match: they have the same `Person` but not at the same index, so `joe` is an extra element
  ///
  /// Only the type of the extra elements is checked, not their fields: when comparing only `String`, an extra `Dog` is not a
  /// difference even if its breed is a `String`.
  private static void compareOrderedElementsOfDifferentSizes(DualValue dualValue, List<?> actual, List<?> expected,
                                                             String differentSizeDescription, ComparisonState comparisonState) {
    int commonSize = Math.min(actual.size(), expected.size());
    for (int i = 0; i < commonSize; i++) {
      FieldLocation elementFieldLocation = dualValue.fieldLocation.field("[%d]".formatted(i));
      comparisonState.registerForComparison(new DualValue(elementFieldLocation, actual.get(i), expected.get(i), dualValue));
    }
    List<?> longest = actual.size() > expected.size() ? actual : expected;
    if (longest.stream().skip(commonSize).anyMatch(element -> comparisonState.isOfComparedType(element, dualValue))) {
      // addDifference would drop the difference as the container is not of a compared type
      comparisonState.addContainerDifference(dualValue, differentSizeDescription);
    }
  }

  private static String differentTypeErrorMessage(DualValue dualValue, String expectedTypeDescription) {
    return DIFFERENT_ACTUAL_AND_EXPECTED_FIELD_TYPES.formatted(expectedTypeDescription, dualValue.getActualTypeDescription());
  }

  private static String actualFieldTypeDifferentFromExpectedErrorMessage(DualValue dualValue) {
    return ACTUAL_FIELD_TYPE_DIFFERENT_FROM_EXPECTED_FIELD_TYPE.formatted(dualValue.getActualTypeDescription(),
                                                                          dualValue.getExpectedTypeDescription());
  }

  private static void compareUnorderedIterables(DualValue dualValue, ComparisonState comparisonState) {
    if (!dualValue.isActualAnIterable()) {
      // at the moment we only compare iterable with iterables (but we might allow arrays too)
      comparisonState.addDifference(dualValue, differentTypeErrorMessage(dualValue, "an iterable"));
      return;
    }
    Iterable<?> actual = (Iterable<?>) dualValue.actual;
    Iterable<?> expected = (Iterable<?>) dualValue.expected;
    if (comparisonState.comparesOnlySomeElementsOf(dualValue)) {
      compareUnorderedElementsToCompare(dualValue, stream(actual.spliterator(), false).collect(toList()),
                                        stream(expected.spliterator(), false).collect(toList()), comparisonState);
      return;
    }
    int actualSize = sizeOf(actual);
    int expectedSize = sizeOf(expected);
    if (actualSize != expectedSize) {
      comparisonState.addDifference(dualValue, DIFFERENT_SIZE_ERROR.formatted("collections", actualSize, expectedSize));
      // no need to inspect elements, iterables are not equal as they don't have the same size
      return;
    }
    doCompareUnorderedIterables(dualValue, actual, expected, comparisonState);
  }

  /// Compares elements in any order when only some of them have to be compared (see
  /// [ComparisonState#comparesOnlySomeElementsOf(DualValue)]).
  ///
  /// Elements are matched one to one in three passes:
  /// 1. Elements of the compared types: each of them must have a match, in actual and in expected.
  /// 2. Other elements of the same class: they are not compared but can have fields of compared types. This pass and the next one
  ///    are only done if actual and expected have the same size, otherwise some elements can't have a match.
  /// 3. Remaining elements, whatever their class.
  ///
  /// For example, when comparing only `Person`:
  /// - `{joe, 1}` and `{joe}` match: only `joe` needs a match
  /// - `{joe, 1}` and `{2, joe}` match: the difference between `1` and `2` is ignored
  /// - `{joe, 1}` and `{joe, ann}` don't match: `ann` has no match in the first pass
  ///
  /// Two elements match if they have no difference on a compared type, even if they are unrelated. For example, let's compare
  /// only `String` with these dogs:
  /// ```java
  /// class Dog {
  ///   String breed;
  /// }
  /// 
  /// Dog akita = new Dog("Akita");
  /// Dog boxer = new Dog("Boxer");
  /// ```
  /// `1` matches `boxer`: they differ, but this is a difference on an `Integer` so it is ignored, and the breed of `boxer` is not
  /// compared as `1` has no breed. For the same reason `akita` matches `2`.
  ///
  /// This is why several passes are needed: `{1, akita}` and `{2, boxer}` must not match as the breeds differ, but they would if
  /// `1` was matched with `boxer` and `akita` with `2`. Matching first the elements of the same class, `1` with `2`, leaves
  /// `akita` with `boxer` and their breeds are compared.
  ///
  /// Within a pass, an element can still match several others, [ElementsMatcher] makes sure that the result does not depend on
  /// the order of the elements.
  private static void compareUnorderedElementsToCompare(DualValue dualValue, List<?> actual, List<?> expected,
                                                        ComparisonState comparisonState) {
    BiPredicate<Object, Object> elementsMatch = (actualElement, expectedElement) -> elementsMatch(actualElement, expectedElement,
                                                                                                  dualValue, comparisonState);
    // start with the elements of compared types as they must have a match
    BitSet actualOfComparedTypes = indexesOfComparedTypes(actual, dualValue, comparisonState);
    BitSet expectedOfComparedTypes = indexesOfComparedTypes(expected, dualValue, comparisonState);
    var matcher = new ElementsMatcher(actual, expected, elementsMatch);
    matcher.match(actualOfComparedTypes, expectedOfComparedTypes);
    List<Object> unmatchedActual = matcher.unmatchedActual(actualOfComparedTypes);
    List<Object> unmatchedExpected = matcher.unmatchedExpected(expectedOfComparedTypes);

    if (unmatchedActual.isEmpty() && unmatchedExpected.isEmpty() && actual.size() == expected.size()) {
      // The other elements can have fields of compared types. Match first the ones of the same class, otherwise unrelated
      // elements could hide a difference, ex: when comparing only strings, {1, akita} would match {2, boxer} by matching 1 with
      // boxer and akita with 2.
      List<Object> otherActual = matcher.unmatchedActual(allIndexes(actual));
      List<Object> otherExpected = matcher.unmatchedExpected(allIndexes(expected));
      for (boolean sameClass : new boolean[] { true, false }) {
        BitSet actualToMatch = allIndexes(otherActual);
        BitSet expectedToMatch = allIndexes(otherExpected);
        var otherMatcher = new ElementsMatcher(otherActual, otherExpected,
                                               (actualElement, expectedElement) -> haveSameClass(actualElement,
                                                                                                 expectedElement) == sameClass
                                                                                   && elementsMatch.test(actualElement,
                                                                                                         expectedElement));
        otherMatcher.match(actualToMatch, expectedToMatch);
        otherActual = otherMatcher.unmatchedActual(actualToMatch);
        otherExpected = otherMatcher.unmatchedExpected(expectedToMatch);
      }
      unmatchedExpected = otherExpected;
    }

    if (!unmatchedExpected.isEmpty()) {
      addUnmatchedExpectedElementsDifference(dualValue, actual, unmatchedExpected, comparisonState);
    } else if (!unmatchedActual.isEmpty()) {
      comparisonState.addContainerDifference(dualValue,
                                             UNMATCHED_ACTUAL_ELEMENTS_ERROR.formatted(comparisonState.toStringOf(unmatchedActual)));
    }
  }

  private static BitSet allIndexes(List<?> elements) {
    BitSet indexes = new BitSet();
    indexes.set(0, elements.size());
    return indexes;
  }

  private static boolean haveSameClass(Object actual, Object expected) {
    if (actual == null || expected == null) return actual == expected;
    return actual.getClass() == expected.getClass();
  }

  private static BitSet indexesOfComparedTypes(List<?> elements, DualValue container, ComparisonState comparisonState) {
    return IntStream.range(0, elements.size())
                    .filter(i -> comparisonState.isOfComparedType(elements.get(i), container))
                    .collect(BitSet::new, BitSet::set, BitSet::or);
  }

  /// Returns true if the given elements of unordered containers have no difference on a compared type.
  ///
  /// As for fields, the type of actual tells if a pair of elements is compared, expected can be of another type. This is not
  /// enough when only expected is of a compared type: since the differences would be ignored, any actual element would match it.
  /// In that case the elements are inverted so that the type of expected is used instead.
  ///
  /// For example, let's compare only `Person` with these classes:
  /// ```java
  /// class Person {
  ///   String name;
  /// }
  /// 
  /// class PersonDto {
  ///   String name;
  /// }
  /// 
  /// class Giant extends Person {
  ///   double height;
  /// }
  /// ```
  /// - `Person("joe")` and `PersonDto("joe")` match, `Person("joe")` and `PersonDto("ann")` don't: actual is a `Person`, so the
  ///   pair is compared.
  /// - `1` and `Person("joe")` don't match: only expected is a `Person`, so we compare `Person("joe")` to `1`. Without inverting
  ///   them, `1` would match and hide that `joe` is missing.
  /// - `PersonDto("joe")` and `Person("joe")` match: they are inverted too, but they have the same fields.
  /// - `Giant("joe", 3.0)` and `Person("joe")` match: a `Giant` is a `Person` but its exact type is not compared, so differences
  ///   are ignored as for fields. They are not inverted, otherwise the additional `height` would be a difference.
  private static boolean elementsMatch(Object actual, Object expected, DualValue container, ComparisonState comparisonState) {
    FieldLocation fieldLocation = container.fieldLocation;
    if (actual != null && !comparisonState.isOfComparedType(actual, container)
        && comparisonState.isOfComparedType(expected, container)
        && !expected.getClass().isInstance(actual)) {
      // only expected is of a compared type, invert the elements to use its type
      return hasNoDifferences(new DualValue(fieldLocation, expected, actual, container), comparisonState);
    }
    return hasNoDifferences(new DualValue(fieldLocation, actual, expected, container), comparisonState);
  }

  private static void doCompareUnorderedIterables(DualValue dualValue, Iterable<?> actual, Iterable<?> expected,
                                                  ComparisonState comparisonState) {
    List<Object> expectedElementsNotFound = list();
    // speed up comparison by selecting actual elements matching expected hash code, note that the hash code might not be
    // relevant if fields used to compute it are ignored in the recursive comparison, it's a good heuristic though to check
    // the first actual elements that could match the expected one, worst case we compare all actual elements.
    // the map is built once before the loop so that actual elements removed via Iterator.remove() when matched stay
    // removed across iterations, ensuring one-to-one matching between actual and expected elements.
    Map<Integer, ? extends List<?>> actualElementsGroupedByHashCode = actualElementsGroupedByHashCode(actual);
    for (Object expectedElement : expected) {
      boolean expectedElementMatched = false;
      Integer expectedHash = Objects.hashCode(expectedElement);
      List<?> actualHashBucket = actualElementsGroupedByHashCode.get(expectedHash);
      if (actualHashBucket != null) {
        Iterator<?> actualIterator = actualHashBucket.iterator();
        expectedElementMatched = searchElementIn(actualIterator, expectedElement, dualValue, comparisonState);
        // found an element in actual matching expectedElement, remove it as it can't be used to match other expected elements
        if (expectedElementMatched) actualIterator.remove();
      }
      // It may be that expectedElement matches an actual element in a different hash bucket, to account for this, we check the
      // other actual elements for matches. This may result in O(n^2) complexity in the worst case.
      if (!expectedElementMatched) {
        for (Entry<Integer, ? extends List<?>> actualElementsEntry : actualElementsGroupedByHashCode.entrySet()) {
          // avoid checking the same bucket twice
          if (actualElementsEntry.getKey().equals(expectedHash)) continue;
          Iterator<?> actualElementsIterator = actualElementsEntry.getValue().iterator();
          expectedElementMatched = searchElementIn(actualElementsIterator, expectedElement, dualValue, comparisonState);
          if (expectedElementMatched) {
            // found an element in actual matching expectedElement, remove it as it can't be used to match other expected elements
            actualElementsIterator.remove();
            break;
          }
        }
        if (!expectedElementMatched) expectedElementsNotFound.add(expectedElement);
      }
    }
    if (!expectedElementsNotFound.isEmpty()) {
      addUnmatchedExpectedElementsDifference(dualValue, actual, expectedElementsNotFound, comparisonState);
    }
  }

  private static void addUnmatchedExpectedElementsDifference(DualValue dualValue, Iterable<?> actual, List<Object> unmatched,
                                                             ComparisonState comparisonState) {
    // actual can be a copy of dualValue.actual, for example arrays were converted to a list
    String type = (dualValue.actual instanceof Iterable ? dualValue.actual : actual).getClass().getSimpleName();
    String description = "The following expected elements were not matched in the actual %s:%n  %s".formatted(type,
                                                                                                              comparisonState.toStringOf(unmatched));
    comparisonState.addContainerDifference(dualValue, description);
    // TODO could improve the error by listing the actual elements not in expected but that would need
    // another double loop inverting actual and expected to find the actual elements not matched in expected
  }

  private static Map<Integer, ? extends List<?>> actualElementsGroupedByHashCode(Iterable<?> actual) {
    return stream(actual.spliterator(), false).collect(groupingBy(Objects::hashCode, toList()));
  }

  private static boolean searchElementIn(Iterator<?> actualIterator, Object expectedElement,
                                         DualValue dualValue, ComparisonState comparisonState) {
    while (actualIterator.hasNext()) {
      Object actualElement = actualIterator.next();
      // we need to get the currently visited dual values otherwise a cycle would cause an infinite recursion.
      FieldLocation fieldLocation = dualValue.fieldLocation;
      if (actualElement instanceof KeyValue actualKeyValue && expectedElement instanceof KeyValue expectedKeyValue) {
        Object actualKey = actualKeyValue.getKey();
        Object expectedKey = expectedKeyValue.getKey();
        var keyDualValue = new DualValue(fieldLocation, actualKey, expectedKey, dualValue, true);
        var keyFieldLocation = actualKey == null ? fieldLocation : fieldLocation.field(actualKey.toString());
        var valueDualValue = new DualValue(keyFieldLocation, actualKeyValue.value(), expectedKeyValue.value(), dualValue);
        if (hasNoDifferences(keyDualValue, comparisonState) && hasNoDifferences(valueDualValue, comparisonState))
          return true;
      } else {
        DualValue elementDualValue = new DualValue(fieldLocation, actualElement, expectedElement, dualValue);
        if (hasNoDifferences(elementDualValue, comparisonState)) return true;
      }
    }
    return false;
  }

  // TODO replace by ordered map
  private static void compareSortedMap(DualValue dualValue, ComparisonState comparisonState) {
    if (!dualValue.isActualASortedMap()) {
      // at the moment we only compare iterable with iterables (but we might allow arrays too)
      comparisonState.addDifference(dualValue, differentTypeErrorMessage(dualValue, "a sorted map"));
      return;
    }

    ComparedMaps comparedMaps = selectEntriesToCompare(dualValue, comparisonState);
    Map<?, ?> actualMap = comparedMaps.actual();
    Map<?, ?> expectedMap = comparedMaps.expected();

    List<KeyValue> actualKeyValues = actualMap.entrySet().stream().map(KeyValue::from).toList();
    List<KeyValue> expectedKeyValues = expectedMap.entrySet().stream().map(KeyValue::from).toList();
    int commonSize = Math.min(actualKeyValues.size(), expectedKeyValues.size());
    for (int i = 0; i < commonSize; i++) {
      KeyValue actualKeyValue = actualKeyValues.get(i);
      KeyValue expectedKeyValue = expectedKeyValues.get(i);
      Object actualKey = actualKeyValue.key();
      Object expectedKey = expectedKeyValue.key();
      // Match recursively keys before comparing their values
      DualValue keyDualValue = new DualValue(dualValue.fieldLocation, actualKey, expectedKey, dualValue, true);
      if (hasNoDifferences(keyDualValue, comparisonState)) {
        FieldLocation keyFieldLocation = keyFieldLocation(dualValue.fieldLocation, actualKey);
        comparisonState.registerForComparison(new DualValue(keyFieldLocation, actualKeyValue.value(),
                                                            expectedKeyValue.value(), dualValue));
      } else {
        comparisonState.addKeyDifference(dualValue, actualKey, expectedKey);
      }
    }
    for (int i = commonSize; i < actualKeyValues.size(); i++) {
      comparisonState.addKeyDifference(dualValue, actualKeyValues.get(i).key(), null);
    }
    for (int i = commonSize; i < expectedKeyValues.size(); i++) {
      comparisonState.addKeyDifference(dualValue, null, expectedKeyValues.get(i).key());
    }
  }

  private static void compareUnorderedMap(DualValue dualValue, ComparisonState comparisonState) {
    if (!dualValue.isActualAMap()) {
      comparisonState.addDifference(dualValue, differentTypeErrorMessage(dualValue, "a map"));
      return;
    }

    ComparedMaps comparedMaps = selectEntriesToCompare(dualValue, comparisonState);
    Map<?, ?> actualMap = comparedMaps.actual();
    Map<?, ?> expectedMap = comparedMaps.expected();

    StringBuilder diffMessage = new StringBuilder();
    if (actualMap.size() != expectedMap.size()) {
      // continue in order to show the maps differences in the error message
      List<?> expectedKeysNotInActual = getUnmatchedKeys(expectedMap.keySet(), actualMap.keySet(), dualValue, comparisonState);
      List<?> actualKeysNotInExpected = getUnmatchedKeys(actualMap.keySet(), expectedMap.keySet(), dualValue, comparisonState);
      boolean someExpectedKeysWereNotFoundInActual = !expectedKeysNotInActual.isEmpty();
      boolean someActualsKeysWereNotFoundInExpected = !actualKeysNotInExpected.isEmpty();
      if (someExpectedKeysWereNotFoundInActual || someActualsKeysWereNotFoundInExpected) {
        if (someExpectedKeysWereNotFoundInActual) {
          diffMessage.append("The following keys were not found in the actual map value:%n  %s%n".formatted(comparisonState.toStringOf(expectedKeysNotInActual)));
        }
        if (someActualsKeysWereNotFoundInExpected) {
          diffMessage.append("The following keys were present in the actual map value, but not in the expected map value:%n  %s".formatted(comparisonState.toStringOf(actualKeysNotInExpected)));
        }
        String errorDescription = DIFFERENT_SIZE_ERROR.formatted("maps", actualMap.size(), expectedMap.size());
        comparisonState.addContainerDifference(dualValue, "%s%n%s".formatted(errorDescription, diffMessage));
      }
      return;
    }

    // noinspection SimplifyStreamApiCallChains
    List<KeyValue> actualKeyValues = actualMap.entrySet().stream().map(KeyValue::from).collect(toList());
    List<KeyValue> expectedKeyValues = expectedMap.entrySet().stream().map(KeyValue::from).toList();

    List<Object> expectedElementsNotFound = list();
    RecursiveComparisonConfiguration configuration = comparisonState.recursiveComparisonConfiguration;
    if (configuration.hasFieldLocationSpecificConfiguration() || configuration.hasComparedTypes()) {
      compareUnorderedMapEntries(actualKeyValues, expectedKeyValues, dualValue, comparisonState, expectedElementsNotFound);
    } else {
      compareUnorderedMapEntriesByKey(actualKeyValues, expectedKeyValues, dualValue, comparisonState, expectedElementsNotFound);
    }
    if (!expectedElementsNotFound.isEmpty()) {
      String type = dualValue.actual.getClass().getSimpleName();
      String unmatchedEntries = comparisonState.toStringOf(expectedElementsNotFound);
      String description = "The following expected entries were not matched in the actual %s:%n  %s".formatted(type,
                                                                                                               unmatchedEntries);
      comparisonState.addContainerDifference(dualValue, description);
      // TODO could improve the error by listing the actual elements not in expected but that would need
      // another double loop inverting actual and expected to find the actual elements not matched in expected
    }
  }

  private static void compareUnorderedMapEntries(List<KeyValue> actualKeyValues, List<KeyValue> expectedKeyValues,
                                                 DualValue dualValue, ComparisonState comparisonState,
                                                 List<Object> expectedElementsNotFound) {
    var configuration = comparisonState.recursiveComparisonConfiguration;
    for (KeyValue expectedKeyValue : expectedKeyValues) {
      // equal keys are likely to match, trying them first avoids comparing recursively most of the pairs of keys
      moveEqualKeyFirst(actualKeyValues, expectedKeyValue.key());
      List<ComparisonDifference> allKeyDifferences = new ArrayList<>();
      List<ComparisonDifference> valueDifferences = new ArrayList<>();
      KeyValue keyMatch = null;
      int keyMatches = 0;
      boolean matched = false;
      for (var actualKeyValue : actualKeyValues) {
        var keyDualValue = new DualValue(dualValue.fieldLocation, actualKeyValue.key(), expectedKeyValue.key(), dualValue, true);
        var keyDifferences = determineDifferences(keyDualValue, comparisonState.visitedDualValues, configuration);
        if (!keyDifferences.isEmpty()) {
          allKeyDifferences.addAll(keyDifferences);
          continue;
        }
        keyMatches++;
        keyMatch = actualKeyValue;
        var valueDualValue = new DualValue(keyFieldLocation(dualValue.fieldLocation, actualKeyValue.key()),
                                           actualKeyValue.value(), expectedKeyValue.value(), dualValue);
        valueDifferences = determineDifferences(valueDualValue, comparisonState.visitedDualValues, configuration);
        if (valueDifferences.isEmpty()) {
          matched = true;
          break;
        }
      }
      if (matched) {
        removeByIdentity(actualKeyValues, keyMatch);
      } else if (keyMatches == 1 && configuration.hasComparedTypes()) {
        // the key is unambiguous, report differences on the value itself as they might be on a compared type
        valueDifferences.forEach(comparisonState::addDifference);
        removeByIdentity(actualKeyValues, keyMatch);
      } else {
        allKeyDifferences.forEach(comparisonState::addDifference);
        expectedElementsNotFound.add(expectedKeyValue);
      }
    }
  }

  private static void moveEqualKeyFirst(List<KeyValue> keyValues, Object key) {
    for (int i = 0; i < keyValues.size(); i++) {
      if (Objects.equals(keyValues.get(i).key(), key)) {
        Collections.swap(keyValues, 0, i);
        return;
      }
    }
  }

  private static void removeByIdentity(List<KeyValue> keyValues, KeyValue keyValue) {
    keyValues.removeIf(kv -> kv == keyValue);
  }

  private static void compareUnorderedMapEntriesByKey(List<KeyValue> actualKeyValues, List<KeyValue> expectedKeyValues,
                                                      DualValue dualValue, ComparisonState comparisonState,
                                                      List<Object> expectedElementsNotFound) {
    List<KeyValue> remainingExpectedKeyValues = new ArrayList<>(expectedKeyValues);
    while (!remainingExpectedKeyValues.isEmpty()) {
      boolean isCurrentExpectedKeyValueResolved = false;
      Iterator<KeyValue> expectedIterator = remainingExpectedKeyValues.iterator();
      while (expectedIterator.hasNext()) {
        KeyValue expectedKeyValue = expectedIterator.next();
        // try find matching an actual KeyValue key matching expectedKeyValue key
        List<KeyValue> matchingKeys = findMatchingKeys(actualKeyValues, expectedKeyValue, dualValue, comparisonState);
        if (matchingKeys.isEmpty()) {
          expectedElementsNotFound.add(expectedKeyValue);
          expectedIterator.remove();
          isCurrentExpectedKeyValueResolved = true;
        } else if (matchingKeys.size() == 1) {
          registerMapValueForComparison(matchingKeys.get(0), expectedKeyValue, dualValue, comparisonState);
          actualKeyValues.removeIf(kv -> kv == matchingKeys.get(0));
          expectedIterator.remove();
          isCurrentExpectedKeyValueResolved = true;
        }
      }
      if (isCurrentExpectedKeyValueResolved) continue;

      KeyValue expectedKeyValue = remainingExpectedKeyValues.remove(0);
      // there are several actualKeyValues matching keys for expectedKeyValue key
      List<KeyValue> matchingKeys = findMatchingKeys(actualKeyValues, expectedKeyValue, dualValue, comparisonState);
      KeyValue matchingKeyValue = findMatchingValue(matchingKeys, expectedKeyValue, dualValue, comparisonState);
      if (matchingKeyValue != null) actualKeyValues.removeIf(kv -> kv == matchingKeyValue);
      else expectedElementsNotFound.add(expectedKeyValue);
    }
  }

  private static List<KeyValue> findMatchingKeys(List<KeyValue> actualKeyValues, KeyValue expectedKeyValue,
                                                 DualValue dualValue, ComparisonState comparisonState) {
    return actualKeyValues.stream()
                          .filter(actualKeyValue -> keysMatch(actualKeyValue, expectedKeyValue, dualValue, comparisonState))
                          .toList();
  }

  private static boolean keysMatch(KeyValue actual, KeyValue expected, DualValue dualValue, ComparisonState comparisonState) {
    var keyDualValue = new DualValue(dualValue.fieldLocation, actual.key(), expected.key(), dualValue, true);
    return hasNoDifferences(keyDualValue, comparisonState);
  }

  private static KeyValue findMatchingValue(List<KeyValue> actualKeyValues, KeyValue expectedKeyValue, DualValue dualValue,
                                            ComparisonState comparisonState) {
    for (KeyValue actualKeyValue : actualKeyValues) {
      FieldLocation keyFieldLocation = keyFieldLocation(dualValue.fieldLocation, actualKeyValue.key());
      DualValue valueDualValue = new DualValue(keyFieldLocation, actualKeyValue.value(), expectedKeyValue.value(), dualValue);
      if (hasNoDifferences(valueDualValue, comparisonState)) return actualKeyValue;
    }
    return null;
  }

  private static void registerMapValueForComparison(KeyValue actualKeyValue, KeyValue expectedKeyValue,
                                                    DualValue dualValue, ComparisonState comparisonState) {
    FieldLocation keyFieldLocation = keyFieldLocation(dualValue.fieldLocation, actualKeyValue.key());
    comparisonState.registerForComparison(new DualValue(keyFieldLocation, actualKeyValue.value(),
                                                        expectedKeyValue.value(), dualValue));
  }

  private static List<?> getUnmatchedKeys(Set<?> keys1, Set<?> keys2, DualValue dualValue, ComparisonState comparisonState) {
    return keys1.stream()
                .filter(key1 -> keys2.stream().noneMatch(key2 -> {
                  DualValue dualValue1 = new DualValue(dualValue.fieldLocation, key1, key2, dualValue, true);
                  return hasNoDifferences(dualValue1, comparisonState);
                }))
                .toList();
  }

  private record ComparedMaps(Map<?, ?> actual, Map<?, ?> expected) {
  }

  private static ComparedMaps selectEntriesToCompare(DualValue dualValue, ComparisonState comparisonState) {
    RecursiveComparisonConfiguration configuration = comparisonState.recursiveComparisonConfiguration;
    Map<?, ?> actualMap = excludeIgnoredFields((Map<?, ?>) dualValue.actual, dualValue, configuration);
    Map<?, ?> expectedMap = excludeIgnoredFields((Map<?, ?>) dualValue.expected, dualValue, configuration);
    // map keys are compared as a whole, if a key is itself a map we must not discard the entries that are not compared.
    boolean compareAllEntries = !configuration.hasComparedFields() && !configuration.hasComparedTypes();
    if (compareAllEntries || dualValue.isKeyMapDualValue()) return new ComparedMaps(actualMap, expectedMap);
    // actual and expected entries with the same key must be both selected or both discarded, otherwise we would report a
    // missing key, this is why we look at both values, ex: a compared type value in actual and a null one in expected.
    return new ComparedMaps(selectComparedEntries(actualMap, expectedMap, true, dualValue, comparisonState),
                            selectComparedEntries(expectedMap, actualMap, false, dualValue, comparisonState));
  }

  private static Map<?, ?> selectComparedEntries(Map<?, ?> map, Map<?, ?> otherMap, boolean isActualMap, DualValue dualValue,
                                                 ComparisonState comparisonState) {
    RecursiveComparisonConfiguration configuration = comparisonState.recursiveComparisonConfiguration;
    // sorted maps can throw an exception when looking up a key that is not comparable to theirs
    Map<?, ?> otherMapByEquality = new HashMap<>(otherMap);
    Map<List<Class<?>>, Boolean> onlyMatchIfEqualByKeyTypes = new HashMap<>();
    return map.entrySet().stream()
              .filter(entry -> {
                KeyValue keyValue = KeyValue.from(entry);
                List<KeyValue> others = findEntriesWithSameKey(keyValue, otherMapByEquality, isActualMap, dualValue,
                                                               comparisonState, onlyMatchIfEqualByKeyTypes);
                if (others.isEmpty()) return isComparedEntry(keyValue, keyValue, dualValue, configuration);
                // values can have fields of compared types, irrelevant differences are dropped when comparing them
                if (configuration.hasComparedTypes()) return true;
                return others.stream().anyMatch(other -> isActualMap
                    ? isComparedEntry(keyValue, other, dualValue, configuration)
                    : isComparedEntry(other, keyValue, dualValue, configuration));
              })
              .collect(toMap(Entry::getKey, Entry::getValue));
  }

  private static List<KeyValue> findEntriesWithSameKey(KeyValue keyValue, Map<?, ?> otherMap, boolean isActual,
                                                       DualValue dualValue, ComparisonState comparisonState,
                                                       Map<List<Class<?>>, Boolean> onlyMatchIfEqualByKeyTypes) {
    Object key = keyValue.key();
    if (otherMap.containsKey(key)) return List.of(new KeyValue(key, otherMap.get(key)));
    // keys can match without being equal, ex: keys not overriding equals or strings compared ignoring case
    return otherMap.entrySet().stream()
                   .map(KeyValue::from)
                   .filter(other -> isActual
                       ? unequalKeysMatch(keyValue, other, dualValue, comparisonState, onlyMatchIfEqualByKeyTypes)
                       : unequalKeysMatch(other, keyValue, dualValue, comparisonState, onlyMatchIfEqualByKeyTypes))
                   .toList();
  }

  // This is called for each pair of keys when maps have different keys, so it must be fast and leave nothing behind.
  private static boolean unequalKeysMatch(KeyValue actual, KeyValue expected, DualValue dualValue,
                                          ComparisonState comparisonState,
                                          Map<List<Class<?>>, Boolean> onlyMatchIfEqualByKeyTypes) {
    if (isSimpleJavaValue(actual.key()) && isSimpleJavaValue(expected.key())) {
      // the result is the same for all the keys of these types, evaluate it once
      boolean onlyMatchIfEqual = onlyMatchIfEqualByKeyTypes.computeIfAbsent(List.of(actual.key().getClass(),
                                                                                    expected.key().getClass()),
                                                                            types -> onlyMatchIfEqual(actual, expected,
                                                                                                      dualValue,
                                                                                                      comparisonState.recursiveComparisonConfiguration));
      if (onlyMatchIfEqual) return false;
    }
    // Forget the values visited to compare the keys: all visited values are searched each time we compare a value, keeping the
    // ones of each pair of keys would make the comparison slower and slower.
    int visitedCount = comparisonState.visitedDualValues.size();
    boolean match = keysMatch(actual, expected, dualValue, comparisonState);
    comparisonState.visitedDualValues.restoreSize(visitedCount);
    return match;
  }

  // simple java values are compared with equals unless they have a comparator or are ignored
  private static boolean onlyMatchIfEqual(KeyValue actual, KeyValue expected, DualValue dualValue,
                                          RecursiveComparisonConfiguration configuration) {
    var keyDualValue = new DualValue(dualValue.fieldLocation, actual.key(), expected.key(), dualValue, true);
    return !configuration.hasCustomComparator(keyDualValue) && !configuration.shouldIgnore(keyDualValue);
  }

  // true for strings, numbers, dates ... java types also include containers whose elements are compared recursively, but these
  // are not comparable. Enums are excluded as they can be compared to strings.
  private static boolean isSimpleJavaValue(Object value) {
    return value instanceof Comparable && !(value instanceof Enum) && DualValue.isJavaType(value);
  }

  private static boolean isComparedEntry(KeyValue actual, KeyValue expected, DualValue dualValue,
                                         RecursiveComparisonConfiguration configuration) {
    FieldLocation actualLocation = keyFieldLocation(dualValue.fieldLocation, actual.key());
    if (configuration.hasComparedFields()
        && (configuration.isRelatedToAnyComparedField(actualLocation)
            || configuration.isRelatedToAnyComparedField(keyFieldLocation(dualValue.fieldLocation, expected.key())))) {
      return true;
    }
    if (!configuration.hasComparedTypes()) return false;
    var keyDualValue = new DualValue(dualValue.fieldLocation, actual.key(), expected.key(), dualValue, true);
    var valueDualValue = new DualValue(actualLocation, actual.value(), expected.value(), dualValue);
    // ignored types win over compared types: if a type is both, the entry is not to compare, its absence is not a difference.
    return Stream.of(keyDualValue, valueDualValue)
                 .anyMatch(entryDualValue -> configuration.resolveToAnyComparedTypes(entryDualValue)
                                             && !configuration.shouldIgnore(entryDualValue));
  }

  private static Map<?, ?> excludeIgnoredFields(Map<?, ?> map, DualValue dualValue,
                                                RecursiveComparisonConfiguration configuration) {
    if (!configuration.hasIgnoredFieldsRules()) {
      return map;
    }
    FieldLocation fieldLocation = dualValue.fieldLocation;
    return map.entrySet().stream()
              .filter(e -> {
                if (e.getKey() == null) return true;
                var keyFieldLocation = fieldLocation.field(e.getKey().toString());
                return !configuration.matchesAnIgnoredField(keyFieldLocation)
                       && !configuration.matchesAnIgnoredFieldRegex(keyFieldLocation);
              })
              .collect(toMap(Entry::getKey, Entry::getValue));
  }

  // workaround for https://bugs.openjdk.org/browse/JDK-8148463
  private static <T, K, U> Collector<T, ?, Map<K, U>> toMap(Function<? super T, ? extends K> keyMapper,
                                                            Function<? super T, ? extends U> valueMapper) {
    @SuppressWarnings("unchecked")
    U none = (U) new Object();
    Collector<T, ?, Map<K, U>> downstream = Collectors.toMap(keyMapper, valueMapper.andThen(v -> v == null ? none : v),
                                                             (first, second) -> first, LinkedHashMap::new);
    Function<Map<K, U>, Map<K, U>> finisher = map -> {
      map.replaceAll((k, v) -> v == none ? null : v);
      return map;
    };
    return Collectors.collectingAndThen(downstream, finisher);
  }

  private static FieldLocation keyFieldLocation(FieldLocation parentFieldLocation, Object key) {
    return key == null ? parentFieldLocation : parentFieldLocation.field(key.toString());
  }

  private static void compareOptional(DualValue dualValue, ComparisonState comparisonState) {
    if (!dualValue.isActualAnOptional()) {
      comparisonState.addDifference(dualValue, differentTypeErrorMessage(dualValue, "an Optional"));
      return;
    }
    Optional<?> actual = (Optional<?>) dualValue.actual;
    Optional<?> expected = (Optional<?>) dualValue.expected;
    if (actual.isPresent() != expected.isPresent()) {
      comparisonState.addDifference(dualValue);
      return;
    }
    // either both are empty or present
    if (actual.isEmpty()) return; // both optional are empty => end of the comparison
    // both are present, we have to compare their values recursively
    Object value1 = actual.get();
    Object value2 = expected.get();
    // we add VALUE_FIELD_NAME to the path since we register Optional.value fields.
    comparisonState.registerForComparison(new DualValue(dualValue.fieldLocation.field(VALUE_FIELD_NAME), value1, value2,
                                                        dualValue));
  }

  private static void compareAtomicBoolean(DualValue dualValue, ComparisonState comparisonState) {
    if (!dualValue.isActualAnAtomicBoolean()) {
      comparisonState.addDifference(dualValue, differentTypeErrorMessage(dualValue, "an AtomicBoolean"));
      return;
    }
    AtomicBoolean actual = (AtomicBoolean) dualValue.actual;
    AtomicBoolean expected = (AtomicBoolean) dualValue.expected;
    Object value1 = actual.get();
    Object value2 = expected.get();
    // we add VALUE_FIELD_NAME to the path since we register AtomicBoolean.value fields.
    comparisonState.registerForComparison(new DualValue(dualValue.fieldLocation.field(VALUE_FIELD_NAME), value1, value2,
                                                        dualValue));
  }

  private static void compareAtomicInteger(DualValue dualValue, ComparisonState comparisonState) {
    if (!dualValue.isActualAnAtomicInteger()) {
      comparisonState.addDifference(dualValue, differentTypeErrorMessage(dualValue, "an AtomicInteger"));
      return;
    }
    AtomicInteger actual = (AtomicInteger) dualValue.actual;
    AtomicInteger expected = (AtomicInteger) dualValue.expected;
    Object value1 = actual.get();
    Object value2 = expected.get();
    // we add VALUE_FIELD_NAME to the path since we register AtomicInteger.value fields.
    comparisonState.registerForComparison(new DualValue(dualValue.fieldLocation.field(VALUE_FIELD_NAME), value1, value2,
                                                        dualValue));
  }

  @SuppressWarnings("DuplicatedCode")
  private static void compareAtomicIntegerArray(DualValue dualValue, ComparisonState comparisonState) {
    if (!dualValue.isActualAnAtomicIntegerArray()) {
      comparisonState.addDifference(dualValue, differentTypeErrorMessage(dualValue, "an AtomicIntegerArray"));
      return;
    }
    AtomicIntegerArray actual = (AtomicIntegerArray) dualValue.actual;
    AtomicIntegerArray expected = (AtomicIntegerArray) dualValue.expected;

    // both values in dualValue are arrays
    int actualArrayLength = actual.length();
    int expectedArrayLength = expected.length();
    if (actualArrayLength != expectedArrayLength) {
      comparisonState.addDifference(dualValue,
                                    DIFFERENT_SIZE_ERROR.formatted("AtomicIntegerArrays", actualArrayLength,
                                                                   expectedArrayLength));
      // no need to inspect elements, arrays are not equal as they don't have the same size
      return;
    }
    // register each pair of actual/expected elements for recursive comparison
    FieldLocation arrayFieldLocation = dualValue.fieldLocation;
    for (int i = 0; i < actualArrayLength; i++) {
      Object actualElement = actual.get(i);
      Object expectedElement = expected.get(i);
      FieldLocation elementFieldLocation = arrayFieldLocation.field(format(ARRAY_FIELD_NAME + "[%d]", i));
      comparisonState.registerForComparison(new DualValue(elementFieldLocation, actualElement, expectedElement, dualValue));
    }
  }

  private static void compareAtomicLong(DualValue dualValue, ComparisonState comparisonState) {
    if (!dualValue.isActualAnAtomicLong()) {
      comparisonState.addDifference(dualValue, differentTypeErrorMessage(dualValue, "an AtomicLong"));
      return;
    }
    AtomicLong actual = (AtomicLong) dualValue.actual;
    AtomicLong expected = (AtomicLong) dualValue.expected;
    Object value1 = actual.get();
    Object value2 = expected.get();
    // we add VALUE_FIELD_NAME to the path since we register AtomicLong.value fields.
    comparisonState.registerForComparison(new DualValue(dualValue.fieldLocation.field(VALUE_FIELD_NAME), value1, value2,
                                                        dualValue));
  }

  @SuppressWarnings("DuplicatedCode")
  private static void compareAtomicLongArray(DualValue dualValue, ComparisonState comparisonState) {
    if (!dualValue.isActualAnAtomicLongArray()) {
      comparisonState.addDifference(dualValue, differentTypeErrorMessage(dualValue, "an AtomicLongArray"));
      return;
    }
    AtomicLongArray actual = (AtomicLongArray) dualValue.actual;
    AtomicLongArray expected = (AtomicLongArray) dualValue.expected;

    // both values in dualValue are arrays
    int actualArrayLength = actual.length();
    int expectedArrayLength = expected.length();
    if (actualArrayLength != expectedArrayLength) {
      comparisonState.addDifference(dualValue,
                                    DIFFERENT_SIZE_ERROR.formatted("AtomicLongArrays", actualArrayLength, expectedArrayLength));
      // no need to inspect elements, arrays are not equal as they don't have the same size
      return;
    }
    // register each pair of actual/expected elements for recursive comparison
    FieldLocation arrayFieldLocation = dualValue.fieldLocation;
    for (int i = 0; i < actualArrayLength; i++) {
      Object actualElement = actual.get(i);
      Object expectedElement = expected.get(i);
      FieldLocation elementFieldLocation = arrayFieldLocation.field(format(ARRAY_FIELD_NAME + "[%d]", i));
      comparisonState.registerForComparison(new DualValue(elementFieldLocation, actualElement, expectedElement, dualValue));
    }
  }

  @SuppressWarnings("DuplicatedCode")
  private static void compareAtomicReferenceArray(DualValue dualValue, ComparisonState comparisonState) {
    if (!dualValue.isActualAnAtomicReferenceArray()) {
      comparisonState.addDifference(dualValue, differentTypeErrorMessage(dualValue, "an AtomicReferenceArray"));
      return;
    }
    AtomicReferenceArray<?> actual = (AtomicReferenceArray<?>) dualValue.actual;
    AtomicReferenceArray<?> expected = (AtomicReferenceArray<?>) dualValue.expected;

    // both values in dualValue are arrays
    int actualArrayLength = actual.length();
    int expectedArrayLength = expected.length();
    if (actualArrayLength != expectedArrayLength) {
      comparisonState.addDifference(dualValue,
                                    DIFFERENT_SIZE_ERROR.formatted("AtomicReferenceArrays", actualArrayLength,
                                                                   expectedArrayLength));
      // no need to inspect elements, arrays are not equal as they don't have the same size
      return;
    }
    // register each pair of actual/expected elements for recursive comparison
    FieldLocation arrayFieldLocation = dualValue.fieldLocation;
    for (int i = 0; i < actualArrayLength; i++) {
      Object actualElement = actual.get(i);
      Object expectedElement = expected.get(i);
      FieldLocation elementFieldLocation = arrayFieldLocation.field(format(ARRAY_FIELD_NAME + "[%d]", i));
      comparisonState.registerForComparison(new DualValue(elementFieldLocation, actualElement, expectedElement, dualValue));
    }
  }

  private static void compareAtomicReference(DualValue dualValue, ComparisonState comparisonState) {
    if (!dualValue.isActualAnAtomicReference()) {
      comparisonState.addDifference(dualValue, differentTypeErrorMessage(dualValue, "an AtomicReference"));
      return;
    }
    AtomicReference<?> actual = (AtomicReference<?>) dualValue.actual;
    AtomicReference<?> expected = (AtomicReference<?>) dualValue.expected;
    Object value1 = actual.get();
    Object value2 = expected.get();
    // we add VALUE_FIELD_NAME to the path since we register AtomicReference.value fields.
    comparisonState.registerForComparison(new DualValue(dualValue.fieldLocation.field(VALUE_FIELD_NAME), value1, value2,
                                                        dualValue));
  }

  /**
   * Determine if the passed in class has a non-Object.equals() method. This
   * method caches its results in static ConcurrentHashMap to benefit
   * execution performance.
   *
   * @param c Class to check.
   * @return true, if the passed in Class has a .equals() method somewhere
   * between itself and just below Object in its inheritance.
   */
  @SuppressWarnings("DuplicatedCode")
  private static boolean hasOverriddenEquals(Class<?> c) {
    if (customEquals.containsKey(c)) {
      return customEquals.get(c);
    }

    Class<?> origClass = c;
    while (!Object.class.equals(c)) {
      try {
        c.getDeclaredMethod("equals", Object.class);
        customEquals.put(origClass, true);
        return true;
      } catch (Exception ignored) {}
      c = c.getSuperclass();
    }
    customEquals.put(origClass, false);
    return false;
  }

  @SuppressWarnings({ "rawtypes", "unchecked" })
  private static boolean areDualValueEqual(DualValue dualValue,
                                           RecursiveComparisonConfiguration recursiveComparisonConfiguration) {
    final String fieldName = dualValue.getConcatenatedPath();
    final Object actualFieldValue = dualValue.actual;
    final Object expectedFieldValue = dualValue.expected;
    // check field comparators as they take precedence over type comparators
    Comparator fieldComparator = recursiveComparisonConfiguration.getComparatorForField(fieldName);
    if (fieldComparator != null)
      return areEqualUsingComparator(actualFieldValue, expectedFieldValue, fieldComparator, fieldName);
    // check if a type comparators exist for the field type
    Comparator typeComparator = recursiveComparisonConfiguration.getComparator(dualValue);
    if (typeComparator != null)
      return areEqualUsingComparator(actualFieldValue, expectedFieldValue, typeComparator, fieldName);
    // default comparison using equals
    return deepEquals(actualFieldValue, expectedFieldValue);
  }

  private static boolean areEqualUsingComparator(final Object actual, final Object expected, Comparator<Object> comparator,
                                                 String fieldName) {
    try {
      return comparator.compare(actual, expected) == 0;
    } catch (ClassCastException e) {
      // this occurs when comparing field of different types, Person.id is an int and PersonDto.id is a long
      // TODO maybe we should let the exception bubble up?
      // assertion will fail with the current behavior and report other diff so it might be better to keep things this way
      System.out.printf("WARNING: Comparator was not suited to compare '%s' field values:%n" +
                        "- actual field value  : %s%n" +
                        "- expected field value: %s%n" +
                        "- comparator used     : %s%n",
                        fieldName, actual, expected, comparator);
      return false;
    }
  }

  private static boolean typesDiffer(DualValue dualValue) {
    return !dualValue.actual.getClass().equals(dualValue.expected.getClass());
  }

  private static String describeOrderedCollectionTypes() {
    return Stream.of(DEFAULT_ORDERED_COLLECTION_TYPES)
                 .map(Class::getName)
                 .collect(joining(", ", "[", "]"));
  }
}
