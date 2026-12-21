/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.team;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import java.time.Clock;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector.JpaProjector;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignment.JpaAssignmentProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamSortRule.TeamSortField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamStatus;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class JpaTeamProjectionBundle
    implements JpaProjectionBundle<
        Team,
        TeamEntityDtoPartial,
        TeamCursor,
        JpaBasicProjection,
        TeamListOptionalField,
        TeamListQuery> {

  private static final TypeRef<JpaBasicProjection> PROJECTION_TYPE =
      new TypeRef<JpaBasicProjection>() {};

  // non-optional fields
  private static final String DB_ID_ALIAS = "team_id";
  private static final String TEAM_ID_ALIAS = "team_teamId";
  private static final String LEADER_USER_ID_ALIAS = "team_leaderUserId";
  private static final String MEMBERS_COUNT_ALIAS = "team_membersCount";
  private static final String STATUS_ALIAS = "team_status";
  private static final String VERIFIED_AT_ALIAS = "team_verifiedAt";
  private static final String DISCOVERABLE_ALIAS = "team_discoverable";
  private static final String CREATED_AT_ALIAS = "team_createdAt";
  private static final String LAST_ACTIVE_AT_ALIAS = "team_lastActiveAt";
  // optional fields
  private static final String SPACE_ID_ALIAS = "team_spaceId";
  private static final String SPACE_NAME_ALIAS = "team_spaceName";
  private static final String ASSIGNMENT_ALIAS = "team_assignment";

  private final Clock clock;
  private final JpaAssignmentProjectionBundle assignmentProjectionBundle;

  @Inject
  public JpaTeamProjectionBundle(
      @Nonnull Clock clock, @Nonnull JpaAssignmentProjectionBundle assignmentProjectionBundle) {
    this.clock = clock;
    this.assignmentProjectionBundle = assignmentProjectionBundle;
  }

  @Override
  public @Nonnull JpaProjector<Team, TeamListQuery, TeamListOptionalField, JpaBasicProjection>
      getProjector() {
    return (team, query, optionalFieldsJob, ctx) -> {
      // non-optional fields
      final var proj =
          JpaBasicProjection.newBuilder()
              .addSelections(
                  team.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
                  team.get(Team_.teamId).alias(TEAM_ID_ALIAS),
                  team.get(Team_.leaderUserId).alias(LEADER_USER_ID_ALIAS),
                  team.get(Team_.membersCount).alias(MEMBERS_COUNT_ALIAS),
                  team.get(Team_.status).alias(STATUS_ALIAS),
                  team.get(Team_.verifiedAt).alias(VERIFIED_AT_ALIAS),
                  team.get(Team_.discoverable).alias(DISCOVERABLE_ALIAS),
                  team.get(Team_.createdAt).alias(CREATED_AT_ALIAS),
                  team.get(Team_.lastActiveAt).alias(LAST_ACTIVE_AT_ALIAS));
      // optional fields
      for (TeamListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
        switch (fieldToInclude) {
          case SPACE_ID -> {
            final Join<Team, Space> space = ctx.join(team, Team_.space);
            proj.addSelection(space.get(Space_.spaceId).alias(SPACE_ID_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case SPACE_NAME -> {
            final Join<Team, Space> space = ctx.join(team, Team_.space);
            proj.addSelection(space.get(Space_.name).alias(SPACE_NAME_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case ASSIGNMENT -> {
            final Join<Team, Assignment> assignment = ctx.join(team, Team_.assignment);
            proj.addProjection(
                assignmentProjectionBundle.projectNonOptionalFields(assignment, ctx),
                assignmentProjectionBundle.getProjectionType(),
                ASSIGNMENT_ALIAS);
            optionalFieldsJob.setHandled(fieldToInclude);
          }
        }
      }
      return proj.build();
    };
  }

  @Override
  public @Nonnull TypeRef<JpaBasicProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<TeamEntityDtoPartial> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new TeamEntityDtoPartial(
            // non-optional fields
            proj.get(DB_ID_ALIAS, Long.class, tuple),
            proj.get(TEAM_ID_ALIAS, TeamIdExt.class, tuple),
            proj.get(LEADER_USER_ID_ALIAS, UserIdExt.class, tuple),
            proj.get(MEMBERS_COUNT_ALIAS, Byte.class, tuple),
            proj.get(STATUS_ALIAS, TeamStatus.class, tuple),
            proj.get(VERIFIED_AT_ALIAS, Instant.class, tuple),
            proj.get(DISCOVERABLE_ALIAS, Boolean.class, tuple),
            proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
            proj.get(LAST_ACTIVE_AT_ALIAS, Instant.class, tuple),
            // optional fields
            proj.getOrNull(SPACE_ID_ALIAS, SpaceIdExt.class, tuple),
            proj.getOrNull(SPACE_NAME_ALIAS, SpaceName.class, tuple),
            assignmentProjectionBundle.extractEntityDtoOrNull(
                proj.getOrNull(ASSIGNMENT_ALIAS, assignmentProjectionBundle.getProjectionType()),
                tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<TeamCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        TeamCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_ALIAS, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.get(LAST_ACTIVE_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(TeamSortField.LAST_ACTIVE)),
            FieldCursor.ofNullable(
                proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(TeamSortField.CREATED_AT)),
            FieldCursor.ofNullable(
                proj.get(MEMBERS_COUNT_ALIAS, Byte.class, tuple),
                sortRules.getDirectionForFieldOrNull(TeamSortField.MEMBERS_COUNT)),
            clock.instant());
  }
}
