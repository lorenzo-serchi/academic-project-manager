/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.team;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceRole;

public class TeamException extends DomainException {

  private TeamException(@Nonnull TeamError teamError, Serializable... args) {
    super(teamError, args);
  }

  public static @Nonnull TeamException ofNotFound(@Nonnull TeamIdExt teamId) {
    return new TeamException(TeamError.NOT_FOUND, teamId.toString());
  }

  public static @Nonnull TeamException ofNotFound(@Nonnull String teamIdString) {
    return new TeamException(TeamError.NOT_FOUND, teamIdString);
  }

  public static @Nonnull TeamException ofNotFound() {
    return new TeamException(TeamError.NOT_FOUND_NO_KEY);
  }

  public static @Nonnull TeamException ofAlreadyTombstoned() {
    return new TeamException(TeamError.ALREADY_TOMBSTONED);
  }

  public static @Nonnull TeamException ofAlreadyVerified() {
    return new TeamException(TeamError.ALREADY_VERIFIED);
  }

  public static @Nonnull TeamException ofAlreadyNotVerified() {
    return new TeamException(TeamError.ALREADY_NOT_VERIFIED);
  }

  public static @Nonnull TeamException ofAlreadyDiscoverable() {
    return new TeamException(TeamError.ALREADY_DISCOVERABLE);
  }

  public static @Nonnull TeamException ofAlreadyHidden() {
    return new TeamException(TeamError.ALREADY_HIDDEN);
  }

  public static @Nonnull TeamException ofAlreadyActive() {
    return new TeamException(TeamError.ALREADY_ACTIVE);
  }

  public static @Nonnull TeamException ofAlreadyRetired() {
    return new TeamException(TeamError.ALREADY_RETIRED);
  }

  public static @Nonnull TeamException ofAlreadyAssigned() {
    return new TeamException(TeamError.ALREADY_ASSIGNED);
  }

  public static @Nonnull TeamException ofUnverifiedTeamNotAssignable() {
    return new TeamException(TeamError.UNVERIFIED_NOT_ASSIGNABLE);
  }

  public static @Nonnull TeamException ofInvalidStateTransition() {
    return new TeamException(TeamError.INVALID_STATE_TRANSITION);
  }

  public static @Nonnull TeamException ofNotCreatableInLockedSpace() {
    return new TeamException(TeamError.NOT_CREATABLE_IN_LOCKED_SPACE);
  }

  public static @Nonnull TeamException ofCreatorSpaceRoleNotAllowed(
      @Nonnull SpaceRole requiredRole, @Nonnull SpaceRole invalidRole) {
    return new TeamException(TeamError.CREATOR_SPACE_ROLE_NOT_ALLOWED, requiredRole, invalidRole);
  }

  public static @Nonnull TeamException ofCannotUnverifyTeam() {
    return new TeamException(TeamError.VERIFIED_NOT_UNVERIFIABLE);
  }

  public static @Nonnull TeamException ofMembersLimitReached(int maxMembers) {
    return new TeamException(TeamError.MEMBERS_LIMIT_REACHED, maxMembers);
  }

  /** Errors that may occur in the context of a team. */
  public enum TeamError implements DomainError {
    /** The team could not be found. */
    NOT_FOUND("team.not_found"),

    /** A team could not be found. */
    NOT_FOUND_NO_KEY("team.not_found_no_key"),

    /** The team has already been tombstoned. */
    ALREADY_TOMBSTONED("team.already_tombstoned"),

    /** The team is already verified. */
    ALREADY_VERIFIED("team.already_verified"),

    /** The team is already not verified. */
    ALREADY_NOT_VERIFIED("team.already_not_verified"),

    /** The team is already discoverable. */
    ALREADY_DISCOVERABLE("team.already_discoverable"),

    /** The team is already hidden. */
    ALREADY_HIDDEN("team.already_hidden"),

    /** The team is already working on an assignment. */
    ALREADY_ACTIVE("team.already_active"),

    /** The team has already worked on an assignment. */
    ALREADY_RETIRED("team.already_retired"),

    /** The team is already assigned to a task. */
    ALREADY_ASSIGNED("team.already_assigned"),

    /** Cannot assign an unverified team to a task. */
    UNVERIFIED_NOT_ASSIGNABLE("team.unverified.not_assignable"),

    /** Invalid team state transition. */
    INVALID_STATE_TRANSITION("team.invalid_state_transition"),

    /** Cannot create a team in a locked space. */
    NOT_CREATABLE_IN_LOCKED_SPACE("team.not_creatable_in_locked_space"),

    /** The space role of the creator is not allowed. */
    CREATOR_SPACE_ROLE_NOT_ALLOWED("team.creator_space_role_not_allowed"),

    /** Cannot unverify a verified team. */
    VERIFIED_NOT_UNVERIFIABLE("team.verified.not_unverifiable"),

    /** The limit for the number of team members has been reached. */
    MEMBERS_LIMIT_REACHED("team.members_limit_reached");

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
