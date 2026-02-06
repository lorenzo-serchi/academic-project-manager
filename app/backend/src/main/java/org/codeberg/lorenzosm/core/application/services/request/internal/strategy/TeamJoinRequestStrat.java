/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.request.internal.strategy;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateTeamJoinRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewTeamJoinRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.core.application.mappers.request.TeamJoinRequestMapper;
import org.codeberg.lorenzosm.core.domain.model.request.RequestRepository;
import org.codeberg.lorenzosm.core.domain.model.request.TeamJoinRequest;
import org.codeberg.lorenzosm.core.domain.model.request.events.RequestEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.services.RequestDomainService;

// FIXME [portability] Quarkus specific annotation. This can simply be removed in a standard
//  Jakarta EE environment. This is needed as the bean is instantiated manually.
@Unremovable
@Dependent
non-sealed class TeamJoinRequestStrat
    implements RequestHandlingStrategy<
        CreateTeamJoinRequestCmd, ReviewTeamJoinRequestCmd, TeamJoinRequest> {

  private final TeamRepository teamRepository;
  private final RequestDomainService requestDomainService;
  private final TeamJoinRequestMapper requestMapper;
  private final SpaceMemberRepository spaceMemberRepository;
  private final RequestRepository requestRepository;
  private final RequestEventPublisher eventPublisher;

  @Inject
  TeamJoinRequestStrat(
      @Nonnull TeamRepository teamRepository,
      @Nonnull RequestDomainService requestDomainService,
      @Nonnull TeamJoinRequestMapper requestMapper,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull RequestRepository requestRepository,
      @Nonnull RequestEventPublisher eventPublisher) {
    this.teamRepository = teamRepository;
    this.requestDomainService = requestDomainService;
    this.requestMapper = requestMapper;
    this.spaceMemberRepository = spaceMemberRepository;
    this.requestRepository = requestRepository;
    this.eventPublisher = eventPublisher;
  }

  @Override
  public @Nonnull RequestDto createRequest(@Nonnull CreateTeamJoinRequestCmd createCmd) {
    final Team team =
        teamRepository
            .findById(createCmd.teamId(), Team.LoadStrategy.LOAD_WITH_SPACE)
            .orElseThrow(() -> new TeamNotFoundException(createCmd.teamId()));
    final Space space = team.getSpace();
    final SpaceMember requester =
        spaceMemberRepository
            .findByUserIdInSpace(
                createCmd.requesterUserId(),
                space.getSpaceId(),
                SpaceMember.LoadStrategy.LOAD_WITH_USER)
            .orElseThrow(SpaceMemberNotFoundException::new);

    final TeamJoinRequest request =
        requestDomainService.createTeamJoinRequest(
            team.getSpace(), createCmd.message(), requester, team, createCmd.publishingConsent());

    requestRepository.add(request);

    eventPublisher.publish(request.extractDomainEvents());

    return requestMapper.toAppDto(request, space.getSpaceId(), requester.getUser(), null);
  }

  @Override
  public @Nonnull RequestDto getRequest(
      @Nonnull TeamJoinRequest request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requesterUser,
      @Nullable User reviewerUser) {
    return requestMapper.toAppDto(request, spaceId, requesterUser, reviewerUser);
  }

  @Override
  public @Nonnull RequestDto reviewRequest(
      @Nonnull TeamJoinRequest request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requesterUser,
      @Nonnull SpaceMember reviewer,
      @Nonnull User reviewerUser,
      @Nonnull ReviewTeamJoinRequestCmd reviewCmd) {
    requestDomainService.reviewTeamJoinRequest(
        request, reviewer, reviewCmd.accepted(), reviewCmd.reasonOfDenial());

    eventPublisher.publish(request.extractDomainEvents());

    return requestMapper.toAppDto(request, spaceId, requesterUser, reviewerUser);
  }
}
