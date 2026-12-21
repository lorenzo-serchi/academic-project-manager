/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public class TreeException extends DomainException {

  private TreeException(@Nonnull TreeError treeError, Serializable... args) {
    super(treeError, args);
  }

  public static @Nonnull TreeException ofNodePathLengthLimitReached(int maxLength) {
    return new TreeException(TreeError.NODE_PATH_LENGTH_LIMIT_REACHED, maxLength);
  }

  public static @Nonnull TreeException ofNodePathSegmentsLimitReached(int maxSegments) {
    return new TreeException(TreeError.NODE_PATH_SEGMENTS_LIMIT_REACHED, maxSegments);
  }

  public static @Nonnull TreeException ofNodeChildrenLimitReached(int maxChildren) {
    return new TreeException(TreeError.NODE_CHILDREN_LIMIT_REACHED, maxChildren);
  }

  public static @Nonnull TreeException ofDepthLimitReached(int maxDepth) {
    return new TreeException(TreeError.DEPTH_LIMIT_REACHED, maxDepth);
  }

  public static @Nonnull TreeException ofCycleNotAllowed() {
    return new TreeException(TreeError.CYCLE_NOT_ALLOWED);
  }

  /** Errors that may occur in the context of a tree. */
  public enum TreeError implements DomainError {
    /** Maximum length of the path of a node in the tree has been reached. */
    NODE_PATH_LENGTH_LIMIT_REACHED("tree.node.path.length_limit_reached"),

    /** Maximum number of segments in the path of a node in the tree has been reached. */
    NODE_PATH_SEGMENTS_LIMIT_REACHED("tree.node.path.segments_limit_reached"),

    /** Maximum number of children for a node has been reached. */
    NODE_CHILDREN_LIMIT_REACHED("tree.node.children_limit_reached"),

    /** Maximum depth of the tree has been reached. */
    DEPTH_LIMIT_REACHED("tree.depth_limit_reached"),

    /** Tree cannot have a cycle. */
    CYCLE_NOT_ALLOWED("tree.cycle_not_allowed");

    private final String errorId;

    TreeError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
