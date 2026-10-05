/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services.internal.request.strategy;

import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberIs;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.time.Clock;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.command.creation.TeamJoinRequestCreationCmd;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.command.review.TeamJoinRequestReviewCmd;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.Request;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TeamJoinRequest;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team.TeamLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.request.TeamJoinRequestDomainService;

// @Unremovable is a Quarkus-specific annotation. It can simply be removed in a standard Jakarta EE
// environment (it is needed as the bean is instantiated manually).
// (see: https://quarkus.io/guides/cdi-reference#eliminate_false_positives)
@Unremovable
@Dependent
non-sealed class TeamJoinRequestStrat
    implements RequestHandlingStrategy<
        TeamJoinRequestCreationCmd, TeamJoinRequestReviewCmd, TeamJoinRequest> {

  private final Clock clock;
  private final TeamRepository teamRepository;
  private final TeamJoinRequestDomainService requestDomainService;
  private final SpaceMemberRepository spaceMemberRepository;

  @Inject
  TeamJoinRequestStrat(
      @Nonnull Clock clock,
      @Nonnull TeamRepository teamRepository,
      @Nonnull TeamJoinRequestDomainService requestDomainService,
      @Nonnull SpaceMemberRepository spaceMemberRepository) {
    this.clock = clock;
    this.teamRepository = teamRepository;
    this.requestDomainService = requestDomainService;
    this.spaceMemberRepository = spaceMemberRepository;
  }

  /** <strong>Performance note</strong>: 2-3 queries are performed. */
  @Override
  public @Nonnull Request createRequest(@Nonnull TeamJoinRequestCreationCmd creationCmd) {
    final Team team =
        teamRepository
            .loadById(creationCmd.teamId(), Loading.with(TeamLoadableField.SPACE).build())
            .orElseThrow(() -> TeamException.ofNotFound(creationCmd.teamId()));
    final SpaceMember requester =
        spaceMemberRepository
            .loadBy(
                spaceMemberUserIdIs(creationCmd.requesterUserId())
                    .and(spaceOfTheSpaceMemberIs(team.getSpace())),
                Loading.with(SpaceMemberLoadableField.USER).build())
            .orElseThrow(
                () -> SpaceMemberException.ofNotFoundForUser(creationCmd.requesterUserId()));
    return requestDomainService.createTeamJoinRequest(
        team, creationCmd.publishingConsent(), creationCmd.message(), requester, clock.instant());
  }

  /**
   * <strong>Performance note</strong>: {@code request} is expected to be loaded with its {@code
   * team}.
   */
  @Override
  public void reviewRequest(
      @Nonnull TeamJoinRequest request,
      @Nonnull SpaceMember reviewer,
      @Nonnull TeamJoinRequestReviewCmd reviewCmd) {
    requestDomainService.reviewTeamJoinRequest(
        request, reviewer, reviewCmd.accepted(), reviewCmd.reasonOfDenial(), clock.instant());
  }
}
