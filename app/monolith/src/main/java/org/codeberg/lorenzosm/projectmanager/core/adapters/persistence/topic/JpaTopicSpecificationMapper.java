/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.topic;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Subquery;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaContext;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaUtils;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.assignment.JpaAssignmentSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.label.JpaLabelSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.Topic;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicLabelAssignment_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification.ByAssignedLabel;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification.ByAssignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification.ByCreatedAfterOrAt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification.ByCreatedBefore;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification.ByCreatorUserIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification.ByDbIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification.ByIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification.ByLastActiveAfterOrAt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification.ByLastActiveBefore;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification.BySpace;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification.ByTextSearch;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification.ByTombstoned;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification.ByUrgencyGreaterThanOrEqualTo;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification.ByUrgencyLessThan;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.Topic_;

@ApplicationScoped
public class JpaTopicSpecificationMapper extends JpaBaseSpecificationMapper<Topic, Long> {

  private final JpaUtils jpaUtils;
  private final JpaLabelSpecificationMapper jpaLabelSpecificationMapper;
  private final JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper;
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;

  @Inject
  public JpaTopicSpecificationMapper(
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaLabelSpecificationMapper jpaLabelSpecificationMapper,
      @Nonnull JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    super(Topic.class);
    this.jpaUtils = jpaUtils;
    this.jpaLabelSpecificationMapper = jpaLabelSpecificationMapper;
    this.jpaAssignmentSpecificationMapper = jpaAssignmentSpecificationMapper;
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
  }

  public @Nonnull Subquery<Long> getTopicDbIdsMatching(
      @Nonnull Specification<Topic> topicSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    return getAllDbIdsMatching(
        topicSpecification, topic -> topic.get(AbstractBaseEntity_.id), Long.class, ctx, cb);
  }

  @Override
  protected final @Nonnull JpaSpecification<Topic> toJpaSpecification(
      @Nonnull LeafSpecification<Topic> spec) {
    if (spec instanceof TopicSpecification topicSpecification) {
      return switch (topicSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByDbIdIn byDbIdIn -> toJpa(byDbIdIn);
        case ByTombstoned byTombstoned -> toJpa(byTombstoned);
        case ByTextSearch byTextSearch -> toJpa(byTextSearch);
        case ByUrgencyGreaterThanOrEqualTo byUrgencyGreaterThanOrEqualTo ->
            toJpa(byUrgencyGreaterThanOrEqualTo);
        case ByUrgencyLessThan byUrgencyLessThan -> toJpa(byUrgencyLessThan);
        case ByLastActiveAfterOrAt byLastActiveAfterOrAt -> toJpa(byLastActiveAfterOrAt);
        case ByLastActiveBefore byLastActiveBefore -> toJpa(byLastActiveBefore);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case ByCreatorUserIdIn byCreatorUserIdIn -> toJpa(byCreatorUserIdIn);
        case ByAssignedLabel byAssignedLabel -> toJpa(byAssignedLabel);
        case ByAssignment byAssignment -> toJpa(byAssignment);
        case BySpace bySpace -> toJpa(bySpace);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Topic> toJpa(@Nonnull ByIdIn s) {
    return (topic, cb, ctx) -> topic.get(Topic_.topicId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Topic> toJpa(@Nonnull ByDbIdIn s) {
    return (topic, cb, ctx) -> topic.get(AbstractBaseEntity_.id).in(s.topicDbIds());
  }

  private @Nonnull JpaSpecification<Topic> toJpa(@Nonnull ByTombstoned s) {
    return (topic, cb, ctx) ->
        s.value()
            ? topic.get(Topic_.tombstonedAt).isNotNull()
            : topic.get(Topic_.tombstonedAt).isNull();
  }

  private @Nonnull JpaSpecification<Topic> toJpa(@Nonnull ByTextSearch s) {
    return (topic, cb, ctx) ->
        jpaUtils.matchTextSearchQuery(topic.get(Topic_.searchVector), s.value());
  }

  private @Nonnull JpaSpecification<Topic> toJpa(@Nonnull ByUrgencyGreaterThanOrEqualTo s) {
    return (topic, cb, ctx) -> cb.greaterThanOrEqualTo(topic.get(Topic_.urgency), s.value());
  }

  private @Nonnull JpaSpecification<Topic> toJpa(@Nonnull ByUrgencyLessThan s) {
    return (topic, cb, ctx) -> cb.lessThan(topic.get(Topic_.urgency), s.value());
  }

  private @Nonnull JpaSpecification<Topic> toJpa(@Nonnull ByLastActiveAfterOrAt s) {
    return (topic, cb, ctx) -> cb.greaterThanOrEqualTo(topic.get(Topic_.lastActiveAt), s.instant());
  }

  private @Nonnull JpaSpecification<Topic> toJpa(@Nonnull ByLastActiveBefore s) {
    return (topic, cb, ctx) -> cb.lessThan(topic.get(Topic_.lastActiveAt), s.instant());
  }

  private @Nonnull JpaSpecification<Topic> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (topic, cb, ctx) -> cb.greaterThanOrEqualTo(topic.get(Topic_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Topic> toJpa(@Nonnull ByCreatedBefore s) {
    return (topic, cb, ctx) -> cb.lessThan(topic.get(Topic_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Topic> toJpa(@Nonnull ByCreatorUserIdIn s) {
    return (topic, cb, ctx) -> topic.get(Topic_.creatorUserId).in(s.userIds());
  }

  private @Nonnull JpaSpecification<Topic> toJpa(@Nonnull ByAssignedLabel s) {
    return (topic, cb, ctx) ->
        ctx.join(topic, Topic_.labelAssignments, JoinType.LEFT)
            .get(TopicLabelAssignment_.label)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaLabelSpecificationMapper.getLabelAndDescendantDbIdsMatching(
                    s.labelSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Topic> toJpa(@Nonnull ByAssignment s) {
    return (topic, cb, ctx) ->
        topic
            .get(Topic_.assignment)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaAssignmentSpecificationMapper.getAssignmentDbIdsMatching(
                    s.assignmentSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Topic> toJpa(@Nonnull BySpace s) {
    return (topic, cb, ctx) ->
        ctx.join(topic, Topic_.assignment)
            .get(Assignment_.space)
            .get(AbstractBaseEntity_.id)
            .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
  }
}
