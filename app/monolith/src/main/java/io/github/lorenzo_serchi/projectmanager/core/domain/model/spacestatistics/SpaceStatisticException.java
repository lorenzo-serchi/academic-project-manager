/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public class SpaceStatisticException extends DomainException {

  private SpaceStatisticException(@Nonnull DomainError domainError, Serializable... args) {
    super(domainError, args);
  }

  public static @Nonnull SpaceStatisticException ofExistsWithType() {
    return new SpaceStatisticException(SpaceStatisticError.EXISTS_WITH_TYPE);
  }

  public enum SpaceStatisticError implements DomainError {
    /** A space statistic of the specified type already exists for a space. */
    EXISTS_WITH_TYPE("space_statistic.type_already_exists");

    private final String errorId;

    SpaceStatisticError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
