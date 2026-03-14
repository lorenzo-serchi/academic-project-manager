/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;

public abstract class DomainException extends RuntimeException {

  @Serial private static final long serialVersionUID = -8463606533841336622L;
  private final DomainError domainError;
  private final List<Serializable> args;

  protected DomainException(@Nonnull DomainError domainError, Serializable... args) {
    this.domainError = domainError;
    this.args = List.of(args);
  }

  public @Nonnull DomainError domainError() {
    return domainError;
  }

  public @Nonnull Object[] args() {
    return args.toArray();
  }
}
