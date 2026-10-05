/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.resourcecomment;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.assignment.JpaAssignmentSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.resource.JpaResourceSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.spacemember.JpaSpaceMemberSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.Resource_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceComment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.ByAssignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.ByCreator;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.ByCreatorUserIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.ByIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.ByResource;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.BySpace;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.ByTombstoned;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceComment_;

@ApplicationScoped
public class JpaResourceCommentSpecificationMapper
    extends JpaBaseSpecificationMapper<ResourceComment, Long> {

  private final JpaSpaceMemberSpecificationMapper jpaSpaceMemberSpecificationMapper;
  private final JpaResourceSpecificationMapper jpaResourceSpecificationMapper;
  private final JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper;
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;

  @Inject
  public JpaResourceCommentSpecificationMapper(
      @Nonnull JpaSpaceMemberSpecificationMapper jpaSpaceMemberSpecificationMapper,
      @Nonnull JpaResourceSpecificationMapper jpaResourceSpecificationMapper,
      @Nonnull JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    super(ResourceComment.class);
    this.jpaSpaceMemberSpecificationMapper = jpaSpaceMemberSpecificationMapper;
    this.jpaResourceSpecificationMapper = jpaResourceSpecificationMapper;
    this.jpaAssignmentSpecificationMapper = jpaAssignmentSpecificationMapper;
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
  }

  @Override
  protected final @Nonnull JpaSpecification<ResourceComment> toJpaSpecification(
      @Nonnull LeafSpecification<ResourceComment> spec) {
    if (spec instanceof ResourceCommentSpecification resourceCommentSpecification) {
      return switch (resourceCommentSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByTombstoned byTombstoned -> toJpa(byTombstoned);
        case ByCreator byCreator -> toJpa(byCreator);
        case ByCreatorUserIdIn byCreatorUserIdIn -> toJpa(byCreatorUserIdIn);
        case ByResource byResource -> toJpa(byResource);
        case ByAssignment byAssignment -> toJpa(byAssignment);
        case BySpace bySpace -> toJpa(bySpace);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<ResourceComment> toJpa(@Nonnull ByIdIn s) {
    return (comment, cb, ctx) -> comment.get(ResourceComment_.commentId).in(s.ids());
  }

  private @Nonnull JpaSpecification<ResourceComment> toJpa(@Nonnull ByTombstoned s) {
    return (comment, cb, ctx) ->
        s.value()
            ? comment.get(ResourceComment_.tombstonedAt).isNotNull()
            : comment.get(ResourceComment_.tombstonedAt).isNull();
  }

  private @Nonnull JpaSpecification<ResourceComment> toJpa(@Nonnull ByCreator s) {
    return (comment, cb, ctx) ->
        comment
            .get(ResourceComment_.creator)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaSpaceMemberSpecificationMapper.getSpaceMemberDbIdsMatching(
                    s.creatorSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<ResourceComment> toJpa(@Nonnull ByCreatorUserIdIn s) {
    return (comment, cb, ctx) -> comment.get(ResourceComment_.creatorUserId).in(s.userIds());
  }

  private @Nonnull JpaSpecification<ResourceComment> toJpa(@Nonnull ByResource s) {
    return (comment, cb, ctx) ->
        comment
            .get(ResourceComment_.resource)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaResourceSpecificationMapper.getResourceDbIdsMatching(
                    s.resourceSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<ResourceComment> toJpa(@Nonnull ByAssignment s) {
    return (comment, cb, ctx) ->
        ctx.join(comment, ResourceComment_.resource)
            .get(Resource_.assignment)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaAssignmentSpecificationMapper.getAssignmentDbIdsMatching(
                    s.assignmentSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<ResourceComment> toJpa(@Nonnull BySpace s) {
    return (comment, cb, ctx) -> {
      final Join<ResourceComment, Resource> resource = ctx.join(comment, ResourceComment_.resource);
      return ctx.join(resource, Resource_.assignment)
          .get(Assignment_.space)
          .get(AbstractBaseEntity_.id)
          .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
    };
  }
}
