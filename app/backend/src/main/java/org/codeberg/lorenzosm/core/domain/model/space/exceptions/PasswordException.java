/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.space.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;

public class PasswordException extends DomainException {

  @Serial private static final long serialVersionUID = -399911102813513009L;
  private final PasswordError passwordError;
  private Integer maxLength;

  private PasswordException(@Nonnull PasswordError passwordError, Serializable... args) {
    super(passwordError, args);
    this.passwordError = passwordError;
  }

  public static PasswordException ofTooLong(int max) {
    PasswordException e = new PasswordException(PasswordError.TOO_LONG, max);
    e.maxLength = max;
    return e;
  }

  public int maxLengthNonNull() {
    return Objects.requireNonNull(maxLength);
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
