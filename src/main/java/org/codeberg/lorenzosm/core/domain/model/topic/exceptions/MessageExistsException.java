/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.topic.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityExistsException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.EntityExistsError;

public class MessageExistsException extends EntityExistsException {

  private MessageExistsException(@Nonnull MessageExistsError error, Serializable... args) {
    super(error, args);
  }

  public static @Nonnull MessageExistsException ofGeneric() {
    return new MessageExistsException(MessageExistsError.GENERIC);
  }

  public enum MessageExistsError implements EntityExistsError {
    GENERIC("message.exists");

    private final String errorId;

    MessageExistsError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
