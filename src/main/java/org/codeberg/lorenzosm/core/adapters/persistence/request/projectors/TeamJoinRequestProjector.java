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
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.TeamJoinRequestEntityDto;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.TeamJoinRequest;
import org.codeberg.lorenzosm.core.domain.model.request.TeamJoinRequest_;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

// FIXME [portability] Quarkus specific annotation. This can simply be removed in a standard
//  Jakarta EE environment. This is needed as the bean is instantiated manually.
@Unremovable
@Dependent
non-sealed class TeamJoinRequestProjector extends AbstractRequestProjector {

  private static final String TEAM_ID_ALIAS = "team_join-team_id";
  private static final String PUBLISHING_CONSENT_ALIAS = "team_join-publishing_consent";

  @Override
  @Nonnull
  List<Selection<?>> project(@Nonnull Root<Request> request, @Nonnull CriteriaBuilder cb) {
    final Root<TeamJoinRequest> teamJoinRequest = cb.treat(request, TeamJoinRequest.class);
    return List.of(
        teamJoinRequest.get(TeamJoinRequest_.teamId).alias(TEAM_ID_ALIAS),
        teamJoinRequest.get(TeamJoinRequest_.publishingConsent).alias(PUBLISHING_CONSENT_ALIAS));
  }

  @Override
  @Nonnull
  RequestEntityDto fromTuple(@Nonnull Tuple tuple) {
    final var requestEntityDto =
        TeamJoinRequestEntityDto.newBuilder()
            .teamId(tuple.get(TEAM_ID_ALIAS, TeamId.class))
            .publishingConsent(tuple.get(PUBLISHING_CONSENT_ALIAS, Boolean.class));
    return super.fromTuple(requestEntityDto, tuple).build();
  }
}
