/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import java.io.Serializable;

public class IllegalUpdateException extends RuntimeException {

  @Serial
  private static final long serialVersionUID = 6312624574884637459L;

  private static final String MESSAGE_KEY = "rest.error.illegal_update";
  private final String fieldName;
  private final Serializable fieldValue;

  public IllegalUpdateException(@Nonnull String fieldName, @Nonnull Serializable fieldValue) {
    this.fieldName = fieldName;
    this.fieldValue = fieldValue;
  }

  public @Nonnull String messageKey() {
    return MESSAGE_KEY;
  }

  public @Nonnull String fieldName() {
    return fieldName;
  }

  public @Nonnull Serializable fieldValue() {
    return fieldValue;
  }
}
