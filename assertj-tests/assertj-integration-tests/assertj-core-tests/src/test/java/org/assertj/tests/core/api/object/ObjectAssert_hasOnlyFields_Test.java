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
package org.assertj.tests.core.api.object;

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.error.ShouldContainOnly.shouldContainOnly;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;

import java.util.List;

import org.assertj.core.api.Assertions;
import org.assertj.core.error.GroupTypeDescription;
import org.assertj.tests.core.testkit.ResetGlobalConfigurationExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(ResetGlobalConfigurationExtension.class)
class ObjectAssert_hasOnlyFields_Test {

  private static final GroupTypeDescription FIELDS_GROUP_DESCRIPTION = new GroupTypeDescription("non static/synthetic fields of",
                                                                                                "fields");

  @Test
  void should_pass_if_actual_has_all_given_fields_including_non_public_ones() {
    assertThat(new Data()).hasOnlyFields("publicField", "protectedField", "packageField", "privateField");
  }

  @Test
  void should_only_check_public_fields_when_extracting_private_fields_is_disabled() {
    // GIVEN
    Assertions.setAllowExtractingPrivateFields(false);
    // WHEN/THEN
    then(new Data()).hasOnlyFields("publicField");
  }

  @Test
  void should_fail_if_given_non_public_fields_when_extracting_private_fields_is_disabled() {
    // GIVEN
    Assertions.setAllowExtractingPrivateFields(false);
    Data actual = new Data();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).hasOnlyFields("publicField", "privateField"));
    // THEN
    then(assertionError).hasMessage(shouldContainOnly(actual, new String[] { "publicField", "privateField" },
                                                      List.of("privateField"),
                                                      emptyList(), FIELDS_GROUP_DESCRIPTION).create());
  }

  @SuppressWarnings("unused")
  private static class Data {
    public String publicField;
    protected String protectedField;
    String packageField;
    private String privateField;
  }

}
