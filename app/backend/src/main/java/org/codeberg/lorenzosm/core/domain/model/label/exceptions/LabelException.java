/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.label.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;

public class LabelException extends DomainException {

  private final LabelError labelError;

  private LabelException(@Nonnull LabelError labelError, Serializable... args) {
    super(labelError, args);
    this.labelError = labelError;
  }

  public static @Nonnull LabelException ofLabelHierarchyCycleDetected() {
    return new LabelException(LabelError.LABEL_HIERARCHY_CYCLE_DETECTED);
  }

  public static @Nonnull LabelException ofCannotAddChildLabelToItself() {
    return new LabelException(LabelError.CANNOT_ADD_CHILD_LABEL_TO_ITSELF);
  }

  public static @Nonnull LabelException ofCannotHaveMultipleParents() {
    return new LabelException(LabelError.LABEL_CANNOT_HAVE_MULTIPLE_PARENTS);
  }

  public static @Nonnull LabelException ofCannotRemoveLabelFromItself() {
    return new LabelException(LabelError.CANNOT_REMOVE_LABEL_FROM_ITSELF);
  }

  public static @Nonnull LabelException ofInvalidLabelColorFormat() {
    return new LabelException(LabelError.LABEL_COLOR_INVALID_FORMAT);
  }

  public static @Nonnull LabelException ofTooManyLabelsInSpace(long maxLabels) {
    return new LabelException(LabelError.TOO_MANY_LABELS_IN_SPACE, maxLabels);
  }

  @Override
  public @Nonnull LabelError domainError() {
    return labelError;
  }

  public enum LabelError implements DomainError {
    LABEL_HIERARCHY_CYCLE_DETECTED("label.hierarchy_cycle_detected"),

    CANNOT_ADD_CHILD_LABEL_TO_ITSELF("label.cannot_add_child_to_itself"),

    // FIXME: this could be mapped to a 409 (instead of a 403)
    LABEL_CANNOT_HAVE_MULTIPLE_PARENTS("label.cannot_have_multiple_parents"),

    CANNOT_REMOVE_LABEL_FROM_ITSELF("label.cannot_remove_child_from_itself"),

    LABEL_COLOR_INVALID_FORMAT("label.color.invalid_format"),

    TOO_MANY_LABELS_IN_SPACE("label.too_many_labels_in_space");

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
