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
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateTeamVerificationRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewTeamVerificationRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.core.application.mappers.request.TeamVerificationRequestMapper;
import org.codeberg.lorenzosm.core.domain.model.request.RequestRepository;
import org.codeberg.lorenzosm.core.domain.model.request.TeamVerificationRequest;
import org.codeberg.lorenzosm.core.domain.model.request.events.RequestEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.Team.LoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.services.RequestDomainService;

// FIXME [portability] Quarkus specific annotation. This can simply be removed in a standard
//  Jakarta EE environment. This is needed as the bean is instantiated manually.
@Unremovable
@Dependent
non-sealed class TeamVerificationRequestStrat
    implements RequestHandlingStrategy<
        CreateTeamVerificationRequestCmd,
        ReviewTeamVerificationRequestCmd,
        TeamVerificationRequest> {

  private final TeamRepository teamRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final TeamVerificationRequestMapper requestMapper;
  private final RequestDomainService requestDomainService;
  private final RequestRepository requestRepository;
  private final RequestEventPublisher eventPublisher;

  @Inject
  TeamVerificationRequestStrat(
      @Nonnull TeamRepository teamRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull TeamVerificationRequestMapper requestMapper,
      @Nonnull RequestDomainService requestDomainService,
      @Nonnull RequestRepository requestRepository,
      @Nonnull RequestEventPublisher eventPublisher) {
    this.teamRepository = teamRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.requestMapper = requestMapper;
    this.requestDomainService = requestDomainService;
    this.requestRepository = requestRepository;
    this.eventPublisher = eventPublisher;
  }

  @Override
  public @Nonnull RequestDto createRequest(@Nonnull CreateTeamVerificationRequestCmd createCmd) {
    final Team team =
        teamRepository
            .findById(createCmd.teamId(), LoadStrategy.LOAD_WITH_SPACE)
            .orElseThrow(() -> new TeamNotFoundException(createCmd.teamId()));
    final Space space = team.getSpace();
    final SpaceMember requester =
        spaceMemberRepository
            .findByUserIdInSpace(
                createCmd.requesterUserId(),
                space.getSpaceId(),
                SpaceMember.LoadStrategy.LOAD_WITH_USER)
            .orElseThrow(SpaceMemberNotFoundException::new);

    final TeamVerificationRequest request =
        requestDomainService.createTeamVerificationRequest(
            space, createCmd.message(), requester, team);

    requestRepository.add(request);

    eventPublisher.publish(request.extractDomainEvents());

    return requestMapper.toAppDto(request, space.getSpaceId(), requester.getUser(), null);
  }

  @Nonnull
  @Override
  public RequestDto getRequest(
      @Nonnull TeamVerificationRequest request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requesterUser,
      @Nullable User reviewerUser) {
    return requestMapper.toAppDto(request, spaceId, requesterUser, reviewerUser);
  }

  @Override
  public @Nonnull RequestDto reviewRequest(
      @Nonnull TeamVerificationRequest request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requesterUser,
      @Nonnull SpaceMember reviewer,
      @Nonnull User reviewerUser,
      @Nonnull ReviewTeamVerificationRequestCmd reviewCmd) {
    requestDomainService.reviewTeamVerificationRequest(
        request, reviewer, reviewCmd.accepted(), reviewCmd.reasonOfDenial());

    eventPublisher.publish(request.extractDomainEvents());

    return requestMapper.toAppDto(request, spaceId, requesterUser, reviewerUser);
  }
}
