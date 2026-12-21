/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.request.projectors;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user.JpaUserProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.RequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.TeamVerificationRequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamVerificationRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamVerificationRequest_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team_;

// Quarkus specific annotation. This can simply be removed in a standard Jakarta EE environment.
// This is needed as the bean is instantiated manually.
// (see: https://quarkus.io/guides/cdi-reference#eliminate_false_positives)
@Unremovable
@Dependent
non-sealed class TeamVerificationRequestProjector extends AbstractRequestProjector {

  private static final String TEAM_ID_ALIAS = "teamVerificationRequest_teamId";

  private final EntityManager em;
  private final JpaUserProjectionBundle jpaUserProjectionBundle;

  @Inject
  TeamVerificationRequestProjector(
      @Nonnull EntityManager em, @Nonnull JpaUserProjectionBundle jpaUserProjectionBundle) {
    this.em = em;
    this.jpaUserProjectionBundle = jpaUserProjectionBundle;
  }

  @Override
  @Nonnull
  List<Selection<?>> projectAdditionalFields(
      @Nonnull Root<Request> request, @Nullable RequestListQuery query, @Nonnull JpaContext ctx) {
    final Root<TeamVerificationRequest> teamVerificationRequest =
        em.getCriteriaBuilder().treat(request, TeamVerificationRequest.class);
    final Join<TeamVerificationRequest, Team> team =
        ctx.join(teamVerificationRequest, TeamVerificationRequest_.team);
    return List.of(team.get(Team_.teamId).alias(TEAM_ID_ALIAS));
  }

  @Override
  @Nonnull
  RequestEntityDto toEntityDto(@Nonnull JpaAbstractBaseProjection proj, @Nonnull Tuple t) {
    final var requestEntityDto =
        TeamVerificationRequestEntityDto.newBuilder()
            .teamId(proj.get(TEAM_ID_ALIAS, TeamIdExt.class, t));
    return super.toEntityDto(requestEntityDto, t, proj, jpaUserProjectionBundle).build();
  }
}
