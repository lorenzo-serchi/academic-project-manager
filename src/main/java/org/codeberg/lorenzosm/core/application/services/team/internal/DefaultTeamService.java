/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.team.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.common.util.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.team.in.CreateTeamCommand;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamDto;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamSummaryDto;
import org.codeberg.lorenzosm.core.application.mappers.TeamMapper;
import org.codeberg.lorenzosm.core.application.services.team.TeamService;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserRepository;
import org.codeberg.lorenzosm.core.domain.services.TeamDomainService;

@Dependent
public class DefaultTeamService implements TeamService {

  private final SpaceRepository spaceRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final TeamRepository teamRepository;
  private final TeamQueryRepository teamQueryRepository;
  private final TeamMapper teamMapper;
  private final TeamDomainService teamDomainService;

  @Inject
  public DefaultTeamService(
      @Nonnull UserRepository userRepository,
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull TeamRepository teamRepository,
      @Nonnull TeamQueryRepository teamQueryRepository,
      @Nonnull TeamMapper teamMapper,
      @Nonnull TeamDomainService teamDomainService) {
    this.spaceRepository = spaceRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.teamRepository = teamRepository;
    this.teamQueryRepository = teamQueryRepository;
    this.teamMapper = teamMapper;
    this.teamDomainService = teamDomainService;
  }

  /**
   * Creates a team in a space based on the {@code createCommand}.
   *
   * <p><Strong>Warning:</Strong> As there is no locking on a space, the space's 'locked' status
   * may concurrently be set to true, yet the team is created anyway.
   *
   * @param createCommand command to create the team.
   * @return a representation of the created team.
   */
  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull TeamDto createTeam(@Nonnull CreateTeamCommand createCommand) {
    final Space space =
        spaceRepository
            .findById(createCommand.spaceId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new SpaceNotFoundException(createCommand.spaceId()));

    final SpaceMember creator =
        spaceMemberRepository
            .findByUserIdInSpace(
                createCommand.creatorId(),
                createCommand.spaceId(),
                SpaceMember.LoadStrategy.LOAD_WITH_USER)
            .orElseThrow(SpaceMemberNotFoundException::new);

    final Team team =
        teamDomainService.createTeam(
            space, createCommand.creatorPublishingConsent(), createCommand.discoverable(), creator);

    teamRepository.add(team);

    // TODO: publish events

    return teamMapper.toAppDto(
        team, space.getSpaceId(), team.getMembers(), Set.of(creator.getUser()));
  }

  /** {@inheritDoc} */
  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull CursoredPageDto<TeamSummaryDto> listTeams(@Nonnull Query<Team> query) {
    final CursoredPage<TeamEntityDto> teams = teamQueryRepository.findAll(query);
    return teamMapper.toSummaryAppDto(teams);
  }

  @Override
  public void updateTeamLastActiveAt(@Nonnull TeamId teamId, @Nonnull Instant instant) {
    final Team team =
        teamRepository
            .findById(teamId, NoLoadStrategy.instance())
            .orElseThrow(() -> new TeamNotFoundException(teamId));

    team.updateLastActiveAt(instant);
  }

  // TODO: addCollaborator, kickCollaborator
}
