/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.request.projectors;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import java.util.List;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.RequestEntityDto;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.TeamVerificationRequestEntityDto;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.TeamVerificationRequest;
import org.codeberg.lorenzosm.core.domain.model.request.TeamVerificationRequest_;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

// FIXME [portability] Quarkus specific annotation. This can simply be removed in a standard
//  Jakarta EE environment. This is needed as the bean is instantiated manually.
@Unremovable
@Dependent
non-sealed class TeamVerificationRequestProjector extends AbstractRequestProjector {

  private static final String TEAM_ID_ALIAS = "team_verification-team_id";

  @Override
  @Nonnull
  List<Selection<?>> project(@Nonnull Root<Request> request, @Nonnull CriteriaBuilder cb) {
    final Root<TeamVerificationRequest> teamVerificationRequest =
        cb.treat(request, TeamVerificationRequest.class);
    return List.of(
        teamVerificationRequest.get(TeamVerificationRequest_.teamId).alias(TEAM_ID_ALIAS));
  }

  @Override
  @Nonnull
  RequestEntityDto fromTuple(@Nonnull Tuple tuple) {
    final var requestEntityDto =
        TeamVerificationRequestEntityDto.newBuilder()
            .teamId(tuple.get(TEAM_ID_ALIAS, TeamId.class));
    return super.fromTuple(requestEntityDto, tuple).build();
  }
}
