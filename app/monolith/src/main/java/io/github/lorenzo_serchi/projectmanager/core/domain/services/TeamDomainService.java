/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.DomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceRole;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberException;

@ApplicationScoped
public class TeamDomainService {

  /**
   * <strong>Performance note</strong>: {@code creator} is expected to be loaded with its {@code
   * space} (which is expected to be loaded with the {@link SpaceStatisticType#TOTAL_TEAMS
   * TOTAL_TEAMS} statistic).
   */
  private static final DomainAssertion<SpaceMember> teamCreation =
      (creator, runner) -> {
        SpaceStatisticType.statisticIncrease.runWith(
            creator.getSpace(), SpaceStatisticType.TOTAL_TEAMS, runner);
        if (creator.getSpace().isLocked()) {
          runner.addException(TeamException::ofNotCreatableInLockedSpace);
        }
        final int teamMembershipsLimit =
            creator.getSpace().getPreferences().getTeamMembershipsLimit();
        if (creator.getRole() != SpaceRole.CANDIDATE) {
          runner.addException(
              TeamException.ofCreatorSpaceRoleNotAllowed(SpaceRole.CANDIDATE, creator.getRole()));
        }
        if (creator.getTeamMembershipsCount() != null
            && creator.getTeamMembershipsCount() >= teamMembershipsLimit) {
          runner.addException(
              TeamMemberException.ofTeamMembershipsLimitReached(teamMembershipsLimit));
        }
      };

  private final SpaceStatisticRepository spaceStatisticRepository;
  private final TeamRepository teamRepository;

  @Inject
  public TeamDomainService(
      @Nonnull SpaceStatisticRepository spaceStatisticRepository,
      @Nonnull TeamRepository teamRepository) {
    this.spaceStatisticRepository = spaceStatisticRepository;
    this.teamRepository = teamRepository;
  }

  /**
   * <strong>Performance note</strong>: {@code creator} is expected to be loaded with its {@code
   * space} (which is expected to be loaded with the {@link SpaceStatisticType#TOTAL_TEAMS
   * TOTAL_TEAMS} statistic).
   */
  public @Nonnull Team createTeam(
      boolean creatorPublishingConsent,
      boolean discoverable,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    teamCreation.assertFor(creator);
    final Team team =
        TeamFactory.newTeamBuilder(creator, now)
            .creatorPublishingConsent(creatorPublishingConsent)
            .discoverable(discoverable)
            .build();
    creator.increaseTeamMembershipsCount();
    teamRepository.add(team);
    spaceStatisticRepository.onTeamEvents(creator.getSpace(), team.getDomainEvents());
    return team;
  }

  public void changeTeamDiscoverableStatus(
      @Nonnull Team team, boolean discoverable, @Nonnull Instant now) {
    if (discoverable) {
      team.show(now);
    } else {
      team.hide(now);
    }
  }

  public void changeTeamVerifiedStatus(@Nonnull Team team, boolean verified, @Nonnull Instant now) {
    if (verified) {
      team.verify(now);
    } else {
      throw TeamException.ofCannotUnverifyTeam();
    }
  }

  public void verifyTeam(@Nonnull Team team, @Nonnull Instant now) {
    team.verify(now);
  }

  /**
   * <strong>Performance note</strong>: {@code team} is expected to be loaded with its {@code
   * assignment} and {@code members} (and their {@code spaceMember}).
   */
  public void tombstoneTeam(@Nonnull Team team, @Nonnull Instant now) {
    if (team.tombstone(now)) {
      team.getMembers().stream()
          .map(TeamMember::asSpaceMember)
          .forEach(SpaceMember::decreaseTeamMembershipsCount);
      spaceStatisticRepository.onTeamEvents(team.getSpace(), team.getDomainEvents());
    }
  }

  /**
   * <strong>Performance note</strong>: {@code creator} is expected to be loaded with its {@code
   * space} (which is expected to be loaded with the {@link SpaceStatisticType#TOTAL_TEAMS
   * TOTAL_TEAMS} statistic).
   */
  public @Nonnull DomainCapability canCreateTeam(@Nullable SpaceMember spaceMember) {
    return spaceMember == null
        ? DomainCapability.ofUnavailable()
        : DomainCapability.fromDomainAssertion(teamCreation, spaceMember);
  }

  public @Nonnull DomainCapability canShowTeam(@Nonnull Team team) {
    return DomainCapability.fromDomainAssertion(Team.showing, team);
  }

  public @Nonnull DomainCapability canHideTeam(@Nonnull Team team) {
    return DomainCapability.fromDomainAssertion(Team.hiding, team);
  }

  public @Nonnull DomainCapability canVerifyTeam(@Nonnull Team team) {
    return DomainCapability.fromDomainAssertion(Team.verifying, team);
  }

  public @Nonnull DomainCapability canAssignTeam(@Nonnull Team team) {
    return DomainCapability.fromDomainAssertion(Team.assigning, team);
  }

  public @Nonnull DomainCapability canRemoveAssignment(@Nonnull Team team) {
    return DomainCapability.fromDomainAssertion(Team.unAssigning, team);
  }

  public @Nonnull DomainCapability canTombstoneTeam(@Nonnull Team team) {
    return DomainCapability.fromDomainAssertion(Team.tombstoning, team);
  }

  public @Nonnull DomainAssertion<Team> getTeamVerifyingAssertion() {
    return Team.verifying;
  }
}
