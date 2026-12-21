/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.requestmappers;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.TeamJoinRequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.review.TeamJoinRequestReviewReq;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.RequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.TeamJoinRequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.RequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.TeamJoinRequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

// Quarkus specific annotation. This can simply be removed in a standard Jakarta EE environment.
// This is needed as the bean is instantiated manually.
// (see: https://quarkus.io/guides/cdi-reference#eliminate_false_positives)
@Unremovable
@Dependent
public non-sealed class TeamJoinRequestReqMapper
    extends AbstractRequestReqMapper<TeamJoinRequestCreationReq, TeamJoinRequestReviewReq> {

  @Inject
  TeamJoinRequestReqMapper(@Nonnull IdMapper idMapper) {
    super(idMapper);
  }

  @Override
  public @Nonnull RequestCreationCmd toCommand(
      @Nonnull TeamJoinRequestCreationReq req, @Nonnull UserIdExt userId) {
    final TeamIdExt teamId =
        idMapper.toDomainThrowingOnInvalid(req.teamId(), TeamIdExt::of, TeamException::ofNotFound);

    final var createRequestCmd =
        TeamJoinRequestCreationCmd.newBuilder()
            .teamId(teamId)
            .publishingConsent(req.publishingConsent());
    return super.toCommand(createRequestCmd, req, userId).build();
  }

  @Override
  public @Nonnull RequestReviewCmd toCommand(
      @Nonnull TeamJoinRequestReviewReq req, @Nonnull String requestId, @Nonnull UserIdExt userId) {
    final var reviewRequestCmd = TeamJoinRequestReviewCmd.newBuilder();
    return super.toCommand(reviewRequestCmd, req, requestId, userId).build();
  }
}
