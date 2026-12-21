/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.topicmessage;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Subquery;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignment.JpaAssignmentSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.topic.JpaTopicSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.ByAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.ByCreatorUserIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.ByDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.ByIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.ByParent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.ByParentDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.ByRoot;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.BySpace;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.ByTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.ByTopic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage_;

@ApplicationScoped
public class JpaTopicMessageSpecificationMapper
    extends JpaBaseSpecificationMapper<TopicMessage, Long> {

  private final JpaTopicSpecificationMapper jpaTopicSpecificationMapper;
  private final JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper;
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;

  @Inject
  public JpaTopicMessageSpecificationMapper(
      @Nonnull JpaTopicSpecificationMapper jpaTopicSpecificationMapper,
      @Nonnull JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    super(TopicMessage.class);
    this.jpaTopicSpecificationMapper = jpaTopicSpecificationMapper;
    this.jpaAssignmentSpecificationMapper = jpaAssignmentSpecificationMapper;
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
  }

  @Override
  protected final @Nonnull JpaSpecification<TopicMessage> toJpaSpecification(
      @Nonnull LeafSpecification<TopicMessage> spec) {
    if (spec instanceof TopicMessageSpecification topicMessageSpecification) {
      return switch (topicMessageSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByDbIdIn byDbIdIn -> toJpa(byDbIdIn);
        case ByTombstoned byTombstoned -> toJpa(byTombstoned);
        case ByCreatorUserIdIn byCreatorUserIdIn -> toJpa(byCreatorUserIdIn);
        case ByParent byParent -> toJpa(byParent);
        case ByParentDbIdIn byParentDbIdIn -> toJpa(byParentDbIdIn);
        case ByRoot byRoot -> toJpa(byRoot);
        case ByTopic byTopic -> toJpa(byTopic);
        case ByAssignment byAssignment -> toJpa(byAssignment);
        case BySpace bySpace -> toJpa(bySpace);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull Subquery<Long> doGetTopicMessageDbIdsMatching(
      @Nonnull Specification<TopicMessage> topicMessageSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    return getAllDbIdsMatching(
        topicMessageSpecification,
        topicMessage -> topicMessage.get(AbstractBaseEntity_.id),
        Long.class,
        ctx,
        cb);
  }

  private @Nonnull JpaSpecification<TopicMessage> toJpa(@Nonnull ByIdIn s) {
    return (topicMessage, cb, ctx) -> topicMessage.get(TopicMessage_.messageId).in(s.ids());
  }

  private @Nonnull JpaSpecification<TopicMessage> toJpa(@Nonnull ByDbIdIn s) {
    return (topicMessage, cb, ctx) ->
        topicMessage.get(AbstractBaseEntity_.id).in(s.topicMessageDbIds());
  }

  private @Nonnull JpaSpecification<TopicMessage> toJpa(@Nonnull ByTombstoned s) {
    return (topicMessage, cb, ctx) ->
        s.value()
            ? topicMessage.get(TopicMessage_.tombstonedAt).isNotNull()
            : topicMessage.get(TopicMessage_.tombstonedAt).isNull();
  }

  private @Nonnull JpaSpecification<TopicMessage> toJpa(@Nonnull ByCreatorUserIdIn s) {
    return (topicMessage, cb, ctx) -> topicMessage.get(TopicMessage_.creatorUserId).in(s.userIds());
  }

  private @Nonnull JpaSpecification<TopicMessage> toJpa(@Nonnull ByParent s) {
    return (topicMessage, cb, ctx) ->
        topicMessage
            .get(AbstractBaseEntity_.id)
            .in(doGetTopicMessageDbIdsMatching(s.parentMessageSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<TopicMessage> toJpa(@Nonnull ByParentDbIdIn s) {
    return (topicMessage, cb, ctx) ->
        topicMessage
            .get(TopicMessage_.parentMessage)
            .get(AbstractBaseEntity_.id)
            .in(s.parentMessagesDbIds());
  }

  private @Nonnull JpaSpecification<TopicMessage> toJpa(@Nonnull ByRoot s) {
    return (topicMessage, cb, ctx) ->
        s.value()
            ? topicMessage.get(TopicMessage_.parentMessage).isNull()
            : topicMessage.get(TopicMessage_.parentMessage).isNotNull();
  }

  private @Nonnull JpaSpecification<TopicMessage> toJpa(@Nonnull ByTopic s) {
    return (topicMessage, cb, ctx) ->
        topicMessage
            .get(TopicMessage_.topic)
            .get(AbstractBaseEntity_.id)
            .in(jpaTopicSpecificationMapper.getTopicDbIdsMatching(s.topicSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<TopicMessage> toJpa(@Nonnull ByAssignment s) {
    return (topicMessage, cb, ctx) ->
        ctx.join(topicMessage, TopicMessage_.topic)
            .get(Topic_.assignment)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaAssignmentSpecificationMapper.getAssignmentDbIdsMatching(
                    s.assignmentSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<TopicMessage> toJpa(@Nonnull BySpace s) {
    return (topicMessage, cb, ctx) -> {
      final Join<TopicMessage, Topic> topic = ctx.join(topicMessage, TopicMessage_.topic);
      return ctx.join(topic, Topic_.assignment)
          .get(Assignment_.space)
          .get(AbstractBaseEntity_.id)
          .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
    };
  }
}
