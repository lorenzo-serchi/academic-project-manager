/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.label;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.AbstractTreeNode_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodeName_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodePath;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.faq.JpaFaqSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.resource.JpaResourceSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.task.JpaTaskSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.topic.JpaTopicSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqLabelAssignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByAncestorOf;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByAssignedToFaq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByAssignedToResource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByAssignedToTask;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByAssignedToTopic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByDescendantOf;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByIdNotIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByNameContains;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByParent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByParentDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByRoot;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.BySpace;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.BySpaceDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.ByTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceLabelAssignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskLabelAssignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicLabelAssignment_;

@ApplicationScoped
public class JpaLabelSpecificationMapper extends JpaBaseSpecificationMapper<Label, Long> {

  private final JpaUtils jpaUtils;
  private final JpaTopicSpecificationMapper jpaTopicSpecificationMapper;
  private final JpaFaqSpecificationMapper jpaFaqSpecificationMapper;
  private final JpaResourceSpecificationMapper jpaResourceSpecificationMapper;
  private final JpaTaskSpecificationMapper jpaTaskSpecificationMapper;
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;

  @Inject
  public JpaLabelSpecificationMapper(
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaTopicSpecificationMapper jpaTopicSpecificationMapper,
      @Nonnull JpaFaqSpecificationMapper jpaFaqSpecificationMapper,
      @Nonnull JpaResourceSpecificationMapper jpaResourceSpecificationMapper,
      @Nonnull JpaTaskSpecificationMapper jpaTaskSpecificationMapper,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    super(Label.class);
    this.jpaUtils = jpaUtils;
    this.jpaTopicSpecificationMapper = jpaTopicSpecificationMapper;
    this.jpaFaqSpecificationMapper = jpaFaqSpecificationMapper;
    this.jpaResourceSpecificationMapper = jpaResourceSpecificationMapper;
    this.jpaTaskSpecificationMapper = jpaTaskSpecificationMapper;
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
  }

  /**
   * Get a {@link Subquery} producing all DB identifiers of the labels (and their descendants)
   * matching the provided {@code labelSpecification}.
   */
  public @Nonnull Subquery<Long> getLabelAndDescendantDbIdsMatching(
      @Nonnull Specification<Label> labelSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    final Subquery<Long> sq = ctx.subquery(Long.class);
    final Root<Label> label = sq.from(Label.class);
    return sq.select(label.get(AbstractBaseEntity_.id))
        .distinct(true)
        .where(
            jpaUtils.isDescendantOfOrEqualToAny(
                label.get(AbstractTreeNode_.fullPath),
                getFullPathsOfLabelsMatching(labelSpecification, ctx, cb)));
  }

  public @Nonnull Subquery<Long> getLabelDbIdsMatching(
      @Nonnull Specification<Label> labelSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    return getAllDbIdsMatching(
        labelSpecification, label -> label.get(AbstractBaseEntity_.id), Long.class, ctx, cb);
  }

  @Override
  protected final @Nonnull JpaSpecification<Label> toJpaSpecification(
      @Nonnull LeafSpecification<Label> spec) {
    if (spec instanceof LabelSpecification labelSpecification) {
      return switch (labelSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByIdNotIn byIdNotIn -> toJpa(byIdNotIn);
        case ByDbIdIn byDbIdIn -> toJpa(byDbIdIn);
        case ByTombstoned byTombstoned -> toJpa(byTombstoned);
        case ByName byName -> toJpa(byName);
        case ByNameContains byNameContains -> toJpa(byNameContains);
        case ByAncestorOf byAncestorOf -> toJpa(byAncestorOf);
        case ByDescendantOf byDescendantOf -> toJpa(byDescendantOf);
        case ByParent byParent -> toJpa(byParent);
        case ByParentDbIdIn byParentDbIdIn -> toJpa(byParentDbIdIn);
        case ByRoot byRoot -> toJpa(byRoot);
        case ByAssignedToTopic byAssignedToTopic -> toJpa(byAssignedToTopic);
        case ByAssignedToFaq byAssignedToFaq -> toJpa(byAssignedToFaq);
        case ByAssignedToResource byAssignedToResource -> toJpa(byAssignedToResource);
        case ByAssignedToTask byAssignedToTask -> toJpa(byAssignedToTask);
        case BySpace bySpace -> toJpa(bySpace);
        case BySpaceDbIdIn bySpaceDbIdIn -> toJpa(bySpaceDbIdIn);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByIdIn s) {
    return (label, cb, ctx) -> label.get(Label_.labelId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByDbIdIn s) {
    return (label, cb, ctx) -> label.get(AbstractBaseEntity_.id).in(s.labelDbIds());
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull BySpaceDbIdIn s) {
    return (label, cb, ctx) ->
        label.get(Label_.space).get(AbstractBaseEntity_.id).in(s.spaceDbIds());
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByIdNotIn s) {
    return (label, cb, ctx) -> cb.not(label.get(Label_.labelId).in(s.ids()));
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByTombstoned s) {
    return (label, cb, ctx) ->
        s.value()
            ? label.get(Label_.tombstonedAt).isNotNull()
            : label.get(Label_.tombstonedAt).isNull();
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByName s) {
    return (label, cb, ctx) ->
        cb.equal(
            cb.lower(label.get(AbstractTreeNode_.name).get(DefaultTreeNodeName_.nameText)),
            s.value().getText().toLowerCase());
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByNameContains s) {
    return (label, cb, ctx) -> {
      final Expression<String> labelName =
          cb.lower(label.get(AbstractTreeNode_.name).get(DefaultTreeNodeName_.nameText));

      final String pattern = jpaUtils.getSubstringPattern(s.substring(), '#', true);

      return cb.like(labelName, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByAncestorOf s) {
    return (label, cb, ctx) ->
        jpaUtils.isAncestorOf(
            label.get(AbstractTreeNode_.fullPath),
            getFullPathsOfLabelsMatching(s.descendantSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByDescendantOf s) {
    return (label, cb, ctx) ->
        jpaUtils.isDescendantOf(
            label.get(AbstractTreeNode_.fullPath),
            getFullPathsOfLabelsMatching(s.ancestorSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByParent s) {
    return (label, cb, ctx) ->
        ctx.join(label, Label_.parentLabel, JoinType.LEFT)
            .get(AbstractBaseEntity_.id)
            .in(getLabelDbIdsMatching(s.parentSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByParentDbIdIn s) {
    return (label, cb, ctx) ->
        ctx.join(label, Label_.parentLabel, JoinType.LEFT)
            .get(AbstractBaseEntity_.id)
            .in(s.parentDbIds());
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByRoot s) {
    return (label, cb, ctx) ->
        s.value()
            ? label.get(Label_.parentLabel).isNotNull()
            : label.get(Label_.parentLabel).isNull();
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByAssignedToTopic s) {
    return (label, cb, ctx) -> {
      final Join<Label, TopicLabelAssignment> labelAssignment =
          label.join(TopicLabelAssignment.class);
      labelAssignment.on(cb.equal(label, labelAssignment.get(TopicLabelAssignment_.label)));
      return labelAssignment
          .get(TopicLabelAssignment_.topic)
          .get(AbstractBaseEntity_.id)
          .in(jpaTopicSpecificationMapper.getTopicDbIdsMatching(s.topicSpecification(), ctx, cb));
    };
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByAssignedToFaq s) {
    return (label, cb, ctx) -> {
      final Join<Label, FaqLabelAssignment> labelAssignment = label.join(FaqLabelAssignment.class);
      labelAssignment.on(cb.equal(label, labelAssignment.get(FaqLabelAssignment_.label)));
      return labelAssignment
          .get(FaqLabelAssignment_.faq)
          .get(AbstractBaseEntity_.id)
          .in(jpaFaqSpecificationMapper.getFaqDbIdsMatching(s.faqSpecification(), ctx, cb));
    };
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByAssignedToResource s) {
    return (label, cb, ctx) -> {
      final Join<Label, ResourceLabelAssignment> labelAssignment =
          label.join(ResourceLabelAssignment.class);
      labelAssignment.on(cb.equal(label, labelAssignment.get(ResourceLabelAssignment_.label)));
      return labelAssignment
          .get(ResourceLabelAssignment_.resource)
          .get(AbstractBaseEntity_.id)
          .in(
              jpaResourceSpecificationMapper.getResourceDbIdsMatching(
                  s.resourceSpecification(), ctx, cb));
    };
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByAssignedToTask s) {
    return (label, cb, ctx) -> {
      final Join<Label, TaskLabelAssignment> labelAssignment =
          label.join(TaskLabelAssignment.class);
      labelAssignment.on(cb.equal(label, labelAssignment.get(TaskLabelAssignment_.label)));
      return labelAssignment
          .get(TaskLabelAssignment_.task)
          .get(AbstractBaseEntity_.id)
          .in(jpaTaskSpecificationMapper.getTaskDbIdsMatching(s.taskSpecification(), ctx, cb));
    };
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull BySpace s) {
    return (label, cb, ctx) ->
        label
            .get(Label_.space)
            .get(AbstractBaseEntity_.id)
            .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
  }

  private @Nonnull Subquery<DefaultTreeNodePath> getFullPathsOfLabelsMatching(
      @Nonnull Specification<Label> labelSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    final Subquery<DefaultTreeNodePath> sq = ctx.subquery(DefaultTreeNodePath.class);
    final Root<Label> label = sq.from(Label.class);
    return sq.select(label.get(AbstractTreeNode_.fullPath))
        .where(toCriteriaPredicateInternal(labelSpecification, label, cb, ctx));
  }
}
