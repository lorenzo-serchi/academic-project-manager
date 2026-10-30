/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.spacemember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import java.time.Clock;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.projector.JpaProjector;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.FieldCursor;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import org.codeberg.lorenzosm.projectmanager.common.util.TypeRef;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.user.JpaUserProjectionBundle;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberSortRule.SpaceMemberSortField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.in.query.UserSortRule.UserSortField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberAbout;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberStatus;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;

@ApplicationScoped
public class JpaSpaceMemberProjectionBundle
    implements JpaProjectionBundle<
        SpaceMember,
        SpaceMemberEntityDtoPartial,
        SpaceMemberCursor,
        JpaBasicProjection,
        SpaceMemberListOptionalField,
        SpaceMemberListQuery> {

  private static final TypeRef<JpaBasicProjection> PROJECTION_TYPE =
      new TypeRef<JpaBasicProjection>() {};

  // non-optional fields
  private static final String DB_ID_ALIAS = "spaceMember_id";
  private static final String SPACE_MEMBER_ID_ALIAS = "spaceMember_spaceMemberId";
  private static final String ROLE_ALIAS = "spaceMember_role";
  private static final String USER_ALIAS = "spaceMember_user";
  private static final String JOINED_AT_ALIAS = "spaceMember_joinedAt";
  private static final String STATUS_ALIAS = "spaceMember_status";
  private static final String LEFT_AT_ALIAS = "spaceMember_leftAt";
  private static final String ACTIVE_ADVISORIES_LIMIT = "spaceMember_activeAdvisoriesLimit";
  private static final String ACTIVE_ADVISORIES_COUNT = "spaceMember_activeAdvisoriesCount";
  // optional fields
  private static final String SPACE_ID_ALIAS = "spaceMember_spaceId";
  private static final String ABOUT_ALIAS = "spaceMember_about";

  private final Clock clock;
  private final JpaUserProjectionBundle userProjectionBundle;

  @Inject
  public JpaSpaceMemberProjectionBundle(
      @Nonnull Clock clock, @Nonnull JpaUserProjectionBundle userProjectionBundle) {
    this.clock = clock;
    this.userProjectionBundle = userProjectionBundle;
  }

  @Override
  public @Nonnull JpaProjector<
          SpaceMember, SpaceMemberListQuery, SpaceMemberListOptionalField, JpaBasicProjection>
      getProjector() {
    return (spaceMember, query, optionalFieldsJob, ctx) -> {
      // non-optional fields
      final Join<SpaceMember, User> spaceMemberUser = ctx.join(spaceMember, SpaceMember_.user);
      final var proj =
          JpaBasicProjection.newBuilder()
              .addSelections(
                  spaceMember.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
                  spaceMember.get(SpaceMember_.spaceMemberId).alias(SPACE_MEMBER_ID_ALIAS),
                  spaceMember.get(SpaceMember_.role).alias(ROLE_ALIAS))
              .addSelections(
                  spaceMember.get(SpaceMember_.joinedAt).alias(JOINED_AT_ALIAS),
                  spaceMember.get(SpaceMember_.status).alias(STATUS_ALIAS),
                  spaceMember.get(SpaceMember_.leftAt).alias(LEFT_AT_ALIAS),
                  spaceMember
                      .get(SpaceMember_.activeAdvisoriesLimit)
                      .alias(ACTIVE_ADVISORIES_LIMIT),
                  spaceMember
                      .get(SpaceMember_.activeAdvisoriesCount)
                      .alias(ACTIVE_ADVISORIES_COUNT));
      // optional fields
      for (SpaceMemberListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
        switch (fieldToInclude) {
          case USER -> {
            proj.addProjection(
                userProjectionBundle.projectNonOptionalFields(spaceMemberUser, ctx),
                userProjectionBundle.getProjectionType(),
                USER_ALIAS);
            optionalFieldsJob.setHandled(SpaceMemberListOptionalField.USER);
          }
          case SPACE_ID -> {
            final Join<SpaceMember, Space> spaceMemberSpace =
                ctx.join(spaceMember, SpaceMember_.space);
            proj.addSelection(spaceMemberSpace.get(Space_.spaceId).alias(SPACE_ID_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case ABOUT -> {
            proj.addSelection(spaceMember.get(SpaceMember_.about).alias(ABOUT_ALIAS));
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
  public @Nonnull JpaTupleExtractor<SpaceMemberEntityDtoPartial> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new SpaceMemberEntityDtoPartial(
            // non-optional fields
            proj.get(DB_ID_ALIAS, Long.class, tuple),
            proj.get(SPACE_MEMBER_ID_ALIAS, SpaceMemberIdExt.class, tuple),
            proj.get(ROLE_ALIAS, SpaceRole.class, tuple),
            proj.get(JOINED_AT_ALIAS, Instant.class, tuple),
            proj.get(STATUS_ALIAS, SpaceMemberStatus.class, tuple),
            proj.get(LEFT_AT_ALIAS, Instant.class, tuple),
            proj.get(ACTIVE_ADVISORIES_LIMIT, Integer.class, tuple),
            proj.get(ACTIVE_ADVISORIES_COUNT, Integer.class, tuple),
            // optional fields
            userProjectionBundle.extractEntityDtoOrNull(
                proj.getOrNull(USER_ALIAS, userProjectionBundle.getProjectionType()), tuple),
            proj.getOrNull(SPACE_ID_ALIAS, SpaceIdExt.class, tuple),
            proj.getOrNull(ABOUT_ALIAS, SpaceMemberAbout.class, tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<SpaceMemberCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        SpaceMemberCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_ALIAS, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                userProjectionBundle.extractLastNameOrNull(
                    proj.getOrNull(USER_ALIAS, userProjectionBundle.getProjectionType()), tuple),
                sortRules.getDirectionForFieldOrNull(UserSortField.LAST_NAME)),
            FieldCursor.ofNullable(
                proj.get(JOINED_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(SpaceMemberSortField.JOINED_AT)),
            clock.instant());
  }
}
