/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import java.util.NoSuchElementException;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public class PasswordException extends DomainException {

  private final PasswordError passwordError;
  private Integer maxLength;

  private PasswordException(@Nonnull PasswordError passwordError, Serializable... args) {
    super(passwordError, args);
    this.passwordError = passwordError;
  }

  public static @Nonnull PasswordException ofTooLong(int max) {
    PasswordException e = new PasswordException(PasswordError.TOO_LONG, max);
    e.maxLength = max;
    return e;
  }

  public int maxLengthNonNull() {
    if (maxLength == null) {
      throw new NoSuchElementException("Max length not set");
    }
    return maxLength;
  }

  public PasswordError errorType() {
    return passwordError;
  }

  public enum PasswordError implements DomainError {
    TOO_LONG("password.too_long");

    private final String errorId;

    PasswordError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
