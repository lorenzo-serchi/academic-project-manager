/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;

public class ImmutableFieldException extends RuntimeException {

  @Serial private static final long serialVersionUID = 1747770641954615324L;

  private static final String MESSAGE_KEY = "rest.bad_request.immutable_field";
  private final String fieldName;

  public ImmutableFieldException(@Nonnull String fieldName) {
    this.fieldName = fieldName;
  }

  public String messageKey() {
    return MESSAGE_KEY;
  }

  public String fieldName() {
    return fieldName;
  }
}
