/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.topicmessage;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import java.time.Clock;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector.JpaProjector;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.AbstractTreeNode_;
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.JpaSpaceMemberProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageSortRule.TopicMessageSortField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageText;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage_;

@ApplicationScoped
public class JpaTopicMessageProjectionBundle
    implements JpaProjectionBundle<
        TopicMessage,
        TopicMessageEntityDtoPartial,
        TopicMessageCursor,
        JpaBasicProjection,
        ListOptionalField,
        TopicMessageListQuery> {

  private static final TypeRef<JpaBasicProjection> PROJECTION_TYPE =
      new TypeRef<JpaBasicProjection>() {};

  // non-optional fields
  private static final String DB_ID_ALIAS = "message_id";
  private static final String MESSAGE_ID_ALIAS = "message_messageId";
  private static final String TEXT_ALIAS = "message_text";
  private static final String CREATED_AT_ALIAS = "message_createdAt";
  private static final String MODIFIED_AT_ALIAS = "message_modifiedAt";
  private static final String CREATOR_ALIAS = "message_creator";
  private static final String PARENT_MESSAGE_ID_ALIAS = "message_parentMessage";
  private static final String REPLY_COUNT_ALIAS = "message_replyCount";

  private final Clock clock;
  private final JpaSpaceMemberProjectionBundle spaceMemberProjectionBundle;

  @Inject
  public JpaTopicMessageProjectionBundle(
      @Nonnull Clock clock, @Nonnull JpaSpaceMemberProjectionBundle spaceMemberProjectionBundle) {
    this.clock = clock;
    this.spaceMemberProjectionBundle = spaceMemberProjectionBundle;
  }

  @Override
  public @Nonnull JpaProjector<
          TopicMessage, TopicMessageListQuery, ListOptionalField, JpaBasicProjection>
      getProjector() {
    return (message, query, optionalFieldsJob, ctx) -> {
      final Join<?, SpaceMember> messageCreator = ctx.join(message, TopicMessage_.creator);
      return JpaBasicProjection.newBuilder()
          .addSelections(
              message.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
              message.get(TopicMessage_.messageId).alias(MESSAGE_ID_ALIAS),
              message.get(TopicMessage_.text).alias(TEXT_ALIAS),
              message.get(TopicMessage_.createdAt).alias(CREATED_AT_ALIAS),
              message.get(TopicMessage_.modifiedAt).alias(MODIFIED_AT_ALIAS))
          .addProjection(
              spaceMemberProjectionBundle.projectIncludingFields(
                  messageCreator, ctx, Set.of(SpaceMemberListOptionalField.USER)),
              spaceMemberProjectionBundle.getProjectionType(),
              CREATOR_ALIAS)
          .addSelections(
              message.get(TopicMessage_.parentMessage).alias(PARENT_MESSAGE_ID_ALIAS),
              message.get(AbstractTreeNode_.childrenCount).alias(REPLY_COUNT_ALIAS))
          .build();
    };
  }

  @Override
  public @Nonnull TypeRef<JpaBasicProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<TopicMessageEntityDtoPartial> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new TopicMessageEntityDtoPartial(
            proj.get(DB_ID_ALIAS, Long.class, tuple),
            proj.get(MESSAGE_ID_ALIAS, TopicMessageIdExt.class, tuple),
            proj.get(TEXT_ALIAS, TopicMessageText.class, tuple),
            proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
            proj.get(MODIFIED_AT_ALIAS, Instant.class, tuple),
            spaceMemberProjectionBundle.extractEntityDto(
                proj.get(CREATOR_ALIAS, spaceMemberProjectionBundle.getProjectionType()), tuple),
            proj.get(PARENT_MESSAGE_ID_ALIAS, TopicMessageIdExt.class, tuple),
            proj.get(REPLY_COUNT_ALIAS, Byte.class, tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<TopicMessageCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        TopicMessageCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_ALIAS, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(TopicMessageSortField.CREATED_AT)),
            clock.instant());
  }
}
