/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public final class UpdateException extends DomainException {

  private UpdateException(@Nonnull UpdateError updateError, Serializable... args) {
    super(updateError, args);
  }

  public static @Nonnull UpdateException ofNotFound(@Nonnull UpdateIdExt updateId) {
    return new UpdateException(UpdateError.NOT_FOUND, updateId.toString());
  }

  public enum UpdateError implements DomainError {
    /** The update could not be found. */
    NOT_FOUND("update.not_found");

    private final String errorId;

    UpdateError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
