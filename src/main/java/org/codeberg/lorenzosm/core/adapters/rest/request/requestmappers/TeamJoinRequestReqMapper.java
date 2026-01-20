/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.requestmappers;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation.CreateTeamJoinRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.review.ReviewTeamJoinRequestReq;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateTeamJoinRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewTeamJoinRequestCmd;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// FIXME [portability] Quarkus specific annotation. This can simply be removed in a standard
//  Jakarta EE environment. This is needed as the bean is instantiated manually.
@Unremovable
@Dependent
public non-sealed class TeamJoinRequestReqMapper
    extends AbstractRequestReqMapper<CreateTeamJoinRequestReq, ReviewTeamJoinRequestReq> {

  @Inject
  TeamJoinRequestReqMapper(@Nonnull IdMapper idMapper) {
    super(idMapper);
  }

  @Override
  public @Nonnull CreateRequestCmd toCommand(
      @Nonnull CreateTeamJoinRequestReq req, @Nonnull UserId userId) {
    final TeamId teamId =
        idMapper.toDomainThrowingOnInvalid(req.teamId(), TeamId::of, TeamNotFoundException::new);

    final var createRequestCmd =
        CreateTeamJoinRequestCmd.newBuilder()
            .teamId(teamId)
            .publishingConsent(req.publishingConsent());
    return super.toCommand(createRequestCmd, req, userId).build();
  }

  @Override
  public @Nonnull ReviewRequestCmd toCommand(
      @Nonnull ReviewTeamJoinRequestReq req, @Nonnull String requestId, @Nonnull UserId userId) {
    final var reviewRequestCmd = ReviewTeamJoinRequestCmd.newBuilder();
    return super.toCommand(reviewRequestCmd, req, requestId, userId).build();
  }
}
