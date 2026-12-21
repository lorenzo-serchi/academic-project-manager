/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import java.time.Clock;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector.JpaProjector;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user.JpaUserProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceSortRule.SpaceSortField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceDescription_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpacePreferences;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatistic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatistic_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;

@ApplicationScoped
public class JpaSpaceProjectionBundle
    implements JpaProjectionBundle<
        Space,
        SpaceEntityDtoPartial,
        SpaceCursor,
        JpaSpaceProjection,
        SpaceListOptionalField,
        SpaceListQuery> {

  private static final TypeRef<JpaSpaceProjection> PROJECTION_TYPE =
      new TypeRef<JpaSpaceProjection>() {};

  // non-optional fields
  private static final String DB_ID_ALIAS = "space_id";
  private static final String SPACE_ID_ALIAS = "space_spaceId";
  private static final String NAME_ALIAS = "space_name";
  private static final String DESCRIPTION_SUMMARY_ALIAS = "space_descriptionSummary";
  private static final String LOCKED_ALIAS = "space_locked";
  private static final String DISCOVERABLE_ALIAS = "space_discoverable";
  private static final String CREATED_AT_ALIAS = "space_createdAt";
  // optional fields
  private static final String ORGANIZER_ALIAS = "space_organizer";
  private static final String PREFERENCES_ALIAS = "space_preferences";
  // fields for cursor
  private static final String MEMBERS_COUNT_ALIAS = "space_membersCount";
  private static final String TEXT_SEARCH_QUERY_RELEVANCE_ALIAS = "space_textSearchQueryRelevance";

  private final Clock clock;
  private final JpaUtils jpaUtils;
  private final JpaUserProjectionBundle userProjectionBundle;

  @Inject
  public JpaSpaceProjectionBundle(
      @Nonnull Clock clock,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaUserProjectionBundle userProjectionBundle) {
    this.clock = clock;
    this.jpaUtils = jpaUtils;
    this.userProjectionBundle = userProjectionBundle;
  }

  @Override
  public @Nonnull JpaProjector<Space, SpaceListQuery, SpaceListOptionalField, JpaSpaceProjection>
      getProjector() {
    return (space, query, optionalFieldsJob, ctx) -> {
      // TODO [refactor] use a Null Object Pattern instead
      final String textSearchQuery;
      final HeadlineOptions descriptionHeadlineOptions;
      final Integer descriptionSummaryCutoff;
      if (query != null) {
        textSearchQuery = query.textSearchQuery();
        descriptionHeadlineOptions = query.descriptionHeadlineOptions();
        descriptionSummaryCutoff = query.descriptionSummaryCutoff();
      } else {
        textSearchQuery = null;
        descriptionHeadlineOptions = null;
        descriptionSummaryCutoff = null;
      }

      // non-optional fields
      final var proj =
          JpaSpaceProjection.newBuilder(textSearchQuery)
              .addSelections(
                  space.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
                  space.get(Space_.spaceId).alias(SPACE_ID_ALIAS),
                  space.get(Space_.name).alias(NAME_ALIAS),
                  textSearchQuery != null
                      ? jpaUtils
                          .highlightMatchingText(
                              space.get(Space_.description).get(SpaceDescription_.descriptionText),
                              textSearchQuery,
                              descriptionHeadlineOptions)
                          .alias(DESCRIPTION_SUMMARY_ALIAS)
                      : jpaUtils
                          .truncateWithEllipsis(
                              space.get(Space_.description).get(SpaceDescription_.descriptionText),
                              descriptionSummaryCutoff)
                          .alias(DESCRIPTION_SUMMARY_ALIAS),
                  space.get(Space_.locked).alias(LOCKED_ALIAS),
                  space.get(Space_.discoverable).alias(DISCOVERABLE_ALIAS),
                  space.get(Space_.createdAt).alias(CREATED_AT_ALIAS));

      // optional fields
      for (SpaceListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
        switch (fieldToInclude) {
          case ORGANIZER -> {
            final Join<Space, SpaceMember> spaceOrganizer = ctx.join(space, Space_.organizer);
            final Join<SpaceMember, User> spaceOrganizerUser =
                ctx.join(spaceOrganizer, SpaceMember_.user);
            proj.addProjection(
                userProjectionBundle.projectNonOptionalFields(spaceOrganizerUser, ctx),
                userProjectionBundle.getProjectionType(),
                ORGANIZER_ALIAS);
          }
          case PREFERENCES -> {
            proj.addSelection(space.get(Space_.preferences).alias(PREFERENCES_ALIAS));
            optionalFieldsJob.setHandled(SpaceListOptionalField.PREFERENCES);
          }
        }
      }

      // fields for cursor
      // FIXME [performance] fetching members count unconditional to whether there is sorting
      //  being done based on it.
      final Join<Space, SpaceStatistic> membersCount =
          ctx.joinOnKey(space, Space_.statistics, SpaceStatisticType.MEMBERS, JoinType.LEFT);
      proj.addSelection(membersCount.get(SpaceStatistic_.value).alias(MEMBERS_COUNT_ALIAS));
      if (textSearchQuery != null) {
        proj.addSelection(
            jpaUtils
                .textSearchQueryRelevance(space.get(Space_.searchVector), textSearchQuery)
                .alias(TEXT_SEARCH_QUERY_RELEVANCE_ALIAS));
      }

      return proj.build();
    };
  }

  @Override
  public @Nonnull TypeRef<JpaSpaceProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<SpaceEntityDtoPartial> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new SpaceEntityDtoPartial(
            // non-optional fields
            proj.get(DB_ID_ALIAS, Long.class, tuple),
            proj.get(SPACE_ID_ALIAS, SpaceIdExt.class, tuple),
            proj.get(NAME_ALIAS, SpaceName.class, tuple),
            proj.get(DESCRIPTION_SUMMARY_ALIAS, String.class, tuple),
            proj.get(LOCKED_ALIAS, Boolean.class, tuple),
            proj.get(DISCOVERABLE_ALIAS, Boolean.class, tuple),
            proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
            // optional fields
            userProjectionBundle.extractEntityDtoOrNull(
                proj.getOrNull(ORGANIZER_ALIAS, userProjectionBundle.getProjectionType()), tuple),
            proj.getOrNull(PREFERENCES_ALIAS, SpacePreferences.class, tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<SpaceCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        SpaceCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_ALIAS, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.getOrNull(TEXT_SEARCH_QUERY_RELEVANCE_ALIAS, Double.class, tuple),
                sortRules.getDirectionForSimilarityOrNull()),
            FieldCursor.ofNullable(
                proj.get(NAME_ALIAS, SpaceName.class, tuple).getText(),
                sortRules.getDirectionForFieldOrNull(SpaceSortField.NAME)),
            FieldCursor.ofNullable(
                proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(SpaceSortField.CREATED_AT)),
            FieldCursor.ofNullable(
                proj.get(MEMBERS_COUNT_ALIAS, Short.class, tuple),
                sortRules.getDirectionForFieldOrNull(SpaceSortField.MEMBERS_COUNT)),
            clock.instant());
  }
}
