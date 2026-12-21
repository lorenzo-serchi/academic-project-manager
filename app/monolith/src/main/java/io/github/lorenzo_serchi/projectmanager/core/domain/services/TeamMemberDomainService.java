/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.teamMemberIsTheSpaceMember;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.teamOfTheTeamMemberIs;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.DomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceRole;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberRepository;

@ApplicationScoped
public class TeamMemberDomainService {

  // Domain Assertions
  public static final BiDomainAssertion<Team, SpaceMember> teamMemberCreating =
      (team, candidate, runner) -> {
        // TODO [deletion] check team is not tombstoned
        if (candidate.getRole() != SpaceRole.CANDIDATE) {
          runner.addException(TeamMemberException::ofOnlyCandidateCanParticipateInTeams);
        }
        if (team.isVerified()) {
          runner.addException(TeamMemberException::ofCannotJoinVerifiedTeam);
        }
        if (team.getMembersCount() >= Team.MAX_TEAM_MEMBERS) {
          runner.addException(TeamException.ofMembersLimitReached(Team.MAX_TEAM_MEMBERS));
        }
        final int teamMembershipsLimit = team.getSpace().getPreferences().getTeamMembershipsLimit();
        if (candidate.getTeamMembershipsCount() != null
            && candidate.getTeamMembershipsCount() >= teamMembershipsLimit) {
          runner.addException(
              TeamMemberException.ofTeamMembershipsLimitReached(teamMembershipsLimit));
        }
      };

  /**
   * <strong>Performance note</strong>: {@code teamMember} is expected to be loaded with its {@code
   * team}.
   */
  public static final DomainAssertion<TeamMember> teamMemberTombstoning =
      (teamMember, runner) -> {
        final Team team = teamMember.getTeam();
        if (team.isVerified()) {
          runner.addException(TeamMemberException::ofCannotLeaveVerifiedTeam);
        }
      };

  private final TeamMemberRepository teamMemberRepository;
  private final TeamRepository teamRepository;

  @Inject
  public TeamMemberDomainService(
      @Nonnull TeamMemberRepository teamMemberRepository, @Nonnull TeamRepository teamRepository) {
    this.teamMemberRepository = teamMemberRepository;
    this.teamRepository = teamRepository;
  }

  /**
   * <strong>Performance note</strong>: {@code team} is expected to be loaded with its {@code
   * space}.
   */
  public @Nonnull TeamMember addCollaborator(
      @Nonnull Team team,
      @Nonnull SpaceMember candidate,
      boolean publishingConsent,
      @Nonnull Instant now) {
    teamMemberCreating.assertFor(team, candidate);
    final TeamMember collaborator =
        TeamMemberFactory.initializeCollaborator(team, candidate, publishingConsent, now);
    candidate.increaseTeamMembershipsCount();
    teamMemberRepository.add(collaborator);
    teamRepository.increaseTeamMembersCount(team, Team.MAX_TEAM_MEMBERS);
    return collaborator;
  }

  /**
   * <strong>Performance note</strong>: {@code teamMember} is expected to be loaded with its {@code
   * team} and its {@code spaceMember}.
   */
  public void tombstoneTeamMember(@Nonnull TeamMember teamMember, @Nonnull Instant now) {
    teamMemberTombstoning.assertFor(teamMember);
    if (teamMember.tombstone(now)) {
      teamMember.asSpaceMember().decreaseTeamMembershipsCount();
      teamRepository.decreaseTeamMembersCount(teamMember.getTeam());
    }
  }

  public void changeTeamMemberPublishingConsent(
      @Nonnull TeamMember teamMember, boolean publishingConsent, @Nonnull Instant now) {
    if (publishingConsent) {
      teamMember.consentToPublishing(now);
    } else {
      teamMember.witholdPublishingConsent(now);
    }
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code team} is expected to be loaded with its {@code space}.
   *   <li>0-1 queries are performed.
   * </ul>
   */
  public @Nonnull DomainCapability canJoinTeam(
      @Nonnull Team team, @Nullable SpaceMember spaceMember) {
    if (spaceMember == null) return DomainCapability.ofUnavailable();
    return DomainCapability.fromDomainAssertion(
        getTeamMemberCreationAssertion(), team, spaceMember);
  }

  public @Nonnull DomainCapability canLeaveTeam(@Nullable TeamMember teamMember) {
    return teamMember == null
        ? DomainCapability.ofUnavailable()
        : DomainCapability.fromDomainAssertion(TeamMember.tombstoning, teamMember)
            .and(DomainCapability.fromDomainAssertion(teamMemberTombstoning, teamMember));
  }

  public @Nonnull DomainCapability canGivePublishingConsent(@Nonnull TeamMember teamMember) {
    return DomainCapability.fromDomainAssertion(TeamMember.consentingPublishing, teamMember);
  }

  public @Nonnull DomainCapability canWithholdPublishingConsent(@Nonnull TeamMember teamMember) {
    return DomainCapability.fromDomainAssertion(TeamMember.withholdingPublishing, teamMember);
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code team} is expected to be loaded with its {@code space}.
   *   <li>0-1 queries are performed.
   * </ul>
   */
  public @Nonnull BiDomainAssertion<Team, SpaceMember> getTeamMemberCreationAssertion() {
    return (team, spaceMember, runner) -> {
      teamMemberCreating.runWith(team, spaceMember, runner);
      if (teamMemberRepository.exists(
          teamOfTheTeamMemberIs(team).and(teamMemberIsTheSpaceMember(spaceMember)))) {
        runner.addException(TeamMemberException::ofAlreadyExists);
      }
    };
  }
}
