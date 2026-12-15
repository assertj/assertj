# Contributing

Thank you for your interest in contributing to AssertJ!

We appreciate your effort, and to make sure that your pull request is easy to review, we ask you to note the following guidelines, including legal contributor agreement:

* Use JDK 25 or newer to build the project.
* Use **[AssertJ code Eclipse formatting preferences](eclipse/assertj-eclipse-formatter.xml)** (for IntelliJ IDEA users, you can import it with the [Adapter for Eclipse Code Formatter](https://plugins.jetbrains.com/plugin/6546-adapter-for-eclipse-code-formatter) plugin)
* Write a complete Javadoc for each assertion method with a code example (succeeding and failing assertion(s)).
* Write new Javadoc in Markdown using `///` comments, and convert existing Javadoc to Markdown when updating it.
* As we use JUnit 6, favor `package-private` visibility for test classes and methods.
* When choosing where to place test classes, prefer dedicated test modules such as `assertj-core-tests` and `assertj-guava-tests` over production modules' `src/test` directories. Documentation examples are covered separately in the [Documentation](#documentation) section.
* Write one JUnit test class for each assertion method with the following naming convention: `<AssertClass>_<assertion>_Test`.
* Write test assertions with AssertJ! Let's eat our own dog food.
* The unit test method naming convention is underscore-based (like Python) rather than camel-case; we find it more readable for long test names!
* Successful assertion unit test method names should start with: `should_pass_xxx` (if you find a better test name, use your best judgment and go for it!)
* Failing assertion unit test method names should start with: `should_fail_xxx`. (if you find a better test name, use your best judgment and go for it!)
* Put `GIVEN` `WHEN` `THEN` steps in each test; prefer `BDDAssertions.then` over `Assertions.assertThat` for assertions in the `THEN` step. Steps can be combined or omitted if a separate step does not provide much benefit to test readability; just ensure that the WHEN step (either single or combined) contains the test target.
* Use `AssertionsUtil.expectAssertionError` for tests expecting an `AssertionError` - see `OptionalAssert_containsInstanceOf_Test` below for an example.
* Use static import when it makes the code more readable.
* If possible, add a (fun) code example in [assertj-examples](https://github.com/assertj/assertj-examples) and use it in the Javadoc.
* Execute `./mvnw spotless:apply` before submitting your PR, otherwise the build will fail if the code is not formatted correctly
* You can execute `./mvnw clean verify` to make sure all tests are passing

A good unit test to use as a reference is `OptionalAssert_containsInstanceOf_Test`, here's a sample below:

```java
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
// other imports not shown for brevity

class OptionalAssert_containsInstanceOf_Test {

  @Test
  void should_fail_if_optional_is_empty() {
    // GIVEN
    Optional<Object> actual = Optional.empty();
    // WHEN
    var assertionError = expectAssertionError(() -> assertThat(actual).containsInstanceOf(Object.class));
    // THEN
    then(assertionError).hasMessage(shouldBePresent(actual).create());
  }

  @Test
  void should_pass_if_optional_contains_required_type() {
    // GIVEN
    Optional<String> optional = Optional.of("something");
    // WHEN/THEN
    then(optional).containsInstanceOf(String.class);
  }

}
```

It's okay not to follow some of the rules described above if you have a good reason not to (use your best judgment).

[assertj-examples](https://github.com/assertj/assertj-examples) shows how to efficiently use AssertJ through fun unit test examples, it is a kind of living documentation.

## Rebase your PR on `main` (no merge!)

We prefer integrating PR by squashing all the commits and rebasing it to `main`; if your PR has diverged and needs to get the newer `main` commits, please rebase on `main` but **do not merge `main` in your PR branch** as it will prevent rebasing later on.

## Naming Conventions

### Assertions

Here are some of the `ThrowableAssert` assertions: `hasMessage`, `hasNoCause`, `hasMessageContaining`; for each of them we have a test class, note the naming convention:
* `ThrowableAssert_hasMessage_Test`
* `ThrowableAssert_hasNoCause_Test`
* `ThrowableAssert_hasMessageContaining_Test`

Let's look at the `ThrowableAssert_hasNoCause_Test` test method names (underscore based only):
* `should_pass_if_actual_has_no_cause`
* `should_fail_if_actual_is_null`
* `should_fail_if_actual_has_a_cause`

A good Javadoc example from [`AbstractCharSequenceAssert.containsSequence`](assertj-core/src/main/java/org/assertj/core/api/AbstractCharSequenceAssert.java) includes:
* assertion description
* a code example showing how to use the assertion (succeeding and failing assertion)
* parameters description (if any)
* exceptions description

````java
/// Verifies that the actual [CharSequence] contains the given sequence of values **in the given order without any other values between them**.
///
/// **Breaking change since 2.9.0**: in previous versions this assertion behaved like
/// [containsSubsequence][#containsSubsequence(CharSequence...)] and allowed other values between the sequence values.
///
/// Example:
/// ```java
/// String book = "{ 'title':'A Game of Thrones', 'author':'George Martin'}";
///
/// // this assertion succeeds
/// assertThat(book).containsSequence("'title'", ":", "'A Game of Thrones'");
///
/// // this assertion fails because there are values between the expected sequence (e.g. "'title':'")
/// assertThat(book).containsSequence("{", "A Game of Thrones", "George Martin", "}");
///
/// // this one fails as ":" must come after "'title'"
/// assertThat(book).containsSequence(":", "'title'", "'A Game of Thrones'");
/// ```
///
/// @param values the sequence of charSequence to look for, in order.
/// @return `this` assertion object.
/// @throws NullPointerException if the given sequence of charSequence is `null`.
/// @throws IllegalArgumentException if the given sequence of charSequence is empty.
/// @throws AssertionError if the actual [CharSequence] is `null`.
/// @throws AssertionError if the actual [CharSequence] does not contain the given sequence of values in the given order without any other values between them.
````

You can generate the Javadoc and read it in your browser to see what it actually looks like.

### Navigation Methods

In addition to assertions, AssertJ provides methods that change the object under test to a related one (for example, a field, a property, or a derived value), enabling further type-specific assertions.
Such methods are referred to as _navigation methods_ and are named after the underlying getter or with a meaningful term describing the target element.

Some examples are:
* `first()` and `last()` in `IterableAssert`, providing assertions for the first and last iterable elements
* `get()` in `OptionalAssert`, providing assertions for the value contained in the `Optional` (backed by `Optional#get()`)
* `size()` in `MapAssert`, providing assertions for the size of the `Map` (backed by `Map#size()`)
* `cause()` in `ThrowableAssert`, providing assertions for the cause of the `Throwable` (backed by `Throwable#getCause()`)

The resulting assertions after navigation may also provide a way to return to the object that initiated the navigation.
Such methods are named `returnToX`, where `X` is the type of the previous object under test.

Some examples are:
* `returnToBigDecimal()` in `BigDecimalScaleAssert`
* `returnToFile()` in `FileSizeAssert`
* `returnToIterable()` in `IterableSizeAssert`
* `returnToMap()` in `MapSizeAssert`
* `returnToThrowable()` in `SuppressedExceptionsAssert`

## Documentation

The user guides are written in AsciiDoc and built with [Antora](https://antora.org).
Each module keeps its own guide next to its code:

| Module          | Pages                                              | Code examples included in the pages |
|-----------------|----------------------------------------------------|-------------------------------------|
| `assertj-core`  | `assertj-core/src/docs/antora/modules/ROOT/pages`  | `assertj-tests/assertj-integration-tests/assertj-core-tests/src/test/java/example` |
| `assertj-guava` | `assertj-guava/src/docs/antora/modules/ROOT/pages` | `assertj-guava/src/test/java/example` |

The code examples are compiled with the test sources of the module, so an API change that breaks them fails the build.
They are not executed as tests, because some of them fail on purpose, and they are excluded from `spotless:apply`, because it would strip their AsciiDoc callouts such as `// <1>`.
Pages include them by tag, e.g. `include::example$java/example/core/SimpleAssertionsExample.java[tag=user_guide]`.

To preview your changes, generate the site of the module you are working on:

```shell
./mvnw -pl assertj-core antora
```

Then open `assertj-core/target/site/index.html` in a browser (the build prints the full `file://` URL at the end).
Use `-pl assertj-guava` and `assertj-guava/target/site/index.html` for the Guava guide, or `-pl assertj-core,assertj-guava` to generate both.
The build also generates the module's Javadoc and attaches it to the site, which the guide links to.
Each preview only contains the guide of that module; the complete site is assembled from all AssertJ repositories by [docs.assertj.dev](https://github.com/assertj/docs.assertj.dev).
No Node.js installation is required: the first run downloads Node.js into `target/node` and the Antora packages into the module's `node_modules`.
To use a Node.js installation from your `PATH` instead, add `-Dnode.executable=node`.

## Binary Compatibility

Try to keep [binary compatibility](https://docs.oracle.com/javase/specs/jls/se25/html/jls-13.html) whenever possible.
It means that you can safely:
* Rewrite the body of methods, constructors, and initializers (like static blocks).
* Rewrite code in the above that previously threw exceptions to no longer do so.
* Add fields, methods, and constructors.
* Delete elements declared private.
* Reorder fields, methods, and constructors.
* Move a method higher in a class hierarchy.
* Reorder the list of direct super-interfaces in a class or interface.
* Insert new class or interface types in a type hierarchy.
* Add generics (since the compiler erases them).
* Update package-private elements.

Other changes could compromise binary compatibility.
These are not automatically rejected, but we will carefully evaluate each one to weigh its pros and cons.

## Legal Disclaimer

Project license(s): Apache License Version 2.0

As a contributor:
* You will only submit contributions where you have authored 100% of the content.
* You will only submit contributions to which you have the necessary rights. This means that if you are employed, you have received the necessary permissions from your employer to make the contributions.
* Whatever content you contribute will be provided under the project license(s).
