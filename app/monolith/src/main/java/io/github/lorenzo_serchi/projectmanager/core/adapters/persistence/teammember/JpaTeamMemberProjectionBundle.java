/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.teammember;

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
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user.JpaUserProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberSortRule.TeamMemberSortField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;

@ApplicationScoped
public class JpaTeamMemberProjectionBundle
    implements JpaProjectionBundle<
        TeamMember,
        TeamMemberEntityDtoPartial,
        TeamMemberCursor,
        JpaBasicProjection,
        TeamMemberListOptionalField,
        TeamMemberListQuery> {

  // non-optional fields
  static final String DB_ID_ALIAS = "teamMember_id";
  private static final TypeRef<JpaBasicProjection> PROJECTION_TYPE =
      new TypeRef<JpaBasicProjection>() {};
  private static final String TEAM_MEMBER_ID_ALIAS = "teamMember_teamMemberId";
  private static final String USER_ALIAS = "teamMember_user";
  private static final String IS_LEADER_ALIAS = "teamMember_isLeader";
  private static final String PUBLISHING_CONSENT_ALIAS = "teamMember_publishingConsent";
  private static final String CREATED_AT_ALIAS = "teamMember_createdAt";
  // optional fields
  private static final String TEAM_ID_ALIAS = "teamMember_teamId";

  private final Clock clock;
  private final JpaUserProjectionBundle userProjectionBundle;

  @Inject
  public JpaTeamMemberProjectionBundle(
      @Nonnull Clock clock, @Nonnull JpaUserProjectionBundle userProjectionBundle) {
    this.clock = clock;
    this.userProjectionBundle = userProjectionBundle;
  }

  @Override
  public @Nonnull JpaProjector<
          TeamMember, TeamMemberListQuery, TeamMemberListOptionalField, JpaBasicProjection>
      getProjector() {
    return (teamMember, query, optionalFieldsJob, ctx) -> {
      // non-optional fields
      final Join<TeamMember, SpaceMember> teamMemberAsSpaceMember =
          ctx.join(teamMember, TeamMember_.spaceMember);
      final Join<SpaceMember, User> teamMemberUser =
          ctx.join(teamMemberAsSpaceMember, SpaceMember_.user);
      final var proj =
          JpaBasicProjection.newBuilder()
              .addSelections(
                  teamMember.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
                  teamMember.get(TeamMember_.teamMemberId).alias(TEAM_MEMBER_ID_ALIAS))
              .addProjection(
                  userProjectionBundle.projectNonOptionalFields(teamMemberUser, ctx),
                  userProjectionBundle.getProjectionType(),
                  USER_ALIAS)
              .addSelections(
                  teamMember.get(TeamMember_.leader).alias(IS_LEADER_ALIAS),
                  teamMember.get(TeamMember_.publishingConsent).alias(PUBLISHING_CONSENT_ALIAS),
                  teamMember.get(TeamMember_.createdAt).alias(CREATED_AT_ALIAS));
      // optional fields
      for (TeamMemberListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
        if (fieldToInclude == TeamMemberListOptionalField.TEAM_ID) {
          final Join<TeamMember, Team> team = ctx.join(teamMember, TeamMember_.team);
          proj.addSelection(team.get(Team_.teamId).alias(TEAM_ID_ALIAS));
          optionalFieldsJob.setHandled(fieldToInclude);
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
  public @Nonnull JpaTupleExtractor<TeamMemberEntityDtoPartial> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new TeamMemberEntityDtoPartial(
            // non-optional fields
            proj.get(DB_ID_ALIAS, Long.class, tuple),
            proj.get(TEAM_MEMBER_ID_ALIAS, TeamMemberIdExt.class, tuple),
            userProjectionBundle.extractEntityDto(
                proj.get(USER_ALIAS, userProjectionBundle.getProjectionType()), tuple),
            proj.get(IS_LEADER_ALIAS, Boolean.class, tuple),
            proj.get(PUBLISHING_CONSENT_ALIAS, Boolean.class, tuple),
            proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
            // optional fields
            proj.getOrNull(TEAM_ID_ALIAS, TeamIdExt.class, tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<TeamMemberCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        TeamMemberCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_ALIAS, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(TeamMemberSortField.JOINED_AT)),
            clock.instant());
  }
}
