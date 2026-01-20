/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;

public class TeamException extends DomainException {

  @Serial private static final long serialVersionUID = 5491837655824395455L;

  private TeamException(@Nonnull TeamError teamError, Serializable... args) {
    super(teamError, args);
  }

  public static @Nonnull TeamException ofCannotCreateTeamInLockedSpace() {
    return new TeamException(TeamError.CANNOT_CREATE_TEAM_IN_LOCKED_SPACE);
  }

  public static @Nonnull TeamException ofCannotJoinVerifiedTeam() {
    return new TeamException(TeamError.CANNOT_JOIN_VERIFIED_TEAM);
  }

  public static @Nonnull TeamException ofCannotLeaveVerifiedTeam() {
    return new TeamException(TeamError.CANNOT_LEAVE_VERIFIED_TEAM);
  }

  public static @Nonnull TeamException ofLeaderCannotLeave() {
    return new TeamException(TeamError.LEADER_CANNOT_LEAVE);
  }

  public static @Nonnull TeamException ofCreatorSpaceRoleForbidden(
      @Nonnull SpaceRole requiredRole, @Nonnull SpaceRole invalidRole) {
    return new TeamException(TeamError.CREATOR_SPACE_ROLE_FORBIDDEN, requiredRole, invalidRole);
  }

  public static @Nonnull TeamException ofCannotUnverifyTeam() {
    return new TeamException(TeamError.CANNOT_UNVERIFY_TEAM);
  }

  /** Errors that may occur in the context of a team. */
  public enum TeamError implements DomainError {
    /** An attempt was made to create a team in a locked space. */
    CANNOT_CREATE_TEAM_IN_LOCKED_SPACE("team.locked_space_forbids_creation"),

    /** A space member cannot join a verified team. */
    CANNOT_JOIN_VERIFIED_TEAM("team.verified_forbids_joining"),

    /** A team member cannot leave a verified team. */
    CANNOT_LEAVE_VERIFIED_TEAM("team.verified_forbids_leaving"),

    /** A team leader cannot leave their team. */
    LEADER_CANNOT_LEAVE("team.leader_cannot_leave"),

    /** The space role of the creator is forbidden. */
    CREATOR_SPACE_ROLE_FORBIDDEN("team.creator_space_role_forbidden"),

    /** Cannot unverify a verified team. */
    CANNOT_UNVERIFY_TEAM("team.unverify_forbidden");

    private final String errorId;

    TeamError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
