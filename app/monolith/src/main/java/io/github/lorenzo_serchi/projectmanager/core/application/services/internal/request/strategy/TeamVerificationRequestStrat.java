/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal.request.strategy;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberIs;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.time.Clock;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.TeamVerificationRequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.TeamVerificationRequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamVerificationRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team.TeamLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.request.TeamVerificationRequestDomainService;

// @Unremovable is a Quarkus-specific annotation. It can simply be removed in a standard Jakarta EE
// environment (it is needed as the bean is instantiated manually).
// (see: https://quarkus.io/guides/cdi-reference#eliminate_false_positives)
@Unremovable
@Dependent
non-sealed class TeamVerificationRequestStrat
    implements RequestHandlingStrategy<
        TeamVerificationRequestCreationCmd,
        TeamVerificationRequestReviewCmd,
        TeamVerificationRequest> {

  private final Clock clock;
  private final TeamRepository teamRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final TeamVerificationRequestDomainService requestDomainService;

  @Inject
  TeamVerificationRequestStrat(
      @Nonnull Clock clock,
      @Nonnull TeamRepository teamRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull TeamVerificationRequestDomainService requestDomainService) {
    this.clock = clock;
    this.teamRepository = teamRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.requestDomainService = requestDomainService;
  }

  @Override
  public @Nonnull Request createRequest(@Nonnull TeamVerificationRequestCreationCmd creationCmd) {
    final Team team =
        teamRepository
            .loadById(creationCmd.teamId(), Loading.with(TeamLoadableField.SPACE).build())
            .orElseThrow(() -> TeamException.ofNotFound(creationCmd.teamId()));
    final SpaceMember requester =
        spaceMemberRepository
            .loadBy(
                spaceMemberUserIdIs(creationCmd.requesterUserId())
                    .and(spaceOfTheSpaceMemberIs(team.getSpace())))
            .orElseThrow(
                () -> SpaceMemberException.ofNotFoundForUser(creationCmd.requesterUserId()));
    return requestDomainService.createTeamVerificationRequest(
        team, creationCmd.message(), requester, clock.instant());
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code request} is expected to be loaded with its {@code space}, {@code requester}, and
   *       its {@code team}.
   *   <li>{@code reviewer} is expected to be loaded with its {@code space}.
   *   <li>1 query is performed.
   * </ul>
   */
  @Override
  public void reviewRequest(
      @Nonnull TeamVerificationRequest request,
      @Nonnull SpaceMember reviewer,
      @Nonnull TeamVerificationRequestReviewCmd reviewCmd) {
    requestDomainService.reviewTeamVerificationRequest(
        request, reviewer, reviewCmd.accepted(), reviewCmd.reasonOfDenial(), clock.instant());
  }
}
