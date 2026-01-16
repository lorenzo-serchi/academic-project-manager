/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.label.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityExistsException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.EntityExistsError;
import org.codeberg.lorenzosm.core.domain.model.label.LabelName;

// FIXME: [Clean Architecture] put in SpaceException. This exists solely to aid the Rest layer
// (maps to 409).
public class LabelExistsException extends EntityExistsException {

  private LabelExistsException(@Nonnull LabelExistsError error, Serializable... args) {
    super(error, args);
  }

  public static @Nonnull LabelExistsException ofLabelName(@Nonnull LabelName name) {
    return new LabelExistsException(LabelExistsError.LABEL_NAME, name.getText());
  }

  public static @Nonnull LabelExistsException ofChildLabelAlreadyExists() {
    return new LabelExistsException(LabelExistsError.CHILD_LABEL_ALREADY_EXISTS);
  }

  public enum LabelExistsError implements EntityExistsError {
    LABEL_NAME("label.name.exists"),

    CHILD_LABEL_ALREADY_EXISTS("label.child_label.exists");

    private final String errorId;

    LabelExistsError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
