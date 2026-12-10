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

import static java.util.Arrays.stream;
import static java.util.Objects.requireNonNull;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.description.Description.mostRelevantDescription;
import static org.assertj.core.error.ShouldBe.shouldBe;
import static org.assertj.core.error.ShouldBeEqual.shouldBeEqual;
import static org.assertj.core.error.ShouldBeEqualToValueOfAnotherType.shouldBeEqualToValueOfAnotherType;
import static org.assertj.core.error.ShouldBeExactlyInstanceOf.shouldBeExactlyInstance;
import static org.assertj.core.error.ShouldBeIn.shouldBeIn;
import static org.assertj.core.error.ShouldBeInstance.shouldBeInstance;
import static org.assertj.core.error.ShouldBeInstanceOfAny.shouldBeInstanceOfAny;
import static org.assertj.core.error.ShouldBeOfClassIn.shouldBeOfClassIn;
import static org.assertj.core.error.ShouldBeSame.shouldBeSame;
import static org.assertj.core.error.ShouldHave.shouldHave;
import static org.assertj.core.error.ShouldHaveSameClass.shouldHaveSameClass;
import static org.assertj.core.error.ShouldHaveSameHashCode.shouldHaveSameHashCode;
import static org.assertj.core.error.ShouldHaveToString.shouldHaveToString;
import static org.assertj.core.error.ShouldMatch.shouldMatch;
import static org.assertj.core.error.ShouldNotBe.shouldNotBe;
import static org.assertj.core.error.ShouldNotBeEqual.shouldNotBeEqual;
import static org.assertj.core.error.ShouldNotBeExactlyInstanceOf.shouldNotBeExactlyInstance;
import static org.assertj.core.error.ShouldNotBeIn.shouldNotBeIn;
import static org.assertj.core.error.ShouldNotBeInstance.shouldNotBeInstance;
import static org.assertj.core.error.ShouldNotBeInstanceOfAny.shouldNotBeInstanceOfAny;
import static org.assertj.core.error.ShouldNotBeNull.shouldNotBeNull;
import static org.assertj.core.error.ShouldNotBeOfClassIn.shouldNotBeOfClassIn;
import static org.assertj.core.error.ShouldNotBeSame.shouldNotBeSame;
import static org.assertj.core.error.ShouldNotHave.shouldNotHave;
import static org.assertj.core.error.ShouldNotHaveSameClass.shouldNotHaveSameClass;
import static org.assertj.core.error.ShouldNotHaveSameHashCode.shouldNotHaveSameHashCode;
import static org.assertj.core.error.ShouldNotHaveToString.shouldNotHaveToString;
import static org.assertj.core.error.ShouldNotMatch.shouldNotMatch;
import static org.assertj.core.error.ShouldSatisfy.shouldSatisfy;
import static org.assertj.core.error.ShouldSatisfy.shouldSatisfyAll;
import static org.assertj.core.extractor.Extractors.byName;
import static org.assertj.core.extractor.Extractors.extractedDescriptionOf;
import static org.assertj.core.internal.CommonValidations.assertNotNull;
import static org.assertj.core.internal.CommonValidations.checkConditionIsNotNull;
import static org.assertj.core.internal.CommonValidations.checkTypeIsNotNull;
import static org.assertj.core.util.Lists.list;
import static org.assertj.core.util.Preconditions.checkArgument;
import static org.assertj.core.util.Strings.formatIfArgs;

import java.lang.reflect.ParameterizedType;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.assertj.core.annotation.CheckReturnValue;
import org.assertj.core.api.AssertFactory.ValueProvider;
import org.assertj.core.api.comparisonstrategy.ComparisonStrategy;
import org.assertj.core.api.comparisonstrategy.StandardComparisonStrategy;
import org.assertj.core.api.recursive.assertion.RecursiveAssertionConfiguration;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.assertj.core.condition.AllOf;
import org.assertj.core.configuration.ConfigurationProvider;
import org.assertj.core.description.Description;
import org.assertj.core.error.AssertionErrorCreator;
import org.assertj.core.error.ErrorMessageFactory;
import org.assertj.core.error.MessageFormatter;
import org.assertj.core.internal.annotation.Contract;
import org.assertj.core.presentation.PredicateDescription;
import org.assertj.core.presentation.Representation;

/**
 * Base class for all assertions.
 *
 * @param <SELF>   the "self" type of this assertion class. Please read &quot;<a href="https://bit.ly/1IZIRcY"
 *                 target="_blank">Emulating 'self types' using Java Generics to simplify fluent API implementation</a>&quot;
 *                 for more details.
 * @param <ACTUAL> the type of the "actual" value.
 * @author Alex Ruiz
 * @author Joel Costigliola
 * @author Mikhail Mazursky
 * @author Nicolas François
 */
public abstract class AbstractAssert<SELF extends AbstractAssert<SELF, ACTUAL>, ACTUAL> implements Assert<SELF, ACTUAL> {

  // https://github.com/assertj/assertj/issues/1128
  /**
   * Controls whether invoking {@link #equals(Object)} throws an {@link UnsupportedOperationException}.
   */
  public static boolean throwUnsupportedExceptionOnEquals = true;

  private static final String ORG_ASSERTJ = "org.assert";

  // the strategy used to compare actual with other values, set by usingComparator or element comparators for groups,
  // defaultComparisonStrategy() only returns constants so it can be called while this object is being constructed
  ComparisonStrategy comparisonStrategy = defaultComparisonStrategy();

  // TODO reduce the visibility of the fields annotated with @VisibleForTesting
  /**
   * the assertion info
   */
  public WritableAssertionInfo info;

  // visibility is protected to allow us write custom assertions that need access to actual
  /**
   * the actual value
   */
  protected final ACTUAL actual;
  /**
   * the current assertion
   */
  protected final SELF myself;

  // TODO reduce the visibility of the fields annotated with @VisibleForTesting
  // = ConfigurationProvider.CONFIGURATION_PROVIDER.representation(); ?
  static Representation customRepresentation = null;

  // TODO reduce the visibility of the fields annotated with @VisibleForTesting
  AssertionErrorCreator assertionErrorCreator;

  // TODO reduce the visibility of the fields annotated with @VisibleForTesting
  static boolean printAssertionsDescription;

  private static Consumer<Description> descriptionConsumer;

  // When non-null, assertion errors are handled by this handler instead of being thrown directly.
  // Used by soft assertions (collect errors) and assumptions (convert to assumption exceptions).
  AssertionErrorHandler assertionErrorHandler;

  // When true in soft-assertion mode, all subsequent assertions on this instance are no-ops.
  // Set by navigation methods (e.g. extracting) when they find actual == null after a failed
  // soft null-guard, so that downstream assertions on the navigated (null) value do not
  // pile up errors they cannot possibly succeed. Propagated by withAssertionState.
  boolean skipAssertions;

  // Depth counter for nested soft assertion call detection (replaces stack trace scanning)
  private static final ThreadLocal<Integer> SOFT_CALL_DEPTH = ThreadLocal.withInitial(() -> 0);

  // we prefer not to use Class<? extends S> selfType because it would force inherited
  // constructor to cast with a compiler warning
  // let's keep compiler warning internal (when we can) and not expose them to our end users.
  /**
   * Creates a new assertion.
   *
   * @param actual the actual value to verify
   * @param selfType the type of the concrete assertion
   */
  @SuppressWarnings("unchecked")
  protected AbstractAssert(ACTUAL actual, Class<?> selfType) {
    myself = (SELF) selfType.cast(this);
    this.actual = actual;
    info = new WritableAssertionInfo(customRepresentation);
    assertionErrorCreator = AssertionErrorCreator.instance();
  }

  /**
   * Wraps an assertion method body for soft assertion support.
   * When {@code softAssertionCollector} is set, catches {@link AssertionError} and collects it
   * instead of throwing. Uses a depth counter to handle nested calls (e.g., {@code isTrue()}
   * calling {@code isEqualTo(true)}) — only the outermost call catches and collects.
   *
   * @param body the assertion logic to execute
   * @return {@code myself} for fluent chaining
   */
  protected SELF executeAssertion(Runnable body) {
    if (assertionErrorHandler == null) {
      body.run();
      return myself;
    }
    if (skipAssertions) return myself;
    int depth = SOFT_CALL_DEPTH.get();
    SOFT_CALL_DEPTH.set(depth + 1);
    try {
      body.run();
      if (depth == 0) assertionErrorHandler.succeeded();
    } catch (AssertionError e) {
      if (depth > 0) throw e;
      assertionErrorHandler.handleError(e);
    } finally {
      SOFT_CALL_DEPTH.set(depth);
    }
    return myself;
  }

  /**
   * Wraps a navigation method that returns a different assert type and also performs assertion checks.
   * In soft mode, catches {@link AssertionError} from the assertion guards, collects it, and returns a
   * dead-chain assertion built from {@code assertSupplier} (marked with {@link #skipAssertions} so
   * that subsequent chained assertions no-op instead of throwing a {@link RuntimeException}).
   *
   * @param <T>            the return type of the navigation method
   * @param navigationCode the navigation method logic to execute
   * @param assertSupplier supplies a fresh assertion instance to mark as dead-chain when a soft
   *                       assertion error is collected; typically wraps {@code null} or empty actual as the value won't be used.
   * @return the navigation result, or a dead-chain assertion if an assertion error was collected in soft mode
   */
  protected <T extends AbstractAssert<?, ?>> T executeAssertionNavigation(Supplier<T> navigationCode,
                                                                          Supplier<T> assertSupplier) {
    if (assertionErrorHandler == null) {
      try {
        return navigationCode.get();
      } catch (AssertionError | RuntimeException e) {
        throw e;
      } catch (Exception e) {
        throw new RuntimeException(e);
      }
    }
    if (skipAssertions) return markAsDeadChain(assertSupplier.get());
    int depth = SOFT_CALL_DEPTH.get();
    SOFT_CALL_DEPTH.set(depth + 1);
    try {
      T navigatedAssert = navigationCode.get();
      if (depth == 0) assertionErrorHandler.succeeded();
      return navigatedAssert;
    } catch (AssertionError e) {
      if (depth > 0) throw e;
      assertionErrorHandler.handleError(e);
      return markAsDeadChain(assertSupplier.get());
    } catch (RuntimeException e) {
      throw e;
    } catch (Exception e) {
      throw new RuntimeException(e);
    } finally {
      SOFT_CALL_DEPTH.set(depth);
    }
  }

  /**
   * Exposes the {@link WritableAssertionInfo} used in the current assertion for better extensibility.<br> When writing
   * your own assertion class, you can use the returned {@link WritableAssertionInfo} to change the error message and
   * still keep the description set by the assertion user.
   *
   * @return the {@link WritableAssertionInfo} used in the current assertion
   */
  public WritableAssertionInfo getWritableAssertionInfo() {
    return info;
  }

  /**
   * Returns the comparison strategy used by this assertion.
   *
   * @return the comparison strategy
   */
  protected ComparisonStrategy getComparisonStrategy() {
    return comparisonStrategy;
  }

  /**
   * Throw an assertion error based on information in this assertion. Equivalent to:
   * <pre><code class='java'>throw assertionError(errorMessage, arguments);</code></pre>
   * <p>
   * This method is a thin wrapper around {@link #failure(String, Object...) assertionError()} - see that method for a more detailed
   * description.
   * <p>
   * Note that generally speaking, using {@link #failure(String, Object...) assertionError()} directly is preferable to using this
   * wrapper method, as the compiler and other code analysis tools will be able to tell that the statement will never return
   * normally and respond appropriately.
   *
   * @param errorMessage the error message to format
   * @param arguments    the arguments referenced by the format specifiers in the errorMessage string.
   * @see #failWithActualExpectedAndMessage(Object, Object, String, Object...)
   * @see #failure(String, Object...)
   */
  @Contract("_, _ -> fail")
  protected void failWithMessage(String errorMessage, Object... arguments) {
    throw failure(errorMessage, arguments);
  }

  /**
   * Generate a custom assertion error using the information in this assertion.
   * <p>
   * This is a utility method to ease writing custom assertions classes using {@link String#format(String, Object...)} specifiers
   * in the error message.
   * <p>
   * Moreover, this method honors any description set with {@link #as(String, Object...)} or overridden error message
   * defined by the user with {@link #overridingErrorMessage(String, Object...)}.
   * <p>
   * Example:
   * <pre><code class='java'> public TolkienCharacterAssert hasName(String name) {
   *   // check that actual TolkienCharacter we want to make assertions on is not null.
   *   isNotNull();
   *
   *   // check condition
   *   if (!actual.getName().equals(name)) {
   *     failWithMessage(&quot;Expected character's name to be &lt;%s&gt; but was &lt;%s&gt;&quot;, name, actual.getName());
   *   }
   *
   *   // return the current assertion for method chaining
   *   return this;
   * }</code></pre>
   *
   * @param errorMessage the error message to format
   * @param arguments    the arguments referenced by the format specifiers in the errorMessage string.
   * @return The generated assertion error.
   * @see #failureWithActualExpected(Object, Object, String, Object...)
   * @see #failWithMessage(String, Object...)
   */
  protected AssertionError failure(String errorMessage, Object... arguments) {
    var assertionError = AssertionErrorCreator.instance().errorWithOverriddenMessage(info);
    if (assertionError == null) {
      // error message was not overridden, build it.
      String description = MessageFormatter.instance().format(info.description(), info.representation(), "");
      assertionError = assertionErrorCreator.assertionError(info, description + errorMessage.formatted(arguments));
    }
    assertionErrorCreator.removeAssertJRelatedElementsFromStackTraceIfNeeded(assertionError);
    removeCustomAssertRelatedElementsFromStackTraceIfNeeded(assertionError);
    return assertionError;
  }

  /**
   * Throw an assertion error based on information in this assertion. Equivalent to:
   * <pre><code class='java'>throw failureWithActualExpected(actual, expected, errorMessageFormat, arguments);</code></pre>
   * <p>
   * This method is a thin wrapper around {@link #failureWithActualExpected(Object, Object, String, Object...) failureWithActualExpected()} -
   * see that method for a more detailed description. Note that generally speaking, using
   * {@link #failureWithActualExpected(Object, Object, String, Object...) failureWithActualExpected()} directly is
   * preferable to using this wrapper method, as the compiler and other code analysis tools will be able to tell that the
   * statement will never return normally and respond appropriately.
   *
   * @param actual             the actual object that was found during the test
   * @param expected           the object that was expected
   * @param errorMessageFormat the error message to format
   * @param arguments          the arguments referenced by the format specifiers in the errorMessage string.
   * @see #failWithMessage(String, Object...)
   * @see #failureWithActualExpected(Object, Object, String, Object...)
   */
  @Contract("_, _, _, _ -> fail")
  protected void failWithActualExpectedAndMessage(Object actual, Object expected, String errorMessageFormat,
                                                  Object... arguments) {
    throw failureWithActualExpected(actual, expected, errorMessageFormat, arguments);
  }

  /**
   * Generate a custom assertion error using the information in this assertion, using the given actual and expected values.
   * <p>
   * This is a utility method to ease writing custom assertions classes using {@link String#format(String, Object...)} specifiers
   * in the error message with actual and expected values.
   * <p>
   * Moreover, this method honors any description set with {@link #as(String, Object...)} or overridden error message
   * defined by the user with {@link #overridingErrorMessage(String, Object...)}.
   * <p>
   * This method also sets the "actual" and "expected" fields of the assertion if available (eg, if OpenTest4J is on the path).
   * This aids IDEs to produce visual diffs of the resulting values.
   * <p>
   * Example:
   * <pre><code class='java'> public TolkienCharacterAssert hasName(String name) {
   *   // check that actual TolkienCharacter we want to make assertions on is not null.
   *   isNotNull();
   *
   *   // check condition
   *   if (!actual.getName().equals(name)) {
   *     throw failureWithActualExpected(actual.getName(), name, &quot;Expected character's name to be &lt;%s&gt; but was &lt;%s&gt;&quot;, name, actual.getName());
   *   }
   *
   *   // return the current assertion for method chaining
   *   return this;
   * }</code></pre>
   *
   * @param actual             the actual object that was found during the test
   * @param expected           the object that was expected
   * @param errorMessageFormat the error message to format
   * @param arguments          the arguments referenced by the format specifiers in the errorMessage string.
   * @return The generated assertion error.
   * @see #failure(String, Object...)
   * @see #failWithActualExpectedAndMessage(Object, Object, String, Object...)
   */
  protected AssertionError failureWithActualExpected(Object actual, Object expected, String errorMessageFormat,
                                                     Object... arguments) {
    String errorMessage = Optional.ofNullable(info.overridingErrorMessage())
                                  .orElse(errorMessageFormat.formatted(arguments));
    String description = MessageFormatter.instance().format(info.description(), info.representation(), errorMessage);
    AssertionError assertionError = assertionErrorCreator.assertionError(info, description, actual, expected);
    assertionErrorCreator.removeAssertJRelatedElementsFromStackTraceIfNeeded(assertionError);
    removeCustomAssertRelatedElementsFromStackTraceIfNeeded(assertionError);
    return assertionError;
  }

  /**
   * Utility method to throw an {@link AssertionError} given a {@link org.assertj.core.error.BasicErrorMessageFactory}.
   * <p>
   * Instead of writing ...
   *
   * <pre><code class='java'> throw AssertionErrorCreator.instance().assertionError(info, ShouldBePresent.shouldBePresent());</code></pre>
   * ... you can simply write :
   *
   * <pre><code class='java'> throwAssertionError(info, ShouldBePresent.shouldBePresent());</code></pre>
   *
   * @param errorMessageFactory used to define the error message.
   * @throws AssertionError with a message corresponding to the given {@code BasicErrorMessageFactory}.
   */
  protected void throwAssertionError(ErrorMessageFactory errorMessageFactory) {
    throw assertionError(errorMessageFactory);
  }

  /**
   * Creates an assertion error from the given error message factory.
   *
   * @param errorMessageFactory the factory used to create the error message
   * @return the assertion error
   */
  protected AssertionError assertionError(ErrorMessageFactory errorMessageFactory) {
    var assertionError = AssertionErrorCreator.instance().assertionError(info, errorMessageFactory);
    removeCustomAssertRelatedElementsFromStackTraceIfNeeded(assertionError);
    return assertionError;
  }

  /// Creates an assertion error from the given error message factory, with the given actual and expected values so that
  /// IDEs can show a diff between them.
  ///
  /// @param errorMessageFactory the factory used to create the error message
  /// @param actual the actual value used for the IDE diff
  /// @param expected the expected value used for the IDE diff
  /// @return the assertion error
  AssertionError assertionError(ErrorMessageFactory errorMessageFactory, Object actual, Object expected) {
    var assertionError = AssertionErrorCreator.instance().assertionError(info, errorMessageFactory, actual, expected);
    removeCustomAssertRelatedElementsFromStackTraceIfNeeded(assertionError);
    return assertionError;
  }

  private void removeCustomAssertRelatedElementsFromStackTraceIfNeeded(AssertionError assertionError) {
    if (!AssertionErrorCreator.instance().isRemoveAssertJRelatedElementsFromStackTrace()) return;
    if (isAssertjAssertClass()) return;

    StackTraceElement[] newStackTrace = Arrays.stream(assertionError.getStackTrace())
                                              .filter(element -> !isElementOfCustomAssert(element))
                                              .toArray(StackTraceElement[]::new);
    assertionError.setStackTrace(newStackTrace);
  }

  private boolean isAssertjAssertClass() {
    return getClass().getName().startsWith(ORG_ASSERTJ);
  }

  /**
   * Checks whether the given stack trace element belongs to this custom assertion hierarchy.
   *
   * @param stackTraceElement the stack trace element to check
   * @return whether the element belongs to the custom assertion hierarchy
   */
  protected boolean isElementOfCustomAssert(StackTraceElement stackTraceElement) {
    Class<?> currentAssertClass = getClass();
    while (currentAssertClass != AbstractAssert.class) {
      if (stackTraceElement.getClassName().equals(currentAssertClass.getName())) return true;
      currentAssertClass = currentAssertClass.getSuperclass();
    }
    return false;
  }

  /**
   * Use hexadecimal object representation instead of standard representation in error messages.
   * <p>
   * It can be useful when comparing UNICODE characters - many unicode chars have duplicate characters assigned, it is
   * thus impossible to find differences from the standard error message:
   * <p>
   * With standard message:
   * <pre><code class='java'> assertThat("µµµ").contains("μμμ");
   *
   * java.lang.AssertionError:
   * Expecting:
   *   &lt;"µµµ"&gt;
   * to contain:
   *   &lt;"μμμ"&gt;</code></pre>
   * <p>
   * With Hexadecimal message:
   * <pre><code class='java'> assertThat("µµµ").inHexadecimal().contains("μμμ");
   *
   * java.lang.AssertionError:
   * Expecting:
   *   &lt;"['00B5', '00B5', '00B5']"&gt;
   * to contain:
   *   &lt;"['03BC', '03BC', '03BC']"&gt;</code></pre>
   *
   * @return {@code this} assertion object.
   */
  @CheckReturnValue
  protected SELF inHexadecimal() {
    info.useHexadecimalRepresentation();
    return myself;
  }

  /**
   * Use binary object representation instead of standard representation in error messages.
   * <p>
   * Example:
   * <pre><code class='java'> assertThat(1).inBinary().isEqualTo(2);
   *
   * org.opentest4j.AssertionFailedError:
   * expected: 0b00000000_00000000_00000000_00000010
   *  but was: 0b00000000_00000000_00000000_00000001</code></pre>
   *
   * @return {@code this} assertion object.
   */
  @CheckReturnValue
  protected SELF inBinary() {
    info.useBinaryRepresentation();
    return myself;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  @CheckReturnValue
  public SELF describedAs(Description description) {
    info.description(description);
    if (printAssertionsDescription) printDescriptionText();
    if (descriptionConsumer != null) descriptionConsumer.accept(description);
    return myself;
  }

  private void printDescriptionText() {
    String descriptionText = info.descriptionText();
    if (!descriptionText.isEmpty()) System.out.println(descriptionText);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isEqualTo(Object expected) {
    if (actual instanceof AbstractAssert<?, ?> && throwUnsupportedExceptionOnEquals) {
      throw new UnsupportedOperationException("Attempted to compare an assertion object to another object using 'isEqualTo'. "
                                              + "This is not supported. Perhaps you meant 'isSameAs' instead?");
    }

    return executeAssertion(() -> {
      if (!isEqualAccordingToComparisonStrategy(expected)) throw actualShouldBeEqualError(expected);
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isNotEqualTo(Object other) {
    if (actual instanceof AbstractAssert<?, ?> && throwUnsupportedExceptionOnEquals) {
      throw new UnsupportedOperationException("Attempted to compare an assertion object to another object using 'isNotEqualTo'. "
                                              + "This is not supported. Perhaps you meant 'isNotSameAs' instead?");
    }

    return executeAssertion(() -> {
      if (isEqualAccordingToComparisonStrategy(other))
        throw assertionError(shouldNotBeEqual(actual, other, comparisonStrategyToReport(other)));
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void isNull() {
    executeAssertion(this::assertActualIsNull);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isNotNull() {
    return executeAssertion(() -> assertNotNull(info, actual));
  }

  /**
   * Verifies that the actual value is not {@code null}, using the given description if none is set.
   *
   * @param description the fallback assertion description
   * @return this assertion object
   */
  protected SELF isNotNull(String description) {
    return executeAssertion(() -> {
      if (!info.hasDescription()) {
        info.description(description);
      }
      assertNotNull(info, actual);
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isSameAs(Object expected) {
    return executeAssertion(() -> assertIsSameAs(actual, expected));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isNotSameAs(Object other) {
    return executeAssertion(() -> assertIsNotSameAs(actual, other));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isIn(Object... values) {
    return executeAssertion(() -> assertIsIn(asIterable(values)));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isNotIn(Object... values) {
    return executeAssertion(() -> assertIsNotIn(asIterable(values)));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isIn(Iterable<?> values) {
    return executeAssertion(() -> assertIsIn(values));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isNotIn(Iterable<?> values) {
    return executeAssertion(() -> assertIsNotIn(values));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF is(Condition<? super ACTUAL> condition) {
    return executeAssertion(() -> assertIs(actual, condition));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isNot(Condition<? super ACTUAL> condition) {
    return executeAssertion(() -> assertIsNot(condition));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF has(Condition<? super ACTUAL> condition) {
    return executeAssertion(() -> assertHas(condition));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF doesNotHave(Condition<? super ACTUAL> condition) {
    return executeAssertion(() -> assertDoesNotHave(condition));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF satisfies(Condition<? super ACTUAL> condition) {
    return executeAssertion(() -> assertSatisfies(condition));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  @CheckReturnValue
  public <ASSERT extends AbstractAssert<?, ?>> ASSERT asInstanceOf(InstanceOfAssertFactory<?, ASSERT> instanceOfAssertFactory) {
    requireNonNull(instanceOfAssertFactory, shouldNotBeNull("instanceOfAssertFactory")::create);

    ValueProvider<?> isInstanceOfValueProvider = type -> {
      if (actual == null) return null;
      if (type instanceof Class<?> clazz) {
        isInstanceOf(clazz);
      } else if (type instanceof ParameterizedType parameterizedType) {
        isInstanceOf((Class<?>) parameterizedType.getRawType());
      }
      return actual;
    };

    return (ASSERT) instanceOfAssertFactory.createAssert(isInstanceOfValueProvider).withAssertionState(myself);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isInstanceOf(Class<?> type) {
    return executeAssertion(() -> assertIsInstanceOf(actual, type));
  }

  /**
   * {@inheritDoc}
   */
  @SuppressWarnings("unchecked")
  @Override
  public <T> SELF isInstanceOfSatisfying(Class<T> type, Consumer<T> requirements) {
    return executeAssertion(() -> {
      assertIsInstanceOf(actual, type);
      requireNonNull(requirements, "The Consumer<T> expressing the assertions requirements must not be null");
      requirements.accept((T) actual);
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isInstanceOfAny(Class<?>... types) {
    return executeAssertion(() -> assertIsInstanceOfAny(actual, types));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isNotInstanceOf(Class<?> type) {
    return executeAssertion(() -> assertIsNotInstanceOf(actual, type));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isNotInstanceOfAny(Class<?>... types) {
    return executeAssertion(() -> assertIsNotInstanceOfAny(actual, types));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF hasSameClassAs(Object other) {
    return executeAssertion(() -> {
      if (!actualHasSameClassAs(other)) throw assertionError(shouldHaveSameClass(actual, other));
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF hasToString(String expectedToString) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      String actualToString = actual.toString();
      if (!java.util.Objects.equals(actualToString, expectedToString))
        throw assertionError(shouldHaveToString(actualToString, expectedToString), actualToString, expectedToString);
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF hasToString(String expectedStringTemplate, Object... args) {
    requireNonNull(expectedStringTemplate, "The expectedStringTemplate must not be null");
    return hasToString(expectedStringTemplate.formatted(args));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF doesNotHaveToString(String otherToString) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      if (java.util.Objects.equals(actual.toString(), otherToString)) throw assertionError(shouldNotHaveToString(otherToString));
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF doesNotHaveToString(String expectedStringTemplate, Object... args) {
    requireNonNull(expectedStringTemplate, "The expectedStringTemplate must not be null");
    return doesNotHaveToString(expectedStringTemplate.formatted(args));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF doesNotHaveSameClassAs(Object other) {
    return executeAssertion(() -> {
      if (actualHasSameClassAs(other)) throw assertionError(shouldNotHaveSameClass(actual, other));
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isExactlyInstanceOf(Class<?> type) {
    return executeAssertion(() -> assertIsExactlyInstanceOf(actual, type));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isNotExactlyInstanceOf(Class<?> type) {
    return executeAssertion(() -> assertIsNotExactlyInstanceOf(actual, type));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isOfAnyClassIn(Class<?>... types) {
    return executeAssertion(() -> assertIsOfAnyClassIn(actual, types));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF isNotOfAnyClassIn(Class<?>... types) {
    return executeAssertion(() -> assertIsNotOfAnyClassIn(actual, types));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  @CheckReturnValue
  public AbstractStringAssert<?> asString() {
    return executeAssertionNavigation(() -> {
      isNotNull();
      return assertThat(actual.toString()).withAssertionState(myself);
    }, StringAssert::nullStringAssert);
  }

  /**
   * The description of this assertion set with {@link #describedAs(String, Object...)} or
   * {@link #describedAs(Description)}.
   *
   * @return the description String representation of this assertion.
   */
  public String descriptionText() {
    return info.descriptionText();
  }

  /**
   * Overrides AssertJ default error message by the given one.
   * <p>
   * You must set it <b>before</b> calling the assertion otherwise it is ignored as the failing assertion breaks
   * the chained call by throwing an AssertionError.
   * <p>
   * The new error message is built using {@link String#format(String, Object...)} if you provide args parameter (if you
   * don't, the error message is taken as it is).
   * <p>
   * Example:
   * <pre><code class='java'>assertThat(player.isRookie()).overridingErrorMessage(&quot;Expecting Player &lt;%s&gt; to be a rookie but was not.&quot;, player)
   *                              .isTrue();</code></pre>
   *
   * @param newErrorMessage the error message that will replace the default one provided by Assertj.
   * @param args            the args used to fill the error message as in {@link String#format(String, Object...)}.
   * @return this assertion object.
   */
  @CheckReturnValue
  public SELF overridingErrorMessage(String newErrorMessage, Object... args) {
    info.overridingErrorMessage(formatIfArgs(newErrorMessage, args));
    return myself;
  }

  /**
   * Overrides AssertJ default error message by the given one.
   * <p>
   * The new error message is only built if the assertion fails (by consuming the given supplier), this is useful if building messages is expensive.
   * <p>
   * You must set the message <b>before</b> calling the assertion otherwise it is ignored as the failing assertion breaks
   * the call chain by throwing an {@link AssertionError}.
   * <p>
   * Example:
   * <pre><code class='java'>assertThat(player.isRookie()).overridingErrorMessage(() -&gt; &quot;Expecting Player to be a rookie but was not.&quot;)
   *                             .isTrue();</code></pre>
   *
   * @param supplier the supplier supplies error message that will replace the default one provided by Assertj.
   * @return this assertion object.
   */
  @CheckReturnValue
  public SELF overridingErrorMessage(Supplier<String> supplier) {
    info.overridingErrorMessage(supplier);
    return myself;
  }

  /**
   * Alternative method for {@link AbstractAssert#overridingErrorMessage}
   * <p>
   * You must set it <b>before</b> calling the assertion otherwise it is ignored as the failing assertion breaks
   * the chained call by throwing an AssertionError.
   * <p>
   * Example:
   * <pre><code class='java'>assertThat(player.isRookie()).withFailMessage(&quot;Expecting Player &lt;%s&gt; to be a rookie but was not.&quot;, player)
   *                              .isTrue();</code></pre>
   *
   * @param newErrorMessage the error message that will replace the default one provided by Assertj.
   * @param args            the args used to fill error message as in {@link String#format(String, Object...)}.
   * @return this assertion object.
   */
  @CheckReturnValue
  public SELF withFailMessage(String newErrorMessage, Object... args) {
    return overridingErrorMessage(newErrorMessage, args);
  }

  /**
   * Alternative method for {@link AbstractAssert#overridingErrorMessage}
   * <p>
   * The new error message is only built if the assertion fails (by consuming the given supplier), this is useful if building messages is expensive.
   * <p>
   * You must set the message <b>before</b> calling the assertion otherwise it is ignored as the failing assertion breaks
   * the call chain by throwing an {@link AssertionError}.
   * <p>
   * Example:
   * <pre><code class='java'>assertThat(player.isRookie()).withFailMessage(() -&gt; &quot;Expecting Player to be a rookie but was not.&quot;)
   *                              .isTrue();</code></pre>
   *
   * @param supplier the supplier supplies error message that will replace the default one provided by Assertj.
   * @return this assertion object.
   */
  @CheckReturnValue
  public SELF withFailMessage(Supplier<String> supplier) {
    return overridingErrorMessage(supplier);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  @CheckReturnValue
  public SELF withThreadDumpOnError() {
    info.enablePrintThreadDumpOnError();
    return myself;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  @CheckReturnValue
  public SELF withRepresentation(Representation representation) {
    info.useRepresentation(representation);
    return myself;
  }

  /**
   * {@inheritDoc}
   *
   * @throws UnsupportedOperationException if this method is called.
   * @deprecated use {@link #isEqualTo} instead
   */
  @Override
  @Deprecated(since = "3")
  public boolean equals(Object obj) {
    if (throwUnsupportedExceptionOnEquals) {
      throw new UnsupportedOperationException("'equals' is not supported... maybe you intended to call 'isEqualTo'");
    }
    return super.equals(obj);
  }

  /**
   * Always returns 1.
   *
   * @return 1.
   */
  @Override
  public int hashCode() {
    return 1;
  }

  /**
   * Verifies that the actual object matches the given predicate.
   * <p>
   * Example:
   * <pre><code class='java'> assertThat(player).matches(p -&gt; p.isRookie());</code></pre>
   *
   * @param predicate the {@link Predicate} to match
   * @return {@code this} assertion object.
   * @throws AssertionError       if {@code actual} does not match the given {@link Predicate}.
   * @throws NullPointerException if given {@link Predicate} is null.
   */
  public SELF matches(Predicate<? super ACTUAL> predicate) {
    return matches(predicate, PredicateDescription.GIVEN.description);
  }

  /**
   * Verifies that the actual object matches the given predicate, the predicate description is used to get an
   * informative error message.
   * <p>
   * Example:
   * <pre><code class='java'> assertThat(player).matches(p -&gt; p.isRookie(), "is rookie");</code></pre>
   * <p>
   * The error message contains the predicate description, in our example, it is:
   * <pre><code class='java'> Expecting:
   *   &lt;player&gt;
   * to match 'is rookie' predicate.</code></pre>
   *
   * @param predicate            the {@link Predicate} to match
   * @param predicateDescription a description of the {@link Predicate} used in the error message
   * @return {@code this} assertion object.
   * @throws AssertionError       if {@code actual} does not match the given {@link Predicate}.
   * @throws NullPointerException if given {@link Predicate} is null.
   * @throws NullPointerException if given predicateDescription is null.
   */
  public SELF matches(Predicate<? super ACTUAL> predicate, String predicateDescription) {
    requireNonNull(predicate, "The predicate must not be null");
    return executeAssertion(() -> {
      if (predicate.test(actual)) {
        return;
      }
      throw AssertionErrorCreator.instance().assertionError(info, shouldMatch(actual, predicate,
                                                                              new PredicateDescription(predicateDescription)));
    });
  }

  /**
   * Verifies that the actual object does not match the given predicate.
   * <p>
   * Example:
   *
   * <pre><code class='java'> assertThat(player).doesNotMatch(p -&gt; p.isRookie());</code></pre>
   *
   * @param predicate the {@link Predicate} not to match
   * @return {@code this} assertion object.
   * @throws AssertionError       if {@code actual} matches the given {@link Predicate}.
   * @throws NullPointerException if given {@link Predicate} is null.
   */
  public SELF doesNotMatch(Predicate<? super ACTUAL> predicate) {
    return doesNotMatch(predicate, PredicateDescription.GIVEN);
  }

  /**
   * Verifies that the actual object does not match the given predicate,
   * the predicate description is used to get an informative error message.
   * <p>
   * Example:
   *
   * <pre><code class='java'> assertThat(player).doesNotMatch(p -&gt; p.isRookie(), "is rookie");</code></pre>
   * <p>
   * The error message contains the predicate description, in our example, it is:
   *
   * <pre><code class='java'> Expecting:
   *   &lt;player&gt;
   * not to match 'is rookie' predicate.</code></pre>
   *
   * @param predicate            the {@link Predicate} not to match
   * @param predicateDescription a description of the {@link Predicate} used in the error message
   * @return {@code this} assertion object.
   * @throws AssertionError       if {@code actual} matches the given {@link Predicate}.
   * @throws NullPointerException if given {@link Predicate} is null.
   * @throws NullPointerException if given predicateDescription is null.
   */
  public SELF doesNotMatch(Predicate<? super ACTUAL> predicate, String predicateDescription) {
    return doesNotMatch(predicate, new PredicateDescription(predicateDescription));
  }

  /**
   * Verifies that the actual object satisfied the given requirements expressed as {@link Consumer}s.
   * <p>
   * This is useful to perform a group of assertions on a single object, each passed assertion is evaluated and all failures are reported (to be precise each assertion can lead to one failure max).
   * <p>
   * Grouping assertions example :
   * <pre><code class='java'> // second constructor parameter is the light saber color
   * Jedi yoda = new Jedi("Yoda", "Green");
   * Jedi luke = new Jedi("Luke Skywalker", "Green");
   *
   * Consumer&lt;Jedi&gt; redLightSaber = jedi -&gt; assertThat(jedi.getLightSaberColor()).isEqualTo("Red");
   * Consumer&lt;Jedi&gt; greenLightSaber = jedi -&gt; assertThat(jedi.getLightSaberColor()).isEqualTo("Green");
   * Consumer&lt;Jedi&gt; notDarth = jedi -&gt; assertThat(jedi.getName()).doesNotContain("Darth");
   * Consumer&lt;Jedi&gt; darth = jedi -&gt; assertThat(jedi.getName()).contains("Darth");
   *
   * // assertions succeed:
   * assertThat(yoda).satisfies(greenLightSaber);
   * assertThat(luke).satisfies(greenLightSaber, notDarth);
   *
   * // assertions fail:
   * Jedi vader = new Jedi("Darth Vader", "Red");
   * assertThat(vader).satisfies(greenLightSaber);
   * assertThat(vader).satisfies(darth, greenLightSaber);
   * assertThat(vader).satisfies(greenLightSaber, notDarth);</code></pre>
   * <p>
   * In the following example, {@code satisfies} prevents the need to define a local variable in order to run multiple assertions:
   * <pre><code class='java'> // no need to define team.getPlayers().get(0).getStats() as a local variable
   * assertThat(team.getPlayers().get(0).getStats()).satisfies(stats -&gt; assertThat(stats.pointPerGame).isGreaterThan(25.7),
   *                                                           stats -&gt; assertThat(stats.assistsPerGame).isGreaterThan(7.2),
   *                                                           stats -&gt; assertThat(stats.reboundsPerGame).isBetween(9, 12));</code></pre>
   *
   * @param requirements to assert on the actual object - must not be null.
   * @return this assertion object.
   * @throws NullPointerException if any given Consumer is null
   */
  @SafeVarargs
  public final SELF satisfies(Consumer<? super ACTUAL>... requirements) {
    return executeAssertion(() -> assertSatisfies(requirements));
  }

  /**
   * Verifies that the actual object satisfied the given requirements expressed as {@link ThrowingConsumer}s.
   * <p>
   * This is the same assertion as {@link #satisfies(Consumer[])} except that a {@link ThrowingConsumer} rethrows checked exceptions as {@link RuntimeException}.
   * More precisely, {@link RuntimeException} and {@link AssertionError} are rethrown as they are and {@link Throwable} wrapped in a {@link RuntimeException}.
   * If each assertion is passed as a separate argument, all of them will be evaluated and assertion error will contain all failures.
   * <p>
   * Example:
   * <pre><code class='java'> // read() throws IOException
   * ThrowingConsumer&lt;Reader&gt; hasReachedEOF = reader -&gt; assertThat(reader.read()).isEqualTo(-1);
   * ThrowingConsumer&lt;Reader&gt; nextCharacterA = reader -&gt; assertThat(reader.read()).isEqualTo('a');
   * ThrowingConsumer&lt;Reader&gt; nextCharacterB = reader -&gt; assertThat(reader.read()).isEqualTo('b');
   * ThrowingConsumer&lt;Reader&gt; nextCharacterZ = reader -&gt; assertThat(reader.read()).isEqualTo('z');
   *
   * // alphabet.txt contains: abcdefghijklmnopqrstuvwxyz
   * // empty.txt is empty
   *
   * // assertion succeeds:
   * assertThat(new FileReader("empty.txt")).satisfies(hasReachedEOF);
   * assertThat(new FileReader("alphabet.txt")).satisfies(nextCharacterA, nextCharacterB);
   *
   * // assertion fails:
   * assertThat(new FileReader("alphabet.txt")).satisfies(nextCharacterA, hasReachedEOF);
   * assertThat(new FileReader("alphabet.txt")).satisfies(nextCharacterB, nextCharacterZ);</code></pre>
   *
   * @param assertions the group of assertions to run against the object under test - must not be null.
   * @return this assertion object.
   * @throws IllegalArgumentException if any given assertions group is null
   * @throws RuntimeException         rethrown as is by the given {@link ThrowingConsumer} or wrapping any {@link Throwable}.
   * @throws AssertionError           rethrown as is by the given {@link ThrowingConsumer}
   * @since 3.21.0
   */
  @SafeVarargs
  public final SELF satisfies(ThrowingConsumer<? super ACTUAL>... assertions) {
    return satisfies((Consumer<? super ACTUAL>[]) assertions);
  }

  /**
   * Runs all the given assertion groups against the actual value.
   *
   * @param assertionsGroups the assertion groups to run
   * @throws AssertionError if any assertion group fails
   */
  protected void assertSatisfies(Consumer<? super ACTUAL>[] assertionsGroups) throws AssertionError {
    checkArgument(stream(assertionsGroups).allMatch(java.util.Objects::nonNull), "No assertions group should be null");
    List<AssertionError> assertionErrors = stream(assertionsGroups).map(this::catchOptionalAssertionError)
                                                                   .flatMap(Optional::stream)
                                                                   .toList();
    if (!assertionErrors.isEmpty()) {
      throw multipleAssertionsError(actual, assertionErrors);
    }
  }

  private Optional<AssertionError> catchOptionalAssertionError(Consumer<? super ACTUAL> assertions) {
    try {
      assertions.accept(actual);
      return Optional.empty();
    } catch (AssertionError assertionError) {
      return Optional.of(assertionError);
    }
  }

  /**
   * Verifies that the actual object under test satisfies at least one of the given assertions group expressed as {@link Consumer}s.
   * <p>
   * This allows users to perform <b>OR like assertions</b> since only one the assertions group has to be met.
   * <p>
   * {@link #overridingErrorMessage(String, Object...) Overriding error message} is not supported as it would prevent from
   * getting the error messages of the failing assertions, these are valuable to figure out what went wrong.<br>
   * Describing the assertion is supported (for example with {@link #as(String, Object...)}).
   * <p>
   * Example:
   * <pre><code class='java'> TolkienCharacter frodo = new TolkienCharacter("Frodo", HOBBIT);
   *
   * Consumer&lt;TolkienCharacter&gt; isHobbit = tolkienCharacter -&gt; assertThat(tolkienCharacter.getRace()).isEqualTo(HOBBIT);
   * Consumer&lt;TolkienCharacter&gt; isElf = tolkienCharacter -&gt; assertThat(tolkienCharacter.getRace()).isEqualTo(ELF);
   * Consumer&lt;TolkienCharacter&gt; isDwarf = tolkienCharacter -&gt; assertThat(tolkienCharacter.getRace()).isEqualTo(DWARF);
   *
   * // assertion succeeds:
   * assertThat(frodo).satisfiesAnyOf(isElf, isHobbit, isDwarf);
   *
   * // assertion fails:
   * TolkienCharacter boromir = new TolkienCharacter("Boromir", MAN);
   * assertThat(boromir).satisfiesAnyOf(isHobbit, isElf, isDwarf);</code></pre>
   *
   * @param assertions the group of assertions to run against the object under test - must not be null.
   * @return this assertion object.
   * @throws IllegalArgumentException if any given assertions group is null
   * @since 3.12.0
   */
  @SafeVarargs
  public final SELF satisfiesAnyOf(Consumer<? super ACTUAL>... assertions) {
    return executeAssertion(() -> assertSatisfiesAnyOf(assertions));
  }

  /**
   * Verifies that the actual object under test satisfies at least one of the given assertions group expressed as {@link ThrowingConsumer}s.
   * <p>
   * This allows users to perform <b>OR like assertions</b> since only one the assertions group has to be met.
   * <p>
   * This is the same assertion as {@link #satisfiesAnyOf(Consumer...)} but the given consumers can throw checked exceptions.<br>
   * More precisely, {@link RuntimeException} and {@link AssertionError} are rethrown as they are and {@link Throwable} wrapped in a {@link RuntimeException}.
   * <p>
   * {@link #overridingErrorMessage(String, Object...) Overriding error message} is not supported as it would prevent from
   * getting the error messages of the failing assertions, these are valuable to figure out what went wrong.<br>
   * Describing the assertion is supported (for example with {@link #as(String, Object...)}).
   * <p>
   * Example:
   * <pre><code class='java'> // read() throws IOException
   * ThrowingConsumer&lt;Reader&gt; hasReachedEOF = reader -&gt; assertThat(reader.read()).isEqualTo(-1);
   * ThrowingConsumer&lt;Reader&gt; startsWithZ = reader -&gt; assertThat(reader.read()).isEqualTo('Z');
   *
   * // assertion succeeds as the file is empty (note that if hasReachedEOF was declared as a Consumer&lt;Reader&gt; the following line would not compile):
   * assertThat(new FileReader("empty.txt")).satisfiesAnyOf(hasReachedEOF, startsWithZ);
   *
   * // alphabet.txt contains: abcdefghijklmnopqrstuvwxyz
   * // assertion fails as alphabet.txt is not empty and starts with 'a':
   * assertThat(new FileReader("alphabet.txt")).satisfiesAnyOf(hasReachedEOF, startsWithZ);</code></pre>
   *
   * @param assertions the group of assertions to run against the object under test - must not be null.
   * @return this assertion object.
   * @throws IllegalArgumentException if any given assertions group is null
   * @throws RuntimeException         rethrown as is by the given {@link ThrowingConsumer} or wrapping any {@link Throwable}.
   * @throws AssertionError           rethrown as is by the given {@link ThrowingConsumer}
   * @since 3.21.0
   */
  @SafeVarargs
  public final SELF satisfiesAnyOf(ThrowingConsumer<? super ACTUAL>... assertions) {
    return satisfiesAnyOf((Consumer<? super ACTUAL>[]) assertions);
  }

  /**
   * Runs the given assertion groups until one succeeds.
   *
   * @param assertionsGroups the assertion groups to run
   * @throws AssertionError if every assertion group fails
   */
  protected void assertSatisfiesAnyOf(Consumer<? super ACTUAL>[] assertionsGroups) throws AssertionError {
    checkArgument(stream(assertionsGroups).allMatch(java.util.Objects::nonNull), "No assertions group should be null");
    // use a for loop over stream to return as soon as one assertion is met
    List<AssertionError> assertionErrors = list();
    for (Consumer<? super ACTUAL> assertionsGroup : assertionsGroups) {
      Optional<AssertionError> maybeError = catchOptionalAssertionError(assertionsGroup);
      if (maybeError.isEmpty()) {
        return;
      }
      assertionErrors.add(maybeError.get());
    }
    throw multipleAssertionsError(actual, assertionErrors);
  }

  private AssertionError multipleAssertionsError(ACTUAL actual, List<AssertionError> assertionErrors) {
    // we don't allow overriding the error message to avoid loosing all the failed assertions error message.
    return assertionErrorCreator.multipleAssertionsError(info.description(), actual, assertionErrors);
  }

  private SELF doesNotMatch(Predicate<? super ACTUAL> predicate, PredicateDescription predicateDescription) {
    requireNonNull(predicate, "The predicate must not be null");
    return executeAssertion(() -> {
      if (predicate.negate().test(actual)) {
        return;
      }
      throw AssertionErrorCreator.instance().assertionError(info, shouldNotMatch(actual, predicate, predicateDescription));
    });
  }

  /**
   * Sets the representation used by newly created assertions.
   *
   * @param customRepresentation the representation to use
   */
  public static void setCustomRepresentation(Representation customRepresentation) {
    ConfigurationProvider.loadRegisteredConfiguration();
    AbstractAssert.customRepresentation = customRepresentation;
  }

  /**
   * Controls whether assertion descriptions are printed before assertions are evaluated.
   *
   * @param printAssertionsDescription whether to print assertion descriptions
   */
  public static void setPrintAssertionsDescription(boolean printAssertionsDescription) {
    ConfigurationProvider.loadRegisteredConfiguration();
    AbstractAssert.printAssertionsDescription = printAssertionsDescription;
  }

  /**
   * Sets the consumer invoked for assertion descriptions.
   *
   * @param descriptionConsumer the description consumer
   */
  public static void setDescriptionConsumer(Consumer<Description> descriptionConsumer) {
    AbstractAssert.descriptionConsumer = descriptionConsumer;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF hasSameHashCodeAs(Object other) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      requireNonNull(other, "The object used to compare actual's hash code with should not be null");
      if (actual.hashCode() != other.hashCode()) throw assertionError(shouldHaveSameHashCode(actual, other));
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SELF doesNotHaveSameHashCodeAs(Object other) {
    return executeAssertion(() -> {
      assertNotNull(info, actual);
      requireNonNull(other, "The object used to compare actual's hash code with should not be null");
      if (actual.hashCode() == other.hashCode()) throw assertionError(shouldNotHaveSameHashCode(actual, other));
    });
  }

  /**
   * Create a {@link AbstractListAssert} from the given list.
   * <p>
   * this method avoids code duplication when features like extracting/asList need to create a new list assertions.
   *
   * @param <E>       the type of elements.
   * @param newActual new list under test
   * @return a new {@link AbstractListAssert}.
   */
  protected <E> AbstractListAssert<?, List<? extends E>, E, ObjectAssert<E>> newListAssertInstance(List<? extends E> newActual) {
    return new ListAssert<>(newActual);
  }

  SELF withAssertionState(@SuppressWarnings("rawtypes") AbstractAssert assertInstance) {
    // only propagate a comparator set by the user, a type specific default (like the temporal ones) must not replace ours
    if (assertInstance.comparisonStrategy != assertInstance.defaultComparisonStrategy())
      this.comparisonStrategy = assertInstance.comparisonStrategy;
    this.assertionErrorHandler = assertInstance.assertionErrorHandler;
    this.skipAssertions = assertInstance.skipAssertions;
    propagateAssertionInfoFrom(assertInstance);
    return myself;
  }

  private void propagateAssertionInfoFrom(AbstractAssert<?, ?> assertInstance) {
    this.info.useRepresentation(assertInstance.info.representation());
    this.info.description(assertInstance.info.description());
    this.info.overridingErrorMessage(assertInstance.info.overridingErrorMessage());
  }

  /**
   * Creates a recursive comparison assertion with the given configuration.
   * <p>
   * this method is meant to be overridden and made public in subclasses that want to expose it
   *
   * @param recursiveComparisonConfiguration the recursive comparison configuration
   * @return the recursive comparison assertion
   */
  protected RecursiveComparisonAssert<?> usingRecursiveComparison(RecursiveComparisonConfiguration recursiveComparisonConfiguration) {
    return new RecursiveComparisonAssert<>(actual, recursiveComparisonConfiguration).withAssertionState(myself);
  }

  /**
   * Creates a recursive comparison assertion with the default configuration.
   * <p>
   * this method is meant to be overridden and made public in subclasses that want to expose it
   *
   * @return the recursive comparison assertion
   */
  protected RecursiveComparisonAssert<?> usingRecursiveComparison() {
    return usingRecursiveComparison(new RecursiveComparisonConfiguration(info.representation()));
  }

  /**
   * Creates a recursive field-by-field assertion with the given configuration.
   * <p>
   * this method is meant to be overridden and made public in subclasses that want to expose it
   *
   * @param recursiveAssertionConfiguration the recursive assertion configuration
   * @return the recursive assertion
   */
  protected RecursiveAssertionAssert usingRecursiveAssertion(RecursiveAssertionConfiguration recursiveAssertionConfiguration) {
    return new RecursiveAssertionAssert(actual, recursiveAssertionConfiguration);
  }

  /**
   * Creates a recursive field-by-field assertion with the default configuration.
   * <p>
   * this method is meant to be overridden and made public in subclasses that want to expose it
   *
   * @return the recursive assertion
   */
  protected RecursiveAssertionAssert usingRecursiveAssertion() {
    return new RecursiveAssertionAssert(actual, RecursiveAssertionConfiguration.builder().build());
  }

  /**
   * Extracts the value of given field/property from the object under test and creates a new assertion object using the
   * given assert factory.
   * <p>
   * If the object under test is a {@link java.util.Map}, the {@code propertyOrField} parameter is used as a key to the map.
   * <p>
   * Nested field/property is supported, specifying "address.street.number" is equivalent to get the value
   * corresponding to actual.getAddress().getStreet().getNumber()
   * <p>
   * If the field is an array or a list, you can access a specific elements using brackets notation,
   * ex: {@code friends[1]} to get the second element of the friends array/list field.
   * <p>
   * Private field can be extracted unless you call {@link Assertions#setAllowExtractingPrivateFields(boolean) Assertions.setAllowExtractingPrivateFields(false)}.
   *
   * @param <ASSERT>        the type of the resulting {@code Assert}
   * @param propertyOrField the property/field to extract from the initial object under test
   * @param assertFactory   the factory for the creation of the new {@code Assert}
   * @return the new {@code Assert} instance
   * @throws AssertionError if {@code actual} is {@code null}
   * @see AbstractObjectAssert#extracting(String)
   * @see AbstractObjectAssert#extracting(String, InstanceOfAssertFactory)
   * @since 3.16.0
   */
  @CheckReturnValue
  protected <ASSERT extends AbstractAssert<?, ?>> ASSERT extracting(String propertyOrField,
                                                                    AssertFactory<Object, ASSERT> assertFactory) {
    return executeAssertionNavigation(() -> {
      requireNonNull(propertyOrField, shouldNotBeNull("propertyOrField")::create);
      requireNonNull(assertFactory, shouldNotBeNull("assertFactory")::create);
      String extractedDescription = extractedDescriptionOf(propertyOrField);
      isNotNull(extractedDescription);
      Object value = byName(propertyOrField).apply(actual);
      String description = mostRelevantDescription(info.description(), extractedDescription);
      // noinspection unchecked
      return (ASSERT) assertFactory.createAssert(value).withAssertionState(myself).as(description);
    }, () -> nullValueAssert(assertFactory));
  }

  /**
   * Creates an assertion for a {@code null} value using the given factory.
   *
   * @param <ASSERT> the assertion type
   * @param assertFactory the assertion factory
   * @return the assertion created for a {@code null} value
   */
  protected static <ASSERT extends AbstractAssert<?, ?>> ASSERT nullValueAssert(AssertFactory<Object, ASSERT> assertFactory) {
    return assertFactory.createAssert((Object) null);
  }

  /**
   * Uses the given {@link Function} to extract a value from the object under test and creates a new assertion object
   * using the given assert factory.
   *
   * @param <T>           the expected extracted value type
   * @param <ASSERT>      the type of the resulting {@code Assert}
   * @param extractor     the extractor function used to extract the value from the object under test
   * @param assertFactory the factory for the creation of the new {@code Assert}
   * @return the new {@code Assert} instance
   * @throws AssertionError if {@code actual} is {@code null}
   * @see AbstractObjectAssert#extracting(Function)
   * @see AbstractObjectAssert#extracting(Function, InstanceOfAssertFactory)
   * @since 3.16.0
   */
  @CheckReturnValue
  protected <T, ASSERT extends AbstractAssert<?, ?>> ASSERT extracting(Function<? super ACTUAL, ? extends T> extractor,
                                                                       AssertFactory<T, ASSERT> assertFactory) {
    return executeAssertionNavigation(() -> {
      requireNonNull(extractor, shouldNotBeNull("extractor")::create);
      requireNonNull(assertFactory, shouldNotBeNull("assertFactory")::create);
      isNotNull("extracting");
      T extractedValue = extractor.apply(actual);
      // noinspection unchecked
      return (ASSERT) assertFactory.createAssert(extractedValue).withAssertionState(myself);
    }, () -> assertFactory.createAssert((T) null));

  }

  /**
   * Marks the given navigated assertion as {@linkplain #skipAssertions skipping subsequent assertions}
   * and propagates {@code this} assertion's state to it.
   * <p>
   * Intended for the soft-assertion dead-chain path: when a navigation's internal guard (e.g.
   * {@link #isNotNull()}, {@code isNotEmpty()}, {@code isPresent()}) has collected an error, the
   * navigation method must still return an assertion instance so the caller can chain further calls.
   * Returning a dead-chain assertion causes downstream chained assertions to no-op instead of
   * throwing a {@link RuntimeException} or piling up errors that cannot succeed.
   * <p>
   * Always safe to use: the caller supplies a concrete {@code deadChain} instance of the right type,
   * so there is no risk of a runtime cast mismatch.
   */
  private <A extends AbstractAssert<?, ?>> A markAsDeadChain(A deadChain) {
    deadChain.withAssertionState(myself);
    deadChain.skipAssertions = true;
    return deadChain;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public ACTUAL actual() {
    return actual;
  }

  // also used by assertions verifying a condition on a value derived from actual (Optional, CompletableFuture)
  <T> void assertIs(T value, Condition<? super T> condition) {
    checkConditionIsNotNull(condition);
    if (!condition.matches(value)) throw assertionError(shouldBe(value, condition));
  }

  // also used by RecursiveComparisonAssert
  void assertActualIsNull() {
    // a custom comparator must not make a non-null actual pass, the error only mentions a comparator set by the user
    if (actual != null) throw shouldBeEqualError(actual, null, comparisonStrategyToReport(null));
  }

  // the comparison strategy used when the user has not set a comparator, overridden by assertions with a type specific default
  ComparisonStrategy defaultComparisonStrategy() {
    return StandardComparisonStrategy.instance();
  }

  // The equality assertion helpers take the value and the comparison strategy to use so that AbstractObjectAssert can check
  // the value returned by a function with the comparator registered for its type

  void assertIsEqualTo(Object value, Object expected, ComparisonStrategy comparisonStrategy) {
    if (!comparisonStrategy.areEqual(value, expected)) throw shouldBeEqualError(value, expected, comparisonStrategy);
  }

  private AssertionError shouldBeEqualError(Object value, Object expected, ComparisonStrategy comparisonStrategy) {
    return AssertionErrorCreator.instance().assertionError(info, shouldBeEqual(value, expected, comparisonStrategy,
                                                                               info.representation()));
  }

  void assertIsNotEqualTo(Object value, Object other, ComparisonStrategy comparisonStrategy) {
    if (comparisonStrategy.areEqual(value, other)) throw assertionError(shouldNotBeEqual(value, other, comparisonStrategy));
  }

  private static List<Object> asIterable(Object[] values) {
    requireNonNull(values, "The given array should not be null");
    return Arrays.asList(values);
  }

  private void assertIsIn(Iterable<?> values) {
    if (isActualIn(values)) return;
    // explain why values the comparator can't compare because of their type were not considered equal
    Set<Class<?>> uncomparableTypes = new LinkedHashSet<>();
    for (Object value : values) {
      if (!canBeComparedWith(value)) uncomparableTypes.add(value.getClass());
    }
    throw assertionError(uncomparableTypes.isEmpty()
        ? shouldBeIn(actual, values, getComparisonStrategy())
        : shouldBeIn(actual, values, getComparisonStrategy(), uncomparableTypes));
  }

  private void assertIsNotIn(Iterable<?> values) {
    if (isActualIn(values)) throw assertionError(shouldNotBeIn(actual, values, getComparisonStrategy()));
  }

  private boolean isActualIn(Iterable<?> values) {
    requireNonNull(values, "The given iterable should not be null");
    for (Object value : values) {
      if (isEqualAccordingToComparisonStrategy(value)) return true;
    }
    return false;
  }

  // used by isEqualTo, isNotEqualTo, isIn and isNotIn so that they stay consistent, overridden by assertions whose equality
  // check differs from the comparison strategy one
  boolean isEqualAccordingToComparisonStrategy(Object other) {
    return getComparisonStrategy().areEqual(actual, other);
  }

  // whether the comparison strategy can compare actual with the given value, overridden by assertions considering values
  // their comparator can't compare as not equal
  boolean canBeComparedWith(Object other) {
    return true;
  }

  // the error for actual not being equal to expected, telling when the comparator could not compare them
  AssertionError actualShouldBeEqualError(Object expected) {
    return canBeComparedWith(expected)
        ? shouldBeEqualError(actual, expected, comparisonStrategyToReport(expected))
        : assertionError(shouldBeEqualToValueOfAnotherType(actual, expected, getComparisonStrategy()), actual, expected);
  }

  // the comparison strategy to mention when comparing actual with the given value: a type specific default comparator
  // (like the temporal ones) is not mentioned when a null value is involved as it is not what made them differ, unlike a
  // comparator set by the user which may give a meaning to null values
  private ComparisonStrategy comparisonStrategyToReport(Object other) {
    ComparisonStrategy comparisonStrategy = getComparisonStrategy();
    boolean nullValueInvolved = actual == null || other == null;
    return nullValueInvolved && comparisonStrategy == defaultComparisonStrategy() ? StandardComparisonStrategy.instance()
        : comparisonStrategy;
  }

  // The identity assertion helpers take the value to check so that ListAssert can check the stream under test instead of actual

  void assertIsSameAs(Object value, Object expected) {
    if (value != expected) throw assertionError(shouldBeSame(value, expected));
  }

  void assertIsNotSameAs(Object value, Object other) {
    if (value == other) throw assertionError(shouldNotBeSame(value));
  }

  // The type assertion helpers take the value to check so that ListAssert can check the stream under test instead of actual

  void assertIsInstanceOf(Object value, Class<?> type) {
    assertNotNull(info, value);
    checkTypeIsNotNull(type);
    if (!type.isInstance(value)) throw assertionError(shouldBeInstance(value, type));
  }

  void assertIsInstanceOfAny(Object value, Class<?>[] types) {
    if (!isInstanceOfAny(value, types)) throw assertionError(shouldBeInstanceOfAny(value, types));
  }

  void assertIsNotInstanceOf(Object value, Class<?> type) {
    checkTypeIsNotNull(type);
    if (type.isInstance(value)) throw assertionError(shouldNotBeInstance(value, type));
  }

  void assertIsNotInstanceOfAny(Object value, Class<?>[] types) {
    if (value != null && isInstanceOfAny(value, types)) throw assertionError(shouldNotBeInstanceOfAny(value, types));
  }

  private boolean isInstanceOfAny(Object value, Class<?>[] types) {
    requireNonNull(types, "The given array of types should not be null");
    checkArgument(types.length > 0, "The given array of types should not be empty");
    assertNotNull(info, value);
    for (Class<?> type : types) {
      requireNonNull(type, () -> "The given array of types:<%s> should not have null elements".formatted(info.representation()
                                                                                                             .toStringOf(types)));
      if (type.isInstance(value)) return true;
    }
    return false;
  }

  void assertIsExactlyInstanceOf(Object value, Class<?> type) {
    assertNotNull(info, value);
    checkTypeIsNotNull(type);
    if (!type.equals(value.getClass())) throw assertionError(shouldBeExactlyInstance(value, type));
  }

  void assertIsNotExactlyInstanceOf(Object value, Class<?> type) {
    checkTypeIsNotNull(type);
    if (value != null && type.equals(value.getClass())) throw assertionError(shouldNotBeExactlyInstance(value, type));
  }

  void assertIsOfAnyClassIn(Object value, Class<?>[] types) {
    if (!isOfAnyClassIn(value, types)) throw assertionError(shouldBeOfClassIn(value, types));
  }

  void assertIsNotOfAnyClassIn(Object value, Class<?>[] types) {
    if (isOfAnyClassIn(value, types)) throw assertionError(shouldNotBeOfClassIn(value, types));
  }

  private boolean isOfAnyClassIn(Object value, Class<?>[] types) {
    assertNotNull(info, value);
    requireNonNull(types, "The given types should not be null");
    return stream(types).anyMatch(value.getClass()::equals);
  }

  private boolean actualHasSameClassAs(Object other) {
    assertNotNull(info, actual);
    requireNonNull(other, "The given object should not be null");
    return actual.getClass().equals(other.getClass());
  }

  private void assertIsNot(Condition<? super ACTUAL> condition) {
    checkConditionIsNotNull(condition);
    if (condition.matches(actual)) throw assertionError(shouldNotBe(actual, condition));
  }

  private void assertHas(Condition<? super ACTUAL> condition) {
    checkConditionIsNotNull(condition);
    if (!condition.matches(actual)) throw assertionError(shouldHave(actual, condition));
  }

  private void assertDoesNotHave(Condition<? super ACTUAL> condition) {
    checkConditionIsNotNull(condition);
    if (condition.matches(actual)) throw assertionError(shouldNotHave(actual, condition));
  }

  private void assertSatisfies(Condition<? super ACTUAL> condition) {
    checkConditionIsNotNull(condition);
    if (condition.matches(actual)) return;
    if (condition instanceof AllOf)
      throw assertionError(shouldSatisfyAll(actual, condition.conditionDescriptionWithStatus(actual)));
    throw assertionError(shouldSatisfy(actual, condition));
  }
}
