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
package org.assertj.tests.core.error;

import static java.nio.file.Files.isDirectory;
import static java.util.stream.Collectors.toCollection;
import static java.util.stream.Collectors.toSet;
import static org.assertj.core.api.BDDAssertions.then;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.sun.source.tree.BinaryTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.ConditionalExpressionTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.ParenthesizedTree;
import com.sun.source.tree.Tree.Kind;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreeScanner;

/// Checks that error message factories don't include data in their format strings, since any `%` in the data would then be
/// interpreted as a format specifier. The data must be passed as arguments instead.
///
/// The check is a heuristic, it looks for format strings (i.e. with a `%`) which are:
/// - concatenated with anything but constants and numeric parameters
/// - formatted to build another format string, i.e. with a `"%s"` argument
class ErrorMessageFactory_format_strings_Test {

  private static final List<String> ERROR_PACKAGES = List.of("assertj-core/src/main/java/org/assertj/core/error",
                                                             "assertj-guava/src/main/java/org/assertj/guava/error");

  // Expressions that are format strings themselves or can't contain a %, only add an expression if this is guaranteed whatever
  // the data under test is.
  private static final Set<String> SAFE_EXPRESSIONS = Set.of("ElementsShouldSatisfy.java: message",
                                                             "OptionalShouldBeEmpty.java: optionalClass.getSimpleName()",
                                                             "ShouldBeEqualByComparingFieldByFieldRecursively.java: differences.size()",
                                                             "ShouldBeEqualByComparingFieldByFieldRecursively.java: differencesCount",
                                                             "ShouldBeEqualWithTimePrecision.java: fields",
                                                             "ShouldBeEqualWithTimePrecision.java: lastField",
                                                             "ShouldBeEqualWithinOffset.java: validOrNot(offset)",
                                                             "ShouldBeInSameHourWindow.java: formatTimeDifference(actual, other)",
                                                             "ShouldBeInSameMinuteWindow.java: formatTimeDifference(actual, other)",
                                                             "ShouldBeInSameSecondWindow.java: formatTimeDifference(actual, other)",
                                                             "ShouldContain.java: groupTypeDescription.getElementTypeName()",
                                                             "ShouldContain.java: groupTypeDescription.getGroupTypeName()",
                                                             "ShouldContainCharSequence.java: start",
                                                             "ShouldContainOnly.java: groupTypeDescription.getElementTypeName()",
                                                             "ShouldContainOnly.java: groupTypeDescription.getGroupTypeName()",
                                                             "ShouldContainOnlyNulls.java: describe(errorType)",
                                                             "ShouldHaveDigest.java: actualType",
                                                             "ShouldHaveDuration.java: metric",
                                                             "ShouldHaveNoFields.java: fieldDescription(publik, declared)",
                                                             "ShouldHavePeriod.java: metric",
                                                             "ShouldNotBeEqualWithinOffset.java: validOrNot(offset)");

  @Test
  void should_not_include_data_in_format_strings() throws IOException {
    // GIVEN
    Path root = projectRoot();
    Set<String> violations = new TreeSet<>();
    // WHEN
    for (String errorPackage : ERROR_PACKAGES) {
      for (Path source : javaFilesIn(root.resolve(errorPackage))) {
        violations.addAll(violationsIn(source.getFileName().toString(), Files.readString(source)));
      }
    }
    // THEN
    then(violations).as("data in format strings, pass it as an argument (see BasicErrorMessageFactory.unquotedString)")
                    .isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "\"%n  %s%n\" + data",
      "\"%n  %s%n\" + data.toString() + \".\"",
      "data + \"%n  %s%n\"",
      "\"%n\" + (\"a\" + data)",
      "\"%n\" + (flag ? \"a\" : data)",
      "\"%n%s in %s\".formatted(data, \"%s\")",
      "String.format(\"%n%s in %s\", data, \"%s\")",
  })
  void should_detect_data_in_format_string(String expression) throws IOException {
    then(violationsIn("Test.java", classWith(expression))).containsExactly("Test.java: data" + dataSuffix(expression));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "\"%n  %s%n\" + \"%s\"",
      "\"%n\" + CONSTANT + Other.CONSTANT",
      "\"%n\" + (flag ? \"a\" : CONSTANT)",
      "\"no specifier \" + data",
      "\"%s%n\".formatted(data)",
  })
  void should_accept_format_string_without_data(String expression) throws IOException {
    then(violationsIn("Test.java", classWith(expression))).isEmpty();
  }

  @Test
  void should_accept_numeric_parameters_in_format_string() throws IOException {
    // GIVEN
    String source = "class Test { String format(int size, long length) { return \"%n\" + size + length; } }";
    // WHEN/THEN
    then(violationsIn("Test.java", source)).isEmpty();
  }

  private static String dataSuffix(String expression) {
    return expression.contains("data.toString()") ? ".toString()" : "";
  }

  private static String classWith(String expression) {
    return "class Test { Object o = " + expression + "; }";
  }

  private static Path projectRoot() {
    Path directory = Path.of("").toAbsolutePath();
    while (directory != null && !ERROR_PACKAGES.stream().map(directory::resolve).allMatch(path -> isDirectory(path))) {
      directory = directory.getParent();
    }
    then(directory).as("project root directory").isNotNull();
    return directory;
  }

  private static List<Path> javaFilesIn(Path directory) throws IOException {
    try (Stream<Path> paths = Files.walk(directory)) {
      List<Path> javaFiles = paths.filter(path -> path.toString().endsWith(".java")).toList();
      then(javaFiles).isNotEmpty();
      return javaFiles;
    }
  }

  private static Set<String> violationsIn(String fileName, String source) throws IOException {
    var sourceFile = new SimpleJavaFileObject(URI.create("string:///" + fileName), JavaFileObject.Kind.SOURCE) {
      @Override
      public CharSequence getCharContent(boolean ignoreEncodingErrors) {
        return source;
      }
    };
    var task = (JavacTask) ToolProvider.getSystemJavaCompiler().getTask(null, null, null, null, null, List.of(sourceFile));
    List<ExpressionTree> data = new ArrayList<>();
    for (CompilationUnitTree compilationUnit : task.parse()) {
      new DataInFormatStringScanner().scan(compilationUnit, data);
    }
    return data.stream()
               .map(Object::toString)
               .map(expression -> fileName + ": " + expression)
               .filter(expression -> !SAFE_EXPRESSIONS.contains(expression))
               .collect(toCollection(TreeSet::new));
  }

  private static class DataInFormatStringScanner extends TreeScanner<Void, List<ExpressionTree>> {

    private Set<String> numericParameters = Set.of();

    @Override
    public Void visitMethod(MethodTree method, List<ExpressionTree> data) {
      numericParameters = method.getParameters().stream()
                                .filter(parameter -> Set.of("int", "long").contains(parameter.getType().toString()))
                                .map(parameter -> parameter.getName().toString())
                                .collect(toSet());
      super.visitMethod(method, data);
      numericParameters = Set.of();
      return null;
    }

    @Override
    public Void visitBinary(BinaryTree binary, List<ExpressionTree> data) {
      if (binary.getKind() != Kind.PLUS) return super.visitBinary(binary, data);
      List<ExpressionTree> operands = new ArrayList<>();
      collectOperands(binary, operands);
      if (operands.stream().anyMatch(DataInFormatStringScanner::isFormatString)) {
        operands.stream().filter(operand -> !isSafe(operand)).forEach(data::add);
      }
      // the nested concatenations are already handled
      operands.forEach(operand -> scan(operand, data));
      return null;
    }

    @Override
    public Void visitMethodInvocation(MethodInvocationTree invocation, List<ExpressionTree> data) {
      String method = invocation.getMethodSelect().toString();
      boolean isFormatMethod = method.endsWith(".formatted") || method.equals("format") || method.equals("String.format");
      List<? extends ExpressionTree> arguments = invocation.getArguments();
      if (isFormatMethod && arguments.stream().anyMatch(argument -> "%s".equals(literalValue(argument)))) {
        arguments.stream().filter(argument -> !isSafe(argument)).forEach(data::add);
      }
      return super.visitMethodInvocation(invocation, data);
    }

    private static void collectOperands(ExpressionTree expression, List<ExpressionTree> operands) {
      if (expression instanceof ParenthesizedTree parenthesized) {
        collectOperands(parenthesized.getExpression(), operands);
      } else if (expression instanceof BinaryTree binary && binary.getKind() == Kind.PLUS) {
        collectOperands(binary.getLeftOperand(), operands);
        collectOperands(binary.getRightOperand(), operands);
      } else if (expression instanceof ConditionalExpressionTree conditional) {
        collectOperands(conditional.getTrueExpression(), operands);
        collectOperands(conditional.getFalseExpression(), operands);
      } else {
        operands.add(expression);
      }
    }

    private static boolean isFormatString(ExpressionTree expression) {
      return literalValue(expression) instanceof String string && string.contains("%");
    }

    private boolean isSafe(ExpressionTree expression) {
      return isConstant(expression) || numericParameters.contains(expression.toString());
    }

    private static boolean isConstant(ExpressionTree expression) {
      if (expression instanceof LiteralTree) return true;
      if (expression instanceof IdentifierTree identifier) return isConstantName(identifier.getName());
      return expression instanceof MemberSelectTree memberSelect && isConstantName(memberSelect.getIdentifier());
    }

    private static boolean isConstantName(CharSequence name) {
      return name.toString().matches("[A-Z][A-Z0-9_]*");
    }

    private static Object literalValue(ExpressionTree expression) {
      return expression instanceof LiteralTree literal ? literal.getValue() : null;
    }
  }

}
