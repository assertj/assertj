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
package org.assertj.tests.core.testkit;

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;

public class ClasspathResources {

  public static File resourceFile(String resourceName) {
    return new File(resourceURI(resourceName));
  }

  public static Path resourcePath(String resourceName) {
    return Path.of(resourceURI(resourceName));
  }

  public static URI resourceURI(String resourceName) {
    try {
      return resourceURL(resourceName).toURI();
    } catch (URISyntaxException e) {
      throw new RuntimeException(e);
    }
  }

  public static URL resourceURL(String resourceName) {
    // works on both the module path and the classpath, the latter being used by mutation testing
    URL resource = ClasspathResources.class.getResource("/" + resourceName);
    if (resource == null) throw new IllegalStateException("Resource not found: " + resourceName);
    return resource;
  }

}
