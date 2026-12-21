/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.label;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public class LabelException extends DomainException {

  private final LabelError labelError;

  private LabelException(@Nonnull LabelError labelError, Serializable... args) {
    super(labelError, args);
    this.labelError = labelError;
  }

  public static @Nonnull LabelException ofNotFound(@Nonnull LabelIdExt labelId) {
    return new LabelException(LabelError.NOT_FOUND, labelId.toString());
  }

  public static @Nonnull LabelException ofNotFound(@Nonnull String labelIdString) {
    return new LabelException(LabelError.NOT_FOUND, labelIdString);
  }

  public static @Nonnull LabelException ofLabelWithNameAlreadyExists() {
    return new LabelException(LabelError.EXISTS_WITH_NAME);
  }

  public static @Nonnull LabelException ofAlreadyTombstoned() {
    return new LabelException(LabelError.ALREADY_TOMBSTONED);
  }

  public static @Nonnull LabelException ofInvalidLabelColorFormat() {
    return new LabelException(LabelError.COLOR_INVALID_FORMAT);
  }

  public static @Nonnull LabelException ofParentHasDifferentSpace() {
    return new LabelException(LabelError.PARENT_HAS_DIFFERENT_SPACE);
  }

  public static @Nonnull LabelException ofChildrenLimitReached(int maxChildren) {
    return new LabelException(LabelError.CHILDREN_LIMIT_REACHED, maxChildren);
  }

  public static @Nonnull LabelException ofDepthLimitReached(int maxDepth) {
    return new LabelException(LabelError.DEPTH_LIMIT_REACHED, maxDepth);
  }

  @Override
  public @Nonnull LabelError domainError() {
    return labelError;
  }

  /** Errors that may occur in the context of a label. */
  public enum LabelError implements DomainError {
    /** The label could not be found. */
    NOT_FOUND("label.not_found"),

    /** A label with the provided name already exists in the space. */
    EXISTS_WITH_NAME("label.name_exists"),

    /** The label is already tombstoned. */
    ALREADY_TOMBSTONED("label.already_tombstoned"),

    /** Format of the color of the label is invalid. */
    COLOR_INVALID_FORMAT("label.color.invalid_format"),

    /** Label and its parent do not belong to the same space. */
    PARENT_HAS_DIFFERENT_SPACE("label.parent_has_different_space"),

    /** The maximum number of children for a label has been reached. */
    CHILDREN_LIMIT_REACHED("label.children_limit_reached"),

    /** The maximum depth for the label hierarchy has been reached. */
    DEPTH_LIMIT_REACHED("label.depth_limit_reached");

    private final String errorId;

    LabelError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
