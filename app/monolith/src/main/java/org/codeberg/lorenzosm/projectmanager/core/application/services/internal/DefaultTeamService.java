/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services.internal;

import static org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentTeamIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberIsLeaderOfTheTeam;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberHasId;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.spaceOfStatisticIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.statisticTypeIsIn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberSpecification.teamMemberIsTheSpaceMember;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberSpecification.teamOfTheTeamMemberIs;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationException;
import org.codeberg.lorenzosm.projectmanager.common.application.LockType;
import org.codeberg.lorenzosm.projectmanager.common.application.MapPersistenceExceptions;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.common.application.util.NonNullableUpdate;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy.Locking;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamFetchOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.out.TeamCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.out.TeamDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.in.query.TeamMemberListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.mappers.TeamMapper;
import org.codeberg.lorenzosm.projectmanager.core.application.query.TeamMemberQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.TeamQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TeamEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TeamMemberEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.services.TeamService;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team.TeamLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.events.TeamEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.TeamDomainService;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.TeamMemberDomainService;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.request.TeamVerificationRequestDomainService;

@Dependent
public class DefaultTeamService extends AbstractApplicationService<Team> implements TeamService {

  private final Clock clock;
  private final TeamMemberQueryRepository teamMemberQueryRepository;
  private final TeamMemberDomainService teamMemberDomainService;
  private final TeamMemberRepository teamMemberRepository;
  private final AssignmentRepository assignmentRepository;
  private final UserRepository userRepository;
  private final SpaceStatisticRepository spaceStatisticRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final TeamRepository teamRepository;
  private final TeamQueryRepository teamQueryRepository;
  private final TeamMapper teamMapper;
  private final TeamDomainService teamDomainService;
  private final TeamVerificationRequestDomainService teamVerificationRequestDomainService;
  private final TeamEventPublisher eventPublisher;

  @Inject
  public DefaultTeamService(
      @Nonnull Clock clock,
      @Nonnull TeamMemberQueryRepository teamMemberQueryRepository,
      @Nonnull TeamMemberDomainService teamMemberDomainService,
      @Nonnull TeamMemberRepository teamMemberRepository,
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull UserRepository userRepository,
      @Nonnull SpaceStatisticRepository spaceStatisticRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull TeamRepository teamRepository,
      @Nonnull TeamQueryRepository teamQueryRepository,
      @Nonnull TeamMapper teamMapper,
      @Nonnull TeamDomainService teamDomainService,
      @Nonnull TeamVerificationRequestDomainService teamVerificationRequestDomainService,
      @Nonnull TeamEventPublisher eventPublisher) {
    super(teamRepository);
    this.clock = clock;
    this.teamMemberQueryRepository = teamMemberQueryRepository;
    this.teamMemberDomainService = teamMemberDomainService;
    this.teamMemberRepository = teamMemberRepository;
    this.assignmentRepository = assignmentRepository;
    this.userRepository = userRepository;
    this.spaceStatisticRepository = spaceStatisticRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.teamRepository = teamRepository;
    this.teamQueryRepository = teamQueryRepository;
    this.teamMapper = teamMapper;
    this.teamDomainService = teamDomainService;
    this.teamVerificationRequestDomainService = teamVerificationRequestDomainService;
    this.eventPublisher = eventPublisher;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TeamDto createTeam(
      @Nonnull TeamCreationCommand creationCmd, @Nonnull TeamFetchOptions fetchOptions) {
    final SpaceMember creator =
        spaceMemberRepository
            .loadBy(
                spaceMemberUserIdIs(creationCmd.creatorUserId())
                    .and(spaceOfTheSpaceMemberHasId(creationCmd.spaceId())),
                Loading.with(SpaceMemberLoadableField.SPACE)
                    .lockingWith(LockType.OPTIMISTIC)
                    .build())
            .orElseThrow(() -> SpaceMemberException.ofNotFoundForUser(creationCmd.creatorUserId()));
    creator
        .getSpace()
        .setLoadedStats(
            spaceStatisticRepository.loadAll(
                statisticTypeIsIn(SpaceStatisticType.TOTAL_TEAMS)
                    .and(spaceOfStatisticIs(creator.getSpace()))));

    final Team team =
        teamDomainService.createTeam(
            creationCmd.creatorPublishingConsent(),
            creationCmd.discoverable(),
            creator,
            clock.instant());

    eventPublisher.publish(team.extractDomainEvents());

    return constructDto(team, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TeamDto updateTeam(
      @Nonnull TeamUpdateCommand updateCmd, @Nonnull TeamFetchOptions fetchOptions) {
    final Team team = loadTeam(updateCmd.teamId(), fetchOptions);
    final Instant now = clock.instant();

    final NonNullableUpdate<Boolean> verifiedStatusUpdate = updateCmd.verified();
    if (verifiedStatusUpdate != null) {
      teamDomainService.changeTeamVerifiedStatus(team, verifiedStatusUpdate.get(), now);
    }
    final NonNullableUpdate<Boolean> discoverableStatusUpdate = updateCmd.discoverable();
    if (discoverableStatusUpdate != null) {
      teamDomainService.changeTeamDiscoverableStatus(team, discoverableStatusUpdate.get(), now);
    }

    eventPublisher.publish(team.extractDomainEvents());

    return constructDto(team, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void tombstoneTeam(@Nonnull TeamIdExt teamId) {
    final Team team =
        teamRepository
            .loadById(teamId, Locking.with(LockType.OPTIMISTIC))
            .orElseThrow(() -> TeamException.ofNotFound(teamId));
    final SpaceMember creator =
        spaceMemberRepository
            .loadBy(spaceMemberIsLeaderOfTheTeam(team), Locking.with(LockType.OPTIMISTIC))
            .orElseThrow(
                () -> ApplicationException.ofDataCorruption("Could not find creator of the team."));
    teamDomainService.tombstoneTeam(team, creator, clock.instant());
    eventPublisher.publish(team.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<TeamDto> listTeams(@Nonnull TeamListQuery query) {
    final CursoredPage<TeamEntityDto> teams = teamQueryRepository.findAll(query);
    return teamMapper.toAppPageDto(teams, query.fieldsToInclude());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TeamDto getTeam(@Nonnull TeamFetchQuery query) {
    final Team team = loadTeam(query.teamId(), query.fetchOptions());
    return constructDto(team, query.fetchOptions());
  }

  private @Nonnull Team loadTeam(
      @Nonnull TeamIdExt teamId, @Nonnull TeamFetchOptions fetchOptions) {
    final Set<TeamLoadableField> fieldsToLoad = new HashSet<>();
    for (TeamFetchOptionalField fieldToInclude : fetchOptions.fieldsToInclude()) {
      switch (fieldToInclude) {
        case SPACE_ID, SPACE_NAME, CAPABILITIES -> fieldsToLoad.add(TeamLoadableField.SPACE);
      }
    }
    return teamRepository
        .loadById(teamId, Loading.with(fieldsToLoad).build())
        .orElseThrow(() -> TeamException.ofNotFound(teamId));
  }

  /**
   * Constructs a {@code TeamDto} from the provided {@code team} and {@code fetchOptions}.
   *
   * <p><strong>Performance note</strong>: {@code team} is expected to be loaded with its {@code
   * space} if either {@link TeamFetchOptionalField#SPACE_ID SPACE_ID}, or {@link
   * TeamFetchOptionalField#SPACE_NAME SPACE_NAME}, or {@link TeamFetchOptionalField#CAPABILITIES
   * CAPABILITIES} are required in {@code fetchOptions}.
   */
  private @Nonnull TeamDto constructDto(
      @Nonnull Team team, @Nonnull TeamFetchOptions fetchOptions) {
    final User teamLeaderUser =
        userRepository
            .loadById(team.getLeaderUserId())
            .orElseThrow(
                () ->
                    ApplicationException.ofDataCorruption(
                        "Could not find user for leader of team with team id: '"
                            + team.getTeamId()
                            + "'"));

    // optionally calculate the team's publishing consent
    final Boolean teamPublishingConsent =
        fetchOptions.fieldsToInclude().contains(TeamFetchOptionalField.PUBLISHING_CONSENT)
            ? teamRepository.getPublishingConsent(team)
            : null;

    // optionally load the team's assignment (if any)
    final Assignment teamAssignment =
        fetchOptions.fieldsToInclude().contains(TeamFetchOptionalField.ASSIGNMENT)
            ? assignmentRepository.loadBy(assignmentTeamIs(team)).orElse(null)
            : null;

    // optionally find the team's members
    final CursoredPage<TeamMemberEntityDto> teamMembers =
        fetchOptions.fieldsToInclude().contains(TeamFetchOptionalField.MEMBERS)
            ? teamMemberQueryRepository.findAll(
                TeamMemberListQuery.newBuilder(clock.instant())
                    .filterBy(teamOfTheTeamMemberIs(team))
                    .sortBy(fetchOptions.teamMembersSortRules())
                    .limit(fetchOptions.teamMembersLimit())
                    .build())
            : null;

    // optionally calculate the domain capabilities
    final TeamCapabilities<DomainCapability> domainCapabilities =
        fetchOptions.fieldsToInclude().contains(TeamFetchOptionalField.CAPABILITIES)
            ? getDomainCapabilities(team, fetchOptions.requesterUserId())
            : null;

    return teamMapper.toAppDto(
        team,
        teamLeaderUser,
        teamPublishingConsent,
        teamAssignment,
        teamMembers,
        domainCapabilities,
        fetchOptions.fieldsToInclude());
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code team} is expected to be loaded with its {@code space}.
   *   <li>0-3 queries are performed.
   * </ul>
   */
  private @Nonnull TeamCapabilities<DomainCapability> getDomainCapabilities(
      @Nonnull Team team, @Nullable UserIdExt userId) {
    final SpaceMember userAsSpaceMember =
        userId != null
            ? spaceMemberRepository
                .loadBy(spaceMemberUserIdIs(userId).and(spaceOfTheSpaceMemberIs(team.getSpace())))
                .orElse(null)
            : null;
    final TeamMember userAsTeamMember =
        userAsSpaceMember != null
            ? teamMemberRepository
                .loadBy(
                    teamMemberIsTheSpaceMember(userAsSpaceMember).and(teamOfTheTeamMemberIs(team)))
                .orElse(null)
            : null;

    return new TeamCapabilities<>(
        teamMemberDomainService.canJoinTeam(team, userAsSpaceMember),
        teamMemberDomainService.canLeaveTeam(userAsTeamMember),
        teamDomainService.canShowTeam(team),
        teamDomainService.canHideTeam(team),
        teamDomainService.canVerifyTeam(team),
        teamVerificationRequestDomainService.canRequestVerification(team, userAsSpaceMember),
        teamDomainService.canAssignTeam(team),
        teamDomainService.canRemoveAssignment(team),
        teamDomainService.canTombstoneTeam(team));
  }
}
