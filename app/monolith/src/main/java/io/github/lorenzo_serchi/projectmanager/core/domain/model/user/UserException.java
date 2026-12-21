/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.user;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public class UserException extends DomainException {

  private UserException(@Nonnull UserError userError, Serializable... args) {
    super(userError, args);
  }

  public static @Nonnull UserException ofNotFound(@Nonnull UserIdExt userId) {
    return new UserException(UserError.NOT_FOUND, userId.toString());
  }

  public static @Nonnull UserException ofNotFound(@Nonnull String userIdString) {
    return new UserException(UserError.NOT_FOUND, userIdString);
  }

  public static @Nonnull UserException ofCannotChangeDisabledUser() {
    return new UserException(UserError.DISABLED_NOT_UPDATABLE);
  }

  /** Errors that may occur in the context of a user. */
  public enum UserError implements DomainError {
    /** The user could not be found. */
    NOT_FOUND("user.not_found"),

    /** Cannot update a user that has been disabled. */
    DISABLED_NOT_UPDATABLE("user.disabled.not_updatable");

    private final String errorId;

    UserError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
