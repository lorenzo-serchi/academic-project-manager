/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public class TeamMemberException extends DomainException {

  private TeamMemberException(@Nonnull TeamMemberError teamMemberError, Serializable... args) {
    super(teamMemberError, args);
  }

  public static @Nonnull TeamMemberException ofNotFound(@Nonnull TeamMemberIdExt teamMemberId) {
    return new TeamMemberException(TeamMemberError.NOT_FOUND, teamMemberId.toString());
  }

  public static @Nonnull TeamMemberException ofNotFound(@Nonnull String teamMemberIdString) {
    return new TeamMemberException(TeamMemberError.NOT_FOUND, teamMemberIdString);
  }

  public static @Nonnull TeamMemberException ofAlreadyExists() {
    return new TeamMemberException(TeamMemberError.EXISTS);
  }

  public static @Nonnull TeamMemberException ofAlreadyTombstoned() {
    return new TeamMemberException(TeamMemberError.ALREADY_TOMBSTONED);
  }

  public static @Nonnull TeamMemberException ofOnlyCandidateCanParticipateInTeams() {
    return new TeamMemberException(TeamMemberError.SPACE_ROLE_ONLY_CANDIDATE);
  }

  public static @Nonnull TeamMemberException ofAlreadyGivenPublishingConsent() {
    return new TeamMemberException(TeamMemberError.ALREADY_GIVEN_PUBLISHING_CONSENT);
  }

  public static @Nonnull TeamMemberException ofAlreadyWithheldPublishingConsent() {
    return new TeamMemberException(TeamMemberError.ALREADY_WITHHELD_PUBLISHING_CONSENT);
  }

  public static @Nonnull TeamMemberException ofCannotJoinVerifiedTeam() {
    return new TeamMemberException(TeamMemberError.NOT_CREATABLE_IN_VERIFIED_TEAM);
  }

  public static @Nonnull TeamMemberException ofCannotLeaveVerifiedTeam() {
    return new TeamMemberException(TeamMemberError.CANNOT_LEAVE_VERIFIED_TEAM);
  }

  public static @Nonnull TeamMemberException ofLeaderCannotLeave() {
    return new TeamMemberException(TeamMemberError.LEADER_CANNOT_LEAVE);
  }

  public static @Nonnull TeamMemberException ofTeamMembershipsLimitReached(
      int teamMembershipsLimit) {
    return new TeamMemberException(
        TeamMemberError.TEAM_MEMBERSHIPS_LIMIT_REACHED, teamMembershipsLimit);
  }

  public enum TeamMemberError implements DomainError {
    /** The team member could not be found. */
    NOT_FOUND("team_member.not_found"),

    /** A space member is already a member of a team. */
    EXISTS("team_member.exists"),

    /** The team member has already been tombstoned. */
    ALREADY_TOMBSTONED("team_member.already_tombstoned"),

    /** The team member must be a candidate in the space. */
    SPACE_ROLE_ONLY_CANDIDATE("team_member.space_role_only_candidate"),

    /** The team member has already given publishing consent. */
    ALREADY_GIVEN_PUBLISHING_CONSENT("team_member.already_given_publishing_consent"),

    /** The team member has already withheld publishing consent. */
    ALREADY_WITHHELD_PUBLISHING_CONSENT("team_member.already_withheld_publishing_consent"),

    /** Cannot leave a verified team. */
    CANNOT_LEAVE_VERIFIED_TEAM("team_member.verified_team_not_leavable"),

    /** Cannot create a team member in a verified team. */
    NOT_CREATABLE_IN_VERIFIED_TEAM("team_member.not_creatable_in_verified_team"),

    /** The leader of a team cannot leave. */
    LEADER_CANNOT_LEAVE("team_member.leader_cannot_leave"),

    /** Maximum number of joinable teams has been reached for a candidate in a space. */
    TEAM_MEMBERSHIPS_LIMIT_REACHED("team_member.team_memberships_limit_reached");

    private final String errorId;

    TeamMemberError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
