/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.topic;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import java.time.Clock;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.projector.JpaProjector;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaUtils;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.FieldCursor;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.HeadlineOptions;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import org.codeberg.lorenzosm.projectmanager.common.util.TypeRef;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.spacemember.JpaSpaceMemberProjectionBundle;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.query.TopicCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.query.TopicListOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.query.TopicListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.query.TopicSortRule.TopicSortField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.Topic;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicBody_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicTitle;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicUrgency;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.Topic_;

@ApplicationScoped
public class JpaTopicProjectionBundle
    implements JpaProjectionBundle<
        Topic,
        TopicEntityDtoPartial,
        TopicCursor,
        JpaTopicProjection,
        TopicListOptionalField,
        TopicListQuery> {

  private static final TypeRef<JpaTopicProjection> PROJECTION_TYPE =
      new TypeRef<JpaTopicProjection>() {};

  // non-optional fields
  private static final String DB_ID_ALIAS = "topic_id";
  private static final String TOPIC_ID_ALIAS = "topic_topicId";
  private static final String TITLE_ALIAS = "topic_title";
  private static final String BODY_SUMMARY_ALIAS = "topic_bodySummary";
  private static final String URGENCY_ALIAS = "topic_urgency";
  private static final String LOCKED_ALIAS = "topic_locked";
  private static final String CREATED_AT_ALIAS = "topic_createdAt";
  private static final String MODIFIED_AT_ALIAS = "topic_modifiedAt";
  private static final String LAST_ACTIVE_AT_ALIAS = "topic_lastActiveAt";
  private static final String MESSAGES_COUNT_ALIAS = "topic_messagesCount";
  // optional fields
  private static final String CREATOR_ALIAS = "topic_creator";
  // fields for cursor
  private static final String TEXT_SEARCH_QUERY_RELEVANCE_ALIAS = "topic_textSearchQueryRelevance";

  private final Clock clock;
  private final JpaUtils jpaUtils;
  private final JpaSpaceMemberProjectionBundle spaceMemberProjectionBundle;

  @Inject
  public JpaTopicProjectionBundle(
      @Nonnull Clock clock,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaSpaceMemberProjectionBundle spaceMemberProjectionBundle) {
    this.clock = clock;
    this.jpaUtils = jpaUtils;
    this.spaceMemberProjectionBundle = spaceMemberProjectionBundle;
  }

  @Override
  public @Nonnull JpaProjector<Topic, TopicListQuery, TopicListOptionalField, JpaTopicProjection>
      getProjector() {
    return (topic, query, optionalFieldsJob, ctx) -> {
      // TODO [refactor] use a Null Object Pattern instead
      final String textSearchQuery;
      final HeadlineOptions bodyHeadlineOptions;
      final Integer bodySummaryCutoff;
      if (query != null) {
        textSearchQuery = query.textSearchQuery();
        bodyHeadlineOptions = query.bodyHeadlineOptions();
        bodySummaryCutoff = query.bodySummaryCutoff();
      } else {
        textSearchQuery = null;
        bodyHeadlineOptions = null;
        bodySummaryCutoff = null;
      }

      // non-optional fields
      final var proj =
          JpaTopicProjection.newBuilder(textSearchQuery)
              .addSelections(
                  topic.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
                  topic.get(Topic_.topicId).alias(TOPIC_ID_ALIAS),
                  topic.get(Topic_.title).alias(TITLE_ALIAS),
                  textSearchQuery != null
                      ? jpaUtils
                          .highlightMatchingText(
                              topic.get(Topic_.body).get(TopicBody_.bodyText),
                              textSearchQuery,
                              bodyHeadlineOptions)
                          .alias(BODY_SUMMARY_ALIAS)
                      : jpaUtils
                          .truncateWithEllipsis(
                              topic.get(Topic_.body).get(TopicBody_.bodyText), bodySummaryCutoff)
                          .alias(BODY_SUMMARY_ALIAS),
                  topic.get(Topic_.urgency).alias(URGENCY_ALIAS),
                  topic.get(Topic_.locked).alias(LOCKED_ALIAS),
                  topic.get(Topic_.createdAt).alias(CREATED_AT_ALIAS),
                  topic.get(Topic_.lastActiveAt).alias(LAST_ACTIVE_AT_ALIAS),
                  topic.get(Topic_.messagesCount).alias(MESSAGES_COUNT_ALIAS));

      // optional fields
      for (TopicListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
        switch (fieldToInclude) {
          case CREATOR -> {
            final Join<?, SpaceMember> topicCreator = ctx.join(topic, Topic_.creator);
            proj.addProjection(
                spaceMemberProjectionBundle.projectIncludingFields(
                    topicCreator, ctx, Set.of(SpaceMemberListOptionalField.USER)),
                spaceMemberProjectionBundle.getProjectionType(),
                CREATOR_ALIAS);
          }
        }
      }

      // fields for cursor
      if (textSearchQuery != null) {
        proj.addSelection(
            jpaUtils
                .textSearchQueryRelevance(topic.get(Topic_.searchVector), textSearchQuery)
                .alias(TEXT_SEARCH_QUERY_RELEVANCE_ALIAS));
      }

      return proj.build();
    };
  }

  @Override
  public @Nonnull TypeRef<JpaTopicProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<TopicEntityDtoPartial> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new TopicEntityDtoPartial(
            // non-optional fields
            proj.get(DB_ID_ALIAS, Long.class, tuple),
            proj.get(TOPIC_ID_ALIAS, TopicIdExt.class, tuple),
            proj.get(TITLE_ALIAS, TopicTitle.class, tuple),
            proj.get(BODY_SUMMARY_ALIAS, String.class, tuple),
            proj.get(URGENCY_ALIAS, TopicUrgency.class, tuple),
            proj.get(LOCKED_ALIAS, Boolean.class, tuple),
            proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
            proj.get(MODIFIED_AT_ALIAS, Instant.class, tuple),
            proj.get(LAST_ACTIVE_AT_ALIAS, Instant.class, tuple),
            proj.get(MESSAGES_COUNT_ALIAS, Integer.class, tuple),
            // optional fields
            spaceMemberProjectionBundle.extractEntityDtoOrNull(
                proj.getOrNull(CREATOR_ALIAS, spaceMemberProjectionBundle.getProjectionType()),
                tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<TopicCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        TopicCursor.of(
            FieldCursor.ofNullable(
                proj.get(TOPIC_ID_ALIAS, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.get(TEXT_SEARCH_QUERY_RELEVANCE_ALIAS, Double.class, tuple),
                sortRules.getDirectionForSimilarityOrNull()),
            FieldCursor.ofNullable(
                proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(TopicSortField.CREATED_AT)),
            FieldCursor.ofNullable(
                proj.get(LAST_ACTIVE_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(TopicSortField.LAST_ACTIVE_AT)),
            clock.instant());
  }
}
