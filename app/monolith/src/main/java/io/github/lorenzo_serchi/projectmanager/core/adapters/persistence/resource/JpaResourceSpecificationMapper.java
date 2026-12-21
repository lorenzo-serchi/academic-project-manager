/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.resource;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.AbstractTreeNode_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodeName_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodePath;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodePath_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignment.JpaAssignmentSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.label.JpaLabelSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.JpaSpaceMemberSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceData_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceLabelAssignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourcePath;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByAncestorOf;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByAncestorOfAnyOrEqualTo;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByAssignedLabel;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByAssignmentDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByCreatedAfterOrAt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByCreatedBefore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByCreator;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByDescendantOf;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByDescendantOfAnyOrEqualTo;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByFolderType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByFullPathIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByMediaType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByNameContains;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByParent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByParentDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByPath;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByRoot;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.BySpace;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByTextSearch;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.ByTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource_;

@ApplicationScoped
public class JpaResourceSpecificationMapper extends JpaBaseSpecificationMapper<Resource, Long> {

  private static final double TRIGRAM_SIMILARITY_THRESHOLD = 0.01;
  private final JpaUtils jpaUtils;
  private final JpaLabelSpecificationMapper jpaLabelSpecificationMapper;
  private final JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper;
  private final JpaSpaceMemberSpecificationMapper jpaSpaceMemberSpecificationMapper;
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;

  @Inject
  public JpaResourceSpecificationMapper(
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaLabelSpecificationMapper jpaLabelSpecificationMapper,
      @Nonnull JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper,
      @Nonnull JpaSpaceMemberSpecificationMapper jpaSpaceMemberSpecificationMapper,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    super(Resource.class);
    this.jpaUtils = jpaUtils;
    this.jpaLabelSpecificationMapper = jpaLabelSpecificationMapper;
    this.jpaAssignmentSpecificationMapper = jpaAssignmentSpecificationMapper;
    this.jpaSpaceMemberSpecificationMapper = jpaSpaceMemberSpecificationMapper;
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
  }

  public @Nonnull Subquery<Long> getResourceDbIdsMatching(
      @Nonnull Specification<Resource> resourceSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    return doGetResourceDbIdsMatching(resourceSpecification, ctx, cb);
  }

  @Override
  protected final @Nonnull JpaSpecification<Resource> toJpaSpecification(
      @Nonnull LeafSpecification<Resource> specification) {
    if (specification instanceof ResourceSpecification resourceSpecification) {
      return switch (resourceSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByDbIdIn byDbIdIn -> toJpa(byDbIdIn);
        case ByTombstoned byTombstoned -> toJpa(byTombstoned);
        case ByTextSearch bySearchQuery -> toJpa(bySearchQuery);
        case ByMediaType byMediaType -> toJpa(byMediaType);
        case ByFolderType byFolderType -> toJpa(byFolderType);
        case ByName byName -> toJpa(byName);
        case ByNameContains byNameContains -> toJpa(byNameContains);
        case ByPath byPath -> toJpa(byPath);
        case ByFullPathIn byFullPathIn -> toJpa(byFullPathIn);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case ByAssignedLabel byAssignedLabel -> toJpa(byAssignedLabel);
        case ByAncestorOf byAncestorOf -> toJpa(byAncestorOf);
        case ByAncestorOfAnyOrEqualTo byAncestorOfAnyOrEqualTo -> toJpa(byAncestorOfAnyOrEqualTo);
        case ByDescendantOf byDescendantOf -> toJpa(byDescendantOf);
        case ByDescendantOfAnyOrEqualTo byDescendantOfAnyOrEqualTo ->
            toJpa(byDescendantOfAnyOrEqualTo);
        case ByParent byParent -> toJpa(byParent);
        case ByParentDbIdIn byParentDbIdIn -> toJpa(byParentDbIdIn);
        case ByRoot byRoot -> toJpa(byRoot);
        case ByAssignment byAssignment -> toJpa(byAssignment);
        case ByAssignmentDbIdIn byAssignmentDbIdIn -> toJpa(byAssignmentDbIdIn);
        case ByCreator byCreator -> toJpa(byCreator);
        case BySpace bySpace -> toJpa(bySpace);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + specification);
    }
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByIdIn s) {
    return (resource, cb, ctx) -> resource.get(Resource_.resourceId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByDbIdIn s) {
    return (resource, cb, ctx) -> resource.get(AbstractBaseEntity_.id).in(s.resourceDbIds());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByTombstoned s) {
    return (resource, cb, ctx) ->
        s.value()
            ? resource.get(Resource_.deletedAt).isNotNull()
            : resource.get(Resource_.deletedAt).isNull();
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByTextSearch s) {
    return (resource, cb, ctx) ->
        cb.greaterThanOrEqualTo(
            jpaUtils.trigramSimilarity(
                resource.get(AbstractTreeNode_.fullPath).get(DefaultTreeNodePath_.pathText),
                s.value()),
            cb.literal(TRIGRAM_SIMILARITY_THRESHOLD));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByMediaType s) {
    return (resource, cb, ctx) ->
        cb.equal(resource.get(Resource_.data).get(ResourceData_.mediaType), s.mediaType());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByFolderType s) {
    return (resource, cb, ctx) -> resource.get(Resource_.folderType).equalTo(s.type());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByName s) {
    return (resource, cb, ctx) ->
        cb.equal(
            resource.get(AbstractTreeNode_.name).get(DefaultTreeNodeName_.nameText),
            s.value().getText());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByNameContains s) {
    return (resource, cb, ctx) -> {
      final Expression<String> resourceName =
          cb.lower(resource.get(AbstractTreeNode_.name).get(DefaultTreeNodeName_.nameText));
      final String pattern = jpaUtils.getSubstringPattern(s.substring(), '#', true);
      return cb.like(resourceName, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByPath s) {
    return (resource, cb, ctx) ->
        cb.equal(resource.get(AbstractTreeNode_.path), s.path().asTreeNodePath());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByFullPathIn s) {
    return (resource, cb, ctx) ->
        resource
            .get(AbstractTreeNode_.fullPath)
            .in(
                s.fullPaths().stream()
                    .map(ResourcePath::asTreeNodePath)
                    .collect(Collectors.toSet()));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (resource, cb, ctx) ->
        cb.greaterThanOrEqualTo(resource.get(Resource_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByCreatedBefore s) {
    return (resource, cb, ctx) -> cb.lessThan(resource.get(Resource_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByAssignedLabel s) {
    return (resource, cb, ctx) ->
        ctx.join(resource, Resource_.labelAssignments, JoinType.LEFT)
            .get(ResourceLabelAssignment_.label)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaLabelSpecificationMapper.getLabelAndDescendantDbIdsMatching(
                    s.labelSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByAncestorOf s) {
    return (resource, cb, ctx) ->
        jpaUtils.isAncestorOf(
            resource.get(AbstractTreeNode_.fullPath),
            getFullPathsOfResourcesMatching(s.descendantSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByAncestorOfAnyOrEqualTo s) {
    return (resource, cb, ctx) ->
        jpaUtils.isAncestorOfOrEqualToAny(
            resource.get(AbstractTreeNode_.fullPath),
            getFullPathsOfResourcesMatching(s.descendantSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByDescendantOf s) {
    return (resource, cb, ctx) ->
        jpaUtils.isDescendantOf(
            resource.get(AbstractTreeNode_.fullPath),
            getFullPathsOfResourcesMatching(s.ancestorSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByDescendantOfAnyOrEqualTo s) {
    return (resource, cb, ctx) ->
        jpaUtils.isDescendantOfOrEqualToAny(
            resource.get(AbstractTreeNode_.fullPath),
            getFullPathsOfResourcesMatching(s.ancestorSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByParent s) {
    return (resource, cb, ctx) ->
        ctx.join(resource, Resource_.parentFolder, JoinType.LEFT)
            .get(AbstractBaseEntity_.id)
            .in(doGetResourceDbIdsMatching(s.parentSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByParentDbIdIn s) {
    return (resource, cb, ctx) ->
        ctx.join(resource, Resource_.parentFolder, JoinType.LEFT)
            .get(AbstractBaseEntity_.id)
            .in(s.parentDbIds());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByRoot s) {
    return (resource, cb, ctx) ->
        s.value() ? resource.get(Resource_.parentFolder).isNull() : cb.conjunction();
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByAssignment s) {
    return (resource, cb, ctx) ->
        ctx.join(resource, Resource_.assignment, JoinType.LEFT)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaAssignmentSpecificationMapper.getAssignmentDbIdsMatching(
                    s.assignmentSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByAssignmentDbIdIn s) {
    return (resource, cb, ctx) ->
        ctx.join(resource, Resource_.assignment, JoinType.LEFT)
            .get(AbstractBaseEntity_.id)
            .in(s.assignmentDbIds());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByCreator s) {
    return (resource, cb, ctx) ->
        resource
            .get(Resource_.creator)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaSpaceMemberSpecificationMapper.getSpaceMemberDbIdsMatching(
                    s.spaceMemberSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull BySpace s) {
    return (resource, cb, ctx) ->
        resource
            .get(Resource_.space)
            .get(AbstractBaseEntity_.id)
            .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
  }

  private @Nonnull Subquery<DefaultTreeNodePath> getFullPathsOfResourcesMatching(
      @Nonnull Specification<Resource> resourceSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    final Subquery<DefaultTreeNodePath> sq = ctx.subquery(DefaultTreeNodePath.class);
    final Root<Resource> resource = sq.from(Resource.class);
    return sq.select(resource.get(AbstractTreeNode_.fullPath))
        .where(toCriteriaPredicateInternal(resourceSpecification, resource, cb, ctx));
  }

  private @Nonnull Subquery<Long> doGetResourceDbIdsMatching(
      @Nonnull Specification<Resource> resourceSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    return getAllDbIdsMatching(
        resourceSpecification,
        resource -> resource.get(AbstractBaseEntity_.id),
        Long.class,
        ctx,
        cb);
  }
}
