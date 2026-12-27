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

/// Tells what to do with a [DualValue] according to the compared/ignored fields and types.
///
/// The scope is determined once per value by [RecursiveComparisonConfiguration#determineScopeOf(DualValue)] and never changes. It
/// belongs to the place where the value is found, so an object used in two places can have two different scopes.
///
/// For example, let's compare a `Company` with `comparingOnlyFieldsOfTypes(Person.class)`:
/// ```java
/// class Company {
///   Team team;
/// }
/// 
/// class Team {
///   String name;
///   Person leader;
/// }
/// 
/// class Person {
///   String name;
/// }
/// ```
/// - `team` is [#TRAVERSED_ONLY]: a `Team` is not compared but it can contain a `Person`
/// - `team.name` is [#TRAVERSED_ONLY]: a different name is not reported
/// - `team.leader` is [#COMPARED] as it is a `Person`
/// - `team.leader.name` is [#COMPARED] as it is inside a `Person`
///
/// With `comparingOnlyFields("team.leader")`, `team` is [#ON_PATH] and `team.leader` is [#COMPARED].
enum ComparisonScope {

  /// The value is compared because of its type or location, or because it is inside a compared value: its differences are
  /// reported.
  COMPARED,

  /// The value is a parent of a compared field: its differences are reported since the compared field can't be the same, ex: when
  /// comparing `team.leader`, `team` is null on one side only.
  ON_PATH,

  /// The value is not compared but can contain values of the compared types: its own differences are dropped.
  TRAVERSED_ONLY,

  /// The value is ignored or is inside an ignored value: it is not visited.
  IGNORED
}
