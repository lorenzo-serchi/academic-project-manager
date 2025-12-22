/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;

public class SpaceMemberException extends DomainException {

  @Serial private static final long serialVersionUID = -6279380317056731783L;

  private SpaceMemberException(@Nonnull SpaceMemberError spaceMemberError, Serializable... args) {
    super(spaceMemberError, args);
  }

  public static SpaceMemberException ofCannotJoinLockedSpace() {
    return new SpaceMemberException(SpaceMemberError.CANNOT_JOIN_LOCKED_SPACE);
  }

  public static SpaceMemberException ofInvalidPassword() {
    return new SpaceMemberException(SpaceMemberError.INVALID_PASSWORD);
  }

  public static SpaceMemberException ofInvalidRole() {
    return new SpaceMemberException(SpaceMemberError.INVALID_ROLE);
  }

  public static SpaceMemberException ofMaximumAdvisableTasksTooLow(
      int newMaxAdvisableTasks, int newActivelyAdvisedTasksCount) {
    return new SpaceMemberException(
        SpaceMemberError.MAXIMUM_ADVISABLE_TASKS_TOO_LOW,
        newMaxAdvisableTasks,
        newActivelyAdvisedTasksCount);
  }

  /** Errors that may occur in the context of a space member. */
  public enum SpaceMemberError implements DomainError {
    /** A space member cannot be created in a locked space. */
    CANNOT_JOIN_LOCKED_SPACE("space_member.locked.space.forbids.join"),

    /** The password given to create a new space member was invalid for the given role. */
    INVALID_PASSWORD("space_member.invalid.password"),

    /** The role of the space member was invalid for the attempted action. */
    INVALID_ROLE("space_member.role.invalid"),

    /**
     * The maximum advisable tasks of an advisor would result in being strictly smaller than the
     * actively advised tasks count as a result of the performed action.
     */
    MAXIMUM_ADVISABLE_TASKS_TOO_LOW("space_member.maximum.advisable.tasks.too_low");

    private final String errorId;

    SpaceMemberError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
