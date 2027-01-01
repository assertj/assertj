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

import static java.util.Objects.deepEquals;
import static java.util.Objects.requireNonNull;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.UrlQueryParser.parseParameters;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.error.uri.ShouldBeEqualToWithSortedQueryParameters.shouldBeEqualToWithSortedQueryParameters;
import static org.assertj.core.error.uri.ShouldHaveAnchor.shouldHaveAnchor;
import static org.assertj.core.error.uri.ShouldHaveAuthority.shouldHaveAuthority;
import static org.assertj.core.error.uri.ShouldHaveHost.shouldHaveHost;
import static org.assertj.core.error.uri.ShouldHaveNoHost.shouldHaveNoHost;
import static org.assertj.core.error.uri.ShouldHaveParameter.shouldHaveNoParameter;
import static org.assertj.core.error.uri.ShouldHaveParameter.shouldHaveNoParameters;
import static org.assertj.core.error.uri.ShouldHaveParameter.shouldHaveParameter;
import static org.assertj.core.error.uri.ShouldHavePath.shouldHavePath;
import static org.assertj.core.error.uri.ShouldHavePort.shouldHavePort;
import static org.assertj.core.error.uri.ShouldHaveProtocol.shouldHaveProtocol;
import static org.assertj.core.error.uri.ShouldHaveQuery.shouldHaveQuery;
import static org.assertj.core.error.uri.ShouldHaveUserInfo.shouldHaveUserInfo;

import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Base class for all implementations of assertions for {@link URL}s.
 *
 * @param <SELF> the "self" type of this assertion class.
 */
public abstract class AbstractUrlAssert<SELF extends AbstractUrlAssert<SELF>> extends AbstractAssertWithComparator<SELF, URL> {

  /// Creates a new [URL] assertion.
  ///
  /// @param actual the actual optional to verify
  /// @param selfType the type of the concrete assertion
  protected AbstractUrlAssert(URL actual, Class<?> selfType) {
    super(actual, selfType);
  }

  /// Verifies that the actual `URL` has the expected protocol.
  ///
  /// Examples:
  /// ```java
  /// // This assertion succeeds:
  /// assertThat(new URL("ftp://helloworld.org")).hasProtocol("ftp");
  ///
  /// // This assertion fails:
  /// assertThat(new URL("http://helloworld.org")).hasProtocol("ftp");
  /// ```
  ///
  /// @param expected the expected protocol of the actual `URL`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual protocol is not equal to the expected protocol.
  public SELF hasProtocol(String expected) {
    return executeAssertion(() -> {
      isNotNull();
      assertHasProtocol(expected);
    });
  }

  private void assertHasProtocol(String expected) {
    if (!Objects.equals(actual.getProtocol(), expected)) throw assertionError(shouldHaveProtocol(actual, expected));
  }

  /// Verifies that the actual `URL` has the expected path (which must not be null).
  ///
  /// Examples:
  /// ```java
  /// // These assertions succeed:
  /// assertThat(new URL("http://helloworld.org/pages")).hasPath("/pages");
  /// assertThat(new URL("http://www.helloworld.org")).hasPath("");
  /// // or preferably:
  /// assertThat(new URL("http://www.helloworld.org")).hasNoPath();
  ///
  /// // this assertion fails:
  /// assertThat(new URL("http://helloworld.org/pickme")).hasPath("/pages/");
  ///
  /// // this assertion throws a NullPointerException:
  /// assertThat(new URL("http://helloworld.org/pages")).hasPath(null);
  /// ```
  ///
  /// @param expected the expected path of the actual `URL`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual URL path is not equal to the expected path.
  /// @throws NullPointerException if the expected path is `null`.
  public SELF hasPath(String expected) {
    return executeAssertion(() -> {
      isNotNull();
      assertHasPath(expected);
    });
  }

  /// Verifies that the actual `URL` has no path.
  ///
  /// Examples:
  /// ```java
  /// // This assertion succeeds:
  /// assertThat(new URL("http://www.helloworld.org")).hasNoPath();
  ///
  /// // this assertion fails:
  /// assertThat(new URL("http://helloworld.org/france")).hasNoPath();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if `actual` has a path.
  public SELF hasNoPath() {
    return executeAssertion(() -> {
      isNotNull();
      assertHasPath("");
    });
  }

  private void assertHasPath(String expected) {
    requireNonNull(expected, shouldNotBeNull("expected")::create);
    if (!Objects.equals(actual.getPath(), expected)) throw assertionError(shouldHavePath(actual, expected));
  }

  /// Verifies that the actual `URL` has the expected port.
  ///
  /// Examples:
  /// ```java
  /// // These assertions succeed:
  /// assertThat(new URL("http://helloworld.org:8080")).hasPort(8080);
  ///
  /// // These assertions fail:
  /// assertThat(new URL("http://helloworld.org:8080")).hasPort(9876);
  /// assertThat(new URL("http://helloworld.org")).hasPort(8080);
  /// ```
  ///
  /// @param expected the expected port of the actual `URL`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual port is not equal to the expected port.
  public SELF hasPort(int expected) {
    return executeAssertion(() -> {
      isNotNull();
      assertHasPort(expected);
    });
  }

  /// Verifies that the actual `URL` has no port.
  ///
  /// Examples:
  /// ```java
  /// // This assertion succeeds:
  /// assertThat(new URL("http://helloworld.org")).hasNoPort();
  ///
  /// // This assertion fails:
  /// assertThat(new URL("http://helloworld.org:8080")).hasNoPort();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if `actual` has a port.
  public SELF hasNoPort() {
    return executeAssertion(() -> {
      isNotNull();
      assertHasPort(-1);
    });
  }

  private void assertHasPort(int expected) {
    if (actual.getPort() != expected) throw assertionError(shouldHavePort(actual, expected));
  }

  /// Verifies that the actual `URL` has the expected host.
  ///
  /// Examples:
  /// ```java
  /// // These assertions succeed:
  /// assertThat(new URL("http://helloworld.org/pages")).hasHost("helloworld.org");
  /// assertThat(new URL("http://helloworld.org:8080")).hasHost("helloworld.org");
  ///
  /// // These assertions fail:
  /// assertThat(new URL("http://www.helloworld.org")).hasHost("helloworld.org");
  /// assertThat(new URL("http://www.helloworld.org:8080")).hasHost("helloworld.org");
  /// ```
  ///
  /// @param expected the expected host of the actual `URL`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual host is not equal to the expected host.
  public SELF hasHost(String expected) {
    return executeAssertion(() -> {
      isNotNull();
      assertHasHost(expected);
    });
  }

  private void assertHasHost(String expected) {
    requireNonNull(expected, "The expected host should not be null");
    if (!Objects.equals(actual.getHost(), expected)) throw assertionError(shouldHaveHost(actual, expected));
  }

  /// Verifies that the actual `URL` has no host.
  ///
  /// Examples:
  /// ```java
  /// // This assertion succeeds:
  /// assertThat(new URL("file:///home/user/Documents/hello-world.txt")).hasNoHost();
  ///
  /// // This assertion fails:
  /// assertThat(new URL("http://helloworld.org:8080/index.html")).hasNoHost();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if actual has a host.
  /// @since 3.22.0
  public SELF hasNoHost() {
    return executeAssertion(() -> {
      isNotNull();
      assertHasNoHost();
    });
  }

  private void assertHasNoHost() {
    if (actual.getHost() != null && !actual.getHost().isEmpty()) throw assertionError(shouldHaveNoHost(actual));
  }

  /// Verifies that the actual `URL` has the expected authority.
  ///
  /// Examples:
  /// ```java
  /// // These assertions succeed:
  /// assertThat(new URL("http://helloworld.org")).hasAuthority("helloworld.org");
  /// assertThat(new URL("http://helloworld.org:8080")).hasAuthority("helloworld.org:8080");
  /// assertThat(new URL("http://www.helloworld.org:8080/news")).hasAuthority("www.helloworld.org:8080");
  ///
  /// // These assertions fail:
  /// assertThat(new URL("http://www.helloworld.org:8080")).hasAuthority("www.helloworld.org");
  /// assertThat(new URL("http://www.helloworld.org")).hasAuthority("www.helloworld.org:8080");
  /// ```
  ///
  /// @param expected the expected authority of the actual `URL`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual authority is not equal to the expected authority.
  public SELF hasAuthority(String expected) {
    return executeAssertion(() -> {
      isNotNull();
      assertHasAuthority(expected);
    });
  }

  private void assertHasAuthority(String expected) {
    if (!Objects.equals(actual.getAuthority(), expected)) throw assertionError(shouldHaveAuthority(actual, expected));
  }

  /// Verifies that the actual `URL` has the expected query.
  ///
  /// Examples:
  /// ```java
  /// // This assertion succeeds:
  /// assertThat(new URL("http://www.helloworld.org/index.html?type=test")).hasQuery("type=test");
  ///
  /// // These assertions fail:
  /// assertThat(new URL("http://www.helloworld.org/index.html?type=test")).hasQuery("type=hello");
  /// assertThat(new URL("http://www.helloworld.org/index.html")).hasQuery("type=hello");
  /// ```
  ///
  /// @param expected the expected query of the actual `URL`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual query is not equal to the expected query.
  public SELF hasQuery(String expected) {
    return executeAssertion(() -> {
      isNotNull();
      assertHasQuery(expected);
    });
  }

  /// Verifies that the actual `URL` has no query.
  ///
  /// Examples:
  /// ```java
  /// // This assertion succeeds:
  /// assertThat(new URL("http://www.helloworld.org/index.html")).hasNoQuery();
  ///
  /// // These assertions fail:
  /// assertThat(new URL("http://www.helloworld.org/index.html?type=test")).hasNoQuery();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if `actual` has a query.
  public SELF hasNoQuery() {
    return executeAssertion(() -> {
      isNotNull();
      assertHasQuery(null);
    });
  }

  private void assertHasQuery(String expected) {
    if (!Objects.equals(actual.getQuery(), expected)) throw assertionError(shouldHaveQuery(actual, expected));
  }

  /// Verifies that the actual `URL` has the expected anchor.
  ///
  /// Examples:
  /// ```java
  /// // This assertion succeeds:
  /// assertThat(new URL("http://www.helloworld.org/news.html#sport")).hasAnchor("sport");
  ///
  /// // These assertions fail:
  /// assertThat(new URL("http://www.helloworld.org/news.html#sport")).hasAnchor("war");
  /// assertThat(new URL("http://www.helloworld.org/news.html")).hasAnchor("sport");
  /// ```
  ///
  /// @param expected the expected anchor of the actual `URL`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual anchor is not equal to the expected anchor.
  public SELF hasAnchor(String expected) {
    return executeAssertion(() -> {
      isNotNull();
      assertHasAnchor(expected);
    });
  }

  /// Verifies that the actual `URL` has no anchor.
  ///
  /// Examples:
  /// ```java
  /// // This assertion succeeds:
  /// assertThat(new URL("http://www.helloworld.org/news.html")).hasNoAnchor();
  ///
  /// // These assertions fail:
  /// assertThat(new URL("http://www.helloworld.org/news.html#sport")).hasNoAnchor();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if `actual` has a anchor.
  public SELF hasNoAnchor() {
    return executeAssertion(() -> {
      isNotNull();
      assertHasAnchor(null);
    });
  }

  private void assertHasAnchor(String expected) {
    if (!Objects.equals(actual.getRef(), expected)) throw assertionError(shouldHaveAnchor(actual, expected));
  }

  /// Verifies that the actual `URL` has the expected userinfo.
  ///
  /// Examples:
  /// ```java
  /// // These assertions succeed:
  /// assertThat(new URL("http://test:pass@www.helloworld.org/index.html")).hasUserInfo("test:pass");
  /// assertThat(new URL("http://test@www.helloworld.org/index.html")).hasUserInfo("test");
  /// assertThat(new URL("http://:pass@www.helloworld.org/index.html")).hasUserInfo(":pass");
  ///
  /// // These assertions fail:
  /// assertThat(new URL("http://test:pass@www.helloworld.org/index.html")).hasUserInfo("test:fail");
  /// assertThat(new URL("http://www.helloworld.org/index.html")).hasUserInfo("test:pass");
  /// ```
  ///
  /// @param expected the expected userinfo of the actual `URL`.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual userinfo is not equal to the expected userinfo.
  public SELF hasUserInfo(String expected) {
    return executeAssertion(() -> {
      isNotNull();
      assertHasUserInfo(expected);
    });
  }

  /// Verifies that the actual `URL` has no userinfo.
  ///
  /// Examples:
  /// ```java
  /// // This assertion succeeds:
  /// assertThat(new URL("http://www.helloworld.org/index.html")).hasNoUserInfo();
  ///
  /// // This assertion fails:
  /// assertThat(new URL("http://test:pass@www.helloworld.org/index.html")).hasNoUserInfo();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if `actual` has some userinfo.
  public SELF hasNoUserInfo() {
    return executeAssertion(() -> {
      isNotNull();
      assertHasUserInfo(null);
    });
  }

  private void assertHasUserInfo(String expected) {
    if (!Objects.equals(actual.getUserInfo(), expected)) throw assertionError(shouldHaveUserInfo(actual, expected));
  }

  /// Verifies that the actual `URL` has a parameter with the expected name.
  ///
  /// The value of the parameter is not checked.
  ///
  /// Examples:
  /// ```java
  /// // These assertions succeed:
  /// assertThat(new URL("http://www.helloworld.org/index.html?happy")).hasParameter("happy");
  /// assertThat(new URL("http://www.helloworld.org/index.html?happy=very")).hasParameter("happy");
  ///
  /// // These assertions fail:
  /// assertThat(new URL("http://www.helloworld.org/index.html")).hasParameter("happy");
  /// assertThat(new URL("http://www.helloworld.org/index.html?sad=much")).hasParameter("happy");
  /// ```
  ///
  /// @param name the name of the parameter expected to be present.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual does not have the expected parameter.
  /// @throws IllegalArgumentException if the query string contains an invalid escape sequence.
  public SELF hasParameter(String name) {
    return executeAssertion(() -> {
      isNotNull();
      assertHasParameter(name);
    });
  }

  private void assertHasParameter(String name) {
    Map<String, List<String>> parameters = parseParameters(actual.getQuery());
    if (!parameters.containsKey(name)) throw assertionError(shouldHaveParameter(actual, name));
  }

  /// Verifies that the actual `URL` has a parameter with the expected name and value.
  ///
  /// Use `null` to indicate an absent value (e.g. `foo&bar`) as opposed to an empty value (e.g.
  /// `foo=&bar=`).
  ///
  /// Examples:
  /// ```java
  /// // These assertions succeed:
  /// assertThat(new URL("http://www.helloworld.org/index.html?happy")).hasParameter("happy", null);
  /// assertThat(new URL("http://www.helloworld.org/index.html?happy=very")).hasParameter("happy", "very");
  ///
  /// // These assertions fail:
  /// assertThat(new URL("http://www.helloworld.org/index.html?sad")).hasParameter("sad", "much");
  /// assertThat(new URL("http://www.helloworld.org/index.html?sad=much")).hasParameter("sad", null);
  /// ```
  ///
  /// @param name the name of the parameter expected to be present.
  /// @param value the value of the parameter expected to be present.
  /// @return `this` assertion object.
  /// @throws AssertionError if the actual does not have the expected parameter.
  /// @throws IllegalArgumentException if the query string contains an invalid escape sequence.
  public SELF hasParameter(String name, String value) {
    return executeAssertion(() -> {
      isNotNull();
      assertHasParameter(name, value);
    });
  }

  private void assertHasParameter(String name, String value) {
    Map<String, List<String>> parameters = parseParameters(actual.getQuery());
    if (!parameters.containsKey(name)) throw assertionError(shouldHaveParameter(actual, name, value));
    List<String> values = parameters.get(name);
    if (!values.contains(value)) throw assertionError(shouldHaveParameter(actual, name, value, values));
  }

  /// Verifies that the actual `URL` does not have any parameters.
  ///
  /// Examples:
  /// ```java
  /// // This assertion succeeds:
  /// assertThat(new URL("http://www.helloworld.org/index.html")).hasNoParameters();
  ///
  /// // These assertions fail:
  /// assertThat(new URL("http://www.helloworld.org/index.html?sad")).hasNoParameters();
  /// assertThat(new URL("http://www.helloworld.org/index.html?sad=much")).hasNoParameters();
  /// ```
  ///
  /// @return `this` assertion object.
  /// @throws AssertionError if `actual` has a parameter.
  /// @throws IllegalArgumentException if the query string contains an invalid escape sequence.
  /// @since 2.5.0 / 3.5.0
  public SELF hasNoParameters() {
    return executeAssertion(() -> {
      isNotNull();
      assertHasNoParameters();
    });
  }

  private void assertHasNoParameters() {
    Map<String, List<String>> parameters = parseParameters(actual.getQuery());
    if (!parameters.isEmpty()) throw assertionError(shouldHaveNoParameters(actual, parameters.keySet()));
  }

  /// Verifies that the actual `URL` does not have a parameter with the specified name.
  ///
  /// The value of the parameter is not checked.
  ///
  /// Examples:
  /// ```java
  /// // This assertion succeeds:
  /// assertThat(new URL("http://www.helloworld.org/index.html")).hasNoParameter("happy");
  ///
  /// // These assertions fail:
  /// assertThat(new URL("http://www.helloworld.org/index.html?sad")).hasNoParameter("sad");
  /// assertThat(new URL("http://www.helloworld.org/index.html?sad=much")).hasNoParameter("sad");
  /// ```
  ///
  /// @param name the name of the parameter expected to be absent.
  /// @return `this` assertion object.
  /// @throws AssertionError if `actual` has the expected parameter.
  /// @throws IllegalArgumentException if the query string contains an invalid escape sequence.
  /// @since 2.5.0 / 3.5.0
  public SELF hasNoParameter(String name) {
    return executeAssertion(() -> {
      isNotNull();
      assertHasNoParameter(name);
    });
  }

  private void assertHasNoParameter(String name) {
    Map<String, List<String>> parameters = parseParameters(actual.getQuery());
    if (parameters.containsKey(name))
      throw assertionError(shouldHaveNoParameter(actual, name, parameters.get(name)));
  }

  /// Verifies that the actual `URL` does not have a parameter with the expected name and value.
  ///
  /// Use `null` to indicate an absent value (e.g. `foo&bar`) as opposed to an empty value (e.g.
  /// `foo=&bar=`).
  ///
  /// Examples:
  /// ```java
  /// // These assertions succeed:
  /// assertThat(new URL("http://www.helloworld.org/index.html")).hasNoParameter("happy", "very");
  /// assertThat(new URL("http://www.helloworld.org/index.html?happy")).hasNoParameter("happy", "very");
  /// assertThat(new URL("http://www.helloworld.org/index.html?happy=very")).hasNoParameter("happy", null);
  ///
  /// // These assertions fail:
  /// assertThat(new URL("http://www.helloworld.org/index.html?sad")).hasNoParameter("sad", null);
  /// assertThat(new URL("http://www.helloworld.org/index.html?sad=much")).hasNoParameter("sad", "much");
  /// ```
  ///
  /// @param name the name of the parameter expected to be absent.
  /// @param value the value of the parameter expected to be absent.
  /// @return `this` assertion object.
  /// @throws AssertionError if `actual` has the expected parameter.
  /// @throws IllegalArgumentException if the query string contains an invalid escape sequence.
  /// @since 2.5.0 / 3.5.0
  public SELF hasNoParameter(String name, String value) {
    return executeAssertion(() -> {
      isNotNull();
      assertHasNoParameter(name, value);
    });
  }

  private void assertHasNoParameter(String name, String unwantedValue) {
    Map<String, List<String>> parameters = parseParameters(actual.getQuery());
    if (parameters.containsKey(name)) {
      List<String> values = parameters.get(name);
      if (values.contains(unwantedValue))
        throw assertionError(shouldHaveNoParameter(actual, name, unwantedValue, values));
    }
  }

  /// Verifies that the actual `URL` is equivalent to the given one after **their parameters are sorted**.
  ///
  /// Example:
  /// ```java
  /// URL url = new URL("http://example.com?a=b&c=d");
  ///
  /// // this assertion succeeds ...
  /// assertThat(url).isEqualToWithSortedQueryParameters(new URL("http://example.com?c=d&a=b"))
  ///                .isEqualToWithSortedQueryParameters(new URL("http://example.com?a=b&c=d"));
  ///
  /// // ... but this one fails as parameters do not match.
  /// assertThat(url).isEqualToWithSortedQueryParameters(new URL("http://example.com?a=b&c=e"));
  ///
  /// // ... and this one fails as domains are different.
  /// assertThat(url).isEqualToWithSortedQueryParameters(new URL("http://example2.com?amp;a=b&c=d"));
  /// ```
  ///
  /// @param expected the expected `URL` to compare actual to.
  /// @return `this` assertion object.
  /// @throws NullPointerException if the given URL is `null`.
  /// @throws AssertionError if the actual `URL` is `null`.
  /// @throws AssertionError if the actual `URL` is not equivalent to the given one after their parameters are sorted.
  /// @since 3.16.0
  public SELF isEqualToWithSortedQueryParameters(URL expected) {
    return executeAssertion(() -> {
      isNotNull();
      assertIsEqualToWithSortedQueryParameters(expected);
    });
  }

  private void assertIsEqualToWithSortedQueryParameters(URL expected) {
    boolean differentNonQueryParams = !extractNonQueryParams(expected).equals(extractNonQueryParams(actual));
    boolean differentSortedQueryParams = !deepEquals(extractSortedQueryParams(expected), extractSortedQueryParams(actual));
    if (differentNonQueryParams || differentSortedQueryParams)
      throw assertionError(shouldBeEqualToWithSortedQueryParameters(actual, expected));
  }

  private static String extractNonQueryParams(URL url) {
    String queryPart = url.getQuery() == null ? "" : url.getQuery();
    return url.toString().replace(queryPart, " ");
  }

  private static String[] extractSortedQueryParams(URL url) {
    String[] queryParams = (url.getQuery() == null ? "" : url.getQuery()).split("&");
    Arrays.sort(queryParams);
    return queryParams;
  }

  /// Returns an [AbstractMapAssert] to make assertions on the decoded query parameters of the actual `URL`
  ///
  /// The map is keyed by parameter name, in query order, and holds all the values of each parameter since a parameter
  /// can be repeated. A parameter without value (e.g. `foo` in `?foo&bar=`) has a `null` value, as
  /// opposed to an empty value (e.g. `bar`).
  ///
  /// Examples:
  ///
  /// ```java
  /// URL url = URI.create("http://www.helloworld.org/index.html?lang=en&tag=java&tag=test").toURL();
  ///
  /// // These assertions succeed:
  /// assertThat(url).parameters()
  ///                .containsOnly(entry("lang", List.of("en")),
  ///                              entry("tag", List.of("java", "test")));
  /// assertThat(url).parameters()
  ///                .containsOnlyKeys("tag", "lang");
  ///
  /// // These assertions fail:
  /// assertThat(url).parameters()
  ///                .containsOnly(entry("lang", List.of("en")));
  /// assertThat(url).parameters()
  ///                .containsEntry("tag", List.of("test", "java"));
  /// ```
  ///
  /// @return a new [AbstractMapAssert] instance for assertions chaining on the query parameters.
  /// @throws AssertionError if `actual` is `null`.
  /// @throws IllegalArgumentException if the query string contains an invalid escape sequence.
  /// @since 3.28.0
  public AbstractMapAssert<?, ?, String, List<String>> parameters() {
    return executeAssertionNavigation(() -> {
      isNotNull();
      return assertThat(parseParameters(actual.getQuery())).withAssertionState(myself);
    }, () -> new MapAssert<>(null));
  }

}
