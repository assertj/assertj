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
package org.assertj.core.util.diff.myers;

/// Copy from https://code.google.com/p/java-diff-utils/.
///
/// A diffnode in a diffpath.
///
/// A DiffNode and its previous node mark a delta between
/// two input sequences, that is, two differing subsequences
/// between (possibly zero length) matching sequences.
///
/// [DiffNodes][DiffNode] and [Snakes][Snake] allow for compression
/// of diffpaths, as each snake is represented by a single [Snake][Snake]
/// node and each contiguous series of insertions and deletions is represented
/// by a single [DiffNodes][DiffNode].
///
/// @author [Juanco Anez](mailto:juanco@suigeneris.org)
public final class DiffNode extends PathNode {

  /// Constructs a DiffNode.
  ///
  /// DiffNodes are compressed. That means that
  /// the path pointed to by the `prev` parameter
  /// will be followed using [PathNode#previousSnake]
  /// until a non-diff node is found.
  ///
  /// @param i the position in the original sequence
  /// @param j the position in the revised sequence
  /// @param prev the previous node in the path.
  public DiffNode(int i, int j, PathNode prev) {
    super(i, j, (prev == null ? null : prev.previousSnake()));
  }

  /// {@inheritDoc}
  ///
  /// @return false, always
  @Override
  public boolean isSnake() {
    return false;
  }

}