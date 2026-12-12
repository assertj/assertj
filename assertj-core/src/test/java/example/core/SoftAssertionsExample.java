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

import static org.assertj.core.api.Assertions.assertThat;

import example.data.Race;
import example.data.TolkienCharacter;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;

public class SoftAssertionsExample {

  // tag::satisfies-grouping[]
  @Test
  void satisfies_grouping_example() {
    TolkienCharacter sam = new TolkienCharacter("Sam", 39, Race.HOBBIT);

    assertThat(sam).satisfies(character -> assertThat(character.getAge()).isEqualTo(38),
                              character -> assertThat(character.getName()).isEqualTo("Samwise Gamgee"));
  }
  // end::satisfies-grouping[]

  // tag::basic-soft-assertions[]
  @Test
  void basic_soft_assertions_example() {
    SoftAssertions softly = new SoftAssertions(); // <1>

    softly.assertThat("George Martin").as("great authors").isEqualTo("JRR Tolkien");  // <2>
    softly.assertThat(42).as("response to Everything").isGreaterThan(100); // <2>
    softly.assertThat("Gandalf").isEqualTo("Sauron"); // <2>

    // Don't forget to call assertAll() otherwise no assertion errors are reported!
    softly.assertAll(); // <3>
  }
  // end::basic-soft-assertions[]

  // tag::assertSoftly-soft-assertions[]
  @Test
  void assertSoftly_example() {
    SoftAssertions.assertSoftly(softly -> {
      softly.assertThat("George Martin").as("great authors").isEqualTo("JRR Tolkien");
      softly.assertThat(42).as("response to Everything").isGreaterThan(100);
      softly.assertThat("Gandalf").isEqualTo("Sauron");
      // no need to call assertAll(), assertSoftly does it for us.
    });
  }
  // end::assertSoftly-soft-assertions[]

}
