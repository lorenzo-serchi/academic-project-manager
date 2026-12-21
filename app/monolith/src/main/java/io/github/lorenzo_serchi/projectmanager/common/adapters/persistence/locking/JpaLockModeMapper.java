/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.locking;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.LockModeType;
import io.github.lorenzo_serchi.projectmanager.common.application.LockType;

@Dependent
public class JpaLockModeMapper {

  public @Nonnull LockModeType toJpa(@Nonnull LockType lockType) {
    return switch (lockType) {
      case OPTIMISTIC -> LockModeType.OPTIMISTIC;
      case OPTIMISTIC_FORCE_INCREMENT -> LockModeType.OPTIMISTIC_FORCE_INCREMENT;
      case PESSIMISTIC_READ -> LockModeType.READ;
      case PESSIMISTIC_WRITE -> LockModeType.WRITE;
      case PESSIMISTIC_FORCE_INCREMENT -> LockModeType.PESSIMISTIC_FORCE_INCREMENT;
      case NONE -> LockModeType.NONE;
    };
  }
}
